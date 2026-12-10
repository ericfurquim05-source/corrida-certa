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

    public static void show(final Context c) {
        try {
            if (!(c instanceof AccessibilityService)) { open(c); return; }
            if (view != null) { hide(); return; } // tocar na bolinha com o menu aberto fecha o menu
            final float d = c.getResources().getDisplayMetrics().density;
            LinearLayout box = new LinearLayout(c); box.setOrientation(LinearLayout.VERTICAL);
            int pad = (int) (14 * d); box.setPadding(pad, pad, pad, pad);
            GradientDrawable bg = new GradientDrawable(); bg.setColor(0xF0121826); bg.setCornerRadius(18 * d); box.setBackground(bg);
            LinearLayout head = new LinearLayout(c); head.setOrientation(LinearLayout.HORIZONTAL); head.setGravity(Gravity.CENTER_VERTICAL);
            TextView title = new TextView(c); title.setText("Corrida Certa"); title.setTextColor(0xFFFFFFFF); title.setTextSize(17); head.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
            TextView x = new TextView(c); x.setText("✕"); x.setTextColor(0xFFFFFFFF); x.setTextSize(22); x.setPadding((int) (14 * d), (int) (4 * d), (int) (6 * d), (int) (4 * d)); x.setOnClickListener(v -> hide()); head.addView(x);
            head.setPadding(0, 0, 0, (int) (8 * d)); box.addView(head);
            try { Compensa.Result cr = Compensa.cached(c); if (cr == null) throw new IllegalStateException(); TextView cl = new TextView(c); cl.setText(cr.line()); cl.setTextColor(cr.faltam > 0 ? 0xFFFBD38D : 0xFF9AE6B4); cl.setTextSize(14); cl.setPadding(0, 0, 0, (int) (6 * d)); box.addView(cl); } catch (Throwable ignored) { } // 5.90

            { // 5.170: jornada e situação dos apps
                final int js = Jornada.state(c); String tm = Jornada.hms(Jornada.elapsed(c, System.currentTimeMillis()));
                StringBuilder dots = new StringBuilder(); for (String a : new String[]{Conecta.N99, Conecta.UBER, Conecta.ROTA}) { int on = Jornada.status(a); dots.append(on == Conecta.ON ? "● " : on == Conecta.OFF ? "○ " : "◌ ").append(a).append(on == Conecta.ON ? " on   " : on == Conecta.OFF ? " off   " : "   "); }
                TextView dl = new TextView(c); dl.setText(dots.toString().trim()); dl.setTextColor(0xFFCBD5E1); dl.setTextSize(13); dl.setPadding(0, 0, 0, (int) (6 * d)); box.addView(dl);
                if (js != Jornada.ANDAMENTO) box.addView(item(c, d, js == Jornada.PAUSADA ? "▶ Retomar jornada" : "▶ Iniciar jornada", (js == Jornada.PAUSADA ? "Pausada em " + tm + " • " : "") + "Fica online na 99, Uber e Rota e liga o automático", 0xFF2F855A, () -> Jornada.iniciar(c, "bolinha")));
                if (js == Jornada.ANDAMENTO) box.addView(item(c, d, "⏸ Pausar jornada", "Em andamento: " + tm + " • desliga 99, Uber e Rota", 0xFFB7791F, () -> Jornada.pausar(c, "bolinha")));
                if (js != Jornada.PARADA) box.addView(item(c, d, "⏹ Finalizar jornada", "Tempo: " + tm + " • desliga 99, Uber e Rota", 0xFF9C4221, () -> Jornada.finalizar(c, "bolinha")));
                final boolean ac = Jornada.aceita(c), rj = Jornada.rejeita(c);
                box.addView(item(c, d, (ac ? "✓" : "✕") + " Auto Aceita", ac ? "Ligado: aceita e negocia sozinho (Rota e 99) • toque para desligar" : "Desligado • toque para ligar", ac ? 0xFF2F855A : 0xFF4A5568, () -> { Jornada.setAceita(c, !ac); toast(c, ac ? "Auto Aceita desligado" : "Auto Aceita ligado"); }));
                box.addView(item(c, d, (rj ? "✓" : "✕") + " Auto Rejeita", rj ? "Ligado: X nas ruins • toque para desligar" : "Desligado (em corrida o X continua) • toque para ligar", rj ? 0xFF2F855A : 0xFF4A5568, () -> { Jornada.setRejeita(c, !rj); toast(c, rj ? "Auto Rejeita desligado" : "Auto Rejeita ligado"); }));
            }
            final boolean rota = Rota77App.automatic(c);
            final boolean n99 = Store.prefs(c).getBoolean(Negocia99.PREF, false);
            String busy = null; try { busy = Busy.status(c); } catch (Throwable ignored) { }

            box.addView(item(c, d, rota ? "⏸ Pausar Rota 77" : "▶ Ligar Rota 77", rota ? "Rota está no automático" : "Rota está pausado", rota ? 0xFF2F855A : 0xFF9C4221, () -> {
                Rota77App.setAutomatic(c, !rota); toast(c, rota ? "Rota 77 pausado" : "Rota 77 no automático"); said(c, rota ? "Rota pausado" : "Rota ligado", rota ? "Rota PAUSADO pelo menu da bolinha" : "Rota ligado pelo menu da bolinha"); }));
            box.addView(item(c, d, n99 ? "⏸ Pausar 99" : "▶ Ligar 99 (aceita e negocia)", n99 ? "99 aceitando e negociando sozinho" : "99 pausada", n99 ? 0xFF2F855A : 0xFF9C4221, () -> {
                Store.prefs(c).edit().putBoolean(Negocia99.PREF, !n99).apply(); try { Negocia99.load(c); } catch (Throwable ignored) { } toast(c, n99 ? "99 pausada" : "99 aceitando e negociando sozinho"); said(c, n99 ? "Noventa e nove pausada" : "Noventa e nove ligada", n99 ? "99 PAUSADA pelo menu da bolinha" : "99 ligada pelo menu da bolinha"); }));
            final int cut = Bloqueio.applied(); /* 5.159 (Eric 06:00): o religar fica sempre na bolinha */
            box.addView(item(c, d, "📶 Religar internet dos apps", cut > 0 ? "Cortada: " + Bloqueio.names(cut) + " • só religa a internet (ofertas seguem com X na corrida)" : "Internet dos apps ligada", cut > 0 ? 0xFF2F855A : 0xFF3A4A3F, () -> { Bloqueio.releaseInternet(c); toast(c, "Internet de volta em todos os apps"); })); // 5.157
            { // 5.171 (Eric, 09/12 22:39: "deixa a bolinha também liberar aplicativos; caso não venha funcionar, forçar")
                final String why = busy;
                box.addView(item(c, d, "🔓 Liberar aplicativos", why != null ? why + " • libera a corrida e a internet" : "Solta a trava de corrida e religa a internet dos apps", 0xFFB7791F, () -> { Bloqueio.releaseNow(c); toast(c, "Liberado: volta a aceitar e negociar e a internet volta"); }));
                box.addView(item(c, d, "⚡ Forçar apps a voltar", "Se liberar não resolveu: desliga o corte de vez por 15 min e deixa 99, Uber e Rota online de novo", 0xFF9C4221, () -> { Bloqueio.forcar(c); toast(c, "Forçando: internet liberada por 15 min e apps ficando online"); }));
            }
            if (Updater.available(c)) box.addView(item(c, d, "⬆ Atualizar para " + Updater.name(c), "Versão nova do Corrida Certa", 0xFF3B4CCA, () -> openPainel(c, "atualizar"))); // 5.99
            final Ultima.R ult = Ultima.get(System.currentTimeMillis()); // 5.159: no lugar de recarga e venda
            box.addView(item(c, d, "🚗 Dados da corrida", ult != null ? ult.app + " • " + Ultima.money(ult.cents) + (ult.dest.isEmpty() ? "" : " • " + ult.dest) + " • por que aceitou" : "Nenhuma corrida aceita nas últimas 3 horas", 0xFF8A6D1F, () -> { if (Ultima.get(System.currentTimeMillis()) != null) Ultima.show(c); else toast(c, "Nenhuma corrida aceita nas últimas 3 horas"); }));
            box.addView(sizeRow(c, d)); // 5.171: regulador de 10 a 40
            box.addView(item(c, d, "📸 Print sem a bolinha", "Esconde a bolinha e tira o print da tela", 0xFF2C7A7B, () -> printSem(c))); // 5.94
            box.addView(item(c, d, "📊 Abrir painel", null, 0xFF3B4CCA, () -> open(c)));
            box.addView(item(c, d, "Fechar", null, 0xFF2D3748, () -> { }));

            wm = (WindowManager) c.getSystemService(Context.WINDOW_SERVICE);
            WindowManager.LayoutParams lp = new WindowManager.LayoutParams((int) (300 * d), WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH, PixelFormat.TRANSLUCENT);
            lp.gravity = Gravity.CENTER;
            lp.flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
            android.widget.ScrollView sv = new android.widget.ScrollView(c); sv.addView(box); sv.setBackground(null);
            int maxH = (int) (c.getResources().getDisplayMetrics().heightPixels * 0.75);
            box.measure(View.MeasureSpec.makeMeasureSpec((int) (300 * d), View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            if (box.getMeasuredHeight() > maxH) lp.height = maxH;
            sv.setOnTouchListener((v, e) -> { MAIN.removeCallbacks(CLOSE); MAIN.postDelayed(CLOSE, AUTO_CLOSE_MS); if (e.getAction() == android.view.MotionEvent.ACTION_OUTSIDE) { hide(); return true; } return false; });
            view = sv; wm.addView(sv, lp);
            MAIN.removeCallbacks(CLOSE); MAIN.postDelayed(CLOSE, AUTO_CLOSE_MS);
        } catch (Throwable t) { open(c); }
    }

    /** 5.171 (Eric, 09/12 22:39: "regulador de tamanho de 10 até 40"): barra + botões − e +, muda a bolinha na hora. */
    static View sizeRow(final Context c, float d) {
        LinearLayout row = new LinearLayout(c); row.setOrientation(LinearLayout.VERTICAL);
        int ph = (int) (14 * d), pv = (int) (10 * d); row.setPadding(ph, pv, ph, pv);
        GradientDrawable bg = new GradientDrawable(); bg.setColor(0xFF4A5568); bg.setCornerRadius(12 * d); row.setBackground(bg);
        final TextView t = new TextView(c); t.setTextColor(0xFFFFFFFF); t.setTextSize(16); row.addView(t);
        LinearLayout line = new LinearLayout(c); line.setOrientation(LinearLayout.HORIZONTAL); line.setGravity(Gravity.CENTER_VERTICAL);
        final android.widget.SeekBar sb = new android.widget.SeekBar(c); sb.setMax(BubbleFace.LEVEL_MAX - BubbleFace.LEVEL_MIN);
        final int[] cur = {BubbleFace.level(c)}; sb.setProgress(cur[0] - BubbleFace.LEVEL_MIN);
        final Runnable show = () -> t.setText("⚪ Tamanho da bolinha: " + cur[0] + "  (10 a 40)");
        show.run();
        for (final int sign : new int[]{-1, 1}) {
            TextView b = new TextView(c); b.setText(sign < 0 ? "−" : "+"); b.setTextColor(0xFFFFFFFF); b.setTextSize(22); b.setGravity(Gravity.CENTER);
            GradientDrawable bb = new GradientDrawable(); bb.setColor(0x33FFFFFF); bb.setCornerRadius(10 * d); b.setBackground(bb);
            b.setOnClickListener(v -> { cur[0] = Math.max(BubbleFace.LEVEL_MIN, Math.min(BubbleFace.LEVEL_MAX, cur[0] + sign)); sb.setProgress(cur[0] - BubbleFace.LEVEL_MIN); BubbleFace.setLevel(c, cur[0]); show.run(); MAIN.removeCallbacks(CLOSE); MAIN.postDelayed(CLOSE, AUTO_CLOSE_MS); });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams((int) (40 * d), (int) (40 * d));
            if (sign < 0) line.addView(b, lp); else { line.addView(sb, new LinearLayout.LayoutParams(0, -2, 1)); line.addView(b, lp); }
        }
        sb.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(android.widget.SeekBar s, int p, boolean user) { if (!user) return; cur[0] = BubbleFace.LEVEL_MIN + p; show.run(); BubbleFace.setLevel(c, cur[0]); MAIN.removeCallbacks(CLOSE); MAIN.postDelayed(CLOSE, AUTO_CLOSE_MS); }
            public void onStartTrackingTouch(android.widget.SeekBar s) { }
            public void onStopTrackingTouch(android.widget.SeekBar s) { }
        });
        row.addView(line);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.topMargin = (int) (8 * d); row.setLayoutParams(lp);
        return row;
    }

    private static View item(final Context c, float d, String label, String sub, int color, final Runnable action) {
        LinearLayout row = new LinearLayout(c); row.setOrientation(LinearLayout.VERTICAL);
        int ph = (int) (14 * d), pv = (int) (10 * d); row.setPadding(ph, pv, ph, pv);
        GradientDrawable bg = new GradientDrawable(); bg.setColor(color); bg.setCornerRadius(12 * d); row.setBackground(bg);
        TextView t = new TextView(c); t.setText(label); t.setTextColor(0xFFFFFFFF); t.setTextSize(16); row.addView(t);
        if (sub != null) { TextView s = new TextView(c); s.setText(sub); s.setTextColor(0xCCFFFFFF); s.setTextSize(12); row.addView(s); }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.topMargin = (int) (8 * d); row.setLayoutParams(lp);
        row.setOnClickListener(v -> { try { action.run(); } catch (Throwable ignored) { } hide(); });
        return row;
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
