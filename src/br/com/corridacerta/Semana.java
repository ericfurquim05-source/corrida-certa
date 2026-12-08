package br.com.corridacerta;

/**
 * 5.147 (Eric, 08/12 19:13: "ele não coloca meta por mês, coloca por semana; se preocupa com a semana, faz a tua meta aquela semana").
 * Meta de lucro da semana (segunda a domingo). O plano do carro guarda a meta do mês; a semana é o mês ÷ 4,33, em R$10 redondos.
 */
public final class Semana {
    private Semana() {}
    /** Meta da semana a partir da do mês, arredondada a R$10. */
    public static long goalWeekCents(long monthCents) { return monthCents <= 0 ? 0 : Math.round(monthCents / CarPlan.WEEKS / 1000.0) * 1000L; }
    /** Mês a partir da semana (o que o plano guarda). */
    public static long monthFromWeek(long weekCents) { return weekCents <= 0 ? 0 : Math.round(weekCents * CarPlan.WEEKS); }

    /** Dias de trabalho que faltam na semana, contando hoje: de hoje ({@code dow} 1 = segunda … 7 = domingo) até domingo, só os marcados no plano (bit 0 = segunda). */
    public static int workDaysLeft(int dow, int workMask) {
        int n = 0; for (int d = Math.max(1, dow); d <= 7; d++) if (((workMask & 0x7f) >> (d - 1) & 1) == 1) n++;
        return n;
    }
    /** Calendar.DAY_OF_WEEK (domingo = 1) para 1 = segunda … 7 = domingo. */
    public static int dowMon(int calendarDow) { return calendarDow == java.util.Calendar.SUNDAY ? 7 : calendarDow - 1; }

    public static final class R {
        public long goalCents, doneCents, leftCents, perDayCents; public int daysLeft; public double pct;
        public boolean hit() { return goalCents > 0 && doneCents >= goalCents; }
    }
    /** Pura: quanto falta de lucro na semana e quanto por dia de trabalho que sobra. */
    public static R of(long goalCents, long doneCents, int daysLeft) {
        R r = new R(); r.goalCents = Math.max(0, goalCents); r.doneCents = doneCents; r.daysLeft = Math.max(0, daysLeft);
        r.leftCents = Math.max(0, r.goalCents - doneCents);
        r.perDayCents = r.leftCents == 0 ? 0 : r.daysLeft > 0 ? (r.leftCents + r.daysLeft - 1) / r.daysLeft : r.leftCents;
        r.pct = r.goalCents > 0 ? Math.max(0, Math.min(1, doneCents / (double) r.goalCents)) : 0;
        return r;
    }
}
