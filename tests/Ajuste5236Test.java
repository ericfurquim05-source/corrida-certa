import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.236 (Eric, 23/12 21:45): 99 só a R$3,00/km, o resto X; valores ajustáveis no painel. */
public class Ajuste5236Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static Negocia99.Plan plan(String offer, String km1, String km2) {
        List<String> l = new ArrayList<>(Arrays.asList("Negocia • Pgto. no app", offer, "4,89 • 187 corridas", "3 min (" + km1 + " km)", "Rua A, 10 - Centro", "15 min (" + km2 + " km)", "Rua B, 20 - Americano, Lajeado", "Aceitar por " + offer));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(new int[]{0, i * 100, 800, i * 100 + 60});
        return Negocia99.planAll(l, b).get(0);
    }
    public static void main(String[] a) throws Exception {
        Negocia99.reguaOn = true; Negocia99.so99 = true; Negocia99.picoOn = false; Negocia99.peakNow = false; Negocia99.mediaRateCents = 0; Negocia99.applyRegua(); Negocia99.idleNow = false; Negocia99.inTrip = false;
        ok(plan("R$15,00", "1,0", "4,0").kind == 3, "R$3,00 aceita"); ok(plan("R$14,90", "1,0", "4,0").kind == 0, "R$2,98 X");
        ok(plan("R$40,00", "1,0", "15,0").kind == 0, "R$40 a R$2,50 X");
        ok(!Negocia99.n99Ok(900, 3.0) && Negocia99.n99Ok(910, 2.6), "abaixo de R$10 segue R$3,50");
        ok(Negocia99.rotaOk(1500, 2.50, false) && !Negocia99.rotaOk(1500, 2.40, false), "Rota continua R$2,50");
        Negocia99.n99Cents = 400; ok(plan("R$19,00", "1,0", "4,0").kind == 0 && plan("R$20,00", "1,0", "4,0").kind == 3 && !Negocia99.n99Ok(900, 2.5), "subiu a 99 pra R$4,00: corridinha também");
        Negocia99.reguaCents = 280; Negocia99.applyRegua(); ok(!Negocia99.rotaOk(1500, 2.70, false) && Negocia99.rotaOk(1500, 2.80, false) && Negocia99.rotaNegTargetCents == 280 && Negocia99.rotaRuleTxt(1500, 2.7).contains("R$2,80"), "subiu o Rota: aceite, pedido e motivo");
        Negocia99.n99Cents = Negocia99.N99_DEFAULT; Negocia99.reguaCents = Negocia99.REGUA_RATE_CENTS; Negocia99.reguaOn = false;
        String p = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Painel.java")), "UTF-8");
        ok(p.contains("Negocia99.PREF_99,") && p.contains("Negocia99.PREF_ROTA,") && p.contains("Negocia99.PREF_CURTA,"), "três botões no painel");
        System.out.println("ok 5.236");
    }
}
