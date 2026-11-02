package br.com.corridacerta;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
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
import android.widget.Button;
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
import br.com.corridacerta.core.Offer;
import br.com.corridacerta.core.OfferParser;

/** Telas do app: Início, Histórico e Ajustes. Interface montada em código para não depender de bibliotecas. */
public class MainActivity extends Activity {

    static final int BG = 0xFF0B0C0E, CARD = 0xFF17191D, LINE = 0xFF2A2D33, TEXT = 0xFFF3F4F6, MUTED = 0xFF9CA3AF, ACCENT = 0xFF22C55E;
    static final int REQ_CSV = 42;

    private FrameLayout content;
    private final TextView[] navItems = new TextView[3];
    private int tab = 0;

    // filtros do histórico
    private int period = 1;          // 0 hoje · 1 7 dias · 2 30 dias · 3 tudo
    private String platFilter = "all";
    private int statusFilter = 0;    // 0 todas · 1 aceitas · 2 recusadas
    private String pendingCsv;

    private final Map<String, EditText> fields = new HashMap<>();
    private final Map<String, CheckBox> checks = new HashMap<>();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(CARD);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        content = new FrameLayout(this);
        root.addView(content, new LinearLayout.LayoutParams(-1, 0, 1f));

        LinearLayout nav = new LinearLayout(this);
        nav.setBackgroundColor(CARD);
        String[] names = {"Início", "Histórico", "Ajustes"};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            TextView t = tv(names[i], 14, MUTED, true);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, dp(14), 0, dp(14));
            t.setOnClickListener(v -> showTab(idx));
            navItems[i] = t;
            nav.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));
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
        for (int k = 0; k < 3; k++) navItems[k].setTextColor(k == i ? ACCENT : MUTED);
        content.removeAllViews();
        ScrollView sv = new ScrollView(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(16), dp(20), dp(16), dp(24));
        sv.addView(col);
        content.addView(sv);
        if (i == 0) buildHome(col);
        else if (i == 1) buildHistory(col);
        else buildSettings(col);
    }

    // =====================================================================
    // INÍCIO
    // =====================================================================
    private void buildHome(LinearLayout col) {
        col.addView(tv("Corrida Certa", 26, TEXT, true));
        col.addView(tv("Copiloto para Uber, 99 e inDrive", 14, MUTED, false));
        space(col, 16);

        boolean on = isServiceOn();
        LinearLayout c = card(col);
        TextView st = tv(on ? "● Leitura de tela ATIVA" : "● Leitura de tela DESATIVADA", 16, on ? ACCENT : Overlay.RED, true);
        c.addView(st);
        c.addView(tv(on
                ? "Abra o Uber, a 99 ou o inDrive normalmente. Quando chegar uma oferta, o cartão aparece por cima com o semáforo."
                : "Para ler as ofertas, ative \"Corrida Certa\" em Acessibilidade → Apps instalados.", 13, MUTED, false));
        c.addView(button(on ? "Configurações de Acessibilidade" : "Ativar leitura de tela", v ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))));
        if (!on) {
            c.addView(tv("Android 13 ou mais novo: se a opção aparecer bloqueada, toque em \"Informações do app\" abaixo, "
                    + "depois no menu ⋮ do canto e em \"Permitir configurações restritas\". Volte e ative de novo.", 12, MUTED, false));
            c.addView(button("Informações do app", v -> startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + getPackageName())))));
        }

        LinearLayout t = card(col);
        t.addView(tv("Testar o cartão flutuante", 15, TEXT, true));
        t.addView(tv("Mostra uma oferta de exemplo. Arraste o cartão para onde preferir; toque nele para fechar.", 12, MUTED, false));
        t.addView(button("Mostrar cartão de teste", v -> {
            if (CopilotService.instance != null) CopilotService.instance.showTest();
            else toast("Ative a leitura de tela primeiro.");
        }));

        // Resumo de hoje
        List<Offer> today = filter(Store.history(this), 0, "all", 0);
        int acc = 0, u = 0, n99 = 0, ind = 0;
        double billed = 0, km = 0;
        for (Offer o : today) {
            if (o.accepted) { acc++; billed += o.price; km += o.totalKm(); }
            if (Offer.UBER.equals(o.platform)) u++;
            else if (Offer.P99.equals(o.platform)) n99++;
            else ind++;
        }
        LinearLayout h = card(col);
        h.addView(tv("Hoje", 15, TEXT, true));
        LinearLayout g = new LinearLayout(this);
        g.addView(stat(String.valueOf(today.size()), "ofertas lidas"), new LinearLayout.LayoutParams(0, -2, 1f));
        g.addView(stat(String.valueOf(acc), "aceitas"), new LinearLayout.LayoutParams(0, -2, 1f));
        h.addView(g);
        LinearLayout g2 = new LinearLayout(this);
        g2.addView(stat("R$ " + Analyzer.money(billed), "faturado (aceitas)"), new LinearLayout.LayoutParams(0, -2, 1f));
        g2.addView(stat(km > 0 ? "R$ " + Analyzer.dec(billed / km, 2) : "–", "média por km"), new LinearLayout.LayoutParams(0, -2, 1f));
        h.addView(g2);
        h.addView(tv("Uber " + u + "  ·  99 " + n99 + "  ·  inDrive " + ind, 12, MUTED, false));

        LinearLayout bt = card(col);
        bt.addView(tv("Não deixe o Android fechar o copiloto", 15, TEXT, true));
        bt.addView(tv("Em alguns celulares (Samsung, Xiaomi, Motorola) a economia de bateria desliga serviços. "
                + "Deixe o Corrida Certa como \"Sem restrições\".", 12, MUTED, false));
        bt.addView(button("Ajustar bateria", v -> {
            try {
                startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
            } catch (Exception e) {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            }
        }));

        space(col, 8);
        col.addView(tv("O app só lê o que aparece na tela, no próprio celular. Ele não aceita, não recusa e não toca em nada "
                + "no app de corrida: a decisão é sempre sua.", 11, MUTED, false));
    }

    private boolean isServiceOn() {
        String s = Settings.Secure.getString(getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        return s != null && s.toLowerCase(Locale.ROOT).contains((getPackageName() + "/").toLowerCase(Locale.ROOT));
    }

    // =====================================================================
    // HISTÓRICO
    // =====================================================================
    private void buildHistory(LinearLayout col) {
        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = tv("Histórico", 24, TEXT, true);
        top.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        top.addView(smallButton("CSV", v -> exportCsv()));
        top.addView(smallButton("Limpar", v -> new AlertDialog.Builder(this)
                .setTitle("Apagar todo o histórico?")
                .setPositiveButton("Apagar", (d, w) -> { Store.clear(this); showTab(1); })
                .setNegativeButton("Cancelar", null).show()));
        col.addView(top);
        space(col, 10);

        List<Offer> all = Store.history(this);

        col.addView(chips(new String[]{"Hoje", "7 dias", "30 dias", "Tudo"}, period, i -> { period = i; showTab(1); }));
        String[] plats = {"all", Offer.UBER, Offer.P99, Offer.INDRIVE};
        int pi = 0;
        for (int i = 0; i < plats.length; i++) if (plats[i].equals(platFilter)) pi = i;
        col.addView(chips(new String[]{"Todos", "Uber", "99", "inDrive"}, pi, i -> { platFilter = plats[i]; showTab(1); }));

        List<Offer> base = filter(all, period, platFilter, 0);
        int nAcc = 0;
        for (Offer o : base) if (o.accepted) nAcc++;
        col.addView(chips(new String[]{"Todas " + base.size(), "Aceitas " + nAcc, "Recusadas " + (base.size() - nAcc)},
                statusFilter, i -> { statusFilter = i; showTab(1); }));

        List<Offer> list = filter(all, period, platFilter, statusFilter);
        Analyzer.Rules rules = Store.rules(this);

        if (period != 0) col.addView(dayBars(list));

        // Resumo
        double sum = 0, km = 0, min = 0;
        for (Offer o : list) { sum += o.price; km += o.totalKm(); min += o.totalMin(); }
        LinearLayout s = card(col);
        LinearLayout r1 = new LinearLayout(this);
        r1.addView(stat(String.valueOf(list.size()), "ofertas analisadas"), new LinearLayout.LayoutParams(0, -2, 1f));
        r1.addView(stat("R$ " + Analyzer.money(sum), "total analisado"), new LinearLayout.LayoutParams(0, -2, 1f));
        s.addView(r1);
        LinearLayout r2 = new LinearLayout(this);
        r2.addView(stat(list.isEmpty() ? "–" : "R$ " + Analyzer.money(sum / list.size()), "por corrida"), new LinearLayout.LayoutParams(0, -2, 1f));
        r2.addView(stat(min > 0 ? "R$ " + Analyzer.dec(sum / (min / 60), 2) : "–", "por hora"), new LinearLayout.LayoutParams(0, -2, 1f));
        r2.addView(stat(km > 0 ? "R$ " + Analyzer.dec(sum / km, 2) : "–", "por km"), new LinearLayout.LayoutParams(0, -2, 1f));
        s.addView(r2);

        if (list.isEmpty()) {
            space(col, 20);
            TextView e = tv("Nenhuma oferta neste filtro ainda.", 14, MUTED, false);
            e.setGravity(Gravity.CENTER);
            col.addView(e);
            return;
        }

        SimpleDateFormat dayFmt = new SimpleDateFormat("EEE, dd MMM", Locale.forLanguageTag("pt-BR"));
        SimpleDateFormat hourFmt = new SimpleDateFormat("HH:mm", Locale.ROOT);
        String lastDay = "";
        int shown = 0;
        for (Offer o : list) {
            if (shown++ >= 300) break;
            String day = dayFmt.format(new Date(o.id)).toUpperCase(Locale.forLanguageTag("pt-BR"));
            if (!day.equals(lastDay)) {
                lastDay = day;
                space(col, 8);
                col.addView(tv(day, 12, MUTED, true));
            }
            col.addView(offerCard(o, Analyzer.analyze(o, rules), hourFmt));
        }
    }

    private View offerCard(Offer o, Analyzer.Result a, SimpleDateFormat hourFmt) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(rounded(CARD, 14));
        c.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(8);
        c.setLayoutParams(lp);

        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView badge = tv(o.platformLabel(), 11, Color.WHITE, true);
        int bc = Offer.UBER.equals(o.platform) ? 0xFF000000 : Offer.P99.equals(o.platform) ? 0xFFFFC107 : 0xFF7CB342;
        if (Offer.P99.equals(o.platform)) badge.setTextColor(Color.BLACK);
        badge.setBackground(rounded(bc, 8));
        badge.setPadding(dp(8), dp(4), dp(8), dp(4));
        head.addView(badge);
        LinearLayout tcol = new LinearLayout(this);
        tcol.setOrientation(LinearLayout.VERTICAL);
        tcol.setPadding(dp(10), 0, 0, 0);
        tcol.addView(tv("R$ " + Analyzer.money(o.price) + "   " + hourFmt.format(new Date(o.id)), 17, TEXT, true));
        tcol.addView(tv((o.category != null ? o.category + " · " : "") + Analyzer.dec(o.totalKm(), 1) + " km · "
                + Analyzer.duration(o.totalMin()), 12, MUTED, false));
        head.addView(tcol, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView verdict = tv("● " + a.verdictLabel(), 11, Overlay.color(a.verdict), true);
        head.addView(verdict);
        c.addView(head);

        LinearLayout m = new LinearLayout(this);
        m.setPadding(0, dp(10), 0, dp(6));
        m.addView(metric("R$ " + Analyzer.dec(a.rsKm, 2), "por km", a.levelKm), new LinearLayout.LayoutParams(0, -2, 1f));
        m.addView(metric("R$ " + Analyzer.dec(a.rsHour, 2), "por hora", a.levelHour), new LinearLayout.LayoutParams(0, -2, 1f));
        m.addView(metric(Double.isNaN(o.rating) ? "–" : "★ " + Analyzer.dec(o.rating, 2), "nota", a.levelRating), new LinearLayout.LayoutParams(0, -2, 1f));
        c.addView(m);

        LinearLayout pr = new LinearLayout(this);
        pr.setBackground(rounded(0xFF1F2A22, 8));
        pr.setPadding(dp(10), dp(6), dp(10), dp(6));
        pr.addView(tv("Lucro", 12, MUTED, false), new LinearLayout.LayoutParams(0, -2, 1f));
        pr.addView(tv("R$ " + Analyzer.money(a.profit) + " (" + Math.round(a.profitPct * 100) + "%)", 12, ACCENT, true));
        c.addView(pr);

        for (int i = 0; i < o.addresses.size(); i++) {
            String pin = i == 0 ? "○ " : "◉ ";
            TextView ad = tv(pin + o.addresses.get(i), 12, 0xFFD1D5DB, false);
            ad.setPadding(0, dp(6), 0, 0);
            c.addView(ad);
        }
        if (!a.reasons.isEmpty()) {
            TextView rs = tv("⚠ " + String.join(" · ", a.reasons), 11, Overlay.YELLOW, false);
            rs.setPadding(0, dp(6), 0, 0);
            c.addView(rs);
        }

        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.END);
        actions.setPadding(0, dp(6), 0, 0);
        actions.addView(smallButton(o.accepted ? "✓ Aceita" : "Marcar aceita", v -> {
            o.accepted = !o.accepted;
            Store.save(this);
            showTab(1);
        }));
        actions.addView(smallButton("Apagar", v -> { Store.remove(this, o.id); showTab(1); }));
        c.addView(actions);
        return c;
    }

    private View dayBars(List<Offer> list) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.HORIZONTAL);
        box.setGravity(Gravity.BOTTOM);
        box.setPadding(dp(4), dp(10), dp(4), dp(4));
        int[] counts = new int[7];
        Calendar cal = Calendar.getInstance();
        startOfDay(cal);
        long today0 = cal.getTimeInMillis();
        for (Offer o : list) {
            int ago = (int) Math.floor((today0 - startOfDayMs(o.id)) / 86_400_000.0 + 0.5);
            if (ago >= 0 && ago < 7) counts[6 - ago]++;
        }
        int max = 1;
        for (int v : counts) max = Math.max(max, v);
        String[] wd = {"D", "S", "T", "Q", "Q", "S", "S"};
        for (int i = 0; i < 7; i++) {
            LinearLayout c = new LinearLayout(this);
            c.setOrientation(LinearLayout.VERTICAL);
            c.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM);
            View bar = new View(this);
            bar.setBackground(rounded(counts[i] > 0 ? ACCENT : LINE, 4));
            int h = Math.max(dp(4), dp(60) * counts[i] / max);
            c.addView(bar, new LinearLayout.LayoutParams(dp(14), h));
            Calendar d = Calendar.getInstance();
            d.setTimeInMillis(today0);
            d.add(Calendar.DAY_OF_MONTH, i - 6);
            c.addView(tv(wd[d.get(Calendar.DAY_OF_WEEK) - 1], 10, MUTED, false));
            box.addView(c, new LinearLayout.LayoutParams(0, dp(84), 1f));
        }
        return box;
    }

    private static void startOfDay(Calendar c) {
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
    }

    private static long startOfDayMs(long t) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(t);
        startOfDay(c);
        return c.getTimeInMillis();
    }

    static List<Offer> filter(List<Offer> all, int period, String plat, int status) {
        Calendar c = Calendar.getInstance();
        startOfDay(c);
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
        List<Offer> list = filter(Store.history(this), period, platFilter, statusFilter);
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
                toast("CSV salvo.");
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
        Analyzer.Rules r = Store.rules(this);
        android.content.SharedPreferences p = Store.prefs(this);

        col.addView(tv("Ajustes", 24, TEXT, true));
        space(col, 8);

        LinearLayout s = card(col);
        s.addView(tv("Semáforo", 16, TEXT, true));
        s.addView(tv("Verde = aceitar · Amarelo = analisar · Vermelho = rejeitar. O cartão fica com a pior cor entre os três números.", 12, MUTED, false));
        pair(s, "R$ por km", "kmGreen", r.kmGreen, "kmYellow", r.kmYellow);
        pair(s, "R$ por hora", "hourGreen", r.hourGreen, "hourYellow", r.hourYellow);
        pair(s, "Nota do passageiro", "ratingGreen", r.ratingGreen, "ratingYellow", r.ratingYellow);

        LinearLayout l = card(col);
        l.addView(tv("Limites", 16, TEXT, true));
        field(l, "Valor mínimo da corrida (R$) — abaixo fica vermelho", "minPrice", r.minPrice);
        field(l, "Busca máxima (km) — mais longe fica vermelho · 0 desliga", "maxPickupKm", r.maxPickupKm);
        field(l, "Viagem máxima (km) — mais longa fica amarelo · 0 desliga", "maxTripKm", r.maxTripKm);
        check(l, "Corrida com parada fica amarela", "stopIsYellow", r.stopIsYellow);
        check(l, "Passageiro novo (menos de 10 corridas) fica amarelo", "newPaxIsYellow", r.newPaxIsYellow);
        check(l, "Pagamento em dinheiro fica amarelo", "cashIsYellow", r.cashIsYellow);

        LinearLayout c = card(col);
        c.addView(tv("Lucro real", 16, TEXT, true));
        c.addView(tv("O lucro desconta o custo de cada km rodado (incluindo a busca).", 12, MUTED, false));
        field(c, "Custo por km (R$)", "costPerKm", r.costPerKm);
        c.addView(tv("Calculadora de custo", 13, TEXT, true));
        field(c, "Preço do combustível (R$/litro)", "fuelPrice", p.getFloat("fuelPrice", 6.19f));
        field(c, "Consumo do carro (km/litro)", "kmPerL", p.getFloat("kmPerL", 11f));
        field(c, "Outros custos por km (manutenção, pneus, aluguel/parcela…)", "otherPerKm", p.getFloat("otherPerKm", 0.0f));
        c.addView(button("Calcular custo por km", v -> {
            double fuel = val("fuelPrice"), kml = val("kmPerL"), other = val("otherPerKm");
            if (kml <= 0) { toast("Informe o consumo em km/litro."); return; }
            double cost = fuel / kml + other;
            fields.get("costPerKm").setText(Analyzer.dec(cost, 2));
            toast("Custo: R$ " + Analyzer.dec(cost, 2) + " por km. Toque em Salvar.");
        }));

        LinearLayout a = card(col);
        a.addView(tv("Apps e avisos", 16, TEXT, true));
        check(a, "Ler Uber Driver", "on_" + Offer.UBER, Store.platformEnabled(this, Offer.UBER));
        check(a, "Ler 99 Motorista", "on_" + Offer.P99, Store.platformEnabled(this, Offer.P99));
        check(a, "Ler inDrive", "on_" + Offer.INDRIVE, Store.platformEnabled(this, Offer.INDRIVE));
        check(a, "Falar o resultado em voz alta", "voice", p.getBoolean("voice", false));
        field(a, "Fechar o cartão sozinho depois de (segundos) · 0 = só quando a oferta sumir", "autoHideSec", p.getInt("autoHideSec", 30));

        LinearLayout adv = card(col);
        adv.addView(tv("Avançado", 16, TEXT, true));
        adv.addView(tv("Se um app de corrida mudar de nome de pacote, corrija aqui. Use o diagnóstico para descobrir.", 12, MUTED, false));
        textField(adv, "Pacote do Uber", "pkg_" + Offer.UBER, Store.pkgFor(this, Offer.UBER));
        textField(adv, "Pacote da 99", "pkg_" + Offer.P99, Store.pkgFor(this, Offer.P99));
        textField(adv, "Pacote do inDrive", "pkg_" + Offer.INDRIVE, Store.pkgFor(this, Offer.INDRIVE));
        check(adv, "Modo diagnóstico (guarda o último texto lido com R$)", "diag", p.getBoolean("diag", false));
        adv.addView(button("Ver diagnóstico", v -> showDiagnostics()));

        space(col, 12);
        Button save = button("Salvar ajustes", v -> saveSettings());
        save.setBackground(rounded(ACCENT, 12));
        save.setTextColor(Color.BLACK);
        col.addView(save);
        col.addView(button("Restaurar padrões", v -> new AlertDialog.Builder(this)
                .setTitle("Voltar aos valores padrão do semáforo?")
                .setPositiveButton("Restaurar", (d, w) -> { Store.saveRules(this, new Analyzer.Rules()); showTab(2); })
                .setNegativeButton("Cancelar", null).show()));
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
        r.stopIsYellow = checks.get("stopIsYellow").isChecked();
        r.newPaxIsYellow = checks.get("newPaxIsYellow").isChecked();
        r.cashIsYellow = checks.get("cashIsYellow").isChecked();
        if (r.kmYellow > r.kmGreen || r.hourYellow > r.hourGreen || r.ratingYellow > r.ratingGreen) {
            toast("O valor do amarelo não pode ser maior que o do verde.");
            return;
        }
        Store.saveRules(this, r);
        android.content.SharedPreferences.Editor e = Store.prefs(this).edit();
        e.putFloat("fuelPrice", (float) val("fuelPrice"))
                .putFloat("kmPerL", (float) val("kmPerL"))
                .putFloat("otherPerKm", (float) val("otherPerKm"))
                .putInt("autoHideSec", (int) Math.round(val("autoHideSec")))
                .putBoolean("voice", checks.get("voice").isChecked())
                .putBoolean("diag", checks.get("diag").isChecked());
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
        sb.append("Serviço: ").append(CopilotService.instance != null ? "rodando" : "parado").append("\n\n");
        sb.append("Apps vistos recentemente:\n");
        synchronized (CopilotService.recentPackages) {
            for (String s : CopilotService.recentPackages) {
                String pl = Store.platformFor(this, s);
                sb.append("• ").append(s).append(pl != null ? "  ← " + pl : "").append('\n');
            }
        }
        sb.append("\nÚltimo texto lido com R$:\n");
        sb.append(CopilotService.lastCapture.isEmpty() ? "(nada ainda — ligue o modo diagnóstico)" : CopilotService.lastCapture);
        if (!CopilotService.lastCapture.isEmpty()) {
            int idx = CopilotService.lastCapture.indexOf('\n');
            String pl = CopilotService.lastCapture.substring(1, Math.max(1, CopilotService.lastCapture.indexOf(']')));
            Offer o = idx > 0 ? OfferParser.parse(pl, java.util.Arrays.asList(CopilotService.lastCapture.substring(idx + 1).split("\n"))) : null;
            sb.append("\n\nResultado: ").append(o == null ? "não reconhecido como oferta"
                    : "R$ " + Analyzer.money(o.price) + " · busca " + Analyzer.dec(o.pickupKm, 1) + " km/" + Analyzer.dec(o.pickupMin, 0)
                    + " min · viagem " + Analyzer.dec(o.tripKm, 1) + " km/" + Analyzer.dec(o.tripMin, 0) + " min · nota " + Analyzer.dec(o.rating, 2));
        }
        String text = sb.toString();
        TextView t = tv(text, 12, TEXT, false);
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
                .setNegativeButton("Fechar", null).show();
    }

    private double val(String key) {
        EditText e = fields.get(key);
        if (e == null) return 0;
        Double d = OfferParser.num(e.getText().toString());
        return d == null ? 0 : d;
    }

    // =====================================================================
    // Componentes
    // =====================================================================
    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private TextView tv(String s, float sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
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

    private LinearLayout card(LinearLayout parent) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(rounded(CARD, 16));
        c.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(12);
        parent.addView(c, lp);
        return c;
    }

    private Button button(String label, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(TEXT);
        b.setBackground(rounded(LINE, 12));
        b.setOnClickListener(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(46));
        lp.topMargin = dp(10);
        b.setLayoutParams(lp);
        return b;
    }

    private TextView smallButton(String label, View.OnClickListener l) {
        TextView b = tv(label, 13, TEXT, true);
        b.setBackground(rounded(LINE, 10));
        b.setPadding(dp(12), dp(7), dp(12), dp(7));
        b.setOnClickListener(l);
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
        row.setPadding(0, dp(4), 0, dp(6));
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            TextView t = tv(labels[i], 13, i == selected ? Color.BLACK : TEXT, i == selected);
            t.setBackground(rounded(i == selected ? TEXT : CARD, 18));
            t.setPadding(dp(14), dp(7), dp(14), dp(7));
            t.setOnClickListener(v -> cb.on(idx));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.rightMargin = dp(8);
            row.addView(t, lp);
        }
        hs.addView(row);
        return hs;
    }

    private View stat(String value, String label) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(0, dp(8), dp(8), dp(4));
        c.addView(tv(value, 18, TEXT, true));
        c.addView(tv(label, 11, MUTED, false));
        return c;
    }

    private View metric(String value, String label, int level) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.addView(tv(value, 14, Overlay.color(level), true));
        c.addView(tv(label, 11, MUTED, false));
        return c;
    }

    private EditText numberInput(String value) {
        EditText e = new EditText(this);
        e.setText(value);
        e.setTextColor(TEXT);
        e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        e.setKeyListener(DigitsKeyListener.getInstance("0123456789.,"));
        e.setSingleLine(true);
        return e;
    }

    private void field(LinearLayout parent, String label, String key, double value) {
        TextView l = tv(label, 12, MUTED, false);
        l.setPadding(0, dp(10), 0, 0);
        parent.addView(l);
        String txt = value == Math.rint(value) && !key.equals("costPerKm") ? String.valueOf((long) value) : Analyzer.dec(value, 2);
        EditText e = numberInput(txt);
        parent.addView(e);
        fields.put(key, e);
    }

    private void textField(LinearLayout parent, String label, String key, String value) {
        TextView l = tv(label, 12, MUTED, false);
        l.setPadding(0, dp(10), 0, 0);
        parent.addView(l);
        EditText e = new EditText(this);
        e.setText(value);
        e.setTextColor(TEXT);
        e.setSingleLine(true);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        parent.addView(e);
        fields.put(key, e);
    }

    private void pair(LinearLayout parent, String title, String gKey, double g, String yKey, double y) {
        TextView t = tv(title, 13, TEXT, true);
        t.setPadding(0, dp(12), 0, 0);
        parent.addView(t);
        LinearLayout row = new LinearLayout(this);
        LinearLayout gc = new LinearLayout(this);
        gc.setOrientation(LinearLayout.VERTICAL);
        gc.addView(tv("● Verde a partir de", 11, Overlay.GREEN, false));
        EditText ge = numberInput(Analyzer.dec(g, 2));
        gc.addView(ge);
        LinearLayout yc = new LinearLayout(this);
        yc.setOrientation(LinearLayout.VERTICAL);
        yc.addView(tv("● Amarelo a partir de", 11, Overlay.YELLOW, false));
        EditText ye = numberInput(Analyzer.dec(y, 2));
        yc.addView(ye);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
        lp.rightMargin = dp(8);
        row.addView(gc, lp);
        row.addView(yc, new LinearLayout.LayoutParams(0, -2, 1f));
        parent.addView(row);
        parent.addView(tv("Abaixo do amarelo: vermelho", 11, MUTED, false));
        fields.put(gKey, ge);
        fields.put(yKey, ye);
    }

    private void check(LinearLayout parent, String label, String key, boolean value) {
        CheckBox c = new CheckBox(this);
        c.setText(label);
        c.setTextColor(TEXT);
        c.setChecked(value);
        c.setPadding(0, dp(6), 0, dp(6));
        parent.addView(c);
        checks.put(key, c);
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}
