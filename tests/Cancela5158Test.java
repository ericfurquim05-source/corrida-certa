import br.com.corridacerta.*;
import org.json.*;
import java.io.File;
import java.nio.file.*;
/** 5.158 (Eric, 08/12 23:18: "o app não identifica sozinho quando eu cancelo uma corrida? botão é dificuldade"): a trava e o corte de internet
 *  soltam sozinhos quando a corrida acaba sem recibo: 99 na tela inicial (Buscando) por mais de 1 min; Rota com oferta nova; Uber cancelada ou "Você está online". */
public class Cancela5158Test {
    public static void main(String[] a) throws Exception {
        // 99: tela inicial reconhecida; navegação e espera do passageiro não contam
        String home = "r$3 termina as 21:59 r$5 r$130,62 google finalize 5 solicitacao (oes) comeca amanha 16:00 zeiro sul centro 4/5 solicitacao(oes) ganhe ate r$21 > imigrantes auxiliador buscando";
        String banner = "co olarias anha doo lan m ro soulart florestal google r$0,00 sao cristovao ganhe r$1.000 indicando um motora pra 99! quero indicar";
        String nav = "67 m r. joao pessoa ir mapa do google adicionar um alerta reportar velocidade atual 42 quilometros por hora 70 metros, vire a esquerda na rua joao pessoa";
        String conf = "20:23 om pastor driver moinh0s d'agua google passageiro confirmando 17 buscando sua oferta foi enviada";
        String trip = "a caminho do embarque r. ceara pagamento em dinheiro";
        if (!Receipt99.homeText(home) || !Receipt99.homeText(banner)) throw new AssertionError("tela inicial da 99");
        if (Receipt99.homeText(nav) || Receipt99.homeText(conf) || Receipt99.homeText(trip)) throw new AssertionError("navegação, espera do passageiro e viagem não são tela inicial");
        String r = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Receipt99.java")), "UTF-8");
        if (!r.contains("if(active!=null&&!trip&&home99)") || !r.contains("ms>75000&&leituras>=3")) throw new AssertionError("1 min na tela inicial encerra a corrida");
        if (!r.contains("text.contains(\"voce cancelou\")")) throw new AssertionError("cancelamento pelo motorista");
        // Rota: oferta nova mais de 1 min depois da última tela da viagem = a corrida acabou
        long t = 1_800_000_000_000L, m = 60_000L;
        File dir = Files.createTempDirectory("cancela").toFile();
        JSONArray offers = new JSONArray().put(new JSONObject().put("id", "ride").put("state", "aceita").put("first_seen", t - 10 * m).put("confirmed_at", t - 9 * m).put("trip_seen_at", t - 8 * m).put("fingerprint", "recusar r$ 15,00 (2,0 km) a 20 min (12,0 km) b"));
        Files.write(new File(dir, "rota77_ledger_v3.json").toPath(), new JSONObject().put("schema", 3).put("offers", offers).put("shifts", new JSONArray()).toString().getBytes("UTF-8"));
        if (new Rota77Ledger(dir).activeRideSince(t) <= 0) throw new AssertionError("corrida do Rota em andamento");
        offers.put(new JSONObject().put("id", "nova").put("state", "observada").put("first_seen", t - 2 * m).put("fingerprint", "outra"));
        Files.write(new File(dir, "rota77_ledger_v3.json").toPath(), new JSONObject().put("schema", 3).put("offers", offers).put("shifts", new JSONArray()).toString().getBytes("UTF-8"));
        if (new Rota77Ledger(dir).activeRideSince(t) != 0) throw new AssertionError("oferta nova do Rota 6 min depois da última tela da viagem: acabou");
        // Uber: voltou pra "Você está online" sem tela de viagem por mais de 1 min
        long now = System.currentTimeMillis();
        Uber.accepted(now - 5 * m, 20, "x");
        Uber.screen(null, "voce esta online | oportunidades | pagina inicial", now - 4 * m - 30_000L);
        if (!Uber.inRide(now - 4 * m)) throw new AssertionError("30 s depois do aceite ainda é corrida");
        Uber.screen(null, "voce esta online | oportunidades | pagina inicial", now);
        if (Uber.inRide(now)) throw new AssertionError("Uber de volta na tela inicial: solta");
        Uber.accepted(now, 20, "x"); Uber.screen(null, "viagem cancelada pelo usuario", now + 1000);
        if (Uber.inRide(now + 2000)) throw new AssertionError("Uber cancelada: solta");
        System.out.println("ok 5.158 corrida cancelada solta sozinha (99, Rota e Uber)");
    }
}
