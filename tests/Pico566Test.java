import br.com.corridacerta.*;
public class Pico566Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static int t(int h, int m) { return h * 60 + m; }
    public static void main(String[] a) {
        String s = Negocia99.DEFAULT_PICOS;
        ok(!Negocia99.inPeak(s, t(6, 29)), "6:29 fora"); ok(Negocia99.inPeak(s, t(6, 30)), "6:30 pico"); ok(Negocia99.inPeak(s, t(8, 59)), "8:59 pico"); ok(!Negocia99.inPeak(s, t(9, 0)), "9:00 fora");
        ok(!Negocia99.inPeak(s, t(10, 59)), "10:59 fora"); ok(Negocia99.inPeak(s, t(12, 0)), "meio-dia pico"); ok(Negocia99.inPeak(s, t(13, 29)), "13:29 pico"); ok(!Negocia99.inPeak(s, t(13, 30)), "13:30 fora");
        ok(Negocia99.inPeak(s, t(17, 0)), "17h pico"); ok(Negocia99.inPeak(s, t(19, 29)), "19:29 pico"); ok(!Negocia99.inPeak(s, t(19, 30)), "19:30 fora"); ok(!Negocia99.inPeak(s, t(3, 0)), "madrugada fora");
        ok(Negocia99.inPeak("22-2", t(1, 0)) && !Negocia99.inPeak("22-2", t(3, 0)), "passa da meia-noite");
        ok(Negocia99.validPicos("06:30-09:00,11:00-14:00,17:00-20:00") && Negocia99.validPicos("7-9") && !Negocia99.validPicos("manhã") && !Negocia99.validPicos(""), "validação");
        ok(Negocia99.MIN_RATE_CENTS == 155 && Negocia99.picoRateCents == 230 && Negocia99.picoMinCents == 1200 && Negocia99.foraRateCents == 155 && Negocia99.foraMinCents == 900, "padrões");
        java.math.BigDecimal km = new java.math.BigDecimal("10");
        RotaNegociaPolicy.acceptRateCents = 155; RotaNegociaPolicy.carRateCents = 230; RotaNegociaPolicy.maxRaisePct = 25;
        ok(RotaNegociaPolicy.target(km, false, 1000, 155, 1600) == 2000, "pico: R$16 em 10 km pede R$20 (+25%), não R$23: " + RotaNegociaPolicy.target(km, false, 1000, 155, 1600));
        ok(RotaNegociaPolicy.target(km, false, 1000, 155, 2000) == 2300, "pico: R$20 pede R$23 (teto do R$/km): " + RotaNegociaPolicy.target(km, false, 1000, 155, 2000));
        RotaNegociaPolicy.carRateCents = 155;
        ok(RotaNegociaPolicy.target(km, false, 1000, 155, 1520) == 1550, "fora do pico: R$15,20 pede R$15,50");
        ok(RotaNegociaPolicy.target(new java.math.BigDecimal("4"), false, 900, 155, 620) == 1000, "corrida curta: proposta mínima R$10");
        System.out.println("ok 5.67 horário de pico e proposta do Rota em %");
    }
}
