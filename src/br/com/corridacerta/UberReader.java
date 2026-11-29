package br.com.corridacerta;

import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

/** 5.54: primeiro passo da Uber: só LÊ as ofertas do Uber Driver (nada de tocar na tela), mostra o R$/km rodado no histórico
 *  e guarda amostras do texto da tela no diagnóstico, para montar o cartão e as regras com dados reais. */
public final class UberReader {
    private UberReader() { }
    static boolean isUber(CharSequence p) { return p != null && p.toString().startsWith("com.ubercab.driver"); }
    private static long lastAt; private static String lastKey = "", lastJoined = "";
    private static final ArrayList<String> samples = new ArrayList<>(), offers = new ArrayList<>();
    private static final Pattern PRICE = Pattern.compile("(?<![+\\d])R\\$\\s*(\\d{1,4}(?:\\.\\d{3})*,\\d{2})(?!\\s*/\\s*km)");
    private static final Pattern LEG = Pattern.compile("(\\d{1,3})\\s*min(?:uto)?s?\\s*[•·.]\\s*(\\d+(?:[.,]\\d+)?)\\s*(km|m)\\b", Pattern.CASE_INSENSITIVE);

    /** Função pura (testada): {preço, busca km, viagem km} ou null. */
    public static double[] parse(List<String> labels) {
        String all = String.join("\n", labels);
        double price = -1;
        for (String l : labels) { if (l.contains("/km") || l.trim().startsWith("+")) continue; Matcher m = PRICE.matcher(l); if (m.find()) { price = Double.parseDouble(m.group(1).replace(".", "").replace(',', '.')); break; } }
        if (price <= 0) return null;
        Matcher g = LEG.matcher(all); double[] km = new double[2]; int n = 0;
        while (g.find() && n < 2) { double v = Double.parseDouble(g.group(2).replace(',', '.')); km[n++] = "m".equalsIgnoreCase(g.group(3)) ? v / 1000 : v; }
        if (n < 2) return null;
        return new double[]{price, km[0], km[1]};
    }
    public static String describe(double[] f) {
        double tot = f[1] + f[2];
        return String.format(Locale.ROOT, "R$%.2f • busca %.1f km • viagem %.1f km • R$%.2f/km rodado", f[0], f[1], f[2], tot > 0 ? f[0] / tot : 0).replace('.', ',');
    }

    public static void event(CopilotService s, AccessibilityEvent e) {
        try {
            if (e == null || !isUber(e.getPackageName())) return;
            long now = System.currentTimeMillis();
            if (now - lastAt < 700) return; lastAt = now;
            AccessibilityNodeInfo root = s.getRootInActiveWindow();
            if (root == null || !isUber(root.getPackageName())) { if (root != null) root.recycle(); return; }
            ArrayList<String> labels = new ArrayList<>(); collect(root, labels, 0); root.recycle();
            String joined = String.join(" | ", labels);
            if (!joined.contains("R$")) return;
            synchronized (UberReader.class) {
                if (!joined.equals(lastJoined)) { lastJoined = joined; samples.add(new java.text.SimpleDateFormat("HH:mm:ss", Locale.ROOT).format(new java.util.Date(now)) + " " + (joined.length() > 1500 ? joined.substring(0, 1500) : joined)); while (samples.size() > 15) samples.remove(0); }
                double[] f = parse(labels); if (f == null) return;
                String key = f[0] + "|" + f[1] + "|" + f[2];
                if (key.equals(lastKey)) return; lastKey = key;
                String d = describe(f); offers.add(d); while (offers.size() > 40) offers.remove(0);
                Trail.log(s.getFilesDir(), "uber", "oferta vista: " + d);
            }
        } catch (Throwable ignored) { }
    }
    private static void collect(AccessibilityNodeInfo n, List<String> out, int depth) {
        if (n == null || depth > 30 || out.size() > 300) return;
        CharSequence t = n.getText(), c = n.getContentDescription();
        if (t != null && t.toString().trim().length() > 0) out.add(t.toString().trim());
        else if (c != null && c.toString().trim().length() > 0) out.add(c.toString().trim());
        for (int i = 0; i < n.getChildCount(); i++) { AccessibilityNodeInfo ch = n.getChild(i); if (ch != null) { collect(ch, out, depth + 1); ch.recycle(); } }
    }
    public static synchronized JSONObject diagnostic() {
        JSONObject o = new JSONObject();
        try { o.put("ofertas", new JSONArray(offers)).put("amostras_tela", new JSONArray(samples)); } catch (Throwable ignored) { }
        return o;
    }
}
