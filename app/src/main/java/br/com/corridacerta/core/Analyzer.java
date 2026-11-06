package br.com.corridacerta.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Calcula R$/km, R$/hora, lucro e o semáforo (verde / amarelo / vermelho) de uma oferta. */
public final class Analyzer {

    public static final int UNKNOWN = -1, RED = 0, YELLOW = 1, GREEN = 2;

    /** Faixas definidas pelo motorista. Os valores padrão podem ser trocados em Ajustes. */
    public static final class Rules {
        public double kmGreen = 1.90, kmYellow = 1.60;        // R$/km (amarelo = mínimo para aceitar)
        public double hourGreen = 40, hourYellow = 30;        // R$/hora
        public double ratingGreen = 4.85, ratingYellow = 4.70;
        public double minPrice = 6.00;                        // abaixo disso: vermelho
        public double maxPickupKm = 5.0;                      // busca mais longe: vermelho (0 = desligado)
        public double maxTripKm = 0;                          // viagem mais longa: amarelo (0 = desligado)
        public double costPerKm = 0.47;                       // custo de cada km da corrida (gasolina); o aluguel entra na meta do dia
        public boolean stopIsYellow = true, newPaxIsYellow = true, cashIsYellow = false;
        /** Só verde (aceita) ou vermelho (recusa): o amarelo vira verde, porque passou do mínimo. */
        public boolean binary = true;
        /** Já passou da franquia de km da semana: cada km custa também o excedente. */
        public boolean overFranchise;
        /** Corrida pequena (abaixo deste valor) só vale se pagar bem por km. */
        public double smallRidePrice = 10.00, smallRideMinKm = 1.80;
        /** Corrida maior (a partir deste valor) aceita R$/km um pouco menor. */
        public double bigRidePrice = 12.00, bigRideMinKm = 1.50;
    }

    public static final class Result {
        public double rsKm, rsHour, profit, profitPct;
        public int levelKm, levelHour, levelRating, verdict;
        public final List<String> reasons = new ArrayList<>();

        public String verdictLabel() {
            return verdict == GREEN ? "ACEITA" : verdict == YELLOW ? "ANALISA" : "RECUSA";
        }
    }

    public static Result analyze(Offer o, Rules r) {
        Result res = new Result();
        double km = o.totalKm(), min = o.totalMin();
        res.rsKm = km > 0 ? o.price / km : Double.NaN;
        res.rsHour = min > 0 ? o.price / (min / 60.0) : Double.NaN;
        res.profit = o.price - r.costPerKm * km;
        res.profitPct = o.price > 0 ? res.profit / o.price : 0;

        // corrida maior: o mínimo de R$/km cai (ex.: a partir de R$ 12 aceita R$ 1,50/km)
        double kmMin = r.kmYellow;
        if (r.bigRidePrice > 0 && o.price >= r.bigRidePrice && !r.overFranchise) kmMin = Math.min(kmMin, r.bigRideMinKm);
        res.levelKm = level(res.rsKm, Math.max(r.kmGreen, kmMin), kmMin);
        res.levelHour = level(res.rsHour, r.hourGreen, r.hourYellow);
        res.levelRating = level(o.rating, r.ratingGreen, r.ratingYellow);

        int v = GREEN;
        v = worst(v, res.levelKm);
        v = worst(v, res.levelHour);
        v = worst(v, res.levelRating);
        if (res.levelKm == RED) res.reasons.add("R$/km baixo");
        if (res.levelHour == RED) res.reasons.add("R$/hora baixo");
        if (res.levelRating == RED) res.reasons.add("Nota baixa");

        if (o.price < r.minPrice) { v = RED; res.reasons.add("Abaixo do valor mínimo"); }
        else if (r.smallRidePrice > 0 && o.price < r.smallRidePrice && !Double.isNaN(res.rsKm) && res.rsKm < r.smallRideMinKm) {
            v = RED;
            res.reasons.add("Corrida pequena abaixo de R$ " + dec(r.smallRideMinKm, 2) + "/km");
        }
        if (r.maxPickupKm > 0 && o.pickupKm > r.maxPickupKm) {
            v = RED; res.reasons.add(String.format(Locale.ROOT, "Busca longe (%.1f km)", o.pickupKm).replace('.', ','));
        }
        if (r.maxTripKm > 0 && o.tripKm > r.maxTripKm) { v = worst(v, YELLOW); res.reasons.add("Viagem longa"); }
        if (o.hasStop) { if (r.stopIsYellow) v = worst(v, YELLOW); res.reasons.add("Tem parada"); }
        if (o.newPassenger) { if (r.newPaxIsYellow) v = worst(v, YELLOW); res.reasons.add("Passageiro novo"); }
        if (o.cash) { if (r.cashIsYellow) v = worst(v, YELLOW); res.reasons.add("Pagamento em dinheiro"); }
        if (o.marketPickup) res.reasons.add("Embarque em mercado");
        if (o.partial) res.reasons.add("Leitura incompleta (sem a busca): confira");
        if (o.kmCorrected) res.reasons.add("km conferidos pelo R$/km do app");
        if (r.overFranchise) res.reasons.add("Passou da franquia de km");
        if (o.partial && v == GREEN) v = YELLOW;          // sem a busca, a conta pode estar errada
        if (r.binary && v == YELLOW && !o.partial) v = GREEN;
        res.verdict = v;
        return res;
    }

    public static int level(double value, double green, double yellow) {
        if (Double.isNaN(value)) return UNKNOWN;
        if (value >= green) return GREEN;
        if (value >= yellow) return YELLOW;
        return RED;
    }

    private static int worst(int a, int b) {
        if (b == UNKNOWN) return a;
        return Math.min(a, b);
    }

    // ---------- Formatação pt-BR ----------
    public static String money(double v) {
        if (Double.isNaN(v)) return "–";
        return String.format(Locale.forLanguageTag("pt-BR"), "%,.2f", v);
    }

    public static String dec(double v, int places) {
        if (Double.isNaN(v)) return "–";
        return String.format(Locale.forLanguageTag("pt-BR"), "%." + places + "f", v);
    }

    public static String duration(double minutes) {
        int m = (int) Math.round(minutes);
        if (m < 60) return m + " min";
        return (m / 60) + "h" + String.format(Locale.ROOT, "%02d", m % 60) + "m";
    }
}
