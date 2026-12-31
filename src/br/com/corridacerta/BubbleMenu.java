package br.com.corridacerta;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/** 5.87 (Eric, 02/12 20:33): tocar na bolinha abre um menu com pausar/ligar Rota e 99, liberar a pausa de corrida e abrir o painel,
 *  sem precisar entrar no app. */
public final class BubbleMenu {
    private BubbleMenu() { }
    private static View view; private static WindowManager wm;
    /** 5.114 (Eric, 05/12 17:31): o menu ficava preso na tela. Fecha sozinho em 12 s, com timer fora do menu, e rola se for maior que a tela. */
    static final long AUTO_CLOSE_MS = 12000;
    private static final android.os.Handler MAIN = new android.os.Handler(android.os.Looper.getMainLooper());
    private static final Runnable CLOSE = BubbleMenu::hide;

    /** 5.174 (Eric, 10/12 00:32, print da Gentilly: "3 botões que fazem a mesma coisa não faz sentido; as coisonas tampam toda a tela;
     *  pequenininho, profissional; o Dados da corrida tem que ser a primeira coisa"): menu em pílulas ao lado da bolinha, um botão redondo por ação. */
    static long liberouAt; private static long abriuEm; static final long DUPLO_MS = 700;
    public static void show(final Context c) {
        try {
            if (!(c instanceof AccessibilityService)) { open(c); return; }
            final long tq = android.os.SystemClock.uptimeMillis(); if (tq - abriuEm < DUPLO_MS) { abriuEm = 0; hide(); Comando.fala(c); return; } abriuEm = tq; // 5.272: dois toques = falar
            if (view != null) { hide(); return; } // tocar na bolinha com o menu aberto fecha o menu
            final float d = c.getResources().getDisplayMetrics().density;
            final int sw = c.getResources().getDisplayMetrics().widthPixels, sh = c.getResources().getDisplayMetrics().heightPixels;
            final int[] b = BubbleFace.screenRect();
            final boolean right = b == null || b[0] + b[2] / 2 > sw / 2; // bolinha na direita: botões na direita (igual a Gentilly)
            LinearLayout box = new LinearLayout(c); box.setOrientation(LinearLayout.VERTICAL); box.setGravity(right ? Gravity.END : Gravity.START);
            final long now = System.currentTimeMillis();

            // situação dos apps (pílula pequena)
            StringBuilder dots = new StringBuilder(); for (String a : new String[]{Conecta.N99, Conecta.UBER, Conecta.ROTA}) { int on = Jornada.status(a); dots.append(on == Conecta.ON ? "● " : on == Conecta.OFF ? "○ " : "◌ ").append(a).append("   "); }
            box.addView(pill(c, d, dots.toString().trim(), 0xFFCBD5E1, 12, right));

            box.addView(row(c, d, right, "Falar um comando", "🎤", 0xFFFACC15, () -> MAIN.postDelayed(() -> Comando.fala(c), 200))); // 5.272
            box.addView(faseRow(c, d, right));
            final Ultima.R ult = Ultima.get(now);
            box.addView(row(c, d, right, "Dados da corrida", "🚗", 0xFFFACC15, () -> { if (Ultima.get(System.currentTimeMillis()) != null) Ultima.show(c); else toast(c, "Nenhuma corrida aceita nas últimas 3 horas"); }));
            final int js = Jornada.state(c); String tm = Jornada.curto(Jornada.elapsed(c, now));
            if (js == Jornada.ANDAMENTO) box.addView(row(c, d, right, "Pausar jornada · " + tm, "⏸", 0xFFFBBF24, () -> Jornada.pausar(c, "bolinha")));
            else box.addView(row(c, d, right, js == Jornada.PAUSADA ? "Retomar jornada" : "Iniciar jornada", "▶", 0xFF4ADE80, () -> Jornada.iniciar(c, "bolinha")));
            if (js != Jornada.PARADA) box.addView(row(c, d, right, "Finalizar jornada", "■", 0xFFF87171, () -> Jornada.finalizar(c, "bolinha")));
            box.addView(row(c, d, right, "Bateria do carro", "🔋", 0xFF4ADE80, () -> openPainel(c, "bateria"))); // 5.239
            final boolean ac = Jornada.aceita(c), rj = Jornada.rejeita(c);
            box.addView(row(c, d, right, "Auto Aceita · " + (ac ? "Ligado" : "Desligado"), "⚡", ac ? 0xFF4ADE80 : 0xFF94A3B8, () -> { Jornada.setAceita(c, !ac); toast(c, ac ? "Auto Aceita desligado" : "Auto Aceita ligado"); said(c, ac ? "Auto aceita desligado" : "Auto aceita ligado", "Auto Aceita " + (ac ? "DESLIGADO" : "ligado") + " pela bolinha"); }));
            box.addView(row(c, d, right, "Auto Rejeita · " + (rj ? "Ligado" : "Desligado"), "✕", rj ? 0xFF4ADE80 : 0xFF94A3B8, () -> { Jornada.setRejeita(c, !rj); toast(c, rj ? "Auto Rejeita desligado (em corrida o X continua)" : "Auto Rejeita ligado"); }));
            // um botão só para liberar (antes eram 3): 1º toque libera; tocou de novo em até 3 min = força
            final boolean force = Bloqueio.forcarAgora(liberouAt, now); final int cut = Bloqueio.applied();
            box.addView(row(c, d, right, force ? "Forçar apps a voltar" : cut > 0 ? "Liberar apps · internet cortada" : "Liberar apps", "🔓", force ? 0xFFF87171 : 0xFFFBBF24, () -> {
                if (force) { Bloqueio.forcar(c); liberouAt = 0; toast(c, "Forçando: corte desligado por 15 min e apps ficando online"); }
                else { Bloqueio.releaseNow(c); liberouAt = System.currentTimeMillis(); toast(c, "Liberado. Se não voltar, toque de novo em Liberar para forçar"); } }));
            if (cut <= 0) box.addView(row(c, d, right, "Cortar internet dos outros apps", "🔒", 0xFFF87171, () -> toast(c, Bloqueio.cortaVoz(c)))); // 5.272
            if (Updater.available(c)) box.addView(row(c, d, right, "Atualizar para " + Updater.name(c), "⬆", 0xFF93C5FD, () -> openPainel(c, "atualizar"))); // 5.99
            box.addView(row(c, d, right, "Modo banco", "🏦", 0xFF93C5FD, () -> { Banco.liga(c, "bolinha"); toast(c, "Modo banco: pode abrir o banco. Para religar, toque no aviso da barra"); })); // 5.274
            box.addView(sizeRow(c, d, right));
            box.addView(row(c, d, right, "Abrir Corrida Certa", "↗", 0xFFFACC15, () -> open(c)));

            wm = (WindowManager) c.getSystemService(Context.WINDOW_SERVICE);
            WindowManager.LayoutParams lp = new WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSLUCENT);
            box.measure(View.MeasureSpec.makeMeasureSpec(sw, View.MeasureSpec.AT_MOST), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            int mw = box.getMeasuredWidth(), mh = box.getMeasuredHeight(), gap = (int) (8 * d);
            lp.gravity = Gravity.TOP | Gravity.START;
            if (b != null) {
                lp.x = right ? Math.max(0, b[0] + b[2] - mw) : Math.max(0, b[0]);
                int below = b[1] + b[3] + gap, above = b[1] - gap - mh;
                lp.y = below + mh <= sh ? below : above >= 0 ? above : Math.max(0, sh - mh);
            } else { lp.x = Math.max(0, sw - mw - gap); lp.y = Math.max(0, (sh - mh) / 2); }
            box.setOnTouchListener((v, e) -> { MAIN.removeCallbacks(CLOSE); MAIN.postDelayed(CLOSE, AUTO_CLOSE_MS); if (e.getAction() == android.view.MotionEvent.ACTION_OUTSIDE) { hide(); return true; } return false; });
            view = box; wm.addView(box, lp);
            MAIN.removeCallbacks(CLOSE); MAIN.postDelayed(CLOSE, AUTO_CLOSE_MS);
        } catch (Throwable t) { open(c); }
    }

    private static GradientDrawable rounded(int color, float radius) { GradientDrawable g = new GradientDrawable(); g.setColor(color); g.setCornerRadius(radius); return g; }
    private static TextView pill(Context c, float d, String text, int color, float sp, boolean right) {
        TextView t = new TextView(c); t.setText(text); t.setTextColor(color); t.setTextSize(sp); t.setSingleLine(true);
        t.setPadding((int) (12 * d), (int) (5 * d), (int) (12 * d), (int) (5 * d)); t.setBackground(rounded(0xEE0E1829, 14 * d));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2); lp.bottomMargin = (int) (4 * d); t.setLayoutParams(lp); return t;
    }
    /** Uma ação: pílula com o nome + botão redondo com o ícone. */
    private static View row(final Context c, float d, boolean right, String label, String icon, int iconColor, final Runnable action) {
        LinearLayout r = new LinearLayout(c); r.setOrientation(LinearLayout.HORIZONTAL); r.setGravity(Gravity.CENTER_VERTICAL);
        TextView t = new TextView(c); t.setText(label); t.setTextColor(0xFFF1F5F9); t.setTextSize(15); t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD); t.setSingleLine(true);
        t.setPadding((int) (14 * d), (int) (8 * d), (int) (14 * d), (int) (8 * d)); t.setBackground(rounded(0xF00E1829, 18 * d));
        TextView i = new TextView(c); i.setText(icon); i.setTextColor(iconColor); i.setTextSize(18); i.setGravity(Gravity.CENTER); i.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        GradientDrawable ib = new GradientDrawable(); ib.setShape(GradientDrawable.OVAL); ib.setColor(0xF0132036); ib.setStroke(Math.max(1, (int) d), 0x33FFFFFF); i.setBackground(ib);
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams((int) (44 * d), (int) (44 * d)), tp = new LinearLayout.LayoutParams(-2, -2);
        if (right) { tp.rightMargin = (int) (8 * d); r.addView(t, tp); r.addView(i, ip); } else { tp.leftMargin = (int) (8 * d); r.addView(i, ip); r.addView(t, tp); }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2); lp.topMargin = (int) (6 * d); r.setLayoutParams(lp);
        r.setOnClickListener(v -> { try { action.run(); } catch (Throwable ignored) { } hide(); });
        return r;
    }

    /** 5.272: as três fases, com a de agora em amarelo. */
    static View faseRow(final Context c, float d, boolean right) {
        LinearLayout r = new LinearLayout(c); r.setOrientation(LinearLayout.HORIZONTAL); r.setGravity(Gravity.CENTER_VERTICAL); final int at = Fases.atual(c);
        for (int f = 1; f <= 3; f++) { final int fase = f; TextView t = new TextView(c); t.setText("Fase " + f + "\n" + Fases.resumo(c, f)); t.setGravity(Gravity.CENTER); t.setTextSize(14); t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD); t.setTextColor(f == at ? 0xFF0B1220 : 0xFFF1F5F9);
            t.setPadding((int) (12 * d), (int) (7 * d), (int) (12 * d), (int) (7 * d)); t.setBackground(rounded(f == at ? 0xFFFACC15 : 0xF00E1829, 16 * d)); t.setOnClickListener(v -> { try { Fases.muda(c, fase, "bolinha"); toast(c, "Fase " + fase + ": a partir de " + Fases.resumo(c, fase) + "/km"); } catch (Throwable ignored) { } hide(); });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2); if (f > 1) p.leftMargin = (int) (6 * d); r.addView(t, p); }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2); lp.topMargin = (int) (6 * d); r.setLayoutParams(lp); return r;
    }

    /** 5.171/5.174: tamanho da bolinha de 10 a 40, numa pílula com − e + (não fecha o menu). */
    static View sizeRow(final Context c, float d, boolean right) {
        LinearLayout r = new LinearLayout(c); r.setOrientation(LinearLayout.HORIZONTAL); r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding((int) (6 * d), (int) (4 * d), (int) (6 * d), (int) (4 * d)); r.setBackground(rounded(0xF00E1829, 18 * d));
        final TextView t = new TextView(c); t.setTextColor(0xFFF1F5F9); t.setTextSize(14); t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD); t.setGravity(Gravity.CENTER);
        final int[] cur = {BubbleFace.level(c)}; final Runnable show = () -> t.setText("Bolinha " + cur[0]); show.run();
        for (final int sign : new int[]{-1, 1}) {
            TextView b = new TextView(c); b.setText(sign < 0 ? "−" : "+"); b.setTextColor(0xFFFACC15); b.setTextSize(20); b.setGravity(Gravity.CENTER); b.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            GradientDrawable bb = new GradientDrawable(); bb.setShape(GradientDrawable.OVAL); bb.setColor(0xFF1B2A45); b.setBackground(bb);
            b.setOnClickListener(v -> { cur[0] = Math.max(BubbleFace.LEVEL_MIN, Math.min(BubbleFace.LEVEL_MAX, cur[0] + sign * 2)); BubbleFace.setLevel(c, cur[0]); show.run(); MAIN.removeCallbacks(CLOSE); MAIN.postDelayed(CLOSE, AUTO_CLOSE_MS); });
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams((int) (36 * d), (int) (36 * d));
            if (sign < 0) { r.addView(b, bp); LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams((int) (92 * d), -2); r.addView(t, tp); } else r.addView(b, bp);
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2); lp.topMargin = (int) (6 * d); r.setLayoutParams(lp);
        return r;
    }

    /** 5.94 (Eric, 03/12): esconde a bolinha, espera o menu sumir e pede o print ao Android (ação do serviço de acessibilidade). */
    static void printSem(final Context c) {
        if (!(c instanceof AccessibilityService) || android.os.Build.VERSION.SDK_INT < 28) { toast(c, "Este Android não deixa tirar o print por aqui"); return; }
        BubbleFace.hideFor(5000);
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            try { if (!((AccessibilityService) c).performGlobalAction(9 /* GLOBAL_ACTION_TAKE_SCREENSHOT */)) toast(c, "Não consegui tirar o print"); } catch (Throwable t) { toast(c, "Não consegui tirar o print"); }
        }, 700);
    }

    /** 5.115: pausar/ligar fala e fica no diagnóstico (antes não deixava rastro). */
    private static void said(Context c, String voice, String logLine) {
        try { Voz.say(c, voice); } catch (Throwable ignored) { }
        try { Trail.log(c.getFilesDir(), "menu", logLine); } catch (Throwable ignored) { }
        try { BubbleFace.refresh(); } catch (Throwable ignored) { }
    }

    private static void toast(Context c, String s) { try { Toast.makeText(c, s, Toast.LENGTH_SHORT).show(); } catch (Throwable ignored) { } }

    public static void hide() {
        MAIN.removeCallbacks(CLOSE);
        View v = view; view = null; if (v == null) return;
        try { if (wm != null) { wm.removeViewImmediate(v); return; } } catch (Throwable ignored) { }
        try { v.setVisibility(View.GONE); } catch (Throwable ignored) { } // se o Android não deixar remover, pelo menos some e não segura toque
        try { if (wm != null) wm.removeView(v); } catch (Throwable ignored) { }
    }

    private static void openPainel(Context c, String extra) {
        try { Intent i = new Intent(); i.setClassName(c, "br.com.corridacerta.Painel"); i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP); i.putExtra(extra, true); c.startActivity(i); } catch (Throwable ignored) { }
    }
    private static void openSale(Context c) {
        try { Intent i = new Intent(); i.setClassName(c, "br.com.corridacerta.Painel"); i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP); i.putExtra("venda", true); c.startActivity(i); } catch (Throwable ignored) { }
    }
    private static void open(Context c) {
        try { Intent i = new Intent(); i.setClassName(c, "br.com.corridacerta.Painel"); i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); c.startActivity(i); } catch (Throwable ignored) { }
    }
}
