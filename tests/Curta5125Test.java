import br.com.corridacerta.Rota77Ledger;
import java.io.File;
import java.nio.file.Files;
import org.json.*;
/** 5.125 (Eric, 07/12): a corrida de 06:28 (R$14,13, 4,6 km, viagem vista 3 min, próxima aceita 8 min depois) ficou "sem conclusão". Agora conta. */
public class Curta5125Test {
    public static void main(String[] a) throws Exception {
        JSONObject r = new JSONObject().put("price_cents", 1413).put("rate_cents", 306);
        long m = Rota77Ledger.minRideMs(r);
        if (m < 240000 || m > 400000) throw new AssertionError("mínimo " + m);
        if (Rota77Ledger.minRideMs(new JSONObject().put("price_cents", 4000).put("rate_cents", 200)) != 600000) throw new AssertionError("longa: 10 min no máximo");
        File dir = Files.createTempDirectory("curta").toFile();
        long conf = 1796636930000L;
        JSONObject o = new JSONObject().put("id", "x1").put("order", "801758057").put("state", "sem conclusão").put("price_cents", 1413).put("rate_cents", 306)
            .put("confirmed_at", conf).put("trip_seen_at", conf + 187000).put("abandoned_at", conf + 505000).put("first_seen", conf - 2000).put("fingerprint", "r$ 14,13");
        JSONObject x = new JSONObject().put("id", "x2").put("order", "801695931").put("state", "sem conclusão").put("price_cents", 950).put("rate_cents", 227)
            .put("confirmed_at", conf - 30000000L).put("trip_seen_at", conf - 30000000L + 44000).put("abandoned_at", conf).put("first_seen", conf - 30000000L);
        Files.write(new File(dir, "rota77_ledger_v3.json").toPath(), new JSONObject().put("schema", 3).put("offers", new JSONArray().put(o).put(x)).put("shifts", new JSONArray()).put("daily_totals", new JSONObject()).toString().getBytes("UTF-8"));
        Rota77Ledger l = new Rota77Ledger(dir);
        int n = l.repairShort20261207(conf + 3600000L);
        if (n != 1) throw new AssertionError("consertou " + n);
        JSONArray all = l.snapshot().getJSONArray("offers");
        for (int i = 0; i < all.length(); i++) { JSONObject y = all.getJSONObject(i);
            if (y.getString("order").equals("801758057") && !"finalizada".equals(y.optString("state"))) throw new AssertionError("06:28 não contou: " + y.optString("state"));
            if (y.getString("order").equals("801695931") && !"sem conclusão".equals(y.optString("state"))) throw new AssertionError("viagem vista 44 s não conta"); }
        if (l.repairShort20261207(conf + 7200000L) != 0) throw new AssertionError("uma vez só");
        System.out.println("ok 5.125 corrida curta com viagem vista conta mesmo sem avaliação");
    }
}
