import br.com.corridacerta.Projecao;
public class Projecao596Test {
    public static void main(String[] a) {
        // 3 dias trabalhados em 3 dias de dezembro: R$1.500 de ganho, R$500 de lucro, plano 6 dias/semana, meta R$4.000
        Projecao.Result r = Projecao.of(150000, 50000, 3, 3, 31, 6, 400000);
        if (r.daysLeft != 28 || r.workDaysLeft != 24) throw new AssertionError("28 dias corridos, 24 de trabalho: " + r.daysLeft + "/" + r.workDaysLeft);
        if (r.incomeCents != 150000 + 50000L * 24) throw new AssertionError("ganho projetado " + r.incomeCents);
        if (r.profitCents != 50000 + 16667L * 24) throw new AssertionError("lucro projetado " + r.profitCents);
        if (r.needPerDayCents != 14584) throw new AssertionError("falta por dia " + r.needPerDayCents); // (4000-500)/24
        // depois de 7 dias usa o ritmo real: 10 dias trabalhados em 14
        Projecao.Result s = Projecao.of(400000, 100000, 10, 14, 30, 6, 400000);
        if (s.workDaysLeft != 11) throw new AssertionError("16 × 10/14 = 11: " + s.workDaysLeft);
        // meta batida
        if (Projecao.of(500000, 450000, 20, 25, 31, 6, 400000).needPerDayCents != 0) throw new AssertionError("meta batida");
        System.out.println("ok 5.96 projeção: " + r.incomeCents / 100 + " / lucro " + r.profitCents / 100);
    }
}
