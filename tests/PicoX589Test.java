import br.com.corridacerta.Negocia99;
public class PicoX589Test {
    public static void main(String[] a) { Negocia99.foraNegFromCents = 110; Negocia99.picoNegFromCents = 170; /* 5.155 subiu: R$1,80 fora e R$1,90 no pico (testado no Regua5155Test) */
        Negocia99.minCents = 1200; Negocia99.nearMinCents = 1000; Negocia99.rateCents = 250; Negocia99.smallRateCents = 250; Negocia99.nearRateCents = 250; Negocia99.smallBelowCents = 1500; Negocia99.nearKm = 1.5;
        Negocia99.idleNow = false; Negocia99.inTrip = false; Negocia99.turnosOn = true; Negocia99.carModeOn = true; Negocia99.morningNow = false; Negocia99.maxRaisePct = 100;
        Negocia99.picoOn = true; Negocia99.peakNow = true; Negocia99.tardeRateCents = 250; Negocia99.picoRateCents = 250;
        if (!Negocia99.willDismiss(1690, 2.0, 10.0)) throw new AssertionError("pico: 1,69/km vai pro X"); if (Negocia99.willDismiss(1700, 2.0, 10.0)) throw new AssertionError("5.112: pico 1,70/km negocia");
        if (!Negocia99.willDismiss(1690, 1.0, 10.0)) throw new AssertionError("pico: perto também, 1,69/km X");
        if (Negocia99.willDismiss(1900, 2.0, 10.0)) throw new AssertionError("pico: 1,90/km negocia");
        Negocia99.peakNow = false;
        if (Negocia99.willDismiss(1700, 2.0, 10.0)) throw new AssertionError("fora do pico: 1,70/km negocia");
        System.out.println("ok 5.112 pico 99 só negocia de R$1,70/km");
    }
}
