import br.com.corridacerta.Negocia99;
/** 5.31: modo pagar o carro: custo do km + margem; pagando aceita a partir disso; pago, só a partir de R$1,70/km. */
public class CarMode531Test {
    public static void main(String[] a) { Negocia99.foraNegFromCents = 110; Negocia99.picoNegFromCents = 170; /* 5.155 subiu: R$1,80 fora e R$1,90 no pico (testado no Regua5155Test) */
        // aluguel R$207,85/dia, energia R$0,28/km, 300 km/dia, margem R$0,10 -> 0,28 + 0,69 + 0,10 = R$1,07/km
        long r = Negocia99.payRate(20785, 28.17, 300, 10);
        if (r != 107) throw new AssertionError("custo do km: " + r);
        if (Negocia99.payRate(20785, 28.17, 200, 10) != 142) throw new AssertionError("200 km/dia");
        Negocia99.minCents = 1000; Negocia99.nearMinCents = 1000; Negocia99.rateCents = 180; Negocia99.smallRateCents = 210; Negocia99.nearRateCents = 230; Negocia99.smallBelowCents = 2000; Negocia99.nearKm = 1.2;
        Negocia99.idleNow = false; Negocia99.inTrip = false; Negocia99.encaixeOn = false; Negocia99.maxRaisePct = 25; Negocia99.negFloorCents = 180;
        // pagando o carro (usa o caminho da manhã)
        Negocia99.turnosOn = true; Negocia99.morningNow = true; Negocia99.manhaRateCents = r; Negocia99.manhaMinCents = 1000; Negocia99.tardeRateCents = 170;
        // R$10,20 por 8,9 km = 1,15/km: pagando, aceita (não some)
        if (Negocia99.willDismiss(1020, 2.0, 8.9)) throw new AssertionError("pagando: 1,15/km aceita");
        // carro pago: R$10,20 por 8,9 km fica abaixo de 1,70 e mesmo com +25% (12,80 = 1,44) não chega -> X
        Negocia99.morningNow = false;
        if (!Negocia99.willDismiss(1020, 2.0, 8.9)) throw new AssertionError("pago: 1,15/km vai pro X");
        // pago: R$15 por 8 km = 1,88/km aceita
        if (Negocia99.willDismiss(1500, 2.0, 8.0)) throw new AssertionError("pago: 1,88/km aceita");
        System.out.println("ok modo pagar o carro 5.31: R$" + r / 100.0 + "/km");
    }
}
