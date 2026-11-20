package br.com.corridacerta;

import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Locale;

/**
 * 4.49: quando a 99 mostra que uma corrida terminou, o app pergunta "Você fez essa corrida?" (Sim / Não).
 * Sem resposta em 15 s fica registrada. "Não" tira a corrida dos ganhos.
 */
public final class Confirm99 {
    private Confirm99() {}
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static WindowManager manager;
    private static LinearLayout view;
    private static long token;

    public static void ask(final CopilotService s, final String id, final long cents) {
        MAIN.post(() -> {
            try {
                hide();
                float d = s.getResources().getDisplayMetrics().density;
                manager = (WindowManager) s.getSystemService(android.content.Context.WINDOW_SERVICE);
                view = new LinearLayout(s); view.setOrientation(LinearLayout.VERTICAL);
                GradientDrawable bg = new GradientDrawable(); bg.setColor(0xff111827); bg.setCornerRadius(18 * d); view.setBackground(bg);
                view.setPadding(Math.round(18 * d), Math.round(14 * d), Math.round(18 * d), Math.round(14 * d));
                TextView q = new TextView(s); q.setTextColor(0xffffffff); q.setTextSize(17); q.setTypeface(Typeface.DEFAULT_BOLD);
                q.setText("99 • Você fez a corrida de " + String.format(new Locale("pt", "BR"), "R$ %.2f", cents / 100.0) + "?");
                view.addView(q);
                LinearLayout row = new LinearLayout(s); row.setPadding(0, Math.round(10 * d), 0, 0);
                row.addView(button(s, d, "Sim", 0xff16a34a, () -> hide()), weight(d));
                row.addView(button(s, d, "Não", 0xffdc2626, () -> {
                    try { new Receipt99(s.getFilesDir()).correct(id, 0); Trail.log(s.getFilesDir(), "99", "motorista disse que não fez a corrida " + id + "; tirada dos ganhos"); } catch (Throwable ignored) { }
                    hide();
                }), weight(d));
                view.addView(row);
                WindowManager.LayoutParams p = new WindowManager.LayoutParams(s.getResources().getDisplayMetrics().widthPixels - Math.round(32 * d), -2,
                        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
                p.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL; p.y = Math.round(90 * d);
                manager.addView(view, p);
                final long mine = ++token;
                MAIN.postDelayed(() -> { if (mine == token) hide(); }, 15000);
            } catch (Throwable t) { hide(); }
        });
    }
    /** 4.57: a 99 mostrou a avaliação mas o app não viu o valor da corrida: "Quanto ganhou?" com campo de valor. */
    public static void askValue(final CopilotService s) {
        MAIN.post(() -> {
            try {
                hide();
                float d = s.getResources().getDisplayMetrics().density;
                manager = (WindowManager) s.getSystemService(android.content.Context.WINDOW_SERVICE);
                view = new LinearLayout(s); view.setOrientation(LinearLayout.VERTICAL);
                GradientDrawable bg = new GradientDrawable(); bg.setColor(0xff111827); bg.setCornerRadius(18 * d); view.setBackground(bg);
                view.setPadding(Math.round(18 * d), Math.round(14 * d), Math.round(18 * d), Math.round(14 * d));
                TextView q = new TextView(s); q.setTextColor(0xffffffff); q.setTextSize(17); q.setTypeface(Typeface.DEFAULT_BOLD);
                q.setText("99 • Corrida terminou. Quanto você ganhou?");
                view.addView(q);
                final android.widget.EditText field = new android.widget.EditText(s);
                field.setHint("R$ 0,00"); field.setHintTextColor(0xff94a3b8); field.setTextColor(0xffffffff); field.setTextSize(22);
                field.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
                field.setKeyListener(android.text.method.DigitsKeyListener.getInstance("0123456789,."));
                view.addView(field);
                LinearLayout row = new LinearLayout(s); row.setPadding(0, Math.round(8 * d), 0, 0);
                row.addView(button(s, d, "Salvar", 0xff16a34a, () -> {
                    try {
                        long c = RotaTotal.cents(field.getText().toString());
                        if (c > 0) { new Receipt99(s.getFilesDir()).manualValue(c, System.currentTimeMillis()); Trail.log(s.getFilesDir(), "99", "valor digitado: " + String.format(new Locale("pt", "BR"), "R$ %.2f", c / 100.0)); }
                    } catch (Throwable t) { try { Trail.log(s.getFilesDir(), "99", "valor digitado inválido: " + t.getMessage()); } catch (Throwable ignored) { } }
                    hide();
                }), weight(d));
                row.addView(button(s, d, "Não fiz", 0xff475569, () -> hide()), weight(d));
                view.addView(row);
                WindowManager.LayoutParams p = new WindowManager.LayoutParams(s.getResources().getDisplayMetrics().widthPixels - Math.round(32 * d), -2,
                        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSLUCENT);
                p.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL; p.y = Math.round(90 * d);
                p.softInputMode = WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN;
                manager.addView(view, p);
                field.requestFocus();
                final long mine = ++token;
                MAIN.postDelayed(() -> { if (mine == token && (field.getText().length() == 0)) hide(); }, 60000);
            } catch (Throwable t) { hide(); }
        });
    }
    private static LinearLayout.LayoutParams weight(float d) { LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Math.round(48 * d), 1); lp.setMargins(Math.round(4 * d), 0, Math.round(4 * d), 0); return lp; }
    private static TextView button(CopilotService s, float d, String label, int color, Runnable click) {
        TextView b = new TextView(s); b.setText(label); b.setTextSize(17); b.setTextColor(0xffffffff); b.setTypeface(Typeface.DEFAULT_BOLD); b.setGravity(Gravity.CENTER);
        GradientDrawable g = new GradientDrawable(); g.setColor(color); g.setCornerRadius(14 * d); b.setBackground(g);
        b.setOnClickListener(v -> click.run());
        return b;
    }
    static void hide() { token++; if (view != null && manager != null) try { manager.removeView(view); } catch (Throwable ignored) { } view = null; manager = null; }
}
