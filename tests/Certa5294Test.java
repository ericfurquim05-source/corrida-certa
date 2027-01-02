import br.com.corridacerta.*;
import java.util.*;
/** 5.294 (2ª revisão de fora): troca cada dígito do valor e dos km, um por vez, em milhares de corridas abaixo da regra: nenhuma entra com uma foto só. */
public class Certa5294Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static List<Integer> trocas(int n, int casas) { String s = String.format("%0" + casas + "d", n); List<Integer> o = new ArrayList<>(); for (int i = 0; i < s.length(); i++) for (char x = '0'; x <= '9'; x++) if (x != s.charAt(i)) o.add(Integer.parseInt(s.substring(0, i) + x + s.substring(i + 1))); return o; }
    static String t(int c, int b, int v, String r) { return String.format(Locale.ROOT, "Dinheiro R$%d,%02d %s 5 min (%d,%d km) Rua A, 10 - Centro 7 min (%d,%d km) Rua B, 20 - Centro Aceitar", c / 100, c % 100, r, b / 10, b % 10, v / 10, v % 10); }
    public static void main(String[] a) {
        long n = 0, torto = 0; Random z = new Random(5); for (int k = 0; k < 4000; k++) { int c = 1000 + z.nextInt(2000), b = 1 + z.nextInt(45), v = 5 + z.nextInt(110); double km = (b + v) / 10.0; if (c >= 165 * km || c < 80 * km) continue; int q = (int) Math.round(c / km); if (q >= 165) continue; String r = "R$" + q / 100 + "," + String.format("%02d", q % 100) + "/km";
            List<int[]> l = new ArrayList<>(); for (int x : trocas(c, 4)) l.add(new int[]{x, b, v}); for (int x : trocas(b, 2)) l.add(new int[]{c, x, v}); for (int x : trocas(v, 3)) l.add(new int[]{c, b, x});
            for (int[] x : l) { double kk = (x[1] + x[2]) / 10.0; n++; if (!(kk > 0) || x[0] < 1000 || x[0] < 165 * kk) continue; torto++; ok(!Certa99.confere(t(x[0], x[1], x[2], r), x[0], kk, 165), "entrou torta: " + Arrays.toString(x) + " cartão " + r); } }
        ok(torto > 5000, "testou pouco: " + torto);
        String c = t(880, 19, 27, "R$1,91/km"); ok(Certa99.confere(c, 880, 4.6, 165) && !Certa99.confere(c, 880, 4.6, 200), "a regra vale para o R$/km escrito"); for (String r : new String[]{"RS1,91/km", "rs1,91/km", "rs191/km", "R$ 1.91 / km"}) ok(Certa99.confere(t(880, 19, 27, r), 880, 4.6, 165), "lê " + r); ok(!Certa99.confere(t(880, 19, 27, "rs291/km"), 880, 4.6, 165), "número que não bate"); ok(!Certa99.confere(c.replace("Rua B, 20 - Centro", "").replace("R$1,91", "rs 1,91"), 880, 4.6, 165), "rs não conta como endereço");
        Curta.on = true; Curta.minCents = 100; Negocia99.curtaCents = 200; ok(Curta.conta(900, 7.77).contains("calculados"), "minuto calculado diz que é calculado"); Curta.anota("5 min (1,9 km) Rua A 5 min (2,7 km) Rua B", 4.6); ok(Curta.conta(880, 4.6).endsWith("(10 min)"), "minuto lido: " + Curta.conta(880, 4.6));
        System.out.println("ok 5.294: " + torto + " leituras tortas que aceitariam, nenhuma passou (de " + n + ")");
    }
}
