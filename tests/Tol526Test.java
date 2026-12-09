import br.com.corridacerta.Negocia99;
/** 5.26: se com o teto falta até R$0,50 para o mínimo, pede o mínimo (25/11 21:21: R$7,86 +25% = R$9,90). */
public class Tol526Test {
    public static void main(String[] a) { Negocia99.foraNegFromCents = 110; Negocia99.picoNegFromCents = 170; /* 5.155 subiu: R$1,80 fora e R$1,90 no pico (testado no Regua5155Test) */
        Negocia99.minCents = 1000; Negocia99.nearMinCents = 1000; Negocia99.rateCents = 180; Negocia99.smallRateCents = 210; Negocia99.nearRateCents = 230; Negocia99.smallBelowCents = 2000; Negocia99.nearKm = 1.2;
        Negocia99.idleNow = false; Negocia99.inTrip = false; Negocia99.encaixeOn = false; Negocia99.turnosOn = true; Negocia99.morningNow = false;
        Negocia99.tardeRateCents = 190; Negocia99.maxRaisePct = 25; Negocia99.negFloorCents = 180;
        // R$7,86, busca 2,0 + 3,2 km: +25% = R$9,90; R$10 = 1,92/km -> negocia
        if (Negocia99.willDismiss(786, 2.0, 5.2)) throw new AssertionError("7,86 negocia até R$10");
        // R$7,79, busca 3,3 + 1,2 km: +25% = R$9,80 -> negocia
        if (Negocia99.willDismiss(779, 3.3, 4.5)) throw new AssertionError("7,79 negocia até R$10");
        // R$7,08: +25% = R$8,90, falta R$1,10 -> X
        if (Negocia99.willDismiss(708, 1.5, 4.8)) throw new AssertionError("5.82: 1,47/km negocia");
        System.out.println("ok tolerância 5.26");
    }
}
