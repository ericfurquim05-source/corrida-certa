import br.com.corridacerta.*;
import java.io.FileInputStream;
import java.nio.file.*;
import java.util.*;
/** 5.148 (Eric, 08/12 20:26): (1) aceitou na 99 R$9,74→R$10,23 pra "Rua João Inácio Sulzbach, 1375, Estados" (Estrela) e ficou preso lá:
 *  a 99 não escreveu "Estrela", então não virou bairro longe. Agora o mapa do Vale diz a cidade do endereço. (2) "mercado continua a
 *  mesma regra, tem que ser caro": local da lista (mercado/bairro) fecha a regra da lista E o tempo. (3) texto da aceita no diagnóstico. */
public class Mapa5148Test {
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
    static Negocia99.Plan card(long offer, int pm, double pk, int tm, double tk, String dest) {
        String m = m(offer);
        List<String> l = new ArrayList<>(Arrays.asList("Negocia • Dinheiro", "R$" + m.substring(2), "4,9 • 40 corridas", pm + " min (" + k(pk) + " km)", "Rua A, 10 - Centro", tm + " min (" + k(tk) + " km)", dest, "Aceitar por R$" + m.substring(2), m(Math.round(offer * 1.05)), m(Math.round(offer * 1.10)), m(Math.round(offer * 1.18))));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(i < 8 ? new int[]{0, i * 100, 800, i * 100 + 60} : new int[]{(i - 8) * 260, 900, (i - 8) * 260 + 220, 960});
        return Negocia99.planAll(l, b).get(0);
    }
    public static void main(String[] a) throws Exception { Alertas.sim280 = false; /* 5.170: regra antiga (Ajustes desliga a lista R$2,80) */
        try (FileInputStream in = new FileInputStream("apktool/assets/mapa_vale.tsv")) { Mapa.load(in); }
        String L = VoltaCentro.DEFAULT_LONGE;
        if (!"Estrela".equals(Mapa.cityOf("rua joao inacio sulzbach, 1375, estados", "Lajeado"))) throw new AssertionError("João Inácio Sulzbach é em Estrela: " + Mapa.cityOf("rua joao inacio sulzbach, 1375, estados", "Lajeado"));
        if (!"Lajeado".equals(Mapa.cityOf("rua bento rosa, 100, hidraulica", "Lajeado"))) throw new AssertionError("Bento Rosa é em Lajeado");
        String ocr = "negocia dinheiro r$9,74 r$1,65/km 2 min (588 m) 11 min (5,3 km) x nao afeta a ta rua bento rosa, 100, hidraulica rua joao inacio sulzbach, 1375, estados aceitar por r$9,74 r$10,23 r$10,71";
        if (!"Estrela".equals(VoltaCentro.farDestination(ocr, L))) throw new AssertionError("destino em Estrela sem o nome da cidade: " + VoltaCentro.farDestination(ocr, L));
        String laj = "negocia dinheiro r$9,74 r$1,65/km 2 min (588 m) 11 min (5,3 km) x nao afeta a ta rua bento rosa, 100, hidraulica rua julio de castilhos, 500, centro aceitar por r$9,74";
        if (VoltaCentro.farDestination(laj, L) != null) throw new AssertionError("Lajeado → Lajeado não é longe: " + VoltaCentro.farDestination(laj, L));
        // a corrida dele: R$9,74 em 0,6 + 5,3 km pra Estrela -> não aceita; se pedir, pede R$1,90/km (R$11,19+)
        config(false); Tempo.rateOffCents = 100;
        Negocia99.Plan p = card(974, 2, 0.6, 9, 5.3, "Rua João Inácio Sulzbach, 1375, Estados");
        if (p.kind == 3) throw new AssertionError("não pode aceitar: " + p.why);
        if ((p.kind == 1 || p.kind == 2) && p.cents < Math.round(5.9 * 190) - 5) throw new AssertionError("pediu pouco pra Estrela: " + p.cents + " " + p.why);
        // mercado/bairro da lista: tempo E a regra da lista
        String n = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Negocia99.java")), "UTF-8");
        if (!n.contains("if (c.timeAlt != null && !Alertas.lista280()) m = both(c.timeAlt, m);") || !n.contains("res.timeAlt = t; return res;")) throw new AssertionError("lista fecha tempo E km");
        if (!n.contains("TEXTO DA ACEITA")) throw new AssertionError("texto da aceita no diagnóstico");
        System.out.println("ok 5.148 Estrela pelo mapa (sem o nome da cidade); mercado fecha tempo e km");
    }
}
