package br.com.corridacerta;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.text.method.DigitsKeyListener;
import android.view.Gravity;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import br.com.corridacerta.core.Analyzer;
import br.com.corridacerta.core.Insights;
import br.com.corridacerta.core.Offer;
import br.com.corridacerta.core.OfferParser;

/** Telas: Hoje, Análise, Histórico e Ajustes. Interface montada em código (sem bibliotecas externas). */
public class MainActivity extends Activity {

    // ---------- Paleta ----------
    static final int BG = 0xFF0A0B0D, SURF = 0xFF15171B, SURF2 = 0xFF1E2126, LINE = 0xFF2A2E35;
    static final int TEXT = 0xFFF4F5F7, MUTED = 0xFF8A909A, DIM = 0xFF5C626C;
    static final int GREEN = Overlay.GREEN, YELLOW = Overlay.YELLOW, RED = Overlay.RED;
    static final int REQ_CSV = 42;
    static final Locale BR = Locale.forLanguageTag("pt-BR");

    private Typeface medium, heavy;
    private FrameLayout content;
    private final List<TextView> navItems = new ArrayList<>();
    private int tab = 0;

    // filtros
    private int histPeriod = 1;      // 0 hoje · 1 7 dias · 2 30 dias · 3 tudo
    private int anaPeriod = 2;       // 1 7 dias · 2 30 dias · 3 tudo
    private String platFilter = "all";
    private int statusFilter = 0;    // 0 todas · 1 aceitas · 2 recusadas
    private String pendingCsv;

    private final Map<String, EditText> fields = new HashMap<>();
    private final Map<String, CheckBox> checks = new HashMap<>();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        medium = Typeface.create("sans-serif-medium", Typeface.NORMAL);
        heavy = Typeface.create("sans-serif-black", Typeface.NORMAL);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(SURF);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        content = new FrameLayout(this);
        root.addView(content, new LinearLayout.LayoutParams(-1, 0, 1f));

        LinearLayout nav = new LinearLayout(this);
        nav.setBackgroundColor(SURF);
        nav.setPadding(dp(8), dp(6), dp(8), dp(6));
        String[][] items = {{"◉", "Hoje"}, {"▦", "Análise"}, {"☰", "Histórico"}, {"⚙", "Ajustes"}};
        for (int i = 0; i < items.length; i++) {
            final int idx = i;
            TextView t = tv(items[i][0] + "\n" + items[i][1], 12, MUTED, medium);
            t.setGravity(Gravity.CENTER);
            t.setLineSpacing(dp(2), 1f);
            t.setPadding(0, dp(8), 0, dp(8));
            t.setOnClickListener(v -> showTab(idx));
            navItems.add(t);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
            lp.leftMargin = dp(4);
            lp.rightMargin = dp(4);
            nav.addView(t, lp);
        }
        root.addView(nav, new LinearLayout.LayoutParams(-1, -2));
        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        showTab(tab);
    }

    private void showTab(int i) {
        tab = i;
        for (int k = 0; k < navItems.size(); k++) {
            TextView t = navItems.get(k);
            t.setTextColor(k == i ? GREEN : MUTED);
            t.setBackground(k == i ? rounded(0x1A22C55E, 14) : null);
        }
        content.removeAllViews();
        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(18), dp(22), dp(18), dp(28));
        sv.addView(col);
        content.addView(sv);
        if (i == 0) buildToday(col);
        else if (i == 1) buildAnalysis(col);
        else if (i == 2) buildHistory(col);
        else buildSettings(col);
    }

    // =====================================================================
    // HOJE
    // =====================================================================
    private void buildToday(LinearLayout col) {
        boolean on = isServiceOn();
        String date = new SimpleDateFormat("EEEE, d 'de' MMMM", BR).format(new Date());

        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.addView(tv(cap(date), 13, MUTED, null));
        titles.addView(tv("Hoje", 30, TEXT, heavy));
        head.addView(titles, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView status = pill(on ? "● Ativo" : "● Desligado", on ? GREEN : RED);
        status.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        head.addView(status);
        col.addView(head);
        space(col, 18);

        if (!on) buildSetupCard(col);

        Analyzer.Rules rules = Store.rules(this);
        List<Offer> all = Store.history(this);
        List<Offer> today = filter(all, 0, "all", 0);
        List<Offer> acc = filter(all, 0, "all", 1);
        double billed = 0, km = 0, min = 0, profit = 0;
        for (Offer o : acc) {
            billed += o.price;
            km += o.totalKm();
            min += o.totalMin();
            profit += Analyzer.analyze(o, rules).profit;
        }

        // Cartão principal
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xFF123524, 0xFF15171B});
        g.setCornerRadius(dp(24));
        hero.setBackground(g);
        hero.setPadding(dp(20), dp(20), dp(20), dp(18));
        hero.addView(tv("Faturado hoje", 13, 0xFFB7C4BC, medium));
        hero.addView(tv("R$ " + Analyzer.money(billed), 40, TEXT, heavy));
        hero.addView(tv(acc.size() + (acc.size() == 1 ? " corrida aceita" : " corridas aceitas") + "  ·  "
                + today.size() + (today.size() == 1 ? " oferta lida" : " ofertas lidas"), 13, 0xFFB7C4BC, null));
        space(hero, 16);
        LinearLayout k = new LinearLayout(this);
        k.addView(kpi(min > 0 ? "R$ " + Analyzer.dec(billed / (min / 60), 0) : "–", "por hora", TEXT), weight());
        k.addView(kpi(km > 0 ? "R$ " + Analyzer.dec(billed / km, 2) : "–", "por km", TEXT), weight());
        k.addView(kpi(acc.isEmpty() ? "–" : "R$ " + Analyzer.money(profit), "lucro", GREEN), weight());
        hero.addView(k);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-1, -2);
        hlp.bottomMargin = dp(14);
        col.addView(hero, hlp);

        // Meta do dia
        int dGoal = Store.prefs(this).getInt("dailyGoal", 400);
        if (dGoal > 0) {
            LinearLayout dc = card(col);
            LinearLayout dh = new LinearLayout(this);
            dh.setGravity(Gravity.CENTER_VERTICAL);
            dh.addView(tv("Meta do dia", 15, TEXT, medium), weight());
            dh.addView(tv("R$ " + Analyzer.dec(billed, 0) + " / " + dGoal, 15, billed >= dGoal ? GREEN : TEXT, heavy));
            dc.addView(dh);
            space(dc, 10);
            LinearLayout tr = new LinearLayout(this);
            tr.setBackground(rounded(SURF2, 6));
            float fr = (float) Math.min(1.0, billed / dGoal);
            if (fr > 0) {
                View fill = new View(this);
                fill.setBackground(rounded(billed >= dGoal ? GREEN : YELLOW, 6));
                tr.addView(fill, new LinearLayout.LayoutParams(0, -1, fr));
            }
            tr.addView(new View(this), new LinearLayout.LayoutParams(0, -1, 1f - fr));
            dc.addView(tr, new LinearLayout.LayoutParams(-1, dp(12)));
            space(dc, 8);
            dc.addView(tv(billed >= dGoal ? "Meta batida! O que vier agora é extra."
                    : "Faltam R$ " + Analyzer.dec(dGoal - billed, 0) + " para a meta de hoje", 12, MUTED, null));
        }

        // Qualidade das ofertas de hoje
        Insights.Bucket tb = Insights.total(today, rules);
        LinearLayout q = card(col);
        q.addView(cardTitle("Qualidade das ofertas de hoje"));
        if (tb.n == 0) {
            q.addView(tv(on ? "Nenhuma oferta ainda. Abra o Uber ou a 99 e fique online: cada oferta que tocar entra aqui."
                    : "Ative a leitura de tela para começar a contar.", 13, MUTED, null));
        } else {
            q.addView(verdictBar(tb.green, tb.yellow, tb.red));
            space(q, 10);
            LinearLayout leg = new LinearLayout(this);
            leg.addView(legend(GREEN, tb.green + " boas"), weight());
            leg.addView(legend(YELLOW, tb.yellow + " médias"), weight());
            leg.addView(legend(RED, tb.red + " ruins"), weight());
            q.addView(leg);
        }

        // Km da semana (franquia do aluguel)
        int fr = Store.prefs(this).getInt("franchiseKm", 1500);
        if (fr > 0) {
            double wk = Store.weekKm(this);
            double todayKm = 0;
            for (Offer o : acc) todayKm += o.totalKm();
            todayKm *= Store.EMPTY_KM_FACTOR;
            int dow = (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7; // seg=0 … dom=6
            int daysLeft = 7 - dow;
            double startOfToday = wk - todayKm;
            double perDay = Math.max(0, (fr - startOfToday) / daysLeft);
            boolean over = wk >= fr;
            LinearLayout kc = card(col);
            LinearLayout kh = new LinearLayout(this);
            kh.setGravity(Gravity.CENTER_VERTICAL);
            kh.addView(tv("Km da semana (franquia)", 15, TEXT, medium), weight());
            kh.addView(tv(Analyzer.dec(wk, 0) + " / " + fr + " km", 15, over ? RED : TEXT, heavy));
            kc.addView(kh);
            space(kc, 10);
            LinearLayout tr2 = new LinearLayout(this);
            tr2.setBackground(rounded(SURF2, 6));
            float f2 = (float) Math.min(1.0, wk / fr);
            if (f2 > 0) {
                View fill = new View(this);
                fill.setBackground(rounded(over ? RED : f2 > 0.85f ? YELLOW : GREEN, 6));
                tr2.addView(fill, new LinearLayout.LayoutParams(0, -1, f2));
            }
            tr2.addView(new View(this), new LinearLayout.LayoutParams(0, -1, 1f - f2));
            kc.addView(tr2, new LinearLayout.LayoutParams(-1, dp(12)));
            space(kc, 8);
            kc.addView(tv(over ? "Passou da franquia: cada km agora custa mais R$ "
                    + Analyzer.dec(Store.prefs(this).getFloat("excessPerKm", 0.75f), 2) + ". Só aceite corridas muito boas."
                    : "Hoje: " + Analyzer.dec(todayKm, 0) + " km de " + Analyzer.dec(perDay, 0) + " km do dia  ·  renova na segunda",
                    12, over ? RED : MUTED, null));
            kc.addView(tv("Estimativa pelas corridas aceitas + 15%. Confira no painel do carro.", 11, DIM, null));
            TextView fix = tv("Corrigir pelo painel do carro", 12, GREEN, medium);
            fix.setPadding(0, dp(10), 0, 0);
            fix.setOnClickListener(v -> askWeekKm(wk));
            kc.addView(fix);
        }

        // Meta da semana (Uber)
        int goal = Store.prefs(this).getInt("weeklyGoal", 0);
        if (goal > 0) {
            Calendar mon = Calendar.getInstance();
            mon.setFirstDayOfWeek(Calendar.MONDAY);
            mon.set(Calendar.HOUR_OF_DAY, 0);
            mon.set(Calendar.MINUTE, 0);
            mon.set(Calendar.SECOND, 0);
            mon.set(Calendar.MILLISECOND, 0);
            while (mon.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) mon.add(Calendar.DAY_OF_MONTH, -1);
            int done = 0;
            for (Offer o : all) if (o.accepted && Offer.UBER.equals(o.platform) && o.id >= mon.getTimeInMillis()) done++;
            int daysLeft = 8 - ((Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7 + 1);
            LinearLayout gc = card(col);
            LinearLayout gh = new LinearLayout(this);
            gh.setGravity(Gravity.CENTER_VERTICAL);
            gh.addView(tv("Meta da semana · Uber", 15, TEXT, medium), weight());
            gh.addView(tv(done + " / " + goal, 15, done >= goal ? GREEN : TEXT, heavy));
            gc.addView(gh);
            space(gc, 10);
            LinearLayout track = new LinearLayout(this);
            track.setBackground(rounded(SURF2, 6));
            float frac = Math.min(1f, (float) done / goal);
            if (frac > 0) {
                View fill = new View(this);
                fill.setBackground(rounded(done >= goal ? GREEN : YELLOW, 6));
                track.addView(fill, new LinearLayout.LayoutParams(0, -1, frac));
            }
            track.addView(new View(this), new LinearLayout.LayoutParams(0, -1, 1f - frac));
            gc.addView(track, new LinearLayout.LayoutParams(-1, dp(12)));
            space(gc, 8);
            int missing = Math.max(0, goal - done);
            gc.addView(tv(missing == 0 ? "Meta batida! Desconto garantido nesta semana."
                    : "Faltam " + missing + " corridas · uns " + (int) Math.ceil(missing / (double) daysLeft) + " por dia até domingo",
                    12, MUTED, null));
        }

        // Horário
        List<Offer> month = filter(all, 2, "all", 0);
        Insights.Bucket[] hours = Insights.byHour(month, rules);
        int h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        LinearLayout hc = card(col);
        hc.addView(cardTitle("Seu horário"));
        Insights.Bucket now = hours[h];
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout nowCol = new LinearLayout(this);
        nowCol.setOrientation(LinearLayout.VERTICAL);
        nowCol.addView(tv("Agora · " + h + "h", 12, MUTED, null));
        int lvNow = Analyzer.level(now.rsKm(), rules.kmGreen, rules.kmYellow);
        nowCol.addView(tv(now.n >= 3 ? "R$ " + Analyzer.dec(now.rsKm(), 2) + "/km" : "Poucos dados", 20,
                now.n >= 3 ? Overlay.color(lvNow) : MUTED, heavy));
        nowCol.addView(tv(now.n >= 3 ? "média de " + now.n + " ofertas nesse horário" : "precisa de 3+ ofertas nesse horário", 11, DIM, null));
        row.addView(nowCol, weight());
        List<Insights.Window> best = Insights.bestWindows(hours, 3, 1);
        LinearLayout bestCol = new LinearLayout(this);
        bestCol.setOrientation(LinearLayout.VERTICAL);
        bestCol.addView(tv("Melhor faixa", 12, MUTED, null));
        if (best.isEmpty()) {
            bestCol.addView(tv("–", 20, MUTED, heavy));
            bestCol.addView(tv("aparece depois de alguns dias", 11, DIM, null));
        } else {
            Insights.Window w = best.get(0);
            bestCol.addView(tv(w.label(), 20, GREEN, heavy));
            bestCol.addView(tv("R$ " + Analyzer.dec(w.stats.rsKm(), 2) + "/km em média", 11, DIM, null));
        }
        row.addView(bestCol, weight());
        hc.addView(row);
        TextView more = tv("Ver análise completa  →", 13, GREEN, medium);
        more.setPadding(0, dp(14), 0, 0);
        more.setOnClickListener(v -> showTab(1));
        hc.addView(more);

        // Como funciona
        LinearLayout how = card(col);
        how.addView(cardTitle("Como funciona"));
        howStep(how, "1", "Deixe o Corrida Certa ativo e abra o Uber, a 99 ou o inDrive normalmente.");
        howStep(how, "2", "Uma bolinha verde aparece no canto da tela: é o sinal de que ele está vigiando.");
        howStep(how, "3", "Quando tocar uma oferta, o cartão aparece por cima com R$/km, R$/hora, nota e a cor: verde aceitar, amarelo analisar, vermelho recusar.");
        howStep(how, "4", "Fora do momento da oferta não aparece nada. Nos Ajustes você pode ligar aceite/recusa automática (por sua conta e risco).");
        TextView test = primaryButton("Ver um cartão de exemplo");
        test.setOnClickListener(v -> {
            if (CopilotService.instance != null) CopilotService.instance.showTest();
            else toast("Ative a leitura de tela primeiro.");
        });
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-1, dp(50));
        tlp.topMargin = dp(14);
        how.addView(test, tlp);
    }

    /** O motorista informa quantos km já rodou na semana (pelo painel); o app guarda a diferença como ajuste. */
    private void askWeekKm(double estimated) {
        EditText e = numberInput(Analyzer.dec(estimated, 0));
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(8), dp(20), 0);
        box.addView(e);
        new AlertDialog.Builder(this)
                .setTitle("Km rodados desde segunda")
                .setMessage("Pelo painel: km de agora menos o km de segunda de manhã.")
                .setView(box)
                .setPositiveButton("Salvar", (d, w) -> {
                    Double real = OfferParser.num(e.getText().toString());
                    if (real == null) return;
                    SharedPreferences p = Store.prefs(this);
                    long ws = Store.weekStart();
                    double oldAdj = p.getLong("kmAdjWeek", 0) == ws ? p.getFloat("kmAdj", 0f) : 0;
                    double base = estimated - oldAdj;
                    p.edit().putLong("kmAdjWeek", ws).putFloat("kmAdj", (float) (real - base)).apply();
                    showTab(0);
                })
                .setNegativeButton("Cancelar", null).show();
    }

    private void buildSetupCard(LinearLayout col) {
        LinearLayout c = card(col);
        GradientDrawable bg = rounded(SURF, 20);
        bg.setStroke(dp(1), YELLOW);
        c.setBackground(bg);
        c.addView(tv("Falta ativar a leitura de tela", 17, TEXT, medium));
        space(c, 6);
        c.addView(tv("Configurações → Acessibilidade → Aplicativos instalados → Corrida Certa → Ativar.", 13, MUTED, null));
        space(c, 6);
        c.addView(tv("Se aparecer \"Acesso negado\" ou \"configurações restritas\": abra Configurações → Aplicativos → "
                + "Corrida Certa → ⋮ (canto de cima) → Permitir configurações restritas. Depois ative de novo.", 12, DIM, null));
        TextView a = primaryButton("Abrir Acessibilidade");
        a.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(48));
        lp.topMargin = dp(14);
        c.addView(a, lp);
        TextView b = secondaryButton("Abrir informações do app");
        b.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + getPackageName()))));
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(-1, dp(46));
        lp2.topMargin = dp(8);
        c.addView(b, lp2);
    }

    private void howStep(LinearLayout parent, String n, String text) {
        LinearLayout r = new LinearLayout(this);
        r.setPadding(0, dp(6), 0, dp(6));
        TextView num = tv(n, 12, GREEN, medium);
        num.setGravity(Gravity.CENTER);
        num.setBackground(rounded(0x2622C55E, 12));
        r.addView(num, new LinearLayout.LayoutParams(dp(24), dp(24)));
        TextView t = tv(text, 13, 0xFFD3D7DD, null);
        t.setPadding(dp(12), dp(2), 0, 0);
        r.addView(t, weight());
        parent.addView(r);
    }

    private boolean isServiceOn() {
        String s = Settings.Secure.getString(getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        return s != null && s.toLowerCase(Locale.ROOT).contains((getPackageName() + "/").toLowerCase(Locale.ROOT));
    }

    // =====================================================================
    // ANÁLISE
    // =====================================================================
    private void buildAnalysis(LinearLayout col) {
        col.addView(tv("Análise", 30, TEXT, heavy));
        col.addView(tv("Quando vale mais a pena rodar, com base nas ofertas que você recebeu", 13, MUTED, null));
        space(col, 14);

        col.addView(chips(new String[]{"7 dias", "30 dias", "Tudo"}, anaPeriod - 1, i -> { anaPeriod = i + 1; showTab(1); }));
        String[] plats = {"all", Offer.UBER, Offer.P99, Offer.INDRIVE};
        int pi = 0;
        for (int i = 0; i < plats.length; i++) if (plats[i].equals(platFilter)) pi = i;
        col.addView(chips(new String[]{"Todos", "Uber", "99", "inDrive"}, pi, i -> { platFilter = plats[i]; showTab(1); }));
        space(col, 8);

        Analyzer.Rules rules = Store.rules(this);
        List<Offer> list = filter(Store.history(this), anaPeriod, platFilter, 0);
        if (list.isEmpty()) {
            LinearLayout e = card(col);
            e.addView(tv("Sem dados ainda", 17, TEXT, medium));
            space(e, 6);
            e.addView(tv("Cada oferta que tocar no Uber, na 99 ou no inDrive vira um dado aqui. "
                    + "Depois de alguns dias rodando, esta tela mostra seus melhores horários, dias e plataformas.", 13, MUTED, null));
            return;
        }

        Insights.Bucket tot = Insights.total(list, rules);
        LinearLayout sum = card(col);
        LinearLayout r1 = new LinearLayout(this);
        r1.addView(kpi(String.valueOf(tot.n), "ofertas", TEXT), weight());
        r1.addView(kpi("R$ " + Analyzer.dec(tot.rsKm(), 2), "R$/km médio", levelColor(tot.rsKm(), rules.kmGreen, rules.kmYellow)), weight());
        r1.addView(kpi("R$ " + Analyzer.dec(tot.rsHour(), 0), "R$/hora médio", levelColor(tot.rsHour(), rules.hourGreen, rules.hourYellow)), weight());
        sum.addView(r1);
        space(sum, 14);
        sum.addView(verdictBar(tot.green, tot.yellow, tot.red));
        space(sum, 8);
        sum.addView(tv(Math.round(tot.greenPct() * 100) + "% das ofertas foram boas  ·  você aceitou " + tot.accepted, 12, MUTED, null));

        // Melhores horários
        Insights.Bucket[] hours = Insights.byHour(list, rules);
        List<Insights.Window> best = Insights.bestWindows(hours, 3, 3);
        LinearLayout bc = card(col);
        bc.addView(cardTitle("Seus melhores horários"));
        if (best.isEmpty()) {
            bc.addView(tv("Ainda faltam dados: cada faixa de 2 horas precisa de pelo menos 3 ofertas.", 13, MUTED, null));
        } else {
            for (int i = 0; i < best.size(); i++) {
                Insights.Window w = best.get(i);
                LinearLayout r = new LinearLayout(this);
                r.setGravity(Gravity.CENTER_VERTICAL);
                r.setPadding(0, dp(8), 0, dp(8));
                TextView rank = tv(String.valueOf(i + 1), 15, i == 0 ? Color.BLACK : TEXT, heavy);
                rank.setGravity(Gravity.CENTER);
                rank.setBackground(rounded(i == 0 ? GREEN : SURF2, 18));
                r.addView(rank, new LinearLayout.LayoutParams(dp(34), dp(34)));
                LinearLayout c = new LinearLayout(this);
                c.setOrientation(LinearLayout.VERTICAL);
                c.setPadding(dp(14), 0, 0, 0);
                c.addView(tv(w.label(), 18, TEXT, medium));
                c.addView(tv("R$ " + Analyzer.dec(w.stats.rsHour(), 0) + "/h  ·  " + w.stats.n + " ofertas  ·  "
                        + Math.round(w.stats.greenPct() * 100) + "% boas", 12, MUTED, null));
                r.addView(c, weight());
                r.addView(tv("R$ " + Analyzer.dec(w.stats.rsKm(), 2), 16,
                        levelColor(w.stats.rsKm(), rules.kmGreen, rules.kmYellow), heavy));
                bc.addView(r);
            }
        }

        // Mapa de calor por hora
        LinearLayout hm = card(col);
        hm.addView(cardTitle("R$/km por hora do dia"));
        hm.addView(tv("Cor de cada hora pela média das ofertas recebidas nela", 12, DIM, null));
        space(hm, 10);
        for (int rowI = 0; rowI < 4; rowI++) {
            LinearLayout r = new LinearLayout(this);
            for (int ci = 0; ci < 6; ci++) {
                int hr = rowI * 6 + ci;
                Insights.Bucket b = hours[hr];
                int lv = b.n > 0 ? Analyzer.level(b.rsKm(), rules.kmGreen, rules.kmYellow) : Analyzer.UNKNOWN;
                int col2 = b.n > 0 ? Overlay.color(lv) : DIM;
                LinearLayout cell = new LinearLayout(this);
                cell.setOrientation(LinearLayout.VERTICAL);
                cell.setGravity(Gravity.CENTER);
                cell.setBackground(rounded(b.n > 0 ? (col2 & 0x00FFFFFF) | 0x2E000000 : SURF2, 10));
                cell.setPadding(0, dp(8), 0, dp(8));
                cell.addView(tv(hr + "h", 10, MUTED, null));
                cell.addView(tv(b.n > 0 ? Analyzer.dec(b.rsKm(), 2) : "–", 13, b.n > 0 ? col2 : DIM, medium));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
                lp.setMargins(dp(3), dp(3), dp(3), dp(3));
                r.addView(cell, lp);
            }
            hm.addView(r);
        }

        // Volume por hora
        LinearLayout vc = card(col);
        vc.addView(cardTitle("Quantidade de ofertas por hora"));
        int maxN = 1;
        for (Insights.Bucket b : hours) maxN = Math.max(maxN, b.n);
        LinearLayout bars = new LinearLayout(this);
        bars.setGravity(Gravity.BOTTOM);
        for (int hr = 0; hr < 24; hr++) {
            View bar = new View(this);
            int hh = hours[hr].n == 0 ? dp(3) : Math.max(dp(4), dp(80) * hours[hr].n / maxN);
            bar.setBackground(rounded(hours[hr].n == 0 ? LINE : (hours[hr].n == maxN ? GREEN : 0xFF3B8F63), 3));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, hh, 1f);
            lp.setMargins(dp(1), 0, dp(1), 0);
            bars.addView(bar, lp);
        }
        vc.addView(bars, new LinearLayout.LayoutParams(-1, dp(84)));
        LinearLayout axis = new LinearLayout(this);
        for (String l : new String[]{"0h", "6h", "12h", "18h", "23h"}) {
            TextView t = tv(l, 10, DIM, null);
            t.setGravity(l.equals("0h") ? Gravity.START : l.equals("23h") ? Gravity.END : Gravity.CENTER);
            axis.addView(t, weight());
        }
        vc.addView(axis);

        // Dias da semana
        Insights.Bucket[] days = Insights.byWeekday(list, rules);
        LinearLayout dc = card(col);
        dc.addView(cardTitle("Dias da semana"));
        String[] dn = {"Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom"};
        double maxKm = 0.01;
        for (Insights.Bucket b : days) if (b.n > 0) maxKm = Math.max(maxKm, b.rsKm());
        for (int i = 0; i < 7; i++) {
            Insights.Bucket b = days[i];
            LinearLayout r = new LinearLayout(this);
            r.setGravity(Gravity.CENTER_VERTICAL);
            r.setPadding(0, dp(5), 0, dp(5));
            r.addView(tv(dn[i], 13, TEXT, medium), new LinearLayout.LayoutParams(dp(42), -2));
            LinearLayout track = new LinearLayout(this);
            track.setBackground(rounded(SURF2, 6));
            if (b.n > 0) {
                View fill = new View(this);
                fill.setBackground(rounded(levelColor(b.rsKm(), rules.kmGreen, rules.kmYellow), 6));
                float frac = (float) Math.max(0.04, b.rsKm() / maxKm);
                track.addView(fill, new LinearLayout.LayoutParams(0, -1, frac));
                track.addView(new View(this), new LinearLayout.LayoutParams(0, -1, 1f - frac));
            }
            r.addView(track, new LinearLayout.LayoutParams(0, dp(12), 1f));
            TextView val = tv(b.n > 0 ? "R$ " + Analyzer.dec(b.rsKm(), 2) : "–", 13, b.n > 0 ? TEXT : DIM, medium);
            val.setGravity(Gravity.END);
            r.addView(val, new LinearLayout.LayoutParams(dp(70), -2));
            TextView cnt = tv(b.n > 0 ? b.n + "" : "", 11, DIM, null);
            cnt.setGravity(Gravity.END);
            r.addView(cnt, new LinearLayout.LayoutParams(dp(30), -2));
            dc.addView(r);
        }

        // Categorias (UberX × Comfort…)
        Map<String, Insights.Bucket> cats = Insights.byCategory(list, rules);
        if (!cats.isEmpty()) {
            LinearLayout cc = card(col);
            cc.addView(cardTitle("Por categoria"));
            cc.addView(tv("Quanto cada tipo de corrida paga de verdade (ex.: UberX × Comfort)", 12, DIM, null));
            space(cc, 6);
            for (Map.Entry<String, Insights.Bucket> en : cats.entrySet()) {
                Insights.Bucket b = en.getValue();
                LinearLayout r = new LinearLayout(this);
                r.setGravity(Gravity.CENTER_VERTICAL);
                r.setPadding(0, dp(8), 0, dp(8));
                r.addView(tv(en.getKey(), 14, TEXT, medium), new LinearLayout.LayoutParams(0, -2, 1.4f));
                r.addView(kpiSmall("R$ " + Analyzer.dec(b.rsKm(), 2), "por km", levelColor(b.rsKm(), rules.kmGreen, rules.kmYellow)), weight());
                r.addView(kpiSmall("R$ " + Analyzer.dec(b.rsHour(), 0), "por hora", levelColor(b.rsHour(), rules.hourGreen, rules.hourYellow)), weight());
                r.addView(kpiSmall(String.valueOf(b.n), "ofertas", MUTED), weight());
                cc.addView(r);
            }
        }

        // Plataformas
        if ("all".equals(platFilter)) {
            Map<String, Insights.Bucket> pm = Insights.byPlatform(list, rules);
            LinearLayout pc = card(col);
            pc.addView(cardTitle("Uber × 99 × inDrive"));
            for (Map.Entry<String, Insights.Bucket> en : pm.entrySet()) {
                Insights.Bucket b = en.getValue();
                if (b.n == 0) continue;
                LinearLayout r = new LinearLayout(this);
                r.setGravity(Gravity.CENTER_VERTICAL);
                r.setPadding(0, dp(8), 0, dp(8));
                r.addView(platformBadge(en.getKey()), new LinearLayout.LayoutParams(dp(68), -2));
                r.addView(kpiSmall("R$ " + Analyzer.dec(b.rsKm(), 2), "por km", levelColor(b.rsKm(), rules.kmGreen, rules.kmYellow)), weight());
                r.addView(kpiSmall("R$ " + Analyzer.dec(b.rsHour(), 0), "por hora", levelColor(b.rsHour(), rules.hourGreen, rules.hourYellow)), weight());
                r.addView(kpiSmall(Math.round(b.greenPct() * 100) + "%", "boas", TEXT), weight());
                r.addView(kpiSmall(String.valueOf(b.n), "ofertas", MUTED), weight());
                pc.addView(r);
            }
        }
    }

    // =====================================================================
    // HISTÓRICO
    // =====================================================================
    private void buildHistory(LinearLayout col) {
        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(tv("Histórico", 30, TEXT, heavy), weight());
        TextView csv = smallButton("Exportar");
        csv.setOnClickListener(v -> exportCsv());
        top.addView(csv);
        TextView clr = smallButton("Limpar");
        clr.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Apagar todo o histórico?")
                .setPositiveButton("Apagar", (d, w) -> { Store.clear(this); showTab(2); })
                .setNegativeButton("Cancelar", null).show());
        top.addView(clr);
        col.addView(top);
        space(col, 12);

        List<Offer> all = Store.history(this);
        col.addView(chips(new String[]{"Hoje", "7 dias", "30 dias", "Tudo"}, histPeriod, i -> { histPeriod = i; showTab(2); }));
        String[] plats = {"all", Offer.UBER, Offer.P99, Offer.INDRIVE};
        int pi = 0;
        for (int i = 0; i < plats.length; i++) if (plats[i].equals(platFilter)) pi = i;
        col.addView(chips(new String[]{"Todos", "Uber", "99", "inDrive"}, pi, i -> { platFilter = plats[i]; showTab(2); }));
        List<Offer> base = filter(all, histPeriod, platFilter, 0);
        int nAcc = 0;
        for (Offer o : base) if (o.accepted) nAcc++;
        col.addView(chips(new String[]{"Todas " + base.size(), "Aceitas " + nAcc, "Recusadas " + (base.size() - nAcc)},
                statusFilter, i -> { statusFilter = i; showTab(2); }));
        space(col, 6);

        List<Offer> list = filter(all, histPeriod, platFilter, statusFilter);
        Analyzer.Rules rules = Store.rules(this);
        if (list.isEmpty()) {
            LinearLayout e = card(col);
            e.addView(tv("Nenhuma oferta neste filtro.", 14, MUTED, null));
            return;
        }

        Insights.Bucket tot = Insights.total(list, rules);
        LinearLayout s = card(col);
        LinearLayout r1 = new LinearLayout(this);
        r1.addView(kpi("R$ " + Analyzer.money(tot.price), "total das ofertas", TEXT), weight());
        r1.addView(kpi("R$ " + Analyzer.money(tot.avgPrice()), "por corrida", TEXT), weight());
        s.addView(r1);
        space(s, 10);
        LinearLayout r2 = new LinearLayout(this);
        r2.addView(kpi("R$ " + Analyzer.dec(tot.rsHour(), 0), "por hora", levelColor(tot.rsHour(), rules.hourGreen, rules.hourYellow)), weight());
        r2.addView(kpi("R$ " + Analyzer.dec(tot.rsKm(), 2), "por km", levelColor(tot.rsKm(), rules.kmGreen, rules.kmYellow)), weight());
        s.addView(r2);

        SimpleDateFormat dayFmt = new SimpleDateFormat("EEEE, d MMM", BR);
        SimpleDateFormat hourFmt = new SimpleDateFormat("HH:mm", Locale.ROOT);
        String lastDay = "";
        int shown = 0;
        for (Offer o : list) {
            if (shown++ >= 300) break;
            String day = cap(dayFmt.format(new Date(o.id)));
            if (!day.equals(lastDay)) {
                lastDay = day;
                TextView dh = tv(day, 13, MUTED, medium);
                dh.setPadding(dp(4), dp(14), 0, dp(4));
                col.addView(dh);
            }
            col.addView(offerCard(o, Analyzer.analyze(o, rules), hourFmt));
        }
    }

    private View offerCard(Offer o, Analyzer.Result a, SimpleDateFormat hourFmt) {
        LinearLayout outer = new LinearLayout(this);
        outer.setBackground(rounded(SURF, 18));
        LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(-1, -2);
        olp.topMargin = dp(8);
        outer.setLayoutParams(olp);

        View stripe = new View(this);
        stripe.setBackground(rounded(Overlay.color(a.verdict), 3));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(dp(4), -1);
        slp.setMargins(dp(8), dp(14), 0, dp(14));
        outer.addView(stripe, slp);

        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(14), dp(14), dp(16), dp(12));
        outer.addView(c, weight());

        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(platformBadge(o.platform));
        TextView meta = tv("  " + (o.category != null ? o.category + " · " : "") + Analyzer.dec(o.totalKm(), 1) + " km · "
                + Analyzer.duration(o.totalMin()), 12, MUTED, null);
        head.addView(meta, weight());
        head.addView(tv(hourFmt.format(new Date(o.id)), 12, MUTED, null));
        c.addView(head);

        LinearLayout pr = new LinearLayout(this);
        pr.setGravity(Gravity.CENTER_VERTICAL);
        pr.setPadding(0, dp(8), 0, dp(8));
        pr.addView(tv("R$ " + Analyzer.money(o.price), 24, TEXT, heavy), weight());
        TextView v = pill(a.verdictLabel(), Overlay.color(a.verdict));
        pr.addView(v);
        c.addView(pr);

        LinearLayout m = new LinearLayout(this);
        m.addView(kpiSmall("R$ " + Analyzer.dec(a.rsKm, 2), "por km", Overlay.color(a.levelKm)), weight());
        m.addView(kpiSmall("R$ " + Analyzer.dec(a.rsHour, 0), "por hora", Overlay.color(a.levelHour)), weight());
        m.addView(kpiSmall(Double.isNaN(o.rating) ? "–" : "★ " + Analyzer.dec(o.rating, 2), "nota", Overlay.color(a.levelRating)), weight());
        m.addView(kpiSmall("R$ " + Analyzer.money(a.profit), "lucro " + Math.round(a.profitPct * 100) + "%", GREEN), weight());
        c.addView(m);

        for (int i = 0; i < o.addresses.size(); i++) {
            TextView ad = tv((i == 0 ? "○  " : "●  ") + o.addresses.get(i), 12, 0xFFC9CDD3, null);
            ad.setPadding(0, dp(i == 0 ? 10 : 4), 0, 0);
            c.addView(ad);
        }
        if (!a.reasons.isEmpty()) {
            TextView rs = tv("⚠  " + String.join(" · ", a.reasons), 12, YELLOW, null);
            rs.setPadding(0, dp(8), 0, 0);
            c.addView(rs);
        }

        LinearLayout actions = new LinearLayout(this);
        actions.setPadding(0, dp(10), 0, 0);
        TextView accBtn = tv(o.accepted ? "✓ Aceita" : "Marcar como aceita", 12, o.accepted ? GREEN : MUTED, medium);
        accBtn.setOnClickListener(x -> { o.accepted = !o.accepted; Store.save(this); showTab(2); });
        actions.addView(accBtn, weight());
        TextView del = tv("Apagar", 12, DIM, medium);
        del.setOnClickListener(x -> { Store.remove(this, o.id); showTab(2); });
        actions.addView(del);
        c.addView(actions);
        return outer;
    }

    static List<Offer> filter(List<Offer> all, int period, String plat, int status) {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        long from;
        if (period == 0) from = c.getTimeInMillis();
        else if (period == 1) { c.add(Calendar.DAY_OF_MONTH, -6); from = c.getTimeInMillis(); }
        else if (period == 2) { c.add(Calendar.DAY_OF_MONTH, -29); from = c.getTimeInMillis(); }
        else from = 0;
        List<Offer> out = new ArrayList<>();
        for (Offer o : all) {
            if (o.id < from) continue;
            if (!"all".equals(plat) && !plat.equals(o.platform)) continue;
            if (status == 1 && !o.accepted) continue;
            if (status == 2 && o.accepted) continue;
            out.add(o);
        }
        return out;
    }

    private void exportCsv() {
        List<Offer> list = filter(Store.history(this), histPeriod, platFilter, statusFilter);
        if (list.isEmpty()) { toast("Nada para exportar neste filtro."); return; }
        pendingCsv = Store.toCsv(this, list);
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("text/csv");
        i.putExtra(Intent.EXTRA_TITLE, "corridas-" + new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(new Date()) + ".csv");
        startActivityForResult(i, REQ_CSV);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_CSV && res == RESULT_OK && data != null && data.getData() != null && pendingCsv != null) {
            try (OutputStream out = getContentResolver().openOutputStream(data.getData())) {
                if (out != null) out.write(pendingCsv.getBytes(StandardCharsets.UTF_8));
                toast("Planilha salva.");
            } catch (Exception e) {
                toast("Não consegui salvar: " + e.getMessage());
            }
            pendingCsv = null;
        }
    }

    // =====================================================================
    // AJUSTES
    // =====================================================================
    private void buildSettings(LinearLayout col) {
        fields.clear();
        checks.clear();
        Analyzer.Rules r = Store.baseRules(this);
        SharedPreferences p = Store.prefs(this);

        col.addView(tv("Ajustes", 30, TEXT, heavy));
        col.addView(tv("Defina o que é uma corrida boa para você", 13, MUTED, null));
        space(col, 14);

        LinearLayout s = card(col);
        s.addView(cardTitle("Semáforo"));
        s.addView(tv("O amarelo é o mínimo para aceitar. Com \"Só verde e vermelho\" ligado, acima do mínimo o cartão fica verde.", 12, DIM, null));
        check(s, "Só verde e vermelho (mais rápido de ver)", "binary", r.binary);
        pair(s, "R$ por km", "kmGreen", r.kmGreen, "kmYellow", r.kmYellow);
        pair(s, "R$ por hora", "hourGreen", r.hourGreen, "hourYellow", r.hourYellow);
        pair(s, "Nota do passageiro", "ratingGreen", r.ratingGreen, "ratingYellow", r.ratingYellow);

        LinearLayout l = card(col);
        l.addView(cardTitle("Limites"));
        field(l, "Valor mínimo da corrida (R$)", "minPrice", r.minPrice, "Abaixo disso fica vermelho");
        field(l, "Corrida pequena: até (R$)", "smallRidePrice", r.smallRidePrice, "0 desliga a regra");
        field(l, "Corrida pequena só vale com (R$/km)", "smallRideMinKm", r.smallRideMinKm, "Ex.: R$ 6,50 só fica verde com R$ 1,80/km ou mais");
        field(l, "Corrida maior: a partir de (R$)", "bigRidePrice", r.bigRidePrice, "0 desliga a regra");
        field(l, "Corrida maior aceita a partir de (R$/km)", "bigRideMinKm", r.bigRideMinKm, "Ex.: R$ 15 a R$ 1,50/km fica verde");
        field(l, "Busca máxima (km)", "maxPickupKm", r.maxPickupKm, "Mais longe fica vermelho · 0 desliga");
        field(l, "Viagem máxima (km)", "maxTripKm", r.maxTripKm, "Mais longa fica amarelo · 0 desliga");
        check(l, "Corrida com parada fica amarela", "stopIsYellow", r.stopIsYellow);
        check(l, "Passageiro novo fica amarelo", "newPaxIsYellow", r.newPaxIsYellow);
        check(l, "Pagamento em dinheiro fica amarelo", "cashIsYellow", r.cashIsYellow);

        LinearLayout c = card(col);
        c.addView(cardTitle("Custo do carro"));
        c.addView(tv("Usado no lucro de cada corrida (desconta também os km da busca).", 12, DIM, null));
        field(c, "Custo por km da corrida (R$)", "costPerKm", r.costPerKm, "Gasolina (e desgaste). O aluguel já entra na meta do dia");
        field(c, "Combustível (R$/litro)", "fuelPrice", p.getFloat("fuelPrice", 6.49f), "Etanol compensa se custar até 70% da gasolina");
        field(c, "Consumo (km/litro)", "kmPerL", p.getFloat("kmPerL", 13f), null);
        field(c, "Aluguel por semana (R$)", "rentWeek", p.getFloat("rentWeek", 1000f), "Usado para sugerir a meta do dia");
        field(c, "Franquia de km por semana", "franchiseKm", p.getInt("franchiseKm", 1500), "0 = km livre");
        field(c, "Valor do km excedente (R$)", "excessPerKm", p.getFloat("excessPerKm", 0.75f), null);
        field(c, "R$/km mínimo depois da franquia", "minAfterFranchise", p.getFloat("minAfterFranchise", 1.80f), "Passou da franquia, o semáforo fica mais exigente");
        field(c, "Outros custos por km (R$)", "otherPerKm", p.getFloat("otherPerKm", 0f), "Lavagem, pneus, etc. 0 se a locadora cobre");
        TextView calc = secondaryButton("Calcular custo por km");
        calc.setOnClickListener(v -> {
            double fuel = val("fuelPrice"), kml = val("kmPerL"), other = val("otherPerKm");
            if (kml <= 0) { toast("Informe o consumo em km/litro."); return; }
            double cost = fuel / kml + other;
            fields.get("costPerKm").setText(Analyzer.dec(cost, 2));
            toast("R$ " + Analyzer.dec(cost, 2) + " por km. Toque em Salvar.");
        });
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, dp(46));
        clp.topMargin = dp(12);
        c.addView(calc, clp);

        LinearLayout gl = card(col);
        gl.addView(cardTitle("Meta da semana"));
        gl.addView(tv("Corridas Uber aceitas de segunda a domingo (ex.: desconto da Zarp com 80 corridas).", 12, DIM, null));
        field(gl, "Meta de faturamento por dia (R$)", "dailyGoal", p.getInt("dailyGoal", 400), "Aparece na tela Hoje · 0 desliga");
        field(gl, "Meta de corridas Uber por semana", "weeklyGoal", p.getInt("weeklyGoal", 0), "Só se a locadora der desconto por corridas · 0 desliga");

        LinearLayout a = card(col);
        a.addView(cardTitle("Apps e avisos"));
        check(a, "Ler Uber Driver", "on_" + Offer.UBER, Store.platformEnabled(this, Offer.UBER));
        check(a, "Ler 99 Motorista", "on_" + Offer.P99, Store.platformEnabled(this, Offer.P99));
        check(a, "Ler inDrive", "on_" + Offer.INDRIVE, Store.platformEnabled(this, Offer.INDRIVE));
        check(a, "Bolinha indicadora quando o app de corrida está aberto", "bubble", p.getBoolean("bubble", true));
        check(a, "Vibrar quando chegar oferta (1 toque = aceita, 2 longos = recusa)", "vibrate", p.getBoolean("vibrate", true));
        check(a, "Falar o resultado em voz alta", "voice", p.getBoolean("voice", false));
        field(a, "Fechar o cartão depois de (segundos)", "autoHideSec", p.getInt("autoHideSec", 30), "0 = só quando a oferta sumir");

        LinearLayout aa = card(col);
        aa.addView(cardTitle("Aceite e recusa automática"));
        aa.addView(tv("Aceita sozinho corridas VERDES (Uber e 99) com R$/km igual ou acima do limite, "
                + "e recusa sozinho as VERMELHAS apertando o X. "
                + "Atenção: os termos do Uber e da 99 proíbem automação e podem bloquear a conta. Use por sua conta e risco.", 12, YELLOW, null));
        check(aa, "Aceitar automaticamente (Uber e 99)", "autoAccept", p.getBoolean("autoAccept", false));
        CheckBox autoBox = checks.get("autoAccept");
        autoBox.setOnCheckedChangeListener((btn, on) -> {
            if (!on) return;
            new AlertDialog.Builder(this)
                    .setTitle("Ligar aceite automático?")
                    .setMessage("Uber e 99 podem bloquear contas que usam aceite automático. O app só aceita corridas VERDES "
                            + "acima do R$/km que você definir. Deseja ligar mesmo assim?")
                    .setPositiveButton("Ligar", null)
                    .setNegativeButton("Cancelar", (d, w) -> btn.setChecked(false))
                    .show();
        });
        field(aa, "Aceitar sozinho a partir de (R$/km)", "autoAcceptKm", p.getFloat("autoAcceptKm", 1.70f), "Só corridas verdes acima disso");
        check(aa, "Recusar automaticamente as vermelhas (apertar X)", "autoReject", p.getBoolean("autoReject", false));
        CheckBox rejectBox = checks.get("autoReject");
        rejectBox.setOnCheckedChangeListener((btn, on) -> {
            if (!on) return;
            new AlertDialog.Builder(this)
                    .setTitle("Ligar recusa automática?")
                    .setMessage("O app vai apertar o X nas ofertas vermelhas (fora dos seus critérios). "
                            + "Isso também pode ser visto como automação pelas plataformas. Deseja ligar mesmo assim?")
                    .setPositiveButton("Ligar", null)
                    .setNegativeButton("Cancelar", (d, w) -> btn.setChecked(false))
                    .show();
        });

        LinearLayout adv = card(col);
        adv.addView(cardTitle("Avançado"));
        adv.addView(tv("Se um app de corrida mudar o nome do pacote, corrija aqui.", 12, DIM, null));
        textField(adv, "Pacote do Uber", "pkg_" + Offer.UBER, Store.pkgFor(this, Offer.UBER));
        textField(adv, "Pacote da 99", "pkg_" + Offer.P99, Store.pkgFor(this, Offer.P99));
        textField(adv, "Pacote do inDrive", "pkg_" + Offer.INDRIVE, Store.pkgFor(this, Offer.INDRIVE));
        check(adv, "Ler pela imagem da tela quando o app esconder o texto (OCR)", "ocr", p.getBoolean("ocr", true));
        check(adv, "Modo diagnóstico", "diag", p.getBoolean("diag", false));
        TextView diag = secondaryButton("Ver diagnóstico");
        diag.setOnClickListener(v -> showDiagnostics());
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-1, dp(46));
        dlp.topMargin = dp(10);
        adv.addView(diag, dlp);

        TextView save = primaryButton("Salvar ajustes");
        save.setOnClickListener(v -> saveSettings());
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, dp(52));
        slp.topMargin = dp(6);
        col.addView(save, slp);
        TextView reset = tv("Restaurar padrões", 13, MUTED, medium);
        reset.setGravity(Gravity.CENTER);
        reset.setPadding(0, dp(16), 0, dp(8));
        reset.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Voltar aos valores padrão do semáforo?")
                .setPositiveButton("Restaurar", (d, w) -> { Store.saveRules(this, new Analyzer.Rules()); showTab(3); })
                .setNegativeButton("Cancelar", null).show());
        col.addView(reset);
    }

    private void saveSettings() {
        Analyzer.Rules r = new Analyzer.Rules();
        r.kmGreen = val("kmGreen");
        r.kmYellow = val("kmYellow");
        r.hourGreen = val("hourGreen");
        r.hourYellow = val("hourYellow");
        r.ratingGreen = val("ratingGreen");
        r.ratingYellow = val("ratingYellow");
        r.minPrice = val("minPrice");
        r.maxPickupKm = val("maxPickupKm");
        r.maxTripKm = val("maxTripKm");
        r.costPerKm = val("costPerKm");
        r.smallRidePrice = val("smallRidePrice");
        r.smallRideMinKm = val("smallRideMinKm");
        r.bigRidePrice = val("bigRidePrice");
        r.bigRideMinKm = val("bigRideMinKm");
        r.stopIsYellow = checks.get("stopIsYellow").isChecked();
        r.newPaxIsYellow = checks.get("newPaxIsYellow").isChecked();
        r.cashIsYellow = checks.get("cashIsYellow").isChecked();
        r.binary = checks.get("binary").isChecked();
        if (r.kmYellow > r.kmGreen || r.hourYellow > r.hourGreen || r.ratingYellow > r.ratingGreen) {
            toast("O valor do amarelo não pode ser maior que o do verde.");
            return;
        }
        Store.saveRules(this, r);
        SharedPreferences.Editor e = Store.prefs(this).edit();
        e.putFloat("fuelPrice", (float) val("fuelPrice"))
                .putFloat("kmPerL", (float) val("kmPerL"))
                .putFloat("otherPerKm", (float) val("otherPerKm"))
                .putFloat("rentWeek", (float) val("rentWeek"))
                .putInt("franchiseKm", (int) Math.round(val("franchiseKm")))
                .putFloat("excessPerKm", (float) val("excessPerKm"))
                .putFloat("minAfterFranchise", (float) val("minAfterFranchise"))
                .putInt("weeklyGoal", (int) Math.round(val("weeklyGoal")))
                .putInt("autoHideSec", (int) Math.round(val("autoHideSec")))
                .putBoolean("voice", checks.get("voice").isChecked())
                .putBoolean("vibrate", checks.get("vibrate").isChecked())
                .putInt("dailyGoal", (int) Math.round(val("dailyGoal")))
                .putBoolean("bubble", checks.get("bubble").isChecked())
                .putBoolean("diag", checks.get("diag").isChecked())
                .putBoolean("ocr", checks.get("ocr").isChecked())
                .putBoolean("autoAccept", checks.get("autoAccept").isChecked())
                .putFloat("autoAcceptKm", (float) val("autoAcceptKm"))
                .putBoolean("autoReject", checks.get("autoReject").isChecked());
        for (String pl : new String[]{Offer.UBER, Offer.P99, Offer.INDRIVE}) {
            e.putBoolean("on_" + pl, checks.get("on_" + pl).isChecked());
            String pkg = fields.get("pkg_" + pl).getText().toString().trim();
            if (!pkg.isEmpty()) e.putString("pkg_" + pl, pkg);
        }
        e.apply();
        toast("Ajustes salvos.");
    }

    private void showDiagnostics() {
        StringBuilder sb = new StringBuilder();
        sb.append("Serviço: ").append(CopilotService.instance != null ? "rodando" : "parado — ative em Acessibilidade").append("\n");
        sb.append("Leituras de tela: ").append(CopilotService.scans).append("  ·  ofertas reconhecidas: ").append(CopilotService.offersSeen).append("\n");
        if (CopilotService.lastScanTime > 0) sb.append("Última leitura: há ")
                .append((System.currentTimeMillis() - CopilotService.lastScanTime) / 1000).append(" s\n");
        sb.append("\n");
        sb.append("Apps vistos recentemente:\n");
        synchronized (CopilotService.recentPackages) {
            for (String s : CopilotService.recentPackages) {
                String pl = Store.platformFor(this, s);
                sb.append("• ").append(s).append(pl != null ? "  ← " + pl : "").append('\n');
            }
        }
        sb.append("Aceites automáticos: ").append(CopilotService.autoAccepted)
                .append(CopilotService.lastAutoAccept.isEmpty() ? "" : "  (último " + CopilotService.lastAutoAccept + ")").append("\n");
        sb.append("Recusas automáticas: ").append(CopilotService.autoRejected)
                .append(CopilotService.lastAutoReject.isEmpty() ? "" : "  (última " + CopilotService.lastAutoReject + ")").append("\n");
        sb.append("Ofertas pelo texto: ").append(CopilotService.a11yOffers)
                .append("  ·  pela imagem: ").append(CopilotService.ocrOffers)
                .append("  ·  leituras de imagem: ").append(CopilotService.ocrRuns).append("\n");
        if (!CopilotService.lastOcrError.isEmpty()) sb.append("Erro imagem: ").append(CopilotService.lastOcrError).append("\n");
        sb.append("Janelas: ").append(CopilotService.lastWindows).append("\n");
        sb.append("Texto da última oferta reconhecida:\n")
                .append(CopilotService.lastOfferRaw.isEmpty() ? "(nenhuma)" : CopilotService.lastOfferRaw).append("\n\n");
        sb.append("Última tela com \"Aceitar\" (texto):\n")
                .append(CopilotService.lastOfferScreen.isEmpty() ? "(nenhuma)" : CopilotService.lastOfferScreen).append("\n\n");
        String ocr = CopilotService.lastOcrText;
        sb.append("Última leitura por imagem:\n").append(ocr.isEmpty() ? "(nenhuma)" : (ocr.length() > 1200 ? ocr.substring(0, 1200) + "…" : ocr)).append("\n");
        sb.append("\nÚltimo texto lido com R$:\n");
        String cap = CopilotService.lastCapture;
        sb.append(cap.isEmpty() ? "(nada ainda — abra o Uber ou a 99 e espere uma oferta)" : cap);
        if (!cap.isEmpty()) {
            int idx = cap.indexOf('\n');
            String pl = cap.substring(1, Math.max(1, cap.indexOf(']')));
            Offer o = idx > 0 ? OfferParser.parse(pl, java.util.Arrays.asList(cap.substring(idx + 1).split("\n"))) : null;
            sb.append("\n\nResultado: ").append(o == null ? "não reconhecido como oferta"
                    : "R$ " + Analyzer.money(o.price) + " · busca " + Analyzer.dec(o.pickupKm, 1) + " km/" + Analyzer.dec(o.pickupMin, 0)
                    + " min · viagem " + Analyzer.dec(o.tripKm, 1) + " km/" + Analyzer.dec(o.tripMin, 0) + " min · nota " + Analyzer.dec(o.rating, 2));
        }
        String text = sb.toString();
        TextView t = tv(text, 12, TEXT, null);
        t.setTextIsSelectable(true);
        t.setPadding(dp(20), dp(12), dp(20), dp(12));
        ScrollView sv = new ScrollView(this);
        sv.addView(t);
        new AlertDialog.Builder(this)
                .setTitle("Diagnóstico")
                .setView(sv)
                .setPositiveButton("Copiar", (d, w) -> {
                    ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    cm.setPrimaryClip(ClipData.newPlainText("diagnostico", text));
                    toast("Copiado.");
                })
                .setNeutralButton("Enviar", (d, w) -> {
                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType("text/plain");
                    send.putExtra(Intent.EXTRA_TEXT, text);
                    startActivity(Intent.createChooser(send, "Enviar diagnóstico"));
                })
                .setNegativeButton("Fechar", null).show();
    }

    private double val(String key) {
        EditText e = fields.get(key);
        if (e == null) return 0;
        Double d = OfferParser.num(e.getText().toString());
        return d == null ? 0 : d;
    }

    // =====================================================================
    // Componentes visuais
    // =====================================================================
    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private static String cap(String s) {
        return s.isEmpty() ? s : s.substring(0, 1).toUpperCase(BR) + s.substring(1);
    }

    private LinearLayout.LayoutParams weight() {
        return new LinearLayout.LayoutParams(0, -2, 1f);
    }

    private TextView tv(String s, float sp, int color, Typeface tf) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (tf != null) t.setTypeface(tf);
        return t;
    }

    private void space(LinearLayout col, int h) {
        col.addView(new View(this), new LinearLayout.LayoutParams(1, dp(h)));
    }

    private GradientDrawable rounded(int color, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        return g;
    }

    private int levelColor(double v, double green, double yellow) {
        return Overlay.color(Analyzer.level(v, green, yellow));
    }

    private LinearLayout card(LinearLayout parent) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(rounded(SURF, 20));
        c.setPadding(dp(18), dp(16), dp(18), dp(18));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(14);
        parent.addView(c, lp);
        return c;
    }

    private TextView cardTitle(String s) {
        TextView t = tv(s, 15, TEXT, medium);
        t.setPadding(0, 0, 0, dp(10));
        return t;
    }

    private TextView pill(String s, int color) {
        TextView t = tv(s, 12, color, medium);
        t.setBackground(rounded((color & 0x00FFFFFF) | 0x26000000, 20));
        t.setPadding(dp(12), dp(6), dp(12), dp(6));
        return t;
    }

    private View legend(int color, String s) {
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        View dot = new View(this);
        dot.setBackground(rounded(color, 5));
        r.addView(dot, new LinearLayout.LayoutParams(dp(10), dp(10)));
        TextView t = tv("  " + s, 12, MUTED, null);
        r.addView(t);
        return r;
    }

    private View verdictBar(int g, int y, int r) {
        LinearLayout bar = new LinearLayout(this);
        bar.setBackground(rounded(SURF2, 6));
        int total = Math.max(1, g + y + r);
        int[][] parts = {{g, GREEN}, {y, YELLOW}, {r, RED}};
        for (int[] p : parts) {
            if (p[0] == 0) continue;
            View v = new View(this);
            v.setBackground(rounded(p[1], 6));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, (float) p[0] / total);
            lp.setMargins(dp(1), 0, dp(1), 0);
            bar.addView(v, lp);
        }
        bar.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(12)));
        return bar;
    }

    private View kpi(String value, String label, int color) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.addView(tv(value, 19, color, heavy));
        c.addView(tv(label, 11, MUTED, null));
        return c;
    }

    private View kpiSmall(String value, String label, int color) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.addView(tv(value, 14, color, medium));
        c.addView(tv(label, 10, DIM, null));
        return c;
    }

    private TextView platformBadge(String platform) {
        String label = Offer.UBER.equals(platform) ? "Uber" : Offer.P99.equals(platform) ? "99" : "inDrive";
        int bg = Offer.UBER.equals(platform) ? 0xFFFFFFFF : Offer.P99.equals(platform) ? 0xFFFFD000 : 0xFFB5E61D;
        TextView t = tv(label, 11, Color.BLACK, heavy);
        t.setGravity(Gravity.CENTER);
        t.setBackground(rounded(bg, 8));
        t.setPadding(dp(8), dp(3), dp(8), dp(3));
        return t;
    }

    private TextView primaryButton(String label) {
        TextView b = tv(label, 15, Color.BLACK, medium);
        b.setGravity(Gravity.CENTER);
        b.setBackground(rounded(GREEN, 14));
        return b;
    }

    private TextView secondaryButton(String label) {
        TextView b = tv(label, 14, TEXT, medium);
        b.setGravity(Gravity.CENTER);
        b.setBackground(rounded(SURF2, 14));
        return b;
    }

    private TextView smallButton(String label) {
        TextView b = tv(label, 13, TEXT, medium);
        b.setBackground(rounded(SURF2, 12));
        b.setPadding(dp(14), dp(8), dp(14), dp(8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.leftMargin = dp(8);
        b.setLayoutParams(lp);
        return b;
    }

    interface IntCb { void on(int i); }

    private View chips(String[] labels, int selected, IntCb cb) {
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(this);
        row.setPadding(0, dp(4), 0, dp(4));
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            boolean sel = i == selected;
            TextView t = tv(labels[i], 13, sel ? Color.BLACK : 0xFFC9CDD3, medium);
            t.setBackground(rounded(sel ? TEXT : SURF, 18));
            t.setPadding(dp(16), dp(8), dp(16), dp(8));
            t.setOnClickListener(v -> cb.on(idx));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.rightMargin = dp(8);
            row.addView(t, lp);
        }
        hs.addView(row);
        return hs;
    }

    private EditText input(String value) {
        EditText e = new EditText(this);
        e.setText(value);
        e.setTextColor(TEXT);
        e.setTextSize(15);
        e.setSingleLine(true);
        e.setBackground(rounded(SURF2, 12));
        e.setPadding(dp(14), dp(10), dp(14), dp(10));
        return e;
    }

    private EditText numberInput(String value) {
        EditText e = input(value);
        e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        e.setKeyListener(DigitsKeyListener.getInstance("0123456789.,"));
        return e;
    }

    private void label(LinearLayout parent, String s, int topDp) {
        TextView l = tv(s, 12, MUTED, medium);
        l.setPadding(0, dp(topDp), 0, dp(6));
        parent.addView(l);
    }

    private void field(LinearLayout parent, String labelText, String key, double value, String hint) {
        label(parent, labelText, 14);
        String txt = value == Math.rint(value) && !key.equals("costPerKm") ? String.valueOf((long) value) : Analyzer.dec(value, 2);
        EditText e = numberInput(txt);
        parent.addView(e);
        if (hint != null) {
            TextView h = tv(hint, 11, DIM, null);
            h.setPadding(dp(2), dp(4), 0, 0);
            parent.addView(h);
        }
        fields.put(key, e);
    }

    private void textField(LinearLayout parent, String labelText, String key, String value) {
        label(parent, labelText, 14);
        EditText e = input(value);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        parent.addView(e);
        fields.put(key, e);
    }

    private void pair(LinearLayout parent, String title, String gKey, double g, String yKey, double y) {
        label(parent, title, 16);
        LinearLayout row = new LinearLayout(this);
        LinearLayout gc = new LinearLayout(this);
        gc.setOrientation(LinearLayout.VERTICAL);
        gc.addView(tv("● Verde a partir de", 11, GREEN, null));
        EditText ge = numberInput(Analyzer.dec(g, 2));
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(-1, -2);
        elp.topMargin = dp(4);
        gc.addView(ge, elp);
        LinearLayout yc = new LinearLayout(this);
        yc.setOrientation(LinearLayout.VERTICAL);
        yc.addView(tv("● Amarelo a partir de", 11, YELLOW, null));
        EditText ye = numberInput(Analyzer.dec(y, 2));
        LinearLayout.LayoutParams elp2 = new LinearLayout.LayoutParams(-1, -2);
        elp2.topMargin = dp(4);
        yc.addView(ye, elp2);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
        lp.rightMargin = dp(10);
        row.addView(gc, lp);
        row.addView(yc, weight());
        parent.addView(row);
        fields.put(gKey, ge);
        fields.put(yKey, ye);
    }

    private void check(LinearLayout parent, String text, String key, boolean value) {
        CheckBox c = new CheckBox(this);
        c.setText(text);
        c.setTextColor(0xFFD3D7DD);
        c.setTextSize(14);
        c.setChecked(value);
        c.setPadding(dp(4), dp(8), 0, dp(8));
        parent.addView(c);
        checks.put(key, c);
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}
