package br.com.corridacerta;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;

/** 5.285: nomes grandes na tela quando a agenda tem mais de um: dá para dizer "o primeiro" ou tocar uma vez. Some sozinho. */
public final class Escolha {
    private Escolha() { }
    interface Tocou { void em(int i); }
    private static View v; private static WindowManager wm; private static int vez;
    static void mostra(Context c, List<String> nomes, Tocou t) { mostra(c, nomes, t, true); } static void mostra(final Context c, final List<String> nomes, final Tocou t, final boolean numera) { Olhos.tela().post(() -> ja(c, nomes, t, numera)); }
    private static void ja(Context c, List<String> nomes, final Tocou t, boolean numera) {
        tiraJa(); if (!(c instanceof AccessibilityService)) return; try { final int eu = ++vez; float d = c.getResources().getDisplayMetrics().density; LinearLayout b = new LinearLayout(c); b.setOrientation(LinearLayout.VERTICAL); int p = (int) (12 * d); b.setPadding(p, p, p, p); GradientDrawable g = new GradientDrawable(); g.setColor(0xF50E1829); g.setCornerRadius(20 * d); g.setStroke((int) (2 * d), 0xFFFACC15); b.setBackground(g);
            for (int i = 0; i <= nomes.size(); i++) { final int k = i; boolean sair = i == nomes.size(); TextView x = new TextView(c); x.setText(sair ? "Cancelar" : (numera ? (i + 1) + ".  " : "") + nomes.get(i)); x.setTextSize(sair ? 16 : 21); x.setMaxLines(1); x.setEllipsize(android.text.TextUtils.TruncateAt.END); x.setTextColor(sair ? 0xFFF87171 : 0xFFF1F5F9); x.setGravity(Gravity.CENTER_VERTICAL); x.setMinHeight((int) ((sair ? 44 : 60) * d)); x.setPadding((int) (16 * d), 0, (int) (16 * d), 0); GradientDrawable f = new GradientDrawable(); f.setColor(sair ? 0x00000000 : 0xFF1E293B); f.setCornerRadius(14 * d); x.setBackground(f); LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.bottomMargin = (int) (6 * d); x.setOnClickListener(w -> { if (eu != vez) return; tiraJa(); t.em(sair_(k, nomes.size())); }); b.addView(x, lp); }
            WindowManager.LayoutParams lp = new WindowManager.LayoutParams((int) (c.getResources().getDisplayMetrics().widthPixels * 0.86f), -2, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSLUCENT); lp.gravity = Gravity.CENTER; wm = (WindowManager) c.getSystemService(Context.WINDOW_SERVICE); wm.addView(b, lp); v = b; Olhos.tela().postDelayed(() -> { if (eu == vez) tiraJa(); }, 30_000L);
        } catch (Throwable e) { tiraJa(); }
    }
    private static int sair_(int k, int n) { return k == n ? -1 : k; }
    static void tira() { Olhos.tela().post(Escolha::tiraJa); } private static void tiraJa() { vez++; View x = v; v = null; if (x != null) try { wm.removeViewImmediate(x); } catch (Throwable ignored) { } }
}
