import br.com.corridacerta.RotaNegociaPolicy;
import java.math.BigDecimal;
/** 5.61: Rota aceita a partir de R$1,65/km; proposta = oferta + 25% (até R$2,10/km), só se chega no R$/km de aceitar. */
public class Rota561Test {
    public static void main(String[] a) {
        RotaNegociaPolicy.acceptRateCents = 165; RotaNegociaPolicy.carRateCents = 137;
        BigDecimal km = new BigDecimal("10");
        // R$15 em 10 km (1,50): +25% = 18,80 >= 16,50 -> propõe 18,80 (até 21,00)
        if (!RotaNegociaPolicy.needs(1500, km, false)) throw new AssertionError("precisa negociar");
        long t = RotaNegociaPolicy.target(km, false, 1000, 165);
        if (t != 1880) throw new AssertionError("pede +25%: " + t);
        // R$12 em 10 km: +25% = 15,00 < 16,50 -> nem propõe
        if (RotaNegociaPolicy.needs(1200, km, false)) throw new AssertionError("com 25% não chega");
        // R$17 em 10 km (1,70) -> aceita, não negocia
        if (RotaNegociaPolicy.needs(1700, km, false)) throw new AssertionError("já aceita");
        // R$16 em 10 km: +25% = 20,00, teto R$2,10/km = 21,00 -> 20,00
        RotaNegociaPolicy.needs(1600, km, false);
        if (RotaNegociaPolicy.target(km, false, 1000, 165) != 2000) throw new AssertionError("+25% abaixo do teto");
        System.out.println("ok rota +25% 5.61");
    }
}
