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
                card(s, f, joined);
            }
        } catch (Throwable ignored) { }
    }
    /** 5.55: 2 = boa (verde), 1 = no limite (amarelo, até 10% abaixo do R$/km), 0 = ruim (vermelho). Função pura (testada). */
    public static int verdict(double price, double km, long minCents, long rateCents) {
        if (km <= 0) return 0;
        long p = Math.round(price * 100); double r = p / km;
        if (p >= minCents && r >= rateCents) return 2;
        if (p >= minCents && r >= rateCents * 0.9) return 1;
        return 0;
    }
    static long rateNow() { return Negocia99.carModeOn && Negocia99.turnosOn ? (Negocia99.morningNow ? Negocia99.manhaRateCents : Negocia99.tardeRateCents) : Negocia99.rateCents; }
    private static android.view.WindowManager wm; private static android.widget.LinearLayout view; private static int gen;
    private static android.os.Handler main; private static android.os.Handler main() { if (main == null) main = new android.os.Handler(android.os.Looper.getMainLooper()); return main; }
    static void card(CopilotService s, double[] f, String joined) {
        try { Negocia99.load(s); } catch (Throwable ignored) { }
        final long min = Negocia99.minCents, rate = rateNow();
        final double km = f[1] + f[2];
        String danger = null; try { danger = Alertas.dangerMatch(joined.replace(" | ", "\n"), Store.prefs(s).getString(Alertas.PERIGOSOS, "")); } catch (Throwable ignored) { }
        final int v = danger != null ? 0 : verdict(f[0], km, min, rate);
        final String head = danger != null ? "UBER • PERIGOSO ✗" : v == 2 ? "UBER • BOA ✓" : v == 1 ? "UBER • NO LIMITE" : "UBER • RUIM ✗";
        final String line = String.format(Locale.ROOT, "R$%.2f • %.1f km rodados • R$%.2f/km", f[0], km, km > 0 ? f[0] / km : 0).replace('.', ',');
        final String rule = danger != null ? danger : String.format(Locale.ROOT, "sua regra: R$%.2f e R$%.2f/km", min / 100.0, rate / 100.0).replace('.', ',');
        final int color = danger != null || v == 0 ? 0xF0C62828 : v == 1 ? 0xF0F9A825 : 0xF02E7D32;
        main().post(() -> {
            try {
                if (view == null) {
                    wm = (android.view.WindowManager) s.getSystemService(android.content.Context.WINDOW_SERVICE);
                    view = new android.widget.LinearLayout(s); view.setOrientation(1);
                    int pad = Math.round(12 * s.getResources().getDisplayMetrics().density); view.setPadding(pad, pad, pad, pad);
                    android.view.WindowManager.LayoutParams lp = new android.view.WindowManager.LayoutParams(s.getResources().getDisplayMetrics().widthPixels - 2 * pad, -2, android.view.WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE, android.graphics.PixelFormat.TRANSLUCENT);
                    lp.gravity = android.view.Gravity.TOP | android.view.Gravity.CENTER_HORIZONTAL; lp.y = Math.round(78 * s.getResources().getDisplayMetrics().density);
                    wm.addView(view, lp);
                }
                view.removeAllViews();
                android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable(); bg.setColor(color); bg.setCornerRadius(24f); view.setBackground(bg);
                view.addView(text(s, head, 22, true)); view.addView(text(s, line, 17, false)); view.addView(text(s, rule, 14, false));
                final int token = ++gen;
                main().postDelayed(() -> { if (token == gen) hide(); }, 8000);
            } catch (Throwable ignored) { }
        });
    }
    private static android.widget.TextView text(CopilotService s, String t, int sp, boolean bold) { android.widget.TextView v = new android.widget.TextView(s); v.setText(t); v.setTextSize(sp); v.setTextColor(0xFFFFFFFF); if (bold) v.setTypeface(android.graphics.Typeface.DEFAULT_BOLD); return v; }
    static void hide() { gen++; if (view != null && wm != null) try { wm.removeView(view); } catch (Throwable ignored) { } view = null; }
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
