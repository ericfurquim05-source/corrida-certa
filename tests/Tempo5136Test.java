import br.com.corridacerta.Alertas;
import br.com.corridacerta.Negocia99;
import br.com.corridacerta.Tempo;
import br.com.corridacerta.VoltaCentro;
import br.com.corridacerta.Voz;
import java.util.*;

/** 5.136 (Eric, 07/12 21:21: "o tempo agora é mais importante que o km"; escolheu R$1,00/min sempre e "só o tempo decide").
 *  Aceita a partir de R$1,00 por minuto de busca + viagem (e a mínima: R$8,50, R$10 no pico; destino longe fora do pico R$1,90/km).
 *  Entre R$0,65 e R$1,00 por minuto negocia pedindo o valor do tempo; abaixo, X. Vale na 99 e no Rota. */
public class Tempo5136Test {
    static void config(boolean peak) {
        Negocia99.picoOn = true; Negocia99.turnosOn = true; Negocia99.carModeOn = true; Negocia99.carPaid = false;
        Negocia99.foraRateCents = 150; Negocia99.foraMinCents = 850; Negocia99.foraLongFareCents = 1500; Negocia99.foraShortRateCents = 170;
        Negocia99.rateCents = 185; Negocia99.smallRateCents = 185; Negocia99.nearRateCents = 185; Negocia99.smallBelowCents = 1500; Negocia99.nearKm = 1.5;
        Negocia99.minCents = 850; Negocia99.nearMinCents = 850; Negocia99.negFloorCents = 110; Negocia99.maxRaisePct = 100;
        Negocia99.encaixeOn = true; Negocia99.encaixeRateCents = 145; Negocia99.picoNegFromCents = 170; Negocia99.picoMinCents = 1000;
        Negocia99.analisaOn = true; Negocia99.analisaFromCents = 150; Negocia99.maiorPerto = true; Negocia99.idleNow = false; Negocia99.inTrip = false;
        Negocia99.peakNow = peak; Negocia99.picoRateCents = 240; Negocia99.morningNow = !peak; Negocia99.manhaRateCents = 150; Negocia99.manhaMinCents = 850; Negocia99.tardeRateCents = 240;
        if (peak) Negocia99.minCents = 1000;
        Tempo.on = true; Tempo.rateCents = 100; Tempo.negCents = 65; VoltaCentro.simDefaults = true;
    }
    static String m(long c) { return String.format(Locale.ROOT, "R$%d,%02d", c / 100, c % 100); }
    static String k(double v) { return String.format(new Locale("pt", "BR"), "%.1f", v); }
    /** cartão da 99 com Negocia e os 3 botões de valor (+5%, +10%, +18%) */
    static Negocia99.Plan card(long offer, int pm, double pk, int tm, double tk, String dest, boolean chips) {
        List<String> l = new ArrayList<>(Arrays.asList("Negocia • Dinheiro", "R$" + m(offer).substring(2), "4,9 • 40 corridas", pm + " min (" + k(pk) + " km)", "Rua A, 10 - Centro", tm + " min (" + k(tk) + " km)", "Rua B, 20 - " + dest + ", Lajeado", "Aceitar por R$" + m(offer).substring(2)));
        if (chips) { l.add(m(Math.round(offer * 1.05))); l.add(m(Math.round(offer * 1.10))); l.add(m(Math.round(offer * 1.18))); }
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(i < 8 ? new int[]{0, i * 100, 800, i * 100 + 60} : new int[]{(i - 8) * 260, 900, (i - 8) * 260 + 220, 960});
        return Negocia99.planAll(l, b).get(0);
    }
    public static void main(String[] a) { Alertas.sim280 = false; /* 5.170: regra antiga (Ajustes desliga a lista R$2,80) */ Negocia99.foraNegFromCents = 110; Negocia99.picoNegFromCents = 170; /* 5.155 subiu: R$1,80 fora e R$1,90 no pico (testado no Regua5155Test) */
        // 1) leitura dos minutos
        double[] l99 = Tempo.legs("4 min (1,2 km) Rua A - Centro 6 min (2,0 km) Rua B - Americano");
        if (l99 == null || l99[0] != 4 || l99[1] != 6) throw new AssertionError("minutos da 99: " + Arrays.toString(l99));
        String rota = "recusar r$ 15,61 r$ 2,12/km 1.1x 5,0 (2,80 km) av. alberto muller, 1151 - carneiros 9 min (4,57 km) terracota residence, r. paulo emilio thiesen, 1198 - olarias, lajeado negocia 77";
        double[] lr = Tempo.legs(rota);
        if (lr == null || lr[1] != 9 || lr[0] != 6) throw new AssertionError("Rota (busca sem minutos usa a velocidade da viagem): " + Arrays.toString(lr));
        if (Tempo.legs("93 min (1,4 km) e 6 min (2,2 km)") != null) throw new AssertionError("minuto lido errado (93 min em 1,4 km) não pode valer");
        if (Tempo.legs("(8 min 3,6 km) rua x (5 min 2,2 km)") == null) throw new AssertionError("formato da lista (8 min 3,6 km)");

        // 2) Rota de hoje: R$15,61 em 15 min (pico da noite) paga o tempo; R$11,08 em 14 min negocia
        Tempo.rateCents = 100; Tempo.negCents = 65;
        long n1 = Tempo.need(lr[0] + lr[1], lr[2] + lr[3], 1000, 0);
        if (n1 != 1500 || 1561 < n1) throw new AssertionError("R$15,61 em 15 min: pede " + m(n1));
        double[] lr2 = Tempo.legs("recusar r$ 11,08 r$ 1,71/km 1.1x 4,7 (3,63 km) r. frederico - moinhos d'agua 6 min (2,86 km) av. benjamin constant - florestal, lajeado");
        long n2 = Tempo.need(lr2[0] + lr2[1], lr2[2] + lr2[3], 850, 0);
        if (n2 != 1400 || !Tempo.worthAsking(1108, lr2[0] + lr2[1])) throw new AssertionError("R$11,08 em 14 min: negocia R$14, pediu " + m(n2));

        for (boolean peak : new boolean[]{false}) { // 5.155: no pico a regra por tempo não vale (só o km)
            config(peak);
            // os exemplos do Eric: R$14,50 em 15 min (R$1,50/km) -> pede R$15; R$7,20 em 10 min -> pede R$10
            Negocia99.Plan p = card(1450, 6, 2.0, 9, 7.7, "Americano", true);
            if (!(p.kind == 1 || p.kind == 2) || p.cents < 1500) throw new AssertionError("R$14,50 em 15 min: tem que pedir R$15+: " + p.kind + " " + p.why);
            p = card(720, 4, 1.5, 6, 2.7, "Americano", true);
            if (p.kind != 2 || p.cents != 1000) throw new AssertionError("R$7,20 em 10 min: lápis pedindo R$10: " + p.kind + " " + m(p.cents) + " " + p.why);
            // paga o tempo: aceita
            p = card(1600, 4, 1.8, 8, 4.2, "Americano", true);
            if (p.kind != 3) throw new AssertionError("R$16 em 12 min aceita: " + p.why);
            // muito baixo: X
            p = card(500, 4, 1.5, 6, 2.7, "Americano", true);
            if (p.kind != 0 || !Negocia99.xReason(p.why)) throw new AssertionError("R$5 em 10 min (R$0,50/min) vai pro X: " + p.why);
            // corridinha: R$9 em 7 min paga o tempo; fora do pico aceita (mínima R$8,50), no pico pede R$10
            p = card(900, 3, 1.0, 4, 1.6, "Americano", true);
            if (!peak && p.kind != 3) throw new AssertionError("fora do pico R$9 em 7 min aceita: " + p.why);
            if (peak && (p.kind == 3 || p.kind == 0 || p.cents < 1000)) throw new AssertionError("pico R$9: pede R$10: " + p.why);
        }
        // destino longe: tem que passar no tempo e no km (R$1,90/km), fora e dentro do pico (5.137)
        for (boolean peak : new boolean[]{false, true}) {
            config(peak);
            Negocia99.Plan f = card(1200, 3, 1.5, 7, 5.0, "Olarias", true);
            if (f.kind == 3 || f.cents < 1235) throw new AssertionError((peak ? "pico" : "fora") + ": destino longe R$12 em 6,5 km: pede R$12,35+: " + f.kind + " " + m(f.cents) + " " + f.why);
            // Centenário do Eric: R$15 em 10,5 km e 15 min paga o tempo, mas no km só R$1,43: pede R$19,95 (R$1,90/km)
            f = card(1500, 5, 3.0, 10, 7.5, "Centenário", true);
            if (f.kind == 3 || (f.kind != 0 && f.cents < 1995)) throw new AssertionError((peak ? "pico" : "fora") + ": Centenário R$15 em 10,5 km: pede R$19,95+ ou X (5.145: no pico R$1,43/km nem negocia): " + f.kind + " " + m(f.cents) + " " + f.why);
            f = card(2000, 5, 3.0, 10, 7.5, "Centenário", true);
            if (peak ? f.kind == 3 : f.kind != 3) throw new AssertionError((peak ? "pico" : "fora") + ": Centenário R$20 em 10,5 km (R$1,90/km e R$1,33/min): fora aceita; no pico não (5.145: bairro longe fecha tempo E o km do pico, R$2,20): " + f.why);
        }

        // 3) simulação: nunca aceita nem pede abaixo do que o tempo pede; X só no que nem R$0,65/min paga (ou nem o dobro chega)
        Random r = new Random(5136); int bad = 0; Map<String, Integer> kinds = new TreeMap<>(); List<String> fails = new ArrayList<>();
        for (int n = 0; n < 6000; n++) {
            boolean peak = false; r.nextBoolean(); config(peak); // 5.155: no pico a regra por tempo não vale (só o km)
            int pm = 1 + r.nextInt(12), tm = 2 + r.nextInt(25); double pk = Math.round(pm * (0.35 + r.nextDouble() * 0.5) * 10) / 10.0, tk = Math.round(tm * (0.35 + r.nextDouble() * 0.5) * 10) / 10.0;
            if (pk < 0.1) pk = 0.1;
            long offer = Math.max(500, Math.round((pm + tm) * (0.3 + r.nextDouble() * 1.4) * 100));
            offer = Math.max(offer, Math.round((pk + tk) * 80)); // oferta real nunca fica abaixo de ~R$0,80/km (abaixo disso o app acha que o km foi lido errado)
            String dest = r.nextInt(4) == 0 ? "Olarias" : "Americano";
            Tempo.on = false; Negocia99.Plan kp = card(offer, pm, pk, tm, tk, dest, true); Tempo.on = true; // 5.143: o plano só pelo km
            Negocia99.Plan p = card(offer, pm, pk, tm, tk, dest, true);
            double min = pm + tm, km = pk + tk;
            long need = Tempo.need(min, km, peak ? 1000 : 850, dest.equals("Olarias") ? 190 : 0);
            String act = p.kind == 3 ? "aceita" : p.kind == 1 ? "botão" : p.kind == 2 ? "lápis" : Negocia99.xReason(p.why) ? "X" : "nada";
            kinds.merge(act, 1, Integer::sum);
            List<String> why = new ArrayList<>();
            boolean kmAcc = kp.kind == 3, kmAsk = kp.kind == 1 || kp.kind == 2;
            if (dest.equals("Olarias")) { // 5.145 (Eric, 08/12 13:51): bairro longe tem que fechar tempo E km
                boolean tW = offer >= min * 65 - 1e-6 && offer >= km * Negocia99.foraNegFromCents - 1e-6 && need <= Negocia99.maxAsk(offer), tOk = offer >= need, low = (!tOk && !tW) || (!kmAcc && !kmAsk);
                if (p.kind == 3 && !(tOk && kmAcc)) why.add("longe: aceitou sem fechar os dois");
                if (tOk && kmAcc && p.kind != 3) why.add("longe: fechava os dois e não aceitou");
                if (low && p.kind != 0) why.add("longe: um dos dois nem vale negociar e pediu");
                if (!low && !(tOk && kmAcc) && !(p.kind == 1 || p.kind == 2) && !(p.kind == 0 && !Negocia99.xReason(p.why))) why.add("longe: valia negociar e não negociou (" + p.why + ")");
                if ((p.kind == 1 || p.kind == 2) && (p.cents < (tOk ? 0 : need) - 100 || (kmAsk && p.cents < kp.cents))) why.add("longe: pediu menos que fecha os dois");
                if (!why.isEmpty()) { bad++; if (fails.size() < 20) fails.add(m(offer) + " " + pm + "+" + tm + " min " + k(km) + " km " + dest + (peak ? " pico" : "") + ": " + why + " | " + p.why + " | km: " + kp.why); }
                continue;
            }
            if (p.kind == 3 && offer < need && !kmAcc) why.add("aceitou sem pagar tempo nem km");
            if (offer >= need && p.kind != 3) why.add("pagava o tempo e não aceitou");
            if (kmAcc && p.kind != 3) why.add("pagava o km e não aceitou");
            if ((p.kind == 1 || p.kind == 2) && p.cents > offer * 2 + 1) why.add("pediu mais que o dobro");
            if ((p.kind == 1 || p.kind == 2) && p.cents < need && !(kmAsk && p.cents >= kp.cents)) why.add("pediu abaixo do tempo e do km");
            boolean tWorth = offer >= min * 65 - 1e-6 && offer >= km * Negocia99.foraNegFromCents - 1e-6 && need <= Negocia99.maxAsk(offer);
            if (offer < need && !kmAcc && (tWorth || kmAsk) && !(p.kind == 1 || p.kind == 2)) why.add("valia negociar e não negociou (" + p.why + ")");
            if (!why.isEmpty()) { bad++; if (fails.size() < 20) fails.add(m(offer) + " " + pm + "+" + tm + " min " + k(km) + " km " + dest + (peak ? " pico" : "") + ": " + why + " | " + p.why); }
        }
        System.out.println("simulação tempo: " + kinds + " • quebras: " + bad);
        for (String s : fails) System.out.println("  " + s);
        if (bad > 0) throw new AssertionError(bad + " quebras na regra por tempo");

        // 4) voz em minutos
        String v = Voz.corridaTempo("da 99", 1700, 15, "Florestal");
        if (!v.equals("Corrida da 99, 17 reais, 15 minutos, pra Florestal")) throw new AssertionError("voz: " + v);
        // 5.138 (Eric, 07/12 21:47): a simulação da semana deu menos dinheiro com a regra por tempo: volta a regra de hoje (por km); a do tempo fica só no ajuste
        try { String n99 = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("src/br/com/corridacerta/Negocia99.java")), "UTF-8");
            if (!n99.contains("putBoolean(Tempo.PREF_ON, true).putInt(Tempo.PREF_RATE, 100).putInt(Tempo.PREF_RATE_OFF, 90)")) throw new AssertionError("5.142: regra por tempo ligada, R$1,00 no pico e R$0,90 fora"); } catch (java.io.IOException e) { throw new AssertionError(e); }
        System.out.println("ok 5.136 regra por tempo (R$1,00/min; negocia a partir de R$0,65/min) • " + v);
    }
}
