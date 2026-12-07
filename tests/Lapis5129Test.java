import br.com.corridacerta.Negocia99;
import java.util.*;
/** 5.129 (Eric, 07/12 16:28): R$7,22 em 3,7 km. A leitura só pegou 2 dos 3 botões de valor; o lápis calculado caiu no 3º botão (R$7,94)
 *  e a 99 mandou R$7,94 ao passageiro. Com só 2 botões lidos o app não pode tocar no lápis. */
public class Lapis5129Test {
    static Negocia99.Plan plan(String... chips) {
        Negocia99.picoOn = true; Negocia99.turnosOn = true; Negocia99.peakNow = true; Negocia99.morningNow = false; Negocia99.idleNow = false; Negocia99.inTrip = false;
        Negocia99.picoRateCents = 240; Negocia99.tardeRateCents = 240; Negocia99.picoMinCents = 1000; Negocia99.minCents = 1000; Negocia99.nearMinCents = 900;
        Negocia99.rateCents = 185; Negocia99.smallRateCents = 185; Negocia99.nearRateCents = 185; Negocia99.nearKm = 1.5; Negocia99.negFloorCents = 110; Negocia99.maxRaisePct = 100;
        Negocia99.picoNegFromCents = 170; Negocia99.analisaOn = false; Negocia99.maiorPerto = true;
        List<String> l = new ArrayList<>(Arrays.asList("Negocia • Dinheiro", "R$7,22", "4,79 • 553 corridas", "6 min (2,3 km)", "Rua Duque - Americano", "3 min (1,4 km)", "Av. Paraíba, 681 - Americano, Lajeado", "Aceitar por R$7,22"));
        l.addAll(Arrays.asList(chips));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(i < 8 ? new int[]{0, i * 100, 800, i * 100 + 60} : new int[]{(i - 8) * 260, 900, (i - 8) * 260 + 220, 960});
        return Negocia99.planAll(l, b).get(0);
    }
    public static void main(String[] a) {
        Negocia99.Plan two = plan("R$7,58", "R$7,80");
        if (two.kind == 2) throw new AssertionError("com 2 botões lidos tocou no lápis (cairia no 3º botão): " + two.why);
        Negocia99.Plan three = plan("R$7,58", "R$7,80", "R$7,94");
        if (three.kind != 2) throw new AssertionError("com os 3 botões lidos tem que usar o lápis: " + three.why);
        if (three.box[0] <= 2 * 260) throw new AssertionError("lápis tem que ficar depois do 3º botão");
        System.out.println("ok 5.129 lápis só com os 3 botões de valor lidos");
    }
}
