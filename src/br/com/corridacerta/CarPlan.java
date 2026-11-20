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

    // ---------- gravação (4.47: vários carros, um em uso) ----------
    public org.json.JSONObject toJson() {
        try {
            return new org.json.JSONObject().put("name", name).put("type", type).put("period", period).put("energy", energy)
                .put("cost", costCents).put("extra", extraMonthlyCents).put("price", priceCents).put("goal", goalCents)
                .put("consumption", consumption).put("km_day", kmPerDay).put("hours", hoursPerDay).put("empty", emptyPct)
                .put("rent_days", rentDays).put("days_mask", workMask).put("min_accept", minAcceptCents).put("negotiate_min", negotiateMinCents)
                .put("daily_cost", dailyCostCents).put("range", rangeKm).put("range_margin", rangeMarginPct).put("charge_min", chargeMinutes);
        } catch (org.json.JSONException e) { throw new IllegalStateException(e); }
    }
    public static CarPlan fromJson(org.json.JSONObject j, long appFee) {
        CarPlan k = new CarPlan(); k.appFeeCents = appFee;
        k.name = j.optString("name", ""); k.type = j.optString("type", k.type); k.period = j.optString("period", k.period); k.energy = j.optString("energy", k.energy);
        k.costCents = j.optLong("cost", 0); k.extraMonthlyCents = j.optLong("extra", 0); k.priceCents = j.optLong("price", k.priceCents); k.goalCents = j.optLong("goal", k.goalCents);
        k.consumption = j.optDouble("consumption", k.consumption); k.kmPerDay = j.optDouble("km_day", k.kmPerDay); k.hoursPerDay = j.optDouble("hours", k.hoursPerDay);
        k.emptyPct = j.optDouble("empty", 0); k.rentDays = j.optInt("rent_days", 30); k.workMask = j.optInt("days_mask", 0x7f);
        k.minAcceptCents = j.optLong("min_accept", 150); k.negotiateMinCents = j.optLong("negotiate_min", 170); k.dailyCostCents = j.optLong("daily_cost", 0);
        k.rangeKm = j.optDouble("range", 0); k.rangeMarginPct = j.optDouble("range_margin", 20); k.chargeMinutes = j.optDouble("charge_min", 40);
        return k;
    }
    /** Carro antigo (versões 4.40 a 4.46, um só carro nas preferências). */
    private static CarPlan legacy(SharedPreferences p, long fee) {
        if (!p.getBoolean("car_set", false)) return null;
        CarPlan k = new CarPlan();
        k.appFeeCents = fee;
        k.name = p.getString("car_name", ""); k.type = p.getString("car_type", k.type); k.period = p.getString("car_period", k.period); k.energy = p.getString("car_energy", k.energy);
        k.costCents = p.getLong("car_cost", 0); k.extraMonthlyCents = p.getLong("car_extra", 0); k.priceCents = p.getLong("car_price", k.priceCents);
        k.goalCents = p.getLong("car_goal", k.goalCents); k.consumption = p.getFloat("car_consumption", (float) k.consumption);
        k.kmPerDay = p.getFloat("car_km_day", (float) k.kmPerDay); k.hoursPerDay = p.getFloat("car_hours", (float) k.hoursPerDay);
        k.emptyPct = p.getFloat("car_empty", 0f); k.rentDays = p.getInt("car_rent_days", 30); k.workMask = p.getInt("car_days_mask", 0x7f);
        k.minAcceptCents = p.getLong("car_min_accept", 150); k.negotiateMinCents = p.getLong("car_negotiate_min", 170); k.dailyCostCents = p.getLong("car_daily_cost", 0);
        k.rangeKm = p.getFloat("car_range", 0f); k.rangeMarginPct = p.getFloat("car_range_margin", 20f); k.chargeMinutes = p.getFloat("car_charge_min", 40f);
        return k;
    }
    /** Todos os carros cadastrados. */
    public static java.util.List<CarPlan> all(Context c) {
        SharedPreferences p = Store.prefs(c);
        long fee = Rota77App.fee(c);
        java.util.List<CarPlan> out = new java.util.ArrayList<>();
        String raw = p.getString("cars_json", null);
        if (raw == null) { CarPlan old = legacy(p, fee); if (old != null) out.add(old); return out; }
        try { org.json.JSONArray a = new org.json.JSONArray(raw); for (int i = 0; i < a.length(); i++) out.add(fromJson(a.getJSONObject(i), fee)); } catch (Exception ignored) { }
        return out;
    }
    public static int activeIndex(Context c) { java.util.List<CarPlan> l = all(c); int i = Store.prefs(c).getInt("car_active", 0); return l.isEmpty() ? -1 : Math.max(0, Math.min(l.size() - 1, i)); }
    public static void saveAll(Context c, java.util.List<CarPlan> cars, int active) {
        org.json.JSONArray a = new org.json.JSONArray(); for (CarPlan k : cars) a.put(k.toJson());
        Store.prefs(c).edit().putString("cars_json", a.toString()).putInt("car_active", active).putBoolean("car_set", !cars.isEmpty()).apply();
    }
    /** Grava este carro na posição (ou no fim, se index < 0) e devolve a posição. */
    public int saveAt(Context c, int index) {
        java.util.List<CarPlan> l = all(c);
        if (index < 0 || index >= l.size()) { l.add(this); index = l.size() - 1; } else l.set(index, this);
        int active = Math.max(0, activeIndex(c));
        saveAll(c, l, Math.min(active, l.size() - 1));
        return index;
    }
    /** Passa a usar o carro da posição: grava como em uso e aplica semáforo, aceite, negociação e Finanças. */
    public static void use(Context c, int index) {
        java.util.List<CarPlan> l = all(c);
        if (index < 0 || index >= l.size()) return;
        saveAll(c, l, index);
        l.get(index).apply(c);
    }
    public static void remove(Context c, int index) {
        java.util.List<CarPlan> l = all(c); if (index < 0 || index >= l.size()) return;
        int active = activeIndex(c); l.remove(index);
        if (l.isEmpty()) {
            saveAll(c, l, 0);
            Store.prefs(c).edit().remove("fareGreenCents").remove("fareYellowCents").remove("rota77NegociaMinCents").putLong("rota77RateMinCents", RotaNegociaPolicy.ROTA_FLOOR_CENTS).apply();
            FareColors.set(181, 151); RotaNegociaPolicy.acceptRateCents = RotaNegociaPolicy.ROTA_FLOOR_CENTS; RotaNegociaPolicy.negotiateMinCents = 0;
            return;
        }
        int next = index == active ? 0 : active > index ? active - 1 : active;
        saveAll(c, l, next);
        if (index == active) l.get(next).apply(c);
    }

    /** Plano em uso, ou um plano novo com valores de exemplo (e a mensalidade do Rota) para preencher. */
    public static CarPlan loadOrNew(Context c) { CarPlan k = load(c); if (k == null) { k = new CarPlan(); k.appFeeCents = Rota77App.fee(c); } return k; }
    /** Carro em uso (null se nenhum). */
    public static CarPlan load(Context c) { java.util.List<CarPlan> l = all(c); int i = activeIndex(c); return i < 0 ? null : l.get(i); }
    /** Grava o carro em uso (compatibilidade). */
    public void save(Context c) { saveAt(c, activeIndex(c)); }

    /**
     * Aplica: semáforo (verde/amarelo), mínimo do aceite automático do Rota 77 (e da negociação) e custos de Finanças
     * (aluguel/parcela e combustível por km a partir de hoje), para o lucro do cartão e de Finanças baterem com esta conta.
     */
    public void apply(Context c) {
        long green = greenCents(), yellow = yellowCents();
        Store.prefs(c).edit().putLong("fareGreenCents", green).putLong("fareYellowCents", yellow).putLong("rota77RateMinCents", Math.max(green, RotaNegociaPolicy.ROTA_FLOOR_CENTS)).putLong("rota77NegociaMinCents", negotiateMinCents)
            .putInt("rota77WorkDays", (int) Math.round(daysPerMonth())).apply();
        FareColors.set(green, yellow);
        RotaNegociaPolicy.acceptRateCents = Math.max(green, RotaNegociaPolicy.ROTA_FLOOR_CENTS);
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
