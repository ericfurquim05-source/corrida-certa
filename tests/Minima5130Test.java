import br.com.corridacerta.Negocia99;
/** 5.130 (Eric, 07/12 17:00): o Rota aceitou R$7,23 fora do pico (uns R$2/km), porque valia a mínima do Rota (R$7) e não a do app.
 *  Agora fora do pico a mínima é R$8,50 na 99 e no Rota; abaixo disso só corrida curta a R$2,50/km ou mais. */
public class Minima5130Test {
    public static void main(String[] a) {
        if (Negocia99.FORA_MIN_5130 != 850) throw new AssertionError("mínima R$8,50");
        Negocia99.foraMinCents = Negocia99.FORA_MIN_5130; Negocia99.picoMinCents = 1000;
        if (Negocia99.rotaMinCents(false, 700) != 850) throw new AssertionError("fora do pico com mínima do Rota R$7: tem que valer R$8,50");
        if (Negocia99.rotaMinCents(true, 700) != 1000) throw new AssertionError("pico: R$10");
        long min = Negocia99.rotaMinCents(false, 700);
        // R$7,23 em 3,5 km = R$2,07/km: abaixo da mínima e abaixo de R$2,50/km -> não é a curta que aceita
        if (7.23 >= min / 100.0) throw new AssertionError("R$7,23 passou da mínima");
        if (7.23 / 3.5 >= 2.50) throw new AssertionError("conta errada");
        // R$8,50 a R$8,90 passam pela mínima (Eric: "beleza")
        if (850 < min || 890 < min) throw new AssertionError("R$8,50/8,90 tem que passar");
        System.out.println("ok 5.130 mínima fora do pico R$8,50 no Rota e na 99");
    }
}
