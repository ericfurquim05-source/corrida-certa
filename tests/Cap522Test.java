import br.com.corridacerta.Negocia99;
/** 5.22: casos reais de 25/11: pedidos de +60% a +87% viram X; o teto vale também perto. */
public class Cap522Test {
    public static void main(String[] a) { Negocia99.foraNegFromCents = 110; Negocia99.picoNegFromCents = 170; /* 5.155 subiu: R$1,80 fora e R$1,90 no pico (testado no Regua5155Test) */
        Negocia99.minCents = 1200; Negocia99.rateCents = 180; Negocia99.smallRateCents = 210; Negocia99.nearRateCents = 250; Negocia99.smallBelowCents = 2000; Negocia99.nearKm = 2.0;
        Negocia99.idleNow = false; Negocia99.inTrip = false; Negocia99.encaixeOn = false; Negocia99.turnosOn = true; Negocia99.morningNow = false;
        Negocia99.tardeRateCents = 190; Negocia99.maxRaisePct = 25; Negocia99.negFloorCents = 180;
        // 5.23: R$8,13, busca 1,2 + 4,8 km (perto): sobe até o mínimo (R$12 = 2,00/km), não pede R$15 (+86%)
        if (Negocia99.willDismiss(813, 1.2, 6.0)) throw new AssertionError("8,13 perto negocia até o mínimo");
        // 5.43: longe, R$8,13 abaixo do mínimo: pede o mínimo (R$12, dentro do dobro) -> negocia
        if (Negocia99.willDismiss(813, 3.5, 6.0)) throw new AssertionError("5.82: 1,35/km negocia");
        // perto, R$6,00 por 3 km: sobe até R$12 (2x) -> negocia
        if (Negocia99.willDismiss(600, 0.7, 3.0)) throw new AssertionError("6,00 perto negocia");
        // 5.24: perto, R$5,50: o mínimo de perto é R$10 e o dobro (R$11) chega -> negocia
        if (Negocia99.willDismiss(550, 0.7, 3.0)) throw new AssertionError("5,50 perto negocia até R$10");
        // R$14,90, busca 2,0 + 9,1 km (perto): antes pedia R$27,75 (+87%); +25% = R$18,70 = 1,68/km < 1,80 -> X
        if (!Negocia99.willDismiss(1490, 2.0, 11.1)) throw new AssertionError("14,90 perto vai pro X");
        // R$13,35, busca 1,0 + 8,1 km: +25% = R$16,70 = 1,84/km -> negocia (não some)
        if (Negocia99.willDismiss(1335, 1.0, 9.1)) throw new AssertionError("13,35 ainda negocia até +25%");
        if (!Negocia99.xReason("nem com +25% (R$10,20) chega no mínimo de R$12,00")) throw new AssertionError("motivo novo vai pro X");
        System.out.println("ok teto 5.22");
    }
}
