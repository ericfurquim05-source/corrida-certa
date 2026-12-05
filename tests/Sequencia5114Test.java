import br.com.corridacerta.Negocia99;
import java.util.*;

/** 5.114 (Eric, 05/12 16:56 e 17:04): no meio de uma corrida da 99 apareceram R$10,66 (1,0 + 1,5 km = R$4,26/km) e R$9,49 (1,2 + 1,4 km),
 *  valor fixo no cartão, e o app viu e não fez nada. Valor fixo que paga a regra tem que ser aceito sozinho. */
public class Sequencia5114Test {
    static Negocia99.Plan plan(String... l) {
        List<String> lines = Arrays.asList(l); List<int[]> b = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) b.add(new int[]{0, i * 100, 800, i * 100 + 60});
        return Negocia99.planAll(lines, b).get(0);
    }
    static void cfg(boolean peak) {
        Negocia99.picoOn = true; Negocia99.turnosOn = true; Negocia99.peakNow = peak; Negocia99.idleNow = false; Negocia99.inTrip = true; Negocia99.morningNow = !peak;
        Negocia99.picoRateCents = 240; Negocia99.tardeRateCents = 240; Negocia99.picoMinCents = 1000; Negocia99.minCents = peak ? 1000 : 900; Negocia99.foraRateCents = 150; Negocia99.foraMinCents = 900;
        Negocia99.foraLongFareCents = 1500; Negocia99.foraShortRateCents = 170; Negocia99.rateCents = 185; Negocia99.smallRateCents = 185; Negocia99.nearRateCents = 185; Negocia99.nearMinCents = 1000;
        Negocia99.manhaRateCents = 150; Negocia99.manhaMinCents = 900; Negocia99.maxRaisePct = 100; Negocia99.nearKm = 1.5;
    }
    public static void main(String[] a) {
        for (boolean peak : new boolean[]{false, true}) {
            cfg(peak);
            Negocia99.Plan p = plan("Nova corrida", "R$10,66", "Cartão", "4,93 • 312 corridas", "3 min (1,0 km)", "Rua Júlio de Castilhos, 777 - Centro", "5 min (1,5 km)", "Rua Bento Gonçalves, 20 - Americano, Lajeado", "Aceitar");
            if (p.kind != 3) throw new AssertionError("R$10,66 a R$4,26/km no cartão tinha que aceitar (pico=" + peak + "): " + p.why);
            p = plan("R$10,66", "4,93 • 312 corridas", "3 min (1,0 km)", "Rua A - Centro", "5 min (1,5 km)", "Rua B - Americano", "Aceitar próxima corrida");
            if (p.kind != 3) throw new AssertionError("sem palavra de pagamento, só o botão: " + p.why);
            p = plan("R$12,00", "Pix", "3 min (1,2 km)", "Rua A - Centro", "5 min (1,4 km)", "Rua B - Americano", "Aceitar R$ 12,00");
            if (p.kind != 3) throw new AssertionError("pix: " + p.why);
        }
        cfg(false);
        Negocia99.Plan p = plan("R$6,00", "Cartão", "6 min (3,0 km)", "Rua A - Centro", "9 min (5,0 km)", "Rua B - Americano", "Aceitar");
        if (p.kind == 3) throw new AssertionError("R$6 em 8 km (R$0,75/km) não pode aceitar");
        if (p.offerCents != 600) throw new AssertionError("valor fixo abaixo da regra tem que ser lido para ir pro X: " + p.why);
        System.out.println("ok 5.114 valor fixo no meio da corrida (cartão, pix, Aceitar) aceita sozinho");
    }
}
