package br.com.corridacerta;

import java.util.Calendar;
import java.util.List;

/** 5.06: contas dos relatórios (melhores horários, sugestões de negociação e de mínimo). Funções puras, testadas na JVM. */
public final class Insights {
    private Insights() {}

    // ---------- melhores horários ----------
    public static final int[][] HOUR_BANDS = {{5, 8}, {8, 11}, {11, 14}, {14, 17}, {17, 20}, {20, 23}, {23, 5}};
    public static String bandLabel(int i) { int[] b = HOUR_BANDS[i]; return String.format(java.util.Locale.ROOT, "%02dh–%02dh", b[0], b[1]); }
    public static int bandOf(int hour) {
        for (int i = 0; i < HOUR_BANDS.length - 1; i++) if (hour >= HOUR_BANDS[i][0] && hour < HOUR_BANDS[i][1]) return i;
        return HOUR_BANDS.length - 1; // 23h às 5h
    }

    /** Por faixa: {ganho em centavos, ms trabalhados (com passageiro + parado esperando), corridas iniciadas}. */
    public static long[][] hours(List<DayTimeline.Day> days) {
        long[][] out = new long[HOUR_BANDS.length][3];
        for (DayTimeline.Day d : days) {
            long prevEnd = 0;
            for (DayTimeline.Ride r : d.rides) {
                long s = Math.max(r.start, prevEnd);
                if (r.end > s) {
                    // ganho dividido pelo tempo da corrida em cada faixa
                    long len = r.end - s;
                    long[] ms = split(s, r.end);
                    for (int i = 0; i < ms.length; i++) if (ms[i] > 0) { out[i][1] += ms[i]; out[i][0] += Math.round(r.cents * (ms[i] / (double) len)); }
                }
                out[bandOf(hourOf(r.start))][2]++;
                prevEnd = Math.max(prevEnd, r.end);
            }
            for (long[] g : d.gaps) {
                if (g[1] - g[0] > DayTimeline.PAUSE_MS) continue; // pausa (carregar, almoço) não conta como trabalho
                long[] ms = split(g[0], g[1]);
                for (int i = 0; i < ms.length; i++) out[i][1] += ms[i];
            }
        }
        return out;
    }
    static int hourOf(long at) { Calendar c = Calendar.getInstance(); c.setTimeInMillis(at); return c.get(Calendar.HOUR_OF_DAY); }
    /** Quanto de [a, b) cai em cada faixa de horário. */
    static long[] split(long a, long b) {
        long[] ms = new long[HOUR_BANDS.length];
        Calendar c = Calendar.getInstance();
        long t = a;
        while (t < b) {
            c.setTimeInMillis(t);
            int h = c.get(Calendar.HOUR_OF_DAY);
            c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0); c.add(Calendar.HOUR_OF_DAY, 1);
            long next = Math.min(b, c.getTimeInMillis());
            if (next <= t) next = t + 60_000L;
            ms[bandOf(h)] += next - t;
            t = next;
        }
        return ms;
    }

    // ---------- sugestão do limite de % da negociação ----------
    /** Faixas de 5%: até +5, +10, +15, +20, +25, +30, +40. */
    public static final int[] RAISE_STEPS = {5, 10, 15, 20, 25, 30, 40};
    /**
     * Limite de % que deu mais dinheiro a mais por negociação (chance de aceitar × aumento médio), olhando faixas com
     * pelo menos 4 pedidos e o total com pelo menos 15. Devolve {limite sugerido, aceitas, pedidos da faixa} ou null.
     * raises[i] = aumento pedido em % e accepted[i] = se o passageiro aceitou.
     */
    public static int[] suggestRaise(int[] raises, boolean[] accepted) {
        if (raises.length < 15) return null;
        int n = RAISE_STEPS.length;
        int[] cnt = new int[n], ok = new int[n]; double[] sum = new double[n];
        for (int i = 0; i < raises.length; i++) {
            int b = n - 1;
            for (int k = 0; k < n; k++) if (raises[i] <= RAISE_STEPS[k]) { b = k; break; }
            cnt[b]++; sum[b] += raises[i]; if (accepted[i]) ok[b]++;
        }
        int best = -1; double bestValue = 0;
        for (int k = 0; k < n; k++) {
            if (cnt[k] < 4 || ok[k] == 0) continue;
            double value = ok[k] / (double) cnt[k] * (sum[k] / cnt[k]);
            if (value > bestValue + 1e-9) { bestValue = value; best = k; }
        }
        return best < 0 ? null : new int[]{RAISE_STEPS[best], ok[best], cnt[best]};
    }

    // ---------- sugestão do valor mínimo ----------
    /**
     * Chegaram muitas ofertas logo abaixo do mínimo (até R$1 abaixo) e quase ninguém aceita pagar o mínimo na negociação?
     * Então baixar R$1 deixaria o app aceitar essas direto. Devolve o mínimo sugerido (centavos) ou -1.
     */
    public static long suggestMin(long min, int arrivedJustBelow, int negotiatedJustBelow, int acceptedJustBelow) {
        if (min <= 600 || arrivedJustBelow < 10 || negotiatedJustBelow < 5) return -1;
        if (acceptedJustBelow / (double) negotiatedJustBelow >= 0.15) return -1;
        return min - 100;
    }
}
