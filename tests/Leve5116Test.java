import br.com.corridacerta.Rota77Ledger;
import java.io.File;
import java.nio.file.Files;
import org.json.*;

/** 5.116 (Eric, 05/12 21:46: "o app tá pesando no celular"): com o histórico do Eric (~1.700 ofertas do Rota), as contas do dia
 *  copiam só o recente. Tem que manter toda oferta com algo no período (inclusive corrida que começou ontem e terminou hoje). */
public class Leve5116Test {
    public static void main(String[] a) throws Exception {
        File dir = Files.createTempDirectory("leve").toFile();
        long day = 86400000L, today = 1796526000000L; // 05/12/2026 00:00 -03
        JSONArray offers = new JSONArray(); StringBuilder pad = new StringBuilder(); for (int i = 0; i < 600; i++) pad.append('x');
        for (int i = 0; i < 1700; i++) { long t = today - 22 * day + i * (20 * day / 1700); offers.put(new JSONObject().put("id", "o" + i).put("first_seen", t).put("seen", t + 20000).put("state", "expirada").put("price_cents", 1000 + i).put("rate_cents", 150).put("fingerprint", pad.toString())); }
        offers.put(new JSONObject().put("id", "noite").put("first_seen", today - 3 * 3600_000L).put("finished_at", today + 600_000L).put("state", "finalizada").put("price_cents", 2500));
        offers.put(new JSONObject().put("id", "hoje").put("first_seen", today + 9 * 3600_000L).put("state", "finalizada").put("finished_at", today + 9 * 3600_000L + 900_000L).put("price_cents", 1800));
        JSONObject data = new JSONObject().put("schema", 3).put("offers", offers).put("shifts", new JSONArray()).put("daily_totals", new JSONObject());
        Files.write(new File(dir, "rota77_ledger_v3.json").toPath(), data.toString().getBytes("UTF-8"));
        Rota77Ledger l = new Rota77Ledger(dir);
        long from = today - 36 * 3600_000L;
        JSONArray r = l.snapshotRecent(from).getJSONArray("offers");
        boolean noite = false, hoje = false; for (int i = 0; i < r.length(); i++) { String id = r.getJSONObject(i).getString("id"); if (id.equals("noite")) noite = true; if (id.equals("hoje")) hoje = true; if (Rota77Ledger.lastTime(r.getJSONObject(i)) < from) throw new AssertionError("veio oferta velha: " + id); }
        if (!noite || !hoje) throw new AssertionError("perdeu oferta recente: noite=" + noite + " hoje=" + hoje);
        int expect = 0; for (int i = 0; i < offers.length(); i++) if (Rota77Ledger.lastTime(offers.getJSONObject(i)) >= from) expect++;
        if (r.length() != expect) throw new AssertionError("recentes " + r.length() + " de " + expect);
        if (Rota77Ledger.lastTime(new JSONObject().put("rate_cents", 150).put("first_seen", 1796526000000L)) != 1796526000000L) throw new AssertionError("lastTime");
        for (int i = 0; i < 5; i++) { l.snapshot(); l.snapshotRecent(from); }
        long t0 = System.nanoTime(); for (int i = 0; i < 20; i++) l.snapshot(); long full = System.nanoTime() - t0;
        t0 = System.nanoTime(); for (int i = 0; i < 20; i++) l.snapshotRecent(from); long rec = System.nanoTime() - t0;
        System.out.println("ok 5.116 contas do dia copiam " + r.length() + " de " + offers.length() + " ofertas (" + String.format("%.0f", full / (double) rec) + "x mais rápido)");
    }
}
