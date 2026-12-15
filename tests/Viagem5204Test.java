import br.com.corridacerta.Rota77Finance;
import java.io.File;
import java.nio.file.Files;
import org.json.*;
/** 5.204 (Eric, 15/12 13:09): viagem a Gramado (14 e 15/12) como gasto: 150% da bateria (67,4 kWh) a R$2,10/kWh = R$141; os km saem da conta do km. */
public class Viagem5204Test {
    public static void main(String[] a) throws Exception {
        File dir = Files.createTempDirectory("viagem").toFile();
        JSONObject data = new JSONObject().put("schema", 1).put("start_day", "2026-11-09").put("days", new JSONObject())
            .put("profiles", new JSONArray().put(new JSONObject().put("effective", "2026-11-09").put("weekly_cents", 150000).put("tank_cents", 169).put("tank_litres", 1).put("tank_km", 6).put("monthly_cents", 0)));
        Files.write(new File(dir, "rota77_finance_v1.json").toPath(), data.toString().getBytes("UTF-8"));
        Rota77Finance f = new Rota77Finance(dir, 1797360000000L, 0);
        if (Math.abs(1.5 * 44.9 * 210 - 14143) > 1) throw new AssertionError("conta da energia");
        if (Rota77Finance.VIAGEM_1214_CENTS + Rota77Finance.VIAGEM_1215_CENTS != 14100) throw new AssertionError("total R$141");
        if (!f.viagem20261215()) throw new AssertionError("não lançou");
        if (f.extras("2026-12-14") != 7400 || f.extras("2026-12-15") != 6700) throw new AssertionError("gastos: " + f.extras("2026-12-14") + " " + f.extras("2026-12-15"));
        if (f.personalKm("2026-12-14") != 220 || f.personalKm("2026-12-15") != 200) throw new AssertionError("km fora: " + f.personalKm("2026-12-14") + " " + f.personalKm("2026-12-15"));
        if (f.viagem20261215()) throw new AssertionError("rodou duas vezes");
        if (f.extras("2026-12-15") != 6700) throw new AssertionError("duplicou");
        // 5.205: quem instalou a 5.204 (R$106 e R$96 já lançados): troca pelos valores novos, sem somar km de novo
        File d2 = Files.createTempDirectory("viagem2").toFile();
        JSONObject ex = new JSONObject().put("2026-12-14", new JSONArray().put(new JSONObject().put("cents", 2500).put("note", "almoço")).put(new JSONObject().put("cents", 10600).put("note", "energia da viagem a Gramado (220 km)").put("cat", "viagem")))
            .put("2026-12-15", new JSONArray().put(new JSONObject().put("cents", 9600).put("note", "energia da volta por Novo Hamburgo (200 km)").put("cat", "viagem")));
        JSONObject d204 = new JSONObject(data.toString()).put("extras", ex).put("viagem_20261215", true).put("personal_km", new JSONObject().put("2026-12-14", 220).put("2026-12-15", 200));
        Files.write(new File(d2, "rota77_finance_v1.json").toPath(), d204.toString().getBytes("UTF-8"));
        Rota77Finance g = new Rota77Finance(d2, 1797360000000L, 0);
        if (!g.viagem20261215()) throw new AssertionError("não corrigiu a 5.204");
        if (g.extras("2026-12-14") != 9900 || g.extras("2026-12-15") != 6700) throw new AssertionError("corrigido: " + g.extras("2026-12-14") + " " + g.extras("2026-12-15"));
        if (g.personalKm("2026-12-14") != 220 || g.personalKm("2026-12-15") != 200) throw new AssertionError("km somou de novo: " + g.personalKm("2026-12-14"));
        String pn = new String(Files.readAllBytes(new File("src/br/com/corridacerta/Painel.java").toPath()), "UTF-8");
        if (!pn.contains("book().viagem20261215()")) throw new AssertionError("Painel não chama");
        System.out.println("ok 5.205 viagem de Gramado como gasto (R$141 a R$2,10/kWh) e km fora da conta");
    }
}
