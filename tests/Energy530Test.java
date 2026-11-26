import br.com.corridacerta.*;
import java.io.File;
import java.nio.file.Files;
import org.json.JSONObject;
/** 5.30: custo de energia de 19/11 em diante passa a R$1,69/kWh e 6,0 km/kWh (R$0,28/km). */
public class Energy530Test {
    public static void main(String[] a) throws Exception {
        File dir = Files.createTempDirectory("energy").toFile();
        long now = Rota77Finance.time("2026-11-26");
        Rota77Finance f = new Rota77Finance(dir, now, 15000);
        f.configure("2026-11-18", "2026-11-09", 145497, 169, 1.0, 7.4, 15000);
        Rota77Ledger l = new Rota77Ledger(dir);
        f.record("2026-11-20", 20000, 5000, 0, 222, 0);
        if (f.day("2026-11-20", l).getLong("fuel_cents") != Math.round(222 * 169 / 7.4)) throw new AssertionError("antes");
        if (!f.fixEnergy20261126()) throw new AssertionError("primeira vez corrige");
        if (f.fixEnergy20261126()) throw new AssertionError("só uma vez");
        long fuel = f.day("2026-11-20", l).getLong("fuel_cents");
        if (fuel != Math.round(222 * 169 / 6.0)) throw new AssertionError("dia 20: " + fuel);
        if (f.profile("2026-11-27").getDouble("tank_km") != 6.0) throw new AssertionError("daqui pra frente");
        if (f.profile("2026-11-18").getDouble("tank_km") != 7.4) throw new AssertionError("18/11 fica como estava");
        System.out.println("ok energia 5.30: dia 20 = R$" + fuel / 100.0);
    }
}
