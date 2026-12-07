import br.com.corridacerta.Rota77Finance;
import br.com.corridacerta.Rota77Ledger;
import java.io.File;
import java.nio.file.Files;
import org.json.*;
/** 5.128 (Eric, 07/12): os 210 km da ida a Esteio em 06/12 são uso pessoal: saem dos km de trabalho, da média e da meta. */
public class Pessoal5128Test {
    public static void main(String[] a) throws Exception {
        File dir = Files.createTempDirectory("pes").toFile();
        JSONObject data = new JSONObject().put("schema", 1).put("start_day", "2026-11-09")
            .put("days", new JSONObject().put("2026-12-06", new JSONObject().put("rota_cents", 30000).put("other99_cents", 20000).put("other_income_cents", 0).put("km", 416).put("extra_cents", 0).put("saved_at", 1L)))
            .put("odometers", new JSONObject().put("2026-12-06", new JSONObject().put("start", 61832).put("end", 62248)))
            .put("profiles", new JSONArray().put(new JSONObject().put("effective", "2026-11-09").put("weekly_cents", 145497).put("tank_cents", 169).put("tank_litres", 1).put("tank_km", 6).put("monthly_cents", 0)));
        Files.write(new File(dir, "rota77_finance_v1.json").toPath(), data.toString().getBytes("UTF-8"));
        Rota77Finance f = new Rota77Finance(dir, 1796526000000L, 0);
        Rota77Ledger l = new Rota77Ledger(dir);
        JSONObject before = f.day("2026-12-06", l);
        if (Math.abs(before.optDouble("km") - 416) > 0.01) throw new AssertionError("antes: " + before.optDouble("km"));
        if (!f.fixPessoal20261206()) throw new AssertionError("não marcou");
        if (f.fixPessoal20261206()) throw new AssertionError("rodou duas vezes");
        JSONObject after = f.day("2026-12-06", l);
        if (Math.abs(after.optDouble("km") - 206) > 0.01) throw new AssertionError("km de trabalho: " + after.optDouble("km"));
        if (Math.abs(after.optDouble("personal_km") - 210) > 0.01) throw new AssertionError("pessoal: " + after.optDouble("personal_km"));
        if (after.optLong("fuel_cents") >= before.optLong("fuel_cents")) throw new AssertionError("energia dos km pessoais ainda nos custos");
        f.personalKm("2026-12-06", 0);
        if (Math.abs(f.day("2026-12-06", l).optDouble("km") - 416) > 0.01) throw new AssertionError("zerar o pessoal tem que voltar os 416 km");
        System.out.println("ok 5.128 06/12: 206 km de trabalho, 210 de uso pessoal");
    }
}
