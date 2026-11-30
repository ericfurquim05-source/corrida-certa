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
        double[] g = UberReader.parse(Arrays.asList("UberX", "R$ 18,40", "Est. de R$1,06/km", "12 min", "•", "4,2 km", "Rua A, Canoas", "22 minutos", "•", "13.1 km", "Rua B, Porto Alegre", "Aceitar"));
        if (g == null || g[0] != 18.40 || g[1] != 4.2 || g[2] != 13.1) throw new AssertionError("pernas em nós separados: " + Arrays.toString(g));
        double[] h = UberReader.parse(Arrays.asList("Priority", "R$ 17,49", "Est. de R$1,06/km", "+R$ 3,50 incluído", "+R$ 1,86 incluída para retirada prioritária", "14 min • 11.6 km", "Rua Raimundo Corrêa, Morro do Espelho, São", "Leopoldo", "4,90 (541)", "Verificado", "7 minutos • 4.9 km", "Rua Acapulco, 294, São João Batista, São", "Leopoldo", "Tenho interesse"));
        if (h == null || h[0] != 17.49 || h[1] != 11.6 || h[2] != 4.9) throw new AssertionError("priority: " + Arrays.toString(h));
        double[] k = UberReader.parse(Arrays.asList("2 UberX", "R$ 20,79", "Est. de R$1,06/km", "14 min • 78 km", "Estr. dos Caetanos, Res. Meu Rincao,", "Cachoeirinha", "21 minutos•11,8 km", "Via Porcello, Centro, Canoas", "Tenho interesse", "X"));
        if (k == null || Math.abs(k[1] - 7.8) > 0.01 || k[2] != 11.8) throw new AssertionError("vírgula perdida: " + Arrays.toString(k));
        double[] m = UberReader.parse(Arrays.asList("UberX", "R$ 12,37", "Est. de R$1,06/km", "9 min • 4.6 km", "A", "12 minutos • 71 km", "B"));
        if (m == null || Math.abs(m[2] - 7.1) > 0.01) throw new AssertionError("viagem 71 -> 7,1: " + Arrays.toString(m));
        if (UberReader.verdict(11.52, 9.2, 2000, 150) != 0) throw new AssertionError("R$11,52 abaixo de R$20: ruim");
        if (UberReader.verdict(24.00, 15.0, 2000, 150) != 2) throw new AssertionError("R$24 em 15 km (R$1,60): boa");
        if (UberReader.verdict(21.00, 15.0, 2000, 150) != 1) throw new AssertionError("R$21 em 15 km (R$1,40): no limite");
        System.out.println("ok uber leitura 5.54/5.55: " + d);
    }
}
