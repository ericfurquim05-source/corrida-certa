import br.com.corridacerta.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

/** 5.183 (Eric, 10/12 11:56): corrida longa (18 km rodados ou mais) a partir de R$1,50/km rodado é aceita, no pico também. */
public class Longa5183Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        ok(Longa.ok(18.2, 2850) && Longa.ok(18.0, 2700), "18,2 km por R$28,50 (R$1,57/km) e 18 km por R$27: aceita");
        ok(Longa.ok(12.0, 1800) && !Longa.ok(11.0, 1750), "5.184: a partir de R$18 (R$18 em 12 km sim; R$17,50 não)");
        ok(Longa.ok(17.9, 3000), "5.184: não precisa mais de 18 km");
        ok(!Longa.ok(20.0, 2900), "20 km por R$29 (R$1,45/km): não");
        ok(!Longa.ok(25.0, -1), "sem valor: não");
        // 99 no pico: corrida longa para o Centro
        String t = "Negocia • Dinheiro \n R$28,50 \n 4 min (3,1 km) \n Rua A, 10 - Florestal \n 18 min (15,1 km) \n Rua B, 20 - Centro, Lajeado \n Aceitar por R$28,50";
        List<String> l = new ArrayList<>(Arrays.asList(t.split(" \\n ")));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(new int[]{0, i * 100, 800, i * 100 + 60});
        Negocia99.peakNow = true; Negocia99.idleNow = false; Negocia99.inTrip = false;
        Negocia99.Plan p = Negocia99.planAll(l, b).get(0);
        ok(p.kind == 3 && p.why.contains("corrida longa"), "99 no pico aceita a longa: " + p.kind + " " + p.why);
        Negocia99.peakNow = false;
        // destino longe (lista): a longa não vale, segue pedindo R$2,80/km
        String far = t.replace("Rua B, 20 - Centro, Lajeado", "Rua B, 20 - Campestre, Lajeado"); Alertas.sim280 = true; VoltaCentro.simDefaults = true;
        List<String> lf = new ArrayList<>(Arrays.asList(far.split(" \\n ")));
        Negocia99.Plan pf = Negocia99.planAll(lf, b).get(0);
        ok(!pf.why.contains("corrida longa"), "destino longe não entra na longa: " + pf.why);
        String r = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Rota77Acceptor.java")), "UTF-8");
        ok(r.contains("Longa.ok(fl[2]+fl[3],fare)") && r.indexOf("Paradas.block(lastRaw") < r.indexOf("Longa.ok(fl[2]+fl[3],fare)"), "Rota aceita a longa, depois dos filtros e da parada");
        ok(r.contains("(listed && !Alertas.passes(fare,rate,Alertas.minCents(),Alertas.rateCents()))"), "local da lista continua pedindo R$2,80/km");
        System.out.println("ok 5.183 corrida longa a partir de R$1,50/km rodado");
    }
}
