import br.com.corridacerta.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;

/** 5.189 (Eric, 10/12 21:20): o cartão da oferta do Uber (o de antes) volta em toda oferta; corridas do Uber entram no Histórico. */
public class Historico5189Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String read(String p) throws Exception { return new String(Files.readAllBytes(Paths.get(p)), "UTF-8"); }
    public static void main(String[] a) throws Exception {
        File dir = Files.createTempDirectory("hist5189").toFile();
        Receipt99 r = new Receipt99(dir);
        ok(r.addUberRide("2026-12-10", "k1", 2202, 9.1, 1796940000000L, "UberX R$ 22,02 2 min (1.6 km) 15 min (7.5 km)", 1796939000000L, false), "guarda a corrida");
        ok(!r.addUberRide("2026-12-10", "k1", 2202, 9.1, 1796940000000L, "", 0, false), "a mesma não entra duas vezes");
        org.json.JSONArray h = Receipt99.uberHistory(dir);
        ok(h.length() == 1 && "uber".equals(h.getJSONObject(0).optString("platform")) && h.getJSONObject(0).optLong("paid_cents") == 2202 && Math.abs(h.getJSONObject(0).optDouble("total_km") - 9.1) < 1e-9, "vira linha do Histórico: " + h);
        org.json.JSONObject snap = Receipt99.completedSnapshot(dir);
        ok(snap.optJSONObject("uber_totals") == null || snap.optJSONObject("uber_totals").optJSONObject("2026-12-10") == null, "com o ganho lido da tela, não soma no total");
        ok(r.addUberRide("2026-12-11", "k2", 1500, 6, 1797000000000L, "", 0, true) && Receipt99.completedSnapshot(dir).getJSONObject("uber_totals").getJSONObject("2026-12-11").optLong("cents") == 1500, "sem leitura da tela: soma");
        String p = read("src/br/com/corridacerta/Painel.java");
        ok(p.contains("Receipt99.uberHistory(getFilesDir())") && p.contains("\"Corrida do Uber\""), "Histórico mostra o Uber");
        String u = read("src/br/com/corridacerta/UberReader.java");
        ok(u.contains("if (o.km() > 0) offerCard(s, o, false, emCorrida);") && u.contains("offerCard(s, o, true, false); notifyGood(s, o, rk0, risco);") && u.contains("main().post(() -> {"), "cartão de antes em toda oferta, desenhado na linha da tela");
        System.out.println("ok 5.189 cartão do Uber e Histórico do Uber");
    }
}
