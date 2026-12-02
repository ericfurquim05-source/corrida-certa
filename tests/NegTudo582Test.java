import br.com.corridacerta.Negocia99;
import java.util.*;
/** 5.82: fora do pico negocia tudo a R$2,00/km (perto R$2,50); parado 15 min aceita a partir de R$1,65/km em corrida de R$15+; X só abaixo de R$1,10/km. */
public class NegTudo582Test {
    static Negocia99.Plan nego(String price, String pick, String trip, String... chips) {
        String v = price.substring(2);
        List<String> l = new ArrayList<>(Arrays.asList("Negocia • Dinheiro", price, "4,95 • 45 corridas", "4 min (" + pick + " km)", "Rua A", "8 min (" + trip + " km)", "Rua B", "Aceitar por R$" + v));
        l.addAll(Arrays.asList(chips));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(i < 8 ? new int[]{0, i * 100, 800, i * 100 + 60} : new int[]{(i - 8) * 260, 900, (i - 8) * 260 + 220, 960});
        return Negocia99.planAll(l, b).get(0);
    }
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) {
        Negocia99.minCents = 900; Negocia99.nearMinCents = 900; Negocia99.rateCents = 200; Negocia99.smallRateCents = 200; Negocia99.nearRateCents = 250; Negocia99.smallBelowCents = 1500; Negocia99.nearKm = 1.5;
        Negocia99.idleNow = false; Negocia99.inTrip = false; Negocia99.encaixeOn = true; Negocia99.encaixeRateCents = 165; Negocia99.turnosOn = true; Negocia99.carModeOn = true;
        Negocia99.picoOn = true; Negocia99.peakNow = false; Negocia99.morningNow = true; Negocia99.manhaRateCents = 165; Negocia99.manhaMinCents = 900; Negocia99.tardeRateCents = 250; Negocia99.maxRaisePct = 100; Negocia99.negFloorCents = 110;
        // R$17 em 3 + 7 km (1,70/km), fora do pico: negocia pedindo ~R$20
        Negocia99.Plan p = nego("R$17,00", "3,0", "7,0", "R$17,85", "R$18,70", "R$19,55");
        ok(p.kind == 1 || p.kind == 2, "1,70/km fora do pico negocia: " + p.kind + " " + p.why);
        // perto (1,0 km): pede R$2,50/km
        p = nego("R$12,00", "1,0", "5,0", "R$12,60", "R$13,20", "R$13,80");
        ok((p.kind == 1 || p.kind == 2) && p.cents >= 1480, "perto pede ~R$15 (2,50/km): " + p.cents + " " + p.why);
        // R$21 em 10 km já paga R$2,00: aceita direto
        p = nego("R$21,00", "3,0", "7,0", "R$22,05", "R$23,10", "R$24,15");
        ok(p.kind == 3, "2,10/km aceita: " + p.why);
        // parado 15 min: R$17 em 10 km aceita direto
        Negocia99.idleNow = true;
        p = nego("R$17,00", "3,0", "7,0", "R$17,85", "R$18,70", "R$19,55");
        ok(p.kind == 3, "parado aceita 1,70/km em R$15+: " + p.why);
        Negocia99.idleNow = false;
        // R$9 em 10 km (0,90/km): X
        ok(Negocia99.willDismiss(900, 3.0, 10.0), "0,90/km vai pro X");
        System.out.println("ok 5.82 negocia tudo");
    }
}
