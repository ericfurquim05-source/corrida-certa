package br.com.corridacerta;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.TextView;
import java.lang.ref.WeakReference;

/** 5.94 (Eric, 03/12 17:14): a bolinha mostra o contador de compensação ("0/6" = faltam 6 corridinhas a R$2,50/km para a
 *  média do dia voltar a R$2,10/km; "✓" = em dia) e se atualiza sozinha a cada 30 s. Também some por alguns segundos
 *  para o "Print sem a bolinha" do menu. */
public final class BubbleFace {
    private BubbleFace() { }
    private static WeakReference<TextView> ref = new WeakReference<>(null);
    private static WeakReference<TextView> looping = new WeakReference<>(null);
    static final long EVERY_MS = 30_000L;
    private static final int GREEN = 0xFF22C55E, AMBER = 0xFFF6AD55, GRAY = 0xFFA0AEC0;

    /** Pura (testável): o texto da bolinha. */
    public static String label(Compensa.Result r) {
        if (r == null || r.rides == 0) return "R$";
        if (r.faltam <= 0) return "✓";
        return r.feitas() + "/" + r.total;
    }

    public static void apply(final TextView v) {
        if (v == null) return;
        ref = new WeakReference<>(v);
        try {
            Context c = v.getContext();
            Compensa.Result r = Compensa.cached(c);
            String t = label(r);
            boolean on = Rota77App.automatic(c) || Store.prefs(c).getBoolean(Negocia99.PREF, false);
            int col = !on ? GRAY : r.faltam > 0 ? AMBER : GREEN;
            v.setText(t);
            v.setTextSize(t.length() <= 3 ? 19 : 15);
            v.setTextColor(col);
            Drawable bg = v.getBackground();
            if (bg instanceof GradientDrawable) ((GradientDrawable) bg).setStroke(Math.round(3 * c.getResources().getDisplayMetrics().density), col);
            v.setContentDescription(r.line() + (on ? "" : " • robôs pausados") + ". Toque para abrir o menu.");
        } catch (Throwable ignored) { }
        if (looping.get() != v) {
            looping = new WeakReference<>(v);
            v.postDelayed(new Runnable() { @Override public void run() {
                if (looping.get() != v) return;
                try { Compensa.invalidate(); apply(v); } catch (Throwable ignored) { }
                v.postDelayed(this, EVERY_MS);
            } }, EVERY_MS);
        }
    }

    /** Esconde a bolinha por 'ms' (para tirar print sem ela). */
    public static void hideFor(long ms) {
        final TextView v = ref.get(); if (v == null) return;
        try { v.setVisibility(View.INVISIBLE); v.postDelayed(() -> v.setVisibility(View.VISIBLE), ms); } catch (Throwable ignored) { }
    }
}
