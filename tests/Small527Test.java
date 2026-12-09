import br.com.corridacerta.Negocia99;
/** 5.43: abaixo de R$10 com Negocia pede sempre R$10 (troca a corridinha da 5.27). */
public class Small527Test {
    public static void main(String[] a) { Negocia99.foraNegFromCents = 110; Negocia99.picoNegFromCents = 170; /* 5.155 subiu: R$1,80 fora e R$1,90 no pico (testado no Regua5155Test) */
        Negocia99.minCents = 1000; Negocia99.nearMinCents = 1000; Negocia99.rateCents = 180; Negocia99.smallRateCents = 210; Negocia99.nearRateCents = 230; Negocia99.smallBelowCents = 2000; Negocia99.nearKm = 1.2;
        Negocia99.idleNow = false; Negocia99.inTrip = false; Negocia99.encaixeOn = false; Negocia99.turnosOn = true; Negocia99.morningNow = false;
        Negocia99.tardeRateCents = 190; Negocia99.maxRaisePct = 25; Negocia99.negFloorCents = 180;
        if (Negocia99.smallAsk(708, 4.0) != 1000) throw new AssertionError("7,08 -> R$10");
        if (Negocia99.smallAsk(651, 3.5) != 1000) throw new AssertionError("6,51 -> R$10 (não mais R$9)");
        if (Negocia99.smallAsk(708, 4.8) != 1000) throw new AssertionError("7,08 em 4,8 km também pede R$10");
        if (Negocia99.smallAsk(1000, 3.0) != 0) throw new AssertionError("R$10 ou mais fica na regra normal");
        if (Negocia99.smallAsk(800, 3.0, 1200) != 1200) throw new AssertionError("mínimo R$12 pede R$12");
        // 28/11 06:42: R$6,24, busca 3,9 + 2,4 = 6,3 km: antes X ("nem com +25%"), agora pede R$10
        if (!Negocia99.willDismiss(624, 3.9, 6.3)) throw new AssertionError("5.80: 0,99/km vai pro X");
        if (Negocia99.willDismiss(708, 1.5, 4.8)) throw new AssertionError("5.82: 1,47/km negocia");
        if (!Negocia99.willDismiss(627, 2.3, 4.8)) throw new AssertionError("5.131: nem o dobro (R$12,54) paga R$2,70/km em 4,8 km -> X");
        // a 99 só deixa pedir até o dobro: R$4,80 não chega em R$10
        if (!Negocia99.willDismiss(480, 1.0, 2.0)) throw new AssertionError("4,80: dobro 9,60 < 10 -> X");
        System.out.println("ok padrão R$10 5.43");
    }
}
