import br.com.corridacerta.*;
import java.io.File;
import java.nio.file.*;
import org.json.JSONObject;
/** 5.222 (Eric, 18/12 23:09): "tá dizendo que eu trabalhei 2 horas... ele não contabilizou meu tempo de trabalho hoje" (dia todo no Uber em POA). */
public class Turno5222Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        long m = 60_000L, t = 1_800_000_000_000L;
        // jornada: saiu da pausa automática em até 2 h, o intervalo conta (corrida longa); folga maior não conta
        ok(Jornada.resumeAcc(60 * m, t, t + 90 * m) == 150 * m, "corrida de 1h30 sem oferta: conta o intervalo");
        ok(Jornada.resumeAcc(60 * m, t, t + 3 * 60 * m) == 60 * m, "3 h parado (folga): não conta");
        ok(Jornada.resumeAcc(60 * m, 0, t) == 60 * m, "sem hora da pausa: não inventa");
        String j = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Jornada.java")), "UTF-8");
        ok(j.contains("if (!ride && !offer) return; work(CopilotService.instance, now);"), "oferta vista também tira da pausa (antes só corrida aceita)");
        ok(j.contains("message.startsWith(\"corrida do Uber\")"), "corrida do Uber conta como atividade");
        ok(j.contains("putBoolean(AUTO, true).putLong(PAUSED_AT, end)"), "guarda a hora em que pausou");
        String u = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Uber.java")), "UTF-8");
        ok(u.contains("Online.rideStarted(s.getFilesDir(), now); } catch (Throwable ignored) { } // 5.222"), "corrida do Uber liga o turno (o bug: só Rota e 99 ligavam)");
        ok(u.contains("Jornada.work(s, now)"), "tela de viagem do Uber tira a jornada da pausa");
        // turno do dia 18: conta desde as 06:00
        File dir = Files.createTempDirectory("t5222").toFile();
        long six = Online.at("2026-12-18", 6, 0), r1 = Online.at("2026-12-18", 21, 58), nowD18 = Online.at("2026-12-18", 23, 30);
        Files.write(new File(dir, "work_time_v1.json").toPath(), new JSONObject().put("schema", 1).put("days", new JSONObject().put("2026-12-18", 81 * m)).put("running_since", r1).toString().getBytes("UTF-8"));
        ok(Online.fix20261218(dir, nowD18), "aplica no dia 18");
        WorkTime w = new WorkTime(dir);
        ok(w.elapsed("2026-12-18", nowD18) == nowD18 - six, "dia 18 às 23:30: 17h30 desde as 06:00 (sem somar em cima dos 81 min) -> " + w.elapsed("2026-12-18", nowD18));
        ok(w.running(nowD18), "turno continua ligado");
        ok(!Online.fix20261218(dir, nowD18 + m), "uma vez só");
        ok(Online.firstRide(dir, "2026-12-18") == six, "primeira corrida do dia 18: 06:00");
        File d2 = Files.createTempDirectory("t5222b").toFile(); long nowD19 = Online.at("2026-12-19", 5, 30);
        Files.write(new File(d2, "work_time_v1.json").toPath(), new JSONObject().put("schema", 1).put("days", new JSONObject().put("2026-12-18", 81 * m)).put("running_since", r1).toString().getBytes("UTF-8"));
        ok(Online.fix20261218(d2, nowD19), "aplica no dia 19 também");
        WorkTime w2 = new WorkTime(d2);
        ok(w2.elapsed("2026-12-18", nowD19) == Online.FIX_1218_MS, "dia 18 fechado com 06:00–23:10 = 17h10 -> " + w2.elapsed("2026-12-18", nowD19));
        ok(!w2.running(nowD19) && w2.elapsed("2026-12-19", nowD19) == 0, "dia 19 começa limpo");
        // ajustar início não soma em cima do que já tinha
        File d3 = Files.createTempDirectory("t5222c").toFile(); long now3 = Online.at("2026-12-20", 12, 0);
        Files.write(new File(d3, "work_time_v1.json").toPath(), new JSONObject().put("schema", 1).put("days", new JSONObject().put("2026-12-20", 30 * m)).put("running_since", Online.at("2026-12-20", 11, 0)).toString().getBytes("UTF-8"));
        ok(Online.setStart(d3, Online.at("2026-12-20", 6, 0), now3), "ajusta início");
        ok(new WorkTime(d3).elapsed("2026-12-20", now3) == 6 * 60 * m, "turno desde 06:00 até 12:00 = 6 h (antes contava 6h30)");
        String d = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Diag.java")), "UTF-8");
        ok(d.contains("put(out, \"jornada\""), "diagnóstico mostra a jornada");
        ok(d.contains("VERSION = \"5.222\""), "versão");
        System.out.println("ok 5.222 Uber liga o turno e tira a jornada da pausa; dia 18 desde as 06:00");
    }
}
