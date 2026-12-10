package br.com.corridacerta;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.Locale;

/**
 * 5.159 (Eric, 09/12 05:57, vídeo do Gentilly): "toca na bolinha e já sabe qual corrida está fazendo e por que aceitou; aí ela não precisa
 * falar mais nada". Guarda a última corrida aceita (99, Rota, Uber: valor, km, minutos, motivo, endereços) e mostra num cartão pela bolinha.
 * A voz da corrida aceita fica desligada por padrão (Ajustes → "Falar a corrida aceita").
 */
public final class Ultima {
    private Ultima() {}
    public static final String PREF_VOZ = "voz_corrida";
    public static final long SHOW_MS = 3 * 3600_000L;

    public static final class R {
        public String app = "", why = "", origin = "", dest = "", raw = ""; public long cents, at, offerCents = -1; public double km = -1, minutes = -1; public boolean auto;
        /** 5.170: ganho líquido estimado = valor - km rodado x custo total do km (aluguel, energia, taxas do carro). */
        public long net(double costPerKm) { return km > 0 && costPerKm > 0 && !Double.isNaN(costPerKm) ? Math.round(cents - km * costPerKm * 100) : Long.MIN_VALUE; }
        org.json.JSONObject json() { org.json.JSONObject o = new org.json.JSONObject(); try { o.put("app", app).put("why", why).put("origin", origin).put("dest", dest).put("raw", raw.length() > 1500 ? raw.substring(0, 1500) : raw).put("cents", cents).put("at", at).put("offer", offerCents).put("km", km).put("min", minutes).put("auto", auto); } catch (Throwable ignored) { } return o; }
        static R of(org.json.JSONObject o) { R r = new R(); r.app = o.optString("app"); r.why = o.optString("why"); r.origin = o.optString("origin"); r.dest = o.optString("dest"); r.raw = o.optString("raw"); r.cents = o.optLong("cents"); r.at = o.optLong("at"); r.offerCents = o.optLong("offer", -1); r.km = o.optDouble("km", -1); r.minutes = o.optDouble("min", -1); r.auto = o.optBoolean("auto"); return r; }
        public double perKm() { return km > 0 ? cents / 100.0 / km : Double.NaN; }
        public double perHour() { return minutes > 0 ? cents / 100.0 / minutes * 60 : Double.NaN; }
        public double perMin() { return minutes > 0 ? cents / 100.0 / minutes : Double.NaN; }
    }
    private static volatile R last; private static volatile boolean loaded;
    public static R get(long now) { R r = last; if (r == null && !loaded) { loaded = true; try { String js = Store.prefs(CopilotService.instance).getString(PREF_LAST, null); if (js != null) last = r = R.of(new org.json.JSONObject(js)); } catch (Throwable ignored) { } } return r != null && now - r.at < SHOW_MS ? r : null; }
    public static final String PREF_LAST = "ultima_corrida"; // 5.170: guardada (volta depois de reiniciar o celular)
    /** Pura: o valor da oferta (primeiro valor em R$ sozinho na linha do cartão), ou -1. */
    public static long offerOf(String raw) { if (raw == null) return -1; for (String l : raw.split("\\n| \\| ")) { long v = Ganhos.money(l.trim()); if (v > 0) return v; } return -1; }
    /** 5.170 (Eric, 09/12 21:55: "o nosso tem que ser assim também"): corrida que começou sem o app aceitar (aceite na mão) também entra no cartão.
     *  Não troca uma corrida do mesmo app gravada nos últimos 10 min (a do app tem o motivo). */
    public static void started(Context c, String app, long cents, double km, double minutes, String raw) {
        R r = get(System.currentTimeMillis()); if (r != null && r.app.equals(app) && System.currentTimeMillis() - r.at < 10 * 60_000L) return;
        if (cents <= 0) return;
        set(c, app, cents, km, minutes, "aceita na mão", raw, false);
    }

    /** Pura: monta o registro (testes). */
    public static R make(String app, long cents, double km, double minutes, String why, String raw, boolean auto, long now) {
        R r = new R(); r.app = app; r.cents = cents; r.km = km; r.minutes = minutes; r.why = why == null ? "" : why; r.raw = raw == null ? "" : raw; r.auto = auto; r.at = now;
        r.offerCents = offerOf(r.raw); if (r.offerCents == cents) r.offerCents = -1;
        try {
            Geo.Trip t = Geo.parse(r.raw);
            if (t != null && !t.dest.isEmpty() && t.dest.length() < 140) { r.dest = clean(t.dest); r.origin = t.pickup.length() < 140 ? clean(t.pickup) : ""; }
        } catch (Throwable ignored) { }
        if (r.dest.isEmpty()) { try { String d = VoltaCentro.destName(r.raw); if (d != null) r.dest = d; } catch (Throwable ignored) { } }
        if (r.minutes <= 0) { double[] lg = Tempo.legs(r.raw); if (lg != null) { r.minutes = lg[0] + lg[1]; if (r.km <= 0) r.km = lg[2] + lg[3]; } }
        return r;
    }
    private static String clean(String s) { return s.replaceAll("\\s+", " ").replaceAll("^[•·\\-\\s]+", "").trim(); }

    /** Corrida aceita (pelo app ou pelo passageiro na negociação): guarda e, se ligado, fala. */
    public static void set(Context c, String app, long cents, double km, double minutes, String why, String raw, boolean auto) {
        R r = make(app, cents, km, minutes, why, raw, auto, System.currentTimeMillis());
        last = r; loaded = true;
        try { if (c != null) Store.prefs(c).edit().putString(PREF_LAST, r.json().toString()).apply(); } catch (Throwable ignored) { }
        try { Trail.log(c.getFilesDir(), "corrida aceita", app + " " + money(cents) + (r.km > 0 ? " • " + km1(r.km) + " km" : "") + (r.minutes > 0 ? " • " + Math.round(r.minutes) + " min" : "") + " • " + r.why); } catch (Throwable ignored) { }
        try { BubbleFace.refresh(); } catch (Throwable ignored) { }
        if (voiceOn(c) && cents > 0) {
            String who = app.equals("99") ? "da 99" : app.equals("Uber") ? "do Uber" : "do Rota";
            try { Voz.say(c, r.minutes > 0 ? Voz.corridaTempo(who, cents, r.minutes, r.dest.isEmpty() ? null : VoltaCentro.destName(r.raw)) : Voz.corrida(who, cents, r.km > 0 ? Math.round(cents / r.km) : 0, VoltaCentro.destName(r.raw))); } catch (Throwable ignored) { }
        }
    }
    public static boolean voiceOn(Context c) { try { return Store.prefs(c).getBoolean(PREF_VOZ, false); } catch (Throwable t) { return false; } }

    static String money(long c) { return String.format(new Locale("pt", "BR"), "R$ %.2f", c / 100.0); }
    static String km1(double v) { return String.format(new Locale("pt", "BR"), "%.1f", v); }
    static String hhmm(long t) { return new java.text.SimpleDateFormat("dd/MM • HH:mm", Locale.ROOT).format(new java.util.Date(t)); }

    // ---------- cartão ----------
    private static View view; private static WindowManager wm;
    public static void hide() { try { if (view != null && wm != null) wm.removeView(view); } catch (Throwable ignored) { } view = null; }
    public static void show(Context c0) {
        try {
            final Context c = c0 instanceof AccessibilityService ? c0 : CopilotService.instance;
            hide();
            final R r = get(System.currentTimeMillis());
            if (!(c instanceof AccessibilityService) || r == null) return;
            final float d = c.getResources().getDisplayMetrics().density;
            LinearLayout box = new LinearLayout(c); box.setOrientation(LinearLayout.VERTICAL);
            int pad = (int) (16 * d); box.setPadding(pad, pad, pad, pad);
            GradientDrawable bg = new GradientDrawable(); bg.setColor(0xF5000000 | (Tema.BG & 0xffffff)); bg.setCornerRadius(22 * d); bg.setStroke(Math.max(1, (int) d), 0x66000000 | (Tema.GOLD & 0xffffff)); box.setBackground(bg);
            LinearLayout head = row(c);
            TextView title = tv(c, "Dados da corrida • " + r.app, 18, Tema.INK, true); head.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
            TextView x = tv(c, "✕", 22, Tema.INK, true); x.setPadding((int) (12 * d), 0, (int) (4 * d), 0); x.setOnClickListener(v -> hide()); head.addView(x);
            box.addView(head);
            box.addView(tv(c, hhmm(r.at) + (r.auto ? " • aceita pelo app" : " • aceita por você"), 12, Tema.MUTED, false));
            LinearLayout big = row(c); big.setPadding(0, (int) (10 * d), 0, (int) (6 * d));
            long net = r.net(cost(c)); double e = energy(c);
            LinearLayout v1 = col(c);
            if (net != Long.MIN_VALUE) { v1.addView(tv(c, "Ganho líquido estimado", 12, Tema.MUTED, false)); v1.addView(tv(c, money(net), 30, net >= 0 ? Tema.GOLD : Tema.BAD, true)); }
            else if (r.km > 0 && !Double.isNaN(e)) { v1.addView(tv(c, "Ganho (- energia)", 12, Tema.MUTED, false)); v1.addView(tv(c, money(Math.round(r.cents - r.km * e * 100)), 30, Tema.GOLD, true)); }
            else { v1.addView(tv(c, "Valor da corrida", 12, Tema.MUTED, false)); v1.addView(tv(c, money(r.cents), 30, Tema.GOLD, true)); }
            big.addView(v1, new LinearLayout.LayoutParams(0, -2, 1));
            LinearLayout v2 = col(c); v2.addView(tv(c, r.offerCents > 0 ? "Valor (oferta " + money(r.offerCents) + ")" : "Valor da oferta", 12, Tema.MUTED, false)); v2.addView(tv(c, money(r.cents), 22, Tema.INK, true)); big.addView(v2, new LinearLayout.LayoutParams(0, -2, 1));
            box.addView(big);
            LinearLayout g1 = row(c), g2 = row(c);
            g1.addView(tile(c, d, "Distância", r.km > 0 ? km1(r.km) + " km" : "—")); g1.addView(tile(c, d, "Duração", r.minutes > 0 ? Math.round(r.minutes) + " min" : "—"));
            g2.addView(tile(c, d, "Por km", Double.isNaN(r.perKm()) ? "—" : String.format(new Locale("pt", "BR"), "R$ %.2f", r.perKm())));
            g2.addView(tile(c, d, "Por hora", Double.isNaN(r.perHour()) ? "—" : String.format(new Locale("pt", "BR"), "R$ %.0f", r.perHour())));
            g2.addView(tile(c, d, "Por min", Double.isNaN(r.perMin()) ? "—" : String.format(new Locale("pt", "BR"), "R$ %.2f", r.perMin())));
            box.addView(g1); box.addView(g2);
            if (!r.why.isEmpty()) { TextView w = tv(c, "Por que aceitou: " + r.why, 13, Tema.GOLD_LIGHT, false); w.setPadding(0, (int) (10 * d), 0, 0); box.addView(w); }
            if (!r.origin.isEmpty()) { TextView o = tv(c, "● Embarque: " + r.origin, 13, Tema.INK, false); o.setPadding(0, (int) (8 * d), 0, 0); box.addView(o); }
            if (!r.dest.isEmpty()) { TextView ds = tv(c, "● Destino: " + r.dest, 14, Tema.INK, true); ds.setPadding(0, (int) (6 * d), 0, 0); box.addView(ds); }
            if (!r.dest.isEmpty()) {
                TextView mp = tv(c, "▲ Abrir rota no Google Maps", 15, Tema.ON_GOLD, true); mp.setGravity(Gravity.CENTER);
                GradientDrawable mb = new GradientDrawable(); mb.setColor(Tema.GOLD); mb.setCornerRadius(14 * d); mp.setBackground(mb); mp.setPadding(pad, (int) (11 * d), pad, (int) (11 * d));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.setMargins(0, (int) (12 * d), 0, 0); box.addView(mp, lp);
                mp.setOnClickListener(v -> { hide(); try { String q = r.dest + (r.dest.toLowerCase(Locale.ROOT).contains("lajeado") || r.dest.toLowerCase(Locale.ROOT).contains("estrela") ? "" : ", Lajeado RS");
                    c.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=" + Uri.encode(q))).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (Throwable ignored) { } });
            }
            TextView rec = tv(c, "Recolher", 14, Tema.MUTED, true); rec.setGravity(Gravity.CENTER); rec.setPadding(0, (int) (12 * d), 0, 0); rec.setOnClickListener(v -> hide()); box.addView(rec);
            ScrollView sc = new ScrollView(c); sc.addView(box);
            wm = (WindowManager) c.getSystemService(Context.WINDOW_SERVICE);
            int w = Math.min(c.getResources().getDisplayMetrics().widthPixels - (int) (24 * d), (int) (420 * d));
            WindowManager.LayoutParams p = new WindowManager.LayoutParams(w, -2, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
            p.gravity = Gravity.CENTER; view = sc; wm.addView(sc, p);
            sc.postDelayed(Ultima::hide, 25_000L);
        } catch (Throwable ignored) { }
    }
    private static double cost(Context c) { try { CarPlan p = CarPlan.load(c); return p == null ? Double.NaN : p.costPerKm(); } catch (Throwable t) { return Double.NaN; } }
    private static double energy(Context c) { try { CarPlan p = CarPlan.load(c); return p == null ? Double.NaN : p.energyPerKm(); } catch (Throwable t) { return Double.NaN; } }
    private static LinearLayout row(Context c) { LinearLayout l = new LinearLayout(c); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    private static LinearLayout col(Context c) { LinearLayout l = new LinearLayout(c); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private static TextView tv(Context c, String s, float sp, int color, boolean bold) { TextView t = new TextView(c); t.setText(s); t.setTextSize(sp); t.setTextColor(color); if (bold) t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD); return t; }
    private static View tile(Context c, float d, String label, String value) {
        LinearLayout t = col(c); GradientDrawable b = new GradientDrawable(); b.setColor(Tema.CARD); b.setCornerRadius(12 * d); t.setBackground(b);
        t.setPadding((int) (10 * d), (int) (8 * d), (int) (10 * d), (int) (8 * d));
        t.addView(tv(c, label, 11, Tema.MUTED, false)); t.addView(tv(c, value, 16, Tema.INK, true));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1); lp.setMargins((int) (3 * d), (int) (3 * d), (int) (3 * d), (int) (3 * d)); t.setLayoutParams(lp);
        return t;
    }
}
