import br.com.corridacerta.Negocia99;
import java.nio.file.*;
import java.util.*;
/** 5.161 (Eric, 09/12 06:51): "não aperta no lápis mais, e escolhe sempre a terceira opção, mesmo que já esteja dentro dos nossos
 *  critérios" — quem pede no Negocia está com pressa. Dados até 08/12: lápis deu certo 22 de 243 (9%), barrinhas 12 de 40 (30%). */
public class Barrinha5161Test {
    static void rules() {
        Negocia99.picoOn = false; Negocia99.turnosOn = false; Negocia99.peakNow = false; Negocia99.morningNow = false; Negocia99.idleNow = false; Negocia99.inTrip = false;
        Negocia99.minCents = 1000; Negocia99.nearMinCents = 1000; Negocia99.rateCents = 200; Negocia99.smallRateCents = 200; Negocia99.nearRateCents = 200; Negocia99.nearKm = 1.5;
        Negocia99.negFloorCents = 110; Negocia99.maxRaisePct = 100; Negocia99.analisaOn = false; Negocia99.foraNegFromCents = 180; Negocia99.picoNegFromCents = 190;
    }
    static Negocia99.Plan plan(String offer, String km1, String km2, String... chips) {
        rules();
        List<String> l = new ArrayList<>(Arrays.asList("Negocia • Pgto. no app", offer, "4,89 • 187 corridas", "5 min (" + km1 + " km)", "Rua A, 10 - Centro", "7 min (" + km2 + " km)", "Rua B, 20 - Americano, Lajeado", "Aceitar por " + offer));
        l.addAll(Arrays.asList(chips));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(i < 8 ? new int[]{0, i * 100, 800, i * 100 + 60} : new int[]{(i - 8) * 260, 900, (i - 8) * 260 + 220, 960});
        return Negocia99.barrinha(Negocia99.planAll(l, b).get(0));
    }
    public static void main(String[] a) throws Exception {
        Negocia99.barsOn = true;
        // 1) já paga a regra (R$13,17 em 6,2 km = R$2,12/km): antes aceitava; agora toca na 3ª barrinha (R$14,49)
        Negocia99.Plan p = plan("R$13,17", "2,5", "3,7", "R$13,83", "R$14,22", "R$14,49");
        if (p.kind != 1 || p.cents != 1449) throw new AssertionError("dentro da regra: 3ª barrinha — " + p.kind + " " + p.why);
        if (p.box[0] < 2 * 260 || p.box[2] > 3 * 260) throw new AssertionError("toca na 3ª barrinha, não na 1ª nem no lápis: " + Arrays.toString(p.box));
        // 2) abaixo da regra, mas a 3ª barrinha chega (R$10,00 em 5,2 km pede R$10,40; 3ª = R$11,00): 3ª barrinha, nunca o lápis
        Negocia99.Plan q = plan("R$10,00", "1,5", "3,7", "R$10,50", "R$10,80", "R$11,00");
        if (q.kind != 1 || q.cents != 1100) throw new AssertionError("3ª barrinha chega na regra — " + q.kind + " " + q.why);
        // 3) precisava de mais que a 3ª barrinha (R$9,40 em 5,2 km pede R$10,40; 3ª = R$10,25): antes era lápis; agora X
        Negocia99.Plan r = plan("R$9,40", "1,5", "3,7", "R$9,87", "R$10,10", "R$10,25");
        rules(); Negocia99.barsOn = false; Negocia99.Plan r0 = plan("R$9,40", "1,5", "3,7", "R$9,87", "R$10,10", "R$10,25"); Negocia99.barsOn = true;
        if (r0.kind != 2) throw new AssertionError("antes: lápis pedindo R$10,40 — " + r0.kind + " " + r0.why);
        if (r.kind == 2) throw new AssertionError("nunca o lápis");
        if (r.kind != 0 || !Negocia99.xReason(r.why)) throw new AssertionError("nem a 3ª barrinha chega: X — " + r.kind + " " + r.why);
        // 4) barrinhas não lidas: não toca no lápis nem aceita no escuro
        Negocia99.Plan s = plan("R$9,50", "1,5", "3,7", "R$9,98");
        if (s.kind == 2) throw new AssertionError("sem as 3 barrinhas: sem lápis");
        // 5) desligado em Ajustes: volta ao jeito antigo
        Negocia99.barsOn = false;
        Negocia99.Plan old = plan("R$13,17", "2,5", "3,7", "R$13,83", "R$14,22", "R$14,49");
        if (old.kind != 3) throw new AssertionError("desligado: aceita direto como antes — " + old.why);
        Negocia99.barsOn = true;
        String n = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Negocia99.java")), "UTF-8");
        if (!n.contains("plans.set(i, barrinha(plans.get(i)));")) throw new AssertionError("a regra vale na hora de tocar");
        if (!n.contains("barsOn = p.getBoolean(PREF_BARS, true);")) throw new AssertionError("ligado por padrão");
        System.out.println("ok 5.161 99: sempre a 3ª barrinha, sem lápis");
    }
}
