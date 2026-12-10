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

    /** 5.159 (Eric, 09/12 05:57): "a bolinha tá grande demais, tem que ter um regulador". Tamanhos em dp; padrão Pequena. */
    public static final String PREF_SIZE = "bubble_size";
    public static final String[] SIZE_NAMES = {"Mini", "Pequena", "Média", "Grande"};
    public static final float[] SIZES = {38f, 46f, 54f, 62f};
    public static final int SIZE_DEFAULT = 1;
    public static int sizeIndex(Context c) { try { int i = Store.prefs(c).getInt(PREF_SIZE, SIZE_DEFAULT); return i < 0 || i >= SIZES.length ? SIZE_DEFAULT : i; } catch (Throwable t) { return SIZE_DEFAULT; } }
    /** 5.171 (Eric, 09/12 22:39: "um regulador de tamanho de 10 até 40"): tamanho em número, 10 a 40. 20 = a Pequena de antes (46 dp). */
    public static final String PREF_LEVEL = "bubble_nivel"; public static final int LEVEL_MIN = 10, LEVEL_MAX = 40;
    public static float dpOf(int level) { return 22f + 1.2f * Math.max(LEVEL_MIN, Math.min(LEVEL_MAX, level)); }
    public static int levelOfIndex(int i) { return Math.round((SIZES[Math.max(0, Math.min(SIZES.length - 1, i))] - 22f) / 1.2f); }
    public static int level(Context c) { try { android.content.SharedPreferences p = Store.prefs(c); int l = p.getInt(PREF_LEVEL, -1); if (l < 0) l = levelOfIndex(sizeIndex(c)); return Math.max(LEVEL_MIN, Math.min(LEVEL_MAX, l)); } catch (Throwable t) { return levelOfIndex(SIZE_DEFAULT); } }
    /** Chamado pelo Overlay (smali) ao montar a bolinha. */
    public static float sizeDp(Context c) { return dpOf(level(c)); }
    public static void setLevel(Context c, int l) { try { Store.prefs(c).edit().putInt(PREF_LEVEL, Math.max(LEVEL_MIN, Math.min(LEVEL_MAX, l))).apply(); } catch (Throwable ignored) { } applyNow(); }
    /** Pura: tamanho da letra para a bolinha de 'dp' com o texto 't' (na de 62 era 20/16). */
    public static float textSp(float dp, String t) { float base = t != null && t.length() <= 3 ? 20f : 16f; return Math.max(9f, Math.round(base * dp / 62f * 2f) / 2f); }
    /** Muda o tamanho e aplica na hora na bolinha que está na tela. */
    public static void setSize(Context c, int i) {
        try { Store.prefs(c).edit().putInt(PREF_SIZE, Math.max(0, Math.min(SIZES.length - 1, i))).putInt(PREF_LEVEL, levelOfIndex(i)).apply(); } catch (Throwable ignored) { }
        applyNow();
    }
    static void applyNow() {
        final TextView v = ref.get(); if (v == null) return;
        try { v.post(() -> { try {
            float d = v.getResources().getDisplayMetrics().density; int px = Math.round(sizeDp(v.getContext()) * d);
            android.view.ViewGroup.LayoutParams lp = v.getLayoutParams();
            if (lp != null) { lp.width = px; lp.height = px; ((android.view.WindowManager) v.getContext().getSystemService(Context.WINDOW_SERVICE)).updateViewLayout(v, lp); }
            apply(v);
        } catch (Throwable ignored) { } }); } catch (Throwable ignored) { }
    }

    /** Pura (testável): o texto da bolinha. */
    public static String label(Compensa.Result r) {
        if (r == null || r.rides == 0) return "R$";
        if (r.faltam <= 0) return "✓";
        if (r.faltam > Compensa.MANY) return "-" + Math.round(-r.saldoCents / 100.0); // 5.105: faltam R$30 -> "-30"
        return r.feitas() + "/" + r.total;
    }

    /** 5.115 (Eric, 05/12 21:20): a 99 ficou pausada horas sem ninguém notar. Pura (testável): texto da bolinha quando algo está pausado. */
    public static String paused(boolean rotaOn, boolean n99On) {
        if (!rotaOn && !n99On) return "⏸";
        if (!n99On) return "⏸99";
        if (!rotaOn) return "⏸R";
        return null;
    }

    public static void apply(final TextView v) {
        if (v == null) return;
        ref = new WeakReference<>(v);
        try {
            Context c = v.getContext();
            Compensa.Result r = Compensa.cached(c);
            boolean rotaOn = Rota77App.automatic(c), n99On = Store.prefs(c).getBoolean(Negocia99.PREF, false);
            boolean on = rotaOn && n99On; // 5.115: qualquer um pausado deixa a bolinha cinza com o nome do pausado
            String t = paused(rotaOn, n99On); if (t == null) t = label(r);
            int col = !on ? GRAY : (r != null && r.faltam > 0) ? AMBER : GREEN;
            v.setText(t);
            v.setTextSize(textSp(sizeDp(c), t)); // 5.159: acompanha o tamanho da bolinha
            v.setTextColor(col);
            Drawable bg = v.getBackground();
            if (bg instanceof GradientDrawable) ((GradientDrawable) bg).setStroke(Math.round((sizeDp(c) < 50 ? 2 : 3) * c.getResources().getDisplayMetrics().density), col);
            v.setContentDescription((r == null ? "Calculando" : r.line()) + (on ? "" : (!n99On ? " • 99 pausada" : "") + (!rotaOn ? " • Rota pausado" : "")) + ". Toque para abrir o menu.");
        } catch (Throwable ignored) { }
        if (looping.get() != v) {
            looping = new WeakReference<>(v);
            v.postDelayed(new Runnable() { @Override public void run() {
                if (looping.get() != v) return;
                try { Compensa.invalidate(); apply(v); Updater.maybeCheck(v.getContext(), Updater.EVERY_MS); } catch (Throwable ignored) { }
                v.postDelayed(this, EVERY_MS);
            } }, EVERY_MS);
        }
    }

    /** 5.98 (Eric, 04/12): fora do Rota a bolinha sumia; na 99 ela também fica (com o contador). */
    public static void outsideRide(CopilotService s, Overlay o) {
        if (o == null) return;
        try {
            android.view.accessibility.AccessibilityNodeInfo r = Rota77Acceptor.negotiationRoot(s);
            boolean on99 = r != null && Receipt99Reader.is99(r.getPackageName()) && Store.prefs(s).getBoolean("bubble", true);
            if (on99) o.showBubble(); else o.hideBubble();
        } catch (Throwable t) { try { o.hideBubble(); } catch (Throwable ignored) { } }
    }

    /** 5.115: atualiza na hora (depois de pausar/ligar pelo menu). */
    /** 5.174: onde a bolinha está na tela {x, y, largura, altura}, ou null. */
    public static int[] screenRect() { TextView v = ref.get(); if (v == null || !v.isAttachedToWindow()) return null; int[] l = new int[2]; v.getLocationOnScreen(l); return new int[]{l[0], l[1], v.getWidth(), v.getHeight()}; }
    public static void refresh() { final TextView v = ref.get(); if (v != null) try { v.post(() -> apply(v)); } catch (Throwable ignored) { } }

    /** Esconde a bolinha por 'ms' (para tirar print sem ela). */
    public static void hideFor(long ms) {
        final TextView v = ref.get(); if (v == null) return;
        try { v.setVisibility(View.INVISIBLE); v.postDelayed(() -> v.setVisibility(View.VISIBLE), ms); } catch (Throwable ignored) { }
    }
}
