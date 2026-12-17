import br.com.corridacerta.*;
import java.nio.file.*;
/** 5.218 (Eric, 17/12 07:27): "quanto tempo tu esperou e quanto tempo tu trabalhou". */
public class Espera5218Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        ok(Jornada.rideEnds("rota77", "FINALIZADA e contabilizada: OS 1 R$17,27") && Jornada.rideEnds("99", "RECIBO contabilizado: R$7,81 • x")
            && Jornada.rideEnds("uber", "corrida do Uber salva nos ganhos e no Histórico: R$13") && Jornada.rideEnds("uber", "corrida do Uber encerrada (cancelada ou voltou pra tela inicial): internet de volta")
            && Jornada.rideEnds("rota77", "corrida sem conclusão vista: OS 806912039 R$16,49 [sem conclusão] • tela de viagem de outra OS"), "fins de corrida");
        ok(!Jornada.rideEnds("rota77", "viagem ativa: OS 1") && !Jornada.rideEnds("99", "oferta vista: R$9"), "não é fim");
        long t = 1_800_000_000_000L;
        ok(Jornada.rideAdd(t, t + 12 * 60_000) == 12 * 60_000, "12 min de corrida");
        ok(Jornada.rideAdd(t, t + 5 * 3600_000L) == Jornada.RIDE_MAX_MS, "fim perdido: no máximo 2 h");
        ok(Jornada.rideAdd(0, t) == 0, "sem início não soma");
        ok(Jornada.curto(80 * 60_000) .equals("1h20") && Jornada.curto(45 * 60_000).equals("45 min"), "formato");
        String p = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Painel.java")), "UTF-8");
        ok(p.contains("jornadaSplit = text(Jornada.split(this,"), "aparece na jornada");
        System.out.println("ok 5.218 jornada separa em corrida e esperando");
    }
}
