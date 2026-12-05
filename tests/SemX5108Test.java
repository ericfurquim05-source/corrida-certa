import br.com.corridacerta.Negocia99;
public class SemX5108Test {
    public static void main(String[] a) {
        long ask = 1_000_000L;
        if (!Negocia99.xBlockedAfterAsk(ask + 5_000, ask)) throw new AssertionError("5 s depois de pedir: sem X");
        if (Negocia99.xBlockedAfterAsk(ask + 26_000, ask)) throw new AssertionError("26 s depois: X liberado");
        if (Negocia99.xBlockedAfterAsk(ask, 0)) throw new AssertionError("sem pedido: X liberado");
        System.out.println("ok 5.108 sem X logo depois de pedir valor");
    }
}
