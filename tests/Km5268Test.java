import br.com.corridacerta.*;
import java.io.File;
import java.nio.file.*;
/** 5.268 (Eric, 29/12 21:22): "hoje foi 290 km, ali está 250". */
public class Km5268Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] z) throws Exception {
        long now = Rota77Finance.time("2026-12-29") + 21 * 3600_000L; String D = "2026-12-29";
        File d = Files.createTempDirectory("km").toFile(); Rota77Ledger l = new Rota77Ledger(d); Rota77Finance f = new Rota77Finance(d, now, 0);
        ok(f.fixKm20261229() && !f.fixKm20261229(), "uma vez só"); ok(Math.abs(f.day(D, l).optDouble("km") - 290) < 0.01 && f.day(D, l).optBoolean("km_known"), "290 km no dia: " + f.day(D, l).optDouble("km"));
        ok(!f.odometer("2026-12-30").has("end"), "não mexe em outro dia");
        File e = Files.createTempDirectory("km2").toFile(); Rota77Finance g = new Rota77Finance(e, now, 0); g.odometer(D, 0, 301); ok(!g.fixKm20261229() && Math.abs(g.odometer(D).optDouble("end") - 301) < 0.01, "se ele já anotou, vale o dele");
        String s = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/GeoService.java")), "UTF-8"); ok(!s.contains("getMainLooper"), "GPS fora da linha principal");
        System.out.println("ok 5.268 km de hoje");
    }
}
