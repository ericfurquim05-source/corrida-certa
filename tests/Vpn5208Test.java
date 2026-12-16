import br.com.corridacerta.*;
import java.nio.file.*;
/** 5.208 (Eric, 16/12 06:10: "o VPN não está funcionando"): 15/12 21:56:27 aceitou no Uber, o corte ligou (99 e Rota) e 73 s depois
 *  "corrida do Uber encerrada (voltou pra tela inicial): internet de volta" — o reconectar da jornada tinha mexido no Uber 1 s depois do aceite. */
public class Vpn5208Test {
    public static void main(String[] a) throws Exception {
        long t = 1_800_000_000_000L;
        if (Uber.homeEnds(0, t, t + 73_000)) throw new AssertionError("73 s depois do aceite não solta mais");
        if (Uber.homeEnds(t + 200_000, t, t + 300_000)) throw new AssertionError("viu tela da viagem há 100 s: continua em corrida");
        if (!Uber.homeEnds(t + 60_000, t, t + 60_000 + 241_000)) throw new AssertionError("4 min na tela inicial sem viagem: solta");
        String c = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Conecta.java")), "UTF-8");
        if (!c.contains("if (online && Jornada.busy(s, System.currentTimeMillis())) { running = false;")) throw new AssertionError("reconectar para em corrida");
        String u = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Uber.java")), "UTF-8");
        if (!u.contains("homeEnds(tripAt, uberSince, now)")) throw new AssertionError("Uber usa a regra nova");
        System.out.println("ok 5.208 corte não solta no meio da corrida do Uber; reconectar não mexe nos apps em corrida");
    }
}
