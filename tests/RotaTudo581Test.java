import br.com.corridacerta.*;
import java.math.BigDecimal;
public class RotaTudo581Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) {
        RotaNegociaPolicy.acceptRateCents = 150; RotaNegociaPolicy.carRateCents = 165; RotaNegociaPolicy.maxRaisePct = 100;
        RotaNegociaPolicy.shortRuleOn = true; RotaNegociaPolicy.minFareCents = 900; RotaNegociaPolicy.shortFareCents = 1500; RotaNegociaPolicy.shortRateCents = 200; RotaNegociaPolicy.negTargetCents = 200;
        // R$17 em 10 km (1,70/km): já paga o aceite (1,65), mas tem Negocia -> propõe R$20 (2,00/km)
        ok(RotaNegociaPolicy.needs(1700, new BigDecimal("10"), false), "negocia mesmo pagando o aceite");
        ok(RotaNegociaPolicy.target(new BigDecimal("10"), false, 900, 150, 1700) == 2000, "pede R$20");
        // R$21 em 10 km: já paga 2,00 -> aceita direto
        ok(!RotaNegociaPolicy.needs(2100, new BigDecimal("10"), false), "2,10/km aceita");
        // pico: alvo R$2,50/km
        RotaNegociaPolicy.carRateCents = 250; RotaNegociaPolicy.negTargetCents = 250; RotaNegociaPolicy.shortRuleOn = false;
        ok(RotaNegociaPolicy.target(new BigDecimal("8"), false, 1200, 150, 1600) == 2000, "pico pede R$20 em 8 km: " + RotaNegociaPolicy.target(new BigDecimal("8"), false, 1200, 150, 1600));
        // abaixo de 1,50 não negocia
        ok(!RotaNegociaPolicy.needs(1000, new BigDecimal("10"), false), "1,00 não negocia"); ok(RotaNegociaPolicy.needs(1400, new BigDecimal("10"), false), "1,40 negocia");
        System.out.println("ok 5.81 Rota negocia tudo");
    }
}
