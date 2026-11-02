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
        int vc = color(a.verdict);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xF2111214);
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(2), vc);
        root.setBackground(bg);

        // Linha 1: plataforma, categoria, tempo e distância totais
        String head = o.platformLabel() + (o.category != null ? " · " + o.category : "")
                + "   " + Analyzer.duration(o.totalMin()) + " · " + Analyzer.dec(o.totalKm(), 1) + " km";
        root.addView(text(head, 12, 0xFFD1D5DB, false));

        // Linha 2: R$/km | R$/hora | Nota
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(4), 0, dp(6));
        row.addView(metric("R$/km", Analyzer.dec(a.rsKm, 2), a.levelKm));
        row.addView(metric("R$/hora", Analyzer.dec(a.rsHour, 0), a.levelHour));
        row.addView(metric("Nota", Double.isNaN(o.rating) ? "–" : Analyzer.dec(o.rating, 2), a.levelRating));
        root.addView(row);

        // Linha 3: veredito + lucro
        LinearLayout row3 = new LinearLayout(ctx);
        row3.setOrientation(LinearLayout.HORIZONTAL);
        row3.setGravity(Gravity.CENTER_VERTICAL);
        TextView chip = text(a.verdictLabel(), 12, a.verdict == Analyzer.YELLOW ? Color.BLACK : Color.WHITE, true);
        GradientDrawable cbg = new GradientDrawable();
        cbg.setColor(vc);
        cbg.setCornerRadius(dp(20));
        chip.setBackground(cbg);
        chip.setPadding(dp(10), dp(3), dp(10), dp(3));
        row3.addView(chip);
        TextView profit = text("  R$ " + Analyzer.money(o.price) + "  ·  lucro R$ " + Analyzer.money(a.profit)
                + " (" + Math.round(a.profitPct * 100) + "%)", 12, Color.WHITE, false);
        row3.addView(profit);
        root.addView(row3);

        if (!a.reasons.isEmpty()) {
            TextView rs = text("⚠ " + String.join(" · ", a.reasons), 11, YELLOW, false);
            rs.setPadding(0, dp(5), 0, 0);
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
        root.setPadding(dp(12), dp(8), dp(12), dp(10));
        root.setMinimumWidth(dp(280));

        lp = new WindowManager.LayoutParams(
                dp(300),
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        int screenW = ctx.getResources().getDisplayMetrics().widthPixels;
        lp.x = Store.prefs(ctx).getInt("overlayX", Math.max(0, (screenW - dp(300)) / 2));
        lp.y = Store.prefs(ctx).getInt("overlayY", dp(150));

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
                            Store.prefs(ctx).edit().putInt("overlayX", lp.x).putInt("overlayY", lp.y).apply();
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
