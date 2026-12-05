import br.com.corridacerta.Rota77Finance;
import java.io.File;
import java.nio.file.Files;
public class Comida5106Test {
    public static void main(String[] a) throws Exception {
        File dir = Files.createTempDirectory("fin").toFile();
        Rota77Finance f = new Rota77Finance(dir, System.currentTimeMillis(), 0);
        if (!f.fixGastos20261204() || f.fixGastos20261204()) throw new AssertionError("uma vez só");
        f.addExtra("2026-12-05", 1800, "lanche", "alimentacao");
        f.addExtra("2026-12-05", 5000, "lavagem");
        org.json.JSONObject c = f.extrasByCat("2026-12-01", "2026-12-31");
        if (c.optLong("alimentacao") != 4300 || c.optLong("energetico") != 12500 || c.optLong("") != 5000) throw new AssertionError(c.toString());
        if (f.extras("2026-12-04") != 15000) throw new AssertionError("custos do dia 04/12: " + f.extras("2026-12-04"));
        System.out.println("ok 5.106 alimentação lançada de verdade");
    }
}
