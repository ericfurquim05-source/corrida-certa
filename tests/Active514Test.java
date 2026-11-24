import br.com.corridacerta.*;
import org.json.*;
import java.io.File;
import java.nio.file.*;
/** 5.14: corrida do Rota em andamento: só conta com a tela da viagem vista há pouco; devolve o texto (embarque e destino). */
public class Active514Test {
    public static void main(String[] a) throws Exception {
        File dir = Files.createTempDirectory("active").toFile();
        long now = System.currentTimeMillis(), m = 60_000L;
        String fp = "recusar r$ 17,40 r$ 2,05/km 5,0 (3,62 km) r. alfredo jaeger, 323 - olarias 12 min (4,87 km) r. saldanha marinho, 770 - centro, lajeado 77promo";
        JSONArray offers = new JSONArray()
            .put(new JSONObject().put("id", "a").put("state", "finalizada").put("confirmed_at", now - 50 * m).put("finished_at", now - 40 * m).put("fingerprint", "velha"))
            .put(new JSONObject().put("id", "b").put("state", "aceita").put("confirmed_at", now - 8 * m).put("trip_seen_at", now - 2 * m).put("fingerprint", fp))
            .put(new JSONObject().put("id", "c").put("state", "expirada").put("first_seen", now - m).put("fingerprint", "nova oferta"));
        JSONObject data = new JSONObject().put("schema", 3).put("offers", offers).put("shifts", new JSONArray());
        Files.write(new File(dir, "rota77_ledger_v3.json").toPath(), data.toString().getBytes("UTF-8"));
        Rota77Ledger l = new Rota77Ledger(dir);
        if (l.activeRideSince(now) != now - 8 * m) throw new AssertionError("em corrida");
        if (!l.activeRideText(now).equals(fp)) throw new AssertionError("texto");
        Geo.Trip t = Geo.parse(l.activeRideText(now));
        if (!t.dest.startsWith("r. saldanha marinho")) throw new AssertionError("destino: " + t.dest);
        if (l.activeRideSince(now + 30 * m) != 0) throw new AssertionError("tela da viagem sumiu há 32 min: não está mais em corrida");
        if (l.activeRideSince(now + 100 * m) != 0) throw new AssertionError("mais de 90 min");
        System.out.println("ok active 5.14");
    }
}
