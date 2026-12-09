import br.com.corridacerta.Negocia99;
public class PicoNeg572Test {
    public static void main(String[] a) { Negocia99.foraNegFromCents = 110; Negocia99.picoNegFromCents = 170; /* 5.155 subiu: R$1,80 fora e R$1,90 no pico (testado no Regua5155Test) */
        Negocia99.minCents = 1200; Negocia99.nearMinCents = 1000; Negocia99.rateCents = 230; Negocia99.smallRateCents = 230; Negocia99.nearRateCents = 230; Negocia99.smallBelowCents = 2000; Negocia99.nearKm = 1.2;
        Negocia99.idleNow = false; Negocia99.inTrip = false; Negocia99.encaixeOn = false; Negocia99.turnosOn = true; Negocia99.morningNow = false; Negocia99.carModeOn = true;
        Negocia99.picoOn = true; Negocia99.peakNow = true; Negocia99.picoRateCents = 230; Negocia99.tardeRateCents = 230; Negocia99.maxRaisePct = 25; Negocia99.negFloorCents = 190; Negocia99.picoNegFloorCents = 200;
        // R$17,50 em 10 km (1,75/km): +25% = R$21,90 (2,19/km) -> negocia, não X
        if (!Negocia99.willDismiss(1650, 2.0, 10.0)) throw new AssertionError("5.112: 1,65/km no pico vai pro X"); Negocia99.maxRaisePct = 100; if (Negocia99.willDismiss(1750, 2.0, 10.0)) throw new AssertionError("5.112: 1,75/km no pico negocia"); Negocia99.maxRaisePct = 25; if (Negocia99.willDismiss(1850, 2.0, 10.0)) throw new AssertionError("5.89: 1,85/km no pico negocia");
        // R$15 em 10 km (1,50/km): +25% = R$18,80 (1,88/km) -> X
        if (!Negocia99.willDismiss(1000, 2.0, 10.0)) throw new AssertionError("5.82: 1,00/km vai pro X");
        System.out.println("ok 5.72 pico negocia +25% a partir de R$2,00/km");
    }
}
