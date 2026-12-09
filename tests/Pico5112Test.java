import br.com.corridacerta.Negocia99;
import java.util.*;
import org.json.*;

/** 5.112 (Eric, 05/12 08:35): no pico das 8h o app negociou R$7,96 em 6,4 km (R$1,24/km) e outras de R$1,16 a R$1,66/km porque se achou
 *  "parado" (a corrida das 7h43–8h01 não foi vista começar). No pico só negocia a partir de R$1,70/km, parado ou não; e atividade da 99 zera o parado. */
public class Pico5112Test {
    static Negocia99.Plan plan(long offer, double pick, double trip, boolean idle) {
        Negocia99.picoOn = true; Negocia99.turnosOn = true; Negocia99.peakNow = true; Negocia99.idleNow = idle; Negocia99.inTrip = false; Negocia99.morningNow = false;
        Negocia99.picoRateCents = 240; Negocia99.tardeRateCents = 240; Negocia99.picoMinCents = 1000; Negocia99.minCents = 1000; Negocia99.foraRateCents = 150; Negocia99.foraMinCents = 900;
        Negocia99.manhaRateCents = 150; Negocia99.manhaMinCents = 900; Negocia99.maxRaisePct = 100; Negocia99.analisaOn = true; Negocia99.maiorPerto = true; Negocia99.nearKm = 1.5;
        String p = String.format(Locale.ROOT, "R$%d,%02d", offer / 100, offer % 100), k1 = String.format(new Locale("pt", "BR"), "%.1f", pick), k2 = String.format(new Locale("pt", "BR"), "%.1f", trip);
        List<String> l = new ArrayList<>(Arrays.asList("Negocia • Dinheiro", p, "4,95 • 45 corridas", "4 min (" + k1 + " km)", "Rua A - Centro", "8 min (" + k2 + " km)", "Rua B - Americano, Lajeado", "Aceitar por " + p,
                String.format(Locale.ROOT, "R$%d,%02d", offer * 105 / 10000, offer * 105 / 100 % 100), String.format(Locale.ROOT, "R$%d,%02d", offer * 110 / 10000, offer * 110 / 100 % 100), String.format(Locale.ROOT, "R$%d,%02d", offer * 118 / 10000, offer * 118 / 100 % 100)));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(i < 8 ? new int[]{0, i * 100, 800, i * 100 + 60} : new int[]{(i - 8) * 260, 900, (i - 8) * 260 + 220, 960});
        return Negocia99.planAll(l, b).get(0);
    }
    public static void main(String[] a) throws Exception { Negocia99.foraNegFromCents = 110; Negocia99.picoNegFromCents = 170; /* 5.155 subiu: R$1,80 fora e R$1,90 no pico (testado no Regua5155Test) */
        // ofertas reais de 05/12 08:03–08:33 (pico até 08:30), negociadas com R$/km abaixo de R$1,70
        double[][] real = {{796, 1.8, 4.6}, {641, 1.3, 2.8}, {905, 2.4, 5.4}, {922, 3.7, 4.1}, {1623, 4.8, 5.0}, {1460, 3.3, 5.6}, {1144, 2.7, 4.6}, {743, 2.3, 2.7}, {784, 2.3, 2.7}, {621, 2.3, 2.1}};
        for (double[] o : real) for (boolean idle : new boolean[]{false, true}) {
            Negocia99.Plan p = plan((long) o[0], o[1], o[2], idle);
            if (p.kind == 1 || p.kind == 2) throw new AssertionError("negociou no pico abaixo de R$1,70/km: " + (long) o[0] + " " + o[1] + "+" + o[2] + " parado=" + idle + " → " + p.why);
            if (!Negocia99.willDismiss((long) o[0], o[1], o[1] + o[2]) && !idle) throw new AssertionError("não foi pro X: " + (long) o[0]);
        }
        // R$1,70/km ou mais no pico ainda negocia (R$11,90 em 7 km)
        Negocia99.Plan p = plan(1190, 2.0, 5.0, false);
        if (p.kind != 1 && p.kind != 2) throw new AssertionError("R$1,70/km no pico tinha que negociar: " + p.why);
        // atividade da 99 zera o relógio de parado
        JSONObject snap = new JSONObject().put("pending_rating", new JSONObject().put("at", 5000L)).put("negs", new JSONArray().put(new JSONObject().put("at", 7000L)));
        if (Negocia99.activity99(snap) != 7000L) throw new AssertionError("atividade 99: " + Negocia99.activity99(snap));
        System.out.println("ok 5.112 pico só negocia a partir de R$1,70/km, parado ou não");
    }
}
