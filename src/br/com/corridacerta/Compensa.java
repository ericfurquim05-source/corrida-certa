package br.com.corridacerta;

import android.content.Context;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

/** 5.90 (Eric, 03/12 09:33): contador de compensação. Cada corrida do dia entra no saldo como valor − km rodado × meta (R$2,00/km).
 *  Corrida grande abaixo da meta deixa o saldo negativo; o contador mostra quantas corridinhas a R$2,50/km (≈4 km, +R$2 cada) faltam
 *  para voltar à média, e quantas já foram feitas ("1 de 4"). */
public final class Compensa {
    private Compensa() { }
    /** 5.105: acima disso o contador mostra quanto falta em reais em vez de corridinhas. */
    public static final int MANY = 12;
    public static final long TARGET_CENTS = 210, SMALL_RATE_CENTS = 250; public static final double SMALL_KM = 4.0; // 5.91: meta R$2,10/km
    private static final Pattern KM = Pattern.compile("\\((\\d+(?:[.,]\\d+)?)\\s*(km|m)\\)");

    /** Resultado: saldo em centavos, corridinhas que faltam, total do episódio (para "x de N"), corridas contadas. */
    public static final class Result { public long saldoCents; public int faltam, total, rides; public double km; public long incomeCents;
        public int feitas() { return Math.max(0, total - faltam); }
        public String line() {
            if (rides == 0) return "Compensação: nenhuma corrida hoje ainda";
            String media = km > 0 ? " • média do dia R$" + String.format(java.util.Locale.ROOT, "%.2f", incomeCents / 100.0 / km).replace('.', ',') + "/km" : "";
            if (faltam <= 0) return "Compensação em dia ✓ (+" + money(saldoCents) + ")" + media;
            if (faltam > MANY) return "Média abaixo de R$2,10/km: faltam " + money(-saldoCents) + " no dia" + media; // 5.105: "48 de 82 corridinhas" não ajudava
            return "Compensação: " + feitas() + " de " + total + " corridinhas (faltam " + faltam + " a R$2,50/km)" + media;
        }
    }
    static String money(long c) { return "R$" + String.format(java.util.Locale.ROOT, "%.2f", Math.abs(c) / 100.0).replace('.', ','); }
    static long creditPerSmall() { return Math.round(SMALL_KM * (SMALL_RATE_CENTS - TARGET_CENTS)); }

    /** km rodado (busca + viagem) de uma corrida registrada; -1 se não der para saber. */
    static double km(JSONObject o) {
        double t = o.optDouble("total_km", Double.NaN); if (!Double.isNaN(t) && t > 0) return t;
        Matcher m = KM.matcher(o.optString("fingerprint")); double sum = 0; int n = 0;
        while (m.find() && n < 2) { double v = Double.parseDouble(m.group(1).replace(',', '.')); if ("m".equals(m.group(2))) v /= 1000; sum += v; n++; }
        if (n == 2) return sum;
        long p = o.optLong("price_cents", -1), r = o.optLong("rate_cents", -1); if (p > 0 && r > 0) return p / (double) r;
        return -1;
    }

    /** Pura (testável): corridas terminadas desde 'start' em ordem. */
    public static Result compute(JSONArray offers, long start) {
        List<long[]> rides = new ArrayList<>(); List<Double> kms = new ArrayList<>();
        if (offers != null) for (int i = 0; i < offers.length(); i++) { JSONObject o = offers.optJSONObject(i); if (o == null) continue;
            String st = o.optString("state"); long fin = Math.max(o.optLong("finished_at"), o.optLong("completed_at"));
            if (!("finalizada".equals(st) || "concluída".equals(st)) || fin < start) continue;
            long cents = o.has("paid_cents") ? o.optLong("paid_cents") : o.optLong("price_cents"); double k = km(o); if (cents <= 0 || k <= 0) continue;
            rides.add(new long[]{fin, cents, Math.round(k * 1000)}); }
        Collections.sort(rides, (a, b) -> Long.compare(a[0], b[0]));
        Result r = new Result(); long credit = creditPerSmall(); int episodeMax = 0;
        for (long[] x : rides) {
            double k = x[2] / 1000.0; r.rides++; r.km += k; r.incomeCents += x[1];
            r.saldoCents += x[1] - Math.round(k * TARGET_CENTS);
            int need = r.saldoCents < 0 ? (int) Math.ceil(-r.saldoCents / (double) credit) : 0;
            if (need == 0) episodeMax = 0; else episodeMax = Math.max(episodeMax, need);
            r.faltam = need; r.total = episodeMax;
        }
        return r;
    }

    private static Result cache; private static long cacheAt;
    /** Para o cartão da oferta: recalcula no máximo a cada 30 s. */
    /** 5.116: na thread da tela nunca calcula (travava o A17): devolve o último resultado e calcula em segundo plano. */
    private static final java.util.concurrent.ExecutorService BG = java.util.concurrent.Executors.newSingleThreadExecutor();
    private static volatile boolean computing;
    static boolean onMain() { try { return android.os.Looper.myLooper() == android.os.Looper.getMainLooper(); } catch (Throwable t) { return false; } }
    public static synchronized Result cached(Context c) {
        long now = System.currentTimeMillis();
        if (cache == null || now - cacheAt > 30_000L) {
            if (onMain()) { refreshAsync(c); return cache; }
            cache = today(c); cacheAt = now;
        }
        return cache;
    }
    static void refreshAsync(Context c) {
        if (computing || c == null) return; computing = true;
        final Context app = c.getApplicationContext() != null ? c.getApplicationContext() : c;
        try { BG.execute(() -> { try { Result r = today(app); synchronized (Compensa.class) { cache = r; cacheAt = System.currentTimeMillis(); } BubbleFace.refresh(); } catch (Throwable ignored) { } finally { computing = false; } }); }
        catch (Throwable t) { computing = false; }
    }
    public static void invalidate() { cacheAt = 0; }
    /** Pura: ajusta o resultado para o total do dia (ganho e km rodado). */
    public static void dayTotals(Result r, long incomeCents, double km) {
        r.incomeCents = incomeCents; r.km = km; if (r.rides == 0) r.rides = 1;
        r.saldoCents = incomeCents - Math.round(km * TARGET_CENTS);
        r.faltam = r.saldoCents < 0 ? (int) Math.ceil(-r.saldoCents / (double) creditPerSmall()) : 0;
        r.total = r.faltam == 0 ? 0 : Math.max(r.faltam, r.total);
    }
    /** Pura: total do episódio ("de N"). */
    public static int episode(int prev, int faltam) { return faltam <= 0 ? 0 : Math.max(prev, faltam); }
    public static Result today(Context c) {
        try {
            long now = System.currentTimeMillis(); java.util.Calendar k = java.util.Calendar.getInstance(); k.setTimeInMillis(now);
            k.set(java.util.Calendar.HOUR_OF_DAY, 0); k.set(java.util.Calendar.MINUTE, 0); k.set(java.util.Calendar.SECOND, 0); k.set(java.util.Calendar.MILLISECOND, 0);
            JSONObject all = Receipt99.merge(c.getFilesDir(), Rota77App.ledger(c).snapshotRecent(k.getTimeInMillis() - 36 * 3600_000L)); // 5.116: só o recente
            // 5.92: corrida da 99 salva sem km (recibo sem a viagem acompanhada): usa busca + viagem da oferta aceita/negociada antes dela
            JSONArray a = all.optJSONArray("offers"); long prev99 = 0; List<JSONObject> r99 = new ArrayList<>();
            if (a != null) for (int i = 0; i < a.length(); i++) { JSONObject o = a.optJSONObject(i); if (o != null && "99".equals(o.optString("platform")) && "concluída".equals(o.optString("state"))) r99.add(o); }
            Collections.sort(r99, (x, y) -> Long.compare(x.optLong("finished_at"), y.optLong("finished_at")));
            for (JSONObject o : r99) { long fin = o.optLong("finished_at"); if (!(o.optDouble("total_km", 0) > 0)) { double[] kk = Receipt99.kmFromLog(c.getFilesDir(), fin, prev99); if (kk != null && kk[1] > 0) o.put("total_km", kk[1]); } prev99 = fin; }
            Result r = compute(all.optJSONArray("offers"), k.getTimeInMillis());
            // 5.93 (Eric, 03/12 10:27): o saldo usa o MESMO número do topo do painel: ganho do dia ÷ km rodado do dia (inclui km vazio).
            // Antes contava só corridas com km lido e dizia "faltam 2" com a média do dia em R$2,14.
            long inc = 0; double km = 0;
            try { String day = Rota77Ledger.day(now); JSONObject sm = EarningsSummary.range(new Rota77Finance(c.getFilesDir(), now, Rota77App.fee(c)), Rota77App.ledger(c), day, day, day);
                inc = sm.optLong("income_cents"); km = sm.optDouble("km", 0); } catch (Throwable ignored) { }
            // 5.94 (Eric, 03/12 17:14): o km do resumo ficava parado no hodômetro do fim do turno (92 km com 136 rodados); usa o km ao vivo
            // (GPS + hodômetro, o mesmo do modo carro) e o ganho ao vivo, recalculados a cada 15 s
            try { Negocia99.load(c); if (Negocia99.carIncomeCents > 0) inc = Negocia99.carIncomeCents; km = Math.max(km, Negocia99.kmTodayUsed); } catch (Throwable ignored) { }
            if (km > 0 && inc > 0) dayTotals(r, inc, km);
            // 5.94: "x de N": N = quantas faltavam quando o saldo ficou negativo (sobe se piorar), guardado no dia; zera quando fica em dia
            try { android.content.SharedPreferences p = Store.prefs(c); String key = "comp_ep_" + Rota77Ledger.day(now); int ep = episode(p.getInt(key, 0), r.faltam);
                if (ep != p.getInt(key, 0)) p.edit().putInt(key, ep).apply(); r.total = ep; } catch (Throwable ignored) { }
            return r;
        } catch (Throwable t) { return new Result(); }
    }
}
