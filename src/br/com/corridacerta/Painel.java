package br.com.corridacerta;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.text.method.DigitsKeyListener;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 4.31: telas novas do app (Início, Histórico, Finanças, Ajustes). Só apresentação e lançamentos manuais:
 * os números vêm das mesmas contas de antes (EarningsSummary / PerformanceMetrics); nada de aceite muda aqui.
 */
public final class Painel extends Activity {
    // 5.147 (Eric, 08/12 19:15): preto e dourado, "premium" (antes: índigo com fundo claro)
    private static final int INK = Tema.INK, MUTED = Tema.MUTED, BG = Tema.BG, CARD = Tema.CARD, LINE = Tema.LINE,
            ACCENT = Tema.GOLD, ACCENT_SOFT = Tema.GOLD_SOFT, GOOD = Tema.GOOD, BAD = Tema.BAD, WARN = Tema.WARN, HEAD = Tema.HEAD,
            HEAD2 = Tema.HEAD2, SOFT = Tema.SOFT, ON = Tema.ON_GOLD;
    private static final Locale BR = Locale.forLanguageTag("pt-BR");
    private int tab;
    private String mode = "week";
    private int rideState;
    private LinearLayout content, nav;

    // ---------- base ----------
    private int dp(float n) { return Math.round(n * getResources().getDisplayMetrics().density); }
    private static String money(long cents) { return String.format(BR, "R$ %,.2f", cents / 100.0); }
    private static String num(double v, int digits) { return Double.isNaN(v) || Double.isInfinite(v) ? "—" : String.format(BR, "%,." + digits + "f", v); }
    private static String moneyOr(double reais) { return Double.isNaN(reais) || Double.isInfinite(reais) ? "—" : String.format(BR, "R$ %,.2f", reais); }
    private String today() { return Rota77Ledger.day(System.currentTimeMillis()); }

    private GradientDrawable round(int color, float radius) { GradientDrawable g = new GradientDrawable(); g.setColor(color); g.setCornerRadius(dp(radius)); return g; }

    private TextView text(String value, float size, int color, boolean bold) {
        TextView t = new TextView(this);
        // 5.182 (Eric, 10/12 11:21: letra do celular maior cortava tudo em "R$..."): segue a letra do celular só até 15% a mais
        float fs = 1f; try { fs = getResources().getConfiguration().fontScale; } catch (Throwable ignored) { }
        t.setText(value); t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP, size * Math.min(Math.max(fs, 0.85f), 1.15f)); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        return t;
    }

    private LinearLayout column() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private LinearLayout row() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l; }

    private LinearLayout card() {
        LinearLayout c = column();
        GradientDrawable bg = round(CARD, 22); bg.setStroke(Math.max(1, dp(1)), LINE); c.setBackground(bg); // 5.147: cartão grafite com borda fina
        c.setPadding(dp(18), dp(16), dp(18), dp(16));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(dp(16), dp(7), dp(16), dp(7));
        c.setLayoutParams(p);
        return c;
    }

    private void section(String title) { content.addView(sectionView(title)); }
    private TextView sectionView(String title) {
        TextView t = text(title, 17, INK, true);
        t.setPadding(dp(20), dp(20), dp(20), dp(4));
        return t;
    }

    private View divider() { View v = new View(this); v.setBackgroundColor(LINE); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(1)); p.setMargins(0, dp(10), 0, dp(10)); v.setLayoutParams(p); return v; }

    /** Linha "rótulo ........ valor". */
    private LinearLayout line(String label, String value, int valueColor, boolean strong) {
        LinearLayout r = row();
        r.setPadding(0, dp(5), 0, dp(5));
        r.addView(text(label, strong ? 16 : 15, strong ? INK : MUTED, strong), new LinearLayout.LayoutParams(0, -2, 1));
        r.addView(text(value, strong ? 17 : 15, valueColor, true));
        return r;
    }

    /** 5.214: tamanho da letra do valor do bloco pelo comprimento (3 blocos por linha cabem ~11 caracteres a 12sp). Pura. */
    public static int metricSp(String v) { int n = v == null ? 0 : v.length(); return n <= 6 ? 17 : n <= 8 ? 15 : n <= 10 ? 13 : 12; }
    /** Bloco de indicador: valor grande e rótulo pequeno. */
    private LinearLayout metric(String label, String value, int color) {
        LinearLayout c = column();
        c.setBackground(round(SOFT, 14));
        c.setPadding(dp(10), dp(10), dp(10), dp(10));
        TextView v = text(value, metricSp(value), color, true); v.setMaxLines(2); // 5.214 (Eric, 17/12 05:23: "R$ 1.41…, R$ 2.57… — tudo que tem no aplicativo tem que dar pra ver"): letra menor no valor comprido, sem reticências
        c.addView(v);
        c.addView(text(label, 12, MUTED, false));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
        p.setMargins(dp(3), 0, dp(3), 0);
        c.setLayoutParams(p);
        return c;
    }

    /** Linha de ação com seta, como item de lista. */
    private LinearLayout action(String title, String subtitle, final Runnable run) {
        LinearLayout r = row();
        r.setPadding(0, dp(10), 0, dp(10));
        LinearLayout texts = column();
        texts.addView(text(title, 16, INK, true));
        if (subtitle != null && !subtitle.isEmpty()) texts.addView(text(subtitle, 13, MUTED, false));
        r.addView(texts, new LinearLayout.LayoutParams(0, -2, 1));
        r.addView(new IconView(this, IconView.CHEVRON, ACCENT), new LinearLayout.LayoutParams(dp(22), dp(22)));
        r.setOnClickListener(v -> { try { run.run(); } catch (Throwable t) { fail(t); } });
        return r;
    }

    /** 5.08: botão de um controle segmentado (o escolhido fica branco, "levantado"). Use dentro de {@link #segRow()}. */
    private TextView chip(String label, boolean selected, final Runnable run) {
        TextView t = text(label, 14, selected ? ON : INK, true);
        t.setGravity(Gravity.CENTER); t.setSingleLine(true);
        if (selected) t.setBackground(round(ACCENT, 12)); // 5.147: escolhido em dourado
        t.setPadding(dp(4), dp(9), dp(4), dp(9));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
        p.setMargins(dp(2), 0, dp(2), 0);
        t.setLayoutParams(p);
        t.setOnClickListener(v -> run.run());
        return t;
    }
    private LinearLayout segRow() {
        LinearLayout r = row();
        GradientDrawable sb = round(CARD, 16); sb.setStroke(Math.max(1, dp(1)), LINE); r.setBackground(sb);
        r.setPadding(dp(4), dp(4), dp(4), dp(4));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.setMargins(dp(16), dp(14), dp(16), dp(4));
        r.setLayoutParams(p);
        return r;
    }

    /** 5.106: gasto pessoal do dia com categoria (entra nos custos do dia). */
    private void foodCost(final String cat, String title, String hint) {
        LinearLayout box = column(); box.setPadding(dp(22), dp(8), dp(22), 0);
        final EditText value = field(box, "Valor (R$)", "");
        final EditText day = field(box, "Dia (dia/mês)", shortDay(today()));
        day.setInputType(InputType.TYPE_CLASS_DATETIME | InputType.TYPE_DATETIME_VARIATION_DATE); day.setKeyListener(DigitsKeyListener.getInstance("0123456789/"));
        final EditText note = new EditText(this); note.setHint("O que foi (ex.: " + hint + ")"); note.setSingleLine(true); box.addView(note);
        new AlertDialog.Builder(this).setTitle(title).setView(box).setPositiveButton("Lançar", (d, w) -> {
            try { String dd = dayFrom(day.getText().toString()); long cents = Math.round(km(value.getText().toString()) * 100);
                book().addExtra(dd, cents, note.getText().toString().trim().isEmpty() ? hint : note.getText().toString(), cat);
                Toast.makeText(this, money(cents) + " lançado em " + shortDay(dd), Toast.LENGTH_SHORT).show(); render(); } catch (Throwable t) { fail(t); }
        }).setNegativeButton("Cancelar", null).show();
    }

    /** 4.52: gasto avulso num dia (entra nos custos e no lucro daquele dia). */
    private void extraCost() {
        LinearLayout box = column(); box.setPadding(dp(22), dp(8), dp(22), 0);
        final EditText value = field(box, "Valor (R$)", "");
        final EditText day = field(box, "Dia (dia/mês)", shortDay(today()));
        day.setInputType(InputType.TYPE_CLASS_DATETIME | InputType.TYPE_DATETIME_VARIATION_DATE); day.setKeyListener(DigitsKeyListener.getInstance("0123456789/"));
        final EditText note = new EditText(this); note.setHint("O que foi (ex.: multa devolução Localiza)"); note.setSingleLine(true); box.addView(note);
        new AlertDialog.Builder(this).setTitle("Gasto extra").setView(box).setPositiveButton("Lançar", (d, w) -> {
            try {
                String dd = dayFrom(day.getText().toString());
                long cents = Math.round(km(value.getText().toString()) * 100);
                book().addExtra(dd, cents, note.getText().toString());
                Toast.makeText(this, money(cents) + " lançado em " + shortDay(dd), Toast.LENGTH_SHORT).show();
                render();
            } catch (Throwable t) { fail(t); }
        }).setNegativeButton("Cancelar", null).show();
    }
    /** 4.48: refaz a gasolina de um período com o consumo real (ex.: 9 km/l de 05/11 até hoje). */
    private void recostFuel() {
        Rota77Finance book; try { book = book(); } catch (Throwable t) { fail(t); return; }
        String start = book.snapshot().optString("start_day", today());
        CarPlan k = CarPlan.load(this);
        LinearLayout box = column(); box.setPadding(dp(22), dp(8), dp(22), 0);
        final EditText from = field(box, "De (dia/mês)", shortDay(start));
        final EditText to = field(box, "Até (dia/mês)", shortDay(today()));
        for (EditText e : new EditText[]{from, to}) { e.setInputType(InputType.TYPE_CLASS_DATETIME | InputType.TYPE_DATETIME_VARIATION_DATE); e.setKeyListener(DigitsKeyListener.getInstance("0123456789/")); }
        final EditText kml = field(box, "Consumo real (km por litro)", "9");
        final EditText price = field(box, "Preço do litro (R$)", k != null && !"eletrico".equals(k.energy) ? num(k.priceCents / 100.0, 2) : "5,89");
        final EditText weekly = field(box, "Aluguel por semana (R$) — vazio mantém", "");
        box.addView(text("Os dias nesse intervalo passam a usar esse consumo (e esse aluguel, se informado). Antes e depois fica como estava. Ex.: Mobi de 05/11 a 17/11, 9 km/l, R$ 1.011,60 por semana.", 13, MUTED, false));
        new AlertDialog.Builder(this).setTitle("Corrigir custos de dias passados").setView(box).setPositiveButton("Corrigir", (d, w) -> {
            try {
                String a = dayFrom(from.getText().toString()), b = dayFrom(to.getText().toString());
                double c = km(kml.getText().toString());
                long p = Math.round(km(price.getText().toString()) * 100);
                String wk = weekly.getText().toString().trim();
                long wc = wk.isEmpty() ? -1 : Math.round(km(wk) * 100);
                int n = book().recostCar(a, b, wc, p, c);
                Toast.makeText(this, "Custos refeitos de " + shortDay(a) + " a " + shortDay(b) + ": " + num(c, 1) + " km/l" + (wc >= 0 ? ", aluguel " + money(wc) + "/semana" : "") + (n > 0 ? " (" + n + " dia(s)/período(s) fechados)" : ""), Toast.LENGTH_LONG).show();
                render();
            } catch (Throwable t) { fail(t); }
        }).setNegativeButton("Cancelar", null).show();
    }
    /** "05/11" ou "05/11/2026" para "2026-11-05" (ano atual quando não informado). */
    private static String dayFrom(String raw) {
        String[] p = raw.trim().split("[/.-]");
        if (p.length < 2) throw new IllegalArgumentException("Use dia/mês, ex.: 05/11");
        int d = Integer.parseInt(p[0].trim()), m = Integer.parseInt(p[1].trim());
        int y = p.length > 2 && !p[2].trim().isEmpty() ? Integer.parseInt(p[2].trim()) : java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
        if (y < 100) y += 2000;
        return String.format(java.util.Locale.ROOT, "%04d-%02d-%02d", y, m, d);
    }
    private void openCar(int index) { startActivity(new Intent(this, CarroMeta.class).putExtra("car_index", index)); }
    private void carMenu(final int index, boolean inUse) {
        String[] options = inUse ? new String[]{"Ver conta e editar", "Apagar"} : new String[]{"Usar este carro agora", "Ver conta e editar", "Apagar"};
        new AlertDialog.Builder(this).setItems(options, (d, w) -> {
            String o = options[w];
            if (o.startsWith("Usar")) { CarPlan.use(this, index); Toast.makeText(this, "Carro em uso: semáforo, aceite e lucro já seguem este carro", Toast.LENGTH_LONG).show(); render(); }
            else if (o.startsWith("Ver")) openCar(index);
            else new AlertDialog.Builder(this).setMessage("Apagar este carro?").setPositiveButton("Apagar", (x, y) -> { CarPlan.remove(this, index); render(); }).setNegativeButton("Voltar", null).show();
        }).show();
    }
    private void fail(Throwable t) { new AlertDialog.Builder(this).setMessage("Não foi possível concluir: " + (t.getMessage() == null ? t.toString() : t.getMessage())).setPositiveButton("Fechar", null).show(); }

    // ---------- dados ----------
    private Rota77Finance book() { return new Rota77Finance(getFilesDir(), System.currentTimeMillis(), Rota77App.fee(this)); }

    private JSONObject summary(String from, String to) throws Exception { return EarningsSummary.range(book(), Rota77App.ledger(this), from, to, today()); }

    /** 5.05: período escolhido pelo motorista (do dia tal até o dia tal). */
    private static String customFrom, customTo;
    private String[] window() {
        if ("custom".equals(mode) && customFrom != null && customTo != null) return new String[]{customFrom, customTo};
        return EarningsSummary.window("custom".equals(mode) ? "week" : mode, today(), today());
    }
    private String periodName() { return "today".equals(mode) ? "dia" : "week".equals(mode) ? "semana" : "month".equals(mode) ? "mês" : "período"; }
    private void pickRange() {
        final java.util.Calendar k = java.util.Calendar.getInstance();
        String[] w = window(); k.setTimeInMillis(dayStart(w[0]));
        android.app.DatePickerDialog d1 = new android.app.DatePickerDialog(this, (v, y, m, dd) -> {
            final String from = String.format(Locale.ROOT, "%04d-%02d-%02d", y, m + 1, dd);
            java.util.Calendar k2 = java.util.Calendar.getInstance();
            android.app.DatePickerDialog d2 = new android.app.DatePickerDialog(this, (v2, y2, m2, d2d) -> {
                String to = String.format(Locale.ROOT, "%04d-%02d-%02d", y2, m2 + 1, d2d);
                if (to.compareTo(today()) > 0) to = today();
                if (to.compareTo(from) < 0) { Toast.makeText(this, "O dia final tem que ser depois do inicial", Toast.LENGTH_LONG).show(); return; }
                customFrom = from; customTo = to; mode = "custom"; selectedDay = ""; render();
            }, k2.get(java.util.Calendar.YEAR), k2.get(java.util.Calendar.MONTH), k2.get(java.util.Calendar.DAY_OF_MONTH));
            d2.setTitle("Até o dia"); d2.getDatePicker().setMinDate(dayStart(from)); d2.getDatePicker().setMaxDate(System.currentTimeMillis()); d2.show();
        }, k.get(java.util.Calendar.YEAR), k.get(java.util.Calendar.MONTH), k.get(java.util.Calendar.DAY_OF_MONTH));
        d1.setTitle("Do dia"); d1.getDatePicker().setMaxDate(System.currentTimeMillis()); d1.show();
    }

    private static String shortDay(String day) { return day.length() >= 10 ? day.substring(8, 10) + "/" + day.substring(5, 7) : day; }

    // ---------- ciclo ----------
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        try { getWindow().setStatusBarColor(HEAD); getWindow().setNavigationBarColor(Tema.NAV); } catch (Throwable ignored) { }
        LinearLayout root = column();
        root.setBackgroundColor(BG);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        content = column();
        content.setPadding(0, 0, 0, dp(18));
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        nav = row();
        GradientDrawable nb = new GradientDrawable(); nb.setColor(Tema.NAV); nb.setStroke(Math.max(1, dp(1)), LINE); nav.setBackground(nb); // 5.147
        nav.setPadding(dp(6), dp(8), dp(6), dp(10));
        root.addView(nav, new LinearLayout.LayoutParams(-1, -2));
        setContentView(root);
        if (b != null) { tab = b.getInt("tab", 0); mode = b.getString("mode", "week"); customFrom = b.getString("from", customFrom); customTo = b.getString("to", customTo); if ("custom".equals(mode) && (customFrom == null || customTo == null)) mode = "week"; }
        handleAction(getIntent());
    }

    /** 5.97: "Lançar venda" do menu da bolinha abre direto o formulário. */
    private void handleAction(android.content.Intent i) {
        if (i != null && i.getBooleanExtra("recarga", false)) { i.removeExtra("recarga"); tab = 3; content.post(() -> { try { rechargeForm(); } catch (Throwable t) { fail(t); } }); return; }
        if (i != null && i.getBooleanExtra("bateria", false)) { i.removeExtra("bateria"); tab = 0; content.post(() -> { try { batteryForm(); } catch (Throwable t) { fail(t); } }); return; } // 5.239
        if (i != null && i.getBooleanExtra("atualizar", false)) { i.removeExtra("atualizar"); content.post(() -> Updater.install(this)); return; }
        if (i == null || !i.getBooleanExtra("venda", false)) return;
        i.removeExtra("venda"); tab = 3;
        content.post(() -> { try { extraSale(); } catch (Throwable t) { fail(t); } });
    }
    @Override protected void onNewIntent(android.content.Intent i) { super.onNewIntent(i); setIntent(i); handleAction(i); render(); }

    @Override protected void onSaveInstanceState(Bundle out) { super.onSaveInstanceState(out); out.putInt("tab", tab); out.putString("mode", mode); if (customFrom != null) { out.putString("from", customFrom); out.putString("to", customTo); } }

    /** 5.105: fecha o dia 04/12 (pedido do Eric às 00:16 de 05/12). */
    /** 5.106: tira a alimentação estimada (R$/dia) de "Meu carro": agora ele lança o que gastou de verdade. */
    private void semComidaEstimada() {
        try { android.content.SharedPreferences p = Store.prefs(this); if (Novo.sim || p.getBoolean("fix_food_20261205", false)) return;
            java.util.List<CarPlan> cars = CarPlan.all(this); for (CarPlan k : cars) k.dailyCostCents = 0;
            if (!cars.isEmpty()) CarPlan.saveAll(this, cars, CarPlan.activeIndex(this));
            p.edit().putLong("car_daily_cost", 0).putBoolean("fix_food_20261205", true).apply();
            if (!p.getBoolean("fix_dia_20261204", false)) return; book().fixGastos20261204();
        } catch (Throwable ignored) { }
    }
    private void fechaDia20261204() {
        try {
            android.content.SharedPreferences p = Store.prefs(this);
            if (Novo.sim || p.getBoolean("fix_dia_20261204", false)) return;
            Rota77App.ledger(this).fixNight20261205();
            book().fixGastos20261204(); // 5.106
            book().fixOdo20261205();
            long now = System.currentTimeMillis(), six = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.ROOT) {{ setTimeZone(java.util.TimeZone.getTimeZone("America/Sao_Paulo")); }}.parse("2026-12-05 06:00").getTime();
            float g = p.getFloat("gps_km_2026-12-05", 0f);
            p.edit().putFloat("gps_km_2026-12-05", now < six ? 0f : Math.max(0f, g - 9f)).putFloat("gps_anchor_2026-12-05", now < six ? 0f : Math.max(0f, g - 9f)).putBoolean("fix_dia_20261204", true).apply(); // km da madrugada (≈9 km) ficam em 04/12
            Geo.syncFile(this);
            Toast.makeText(this, "Dia 04/12 fechado: hodômetro 61.599 e a corrida da madrugada no dia 04", Toast.LENGTH_LONG).show();
        } catch (Throwable ignored) { }
    }
    @Override protected void onResume() { super.onResume(); fechaDia20261204(); try { book().fixDup20261206(); } catch (Throwable ignored) { } try { book().fixOdo20261221(); } catch (Throwable ignored) { } try { book().fixKm20261229(); } catch (Throwable ignored) { } try { book().fixKm20261230(Rota77App.ledger(this)); } catch (Throwable ignored) { } try { book().fixPessoal20261206(); } catch (Throwable ignored) { } try { book().viagem20261215(); } catch (Throwable ignored) { } try { book().zarp20261216(); } catch (Throwable ignored) { } try { UberReader.migrar5224(Store.prefs(this)); } catch (Throwable ignored) { } Online.syncJornada(this, System.currentTimeMillis(), true); try { Online.fix20261218(getFilesDir(), System.currentTimeMillis()); Jornada.fix20261218(this, System.currentTimeMillis()); } catch (Throwable ignored) { } // 5.222 // 5.211 // 5.204 // 5.128 // 5.117
        semComidaEstimada(); Updater.achou = () -> { try { if (!isFinishing() && (tab == 0 || tab == 4)) render(); } catch (Throwable ignored) { } }; Saldo99.mudou = () -> { try { if (!isFinishing() && tab == 0 && System.currentTimeMillis() - mexeuEm > 5000) render(); } catch (Throwable ignored) { } }; /* 5.265 */ Updater.maybeCheck(this, 60_000L); GeoService.ensure(this); Geo.syncFile(this); try { if (book().fixEnergy20261126()) android.widget.Toast.makeText(this, "Energia corrigida desde 19/11: R$0,28 por km", android.widget.Toast.LENGTH_LONG).show(); } catch (Throwable ignored) { } Alertas.dangerDefaults(this); /* 5.52 */ try { Store.prefs(this).edit().putLong("rota77MonthlyFeeCents", 0).apply(); } catch (Throwable ignored) { } try { if (book().fixRotaFeeUndo20261201()) android.widget.Toast.makeText(this, "Rota: sem mensalidade e sem taxa (o valor que toca já é líquido)", android.widget.Toast.LENGTH_LONG).show(); } catch (Throwable ignored) { } try { if (book().fix99Period20261129()) { Receipt99 r99 = new Receipt99(getFilesDir()); org.json.JSONObject tt = r99.snapshot().optJSONObject("daily_totals"); long now0 = System.currentTimeMillis(); for (String d : new String[]{"2026-11-14", "2026-11-20", "2026-11-25"}) { org.json.JSONObject m = tt == null ? null : tt.optJSONObject(d); if (m != null) r99.dailyTotal(d, m.optLong("cents"), now0); } android.widget.Toast.makeText(this, "99 de novembro acertada: R$3.942,55", android.widget.Toast.LENGTH_LONG).show(); } } catch (Throwable ignored) { } try { if (book().fixRent20261129()) android.widget.Toast.makeText(this, "Aluguel tirado de 23, 24 e 25/11 (carro sem diária)", android.widget.Toast.LENGTH_LONG).show(); } catch (Throwable ignored) { } try { if (book().fixOdo20261129()) android.widget.Toast.makeText(this, "Km corrigido: 28/11 = 309 km (59.516 → 59.825). Hoje começa em 59.825", android.widget.Toast.LENGTH_LONG).show(); } catch (Throwable ignored) { } try { RotaNegociaPolicy.floor(this); FareColors.load(this); RotaNegociaPolicy.acceptRateCents = Rota77App.rateMinimum(this); RotaNegociaPolicy.load(this); Alertas.defaults(this); } catch (Throwable ignored) { } try { Rota77Ledger l = Rota77App.ledger(this); l.repairAbandoned(); l.dropBadAutoTotal(today(), System.currentTimeMillis()); } catch (Throwable ignored) { } render(); }

    /** 5.06: quem quer saber do dia tocado no gráfico (negociações, horários). Limpo a cada tela. */
    private final List<java.util.function.Consumer<String>> dayListeners = new ArrayList<>();
    private void render() {
        content.removeAllViews();
        dayListeners.clear(); negHolder = null; hoursHolder = null;
        if (Novo.faltaAviso(this)) { LinearLayout c = card(); c.addView(text("Antes de usar o Corrida Certa", 19, INK, true)); TextView t = text(Novo.AVISO, 15, INK, false); t.setPadding(0, dp(12), 0, dp(14)); c.addView(t); c.addView(bigButton("Entendi e quero usar", ACCENT, ON, () -> { Novo.aceitou(this); render(); })); content.addView(c); return; } // 5.288
        try {
            if (tab == 0) home(); else if (tab == 1) metas(); else if (tab == 2) history(); else if (tab == 3) finance(); else settings();
        } catch (Throwable t) {
            LinearLayout c = card();
            c.addView(text("Não foi possível montar esta tela", 16, BAD, true));
            c.addView(text(String.valueOf(t), 13, MUTED, false));
            content.addView(c);
        }
        nav.removeAllViews();
        String[] names = {"Início", "Metas", "Histórico", "Finanças", "Ajustes"}, icons = {IconView.HOME, IconView.FLAG, IconView.HISTORY, IconView.WALLET, IconView.SETTINGS}; // 5.147: aba Metas
        for (int i = 0; i < 5; i++) {
            final int index = i;
            boolean sel = i == tab;
            LinearLayout item = column();
            item.setGravity(Gravity.CENTER);
            item.setPadding(0, dp(2), 0, dp(2));
            // ícone dentro de uma "pílula" quando a aba está aberta
            LinearLayout pill = column(); pill.setGravity(Gravity.CENTER);
            if (sel) pill.setBackground(round(ACCENT, 16));
            pill.addView(new IconView(this, icons[i], sel ? ON : Tema.DIM), new LinearLayout.LayoutParams(dp(24), dp(24)));
            pill.setPadding(dp(14), dp(4), dp(14), dp(4));
            item.addView(pill, new LinearLayout.LayoutParams(-2, -2));
            TextView n = text(names[i], 11, sel ? ACCENT : MUTED, sel); n.setGravity(Gravity.CENTER); n.setPadding(0, dp(4), 0, 0); n.setSingleLine(true);
            item.addView(n);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
            p.setMargins(dp(1), 0, dp(1), 0);
            item.setOnClickListener(v -> { tab = index; render(); });
            nav.addView(item, p);
        }
    }

    /** 5.08: cabeçalho do Início com os ganhos de hoje em destaque. */
    private void homeHeader(JSONObject s, JSONObject time) {
        LinearLayout h = column();
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{HEAD, HEAD2});
        float r = dp(28); g.setCornerRadii(new float[]{0, 0, 0, 0, r, r, r, r});
        h.setBackground(g);
        h.setPadding(dp(22), dp(20), dp(22), dp(22));
        String date = new SimpleDateFormat("EEEE, d 'de' MMMM", BR).format(new Date());
        h.addView(text(date.substring(0, 1).toUpperCase(BR) + date.substring(1), 13, Tema.GOLD_LIGHT, false));
        TextView lab = text("Ganhos de hoje", 15, MUTED, true); lab.setPadding(0, dp(10), 0, 0); h.addView(lab);
        h.addView(text(money(s.optLong("income_cents")), 40, ACCENT, true));
        { // 5.170 (Eric, 09/12 21:54): 99 e Uber lidos da tela dos apps; Rota pela nossa conta
            long g99 = Ganhos.lido(this, Conecta.N99), gUb = Ganhos.lido(this, Conecta.UBER);
            LinearLayout tiles = row(); tiles.setPadding(0, dp(8), 0, dp(2)); // 5.180 (Eric, 10/12 07:34): lado a lado, só o ganho, igual a Gentilly
            String[][] ps0 = {{"Rota", money(s.optLong("rota_cents")), ""}, {"99", money(s.optLong("other99_cents")), g99 >= 0 ? " ✓" : ""}, {"Uber", money(s.optLong("uber_cents")), gUb >= 0 ? " ✓" : ""}};
            String[][] ps = ps0; if (s.optLong("blabla_cents") > 0) { ps = java.util.Arrays.copyOf(ps0, 4); ps[3] = new String[]{"BlaBla", money(s.optLong("blabla_cents")), ""}; } // 5.198
            for (int k = 0; k < ps.length; k++) { LinearLayout t = column(); t.setBackground(round(SOFT, 14)); t.setPadding(dp(10), dp(8), dp(10), dp(8));
                t.addView(text(ps[k][0] + ps[k][2], 12, MUTED, true)); String pv = ps[k][1].replace("R$ ", "R$"); TextView v = text(pv, metricSp(pv), INK, true); v.setMaxLines(2); t.addView(v); /* 5.214 */
                LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1); if (k > 0) tp.leftMargin = dp(6); tiles.addView(t, tp); }
            h.addView(tiles);
            if (g99 >= 0 || gUb >= 0) h.addView(text("✓ = lido da tela do app", 11, MUTED, false));
        }
        LinearLayout m = row(); m.setPadding(0, dp(14), 0, 0); // 5.182: duas linhas (3 + 2), sem "R$..."
        double profit = PerformanceMetrics.profit(s);
        m.addView(headTile("lucro", moneyOr(profit)));
        m.addView(headTile("km", s.optInt("missing_km") > 0 ? "—" : num(s.optDouble("km", 0), 0)));
        m.addView(headTile("R$/km", num(PerformanceMetrics.perKm(s), 2)));
        h.addView(m);
        LinearLayout m2 = row(); m2.setPadding(0, dp(6), 0, 0);
        m2.addView(headTile("R$/hora", num(PerformanceMetrics.perHour(s, time), 0)));
        m2.addView(headTile("R$/min", perMinTxt(PerformanceMetrics.perHour(s, time)))); // 5.144 (Eric, 08/12 12:45): quanto rende o minuto trabalhado
        h.addView(m2);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2); hp.setMargins(0, 0, 0, dp(6));
        content.addView(h, hp);
    }
    private LinearLayout headTile(String label, String value) {
        LinearLayout c = column();
        GradientDrawable tb = round(0x14ffffff, 14); tb.setStroke(Math.max(1, dp(1)), 0x22000000 | (Tema.GOLD & 0xffffff)); c.setBackground(tb);
        c.setPadding(dp(8), dp(8), dp(8), dp(8));
        TextView v = text(value, 16, INK, true); v.setSingleLine(true);
        if (android.os.Build.VERSION.SDK_INT >= 26) try { v.setAutoSizeTextTypeUniformWithConfiguration(10, 18, 1, android.util.TypedValue.COMPLEX_UNIT_DIP); } catch (Throwable ignored) { } // 5.182: diminui a letra para caber, em vez de "..."
        c.addView(v);
        c.addView(text(label, 11, Tema.GOLD_LIGHT, false));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.setMargins(dp(3), 0, dp(3), 0);
        c.setLayoutParams(p);
        return c;
    }

    private void header(String title, String subtitle) {
        LinearLayout h = column();
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{HEAD, HEAD2});
        float r = dp(28); g.setCornerRadii(new float[]{0, 0, 0, 0, r, r, r, r});
        h.setBackground(g);
        h.setPadding(dp(22), dp(22), dp(22), dp(26));
        String sub = subtitle.isEmpty() ? "" : subtitle.substring(0, 1).toUpperCase(BR) + subtitle.substring(1);
        h.addView(text(sub, 13, Tema.GOLD_LIGHT, false));
        TextView tt = text(title, 28, INK, true); tt.setPadding(0, dp(2), 0, 0);
        h.addView(tt);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2); hp.setMargins(0, 0, 0, dp(6));
        content.addView(h, hp);
    }

    private void periodChips() {
        LinearLayout r = segRow();
        String[] modes = {"today", "week", "month"}, names = {"Hoje", "Semana", "Mês"};
        for (int i = 0; i < 4; i++) {
            final String m = i < 3 ? modes[i] : "custom";
            TextView t = chip(i < 3 ? names[i] : "Período", m.equals(mode), i < 3 ? () -> { mode = m; selectedDay = ""; render(); } : this::pickRange);
            t.setTextSize(13);
            r.addView(t);
        }
        content.addView(r);
        String[] w = window();
        TextView range = text((w[0].equals(w[1]) ? shortDay(w[0]) : shortDay(w[0]) + " a " + shortDay(w[1])) + ("custom".equals(mode) ? "  •  toque em Período para trocar as datas" : ""), 13, MUTED, false);
        range.setPadding(dp(20), dp(2), dp(20), dp(2));
        content.addView(range);
    }

    // ---------- Metas (5.147) ----------
    /** 5.147 (Eric, 08/12 19:13: "meta por semana; se preocupa com a semana, faz a tua meta aquela semana"): números da meta da semana. */
    private Semana.R weekGoal(JSONObject week) {
        CarPlan plan = CarPlan.load(this);
        long goal = Semana.goalWeekCents(plan != null && plan.goalCents > 0 ? plan.goalCents : 400000);
        int dow = Semana.dowMon(java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_WEEK));
        return Semana.of(goal, week.optLong("balance_cents"), Semana.workDaysLeft(dow, plan != null ? plan.workMask : 0x7f));
    }
    /** Barra de progresso dourada. */
    private View progress(double pct) {
        LinearLayout bar = row(); bar.setBackground(round(SOFT, 6)); bar.setClipToOutline(true);
        View fill = new View(this); fill.setBackground(round(ACCENT, 6));
        bar.addView(fill, new LinearLayout.LayoutParams(0, -1, (float) Math.max(0.001, pct)));
        bar.addView(new View(this), new LinearLayout.LayoutParams(0, -1, (float) Math.max(0.001, 1 - pct)));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(10)); p.setMargins(0, dp(12), 0, dp(10)); bar.setLayoutParams(p);
        return bar;
    }
    /** 5.267: a meta de faturamento de hoje, refeita com o que faltou ou sobrou nos dias anteriores. */
    private MetaDia.R metaDia() throws Exception {
        android.content.SharedPreferences p = Store.prefs(this); MetaDia.migra(p); String hoje = today(); String[] w = MetaDia.periodo(MetaDia.ini(p), MetaDia.fim(p), hoje);
        java.util.Map<String, Long> g = new java.util.LinkedHashMap<>(); JSONArray rows = summary(w[0], hoje).optJSONArray("rows");
        if (rows != null) for (int k = 0; k < rows.length(); k++) { JSONObject x = rows.optJSONObject(k); if (x != null && x.optString("label").length() == 10) g.put(x.optString("label"), x.optLong("income_cents")); }
        return MetaDia.conta(MetaDia.base(p), MetaDia.ini(p), MetaDia.fim(p), hoje, g);
    }
    private LinearLayout metaDiaCard(boolean completo) throws Exception {
        MetaDia.R r = metaDia(); LinearLayout c = card(); LinearLayout top = row();
        top.addView(text("Meta de hoje", 14, MUTED, true), new LinearLayout.LayoutParams(0, -2, 1)); top.addView(text(money(r.hoje) + " de " + money(r.alvo), 14, INK, true)); c.addView(top);
        c.addView(progress(r.alvo <= 0 ? 1 : Math.min(1, r.hoje / (double) r.alvo)));
        c.addView(text(r.batida ? "Meta de hoje batida ✓" + (r.hoje > r.alvo ? " " + money(r.hoje - r.alvo) + " a mais" : "") : "Faltam " + money(r.faltaHoje) + " hoje", 18, r.batida ? GOOD : Tema.GOLD_LIGHT, true));
        if (r.amanha >= 0) c.addView(text(r.periodo ? "Período garantido ✓" : "Se parar agora, amanhã fica " + money(r.amanha), 13, MUTED, false));
        if (completo) { c.addView(text("De " + shortDay(r.ini) + " a " + shortDay(r.fim) + ": " + money(r.feito) + " de " + money(r.total) + " (" + money(r.base) + " por dia). O que falta ou sobra em um dia é dividido sozinho nos outros.", 13, MUTED, false));
            android.content.SharedPreferences p = Store.prefs(this); c.addView(stepper("Meta por dia (faturar)", true, money(r.base), "meta_dia_on", MetaDia.PREF_DIA, MetaDia.DIA, 500, 10000, 100000, false));
            c.addView(action("Até o dia " + shortDay(r.fim), "Toque para mudar a data final", () -> { final java.util.Calendar k = java.util.Calendar.getInstance(); k.setTimeInMillis(dayStart(r.fim));
                new android.app.DatePickerDialog(this, (v, y, m, dd) -> { String f = String.format(Locale.ROOT, "%04d-%02d-%02d", y, m + 1, dd); if (f.compareTo(today()) >= 0) { p.edit().putString(MetaDia.PREF_FIM, f).putString(MetaDia.PREF_INI, r.ini).apply(); render(); } }, k.get(java.util.Calendar.YEAR), k.get(java.util.Calendar.MONTH), k.get(java.util.Calendar.DAY_OF_MONTH)).show(); })); }
        return c;
    }
    /** Cartão curto no Início (toque abre a aba Metas). */
    private void homeGoalStrip() { try { LinearLayout c = metaDiaCard(false); c.setOnClickListener(v -> { tab = 1; render(); }); content.addView(c); } catch (Throwable ignored) { } }
    private void metas() throws Exception {
        String[] w = EarningsSummary.window("week", today(), today());
        header("Metas", "semana de " + shortDay(w[0]) + " a " + shortDay(w[1]));
        content.addView(metaDiaCard(true)); // 5.267
        JSONObject week = summary(w[0], w[1]);
        Semana.R r = weekGoal(week);
        LinearLayout c = card();
        c.addView(text("Lucro da semana", 13, MUTED, true));
        LinearLayout big = row(); big.setGravity(Gravity.BOTTOM);
        big.addView(text(money(r.doneCents), 34, r.doneCents >= 0 ? ACCENT : BAD, true));
        TextView of = text("  de " + money(r.goalCents), 16, MUTED, true); of.setPadding(0, 0, 0, dp(5)); big.addView(of);
        c.addView(big);
        c.addView(progress(r.pct));
        c.addView(text(r.hit() ? "Meta da semana batida ✓ daqui pra frente é extra (" + money(r.doneCents - r.goalCents) + " a mais)"
                : "Faltam " + money(r.leftCents), 20, r.hit() ? GOOD : INK, true));
        if (!r.hit()) c.addView(text(r.daysLeft > 0 ? r.daysLeft + (r.daysLeft == 1 ? " dia" : " dias") + " de trabalho até domingo: " + money(r.perDayCents) + " de lucro por dia" : "Hoje é o último dia da semana", 14, Tema.GOLD_LIGHT, false));
        if (week.optInt("missing_km") > 0) { TextView wk = text("Falta o km de " + week.optInt("missing_km") + " dia(s): sem ele o lucro fica incompleto. Toque para informar ›", 13, WARN, false); wk.setPadding(0, dp(8), 0, 0); wk.setOnClickListener(v -> odometer()); c.addView(wk); }
        content.addView(c);

        String day = today(); JSONObject s0 = summary(day, day); long todayProfit = s0.optLong("balance_cents");
        LinearLayout d = card(); LinearLayout m = row();
        m.addView(metric("faturado hoje", money(s0.optLong("income_cents")), INK));
        m.addView(metric("lucro hoje", s0.optInt("missing_km") > 0 ? "—" : money(todayProfit), todayProfit >= 0 ? GOOD : BAD));
        d.addView(m); content.addView(d);

        String old = mode; mode = "week";
        try { dayChart(week); } finally { mode = old; }
        LinearLayout e = card();
        e.addView(action("Editar meta e custos", "Meta da semana, dias de trabalho, carro e energia", () -> startActivity(new Intent(this, CarroMeta.class))));
        content.addView(e);
    }

    // ---------- Início ----------
    // ---------- 5.170: jornada ----------
    private TextView jornadaTimer; private final android.os.Handler tick = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable tickRun = new Runnable() { public void run() { TextView t = jornadaTimer; if (t == null || !t.isAttachedToWindow()) return; t.setText(Jornada.hms(Jornada.elapsed(Painel.this, System.currentTimeMillis()))); TextView sp = jornadaSplit; if (sp != null) sp.setText(Jornada.split(Painel.this, System.currentTimeMillis())); tick.postDelayed(this, 1000); } }; private TextView jornadaSplit; // 5.218
    private TextView bigButton(String label, int bg, int fg, Runnable run) {
        TextView b = text(label, 15, fg, true); b.setGravity(Gravity.CENTER); b.setBackground(round(bg, 16)); b.setPadding(dp(8), dp(12), dp(8), dp(12));
        b.setOnClickListener(v -> { try { run.run(); } catch (Throwable t) { fail(t); } render(); }); return b;
    }
    private void jornadaCard() {
        LinearLayout c = card(); int st = Jornada.state(this);
        LinearLayout top = row();
        LinearLayout left = column(); left.addView(text("Jornada", 13, MUTED, true));
        jornadaTimer = text(Jornada.hms(Jornada.elapsed(this, System.currentTimeMillis())), 34, st == Jornada.ANDAMENTO ? ACCENT : INK, true); left.addView(jornadaTimer);
        jornadaSplit = text(Jornada.split(this, System.currentTimeMillis()), 13, MUTED, true); left.addView(jornadaSplit); // 5.218: em corrida x esperando
        top.addView(left, new LinearLayout.LayoutParams(0, -2, 1));
        TextView badge = text(Jornada.label(this), 13, st == Jornada.ANDAMENTO ? ON : INK, true); badge.setBackground(round(st == Jornada.ANDAMENTO ? GOOD : st == Jornada.PAUSADA ? WARN : SOFT, 12)); badge.setPadding(dp(10), dp(4), dp(10), dp(4));
        top.addView(badge); c.addView(top);
        { // 5.196: botão do corte de internet (VPN)
            LinearLayout vb = row(); vb.setPadding(dp(12), dp(10), dp(12), dp(10)); vb.setBackground(round(SOFT, 14));
            LinearLayout vt = column(); vt.addView(text("Cortar internet dos outros apps em corrida (VPN)", 14, INK, true));
            vt.addView(text(Bloqueio.enabled(this) ? "Ligado: em corrida, os outros apps ficam sem internet" + (Chegando.ligado(this) ? " e voltam faltando 1 km para o destino." : " até a corrida acabar.") : "Desligado: os outros apps continuam tocando em corrida. O app não aceita duas corridas juntas.", 12, MUTED, false));
            vb.addView(vt, new LinearLayout.LayoutParams(0, -2, 1));
            Switch vsw = new Switch(this); vsw.setChecked(Bloqueio.enabled(this)); vsw.setOnCheckedChangeListener((v, x) -> { Bloqueio.setEnabled(this, x); render(); }); vb.addView(vsw);
            LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(-1, -2); vlp.setMargins(0, dp(12), 0, 0); c.addView(vb, vlp);
            if (Bloqueio.enabled(this)) { final boolean um = Chegando.ligado(this); c.addView(action("Soltar os outros apps faltando 1 km: " + (um ? "ligado" : "desligado"), um ? "Pega a próxima antes de largar o passageiro (busca de até 2 km). Toque para soltar só no fim." : "Toque para soltar faltando 1 km.", () -> { Store.prefs(this).edit().putBoolean(Chegando.PREF_ON, !um).apply(); render(); })); } // 5.270
        }
        { // 5.200: régua única
            Negocia99.load(this); // 5.236: o que mudou nos botões vale na hora
            LinearLayout rb = row(); rb.setPadding(dp(12), dp(10), dp(12), dp(10)); rb.setBackground(round(SOFT, 14));
            LinearLayout rt = column(); rt.addView(text("Régua por km rodado", 14, INK, true));
            rt.addView(text(Negocia99.reguaEnabled(this) ? "Ligada: abaixo do valor, a 99 negocia até a régua ou recusa; o Rota negocia o que paga R$1,50/km+. Conta busca + viagem. O aviso do Uber se ajusta em Corridão no Uber. Filtro só de mercado e de parada." : "Desligada: valem as regras antigas (pico, fora do pico, encaixe, tempo).", 12, MUTED, false));
            if (Negocia99.reguaEnabled(this)) rt.addView(text(Negocia99.mediaInfo(), 12, INK, true)); // 5.202
            if (Negocia99.reguaEnabled(this)) rt.addView(action("Km de viagem hoje (fora da média)", Math.round(Negocia99.foraKmHoje) + " km • a energia continua no gasto do dia", this::foraKmDialog)); // 5.203
            rb.addView(rt, new LinearLayout.LayoutParams(0, -2, 1));
            if (!Negocia99.reguaEnabled(this)) { Switch rsw = new Switch(this); rsw.setChecked(false); rsw.setOnCheckedChangeListener((v, x) -> { Negocia99.setRegua(this, x); render(); }); rb.addView(rsw); } // 5.277: desligar aqui fazia as fases pararem de valer
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2); rlp.setMargins(0, dp(12), 0, 0); c.addView(rb, rlp);
            if (Negocia99.reguaEnabled(this)) { // 5.236: ajustáveis sem atualização
                c.addView(fasesRow()); // 5.272
                c.addView(action("Mudar os valores das fases", "Rota, 99, corrida pequena e aviso do Uber ficam num lugar só: Ajustes → Fases", () -> { tab = 4; faseEdita = Fases.atual(this); rascunho = Fases.valores(this, faseEdita); render(); })); // 5.277: os mesmos quatro botões estavam aqui e lá
                { final boolean t3 = Store.prefs(this).getBoolean(Negocia99.PREF_TERCEIRA, true); int[] tc = Negocia99.terceiraConta(Receipt99.negs(getFilesDir()), System.currentTimeMillis()); // 5.263
                    c.addView(action("99: 3ª oferta com passageiro abaixo de 1 km: " + (t3 ? "ligado" : "desligado"), (tc[1] == 0 ? "Ainda sem resultado." : "Deu certo " + tc[0] + " de " + tc[1] + ".") + " Toque para " + (t3 ? "desligar e aceitar direto." : "ligar."), () -> { Store.prefs(this).edit().putBoolean(Negocia99.PREF_TERCEIRA, !t3).apply(); Negocia99.load(this); render(); }));
                    if (t3) c.addView(stepper("3ª oferta só abaixo de (daí pra cima aceita direto)", true, money(Negocia99.terceiraAte) + "/km", Negocia99.PREF_REGUA, Negocia99.PREF_TERCEIRA_ATE, Negocia99.TERCEIRA_ATE_DEFAULT, 10, 150, 400, false)); }
                c.addView(stepper("Abaixo de R$10: pagar por minuto", true, money(Curta.minCents) + "/min", Negocia99.PREF_REGUA, Curta.PREF_MIN, Curta.MIN_PADRAO, 5, 50, 200, false)); // 5.291: junto com o R$/km da fase, tem que passar nos dois
                if (!Curta.on || Negocia99.min99 > 1000) c.addView(stepper("99: corrida mínima", true, money(Negocia99.min99), Negocia99.PREF_REGUA, Negocia99.PREF_MIN99, Negocia99.MIN99_DEFAULT, 50, 600, 2000, false)); // 5.243
                c.addView(stepper("Corrida grande (não aceita sozinho) a partir de", Grande.on, money(Grande.valor), Grande.PREF_ON, Grande.PREF_VALOR, Grande.VALOR, 100, 1500, 10000)); // 5.269
                if (Grande.on) c.addView(stepper("…ou com viagem de mais de", true, Filtros.km(Grande.km) + " km", Grande.PREF_ON, Grande.PREF_KM, Grande.KM10, 5, 50, 500, false));
                final int fa = Fases.atual(this); final java.util.Map<String, Integer> fp = Fases.padrao(fa);
                c.addView(action("↺ Restaurar a fase " + fa, "Rota e 99 a partir de " + money(fp.get(Negocia99.PREF_ROTA)) + "/km • 99 negocia a partir de " + money(fp.get(Negocia99.PREF_DE99)) + "/km • abaixo de R$10, " + money(fp.get(Negocia99.PREF_CURTA)) + "/km e pagar o minuto • 3ª oferta só abaixo de R$2,00/km • corrida grande a partir de R$25 ou 12 km", () -> { Negocia99.restaura(this); android.widget.Toast.makeText(this, "Configuração restaurada", android.widget.Toast.LENGTH_SHORT).show(); render(); })); // 5.266
                if (Negocia99.podeDesfazer(this)) c.addView(action("Desfazer", "Volta os valores que estavam antes de restaurar", () -> { Negocia99.desfaz(this); render(); }));
            }
        }
        // 5.213: sem a opção "Abrir e ligar os apps ao iniciar" (o app não liga os apps sozinho)
        LinearLayout b = row(); b.setPadding(0, dp(12), 0, 0);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, -2, 1); bp.setMargins(dp(3), 0, dp(3), 0);
        if (st != Jornada.ANDAMENTO) b.addView(bigButton(st == Jornada.PAUSADA ? "▶ Retomar" : "▶ Iniciar", ACCENT, ON, () -> Jornada.iniciar(this, "tela inicial")), bp);
        if (st == Jornada.ANDAMENTO) b.addView(bigButton("⏸ Pausar", SOFT, INK, () -> Jornada.pausar(this, "tela inicial")), bp);
        if (st != Jornada.PARADA) b.addView(bigButton("⏹ Finalizar", SOFT, BAD, () -> Jornada.finalizar(this, "tela inicial")), new LinearLayout.LayoutParams(bp));
        c.addView(b);
        c.addView(text(st == Jornada.ANDAMENTO ? "Iniciar ligou 99, Uber e Rota. Se um cair, o app reconecta (nunca em corrida)." : "Iniciar fica online na 99, no Uber e no Rota e liga o automático. Pausar e Finalizar desligam tudo.", 12, MUTED, false));
        // apps
        LinearLayout ap = row(); ap.setPadding(0, dp(10), 0, 0);
        for (String a : new String[]{Conecta.N99, Conecta.UBER, Conecta.ROTA}) { int on = Jornada.status(a);
            TextView t = text((on == Conecta.ON ? "● " : on == Conecta.OFF ? "○ " : "◌ ") + a + (on == Conecta.ON ? "\nonline" : on == Conecta.OFF ? "\noffline" : "\n—"), 13, on == Conecta.ON ? GOOD : on == Conecta.OFF ? BAD : MUTED, true);
            t.setGravity(Gravity.CENTER); ap.addView(t, new LinearLayout.LayoutParams(0, -2, 1)); } // 5.182: 3 colunas iguais, não corta com letra grande
        c.addView(ap);
        // auto aceita / auto rejeita
        LinearLayout tg = row(); tg.setPadding(0, dp(10), 0, 0);
        final boolean ac = Jornada.aceita(this), rj = Jornada.rejeita(this);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1); tp.setMargins(dp(3), 0, dp(3), 0);
        tg.addView(bigButton((ac ? "✓ " : "✕ ") + "Auto Aceita", ac ? GOOD : SOFT, ac ? ON : MUTED, () -> Jornada.setAceita(this, !ac)), tp);
        tg.addView(bigButton((rj ? "✓ " : "✕ ") + "Auto Rejeita", rj ? GOOD : SOFT, rj ? ON : MUTED, () -> Jornada.setRejeita(this, !rj)), new LinearLayout.LayoutParams(tp));
        c.addView(tg);
        if (!Conecta.last.isEmpty()) { TextView l = text(Conecta.last, 12, MUTED, false); l.setPadding(0, dp(8), 0, 0); c.addView(l); }
        content.addView(c);
        tick.removeCallbacks(tickRun); if (st == Jornada.ANDAMENTO) tick.postDelayed(tickRun, 1000);
    }
    // ---------- 5.170: Só perto ----------
    private void pertoCard() {
        LinearLayout c = card(); final Filtros.Cfg f = Filtros.cfg(this);
        LinearLayout hd = row(); TextView tt = text("Só perto", 17, INK, true); hd.addView(tt, new LinearLayout.LayoutParams(0, -2, 1));
        if (Filtros.anyOn(this)) { TextView on = text("ligado", 12, ON, true); on.setBackground(round(ACCENT, 10)); on.setPadding(dp(8), dp(2), dp(8), dp(2)); hd.addView(on); }
        c.addView(hd);
        c.addView(text("Pra quando estiver cansado ou perto de casa. Ligado, recusa o que passar do máximo (99, Uber e Rota).", 12, MUTED, false));
        c.addView(stepper("Busca máxima", f.buscaOn, Filtros.km(f.buscaKm) + " km", Filtros.BUSCA_ON, Filtros.BUSCA_KM, Filtros.BUSCA_DEFAULT, 5, 5, 150));
        c.addView(stepper("Corrida máxima (busca + viagem)", f.corridaOn, Filtros.km(f.corridaKm) + " km", Filtros.CORRIDA_ON, Filtros.CORRIDA_KM, Filtros.CORRIDA_DEFAULT, 10, 20, 600));
        c.addView(stepper("Valor máximo", f.valorOn, money(f.valorMax), Filtros.VALOR_ON, Filtros.VALOR_MAX, Filtros.VALOR_DEFAULT, 500, 1000, 20000));
        content.addView(c);
        carregadoresCard(); // 5.231
        poaCard(); // 5.223
        eventosCard(); // 5.227
        areasCard(); // 5.172
        corridaoCard(); // 5.172
    }
    // ---------- 5.172: corridão no Uber ----------
    /** 5.198 (Eric, 13/12 11:13): ganhos do BlaBlaCar, lançados à mão (subida e descida). Toque numa viagem para apagar. */
    private void blablaCard() {
        LinearLayout c = card(); String day = today();
        org.json.JSONArray trips = BlaBla.day(getFilesDir(), day); long tot = BlaBla.dayCents(getFilesDir(), day), cst = BlaBla.dayCostCents(getFilesDir(), day);
        String wk0 = Rota77Ledger.day(System.currentTimeMillis() - 6 * 86_400_000L);
        long wg = BlaBla.rangeCents(getFilesDir(), wk0, day), wc = BlaBla.rangeCostCents(getFilesDir(), wk0, day);
        c.addView(text("BlaBlaCar e viagem", 17, INK, true));
        c.addView(text("Hoje: ganhos " + money(tot) + " • custos " + money(cst) + " • sobra " + money(tot - cst), 14, INK, true)); // 5.199
        c.addView(text("7 dias: ganhos " + money(wg) + " (" + BlaBla.rangeTrips(getFilesDir(), wk0, day) + " viagens) • custos " + money(wc) + " • sobra " + money(wg - wc), 12, MUTED, false));
        for (int i = 0; i < trips.length(); i++) { final org.json.JSONObject t = trips.optJSONObject(i);
            String hm = new SimpleDateFormat("HH:mm", BR).format(new Date(t.optLong("at")));
            TextView v = text(BlaBla.isCost(t) ? hm + "  − " + t.optString("note", "Pedágio") + " • " + money(t.optLong("cents")) : hm + "  " + ("ida".equals(t.optString("dir")) ? "Subida" : "Descida") + " • " + t.optInt("pax") + (t.optInt("pax") == 1 ? " passageiro" : " passageiros") + " • " + money(t.optLong("cents")), 14, BlaBla.isCost(t) ? MUTED : INK, false);
            v.setPadding(0, dp(6), 0, dp(6));
            v.setOnClickListener(x -> new AlertDialog.Builder(this).setMessage("Apagar esta viagem do BlaBlaCar (" + money(t.optLong("cents")) + ")?").setPositiveButton("Apagar", (d, w) -> { try { BlaBla.remove(getFilesDir(), t.optString("id")); render(); } catch (Throwable e) { fail(e); } }).setNegativeButton("Voltar", null).show());
            c.addView(v); }
        LinearLayout b = row(); b.setPadding(0, dp(8), 0, 0);
        for (final boolean ida : new boolean[]{true, false}) {
            TextView bt = text(ida ? "+ Subida" : "+ Descida", 15, INK, true); bt.setGravity(android.view.Gravity.CENTER); bt.setPadding(dp(10), dp(12), dp(10), dp(12)); bt.setBackground(round(SOFT, 14));
            bt.setOnClickListener(x -> blablaAdd(ida)); LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1); if (!ida) lp.leftMargin = dp(8); b.addView(bt, lp); }
        c.addView(b);
        TextView pg = text("− Pedágio / gasto da viagem", 15, INK, true); pg.setGravity(android.view.Gravity.CENTER); pg.setPadding(dp(10), dp(12), dp(10), dp(12)); pg.setBackground(round(SOFT, 14)); // 5.199
        pg.setOnClickListener(x -> blablaCost()); LinearLayout.LayoutParams pl = new LinearLayout.LayoutParams(-1, -2); pl.topMargin = dp(8); c.addView(pg, pl);
        content.addView(c);
    }
    /** 5.216 (Eric, 17/12 06:08: "bota um inDrive pra mim também"): corridas do inDrive lançadas à mão. Toque numa corrida para apagar. */
    private void indriveCard() {
        try { InDrive.seed20261217(getFilesDir(), System.currentTimeMillis()); InDrive.seed20261217b(getFilesDir(), System.currentTimeMillis()); } catch (Throwable ignored) { }
        LinearLayout c = card(); String day = today();
        org.json.JSONArray rides = InDrive.day(getFilesDir(), day); long[] h = InDrive.range(getFilesDir(), day, day);
        String wk0 = Rota77Ledger.day(System.currentTimeMillis() - 6 * 86_400_000L); long[] w = InDrive.range(getFilesDir(), wk0, day);
        c.addView(text("inDrive", 17, INK, true));
        c.addView(text("Hoje: " + money(h[0]) + " em " + h[1] + (h[1] == 1 ? " corrida" : " corridas") + (h[2] > 0 ? " • " + money(Math.round(h[0] * 10.0 / h[2])) + "/km rodado" : ""), 14, INK, true));
        c.addView(text("7 dias: " + money(w[0]) + " em " + w[1] + (w[1] == 1 ? " corrida" : " corridas") + (w[2] > 0 ? " • " + money(Math.round(w[0] * 10.0 / w[2])) + "/km rodado" : ""), 12, MUTED, false));
        for (int i = 0; i < rides.length(); i++) { final org.json.JSONObject t = rides.optJSONObject(i);
            String hm = new SimpleDateFormat("HH:mm", BR).format(new Date(t.optLong("at"))); double k = t.optDouble("km", 0);
            TextView v = text(hm + "  " + money(t.optLong("cents")) + (k > 0 ? " • " + String.format(BR, "%.1f", k) + " km • " + money(Math.round(t.optLong("cents") / k)) + "/km" : ""), 14, INK, false);
            v.setPadding(0, dp(6), 0, dp(6));
            v.setOnClickListener(x -> new AlertDialog.Builder(this).setMessage("Apagar esta corrida do inDrive (" + money(t.optLong("cents")) + ")?").setPositiveButton("Apagar", (d, ww) -> { try { InDrive.remove(getFilesDir(), t.optString("id")); render(); } catch (Throwable e) { fail(e); } }).setNegativeButton("Voltar", null).show());
            c.addView(v); }
        TextView bt = text("+ Corrida do inDrive", 15, INK, true); bt.setGravity(android.view.Gravity.CENTER); bt.setPadding(dp(10), dp(12), dp(10), dp(12)); bt.setBackground(round(SOFT, 14));
        bt.setOnClickListener(x -> indriveAdd()); LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.topMargin = dp(8); c.addView(bt, lp);
        content.addView(c);
    }
    private void indriveAdd() {
        LinearLayout box = column(); box.setPadding(dp(22), dp(8), dp(22), 0);
        final EditText value = field(box, "Valor da corrida (R$)", "");
        final EditText kmf = field(box, "Km rodados (busca + viagem)", "");
        new AlertDialog.Builder(this).setTitle("inDrive").setView(box).setPositiveButton("Lançar", (d, w) -> {
            try { long cents = Math.round(km(value.getText().toString()) * 100); String ks = kmf.getText().toString().trim(); double k = ks.isEmpty() ? 0 : km(ks);
                InDrive.add(getFilesDir(), today(), cents, k, System.currentTimeMillis());
                Toast.makeText(this, "inDrive: " + money(cents) + " lançado", Toast.LENGTH_SHORT).show(); render(); } catch (Throwable t) { fail(t); }
        }).setNegativeButton("Cancelar", null).show();
    }
    /** 5.199: pedágio (R$6,30 por padrão, o de Bento) ou outro gasto da viagem; entra no custo do dia. */
    private void blablaCost() {
        LinearLayout box = column(); box.setPadding(dp(22), dp(8), dp(22), 0);
        final EditText value = field(box, "Valor (R$)", "6,30");
        final EditText note = new EditText(this); note.setHint("O que foi"); note.setText("Pedágio"); note.setSingleLine(true); box.addView(note);
        new AlertDialog.Builder(this).setTitle("Custo da viagem").setView(box).setPositiveButton("Lançar", (d, w) -> {
            try { long cents = Math.round(km(value.getText().toString()) * 100); BlaBla.addCost(getFilesDir(), today(), cents, note.getText().toString(), System.currentTimeMillis());
                Toast.makeText(this, note.getText().toString().trim() + ": " + money(cents) + " lançado", Toast.LENGTH_SHORT).show(); render(); } catch (Throwable t) { fail(t); }
        }).setNegativeButton("Cancelar", null).show();
    }
    private void blablaAdd(final boolean ida) {
        LinearLayout box = column(); box.setPadding(dp(22), dp(8), dp(22), 0);
        final EditText value = field(box, "Total recebido nessa viagem (R$)", "");
        final EditText pax = field(box, "Passageiros (1 a 4)", "2"); pax.setInputType(InputType.TYPE_CLASS_NUMBER);
        new AlertDialog.Builder(this).setTitle(ida ? "BlaBlaCar • subida" : "BlaBlaCar • descida").setView(box).setPositiveButton("Lançar", (d, w) -> {
            try { long cents = Math.round(km(value.getText().toString()) * 100); int n = Integer.parseInt(pax.getText().toString().trim());
                BlaBla.add(getFilesDir(), today(), cents, n, ida, System.currentTimeMillis());
                Toast.makeText(this, "BlaBlaCar: " + money(cents) + " lançado", Toast.LENGTH_SHORT).show(); render(); } catch (Throwable t) { fail(t); }
        }).setNegativeButton("Cancelar", null).show();
    }

    private void corridaoCard() {
        LinearLayout c = card(); android.content.SharedPreferences p = Store.prefs(this);
        boolean on = p.getBoolean(UberReader.PREF_VOZ, true);
        c.addView(text("Corridão no Uber", 17, INK, true));
        c.addView(text("Verde e voz \"Uber boa, aceita\": a partir do valor e do R$/km rodado de baixo, que acompanha a fase; abaixo de R$10, o R$/km da corrida pequena da fase. Amarelo: dá uma olhada. Vermelho: abaixo do amarelo. Só a verde fala; o resto fica em silêncio.", 12, MUTED, false));
        c.addView(stepper("Avisar a partir de", on, money(p.getInt(UberReader.PREF_ALERTA_MIN, UberReader.ALERTA_MIN_DEFAULT)), UberReader.PREF_VOZ, UberReader.PREF_ALERTA_MIN, UberReader.ALERTA_MIN_DEFAULT, 500, 1000, 10000));
        c.addView(stepper("Pagando pelo menos (por km rodado)", on, money(p.getInt(UberReader.PREF_ALERTA_RATE, UberReader.ALERTA_RATE_DEFAULT)) + "/km", UberReader.PREF_VOZ, UberReader.PREF_ALERTA_RATE, UberReader.ALERTA_RATE_DEFAULT, 10, 120, 400, false));
        c.addView(stepper("Amarelo (dar uma olhada) a partir de", on, money(p.getInt(UberReader.PREF_AMARELO, UberReader.AMARELO_DEFAULT)) + "/km", UberReader.PREF_VOZ, UberReader.PREF_AMARELO, UberReader.AMARELO_DEFAULT, 10, 120, 400, false)); // 5.224
        final boolean bon = Uber.bonusLigado(p); // 5.273
        c.addView(stepper("Bônus do Uber por viagem (soma na conta)", bon, money(p.getInt(Uber.BONUS, 500)), Uber.BONUS_ON, Uber.BONUS, 500, 50, 100, 3000));
        if (bon) c.addView(stepper("Com o bônus, vale a partir de", true, money(p.getInt(Uber.BONUS_ALVO, 200)) + "/km", Uber.BONUS_ON, Uber.BONUS_ALVO, 200, 10, 100, 400, false));
        content.addView(c);
    }
    // ---------- 5.227: eventos em Porto Alegre ----------
    private void eventosCard() {
        final android.content.SharedPreferences p = Store.prefs(this); boolean on = p.getBoolean(EventosPoa.PREF_ON, true);
        java.util.List<EventosPoa.Ev> l = EventosPoa.proximos(System.currentTimeMillis()); if (l.isEmpty()) return;
        LinearLayout c = card(); LinearLayout hd = row(); hd.addView(text("Eventos em Porto Alegre", 17, INK, true), new LinearLayout.LayoutParams(0, -2, 1));
        Switch sw = new Switch(this); sw.setChecked(on); sw.setOnCheckedChangeListener((v, x) -> { p.edit().putBoolean(EventosPoa.PREF_ON, x).apply(); render(); }); hd.addView(sw); c.addView(hd);
        c.addView(text("Uns 35 min antes da saída (hora estimada), com a jornada rodando, a voz avisa e a notificação abre o mapa. Chega antes e fica umas quadras longe da saída.", 12, MUTED, false));
        for (final EventosPoa.Ev e : l) { TextView t = text(EventosPoa.quando(e) + " • " + e.nome + "\n" + e.local + " • " + e.dica + "  ›", 14, INK, false); t.setPadding(0, dp(8), 0, dp(4));
            t.setOnClickListener(v -> { try { startActivity(PoaGuia.navIntent(EventosPoa.hub(e))); } catch (Throwable ignored) { } }); c.addView(t); }
        content.addView(c);
    }
    // ---------- 5.231: lugares de carga ----------
    private void carregadoresCard() {
        LinearLayout c = card(); c.addView(text("Carregadores", 17, INK, true));
        c.addView(text("Toque num lugar para abrir no mapa.", 12, MUTED, false));
        for (final Carregadores.Lugar l : Carregadores.lista(this)) { TextView t = text(l.nome + "  ›" + (l.info.isEmpty() ? "" : "\n" + l.info), 14, INK, false); t.setPadding(0, dp(10), 0, dp(6));
            t.setOnClickListener(v -> { try { startActivity(Carregadores.mapa(l)); } catch (Throwable e) { fail(e); } }); c.addView(t); }
        c.addView(action("Editar a lista", "Um por linha: Nome | endereço | preço e potência", () -> { android.content.SharedPreferences p = Store.prefs(this); if (!p.contains(Carregadores.PREF)) p.edit().putString(Carregadores.PREF, Carregadores.DEFAULT).apply();
            names(Carregadores.PREF, "Carregadores", "Um por linha: Nome | endereço | preço e potência"); }));
        content.addView(c);
    }
    // ---------- 5.223: Porto Alegre, direção boa ----------
    private void poaCard() {
        final android.content.SharedPreferences p = Store.prefs(this); boolean on = p.getBoolean(PoaGuia.PREF_ON, true);
        LinearLayout c = card(); LinearLayout hd = row(); hd.addView(text("Porto Alegre: direção boa", 17, INK, true), new LinearLayout.LayoutParams(0, -2, 1));
        Switch sw = new Switch(this); sw.setChecked(on); sw.setOnCheckedChangeListener((v, x) -> { p.edit().putBoolean(PoaGuia.PREF_ON, x).apply(); render(); }); hd.addView(sw); c.addView(hd);
        c.addView(text("Só em Porto Alegre, com a jornada rodando. Fora de corrida, a voz diz pra onde ir e a notificação abre o mapa. Oferta do Uber que passa por bairro do mapa de risco (ou passageiro suspeito) mostra o cartão roxo \"⚠ PERIGO\" e a voz fala \"Alerta\" dizendo se é a busca ou o destino. Vale também nas ofertas da 99 e do inDrive (no inDrive toda oferta aberta tem cartão: roxo = perigo, verde = destino bom, amarelo = atenção, cinza = fora do mapa, confira). Desde a 5.252 o mapa tem os 94 bairros e todas as ruas de Porto Alegre; cidade vizinha sempre alerta, e endereço que o app não reconhece também. É ajuda, não garantia: leia o endereço. Nunca toca no Uber.", 12, MUTED, false));
        if (on) { final PoaGuia.Hub h = PoaGuia.agora(System.currentTimeMillis());
            c.addView(text("Agora: " + h.name + " • " + h.why, 15, ACCENT, true));
            TextView b = text("🧭 Ir pra lá (abre o mapa)", 15, ON, true); b.setGravity(Gravity.CENTER); b.setBackground(round(ACCENT, 16)); b.setPadding(dp(14), dp(11), dp(14), dp(11));
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2); bp.setMargins(0, dp(10), 0, 0); c.addView(b, bp);
            b.setOnClickListener(v -> { try { startActivity(PoaGuia.navIntent(h)); } catch (Throwable ignored) { } });
            c.addView(action("Mapa de risco (Grande POA)", RiscoMetro.parse(RiscoMetro.lista(this)).size() + " bairros/cidades", () -> { if (!p.contains(RiscoMetro.PREF)) p.edit().putString(RiscoMetro.PREF, RiscoMetro.DEFAULT).apply();
                names(RiscoMetro.PREF, "Mapa de risco", "\"# SEMPRE\": alerta a qualquer hora. \"# NOITE\": alerta das 20h às 6h. \"Bairro @ Cidade\" só vale naquela cidade. Um por linha."); }));
            c.addView(action("Bairros bons", RiscoMetro.parse(BairroBom.lista(this)).size() + " bairros: o cartão mostra ★ e a voz avisa quando a corrida termina num deles", () -> { if (!p.contains(BairroBom.PREF)) p.edit().putString(BairroBom.PREF, BairroBom.DEFAULT).apply(); // 5.233
                names(BairroBom.PREF, "Bairros bons", "Onde vale a pena a corrida terminar. \"Bairro @ Cidade\" só vale naquela cidade. Um por linha."); })); }
        final boolean pul = p.getBoolean(AlertaApps.PREF_PULAR, true); // 5.251
        c.addView(action(pul ? "inDrive: pula sozinho os perigosos (ligado)" : "inDrive: pula sozinho os perigosos (desligado)", "Aperta só o botão Pular quando a busca ou o destino está no mapa de risco. Nunca aceita.", () -> { p.edit().putBoolean(AlertaApps.PREF_PULAR, !pul).apply(); render(); }));
        final int pm = p.getInt(AlertaApps.PREF_PULAR_MIN, AlertaApps.PULAR_MIN);
        c.addView(action(pm > 0 ? "inDrive: pula sozinho abaixo de " + money(pm) + "/km" : "inDrive: não pula por preço", "Pelo R$/km que o inDrive mostra. Toque para trocar: 1,90 • 2,00 • 2,20 • desligado • 1,50 • 1,70 • 1,80.", () -> { int k = 0; for (int i = 0; i < AlertaApps.OPCOES.length; i++) if (AlertaApps.OPCOES[i] == pm) k = i; p.edit().putInt(AlertaApps.PREF_PULAR_MIN, AlertaApps.OPCOES[(k + 1) % AlertaApps.OPCOES.length]).apply(); render(); }));
        c.addView(action("🔔 Testar os alertas agora", "Toque e escute: perigo (destino Restinga), bairro bom (Bela Vista), passageiro novo e perigo no 99. Se não falar os quatro, não rode confiando no alerta.", () -> { String e = UberReader.testar(); Toast.makeText(this, e == null ? "Testando: 4 avisos em 30 segundos" : e, Toast.LENGTH_LONG).show(); })); // 5.245
        final boolean pas = p.getBoolean(RiscoMetro.PREF_PASSAGEIRO, true); // 5.229
        c.addView(action(pas ? "Alerta de passageiro: ligado" : "Alerta de passageiro: desligado", "Só avisa, não recusa: passageiro com menos de 30 viagens (o número entre parênteses depois da nota), ou nota abaixo de 4,80.", () -> { p.edit().putBoolean(RiscoMetro.PREF_PASSAGEIRO, !pas).apply(); render(); }));
        content.addView(c);
    }
    // ---------- 5.172: áreas no mapa ----------
    private void areasCard() {
        LinearLayout c = card(); List<Areas.Area> as = Areas.parse(Store.prefs(this).getString(Areas.PREF, "[]"));
        c.addView(text("Áreas no mapa", 17, INK, true));
        c.addView(text(as.isEmpty() ? "Desenhe com o dedo onde a corrida termina. Verde: aceita a partir de R$1,60/km (no pico também). Rosa: só com R$2,80/km e R$10." : Areas.summary(as) + " • verde aceita a partir de R$1,60/km, rosa só com R$2,80/km e R$10 (vale o destino)", 12, MUTED, false));
        if (Destino.on(this)) c.addView(text("📍 Destino definido LIGADO: na 99 e no Rota, corrida que não leva pro ponto marcado só com R$2,80/km. Desliga ao chegar ou ao finalizar a jornada.", 13, ACCENT, true));
        c.addView(text("Zonas que o app aprende sozinho (ofertas por hora onde você espera): " + Zonas.summary(this) + ". Aparecem no mapa depois de 30 min parado num lugar.", 12, MUTED, false));
        TextView b = text("🗺 Abrir o mapa e desenhar", 15, ON, true); b.setGravity(Gravity.CENTER); b.setBackground(round(ACCENT, 16)); b.setPadding(dp(14), dp(11), dp(14), dp(11));
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2); bp.setMargins(0, dp(10), 0, 0); c.addView(b, bp);
        b.setOnClickListener(v -> Areas.open(this, this::render));
        content.addView(c);
    }
    /** Pura: o próximo valor, dentro do mínimo e do máximo. */
    public static int passo(int atual, int soma, int min, int max) { return Math.max(min, Math.min(max, atual + soma)); }
    /** Pura: o texto do valor no mesmo formato do anterior ("R$ 1,50/km", "3,0 km", "R$ 9,00"). */
    public static String valorTxt(String modelo, int v) { return modelo.endsWith("/km") ? money(v) + "/km" : modelo.endsWith(" km") ? Filtros.km(v / 10.0) + " km" : money(v); }
    private long mexeuEm; private final Runnable aplica = () -> { final android.content.Context c = getApplicationContext(); Olhos.linha("contas").post(() -> { try { Negocia99.load(c); } catch (Throwable ignored) { } }); if (tab == 1 && !isFinishing()) render(); /* 5.267: a meta mudou */ };
    /** Meio segundo depois do último clique a regra nova já vale. */
    private void mexeu() { mexeuEm = System.currentTimeMillis(); tick.removeCallbacks(aplica); tick.postDelayed(aplica, 500); }
    // ---------- 5.277: socorro ----------
    private static final int REQ_SOS = 7710, REQ_SMS = 7715, REQ_MIC = 7716, REQ_CAM = 7717, REQ_APELIDO = 7718; private String apelidoNovo = "";
    private void socorroCard() {
        section("Socorro silencioso"); LinearLayout c = card(); final android.content.SharedPreferences p = Store.prefs(this); final List<String[]> l = Socorro.contatos(this); final boolean sms = Socorro.permitido(this), on = p.getBoolean(Socorro.PREF_ON, false);
        c.addView(text("Segure o botão vermelho 3 segundos (ou fale \"comando socorro\"): cada contato recebe por SMS \"Estou em perigo, preciso de ajuda. Ligue para o 190\" e o mapa de onde você está. Sem som e sem abrir nada. O mapa novo vai de novo várias vezes por 1 hora. Segurar de novo para.", 13, MUTED, false));
        for (int i = 0; i < Socorro.MAX; i++) { final int k = i; final boolean tem = i < l.size(); c.addView(action(tem ? (i + 1) + ". " + l.get(i)[0] : (i + 1) + ". Escolher contato", tem ? l.get(i)[1] + " • toque para tirar" : "Da agenda do celular", () -> { if (tem) { l.remove(k); p.edit().putString(Socorro.PREF_QUEM, Socorro.guarda(l)).apply(); render(); } else try { startActivityForResult(new Intent(Intent.ACTION_PICK, android.provider.ContactsContract.CommonDataKinds.Phone.CONTENT_URI), REQ_SOS); } catch (Throwable t) { fail(t); } })); if (!tem) break; }
        c.addView(action("Seu nome na mensagem: " + (p.getString(Socorro.PREF_NOME, "").isEmpty() ? "falta pôr" : p.getString(Socorro.PREF_NOME, "")), "Para a pessoa saber quem está pedindo", () -> { LinearLayout b = column(); b.setPadding(dp(22), dp(8), dp(22), 0); final EditText e = field(b, "Nome", p.getString(Socorro.PREF_NOME, "")); e.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS); new AlertDialog.Builder(this).setTitle("Seu nome").setView(b).setPositiveButton("Salvar", (d, w) -> { p.edit().putString(Socorro.PREF_NOME, e.getText().toString().trim()).apply(); render(); }).setNegativeButton("Cancelar", null).show(); }));
        if (!sms) c.addView(action("Permitir o envio de SMS", "Sem isso o socorro não funciona. O app só manda SMS no socorro e no teste.", () -> requestPermissions(new String[]{"android.permission.SEND_SMS"}, REQ_SMS)));
        c.addView(divider()); c.addView(action("Botão vermelho na tela: " + (on ? "ligado" : "desligado"), !sms || l.isEmpty() ? "Primeiro escolha um contato e permita o SMS." : on ? "Arraste para onde quiser. Toque aqui para desligar." : "Toque para ligar.", () -> { if (!Socorro.pronto(this)) return; p.edit().putBoolean(Socorro.PREF_ON, !on).apply(); if (CopilotService.instance != null) Socorro.confere(CopilotService.instance); render(); }));
        if (Socorro.ativo()) c.addView(action("PARAR o socorro", "Para de mandar a localização", () -> { Socorro.para(this, "painel"); render(); }));
        if (Socorro.pronto(this)) c.addView(action("Mandar um teste agora", "Vai um SMS para cada contato dizendo que é teste", () -> new AlertDialog.Builder(this).setTitle("Mandar o teste?").setMessage("Vai um SMS para " + l.size() + (l.size() == 1 ? " contato" : " contatos") + ", dizendo que não é emergência. Usa o seu plano de SMS.").setPositiveButton("Mandar", (d, w) -> Socorro.teste(this, () -> { try { Toast.makeText(this, String.valueOf(Socorro.diag(this).optString("ultimo")), Toast.LENGTH_LONG).show(); } catch (Throwable ignored) { } })).setNegativeButton("Cancelar", null).show()));
        c.addView(text("Precisa de sinal da operadora e SMS no plano. Não substitui o 190.", 12, WARN, false)); content.addView(c);
    }
    // ---------- 5.277: gravação ----------
    private void gravacaoCard() {
        section("Gravação da corrida"); LinearLayout c = card(); final boolean on = Gravador.ligado(this), mic = Comando.permitido(this); final List<java.io.File> l = Gravador.lista(this);
        c.addView(action("Gravar o áudio das corridas: " + (on ? "ligado" : "desligado"), on ? "Do aceite até o fim, sozinho. Fica só neste celular e some em 7 dias, menos o que você guardar. Toque para desligar." : "Toque para ligar.", () -> { if (on) { Store.prefs(this).edit().putBoolean(Gravador.PREF, false).apply(); render(); return; } if (!mic) { requestPermissions(new String[]{"android.permission.RECORD_AUDIO"}, REQ_MIC); return; }
            new AlertDialog.Builder(this).setTitle("Antes de ligar").setMessage("Avise o passageiro que o carro grava (um adesivo no vidro ou no banco resolve).\n\nUse só para se defender: polícia, plataforma ou justiça. Não poste nem mande em grupo.\n\nSe a gravação e a escuta do \"comando\" não puderem funcionar juntas no seu celular, o comando ganha e a gravação pode ficar com pedaços sem som. No socorro, a gravação ganha.").setPositiveButton("Ligar", (d, w) -> { Store.prefs(this).edit().putBoolean(Gravador.PREF, true).apply(); render(); }).setNegativeButton("Agora não", null).show(); }));
        Filme.migra(this); final boolean vid = Filme.ligado(this), cam = Filme.permitido(this); if (on || vid) c.addView(action("Filmar também com a câmera da frente: " + (vid ? "ligado" : "desligado"), vid ? "Vídeo pequeno, some em 3 dias. Para sozinho se o celular esquentar, travar ou ficar com pouca bateria; o áudio continua. Agora: " + Filme.estado() + ". Toque para desligar." : (cam ? "" : "Vai pedir a câmera: permita e já fica ligado. ") + "Gasta mais bateria e uns 250 MB por hora. De noite, dentro do carro escuro, aparece pouco. Toque para ligar.", () -> { if (!vid && !cam) { requestPermissions(new String[]{"android.permission.CAMERA"}, REQ_CAM); return; } Store.prefs(this).edit().putBoolean(Filme.PREF, !vid).apply(); render(); }));
        if (Gravador.gravando()) c.addView(action("● Gravando agora", "Toque para parar", () -> { Gravador.termina(this, "painel"); render(); }));
        c.addView(action("Gravações: " + l.size(), l.isEmpty() ? "Nenhuma ainda" : "Ouvir, guardar, mandar ou apagar", () -> { if (l.isEmpty()) return; String[] n = new String[l.size()]; for (int i = 0; i < n.length; i++) n[i] = Gravador.titulo(l.get(i).getName()) + " • " + Gravador.minutos(l.get(i).getName(), l.get(i).length()) + " min"; new AlertDialog.Builder(this).setTitle("Gravações").setItems(n, (d, i) -> gravacaoMenu(l.get(i))).setNegativeButton("Fechar", null).show(); }));
        content.addView(c);
    }
    private void gravacaoMenu(final java.io.File f) {
        final boolean g = f.getName().startsWith(Gravador.GUARDADA); new AlertDialog.Builder(this).setTitle(Gravador.titulo(f.getName())).setItems(new String[]{f.getName().endsWith(".mp4") ? "Ver" : "Ouvir", "Mandar", g ? "Não guardar mais (volta a sumir sozinha)" : "Guardar (não apaga sozinha)", "Apagar"}, (d, i) -> { try {
            if (i == 2) { java.io.File n = new java.io.File(f.getParentFile(), g ? f.getName().substring(Gravador.GUARDADA.length()) : Gravador.GUARDADA + f.getName()); if (f.renameTo(n)) n.setLastModified(g ? System.currentTimeMillis() : n.lastModified()); render(); return; }
            if (i == 3) { new AlertDialog.Builder(this).setTitle("Apagar esta gravação?").setMessage("Não dá para recuperar.").setPositiveButton("Apagar", (a, b) -> { f.delete(); render(); }).setNegativeButton("Cancelar", null).show(); return; }
            java.io.File k = new java.io.File(getCacheDir(), "audios"); k.mkdirs(); k = new java.io.File(k, "corrida_" + f.getName().replace(Gravador.GUARDADA, "")); java.nio.file.Files.copy(f.toPath(), k.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            android.net.Uri u = androidx.core.content.FileProvider.getUriForFile(this, "br.com.corridacerta.rota77.financefiles", k); Intent n = i == 0 ? new Intent(Intent.ACTION_VIEW).setDataAndType(u, f.getName().endsWith(".mp4") ? "video/mp4" : "audio/aac") : new Intent(Intent.ACTION_SEND).setType(f.getName().endsWith(".mp4") ? "video/mp4" : "audio/aac").putExtra(Intent.EXTRA_STREAM, u); startActivity(Intent.createChooser(n.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION), i == 0 ? "Ouvir" : "Mandar")); } catch (Throwable t) { fail(t); } }).show();
    }
    private int faseEdita; private java.util.Map<String, Integer> rascunho; // 5.273
    /** 5.273: um valor da fase que está sendo montada; só vale depois de Salvar. */
    private View faseCampo(String label, final String k, final int min) {
        LinearLayout r = row(); r.setPadding(0, dp(12), 0, 0); final TextView val = text(money(rascunho.get(k)) + "/km", 20, ACCENT, true); LinearLayout l = column(); l.addView(text(label, 14, INK, true)); l.addView(val); r.addView(l, new LinearLayout.LayoutParams(0, -2, 1));
        for (final int sign : new int[]{-1, 1}) { final TextView b = text(sign < 0 ? "−" : "+", 22, INK, true); b.setGravity(Gravity.CENTER); b.setBackground(round(SOFT, 14)); LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(dp(52), dp(52)); bp.setMargins(dp(4), 0, dp(4), 0); r.addView(b, bp); b.setOnClickListener(v -> { int nv = passo(rascunho.get(k), sign * 10, min, 800); rascunho.put(k, nv); val.setText(money(nv) + "/km"); }); }
        return r;
    }
    /** 5.272: três botões; o que ele mexer nos valores fica guardado na fase ligada. */
    private View fasesRow() {
        LinearLayout r = row(); r.setPadding(0, dp(12), 0, 0); final int at = Fases.atual(this);
        for (int f = 1; f <= 3; f++) { final int fase = f; LinearLayout b = column(); b.setGravity(Gravity.CENTER); b.setPadding(dp(6), dp(12), dp(6), dp(12)); b.setBackground(round(f == at ? ACCENT : SOFT, 16));
            TextView a = text("Fase " + f, 15, f == at ? ON : INK, true), v = text(Fases.resumo(this, f) + "/km", 13, f == at ? ON : MUTED, true); a.setGravity(Gravity.CENTER); v.setGravity(Gravity.CENTER); b.addView(a); b.addView(v);
            b.setOnClickListener(x -> { Fases.muda(this, fase, "tela"); android.widget.Toast.makeText(this, "Fase " + fase + " ligada", android.widget.Toast.LENGTH_SHORT).show(); render(); });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.setMargins(dp(3), 0, dp(3), 0); r.addView(b, p); }
        return r;
    }
    private View stepper(String label, final boolean on, String value, final String onKey, final String valKey, final int def, final int step, final int min, final int max) { return stepper(label, on, value, onKey, valKey, def, step, min, max, true); }
    private View stepper(String label, final boolean on, String value, final String onKey, final String valKey, final int def, final int step, final int min, final int max, boolean withSwitch) {
        LinearLayout r = row(); r.setPadding(0, dp(12), 0, 0);
        final TextView val = text(on ? value : "desligado", 20, on ? ACCENT : MUTED, true);
        LinearLayout l = column(); l.addView(text(label, 14, on ? INK : MUTED, true)); l.addView(val);
        r.addView(l, new LinearLayout.LayoutParams(0, -2, 1));
        final android.content.SharedPreferences p = Store.prefs(this); final int[] atual = {p.getInt(valKey, def)};
        // 5.266 (Eric, 29/12 20:23: "clico e parece que tem um delay gigantesco"): cada clique redesenhava a tela inteira. Agora o número muda na hora e, segurando, corre sozinho.
        if (on) for (final int sign : new int[]{-1, 1}) { final TextView b = text(sign < 0 ? "−" : "+", 22, INK, true); b.setGravity(Gravity.CENTER); b.setBackground(round(SOFT, 14));
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(dp(52), dp(52)); bp.setMargins(dp(4), 0, dp(4), 0); r.addView(b, bp);
            final Runnable muda = () -> { int nv = passo(atual[0], sign * step, min, max); if (nv == atual[0]) return; atual[0] = nv; val.setText(valorTxt(value, nv)); p.edit().putInt(valKey, nv).apply(); mexeu(); };
            final Runnable corre = new Runnable() { @Override public void run() { muda.run(); b.postDelayed(this, 110); } };
            b.setOnClickListener(v -> muda.run()); b.setOnLongClickListener(v -> { b.post(corre); return true; });
            b.setOnTouchListener((v, e) -> { int a = e.getActionMasked(); if (a == android.view.MotionEvent.ACTION_UP || a == android.view.MotionEvent.ACTION_CANCEL) b.removeCallbacks(corre); return false; }); }
        if (withSwitch) { Switch sw = new Switch(this); sw.setChecked(on); sw.setOnCheckedChangeListener((v, x) -> { p.edit().putBoolean(onKey, x).apply(); render(); }); r.addView(sw); }
        return r;
    }

    private void home() throws Exception {
        String day0 = today();
        JSONObject s0 = summary(day0, day0);
        homeHeader(s0, new WorkTime(getFilesDir()).range(s0, System.currentTimeMillis()));
        jornadaCard(); // 5.170: jornada (tempo, iniciar/pausar/finalizar, auto aceita/rejeita, apps online)
        batteryCard(); // 5.239
        homeGoalStrip(); // 5.147: meta da semana logo abaixo dos ganhos de hoje
        indriveCard(); // 5.216
        if (!Novo.sim) blablaCard(); // 5.198; 5.288: a linha Lajeado-Bento é do Eric
        if (Bloqueio.applied() > 0) { // 5.157: internet cortada agora: botão para religar
            LinearLayout bc = card(); bc.setBackground(round(ACCENT_SOFT, 22));
            bc.addView(text("Internet cortada: " + Bloqueio.names(Bloqueio.applied()), 16, INK, true));
            bc.addView(text("Volta sozinha quando a corrida termina. Se a corrida já acabou ou foi cancelada, religue aqui.", 13, MUTED, false));
            TextView rb = text("Religar internet dos apps", 15, ON, true); rb.setGravity(Gravity.CENTER); rb.setBackground(round(ACCENT, 16)); rb.setPadding(dp(14), dp(10), dp(14), dp(10));
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2); rp.setMargins(0, dp(12), 0, 0); bc.addView(rb, rp);
            rb.setOnClickListener(v -> { Bloqueio.releaseInternet(this); android.widget.Toast.makeText(this, "Internet de volta em todos os apps (a corrida continua: ofertas levam X)", android.widget.Toast.LENGTH_SHORT).show(); render(); });
            content.addView(bc);
        }
        if (Bloqueio.enabled(this) && !Bloqueio.permitted(this)) { // 5.150: falta a permissão de VPN para cortar a internet do outro app
            LinearLayout vc = card(); vc.setBackground(round(ACCENT_SOFT, 22));
            vc.addView(text("Desligar o outro app durante a corrida", 16, INK, true));
            vc.addView(text("Aceitou no Rota, a 99 e o Uber ficam sem internet (não tocam) até a corrida acabar; aceitou na 99, o mesmo com o Rota. O Android pede uma permissão de VPN uma vez: nada sai do celular.", 13, MUTED, false));
            TextView ok = text("Permitir", 15, ON, true); ok.setGravity(Gravity.CENTER); ok.setBackground(round(ACCENT, 16)); ok.setPadding(dp(14), dp(10), dp(14), dp(10));
            LinearLayout.LayoutParams op = new LinearLayout.LayoutParams(-1, -2); op.setMargins(0, dp(12), 0, 0); vc.addView(ok, op);
            ok.setOnClickListener(v -> askVpn());
            content.addView(vc);
        }
        updateCard();
        try { // 5.90: contador de compensação (corrida grande abaixo de R$2/km × corridinhas a R$2,50/km)
            Compensa.Result cr = Compensa.today(this); LinearLayout cc = card();
            cc.addView(text("Compensação do dia", 13, MUTED, true));
            cc.addView(text(cr.rides == 0 ? "Nenhuma corrida ainda" : cr.faltam > 0 ? cr.feitas() + " de " + cr.total + " corridinhas" : "Em dia ✓", 26, cr.faltam > 0 ? BAD : GOOD, true));
            cc.addView(text(cr.line(), 13, MUTED, false));
            cc.addView(text("Meta R$2,10 por km rodado no dia (o mesmo R$/km do topo). Quando a média cai abaixo disso, o app pede corridinhas a R$2,50/km+ (≈4 km, +R$1,60 cada) para compensar.", 12, MUTED, false));
            content.addView(cc);
        } catch (Throwable ignored) { }
        boolean reading = CopilotService.instance != null;
        LinearLayout status = card();
        LinearLayout sr = row();
        TextView dot = text("●", 14, reading ? GOOD : BAD, true); dot.setPadding(0, 0, dp(8), 0);
        sr.addView(dot);
        sr.addView(text(reading ? "Leitura de tela ligada" : Banco.ativo(this) ? "Modo banco: app desligado" : "Leitura de tela desligada", 16, INK, true), new LinearLayout.LayoutParams(0, -2, 1));
        if (!reading) { TextView on = text("Ativar", 14, ON, true); on.setBackground(round(ACCENT, 16)); on.setPadding(dp(14), dp(7), dp(14), dp(7)); on.setOnClickListener(v -> openAccessibility()); sr.addView(on); }
        status.addView(sr);
        if (!reading) status.addView(text(Banco.ativo(this) ? "Terminou no banco? Toque em Ativar e ligue o Corrida Certa. Enquanto isso nenhuma corrida é aceita." : "Sem isso o app não vê as corridas do Rota 77.", 13, MUTED, false));
        else { status.addView(divider()); status.addView(action("🏦 Modo banco", "Vai abrir o banco e ele bloqueia? Toque aqui antes: desliga a leitura de tela. Depois é só religar. Se ainda bloquear, desligue também as notificações do WhatsApp em Comando de voz.", () -> { Banco.liga(this, "painel"); Toast.makeText(this, "Pode abrir o banco agora", Toast.LENGTH_LONG).show(); content.postDelayed(this::render, 1500); })); } // 5.274
        content.addView(status);

        content.addView(autoCard());
        pauseCard();
        shiftCard();

        String day = today();
        JSONObject s = summary(day, day);
        JSONObject time = new WorkTime(getFilesDir()).range(s, System.currentTimeMillis());
        // 5.180 (Eric, 10/12 07:34): "Ganhos por plataforma" subiu para o topo (lado a lado, igual a Gentilly); aqui ficam os ajustes do dia
        if (s.optInt("missing_km") > 0) { LinearLayout wk = card(); TextView warn = text("Informe o km de hoje para ver lucro e R$/km. Toque aqui ›", 13, WARN, false); warn.setOnClickListener(v -> odometer(day)); wk.addView(warn); content.addView(wk); }
        pertoCard(); // 5.170: "Só perto" + áreas no mapa + corridão no Uber (5.180: desceram, o topo é para os números)
        dayTimelineCard(day);
        homeWeekCard();

        section("Lançar hoje");
        LinearLayout launch = card();
        launch.addView(action("Rota 77", "Conferir o total do dia com o app do Rota", () -> RotaTotal.edit(this)));
        launch.addView(divider());
        launch.addView(action("99", "Digitar o total que você fez hoje", () -> manual(true)));
        launch.addView(divider());
        launch.addView(action("Uber", "Digitar o total que você fez hoje", () -> manual(false)));
        launch.addView(divider());
        launch.addView(action("Km rodados", "Odômetro no início e no fim do dia", this::odometer));
        content.addView(launch);
    }

    private LinearLayout autoCard() {
        LinearLayout c = card();
        Switch s = new Switch(this);
        s.setText("Rota 77 automático");
        s.setTextSize(17); s.setTextColor(INK); s.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        s.setChecked(Rota77App.automatic(this));
        s.setOnCheckedChangeListener((v, on) -> { try { Rota77App.setAutomatic(this, on); } catch (Throwable t) { Store.prefs(this).edit().putBoolean("autoAcceptRota77", on).apply(); } });
        c.addView(s);
        c.addView(text("Aceita a partir de " + moneyOr(Rota77App.rateMinimum(this) / 100.0) + "/km, corrida mínima de " + money(Rota77App.minimum(this)) + ". De R$1,50/km até isso, propõe até +" + RotaNegociaPolicy.maxRaisePct + "% em cima da oferta (sem passar desse R$/km). Abaixo de R$1,50/km recusa." + (Negocia99.picoOn ? " No horário de pico vale o R$/km do pico." : ""), 13, MUTED, false));
        // 5.11: regras do Rota 77 aqui mesmo, e aviso quando ele está pausado por corrida da 99
        String why = !Rota77App.automatic(this) ? "Automático desligado: não aceita nem manda proposta" : Busy.status(this) != null && Busy.status(this).startsWith("Rota") ? "⏸ " + Busy.status(this) + " (toque em Liberar no cartão abaixo)" : null;
        if (why != null) { TextView w = text(why, 13, WARN, true); w.setPadding(0, dp(6), 0, 0); c.addView(w); }
        c.addView(divider());
        c.addView(action("Regras do Rota 77", Negocia99.carModeOn ? "Segue o modo pagar o carro: " + (Negocia99.carPaid ? "carro pago, a partir de R$" + cents(Negocia99.tardeRateCents) + "/km" : "a partir de R$" + cents(Negocia99.payRateCents) + "/km e R$" + cents(Negocia99.manhaMinCents)) + " • proposta pede no mínimo R$2,10/km" : "Valor mínimo, R$/km para aceitar e quanto a proposta pede", this::rulesRota));
        return c;
    }

    private void openAccessibility() { try { startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)); } catch (Exception e) { fail(e); } }

    private static String cents(long c) { return String.format(BR, "%.2f", c / 100.0); }
    /** 4.67: regras do aceite e da negociação na 99, ajustáveis pelo motorista (ex.: à noite só corrida que dá dinheiro). */
    // 4.99: as regras da 99 ficam separadas por assunto, cada uma com seu Salvar e seu Padrão.
    private interface Save { void run() throws Exception; }
    private LinearLayout ruleBox(String note) {
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(22), dp(8), dp(22), 0);
        if (note != null) { box.addView(text(note, 13, MUTED, false)); }
        return box;
    }
    private void ruleDialog(String title, LinearLayout box, Save save, String... defaults) {
        android.widget.ScrollView sv = new android.widget.ScrollView(this); sv.addView(box);
        new AlertDialog.Builder(this).setTitle(title).setView(sv)
            .setPositiveButton("Salvar", (d, w) -> {
                try { save.run(); Negocia99.load(this); Toast.makeText(this, title + ": salvo", Toast.LENGTH_SHORT).show(); render(); } catch (Throwable t) { fail(t); }
            })
            .setNeutralButton("Padrão", (d, w) -> { android.content.SharedPreferences.Editor e = Store.prefs(this).edit(); for (String k : defaults) e.remove(k); e.apply(); Negocia99.load(this); render(); })
            .setNegativeButton("Cancelar", null).show();
    }
    private static long centsOf(EditText e) { String t = e.getText().toString().trim(); return RotaTotal.cents(t.isEmpty() ? "0" : t); }

    private void rulesAccept() {
        Negocia99.load(this);
        LinearLayout box = ruleBox("Quanto a corrida precisa pagar para o app aceitar sozinho. Abaixo disso ele negocia (se tiver Negocia) ou aperta o X. Com Turnos ligado: de manhã aceita a partir do R$/km da manhã; de tarde e de noite vale o maior entre estes e o R$/km da tarde.");
        final EditText min = field(box, "Valor mínimo da corrida (R$)", cents(Negocia99.minCents));
        final EditText big = field(box, "R$/km nas corridas grandes", cents(Negocia99.rateCents));
        final EditText below = field(box, "Corrida grande é a partir de (R$)", cents(Negocia99.smallBelowCents));
        final EditText small = field(box, "R$/km nas corridas menores", cents(Negocia99.smallRateCents));
        final EditText near = field(box, "R$/km com passageiro perto", cents(Negocia99.nearRateCents));
        final EditText nearKm = field(box, "Perto é busca de até (km)", num(Negocia99.nearKm, 1));
        final EditText nearMin = field(box, "Valor mínimo com passageiro perto (R$)", cents(Negocia99.nearMinCents));
        ruleDialog("Aceite automático", box, () -> {
            long m = centsOf(min), b = centsOf(big), be = centsOf(below), sm = centsOf(small), ne = centsOf(near), nm = centsOf(nearMin);
            double nk = Double.parseDouble(nearKm.getText().toString().trim().replace(',', '.'));
            if (m < 0 || b < 50 || sm < 50 || ne < 50 || be < 0 || b > 2000 || sm > 2000 || ne > 2000 || nk < 0 || nk > 20 || nm < 0) throw new IllegalArgumentException("Confere os valores");
            Store.prefs(this).edit().putInt("n99_min", (int) m).putInt("n99_rate_big", (int) b).putInt("n99_small_below", (int) be).putInt("n99_rate_small", (int) sm).putInt("n99_rate_near", (int) ne).putFloat("n99_near_km", (float) nk).putInt("n99_near_min", (int) nm).apply();
        }, "n99_min", "n99_rate_big", "n99_small_below", "n99_rate_small", "n99_rate_near", "n99_near_km", "n99_near_min");
    }

    private void rulesNegotiate() {
        Negocia99.load(this);
        LinearLayout box = ruleBox("Na Negocia o app pede o valor do aceite automático (no pico, o R$/km do pico). 100% = sem limite de % (só o limite da 99, o dobro da oferta). Coloque menos se quiser limitar.");
        final EditText raise = field(box, "Pedir no máximo +% sobre a oferta", String.valueOf(Negocia99.maxRaisePct));
        final EditText floor = field(box, "Negociar só se der pelo menos (R$/km); abaixo vai pro X", cents(Negocia99.negFloorCents));
        ruleDialog("Negociação", box, () -> {
            int rp = Integer.parseInt(raise.getText().toString().trim()); long fl = centsOf(floor);
            if (rp < 5 || rp > 100 || fl < 0 || fl > 2000) throw new IllegalArgumentException("Confere o máximo % e o mínimo para negociar");
            Store.prefs(this).edit().putInt("n99_max_raise", rp).putInt("n99_neg_floor", (int) fl).apply();
        }, "n99_max_raise", "n99_neg_floor");
    }

    private void rulesIdle() {
        Negocia99.load(this);
        LinearLayout box = ruleBox("Quando você está parado há um tempo (ou a busca é curta durante uma corrida), o app aceita mais barato. Só vale para aceitar, não baixa a negociação.");
        final EditText encRate = field(box, "Aceitar a partir de (R$/km); 0 = desligado", Negocia99.encaixeOn ? cents(Negocia99.encaixeRateCents) : "0");
        final EditText encMin = field(box, "Depois de quantos minutos parado", String.valueOf(Negocia99.encaixeIdleMin));
        ruleDialog("Tempo parado (encaixe)", box, () -> {
            long er = centsOf(encRate); int em = Integer.parseInt(encMin.getText().toString().trim());
            if (er < 0 || er > 2000 || em < 1 || em > 240) throw new IllegalArgumentException("Confere o modo encaixe");
            Store.prefs(this).edit().putBoolean("n99_encaixe_on", er > 0).putInt("n99_encaixe_rate", er > 0 ? (int) er : 160).putInt("n99_encaixe_min", em).apply();
        }, "n99_encaixe_on", "n99_encaixe_rate", "n99_encaixe_min");
    }

    private void rulesRota() {
        android.content.SharedPreferences p = Store.prefs(this);
        LinearLayout box = ruleBox("Rota 77: aceita sozinho a partir do R$/km abaixo (no horário de pico vale o do pico). Oferta de R$1,50/km até esse valor: propõe subir até o % abaixo, sem passar do R$/km de aceite. Abaixo de R$1,50/km: recusa.");
        final EditText min = field(box, "Valor mínimo da corrida (R$)", cents(Rota77App.minimum(this)));
        final EditText rate = field(box, "Aceitar a partir de (R$/km)", cents(Rota77App.rateMinimum(this)));
        final EditText ask = field(box, "Proposta sobe no máximo (%)", String.valueOf(RotaNegociaPolicy.maxRaisePct));
        ruleDialog("Regras do Rota 77", box, () -> {
            long m = centsOf(min), r = centsOf(rate); int a = Integer.parseInt(ask.getText().toString().replace("%", "").trim());
            if (m < 500 || m > 20000 || r < 120 || r > 2000 || a < 5 || a > 100) throw new IllegalArgumentException("Confere os valores (corrida mínima a partir de R$5,00, aceite a partir de R$1,20/km, proposta de 5% a 100%)");
            Store.prefs(this).edit().putLong("rota77MinFareCents", m).putLong("rota77RateMinCents", r).putInt("rota77_max_raise", a).apply();
            RotaNegociaPolicy.floor(this); RotaNegociaPolicy.acceptRateCents = Rota77App.rateMinimum(this); RotaNegociaPolicy.load(this);
        }, "rota77_max_raise");
    }

    /** 5.42: corrida mínima da 99 e do Rota 77 num lugar só (vale pagando o carro e depois de pago). */
    /** 5.203: km de viagem/deslocamento de hoje que não entram na média da régua. */
    private void foraKmDialog() {
        LinearLayout box = ruleBox("Km que tu rodou hoje de viagem ou deslocamento, sem corrida (ex.: voltar de outra cidade). Saem da média do dia, pra 99 não pedir demais. A energia deles continua no gasto do dia.");
        final EditText km = field(box, "Km fora da média hoje", String.valueOf(Math.round(Negocia99.foraKmHoje)));
        ruleDialog("Km de viagem hoje", box, () -> { String t = km.getText().toString().trim().replace(',', '.'); double v = t.isEmpty() ? 0 : Double.parseDouble(t); if (v < 0 || v > 1500) throw new IllegalArgumentException("Use entre 0 e 1.500 km"); Negocia99.setForaKmHoje(this, v); });
    }

    private void rulesMinFare() {
        Negocia99.load(this);
        LinearLayout box = ruleBox("O app não aceita sozinho corrida abaixo desses valores, nem pagando o carro nem depois. Na 99, oferta abaixo do mínimo com Negocia pede sempre o mínimo (até o dobro que a 99 deixa); o passageiro aceita ou não.");
        final EditText m99 = field(box, "99: corrida mínima (R$)", cents(Negocia99.minCents));
        final EditText mRota = field(box, "Rota 77: corrida mínima (R$)", cents(Rota77App.minimum(this)));
        ruleDialog("Corrida mínima", box, () -> {
            long a = centsOf(m99), b = centsOf(mRota);
            if (a < 500 || a > 5000 || b < 500 || b > 5000) throw new IllegalArgumentException("Use entre R$5 e R$50");
            Store.prefs(this).edit().putInt("n99_min", (int) a).putInt("n99_min_pagando", (int) a).putLong("rota77MinFareCents", b).apply();
            RotaNegociaPolicy.floor(this);
        }, "n99_min", "n99_min_pagando", "rota77MinFareCents");
    }

    private void rulesCarMode() {
        Negocia99.load(this);
        android.content.SharedPreferences p = Store.prefs(this);
        LinearLayout box = ruleBox("Até o carro do dia estar pago (aluguel + energia que você já gastou hoje), o app aceita sozinho toda corrida a partir do custo do km rodado + a margem do km vazio, e da corrida mínima abaixo. Depois do carro pago, só aceita a partir do R$/km de lucro. Hoje o custo do km é R$" + cents(Math.round(Negocia99.energyKmCents)) + " de energia + R$" + cents(Negocia99.carRentCents) + " de aluguel ÷ os km do dia. Bairros e mercados da lista continuam valendo.");
        final EditText on = field(box, "Ligado? (1 = modo pagar o carro, 0 = usar os turnos)", Negocia99.carModeOn ? "1" : "0");
        final EditText kmDay = field(box, "Quantos km você roda por dia", String.valueOf(p.getInt("n99_km_dia", 300)));
        final EditText margin = field(box, "Margem do km vazio (R$)", cents(p.getInt("n99_margem_vazio", 10)));
        final EditText minPay = field(box, "Pagando o carro: corrida mínima (R$)", cents(p.getInt("n99_min_pagando", 1000)));
        final EditText profit = field(box, "Carro pago: só a partir de (R$/km)", cents(p.getInt("n99_rate_lucro", 170)));
        ruleDialog("Modo pagar o carro", box, () -> {
            int o = Integer.parseInt(on.getText().toString().trim()), km = Integer.parseInt(kmDay.getText().toString().trim());
            long mg = centsOf(margin), mp = centsOf(minPay), pr = centsOf(profit);
            if ((o != 0 && o != 1) || km < 50 || km > 800 || mg < 0 || mg > 100 || mp < 500 || mp > 5000 || pr < 50 || pr > 2000) throw new IllegalArgumentException("Confere os valores");
            Store.prefs(this).edit().putBoolean("n99_modo_carro", o == 1).putInt("n99_km_dia", km).putInt("n99_margem_vazio", (int) mg).putInt("n99_min_pagando", (int) mp).putInt("n99_rate_lucro", (int) pr).apply();
        }, "n99_modo_carro", "n99_km_dia", "n99_margem_vazio", "n99_min_pagando", "n99_rate_lucro");
    }

    /** 5.144: R$ por minuto trabalhado (a partir do R$/hora), "1,05"; "—" sem horas. */
    static String perMinTxt(double perHour) { return Double.isNaN(perHour) || perHour <= 0 ? "—" : String.format(new java.util.Locale("pt", "BR"), "%.2f", perHour / 60.0); }
    static String money2(long c) { return String.format(new java.util.Locale("pt", "BR"), "R$%.2f", c / 100.0); }
    /** 5.136 (Eric, 07/12 21:21): regra por tempo (R$ por minuto de busca + viagem). */
    private void rulesTempo() {
        Negocia99.load(this);
        LinearLayout box = ruleBox("A corrida tem que pagar por minuto de busca + viagem (o minuto que a 99 e o Rota mostram) OU a regra do km, o que estiver mais perto. Paga: aceita. Entre o mínimo de negociação e isso: pede o valor do tempo. Abaixo: X ou Recusar. Continuam a corrida mínima e o piso de destino em bairro longe (R$1,90/km, até no pico: bairro longe tem que passar no tempo e no km). Vale na 99 e no Rota.");
        final EditText on = field(box, "Ligada? (1 = sim, 0 = não, só a regra por km)", Tempo.on ? "1" : "0");
        final EditText rate = field(box, "Aceita a partir de (R$ por minuto, pico e fora)", cents(Tempo.rateCents)); // 5.144: um valor só
        final EditText neg = field(box, "Negocia a partir de (R$ por minuto)", cents(Tempo.negCents));
        ruleDialog("Regra por tempo", box, () -> {
            int o = Integer.parseInt(on.getText().toString().trim()); long r = centsOf(rate), ro = r, n = centsOf(neg);
            if ((o != 0 && o != 1) || r < 30 || r > 500 || ro < 30 || ro > 500 || n < 20 || n > Math.min(r, ro)) throw new IllegalArgumentException("Confere os valores (o de negociar tem que ser menor que o de aceitar)");
            Store.prefs(this).edit().putBoolean(Tempo.PREF_ON, o == 1).putInt(Tempo.PREF_RATE, (int) r).putInt(Tempo.PREF_RATE_OFF, (int) ro).putInt(Tempo.PREF_NEG, (int) n).apply();
        }, Tempo.PREF_ON, Tempo.PREF_RATE, Tempo.PREF_RATE_OFF, Tempo.PREF_NEG);
    }

    /** 5.66 (Eric, 01/12): pico x fora do pico, vale para 99, Rota 77 e cartão da Uber; manda em cima do modo pagar o carro. */
    private void rulesPeak() {
        Negocia99.load(this);
        LinearLayout box = ruleBox("No horário de pico o pessoal paga mais: o app só aceita sozinho a partir do R$/km e da corrida mínima do pico. Fora do pico aceita mais barato para não ficar parado. Vale para 99, Rota 77 e o cartão da Uber. Abaixo de R$1,50/km o Rota continua recusando.");
        final EditText on = field(box, "Ligado? (1 = sim, 0 = não)", Negocia99.picoOn ? "1" : "0");
        final EditText hours = field(box, "Horários de pico (ex.: 06:30-09:00,11:00-14:00,17:00-20:00)", Negocia99.picos);
        final EditText pr = field(box, "Pico: só a partir de (R$/km)", cents(Negocia99.picoBaseCents));
        final EditText pn = field(box, "Último pico da noite (dom a qui): a partir de (R$/km)", cents(Negocia99.picoNoiteCents));
        final EditText pf = field(box, "Último pico da noite na sexta e no sábado (R$/km)", cents(Negocia99.picoFdsCents));
        final EditText pm = field(box, "Pico: corrida mínima (R$)", cents(Negocia99.picoMinCents));
        final EditText fr = field(box, "Fora do pico: corrida grande a partir de (R$/km)", cents(Negocia99.foraRateCents));
        final EditText fl = field(box, "Fora do pico: corrida grande é a partir de (R$)", cents(Negocia99.foraLongFareCents));
        final EditText fs = field(box, "Fora do pico: corrida menor a partir de (R$/km)", cents(Negocia99.foraShortRateCents));
        final EditText fm = field(box, "Fora do pico: corrida mínima (R$)", cents(Negocia99.foraMinCents));
        ruleDialog("Horário de pico", box, () -> {
            int o = Integer.parseInt(on.getText().toString().trim()); String h = hours.getText().toString().trim().replace(" ", "");
            long a = centsOf(pr), b = centsOf(pm), c = centsOf(fr), d = centsOf(fm);
            if ((o != 0 && o != 1) || !Negocia99.validPicos(h) || a < 100 || a > 2000 || c < Negocia99.MIN_RATE_CENTS || c > 2000 || b < 500 || b > 5000 || d < 500 || d > 5000) throw new IllegalArgumentException("Confere os horários (HH:MM-HH:MM separados por vírgula) e os valores (fora do pico a partir de R$1,55/km)");
            long na = centsOf(pn), fa = centsOf(pf); if (na < 150 || na > 2000 || fa < 150 || fa > 2000) throw new IllegalArgumentException("Confere os valores da noite");
            Store.prefs(this).edit().putInt("n99_pico_noite", (int) na).putInt("n99_pico_fds", (int) fa).apply(); // 5.102
            Store.prefs(this).edit().putBoolean("n99_pico_on", o == 1).putString("n99_picos", h).putInt("n99_pico_rate", (int) a).putInt("n99_pico_min", (int) b).putInt("n99_fora_rate", (int) c).putInt("n99_fora_min", (int) d).putInt("n99_fora_longo", (int) Math.max(500, Math.min(10000, centsOf(fl)))).putInt("n99_fora_curta", (int) Math.max(c, Math.min(2000, centsOf(fs)))).apply();
        }, "n99_pico_on", "n99_picos", "n99_pico_rate", "n99_pico_noite", "n99_pico_fds", "n99_pico_min", "n99_fora_rate", "n99_fora_min", "n99_fora_longo", "n99_fora_curta");
    }

    private void rulesShifts() {
        Negocia99.load(this);
        LinearLayout box = ruleBox("Manhã (das 5h até a hora abaixo): aceita quase tudo para pagar o carro. Tarde, noite e madrugada: só aceita sozinho a partir desse R$/km. Nos dois turnos a negociação vai até o mínimo da Negociação e o encaixe continua valendo quando você está parado. O valor mínimo da corrida e os bairros e mercados continuam valendo.");
        final EditText hour = field(box, "A manhã vai até que hora (0 = sem turnos)", Negocia99.turnosOn ? String.valueOf(Negocia99.turnoHora) : "0");
        final EditText morning = field(box, "Manhã: aceitar a partir de (R$/km)", cents(Negocia99.manhaRateCents));
        final EditText morningMin = field(box, "Manhã: corrida mínima (R$)", cents(Negocia99.manhaMinCents));
        final EditText afternoon = field(box, "Tarde e noite: só a partir de (R$/km)", cents(Negocia99.tardeRateCents));
        ruleDialog("Turnos", box, () -> {
            int h = Integer.parseInt(hour.getText().toString().trim()); long m = centsOf(morning), a = centsOf(afternoon), mm = centsOf(morningMin);
            if (h < 0 || h > 23 || m < 50 || m > 2000 || a < 50 || a > 2000 || mm < 500 || mm > 5000) throw new IllegalArgumentException("Confere a hora e os valores");
            Store.prefs(this).edit().putBoolean("n99_turnos_on", h > 0).putInt("n99_turno_hora", h > 0 ? h : 13).putInt("n99_manha_rate", (int) m).putInt("n99_tarde_rate", (int) a).putInt("n99_manha_min", (int) mm).apply();
        }, "n99_turnos_on", "n99_turno_hora", "n99_manha_rate", "n99_tarde_rate", "n99_manha_min");
    }

    private void rulesPlaces() {
        android.content.SharedPreferences p = Store.prefs(this);
        LinearLayout box = ruleBox("Na 99: embarque em mercado da lista vai direto pro X; mercado só no destino segue a regra normal. Bairro da lista aceita sozinho se pagar os dois abaixo; se não pagar, negocia até esse valor (dentro do teto de %), e se nem assim chegar, X. No Rota 77, bairro ou mercado só é aceito se pagar os dois.");
        final EditText min = field(box, "Valor mínimo (R$)", cents(p.getInt("alertaMin", Alertas.DEFAULT_MIN_CENTS)));
        final EditText rate = field(box, "R$/km mínimo", cents(p.getInt("alertaRate", Alertas.DEFAULT_RATE_CENTS)));
        final EditText night = field(box, "Bairro da lista só até que hora (depois: X / Recusar)", String.valueOf(p.getInt("alertaNoite", Alertas.DEFAULT_NIGHT_HOUR)));
        ruleDialog("Bairros e mercados", box, () -> {
            long m = centsOf(min), r = centsOf(rate); int h = Integer.parseInt(night.getText().toString().replace("h", "").trim());
            if (m < 0 || m > 20000 || r < 50 || r > 2000 || h < 6 || h > 24) throw new IllegalArgumentException("Confere os valores");
            Store.prefs(this).edit().putInt("alertaMin", (int) m).putInt("alertaRate", (int) r).putInt("alertaNoite", h).apply();
        }, "alertaMin", "alertaRate", "alertaNoite");
    }

    private EditText field(LinearLayout box, String hint, String value) {
        box.addView(text(hint, 13, MUTED, false));
        EditText e = new EditText(this);
        e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        e.setKeyListener(DigitsKeyListener.getInstance("0123456789,."));
        e.setText(value); e.setSelectAllOnFocus(true);
        box.addView(e);
        return e;
    }

    private void manual(final boolean is99) {
        final String day = today();
        JSONObject r;
        try { r = book().day(day, Rota77App.ledger(this)); } catch (Throwable t) { fail(t); return; }
        LinearLayout box = column();
        box.setPadding(dp(22), dp(8), dp(22), 0);
        final EditText value = field(box, "Total de hoje n" + (is99 ? "a 99" : "o Uber") + " (R$)", RotaTotal.money(r.optLong(is99 ? "other99_cents" : "uber_cents")));
        new AlertDialog.Builder(this).setTitle((is99 ? "99" : "Uber") + " • hoje").setView(box)
            .setPositiveButton("Salvar", (d, w) -> {
                try {
                    long n = RotaTotal.cents(value.getText().toString());
                    if (n < 0) throw new IllegalArgumentException("Valor inválido");
                    Receipt99 journal = new Receipt99(getFilesDir());
                    if (is99) journal.dailyTotal(day, n, System.currentTimeMillis()); else journal.uberTotal(day, n, System.currentTimeMillis());
                    Toast.makeText(this, "Salvo: " + money(n), Toast.LENGTH_SHORT).show();
                    render();
                } catch (Throwable t) { fail(t); }
            }).setNegativeButton("Cancelar", null).show();
    }

    private void odometer() { odometer(today()); }

    /** 4.36: km de qualquer dia (hoje ou um dia que ficou faltando). Aceita odômetro ou só o total do dia. */
    private void odometer(final String day) {
        JSONObject od;
        try { od = book().odometer(day); } catch (Throwable t) { fail(t); return; }
        final boolean isToday = day.equals(today());
        LinearLayout box = column();
        box.setPadding(dp(22), dp(8), dp(22), 0);
        boolean onlyTotal = od.has("end") && od.optDouble("start") == 0;
        final EditText start = field(box, "Odômetro no início do dia (km)", od.has("start") && !onlyTotal ? num(od.optDouble("start"), 1).replace(".", "") : "");
        final EditText end = field(box, isToday ? "Odômetro agora / no fim do dia (km)" : "Odômetro no fim do dia (km)", od.has("end") && !onlyTotal ? num(od.optDouble("end"), 1).replace(".", "") : "");
        box.addView(text("Não anotou o odômetro? Coloque só o total rodado no dia:", 13, MUTED, false));
        final EditText total = field(box, "Km rodados no dia", onlyTotal ? num(od.optDouble("end"), 1).replace(".", "") : "");
        double pk0 = 0; try { pk0 = book().personalKm(day); } catch (Throwable ignored) { }
        box.addView(text("Km de uso pessoal (passeio, viagem): ficam fora da média e da meta", 13, MUTED, false));
        final EditText personal = field(box, "Km de uso pessoal", pk0 > 0 ? num(pk0, 0).replace(".", "") : "");
        new AlertDialog.Builder(this).setTitle("Km rodados • " + (isToday ? "hoje" : shortDay(day))).setView(box)
            .setPositiveButton("Salvar", (d, w) -> {
                try {
                    String pt = personal.getText().toString().trim(); book().personalKm(day, pt.isEmpty() ? 0 : km(pt)); // 5.128
                    String t = total.getText().toString().trim();
                    if (!t.isEmpty() && start.getText().toString().trim().isEmpty()) {
                        double k = km(t);
                        book().odometer(day, 0, k);
                        Toast.makeText(this, shortDay(day) + ": " + num(k, 1) + " km", Toast.LENGTH_SHORT).show();
                    } else {
                        double a0 = km(start.getText().toString()), b0 = end.getText().toString().trim().isEmpty() ? Double.NaN : km(end.getText().toString());
                        double old = book().odometer(day).optDouble("start", 0); book().odometer(day, a0, b0); if (Math.abs(a0 - old) > 0.05) Geo.clearStart(this, day); // 5.231: início do DIA
                        if (!Double.isNaN(b0)) { if (day.equals(today())) Geo.markOdometer(this, day); else Store.prefs(this).edit().putFloat("gps_anchor_" + day, (float) Geo.gpsDay(this, day)).apply(); } // 5.46; 5.231: dia passado = número final do dia
                        Toast.makeText(this, Double.isNaN(b0) ? "Início salvo" : shortDay(day) + ": " + num(b0 - a0, 1) + " km", Toast.LENGTH_SHORT).show();
                    }
                    render();
                } catch (Throwable e) { fail(e); }
            }).setNegativeButton("Cancelar", null).show();
    }

    /** Dias do período sem km, do mais recente para o mais antigo. */
    private static List<String> missingKmDays(JSONObject s) {
        List<String> out = new ArrayList<>();
        JSONArray rows = s.optJSONArray("rows");
        if (rows != null) for (int i = rows.length() - 1; i >= 0; i--) {
            JSONObject r = rows.optJSONObject(i);
            if (r != null && !r.optBoolean("cut") && r.has("km_known") && !r.optBoolean("km_known") && r.optString("label").matches("\\d{4}-\\d{2}-\\d{2}")) out.add(r.optString("label"));
        }
        return out;
    }

    /** Uma linha tocável para cada dia sem km (até 7), abrindo o lançamento daquele dia. */
    private void missingKmActions(LinearLayout card, JSONObject s) {
        List<String> days = missingKmDays(s);
        for (int i = 0; i < days.size() && i < 7; i++) {
            final String d = days.get(i);
            card.addView(action("Informar km de " + (d.equals(today()) ? "hoje" : shortDay(d)), "Toque para lançar o km desse dia", () -> odometer(d)));
        }
        if (days.size() > 7) card.addView(text("E mais " + (days.size() - 7) + " dia(s) sem km.", 13, MUTED, false));
    }

    private static double km(String raw) {
        String s = raw.trim();
        if (s.contains(",")) s = s.replace(".", "").replace(',', '.');
        try { return Double.parseDouble(s); } catch (Exception e) { throw new IllegalArgumentException("Confere o odômetro"); }
    }

    // ---------- Histórico ----------
    private void history() throws Exception {
        header("Histórico", "Corridas do Rota 77, da 99 e do Uber");
        periodChips();
        String[] w = window();
        JSONObject s = summary(w[0], w[1]);
        negHolder = column(); negWindow = w;
        dayListeners.add(this::fillNeg);
        if (!"today".equals(mode)) periodTotals(s); // 5.85: na Semana/Mês/Período mostra primeiro o acumulado
        dayChart(s);
        content.addView(negHolder);
        fillNeg(null);
        LinearLayout tabs = segRow();
        String[] names = {"Concluídas", "Aceitas", "Propostas"};
        for (int i = 0; i < 3; i++) { final int st = i; tabs.addView(chip(names[i], rideState == i, () -> { rideState = st; render(); })); }
        content.addView(tabs);
        // 4.58: as corridas da 99 entram no Histórico junto com as do Rota 77.
        JSONObject merged = Receipt99.merge(getFilesDir(), Rota77App.ledger(this).snapshot());
        if (rideState == 0) { JSONArray ub = Receipt99.uberHistory(getFilesDir()), mo = merged.getJSONArray("offers"); for (int i = 0; i < ub.length(); i++) mo.put(ub.get(i)); } // 5.189: corridas do Uber no Histórico
        JSONArray all = DashboardData.rides(merged, 0, rideState, w[0], w[1]);
        JSONArray rides = new JSONArray();
        for (int i = 0; i < all.length(); i++) { JSONObject o = all.getJSONObject(i); String pf = o.optString("platform", "rota"); if ("uber".equals(pf) && rideState != 0) continue; if ("99".equals(pf) && rideState == 0 && o.optLong("paid_cents", -1) == 0) continue; rides.put(o); }
        if (rides.length() == 0) {
            LinearLayout c = card();
            c.addView(text("Nenhuma corrida aqui neste período", 16, INK, true));
            c.addView(text(rideState == 0 ? "Se você terminou corridas no Rota 77 ou na 99 e elas não aparecem, abra Ajustes → Diagnóstico e envie o resumo." : "Nada registrado.", 13, MUTED, false));
            content.addView(c);
            return;
        }
        // Resumo das corridas listadas: razão de somas (não média de médias).
        long sumFare = 0, sumMs = 0, fareWithKm = 0, fareWithTime = 0; double sumKm = 0, sumProfit = 0; int withProfit = 0;
        final double fuel = OfferCard.fuelPerKm(this);
        for (int i = 0; i < rides.length(); i++) {
            JSONObject o = rides.getJSONObject(i);
            long fare = DashboardData.fare(o), ms = duration(o); double km = DashboardData.totalKm(o);
            sumFare += fare;
            if (km > 0 && !Double.isNaN(km)) { sumKm += km; fareWithKm += fare; double pr = OfferCard.profit(fare / 100.0, km, fuel); if (!Double.isNaN(pr)) { sumProfit += pr; withProfit++; } }
            if (ms > 0) { sumMs += ms; fareWithTime += fare; }
        }
        LinearLayout top = card();
        top.addView(text(rides.length() + " corrida(s) • " + money(sumFare), 16, INK, true));
        if (withProfit > 0) top.addView(text("Lucro das corridas: " + moneyOr(sumProfit) + " (já tirado " + (CarPlan.load(this) != null && "eletrico".equals(CarPlan.load(this).energy) ? "a recarga" : "o combustível") + ")", 14, GOOD, true));
        LinearLayout tm = row();
        tm.setPadding(0, dp(10), 0, 0);
        tm.addView(metric("Média por corrida", money(sumFare / rides.length()), INK));
        tm.addView(metric("Por hora em corrida", sumMs > 0 ? money(Math.round(fareWithTime * 3600000.0 / sumMs)) : "—", INK));
        tm.addView(metric("Por km em corrida", sumKm > 0 ? money(Math.round(fareWithKm / sumKm)) : "—", INK));
        top.addView(tm);
        content.addView(top);

        SimpleDateFormat when = new SimpleDateFormat("HH:mm", BR), dayName = new SimpleDateFormat("EEE, d MMM", BR);
        String lastDay = "";
        for (int i = 0; i < Math.min(rides.length(), 80); i++) {
            JSONObject o = rides.getJSONObject(i);
            long at = DashboardData.end(o) > 0 ? DashboardData.end(o) : o.optLong("first_seen");
            String day = Rota77Ledger.day(at);
            if (!day.equals(lastDay)) { lastDay = day; section(dayName.format(new Date(at))); }
            double km = DashboardData.totalKm(o);
            boolean hasKm = km > 0 && !Double.isNaN(km);
            long fare = DashboardData.fare(o), ms = duration(o);
            int band = hasKm ? FareColors.band(fare / 100.0 / km, false) : -1;
            int color = band == 2 ? GOOD : band == 1 ? WARN : band == 0 ? BAD : MUTED;
            LinearLayout c = card();
            LinearLayout head = row();
            final boolean is99 = "99".equals(o.optString("platform")), isUber = "uber".equals(o.optString("platform"));
            TextView badge = text(is99 ? "99" : isUber ? "UB" : "R77", 13, is99 ? ON : isUber ? INK : ACCENT, true);
            badge.setGravity(Gravity.CENTER);
            badge.setBackground(round(is99 ? 0xfffacc15 : isUber ? 0xff000000 : HEAD, 12));
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(dp(44), dp(44)); bp.rightMargin = dp(12);
            head.addView(badge, bp);
            LinearLayout texts = column();
            LinearLayout fr = row();
            fr.addView(text(money(fare), 20, INK, true));
            TextView hour = text("  · " + when.format(new Date(at)), 14, MUTED, false);
            fr.addView(hour);
            texts.addView(fr);
            String os = o.optString("order");
            texts.addView(text(is99 ? "Corrida da 99" : isUber ? "Corrida do Uber" : (o.has("proposed_cents") ? "Negociada" : o.optBoolean("manual_accept") ? "Aceite manual" : "Aceite") + (os.isEmpty() ? "" : " • OS " + os), 13, MUTED, false));
            head.addView(texts, new LinearLayout.LayoutParams(0, -2, 1));
            head.addView(text("● " + (band == 2 ? "Boa" : band == 1 ? "Média" : band == 0 ? "Ruim" : "Sem km"), 14, color, true));
            c.addView(head);
            c.addView(divider());
            LinearLayout m = row();
            double profit = hasKm ? OfferCard.profit(fare / 100.0, km, fuel) : Double.NaN;
            // 4.45: lucro da corrida (valor menos combustível/recarga dos km totais), como no cartão da oferta.
            m.addView(metric("lucro", moneyOr(profit), Double.isNaN(profit) ? MUTED : profit >= 0 ? GOOD : BAD));
            m.addView(metric("por km", hasKm ? money(Math.round(fare / km)) : "—", color));
            m.addView(metric("por hora", ms > 0 ? money(Math.round(fare * 3600000.0 / ms)) : "—", INK));
            c.addView(m);
            double[] legs = Receipt99.distances(o.optString("fingerprint"));
            String dur = ms > 0 ? "  •  " + Math.max(1, Math.round(ms / 60000.0)) + " min" : "";
            if (legs != null) { TextView l = text("Busca " + num(legs[0], 1) + " km  →  Viagem " + num(legs[1], 1) + " km  •  Total " + num(legs[0] + legs[1], 1) + " km" + dur, 13, MUTED, false); l.setPadding(0, dp(10), 0, 0); c.addView(l); }
            else if (hasKm) { TextView l = text("Total " + num(km, 1) + " km" + dur, 13, MUTED, false); l.setPadding(0, dp(10), 0, 0); c.addView(l); }
            if (rideState == 0) {
                final String id = o.optString("id"), label = money(fare) + (os.isEmpty() ? "" : " (OS " + os + ")");
                TextView cancel = text("Foi cancelada? Tirar dos ganhos", 14, BAD, true);
                cancel.setPadding(0, dp(12), 0, dp(2));
                cancel.setOnClickListener(v -> new AlertDialog.Builder(this).setTitle("Corrida cancelada?")
                    .setMessage("A corrida de " + label + " sai dos ganhos do dia e do Histórico. Use quando o passageiro cancelou e você não recebeu.")
                    .setPositiveButton("Foi cancelada", (d, x) -> { try { if (is99) { new Receipt99(getFilesDir()).correct(id, 0); Toast.makeText(this, "Corrida tirada dos ganhos", Toast.LENGTH_SHORT).show(); } else if (Rota77App.ledger(this).driverCanceled(id, System.currentTimeMillis())) Toast.makeText(this, "Corrida tirada dos ganhos", Toast.LENGTH_SHORT).show(); } catch (Throwable t) { fail(t); } render(); })
                    .setNegativeButton("Voltar", null).show());
                c.addView(cancel);
            }
            content.addView(c);
        }
    }

    /** Tempo da corrida, do aceite ao fim, quando os dois foram registrados (entre 1 min e 4 h). */
    private static long duration(JSONObject o) {
        long start = o.optLong("confirmed_at"), end = DashboardData.end(o), ms = end - start;
        return start > 0 && end > 0 && ms >= 60000 && ms <= 4 * 3600000L ? ms : 0;
    }

    // ---------- Finanças ----------
    private void finance() throws Exception {
        header("Finanças", "Ganhos, custos e lucro");
        periodChips();
        String[] w = window();
        JSONObject s = summary(w[0], w[1]);
        // 4.36: se só falta o km de hoje (dia ainda em andamento), o lucro do período vai até ontem.
        List<String> missing = missingKmDays(s);
        JSONObject k = s;
        String heroTitle = "Lucro no período";
        if (missing.size() == 1 && missing.get(0).equals(today()) && w[0].compareTo(today()) < 0) {
            String yesterday = Rota77Ledger.day(Rota77Finance.time(today()) - 3600000L);
            if (w[0].compareTo(yesterday) <= 0) { k = summary(w[0], yesterday); heroTitle = "Lucro até ontem (hoje ainda sem km)"; }
        }
        JSONObject time = new WorkTime(getFilesDir()).range(k, System.currentTimeMillis());
        double profit = PerformanceMetrics.profit(k), margin = PerformanceMetrics.margin(k);

        LinearLayout hero = card();
        hero.addView(text(heroTitle, 13, MUTED, true));
        hero.addView(text(moneyOr(profit), 32, Double.isNaN(profit) ? MUTED : profit >= 0 ? GOOD : BAD, true));
        if (Double.isNaN(profit)) hero.addView(text(k.optInt("missing_km") + " dia(s) sem km informado: sem o km não dá para calcular gasolina nem lucro.", 13, WARN, false));
        if (!missing.isEmpty()) missingKmActions(hero, s);
        LinearLayout m = row();
        m.setPadding(0, dp(12), 0, 0);
        m.addView(metric("Margem", Double.isNaN(margin) ? "—" : num(margin, 0) + "%", INK));
        m.addView(metric("R$/km", num(PerformanceMetrics.perKm(k), 2), INK));
        m.addView(metric("R$/h", num(PerformanceMetrics.perHour(k, time), 0), INK));
        m.addView(metric("R$/min", perMinTxt(PerformanceMetrics.perHour(k, time)), INK)); // 5.144
        m.addView(metric("R$/dia", num(PerformanceMetrics.perDay(k), 0), INK));
        hero.addView(m);
        content.addView(hero);
        dayChart(s);

        section("Receitas");
        LinearLayout in = card();
        in.addView(line("Rota 77", money(s.optLong("rota_cents")), INK, false));
        in.addView(line("99", money(s.optLong("other99_cents")), INK, false));
        in.addView(line("Uber", money(s.optLong("uber_cents")), INK, false));
        long other = DashboardData.otherIncome(s);
        if (other != 0) in.addView(line("Outras", money(other), INK, false));
        in.addView(divider());
        in.addView(line("Total recebido", money(s.optLong("income_cents")), GOOD, true));
        content.addView(in);

        section("Custos");
        LinearLayout out = card();
        CarPlan cpE = CarPlan.load(this); boolean ev = cpE != null && "eletrico".equals(cpE.energy); // 5.101
        out.addView(line(ev ? "Energia (estimada pelos km)" : "Gasolina", money(s.optLong("fuel_cents")), INK, false));
        out.addView(line("Aluguel do carro", money(s.optLong("rent_cents")), INK, false));
        out.addView(line("Mensalidade Rota 77", money(s.optLong("fee_cents")), INK, false));
        out.addView(line("Extras", money(s.optLong("extra_cents")), INK, false));
        out.addView(divider());
        out.addView(line("Total de custos", money(s.optLong("cost_cents")), BAD, true));
        out.addView(line("Km rodados", s.optInt("missing_km") > 0 ? "faltam " + s.optInt("missing_km") + " dia(s)" : num(s.optDouble("km", 0), 1) + " km", INK, false));
        out.addView(line("Custo do carro por km", moneyOr(EarningsSummary.carPerKm(s)), INK, false));
        out.addView(divider());
        out.addView(action("Lançar gasto extra", "Multa, lavagem, conserto, caução… em qualquer dia", this::extraCost));
        out.addView(action("Lançar alimentação", "O que você gastou comendo no dia (almoço, janta, lanche)", () -> foodCost("alimentacao", "Alimentação", "almoço"))); // 5.106
        out.addView(action("Lançar energético / água", "Bala energética, água de coco, bebida", () -> foodCost("energetico", "Energético / água", "bala energética")));
        try { JSONObject bc = book().extrasByCat(w[0], w[1]); long fo = bc.optLong("alimentacao"), en = bc.optLong("energetico");
            if (fo > 0 || en > 0) { out.addView(divider()); out.addView(text("Gastos pessoais no " + periodName(), 13, MUTED, true));
                if (fo > 0) out.addView(line("Alimentação", money(fo), INK, false)); if (en > 0) out.addView(line("Energético / água", money(en), INK, false)); } } catch (Throwable ignored) { }
        out.addView(divider());
        out.addView(action("Corrigir custos de dias passados", "Consumo real e aluguel de um carro antigo em dias que já passaram", this::recostFuel));
        content.addView(out);
        extrasCard(w);
        rechargeCard(w, s);

        if ("week".equals(mode)) weekCompare(w[0], w[1], "Esta semana x semana anterior");
        hoursHolder = column(); hoursWindow = w;
        dayListeners.add(this::fillHours);
        content.addView(hoursHolder);
        fillHours(null);
    }

    /** 5.99: aviso de versão nova no topo do Início. */
    private void updateCard() {
        if (!Updater.available(this)) return;
        LinearLayout c = card(); c.setBackground(round(ACCENT_SOFT, 22));
        c.addView(text("Versão nova: " + Updater.name(this), 17, INK, true));
        String n = Updater.notes(this); if (!n.isEmpty()) c.addView(text(n, 13, MUTED, false));
        c.addView(action("Atualizar agora", "Baixa uma vez e instala; o Android pede para confirmar" + Updater.peso(this), () -> Updater.install(this)));
        content.addView(c);
    }

    // ---------- 5.101: recargas (gasto real com energia) ----------
    private void rechargeCard(String[] w, JSONObject s) {
        Recargas r = new Recargas(getFilesDir());
        Recargas.Sum t = Recargas.sum(r.data, w[0], w[1]);
        section("Recargas (gasto real)");
        LinearLayout c = card();
        c.addView(text("Gasto com recarga no " + periodName(), 13, MUTED, true));
        c.addView(text(money(t.cents), 30, INK, true));
        double km = s.optDouble("km", 0);
        LinearLayout m = row(); m.setPadding(0, dp(10), 0, 0);
        m.addView(metric("recargas", String.valueOf(t.count), INK));
        m.addView(metric("por km rodado", km > 0 && t.cents > 0 ? money(Math.round(t.cents / km)) : "—", INK));
        m.addView(metric("por kWh", t.kwh > 0 ? money(Math.round(t.centsWithKwh / t.kwh)) : "—", INK));
        c.addView(m);
        long est = s.optLong("fuel_cents");
        if (est > 0 && t.cents > 0) {
            long diff = t.cents - est;
            c.addView(text("Energia estimada pelos km: " + money(est) + (Math.abs(diff) < 500 ? " • bate com o gasto real" : diff > 0 ? " • você gastou " + money(diff) + " a mais que a estimativa" : " • você gastou " + money(-diff) + " a menos que a estimativa"), 12, MUTED, false));
            c.addView(text("Recarga de um dia pode servir para rodar no outro: compare semana ou mês.", 11, MUTED, false));
        }
        java.util.List<JSONObject> rec = Recargas.recent(r.data, w[0], w[1], 6);
        if (!rec.isEmpty()) {
            c.addView(divider());
            for (JSONObject o : rec) { double k = Recargas.kwh(o);
                c.addView(line(shortDay(o.optString("day")) + (o.has("from_pct") ? " • " + o.optInt("from_pct") + "% → " + o.optInt("to_pct") + "%" : "") + (!Double.isNaN(k) ? String.format(BR, " • %.1f kWh", k) : "") + (o.has("where") && !o.optString("where").contains("importado") ? " • " + o.optString("where") : ""), money(o.optLong("cents")), INK, false)); }
        }
        c.addView(divider());
        c.addView(action("Lançar recarga", "Quanto pagou; a % da bateria antes e depois é opcional", this::rechargeForm));
        c.addView(action("Desfazer última recarga", null, () -> {
            try { String u = new Recargas(getFilesDir()).undoLast(); Toast.makeText(this, u == null ? "Nada para desfazer" : "Desfeita: " + u, Toast.LENGTH_SHORT).show(); render(); } catch (Throwable e) { fail(e); }
        }));
        content.addView(c);
    }

    // ---------- 5.239: bateria do carro (consumo de verdade) ----------
    private void batteryCard() {
        try {
            Bateria b = new Bateria(getFilesDir()); String t = today(); JSONObject l = b.last(); LinearLayout c = card();
            c.addView(text("Bateria do carro", 13, MUTED, true));
            if (l == null || !b.hoje(t)) { c.addView(text("Quanto tem agora?", 22, INK, true)); c.addView(text("Marque ao sair e antes e depois de carregar. Os km eu pego do GPS.", 13, MUTED, false)); }
            else {
                c.addView(text(l.optInt("pct") + "%  •  uns " + Math.round(b.alcance()) + " km", 24, INK, true));
                Bateria.Sum s = b.sum(t, t); LinearLayout m = row(); m.setPadding(0, dp(10), 0, 0); double r = s.por100();
                m.addView(metric("começou o dia", b.comecou(t) + "%", INK));
                m.addView(metric("kWh / 100 km", Double.isNaN(r) ? "—" : String.format(BR, "%.1f", r), INK));
                m.addView(metric("gastou hoje", s.kwh > 0 ? money(Math.round(s.kwh * b.preco())) : "—", INK)); c.addView(m);
                Bateria.Sum w = b.sum(java.time.LocalDate.parse(t).minusDays(6).toString(), t); double wr = w.por100();
                if (!Double.isNaN(wr)) c.addView(text(String.format(BR, "7 dias: %.0f km medidos, %.1f kWh a cada 100 km, R$%.2f por km", w.km, wr, wr / 100 * b.preco() / 100), 12, MUTED, false));
            }
            c.addView(action("Marcar bateria", "Se subiu, eu lanço a recarga sozinho", this::batteryForm));
            if (l != null) c.addView(action("Desfazer última marcação", null, () -> { try { String u = new Bateria(getFilesDir()).desfazer(new Recargas(getFilesDir())); Toast.makeText(this, u == null ? "Nada para desfazer" : "Desfeita: " + u, Toast.LENGTH_SHORT).show(); render(); } catch (Throwable e) { fail(e); } }));
            content.addView(c);
        } catch (Throwable ignored) { }
    }
    private void batteryForm() {
        final Bateria b = new Bateria(getFilesDir()); LinearLayout box = column(); box.setPadding(dp(22), dp(8), dp(22), 0);
        final EditText pct = field(box, "Bateria agora (%)", ""); pct.setKeyListener(DigitsKeyListener.getInstance("0123456789"));
        final EditText pr = field(box, "Preço do kWh (R$) — só muda se carregou", reais(b.preco()));
        new AlertDialog.Builder(this).setTitle("Bateria do carro").setView(box).setPositiveButton("Salvar", (d, w) -> {
            try {
                String v = pct.getText().toString().trim(); if (v.isEmpty()) throw new IllegalArgumentException("Ponha a % da bateria"); 
                String msg = b.marcar(today(), Geo.kmToday(this), Integer.parseInt(v), (int) cents(pr.getText().toString()), System.currentTimeMillis(), Bateria.gps(this), new Recargas(getFilesDir()));
                Bateria.limpaLembrete(this); Toast.makeText(this, msg, Toast.LENGTH_LONG).show(); render();
            } catch (Throwable t) { fail(t); }
        }).setNegativeButton("Cancelar", null).show();
    }

    private void rechargeForm() {
        LinearLayout box = column(); box.setPadding(dp(22), dp(8), dp(22), 0);
        final EditText val = field(box, "Quanto pagou (R$)", "");
        final EditText a = field(box, "Bateria antes (%) — opcional", ""); a.setKeyListener(DigitsKeyListener.getInstance("0123456789"));
        final EditText b = field(box, "Bateria depois (%) — opcional", ""); b.setKeyListener(DigitsKeyListener.getInstance("0123456789"));
        final EditText kw = field(box, "kWh (se aparecer no app do carregador) — opcional", "");
        box.addView(text("Onde", 13, MUTED, false));
        final EditText wh = new EditText(this); wh.setHint("ex.: M49, Tupi centro"); wh.setSingleLine(true); box.addView(wh);
        final EditText day = field(box, "Dia (dia/mês)", shortDay(today()));
        day.setInputType(InputType.TYPE_CLASS_DATETIME | InputType.TYPE_DATETIME_VARIATION_DATE); day.setKeyListener(DigitsKeyListener.getInstance("0123456789/"));
        new AlertDialog.Builder(this).setTitle("Recarga").setView(box).setPositiveButton("Lançar", (d, w) -> {
            try {
                long c = cents(val.getText().toString());
                int fa = a.getText().toString().trim().isEmpty() ? -1 : Integer.parseInt(a.getText().toString().trim());
                int fb = b.getText().toString().trim().isEmpty() ? -1 : Integer.parseInt(b.getText().toString().trim());
                double k = kw.getText().toString().trim().isEmpty() ? 0 : cents(kw.getText().toString()) / 100.0;
                new Recargas(getFilesDir()).add(dayFrom(day.getText().toString()), c, k, fa, fb, wh.getText().toString(), System.currentTimeMillis());
                if (fa >= 0 && fb > fa && fb <= 100 && dayFrom(day.getText().toString()).equals(today())) new Bateria(getFilesDir()).recarga(today(), Geo.kmToday(this), fa, fb, System.currentTimeMillis(), Bateria.gps(this)); // 5.239
                Toast.makeText(this, "Recarga de " + money(c) + " lançada", Toast.LENGTH_SHORT).show(); render();
            } catch (Throwable t) { fail(t); }
        }).setNegativeButton("Cancelar", null).show();
    }

    // ---------- 5.97: ganhos extras (vendas no carro) ----------
    private static long cents(String raw) {
        String t = raw == null ? "" : raw.trim().replace("R$", "").trim(); if (t.isEmpty()) return 0;
        if (t.contains(",")) t = t.replace(".", "").replace(',', '.');
        try { return Math.round(Double.parseDouble(t) * 100); } catch (Exception e) { throw new IllegalArgumentException("Confere o valor: " + raw); }
    }
    private static String reais(long c) { return String.format(BR, "%.2f", c / 100.0); }
    private void extrasCard(String[] w) {
        Extras x = new Extras(getFilesDir());
        Extras.Sum r = Extras.sum(x.data, w[0], w[1]);
        section("Ganhos extras (vendas no carro)");
        LinearLayout c = card();
        c.addView(text("Lucro das vendas no " + periodName(), 13, MUTED, true));
        c.addView(text(money(r.profit()), 30, r.profit() >= 0 ? GOOD : BAD, true));
        LinearLayout m = row(); m.setPadding(0, dp(10), 0, 0);
        m.addView(metric("vendido", money(r.salesCents), INK));
        m.addView(metric("custo", money(r.costCents), INK));
        m.addView(metric("itens", String.valueOf(r.units), INK));
        c.addView(m);
        if (r.investCents > 0) {
            c.addView(divider());
            c.addView(line("Investido (amostras, expositor…)", "− " + money(r.investCents), BAD, false));
            c.addView(line("Sobrou de verdade", money(r.result()), r.result() >= 0 ? GOOD : BAD, true));
        }
        if (!r.byProduct.isEmpty()) {
            c.addView(divider());
            c.addView(text("Por produto", 13, MUTED, true));
            for (java.util.Map.Entry<String, long[]> e : r.byProduct.entrySet())
                c.addView(line(e.getKey() + " • " + e.getValue()[0] + " un.", "+" + money(e.getValue()[2]), GOOD, false));
        }
        java.util.List<JSONObject> rec = Extras.recent(x.data, w[0], w[1], 6);
        if (!rec.isEmpty()) {
            c.addView(divider());
            c.addView(text("Últimos lançamentos", 13, MUTED, true));
            for (JSONObject o : rec) {
                if (o.has("what")) c.addView(line(shortDay(o.optString("day")) + " • " + o.optString("what"), "− " + money(o.optLong("cents")), MUTED, false));
                else c.addView(line(shortDay(o.optString("day")) + " • " + o.optInt("qty") + "× " + o.optString("product"), money(o.optLong("price_cents")), INK, false));
            }
        }
        c.addView(divider());
        c.addView(action("Lançar venda", "Escolha o produto: o custo e o preço já vêm preenchidos", this::extraSale));
        c.addView(action("Lançar investimento", "Amostras do mostruário, expositor, estoque parado…", this::extraInvest));
        c.addView(action("Produtos e preços", "Mudar custo e preço, criar ou apagar produto", this::extraProducts));
        c.addView(action("Desfazer último lançamento", null, () -> {
            try { String u = new Extras(getFilesDir()).undoLast(); Toast.makeText(this, u == null ? "Nada para desfazer" : "Desfeito: " + u, Toast.LENGTH_SHORT).show(); render(); } catch (Throwable t) { fail(t); }
        }));
        content.addView(c);
    }

    private void extraSale() {
        final Extras x = new Extras(getFilesDir());
        final JSONArray p = x.products();
        String[] names = new String[p.length() + 1];
        for (int i = 0; i < p.length(); i++) { JSONObject o = p.optJSONObject(i); names[i] = o.optString("name") + " — " + money(o.optLong("price_cents")); }
        names[p.length()] = "Outro produto…";
        new AlertDialog.Builder(this).setTitle("O que você vendeu?").setItems(names, (d, i) -> {
            JSONObject o = i < p.length() ? p.optJSONObject(i) : null;
            saleForm(o == null ? "" : o.optString("name"), o == null ? 0 : o.optLong("cost_cents"), o == null ? 0 : o.optLong("price_cents"));
        }).setNegativeButton("Cancelar", null).show();
    }

    private void saleForm(String name, long cost, long price) {
        LinearLayout box = column(); box.setPadding(dp(22), dp(8), dp(22), 0);
        final EditText nm = new EditText(this); nm.setHint("Produto"); nm.setSingleLine(true); nm.setText(name);
        if (name.isEmpty()) { box.addView(text("Produto", 13, MUTED, false)); box.addView(nm); }
        final EditText qty = field(box, "Quantidade", "1"); qty.setKeyListener(DigitsKeyListener.getInstance("0123456789"));
        final EditText pr = field(box, "Preço de cada (R$)", price > 0 ? reais(price) : "");
        final EditText co = field(box, "Custo de cada (R$)", cost > 0 ? reais(cost) : "");
        final EditText day = field(box, "Dia (dia/mês)", shortDay(today()));
        day.setInputType(InputType.TYPE_CLASS_DATETIME | InputType.TYPE_DATETIME_VARIATION_DATE); day.setKeyListener(DigitsKeyListener.getInstance("0123456789/"));
        new AlertDialog.Builder(this).setTitle(name.isEmpty() ? "Venda" : name).setView(box).setPositiveButton("Lançar", (d, w) -> {
            try {
                String n = nm.getText().toString().trim(); if (n.isEmpty()) throw new IllegalArgumentException("Diga o nome do produto");
                int q = Integer.parseInt(qty.getText().toString().trim());
                long up = cents(pr.getText().toString()), uc = cents(co.getText().toString().isEmpty() ? "0" : co.getText().toString());
                Extras x = new Extras(getFilesDir());
                if (name.isEmpty()) x.setProduct(n, uc, up);
                String dd = dayFrom(day.getText().toString());
                x.addSale(dd, n, q, up, uc, System.currentTimeMillis());
                Toast.makeText(this, q + "× " + n + ": " + money(up * q) + " (lucro " + money((up - uc) * q) + ")", Toast.LENGTH_SHORT).show();
                render();
            } catch (Throwable t) { fail(t); }
        }).setNegativeButton("Cancelar", null).show();
    }

    private void extraInvest() {
        LinearLayout box = column(); box.setPadding(dp(22), dp(8), dp(22), 0);
        box.addView(text("O que foi", 13, MUTED, false));
        final EditText what = new EditText(this); what.setHint("ex.: 7 amostras de perfume"); what.setSingleLine(true); box.addView(what);
        final EditText val = field(box, "Valor (R$)", "");
        final EditText day = field(box, "Dia (dia/mês)", shortDay(today()));
        day.setInputType(InputType.TYPE_CLASS_DATETIME | InputType.TYPE_DATETIME_VARIATION_DATE); day.setKeyListener(DigitsKeyListener.getInstance("0123456789/"));
        new AlertDialog.Builder(this).setTitle("Investimento").setView(box).setPositiveButton("Lançar", (d, w) -> {
            try {
                String wt = what.getText().toString().trim(); if (wt.isEmpty()) wt = "Investimento";
                long c = cents(val.getText().toString());
                new Extras(getFilesDir()).addInvest(dayFrom(day.getText().toString()), wt, c, System.currentTimeMillis());
                Toast.makeText(this, money(c) + " lançado", Toast.LENGTH_SHORT).show(); render();
            } catch (Throwable t) { fail(t); }
        }).setNegativeButton("Cancelar", null).show();
    }

    private void extraProducts() {
        final JSONArray p = new Extras(getFilesDir()).products();
        String[] names = new String[p.length() + 1];
        for (int i = 0; i < p.length(); i++) { JSONObject o = p.optJSONObject(i); names[i] = o.optString("name") + " • custo " + money(o.optLong("cost_cents")) + " • vende " + money(o.optLong("price_cents")); }
        names[p.length()] = "+ Novo produto";
        new AlertDialog.Builder(this).setTitle("Produtos e preços").setItems(names, (d, i) -> {
            JSONObject o = i < p.length() ? p.optJSONObject(i) : null;
            LinearLayout box = column(); box.setPadding(dp(22), dp(8), dp(22), 0);
            box.addView(text("Produto", 13, MUTED, false));
            final EditText nm = new EditText(this); nm.setSingleLine(true); nm.setText(o == null ? "" : o.optString("name")); box.addView(nm);
            final EditText co = field(box, "Custo de cada (R$)", o == null ? "" : reais(o.optLong("cost_cents")));
            final EditText pr = field(box, "Preço de venda (R$)", o == null ? "" : reais(o.optLong("price_cents")));
            AlertDialog.Builder b = new AlertDialog.Builder(this).setTitle(o == null ? "Novo produto" : "Editar produto").setView(box).setPositiveButton("Salvar", (d2, w2) -> {
                try {
                    String n = nm.getText().toString().trim(); if (n.isEmpty()) throw new IllegalArgumentException("Diga o nome do produto");
                    Extras x = new Extras(getFilesDir());
                    if (o != null && !n.equalsIgnoreCase(o.optString("name"))) x.removeProduct(o.optString("name"));
                    x.setProduct(n, cents(co.getText().toString().isEmpty() ? "0" : co.getText().toString()), cents(pr.getText().toString()));
                    Toast.makeText(this, "Salvo", Toast.LENGTH_SHORT).show(); render();
                } catch (Throwable t) { fail(t); }
            }).setNegativeButton("Cancelar", null);
            if (o != null) b.setNeutralButton("Apagar", (d2, w2) -> { try { new Extras(getFilesDir()).removeProduct(o.optString("name")); render(); } catch (Throwable t) { fail(t); } });
            b.show();
        }).setNegativeButton("Fechar", null).show();
    }

    // ---------- Ajustes ----------
    private void settings() {
        header("Ajustes", "Corrida Certa " + Diag.VERSION);
        content.addView(autoCard());
        LinearLayout up = card(); // 5.99
        up.addView(action(Updater.available(this) ? "Atualizar para a versão " + Updater.name(this) : "Procurar atualização", "Você está na versão " + Diag.VERSION + ". O app avisa sozinho quando sai versão nova.", () -> {
            if (Updater.available(this)) Updater.install(this);
            else Updater.procurar(this); // 5.240
        }));
        content.addView(up);
        section("Fases"); // 5.272
        LinearLayout fs = card(); fs.addView(text("Quanto o Rota e a 99 têm que pagar por km rodado para o app aceitar sozinho", 13, MUTED, false)); fs.addView(fasesRow());
        if (faseEdita == 0) fs.addView(action("Configurar as fases", "Escolhe a fase, monta os valores e salva.", () -> { faseEdita = Fases.atual(this); rascunho = Fases.valores(this, faseEdita); render(); }));
        else { fs.addView(divider()); LinearLayout ab = row(); for (int f = 1; f <= 3; f++) { final int x = f; TextView t = text("Montar fase " + f, 13, f == faseEdita ? ON : INK, true); t.setGravity(Gravity.CENTER); t.setPadding(dp(4), dp(10), dp(4), dp(10)); t.setBackground(round(f == faseEdita ? GOOD : SOFT, 12)); t.setOnClickListener(v -> { faseEdita = x; rascunho = Fases.valores(this, x); render(); }); LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(0, -2, 1); ap.setMargins(dp(3), 0, dp(3), 0); ab.addView(t, ap); } fs.addView(ab);
            fs.addView(faseCampo("Rota: aceitar a partir de", Negocia99.PREF_ROTA, 150)); fs.addView(faseCampo("99: aceitar a partir de", Negocia99.PREF_99, 150)); fs.addView(faseCampo("99: negociar oferta a partir de", Negocia99.PREF_DE99, 100)); fs.addView(faseCampo("Corrida abaixo de R$10 (e pagar o minuto)", Negocia99.PREF_CURTA, 150)); fs.addView(faseCampo("Uber: falar \"boa, aceita\" a partir de", UberReader.PREF_ALERTA_RATE, 120));
            LinearLayout sv = row(); sv.setPadding(0, dp(14), 0, 0); LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(0, -2, 1); sp.setMargins(dp(3), 0, dp(3), 0);
            sv.addView(bigButton("Salvar fase " + faseEdita, ACCENT, ON, () -> { rascunho.put(UberReader.PREF_AMARELO, rascunho.get(UberReader.PREF_ALERTA_RATE) * 8 / 10); Fases.salva(this, faseEdita, rascunho); Toast.makeText(this, "Fase " + faseEdita + " salva", Toast.LENGTH_SHORT).show(); faseEdita = 0; render(); }), sp);
            sv.addView(bigButton("Cancelar", SOFT, INK, () -> { faseEdita = 0; render(); }), new LinearLayout.LayoutParams(sp)); fs.addView(sv);
            fs.addView(action("Voltar a fase " + faseEdita + " para o padrão", "Depois toque em Salvar.", () -> { rascunho = Fases.padrao(faseEdita); render(); })); }
        fs.addView(text("Toque na fase e ela já vale. O que você mudar nos valores (Início, cartão da jornada) fica guardado na fase ligada. Vale para Rota, 99 e o aviso do Uber (no Uber quem aceita é você). inDrive não muda.", 12, MUTED, false)); content.addView(fs);
        section("Comando de voz");
        LinearLayout cv = card(); final boolean mic = Comando.permitido(this);
        cv.addView(action(mic ? "Testar um comando" : "Permitir o microfone", mic ? "Dirigindo: dois toques na bolinha e fala. Só ouve nessa hora." : "O Android pede uma vez. O app só ouve depois de dois toques na bolinha.", () -> { if (CopilotService.instance != null) Comando.fala(CopilotService.instance); else Comando.tela(this, mic); }));
        final boolean esc = Escuta.ligada(this);
        cv.addView(divider()); cv.addView(action("Escutar sem tocar: " + (esc ? "ligado" : "desligado"), esc ? "Fala \"comando\" antes: \"comando, aceitar corrida\", \"comando, recusar corrida\" (99 e Rota; no Uber e inDrive só recusar), \"comando, fase 2\". Agora: " + Escuta.estado + ". Toque para desligar." : "Fica escutando com a tela acesa e só age depois da palavra \"comando\". O microfone fica aberto quieto, sem barulho; quem espera a palavra é o próprio app, sem internet. Depois do \"comando\", ordens livres (mensagem, abrir, ir para) usam o Google uma vez. Toque para ligar.", () -> { if (!mic) { Comando.tela(this, false); return; } Store.prefs(this).edit().putBoolean(Escuta.PREF, !esc).apply(); if (CopilotService.instance != null) { if (esc) Escuta.pausa(); else Escuta.volta(CopilotService.instance, 300); } render(); }));
        cv.addView(divider()); final boolean ct = Zap.contatosOk(this), av = Avisos.ligado(this);
        cv.addView(action("WhatsApp: contatos " + (ct ? "liberados" : "falta liberar"), "Para \"mandar mensagem para\" alguém da agenda.", () -> { if (!ct) startActivity(new Intent(this, ComandoTela.class).putExtra("contatos", true)); }));
        cv.addView(action("WhatsApp: notificações " + (av ? "liberadas" : "falta liberar"), "Para ler e responder. O app só usa as do WhatsApp e não guarda as mensagens. Na lista, ligue Corrida Certa.", () -> { try { startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")); } catch (Throwable t) { fail(t); } }));
        final boolean zau = Comando.pref(this, Zap.PREF_AUDIO); cv.addView(action("Mensagem por voz vai como: " + (zau ? "áudio" : "texto"), zau ? "Grava a sua fala e manda o áudio. Não depende de entender as palavras. Toque para mandar texto." : "Escreve o que você falou. Se não entender, manda o áudio. Toque para mandar sempre o áudio.", () -> { Store.prefs(this).edit().putBoolean(Zap.PREF_AUDIO, !zau).apply(); render(); })); // 5.285
        final boolean zpg = Comando.pref(this, Zap.PREF_PERGUNTA); cv.addView(action("Perguntar antes de mandar mensagem: " + (zpg ? "ligado" : "desligado"), zpg ? "Sempre pergunta \"Mando?\" e espera o sim. Toque para desligar." : "Fala o que vai mandar e manda; diga \"não\" para parar. Se o nome não bater certinho, pergunta. Toque para ligar.", () -> { Store.prefs(this).edit().putBoolean(Zap.PREF_PERGUNTA, !zpg).apply(); render(); }));
        cv.addView(stepper("Altura da voz do app", true, Math.round(Voz.parte(this) * 100) + "%", Voz.PREF_ALTURA_ON, Voz.PREF_ALTURA, Voz.ALTURA, 10, 20, 100, false));
        { final boolean bx = Store.prefs(this).getBoolean(Leitor.PREF_BAIXA, false) && !Leitor.pronto(this); cv.addView(action("Entender a fala inteira: " + Leitor.estado(this), bx ? "Falta o português do reconhecimento de voz do celular. Toque para baixar (use o Wi-Fi)." : Leitor.pronto(this) ? "Diga tudo de uma vez: \"comando, mandar mensagem para a esposa, tô chegando\"." : "O app testa sozinho qual reconhecedor do celular funciona. Toque para testar de novo.", () -> { if (bx) { Leitor.baixa(this); Toast.makeText(this, "Baixando. O app testa sozinho depois", Toast.LENGTH_LONG).show(); } else { Store.prefs(this).edit().putInt(Leitor.PREF_N, 0).putLong(Leitor.PREF_EM, 0).apply(); Toast.makeText(this, "Testando em alguns segundos", Toast.LENGTH_LONG).show(); } render(); })); } // 5.286
        final java.util.Map<String, String> ape = Apelidos.todos(this); cv.addView(action("Quem é quem: " + (ape.isEmpty() ? "ensinar" : ape.size() + " apelidos"), ape.isEmpty() ? "Ex.: \"esposa\" é qual contato da agenda? Quem está aqui ele entende dentro da frase, na hora." : ape.toString().replaceAll("[{}]", "").replace("=", " = "), () -> { LinearLayout b = column(); b.setPadding(dp(22), dp(8), dp(22), 0); final EditText e = field(b, "Como você fala (ex.: esposa)", ""); e.setInputType(android.text.InputType.TYPE_CLASS_TEXT); new AlertDialog.Builder(this).setTitle("Quem é quem").setView(b).setPositiveButton("Escolher contato", (d, w) -> { apelidoNovo = Zap.chave(e.getText().toString()); if (apelidoNovo.isEmpty() || apelidoNovo.contains(" ")) { Toast.makeText(this, "Use uma palavra só", Toast.LENGTH_LONG).show(); return; } try { startActivityForResult(new Intent(Intent.ACTION_PICK, android.provider.ContactsContract.CommonDataKinds.Phone.CONTENT_URI), REQ_APELIDO); } catch (Throwable t) { fail(t); } }).setNegativeButton("Cancelar", null).show(); })); // 5.280
        cv.addView(text("• Cortar internet  • Religar internet\n• Fase 1, fase 2 ou fase 3\n• Abrir e o nome de qualquer aplicativo\n• Ler mensagem\n• Responder tô chegando\n• Fala para Fulano que...\n• Com a conversa aberta: escreve tô chegando\n• Mandar mensagem para Fulano dizendo...\n• Áudio para Fulano (ou responder com áudio)\n• Ligar ou desligar 99, Uber e Rota (ou \"todos\")\n• Ir para tal rua\n• Quanto fiz hoje\n• Gravar corrida  • Gravar vídeo  • Parar de gravar\n• Socorro", 15, INK, true)); content.addView(cv);
        socorroCard(); gravacaoCard(); // 5.277
        final boolean velhas = !Negocia99.reguaEnabled(this); // 5.277 (Eric, 31/12 08:13: "o que não faz mais sentido a gente pode tirar"): com as fases ligadas estas não mudam nada (Negocia99.applyRegua)
        section("99, Uber e Rota");
        LinearLayout n99 = card();
        final boolean on99 = Store.prefs(this).getBoolean("on_99", true);
        n99.addView(action(on99 ? "Leitura da 99: ligada" : "Leitura da 99: desligada", on99 ? "Lê as ofertas da 99 e guarda as corridas feitas (ganhos, km e negociações). Toque para desligar." : "Toque para ligar o semáforo e o registro das corridas da 99", () -> { Store.prefs(this).edit().putBoolean("on_99", !on99).apply(); render(); }));
        n99.addView(divider());
        final boolean neg99 = Store.prefs(this).getBoolean(Negocia99.PREF, false);
        n99.addView(action(neg99 ? "99 automático (aceita e negocia): ligado" : "99 automático (aceita e negocia): desligado", neg99 ? "Aceita sozinho o que paga as Regras da 99; na Negocia (tela da oferta ou Solicitações) pede o valor das regras. Bairros e mercados seguem o critério deles. Toque para desligar." : "Toque para o app aceitar e negociar sozinho na 99 seguindo as Regras da 99 (risco por sua conta)", () -> { Store.prefs(this).edit().putBoolean(Negocia99.PREF, !neg99).apply(); try { Trail.log(getFilesDir(), "painel", neg99 ? "99 PAUSADA pelo painel" : "99 ligada pelo painel"); BubbleFace.refresh(); } catch (Throwable ignored) { } render(); })); // 5.115: fica no diagnóstico
        Negocia99.load(this);
        n99.addView(divider());
        final boolean cross = Busy.enabled(this);
        final boolean b3 = Store.prefs(this).getBoolean(Negocia99.PREF_BARS, true); // 5.161
        final int pm = Store.prefs(this).getInt(Negocia99.PREF_PICO_MANHA, 200), pmNext = pm >= 260 ? 180 : pm + 20; // 5.163
        if (velhas) n99.addView(action("Pico da manhã (até 10h): " + String.format(new java.util.Locale("pt", "BR"), "R$%.2f", pm / 100.0) + "/km", "Rota e 99 no primeiro pico. Os outros picos seguem a régua do pico. Toque para " + String.format(new java.util.Locale("pt", "BR"), "R$%.2f", pmNext / 100.0) + "/km.", () -> { Store.prefs(this).edit().putInt(Negocia99.PREF_PICO_MANHA, pmNext).apply(); try { Negocia99.load(this); } catch (Throwable ignored) { } render(); }));
        n99.addView(divider());
        n99.addView(action(b3 ? "99: 3ª barrinha (sem lápis): ligado" : "99: 3ª barrinha (sem lápis): desligado", b3 ? "Dentro da regra aceita direto; com o passageiro a até 1 km tenta a 3ª barrinha. Abaixo da regra toca na 3ª barrinha se ela chegar na regra, senão X. Nunca o lápis. Toque para voltar ao jeito antigo." : "Toque para ligar", () -> { Store.prefs(this).edit().putBoolean(Negocia99.PREF_BARS, !b3).apply(); Negocia99.barsOn = !b3; render(); }));
        n99.addView(divider());
        final boolean ub = Uber.on(this); // 5.153
        n99.addView(action(ub ? "Uber automático: ligado" : "Uber automático: desligado", ub ? "Avisa a que paga a fase (quem aceita é você) e aperta o X na que não paga. Toque para desligar." : "Toque para ligar", () -> { Store.prefs(this).edit().putBoolean(Uber.PREF, !ub).apply(); render(); }));
        n99.addView(divider());
        final boolean uvz = Store.prefs(this).getBoolean(UberReader.PREF_VOZ, true); // 5.169
        { final boolean l28 = Alertas.lista280(this); // 5.170 (Eric, 09/12 21:48)
          n99.addView(action(l28 ? "Locais da lista: R$2,80/km, sem recusar pelo lugar" : "Locais da lista: regra antiga", l28 ? "Bairros, vilas, mercados, perigosos e destinos longe: aceita com R$2,80 por km rodado (busca + viagem) e R$10, de dia e de noite. Abaixo disso, recusa. Toque para voltar à regra antiga." : "Perigoso e bairro de noite vão direto pro X; destino longe pela regra de tempo e km. Toque para usar R$2,80/km em todos.", () -> { Store.prefs(this).edit().putBoolean(Alertas.PREF_280, !l28).apply(); try { Negocia99.load(this); } catch (Throwable ignored) { } render(); })); }
        n99.addView(action(uvz ? "Avisar corridão do Uber: ligado" : "Avisar corridão do Uber: desligado", uvz ? "Só fala as corridas grandes que pagam bem (o valor e o R$/km ficam no Início, em \"Corridão no Uber\"). O resto do Uber fica em silêncio. Toque para desligar." : "Toque para ligar", () -> { Store.prefs(this).edit().putBoolean(UberReader.PREF_VOZ, !uvz).apply(); render(); }));
        n99.addView(divider());
        final boolean cut = Bloqueio.enabled(this) && Bloqueio.permitted(this);
        if (cut) { LinearLayout cl = column(); cl.setPadding(0, dp(10), 0, dp(10)); // 5.178: sempre ligado, sem botão (desligou sem querer e continuou recebendo ofertas em corrida)
            cl.addView(text("Desligar o outro app na corrida: ligado (o botão fica no cartão da jornada)", 16, INK, true));
            cl.addView(text("Em corrida, os outros apps ficam sem internet até a corrida terminar. Para soltar antes, use Liberar apps na bolinha.", 13, MUTED, false)); n99.addView(cl); }
        else if (!Bloqueio.enabled(this)) { LinearLayout cl = column(); cl.setPadding(0, dp(10), 0, dp(10)); cl.addView(text("Desligar o outro app na corrida: desligado no botão do cartão da jornada", 16, INK, true)); n99.addView(cl); }
        else n99.addView(action("Desligar o outro app na corrida: falta a permissão", "Toque para dar a permissão de VPN (o Android pede uma vez). Sem ela, os outros apps continuam tocando em corrida.", this::askVpn));
        n99.addView(divider());
        LinearLayout one = column(); one.setPadding(0, dp(10), 0, dp(10)); // 5.149: sempre ligado, sem botão (desligou sem querer e aceitou duas corridas juntas)
        one.addView(text("Uma corrida por vez: sempre ligado", 16, INK, true));
        one.addView(text("Fazendo corrida (ou com pedido aberto) numa plataforma, a outra não aceita nem negocia sozinha. Só o encaixe chegando no destino passa.", 13, MUTED, false));
        n99.addView(one);
        n99.addView(divider()); // 5.159 (Eric, 09/12 05:57): bolinha menor e sem voz; o cartão "Dados da corrida" mostra o porquê
        { // 5.171 (Eric, 09/12 22:39): regulador de 10 a 40 (o BubbleFace.setSize antigo segue para Mini/Pequena/Média/Grande)
            LinearLayout sz = column(); sz.setPadding(0, dp(10), 0, dp(10)); final TextView st = text("Tamanho da bolinha: " + BubbleFace.level(this) + " (10 a 40)", 16, INK, true); sz.addView(st);
            android.widget.SeekBar sb = new android.widget.SeekBar(this); sb.setMax(BubbleFace.LEVEL_MAX - BubbleFace.LEVEL_MIN); sb.setProgress(BubbleFace.level(this) - BubbleFace.LEVEL_MIN);
            sb.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(android.widget.SeekBar s, int p, boolean u) { if (!u) return; BubbleFace.setLevel(Painel.this, BubbleFace.LEVEL_MIN + p); st.setText("Tamanho da bolinha: " + (BubbleFace.LEVEL_MIN + p) + " (10 a 40)"); }
                public void onStartTrackingTouch(android.widget.SeekBar s) { } public void onStopTrackingTouch(android.widget.SeekBar s) { } });
            sz.addView(sb); sz.addView(text("Arraste: muda a bolinha na hora. Também dá pra mudar no menu da bolinha.", 12, MUTED, false));
            n99.addView(sz);
        }
        n99.addView(divider());
        final boolean vz = Ultima.voiceOn(this);
        final boolean vzr = Voz.zera(this); n99.addView(action("Volume 0 depois de falar: " + (vzr ? "ligado" : "desligado"), vzr ? "Sobe só para o app falar e volta para 0. Zera também música e a voz do GPS. Toque para desligar." : "Volta para o volume que estava. Toque para ligar.", () -> { Store.prefs(this).edit().putBoolean(Voz.PREF_ZERO, !vzr).apply(); render(); })); // 5.270
        n99.addView(action(vz ? "Falar a corrida aceita: ligado" : "Falar a corrida aceita: desligado", vz ? "Fala só \"Aceitei uma corrida no 99\" (ou no Rota). Toque para desligar." : "Calada. Toque na bolinha → Dados da corrida para ver valor, destino e por que aceitou. Toque para ligar a voz.", () -> { Store.prefs(this).edit().putBoolean(Ultima.PREF_VOZ, !vz).apply(); render(); }));
        // 5.36: GPS (km do dia) separado do encaixe entre apps (antes o mesmo botão desligava os dois)
        n99.addView(divider());
        final boolean geo = Geo.enabled(this) && GeoService.permitted(this);
        n99.addView(action(geo ? "Localização (km do dia): ligada" : "Localização (km do dia): desligada", geo
                ? "O GPS soma os km rodados e eles entram sozinhos no histórico. Toque para desligar."
                : "Liga o GPS para os km do dia entrarem sozinhos no histórico. Toque para ligar.",
                () -> {
                    if (geo) { Store.prefs(this).edit().putBoolean("geo_on", false).apply(); GeoService.stop(this); render(); return; }
                    Store.prefs(this).edit().putBoolean("geo_on", true).apply();
                    if (GeoService.permitted(this)) { GeoService.ensure(this); render(); }
                    else requestPermissions(new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION, "android.permission.POST_NOTIFICATIONS"}, 7703);
                }));
        n99.addView(divider());
        final boolean enc = Geo.crossOn(this);
        n99.addView(action(enc ? "Encaixe entre apps: ligado" : "Encaixe entre apps: desligado", enc
                ? "Em corrida numa plataforma, a oferta da outra que embarca perto do destino segue as regras normais em vez de ir pro X. Precisa da localização. Toque para desligar."
                : "Em corrida numa plataforma, as ofertas da outra vão pro X (você encaixa à mão). Toque para ligar.",
                () -> { Store.prefs(this).edit().putBoolean("encaixe_apps_on", !enc).apply(); render(); }));
        final String paused = Busy.status(this);
        if (paused != null) { n99.addView(divider()); n99.addView(action("Liberar agora", paused + ". Toque para o automático voltar já (a próxima corrida pausa de novo).", () -> { Busy.release(this); Toast.makeText(this, "Automático liberado", Toast.LENGTH_SHORT).show(); render(); })); }
        content.addView(n99);
        section("Regras da 99");
        LinearLayout r99 = card();
        if (velhas) r99.addView(action("Regra por tempo", Tempo.on ? "Ligada: aceita se pagar " + Painel.money2(Tempo.rateCents) + "/min (busca + viagem) ou a regra do km, o que estiver mais perto; negocia a partir de " + Tempo.negTxt() + "; corrida mínima continua; bairro longe tem que passar no tempo e no km (R$1,90/km), até no pico. Vale na 99 e no Rota" : "Desligada (regra por km)", this::rulesTempo)); // 5.136
        { final boolean ng = Negocia99.neg99; r99.addView(action("Negociar na 99: " + (ng ? "ligado" : "desligado"), ng ? "Pede o valor da fase quando a oferta chega perto. Toque para só aceitar ou recusar." : "Só aceita ou recusa. Toque para ligar.", () -> { Store.prefs(this).edit().putBoolean(Negocia99.PREF_NEG99, !ng).apply(); Negocia99.load(this); render(); })); } // 5.277: estava junto do botão repetido do Início
        r99.addView(action("Corrida mínima", "99: " + money(Negocia99.minCents) + " • Rota 77: " + money(Rota77App.minimum(this)) + " (o app não aceita abaixo disso)", this::rulesMinFare));
        { android.content.SharedPreferences tp = Store.prefs(this); // 5.104
          r99.addView(action("Outros avisos por voz: " + (tp.getBoolean(Voz.PREF_ON, true) ? "ligados" : "desligados"), "99 pausada, olhar o 99, duas corridas ao mesmo tempo", () -> { tp.edit().putBoolean(Voz.PREF_ON, !tp.getBoolean(Voz.PREF_ON, true)).apply(); render(); }));
          if (velhas) r99.addView(action("Analisar em vez do X: " + (tp.getBoolean("n99_analisa", true) ? "ligado" : "desligado"), "Oferta abaixo da regra que paga a partir de R$" + cents(tp.getInt("n99_analisa_de", 150)) + "/km (e R$8+) fica na tela para você decidir; o X automático só no que é ruim de verdade", () -> { tp.edit().putBoolean("n99_analisa", !tp.getBoolean("n99_analisa", true)).apply(); Negocia99.load(this); render(); }));
          r99.addView(action("Perto ou em corrida: pedir a opção mais cara: " + (tp.getBoolean("n99_maior_perto", true) ? "ligado" : "desligado"), "Passageiro perto ou oferta no meio de outra corrida: toca sempre no botão de valor mais caro, nunca aceita no primeiro preço", () -> { tp.edit().putBoolean("n99_maior_perto", !tp.getBoolean("n99_maior_perto", true)).apply(); Negocia99.load(this); render(); })); }
        if (velhas) r99.addView(action("Horário de pico", Negocia99.picoOn ? (Negocia99.peakNow ? "AGORA É PICO: só a partir de R$" + cents(Negocia99.picoRateCents) + "/km e " + money(Negocia99.picoMinCents) : "Agora fora do pico: R$" + cents(Negocia99.foraRateCents) + "/km a partir de " + money(Negocia99.foraLongFareCents) + ", abaixo disso R$" + cents(Negocia99.foraShortRateCents) + "/km; mínima " + money(Negocia99.foraMinCents)) + " • picos " + Negocia99.picos.replace(",", ", ") : "Desligado", this::rulesPeak));
        if (velhas) r99.addView(action("Modo pagar o carro", Negocia99.carModeOn ? (Negocia99.carPaid ? "Carro pago: agora só a partir de R$" + cents(Negocia99.tardeRateCents) + "/km" : "Pagando o carro: aceita a partir de R$" + cents(Negocia99.payRateCents) + "/km e R$" + cents(Negocia99.manhaMinCents)) : "Desligado (usando os turnos)", this::rulesCarMode));
        if (velhas && !Negocia99.carModeOn) r99.addView(action("Turnos", Negocia99.turnosOn ? "Das " + Negocia99.MORNING_FROM + "h às " + Negocia99.turnoHora + "h aceita a partir de R$" + cents(Negocia99.manhaRateCents) + "/km e R$" + cents(Negocia99.manhaMinCents) + " • depois só a partir de R$" + cents(Negocia99.tardeRateCents) + "/km" + (Negocia99.morningNow ? " (agora: manhã)" : " (agora: tarde)") : "Desligado", this::rulesShifts));
        r99.addView(divider());
        if (velhas) r99.addView(action("Aceite automático", "Mínimo R$" + cents(Negocia99.minCents) + " • R$" + cents(Negocia99.rateCents) + "/km (R$" + cents(Negocia99.smallBelowCents) + "+) • R$" + cents(Negocia99.smallRateCents) + "/km (menores) • R$" + cents(Negocia99.nearRateCents) + "/km (busca até " + num(Negocia99.nearKm, 1) + " km)", this::rulesAccept));
        r99.addView(divider());
        r99.addView(action("Negociação", "Pede no máximo +" + Negocia99.maxRaisePct + "% • abaixo de R$" + cents(Negocia99.negFloorCents) + "/km vai pro X", this::rulesNegotiate));
        r99.addView(divider());
        if (velhas) r99.addView(action("Tempo parado (encaixe)", !Negocia99.encaixeOn ? "Desligado" : Negocia99.carModeOn ? "Em corrida: busca curta a partir de R$" + cents(Negocia99.encaixeRateCents) + "/km • parado não vale no modo pagar o carro" : "Parado " + Negocia99.encaixeIdleMin + "+ min: aceita a partir de R$" + cents(Negocia99.encaixeRateCents) + "/km", this::rulesIdle));
        content.addView(r99);
        section("Meu carro e meta");
        LinearLayout car = card();
        // 4.47: vários carros; o que está "Em uso" manda no semáforo, no aceite, na negociação e no lucro.
        java.util.List<CarPlan> cars = CarPlan.all(this);
        int active = CarPlan.activeIndex(this);
        if (cars.isEmpty()) {
            car.addView(action("Cadastrar meu carro e minha meta", "Diz o custo por km e de quanto a corrida precisa ser para bater a meta", () -> openCar(-1)));
        } else {
            for (int i = 0; i < cars.size(); i++) {
                final int idx = i; CarPlan k = cars.get(i); boolean on = i == active;
                if (i > 0) car.addView(divider());
                LinearLayout r = row();
                LinearLayout t = column();
                t.addView(text((k.name.isEmpty() ? "Carro " + (i + 1) : k.name) + (on ? "  • EM USO" : ""), 16, on ? GOOD : INK, true));
                t.addView(text(moneyOr(k.costPerKm()) + "/km de custo • verde a partir de " + moneyOr(k.greenCents() / 100.0) + "/km", 13, MUTED, false));
                r.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
                r.setPadding(0, dp(10), 0, dp(10));
                r.setOnClickListener(v -> carMenu(idx, on));
                car.addView(r);
            }
            car.addView(divider());
            car.addView(action("+ Adicionar outro carro", "Ex.: o carro de hoje e o elétrico que você pega depois", () -> openCar(-1)));
        }
        content.addView(car);
        section("Bairros e mercados (Rota 77 e 99)");
        LinearLayout al = card();
        al.addView(action("Critério", "Aceita sozinho com R$" + cents(Store.prefs(this).getInt("alertaMin", Alertas.DEFAULT_MIN_CENTS)) + " ou mais e R$" + cents(Store.prefs(this).getInt("alertaRate", Alertas.DEFAULT_RATE_CENTS)) + "/km; abaixo disso aperta o X", this::rulesPlaces));
        al.addView(divider());
        al.addView(action("Mercados", count(Alertas.MERCADOS), () -> names(Alertas.MERCADOS, "Mercados", "Um nome por linha. Ex.: Imec, STR, Desco")));
        al.addView(divider());
        al.addView(action("Bairros", count(Alertas.BAIRROS), () -> names(Alertas.BAIRROS, "Bairros", "Um nome por linha. Ex.: Conservas, Jardim do Cedro")));
        al.addView(divider());
        al.addView(action("Longe: volta pro centro a R$" + cents(VoltaCentro.voltaRateCents) + "/km", count(VoltaCentro.PREF_LONGE), () -> names(VoltaCentro.PREF_LONGE, "Bairros longe", "Estando num desses (embarque a até 4 km), corrida que volta pro centro é aceita a partir de R$" + cents(VoltaCentro.voltaRateCents) + "/km rodado. Um por linha. Cidade inteira: Estrela (cidade)")));
        al.addView(action("R$/km da volta pro centro", "Agora: a partir de R$" + cents(VoltaCentro.voltaRateCents) + "/km (busca + viagem)", () -> { // 5.103
            LinearLayout box = column(); box.setPadding(dp(22), dp(8), dp(22), 0);
            final EditText r = field(box, "A partir de (R$/km)", cents(VoltaCentro.voltaRateCents));
            new AlertDialog.Builder(this).setTitle("Volta pro centro").setView(box).setPositiveButton("Salvar", (d, w) -> {
                try { long v = Math.round(km(r.getText().toString()) * 100); if (v < 150 || v > 400) throw new IllegalArgumentException("Use entre 1,50 e 4,00");
                    Store.prefs(this).edit().putLong(VoltaCentro.PREF_RATE, v).apply(); VoltaCentro.voltaRateCents = v; render(); } catch (Throwable t) { fail(t); }
            }).setNegativeButton("Cancelar", null).show();
        }));
        al.addView(action("Destino longe: fora do pico a partir de R$" + cents(Store.prefs(this).getLong(VoltaCentro.PREF_LONGE_RATE, VoltaCentro.LONGE_RATE_CENTS)) + "/km",
                (Store.prefs(this).getBoolean(VoltaCentro.PREF_LONGE_ON, true) ? "Ligado" : "Desligado") + " • corrida que te leva para um bairro da lista de longe; a grande a R$1,50 não vale para esses destinos. No pico continua R$2,50.", () -> { // 5.100
            LinearLayout box = column(); box.setPadding(dp(22), dp(8), dp(22), 0);
            final android.widget.CheckBox on = new android.widget.CheckBox(this); on.setText("Ligado"); on.setChecked(Store.prefs(this).getBoolean(VoltaCentro.PREF_LONGE_ON, true)); box.addView(on);
            final EditText r = field(box, "A partir de (R$/km)", cents(Store.prefs(this).getLong(VoltaCentro.PREF_LONGE_RATE, VoltaCentro.LONGE_RATE_CENTS)));
            new AlertDialog.Builder(this).setTitle("Destino em bairro longe").setView(box).setPositiveButton("Salvar", (d, w) -> {
                try { long v = Math.round(km(r.getText().toString()) * 100); if (v < 150 || v > 400) throw new IllegalArgumentException("Use entre 1,50 e 4,00");
                    Store.prefs(this).edit().putBoolean(VoltaCentro.PREF_LONGE_ON, on.isChecked()).putLong(VoltaCentro.PREF_LONGE_RATE, v).apply(); render(); } catch (Throwable t) { fail(t); }
            }).setNegativeButton("Cancelar", null).show();
        }));
        al.addView(action("Parte central (destino da volta)", count(VoltaCentro.PREF_CENTRO), () -> names(VoltaCentro.PREF_CENTRO, "Parte central", "Destinos que contam como voltar pro centro. Um por linha (bairro ou avenida).")));
        al.addView(divider());
        al.addView(action("Locais perigosos (nunca aceita)", count(Alertas.PERIGOSOS), () -> names(Alertas.PERIGOSOS, "Locais perigosos", "Embarque ou destino nesses bairros vai direto pro X, sem negociar. Um por linha, com a cidade entre parênteses. Ex.: Restinga (Porto Alegre)")));
        al.addView(divider());
        final boolean block = Store.prefs(this).getBoolean("alertaBloqueia", true);
        al.addView(action(block ? "Usar o critério para a lista: ligado" : "Usar o critério para a lista: desligado", block ? "Bairro ou mercado da lista segue o Critério acima. Toque para desligar (aí eles seguem as regras normais)." : "Toque para bairros e mercados da lista seguirem o Critério acima", () -> { Store.prefs(this).edit().putBoolean("alertaBloqueia", !block).apply(); render(); }));
        content.addView(al);
        section("Ferramentas");
        LinearLayout c = card();
        c.addView(action("Diagnóstico", "Ver o que o app leu e enviar o resumo", () -> Diag.open(this)));
        c.addView(divider());
        c.addView(action("Custos do carro, horas e outros dias", "Aluguel, consumo, jornada e lançamentos antigos", () -> startActivity(new Intent(this, Rota77Dashboard.class))));
        c.addView(divider());
        c.addView(action("Acessibilidade", CopilotService.instance != null ? "Leitura de tela ligada" : "Leitura de tela desligada", this::openAccessibility));
        c.addView(divider());
        c.addView(action("Salvar cópia dos dados", "Corridas, negociações, ganhos, carro e ajustes num arquivo. Guarde no Drive ou mande pro seu e-mail.", this::backupSave));
        c.addView(divider());
        c.addView(action("Restaurar cópia", "Num celular novo (ou depois de reinstalar): traz de volta tudo de uma cópia salva", this::backupRestore));
        content.addView(c);
        LinearLayout info = card();
        info.addView(text("O app lê só o Rota 77. Ganhos da 99 e do Uber são lançados à mão em Início → Lançar hoje.", 13, MUTED, false));
        content.addView(info);
    }

    private String count(String key) { int n = Alertas.names(Store.prefs(this).getString(key, "")).size(); return n == 0 ? "Nenhum cadastrado" : n + " cadastrado(s)"; }

    private void names(final String key, String title, String hint) {
        LinearLayout box = column();
        box.setPadding(dp(22), dp(8), dp(22), 0);
        box.addView(text(hint, 13, MUTED, false));
        final EditText e = new EditText(this);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        e.setMinLines(5); e.setGravity(Gravity.TOP);
        e.setText(Store.prefs(this).getString(key, ""));
        box.addView(e);
        new AlertDialog.Builder(this).setTitle(title).setView(box)
            .setPositiveButton("Salvar", (d, w) -> { Store.prefs(this).edit().putString(key, e.getText().toString().trim()).apply(); render(); })
            .setNegativeButton("Cancelar", null).show();
    }

    /** 5.85 (Eric, 02/12): acumulado do período (semana, mês ou período escolhido) antes das barras por dia. */
    private void periodTotals(JSONObject s) {
        LinearLayout c = card();
        String title = "week".equals(mode) ? "Total da semana" : "month".equals(mode) ? "Total do mês" : "Total do período";
        c.addView(text(title + " • " + shortDay(s.optString("from")) + " a " + shortDay(s.optString("to")), 13, MUTED, true));
        long income = s.optLong("income_cents"), cost = s.optLong("cost_cents"), bal = s.optLong("balance_cents"); double km = s.optDouble("km", 0);
        c.addView(text(money(income), 32, INK, true));
        c.addView(text("Rota 77 " + money(s.optLong("rota_cents")) + "  •  99 " + money(s.optLong("other99_cents")), 13, MUTED, false));
        LinearLayout m = row(); m.setPadding(0, dp(12), 0, 0);
        m.addView(metric("km rodados", km > 0 ? num(km, 0) : "—", INK));
        m.addView(metric("R$ por km", km > 0 ? num(income / 100.0 / km, 2) : "—", INK));
        m.addView(metric("lucro", s.optInt("missing_km") > 0 && km <= 0 ? "—" : money(bal), bal >= 0 ? GOOD : BAD));
        c.addView(m);
        int days = s.optInt("days");
        c.addView(text("Custos " + money(cost) + " (carro, energia, comida e outros) • " + days + " dia(s)" + (days > 0 ? " • média " + money(income / days) + "/dia" : ""), 12, MUTED, false));
        content.addView(c);
        if ("month".equals(mode)) projection(s, income, bal, days);
    }

    /** 5.96 (Eric, 03/12): projeção do mês na média atual. */
    private void projection(JSONObject s, long income, long bal, int days) {
        try {
            String today = today(), from = s.optString("from"), to = s.optString("to");
            if (!(from.compareTo(today) <= 0 && to.compareTo(today) >= 0) || days <= 0) return;
            java.util.Calendar k = java.util.Calendar.getInstance();
            int dom = k.get(java.util.Calendar.DAY_OF_MONTH), len = k.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
            CarPlan plan = CarPlan.load(this);
            long goal = plan != null && plan.goalCents > 0 ? plan.goalCents : 400000;
            Projecao.Result r = Projecao.of(income, bal, days, dom, len, plan != null ? plan.daysPerWeek() : 0, goal);
            LinearLayout c = card();
            c.addView(text("Projeção do mês • se continuar nesta média", 13, MUTED, true));
            c.addView(text(money(r.incomeCents), 30, INK, true));
            LinearLayout m = row(); m.setPadding(0, dp(10), 0, 0);
            m.addView(metric("lucro no fim do mês", money(r.profitCents), r.profitCents >= goal ? GOOD : r.profitCents >= 0 ? INK : BAD));
            m.addView(metric("média por dia", money(r.perDayIncomeCents), INK));
            m.addView(metric("lucro por dia", money(r.perDayProfitCents), r.perDayProfitCents >= 0 ? GOOD : BAD));
            c.addView(m);
            c.addView(text("Conta: " + money(r.perDayIncomeCents) + " por dia × mais " + r.workDaysLeft + " dia(s) de trabalho até o dia " + len + " (" + r.daysLeft + " dias corridos), no ritmo de dias que você está trabalhando.", 12, MUTED, false));
            c.addView(text(r.needPerDayCents <= 0 ? "Meta de lucro de " + money(goal) + " batida ✓"
                    : "Para a meta de " + money(goal) + " de lucro: " + money(r.needPerDayCents) + " de lucro por dia de trabalho daqui pra frente" + (r.profitCents >= goal ? " (nesta média você chega)" : " (hoje você faz " + money(r.perDayProfitCents) + ")"), 13, r.profitCents >= goal ? GOOD : WARN, true));
            content.addView(c);
        } catch (Throwable ignored) { }
    }

    /** 4.80/4.81: barras por dia com o valor de cada dia; tocar numa barra mostra ganho, km e média do dia (Histórico e Finanças). */
    private void dayChart(JSONObject s) throws Exception {
        JSONArray rowsAll = s.optJSONArray("rows");
        final List<JSONObject> dayRows = new ArrayList<>();
        if (rowsAll != null) for (int i = 0; i < rowsAll.length(); i++) { JSONObject r = rowsAll.getJSONObject(i); if (r.has("day")) dayRows.add(r); }
        // 5.12: na semana o gráfico mostra sempre os 7 dias (segunda a domingo), mesmo os que ainda não tiveram corrida
        if ("week".equals(mode) && !dayRows.isEmpty()) {
            java.util.Map<String, JSONObject> byDay = new java.util.HashMap<>();
            for (JSONObject r : dayRows) byDay.put(r.optString("day"), r);
            String first = window()[0]; List<JSONObject> full = new ArrayList<>();
            String dd = first;
            for (int i = 0; i < 7; i++) { JSONObject r = byDay.get(dd); full.add(r != null ? r : new JSONObject().put("day", dd).put("income_cents", 0).put("empty", true)); dd = Rota77Finance.next(dd); }
            dayRows.clear(); dayRows.addAll(full);
        }
        if (!dayRows.isEmpty()) {
            LinearLayout c = card();
            c.addView(text("Ganhos por dia", 15, INK, true));
            c.addView(text("Rota 77 + 99 • toque numa barra para ver o dia", 12, MUTED, false));
            long[] values = new long[dayRows.size()]; String[] labels = new String[dayRows.size()];
            int sel = dayRows.size() - 1;
            for (int i = dayRows.size() - 1; i >= 0; i--) if (dayRows.get(i).optString("day").compareTo(today()) <= 0) { sel = i; break; }
            for (int i = 0; i < dayRows.size(); i++) {
                JSONObject r = dayRows.get(i); values[i] = r.optLong("income_cents"); String d = r.optString("day");
                labels[i] = dayRows.size() <= 8 ? weekday(d) + " " + d.substring(8, 10) : d.substring(8, 10);
                if (d.equals(selectedDay)) sel = i;
            }
            final LinearLayout detail = new LinearLayout(this); detail.setOrientation(LinearLayout.VERTICAL);
            final Bars bars = new Bars(this, values, labels);
            bars.selected = sel;
            bars.onPick = i -> { selectedDay = dayRows.get(i).optString("day"); dayDetail(detail, dayRows.get(i)); for (java.util.function.Consumer<String> l : new ArrayList<>(dayListeners)) l.accept(selectedDay); };
            c.addView(bars, new LinearLayout.LayoutParams(-1, dp(dayRows.size() <= 8 ? 190 : 160)));
            c.addView(detail);
            dayDetail(detail, dayRows.get(sel));
            content.addView(c);
        }
    }

    /** 4.89: tempo com passageiro, tempo parado entre corridas, pausas (carregar/almoço) e R$/hora real do dia. */
    private void dayTimelineCard(String day) {
        try {
            java.util.Calendar k = java.util.Calendar.getInstance();
            k.set(Integer.parseInt(day.substring(0, 4)), Integer.parseInt(day.substring(5, 7)) - 1, Integer.parseInt(day.substring(8, 10)), 0, 0, 0); k.set(java.util.Calendar.MILLISECOND, 0);
            DayTimeline.Day d = DayTimeline.build(Receipt99.merge(getFilesDir(), Rota77App.ledger(this).snapshotRecent(k.getTimeInMillis() - 36 * 3600_000L)), k.getTimeInMillis()); // 5.275: copiava os 2 MB do histórico e travava 3 s
            carPaidCard(d, k.getTimeInMillis());
            if (d.rides.isEmpty()) return;
            section("Seu tempo hoje");
            LinearLayout c = card();
            c.addView(line("Com passageiro", hm(d.busyMs), INK, true));
            c.addView(line("Parado esperando corrida", hm(d.idleMs), d.idleMs > d.busyMs ? BAD : INK, true));
            c.addView(line("Pausas (+45 min: carregar, almoço)", hm(d.pauseMs), MUTED, false));
            double ph = d.perHour();
            c.addView(line("R$/hora real (sem as pausas)", Double.isNaN(ph) ? "—" : money(Math.round(ph * 100)), Double.isNaN(ph) ? MUTED : ph >= 35 ? GOOD : ph >= 25 ? WARN : BAD, true));
            Negocia99.load(this);
            if (Negocia99.encaixeOn) c.addView(text(Negocia99.idleNow ? "Modo encaixe LIGADO: parado há " + Negocia99.encaixeIdleMin + "+ min, aceitando a partir de " + money(Negocia99.encaixeRateCents) + "/km" : "Modo encaixe: entra depois de " + Negocia99.encaixeIdleMin + " min parado (ou busca curta durante uma corrida)", 13, Negocia99.idleNow ? GOOD : MUTED, false));
            c.addView(divider());
            java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("HH:mm", BR);
            int shown = 0;
            for (int i = d.rides.size() - 1; i >= 0 && shown < 8; i--, shown++) {
                DayTimeline.Ride r = d.rides.get(i);
                String gap = "";
                for (long[] g : d.gaps) if (Math.abs(g[1] - Math.max(r.start, g[0])) < 1000 || g[1] == r.start) gap = " • parado antes " + hm(g[1] - g[0]);
                c.addView(text(f.format(new java.util.Date(r.start)) + "–" + f.format(new java.util.Date(r.end)) + "  " + ("99".equals(r.platform) ? "99" : "Rota") + " " + money(r.cents) + gap, 13, INK, false));
            }
            content.addView(c);
        } catch (Throwable ignored) { }
    }
    /** 5.09: mostra quando uma plataforma está pausada pela corrida da outra, com o botão para liberar na hora. */
    private void pauseCard() {
        try {
            String st = Busy.status(this);
            if (st == null) return;
            LinearLayout c = card(); c.setBackground(round(0xff2a1f0c, 22));
            LinearLayout r = row();
            LinearLayout col = column();
            col.addView(text("⏸ " + st, 15, WARN, true));
            col.addView(text("Volta sozinho quando a corrida terminar.", 12, MUTED, false));
            r.addView(col, new LinearLayout.LayoutParams(0, -2, 1));
            TextView b = text("Liberar agora", 13, ON, true); b.setBackground(round(WARN, 16)); b.setPadding(dp(12), dp(8), dp(12), dp(8));
            b.setOnClickListener(v -> { Busy.release(this); Toast.makeText(this, "Automático liberado nas duas plataformas", Toast.LENGTH_SHORT).show(); render(); });
            r.addView(b);
            c.addView(r);
            content.addView(c);
        } catch (Throwable ignored) { }
    }

    // ---------- 5.06: turno ----------
    private void startFixDialog() {
        LinearLayout box = column(); box.setPadding(dp(20), dp(8), dp(20), 0);
        box.addView(text("Hora em que você começou a trabalhar hoje (ex.: 05:12). O tempo online passa a contar dali.", 13, MUTED, false));
        final EditText h = field(box, "Começou às (HH:MM)", "");
        h.setInputType(android.text.InputType.TYPE_CLASS_DATETIME | android.text.InputType.TYPE_DATETIME_VARIATION_TIME);
        new android.app.AlertDialog.Builder(this).setTitle("Ajustar início do turno").setView(box)
            .setPositiveButton("Salvar", (dlg, w) -> {
                try {
                    java.util.regex.Matcher m = java.util.regex.Pattern.compile("^(\\d{1,2})[:h.,]?(\\d{2})$").matcher(h.getText().toString().trim());
                    if (!m.find()) throw new IllegalArgumentException();
                    int hh = Integer.parseInt(m.group(1)), mm = Integer.parseInt(m.group(2));
                    if (hh > 23 || mm > 59) throw new IllegalArgumentException();
                    java.util.Calendar cal = java.util.Calendar.getInstance(); cal.set(java.util.Calendar.HOUR_OF_DAY, hh); cal.set(java.util.Calendar.MINUTE, mm); cal.set(java.util.Calendar.SECOND, 0); cal.set(java.util.Calendar.MILLISECOND, 0);
                    long now = System.currentTimeMillis();
                    if (Online.setStart(getFilesDir(), cal.getTimeInMillis(), now)) { android.widget.Toast.makeText(this, "Turno contando desde " + m.group(1) + ":" + m.group(2), android.widget.Toast.LENGTH_SHORT).show(); render(); }
                    else android.widget.Toast.makeText(this, "Use uma hora de hoje, antes de agora, com o turno ligado", android.widget.Toast.LENGTH_LONG).show();
                } catch (Throwable t) { android.widget.Toast.makeText(this, "Digite a hora assim: 05:12", android.widget.Toast.LENGTH_LONG).show(); }
            }).setNegativeButton("Cancelar", null).show();
    }

    private void shiftCard() {
        try {
            WorkTime wt = new WorkTime(getFilesDir());
            long now = System.currentTimeMillis(); String day = today();
            boolean on = wt.running(now); long worked = wt.elapsed(day, now);
            JSONObject od = book().odometer(day);
            double st = od.optDouble("start", 0), en = od.optDouble("end", Double.NaN);
            LinearLayout c = card();
            LinearLayout r = row();
            LinearLayout col = column();
            long first = Online.firstRide(getFilesDir(), day);
            col.addView(text(on ? "Online • " + WorkTime.duration(worked) : worked > 0 ? "Turno parado • hoje " + WorkTime.duration(worked) : "Turno ainda não começou", 16, on ? GOOD : INK, true));
            String sub = st > 0 ? "Saiu com " + num(st, 0) + " km no painel" + (!Double.isNaN(en) && en > st ? " • rodou " + num(en - st, 0) + " km" : "")
                    : on && first > 0 ? "Ligou sozinho na corrida das " + new java.text.SimpleDateFormat("HH:mm", BR).format(new java.util.Date(first)) + " • toque em Terminar para pôr o km"
                    : on ? "Sem o km do início" : "Liga sozinho na primeira corrida aceita, ou toque em Começar";
            col.addView(text(sub, 12, MUTED, false));
            if (on) { // 5.29: turno que ligou tarde: corrige a hora do início
                TextView fix = text("Começou antes? Ajustar início ›", 12, ACCENT, true);
                fix.setPadding(0, dp(4), 0, dp(2)); fix.setOnClickListener(v -> startFixDialog()); col.addView(fix);
            }
            double gk = Geo.enabled(this) ? Geo.kmToday(this) : 0;
            if (gk >= 0.5) { // 5.46: depois de corrigir o hodômetro, conta a partir do número que você pôs
                double sug = st > 0 ? Geo.suggestOdometer(this, day, st, en, gk) : Double.NaN;
                col.addView(text(Double.isNaN(sug) ? "GPS: " + num(gk, 0) + " km rodados hoje" : "Agora: ~" + num(sug, 0).replace(".", "") + " no painel • " + num(sug - st, 0) + " km hoje", 12, ACCENT, true));
            }
            String av = Geo.avisoOdometro(this, day, lastOdometer(1, false), st, en); // 5.231
            if (!av.isEmpty()) { TextView w = text("⚠ " + av + " Toque para conferir ›", 12, WARN, true); w.setPadding(0, dp(4), 0, 0); w.setOnClickListener(v -> odometer(day)); col.addView(w); }
            r.addView(col, new LinearLayout.LayoutParams(0, -2, 1));
            TextView b = text(on ? "■ Terminar" : "▶ Começar", 14, ON, true);
            b.setBackground(round(on ? BAD : GOOD, 18)); b.setPadding(dp(14), dp(9), dp(14), dp(9));
            b.setOnClickListener(v -> shiftDialog(!on));
            r.addView(b);
            c.addView(r);
            // 5.07: online x trabalhando (corridas + 2,5 min por corrida para embarque e desembarque)
            DayTimeline.Day d = DayTimeline.build(Receipt99.merge(getFilesDir(), Rota77App.ledger(this).snapshotRecent(dayStart(day) - 36 * 3600_000L)), dayStart(day));
            if (worked > 0 && !d.rides.isEmpty()) {
                long work = Math.min(worked, Online.working(d)), wait = Math.max(0, worked - work);
                long income = d.incomeCents; try { income = Math.max(income, summary(day, day).optLong("income_cents")); } catch (Throwable ignored) { }
                c.addView(divider());
                LinearLayout m = row();
                m.addView(metric("online", hm(worked), INK));
                m.addView(metric("trabalhando", hm(work) + " • " + Math.round(100.0 * work / worked) + "%", GOOD));
                m.addView(metric("esperando", hm(wait), wait > work ? BAD : INK));
                c.addView(m);
                double onH = income / 100.0 / (worked / 3_600_000.0), wkH = work > 0 ? income / 100.0 / (work / 3_600_000.0) : Double.NaN;
                TextView t = text("R$/hora online " + money(Math.round(onH * 100)) + " • trabalhando " + (Double.isNaN(wkH) ? "—" : money(Math.round(wkH * 100))) + "  (" + d.rides.size() + " corridas, +2,5 min cada para embarque e desembarque)", 12, MUTED, false);
                t.setPadding(0, dp(8), 0, 0); c.addView(t);
            }
            if (on && d.lastEnd > 0 && now - d.lastEnd > 2 * 3_600_000L) { TextView t = text("Sem corrida há " + hm(now - d.lastEnd) + ". Já terminou? Toque em Terminar para o online não contar à toa.", 12, WARN, true); t.setPadding(0, dp(8), 0, 0); c.addView(t); }
            content.addView(c);
        } catch (Throwable ignored) { }
    }
    /** Último km de painel conhecido (hoje ou dias anteriores), para já vir preenchido. */
    private double lastOdometer() { return lastOdometer(0, true); }
    /** 5.231: from = quantos dias atrás começa; comGps soma o que o GPS andou depois da última anotação (antes repetia o número velho). */
    private double lastOdometer(int from, boolean comGps) {
        try {
            java.util.Calendar k = java.util.Calendar.getInstance(); k.add(java.util.Calendar.DATE, -from); Rota77Finance fb = book(); double depois = 0;
            for (int i = 0; i < 15; i++) {
                String d = Rota77Ledger.day(k.getTimeInMillis()); JSONObject od = fb.odometer(d);
                double e = od.optDouble("end", Double.NaN), st = od.optDouble("start", 0);
                if (st > 0) return comGps ? Geo.fimDoDia(this, d, st, e) + depois : Double.isNaN(e) ? st : e;
                if (comGps) depois += Geo.gpsDay(this, d);
                k.add(java.util.Calendar.DATE, -1);
            }
        } catch (Throwable ignored) { }
        return Double.NaN;
    }
    private void shiftDialog(final boolean starting) {
        final String day = today();
        LinearLayout box = column(); box.setPadding(dp(22), dp(8), dp(22), 0);
        box.addView(text(starting ? "O app marca a hora agora. Coloque o km que está no painel para ele calcular o R$ por km rodado de verdade (com os km vazios)." : "O app para o relógio. Coloque o km do painel agora para fechar os km rodados do dia.", 13, MUTED, false));
        double last = lastOdometer();
        try { JSONObject od0 = book().odometer(day); double st0 = od0.optDouble("start", 0), gk = Geo.enabled(this) ? Geo.kmToday(this) : 0; if (!starting && st0 > 0 && gk >= 1) last = Geo.suggestOdometer(this, day, st0, od0.optDouble("end", Double.NaN), gk); } catch (Throwable ignored) { }
        final EditText km = field(box, "Km no painel agora (pode deixar em branco)", Double.isNaN(last) ? "" : num(last, 0).replace(".", ""));
        new AlertDialog.Builder(this).setTitle(starting ? "Começar turno" : "Terminar turno").setView(box)
            .setPositiveButton(starting ? "Começar" : "Terminar", (d, w) -> {
                try {
                    long now = System.currentTimeMillis();
                    String t = km.getText().toString().trim();
                    String msg;
                    JSONObject od = book().odometer(day);
                    double st = od.optDouble("start", 0), en = od.optDouble("end", Double.NaN);
                    if (!t.isEmpty()) {
                        double k = km(t);
                        if (starting) {
                            if (st > 0) { if (k < st) throw new IllegalArgumentException("Esse km é menor que o do início do dia (" + num(st, 0) + ")"); book().odometer(day, st, Double.isNaN(en) ? Double.NaN : Math.max(en, k)); if (!Double.isNaN(en)) Geo.markOdometer(this, day); /* 5.231 */ }
                            else { book().odometer(day, k, Double.NaN); Geo.markStart(this, day); }
                        } else {
                            if (st > 0) { if (k < st) throw new IllegalArgumentException("Esse km é menor que o do início do dia (" + num(st, 0) + ")"); book().odometer(day, st, k); Geo.markOdometer(this, day); }
                            else throw new IllegalArgumentException("Hoje não tem o km do início. Coloque em Finanças → km rodados.");
                        }
                    }
                    WorkTime wt = new WorkTime(getFilesDir());
                    if (starting) { wt.start(now); msg = "Turno começou"; }
                    else { wt.pause(now); JSONObject o2 = book().odometer(day); double a0 = o2.optDouble("start", 0), b0 = o2.optDouble("end", Double.NaN); msg = "Turno terminado" + (a0 > 0 && !Double.isNaN(b0) ? " • " + num(b0 - a0, 0) + " km hoje" : ""); }
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                    render();
                } catch (Throwable e) { fail(e); }
            })
            .setNegativeButton("Cancelar", null).show();
    }

    // ---------- 5.06: melhores horários (Rota 77 + 99) ----------
    private LinearLayout hoursHolder; private String[] hoursWindow;
    private void fillHours(String day) {
        if (hoursHolder == null || hoursWindow == null) return;
        hoursHolder.removeAllViews();
        try {
            boolean single = hoursWindow[0].equals(hoursWindow[1]);
            if (day != null && (single || day.compareTo(hoursWindow[0]) < 0 || day.compareTo(hoursWindow[1]) > 0)) day = null;
            String from = day != null ? day : hoursWindow[0], to = day != null ? day : hoursWindow[1];
            JSONObject merged = Receipt99.merge(getFilesDir(), Rota77App.ledger(this).snapshot());
            List<DayTimeline.Day> days = new ArrayList<>();
            for (String d = from; d.compareTo(to) <= 0; d = Rota77Finance.next(d)) days.add(DayTimeline.build(merged, dayStart(d)));
            long[][] h = Insights.hours(days);
            double best = 0; long total = 0;
            for (long[] b : h) { total += b[1]; if (b[1] >= 20 * 60_000L) best = Math.max(best, b[0] / 100.0 / (b[1] / 3_600_000.0)); }
            if (total == 0) return;
            sectionInto(hoursHolder, "Melhores horários (Rota 77 + 99)");
            LinearLayout c = card();
            String scope = day != null || single ? weekday(from) + " " + shortDay(from) : periodName().substring(0, 1).toUpperCase(BR) + periodName().substring(1) + " " + shortDay(hoursWindow[0]) + " a " + shortDay(hoursWindow[1]);
            LinearLayout sr = row();
            sr.addView(text(scope, 14, INK, true), new LinearLayout.LayoutParams(0, -2, 1));
            if (day != null) { TextView back = text("ver " + ("month".equals(mode) ? "o mês" : "week".equals(mode) ? "a semana" : "o período") + " ›", 13, ACCENT, true); back.setOnClickListener(v -> fillHours(null)); sr.addView(back); }
            c.addView(sr);
            c.addView(text("Quanto você fez por hora em cada faixa (com passageiro + parado esperando; pausas de mais de 45 min não contam).", 12, MUTED, false));
            for (int i = 0; i < h.length; i++) {
                if (h[i][1] < 60_000L) continue;
                double ph = h[i][0] / 100.0 / (h[i][1] / 3_600_000.0);
                boolean top = h[i][1] >= 20 * 60_000L && Math.abs(ph - best) < 0.005;
                LinearLayout r = row(); r.setPadding(0, dp(10), 0, 0);
                LinearLayout col = column();
                col.addView(text(Insights.bandLabel(i), 15, INK, true));
                col.addView(text(h[i][2] + (h[i][2] == 1 ? " corrida" : " corridas") + " • " + money(h[i][0]) + " em " + hm(h[i][1]), 12, MUTED, false));
                r.addView(col, new LinearLayout.LayoutParams(0, -2, 1));
                TextView v = text(money(Math.round(ph * 100)) + "/h", 15, top ? ON : ph >= 35 ? GOOD : ph >= 25 ? WARN : BAD, true);
                if (top) { v.setBackground(round(GOOD, 12)); v.setPadding(dp(10), dp(4), dp(10), dp(4)); }
                r.addView(v);
                c.addView(r);
                LinearLayout bar = row();
                float f = best > 0 ? (float) Math.max(0, Math.min(1, ph / best)) : 0f;
                View fill = new View(this); fill.setBackground(round(top ? GOOD : ACCENT, 3));
                View rest = new View(this);
                bar.addView(fill, new LinearLayout.LayoutParams(0, dp(5), f)); bar.addView(rest, new LinearLayout.LayoutParams(0, dp(5), 1f - f));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(5)); lp.setMargins(0, dp(6), 0, 0);
                c.addView(bar, lp);
            }
            hoursHolder.addView(c);
        } catch (Throwable ignored) { }
    }

    // ---------- 5.06: resumo da semana ----------
    private void homeWeekCard() {
        try {
            java.util.Calendar k = java.util.Calendar.getInstance();
            int dow = k.get(java.util.Calendar.DAY_OF_WEEK);
            if (dow != java.util.Calendar.SUNDAY && dow != java.util.Calendar.MONDAY) return;
            String[] w = EarningsSummary.window("week", dow == java.util.Calendar.MONDAY ? Rota77Ledger.day(System.currentTimeMillis() - 86_400_000L) : today(), today());
            weekCompare(w[0], w[1], dow == java.util.Calendar.MONDAY ? "Sua semana passada" : "Sua semana");
        } catch (Throwable ignored) { }
    }
    /** Números de um período para comparar: {ganho, km (ou -1), R$/km*100 (ou -1), R$/h*100 (ou -1), corridas, ofertas, aceitas+negociadas aceitas, negociações, negociações aceitas}. */
    private long[] periodNumbers(String from, String to) throws Exception {
        JSONObject s = summary(from, to);
        long income = s.optLong("income_cents");
        boolean kmOk = s.optInt("missing_km") == 0 && s.optDouble("km", 0) > 0;
        double km = s.optDouble("km", 0);
        JSONObject merged = Receipt99.merge(getFilesDir(), Rota77App.ledger(this).snapshot());
        long work = 0, rideIncome = 0; int rides = 0;
        for (String d = from; d.compareTo(to) <= 0; d = Rota77Finance.next(d)) { DayTimeline.Day dd = DayTimeline.build(merged, dayStart(d)); work += dd.busyMs + dd.idleMs; rideIncome += dd.incomeCents; rides += dd.rides.size(); }
        long t0 = dayStart(from), t1 = dayEnd(to);
        List<OfferLog99.Entry> seen = OfferLog99.read(getFilesDir(), t0, t1);
        int acc = 0; for (OfferLog99.Entry e : seen) if (OfferLog99.ACEITOU.equals(e.out)) acc++;
        int nd = 0, nok = 0; JSONArray a = Receipt99.negs(getFilesDir());
        if (a != null) for (int i = 0; i < a.length(); i++) { JSONObject o = a.getJSONObject(i); long at = o.optLong("at"); if (at < t0 || at >= t1) continue; if ("aguardando".equals(o.optString("result"))) continue; nd++; if ("aceita".equals(o.optString("result"))) nok++; }
        return new long[]{income, kmOk ? Math.round(km) : -1, kmOk ? Math.round(income / km) : -1, work > 0 ? Math.round(rideIncome / (work / 3_600_000.0)) : -1, rides, seen.size(), acc, nd, nok};
    }
    private void weekCompare(String from, String to, String title) {
        try {
            java.util.Calendar k = java.util.Calendar.getInstance(); k.setTimeInMillis(dayStart(from)); k.add(java.util.Calendar.DATE, -7);
            String pf = Rota77Ledger.day(k.getTimeInMillis()); k.add(java.util.Calendar.DATE, 6); String pt = Rota77Ledger.day(k.getTimeInMillis());
            long[] a = periodNumbers(from, to), b = periodNumbers(pf, pt);
            if (a[0] == 0 && b[0] == 0) return;
            section(title);
            LinearLayout c = card();
            boolean partial = to.equals(today()) && java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_WEEK) != java.util.Calendar.SUNDAY;
            c.addView(text(shortDay(from) + " a " + shortDay(to) + (partial ? " (até hoje)" : "") + "  x  " + shortDay(pf) + " a " + shortDay(pt), 13, MUTED, false));
            View gap = new View(this); c.addView(gap, new LinearLayout.LayoutParams(-1, dp(6)));
            c.addView(compareRow("Ganhos", money(a[0]), a[0], b[0], true));
            c.addView(compareRow("Corridas", String.valueOf(a[4]), a[4], b[4], true));
            c.addView(compareRow("Km rodados", a[1] >= 0 ? a[1] + " km" : "faltam km", a[1], b[1], false));
            c.addView(compareRow("R$ por km rodado", a[2] >= 0 ? money(a[2]) : "—", a[2], b[2], true));
            c.addView(compareRow("R$ por hora", a[3] >= 0 ? money(a[3]) : "—", a[3], b[3], true));
            if (a[5] > 0 || b[5] > 0) c.addView(compareRow("Aceite sozinho (99)", a[5] > 0 ? pct((int) a[6], (int) a[5]) + " de " + a[5] : "—", a[5] > 0 ? 1000 * a[6] / a[5] : -1, b[5] > 0 ? 1000 * b[6] / b[5] : -1, true));
            if (a[7] > 0 || b[7] > 0) c.addView(compareRow("Negociação aceita", a[7] > 0 ? a[8] + " de " + a[7] + " (" + pct((int) a[8], (int) a[7]) + ")" : "—", a[7] > 0 ? 1000 * a[8] / a[7] : -1, b[7] > 0 ? 1000 * b[8] / b[7] : -1, true));
            if (partial) { TextView t = text("A semana ainda não acabou: compare com cuidado.", 12, MUTED, false); t.setPadding(0, dp(6), 0, 0); c.addView(t); }
            content.addView(c);
        } catch (Throwable ignored) { }
    }
    private LinearLayout compareRow(String label, String value, long now, long before, boolean higherIsBetter) {
        LinearLayout r = row(); r.setPadding(0, dp(6), 0, dp(2));
        r.addView(text(label, 14, MUTED, false), new LinearLayout.LayoutParams(0, -2, 1));
        r.addView(text(value, 15, INK, true));
        String delta = ""; int color = MUTED;
        if (now >= 0 && before > 0) {
            long d = Math.round(100.0 * (now - before) / before);
            delta = d == 0 ? "  =" : (d > 0 ? "  ▲ +" : "  ▼ ") + d + "%";
            color = d == 0 || !higherIsBetter ? MUTED : (d > 0 ? GOOD : BAD);
        }
        TextView t = text(delta, 13, color, true); t.setMinWidth(dp(72)); t.setGravity(Gravity.END);
        r.addView(t);
        return r;
    }

    // ---------- 5.06: cópia de segurança ----------
    private static final int REQ_BACKUP = 7701, REQ_RESTORE = 7702, REQ_VPN = 7703;
    /** 5.150: pede a permissão de VPN do Android (uma vez) para cortar a internet do outro app durante a corrida. */
    private void askVpn() { try { Intent i = android.net.VpnService.prepare(this); if (i == null) { Store.prefs(this).edit().putBoolean(Bloqueio.PREF, true).apply(); render(); } else startActivityForResult(i, REQ_VPN); } catch (Throwable t) { fail(t); } }
    private void backupSave() {
        try {
            Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT); i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("application/zip");
            i.putExtra(Intent.EXTRA_TITLE, "corrida-certa-" + today() + ".zip");
            startActivityForResult(i, REQ_BACKUP);
        } catch (Throwable t) { fail(t); }
    }
    private void backupRestore() {
        new AlertDialog.Builder(this).setTitle("Restaurar cópia")
            .setMessage("Os dados da cópia vão substituir os deste celular (corridas, negociações, ganhos, carro e ajustes). Depois feche e abra o app.")
            .setPositiveButton("Escolher arquivo", (d, w) -> {
                try { Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT); i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("*/*"); startActivityForResult(i, REQ_RESTORE); } catch (Throwable t) { fail(t); }
            })
            .setNegativeButton("Cancelar", null).show();
    }
    @Override public void onRequestPermissionsResult(int req, String[] perms, int[] res) {
        super.onRequestPermissionsResult(req, perms, res);
        if (req == REQ_CAM || req == REQ_MIC || req == REQ_SMS) { boolean ok = res.length > 0 && res[0] == android.content.pm.PackageManager.PERMISSION_GRANTED; if (ok && req == REQ_CAM) Store.prefs(this).edit().putBoolean(Filme.PREF, true).apply(); // 5.281: permitiu, já liga
            Toast.makeText(this, !ok ? "Sem a permissão não funciona. Dá para liberar nas configurações do Android, no aplicativo Corrida Certa." : req == REQ_CAM ? "Vídeo ligado" : req == REQ_MIC ? "Microfone liberado. Toque de novo para ligar." : "SMS liberado", Toast.LENGTH_LONG).show(); render(); return; }
        if (req != 7703) return;
        if (GeoService.permitted(this)) { GeoService.ensure(this); Toast.makeText(this, "Localização ligada", Toast.LENGTH_SHORT).show(); }
        else { Store.prefs(this).edit().putBoolean("geo_on", false).apply(); Toast.makeText(this, "Sem a permissão de localização o encaixe entre apps fica desligado", Toast.LENGTH_LONG).show(); }
        render();
    }
    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_VPN) { if (res == RESULT_OK) Store.prefs(this).edit().putBoolean(Bloqueio.PREF, true).apply(); render(); return; }
        if (req == REQ_APELIDO) { if (res == RESULT_OK && data != null && data.getData() != null) try (android.database.Cursor q = getContentResolver().query(data.getData(), new String[]{"display_name"}, null, null, null)) { if (q != null && q.moveToFirst()) Apelidos.guarda(this, apelidoNovo, q.getString(0)); } catch (Throwable t) { fail(t); } render(); return; } // 5.280
        if (req == REQ_SOS) { if (res == RESULT_OK && data != null && data.getData() != null) try (android.database.Cursor q = getContentResolver().query(data.getData(), new String[]{"display_name", "data1"}, null, null, null)) { if (q != null && q.moveToFirst()) { String f = Socorro.numero(q.getString(1)); if (f == null) Toast.makeText(this, "Esse número não serve. Escolha um celular com DDD.", Toast.LENGTH_LONG).show(); else { List<String[]> l = Socorro.contatos(this); l.add(new String[]{String.valueOf(q.getString(0)), f}); Store.prefs(this).edit().putString(Socorro.PREF_QUEM, Socorro.guarda(l)).apply(); } } } catch (Throwable t) { fail(t); } render(); return; } // 5.277
        if (res != RESULT_OK || data == null || data.getData() == null || (req != REQ_BACKUP && req != REQ_RESTORE)) return;
        final android.net.Uri uri = data.getData();
        final android.os.Handler ui = new android.os.Handler(android.os.Looper.getMainLooper());
        new Thread(() -> {
            String msg; boolean restored = false;
            try {
                if (req == REQ_BACKUP) { try (java.io.OutputStream o = getContentResolver().openOutputStream(uri, "w")) { int n = Backup.export(this, o); msg = "Cópia salva (" + n + " arquivos)"; } }
                else { try (java.io.InputStream in = getContentResolver().openInputStream(uri)) { int n = Backup.restore(this, in); msg = "Cópia restaurada (" + n + " arquivos)."; restored = true; } }
            } catch (Throwable t) { msg = (req == REQ_BACKUP ? "Não consegui salvar a cópia: " : "Não consegui restaurar: ") + t.getMessage(); }
            final String m = msg; final boolean done = restored;
            ui.post(() -> {
                try {
                    if (!done) { Toast.makeText(this, m, Toast.LENGTH_LONG).show(); render(); return; }
                    // o serviço da leitura guarda dados na memória: o app fecha para carregar a cópia e não gravar por cima dela
                    new AlertDialog.Builder(this).setTitle("Cópia restaurada").setMessage(m + " O app vai fechar para carregar os dados. Abra de novo em seguida (a leitura de tela volta sozinha).")
                        .setCancelable(false).setPositiveButton("OK", (d, w) -> { finishAffinity(); android.os.Process.killProcess(android.os.Process.myPid()); }).show();
                } catch (Throwable ignored) { }
            });
        }).start();
    }

    /** 4.99: quanto do carro do dia já foi pago com as corridas (diária do carro em uso) e a que horas fechou. */
    private void carPaidCard(DayTimeline.Day d, long dayStart) {
        try {
            if (System.currentTimeMillis() - dayStart >= 86_400_000L || System.currentTimeMillis() < dayStart) return; // só hoje
            CarPlan car = CarPlan.load(this);
            if (car == null || car.costCents <= 0) return;
            long rent = "dia".equals(car.period) ? car.costCents : "semana".equals(car.period) ? Math.round(car.costCents / 7.0) : Math.round(car.costCents / 30.0);
            if (rent <= 0) return;
            // 5.06: duas etapas: carro pago e depois a meta do dia (carro, energia, comida e o lucro do mês ÷ dias de "Meu carro")
            double dg = car.dailyGoal();
            long goal = Double.isNaN(dg) ? -1 : Math.round(dg * 100);
            if (goal <= rent) goal = -1;
            long sum = 0, paidAt = 0, goalAt = 0;
            for (DayTimeline.Ride r : d.rides) { sum += r.cents; if (paidAt == 0 && sum >= rent) paidAt = r.end; if (goal > 0 && goalAt == 0 && sum >= goal) goalAt = r.end; }
            // 5.14: o total do dia vem do mesmo lugar que "Ganhos de hoje" (inclui totais corrigidos à mão); as horas vêm das corridas
            try { long total = summary(today(), today()).optLong("income_cents"); if (total > sum) sum = total; } catch (Throwable ignored) { }
            if (paidAt == 0 && sum >= rent) paidAt = -1; if (goal > 0 && goalAt == 0 && sum >= goal) goalAt = -1;
            java.text.SimpleDateFormat hf = new java.text.SimpleDateFormat("HH:mm", BR);
            LinearLayout c = card();
            boolean paid = paidAt != 0, hit = goalAt != 0;
            c.addView(line(hit ? (goalAt > 0 ? "Meta batida às " + hf.format(new java.util.Date(goalAt)) : "Meta batida") : paid ? (paidAt > 0 ? "Carro pago às " + hf.format(new java.util.Date(paidAt)) : "Carro pago") : "Carro de hoje",
                    hit || paid && goal > 0 ? money(sum) + " de " + money(goal) : money(Math.min(sum, rent)) + " de " + money(rent), hit ? GOOD : paid ? GOOD : INK, true));
            try { // 5.31: o que o modo pagar o carro está fazendo agora
                Negocia99.load(this);
                if (Negocia99.carModeOn) c.addView(text(Negocia99.carPaid ? "Carro e energia pagos (" + money(Negocia99.carCostCents) + "): agora só aceita a partir de R$" + cents(Negocia99.tardeRateCents) + "/km"
                        : "Pagando o carro: " + money(Math.min(Negocia99.carIncomeCents, Negocia99.carCostCents)) + " de " + money(Negocia99.carCostCents) + " (aluguel + energia) • aceita a partir de R$" + cents(Negocia99.payRateCents) + "/km e R$" + cents(Negocia99.manhaMinCents), 12, Negocia99.carPaid ? GOOD : MUTED, true));
            } catch (Throwable ignored) { }
            // barra: até o carro (amarelo/verde) e depois até a meta (azul)
            long full = goal > 0 ? goal : rent;
            LinearLayout bar = row(); bar.setBackground(round(0x22888888, 5)); bar.setClipToOutline(true);
            float fCar = Math.min(sum, rent) / (float) full, fGoal = goal > 0 ? Math.max(0, Math.min(sum, goal) - rent) / (float) full : 0f;
            View vCar = new View(this); vCar.setBackgroundColor(paid ? GOOD : WARN);
            View vGoal = new View(this); vGoal.setBackgroundColor(hit ? GOOD : ACCENT);
            View rest = new View(this);
            bar.addView(vCar, new LinearLayout.LayoutParams(0, dp(10), fCar));
            if (fGoal > 0) bar.addView(vGoal, new LinearLayout.LayoutParams(0, dp(10), fGoal));
            bar.addView(rest, new LinearLayout.LayoutParams(0, dp(10), Math.max(0f, 1f - fCar - fGoal)));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(10)); lp.setMargins(0, dp(6), 0, dp(6));
            c.addView(bar, lp);
            String note = !paid ? "Faltam " + money(rent - sum) + " para pagar o carro." + (goal > 0 ? " Meta do dia: " + money(goal) + "." : "")
                    : goal > 0 && !hit ? "Carro pago. Faltam " + money(goal - sum) + " para a meta do dia." : hit ? "Meta do dia batida: daqui pra frente é extra (" + money(sum - goal) + " a mais)." : "Daqui pra frente é lucro: " + money(sum - rent) + " (sem contar energia).";
            c.addView(text(note, 13, MUTED, false));
            if (goal > 0) c.addView(text("Meta do dia = aluguel, energia, comida e o lucro do mês de \"Meu carro\" dividido pelos dias.", 11, MUTED, false));
            Negocia99.load(this);
            if (Negocia99.turnosOn) c.addView(text(Negocia99.morningNow ? "Turno da manhã (das 5h às " + Negocia99.turnoHora + "h): aceitando a partir de " + money(Negocia99.manhaRateCents) + "/km" : "Turno da tarde/noite: só a partir de " + money(Negocia99.tardeRateCents) + "/km", 13, MUTED, false));
            content.addView(c);
        } catch (Throwable ignored) { }
    }
    private static String hm(long ms) { long m = Math.round(ms / 60000.0); return m >= 60 ? (m / 60) + "h" + String.format(BR, "%02d", m % 60) : m + " min"; }

    /** 4.94: todas as negociações da 99 no período: oferta, km, quanto pediu (+%), se o passageiro aceitou e quanto pagou. */
    /** 5.03: faixas de aumento pedido na negociação (em %). */
    static final int[][] NEG_BANDS = {{0, 20}, {21, 30}, {31, 40}, {41, 10000}};
    static int negBand(long offer, long asked) {
        long pct = Math.round(100.0 * asked / Math.max(1, offer) - 100);
        for (int i = 0; i < NEG_BANDS.length; i++) if (pct <= NEG_BANDS[i][1]) return i;
        return NEG_BANDS.length - 1;
    }
    private static final java.util.Set<Integer> negOpen = new java.util.HashSet<>();

    /** 5.04: ofertas abaixo do valor mínimo: quantas chegaram, quantas o app negociou e quantas o passageiro aceitou, por faixa de valor. */
    private void smallBlock(LinearLayout c, List<JSONObject> negs, List<OfferLog99.Entry> seen, long now) {
        Negocia99.load(this);
        long min = Negocia99.minCents;
        long[][] bands = {{min - 100, min}, {min - 200, min - 100}, {min - 300, min - 200}, {0, min - 300}};
        int[] got = new int[bands.length], neg = new int[bands.length], ok = new int[bands.length], xs = new int[bands.length];
        int gotAll = 0, negAll = 0, okAll = 0, xAll = 0;
        for (OfferLog99.Entry e : seen) { long off = e.offer; if (off >= min) continue; gotAll++; boolean isX = OfferLog99.X.equals(e.out); if (isX) xAll++; for (int i = 0; i < bands.length; i++) if (off >= bands[i][0] && off < bands[i][1]) { got[i]++; if (isX) xs[i]++; break; } }
        for (JSONObject o : negs) {
            long off = o.optLong("offer"); if (off <= 0 || off >= min) continue;
            if ("aguardando".equals(o.optString("result")) && now - o.optLong("at") < 900000) continue;
            boolean yes = "aceita".equals(o.optString("result"));
            negAll++; if (yes) okAll++;
            for (int i = 0; i < bands.length; i++) if (off >= bands[i][0] && off < bands[i][1]) { neg[i]++; if (yes) ok[i]++; break; }
        }
        if (gotAll == 0 && negAll == 0) return;
        c.addView(divider());
        c.addView(text("Ofertas abaixo do mínimo (" + money(min) + ")", 15, INK, true));
        TextView sub = text("O app pede pelo menos " + money(min) + ". Aqui você vê se compensa baixar o mínimo.", 12, MUTED, false); sub.setPadding(0, dp(2), 0, dp(10));
        c.addView(sub);
        LinearLayout m = row();
        m.addView(metric("chegaram", gotAll > 0 ? String.valueOf(gotAll) : "—", INK));
        m.addView(metric("X direto", gotAll > 0 ? String.valueOf(xAll) : "—", INK));
        m.addView(metric("negociadas", String.valueOf(negAll), INK));
        m.addView(metric("aceitas", okAll + (negAll > 0 ? " • " + Math.round(100.0 * okAll / negAll) + "%" : ""), okAll > 0 ? GOOD : INK));
        c.addView(m);
        for (int i = 0; i < bands.length; i++) {
            if (got[i] == 0 && neg[i] == 0) continue;
            String label = i == bands.length - 1 ? "Abaixo de " + money(bands[i][1]) : money(bands[i][0]) + " a " + money(bands[i][1] - 1);
            LinearLayout r = row(); r.setPadding(0, dp(10), 0, 0);
            LinearLayout col = column();
            col.addView(text(label, 14, INK, true));
            col.addView(text((got[i] > 0 ? got[i] + " chegaram • " + xs[i] + " X • " : "") + neg[i] + " negociadas • " + ok[i] + (ok[i] == 1 ? " aceita" : " aceitas"), 12, MUTED, false));
            r.addView(col, new LinearLayout.LayoutParams(0, -2, 1));
            int pct = neg[i] > 0 ? (int) Math.round(100.0 * ok[i] / neg[i]) : -1;
            TextView badge = text(pct >= 0 ? pct + "%" : "—", 13, pct < 0 ? MUTED : ON, true);
            badge.setBackground(round(pct < 0 ? LINE : pct >= 30 ? GOOD : pct >= 10 ? WARN : BAD, 12)); badge.setPadding(dp(10), dp(4), dp(10), dp(4));
            r.addView(badge);
            c.addView(r);
        }
        if (gotAll == 0) { TextView t = text("A contagem das ofertas que chegaram começa a partir da versão 5.05.", 12, MUTED, false); t.setPadding(0, dp(8), 0, 0); c.addView(t); }
    }

    /** 4.94/5.03: negociações da 99 no período, separadas por faixa de aumento; cada faixa abre a lista das corridas. */
    /** 5.05: o cartão de negociações segue o período escolhido (Hoje/Semana/Mês) e o dia tocado no gráfico. */
    private LinearLayout negHolder; private String[] negWindow;
    private static long dayStart(String day) {
        java.util.Calendar k = java.util.Calendar.getInstance(); k.clear();
        k.set(Integer.parseInt(day.substring(0, 4)), Integer.parseInt(day.substring(5, 7)) - 1, Integer.parseInt(day.substring(8, 10)), 0, 0, 0);
        return k.getTimeInMillis();
    }
    private static long dayEnd(String day) { return dayStart(Rota77Finance.next(day)); }
    private void fillNeg(String day) {
        if (negHolder == null || negWindow == null) return;
        negHolder.removeAllViews();
        boolean single = negWindow[0].equals(negWindow[1]);
        if (day != null && (single || day.compareTo(negWindow[0]) < 0 || day.compareTo(negWindow[1]) > 0)) day = null;
        String name = periodName();
        String scope = day != null || single ? weekday(day != null ? day : negWindow[0]) + " " + shortDay(day != null ? day : negWindow[0]) + ((day != null ? day : negWindow[0]).equals(today()) ? " (hoje)" : "")
                : name.substring(0, 1).toUpperCase(BR) + name.substring(1) + " " + shortDay(negWindow[0]) + " a " + shortDay(negWindow[1]);
        long from = dayStart(day != null ? day : negWindow[0]), to = dayEnd(day != null ? day : negWindow[1]);
        List<OfferLog99.Entry> seen = OfferLog99.read(getFilesDir(), from, to);
        List<JSONObject> negs = new ArrayList<>();
        try { JSONArray a = Receipt99.negs(getFilesDir()); if (a != null) for (int i = 0; i < a.length(); i++) { JSONObject o = a.getJSONObject(i); long at = o.optLong("at"); if (at >= from && at < to) negs.add(o); } } catch (Throwable ignored) { }
        funnelCard(negHolder, seen, negs, from, to, scope, day != null);
        negCard(negHolder, negs, seen, scope, day != null);
    }

    /** Cabeçalho comum: o período (ou o dia tocado) e o atalho para voltar ao período todo. */
    private void scopeHeader(LinearLayout c, String scope, boolean dayPicked) {
        LinearLayout sr = row();
        sr.addView(text(scope, 14, INK, true), new LinearLayout.LayoutParams(0, -2, 1));
        if (dayPicked) { TextView back = text("ver " + ("month".equals(mode) ? "o mês" : "week".equals(mode) ? "a semana" : "o período") + " ›", 13, ACCENT, true); back.setPadding(dp(8), dp(4), 0, dp(4)); back.setOnClickListener(v -> fillNeg(null)); sr.addView(back); }
        c.addView(sr);
        if (!dayPicked && !negWindow[0].equals(negWindow[1])) { TextView tip = text("Toque numa barra do gráfico para ver só aquele dia.", 12, MUTED, false); tip.setPadding(0, dp(2), 0, 0); c.addView(tip); }
        View gap = new View(this); c.addView(gap, new LinearLayout.LayoutParams(-1, dp(10)));
    }
    private void sectionInto(LinearLayout into, String title) { into.addView(sectionView(title)); }
    private static String pct(int part, int all) { return all > 0 ? Math.round(100.0 * part / all) + "%" : "—"; }

    /** 5.06: sugestões tiradas dos últimos 30 dias (limite de % da negociação e valor mínimo), com botão para aplicar. */
    private void suggestions(LinearLayout c) {
        try {
            long now = System.currentTimeMillis(), from = now - 30L * 86_400_000L;
            Negocia99.load(this);
            JSONArray a = Receipt99.negs(getFilesDir());
            List<Integer> raises = new ArrayList<>(); List<Boolean> oks = new ArrayList<>();
            int justNeg = 0, justOk = 0; long min = Negocia99.minCents;
            if (a != null) for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i); long at = o.optLong("at");
                if (at < from || ("aguardando".equals(o.optString("result")) && now - at < 900000)) continue;
                long off = o.optLong("offer"), ask = o.optLong("asked"); if (off <= 0 || ask <= off) continue;
                boolean ok = "aceita".equals(o.optString("result"));
                raises.add((int) Math.round(100.0 * ask / off - 100)); oks.add(ok);
                if (off >= min - 100 && off < min) { justNeg++; if (ok) justOk++; }
            }
            int justArrived = 0;
            for (OfferLog99.Entry e : OfferLog99.read(getFilesDir(), from, now + 1)) if (e.offer >= min - 100 && e.offer < min) justArrived++;
            int[] r = new int[raises.size()]; boolean[] k = new boolean[raises.size()];
            for (int i = 0; i < r.length; i++) { r[i] = raises.get(i); k[i] = oks.get(i); }
            int[] sr = Insights.suggestRaise(r, k);
            long sm = Insights.suggestMin(min, justArrived, justNeg, justOk);
            boolean raiseTip = sr != null && sr[0] != Negocia99.maxRaisePct;
            if (!raiseTip && sm < 0) return;
            LinearLayout box = column(); box.setBackground(round(ACCENT_SOFT, 14)); box.setPadding(dp(14), dp(12), dp(14), dp(12));
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2); bp.setMargins(0, dp(12), 0, 0);
            box.addView(text("💡 Sugestão (últimos 30 dias)", 14, ACCENT, true));
            if (raiseTip) {
                final int pctTo = sr[0];
                box.addView(text("Pedindo até +" + pctTo + "% o passageiro aceitou " + sr[1] + " de " + sr[2] + ". É o limite que mais deu dinheiro a mais por negociação. Hoje está em +" + Negocia99.maxRaisePct + "%.", 13, INK, false));
                TextView ap = text("Mudar para +" + pctTo + "%", 13, ON, true); ap.setBackground(round(ACCENT, 14)); ap.setPadding(dp(12), dp(6), dp(12), dp(6));
                ap.setOnClickListener(v -> { Store.prefs(this).edit().putInt("n99_max_raise", Math.max(5, pctTo)).apply(); Negocia99.load(this); Toast.makeText(this, "Negociação: no máximo +" + pctTo + "%", Toast.LENGTH_SHORT).show(); render(); });
                LinearLayout.LayoutParams ab = new LinearLayout.LayoutParams(-2, -2); ab.setMargins(0, dp(8), 0, dp(4)); box.addView(ap, ab);
            }
            if (sm > 0) {
                final long to = sm;
                box.addView(text("Chegaram " + justArrived + " ofertas de " + money(min - 100) + " a " + money(min - 1) + " e só " + justOk + " de " + justNeg + " aceitaram pagar " + money(min) + ". Com o mínimo em " + money(to) + " o app aceitaria essas direto (se pagarem o R$/km).", 13, INK, false));
                TextView ap = text("Baixar o mínimo para " + money(to), 13, ON, true); ap.setBackground(round(ACCENT, 14)); ap.setPadding(dp(12), dp(6), dp(12), dp(6));
                ap.setOnClickListener(v -> { Store.prefs(this).edit().putInt("n99_min", (int) to).apply(); Negocia99.load(this); Toast.makeText(this, "Valor mínimo: " + money(to), Toast.LENGTH_SHORT).show(); render(); });
                LinearLayout.LayoutParams ab = new LinearLayout.LayoutParams(-2, -2); ab.setMargins(0, dp(8), 0, 0); box.addView(ap, ab);
            }
            c.addView(box, bp);
        } catch (Throwable ignored) { }
    }

    /** 5.05: de todas as ofertas da 99 que chegaram, quantas o app aceitou, negociou (e quantas o passageiro aceitou), quantas foram pro X e quantas ficaram para você. */
    private void funnelCard(LinearLayout into, List<OfferLog99.Entry> seen, List<JSONObject> negs, long from, long to, String scope, boolean dayPicked) {
        try {
            sectionInto(into, "Ofertas que chegaram");
            LinearLayout c = card();
            scopeHeader(c, scope, dayPicked);
            int all = seen.size(), acc = 0, neg = 0, x = 0, none = 0;
            for (OfferLog99.Entry e : seen) { if (OfferLog99.ACEITOU.equals(e.out)) acc++; else if (OfferLog99.NEGOCIOU.equals(e.out)) neg++; else if (OfferLog99.X.equals(e.out)) x++; else none++; }
            long now = System.currentTimeMillis(); int negDone = 0, negOk = 0;
            for (JSONObject o : negs) { if ("aguardando".equals(o.optString("result")) && now - o.optLong("at") < 900000) continue; negDone++; if ("aceita".equals(o.optString("result"))) negOk++; }
            TextView big = all > 0 ? text(all + (all == 1 ? " oferta da 99" : " ofertas da 99"), 20, INK, true) : text("Nenhuma oferta da 99 contada", 15, MUTED, true);
            c.addView(big);
            if (all > 0) {
                // barra com a divisão das ofertas
                LinearLayout bar = row();
                int[] parts = {acc, neg, x, none}; int[] colors = {GOOD, ACCENT, BAD, 0xff4b4b52};
                for (int i = 0; i < parts.length; i++) if (parts[i] > 0) { View v = new View(this); v.setBackgroundColor(colors[i]); bar.addView(v, new LinearLayout.LayoutParams(0, dp(12), parts[i])); }
                bar.setBackground(round(LINE, 6)); bar.setClipToOutline(true);
                LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, dp(12)); bp.setMargins(0, dp(10), 0, dp(8));
                c.addView(bar, bp);
                c.addView(funnelRow(GOOD, "Aceitou sozinho", acc, all, null));
                c.addView(funnelRow(ACCENT, "Negociou", neg, all, negDone > 0 ? "passageiro aceitou " + negOk + " de " + negDone + " (" + pct(negOk, negDone) + ")" : null));
                c.addView(funnelRow(BAD, "Apertou o X direto", x, all, "sem negociar"));
                c.addView(funnelRow(0xff4b4b52, "Ficou para você / sumiu", none, all, "fora das regras sem X, ou saiu da tela antes"));
            } else {
                TextView t = text("A contagem de todas as ofertas começa na versão 5.05, com o 99 automático ligado." + (negDone > 0 ? " Negociações deste período: " + negDone + ", aceitas " + negOk + "." : ""), 13, MUTED, false); t.setPadding(0, dp(4), 0, 0);
                c.addView(t);
            }
            rotaLine(c, from, to);
            into.addView(c);
        } catch (Throwable ignored) { }
    }
    private LinearLayout funnelRow(int color, String label, int n, int all, String sub) {
        LinearLayout r = row(); r.setPadding(0, dp(6), 0, dp(2)); r.setGravity(Gravity.TOP);
        TextView dot = text("●", 14, color, true); dot.setPadding(0, 0, dp(10), 0); r.addView(dot);
        LinearLayout col = column();
        col.addView(text(label, 15, INK, true));
        if (sub != null) col.addView(text(sub, 12, MUTED, false));
        r.addView(col, new LinearLayout.LayoutParams(0, -2, 1));
        r.addView(text(n + "  •  " + pct(n, all), 15, INK, true));
        return r;
    }
    /** Rota 77 no mesmo período: ofertas lidas, aceitas e as que ficaram para você. */
    private void rotaLine(LinearLayout c, long from, long to) {
        try {
            JSONArray a = Rota77App.ledger(this).snapshot().optJSONArray("offers"); if (a == null) return;
            int n = 0, acc = 0, man = 0;
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i); long at = o.optLong("first_seen");
                if (at < from || at >= to || o.has("manual_import_source")) continue;
                n++;
                String st = o.optString("state");
                if (o.has("confirmed_at") || st.startsWith("conclu") || "finalizada".equals(st) || "aceita".equals(st)) acc++; else if ("manual".equals(st)) man++;
            }
            if (n == 0) return;
            c.addView(divider());
            c.addView(line("Rota 77", n + (n == 1 ? " oferta" : " ofertas") + " • " + acc + " aceitas (" + pct(acc, n) + ")", INK, false));
            if (man > 0) c.addView(text(man + " ficaram para você (abaixo da regra ou com alerta)", 12, MUTED, false));
        } catch (Throwable ignored) { }
    }

    private void negCard(LinearLayout into, List<JSONObject> list, List<OfferLog99.Entry> seen, String scope, boolean dayPicked) {
        try {
            sectionInto(into, "Negociações da 99");
            LinearLayout c = card();
            scopeHeader(c, scope, dayPicked);
            if (list.isEmpty() && seen.isEmpty()) { c.addView(text("Nenhuma negociação neste " + (dayPicked || negWindow[0].equals(negWindow[1]) ? "dia." : periodName() + "."), 14, MUTED, false)); into.addView(c); return; }
            long now = System.currentTimeMillis();
            int acc = 0, done = 0; double raiseAcc = 0;
            int[] bandDone = new int[NEG_BANDS.length], bandAcc = new int[NEG_BANDS.length];
            List<List<JSONObject>> bandList = new ArrayList<>();
            for (int i = 0; i < NEG_BANDS.length; i++) bandList.add(new ArrayList<>());
            for (int i = list.size() - 1; i >= 0; i--) {
                JSONObject o = list.get(i);
                int band = negBand(o.optLong("offer"), o.optLong("asked"));
                bandList.get(band).add(o);
                boolean waiting = "aguardando".equals(o.optString("result")) && now - o.optLong("at") < 900000;
                if (waiting) continue; done++; bandDone[band]++;
                if ("aceita".equals(o.optString("result"))) { acc++; bandAcc[band]++; raiseAcc += o.optLong("asked") / (double) Math.max(1, o.optLong("offer")) - 1; }
            }
            LinearLayout m = row();
            m.addView(metric("pedidos", String.valueOf(done), INK));
            m.addView(metric("aceitas", acc + (done > 0 ? " • " + Math.round(100.0 * acc / done) + "%" : ""), acc > 0 ? GOOD : INK));
            m.addView(metric("aumento aceito", acc > 0 ? "+" + Math.round(100 * raiseAcc / acc) + "%" : "—", INK));
            c.addView(m);
            if (!dayPicked) suggestions(c);
            TextView hint = text("Por quanto você pediu a mais. Toque numa faixa para ver as corridas.", 12, MUTED, false); hint.setPadding(0, dp(12), 0, dp(4));
            c.addView(hint);
            java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("dd/MM HH:mm", BR);
            for (int i = 0; i < NEG_BANDS.length; i++) {
                final int band = i;
                List<JSONObject> items = bandList.get(i);
                int n = bandDone[i], ok = bandAcc[i];
                int pct = n > 0 ? (int) Math.round(100.0 * ok / n) : 0;
                int color = n == 0 ? MUTED : pct >= 30 ? GOOD : pct >= 10 ? WARN : BAD;
                String label = i == 0 ? "Até +20%" : i == NEG_BANDS.length - 1 ? "+" + NEG_BANDS[i][0] + "% ou mais" : "+" + NEG_BANDS[i][0] + " a " + NEG_BANDS[i][1] + "%";

                LinearLayout block = column();
                block.setBackground(round(BG, 14));
                block.setPadding(dp(14), dp(12), dp(14), dp(12));
                LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2); bp.setMargins(0, dp(6), 0, 0);
                LinearLayout head = row();
                LinearLayout left = column();
                left.addView(text(label, 15, INK, true));
                left.addView(text(items.isEmpty() ? "nenhum pedido" : items.size() + (items.size() == 1 ? " corrida" : " corridas") + " • " + ok + (ok == 1 ? " aceita" : " aceitas"), 12, MUTED, false));
                head.addView(left, new LinearLayout.LayoutParams(0, -2, 1));
                TextView badge = text(n > 0 ? pct + "%" : "—", 14, n == 0 ? MUTED : ON, true);
                badge.setBackground(round(n == 0 ? LINE : color, 12)); badge.setPadding(dp(10), dp(4), dp(10), dp(4));
                head.addView(badge);
                final TextView arrow = text(negOpen.contains(band) ? "  ▾" : "  ›", 16, MUTED, true);
                if (!items.isEmpty()) head.addView(arrow);
                block.addView(head);
                // barra da taxa de aceite
                LinearLayout bar = row();
                float fr = n > 0 ? ok / (float) n : 0f;
                View fill = new View(this); fill.setBackground(round(color, 3));
                View rest = new View(this); rest.setBackground(round(LINE, 3));
                bar.addView(fill, new LinearLayout.LayoutParams(0, dp(6), fr));
                bar.addView(rest, new LinearLayout.LayoutParams(0, dp(6), 1f - fr));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(6)); lp.setMargins(0, dp(8), 0, 0);
                block.addView(bar, lp);
                // corridas da faixa (abre e fecha)
                final LinearLayout rides = column();
                rides.setVisibility(negOpen.contains(band) ? View.VISIBLE : View.GONE);
                for (JSONObject o : items) {
                    long off = o.optLong("offer"), ask = o.optLong("asked"); double km = o.optDouble("km", -1), pk = o.optDouble("pickup", -1);
                    String res = o.optString("result");
                    boolean waiting = "aguardando".equals(res) && now - o.optLong("at") < 900000;
                    boolean yes = "aceita".equals(res);
                    LinearLayout r = row(); r.setPadding(0, dp(10), 0, 0); r.setGravity(Gravity.TOP);
                    TextView mk = text(yes ? "✔" : waiting ? "…" : "✘", 14, yes ? GOOD : waiting ? MUTED : BAD, true); mk.setPadding(0, 0, dp(10), 0);
                    r.addView(mk);
                    LinearLayout col = column();
                    col.addView(text(f.format(new java.util.Date(o.optLong("at"))) + (km > 0 ? " • " + num(km, 1) + " km" + (pk >= 0 ? " (busca " + num(pk, 1) + ")" : "") : ""), 12, MUTED, false));
                    col.addView(text(money(off) + (km > 0 ? " (" + num(off / 100.0 / km, 2) + "/km)" : "") + "  →  " + money(ask) + (km > 0 ? " (" + num(ask / 100.0 / km, 2) + "/km)" : "") + "  +" + Math.round(100.0 * ask / Math.max(1, off) - 100) + "%", 13, INK, yes));
                    if (o.has("paid_cents")) col.addView(text("recebeu " + money(o.optLong("paid_cents")), 12, GOOD, true));
                    r.addView(col, new LinearLayout.LayoutParams(0, -2, 1));
                    rides.addView(r);
                }
                block.addView(rides);
                if (!items.isEmpty()) block.setOnClickListener(v -> {
                    boolean open = rides.getVisibility() != View.VISIBLE;
                    rides.setVisibility(open ? View.VISIBLE : View.GONE);
                    arrow.setText(open ? "  ▾" : "  ›");
                    if (open) negOpen.add(band); else negOpen.remove(band);
                });
                c.addView(block, bp);
            }
            smallBlock(c, list, seen, now);
            into.addView(c);
        } catch (Throwable ignored) { }
    }

    private static String selectedDay = "";
    private static String weekday(String day) {
        try { String[] n = {"dom", "seg", "ter", "qua", "qui", "sex", "sáb"}; java.util.Calendar k = java.util.Calendar.getInstance(); k.clear(); k.set(Integer.parseInt(day.substring(0, 4)), Integer.parseInt(day.substring(5, 7)) - 1, Integer.parseInt(day.substring(8, 10))); return n[k.get(java.util.Calendar.DAY_OF_WEEK) - 1]; } catch (Exception e) { return ""; }
    }
    /** Detalhe do dia tocado: ganho, km rodados, média R$/km, custos e lucro. */
    /** 5.12: detalhe do dia tocado no gráfico, organizado em blocos (ganhos, km e lucro, tempo). */
    private void dayDetail(LinearLayout box, JSONObject r) {
        box.removeAllViews();
        String d = r.optString("day");
        box.addView(divider());
        // título + corrigir
        LinearLayout head = row();
        head.addView(text(weekday(d).substring(0, 1).toUpperCase(BR) + weekday(d).substring(1) + " " + shortDay(d) + (d.equals(today()) ? " • hoje" : ""), 16, INK, true), new LinearLayout.LayoutParams(0, -2, 1));
        boolean future = d.compareTo(today()) > 0;
        if (!future) {
            TextView fix = text("✎ Corrigir", 13, ACCENT, true); fix.setBackground(round(ACCENT_SOFT, 14)); fix.setPadding(dp(12), dp(6), dp(12), dp(6));
            fix.setOnClickListener(v -> fixDay(d, r)); head.addView(fix);
        }
        box.addView(head);
        if (future || r.optBoolean("empty")) {
            TextView t = text(future ? "Esse dia ainda não chegou." : "Sem corridas neste dia.", 14, MUTED, false); t.setPadding(0, dp(8), 0, dp(4)); box.addView(t);
            return;
        }
        long income = r.optLong("income_cents"), rota = r.optLong("rota_cents"), n99 = r.optLong("other99_cents"), uber = r.optLong("uber_cents"), cost = r.optLong("cost_cents"), bal = r.optLong("balance_cents");
        double km = r.optDouble("km", 0); boolean known = r.optBoolean("km_known") && km > 0;
        // ganhos
        TextView lab = text("Ganhou", 12, MUTED, false); lab.setPadding(0, dp(10), 0, 0); box.addView(lab);
        box.addView(text(money(income), 26, INK, true));
        LinearLayout pills = row(); pills.setPadding(0, dp(6), 0, 0);
        if (rota > 0 || n99 == 0) pills.addView(pill("Rota 77  " + money(rota)));
        if (n99 > 0) pills.addView(pill("99  " + money(n99)));
        if (uber > 0) pills.addView(pill("Uber  " + money(uber)));
        box.addView(pills);
        // km, R$/km e lucro
        LinearLayout m1 = row(); m1.setPadding(0, dp(12), 0, 0);
        m1.addView(metric(r.optBoolean("km_gps") ? "km (GPS)" : "km rodados", known ? num(km, 0) : "—", INK));
        m1.addView(metric("R$ por km", known ? num(income / 100.0 / km, 2) : "—", INK));
        m1.addView(metric("lucro", known ? money(bal) : "—", !known ? MUTED : bal >= 0 ? GOOD : BAD));
        box.addView(m1);
        TextView sub = text(known ? "Custos do dia " + money(cost) + " (carro, energia, comida e outros)" : "Sem os km do dia: toque em Corrigir para pôr os km e ver o lucro.", 12, MUTED, false);
        sub.setPadding(dp(4), dp(6), 0, 0); box.addView(sub);
        // tempo
        try {
            DayTimeline.Day dd = DayTimeline.build(Receipt99.merge(getFilesDir(), Rota77App.ledger(this).snapshotRecent(dayStart(d) - 36 * 3600_000L)), dayStart(d));
            if (!dd.rides.isEmpty()) {
                long on = new WorkTime(getFilesDir()).elapsed(d, System.currentTimeMillis()); boolean est = on <= 0;
                if (est) on = Math.max(0, dd.lastEnd - dd.firstStart);
                long work = on > 0 ? Math.min(on, Online.working(dd)) : Online.working(dd);
                LinearLayout m2 = row(); m2.setPadding(0, dp(10), 0, 0);
                m2.addView(metric(est ? "online (estimado)" : "online", on > 0 ? hm(on) : "—", INK));
                m2.addView(metric("trabalhando", hm(work) + (on > 0 ? " • " + Math.round(100.0 * work / on) + "%" : ""), GOOD));
                m2.addView(metric(dd.rides.size() == 1 ? "corrida" : "corridas", String.valueOf(dd.rides.size()), INK));
                box.addView(m2);
                if (est) { TextView e = text("Online estimado da 1ª à última corrida (sem turno marcado nesse dia).", 11, MUTED, false); e.setPadding(dp(4), dp(6), 0, 0); box.addView(e); }
            }
        } catch (Throwable ignored) { }
    }
    private TextView pill(String label) {
        TextView t = text(label, 13, INK, true);
        t.setBackground(round(SOFT, 12)); t.setPadding(dp(10), dp(5), dp(10), dp(5));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2); p.setMargins(0, 0, dp(6), 0); t.setLayoutParams(p);
        return t;
    }

    private void fixDay(final String day, JSONObject r) {
        LinearLayout box = column(); box.setPadding(dp(22), dp(8), dp(22), 0);
        box.addView(text("Coloque os valores certos de " + shortDay(day) + ". Eles substituem o que o app contou nesse dia.", 13, MUTED, false));
        final EditText rota = field(box, "Total do Rota 77 (R$)", RotaTotal.money(r.optLong("rota_cents")));
        final EditText n99 = field(box, "Total da 99 (R$) — o de \"Seus ganhos\"", RotaTotal.money(r.optLong("other99_cents")));
        double km0 = r.optDouble("km", 0);
        final EditText km = field(box, "Km rodados no dia (odômetro fim − início)", r.optBoolean("km_known") && km0 > 0 ? num(km0, 0) : "");
        new AlertDialog.Builder(this).setTitle("Corrigir " + weekday(day) + " " + shortDay(day)).setView(box)
            .setPositiveButton("Salvar", (dd, w) -> {
                try {
                    long ro = RotaTotal.cents(rota.getText().toString()), nn = RotaTotal.cents(n99.getText().toString());
                    String kt = km.getText().toString().trim().replace(',', '.');
                    if (ro < 0 || nn < 0) throw new IllegalArgumentException("Valor inválido");
                    if (kt.isEmpty()) throw new IllegalArgumentException("Coloque os km rodados no dia");
                    double k = Double.parseDouble(kt);
                    JSONObject e = book().entry(day);
                    long now = System.currentTimeMillis();
                    new Receipt99(getFilesDir()).dailyTotal(day, nn, now);
                    try { Rota77App.ledger(this).dailyTotal(day, ro, now, "corrigido pelo motorista"); } catch (Throwable ignored) { }
                    book().record(day, ro, nn, e.optLong("other_income_cents"), k, e.optLong("extra_cents"));
                    Toast.makeText(this, "Dia " + shortDay(day) + " corrigido", Toast.LENGTH_SHORT).show();
                    render();
                } catch (Throwable t) { fail(t); }
            })
            .setNegativeButton("Cancelar", null).show();
    }

    /** Gráfico de barras (um valor por dia); 4.80: valor em cima de cada barra e toque para ver o dia. */
    static final class Bars extends View {
        private final long[] values; private final String[] labels; private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        int selected = -1; java.util.function.IntConsumer onPick;
        Bars(Context c, long[] values, String[] labels) { super(c); this.values = values; this.labels = labels; setClickable(true); }
        @Override public boolean onTouchEvent(android.view.MotionEvent e) {
            if (e.getAction() == android.view.MotionEvent.ACTION_UP && values.length > 0) {
                int i = (int) Math.max(0, Math.min(values.length - 1, Math.floor(e.getX() / (getWidth() / (float) values.length))));
                selected = i; invalidate(); if (onPick != null) onPick.accept(i); performClick();
            }
            return true;
        }
        @Override public boolean performClick() { return super.performClick(); }
        @Override protected void onDraw(Canvas canvas) {
            float d = getResources().getDisplayMetrics().density, w = getWidth(), h = getHeight(), base = h - 20 * d, top = 18 * d;
            long max = 1; int bestIndex = 0;
            for (int i = 0; i < values.length; i++) if (values[i] > max) { max = values[i]; bestIndex = i; }
            float slot = w / values.length, bar = Math.min(slot * 0.56f, 34 * d);
            paint.setTextAlign(Paint.Align.CENTER);
            for (int i = 0; i < values.length; i++) {
                float cx = slot * i + slot / 2, height = Math.max(3 * d, (base - top) * values[i] / (float) max);
                paint.setColor(i == selected ? ACCENT : i == bestIndex && values[i] > 0 ? GOOD : 0xff3a3833);
                canvas.drawRoundRect(new RectF(cx - bar / 2, base - height, cx + bar / 2, base), 6 * d, 6 * d, paint);
                paint.setColor(MUTED); paint.setTextSize(11 * d);
                canvas.drawText(labels[i], cx, h - 4 * d, paint);
                if (values.length <= 8 && values[i] > 0) { paint.setColor(INK); paint.setTextSize(12 * d); paint.setFakeBoldText(true); canvas.drawText(String.valueOf(Math.round(values[i] / 100.0)), cx, base - height - 4 * d, paint); paint.setFakeBoldText(false); }
            }
        }
    }
}
