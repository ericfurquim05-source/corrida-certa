import br.com.corridacerta.Negocia99;
import java.util.*;

/** 5.113 (Eric, 05/12 11:11): R$21,42 a R$2,64/km com passageiro a 1,2 km virou pedido de R$23,56 (botão mais caro) e perdeu a corrida.
 *  Pagando R$2,50/km ou mais aceita direto. Fora do pico, corrida menor que R$15 aceita a partir de R$1,70/km. */
public class Boa5113Test {
    static Negocia99.Plan plan(long offer, double pick, double trip, boolean peak, boolean inTrip) {
        Negocia99.picoOn = true; Negocia99.turnosOn = true; Negocia99.peakNow = peak; Negocia99.idleNow = false; Negocia99.inTrip = inTrip; Negocia99.morningNow = !peak;
        Negocia99.picoRateCents = 240; Negocia99.tardeRateCents = 240; Negocia99.picoMinCents = 1000; Negocia99.minCents = peak ? 1000 : 900; Negocia99.foraRateCents = 150; Negocia99.foraMinCents = 900;
        Negocia99.foraLongFareCents = 1500; Negocia99.foraShortRateCents = 170; Negocia99.rateCents = 185; Negocia99.smallRateCents = 185; Negocia99.nearRateCents = 185; Negocia99.nearMinCents = 1000;
        Negocia99.manhaRateCents = 150; Negocia99.manhaMinCents = 900; Negocia99.maxRaisePct = 100; Negocia99.analisaOn = true; Negocia99.maiorPerto = true; Negocia99.nearKm = 1.5; Negocia99.picoNegFromCents = 170;
        String p = String.format(Locale.ROOT, "R$%d,%02d", offer / 100, offer % 100), k1 = String.format(new Locale("pt", "BR"), "%.1f", pick), k2 = String.format(new Locale("pt", "BR"), "%.1f", trip);
        long[] ch = {offer * 105 / 100, offer * 108 / 100, offer * 110 / 100};
        List<String> l = new ArrayList<>(Arrays.asList("Negocia • Dinheiro", p, "4,95 • 77 corridas", "4 min (" + k1 + " km)", "Avenida Decor - Centro", "13 min (" + k2 + " km)", "Rua Walter Felipe Dieter, 319 - Americano, Lajeado", "Aceitar por " + p));
        for (long c : ch) l.add(String.format(Locale.ROOT, "R$%d,%02d", c / 100, c % 100));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(i < 8 ? new int[]{0, i * 100, 800, i * 100 + 60} : new int[]{(i - 8) * 260, 900, (i - 8) * 260 + 220, 960});
        return Negocia99.planAll(l, b).get(0);
    }
    public static void main(String[] a) {
        Negocia99.Plan p = plan(2142, 1.2, 6.9, false, false); // a real de 11:08
        if (p.kind != 3) throw new AssertionError("R$21,42 a R$2,64/km perto tinha que aceitar direto: " + p.why);
        p = plan(2142, 1.2, 6.9, false, true);
        if (p.kind != 3) throw new AssertionError("em corrida também aceita direto: " + p.why);
        p = plan(2400, 1.0, 8.0, true, false); // pico: R$2,67/km
        if (p.kind != 3) throw new AssertionError("pico R$2,67/km perto aceita direto: " + p.why);
        p = plan(1500, 1.0, 7.0, false, false); // R$1,88/km perto, abaixo de R$2,50: continua pedindo o botão mais caro
        if (p.kind != 1) throw new AssertionError("R$1,88/km perto ainda pede o botão mais caro: " + p.why);
        p = plan(1300, 2.5, 5.0, false, false); // fora do pico R$13 a R$1,73/km
        if (p.kind != 3) throw new AssertionError("fora do pico R$1,73/km aceita: " + p.why);
        p = plan(1230, 2.5, 5.0, false, false); // R$1,64/km
        if (p.kind == 3) throw new AssertionError("fora do pico R$1,64/km não aceita direto: " + p.why);
        System.out.println("ok 5.113 corrida boa aceita direto; fora do pico a partir de R$1,70/km");
    }
}
