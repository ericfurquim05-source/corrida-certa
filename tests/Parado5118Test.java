import br.com.corridacerta.Negocia99;
import java.util.*;
/** 5.118 (Eric, 06/12): parado 10 min fora do pico, corrida de R$15+ a partir de R$1,45/km aceita sozinha; menor que R$15 continua R$1,70. */
public class Parado5118Test {
    static Negocia99.Plan plan(long offer, double pick, double trip, boolean idle) {
        Negocia99.picoOn = true; Negocia99.turnosOn = true; Negocia99.peakNow = false; Negocia99.idleNow = idle; Negocia99.inTrip = false; Negocia99.morningNow = true;
        Negocia99.picoRateCents = 240; Negocia99.picoMinCents = 1000; Negocia99.minCents = 900; Negocia99.foraRateCents = 150; Negocia99.foraMinCents = 900; Negocia99.foraLongFareCents = 1500; Negocia99.foraShortRateCents = 170;
        Negocia99.rateCents = 185; Negocia99.smallRateCents = 185; Negocia99.nearRateCents = 185; Negocia99.nearMinCents = 1000; Negocia99.manhaRateCents = 150; Negocia99.manhaMinCents = 900; Negocia99.maxRaisePct = 100; Negocia99.nearKm = 1.5;
        Negocia99.encaixeOn = true; Negocia99.encaixeRateCents = 145; Negocia99.encaixeIdleMin = 10; Negocia99.maiorPerto = true;
        String p = String.format(Locale.ROOT, "R$%d,%02d", offer / 100, offer % 100), k1 = String.format(new Locale("pt", "BR"), "%.1f", pick), k2 = String.format(new Locale("pt", "BR"), "%.1f", trip);
        List<String> l = Arrays.asList("R$" + p.substring(2), "Dinheiro", "4 min (" + k1 + " km)", "Rua A - Centro", "9 min (" + k2 + " km)", "Rua B - Americano, Lajeado", "Aceitar");
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(new int[]{0, i * 100, 800, i * 100 + 60});
        return Negocia99.planAll(l, b).get(0);
    }
    public static void main(String[] a) {
        if (Negocia99.GOAL_5118 != 740000) throw new AssertionError("meta");
        Negocia99.Plan p = plan(1820, 2.5, 10.0, true); // R$18,20 em 12,5 km = R$1,46/km, parado
        if (p.kind != 3) throw new AssertionError("parado: R$18,20 a R$1,46/km tinha que aceitar: " + p.why);
        p = plan(1820, 2.5, 10.0, false);
        if (p.kind == 3) throw new AssertionError("sem estar parado R$1,46/km não aceita: " + p.why);
        p = plan(1200, 2.5, 5.5, true); // R$12 a R$1,50/km
        if (p.kind == 3) throw new AssertionError("parado: menor que R$15 a R$1,50 não aceita: " + p.why);
        System.out.println("ok 5.118 parado 10 min aceita R$15+ a partir de R$1,45/km");
    }
}
