package br.com.corridacerta;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

/** 5.275 (Eric, 31/12 07:49: "eu não sei quando o comando tá escutando; tem que aparecer alguma coisa na tela"): etiqueta no alto da tela.
 *  Microfone pequeno = só espera a palavra "comando" (verde pronto, cinza não); amarela = ouviu "comando", está escutando (e mostra o que entendeu); verde grande = feito; vermelha = não entendi. Não pega toque. */
public final class Ouvindo {
    private Ouvindo() { }
    static final int ESCUTANDO = 0, ABRINDO = 1, FALA = 2, FEITO = 3, NAO = 4; static final long FICA_MS = 2200;
    private static TextView v; private static WindowManager wm; private static Context dono; private static long ate; private static int agora = -1; private static String texto = ""; private static int vez;
    /** Pura: o que vai escrito. Sem "R$": a leitura das ofertas por foto não pode confundir com preço. */
    public static String escreve(int e, String t) { String x = t == null ? "" : t.replaceAll("R\\$\\s*", "").trim(); if (x.length() > 60) x = "…" + x.substring(x.length() - 60); return e == ESCUTANDO || e == ABRINDO ? "🎤" : e == FALA ? "🎤 " + (x.isEmpty() ? "Escutando" : x) : e == FEITO ? "✓ " + (x.isEmpty() ? "Feito" : x) : "✕ " + (x.isEmpty() ? "Não entendi" : x); }
    /** Pura: "feito" e "não entendi" ficam um tempo antes de voltar para "escutando". */
    public static boolean espera(int novo, long ate, long now) { return (novo == ESCUTANDO || novo == ABRINDO) && now < ate; }
    static void mostra(final Context c, final int e, final String t) { if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) ja(c, e, t); else Olhos.tela().post(() -> ja(c, e, t)); }
    private static void ja(final Context c, final int e, final String t) {
        try {
            if (!(c instanceof AccessibilityService)) return; long now = System.currentTimeMillis(); final int eu = ++vez;
            if (espera(e, ate, now)) { Olhos.tela().postDelayed(() -> { if (eu == vez) ja(c, e, t); }, ate - now + 20); return; }
            ate = e == FEITO || e == NAO ? now + FICA_MS : 0; String s = escreve(e, t); if (v != null && dono == c && agora == e && texto.equals(s)) return; if (v != null && dono != c) tira();
            float d = c.getResources().getDisplayMetrics().density; boolean nova = v == null; if (nova) { v = new TextView(c); v.setTypeface(android.graphics.Typeface.DEFAULT_BOLD); v.setGravity(Gravity.CENTER); v.setMaxLines(2); v.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS); }
            boolean peq = e == ESCUTANDO || e == ABRINDO; /* 5.276 (Eric, 31/12 08:13: "ele tá sempre escutando, não faz sentido"): esperando a palavra é só um microfone pequeno; "Escutando" aparece depois do "comando" */ int cor = e == ESCUTANDO ? 0xFF4ADE80 : e == ABRINDO ? 0xFF94A3B8 : e == FALA ? 0xFFFACC15 : e == FEITO ? 0xFF22C55E : 0xFFF87171;
            GradientDrawable g = new GradientDrawable(); g.setColor(peq ? 0xCC0E1829 : 0xF50E1829); g.setCornerRadius(18 * d); g.setStroke((int) Math.max(1, (peq ? 1 : 2.5f) * d), cor); v.setBackground(g); v.setTextColor(cor); v.setTextSize(peq ? 10 : 20); v.setAlpha(e == ABRINDO ? 0.45f : e == ESCUTANDO ? 0.8f : 1f); v.setText(s);
            int h = (int) ((peq ? 6 : 20) * d), w = (int) ((peq ? 3 : 10) * d); v.setPadding(h, w, h, w); agora = e; texto = s;
            if (nova) { int id = c.getResources().getIdentifier("status_bar_height", "dimen", "android"), topo = id > 0 ? c.getResources().getDimensionPixelSize(id) : (int) (28 * d);
                WindowManager.LayoutParams lp = new WindowManager.LayoutParams(-2, -2, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT); lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL; lp.y = topo + (int) (2 * d);
                wm = (WindowManager) c.getSystemService(Context.WINDOW_SERVICE); dono = c; wm.addView(v, lp); }
        } catch (Throwable x) { tira(); }
    }
    static void esconde() { if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) tira(); else Olhos.tela().post(Ouvindo::tira); }
    private static void tira() { vez++; View x = v; v = null; dono = null; agora = -1; ate = 0; if (x != null && wm != null) try { wm.removeViewImmediate(x); } catch (Throwable ignored) { } }
}
