package br.com.corridacerta;

import android.accessibilityservice.AccessibilityService;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import br.com.corridacerta.core.Analyzer;
import br.com.corridacerta.core.Offer;

/** Cartão flutuante que aparece por cima do app de corrida. Arraste para mover, toque para fechar. */
public final class Overlay {
    public static final int GREEN = 0xFF22C55E, YELLOW = 0xFFFACC15, RED = 0xFFEF4444, GREY = 0xFF9CA3AF;

    private final AccessibilityService ctx;
    private final WindowManager wm;
    private LinearLayout root;
    private WindowManager.LayoutParams lp;
    private boolean added;

    public Overlay(AccessibilityService ctx) {
        this.ctx = ctx;
        this.wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
    }

    public static int color(int level) {
        return level == Analyzer.GREEN ? GREEN : level == Analyzer.YELLOW ? YELLOW : level == Analyzer.RED ? RED : GREY;
    }

    private int dp(float v) {
        return Math.round(v * ctx.getResources().getDisplayMetrics().density);
    }

    public boolean isShowing() {
        return added;
    }

    public void show(Offer o, Analyzer.Result a) {
        if (root == null) create();
        root.removeAllViews();

        // Cartão inteiro na cor do veredito: dá para ver de relance, sem ler nada
        int bgc = a.verdict == Analyzer.GREEN ? 0xFF15A34A : a.verdict == Analyzer.RED ? 0xFFDC2626 : 0xFFEAB308;
        int fg = a.verdict == Analyzer.YELLOW ? Color.BLACK : Color.WHITE;
        int fgSoft = a.verdict == Analyzer.YELLOW ? 0xCC000000 : 0xE6FFFFFF;
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgc);
        bg.setCornerRadius(dp(22));
        bg.setStroke(dp(3), 0x66000000);
        root.setBackground(bg);

        // Linha 1: ACEITA / RECUSA bem grande + valor da corrida
        LinearLayout top = new LinearLayout(ctx);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        String word = a.verdict == Analyzer.GREEN ? "✓ ACEITA" : a.verdict == Analyzer.RED ? "✕ RECUSA" : "? ANALISA";
        TextView big = text(word, 34, fg, true);
        top.addView(big, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(text("R$ " + Analyzer.money(o.price), 22, fg, true));
        root.addView(top);

        // Linha 2: os dois números que importam
        TextView nums = text("R$ " + Analyzer.dec(a.rsKm, 2) + "/km   ·   R$ " + Analyzer.dec(a.rsHour, 0) + "/h", 22, fg, true);
        nums.setPadding(0, dp(2), 0, dp(4));
        root.addView(nums);

        // Linha 3: detalhes pequenos
        String det = o.platformLabel() + (o.category != null ? " " + o.category : "")
                + "  ·  " + Analyzer.dec(o.totalKm(), 1) + " km  ·  " + Analyzer.duration(o.totalMin())
                + (Double.isNaN(o.rating) ? "" : "  ·  ★ " + Analyzer.dec(o.rating, 2))
                + "  ·  lucro R$ " + Analyzer.money(a.profit);
        root.addView(text(det, 13, fgSoft, false));

        if (!a.reasons.isEmpty()) {
            TextView rs = text("⚠ " + String.join(" · ", a.reasons), 13, fg, true);
            rs.setPadding(0, dp(4), 0, 0);
            root.addView(rs);
        }

        if (!added) {
            try {
                wm.addView(root, lp);
                added = true;
            } catch (Exception ignored) {
            }
        }
    }

    public void hide() {
        if (root != null && added) {
            added = false;
            try {
                wm.removeView(root);
            } catch (Exception ignored) {
            }
        }
    }

    // ---------- Bolinha indicadora: mostra que o copiloto está vigiando ----------
    private TextView bubble;
    private WindowManager.LayoutParams blp;
    private boolean bubbleAdded;

    @SuppressLint("ClickableViewAccessibility")
    public void showBubble() {
        if (bubbleAdded) return;
        if (bubble == null) {
            bubble = new TextView(ctx);
            bubble.setText("R$");
            bubble.setTextSize(12);
            bubble.setTextColor(GREEN);
            bubble.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            bubble.setGravity(Gravity.CENTER);
            GradientDrawable g = new GradientDrawable();
            g.setShape(GradientDrawable.OVAL);
            g.setColor(0xE6111214);
            g.setStroke(dp(2), GREEN);
            bubble.setBackground(g);
            blp = new WindowManager.LayoutParams(dp(40), dp(40),
                    WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                    PixelFormat.TRANSLUCENT);
            blp.gravity = Gravity.TOP | Gravity.END;
            blp.x = dp(10);
            blp.y = Store.prefs(ctx).getInt("bubbleY", dp(260));
            bubble.setOnTouchListener(new View.OnTouchListener() {
                float downY;
                int startY;

                @Override
                public boolean onTouch(View v, MotionEvent e) {
                    if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
                        downY = e.getRawY();
                        startY = blp.y;
                        return true;
                    }
                    if (e.getActionMasked() == MotionEvent.ACTION_MOVE) {
                        blp.y = Math.max(0, startY + (int) (e.getRawY() - downY));
                        try { wm.updateViewLayout(bubble, blp); } catch (Exception ignored) { }
                        return true;
                    }
                    if (e.getActionMasked() == MotionEvent.ACTION_UP) {
                        Store.prefs(ctx).edit().putInt("bubbleY", blp.y).apply();
                        return true;
                    }
                    return false;
                }
            });
        }
        try {
            wm.addView(bubble, blp);
            bubbleAdded = true;
        } catch (Exception ignored) {
        }
    }

    public boolean isBubbleShowing() {
        return bubbleAdded;
    }

    public void hideBubble() {
        if (bubble != null && bubbleAdded) {
            bubbleAdded = false;
            try { wm.removeView(bubble); } catch (Exception ignored) { }
        }
    }

    private LinearLayout metric(String label, String value, int level) {
        LinearLayout cell = new LinearLayout(ctx);
        cell.setOrientation(LinearLayout.HORIZONTAL);
        cell.setGravity(Gravity.CENTER_VERTICAL);
        cell.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        View bar = new View(ctx);
        bar.setBackgroundColor(color(level));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(4), dp(34));
        blp.rightMargin = dp(6);
        cell.addView(bar, blp);

        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        col.addView(text(label, 10, GREY, false));
        col.addView(text(value, 22, Color.WHITE, true));
        cell.addView(col);
        return cell;
    }

    private TextView text(String s, float sp, int color, boolean bold) {
        TextView t = new TextView(ctx);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setSingleLine(false);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    @SuppressLint("ClickableViewAccessibility")
    private void create() {
        root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(12), dp(18), dp(14));
        

        int screenW0 = ctx.getResources().getDisplayMetrics().widthPixels;
        lp = new WindowManager.LayoutParams(
                screenW0 - dp(24),
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        int screenW = ctx.getResources().getDisplayMetrics().widthPixels;
        lp.x = Store.prefs(ctx).getInt("overlayX2", dp(12));
        lp.y = Store.prefs(ctx).getInt("overlayY2", dp(90));

        root.setOnTouchListener(new View.OnTouchListener() {
            float downX, downY;
            int startX, startY;
            boolean moved;

            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downX = e.getRawX();
                        downY = e.getRawY();
                        startX = lp.x;
                        startY = lp.y;
                        moved = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float dx = e.getRawX() - downX, dy = e.getRawY() - downY;
                        if (Math.abs(dx) > dp(6) || Math.abs(dy) > dp(6)) moved = true;
                        if (moved) {
                            lp.x = Math.max(0, startX + (int) dx);
                            lp.y = Math.max(0, startY + (int) dy);
                            try {
                                wm.updateViewLayout(root, lp);
                            } catch (Exception ignored) {
                            }
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (moved) {
                            Store.prefs(ctx).edit().putInt("overlayX2", lp.x).putInt("overlayY2", lp.y).apply();
                        } else {
                            hide();
                        }
                        return true;
                }
                return false;
            }
        });
    }
}
