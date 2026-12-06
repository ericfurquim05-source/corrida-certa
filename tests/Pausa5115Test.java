import br.com.corridacerta.BubbleFace;
import br.com.corridacerta.Negocia99;
/** 5.115 (Eric, 05/12 21:20): a 99 ficou pausada das 18:31 às 21:20 e nada avisava. A bolinha mostra o que está pausado e a voz avisa no máximo a cada 5 min. */
public class Pausa5115Test {
    public static void main(String[] a) {
        if (!"⏸99".equals(BubbleFace.paused(true, false))) throw new AssertionError("99 pausada: " + BubbleFace.paused(true, false));
        if (!"⏸R".equals(BubbleFace.paused(false, true))) throw new AssertionError("Rota pausado");
        if (!"⏸".equals(BubbleFace.paused(false, false))) throw new AssertionError("tudo pausado");
        if (BubbleFace.paused(true, true) != null) throw new AssertionError("tudo ligado mostra o contador");
        if (!Negocia99.pausedWarnDue(1_000_000L, 0)) throw new AssertionError("primeiro aviso");
        if (Negocia99.pausedWarnDue(1_000_000L + 60_000L, 1_000_000L)) throw new AssertionError("não repete em 1 min");
        if (!Negocia99.pausedWarnDue(1_000_000L + 300_000L, 1_000_000L)) throw new AssertionError("repete em 5 min");
        System.out.println("ok 5.115 99 pausada aparece na bolinha e a voz avisa");
    }
}
