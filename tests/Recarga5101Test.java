import br.com.corridacerta.Recargas;
import java.io.File;
import java.nio.file.Files;
public class Recarga5101Test {
    public static void main(String[] a) throws Exception {
        File dir = Files.createTempDirectory("rc").toFile();
        Recargas r = new Recargas(dir); // importa o extrato de 1 a 4/12
        Recargas.Sum s = Recargas.sum(r.data, "2026-12-01", "2026-12-04");
        if (s.count != 8 || s.cents != 25727) throw new AssertionError("extrato 1–4/12: " + s.count + " " + s.cents);
        if (Recargas.sum(new Recargas(dir).data, "2026-12-01", "2026-12-31").count != 19) throw new AssertionError("importa uma vez só (5.221: +11 de 12 a 17/12)");
        r.add("2026-12-04", 4300, 0, 23, 80, "M49", System.currentTimeMillis());
        Recargas.Sum t = Recargas.sum(new Recargas(dir).data, "2026-12-04", "2026-12-04");
        if (t.count != 2 || Math.abs(t.kwh - 0.57 * 38) > 0.01 || t.centsWithKwh != 4300) throw new AssertionError("kWh pela %: " + t.kwh);
        if (new Recargas(dir).undoLast() == null || Recargas.sum(new Recargas(dir).data, "2026-12-04", "2026-12-04").count != 1) throw new AssertionError("desfaz");
        System.out.println("ok 5.101 recargas");
    }
}
