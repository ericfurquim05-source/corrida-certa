import br.com.corridacerta.*;
import java.util.*;
/** 5.207 (Eric, 16/12 05:58): "tudo que pague 20 pila acima de 1,50 vamos se agarrar" (99 e Rota); "o dia do aplicativo nunca se encerra... 72 horas". */
public class Corridao5207Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static Negocia99.Plan plan(String offer, String km1, String km2) {
        Negocia99.reguaOn = true; Negocia99.so99 = false; Negocia99.picoOn = false; Negocia99.peakNow = false; Negocia99.mediaRateCents = 250; Negocia99.applyRegua();
        Negocia99.idleNow = false; Negocia99.inTrip = false; Negocia99.maxRaisePct = 100;
        List<String> l = new ArrayList<>(Arrays.asList("Negocia • Pgto. no app", offer, "4,89 • 187 corridas", "5 min (" + km1 + " km)", "Rua A, 10 - Centro", "20 min (" + km2 + " km)", "Rua B, 20 - Americano, Lajeado", "Aceitar por " + offer));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(new int[]{0, i * 100, 800, i * 100 + 60});
        return Negocia99.planAll(l, b).get(0);
    }
    public static void main(String[] a) {
        ok(Negocia99.corridaoOk(2400, 15.0) && !Negocia99.corridaoOk(2200, 15.0) && !Negocia99.corridaoOk(1900, 12.0), "corridão: R$20+ a R$1,50/km");
        ok(Negocia99.corridaoOk(1700, 10.0) && !Negocia99.corridaoOk(1650, 10.0) && !Negocia99.corridaoOk(1450, 8.0), "R$15+ a R$1,70/km");
        Negocia99.grandesOn = true;
        Negocia99.Plan p = plan("R$24,00", "2,0", "13,0");
        ok(p.kind == 3, "99: R$24 em 15 km (R$1,60) aceita mesmo com a média pedindo R$2,50 — " + p.kind + " " + p.why);
        Negocia99.Plan q = plan("R$21,00", "2,0", "13,0");
        ok(q.kind != 3, "99: R$21 em 15 km (R$1,40) não aceita direto — " + q.why);
        ok(Negocia99.fixedWant(2400, 2.0, 15.0, "")[0] == 2400, "valor fixo: corridão passa");
        Negocia99.grandesOn = false; Negocia99.mediaRateCents = 0; Negocia99.applyRegua(); ok(Negocia99.fixedWant(2400, 2.0, 15.0, "")[0] == 3000, "5.212: faixas desligadas, pede R$2,00/km");
        ok(Negocia99.rotaCorridaoOk(2000, 2.00) && !Negocia99.rotaCorridaoOk(1990, 1.60), "Rota (5.219): abaixo de R$20 a R$1,60 não");
        long now = 1_800_000_000_000L;
        long[] r = Jornada.roll(Jornada.ANDAMENTO, "2026-12-15", "2026-12-16", now);
        ok(r != null && r[0] == 0 && r[1] == now, "virou o dia em andamento: conta do zero a partir de agora");
        ok(Jornada.roll(Jornada.ANDAMENTO, "2026-12-16", "2026-12-16", now) == null, "mesmo dia: não mexe");
        long[] s = Jornada.roll(Jornada.PAUSADA, "2026-12-14", "2026-12-16", now);
        ok(s != null && s[0] == 0 && s[1] == 0, "pausada de ontem: zera");
        Negocia99.reguaOn = false; Negocia99.mediaRateCents = 0;
        System.out.println("ok 5.207 corridão R$20+ a R$1,50/km (99 e Rota); jornada zera quando vira o dia");
    }
}
