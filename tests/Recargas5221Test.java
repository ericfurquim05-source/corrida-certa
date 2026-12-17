import br.com.corridacerta.*;
import java.io.File;
import java.nio.file.*;
import org.json.*;
/** 5.221 (Eric, 17/12 14:11): recargas de 12 a 16/12 (extrato) + R$20 de hoje; mais R$13 do inDrive; recargas e inDrive no diagnóstico. */
public class Recargas5221Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        File dir = Files.createTempDirectory("rec").toFile();
        // ele já tinha anotado a de 16/12 à mão: não pode duplicar
        JSONObject pre = new JSONObject().put("charges", new JSONArray().put(new JSONObject().put("at", 1L).put("day", "2026-12-16").put("cents", 4902).put("where", "anotada")));
        Files.write(new File(dir, "recargas.json").toPath(), pre.toString().getBytes("UTF-8"));
        Recargas r = new Recargas(dir);
        Recargas.Sum s = Recargas.sum(r.data, "2026-12-12", "2026-12-17");
        ok(s.count == 11, "11 cargas de 12 a 17/12 (sem duplicar a de 16/12): " + s.count);
        ok(s.cents == 1830 + 5715 + 401 + 4856 + 2919 + 2870 + 2527 + 3803 + 5389 + 4902 + 2000, "total " + s.cents);
        ok(Recargas.sum(r.data, "2026-12-14", "2026-12-17").cents == 21491, "carro da Zarp (14 a 17/12): R$214,91");
        Recargas r2 = new Recargas(dir); ok(Recargas.sum(r2.data, "2026-12-12", "2026-12-17").count == 11, "não importa de novo");
        long t = 1797508800000L;
        ok(InDrive.seed20261217b(dir, t) && !InDrive.seed20261217b(dir, t) && InDrive.dayCents(dir, "2026-12-17") == 1300, "inDrive R$13");
        String d = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Diag.java")), "UTF-8");
        ok(d.contains("put(out, \"recargas\", () -> rawFile(dir, \"recargas.json\"));") && d.contains("\"indrive.json\""), "no diagnóstico");
        System.out.println("ok 5.221 recargas de 12 a 17/12 importadas; inDrive R$13");
    }
}
