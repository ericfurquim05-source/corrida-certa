import br.com.corridacerta.Negocia99;
import java.util.*;
/** 5.33: cartão "Prioritário" (valor fixo, sem botão Aceitar): aceita tocando no valor (26/11 17:33, R$15,60). */
public class Prio533Test {
    public static void main(String[] a) {
        Negocia99.minCents = 1000; Negocia99.nearMinCents = 1000; Negocia99.rateCents = 180; Negocia99.smallRateCents = 210; Negocia99.nearRateCents = 230; Negocia99.smallBelowCents = 2000; Negocia99.nearKm = 1.2;
        Negocia99.idleNow = false; Negocia99.inTrip = false; Negocia99.encaixeOn = false; Negocia99.maxRaisePct = 25; Negocia99.negFloorCents = 180;
        Negocia99.turnosOn = true; Negocia99.morningNow = true; Negocia99.manhaRateCents = 132; Negocia99.manhaMinCents = 1000; Negocia99.tardeRateCents = 170; // pagando o carro
        List<String> l = Arrays.asList("Dinheiro", "Prioritário", "R$15,60", "R$1,52/km", "R$2,60 Tarifa base dinâmica incl.", "4,92 • 50 corridas • Perfil Essencial", "4 min (1,5 km)", "Rua dos Palmitos, 65, Conventos", "15 min (8,8 km)", "Condomínio Vert Clube, Rua Sen. Alberto", "Pasqualini, 3111 - Universitário");
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(new int[]{60, 1000 + i * 80, 600, 1060 + i * 80});
        Negocia99.Plan p = Negocia99.planBoxes(l, b);
        if (p.kind != 3 || p.box != b.get(2) || p.cents != 1560) throw new AssertionError("pagando: aceita tocando no valor: " + p.kind + " " + p.why);
        Negocia99.morningNow = false; // carro pago: 1,51/km < 1,70 -> não aceita
        p = Negocia99.planBoxes(l, b);
        if (p.kind == 3) throw new AssertionError("pago: não aceita 1,51/km");
        System.out.println("ok prioritário 5.33: " + p.why);
    }
}
