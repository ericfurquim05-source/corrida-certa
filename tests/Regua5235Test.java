import br.com.corridacerta.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.util.*;
/** 5.235 (Eric, 23/12 18:59): "não importa a plataforma, tem que ser acima de 2,50; abaixo de 10 reais, 3,50 o km rodado". */
public class Regua5235Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static Negocia99.Plan plan(String offer, String km1, String km2) {
        List<String> l = new ArrayList<>(Arrays.asList("Negocia • Pgto. no app", offer, "4,89 • 187 corridas", "3 min (" + km1 + " km)", "Rua A, 10 - Centro", "15 min (" + km2 + " km)", "Rua B, 20 - Americano, Lajeado", "Aceitar por " + offer));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(new int[]{0, i * 100, 800, i * 100 + 60});
        return Negocia99.planAll(l, b).get(0);
    }
    public static void main(String[] a) throws Exception {
        long[][] t = {{1000, 40, 1}, {1000, 41, 0}, {2500, 100, 1}, {2490, 100, 0}, {4000, 200, 0}, {999, 28, 1}, {999, 29, 0}, {700, 20, 1}, {690, 20, 0}, {900, 30, 0}}; // centavos, km x10, aceita
        long mi = UberReader.ALERTA_MIN_DEFAULT, ra = UberReader.ALERTA_RATE_DEFAULT, am = UberReader.AMARELO_DEFAULT;
        for (boolean pico : new boolean[]{false, true}) {
            Negocia99.reguaOn = true; Negocia99.so99 = true; Negocia99.picoOn = pico; Negocia99.peakNow = pico; Negocia99.mediaRateCents = 0; Negocia99.applyRegua(); Negocia99.idleNow = false; Negocia99.inTrip = false;
            for (long[] x : t) { double km = x[1] / 10.0; boolean s = x[2] == 1; String m = x[0] + " em " + km + " pico=" + pico;
                ok(Negocia99.n99Ok(x[0], km) == s, "99: " + m);
                ok(Negocia99.rotaOk(x[0], x[0] / 100.0 / km, pico) == s, "Rota: " + m);
                ok((UberReader.cor(x[0], km, mi, ra, am) == UberReader.VERDE) == s, "Uber: " + m);
                ok((x[0] >= Negocia99.fixedWant(x[0], 0.5, km, "")[0]) == s, "Uber decide: " + m); }
            ok(plan("R$12,50", "1,0", "4,0").kind == 3, "99: R$12,50 em 5 km aceita sozinha");
            ok(plan("R$12,40", "1,0", "4,0").kind == 0, "99: R$2,48/km não aceita nem negocia");
            ok(plan("R$24,00", "2,0", "10,0").kind == 0, "99: corridão a R$2,00/km não entra mais");
        }
        // Rota negocia pedindo a régua
        RotaNegociaPolicy.maxRaisePct = 100; RotaNegociaPolicy.negTargetCents = Negocia99.rotaNegTargetCents; RotaNegociaPolicy.longeCents = 0; RotaNegociaPolicy.acceptRateCents = 200;
        BigDecimal k6 = new BigDecimal("6.0"), k3 = new BigDecimal("3.0");
        ok(RotaNegociaPolicy.needs(1200, k6, false) && RotaNegociaPolicy.target(k6, false, 1000, 199, 1200) == 1500, "R$12 em 6 km: propõe R$15 — " + RotaNegociaPolicy.target(k6, false, 1000, 199, 1200));
        ok(RotaNegociaPolicy.needs(1200, k6, true) && RotaNegociaPolicy.target(k6, true, 1000, 199, 1200) == 1500, "área especial também pede a régua");
        ok(!RotaNegociaPolicy.needs(1500, k6, false), "R$15 em 6 km: já paga");
        ok(!RotaNegociaPolicy.needs(840, k6, false), "R$1,40/km: não negocia");
        ok(RotaNegociaPolicy.needs(900, k3, false) && RotaNegociaPolicy.target(k3, false, 1000, 199, 900) == 1000, "R$9 em 3 km (R$3,00/km): propõe R$10");
        ok(Negocia99.rotaRuleTxt(1800, 1.54).equals("precisa R$2,50/km; pagava R$1,54/km") && Negocia99.rotaRuleTxt(942, 2.07).startsWith("abaixo de R$10 precisa R$3,50/km"), "motivo");
        Negocia99.reguaOn = false;
        String ac = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Rota77Acceptor.java")), "UTF-8"), u = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/UberReader.java")), "UTF-8");
        ok(!ac.contains("rotaCorridaoOk(fare,rate)||(volta"), "Rota: volta pro centro não fura a régua");
        ok(ac.contains("Paradas.count(lastRaw)>0") && UberReader.NO_ACCEPT && u.contains("uber_alerta_v5235"), "parada continua recusada; Uber continua sem aceitar sozinho; ajuste antigo migra");
        System.out.println("ok 5.235");
    }
}
