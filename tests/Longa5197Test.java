import br.com.corridacerta.*;
import java.util.*;
public class Longa5197Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) {
        // 13/12 08:05: "1 h 9 min (88.3 km)" lido "lhe9 min (88.3 km)"; o app leu 8,8 km e falou corridão de R$3,72/km (era R$1,00/km)
        List<String> l = Arrays.asList("UberX", "R$ 108,65", "* 4,96 (627)", "19 min (20.4 km)", "Rodovia Br 386, Centro,", "Fazenda Vilanova",
                "lhe9 min (88.3 km)", "R. Profa. Eleonora Corrêa, 206,", "Ipiranga, Sapucaia do Sul", "Viagem longa (mais de 45", "Tenho interesse");
        double[] p = UberReader.parse(l);
        ok(p != null && Math.abs(p[0] - 108.65) < 0.01, "preço");
        ok(Math.abs(p[1] - 20.4) < 0.01 && Math.abs(p[2] - 88.3) < 0.01, "busca 20,4 e viagem 88,3 km: " + p[1] + " " + p[2]);
        ok(!UberReader.boa(10865, p[1] + p[2], 1500, 200), "R$108,65 em 108,7 km (R$1,00/km) não é corridão");
        // sem "viagem longa" e sem hora, a correção antiga do "7.8 km" lido "78 km" continua
        double[] q = UberReader.parse(Arrays.asList("UberX", "R$ 21,30", "5 min (2.1 km)", "Rua A", "13 min (78 km)", "Rua B", "Aceitar"));
        ok(q != null && Math.abs(q[2] - 7.8) < 0.01, "78 km em 13 min ainda vira 7,8: " + (q == null ? "null" : q[2]));
        double[] r = UberReader.parse(Arrays.asList("UberX", "R$ 95,00", "6 min (2.5 km)", "Rua A", "1 h 5 min (72.4 km)", "Rua B", "Aceitar"));
        ok(r != null && Math.abs(r[2] - 72.4) < 0.01, "1 h 5 min (72.4 km) fica 72,4: " + (r == null ? "null" : r[2]));
        System.out.println("ok 5.197 viagem longa com hora não perde o km");
    }
}
