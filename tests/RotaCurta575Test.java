import br.com.corridacerta.*;
import java.math.BigDecimal;
public class RotaCurta575Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) {
        RotaNegociaPolicy.acceptRateCents = 150; RotaNegociaPolicy.carRateCents = 155; RotaNegociaPolicy.maxRaisePct = 100;
        RotaNegociaPolicy.shortRuleOn = true; RotaNegociaPolicy.minFareCents = 900;
        RotaNegociaPolicy.carRateCents = 150;
        // R$12 em 8 km (1,50/km): curta -> propõe R$16 (2,00/km)
        ok(RotaNegociaPolicy.needs(1200, new BigDecimal("8"), false), "curta 1,50 negocia");
        long t = RotaNegociaPolicy.target(new BigDecimal("8"), false, 900, 155, 1200); ok(t == 1600, "pede 2,00/km: " + t);
        // R$14 em 7 km (2,00/km): curta já paga
        ok(!RotaNegociaPolicy.needs(1400, new BigDecimal("7"), false), "2,00 curta aceita");
        // R$15 em 10 km (1,50/km): R$15+ aceita a 1,50
        ok(!RotaNegociaPolicy.needs(1500, new BigDecimal("10"), false), "R$15 a 1,50 aceita");
        // R$8 em 3 km (2,67/km) abaixo da mínima R$9: negocia até a mínima
        ok(!RotaNegociaPolicy.needs(800, new BigDecimal("3"), false), "5.87: R$8 a 2,67/km aceita direto"); ok(RotaNegociaPolicy.needs(800, new BigDecimal("4"), false), "R$8 a 2,00/km negocia até a mínima");
        System.out.println("ok 5.76 Rota: 1,50 só a partir de R$15, abaixo 2,00");
    }
}
