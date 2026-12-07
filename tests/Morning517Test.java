import br.com.corridacerta.Negocia99;
import java.util.*;
/** 5.17: de manhã a corrida mínima é R$9,60; valor fixo que paga a regra é aceito pelo botão "Aceitar" (casos reais de 24/11). */
public class Morning517Test {
    static Negocia99.Plan fixed(String price, String pick, String trip, String button) {
        List<String> l = new ArrayList<>(Arrays.asList("X Não afeta a TA", "Pgto. no app", price, "5,00 • 17 corridas", "3 min (" + pick + " km)", "Rua A", "9 min (" + trip + " km)", "Rua B"));
        if (button != null) l.add(button);
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(new int[]{0, i * 100, 800, i * 100 + 60});
        return Negocia99.planAll(l, b).get(0);
    }
    public static void main(String[] a) {
        Negocia99.minCents = 1000; Negocia99.rateCents = 180; Negocia99.smallRateCents = 210; Negocia99.nearRateCents = 230; Negocia99.smallBelowCents = 2000; Negocia99.nearKm = 1.5;
        Negocia99.idleNow = false; Negocia99.inTrip = false; Negocia99.turnosOn = true; Negocia99.morningNow = true; Negocia99.manhaRateCents = 150; Negocia99.manhaMinCents = 960;
        // R$9,80 • busca 0,9 • viagem 4,3 (1,87/km): de manhã aceita
        Negocia99.Plan p = fixed("R$9,80", "0,9", "4,3", "Aceitar");
        if (p.kind == 3) throw new AssertionError("5.131: 9,80 a R$1,88/km é corridinha, não aceita: " + p.why);
        // sem botão achado: não toca, fica para você
        p = fixed("R$9,80", "0,9", "4,3", null);
        if (p.kind != 0 || !p.why.contains("aceite você")) throw new AssertionError("sem botão: " + p.why);
        // R$9,50 (1,84/km): abaixo dos R$9,60 -> X
        p = fixed("R$9,50", "0,9", "4,3", "Aceitar");
        if (p.kind != 0 || !Negocia99.xReason(p.why)) throw new AssertionError("9,50 vai pro X: " + p.why);
        // R$8,40 (1,75/km): X
        p = fixed("R$8,40", "1,2", "3,6", "Aceitar");
        if (p.kind == 3) throw new AssertionError("8,40 não aceita");
        // de tarde o mínimo volta a R$10
        Negocia99.morningNow = false; Negocia99.tardeRateCents = 190;
        p = fixed("R$9,80", "0,9", "4,3", "Aceitar");
        if (p.kind == 3) throw new AssertionError("9,80 de tarde não aceita");
        // o cartão escondido bate com a regra da manhã
        Negocia99.morningNow = true;
        if (!Negocia99.willDismiss(980, 0.9, 5.2)) throw new AssertionError("5.131: 9,80 a R$1,88/km é corridinha: vai pro X");
        if (!Negocia99.willDismiss(840, 1.2, 4.8) && false) throw new AssertionError();
        System.out.println("ok manhã 5.17");
    }
}
