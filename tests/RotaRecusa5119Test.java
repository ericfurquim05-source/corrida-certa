import br.com.corridacerta.Negocia99;
import br.com.corridacerta.RotaNegociaPolicy;
/** 5.119 (Eric, 06/12 17:25–17:26): no pico, oferta do Rota com Negocia a R$0,88 e R$1,21/km ficou parada na tela. Abaixo de R$1,70 no pico é Recusar. */
public class RotaRecusa5119Test {
    public static void main(String[] a) {
        Negocia99.picoOn = true; Negocia99.peakNow = true; Negocia99.picoNegFromCents = 170;
        if (RotaNegociaPolicy.negotiateFromNow() != 170) throw new AssertionError("pico: " + RotaNegociaPolicy.negotiateFromNow());
        Negocia99.peakNow = false;
        if (RotaNegociaPolicy.negotiateFromNow() != RotaNegociaPolicy.NEGOTIATE_FROM_CENTS) throw new AssertionError("fora do pico");
        System.out.println("ok 5.119 Rota no pico recusa abaixo de R$1,70/km");
    }
}
