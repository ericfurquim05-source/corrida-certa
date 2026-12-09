import br.com.corridacerta.Negocia99;
import java.util.*;
/** 5.163 (Eric, 09/12 08:58): "quando ficar dentro da regra a gente aceita"; só com o passageiro a até 1 km tenta a 3ª barrinha
 *  ("tá a 2, 3 minutos, a tendência do cliente aceitar é mais alta"). E "dá uma baixada na regra pra pegar o primeiro pico": manhã R$2,00/km. */
public class Perto5163Test {
    static void rules() {
        Negocia99.picoOn = false; Negocia99.turnosOn = false; Negocia99.peakNow = false; Negocia99.morningNow = false; Negocia99.idleNow = false; Negocia99.inTrip = false;
        Negocia99.minCents = 1000; Negocia99.nearMinCents = 1000; Negocia99.rateCents = 200; Negocia99.smallRateCents = 200; Negocia99.nearRateCents = 200; Negocia99.nearKm = 0.5;
        Negocia99.negFloorCents = 110; Negocia99.maxRaisePct = 100; Negocia99.analisaOn = false; Negocia99.foraNegFromCents = 180; Negocia99.picoNegFromCents = 190; Negocia99.maiorPerto = false;
    }
    static Negocia99.Plan plan(String offer, String km1, String km2, String... chips) {
        rules();
        List<String> l = new ArrayList<>(Arrays.asList("Negocia • Pgto. no app", offer, "4,89 • 187 corridas", "3 min (" + km1 + " km)", "Rua A, 10 - Centro", "7 min (" + km2 + " km)", "Rua B, 20 - Americano, Lajeado", "Aceitar por " + offer));
        l.addAll(Arrays.asList(chips));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(i < 8 ? new int[]{0, i * 100, 800, i * 100 + 60} : new int[]{(i - 8) * 260, 900, (i - 8) * 260 + 220, 960});
        return Negocia99.barrinha(Negocia99.planAll(l, b).get(0));
    }
    public static void main(String[] a) {
        Negocia99.barsOn = true;
        // a das 08:00 (R$16,70 a R$3,49/km, passageiro a 1,6 km): aceita direto, não pede mais
        Negocia99.Plan p = plan("R$16,70", "1,6", "3,2", "R$17,54", "R$18,04", "R$18,37");
        if (p.kind != 3) throw new AssertionError("dentro da regra e passageiro a 1,6 km: aceita — " + p.kind + " " + p.why);
        // passageiro a 0,8 km: tenta a 3ª barrinha
        Negocia99.Plan q = plan("R$12,17", "0,8", "4,4", "R$12,78", "R$13,14", "R$13,39");
        if (q.kind != 1 || q.cents != 1339) throw new AssertionError("passageiro a 0,8 km: 3ª barrinha — " + q.kind + " " + q.why);
        // abaixo da regra segue: 3ª barrinha se chegar, senão X
        Negocia99.Plan r = plan("R$10,00", "1,5", "3,7", "R$10,50", "R$10,80", "R$11,00");
        if (r.kind != 1 || r.cents != 1100) throw new AssertionError("abaixo da regra: 3ª barrinha — " + r.why);
        // pico da manhã: régua própria até as 10h
        String spec = "06:30-08:30,11:30-13:30,17:00-19:00,21:00-23:00";
        if (Negocia99.peakRateAt(spec, 7 * 60, java.util.Calendar.WEDNESDAY, 260, 260, 260, 200) != 200) throw new AssertionError("07:00: R$2,00/km");
        if (Negocia99.peakRateAt(spec, 12 * 60, java.util.Calendar.WEDNESDAY, 260, 260, 260, 200) != 260) throw new AssertionError("meio-dia: R$2,60/km");
        if (Negocia99.peakRateAt(spec, 22 * 60, java.util.Calendar.FRIDAY, 260, 260, 270, 200) != 270) throw new AssertionError("noite de sexta: a do fim de semana");
        System.out.println("ok 5.163 dentro da regra aceita; 3ª barrinha só perto (até 1 km) ou abaixo da regra; manhã R$2,00/km");
    }
}
