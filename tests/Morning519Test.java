import br.com.corridacerta.Negocia99;
import java.util.*;
/** 5.19: de manhã a negociação vale até R$1,50/km (igual ao aceite); de tarde continua R$1,80/km. */
public class Morning519Test {
    static Negocia99.Plan nego(String price, String pick, String trip) {
        String v = price.substring(2);
        List<String> l = new ArrayList<>(Arrays.asList("Negocia • Dinheiro", price, "4,95 • 45 corridas", "8 min (" + pick + " km)", "Rua A", "6 min (" + trip + " km)", "Rua B", "Aceitar por R$" + v, "R$8,40", "R$8,80", "R$9,20"));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(i < 8 ? new int[]{0, i * 100, 800, i * 100 + 60} : new int[]{(i - 8) * 260, 900, (i - 8) * 260 + 220, 960});
        return Negocia99.planAll(l, b).get(0);
    }
    public static void main(String[] a) {
        Negocia99.minCents = 1000; Negocia99.rateCents = 180; Negocia99.smallRateCents = 210; Negocia99.nearRateCents = 230; Negocia99.smallBelowCents = 2000; Negocia99.nearKm = 2.0;
        Negocia99.idleNow = false; Negocia99.inTrip = false; Negocia99.encaixeOn = false; Negocia99.turnosOn = true; Negocia99.manhaRateCents = 150; Negocia99.manhaMinCents = 960;
        Negocia99.tardeRateCents = 190; Negocia99.maxRaisePct = 25; Negocia99.negFloorCents = 180;
        // R$8,00 por 6,0 km: com +25% chega a uns R$10 (1,67/km). De manhã negocia; de tarde vai pro X.
        Negocia99.morningNow = true;
        Negocia99.Plan p = nego("R$8,00", "2,5", "3,5");
        if (p.kind == 0) throw new AssertionError("manhã deveria negociar: " + p.why);
        if (Negocia99.willDismiss(800, 2.5, 6.0)) throw new AssertionError("manhã: cartão não pode sumir");
        Negocia99.morningNow = false;
        p = nego("R$8,00", "2,5", "3,5");
        if (p.kind != 0) throw new AssertionError("tarde deveria ir pro X: " + p.why);
        if (!Negocia99.willDismiss(800, 2.5, 6.0)) throw new AssertionError("tarde: willDismiss deveria bater com o X");
        System.out.println("ok manhã 5.19");
    }
}
