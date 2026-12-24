import br.com.corridacerta.*;
public class Media5202Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) {
        // 15/12 12:32: "a 99 não consegue calcular isso sozinha, conforme a gente for fazendo as corridas do Uber?"
        ok(Negocia99.mediaNeed(13000, 100, 250, 210, 210, 300) == 270, "R$130 em 100 km de Uber (R$1,30): os 150 km que faltam a R$2,70: " + Negocia99.mediaNeed(13000, 100, 250, 210, 210, 300));
        ok(Negocia99.mediaNeed(30000, 100, 250, 210, 210, 300) == 210, "média já acima: fica no R$2,10 (nunca baixa)");
        ok(Negocia99.mediaNeed(0, 10, 250, 210, 210, 300) == 210, "começo do dia (menos de 20 km): R$2,10");
        ok(Negocia99.mediaNeed(40000, 240, 250, 210, 210, 300) == 300, "fim do dia muito abaixo: teto R$3,00");
        ok(Negocia99.mediaNeed(20000, 120, 250, 210, 210, 300) == 250, "R$200 em 120 km (R$1,67): os 130 km que faltam a R$2,50: " + Negocia99.mediaNeed(20000, 120, 250, 210, 210, 300));
        ok(Negocia99.mediaDay(13000, 100) == 130 && Negocia99.mediaDay(100, 0) == -1, "média do dia");
        Negocia99.reguaOn = true; Negocia99.so99 = false; Negocia99.picoOn = false; Negocia99.peakNow = false; Negocia99.mediaRateCents = 270; Negocia99.applyRegua();
        ok(Negocia99.rateFor(2.0, 3000) == 270 && Negocia99.fixedWant(3000, 1.0, 10.0, "")[0] == 2700, "a 99 pede a régua da média");
        ok(Negocia99.fixedWant(800, 0.3, 2.0, "")[0] == 800, "corridinha a R$3,00+ continua passando");
        ok(Negocia99.mediaInfo().contains("99 a partir de R$3,00"), Negocia99.mediaInfo());
        Negocia99.picoOn = true; Negocia99.peakNow = true; Negocia99.mediaRateCents = 240; Negocia99.applyRegua();
        ok(Negocia99.rateFor(2.0, 3000) == 250 && Negocia99.MEDIA_TETO_CENTS == Negocia99.REGUA_RATE_CENTS, "5.235: média abaixo da régua: R$2,50; e a média não passa mais dela");
        Negocia99.reguaOn = false; Negocia99.mediaRateCents = 0;
        System.out.println("ok 5.202 a 99 sobe a régua sozinha pra média do dia fechar em R$2,10");
    }
}
