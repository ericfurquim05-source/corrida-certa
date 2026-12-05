import br.com.corridacerta.Negocia99;
import br.com.corridacerta.RotaNegociaPolicy;
import java.math.BigDecimal;
/** 5.112: no Rota, no pico, só negocia a partir de R$1,70/km; fora do pico segue a partir de R$1,10/km. */
public class RotaPico5112Test {
    public static void main(String[] a) {
        RotaNegociaPolicy.minFareCents = 920; RotaNegociaPolicy.carRateCents = 232; RotaNegociaPolicy.negTargetCents = 240;
        Negocia99.picoOn = true; Negocia99.peakNow = true; Negocia99.idleNow = false; Negocia99.picoNegFromCents = 170;
        if (RotaNegociaPolicy.needs(1200, new BigDecimal("10"), false)) throw new AssertionError("pico: R$1,20/km no Rota não negocia");
        if (RotaNegociaPolicy.needs(1690, new BigDecimal("10"), false)) throw new AssertionError("pico: R$1,69/km no Rota não negocia");
        if (!RotaNegociaPolicy.needs(1750, new BigDecimal("10"), false)) throw new AssertionError("pico: R$1,75/km no Rota negocia");
        if (!RotaNegociaPolicy.needs(800, new BigDecimal("3"), false)) throw new AssertionError("pico: curta R$8 a 2,67/km negocia até a mínima");
        Negocia99.peakNow = false;
        if (!RotaNegociaPolicy.needs(1200, new BigDecimal("10"), false)) throw new AssertionError("fora do pico: R$1,20/km negocia");
        System.out.println("ok 5.112 Rota no pico negocia a partir de R$1,70/km");
    }
}
