import br.com.corridacerta.Alertas;
import br.com.corridacerta.Negocia99;
import br.com.corridacerta.VoltaCentro;
import java.util.*;

/** 5.110 (Eric, 05/12 07:13): milhares de ofertas da 99 sorteadas, em todos os modos (pico do dia, noite, sexta/sábado, fora do pico,
 *  parado, em corrida, perto, bairro longe, volta pro centro), conferindo as regras que ele pediu. Imprime cada quebra de regra. */
public class Simula5110Test {
    static final String[] LONGE = {"Olarias", "Conventos", "Floresta", "Centenário", "Planalto", "Campestre", "Moinhos d'Água", "Jardim do Cedro"};
    static final String[] CENTRO = {"Centro", "Americano", "São Cristóvão", "Florestal", "Montanha", "Universitário", "Hidráulica"};
    static final String[] MEIO = {"Santo André", "Bom Pastor", "Bela Vista"}; // 5.124: Hidráulica é central, Jardim do Cedro é longe

    static void config(String mode, boolean idle, boolean trip) {
        // espelha o load() com as regras atuais (5.103–5.109)
        Negocia99.picoOn = true; Negocia99.turnosOn = true; Negocia99.carModeOn = true; Negocia99.carPaid = false;
        Negocia99.foraRateCents = 150; Negocia99.foraMinCents = 850; Negocia99.foraLongFareCents = 1500; Negocia99.foraShortRateCents = 170;
        Negocia99.rateCents = 185; Negocia99.smallRateCents = 185; Negocia99.nearRateCents = 185; Negocia99.smallBelowCents = 1500; Negocia99.nearKm = 1.5;
        Negocia99.minCents = 900; Negocia99.nearMinCents = 900; Negocia99.negFloorCents = 110; Negocia99.maxRaisePct = 100;
        Negocia99.encaixeOn = true; Negocia99.encaixeRateCents = 165; Negocia99.picoNegFromCents = 170; Negocia99.picoMinCents = 1000;
        Negocia99.analisaOn = true; Negocia99.analisaFromCents = 150; Negocia99.maiorPerto = true;
        Negocia99.idleNow = idle; Negocia99.inTrip = trip;
        boolean peak = !mode.equals("fora");
        Negocia99.peakNow = peak;
        Negocia99.picoRateCents = mode.equals("noite") ? 220 : mode.equals("fds") ? 270 : 240;
        Negocia99.morningNow = !peak; Negocia99.manhaRateCents = Negocia99.foraRateCents; Negocia99.manhaMinCents = Negocia99.foraMinCents;
        Negocia99.tardeRateCents = Negocia99.picoRateCents;
        if (peak) Negocia99.minCents = Math.max(Negocia99.minCents, Negocia99.picoMinCents);
    }

    static String money(long c) { return String.format(Locale.ROOT, "R$%d,%02d", c / 100, c % 100); }
    static String km(double v) { return String.format(new Locale("pt", "BR"), "%.1f", v); }

    public static void main(String[] a) { Alertas.sim280 = false; /* 5.170: regra antiga (Ajustes desliga a lista R$2,80) */
        VoltaCentro.simDefaults = true;
        Random r = new Random(a.length > 0 ? Long.parseLong(a[0]) : 5110);
        int N = a.length > 1 ? Integer.parseInt(a[1]) : 5000, bad = 0, x = 0, acc = 0, ask = 0, analisa = 0;
        Map<String, Integer> kinds = new TreeMap<>(); List<String> fails = new ArrayList<>();
        String[] modes = {"dia", "noite", "fds", "fora", "fora", "fora"};
        for (int n = 0; n < N; n++) {
            String mode = modes[r.nextInt(modes.length)];
            boolean idle = r.nextInt(5) == 0, trip = r.nextInt(4) == 0;
            config(mode, idle, trip);
            if (r.nextInt(3) == 0) { Negocia99.picoMinCents = 1200; Negocia99.nearMinCents = 900; if (!mode.equals("fora")) Negocia99.minCents = 1200; }
            long pm = Negocia99.picoMinCents;
            double pick = r.nextInt(5) == 0 ? 0.3 + r.nextDouble() * 1.2 : 0.5 + r.nextDouble() * 6;
            double trp = 0.8 + r.nextDouble() * (r.nextInt(4) == 0 ? 25 : 9);
            pick = Math.round(pick * 10) / 10.0; trp = Math.round(trp * 10) / 10.0; double kmT = pick + trp;
            double rate = 0.8 + r.nextDouble() * 2.9;
            long offer = Math.max(600, Math.round(kmT * rate * 100)); rate = offer / 100.0 / kmT;
            int kind = r.nextInt(10);
            String from = kind == 0 ? LONGE[r.nextInt(LONGE.length)] : CENTRO[r.nextInt(CENTRO.length)];
            String to = kind < 3 ? CENTRO[r.nextInt(CENTRO.length)] : kind < 6 ? LONGE[r.nextInt(LONGE.length)] : r.nextBoolean() ? MEIO[r.nextInt(MEIO.length)] : CENTRO[r.nextInt(CENTRO.length)];
            String price = "R$" + money(offer).substring(2);
            List<String> l = new ArrayList<>(Arrays.asList("Negocia • Dinheiro", price, "4,95 • 45 corridas", "4 min (" + km(pick) + " km)", "Rua A, 10 - " + from, "8 min (" + km(trp) + " km)", "Rua B, 20 - " + to + ", Lajeado", "Aceitar por " + price));
            long c1 = Math.round(offer * 1.05), c2 = Math.round(offer * 1.10), c3 = Math.round(offer * 1.18);
            l.add(money(c1)); l.add(money(c2)); l.add(money(c3));
            List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(i < 8 ? new int[]{0, i * 100, 800, i * 100 + 60} : new int[]{(i - 8) * 260, 900, (i - 8) * 260 + 220, 960});
            Negocia99.Plan p = Negocia99.planAll(l, b).get(0);
            boolean dismiss = p.kind == 0 && (Negocia99.willDismiss(offer, pick, kmT) || Negocia99.xReason(p.why)); // o app manda pro X pelo motivo do plano também
            boolean leave = dismiss && Negocia99.analisa(offer, kmT);
            String act = p.kind == 3 ? "aceita" : p.kind == 1 || p.kind == 2 ? "pede " + money(p.cents) : leave ? "analisar" : dismiss ? "X" : "nada";
            kinds.merge(p.kind == 3 ? "aceita" : p.kind == 1 || p.kind == 2 ? "pede" : leave ? "analisar" : dismiss ? "X" : "nada", 1, Integer::sum);
            boolean peak = !mode.equals("fora");
            long pr = Negocia99.picoRateCents;
            boolean volta = Arrays.asList(LONGE).contains(from) && pick <= 4.0 && Arrays.asList(CENTRO).contains(to) && !Arrays.asList(LONGE).contains(to);
            boolean far = Arrays.asList(LONGE).contains(to);
            boolean ctrDest = Arrays.asList(CENTRO).contains(to) && !far; // 5.124: destino central fora do pico a partir de R$1,60
            double smallRule = ctrDest ? 1.60 : 1.70;
            boolean shortOk = offer >= 700 && offer < (peak ? 1000 : 900) && offer >= kmT * 250 - 1e-6;
            boolean curta = Negocia99.curtaRuim(offer, kmT); // 5.131
            List<String> why = new ArrayList<>();
            // R15 (5.131): corridinha (abaixo de R$8,50, ou até R$10 abaixo de R$2,70/km) nunca é aceita; pedido também tem que pagar isso
            if (p.kind == 3 && curta) why.add("aceitou corridinha");
            if ((p.kind == 1 || p.kind == 2) && Negocia99.curtaRuim(p.cents, kmT)) why.add("pediu corridinha " + money(p.cents));
            // R1: nunca aceita abaixo de R$1,10/km
            if (p.kind == 3 && rate < 1.10) why.add("aceitou abaixo de R$1,10/km");
            // R2: no pico só aceita com a regra do pico (com margem) ou corridinha a R$2,50+
            if (p.kind == 3 && peak && !idle && !(offer >= kmT * (pr - 8) - 1e-6 && offer >= pm - 80) && !(volta && rate >= 1.60 - 1e-9 && offer >= 1000) && !(p.why.contains("corrida longa") && kmT >= 18 - 1e-9 && rate >= 1.50 - 1e-9)) why.add("pico: aceitou abaixo da regra (" + money(pr) + "/km, mín " + money(pm - 80) + ")");
            // R3: no pico, pedido por botão só se pagar a regra do pico
            if (p.kind == 1 && peak && !idle && (p.cents < kmT * pr - 1e-6 || p.cents < pm)) why.add("pico: pediu botão abaixo da regra");
            if (p.kind == 2 && peak && !idle && p.cents < pm) why.add("pico: pediu no lápis abaixo da mínima");
            if (p.kind == 3 && !peak && offer < 850) why.add("fora do pico: aceitou abaixo de R$8,50");
            // R4: pedido sempre acima da oferta e no máximo o dobro
            if ((p.kind == 1 || p.kind == 2) && (p.cents <= offer || p.cents > offer * 2 + 1)) why.add("pedido fora de [oferta, dobro]");
            // R5: fora do pico, destino longe só a partir de R$1,90/km
            if (p.kind == 3 && !peak && far && !volta && rate < 1.90 - 1e-9 && !shortOk) why.add("destino longe aceito abaixo de R$1,90/km");
            // R6: fora do pico, corrida abaixo de R$15 só a partir de R$1,70 (5.113) (ou corridinha, volta, parado)
            if (p.kind == 3 && !peak && !far && !volta && !idle && offer < 1500 && rate < smallRule - 1e-9 && !shortOk) why.add("fora do pico: <R$15 aceito abaixo de R$" + smallRule);
            // R7: fora do pico, grande (R$15+) só a partir de R$1,50
            if (p.kind == 3 && !peak && offer >= 1500 && rate < 1.50 - 1e-9) why.add("grande aceita abaixo de R$1,50");
            // R8: X só no que é ruim: nunca numa oferta que a regra aceita
            boolean meets = !curta && (peak && !idle ? offer >= kmT * (pr - 8) - 1e-6 && offer >= pm - 80 : peak ? false : (far && !volta ? rate >= 1.90 : offer >= 1500 ? rate >= 1.50 : rate >= smallRule) && offer >= 850);
            if (dismiss && !leave && meets) why.add("X numa oferta que paga a regra");
            // R9: volta pro centro fora do pico: a partir de R$1,60 aceita
            if (!peak && volta && !curta && rate >= 1.60 && offer >= 850 && p.kind == 0) why.add("volta pro centro a " + String.format(Locale.ROOT, "%.2f", rate) + " não aceita");
            // R10: volta pro centro no pico não pode passar por cima da regra do pico
            if (peak && !idle && volta && p.kind == 3 && rate < 1.60 - 1e-9 && !(p.why.contains("corrida longa") && kmT >= 18 - 1e-9 && rate >= 1.50 - 1e-9)) why.add("pico: aceitou pela volta pro centro abaixo de R$1,60/km"); /* 5.165 */ /* 5.162 (Eric, 09/12): no pico a volta vale a partir de R$1,90/km */
            // R14 (5.112, Eric 05/12 08:35): no pico (parado ou não) só negocia oferta a partir de R$1,70/km; abaixo é X
            if (peak && (p.kind == 1 || p.kind == 2) && offer < kmT * 170 - 1e-6) why.add("pico: negociou abaixo de R$1,70/km");
            if (peak && p.kind == 0 && !(dismiss && !leave) && offer < kmT * 170 - 1e-6) why.add("pico: abaixo de R$1,70/km e não foi pro X (" + act + ")");
            // R12: oferta boa tem que ser aceita (ou, perto/em corrida, pedir o botão mais caro que ainda paga a regra)
            boolean nearOrTrip = pick <= 1.5 || trip;
            boolean good = !curta && (peak && !idle ? offer >= kmT * (pr - 8) - 1e-6 && offer >= pm - 80
                    : !peak && !idle && (far && !volta ? rate >= 1.90 : offer >= 1500 ? rate >= 1.50 : rate >= smallRule) && offer >= 850);
            if (good && p.kind != 3 && !(p.kind == 1 && nearOrTrip)) why.add("oferta boa não aceita");
            if (good && rate >= 2.50 && p.kind != 3) why.add("R$2,50/km ou mais e não aceitou direto (" + act + ")"); // 5.113
            // R13: nada feito (sem aceitar, pedir nem X) só se for para analisar
            if (p.kind == 0 && !dismiss) why.add("ficou parada sem decisão (" + p.why + ")");
            if (!why.isEmpty()) { bad++; if (fails.size() < 60) fails.add(String.format(Locale.ROOT, "#%d %s%s%s %s em %s+%s km (%.2f/km) %s→%s: %s | %s | %s", n, mode, idle ? " parado" : "", trip ? " em-corrida" : "", money(offer), km(pick), km(trp), rate, from, to, act, String.join("; ", why), p.why)); }
        }
        System.out.println("simulações: " + N + " • decisões: " + kinds + " • quebras de regra: " + bad);
        for (String f : fails) System.out.println("  " + f);
        if (bad > 0) throw new AssertionError(bad + " quebras de regra");
        System.out.println("ok 5.110 " + N + " simulações sem quebra de regra");
    }
}
