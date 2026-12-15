import br.com.corridacerta.Rota77Finance;
import java.io.File;
import java.nio.file.Files;
import org.json.*;
/** 5.204 (Eric, 15/12 13:09): viagem a Gramado (14 e 15/12) como gasto: 150% da bateria (67,4 kWh) a R$3,00/kWh = R$202; os km saem da conta do km. */
public class Viagem5204Test {
    public static void main(String[] a) throws Exception {
        File dir = Files.createTempDirectory("viagem").toFile();
        JSONObject data = new JSONObject().put("schema", 1).put("start_day", "2026-11-09").put("days", new JSONObject())
            .put("profiles", new JSONArray().put(new JSONObject().put("effective", "2026-11-09").put("weekly_cents", 150000).put("tank_cents", 169).put("tank_litres", 1).put("tank_km", 6).put("monthly_cents", 0)));
        Files.write(new File(dir, "rota77_finance_v1.json").toPath(), data.toString().getBytes("UTF-8"));
        Rota77Finance f = new Rota77Finance(dir, 1797360000000L, 0);
        if (Math.abs(1.5 * 44.9 * 300 - 20205) > 1) throw new AssertionError("conta da energia");
        if (Rota77Finance.VIAGEM_1214_CENTS + Rota77Finance.VIAGEM_1215_CENTS != 20200) throw new AssertionError("total R$202");
        if (!f.viagem20261215()) throw new AssertionError("não lançou");
        if (f.extras("2026-12-14") != 10600 || f.extras("2026-12-15") != 9600) throw new AssertionError("gastos: " + f.extras("2026-12-14") + " " + f.extras("2026-12-15"));
        if (f.personalKm("2026-12-14") != 220 || f.personalKm("2026-12-15") != 200) throw new AssertionError("km fora: " + f.personalKm("2026-12-14") + " " + f.personalKm("2026-12-15"));
        if (f.viagem20261215()) throw new AssertionError("rodou duas vezes");
        if (f.extras("2026-12-15") != 9600) throw new AssertionError("duplicou");
        String pn = new String(Files.readAllBytes(new File("src/br/com/corridacerta/Painel.java").toPath()), "UTF-8");
        if (!pn.contains("book().viagem20261215()")) throw new AssertionError("Painel não chama");
        System.out.println("ok 5.204 viagem de Gramado como gasto (R$202) e km fora da conta");
    }
}
