package br.com.corridacerta;

/** 5.96 (Eric, 03/12 23:21): projeção do mês. Se eu continuar na média que estou (ganho e lucro por dia trabalhado) e trabalhar
 *  no mesmo ritmo de dias, quanto fecho no fim do mês, e quanto falta por dia para bater a meta de lucro. */
public final class Projecao {
    private Projecao() { }

    public static final class Result {
        public long incomeCents, profitCents, perDayIncomeCents, perDayProfitCents, needPerDayCents;
        public int workedDays, daysLeft, workDaysLeft, monthDays;
    }

    /** Pura (testável).
     *  @param income  ganho do mês até hoje (centavos)
     *  @param profit  lucro do mês até hoje (centavos, já tirados os custos)
     *  @param worked  dias trabalhados no mês até hoje (com corrida)
     *  @param dayOfMonth dia de hoje (1..31); hoje conta como dia já passado
     *  @param monthDays  dias do mês
     *  @param planDaysPerWeek dias de trabalho por semana do plano (0 = 6)
     *  @param goalProfit meta de lucro do mês (centavos) */
    public static Result of(long income, long profit, int worked, int dayOfMonth, int monthDays, int planDaysPerWeek, long goalProfit) {
        Result r = new Result(); r.workedDays = worked; r.monthDays = monthDays;
        r.daysLeft = Math.max(0, monthDays - dayOfMonth);
        // ritmo de dias: com 7 dias ou mais do mês usa o que aconteceu de verdade; antes disso, o plano (ou 6 por semana)
        double rate = dayOfMonth >= 7 && worked > 0 ? Math.min(1.0, worked / (double) dayOfMonth) : (planDaysPerWeek > 0 ? planDaysPerWeek : 6) / 7.0;
        r.workDaysLeft = (int) Math.round(r.daysLeft * rate);
        if (worked <= 0) { r.incomeCents = income; r.profitCents = profit; }
        else {
            r.perDayIncomeCents = Math.round(income / (double) worked);
            r.perDayProfitCents = Math.round(profit / (double) worked);
            r.incomeCents = income + r.perDayIncomeCents * r.workDaysLeft;
            r.profitCents = profit + r.perDayProfitCents * r.workDaysLeft;
        }
        long missing = goalProfit - profit;
        r.needPerDayCents = missing <= 0 ? 0 : r.workDaysLeft > 0 ? (long) Math.ceil(missing / (double) r.workDaysLeft) : missing;
        return r;
    }
}
