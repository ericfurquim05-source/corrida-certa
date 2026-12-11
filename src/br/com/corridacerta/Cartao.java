package br.com.corridacerta;

import java.util.Locale;

/**
 * 5.190 (Eric, 11/12 11:46: "99 não tá aparecendo cartão. Rota 77 não tá aparecendo cartão também"):
 * o cartão da 99 dependia da leitura por acessibilidade (que hoje vem incompleta: a 99 é lida pela imagem) e o do Rota
 * só aparecia em parte dos casos. Agora o mesmo cartão pequeno do Uber (o jeito de desenhar que funciona) aparece em toda
 * oferta da 99 e do Rota, com o que o app fez e o motivo. Não pega toque e some sozinho.
 */
public final class Cartao {
    private Cartao() { }
    public static final int BOA = 0, NEGOCIA = 1, RUIM = 2, EM_CORRIDA = 3, MANUAL = 4;
    private static android.view.WindowManager wm; private static android.widget.LinearLayout view; private static int gen;
    private static String lastKey = ""; private static long lastAt;
    private static android.os.Handler h;
    private static android.os.Handler main() { if (h == null) h = new android.os.Handler(android.os.Looper.getMainLooper()); return h; }

    /** Pura (testável): título do cartão. */
    public static String head(String app, int verdict) {
        String a = app == null ? "" : app.toUpperCase(new Locale("pt", "BR"));
        switch (verdict) {
            case BOA: return a + " • BOA ✓  aceita";
            case NEGOCIA: return a + " • NEGOCIA ↑";
            case EM_CORRIDA: return a + " • EM CORRIDA";
            case MANUAL: return a + " • PRA TU VER";
            default: return a + " • RUIM ✗";
        }
    }
    /** Pura (testável): R$ / km / R$ por km rodado. */
    public static String line(long cents, double km) {
        double rate = km > 0 ? cents / 100.0 / km : 0;
        return km > 0 ? String.format(new Locale("pt", "BR"), "R$ %.2f • %.1f km • R$ %.2f/km", cents / 100.0, km, rate)
                : String.format(new Locale("pt", "BR"), "R$ %.2f", cents / 100.0);
    }
    /** Pura (testável): cor de fundo pelo veredito. */
    public static int color(int verdict) {
        return verdict == BOA ? 0xF02E7D32 : verdict == NEGOCIA ? 0xF01E6FB0 : verdict == EM_CORRIDA ? 0xF0475569 : verdict == MANUAL ? 0xF0B7791F : 0xF0C62828;
    }
    /** Pura (testável): mesma oferta com o mesmo veredito não abre de novo por 60 s. */
    public static boolean repeat(String key, String last, long now, long lastAt) { return key.equals(last) && now - lastAt < 60_000L; }

    public static void show(final CopilotService s, String app, long cents, double km, double pickupKm, int verdict, String why) {
        try {
            if (s == null || cents <= 0) return;
            long now = System.currentTimeMillis();
            String key = app + "|" + cents + "|" + Math.round(km * 10) + "|" + verdict;
            synchronized (Cartao.class) { if (repeat(key, lastKey, now, lastAt)) return; lastKey = key; lastAt = now; }
            double fuel = 0.28; try { fuel = OfferCard.fuelPerKm(s); } catch (Throwable ignored) { }
            double profit = km > 0 ? OfferCard.profit(cents / 100.0, km, fuel) : Double.NaN;
            final String h1 = head(app, verdict), h2 = line(cents, km);
            String extra = (Double.isNaN(profit) ? "" : String.format(new Locale("pt", "BR"), "lucro R$ %.2f", profit))
                    + (pickupKm >= 0 && km > 0 ? String.format(new Locale("pt", "BR"), " • busca %.1f + viagem %.1f km", pickupKm, Math.max(0, km - pickupKm)) : "");
            String w = why == null ? "" : why.trim(); if (w.length() > 90) w = w.substring(0, 90) + "…";
            final String h3 = extra, h4 = w; final int bgc = color(verdict); final boolean good = verdict == BOA || verdict == NEGOCIA;
            main().post(() -> {
                try {
                    float d = s.getResources().getDisplayMetrics().density;
                    if (view == null) {
                        wm = (android.view.WindowManager) s.getSystemService(android.content.Context.WINDOW_SERVICE);
                        view = new android.widget.LinearLayout(s); view.setOrientation(1);
                        int pad = Math.round(10 * d); view.setPadding(pad + pad / 2, pad, pad + pad / 2, pad);
                        android.view.WindowManager.LayoutParams lp = new android.view.WindowManager.LayoutParams(s.getResources().getDisplayMetrics().widthPixels - Math.round(24 * d), -2,
                                android.view.WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                                android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE, android.graphics.PixelFormat.TRANSLUCENT);
                        lp.gravity = android.view.Gravity.TOP | android.view.Gravity.CENTER_HORIZONTAL; lp.y = Math.round(40 * d);
                        wm.addView(view, lp);
                    }
                    view.removeAllViews();
                    android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable(); bg.setColor(bgc); bg.setCornerRadius(18 * d); view.setBackground(bg);
                    view.addView(text(s, h1, 17, true)); view.addView(text(s, h2, 19, true));
                    if (!h3.isEmpty()) view.addView(text(s, h3, 13, false));
                    if (!h4.isEmpty()) view.addView(text(s, h4, 13, false));
                    final int token = ++gen;
                    main().postDelayed(() -> { if (token == gen) hide(); }, good ? 10_000L : 6_000L);
                } catch (Throwable t) { try { Trail.log(s.getFilesDir(), "cartão", "não abriu: " + t); } catch (Throwable ignored) { } }
            });
        } catch (Throwable ignored) { }
    }
    static void hide() { gen++; if (view != null && wm != null) try { wm.removeView(view); } catch (Throwable ignored) { } view = null; }
    private static android.widget.TextView text(CopilotService s, String t, int sp, boolean bold) {
        android.widget.TextView v = new android.widget.TextView(s); v.setText(t); v.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP, sp); v.setTextColor(0xFFFFFFFF);
        if (bold) v.setTypeface(android.graphics.Typeface.DEFAULT_BOLD); return v;
    }
}
