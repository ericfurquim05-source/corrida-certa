import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.145 (Eric, 08/12 13:51): aceitou na 99 ~R$11,5x em 12 min, ~R$1,40/km, pro Centro de Estrela (cancelou). "Bairro longe continua com o
 *  mesmo critério; tem que fechar os dois: tempo E km; tem que ser bem exigente". Dois defeitos: (1) na 99 o texto da imagem vem fora de
 *  ordem e o destino em Estrela não era reconhecido ("r$ 9,36 rua carlos von kozeritz, 79, centro estrela"); (2) com "tempo ou km" um
 *  bairro longe passava só no km. */
public class BairroLonge5145Test {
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
        String L = VoltaCentro.DEFAULT_LONGE;
        // 1) reconhece Estrela no texto da imagem da 99 (diag 08/12 11:20)
        String[] sim = {
            "negocia dinheiro r$9,36 r$1,67/km r$ 43/h 4,95- 459 corridas perfil essencial 3 min (684 m) viagem4,90 km 10 min (4,9 km) rio taquari r$ 9,36 rua carlos von kozeritz, 79, centro estrela aceitar por r$9,36 rua arnoldo uhry, santo antonio r$9,83",
            "negocia r$11,55 r$1,40/km 3 min (1,2 km) 12 min (7,1 km) x nao afeta a ta rua tiradentes, 300, centro estrela rua bento rosa, 100, hidraulica aceitar por r$11,55 r$12,13",
            "negocia dinheiro r$12,29 r$2,21/km 4 min (1,1 km) x nao afeta a ta 416, centro 7 min (4,5 km) restaurante bifao, rua alberto torres, estrela rua brasilino coutinho, 152, passo aceitar por r$12,29" };
        for (String s : sim) if (!"Estrela".equals(VoltaCentro.farDestination(s, L))) throw new AssertionError("destino em Estrela não reconhecido: " + s);
        String[] nao = {
            "florestal google r$2,03/km negocia pgto. no app r$6,88 6 min (1,6 km) 6 min (1,8 km) passo estrela rua piaui, 272, sao cristovao x nao afeta a ta r$7,22 aceitar por r$6,88", // Passo Estrela é Cruzeiro do Sul
            "nao afeta a ta lajeado shopping rua germano berner, 112, centro 3 min (1,6 km) 5 min (2,0 km) aceitar por r$6,64 hospital estrela -rede de rodoviaria lajeado, travessa da paz, florestal, lajeado", // nome no mapa
            "negocia dinheiro r$12,37 r$1,29/km 8 min (2,8 km) 12 min (6,8 km) x nao afeta a ta do meio estrela rua parana, 1279, sao cristovao aceitar por r$12,37", // "estrela" solto do mapa
            "negocia r$9,07 3 min (1,0 km) 5 min (2,30 km) x nao afeta a ta scooby-doo lanches, r. estrela, 330 - olarias aceitar por r$9,07", // rua Estrela em Lajeado (Olarias já é longe, mas não por ser Estrela)
            "negocia r$14,00 9 min (6,5 km) 7 min (3,3 km) x nao afeta a ta rua tiradentes, 300, centro estrela aceitar por r$14,00" }; // embarque a 6,5 km: pode ser o embarque em Estrela
        for (String s : nao) { String f = VoltaCentro.farDestination(s, L); if ("Estrela".equals(f)) throw new AssertionError("Estrela por engano: " + s); }
        String rota = "recusar r$ 17,20 r$ 1,75 por km 1.2x embarque - (5,78 km) r. tiradentes, 382 - centro, estrela destino - (4,06 km) 9 min r. antonio firnkes, 509 - centro, lajeado 77promo aceitar corrida #789571597";
        if (VoltaCentro.farDestination(rota, L) != null) throw new AssertionError("Rota: embarque em Estrela não é destino longe");

        // 2) bairro longe: tempo E km (fora do pico; R$1,00/min)
        config(false); Tempo.rateOffCents = 100;
        String estrela = "Rua Tiradentes, 300 - Centro, Estrela", lajeado = "Rua B, 20 - Americano, Lajeado";
        // a corrida dele: ~R$11,55, 12 min, 8,2 km (R$1,41/km) pra Estrela -> não aceita
        Negocia99.Plan p = card(1155, 2, 1.0, 10, 7.2, estrela);
        if (p.kind == 3) throw new AssertionError("R$11,55 a R$1,41/km pra Estrela não pode aceitar: " + p.why);
        if (p.kind != 0 && p.cents < Math.round(8.2 * 190)) throw new AssertionError("se pedir, pede pelo menos R$1,90/km: " + p.cents + " " + p.why);
        // paga o km (R$2,00/km) mas não o minuto (R$0,80/min): Lajeado aceita (o mais perto), Estrela não
        if (card(2000, 5, 2.0, 20, 8.0, lajeado).kind != 3) throw new AssertionError("Lajeado: paga o km, aceita");
        p = card(2000, 5, 2.0, 20, 8.0, estrela);
        if (p.kind == 3) throw new AssertionError("Estrela: R$0,80/min não fecha o tempo: " + p.why);
        if (p.kind != 0 && p.cents < 2500) throw new AssertionError("pede o que fecha os dois (R$25): " + p.cents);
        // paga os dois: aceita
        p = card(3000, 4, 2.0, 14, 10.0, estrela);
        if (p.kind != 3) throw new AssertionError("Estrela pagando R$1,67/min e R$2,50/km: aceita: " + p.why);
        // abaixo do de negociar num deles: X
        p = card(1000, 5, 2.0, 20, 8.0, estrela);
        if (p.kind != 0) throw new AssertionError("R$1,00/km pra Estrela: X: " + p.why);

        // 3) Rota: o mesmo (código)
        String ac = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Rota77Acceptor.java")), "UTF-8");
        if (!ac.contains("else if(longe>0){lastMessage=\"Recusa • bairro longe: tem que pagar o tempo e o km")) throw new AssertionError("Rota: bairro longe abaixo do tempo recusa");
        if (!ac.contains("if(fare>=timeNeed){if(longe<=0)")) throw new AssertionError("Rota: bairro longe que paga o tempo ainda passa no km");
        if (!ac.contains("return longe>0?(kmLow||tLow):(kmLow&&tLow)")) throw new AssertionError("Rota: recusa bairro longe se um dos dois não vale negociar");
        String rn = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/RotaNegociator.java")), "UTF-8");
        if (!rn.contains("farWant=Math.max(")) throw new AssertionError("Rota negocia: bairro longe pede o maior");
        System.out.println("ok 5.145 bairro longe: Estrela reconhecida na 99 e tem que fechar tempo E km");
    }
}
