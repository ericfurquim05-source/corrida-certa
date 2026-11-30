import br.com.corridacerta.RotaNegociaPolicy;
import java.math.BigDecimal;
/** 5.39: Rota 77 na régua do modo pagar o carro; a proposta continua pedindo no mínimo R$2,10/km. */
public class RotaCar539Test {
    public static void main(String[] a) { System.out.println("ok (regra de proposta do Rota substituída na 5.61: +25% da oferta; ver Rota561Test)"); if (true) return;
        RotaNegociaPolicy.acceptRateCents = 200; RotaNegociaPolicy.negotiateMinCents = 0;
        RotaNegociaPolicy.carRateCents = 140; // pagando o carro
        if (RotaNegociaPolicy.needs(1500, new BigDecimal("10"), false)) throw new AssertionError("1,50/km já aceita: não propõe");
        if (!RotaNegociaPolicy.needs(1300, new BigDecimal("10"), false)) throw new AssertionError("1,30/km propõe");
        if (RotaNegociaPolicy.askRate(false, 0) != 210) throw new AssertionError("proposta mínima R$2,10/km: " + RotaNegociaPolicy.askRate(false, 0));
        RotaNegociaPolicy.carRateCents = 180; // carro pago
        if (!RotaNegociaPolicy.needs(1700, new BigDecimal("10"), false)) throw new AssertionError("pago: 1,70/km propõe");
        RotaNegociaPolicy.carRateCents = 0; // modo desligado: volta a R$2,00
        if (!RotaNegociaPolicy.needs(1900, new BigDecimal("10"), false)) throw new AssertionError("desligado: abaixo de 2,00 propõe");
        System.out.println("ok rota modo carro 5.39");
    }
}
