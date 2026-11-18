package br.com.corridacerta;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * 4.40: "Meu carro e meta" (no modelo do app que o motorista usa como referência).
 * O motorista informa o carro (alugado, financiado ou próprio), quanto paga por dia/semana/mês, combustível e rendimento,
 * km por dia, dias trabalhados, horas por dia e a meta de lucro do mês. O app calcula o custo por km e o R$/km mínimo
 * para bater a meta, e aplica no semáforo (verde = bate a meta, amarelo = paga os custos, vermelho = prejuízo) e no
 * mínimo do aceite automático do Rota 77.
 */
public final class CarPlan {
    public String name = "", type = "alugado", period = "dia", energy = "gasolina";
    public long costCents = 0, extraMonthlyCents = 0, priceCents = 589, goalCents = 500000;
    /** 4.41: menor R$/km que o motorista aceita, mesmo que a conta da meta dê menos. */
    public long minAcceptCents = 150;
    /** 4.45: menor R$/km que a negociação pede. */
    public long negotiateMinCents = 170;
    /** 4.41: gasto por dia trabalhado (almoço, lanche, água). */
    public long dailyCostCents = 0;
    /** 4.41 (elétrico): autonomia por carga, margem de reserva e tempo de cada recarga. */
    public double rangeKm = 0, rangeMarginPct = 20, chargeMinutes = 40;
    public double consumption = 11.5, kmPerDay = 250, hoursPerDay = 12, emptyPct = 0, avgRideKm = 7;
    /** Dias de aluguel cobrados no mês (diária). */
    public int rentDays = 30;
    /** Dias trabalhados: bit 0 = segunda ... bit 6 = domingo. */
    public int workMask = 0x7f;
    /** Mensalidade do Rota 77 (Ajustes do Rota), somada aos custos fixos. Não é gravada aqui. */
    public long appFeeCents = 0;

    public static final double WEEKS = 4.33;

    public int daysPerWeek() { return Integer.bitCount(workMask & 0x7f); }
    public double daysPerMonth() { return daysPerWeek() * WEEKS; }
    public double kmMonth() { return Math.max(0, kmPerDay) * daysPerMonth(); }
    public double hoursMonth() { return Math.max(0, hoursPerDay) * daysPerMonth(); }

    /** Aluguel/parcela do mês. */
    public double rentMonthly() {
        double c = costCents / 100.0;
        return "dia".equals(period) ? c * Math.max(0, Math.min(31, rentDays)) : "semana".equals(period) ? c * WEEKS : c;
    }
    public double otherMonthly() { return (extraMonthlyCents + appFeeCents) / 100.0; }
    public double foodMonthly() { return Math.max(0, dailyCostCents) / 100.0 * daysPerMonth(); }
    /** Km que dá para rodar por carga deixando a reserva (ex.: 290 km com 20% de reserva = 232 km). */
    public double usableRange() { return rangeKm > 0 ? rangeKm * (1 - Math.max(0, Math.min(60, rangeMarginPct)) / 100.0) : Double.NaN; }
    /** Recargas por dia trabalhado (média), carregando sempre em eletroposto. */
    public double chargesPerDay() { double u = usableRange(); return "eletrico".equals(energy) && u > 0 ? kmPerDay / u : Double.NaN; }
    public double chargeMinutesPerDay() { double c = chargesPerDay(); return Double.isNaN(c) ? Double.NaN : c * Math.max(0, chargeMinutes); }
    public double fuelMonthly() { return energyPerKm() * kmMonth(); }
    public double costsMonthly() { return rentMonthly() + otherMonthly() + foodMonthly() + fuelMonthly(); }
    /** Gasolina ou recarga por km rodado. */
    public double energyPerKm() { return consumption > 0 ? priceCents / 100.0 / consumption : Double.NaN; }
    /** Custo total por km rodado. */
    public double costPerKm() { double km = kmMonth(); return km > 0 ? costsMonthly() / km : Double.NaN; }
    double paidShare() { return Math.max(0.5, 1 - Math.max(0, Math.min(50, emptyPct)) / 100.0); }
    /** Receita do mês para sobrar a meta. */
    public double revenueMonthly() { return costsMonthly() + goalCents / 100.0; }
    /** R$/km que a corrida precisa pagar só para empatar com os custos. */
    public double breakEvenRate() { double km = kmMonth(); return km > 0 ? costsMonthly() / (km * paidShare()) : Double.NaN; }
    /** R$/km médio que as corridas precisam pagar para bater a meta. */
    public double goalRate() { double km = kmMonth(); return km > 0 ? revenueMonthly() / (km * paidShare()) : Double.NaN; }
    public double dailyGoal() { double d = daysPerMonth(); return d > 0 ? revenueMonthly() / d : Double.NaN; }
    public double ridesPerDay() { return avgRideKm > 0 ? kmPerDay * paidShare() / avgRideKm : Double.NaN; }
    /** Quanto sobra no mês com uma média de R$/km nas corridas. */
    public double monthlyProfit(double avgRate) { return avgRate * kmMonth() * paidShare() - costsMonthly(); }

    public static long upCentsPublic(double reais) { return upCents(reais); }
    static long upCents(double reais) { return Double.isNaN(reais) || reais <= 0 ? -1 : (long) Math.ceil(Math.round(reais * 10000) / 100.0 - 1e-9); }
    /** Verde a partir deste valor (centavos por km): bate a meta. */
    public long greenCents() { return Math.max(Math.max(100, minAcceptCents), upCents(goalRate())); }
    /** Amarelo a partir deste valor (centavos por km): paga os custos. Abaixo é vermelho. */
    public long yellowCents() { return Math.min(greenCents() - 1, Math.max(50, upCents(breakEvenRate()))); }

    public String problem() {
        if (costCents < 0) return "Informe o valor do aluguel ou da parcela";
        if (!(consumption > 0)) return "Informe quanto o carro rende";
        if (priceCents <= 0) return "Informe o preço do combustível ou da recarga";
        if (!(kmPerDay > 0)) return "Informe quantos km roda por dia";
        if (daysPerWeek() == 0) return "Marque os dias trabalhados";
        return null;
    }

    public String fuelUnit() { return "eletrico".equals(energy) ? "kWh" : "gnv".equals(energy) ? "m³" : "L"; }

    // ---------- gravação ----------
    /** Plano gravado, ou um plano novo com valores de exemplo (e a mensalidade do Rota) para preencher. */
    public static CarPlan loadOrNew(Context c) { CarPlan k = load(c); if (k == null) { k = new CarPlan(); k.appFeeCents = Rota77App.fee(c); } return k; }
    public static CarPlan load(Context c) {
        SharedPreferences p = Store.prefs(c);
        if (!p.getBoolean("car_set", false)) return null;
        CarPlan k = new CarPlan();
        k.appFeeCents = Rota77App.fee(c);
        k.name = p.getString("car_name", ""); k.type = p.getString("car_type", k.type); k.period = p.getString("car_period", k.period); k.energy = p.getString("car_energy", k.energy);
        k.costCents = p.getLong("car_cost", 0); k.extraMonthlyCents = p.getLong("car_extra", 0); k.priceCents = p.getLong("car_price", k.priceCents);
        k.goalCents = p.getLong("car_goal", k.goalCents); k.consumption = p.getFloat("car_consumption", (float) k.consumption);
        k.kmPerDay = p.getFloat("car_km_day", (float) k.kmPerDay); k.hoursPerDay = p.getFloat("car_hours", (float) k.hoursPerDay);
        k.emptyPct = p.getFloat("car_empty", 0f); k.rentDays = p.getInt("car_rent_days", 30); k.workMask = p.getInt("car_days_mask", 0x7f);
        k.minAcceptCents = p.getLong("car_min_accept", 150); k.negotiateMinCents = p.getLong("car_negotiate_min", 170); k.dailyCostCents = p.getLong("car_daily_cost", 0);
        k.rangeKm = p.getFloat("car_range", 0f); k.rangeMarginPct = p.getFloat("car_range_margin", 20f); k.chargeMinutes = p.getFloat("car_charge_min", 40f);
        return k;
    }
    public void save(Context c) {
        Store.prefs(c).edit().putBoolean("car_set", true).putString("car_name", name).putString("car_type", type).putString("car_period", period).putString("car_energy", energy)
            .putLong("car_cost", costCents).putLong("car_extra", extraMonthlyCents).putLong("car_price", priceCents).putLong("car_goal", goalCents)
            .putFloat("car_consumption", (float) consumption).putFloat("car_km_day", (float) kmPerDay).putFloat("car_hours", (float) hoursPerDay)
            .putFloat("car_empty", (float) emptyPct).putInt("car_rent_days", rentDays).putInt("car_days_mask", workMask)
            .putLong("car_min_accept", minAcceptCents).putLong("car_negotiate_min", negotiateMinCents).putLong("car_daily_cost", dailyCostCents)
            .putFloat("car_range", (float) rangeKm).putFloat("car_range_margin", (float) rangeMarginPct).putFloat("car_charge_min", (float) chargeMinutes).apply();
    }

    /**
     * Aplica: semáforo (verde/amarelo), mínimo do aceite automático do Rota 77 (e da negociação) e custos de Finanças
     * (aluguel/parcela e combustível por km a partir de hoje), para o lucro do cartão e de Finanças baterem com esta conta.
     */
    public void apply(Context c) {
        long green = greenCents(), yellow = yellowCents();
        Store.prefs(c).edit().putLong("fareGreenCents", green).putLong("fareYellowCents", yellow).putLong("rota77RateMinCents", green).putLong("rota77NegociaMinCents", negotiateMinCents)
            .putInt("rota77WorkDays", (int) Math.round(daysPerMonth())).apply();
        FareColors.set(green, yellow);
        RotaNegociaPolicy.acceptRateCents = green;
        RotaNegociaPolicy.negotiateMinCents = negotiateMinCents;
        try {
            long now = System.currentTimeMillis();
            String today = Rota77Ledger.day(now);
            Rota77Finance book = new Rota77Finance(c.getFilesDir(), now, Rota77App.fee(c));
            String start = book.snapshot().optString("start_day", today);
            if (start.isEmpty() || start.compareTo(today) > 0) start = today;
            long weekly = "dia".equals(period) ? Math.round(rentMonthly() * 100 / WEEKS) : "semana".equals(period) ? costCents : 0;
            long monthly = ("mes".equals(period) ? costCents : 0) + extraMonthlyCents + Rota77App.fee(c);
            // "Tanque" de 1 litro (ou 1 kWh) com o rendimento informado: Finanças calcula combustível por km igual a esta conta.
            book.configure(today, start, weekly, priceCents, 1.0, consumption, monthly);
        } catch (Throwable ignored) { }
    }
}
