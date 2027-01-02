import br.com.corridacerta.*;
import java.nio.file.*; import java.util.*;
/** 5.293: uma foto basta quando o R$/km do cartão confirma a conta; o X calculado nunca cai no Aceitar; minuto calculado menos otimista. Textos reais da 99 dele. */
public class Certa5293Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        String c = "Dinheiro R$8,80 R$1,91/km 5,00 25 corridas 5 min (1,9 km) Rodoviária Lajeado RS, Avenida Presidente Castelo Branco 5 min (2,7 km) Igreja Adventista, R. Borges de Medeiros, 583 - Centro Aceitar";
        ok(Certa99.confere(c, 880, 4.6), "os três números batem"); ok(!Certa99.confere(c, 1880, 4.6) && !Certa99.confere(c, 880, 3.6) && !Certa99.confere(c, 880, 4.9), "valor ou km lido torto: duas fotos"); ok(!Certa99.confere(c.replace("R$1,91/km", "rst39/km"), 880, 4.6) && !Certa99.confere(c.replace("R$1,91/km", ""), 880, 4.6), "sem o R$/km legível: duas fotos");
        ok(!Certa99.confere(c.replace("R. Borges de Medeiros, 583 - Centro", ""), 880, 4.6), "faltou um endereço: duas fotos"); ok(!Certa99.confere(c + " R$12,49 R$1,10/km (9 min 4,6 km) Rua X", 880, 4.6) && !Certa99.confere(null, 880, 4.6) && !Certa99.confere(c, 880, 0), "dois cartões: duas fotos");
        ok(Certa99.confere("Negocia R$13,55 R$1,27/km (6 min 2 km) Rua Guanabara, 84, São Cristóvão (11 min 8,7 km) Rua das Begônias, 52 Aceitar por R$13,55 R$14,23", 1355, 10.7), "cartão com Negocia");
        List<String> l = Arrays.asList("Negocia", "Aceitar por R$11,36", "Negocia"); List<int[]> b = Arrays.asList(new int[]{50, 500, 200, 540}, new int[]{70, 1245, 1010, 1380}, new int[]{70, 1640, 300, 1700});
        ok(Certa99.xLivre(173, l, b, 2340), "X do canto de cima"); ok(!Certa99.xLivre(1310, l, b, 2340) && !Certa99.xLivre(1500, l, b, 2340) && !Certa99.xLivre(1190, l, b, 2340), "em cima do Aceitar, dos valores e do lápis não"); ok(Certa99.xLivre(360, l, b, 2340), "acima do cartão pode");
        Curta.on = true; Curta.minCents = 100; Negocia99.curtaCents = 200; ok(!Curta.ok(900, 3.0) && Curta.ok(950, 2.5), "sem o minuto: R$9 em 3 km não passa, R$9,50 em 2,5 km passa");
        String n = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Negocia99.java")), "UTF-8"); ok(n.contains("if (nova && !prova)") && n.contains("tempo do aceite: ") && n.contains("X cancelado: cairia no botão Aceitar"), "ligado"); System.out.println("ok 5.293");
    }
}
