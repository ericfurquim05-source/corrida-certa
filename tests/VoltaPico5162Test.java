import br.com.corridacerta.Negocia99;
import br.com.corridacerta.VoltaCentro;
import java.util.*;
/** 5.162 (Eric, 09/12 08:19): deixou passageiro na BR-386 (Montanha) às 07:59, e no pico o app recusou as corridas que o traziam de volta
 *  (R$12,98 e R$11,36 da Montanha pra Av. Avelino Talini, R$2,16 e R$1,93/km). Longe pelo GPS + volta pro centro: no pico vale a partir de R$1,90/km. */
public class VoltaPico5162Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static Negocia99.Plan plan(String offer, String... chips) {
        Negocia99.picoOn = true; Negocia99.turnosOn = true; Negocia99.peakNow = true; Negocia99.morningNow = false; Negocia99.idleNow = false; Negocia99.inTrip = false;
        Negocia99.picoRateCents = 260; Negocia99.tardeRateCents = 260; Negocia99.picoMinCents = 1000; Negocia99.minCents = 1000; Negocia99.nearMinCents = 1000; Negocia99.foraMinCents = 1000;
        Negocia99.rateCents = 200; Negocia99.smallRateCents = 200; Negocia99.nearRateCents = 200; Negocia99.nearKm = 1.5; Negocia99.negFloorCents = 110; Negocia99.maxRaisePct = 100;
        Negocia99.analisaOn = false; Negocia99.foraNegFromCents = 180; Negocia99.picoNegFromCents = 190;
        List<String> l = new ArrayList<>(Arrays.asList("Negocia • Dinheiro", offer, "4,80 • 116 corridas", "5 min (1,8 km)", "Residencial Jardins da Montanha, Rua Ana Maria Schuler Azambuja - Montanha", "8 min (4,2 km)", "Avenida Avelino Talini, 94, Universitário", "Aceitar por " + offer));
        l.addAll(Arrays.asList(chips));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(i < 8 ? new int[]{0, i * 100, 800, i * 100 + 60} : new int[]{(i - 8) * 260, 900, (i - 8) * 260 + 220, 960});
        return Negocia99.barrinha(Negocia99.planAll(l, b).get(0));
    }
    public static void main(String[] a) {
        // GPS: longe pela distância do Centro de Lajeado (Montanha vai até a BR-386)
        ok(VoltaCentro.farByGps(-29.4372, -51.9990, "Lajeado") != null, "4+ km do Centro = longe: " + VoltaCentro.farByGps(-29.4372, -51.9990, "Lajeado"));
        ok(VoltaCentro.farByGps(-29.46782, -51.96267, "Lajeado") == null, "no Centro não é longe");
        ok(VoltaCentro.farByGps(-29.4440, -51.9545, "Lajeado") == null, "Univates (Universitário) não é longe");
        ok(VoltaCentro.farByGps(-29.4972, -51.9617, "Estrela") == null, "em Estrela vale a lista de cidades, não a distância");
        ok(VoltaCentro.rateFor(true) == VoltaCentro.voltaRateCents && VoltaCentro.rateFor(false) == VoltaCentro.voltaRateCents, "5.165: volta R$1,60/km no pico e fora");
        // a oferta das 08:02 (R$12,98) com o carro longe: aceita no pico (e com a 3ª barrinha ligada, pede a 3ª)
        VoltaCentro.simDefaults = true; VoltaCentro.lastFarDrop = "4,1 km do Centro"; VoltaCentro.lastFarDropAt = System.currentTimeMillis();
        Negocia99.barsOn = false;
        Negocia99.Plan p = plan("R$12,98", "R$13,63", "R$14,02", "R$14,28");
        ok(p.kind == 3 && p.why.contains("volta"), "longe, voltando pro centro a R$2,16/km no pico: aceita — " + p.kind + " " + p.why);
        Negocia99.barsOn = true;
        Negocia99.Plan q = plan("R$12,98", "R$13,63", "R$14,02", "R$14,28");
        ok(q.kind == 3, "5.163: passa na regra da volta e o passageiro está a 1,8 km: aceita direto — " + q.kind + " " + q.why);
        // abaixo de R$1,90/km nem na volta
        Negocia99.barsOn = false;
        Negocia99.Plan r = plan("R$10,20", "R$10,71", "R$11,02", "R$11,22");
        ok(r.kind == 3, "5.165: R$1,70/km na volta no pico: aceita — " + r.why);
        Negocia99.Plan r2 = plan("R$9,30", "R$9,77", "R$10,04", "R$10,23");
        ok(r2.kind != 3, "R$1,55/km: abaixo de R$1,60 na volta, não aceita direto — " + r2.why);
        // perto do centro (sem longe): regra normal do pico
        VoltaCentro.lastFarDrop = null; VoltaCentro.lastFarDropAt = 0;
        Negocia99.Plan s = plan("R$12,98", "R$13,63", "R$14,02", "R$14,28");
        ok(s.kind != 3, "sem estar longe, R$2,16/km no pico não aceita direto — " + s.why);
        Negocia99.barsOn = true;
        System.out.println("ok 5.162 longe pelo GPS: volta pro centro vale no pico a partir de R$1,90/km");
    }
}
