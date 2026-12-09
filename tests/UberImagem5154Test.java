import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.154 (Eric, 08/12 22:19: "o Uber não tá apertando no X nem no interesse; R$19 em uns 4–6 km, menos de 10 min, não aceitou"):
 *  o cartão do Uber só vem pela imagem; antes a imagem só era lida quando a tela não tinha "R$" (a tela inicial tem "R$ 0,00"). */
public class UberImagem5154Test {
    static void config(boolean peak) {
        Negocia99.picoOn = true; Negocia99.turnosOn = true; Negocia99.carModeOn = true; Negocia99.carPaid = false;
        Negocia99.foraRateCents = 150; Negocia99.foraMinCents = 850; Negocia99.foraLongFareCents = 1500; Negocia99.foraShortRateCents = 170;
        Negocia99.rateCents = 185; Negocia99.smallRateCents = 185; Negocia99.nearRateCents = 185; Negocia99.smallBelowCents = 1500; Negocia99.nearKm = 1.5;
        Negocia99.minCents = peak ? 1000 : 850; Negocia99.nearMinCents = 850; Negocia99.negFloorCents = 110; Negocia99.maxRaisePct = 100;
        Negocia99.encaixeOn = false; Negocia99.picoNegFromCents = 170; Negocia99.picoMinCents = 1000;
        Negocia99.analisaOn = false; Negocia99.maiorPerto = true; Negocia99.idleNow = false; Negocia99.inTrip = false;
        Negocia99.peakNow = peak; Negocia99.picoRateCents = 220; Negocia99.morningNow = !peak; Negocia99.manhaRateCents = 150; Negocia99.manhaMinCents = 850; Negocia99.tardeRateCents = 220;
        Tempo.on = true; Tempo.rateCents = 100; Tempo.rateOffCents = 90; Tempo.negCents = 65; VoltaCentro.simDefaults = true;
    }
    static String m(long c) { return String.format(Locale.ROOT, "R$%d,%02d", c / 100, c % 100); }
    static String k(double v) { return String.format(new Locale("pt", "BR"), "%.1f", v); }
    static Uber.Offer of(List<String> read) {
        double[] f = UberReader.parse(read); if (f == null) return null;
        Uber.Offer o = new Uber.Offer(); o.cents = Math.round(f[0] * 100); o.pickupKm = f[1]; o.tripKm = f[2]; o.text = Receipt99.normalized(String.join("\n", read)).replace('\n', ' ');
        double[] lg = Tempo.legs(o.text); o.pickupMin = lg != null ? lg[0] : 0; o.tripMin = lg != null ? lg[1] : 0; return o;
    }
    public static void main(String[] a) throws Exception {
        config(false); Tempo.rateOffCents = 100;
        // linhas como a leitura da imagem devolve o cartão do print (21:37)
        List<String> ruim = Arrays.asList("UberX", "X", "R$ 8,01", "5,00 (4)", "5 min (2.0 km)", "Rua Cristiano Grun, Floresta,", "Lajeado", "8 minutos (4.3 km)", "rst-453 km 29, 850, Floresta,", "Lajeado", "Aceitar");
        Uber.Offer o = of(ruim); String[] w = {""};
        if (o == null || o.cents != 801 || Math.abs(o.km() - 6.3) > 0.01) throw new AssertionError("leitura da imagem: " + (o == null ? null : o.cents + " " + o.km()));
        if (Uber.decide(o, false, w) != Uber.REFUSE) throw new AssertionError("R$8,01: X — " + w[0]);
        List<String> boa = Arrays.asList("UberX", "X", "R$ 19,00", "4,90 (210)", "3 min (1.2 km)", "Rua Bento Rosa, Hidráulica,", "Lajeado", "6 minutos (4.0 km)", "Av. Benjamin Constant, 1000, Centro,", "Lajeado", "Aceitar");
        Uber.Offer g = of(boa);
        if (g == null || Uber.decide(g, false, w) != Uber.ACCEPT) throw new AssertionError("R$19 em 5,2 km e 9 min: aceita — " + w[0]);
        List<String> interesse = new ArrayList<>(boa); interesse.set(interesse.size() - 1, "Tenho interesse");
        if (of(interesse) == null) throw new AssertionError("cartão com Tenho interesse");
        String u = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/UberReader.java")), "UTF-8");
        if (!u.contains("if (f == null) { if (uberVisible(s)) ocr(s, now); return; }")) throw new AssertionError("lê a imagem quando a tela não é oferta (mesmo com R$ 0,00), com o Uber na tela (5.159)");
        if (!u.contains("if (uberCard(s)) ocr(s, now);")) throw new AssertionError("cartão por cima de outro app");
        if (!u.contains("t.startsWith(\"tenho interesse\")")) throw new AssertionError("toca em Tenho interesse também");
        if (!u.contains("tapAt(s, acceptBox.centerX(), acceptBox.centerY());")) throw new AssertionError("aceita tocando no botão lido na imagem");
        System.out.println("ok 5.154 Uber pela imagem: aceita R$19 em 9 min, X na de R$8,01");
    }
}
