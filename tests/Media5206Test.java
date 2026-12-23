import br.com.corridacerta.*;
import java.util.*;
/** 5.206 (Eric, 15/12 16:44: "o aplicativo não tá negociando nem aceitando; vi corrida a R$3 o km e ele não aceitou").
 *  1) a média do dia (R$2,50) travava tudo: a 3ª barrinha não chegava e virava X. Agora, se a 3ª paga a régua (R$2,10/km), pede ela.
 *  2) o aceite na lista "Solicitações / escolha uma" travava a 99 por 3 min (o R$16,14 em 4,8 km levou X); lá a trava é de 20 s. */
public class Media5206Test {
    static Negocia99.Plan plan(String offer, String km1, String km2, String... chips) {
        Negocia99.reguaOn = true; Negocia99.so99 = false; Negocia99.picoOn = false; Negocia99.peakNow = false; Negocia99.mediaRateCents = 300; Negocia99.applyRegua();
        Negocia99.idleNow = false; Negocia99.inTrip = false; Negocia99.maxRaisePct = 100;
        List<String> l = new ArrayList<>(Arrays.asList("Negocia • Pgto. no app", offer, "4,89 • 187 corridas", "5 min (" + km1 + " km)", "Rua A, 10 - Centro", "7 min (" + km2 + " km)", "Rua B, 20 - Americano, Lajeado", "Aceitar por " + offer));
        l.addAll(Arrays.asList(chips));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(i < 8 ? new int[]{0, i * 100, 800, i * 100 + 60} : new int[]{(i - 8) * 260, 900, (i - 8) * 260 + 220, 960});
        return Negocia99.barrinha(Negocia99.planAll(l, b).get(0));
    }
    public static void main(String[] a) throws Exception {
        Negocia99.barsOn = true;
        // R$12,17 em 5,5 km (R$2,21): a média pedia R$16,50; a 3ª barrinha R$14,00 paga R$2,55/km (5.235) -> pede a 3ª
        Negocia99.Plan p = plan("R$12,17", "3,5", "2,0", "R$12,78", "R$13,40", "R$14,00");
        if (p.kind != 1 || p.cents != 1400) throw new AssertionError("pede a 3ª barrinha pela régua — " + p.kind + " " + p.cents + " " + p.why);
        // R$12,17 em 5,5 km com a 3ª em R$13,00 (R$2,36/km): nem a régua -> X
        Negocia99.Plan q = plan("R$12,17", "3,5", "2,0", "R$12,40", "R$12,70", "R$13,00");
        if (q.kind != 0) throw new AssertionError("abaixo da régua continua X — " + q.kind + " " + q.why);
        // corrida que já paga a média aceita direto
        Negocia99.Plan r = plan("R$16,14", "2,5", "2,3", "R$16,90", "R$17,50", "R$18,00");
        if (r.kind != 3) throw new AssertionError("R$3,36/km aceita — " + r.kind + " " + r.why);
        // trava do aceite: lista de solicitações 20 s, oferta normal 3 min
        if (!Busy.isList99("Solicitações  Escolha uma  Negocia R$11,20") || Busy.isList99("Negocia • Pgto. no app R$11,20 Aceitar por R$11,20")) throw new AssertionError("lista");
        long t0 = 1_800_000_000_000L;
        Busy.acceptedReal99(t0, 1120); Busy.list99 = true;
        if (!Busy.justAccepted99(t0 + 10_000) || Busy.justAccepted99(t0 + 21_000)) throw new AssertionError("lista: trava 20 s");
        Busy.acceptedReal99(t0, 1120); Busy.list99 = false;
        if (!Busy.justAccepted99(t0 + 120_000)) throw new AssertionError("oferta normal: 3 min");
        Negocia99.reguaOn = false; Negocia99.mediaRateCents = 0;
        System.out.println("ok 5.206 a média não trava a negociação; lance na lista trava só 20 s");
    }
}
