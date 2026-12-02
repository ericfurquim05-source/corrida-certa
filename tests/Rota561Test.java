import br.com.corridacerta.RotaNegociaPolicy;
import java.math.BigDecimal;
/** 5.61: Rota aceita a partir de R$1,65/km; proposta = oferta + 25% (até R$2,10/km), só se chega no R$/km de aceitar. */
public class Rota561Test {
    public static void main(String[] a) {
        RotaNegociaPolicy.acceptRateCents = 180; RotaNegociaPolicy.carRateCents = 137;
        BigDecimal km = new BigDecimal("10");
        if (!RotaNegociaPolicy.needs(1500, km, false)) throw new AssertionError("R$1,50/km negocia");
        if (RotaNegociaPolicy.target(km, false, 1000, 180) != 1800) throw new AssertionError("pede R$1,80/km: " + RotaNegociaPolicy.target(km, false, 1000, 180));
        if (RotaNegociaPolicy.needs(1090, km, false)) throw new AssertionError("5.82: abaixo de 1,10 não propõe");
        if (RotaNegociaPolicy.needs(1800, km, false)) throw new AssertionError("1,80 aceita");
        RotaNegociaPolicy.needs(500, new BigDecimal("3"), false);
        if (RotaNegociaPolicy.target(new BigDecimal("3"), false, 1000, 180) != 1000) throw new AssertionError("mínimo R$10");
        RotaNegociaPolicy.carRateCents = 200;
        if (!RotaNegociaPolicy.needs(1900, km, false) || RotaNegociaPolicy.target(km, false, 1000, 180) != 2000) throw new AssertionError("modo carro maior vale");
        System.out.println("ok rota 1,50 -> 1,80 5.62");
    }
}
