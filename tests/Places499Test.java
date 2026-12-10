import br.com.corridacerta.Alertas;
import br.com.corridacerta.Negocia99;
import java.util.*;
/** 4.99: bairro/mercado da lista aceita sozinho só com R$14 e R$2,80/km. */
public class Places499Test {
    static Negocia99.Plan plan(String price, String perKm, String pick, String trip) {
        List<String> l = Arrays.asList("X Não afeta a TA", "Negocia", price, perKm, "5,00 • 17 corridas", "3 min (" + pick + " km)", "Rua A", "9 min (" + trip + " km)", "Mercado Imec", "Aceitar por " + price);
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(new int[]{0, i * 100, 800, i * 100 + 60});
        return Negocia99.planAll(l, b).get(0);
    }
    public static void main(String[] a) { Negocia99.foraNegFromCents = 110; Negocia99.picoNegFromCents = 170; /* 5.155 subiu: R$1,80 fora e R$1,90 no pico (testado no Regua5155Test) */
        Negocia99.minCents = 1000; Negocia99.smallRateCents = 210; Negocia99.nearRateCents = 230; Negocia99.nearKm = 1.5; Negocia99.smallBelowCents = 2000; Negocia99.rateCents = 190; Negocia99.maxRaisePct = 20; Negocia99.negFloorCents = 180;
        if (!Alertas.passes(1400, 2.80, 1400, 280)) throw new AssertionError("14 e 2,80 passa");
        if (Alertas.passes(1390, 3.10, 1400, 280)) throw new AssertionError("13,90 não passa");
        if (Alertas.passes(1800, 2.70, 1400, 280)) throw new AssertionError("2,70/km não passa");
        // R$16 em 5 km = R$3,20/km: aceita
        Negocia99.Plan p = plan("R$16,00", "R$3,20/km", "1,0", "4,0").replan(280, 1400);
        if (p.kind != 3) throw new AssertionError("aceita 16/5km: " + p.why);
        // R$15 em 6 km = R$2,50/km: com a regra normal aceitaria, com a da lista não
        Negocia99.Plan n = plan("R$15,00", "R$2,50/km", "2,0", "4,0");
        if (n.kind != 3) throw new AssertionError("regra normal aceita: " + n.why);
        p = n.replan(280, 1400);
        if (p.kind == 3) throw new AssertionError("lista não aceita 2,50/km");
        // R$12 em 3 km = R$4/km: abaixo de R$14
        p = plan("R$12,00", "R$4,00/km", "1,0", "2,0").replan(280, 1400);
        if (p.kind == 3) throw new AssertionError("lista não aceita abaixo de R$14");
        if (!Negocia99.xReason("não vale negociar (x)") || !Negocia99.xReason("abaixo da regra e sem Negocia") || Negocia99.xReason("km lido parece errado")) throw new AssertionError("motivos do X");
        // turnos: manhã aceita a partir de R$1,50/km; tarde só a partir de R$2,00/km
        Negocia99.turnosOn = true; Negocia99.manhaRateCents = 150; Negocia99.tardeRateCents = 200;
        Negocia99.morningNow = true;
        p = plan("R$16,00", "R$1,60/km", "2,0", "8,0");
        if (p.kind != 3 || !p.why.contains("fora do pico")) throw new AssertionError("manhã aceita 1,60: " + p.why);
        p = plan("R$14,00", "R$1,40/km", "2,0", "8,0");
        if (p.kind == 3) throw new AssertionError("manhã não aceita 1,40");
        Negocia99.morningNow = false;
        p = plan("R$20,50", "R$1,95/km", "2,5", "8,0");
        if (p.kind == 3 && !p.why.contains("corrida longa")) throw new AssertionError("tarde não aceita 1,95: " + p.why); // 5.184: R$18+ a R$1,50/km rodado é aceita (corrida longa)
        p = plan("R$21,00", "R$2,10/km", "2,0", "8,0");
        if (p.kind != 3) throw new AssertionError("tarde aceita 2,10: " + p.why);
        p = plan("R$15,00", "R$1,50/km", "2,0", "8,0");
        if (p.why.startsWith("não vale negociar")) throw new AssertionError("tarde negocia até 1,80: " + p.why);
        Negocia99.idleNow = true; Negocia99.encaixeOn = true; Negocia99.encaixeRateCents = 160;
        p = plan("R$17,00", "R$1,70/km", "2,0", "8,0");
        if (p.kind != 3 || !p.why.contains("encaixe")) throw new AssertionError("encaixe de tarde: " + p.why);
        Negocia99.idleNow = false;
        Negocia99.turnosOn = false;
        p = plan("R$20,50", "R$1,95/km", "2,5", "8,0");
        if (p.kind != 3) throw new AssertionError("sem turnos aceita 1,95: " + p.why);
        // 5.01: endereço da corrida em andamento (em cima, no mapa) não conta como local da lista
        List<String> l = Arrays.asList("Indo para Rua Santo Antônio 300", "X Não afeta a TA", "Negocia", "R$16,00", "R$3,20/km", "3 min (1,0 km)", "Rua A", "9 min (4,0 km)", "Rua B", "Aceitar por R$16,00");
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(new int[]{0, i * 100, 800, i * 100 + 60});
        String t = Negocia99.planAll(l, b).get(0).text;
        if (t.contains("Santo") || !t.contains("Rua B")) throw new AssertionError("texto do cartão: " + t);
        // 5.05: cartão escondido só para oferta que vai mesmo pro X
        Negocia99.turnosOn = false; Negocia99.idleNow = false; Negocia99.inTrip = false; Negocia99.minCents = 1000; Negocia99.negFloorCents = 180; Negocia99.maxRaisePct = 20;
        if (Negocia99.willDismiss(1600, 2.5, 10)) throw new AssertionError("1,60/km é negociada (+20% = 1,92)");
        if (!Negocia99.willDismiss(1400, 2.5, 10)) throw new AssertionError("1,40/km vai pro X");
        if (Negocia99.willDismiss(2000, 2.5, 10)) throw new AssertionError("2,00/km é aceita");
        System.out.println("ok places+turnos 5.05");
    }
}
