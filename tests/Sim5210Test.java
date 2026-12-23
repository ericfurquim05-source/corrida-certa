import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.210 (Eric, 16/12 08:52: "roda todas as simulações... e arruma o aplicativo pra configuração que dá mais dinheiro"; "voltar a usar o lápis no 99";
 *  "em Estrela, longe, posso aceitar por menos pra voltar pra Lajeado"). Simulação com as ofertas de 02 a 11/12 (99 e Rota). */
public class Sim5210Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        ok(!Negocia99.rotaCorridaoOk(1500, 1.50) && Negocia99.rotaCorridaoOk(1000, 2.50) && !Negocia99.rotaCorridaoOk(1200, 2.40), "Rota (5.235): R$2,50");
        ok(Negocia99.voltaOk(1900, 11.0, 160) && !Negocia99.voltaOk(1600, 11.0, 160) && !Negocia99.voltaOk(900, 4.0, 160), "volta pro centro: R$10+ a R$1,60/km");
        // R$19 a R$1,90 saindo de Estrela pro Centro: a régua de R$1,70 pra R$15+ já aceita; e a volta aceita até R$1,60
        VoltaCentro.simDefaults = true; Geo.class.getName();
        Negocia99.reguaOn = true; Negocia99.so99 = false; Negocia99.picoOn = true; Negocia99.peakNow = true; Negocia99.mediaRateCents = 0; Negocia99.applyRegua();
        Negocia99.idleNow = false; Negocia99.inTrip = false; Negocia99.maxRaisePct = 100;
        List<String> l = new ArrayList<>(Arrays.asList("Negocia • Pgto. no app", "R$13,00", "4,89 • 187 corridas", "3 min (0,9 km)", "Rua Júlio de Castilhos, 100 - Cristo Rei, Estrela", "15 min (7,1 km)", "Rua Júlio de Castilhos, 500 - Centro, Lajeado", "Aceitar por R$13,00"));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(new int[]{0, i * 100, 800, i * 100 + 60});
        Negocia99.Plan p = Negocia99.planAll(l, b).get(0);
        ok(p.kind == 3 && p.why.contains("volta pro centro"), "Estrela → Centro, R$13 em 8 km (R$1,63) no pico: aceita pela volta — " + p.kind + " " + p.why);
        String r = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Rota77Acceptor.java")), "UTF-8");
        ok(r.contains("Filtros.block(Filtros.buscaNoRota?fl[2]:-1,") && !Filtros.buscaNoRota, "Rota sem busca máxima (cortava ~R$120/dia)");
        ok(!r.contains("||(volta!=null&&fare>=Negocia99.REGUA_MIN_CENTS"), "5.235: no Rota a volta pro centro não fura mais a régua");
        String n = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Negocia99.java")), "UTF-8");
        ok(n.contains("putBoolean(PREF_BARS, false).putBoolean(\"n99_v5210\", true)"), "99 volta pro lápis");
        Negocia99.reguaOn = false; VoltaCentro.simDefaults = false;
        System.out.println("ok 5.210 config da simulação: lápis na 99, Rota R$15+ a 1,50 sem busca máxima, volta pro centro de volta");
    }
}
