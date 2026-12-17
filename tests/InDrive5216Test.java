import br.com.corridacerta.*;
import java.io.File;
import java.nio.file.*;
/** 5.216 (Eric, 17/12 06:08): "bota um inDrive pra mim também; fiz uma corridinha de 20 pila, uns 6 km". */
public class InDrive5216Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        File dir = Files.createTempDirectory("indrive").toFile();
        long t = 1797508800000L; // 17/12/2026
        ok("2026-12-17".equals(Rota77Ledger.day(t)), "dia: " + Rota77Ledger.day(t));
        ok(InDrive.seed20261217(dir, t) && !InDrive.seed20261217(dir, t), "lança a de hoje uma vez");
        ok(InDrive.dayCents(dir, "2026-12-17") == 2000, "R$20 hoje");
        InDrive.add(dir, "2026-12-17", 1500, 5.0, t + 1000);
        long[] r = InDrive.range(dir, "2026-12-11", "2026-12-17");
        ok(r[0] == 3500 && r[1] == 2 && r[2] == 110, "7 dias: R$35 em 2 corridas, 11 km");
        ok(InDrive.remove(dir, "seed1217") && InDrive.dayCents(dir, "2026-12-17") == 1500, "apaga");
        try { InDrive.add(dir, "2026-12-17", 0, 3, t); throw new AssertionError("valor zero"); } catch (IllegalArgumentException e) { }
        String rc = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Receipt99.java")), "UTF-8");
        ok(rc.contains("long idv=InDrive.dayCents(dir,day)"), "entra no ganho do dia");
        String n = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Negocia99.java")), "UTF-8");
        ok(n.contains("carIncomeCents += InDrive.dayCents(c.getFilesDir(), today);"), "paga o carro e a média");
        String p = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Painel.java")), "UTF-8");
        ok(p.contains("indriveCard(); // 5.216") && p.contains("+ Corrida do inDrive"), "cartão no painel");
        System.out.println("ok 5.216 inDrive lançado à mão entra no ganho do dia");
    }
}
