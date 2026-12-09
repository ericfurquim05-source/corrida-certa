import br.com.corridacerta.*;
import java.util.*;
/** 5.143 (Eric, 08/12 12:29): dois critérios, tempo ou km, vale o que estiver mais perto da oferta.
 *  Aceita se pagar um dos dois; negocia pedindo o menor dos dois; X só se nenhum serve. */
public class DoisCriterios5143Test {
    static void config(boolean peak) {
        Negocia99.picoOn = true; Negocia99.turnosOn = true; Negocia99.carModeOn = true; Negocia99.carPaid = false;
        Negocia99.foraRateCents = 150; Negocia99.foraMinCents = 850; Negocia99.foraLongFareCents = 1500; Negocia99.foraShortRateCents = 170;
        Negocia99.rateCents = 185; Negocia99.smallRateCents = 185; Negocia99.nearRateCents = 185; Negocia99.smallBelowCents = 1500; Negocia99.nearKm = 1.5;
        Negocia99.minCents = peak ? 1000 : 850; Negocia99.nearMinCents = 850; Negocia99.negFloorCents = 110; Negocia99.maxRaisePct = 100;
        Negocia99.encaixeOn = false; Negocia99.picoNegFromCents = 170; Negocia99.picoMinCents = 1000;
        Negocia99.analisaOn = false; Negocia99.maiorPerto = true; Negocia99.idleNow = false; Negocia99.inTrip = false;
        Negocia99.peakNow = peak; Negocia99.picoRateCents = 220; Negocia99.morningNow = !peak; Negocia99.manhaRateCents = 150; Negocia99.manhaMinCents = 850; Negocia99.tardeRateCents = 220;
        Tempo.on = true; Tempo.rateCents = 100; Tempo.rateOffCents = 90; Tempo.negCents = 65; VoltaCentro.simDefaults = true;
    }
    static String m(long c) { return String.format(Locale.ROOT, "R$%d,%02d", c / 100, c % 100); }
    static String k(double v) { return String.format(new Locale("pt", "BR"), "%.1f", v); }
    static Negocia99.Plan card(long offer, int pm, double pk, int tm, double tk) {
        List<String> l = new ArrayList<>(Arrays.asList("Negocia • Dinheiro", "R$" + m(offer).substring(2), "4,9 • 40 corridas", pm + " min (" + k(pk) + " km)", "Rua A, 10 - Centro", tm + " min (" + k(tk) + " km)", "Rua B, 20 - Americano, Lajeado", "Aceitar por R$" + m(offer).substring(2), m(Math.round(offer * 1.05)), m(Math.round(offer * 1.10)), m(Math.round(offer * 1.18))));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(i < 8 ? new int[]{0, i * 100, 800, i * 100 + 60} : new int[]{(i - 8) * 260, 900, (i - 8) * 260 + 220, 960});
        return Negocia99.planAll(l, b).get(0);
    }
    public static void main(String[] a) { Negocia99.foraNegFromCents = 110; Negocia99.picoNegFromCents = 170; /* 5.155 subiu: R$1,80 fora e R$1,90 no pico (testado no Regua5155Test) */
        config(false);
        // paga o minuto mas não o km: R$10 em 9 min, 6,5 km (R$1,54/km; R$1,11/min) -> aceita pelo tempo
        Negocia99.Plan p = card(1000, 3, 1.5, 6, 5.0);
        if (p.kind != 3) throw new AssertionError("paga o tempo: aceita: " + p.why);
        // paga o km mas não o minuto: R$16 em 25 min, 9 km (R$1,78/km; R$0,64/min) -> aceita pelo km (fora do pico R$15+ a R$1,50)
        p = card(1600, 5, 2.0, 20, 7.0);
        if (p.kind != 3) throw new AssertionError("paga o km: aceita: " + p.why);
        // o exemplo dele: R$1,50/km em 14 min. Ex.: R$11 em 7,4 km e 14 min: tempo pede R$12,60, km pede R$12,58 (1,70) -> pede o menor
        p = card(1100, 4, 2.0, 10, 5.4);
        if (!(p.kind == 1 || p.kind == 2)) throw new AssertionError("negocia: " + p.why);
        long tNeed = Tempo.need(14, 7.4, 850, 0);
        if (p.cents > tNeed + 100) throw new AssertionError("pediu mais que o tempo pede (" + m(tNeed) + "): " + m(p.cents) + " " + p.why);
        // nenhum serve: R$5 em 20 min, 8 km -> X
        p = card(500, 5, 2.0, 15, 6.0);
        if (p.kind != 0 || !Negocia99.xReason(p.why)) throw new AssertionError("X: " + p.why);
        System.out.println("ok 5.143 dois critérios (tempo ou km, o mais perto)");
    }
}
