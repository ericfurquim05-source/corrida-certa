import br.com.corridacerta.*;
import java.nio.file.Files;
import java.nio.file.Paths;

/** 5.171 (Eric, 09/12 22:39): bolinha libera e força os apps a voltar; regulador de tamanho de 10 a 40. */
public class Bolinha5171Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String read(String p) throws Exception { return new String(Files.readAllBytes(Paths.get(p)), "UTF-8"); }
    public static void main(String[] a) throws Exception {
        ok(BubbleFace.LEVEL_MIN == 10 && BubbleFace.LEVEL_MAX == 40, "10 a 40");
        ok(BubbleFace.levelOfIndex(BubbleFace.SIZE_DEFAULT) == 20, "a de hoje (Pequena, 46 dp) = 20: " + BubbleFace.levelOfIndex(BubbleFace.SIZE_DEFAULT));
        ok(Math.abs(BubbleFace.dpOf(20) - 46f) < 0.01f, "20 = 46 dp");
        ok(BubbleFace.dpOf(10) < BubbleFace.dpOf(40) && BubbleFace.dpOf(5) == BubbleFace.dpOf(10) && BubbleFace.dpOf(99) == BubbleFace.dpOf(40), "limites");
        ok(Math.abs(BubbleFace.dpOf(BubbleFace.levelOfIndex(3)) - 62f) < 0.7f && Math.abs(BubbleFace.dpOf(BubbleFace.levelOfIndex(0)) - 38f) < 0.7f, "Mini e Grande de antes cabem na régua");
        String bm = read("src/br/com/corridacerta/BubbleMenu.java");
        ok(bm.contains("box.addView(sizeRow(c, d, right));") && bm.contains("BubbleFace.LEVEL_MAX"), "regulador na bolinha (5.174: pílula com − e +)");
        ok(bm.contains("\"Liberar apps\"") && bm.contains("Forçar apps a voltar") && bm.contains("Bloqueio.forcar(c)"), "liberar e forçar sempre na bolinha (5.174: um botão só)");
        ok(!bm.contains("if (busy != null) {\n                final String why = busy;"), "liberar não depende mais de estar em corrida");
        String bl = read("src/br/com/corridacerta/Bloqueio.java");
        ok(bl.contains("if (m != 0 && forcadoPara(rideSince, forceUntil, now)) m = 0;") && Bloqueio.FORCE_MS == 15 * 60_000L, "forçar: 15 min sem corte");
        ok(bl.contains("c.stopService(new Intent(c, Bloqueio.class))") && bl.contains("Conecta.run(c, true, new String[]{Conecta.N99, Conecta.UBER, Conecta.ROTA}"), "forçar derruba a VPN e deixa os apps online");
        ok(!Bloqueio.forced(System.currentTimeMillis()), "sem forçar, o corte segue normal");
        ok(read("src/br/com/corridacerta/Painel.java").contains("BubbleFace.setLevel(Painel.this"), "regulador em Ajustes");
        System.out.println("ok 5.171 bolinha: liberar, forçar e tamanho 10 a 40");
    }
}
