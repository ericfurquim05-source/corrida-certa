import br.com.corridacerta.Negocia99;

/** 5.126 (Eric, 07/12 11:57): no pico entrou uma corrida de R$6,25. O app tinha aberto o lápis para pedir R$10, deu 4 toques no
 *  "+0,5" (em 932,1764, embaixo, onde fica o "Aceitar por") e a tela "Sua oferta" fechou no meio: o toque caiu no Aceitar.
 *  Agora, quando o "+0,5" está na altura do Aceitar (ou não se sabe onde o Aceitar estava), é um toque por vez com leitura fresca. */
public class Seguro5126Test {
    public static void main(String[] a) {
        int[] aceitar = {1715, 1815};
        if (!Negocia99.underAccept(1764, aceitar)) throw new AssertionError("+0,5 na altura do Aceitar tem que ser perigoso");
        if (!Negocia99.underAccept(1764, null)) throw new AssertionError("sem saber onde está o Aceitar, é perigoso");
        if (Negocia99.underAccept(1100, aceitar)) throw new AssertionError("+0,5 longe do Aceitar não é perigoso");
        if (Negocia99.FRESH_MS > 1000) throw new AssertionError("leitura tem que ser de menos de 1 s");
        if (Negocia99.GOAL_5126 != 620000) throw new AssertionError("meta 5.126: R$6.200 (sobrar R$1.800)");
        if (Negocia99.GOAL_5127 != 659000) throw new AssertionError("meta 5.127: R$6.590 (1.800 + 4.790)");
        System.out.println("ok 5.126 toque seguro no +0,5 e meta R$6.200");
    }
}
