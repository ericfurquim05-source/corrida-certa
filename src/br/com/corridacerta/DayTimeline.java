package br.com.corridacerta;

import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 4.89: linha do dia — corridas concluídas (Rota 77 + 99) com o tempo parado entre elas.
 * Parada maior que {@link #PAUSE_MS} conta como pausa (carregar, almoço, filho), não como tempo parado esperando corrida.
 */
public final class DayTimeline {
    private DayTimeline() {}
    public static final long PAUSE_MS = 45 * 60_000L;

    public static final class Ride {
        public final String platform; public final long start, end, cents;
        Ride(String platform, long start, long end, long cents) { this.platform = platform; this.start = start; this.end = end; this.cents = cents; }
    }

    public static final class Day {
        public final List<Ride> rides = new ArrayList<>();
        public final List<long[]> gaps = new ArrayList<>(); // {fim da anterior, início da próxima}
        public long busyMs, idleMs, pauseMs, incomeCents, firstStart, lastEnd;
        /** R$/hora do tempo trabalhado (com passageiro + parado esperando; sem as pausas). */
        public double perHour() { long w = busyMs + idleMs; return w <= 0 ? Double.NaN : incomeCents / 100.0 / (w / 3_600_000.0); }
    }

    static long end(JSONObject o) { return Math.max(o.optLong("finished_at"), o.optLong("completed_at")); }
    static long start(JSONObject o, long end) {
        long s = o.optLong("confirmed_at");
        if (s <= 0 || s >= end || end - s > 3 * 3_600_000L) s = o.optLong("trip_seen_at");
        if (s <= 0 || s >= end || end - s > 3 * 3_600_000L) s = end - 12 * 60_000L; // sem início visto: ~12 min de corrida
        return s;
    }

    /** Monta o dia [dayStart, dayStart+24h) a partir do snapshot juntado (Rota 77 + 99). */
    public static Day build(JSONObject merged, long dayStart) {
        Day d = new Day();
        JSONArray a = merged == null ? null : merged.optJSONArray("offers");
        if (a == null) return d;
        List<Ride> all = new ArrayList<>();
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i); if (o == null) continue;
            String st = o.optString("state");
            // 5.12: corrida do Rota 77 que terminou com a avaliação vista fica "finalizada" (antes ficava de fora e o tempo trabalhado saía minúsculo)
            if (!st.startsWith("conclu") && !"finalizada".equals(st)) continue;
            long e = end(o); if (e < dayStart || e >= dayStart + 86_400_000L) continue;
            long cents = o.has("paid_cents") ? o.optLong("paid_cents") : o.optLong("price_cents");
            if (cents <= 0) continue;
            all.add(new Ride(o.optString("platform", "rota77"), start(o, e), e, cents));
        }
        all.sort((x, y) -> Long.compare(x.end, y.end));
        // a mesma corrida gravada duas vezes (mesmo valor, fim a menos de 2 min) entra uma vez só
        for (Ride r : all) {
            boolean dup = false;
            for (Ride k : d.rides) if (k.cents == r.cents && Math.abs(k.end - r.end) < 120_000L) { dup = true; break; }
            if (!dup) d.rides.add(r);
        }
        long prevEnd = 0;
        for (Ride r : d.rides) {
            long s = Math.max(r.start, prevEnd);
            d.busyMs += Math.max(0, r.end - s);
            d.incomeCents += r.cents;
            if (prevEnd > 0 && s > prevEnd) {
                long g = s - prevEnd;
                if (g > PAUSE_MS) d.pauseMs += g; else d.idleMs += g;
                d.gaps.add(new long[]{prevEnd, s});
            }
            if (d.firstStart == 0) d.firstStart = s;
            prevEnd = Math.max(prevEnd, r.end);
        }
        d.lastEnd = prevEnd;
        return d;
    }
}
