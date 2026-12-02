import br.com.corridacerta.*;
import java.util.*;
public class Curta587Test {
    static Negocia99.Plan nego(String price, String pick, String trip) {
        String v = price.substring(2);
        List<String> l = new ArrayList<>(Arrays.asList("Negocia • Dinheiro", price, "4,95 • 45 corridas", "4 min (" + pick + " km)", "Rua A", "8 min (" + trip + " km)", "Rua B", "Aceitar por R$" + v, "R$1", "R$2", "R$3"));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(i < 8 ? new int[]{0, i * 100, 800, i * 100 + 60} : new int[]{(i - 8) * 260, 900, (i - 8) * 260 + 220, 960});
        return Negocia99.planAll(l, b).get(0);
    }
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) {
        Negocia99.minCents = 1000; Negocia99.nearMinCents = 1000; Negocia99.rateCents = 185; Negocia99.smallRateCents = 185; Negocia99.nearRateCents = 185; Negocia99.smallBelowCents = 1500; Negocia99.nearKm = 1.5;
        Negocia99.idleNow = false; Negocia99.inTrip = false; Negocia99.encaixeOn = true; Negocia99.encaixeRateCents = 165; Negocia99.turnosOn = true; Negocia99.carModeOn = true;
        Negocia99.picoOn = true; Negocia99.peakNow = false; Negocia99.morningNow = true; Negocia99.manhaRateCents = 165; Negocia99.manhaMinCents = 900; Negocia99.tardeRateCents = 250; Negocia99.maxRaisePct = 100; Negocia99.negFloorCents = 110;
        Negocia99.Plan p = nego("R$9,74", "1,0", "2,1"); // 3,1 km -> 3,14/km
        ok(p.kind == 3, "R$9,74 em 3,1 km aceita: " + p.kind + " " + p.why);
        p = nego("R$7,87", "2,0", "2,2"); // 4,2 km -> 1,87/km
        ok(p.kind != 3, "R$7,87 a 1,87/km não aceita direto: " + p.why);
        p = nego("R$5,50", "0,5", "1,0");
        ok(p.kind != 3, "abaixo de R$6 não aceita direto: " + p.why);
        ok(!Negocia99.willDismiss(974, 1.0, 3.1), "cartão não some");
        RotaNegociaPolicy.minFareCents = 1000;
        ok(!RotaNegociaPolicy.needs(800, new java.math.BigDecimal("3"), false), "Rota R$8 em 3 km aceita direto, sem negociar");
        System.out.println("ok 5.87 corrida curta a R$2,50/km+");
    }
}
