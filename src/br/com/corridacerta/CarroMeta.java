package br.com.corridacerta;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Locale;

/**
 * 4.40: tela "Meu carro e meta", em 3 passos e um resultado (modelo do app de referência do motorista):
 * 1 custos fixos, 2 combustível, 3 metas; resultado com custo por km, R$/km mínimo, projeções e "Aplicar ao semáforo".
 */
public final class CarroMeta extends Activity {
    // 5.147 (Eric, 08/12 19:15: "fundo preto, um dourado, cor premium"): mesma paleta do Painel (Tema)
    private static final int INK = Tema.INK, MUTED = Tema.MUTED, BG = Tema.BG, CARD = Tema.CARD, LINE = Tema.LINE,
            GREEN = Tema.GOLD, GREEN_SOFT = Tema.GOLD_SOFT, HEAD = Tema.HEAD, CHIP = Tema.SOFT, GOOD = Tema.GOOD, BAD = Tema.BAD, ON = Tema.ON_GOLD;
    private static final Locale BR = Locale.forLanguageTag("pt-BR");
    private CarPlan plan;
    private int index = -1;
    private int step = 1;
    private LinearLayout content, bottom;
    private ScrollView scroll;

    private int dp(float n) { return Math.round(n * getResources().getDisplayMetrics().density); }
    private static String money(double v) { return Double.isNaN(v) || Double.isInfinite(v) ? "—" : String.format(BR, "R$ %,.2f", v); }
    private static String num(double v, int d) { return Double.isNaN(v) || Double.isInfinite(v) ? "—" : String.format(BR, "%,." + d + "f", v); }
    private static String plain(double v) { if (Double.isNaN(v)) return ""; String s = String.format(Locale.ROOT, "%.2f", v); s = s.replaceAll("\\.?0+$", ""); return s.replace('.', ','); }
    private static double parse(String s) { try { s = s.trim().replace("R$", "").replace(" ", ""); if (s.contains(",")) s = s.replace(".", "").replace(',', '.'); return s.isEmpty() ? Double.NaN : Double.parseDouble(s); } catch (Exception e) { return Double.NaN; } }

    private GradientDrawable round(int color, float r) { GradientDrawable g = new GradientDrawable(); g.setColor(color); g.setCornerRadius(dp(r)); return g; }
    private TextView text(String s, float sp, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(sp); t.setTextColor(color); if (bold) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD)); return t; }
    private LinearLayout column() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private LinearLayout row() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    private LinearLayout card() { LinearLayout c = column(); c.setBackground(round(CARD, 22)); c.setPadding(dp(18), dp(16), dp(18), dp(16)); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.setMargins(dp(16), dp(6), dp(16), dp(6)); c.setLayoutParams(p); return c; }
    private void label(String s) { TextView t = text(s.toUpperCase(BR), 13, MUTED, true); t.setLetterSpacing(0.06f); t.setPadding(dp(20), dp(18), dp(20), dp(6)); content.addView(t); }
    private void note(String s) { TextView t = text(s, 13, MUTED, false); t.setPadding(dp(20), dp(4), dp(20), 0); content.addView(t); }

    private EditText input(String value, String prefix, String suffix, final Runnable onChange) {
        LinearLayout box = row(); box.setBackground(round(CARD, 18)); box.setPadding(dp(18), dp(4), dp(18), dp(4));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(60)); p.setMargins(dp(16), 0, dp(16), 0); box.setLayoutParams(p);
        if (prefix != null) box.addView(text(prefix + "  ", 17, MUTED, true));
        EditText e = new EditText(this); e.setBackground(null); e.setTextSize(20); e.setTextColor(INK); e.setSingleLine(true);
        e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL); e.setKeyListener(android.text.method.DigitsKeyListener.getInstance("0123456789,."));
        e.setText(value); box.addView(e, new LinearLayout.LayoutParams(0, -2, 1));
        if (suffix != null) box.addView(text(suffix, 15, MUTED, false));
        if (onChange != null) e.addTextChangedListener(new TextWatcher() { public void beforeTextChanged(CharSequence s, int a, int b, int c) {} public void onTextChanged(CharSequence s, int a, int b, int c) {} public void afterTextChanged(Editable s) { onChange.run(); } });
        content.addView(box);
        return e;
    }

    /** Botões segmentados; devolve nada, chama onPick com o valor escolhido. */
    private void segmented(String[] labels, final String[] values, String selected, final java.util.function.Consumer<String> onPick) {
        LinearLayout r = row(); r.setBackground(round(CHIP, 18)); r.setPadding(dp(4), dp(4), dp(4), dp(4));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.setMargins(dp(16), 0, dp(16), 0); r.setLayoutParams(p);
        for (int i = 0; i < labels.length; i++) {
            final String v = values[i]; boolean on = v.equals(selected);
            TextView t = text(labels[i], 16, on ? INK : MUTED, on); t.setGravity(Gravity.CENTER); t.setPadding(0, dp(14), 0, dp(14));
            if (on) t.setBackground(round(CARD, 14));
            t.setOnClickListener(x -> onPick.accept(v));
            r.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
        }
        content.addView(r);
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        try { getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(BG); } catch (Throwable ignored) { }
        // 4.47: edita o carro da posição pedida (-1 = carro novo).
        java.util.List<CarPlan> cars = CarPlan.all(this);
        index = getIntent().getIntExtra("car_index", cars.isEmpty() ? -1 : CarPlan.activeIndex(this));
        if (index >= 0 && index < cars.size()) { plan = cars.get(index); step = 4; }
        else { index = -1; plan = new CarPlan(); plan.appFeeCents = Rota77App.fee(this); if (!cars.isEmpty()) { CarPlan base = cars.get(Math.max(0, CarPlan.activeIndex(this))); plan.goalCents = base.goalCents; plan.kmPerDay = base.kmPerDay; plan.hoursPerDay = base.hoursPerDay; plan.workMask = base.workMask; plan.minAcceptCents = base.minAcceptCents; plan.negotiateMinCents = base.negotiateMinCents; plan.dailyCostCents = base.dailyCostCents; } }
        LinearLayout root = column(); root.setBackgroundColor(BG);
        scroll = new ScrollView(this); content = column(); content.setPadding(0, 0, 0, dp(24)); scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        bottom = row(); bottom.setPadding(dp(16), dp(10), dp(16), dp(14)); bottom.setBackgroundColor(BG);
        root.addView(bottom, new LinearLayout.LayoutParams(-1, -2));
        setContentView(root);
        render();
    }

    @Override public void onBackPressed() { if (step > 1 && step < 4) { step--; render(); } else super.onBackPressed(); }

    private void render() {
        content.removeAllViews(); bottom.removeAllViews();
        if (step == 4) { result(); return; }
        String[] titles = {"", "Custos fixos", "Combustível", "Metas"};
        LinearLayout h = column(); h.setPadding(dp(20), dp(22), dp(20), dp(10));
        LinearLayout top = row();
        TextView x = text("✕", 20, INK, true); x.setGravity(Gravity.CENTER); x.setBackground(round(CHIP, 24));
        x.setOnClickListener(v -> finish());
        top.addView(x, new LinearLayout.LayoutParams(dp(48), dp(48)));
        LinearLayout tt = column(); tt.setPadding(dp(16), 0, 0, 0);
        tt.addView(text(titles[step], 24, INK, true));
        tt.addView(text(typeLabel() + " · Passo " + step + " de 3", 14, MUTED, false));
        top.addView(tt);
        h.addView(top);
        LinearLayout bars = row(); bars.setPadding(0, dp(16), 0, 0);
        for (int i = 1; i <= 3; i++) { View v = new View(this); v.setBackground(round(i <= step ? GREEN : CHIP, 3)); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(5), 1); p.setMargins(dp(3), 0, dp(3), 0); bars.addView(v, p); }
        h.addView(bars);
        content.addView(h);
        if (step == 1) stepCosts(); else if (step == 2) stepFuel(); else stepGoals();
        if (step > 1) { TextView back = text("←  Voltar", 17, INK, true); back.setPadding(dp(6), dp(16), dp(18), dp(16)); back.setOnClickListener(v -> { step--; render(); }); bottom.addView(back); }
        TextView next = text(step == 3 ? "Calcular custo" : "Continuar", 18, ON, true);
        next.setGravity(Gravity.CENTER); next.setBackground(round(GREEN, 28)); next.setPadding(0, dp(16), 0, dp(16));
        next.setOnClickListener(v -> { if (step == 3) { String err = plan.problem(); if (err != null) { Toast.makeText(this, err, Toast.LENGTH_LONG).show(); return; } } step++; render(); scroll.scrollTo(0, 0); });
        bottom.addView(next, new LinearLayout.LayoutParams(0, -2, 1));
    }

    private String typeLabel() { return "financiado".equals(plan.type) ? "Financiado" : "proprio".equals(plan.type) ? "Próprio" : "Alugado"; }

    private void stepCosts() {
        label("Nome do veículo");
        final EditText name = input(plan.name, null, null, null);
        name.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS); name.setKeyListener(android.text.method.TextKeyListener.getInstance());
        name.setHint("Ex.: BYD Dolphin Mini");
        name.addTextChangedListener(new TextWatcher() { public void beforeTextChanged(CharSequence s, int a, int b, int c) {} public void onTextChanged(CharSequence s, int a, int b, int c) {} public void afterTextChanged(Editable s) { plan.name = s.toString().trim(); } });
        label("O carro é");
        segmented(new String[]{"Alugado", "Financiado", "Próprio"}, new String[]{"alugado", "financiado", "proprio"}, plan.type, v -> { plan.type = v; if (!"alugado".equals(v)) plan.period = "mes"; render(); });
        boolean rented = "alugado".equals(plan.type);
        if (rented) {
            label("Como você paga o aluguel");
            segmented(new String[]{"Diária", "Semanal", "Mensal"}, new String[]{"dia", "semana", "mes"}, plan.period, v -> { plan.period = v; render(); });
        }
        String what = !rented ? ("financiado".equals(plan.type) ? "Parcela do mês" : "Custo fixo do mês (seguro, IPVA, revisão)") : "dia".equals(plan.period) ? "Valor da diária" : "semana".equals(plan.period) ? "Valor da semana" : "Valor do mês";
        label(what);
        input(plan.costCents > 0 ? plain(plan.costCents / 100.0) : "", "R$", null, null).addTextChangedListener(watch(v -> plan.costCents = Double.isNaN(v) ? 0 : Math.round(v * 100)));
        if (rented && "dia".equals(plan.period)) {
            label("Dias de aluguel por mês");
            input(String.valueOf(plan.rentDays), null, "dias", null).addTextChangedListener(watch(v -> plan.rentDays = Double.isNaN(v) ? 30 : (int) Math.round(v)));
            note("A diária é cobrada todo dia, até na folga. Contrato de 30 dias: coloque 30.");
        }
        label("Outros custos mensais");
        input(plan.extraMonthlyCents > 0 ? plain(plan.extraMonthlyCents / 100.0) : "", "R$", null, null).addTextChangedListener(watch(v -> plan.extraMonthlyCents = Double.isNaN(v) ? 0 : Math.round(v * 100)));
        note((!rented ? "Seguro, IPVA, manutenção, celular… " : "Celular, lavagem, outros… ") + "A mensalidade do Rota 77 (" + money(plan.appFeeCents / 100.0) + ") já entra sozinha.");
    }

    private void stepFuel() {
        label("Combustível");
        String[] labels = {"Gasolina", "Etanol", "GNV", "Elétrico"}, values = {"gasolina", "etanol", "gnv", "eletrico"};
        LinearLayout r = row(); r.setPadding(dp(16), 0, dp(16), 0);
        for (int i = 0; i < labels.length; i++) {
            final String v = values[i]; boolean on = v.equals(plan.energy);
            TextView t = text(labels[i], 15, on ? ON : INK, on); t.setPadding(dp(16), dp(12), dp(16), dp(12)); t.setBackground(round(on ? GREEN : CHIP, 22));
            t.setOnClickListener(x -> { plan.energy = v; render(); });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2); p.setMargins(0, 0, dp(8), 0); r.addView(t, p);
        }
        content.addView(r);
        boolean ev = "eletrico".equals(plan.energy);
        label(ev ? "Quanto rende (km por kWh)" : "Consumo");
        input(plain(plan.consumption), null, ev ? "km/kWh" : "km/" + plan.fuelUnit(), null).addTextChangedListener(watch(v -> plan.consumption = v));
        if (ev) note("Dolphin Mini: bateria de 38 kWh e uns 280 km por carga ≈ 7,4 km/kWh. Dolphin: 44,9 kWh e uns 290 km ≈ 6,5 km/kWh.");
        if (ev) {
            label("Autonomia por carga");
            input(plan.rangeKm > 0 ? plain(plan.rangeKm) : "", null, "km", null).addTextChangedListener(watch(v -> plan.rangeKm = Double.isNaN(v) ? 0 : v));
            label("Reserva para chegar no carregador");
            input(plain(plan.rangeMarginPct), null, "%", null).addTextChangedListener(watch(v -> plan.rangeMarginPct = Double.isNaN(v) ? 20 : v));
            label("Tempo de cada recarga");
            input(plain(plan.chargeMinutes), null, "min", null).addTextChangedListener(watch(v -> plan.chargeMinutes = Double.isNaN(v) ? 40 : v));
            note("Com 290 km e 20% de reserva, roda uns 232 km por carga. A parada da recarga serve de descanso e lanche.");
        }
        label(ev ? "Preço do kWh na recarga" : "Preço do " + ("gnv".equals(plan.energy) ? "m³" : "litro"));
        input(plain(plan.priceCents / 100.0), "R$", null, null).addTextChangedListener(watch(v -> plan.priceCents = Double.isNaN(v) ? 0 : Math.round(v * 100)));
        TextView per = text("", 15, GREEN, true); per.setPadding(dp(20), dp(12), dp(20), 0); content.addView(per);
        Runnable upd = () -> per.setText("Combustível: " + money(plan.energyPerKm()) + " por km rodado");
        upd.run();
        perKmLabel = upd;
    }
    private Runnable perKmLabel;

    private void stepGoals() {
        label("Km por dia");
        input(plain(plan.kmPerDay), null, "km", null).addTextChangedListener(watch(v -> plan.kmPerDay = v));
        label("Meta de lucro por semana"); // 5.147: meta por semana (o plano guarda o mês = semana × 4,33)
        input(plain(Semana.goalWeekCents(plan.goalCents) / 100.0), "R$", null, null).addTextChangedListener(watch(v -> plan.goalCents = Double.isNaN(v) ? 0 : Semana.monthFromWeek(Math.round(v * 100))));
        note("O que você quer levar pra casa por semana, já pagos os custos (segunda a domingo).");
        label("Dias trabalhados");
        String[] days = {"Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom"};
        LinearLayout r = row(); r.setPadding(dp(14), 0, dp(14), 0);
        for (int i = 0; i < 7; i++) {
            final int bit = 1 << i; boolean on = (plan.workMask & bit) != 0;
            TextView t = text(days[i], 14, on ? ON : INK, true); t.setGravity(Gravity.CENTER); t.setPadding(0, dp(14), 0, dp(14)); t.setBackground(round(on ? GREEN : CHIP, 14));
            t.setOnClickListener(x -> { plan.workMask ^= bit; render(); });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.setMargins(dp(3), 0, dp(3), 0); r.addView(t, p);
        }
        content.addView(r);
        label("Horas por dia");
        LinearLayout hc = card();
        final TextView hours = text(Math.round(plan.hoursPerDay) + "h por dia", 28, INK, true); hc.addView(hours);
        SeekBar sb = new SeekBar(this); sb.setMax(23); sb.setProgress((int) Math.max(0, Math.round(plan.hoursPerDay) - 1));
        final TextView sum = text("", 14, MUTED, false);
        Runnable upd = () -> sum.setText(Math.round(plan.hoursPerDay * plan.daysPerWeek()) + "h por semana · " + plan.daysPerWeek() + "×4,33 dias/mês · " + Math.round(plan.hoursMonth()) + "h no mês");
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) { plan.hoursPerDay = p + 1; hours.setText((p + 1) + "h por dia"); upd.run(); }
            public void onStartTrackingTouch(SeekBar s) {} public void onStopTrackingTouch(SeekBar s) {} });
        hc.addView(sb); hc.addView(sum); upd.run();
        content.addView(hc);
        label("Mínimo que eu aceito");
        input(plain(plan.minAcceptCents / 100.0), "R$", "/km", null).addTextChangedListener(watch(v -> plan.minAcceptCents = Double.isNaN(v) ? 150 : Math.round(v * 100)));
        note("Mesmo que a conta da meta dê menos, o aceite automático e o verde nunca ficam abaixo disso.");
        label("Negociação pede no mínimo");
        input(plain(plan.negotiateMinCents / 100.0), "R$", "/km", null).addTextChangedListener(watch(v -> plan.negotiateMinCents = Double.isNaN(v) ? 170 : Math.round(v * 100)));
        note("Quando a oferta fica abaixo do aceite, a proposta pede pelo menos esse valor por km.");
        label("Gasto por dia trabalhado");
        input(plan.dailyCostCents > 0 ? plain(plan.dailyCostCents / 100.0) : "", "R$", "/dia", null).addTextChangedListener(watch(v -> plan.dailyCostCents = Double.isNaN(v) ? 0 : Math.round(v * 100)));
        note("Almoço, lanche, água… Entra nos custos só nos dias que você trabalha.");
        label("Km rodado sem passageiro (opcional)");
        input(plain(plan.emptyPct), null, "%", null).addTextChangedListener(watch(v -> plan.emptyPct = Double.isNaN(v) ? 0 : v));
        note("Km indo para o ponto ou voltando, sem corrida. O R$/km das ofertas já conta o caminho até o passageiro. Se não sabe, deixe 0.");
    }

    private TextWatcher watch(final java.util.function.DoubleConsumer set) {
        return new TextWatcher() { public void beforeTextChanged(CharSequence s, int a, int b, int c) {} public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable s) { set.accept(parse(s.toString())); if (perKmLabel != null && step == 2) perKmLabel.run(); } };
    }

    // ---------- resultado ----------
    private void result() {
        LinearLayout h = column(); h.setBackgroundColor(HEAD); h.setPadding(dp(20), dp(22), dp(20), dp(24));
        LinearLayout top = row();
        TextView back = text("←", 22, INK, true); back.setGravity(Gravity.CENTER); back.setBackground(round(Tema.SOFT, 24)); back.setOnClickListener(v -> finish());
        top.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));
        TextView kind = text(typeLabel().toUpperCase(BR), 14, Tema.GOLD, true); kind.setGravity(Gravity.END); top.addView(kind, new LinearLayout.LayoutParams(0, -2, 1));
        h.addView(top);
        TextView sub = text((plan.name.isEmpty() ? "Seu carro" : plan.name) + " · Seu custo por km rodado", 15, MUTED, false); sub.setPadding(0, dp(18), 0, 0); h.addView(sub);
        LinearLayout cost = row(); cost.setGravity(Gravity.BOTTOM);
        cost.addView(text(money(plan.costPerKm()), 44, Tema.GOLD, true)); cost.addView(text(" /km", 18, MUTED, false)); h.addView(cost);
        TextView acc = text("Aceite corridas acima de " + money(plan.greenCents() / 100.0) + "/km", 17, GOOD, true); acc.setPadding(0, dp(6), 0, dp(14)); h.addView(acc);
        h.addView(text("POR SEMANA, NA TARIFA MÍNIMA", 12, MUTED, true));
        LinearLayout three = row(); three.setPadding(0, dp(8), 0, 0);
        three.addView(mini("CUSTOS", money(plan.costsMonthly() / CarPlan.WEEKS), INK), new LinearLayout.LayoutParams(0, -2, 1));
        three.addView(mini("RECEITA", money(plan.revenueMonthly() / CarPlan.WEEKS), INK), new LinearLayout.LayoutParams(0, -2, 1));
        three.addView(mini("LUCRO", money(Semana.goalWeekCents(plan.goalCents) / 100.0), GOOD), new LinearLayout.LayoutParams(0, -2, 1));
        h.addView(three);
        content.addView(h);

        LinearLayout g = card(); LinearLayout gr = row();
        gr.addView(stat("Meta diária", money(plan.dailyGoal()), plan.daysPerWeek() + " dias/semana", INK), new LinearLayout.LayoutParams(0, -2, 1));
        gr.addView(stat("Tempo online", Math.round(plan.hoursPerDay) + "h", "por dia", INK), new LinearLayout.LayoutParams(0, -2, 1));
        g.addView(gr); content.addView(g);

        label("Semáforo");
        LinearLayout s = card();
        s.addView(band(GOOD, plan.greenCents() == plan.minAcceptCents && CarPlan.upCentsPublic(plan.goalRate()) < plan.minAcceptCents ? "Verde · teu mínimo (a meta pede menos)" : "Verde · bate a meta", "a partir de " + money(plan.greenCents() / 100.0) + "/km"));
        s.addView(band(Tema.WARN, "Amarelo · paga os custos", money(plan.yellowCents() / 100.0) + " a " + money((plan.greenCents() - 1) / 100.0) + "/km"));
        s.addView(band(BAD, "Vermelho · prejuízo", "abaixo de " + money(plan.yellowCents() / 100.0) + "/km"));
        s.addView(band(Tema.GOLD, "Negociação pede", money(Math.max(plan.greenCents() + 10, plan.negotiateMinCents) / 100.0) + "/km"));
        content.addView(s);

        label("Seus números");
        double km = plan.kmMonth(), hrs = plan.hoursMonth();
        LinearLayout n = card();
        n.addView(pair(stat(num(km, 0) + " km", null, "Km/mês", INK), stat(num(plan.kmPerDay, 0) + " km", null, "Km/dia", INK)));
        n.addView(pair(stat(money(plan.goalRate()), null, "Ganho/km", INK), stat(money(hrs > 0 ? plan.revenueMonthly() / hrs : Double.NaN), null, "Ganho/hora", INK)));
        n.addView(pair(stat(money(km > 0 ? plan.goalCents / 100.0 / km : Double.NaN), null, "Lucro/km", GOOD), stat(money(hrs > 0 ? plan.goalCents / 100.0 / hrs : Double.NaN), null, "Lucro/hora", GOOD)));
        n.addView(pair(stat(money(hrs > 0 ? plan.costsMonthly() / hrs : Double.NaN), null, "Custo/hora", INK), stat("~" + num(plan.ridesPerDay(), 0), null, "Corridas/dia", INK)));
        if (!Double.isNaN(plan.chargesPerDay())) n.addView(pair(stat(num(plan.chargesPerDay(), 1), null, "Recargas/dia", INK), stat(Math.round(plan.chargeMinutesPerDay()) + " min", null, "Parado carregando/dia", INK)));
        content.addView(n);

        label("Projeção por período");
        double dpm = plan.daysPerMonth();
        LinearLayout p1 = row(); p1.setPadding(dp(10), 0, dp(10), 0);
        p1.addView(period("Dia", plan.kmPerDay, plan.revenueMonthly() / dpm, plan.costsMonthly() / dpm), weight());
        p1.addView(period("Semana", plan.kmPerDay * plan.daysPerWeek(), plan.revenueMonthly() / CarPlan.WEEKS, plan.costsMonthly() / CarPlan.WEEKS), weight());
        content.addView(p1);
        LinearLayout p2 = row(); p2.setPadding(dp(10), 0, dp(10), 0);
        p2.addView(period("Mês", km, plan.revenueMonthly(), plan.costsMonthly()), weight());
        p2.addView(period("Ano", km * 12, plan.revenueMonthly() * 12, plan.costsMonthly() * 12), weight());
        content.addView(p2);

        label("Custos mensais");
        LinearLayout c = card(); double total = plan.costsMonthly();
        c.addView(costLine("financiado".equals(plan.type) ? "Parcela" : "proprio".equals(plan.type) ? "Custo fixo" : "Aluguel", plan.rentMonthly(), km, total, Tema.GOLD));
        c.addView(costLine("eletrico".equals(plan.energy) ? "Recarga" : "Combustível", plan.fuelMonthly(), km, total, 0xfff59e0b));
        if (plan.foodMonthly() > 0) c.addView(costLine("Alimentação", plan.foodMonthly(), km, total, 0xff10b981));
        if (plan.otherMonthly() > 0) c.addView(costLine("Outros (inclui Rota 77)", plan.otherMonthly(), km, total, 0xff94a3b8));
        View d = new View(this); d.setBackgroundColor(LINE); c.addView(d, new LinearLayout.LayoutParams(-1, dp(1)));
        LinearLayout tr = row(); tr.setPadding(0, dp(12), 0, 0); tr.addView(text("Total", 18, INK, true), new LinearLayout.LayoutParams(0, -2, 1)); tr.addView(text(money(total), 18, INK, true)); c.addView(tr);
        content.addView(c);

        label("Se a tua média for");
        LinearLayout m = card();
        for (double r : new double[]{1.50, 1.70, 1.90, 2.10}) {
            double profit = plan.monthlyProfit(r);
            LinearLayout l = row(); l.setPadding(0, dp(6), 0, dp(6));
            l.addView(text(money(r) + "/km", 16, INK, false), new LinearLayout.LayoutParams(0, -2, 1));
            l.addView(text("sobra " + money(profit) + "/mês", 16, profit >= plan.goalCents / 100.0 ? GOOD : profit >= 0 ? Tema.WARN : BAD, true));
            m.addView(l);
        }
        content.addView(m);

        TextView edit = text("Editar dados do carro", 16, GREEN, true); edit.setPadding(dp(20), dp(16), dp(20), 0);
        edit.setOnClickListener(v -> { step = 1; render(); scroll.scrollTo(0, 0); }); content.addView(edit);

        boolean inUse = index >= 0 && index == CarPlan.activeIndex(this);
        TextView save = text(inUse ? "Salvar" : "Só salvar", 16, INK, true);
        save.setGravity(Gravity.CENTER); save.setBackground(round(CHIP, 28)); save.setPadding(dp(18), dp(16), dp(18), dp(16));
        save.setOnClickListener(v -> {
            index = plan.saveAt(this, index);
            if (inUse) CarPlan.use(this, index);
            Toast.makeText(this, inUse ? "Carro salvo e aplicado" : "Carro salvo. Para usar, toque em \"Usar este carro\" em Ajustes.", Toast.LENGTH_LONG).show();
            finish();
        });
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-2, -2); sp.rightMargin = dp(10);
        bottom.addView(save, sp);
        TextView apply = text(inUse ? "Aplicar ao semáforo" : "Usar este carro", 18, ON, true);
        apply.setGravity(Gravity.CENTER); apply.setBackground(round(GREEN, 28)); apply.setPadding(0, dp(16), 0, dp(16));
        apply.setOnClickListener(v -> {
            index = plan.saveAt(this, index); CarPlan.use(this, index);
            Toast.makeText(this, (plan.name.isEmpty() ? "Carro" : plan.name) + " em uso • verde a partir de " + money(plan.greenCents() / 100.0) + "/km", Toast.LENGTH_LONG).show();
            finish();
        });
        bottom.addView(apply, new LinearLayout.LayoutParams(0, -2, 1));
    }

    private LinearLayout.LayoutParams weight() { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); return p; }
    private LinearLayout mini(String title, String value, int color) { LinearLayout l = column(); l.addView(text(title, 12, MUTED, true)); l.addView(text(value, 15, color, true)); return l; }
    private LinearLayout stat(String title, String value, String sub, int color) {
        LinearLayout l = column(); l.setGravity(Gravity.CENTER_HORIZONTAL); l.setPadding(0, dp(8), 0, dp(8));
        if (value == null) { l.addView(text(title, 20, color, true)); l.addView(text(sub, 14, MUTED, false)); }
        else { l.setGravity(Gravity.START); l.addView(text(title, 15, MUTED, false)); l.addView(text(value, 24, color, true)); l.addView(text(sub, 13, MUTED, false)); }
        return l;
    }
    private LinearLayout pair(View a, View b) { LinearLayout r = row(); r.addView(a, new LinearLayout.LayoutParams(0, -2, 1)); r.addView(b, new LinearLayout.LayoutParams(0, -2, 1)); return r; }
    private LinearLayout band(int color, String title, String range) {
        LinearLayout r = row(); r.setPadding(0, dp(6), 0, dp(6));
        View dot = new View(this); dot.setBackground(round(color, 6)); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(12), dp(12)); p.setMargins(0, 0, dp(10), 0); r.addView(dot, p);
        r.addView(text(title, 15, INK, true), new LinearLayout.LayoutParams(0, -2, 1)); r.addView(text(range, 14, MUTED, false));
        return r;
    }
    private LinearLayout period(String title, double km, double revenue, double costs) {
        LinearLayout c = column(); c.setBackground(round(CARD, 20)); c.setPadding(dp(14), dp(14), dp(14), dp(14));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.setMargins(dp(6), dp(6), dp(6), dp(6)); c.setLayoutParams(p);
        c.addView(text(title, 18, INK, true)); c.addView(text(num(km, 0) + " km", 13, MUTED, false));
        c.addView(kv("Receita", money(revenue), INK)); c.addView(kv("Custos", money(costs), INK)); c.addView(kv("Lucro", money(revenue - costs), GOOD));
        return c;
    }
    private LinearLayout kv(String k, String v, int color) { LinearLayout r = row(); r.setPadding(0, dp(6), 0, 0); r.addView(text(k, 13, MUTED, false), new LinearLayout.LayoutParams(0, -2, 1)); r.addView(text(v, 13, color, true)); return r; }
    private LinearLayout costLine(String name, double value, double km, double total, int color) {
        LinearLayout l = column(); l.setPadding(0, dp(6), 0, dp(10));
        LinearLayout r = row(); r.addView(text(name, 17, INK, true), new LinearLayout.LayoutParams(0, -2, 1)); r.addView(text(money(value), 16, MUTED, false)); l.addView(r);
        int pct = total > 0 ? (int) Math.round(value * 100 / total) : 0;
        l.addView(text(money(km > 0 ? value / km : Double.NaN) + "/km · " + pct + "%", 14, MUTED, false));
        LinearLayout track = row(); track.setBackground(round(CHIP, 4));
        View fill = new View(this); fill.setBackground(round(color, 4)); track.addView(fill, new LinearLayout.LayoutParams(0, dp(7), Math.max(1, pct)));
        View rest = new View(this); track.addView(rest, new LinearLayout.LayoutParams(0, dp(7), Math.max(1, 100 - pct)));
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, dp(7)); tp.setMargins(0, dp(8), 0, 0); l.addView(track, tp);
        return l;
    }
}
