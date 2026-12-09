import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.153 (Eric, 08/12 21:39, print do Uber): Uber igual à 99 no valor fixo: paga = Aceitar; não paga = X na hora. */
public class Uber5153Test {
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
    public static void main(String[] a) throws Exception {
        config(false); Tempo.rateOffCents = 100;
        String card = "UberX \n R$ 8,01 \n 5,00 (4) \n 5 min (2.0 km) \n Rua Cristiano Grun, Floresta, Lajeado \n 8 minutos (4.3 km) \n rst-453 km 29, 850, Floresta, Lajeado \n Aceitar";
        Uber.Offer o = Uber.parse(card);
        if (o == null || o.cents != 801 || Math.abs(o.km() - 6.3) > 0.01 || Math.abs(o.minutes() - 13) > 0.01) throw new AssertionError("leitura do cartão: " + (o == null ? null : o.cents + " " + o.km() + " " + o.minutes()));
        String[] w = {""};
        if (Uber.decide(o, false, w) != Uber.REFUSE) throw new AssertionError("R$8,01 em 6,3 km e 13 min: X — " + w[0]);
        Uber.Offer g = Uber.parse(card.replace("R$ 8,01", "R$ 21,50"));
        if (Uber.decide(g, false, w) != Uber.ACCEPT) throw new AssertionError("R$21,50 em 6,3 km e 13 min: aceita — " + w[0]);
        if (Uber.decide(g, true, w) != Uber.REFUSE) throw new AssertionError("com corrida em outro app: X na hora (5.164) — " + w[0]);
        if (Uber.decide(o, true, w) != Uber.REFUSE) throw new AssertionError("a ruim vai pro X mesmo com corrida em outro app");
        if (Uber.parse("UberX R$ 8,01 5 min (2.0 km) Rua X") != null) throw new AssertionError("cartão incompleto não é oferta");
        if (Uber.parse("Oportunidades | Missões disponíveis entre R$ 10 e R$ 17 | Ficar online") != null) throw new AssertionError("tela inicial não é oferta");
        // trava: corrida do Uber aceita corta Rota e 99, e trava os dois
        long now = 1_800_000_000_000L;
        if (Bloqueio.want(true, false, false, true, false, now - 60_000L, now) != (Bloqueio.B99 | Bloqueio.BROTA)) throw new AssertionError("corrida do Uber: corta Rota e 99");
        Uber.accepted(System.currentTimeMillis(), 13, card);
        if (!Uber.inRide(System.currentTimeMillis())) throw new AssertionError("corrida do Uber trava");
        if (Uber.inRide(System.currentTimeMillis() + 22 * 60_000L)) throw new AssertionError("13 min + 8: solta depois de 21 min");
        Uber.release();
        String n = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Negocia99.java")), "UTF-8"), r = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Rota77Acceptor.java")), "UTF-8");
        if (!n.contains("|| Uber.inRide(now)") || !r.contains("|| Uber.inRide(now) ||")) throw new AssertionError("99 e Rota travam com corrida do Uber");
        System.out.println("ok 5.153 Uber: aceita o que paga, X no resto");
    }
}
