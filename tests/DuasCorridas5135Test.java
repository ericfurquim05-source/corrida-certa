import br.com.corridacerta.*;
import org.json.*;
import java.io.File;
import java.nio.file.*;

/** 5.135 (Eric, 07/12 20:49–21:01: "tava fazendo uma corrida do 99 e aceitou uma corrida do Rota"; "tem que parar de aceitar corrida nos dois lugares").
 *  Às 20:49:07 o app tocou no aceitar do Rota (R$15,61 pra Olarias) com a 99 na frente. A tela da viagem do Rota nunca apareceu, então
 *  para o app não tinha corrida do Rota: às 20:56:51 e 20:58:03 ele seguiu negociando na 99. Agora o toque já conta como corrida do Rota. */
public class DuasCorridas5135Test {
    public static void main(String[] a) throws Exception {
        long m = 60_000L, tap = 1796687347000L; // 07/12 20:49:07
        String fp = "recusar r$ 15,61 r$ 2,12/km 1.1x 5,0 (2,80 km) av. alberto muller, 1151 - carneiros 9 min (4,57 km) terracota residence, r. paulo emilio thiesen, 1198 - olarias, lajeado negocia 77 dinheiro aceitar por r$ 15,61  16,39 17,17 17,95 oferta customizada os 802236382 mapa do google";

        // 1) o toque pendente no Rota (estado "tentativa", sem viagem vista)
        File dir = Files.createTempDirectory("duas").toFile();
        JSONArray offers = new JSONArray()
            .put(new JSONObject().put("id", "velha").put("state", "finalizada").put("confirmed_at", tap - 100 * m).put("finished_at", tap - 80 * m).put("click_sent_at", tap - 101 * m).put("first_seen", tap - 101 * m))
            .put(new JSONObject().put("id", "d30c").put("order", "802236382").put("state", "tentativa").put("first_seen", tap - 1000).put("click_sent_at", tap).put("attempts", 1).put("price_cents", 1561).put("fingerprint", fp));
        Files.write(new File(dir, "rota77_ledger_v3.json").toPath(), new JSONObject().put("schema", 3).put("offers", offers).put("shifts", new JSONArray()).toString().getBytes("UTF-8"));
        Rota77Ledger l = new Rota77Ledger(dir);
        if (l.pendingTapSince(tap + 7 * m + 44_000L) != tap) throw new AssertionError("20:56:51: o toque das 20:49 ainda tinha que contar como corrida do Rota");
        if (l.pendingTapSince(tap + 9 * m) != tap) throw new AssertionError("20:58:03: idem");
        if (!Busy.tapPending(tap, 0, 0, tap + 9 * m)) throw new AssertionError("tapPending 20:58");
        if (l.pendingTapSince(tap + 16 * m) != 0) throw new AssertionError("máximo 15 min sem a viagem aparecer");
        if (l.activeRideSince(tap + 2 * m) != 0) throw new AssertionError("activeRideSince não muda (só viagem vista)");

        // 2) oferta nova do Rota mais de 1 min depois do toque = o toque não pegou
        offers.put(new JSONObject().put("id", "nova").put("state", "observada").put("first_seen", tap + 2 * m).put("fingerprint", "outra"));
        Files.write(new File(dir, "rota77_ledger_v3.json").toPath(), new JSONObject().put("schema", 3).put("offers", offers).put("shifts", new JSONArray()).toString().getBytes("UTF-8"));
        l = new Rota77Ledger(dir);
        if (l.pendingTapSince(tap + 3 * m) != 0) throw new AssertionError("o Rota mostrou outra oferta 2 min depois: o toque não virou corrida");
        if (Busy.tapPending(tap, tap + 2 * m, 0, tap + 3 * m)) throw new AssertionError("tapPending com oferta nova");
        if (!Busy.tapPending(tap, tap + 30_000L, 0, tap + 3 * m)) throw new AssertionError("oferta vista 30 s depois do toque (a mesma ainda na tela) não solta");
        if (Busy.tapPending(tap, 0, tap + 1000, tap + 3 * m)) throw new AssertionError("Liberar agora depois do toque solta");

        // 3) o toque que virou viagem confirmada passa a valer pelo activeRideSince
        File dir2 = Files.createTempDirectory("duas2").toFile();
        JSONArray o2 = new JSONArray().put(new JSONObject().put("id", "x").put("state", "aceita").put("first_seen", tap - 1000).put("click_sent_at", tap).put("confirmed_at", tap + 20_000L).put("trip_seen_at", tap + 60_000L).put("fingerprint", fp));
        Files.write(new File(dir2, "rota77_ledger_v3.json").toPath(), new JSONObject().put("schema", 3).put("offers", o2).put("shifts", new JSONArray()).toString().getBytes("UTF-8"));
        Rota77Ledger l2 = new Rota77Ledger(dir2);
        if (l2.pendingTapSince(tap + 2 * m) != 0) throw new AssertionError("toque confirmado não é mais pendente");
        if (l2.activeRideSince(tap + 2 * m) <= 0) throw new AssertionError("viagem confirmada é corrida do Rota");
        if (l2.lastConfirmedAt() != tap + 20_000L) throw new AssertionError("lastConfirmedAt");

        // 4) aceite na 99 (app ou na mão) trava o Rota até a 99 mostrar outra oferta, a corrida aparecer ou 25 min
        long t99 = tap + 60 * m;
        Busy.acceptedReal99(t99, 1217);
        if (!Busy.pendingAsk99(t99 + 10 * m)) throw new AssertionError("10 min depois de aceitar na 99 o Rota tinha que seguir travado");
        Busy.saw99Price(1217, t99 + 30_000L);
        if (!Busy.pendingAsk99(t99 + 60_000L)) throw new AssertionError("a própria oferta aceita na tela não solta");
        Busy.saw99Price(905, t99 + 40_000L);
        if (Busy.pendingAsk99(t99 + 60_000L)) throw new AssertionError("outra oferta da 99 = está livre");

        // 5) tela de corrida da 99 (usada pelo Rota antes de aceitar)
        if (!Receipt99.tripText(Receipt99.normalized("Iniciar corrida  Passageiro Ana"))) throw new AssertionError("tripText iniciar");
        if (!Receipt99.tripText(Receipt99.normalized("A caminho do embarque • R. Ceará"))) throw new AssertionError("tripText a caminho");
        if (Receipt99.tripText(Receipt99.normalized("Seus ganhos R$79,16 Você está online"))) throw new AssertionError("tela inicial não é corrida");
        if (Receipt99.tripText(Receipt99.normalized("Aceitar por R$9,09 negocia dinheiro"))) throw new AssertionError("oferta não é corrida");

        // 6) a voz: "Corrida do Rota, 15 reais e 61, a 2 e 12 o km, pra Olarias"
        String v = Voz.corrida("do Rota", 1561, 212, VoltaCentro.destName(fp));
        if (!v.equals("Corrida do Rota, 15 reais e 61, a 2 e 12 o km, pra Olarias")) throw new AssertionError("voz Rota: " + v);
        String v2 = Voz.corrida("da 99", 1700, 180, "Florestal");
        if (!v2.equals("Corrida da 99, 17 reais, a 1 e 80 o km, pra Florestal")) throw new AssertionError("voz 99: " + v2);
        if (!Voz.corrida("da 99", 1005, 205, null).equals("Corrida da 99, 10 reais e 5, a 2 e 05 o km")) throw new AssertionError("voz sem destino: " + Voz.corrida("da 99", 1005, 205, null));
        if (!Voz.rate(200).equals("2 reais")) throw new AssertionError("rate redondo");
        System.out.println("ok 5.135 uma corrida por vez: toque no Rota trava a 99; aceite na 99 trava o Rota; voz: " + v);
    }
}
