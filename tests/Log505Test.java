import br.com.corridacerta.OfferLog99;
import java.util.*;
/** 5.05: ofertas da 99 que chegaram e o que o app fez com cada uma. */
public class Log505Test {
    public static void main(String[] a) {
        long t = 1_800_000_000_000L;
        List<String> l = Arrays.asList(
            "s;" + t + ";780;1000;1.20;5.20;780|12|52",
            "s;" + (t + 2000) + ";780;1000;1.20;5.20;780|12|52",          // a mesma oferta lida de novo: conta uma vez
            "m;" + (t + 2500) + ";x;780|12|52",
            "s;" + (t + 10000) + ";1500;1000;2.00;8.00;1500|20|80",
            "m;" + (t + 12000) + ";negociou;1500|20|80",
            "m;" + (t + 13000) + ";x;1500|20|80",                         // X depois não rebaixa o "negociou"
            "s;" + (t + 20000) + ";2100;1000;1.00;9.00;2100|10|90",
            "m;" + (t + 21000) + ";aceitou;2100|10|90",
            "s;" + (t + 30000) + ";1300;1000;3.00;9.00;1300|30|90",      // ficou sem ação
            "lixo;;",
            "s;" + (t + 86_400_000L) + ";900;1000;1.0;4.0;900|10|40");   // outro dia
        List<OfferLog99.Entry> e = OfferLog99.parse(l, t, t + 86_400_000L);
        if (e.size() != 4) throw new AssertionError("4 ofertas no dia: " + e.size());
        String[] want = {"x", "negociou", "aceitou", "nada"};
        for (int i = 0; i < 4; i++) if (!want[i].equals(e.get(i).out)) throw new AssertionError(i + ": " + e.get(i).out);
        if (OfferLog99.parse(l, t + 86_400_000L, t + 2 * 86_400_000L).size() != 1) throw new AssertionError("outro dia");
        System.out.println("ok log 5.05");
    }
}
