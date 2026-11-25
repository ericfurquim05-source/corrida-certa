import br.com.corridacerta.*;
import java.io.File;
import java.nio.file.Files;
import org.json.JSONObject;
/** 5.20: o km do GPS do dia entra sozinho no histórico; o km anotado à mão continua valendo por cima. */
public class GpsKm520Test {
    public static void main(String[] a) throws Exception {
        long now = Rota77Finance.time("2026-11-22");
        File dir = Files.createTempDirectory("gpskm").toFile();
        Rota77Finance f = new Rota77Finance(dir, now, 15000);
        Rota77Ledger l = new Rota77Ledger(dir);
        JSONObject d = f.day("2026-11-25", l);
        if (d.optBoolean("km_known")) throw new AssertionError("sem GPS e sem anotação: km desconhecido");
        Files.write(new File(dir, "gps_km.json").toPath(), "{\"2026-11-25\":143.6,\"2026-11-24\":0.4}".getBytes("UTF-8"));
        d = f.day("2026-11-25", l);
        if (!d.optBoolean("km_known") || d.getDouble("km") != 143.6 || !d.optBoolean("km_gps") || d.getLong("fuel_cents") <= 0) throw new AssertionError("GPS: " + d);
        if (f.day("2026-11-24", l).optBoolean("km_known")) throw new AssertionError("menos de 1 km de GPS não conta");
        f.record("2026-11-25", 10000, 5000, 0, 150, 0);
        d = f.day("2026-11-25", l);
        if (d.getDouble("km") != 150 || d.optBoolean("km_gps")) throw new AssertionError("anotado vale: " + d);
        f.record("2026-11-25", 10000, 5000, 0, 0, 0);
        d = f.day("2026-11-25", l);
        if (d.getDouble("km") != 143.6 || !d.optBoolean("km_gps")) throw new AssertionError("anotado 0 usa GPS: " + d);
        System.out.println("ok gps km 5.20");
    }
}
