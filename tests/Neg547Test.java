import br.com.corridacerta.Negocia99;
import br.com.corridacerta.Rota77Ledger;
import java.util.*;
/** 5.47 (28/11 à noite): carro pago = mínimo R$15 E R$2,00/km também na negociação; corrida do Rota não trava a 99 por 25 min. */
public class Neg547Test {
    static Negocia99.Plan nego(String price, String pick, String trip) {
        String v = price.substring(2);
        List<String> l = new ArrayList<>(Arrays.asList("Negocia • Dinheiro", price, "4,95 • 45 corridas", "8 min (" + pick + " km)", "Rua A", "6 min (" + trip + " km)", "Rua B", "Aceitar por R$" + v, "R$15,50", "R$16,20", "R$17,00"));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(i < 8 ? new int[]{0, i * 100, 800, i * 100 + 60} : new int[]{(i - 8) * 260, 900, (i - 8) * 260 + 220, 960});
        return Negocia99.planAll(l, b).get(0);
    }
    public static void main(String[] a) { Negocia99.foraNegFromCents = 110; Negocia99.picoNegFromCents = 170; /* 5.155 subiu: R$1,80 fora e R$1,90 no pico (testado no Regua5155Test) */
        Negocia99.minCents = 1500; Negocia99.nearMinCents = 1000; Negocia99.rateCents = 200; Negocia99.smallRateCents = 200; Negocia99.nearRateCents = 200; Negocia99.smallBelowCents = 0; Negocia99.nearKm = 1.7;
        Negocia99.idleNow = false; Negocia99.inTrip = false; Negocia99.encaixeOn = false; Negocia99.turnosOn = true; Negocia99.carModeOn = true; Negocia99.morningNow = false;
        Negocia99.manhaRateCents = 144; Negocia99.manhaMinCents = 1000; Negocia99.tardeRateCents = 200; Negocia99.maxRaisePct = 25; Negocia99.negFloorCents = 170;
        // 22:23 R$13,03 em 4,5 + 8,6 km: antes pediu R$16,30 (R$1,24/km). Agora precisa R$26,20 (R$2/km), passa do dobro -> X
        Negocia99.Plan p = nego("R$13,03", "4,5", "8,6");
        if (p.kind != 0) throw new AssertionError("13,03 em 13,1 km vai pro X: " + p.why);
        if (!Negocia99.willDismiss(1303, 4.5, 13.1)) throw new AssertionError("willDismiss 13,03");
        // 22:41 R$14,74 em 1,9 + 7,3 km: pede R$18,40 (R$2,00/km)
        p = nego("R$14,74", "1,9", "7,3");
        if (p.kind == 0 || p.cents < 1840 || p.cents > 1900) throw new AssertionError("14,74 pede ~18,40: " + p.kind + " " + p.cents + " " + p.why);
        if (Negocia99.willDismiss(1474, 1.9, 9.2)) throw new AssertionError("willDismiss 14,74");
        // R$9,77 em 1,9 + 3,7 km: pede R$15 (R$2,68/km)
        p = nego("R$9,77", "1,9", "3,7");
        if (p.kind == 0 || p.cents < 1500 || p.cents > 1550) throw new AssertionError("9,77 pede 15: " + p.kind + " " + p.cents + " " + p.why);
        // R$7,08 longe: nem o dobro chega em R$15 -> X; perto (até 1,7 km) o mínimo é R$10 (regra de perto) -> pede R$10
        if (nego("R$7,08", "2,5", "2,0").kind != 0) throw new AssertionError("7,08 longe X");
        Negocia99.Plan q = nego("R$7,08", "1,2", "2,0"); if (q.kind == 0 || q.cents < 1000) throw new AssertionError("7,08 perto pede R$10 ou mais (5.104: a opção mais cara): " + q.cents + " " + q.why);
        // aceita: R$20 em 9 km (R$2,22/km) sim; R$20 em 14 km (R$1,43/km) não aceita direto
        if (nego("R$20,00", "2,0", "7,0").kind != 3) throw new AssertionError("20 em 9 km aceita");
        if (nego("R$20,00", "3,0", "11,0").kind == 3) throw new AssertionError("20 em 14 km não aceita");
        // Rota: 258 m + 1,45 km -> uns 13 min de corrida (antes travava a 99 por 25 min depois da última tela)
        long m = Rota77Ledger.rideMinutes("recusar r$ 11,43 r$ 6,69/km 1.1x 5,0 (258m) r. quintino bocaiuva, 99 - americano 5 min (1,45 km) r. arthur bernardes, 74");
        if (m != 13) throw new AssertionError("rota 1,7 km: " + m);
        if (Rota77Ledger.rideMinutes("(3,89 km) lajeado 10 min (8,73 km)") != 46) throw new AssertionError("rota longa");
        if (Rota77Ledger.rideMinutes("sem distâncias") != 25) throw new AssertionError("sem km: 25 como antes");
        System.out.println("ok R$15 e R$2/km + Rota destrava 5.47");
    }
}
