import br.com.corridacerta.Negocia99;
import java.util.*;
/** 5.131 (Eric, 07/12 17:06): "abaixo de 8,50 não precisa nem aceitar; corridinha tem que pagar R$2,70/km". Vale em qualquer horário, 99 e Rota. */
public class Corridinha5131Test {
    static void config(boolean peak) {
        Negocia99.picoOn = true; Negocia99.turnosOn = true; Negocia99.carModeOn = true; Negocia99.carPaid = false;
        Negocia99.foraRateCents = 150; Negocia99.foraMinCents = 850; Negocia99.foraLongFareCents = 1500; Negocia99.foraShortRateCents = 170;
        Negocia99.rateCents = 185; Negocia99.smallRateCents = 185; Negocia99.nearRateCents = 185; Negocia99.smallBelowCents = 1500; Negocia99.nearKm = 1.5;
        Negocia99.minCents = 850; Negocia99.nearMinCents = 850; Negocia99.negFloorCents = 110; Negocia99.maxRaisePct = 100;
        Negocia99.encaixeOn = true; Negocia99.encaixeRateCents = 145; Negocia99.picoNegFromCents = 170; Negocia99.picoMinCents = 1000;
        Negocia99.analisaOn = true; Negocia99.analisaFromCents = 150; Negocia99.maiorPerto = true; Negocia99.idleNow = false; Negocia99.inTrip = false;
        Negocia99.peakNow = peak; Negocia99.picoRateCents = 240; Negocia99.morningNow = !peak; Negocia99.manhaRateCents = 150; Negocia99.manhaMinCents = 850; Negocia99.tardeRateCents = 240;
        if (peak) Negocia99.minCents = 1000;
    }
    static String m(long c) { return String.format(Locale.ROOT, "R$%d,%02d", c / 100, c % 100); }
    static Negocia99.Plan plan(long offer, double pick, double trip) {
        String km1 = String.format(new Locale("pt", "BR"), "%.1f", pick), km2 = String.format(new Locale("pt", "BR"), "%.1f", trip);
        List<String> l = new ArrayList<>(Arrays.asList("Negocia • Dinheiro", "R$" + m(offer).substring(2), "4,9 • 40 corridas", "4 min (" + km1 + " km)", "Rua A, 10 - Centro", "6 min (" + km2 + " km)", "Rua B, 20 - Americano, Lajeado", "Aceitar por R$" + m(offer).substring(2)));
        l.add(m(Math.round(offer * 1.05))); l.add(m(Math.round(offer * 1.10))); l.add(m(Math.round(offer * 1.18)));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(i < 8 ? new int[]{0, i * 100, 800, i * 100 + 60} : new int[]{(i - 8) * 260, 900, (i - 8) * 260 + 220, 960});
        return Negocia99.planAll(l, b).get(0);
    }
    public static void main(String[] a) {
        for (boolean peak : new boolean[]{false, true}) {
            config(peak);
            // R$7,23 em 3,5 km (Eric, 17:00): nunca aceita
            Negocia99.Plan p = plan(723, 2.1, 1.4);
            if (p.kind == 3) throw new AssertionError((peak ? "pico" : "fora") + ": aceitou R$7,23");
            if (p.kind == 1 && Negocia99.curtaRuim(p.cents, 3.5)) throw new AssertionError("pediu botão que não paga: " + m(p.cents));
            if (p.kind == 2 && (p.cents < 950 || p.cents < 3.5 * 270 - 1e-6)) throw new AssertionError("lápis abaixo da regra: " + m(p.cents));
            // R$9,00 em 4 km (R$2,25/km): não aceita
            p = plan(900, 1.5, 2.5);
            if (p.kind == 3) throw new AssertionError((peak ? "pico" : "fora") + ": aceitou R$9 a R$2,25/km");
            if (p.kind == 0 && !Negocia99.willDismiss(900, 1.5, 4.0)) throw new AssertionError("R$9 a 2,25 ficou parada");
            // R$9,50 em 3 km (R$3,17/km): pode aceitar
            p = plan(950, 1.0, 2.0);
            if (p.kind == 0 && p.why.startsWith("corridinha")) throw new AssertionError("R$9,50 a R$3,17/km barrada");
        }
        if (Negocia99.curtaRuim(1200, 6)) throw new AssertionError("R$12 não é corridinha");
        if (!Negocia99.curtaRuim(840, 2)) throw new AssertionError("abaixo de R$8,50 sempre ruim");
        System.out.println("ok 5.131 corridinha só a partir de R$8,50 e R$2,70/km");
    }
}
