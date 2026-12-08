import br.com.corridacerta.*;
/** 5.142 (Eric, 08/12 11:43): R$1,00 por minuto no pico, R$0,90 fora. A dele: R$17,92 em 13 min (3 + 10) aceita. A de R$18,66 com 7,3 km de busca não. */
public class Minuto5142Test {
    public static void main(String[] a) {
        Tempo.on = true; Tempo.rateCents = 100; Tempo.rateOffCents = 90; Tempo.negCents = 65; Negocia99.picoOn = true; Negocia99.idleNow = false;
        Negocia99.peakNow = true;
        if (Tempo.rateNow() != 100) throw new AssertionError("pico R$1,00");
        if (Tempo.need(13, 9.3, 1000, 0) > 1792) throw new AssertionError("R$17,92 em 13 min no pico tem que passar");
        Negocia99.peakNow = false;
        if (Tempo.rateNow() != 90) throw new AssertionError("fora R$0,90");
        if (Tempo.need(13, 9.3, 850, 0) != 1170) throw new AssertionError("fora: 13 min x R$0,90 = R$11,70, deu " + Tempo.need(13, 9.3, 850, 0));
        double[] l = Tempo.legs("16 min (7,3 km) Rua A - Conventos 11 min (5,0 km) Rua B - Montanha");
        long n = Tempo.need(l[0] + l[1], l[2] + l[3], 850, 0);
        if (1866 >= n) throw new AssertionError("R$18,66 em 27 min (R$0,69/min) não pode aceitar direto");
        try { String n99 = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("src/br/com/corridacerta/Negocia99.java")), "UTF-8");
            if (!n99.contains("putInt(Tempo.PREF_RATE, 100).putInt(Tempo.PREF_RATE_OFF, 100)")) throw new AssertionError("5.144: R$1,00/min no pico e fora"); } catch (java.io.IOException e) { throw new AssertionError(e); }
        System.out.println("ok 5.142 R$1,00/min no pico, R$0,90 fora");
    }
}
