import br.com.corridacerta.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

/** 5.187 (Eric, 10/12 17:22: "o cartão não está funcionando; tenta outro jeito"). Diagnóstico 17:21:
 *  1) a faixa era criada fora da linha da tela e o Android recusava em silêncio (nunca apareceu);
 *  2) 16:39: "R$ 13,0l" (l no lugar do 1) não foi lido, o app pegou outro R$ da tela (R$143,30) e aceitou sozinho no Uber. */
public class Uber5187Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String read(String p) throws Exception { return new String(Files.readAllBytes(Paths.get(p)), "UTF-8"); }
    public static void main(String[] a) throws Exception {
        List<String> raw = Arrays.asList("UberX", "R$ 13,0l", "★ 4,96 (1337)", "8 min (4.8 km)", "R$ 143,30", "Rodovia BR-386, São Cristóvão, Lajeado", "12 minutos (7.6 km)", "R. Hilário Ernesto Schneider, São Bento, Lajeado", "Aceitar");
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < raw.size(); i++) b.add(new int[]{60, 1300 + i * 90, 900, 1360 + i * 90});
        ok(UberReader.priceLineOf(raw, b, 2340) == -1, "antes: o R$ 13,0l não era reconhecido");
        List<String> fixed = UberReader.fixMoney(raw);
        ok(fixed.get(1).equals("R$ 13,01") && fixed.get(0).equals("UberX") && fixed.get(4).equals("R$ 143,30"), "troca o l por 1 só no valor: " + fixed);
        ok(UberReader.fixMoney(Arrays.asList("R$ 1O,5O")).get(0).equals("R$ 10,50"), "O por 0");
        int pl = UberReader.priceLineOf(fixed, b, 2340);
        ok(pl == 1, "agora o preço é o do cartão: " + pl);
        double[] f = UberReader.parse(fixed, pl);
        ok(f != null && Math.abs(f[0] - 13.01) < 1e-9 && Math.abs(f[1] - 4.8) < 1e-9 && Math.abs(f[2] - 7.6) < 1e-9, "R$13,01, busca 4,8, viagem 7,6");
        ok(143.30 / 12.4 > UberReader.MAX_RATE && 4.0 < UberReader.MAX_RATE, "R$11,56/km é leitura suspeita; R$4/km (dinâmica forte) não");
        ok(!UberReader.NO_ACCEPT, "5.238: aceite automático no Uber religado");
        String u = read("src/br/com/corridacerta/UberReader.java");
        ok(u.contains("if (pl < 0) { logOnce(s, \"preço do cartão do Uber não lido"), "sem preço do cartão: não chuta outro R$ da tela");
        ok(u.contains("android.os.Looper.myLooper() != android.os.Looper.getMainLooper()") && u.contains("post(() -> banner(s, o, rk, good))"), "faixa desenhada na linha da tela");
        ok(u.contains("notifyGood(s, o, rk)") && u.contains("IMPORTANCE_HIGH"), "corrida boa também vira notificação no alto");
        ok(read("src/br/com/corridacerta/Uber.java").contains("boolean somar = Ganhos.lido(s, Conecta.UBER) < 0;"), "não soma corrida em cima do ganho lido da tela do Uber (5.189: só guarda no Histórico)");
        ok(UberReader.suspicious(143.30, 12.4) && !UberReader.suspicious(14.07, 2.3) && !UberReader.suspicious(22.02, 9.1), "5.188: R$143,30 em 12,4 km suspeito; R$14,07 em 2,3 km não");
        String n = read("src/br/com/corridacerta/Negocia99.java");
        ok(n.contains("ud = ut == null ? null : ut.optJSONObject(today); if (ud != null) { uberTodayCents = ud.optLong(\"cents\"); carIncomeCents += uberTodayCents; }"), "5.188: ganho do Uber entra na bolinha e no pagar o carro");
        System.out.println("ok 5.187/5.238 Uber: faixa aparece, preço certo, aceite automático ligado");
    }
}
