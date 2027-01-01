package br.com.corridacerta;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 5.216 (Eric, 17/12 06:08: "bota um inDrive pra mim também; hoje fiz uma corridinha pelo inDrive de 20 pila, uns 6 km"):
 * corridas do inDrive lançadas à mão (valor e km). Entram no ganho do dia, no lucro e no "pagar o carro", como o BlaBlaCar.
 * Arquivo indrive.json na pasta do app.
 */
public final class InDrive {
    private InDrive() { }
    public static final String FILE = "indrive.json";

    public static synchronized JSONObject load(File dir) {
        try { File f = new File(dir, FILE); if (!f.exists()) return new JSONObject().put("rides", new JSONArray());
            JSONObject o = new JSONObject(new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8)); if (!o.has("rides")) o.put("rides", new JSONArray()); return o;
        } catch (Throwable t) { try { return new JSONObject().put("rides", new JSONArray()); } catch (Throwable e) { throw new RuntimeException(e); } }
    }
    private static void save(File dir, JSONObject o) throws Exception {
        File f = new File(dir, FILE), tmp = new File(dir, FILE + ".tmp");
        Files.write(tmp.toPath(), o.toString().getBytes(StandardCharsets.UTF_8));
        if (!tmp.renameTo(f)) { Files.write(f.toPath(), o.toString().getBytes(StandardCharsets.UTF_8)); tmp.delete(); }
    }
    /** km = busca + viagem (0 se não souber). */
    public static synchronized JSONObject add(File dir, String day, long cents, double km, long now) throws Exception {
        if (cents <= 0 || cents > 100_000) throw new IllegalArgumentException("Valor inválido");
        if (km < 0 || km > 500) throw new IllegalArgumentException("Km inválido");
        JSONObject o = load(dir);
        JSONObject t = new JSONObject().put("id", Long.toString(now, 36)).put("day", day).put("at", now).put("cents", cents).put("km", km);
        o.getJSONArray("rides").put(t); save(dir, o); return t;
    }
    public static synchronized boolean remove(File dir, String id) throws Exception {
        JSONObject o = load(dir); JSONArray a = o.getJSONArray("rides"), b = new JSONArray(); boolean hit = false;
        for (int i = 0; i < a.length(); i++) { JSONObject t = a.getJSONObject(i); if (id.equals(t.optString("id"))) hit = true; else b.put(t); }
        if (hit) { o.put("rides", b); save(dir, o); } return hit;
    }
    public static JSONArray day(File dir, String day) {
        JSONArray a = load(dir).optJSONArray("rides"), out = new JSONArray(); if (a == null) return out;
        for (int i = 0; i < a.length(); i++) { JSONObject t = a.optJSONObject(i); if (t != null && day.equals(t.optString("day"))) out.put(t); }
        return out;
    }
    public static long dayCents(File dir, String day) { return rangeCents(dir, day, day); }
    public static long rangeCents(File dir, String from, String to) { long[] r = range(dir, from, to); return r[0]; }
    /** {centavos, corridas, km (x10)} de um período (dias "aaaa-mm-dd", inclusive). */
    public static long[] range(File dir, String from, String to) {
        JSONArray a = load(dir).optJSONArray("rides"); long s = 0, n = 0, k = 0; if (a == null) return new long[]{0, 0, 0};
        for (int i = 0; i < a.length(); i++) { JSONObject t = a.optJSONObject(i); if (t == null) continue; String d = t.optString("day"); if (d.compareTo(from) >= 0 && d.compareTo(to) <= 0) { s += t.optLong("cents"); n++; k += Math.round(t.optDouble("km", 0) * 10); } }
        return new long[]{s, n, k};
    }
    /** 5.221 (Eric, 17/12 14:11: "coloca mais R$13 que eu fiz no inDrive"). Lança uma vez. */
    public static synchronized boolean seed20261217b(File dir, long now) {
        try { JSONObject o = load(dir); if(Novo.sim||o.optBoolean("seed_20261217b"))return false; o.put("seed_20261217b", true);
            if ("2026-12-17".equals(Rota77Ledger.day(now))) o.getJSONArray("rides").put(new JSONObject().put("id", "seed1217b").put("day", "2026-12-17").put("at", now).put("cents", 1300).put("km", 0.0));
            save(dir, o); return true; } catch (Throwable t) { return false; }
    }
    /** A corrida que ele contou (17/12): R$20, uns 6 km. Lança uma vez. */
    public static synchronized boolean seed20261217(File dir, long now) {
        try { JSONObject o = load(dir); if(Novo.sim||o.optBoolean("seed_20261217"))return false; o.put("seed_20261217", true);
            if ("2026-12-17".equals(Rota77Ledger.day(now))) o.getJSONArray("rides").put(new JSONObject().put("id", "seed1217").put("day", "2026-12-17").put("at", now).put("cents", 2000).put("km", 6.0));
            save(dir, o); return true; } catch (Throwable t) { return false; }
    }
}
