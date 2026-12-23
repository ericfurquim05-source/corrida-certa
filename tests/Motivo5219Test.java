import br.com.corridacerta.*;
/** 5.219 (Eric, 17/12 07:48: "recusou uma corrida de R$24 pagando R$1,54, qual o critério?"): o motivo mostra a régua do Rota, não o "R$2,32 pagando o carro" antigo. */
public class Motivo5219Test {
    public static void main(String[] a) {
        String m = Negocia99.rotaRuleTxt(1800, 1.54);
        if (!m.equals("precisa R$2,50/km; pagava R$1,54/km")) throw new AssertionError(m);
        if (Negocia99.rotaOk(2425, 1.54, true) || !Negocia99.rotaOk(2425, 2.50, false)) throw new AssertionError("5.235: Rota R$20+ também só a R$2,50/km");
        if (!Negocia99.rotaRuleTxt(942, 2.07).startsWith("abaixo de R$10 precisa R$3,50/km")) throw new AssertionError("corridinha");
        if (!Negocia99.rotaRuleTxt(1200, 1.95).startsWith("precisa R$2,50/km")) throw new AssertionError("média");
        System.out.println("ok 5.219 motivo da recusa do Rota pela régua");
    }
}
