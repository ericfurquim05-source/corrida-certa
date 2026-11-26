import br.com.corridacerta.Negocia99;
/** 5.27: corridinha: R$7,xx pede R$10, R$6,xx pede R$9, se der R$2,30+ por km rodado. */
public class Small527Test {
    public static void main(String[] a) {
        Negocia99.minCents = 1000; Negocia99.nearMinCents = 1000; Negocia99.rateCents = 180; Negocia99.smallRateCents = 210; Negocia99.nearRateCents = 230; Negocia99.smallBelowCents = 2000; Negocia99.nearKm = 1.2;
        Negocia99.idleNow = false; Negocia99.inTrip = false; Negocia99.encaixeOn = false; Negocia99.turnosOn = true; Negocia99.morningNow = false;
        Negocia99.tardeRateCents = 190; Negocia99.maxRaisePct = 25; Negocia99.negFloorCents = 180;
        if (Negocia99.smallAsk(708, 4.0) != 1000) throw new AssertionError("7,08 em 4 km -> R$10");
        if (Negocia99.smallAsk(651, 3.5) != 900) throw new AssertionError("6,51 em 3,5 km -> R$9");
        if (Negocia99.smallAsk(708, 4.8) != 0) throw new AssertionError("R$10 em 4,8 km = 2,08/km < 2,30 -> não");
        if (Negocia99.smallAsk(860, 3.0) != 0) throw new AssertionError("R$8 fica fora da corridinha");
        // 25/11 21:22: R$7,08, busca 1,5 + 3,3 = 4,8 km -> 2,08/km: continua X
        if (!Negocia99.willDismiss(708, 1.5, 4.8)) throw new AssertionError("7,08 em 4,8 km vai pro X");
        // 25/11 19:53: R$6,51, busca 1,6 + 1,9 = 3,5 km -> R$9 = 2,57/km: negocia
        if (Negocia99.willDismiss(651, 1.6, 3.5)) throw new AssertionError("6,51 em 3,5 km pede R$9");
        // 25/11 19:59: R$6,27, 4,8 km -> R$9 = 1,88/km < 2,30: X
        if (!Negocia99.willDismiss(627, 2.3, 4.8)) throw new AssertionError("6,27 em 4,8 km X");
        System.out.println("ok corridinha 5.27");
    }
}
