package br.com.corridacerta.core;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Estatísticas do histórico: por hora do dia, por dia da semana e por plataforma. */
public final class Insights {

    private Insights() {}

    public static final class Bucket {
        public int n, accepted, green, yellow, red;
        public double price, km, min, acceptedPrice;

        public double rsKm() { return km > 0 ? price / km : Double.NaN; }
        public double rsHour() { return min > 0 ? price / (min / 60.0) : Double.NaN; }
        public double avgPrice() { return n > 0 ? price / n : Double.NaN; }
        public double greenPct() { return n > 0 ? (double) green / n : 0; }

        void add(Offer o, Analyzer.Result a) {
            n++;
            price += o.price;
            km += o.totalKm();
            min += o.totalMin();
            if (o.accepted) { accepted++; acceptedPrice += o.price; }
            if (a.verdict == Analyzer.GREEN) green++;
            else if (a.verdict == Analyzer.YELLOW) yellow++;
            else red++;
        }
    }

    /** Uma faixa de horário recomendada, ex.: 18h–20h. */
    public static final class Window {
        public final int startHour, hours;
        public final Bucket stats;

        Window(int startHour, int hours, Bucket stats) {
            this.startHour = startHour;
            this.hours = hours;
            this.stats = stats;
        }

        public String label() {
            return startHour + "h–" + ((startHour + hours) % 24) + "h";
        }
    }

    public static Bucket total(List<Offer> list, Analyzer.Rules r) {
        Bucket b = new Bucket();
        for (Offer o : list) b.add(o, Analyzer.analyze(o, r));
        return b;
    }

    public static Bucket[] byHour(List<Offer> list, Analyzer.Rules r) {
        Bucket[] h = new Bucket[24];
        for (int i = 0; i < 24; i++) h[i] = new Bucket();
        Calendar c = Calendar.getInstance();
        for (Offer o : list) {
            c.setTimeInMillis(o.id);
            h[c.get(Calendar.HOUR_OF_DAY)].add(o, Analyzer.analyze(o, r));
        }
        return h;
    }

    /** Índice 0 = segunda … 6 = domingo. */
    public static Bucket[] byWeekday(List<Offer> list, Analyzer.Rules r) {
        Bucket[] d = new Bucket[7];
        for (int i = 0; i < 7; i++) d[i] = new Bucket();
        Calendar c = Calendar.getInstance();
        for (Offer o : list) {
            c.setTimeInMillis(o.id);
            int idx = (c.get(Calendar.DAY_OF_WEEK) + 5) % 7; // domingo=1 → 6, segunda=2 → 0
            d[idx].add(o, Analyzer.analyze(o, r));
        }
        return d;
    }

    public static Map<String, Bucket> byPlatform(List<Offer> list, Analyzer.Rules r) {
        Map<String, Bucket> m = new LinkedHashMap<>();
        m.put(Offer.UBER, new Bucket());
        m.put(Offer.P99, new Bucket());
        m.put(Offer.INDRIVE, new Bucket());
        for (Offer o : list) {
            Bucket b = m.get(o.platform);
            if (b != null) b.add(o, Analyzer.analyze(o, r));
        }
        return m;
    }

    /** Por categoria (UberX, Comfort, 99Pop...), com o nome da plataforma quando não há categoria. */
    public static Map<String, Bucket> byCategory(List<Offer> list, Analyzer.Rules r) {
        Map<String, Bucket> m = new LinkedHashMap<>();
        for (Offer o : list) {
            String k = o.category != null ? o.category : o.platformLabel() + " (sem categoria)";
            Bucket b = m.get(k);
            if (b == null) { b = new Bucket(); m.put(k, b); }
            b.add(o, Analyzer.analyze(o, r));
        }
        return m;
    }

    /**
     * Melhores faixas de 2 horas pelo R$/km médio das ofertas recebidas.
     * Só considera faixas com pelo menos minOffers ofertas, para não se enganar com uma corrida isolada.
     */
    public static List<Window> bestWindows(Bucket[] hours, int minOffers, int max) {
        List<Window> all = new ArrayList<>();
        for (int s = 0; s < 24; s++) {
            Bucket b = new Bucket();
            for (int k = 0; k < 2; k++) {
                Bucket h = hours[(s + k) % 24];
                b.n += h.n; b.price += h.price; b.km += h.km; b.min += h.min;
                b.green += h.green; b.yellow += h.yellow; b.red += h.red;
                b.accepted += h.accepted; b.acceptedPrice += h.acceptedPrice;
            }
            if (b.n >= minOffers && b.km > 0) all.add(new Window(s, 2, b));
        }
        all.sort((a, b) -> Double.compare(b.stats.rsKm(), a.stats.rsKm()));
        List<Window> out = new ArrayList<>();
        for (Window w : all) {
            boolean overlaps = false;
            for (Window o : out) {
                int d = Math.abs(o.startHour - w.startHour);
                if (Math.min(d, 24 - d) < 2) { overlaps = true; break; }
            }
            if (!overlaps) out.add(w);
            if (out.size() >= max) break;
        }
        return out;
    }
}
