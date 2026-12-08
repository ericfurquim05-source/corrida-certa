import br.com.corridacerta.Negocia99;
import java.util.*;
/** 5.141 (Eric, 08/12 06:59): pico do dia R$2,20/km. A oferta da 99 de R$21,91 em 10 km (R$2,19/km) às 06:57 tem que ser aceita. */
public class PicoDia5141Test {
    public static void main(String[] a) {
        if (Negocia99.PICO_DIA_5141 != 220) throw new AssertionError("pico do dia R$2,20");
        Negocia99.picoOn = true; Negocia99.turnosOn = true; Negocia99.carModeOn = true; Negocia99.peakNow = true; Negocia99.idleNow = false; Negocia99.inTrip = false; Negocia99.morningNow = false;
        Negocia99.picoRateCents = Negocia99.PICO_DIA_5141; Negocia99.tardeRateCents = Negocia99.PICO_DIA_5141; Negocia99.picoMinCents = 1000; Negocia99.minCents = 1000; Negocia99.nearMinCents = 850;
        Negocia99.rateCents = 185; Negocia99.smallRateCents = 185; Negocia99.nearRateCents = 185; Negocia99.nearKm = 1.5; Negocia99.negFloorCents = 110; Negocia99.maxRaisePct = 100;
        Negocia99.picoNegFromCents = 170; Negocia99.analisaOn = false; Negocia99.maiorPerto = true; Negocia99.foraMinCents = 850;
        List<String> l = new ArrayList<>(Arrays.asList("Negocia • Dinheiro", "R$21,91", "4,9 • 80 corridas", "5 min (2,1 km)", "Rua A, 10 - Centro", "14 min (7,9 km)", "Rua B, 20 - Americano, Lajeado", "Aceitar por R$21,91", "R$23,01", "R$24,10", "R$25,85"));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(i < 8 ? new int[]{0, i * 100, 800, i * 100 + 60} : new int[]{(i - 8) * 260, 900, (i - 8) * 260 + 220, 960});
        Negocia99.Plan p = Negocia99.planAll(l, b).get(0);
        if (p.kind != 3) throw new AssertionError("R$21,91 em 10 km no pico tem que aceitar: " + p.why);
        System.out.println("ok 5.141 pico do dia R$2,20: aceitou R$21,91 em 10 km");
    }
}
