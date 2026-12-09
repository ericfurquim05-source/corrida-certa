import br.com.corridacerta.Negocia99;
import br.com.corridacerta.Insights;
import br.com.corridacerta.OfferLog99;
import br.com.corridacerta.Geo;
import java.util.*;
/** 5.14: milhares de ofertas aleatórias: o cartão escondido tem que bater com a decisão do app, e nada pode quebrar. */
public class Fuzz514Test {
    static String brl(long c) { return String.format(Locale.ROOT, "R$%d,%02d", c / 100, c % 100); }
    static String km(double k) { return String.format(Locale.ROOT, "%.1f", k).replace('.', ','); }
    static Negocia99.Plan plan(long cents, double pick, double trip, boolean negocia) {
        double tot = pick + trip;
        List<String> l = new ArrayList<>(Arrays.asList("X Não afeta a TA", negocia ? "Negocia" : "Pgto. no app", brl(cents), brl(Math.round(cents / tot)).replace("R$", "R$") + "/km", "5,00 • 17 corridas",
            Math.max(1, Math.round(pick * 2)) + " min (" + km(pick) + " km)", "Rua A", Math.max(1, Math.round(trip * 2)) + " min (" + km(trip) + " km)", "Rua B", "Aceitar por " + brl(cents)));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(new int[]{0, i * 100, 800, i * 100 + 60});
        return Negocia99.planAll(l, b).get(0);
    }
    public static void main(String[] a) { Negocia99.foraNegFromCents = 110; Negocia99.picoNegFromCents = 170; /* 5.155 subiu: R$1,80 fora e R$1,90 no pico (testado no Regua5155Test) */
        Random r = new Random(514);
        int checked = 0, mismatch = 0; StringBuilder bad = new StringBuilder();
        for (int combo = 0; combo < 6; combo++) { int turnos = combo % 3; boolean idle = combo >= 3;
            Negocia99.minCents = 1000; Negocia99.rateCents = 180; Negocia99.smallRateCents = 210; Negocia99.nearRateCents = 230; Negocia99.smallBelowCents = 2000; Negocia99.nearKm = 1.5;
            Negocia99.maxRaisePct = 20; Negocia99.negFloorCents = 180; Negocia99.idleNow = idle; Negocia99.inTrip = false; Negocia99.encaixeOn = true; Negocia99.encaixeRateCents = 160;
            Negocia99.turnosOn = turnos > 0; Negocia99.morningNow = turnos == 1; Negocia99.manhaRateCents = 150; Negocia99.tardeRateCents = 200;
            for (int i = 0; i < 3000; i++) {
                double pick = Math.round((0.2 + r.nextDouble() * 6) * 10) / 10.0, trip = Math.round((0.8 + r.nextDouble() * 18) * 10) / 10.0;
                long cents = Math.round((4 + r.nextDouble() * 50) * 100);
                Negocia99.Plan p;
                try { p = plan(cents, pick, trip, true); } catch (Throwable t) { throw new AssertionError("quebrou com " + cents + " " + pick + " " + trip, t); }
                if (p.offerCents <= 0 || p.km <= 0) continue;
                checked++;
                boolean x = p.kind == 0 && Negocia99.xReason(p.why);
                boolean hide = Negocia99.willDismiss(p.offerCents, p.pickupKm, p.km);
                if (hide && !x || !hide && x && p.kind == 0) {
                    mismatch++;
                    if (bad.length() < 1500) bad.append(String.format(Locale.ROOT, "turnos=%d idle=%b %s busca %.1f total %.1f -> plano kind=%d '%s' | esconde=%b%n", turnos, idle, brl(cents), pick, p.km, p.kind, p.why, hide));
                }
                // aceite nunca abaixo do mínimo de valor
                if (p.kind == 3 && !p.why.contains("corrida curta") && p.offerCents < (turnos == 1 ? Math.min(Negocia99.minCents, Negocia99.manhaMinCents) : Negocia99.minCents)) throw new AssertionError("aceitou abaixo do mínimo: " + brl(cents));
            }
        }
        System.out.println("ofertas conferidas: " + checked + ", divergências cartão x decisão: " + mismatch);
        if (mismatch > 0) { System.out.println(bad); throw new AssertionError("divergências: " + mismatch); }
        // sugestões nunca quebram com dados estranhos
        for (int i = 0; i < 500; i++) { int n = r.nextInt(40); int[] rs = new int[n]; boolean[] ok = new boolean[n]; for (int j = 0; j < n; j++) { rs[j] = r.nextInt(120) - 10; ok[j] = r.nextBoolean(); } int[] s = Insights.suggestRaise(rs, ok); if (s != null && (s[0] < 5 || s[0] > 40)) throw new AssertionError("sugestão fora: " + s[0]); }
        // leitura de endereço nunca quebra
        for (int i = 0; i < 2000; i++) { StringBuilder t = new StringBuilder(); String[] parts = {"(", ")", "km", "min", "1,2", " ", "Rua", "aceitar", "R$", "x não afeta", "\n", "12 min (3,4 km)", "(0,5 km)"}; for (int j = 0; j < 12; j++) t.append(parts[r.nextInt(parts.length)]); Geo.parse(t.toString()); }
        System.out.println("ok fuzz 5.14");
    }
}
