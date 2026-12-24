import br.com.corridacerta.*;
import java.util.*;
/** 5.215 (Eric, 17/12 05:49): "99 só corridão bom" (R$3/km ou corridão); "tira o horário de pico"; Rota "1,90 acima de 12, 13 reais; abaixo disso R$2". */
public class So99Corridao5215Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static Negocia99.Plan plan(String offer, String km1, String km2) {
        Negocia99.reguaOn = true; Negocia99.so99 = true; Negocia99.picoOn = true; Negocia99.peakNow = true; Negocia99.mediaRateCents = 0; Negocia99.applyRegua();
        Negocia99.idleNow = false; Negocia99.inTrip = false; Negocia99.maxRaisePct = 100;
        List<String> l = new ArrayList<>(Arrays.asList("Negocia • Pgto. no app", offer, "4,89 • 187 corridas", "3 min (" + km1 + " km)", "Rua A, 10 - Centro", "15 min (" + km2 + " km)", "Rua B, 20 - Americano, Lajeado", "Aceitar por " + offer));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(new int[]{0, i * 100, 800, i * 100 + 60});
        return Negocia99.planAll(l, b).get(0);
    }
    public static void main(String[] a) {
        ok(plan("R$9,00", "0,5", "2,0").kind == 3, "99: R$9 em 2,5 km (R$3,60) aceita");
        ok(plan("R$12,00", "1,0", "4,0").kind == 0, "99: R$12 em 5 km (R$2,40) X, sem negociar");
        ok(plan("R$36,00", "1,5", "10,5").kind == 3 && plan("R$30,00", "1,5", "10,5").kind == 0, "5.236: 99 em 12 km: R$36 (R$3,00) aceita, R$30 (R$2,50) X");
        ok(plan("R$21,00", "2,0", "10,0").kind == 0, "99: R$21 em 12 km (R$1,75) X");
        ok(Negocia99.n99Ok(700, 2.0) && !Negocia99.n99Ok(590, 1.0) && Negocia99.n99Ok(3600, 12.0) && !Negocia99.n99Ok(3590, 12.0), "limites da 99");
        ok(Negocia99.rotaOk(1300, 2.50, true) && !Negocia99.rotaOk(1290, 2.45, false) && Negocia99.rotaOk(700, 3.5, false), "5.235: Rota 2,50; corridinha 3,50; sem pico");
        Negocia99.reguaOn = false;
        System.out.println("ok 5.215 99 só corrida boa (R$3/km ou R$20+ a 1,90); Rota R$13+ a 1,90; sem pico");
    }
}
