import br.com.corridacerta.*;
import java.nio.file.*;
/** 5.238 (Eric, 24/12 21:21): não perder corrida boa no Uber; quem toca em Aceitar é ele. */
public class Aviso5238Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        long t = 1_800_000_000_000L;
        ok(!UberReader.lembrar(t, false, t + 3900) && UberReader.lembrar(t, false, t + 4000) && UberReader.lembrar(t, false, t + 12_000), "2º aviso entre 4 e 12 s");
        ok(!UberReader.lembrar(t, false, t + 12_001) && !UberReader.lembrar(t, true, t + 5000) && !UberReader.lembrar(0, false, t), "uma vez só, e nunca depois");
        ok(UberReader.POLL_MS <= 900 && UberReader.OCR_GAP_MS < UberReader.POLL_MS, "lê a cada 0,9 s");
        ok(UberReader.NO_ACCEPT, "no Uber quem aceita é o motorista");
        String u = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/UberReader.java")), "UTF-8");
        ok(u.contains("verdeLembrou = risco != null;") && u.contains("lembra(s); lembraRisco(s); // 5.238") && u.contains("if (Uber.busyOther(s, now)) return;\n            Trail.log(s.getFilesDir(), \"uber\", \"2º aviso"), "não insiste com alerta de risco nem com passageiro no carro");
        System.out.println("ok 5.238");
    }
}
