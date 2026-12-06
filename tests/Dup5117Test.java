import br.com.corridacerta.Rota77Finance;
import java.io.File;
import java.nio.file.Files;
import org.json.*;
/** 5.117 (Eric, 06/12): tira o R$40 do toque duplo de 03/12 e o energético de R$125 lançado duas vezes em 04/12, com os dados reais dele. */
public class Dup5117Test {
    public static void main(String[] a) throws Exception {
        File dir = Files.createTempDirectory("dup").toFile();
        JSONObject ex = new JSONObject("{\"2026-12-02\":[{\"cents\":2500,\"note\":\"lavagem\",\"at\":1796233122848},{\"cents\":2000,\"note\":\"limpeza\",\"at\":1796252101855},{\"cents\":4000,\"note\":\"comida\",\"at\":1796252154908}],"
            + "\"2026-12-03\":[{\"cents\":4000,\"note\":\"\",\"at\":1796316690109},{\"cents\":4000,\"note\":\"\",\"at\":1796316691958}],"
            + "\"2026-12-04\":[{\"cents\":12500,\"note\":\"energético\",\"at\":1796438264673},{\"cents\":2500,\"note\":\"almoço e janta\",\"at\":1796442567882,\"cat\":\"alimentacao\"},{\"cents\":12500,\"note\":\"bala energética\",\"at\":1796442568135,\"cat\":\"energetico\"}]}");
        JSONObject data = new JSONObject().put("schema", 1).put("start_day", "2026-11-09").put("days", new JSONObject())
            .put("profiles", new JSONArray().put(new JSONObject().put("effective", "2026-11-09").put("weekly_cents", 145497).put("tank_cents", 169).put("tank_litres", 1).put("tank_km", 6).put("monthly_cents", 0))).put("extras", ex);
        Files.write(new File(dir, "rota77_finance_v1.json").toPath(), data.toString().getBytes("UTF-8"));
        Rota77Finance f = new Rota77Finance(dir, 1796526000000L, 0);
        if (!f.fixDup20261206()) throw new AssertionError("não tirou nada");
        if (f.extras("2026-12-03") != 4000) throw new AssertionError("03/12: " + f.extras("2026-12-03"));
        if (f.extras("2026-12-04") != 15000) throw new AssertionError("04/12: " + f.extras("2026-12-04"));
        if (f.extras("2026-12-02") != 8500) throw new AssertionError("02/12 mexeu: " + f.extras("2026-12-02"));
        if (f.fixDup20261206()) throw new AssertionError("rodou duas vezes");
        System.out.println("ok 5.117 gastos duplicados de 03 e 04/12 tirados");
    }
}
