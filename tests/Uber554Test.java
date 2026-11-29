import br.com.corridacerta.UberReader;
import java.util.*;
/** 5.54: leitura da oferta da Uber (print de 29/11 20:05). */
public class Uber554Test {
    public static void main(String[] a) {
        List<String> l = Arrays.asList("UberX", "R$ 11,52", "Est. de R$1,25/km", "+R$ 2,00 incluído", "9 min • 3.7 km", "Zap, Nova Sapucaia, Sapucaia do Sul", "4,74 (1530)", "Verificado", "7 minutos • 5.5 km", "R. João Francisco Alves, Tres Marias, Esteio", "Tenho interesse");
        double[] f = UberReader.parse(l);
        if (f == null || f[0] != 11.52 || f[1] != 3.7 || f[2] != 5.5) throw new AssertionError(Arrays.toString(f));
        String d = UberReader.describe(f);
        if (!d.contains("R$1,25/km rodado")) throw new AssertionError(d);
        if (UberReader.parse(Arrays.asList("Seus ganhos", "R$ 120,00")) != null) throw new AssertionError("sem pernas não é oferta");
        System.out.println("ok uber leitura 5.54: " + d);
    }
}
