import br.com.corridacerta.*;
public class Fixo573Test {
    public static void main(String[] a) {
        Negocia99.minCents = 1200; Negocia99.nearMinCents = 1000; Negocia99.rateCents = 230; Negocia99.smallRateCents = 230; Negocia99.nearRateCents = 230; Negocia99.smallBelowCents = 2000; Negocia99.nearKm = 1.2;
        Negocia99.idleNow = false; Negocia99.inTrip = false; Negocia99.encaixeOn = false; Negocia99.turnosOn = true; Negocia99.morningNow = false; Negocia99.carModeOn = true;
        Negocia99.picoOn = true; Negocia99.peakNow = true; Negocia99.picoRateCents = 230; Negocia99.tardeRateCents = 230; Negocia99.maxRaisePct = 100; Negocia99.negFloorCents = 190; Negocia99.picoNegFloorCents = 200;
        // R$15 em 10 km (1,50/km): pede R$23 (2,30/km) em vez de X
        if (!Negocia99.willDismiss(1500, 2.0, 10.0)) throw new AssertionError("5.89: 1,50/km no pico vai pro X");
        // R$14 em 10 km (1,40/km): oferta abaixo de R$1,50/km -> X
        if (!Negocia99.willDismiss(1000, 2.0, 10.0)) throw new AssertionError("5.82: 1,00/km vai pro X");
        RotaNegociaPolicy.acceptRateCents = 155; RotaNegociaPolicy.carRateCents = 230; RotaNegociaPolicy.maxRaisePct = 100;
        long t = RotaNegociaPolicy.target(new java.math.BigDecimal("10"), false, 1000, 155, 1600);
        if (t != 2300) throw new AssertionError("Rota pede R$23 fixo: " + t);
        System.out.println("ok 5.73 valor fixo R$2,30/km");
    }
}
