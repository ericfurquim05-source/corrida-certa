import br.com.corridacerta.Busy;
/** 5.133 (Eric, 07/12 19:08): pediu R$11,11 na 99 (oferta R$8,11), o passageiro aceitou; a tela da viagem da 99 só apareceu 19:15:54
 *  e às 19:15:33 o Rota aceitou outra. O pedido tem que travar o Rota até a 99 mostrar outra oferta ou a corrida aparecer. */
public class Pedido5133Test {
    public static void main(String[] a) {
        long t0 = 1796681315000L;
        Busy.asked99(t0); Busy.askValues(811, 1111);
        if (!Busy.pendingAsk99(t0 + 7 * 60_000L)) throw new AssertionError("7 min depois do pedido (19:15) o Rota tinha que estar travado");
        Busy.saw99Price(1111, t0 + 20_500L); // a própria corrida aceita na tela
        if (!Busy.pendingAsk99(t0 + 60_000L)) throw new AssertionError("ver o valor pedido não libera");
        Busy.saw99Price(812, t0 + 30_000L);
        if (!Busy.pendingAsk99(t0 + 60_000L)) throw new AssertionError("ver a mesma oferta não libera");
        Busy.saw99Price(1450, t0 + 5_000L);
        if (!Busy.pendingAsk99(t0 + 60_000L)) throw new AssertionError("outra oferta nos primeiros 20 s não libera");
        Busy.saw99Price(1450, t0 + 40_000L);
        if (Busy.pendingAsk99(t0 + 60_000L)) throw new AssertionError("outra oferta depois do pedido = pedido não pegou: libera");
        long t1 = t0 + 3_600_000L; Busy.asked99(t1);
        if (Busy.pendingAsk99(t1 + 26 * 60_000L)) throw new AssertionError("máximo 25 min");
        System.out.println("ok 5.133 pedido na 99 trava o Rota até resolver");
    }
}
