import br.com.corridacerta.*;
import java.nio.file.*;
/** 5.168 (Eric, 09/12 18:09): aceitou o Rota de R$9,42 às 18:01:54, a internet da 99 e do Uber cortou às 18:02 e voltou às 18:04:55 —
 *  3 min depois do toque, porque a tela de viagem do Rota não apareceu — e às 18:08 vieram ofertas da 99 no meio da corrida.
 *  O corte agora segue a mesma trava da corrida: 15 min depois do toque (ou até a corrida confirmar/terminar, ou chegar oferta nova do Rota). */
public class CorteRota5168Test {
    public static void main(String[] a) throws Exception {
        String s = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Bloqueio.java")), "UTF-8");
        if (!s.contains("TAP_MS = Busy.ROTA_TAP_MS")) throw new AssertionError("corte do toque do Rota = trava da corrida");
        long tap = 1_000_000L, now = tap + 3 * 60_000L + 1000;
        if (!Busy.tapPending(tap, 0, 0, now)) throw new AssertionError("3 min depois do toque a corrida ainda conta");
        if (Bloqueio.want(true, true, false, false, false, tap, now) == 0) throw new AssertionError("e a internet da 99 e do Uber continua cortada");
        if (Busy.tapPending(tap, tap + 61_000L, 0, now)) throw new AssertionError("oferta nova do Rota depois do toque: o toque não pegou, solta");
        System.out.println("ok 5.168 corte do Rota dura o mesmo que a trava (15 min sem tela de viagem)");
    }
}
