import br.com.corridacerta.Negocia99;
/** 5.24: passageiro perto: mínimo próprio (R$10) mesmo com o mínimo geral em R$12; R$6 perto pede R$10. */
public class NearMin524Test {
    public static void main(String[] a) {
        Negocia99.minCents = 1200; Negocia99.nearMinCents = 1000; Negocia99.rateCents = 180; Negocia99.smallRateCents = 210; Negocia99.nearRateCents = 230; Negocia99.smallBelowCents = 2000; Negocia99.nearKm = 1.2;
        Negocia99.idleNow = false; Negocia99.inTrip = false; Negocia99.encaixeOn = false; Negocia99.turnosOn = true; Negocia99.morningNow = false;
        Negocia99.tardeRateCents = 190; Negocia99.maxRaisePct = 25; Negocia99.negFloorCents = 180;
        // R$6,00, busca 0,7 + 2,3 km: perto, pede R$10 (dentro do dobro R$12) -> negocia
        if (Negocia99.willDismiss(600, 0.7, 3.0)) throw new AssertionError("6,00 perto negocia até R$10");
        // R$4,90 perto: nem o dobro (R$9,80) chega em R$10 -> X
        if (!Negocia99.willDismiss(490, 0.7, 3.0)) throw new AssertionError("4,90 nem o dobro");
        // R$10,20 perto por 3 km: já paga o mínimo de perto e 3,40/km -> não some (aceita)
        if (Negocia99.willDismiss(1020, 0.7, 3.0)) throw new AssertionError("10,20 perto aceita");
        // longe (busca 2 km > 1,2): R$8,00 +25% = R$10,00 < mínimo geral R$12 -> X
        if (Negocia99.willDismiss(800, 2.0, 4.0)) throw new AssertionError("5.43: 8,00 longe pede o mínimo R$12");
        System.out.println("ok mínimo perto 5.24");
    }
}
