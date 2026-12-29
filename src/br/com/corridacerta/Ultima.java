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
        set(c, app, cents, km, minutes, "aceita na mão", raw, false); if (app.equals("Uber")) UberReader.aceitouRuim(c, cents); // 5.259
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
    /** 5.174 (Eric, 10/12 00:32: "pequenininho, profissional, igual o dele; as coisonas tampam toda a tela"): cartão compacto em cima da tela. */
    public static void show(Context c0) {
        try {
            final Context c = c0 instanceof AccessibilityService ? c0 : CopilotService.instance;
            hide();
            final R r = get(System.currentTimeMillis());
            if (!(c instanceof AccessibilityService) || r == null) return;
            final float d = c.getResources().getDisplayMetrics().density; final Locale BR = new Locale("pt", "BR");
            LinearLayout box = col(c); int pad = (int) (12 * d); box.setPadding(pad, (int) (10 * d), pad, (int) (10 * d));
            GradientDrawable bg = new GradientDrawable(); bg.setColor(0xF5000000 | (Tema.BG & 0xffffff)); bg.setCornerRadius(18 * d); bg.setStroke(Math.max(1, (int) d), 0x44000000 | (Tema.GOLD & 0xffffff)); box.setBackground(bg);
            // cabeçalho: app + hora + motivo curto
            LinearLayout head = row(c);
            TextView tag = tv(c, r.app.equals("Rota 77") ? "ROTA" : r.app.toUpperCase(Locale.ROOT), 12, Tema.ON_GOLD, true); tag.setPadding((int) (8 * d), (int) (3 * d), (int) (8 * d), (int) (3 * d));
            GradientDrawable tb = new GradientDrawable(); tb.setColor(Tema.GOLD); tb.setCornerRadius(8 * d); tag.setBackground(tb); head.addView(tag);
            LinearLayout ht = col(c); ht.setPadding((int) (10 * d), 0, 0, 0);
            ht.addView(tv(c, "Dados da corrida", 15, Tema.INK, true));
            TextView sub = tv(c, hhmm(r.at) + (r.auto ? " • aceita pelo app" : " • aceita por você"), 11, Tema.MUTED, false); sub.setSingleLine(true); ht.addView(sub);
            head.addView(ht, new LinearLayout.LayoutParams(0, -2, 1));
            TextView x = tv(c, "✕", 18, Tema.MUTED, true); x.setPadding((int) (10 * d), 0, (int) (2 * d), 0); x.setOnClickListener(v -> hide()); head.addView(x);
            box.addView(head);
            // 3 números grandes: ganho líquido, R$/km, R$/hora
            long net = r.net(cost(c)); double e = energy(c);
            String netTxt = net != Long.MIN_VALUE ? money(net) : r.km > 0 && !Double.isNaN(e) ? money(Math.round(r.cents - r.km * e * 100)) : money(r.cents);
            LinearLayout nums = row(c); nums.setPadding(0, (int) (8 * d), 0, (int) (6 * d));
            nums.addView(metric(c, d, "R$/KM", Double.isNaN(r.perKm()) ? "—" : String.format(BR, "%.2f", r.perKm()), Tema.INK));
            nums.addView(metric(c, d, "R$/HORA", Double.isNaN(r.perHour()) ? "—" : String.format(BR, "%.0f", r.perHour()), Tema.INK));
            nums.addView(metric(c, d, net != Long.MIN_VALUE ? "LÍQUIDO" : "VALOR", netTxt.replace("R$ ", ""), net != Long.MIN_VALUE && net < 0 ? Tema.BAD : Tema.GOOD));
            box.addView(nums);
            // faixa: valor • oferta • km • min
            String strip = money(r.cents) + (r.offerCents > 0 ? " (oferta " + money(r.offerCents) + ")" : "") + "  •  " + (r.km > 0 ? km1(r.km) + " km" : "— km") + "  •  " + (r.minutes > 0 ? Math.round(r.minutes) + " min" : "— min");
            TextView st = tv(c, strip, 12, Tema.INK, true); st.setGravity(Gravity.CENTER); st.setSingleLine(true); st.setPadding((int) (8 * d), (int) (6 * d), (int) (8 * d), (int) (6 * d));
            GradientDrawable sb = new GradientDrawable(); sb.setColor(Tema.CARD); sb.setCornerRadius(10 * d); st.setBackground(sb); box.addView(st, new LinearLayout.LayoutParams(-1, -2));
            if (!r.origin.isEmpty()) { TextView o = tv(c, "● " + r.origin, 12, Tema.MUTED, false); o.setSingleLine(true); o.setEllipsize(android.text.TextUtils.TruncateAt.END); o.setPadding(0, (int) (6 * d), 0, 0); box.addView(o); }
            if (!r.dest.isEmpty()) { TextView ds = tv(c, "◆ " + r.dest, 13, Tema.INK, true); ds.setSingleLine(true); ds.setEllipsize(android.text.TextUtils.TruncateAt.END); ds.setPadding(0, (int) (3 * d), 0, 0); box.addView(ds); }
            if (!r.why.isEmpty()) { TextView w = tv(c, r.why, 11, Tema.GOLD_LIGHT, false); w.setMaxLines(2); w.setEllipsize(android.text.TextUtils.TruncateAt.END); w.setPadding(0, (int) (4 * d), 0, 0); box.addView(w); }
            // botões pequenos lado a lado
            LinearLayout btns = row(c); btns.setPadding(0, (int) (8 * d), 0, 0);
            if (!r.dest.isEmpty()) {
                TextView mp = tv(c, "▲ Abrir no Maps", 13, Tema.ON_GOLD, true); mp.setGravity(Gravity.CENTER);
                GradientDrawable mb = new GradientDrawable(); mb.setColor(Tema.GOLD); mb.setCornerRadius(12 * d); mp.setBackground(mb); mp.setPadding(0, (int) (8 * d), 0, (int) (8 * d));
                LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, -2, 1); mlp.rightMargin = (int) (6 * d); btns.addView(mp, mlp);
                mp.setOnClickListener(v -> { hide(); try { String q = r.dest + (r.dest.toLowerCase(Locale.ROOT).contains("lajeado") || r.dest.toLowerCase(Locale.ROOT).contains("estrela") ? "" : ", Lajeado RS");
                    c.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=" + Uri.encode(q))).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (Throwable ignored) { } });
            }
            TextView rec = tv(c, "Recolher", 13, Tema.INK, true); rec.setGravity(Gravity.CENTER);
            GradientDrawable rb = new GradientDrawable(); rb.setColor(Tema.SOFT); rb.setCornerRadius(12 * d); rec.setBackground(rb); rec.setPadding(0, (int) (8 * d), 0, (int) (8 * d));
            rec.setOnClickListener(v -> hide()); btns.addView(rec, new LinearLayout.LayoutParams(0, -2, 1));
            box.addView(btns);
            wm = (WindowManager) c.getSystemService(Context.WINDOW_SERVICE);
            int w = Math.min(c.getResources().getDisplayMetrics().widthPixels - (int) (24 * d), (int) (380 * d));
            WindowManager.LayoutParams p = new WindowManager.LayoutParams(w, -2, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSLUCENT);
            p.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL; p.y = (int) (64 * d); view = box; wm.addView(box, p);
            box.postDelayed(Ultima::hide, 20_000L);
        } catch (Throwable ignored) { }
    }
    private static View metric(Context c, float d, String label, String value, int color) {
        LinearLayout m = col(c); m.setGravity(Gravity.CENTER_HORIZONTAL);
        m.addView(tv(c, label, 10, Tema.MUTED, true)); TextView v = tv(c, value, 24, color, true); v.setSingleLine(true); m.addView(v);
        m.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1)); return m;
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
