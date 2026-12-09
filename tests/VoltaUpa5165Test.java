import br.com.corridacerta.*;
import java.util.*;
/** 5.165 (Eric, 09/12 12:57, print): na UPA do Moinhos d'Água, oferta da 99 de R$11,36 (R$1,66/km) do Jardim do Cedro (2,6 km) até
 *  "SAE Lajeado, Rua Pi..." (Pinheiro Machado, Centro). Não aceitou: a 99 cortou o endereço (sem bairro) e no pico a volta pedia R$1,90/km. */
public class VoltaUpa5165Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        String L = VoltaCentro.DEFAULT_LONGE, C = VoltaCentro.DEFAULT_CENTRO;
        String raw = "Negocia R$11,36 x1,4 R$1,66/km 4,76 18 corridas Cartão verif. (5 min 2,6 km) Rua Benno José Zart, 119, Jardim do Cedro (7 min 4,3 km) Serviço de Assistência Especializada em DST/Aids - SAE Lajeado, Rua Pi... Aceitar por R$11,36";
        ok(VoltaCentro.match(raw, L, C) != null, "destino sem bairro, viagem de 4,3 km: volta");
        ok(VoltaCentro.match(raw.replace("SAE Lajeado, Rua Pi...", "Rua X, 10 - Santo Antônio"), L, C) == null, "destino num bairro longe: não é volta");
        ok(VoltaCentro.match(raw.replace("SAE Lajeado, Rua Pi...", "Rua X, 10 - Centro, Estrela").replace("4,3 km", "6,0 km"), L, C) == null, "destino em Estrela: não é volta");
        ok(VoltaCentro.match(raw.replace("(7 min 4,3 km)", "(15 min 9,5 km)"), L, C) == null, "destino sem bairro e viagem longa: não arrisca");
        // com o mapa das ruas: o endereço inteiro cai perto do Centro
        Mapa.load(new java.io.FileInputStream("apktool/assets/mapa_vale.tsv"));
        ok(String.valueOf(VoltaCentro.match(raw.replace("Rua Pi...", "Rua Pinheiro Machado"), L, C)).contains("mapa"), "Rua Pinheiro Machado: perto do Centro pelo mapa");
        // a decisão na 99 às 12:57 (pico): aceita
        Negocia99.picoOn = true; Negocia99.turnosOn = true; Negocia99.peakNow = true; Negocia99.morningNow = false; Negocia99.idleNow = false; Negocia99.inTrip = false;
        Negocia99.picoRateCents = 260; Negocia99.picoMinCents = 1000; Negocia99.minCents = 1000; Negocia99.nearMinCents = 1000; Negocia99.foraMinCents = 1000;
        Negocia99.rateCents = 180; Negocia99.smallRateCents = 180; Negocia99.nearRateCents = 180; Negocia99.nearKm = 1.0; Negocia99.negFloorCents = 110; Negocia99.maxRaisePct = 100;
        Negocia99.analisaOn = false; Negocia99.foraNegFromCents = 180; Negocia99.picoNegFromCents = 190; Negocia99.barsOn = true;
        VoltaCentro.simDefaults = true; VoltaCentro.lastFarDrop = null; VoltaCentro.lastFarDropAt = 0;
        List<String> l = Arrays.asList("Negocia", "R$11,36", "x1,4", "R$1,66/km", "4,76 • 18 corridas • Cartão verif.", "(5 min 2,6 km) Rua Benno José Zart, 119, Jardim do Cedro", "(7 min 4,3 km) Serviço de Assistência Especializada em DST/Aids - SAE Lajeado, Rua Pi...", "Aceitar por R$11,36", "R$11,93", "R$12,27", "R$12,50");
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(i < 8 ? new int[]{0, i * 100, 800, i * 100 + 60} : new int[]{(i - 8) * 260, 900, (i - 8) * 260 + 220, 960});
        Negocia99.Plan p = Negocia99.barrinha(Negocia99.planAll(l, b).get(0));
        ok(p.kind == 3 && p.why.contains("volta"), "12:57: aceita a volta pro centro — " + p.kind + " " + p.why);
        System.out.println("ok 5.165 volta pro centro com endereço cortado, no pico a partir de R$1,60/km");
    }
}
