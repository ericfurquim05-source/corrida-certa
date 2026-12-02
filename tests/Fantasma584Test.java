import br.com.corridacerta.Rota77Ledger;
import org.json.*;
import java.io.File;
public class Fantasma584Test {
    public static void main(String[] a) throws Exception {
        File dir = java.nio.file.Files.createTempDirectory("f584").toFile();
        Rota77Ledger l = new Rota77Ledger(dir);
        long m = 60000L, t0 = 1796220000000L;
        java.lang.reflect.Field f = Rota77Ledger.class.getDeclaredField("data"); f.setAccessible(true); JSONObject d = (JSONObject) f.get(l);
        JSONArray offs = d.optJSONArray("offers"); if (offs == null) { offs = new JSONArray(); d.put("offers", offs); }
        offs.put(new JSONObject().put("id", "real").put("state", "finalizada").put("confirmed_at", t0).put("finished_at", t0 + 18 * m).put("fingerprint", "(3 km) (4 km)"));
        offs.put(new JSONObject().put("id", "fantasma").put("state", "aceita").put("confirmed_at", t0 + 1000).put("trip_seen_at", t0 + 2000).put("fingerprint", "(5 km) (9 km)"));
        if (l.activeRideSince(t0 + 22 * m) != 0) throw new AssertionError("aceite fantasma ainda travando: " + l.activeRideSince(t0 + 22 * m));
        System.out.println("ok 5.84 aceite fantasma do Rota não trava a 99");
    }
}
