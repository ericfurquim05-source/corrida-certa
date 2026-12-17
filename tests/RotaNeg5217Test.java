import br.com.corridacerta.*;
/** 5.217 (diagnóstico 17/12 07:11): no pico o Rota não negociava abaixo de R$1,90/km ("não vale negociar"), mesmo sem pico na régua única. */
public class RotaNeg5217Test {
    public static void main(String[] a) {
        Negocia99.reguaOn = true; Negocia99.picoOn = true; Negocia99.peakNow = true; Negocia99.picoNegFromCents = 190;
        if (RotaNegociaPolicy.negotiateFromNow() != 150) throw new AssertionError("régua única: negocia a partir de R$1,50/km no pico também: " + RotaNegociaPolicy.negotiateFromNow());
        Negocia99.reguaOn = false;
        if (RotaNegociaPolicy.negotiateFromNow() != 190) throw new AssertionError("sem régua única continua a regra antiga do pico");
        System.out.println("ok 5.217 Rota negocia a partir de R$1,50/km (sem pico)");
    }
}
