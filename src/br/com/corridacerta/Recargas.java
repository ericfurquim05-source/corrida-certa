package br.com.corridacerta;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/** 5.101 (Eric, 04/12 20:39): o que foi gasto de verdade nas recargas do carro, para comparar com a energia estimada
 *  pelos km (Finanças usa R$/kWh × km/kWh). Fica em recargas.json (entra na cópia de segurança). */
public final class Recargas {
    static final String FILE = "recargas.json";
    /** Bateria do BYD Dolphin Mini (kWh), para estimar kWh pela % quando não tiver o kWh da nota. */
    public static final double BATTERY_KWH = 38.0;
    final File file; public JSONObject data;

    public Recargas(File dir) {
        file = new File(dir, FILE);
        try { data = file.exists() ? new JSONObject(new String(java.nio.file.Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8)) : null; } catch (Throwable t) { data = null; }
        if (data == null) { data = new JSONObject(); try { data.put("charges", new JSONArray()); } catch (Exception ignored) { } }
        try { if (importEric20261204()) save(); } catch (Throwable ignored) { }
        try { if (importEric20261217()) save(); } catch (Throwable ignored) { }
    }

    /** Extrato da carteira de recarga que o Eric mandou em 04/12 (cargas de 1 a 4/12). Uma vez só. */
    boolean importEric20261204() throws Exception {
        if(Novo.sim||data.optBoolean("import_eric_20261204"))return false;
        Object[][] rows = {{"2026-12-01", 4910}, {"2026-12-01", 1381}, {"2026-12-01", 2833}, {"2026-12-02", 2134}, {"2026-12-02", 4285},
                {"2026-12-03", 2916}, {"2026-12-03", 2844}, {"2026-12-04", 4424}};
        JSONArray c = charges(); int i = 0;
        for (Object[] r : rows) {
            String day = (String) r[0]; boolean dup = false;
            for (int k = 0; k < c.length(); k++) { JSONObject o = c.optJSONObject(k); if (o != null && day.equals(o.optString("day")) && o.optLong("cents") == ((Integer) r[1])) dup = true; }
            if (!dup) c.put(new JSONObject().put("at", noon(day) + (i++)).put("day", day).put("cents", (int) (Integer) r[1]).put("where", "extrato da carteira (importado)"));
        }
        data.put("charges", sorted(c)).put("import_eric_20261204", true);
        return true;
    }
    /** 5.221 (Eric, 17/12 14:11): extrato da carteira de 12 a 16/12 (prints) e a carga de hoje (R$20 no rápido de 75 kW a R$2,19/kWh). Uma vez só; não repete valor igual no mesmo dia. */
    boolean importEric20261217() throws Exception {
        if(Novo.sim||data.optBoolean("import_eric_20261217"))return false;
        Object[][] rows = {{"2026-12-12", 1830}, {"2026-12-12", 5715}, {"2026-12-12", 401}, {"2026-12-13", 4856}, {"2026-12-13", 2919}, {"2026-12-14", 2870},
                {"2026-12-15", 2527}, {"2026-12-15", 3803}, {"2026-12-15", 5389}, {"2026-12-16", 4902}, {"2026-12-17", 2000}};
        JSONArray c = charges(); int i = 0;
        for (Object[] r : rows) {
            String day = (String) r[0]; boolean dup = false;
            for (int k = 0; k < c.length(); k++) { JSONObject o = c.optJSONObject(k); if (o != null && day.equals(o.optString("day")) && o.optLong("cents") == ((Integer) r[1])) dup = true; }
            if (!dup) { JSONObject o = new JSONObject().put("at", noon(day) + (i++)).put("day", day).put("cents", (int) (Integer) r[1]).put("where", "extrato da carteira (importado 17/12)");
                if ("2026-12-17".equals(day)) o.put("where", "rápido 75 kW (R$2,19/kWh)").put("kwh", Math.round(2000 / 219.0 * 10) / 10.0); c.put(o); }
        }
        data.put("charges", sorted(c)).put("import_eric_20261217", true);
        return true;
    }
    public static long noon(String day) { try { java.util.Calendar k = java.util.Calendar.getInstance(); String[] p = day.split("-"); k.set(Integer.parseInt(p[0]), Integer.parseInt(p[1]) - 1, Integer.parseInt(p[2]), 12, 0, 0); k.set(java.util.Calendar.MILLISECOND, 0); return k.getTimeInMillis(); } catch (Exception e) { return 0; } }

    public JSONArray charges() { return data.optJSONArray("charges"); }

    public synchronized void save() throws Exception {
        File tmp = new File(file.getPath() + ".tmp");
        java.nio.file.Files.write(tmp.toPath(), data.toString().getBytes(StandardCharsets.UTF_8));
        if (!tmp.renameTo(file)) { java.nio.file.Files.copy(tmp.toPath(), file.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING); tmp.delete(); }
    }

    /** kWh: o informado, senão pela % (de → até) × bateria; NaN se não der. */
    public static double kwh(JSONObject o) {
        double k = o.optDouble("kwh", Double.NaN); if (!Double.isNaN(k) && k > 0) return k;
        int a = o.optInt("from_pct", -1), b = o.optInt("to_pct", -1);
        return a >= 0 && b > a ? (b - a) / 100.0 * Bateria.capacidade(o.optString("day")) : Double.NaN;
    }

    public synchronized void add(String day, long cents, double kwh, int fromPct, int toPct, String where, long at) throws Exception {
        if (cents <= 0) throw new IllegalArgumentException("Diga quanto pagou");
        JSONObject o = new JSONObject().put("at", at).put("day", day).put("cents", cents);
        if (kwh > 0) o.put("kwh", kwh);
        if (fromPct >= 0 && toPct > fromPct && toPct <= 100) o.put("from_pct", fromPct).put("to_pct", toPct);
        if (where != null && !where.trim().isEmpty()) o.put("where", where.trim());
        charges().put(o); data.put("charges", sorted(charges())); save();
    }

    /** 5.239: já tem recarga lançada depois dessa hora? */
    public boolean depoisDe(long at) { JSONArray c = charges(); for (int i = 0; i < c.length(); i++) { JSONObject o = c.optJSONObject(i); if (o != null && o.optLong("at") > at) return true; } return false; }
    public synchronized void remove(long at) throws Exception { JSONArray c = charges(); for (int i = c.length() - 1; i >= 0; i--) if (c.optJSONObject(i) != null && c.optJSONObject(i).optLong("at") == at) c.remove(i); save(); }
    public synchronized String undoLast() throws Exception {
        JSONArray c = charges(); if (c.length() == 0) return null;
        int best = 0; for (int i = 1; i < c.length(); i++) if (c.getJSONObject(i).optLong("at") > c.getJSONObject(best).optLong("at")) best = i;
        JSONObject o = c.getJSONObject(best); c.remove(best); save();
        return o.optString("day") + " " + money(o.optLong("cents"));
    }

    public static final class Sum { public long cents, centsWithKwh; public int count; public double kwh; }

    /** Pura (testável): soma as recargas com dia entre from e to. */
    public static Sum sum(JSONObject data, String from, String to) {
        Sum s = new Sum(); JSONArray c = data.optJSONArray("charges"); if (c == null) return s;
        for (int i = 0; i < c.length(); i++) { JSONObject o = c.optJSONObject(i); if (o == null) continue; String d = o.optString("day");
            if (d.compareTo(from) < 0 || d.compareTo(to) > 0) continue;
            s.cents += o.optLong("cents"); s.count++; double k = kwh(o); if (!Double.isNaN(k)) { s.kwh += k; s.centsWithKwh += o.optLong("cents"); } }
        return s;
    }

    public static List<JSONObject> recent(JSONObject data, String from, String to, int max) {
        List<JSONObject> all = new ArrayList<>(); JSONArray c = data.optJSONArray("charges");
        if (c != null) for (int i = 0; i < c.length(); i++) { JSONObject o = c.optJSONObject(i); if (o != null && o.optString("day").compareTo(from) >= 0 && o.optString("day").compareTo(to) <= 0) all.add(o); }
        java.util.Collections.sort(all, (x, y) -> Long.compare(y.optLong("at"), x.optLong("at")));
        return all.size() > max ? all.subList(0, max) : all;
    }

    static JSONArray sorted(JSONArray a) {
        List<JSONObject> l = new ArrayList<>(); for (int i = 0; i < a.length(); i++) { JSONObject o = a.optJSONObject(i); if (o != null) l.add(o); }
        java.util.Collections.sort(l, (x, y) -> Long.compare(x.optLong("at"), y.optLong("at")));
        JSONArray out = new JSONArray(); for (JSONObject o : l) out.put(o); return out;
    }
    static String money(long c) { return "R$" + String.format(java.util.Locale.ROOT, "%.2f", c / 100.0).replace('.', ','); }
}
