import br.com.corridacerta.*;
import java.io.File;
import java.nio.file.*;
import org.json.JSONObject;
/** 5.225 (Eric, 20/12 13:57: "sim"): turno marcou 59 min e a jornada 5 h; o turno agora segue a jornada. */
public class TurnoJornada5225Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        long m = 60_000L, now = Online.at("2026-12-20", 13, 54); String day = "2026-12-20";
        File dir = Files.createTempDirectory("t5225").toFile();
        Files.write(new File(dir, "work_time_v1.json").toPath(), new JSONObject().put("schema", 1).put("days", new JSONObject()).put("running_since", now - 59 * m).toString().getBytes("UTF-8"));
        ok(Online.syncJornada(dir, 302 * m, true, now), "grava");
        WorkTime w = new WorkTime(dir);
        ok(w.elapsed(day, now) == 302 * m, "turno = jornada (5h02, não 59 min) -> " + w.elapsed(day, now));
        ok(w.running(now) && new WorkTime(dir).elapsed(day, now + 10 * m) == 312 * m, "continua contando");
        ok(!Online.syncJornada(dir, 302 * m + 20_000L, true, now + 20_000L), "igual: não grava à toa");
        // jornada pausou: turno pausa junto e não perde tempo
        ok(Online.syncJornada(dir, 310 * m, false, now + 10 * m), "pausa junto");
        w = new WorkTime(dir); ok(!w.running(now + 10 * m) && w.elapsed(day, now + 30 * m) == 312 * m, "pausado com o maior (312 min do turno, jornada 310) -> " + w.elapsed(day, now + 30 * m));
        // turno sem nada hoje e jornada rodando: liga e marca o início
        File d2 = Files.createTempDirectory("t5225b").toFile();
        ok(Online.syncJornada(d2, 120 * m, true, now), "liga do zero");
        ok(new WorkTime(d2).elapsed(day, now) == 120 * m && Online.firstRide(d2, day) == now - 120 * m, "2 h e início às 11:54");
        // jornada parada e turno vazio: nada
        File d3 = Files.createTempDirectory("t5225c").toFile();
        ok(!Online.syncJornada(d3, 0, false, now), "nada pra fazer");
        String g = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Geo.java")), "UTF-8");
        ok(g.contains("Online.syncJornada(c, now, false)"), "GPS sincroniza (1 vez por minuto)");
        String p = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Painel.java")), "UTF-8");
        ok(p.contains("Online.syncJornada(this, System.currentTimeMillis(), true)"), "abrir o painel sincroniza");
        System.out.println("ok 5.225 turno segue a jornada");
    }
}
