import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.155–5.157 (Eric, 08/12 22:51–22:54): régua nova com 3 apps; Uber salva sozinho; botão para religar a internet. */
public class Regua5155Test {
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
    static Negocia99.Plan card(long offer, int pm, double pk, int tm, double tk) {
        List<String> l = new ArrayList<>(Arrays.asList("Negocia • Dinheiro", "R$" + m(offer).substring(2), "4,9 • 40 corridas", pm + " min (" + k(pk) + " km)", "Rua A, 10 - Centro", tm + " min (" + k(tk) + " km)", "Rua B, 20 - Americano, Lajeado", "Aceitar por R$" + m(offer).substring(2), m(Math.round(offer * 1.05)), m(Math.round(offer * 1.10)), m(Math.round(offer * 1.18))));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(i < 8 ? new int[]{0, i * 100, 800, i * 100 + 60} : new int[]{(i - 8) * 260, 900, (i - 8) * 260 + 220, 960});
        return Negocia99.planAll(l, b).get(0);
    }
    public static void main(String[] a) throws Exception {
        String n = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Negocia99.java")), "UTF-8");
        if (!n.contains("putInt(\"n99_fora_rate\", 200).putInt(\"n99_fora_curta\", 200).putInt(\"n99_fora_min\", 1000).putInt(\"n99_pico_rate\", 260).putInt(\"n99_pico_noite\", 260).putInt(Tempo.PREF_RATE_OFF, 110)"))
            throw new AssertionError("migração 5.155: fora R$10 e R$2,00/km ou R$1,10/min; pico R$2,60/km");
        if (!n.contains("e5.putInt(\"n99_rate_big\", 200).putInt(\"n99_rate_small\", 200)")) throw new AssertionError("régua base R$2,00");
        if (Negocia99.picoNegFromCents != 190 || Negocia99.foraNegFromCents != 180) throw new AssertionError("99 só negocia a partir de R$1,80/km fora e R$1,90/km no pico");
        // fora do pico, R$1,10/min: R$13 em 12 min e 7 km (R$1,86/km, R$1,08/min) -> não aceita; pede (oferta acima de R$1,80/km)
        config(false); Tempo.rateOffCents = 110; Negocia99.foraRateCents = 200; Negocia99.manhaRateCents = 200; Negocia99.foraShortRateCents = 200; Negocia99.turnosOn = true; Negocia99.morningNow = true; Negocia99.manhaMinCents = 1000; Negocia99.rateCents = 200; Negocia99.smallRateCents = 200; Negocia99.nearRateCents = 200; // como o load() deixa fora do pico
        Negocia99.Plan p = card(1300, 4, 2.0, 8, 5.0);
        if (p.kind == 3) throw new AssertionError("R$13 em 12 min e 7 km: R$1,08/min e R$1,86/km não passa: " + p.why);
        // R$1,70/km fora do pico: X (não negocia)
        p = card(1190, 4, 2.0, 12, 5.0);
        if (p.kind != 0) throw new AssertionError("R$11,90 em 7 km (R$1,70/km) e 16 min: X: " + p.kind + " " + p.why);
        // no pico só o km: corrida longa que pagaria R$1,10/min mas fica abaixo de R$2,60/km não aceita
        config(true); Negocia99.picoRateCents = 260; Negocia99.tardeRateCents = 260; Negocia99.turnosOn = true; Negocia99.morningNow = false;
        if (Tempo.active()) throw new AssertionError("no pico a regra por tempo não vale");
        p = card(3300, 5, 3.0, 25, 12.0);
        if (p.kind == 3 && !p.why.contains("corrida longa")) throw new AssertionError("pico: R$33 em 30 min e 15 km (R$2,20/km) não aceita: " + p.why); // 5.184: corrida longa
        p = card(1600, 3, 1.0, 7, 4.5);
        if (p.kind != 3) throw new AssertionError("pico: R$16 em 5,5 km (R$2,91/km) aceita: " + p.why);
        // botão de religar e Uber salvo sozinho
        String b = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/BubbleMenu.java")), "UTF-8"), pa = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Painel.java")), "UTF-8");
        if (!b.contains("\"Liberar apps\"") || !pa.contains("Religar internet dos apps")) throw new AssertionError("botão de liberar na bolinha (5.174: um só) e religar no Início");
        java.io.File dir = Files.createTempDirectory("uber").toFile();
        Receipt99 rc = new Receipt99(dir);
        if (!rc.addUber("2026-12-08", "k1", 1900, 5.2, 1_800_000_000_000L) || rc.addUber("2026-12-08", "k1", 1900, 5.2, 1_800_000_000_100L)) throw new AssertionError("salva a corrida do Uber uma vez só");
        rc.addUber("2026-12-08", "k2", 1250, 4.0, 1_800_000_000_200L);
        long tot = new Receipt99(dir).snapshot().getJSONObject("uber_totals").getJSONObject("2026-12-08").getLong("cents");
        if (tot != 3150) throw new AssertionError("total do Uber do dia: " + tot);
        System.out.println("ok 5.155 régua nova; Uber salva sozinho; botão de religar a internet");
    }
}
