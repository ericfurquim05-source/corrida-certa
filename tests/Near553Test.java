import br.com.corridacerta.Negocia99;
import java.util.*;
/** 5.53: pagando o carro, passageiro perto com Negocia abaixo de R$2,30/km negocia primeiro (29/11: R$11,15 em 1,2 + 4,4 km aceitou a R$1,99/km). */
public class Near553Test {
    static Negocia99.Plan nego(String price, String pick, String trip, String... chips) {
        String v = price.substring(2);
        List<String> l = new ArrayList<>(Arrays.asList("Negocia • Dinheiro", price, "4,95 • 45 corridas", "4 min (" + pick + " km)", "Rua A", "8 min (" + trip + " km)", "Rua B", "Aceitar por R$" + v));
        l.addAll(Arrays.asList(chips));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(i < 8 ? new int[]{0, i * 100, 800, i * 100 + 60} : new int[]{(i - 8) * 260, 900, (i - 8) * 260 + 220, 960});
        return Negocia99.planAll(l, b).get(0);
    }
    public static void main(String[] a) { Negocia99.foraNegFromCents = 110; Negocia99.picoNegFromCents = 170; /* 5.155 subiu: R$1,80 fora e R$1,90 no pico (testado no Regua5155Test) */
        Negocia99.minCents = 1000; Negocia99.nearMinCents = 1000; Negocia99.rateCents = 180; Negocia99.smallRateCents = 180; Negocia99.nearRateCents = 230; Negocia99.smallBelowCents = 0; Negocia99.nearKm = 1.7;
        Negocia99.idleNow = false; Negocia99.inTrip = false; Negocia99.encaixeOn = false; Negocia99.turnosOn = true; Negocia99.carModeOn = true; Negocia99.morningNow = true;
        Negocia99.manhaRateCents = 137; Negocia99.manhaMinCents = 1000; Negocia99.tardeRateCents = 200; Negocia99.maxRaisePct = 25; Negocia99.negFloorCents = 170;
        Negocia99.Plan p = nego("R$11,15", "1,2", "4,4", "R$11,71", "R$12,27", "R$12,90");
        if (p.kind != 1 && p.kind != 2) throw new AssertionError("perto: negocia primeiro: " + p.kind + " " + p.why);
        if (p.cents < 1280 || p.cents > 1300) throw new AssertionError("pede ~R$12,90 (R$2,30/km): " + p.cents + " " + p.why);
        Negocia99.Plan q = nego("R$11,15", "3,0", "4,4", "R$11,71", "R$12,27", "R$12,90");
        if (q.kind != 1 && q.kind != 2) throw new AssertionError("5.82: longe também negocia primeiro: " + q.why);
        System.out.println("ok perto negocia 5.53");
    }
}
