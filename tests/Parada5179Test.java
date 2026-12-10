import br.com.corridacerta.*;
import java.nio.file.Files;
import java.nio.file.Paths;

/** 5.179 (Eric, 10/12 07:03): corrida com parada (99 e Rota) só com R$3,00 por km rodado; senão recusa. Sempre ligado. */
public class Parada5179Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String read(String p) throws Exception { return new String(Files.readAllBytes(Paths.get(p)), "UTF-8"); }
    public static void main(String[] a) throws Exception {
        // textos reais do diagnóstico de 10/12
        String n99 = "Negocia • Cartão verif. 6 min (2,4 km) Rua São Paulo, 67, Santo André 1 parada(s) R$16,88 (14 min 7,2 km) Rua dos Araçás, 51 - Montanha";
        String rota = "Rua Senador Alberto Pasqualini, 3010 - Universitário → 1 parada → R. Germano Berner, 941 - Florestal, Lajeado";
        ok(Paradas.count(n99) == 1 && Paradas.count(rota) == 1, "lê '1 parada(s)' da 99 e '1 parada' do Rota");
        ok(Paradas.count("Rua A - Centro → Rua B - Americano 10 min (4 km)") == 0, "sem parada");
        ok(Paradas.count("2 paradas") == 2, "2 paradas");
        ok(Paradas.block(n99, 1688, 9.6) != null, "R$16,88 em 9,6 km (R$1,76/km) com parada: recusa");
        ok(Paradas.block(n99, 2900, 9.6) == null, "R$29 em 9,6 km (R$3,02/km): passa");
        ok(Paradas.block(n99, 2880, 9.6) == null, "R$28,80 em 9,6 km = R$3,00/km: passa");
        ok(Paradas.block(rota, 3000, -1) != null, "Rota sem km lido e com parada: recusa");
        ok(Paradas.block("Rua A → Rua B", 800, 6) == null, "sem parada não muda nada");
        ok(read("src/br/com/corridacerta/Negocia99.java").contains("Paradas.block(c.text, c.offerCents > 0 ? c.offerCents : c.cents, c.km)"), "99 usa");
        String r = read("src/br/com/corridacerta/Rota77Acceptor.java");
        ok(r.contains("Paradas.block(lastRaw,fare,") && r.contains("hardRefuse=true;return false;") && r.contains("(hard || lowForNeg(fare,rate)"), "Rota usa e aperta Recusar");
        ok(read("java-classes.txt").contains("\nParadas"), "no APK");
        System.out.println("ok 5.179 corrida com parada só com R$3,00/km rodado");
    }
}
