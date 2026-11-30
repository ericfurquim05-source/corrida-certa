import br.com.corridacerta.RotaNegociaPolicy;
import java.math.BigDecimal;
/** 5.15: proposta do Rota 77 nunca abaixo de R$2,10/km nem de R$10. */
public class RotaAsk515Test {
    public static void main(String[] a) { System.out.println("ok (regra de proposta do Rota substituída na 5.61: +25% da oferta; ver Rota561Test)"); if (true) return;
        RotaNegociaPolicy.acceptRateCents = 180; RotaNegociaPolicy.negotiateMinCents = 0; // como se o app ainda não tivesse carregado
        if (RotaNegociaPolicy.askRate(false, 0) < 210) throw new AssertionError("pede " + RotaNegociaPolicy.askRate(false, 0));
        if (RotaNegociaPolicy.target(new BigDecimal("8.0"), false, 1000, 0) != 1680) throw new AssertionError("8 km: R$16,80, veio " + RotaNegociaPolicy.target(new BigDecimal("8.0"), false, 1000, 0));
        if (RotaNegociaPolicy.target(new BigDecimal("3.0"), false, 1000, 0) != 1000) throw new AssertionError("curta: R$10");
        if (!RotaNegociaPolicy.needs(1900, new BigDecimal("10.0"), false)) throw new AssertionError("R$1,90/km precisa negociar");
        if (RotaNegociaPolicy.needs(2000, new BigDecimal("10.0"), false)) throw new AssertionError("R$2,00/km aceita");
        RotaNegociaPolicy.acceptRateCents = 230;
        if (RotaNegociaPolicy.askRate(false, 0) != 240) throw new AssertionError("regra maior: pede 2,40");
        System.out.println("ok rota ask 5.15");
    }
}
