import br.com.corridacerta.*;
import java.math.BigDecimal;
public class RotaCurta575Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) {
        RotaNegociaPolicy.acceptRateCents = 155; RotaNegociaPolicy.carRateCents = 155; RotaNegociaPolicy.maxRaisePct = 100;
        RotaNegociaPolicy.shortRuleOn = true; RotaNegociaPolicy.minFareCents = 900;
        // R$12 em 8 km (1,50/km): curta -> propõe R$14,80 (1,85/km)
        ok(RotaNegociaPolicy.needs(1200, new BigDecimal("8"), false), "curta 1,50 negocia");
        long t = RotaNegociaPolicy.target(new BigDecimal("8"), false, 900, 155, 1200); ok(t == 1480, "pede 1,85/km: " + t);
        // R$13 em 7 km (1,86/km): curta já paga
        ok(!RotaNegociaPolicy.needs(1300, new BigDecimal("7"), false), "1,86 curta aceita");
        // R$17 em 11 km (1,55/km): R$16+ aceita a 1,55
        ok(!RotaNegociaPolicy.needs(1700, new BigDecimal("10.9"), false), "longa 1,56 aceita");
        // R$8 em 3 km (2,67/km) abaixo da mínima R$9: negocia até a mínima
        ok(RotaNegociaPolicy.needs(800, new BigDecimal("3"), false), "abaixo da mínima negocia");
        System.out.println("ok 5.75 Rota curta");
    }
}
