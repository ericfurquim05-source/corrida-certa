package br.com.corridacerta;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 5.198 (Eric, 13/12 11:13: "faz uma nova aba de ganhos pra mim, que é o BlaBlaCar... pra gente lançar todo dia"):
 * viagens do BlaBlaCar (subida e descida Lajeado ⇄ Bento) lançadas à mão. Entram no ganho do dia, no lucro, no R$/km
 * e no "pagar o carro". Arquivo blablacar.json na pasta do app.
 */
public final class BlaBla {
    private BlaBla() { }
    public static final String FILE = "blablacar.json";

    public static synchronized JSONObject load(File dir) {
        try { File f = new File(dir, FILE); if (!f.exists()) return new JSONObject().put("trips", new JSONArray());
            JSONObject o = new JSONObject(new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8)); if (!o.has("trips")) o.put("trips", new JSONArray()); return o;
        } catch (Throwable t) { try { return new JSONObject().put("trips", new JSONArray()); } catch (Throwable e) { throw new RuntimeException(e); } }
    }
    private static void save(File dir, JSONObject o) throws Exception {
        File f = new File(dir, FILE), tmp = new File(dir, FILE + ".tmp");
        Files.write(tmp.toPath(), o.toString().getBytes(StandardCharsets.UTF_8));
        if (!tmp.renameTo(f)) { Files.write(f.toPath(), o.toString().getBytes(StandardCharsets.UTF_8)); tmp.delete(); }
    }
    /** ida = subindo (Lajeado → Bento), senão descendo. */
    public static synchronized JSONObject add(File dir, String day, long cents, int pax, boolean ida, long now) throws Exception {
        if (cents <= 0) throw new IllegalArgumentException("Valor inválido");
        if (pax < 1 || pax > 4) throw new IllegalArgumentException("Passageiros: de 1 a 4");
        JSONObject o = load(dir);
        JSONObject t = new JSONObject().put("id", Long.toString(now, 36)).put("day", day).put("at", now).put("cents", cents).put("pax", pax).put("dir", ida ? "ida" : "volta");
        o.getJSONArray("trips").put(t); save(dir, o); return t;
    }
    /** 5.199 (Eric, 13/12 17:35: "tem que ter ganhos e também custos... o pedágio, R$6,30 pra ir, R$6,30 pra voltar"): custo da viagem. */
    public static synchronized JSONObject addCost(File dir, String day, long cents, String note, long now) throws Exception {
        if (cents <= 0) throw new IllegalArgumentException("Valor inválido");
        JSONObject o = load(dir);
        JSONObject t = new JSONObject().put("id", Long.toString(now, 36)).put("day", day).put("at", now).put("cents", cents).put("kind", "custo").put("note", note == null || note.trim().isEmpty() ? "Pedágio" : note.trim());
        o.getJSONArray("trips").put(t); save(dir, o); return t;
    }
    public static boolean isCost(JSONObject t) { return "custo".equals(t.optString("kind")); }
    public static synchronized boolean remove(File dir, String id) throws Exception {
        JSONObject o = load(dir); JSONArray a = o.getJSONArray("trips"), b = new JSONArray(); boolean hit = false;
        for (int i = 0; i < a.length(); i++) { JSONObject t = a.getJSONObject(i); if (id.equals(t.optString("id"))) hit = true; else b.put(t); }
        if (hit) { o.put("trips", b); save(dir, o); } return hit;
    }
    public static JSONArray day(File dir, String day) {
        JSONArray a = load(dir).optJSONArray("trips"), out = new JSONArray(); if (a == null) return out;
        for (int i = 0; i < a.length(); i++) { JSONObject t = a.optJSONObject(i); if (t != null && day.equals(t.optString("day"))) out.put(t); }
        return out;
    }
    public static long dayCents(File dir, String day) { JSONArray a = day(dir, day); long s = 0; for (int i = 0; i < a.length(); i++) if (!isCost(a.optJSONObject(i))) s += a.optJSONObject(i).optLong("cents"); return s; }
    public static long dayCostCents(File dir, String day) { JSONArray a = day(dir, day); long s = 0; for (int i = 0; i < a.length(); i++) if (isCost(a.optJSONObject(i))) s += a.optJSONObject(i).optLong("cents"); return s; }
    /** Soma de um período (dias "aaaa-mm-dd", inclusive). */
    public static long rangeCents(File dir, String from, String to) {
        JSONArray a = load(dir).optJSONArray("trips"); long s = 0; if (a == null) return 0;
        for (int i = 0; i < a.length(); i++) { JSONObject t = a.optJSONObject(i); if (t == null) continue; String d = t.optString("day"); if (d.compareTo(from) >= 0 && d.compareTo(to) <= 0 && !isCost(t)) s += t.optLong("cents"); }
        return s;
    }
    public static long rangeCostCents(File dir, String from, String to) {
        JSONArray a = load(dir).optJSONArray("trips"); long s = 0; if (a == null) return 0;
        for (int i = 0; i < a.length(); i++) { JSONObject t = a.optJSONObject(i); if (t == null) continue; String d = t.optString("day"); if (d.compareTo(from) >= 0 && d.compareTo(to) <= 0 && isCost(t)) s += t.optLong("cents"); }
        return s;
    }
    public static int rangeTrips(File dir, String from, String to) {
        JSONArray a = load(dir).optJSONArray("trips"); int n = 0; if (a == null) return 0;
        for (int i = 0; i < a.length(); i++) { JSONObject t = a.optJSONObject(i); if (t == null) continue; String d = t.optString("day"); if (d.compareTo(from) >= 0 && d.compareTo(to) <= 0 && !isCost(t)) n++; }
        return n;
    }
}
