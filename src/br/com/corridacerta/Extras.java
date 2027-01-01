package br.com.corridacerta;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;

/** 5.97 (Eric, 04/12 15:31): ganhos extras do carro (balas, perfumes…). Cada venda guarda o que custou e por quanto vendeu;
 *  investimentos (amostras do mostruário, expositor) ficam à parte, para mostrar quanto as vendas renderam de verdade.
 *  Fica num arquivo próprio (extras.json), separado dos ganhos das corridas, e entra na cópia de segurança. */
public final class Extras {
    static final String FILE = "extras.json";
    final File file; public JSONObject data;

    public Extras(File dir) {
        file = new File(dir, FILE);
        try { data = file.exists() ? new JSONObject(new String(java.nio.file.Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8)) : null; } catch (Throwable t) { data = null; }
        if (data == null) data = fresh();
    }

    /** Produtos iniciais com o custo e o preço que o Eric passou (03–04/12). */
    static JSONObject fresh() {
        JSONObject d = new JSONObject();
        try {
            JSONArray p = new JSONArray();
            Object[][] seed = Novo.sim ? new Object[0][] : new Object[][]{
                {"Perfume", 2190, 5000}, {"2 perfumes (1 masc. + 1 fem.)", 4380, 8000},
                {"Bala fina (canudinho)", 125, 250}, {"Bala Minty (rolinho)", 80, 200}, {"Bala de eucalipto", 100, 200},
                {"Bala de goma", 100, 200}, {"Pastilha (caixinha)", 230, 400}, {"3 rapadurinhas", 90, 200}, {"1 rapadurinha", 30, 100}};
            for (Object[] s : seed) p.put(new JSONObject().put("name", s[0]).put("cost_cents", s[1]).put("price_cents", s[2]));
            d.put("products", p).put("sales", new JSONArray()).put("invest", new JSONArray());
        } catch (Exception ignored) { }
        return d;
    }

    public synchronized void save() throws Exception {
        File tmp = new File(file.getPath() + ".tmp");
        java.nio.file.Files.write(tmp.toPath(), data.toString().getBytes(StandardCharsets.UTF_8));
        if (!tmp.renameTo(file)) { java.nio.file.Files.copy(tmp.toPath(), file.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING); tmp.delete(); }
    }

    public JSONArray products() { return data.optJSONArray("products"); }
    public JSONArray sales() { return data.optJSONArray("sales"); }
    public JSONArray invest() { return data.optJSONArray("invest"); }

    public synchronized void addSale(String day, String product, int qty, long unitPrice, long unitCost, long at) throws Exception {
        if (qty <= 0) throw new IllegalArgumentException("quantidade precisa ser 1 ou mais");
        sales().put(new JSONObject().put("at", at).put("day", day).put("product", product).put("qty", qty)
                .put("price_cents", unitPrice * qty).put("cost_cents", unitCost * qty));
        save();
    }
    public synchronized void addInvest(String day, String what, long cents, long at) throws Exception {
        invest().put(new JSONObject().put("at", at).put("day", day).put("what", what).put("cents", cents)); save();
    }
    public synchronized void setProduct(String name, long cost, long price) throws Exception {
        JSONArray p = products();
        for (int i = 0; i < p.length(); i++) { JSONObject o = p.getJSONObject(i); if (o.optString("name").equalsIgnoreCase(name)) { o.put("cost_cents", cost).put("price_cents", price); save(); return; } }
        p.put(new JSONObject().put("name", name).put("cost_cents", cost).put("price_cents", price)); save();
    }
    public synchronized void removeProduct(String name) throws Exception {
        JSONArray p = products(), n = new JSONArray();
        for (int i = 0; i < p.length(); i++) if (!p.getJSONObject(i).optString("name").equalsIgnoreCase(name)) n.put(p.get(i));
        data.put("products", n); save();
    }
    /** Desfaz o último lançamento (venda ou investimento, o mais recente). */
    public synchronized String undoLast() throws Exception {
        JSONArray s = sales(), v = invest();
        long ls = s.length() > 0 ? s.getJSONObject(s.length() - 1).optLong("at") : -1, lv = v.length() > 0 ? v.getJSONObject(v.length() - 1).optLong("at") : -1;
        if (ls < 0 && lv < 0) return null;
        String what;
        if (ls >= lv) { JSONObject o = s.getJSONObject(s.length() - 1); what = o.optInt("qty") + "× " + o.optString("product"); s.remove(s.length() - 1); }
        else { JSONObject o = v.getJSONObject(v.length() - 1); what = o.optString("what"); v.remove(v.length() - 1); }
        save(); return what;
    }

    /** Resumo de um período. */
    public static final class Sum {
        public long salesCents, costCents, investCents; public int units, count;
        public final Map<String, long[]> byProduct = new LinkedHashMap<>(); // nome -> {unidades, vendido, lucro}
        public long profit() { return salesCents - costCents; }
        public long result() { return profit() - investCents; }
    }

    /** Pura (testável): soma vendas e investimentos com dia entre from e to (inclusive, "aaaa-mm-dd"). */
    public static Sum sum(JSONObject data, String from, String to) {
        Sum r = new Sum();
        JSONArray s = data.optJSONArray("sales");
        if (s != null) for (int i = 0; i < s.length(); i++) { JSONObject o = s.optJSONObject(i); if (o == null) continue;
            String d = o.optString("day"); if (d.compareTo(from) < 0 || d.compareTo(to) > 0) continue;
            long p = o.optLong("price_cents"), c = o.optLong("cost_cents"); int q = o.optInt("qty", 1);
            r.salesCents += p; r.costCents += c; r.units += q; r.count++;
            long[] b = r.byProduct.get(o.optString("product")); if (b == null) { b = new long[3]; r.byProduct.put(o.optString("product"), b); }
            b[0] += q; b[1] += p; b[2] += p - c; }
        JSONArray v = data.optJSONArray("invest");
        if (v != null) for (int i = 0; i < v.length(); i++) { JSONObject o = v.optJSONObject(i); if (o == null) continue;
            String d = o.optString("day"); if (d.compareTo(from) < 0 || d.compareTo(to) > 0) continue; r.investCents += o.optLong("cents"); }
        return r;
    }

    /** Os últimos lançamentos (mais novo primeiro) do período, para a lista. */
    public static List<JSONObject> recent(JSONObject data, String from, String to, int max) {
        List<JSONObject> all = new ArrayList<>();
        for (String k : new String[]{"sales", "invest"}) { JSONArray a = data.optJSONArray(k); if (a == null) continue;
            for (int i = 0; i < a.length(); i++) { JSONObject o = a.optJSONObject(i); if (o == null) continue; String d = o.optString("day");
                if (d.compareTo(from) >= 0 && d.compareTo(to) <= 0) all.add(o); } }
        java.util.Collections.sort(all, (x, y) -> Long.compare(y.optLong("at"), x.optLong("at")));
        return all.size() > max ? all.subList(0, max) : all;
    }
}
