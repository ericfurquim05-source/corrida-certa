import br.com.corridacerta.*;
import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.util.*;

/** 4.37: valor de oferta aberta sobre a tela inicial não vira total do dia; total automático menor que as corridas é descartado. */
public class Fix437Test {
    static int n;
    static void ok(boolean b, String m) { n++; if (!b) throw new AssertionError(m); }
    static long home(String... lines) throws Exception { Method m = Class.forName("br.com.corridacerta.Watch77").getDeclaredMethod("homeTotal", List.class); m.setAccessible(true); return (Long) m.invoke(null, Arrays.asList(lines)); }
    public static void main(String[] a) throws Exception {
        ok(home("R$ 35,20", "Mapa", "Conectado", "Corridas") == 3520, "tela inicial continua lida");
        ok(home("R$ 7,99", "Mapa", "Conectado", "Corridas", "2,7 km", "5 min") == -1, "oferta com km/min por cima");
        ok(home("R$ 7,99", "Mapa", "Conectado", "Corridas", "Recusar") == -1, "oferta com recusar");
        ok(home("R$ 7,99", "Mapa", "Conectado", "Corridas", "R$ 1,41/km") == -1, "oferta com R$/km");
        ok(home("R$ 7,99", "Mapa", "Conectado", "Corridas", "Embarque") == -1, "oferta com embarque");
        long t = 1794859200000L; File d = Files.createTempDirectory("f437").toFile(); Rota77Ledger l = new Rota77Ledger(d);
        String day = Rota77Ledger.day(t);
        String r = l.observe("791892278", "x", t, 1850, 2); l.sent(r, t + 1); l.trackTrip("791892278", t + 60000);
        ok(l.finishScreen("791892278", t + 900000, "rating").equals(r), "corrida de 18,50 finalizada");
        l.dailyTotal(day, 799, t + 950000, "tela inicial do Rota77 (automático)");
        ok(l.production(t + 960000, null).getLong("estimated_cents") == 799, "antes do reparo o total errado manda");
        ok(l.dropBadAutoTotal(day, t + 970000), "total automático menor descartado");
        ok(l.production(t + 980000, null).getLong("estimated_cents") == 1850, "volta a somar a corrida");
        l.dailyTotal(day, 799, t + 990000, "conferido pelo motorista");
        ok(!l.dropBadAutoTotal(day, t + 995000), "conferido pelo motorista nunca é mexido");
        l.clearDailyTotal(day); l.dailyTotal(day, 5000, t + 999000, "tela inicial do Rota77 (automático)");
        ok(!l.dropBadAutoTotal(day, t + 999500), "automático maior que as corridas fica");
        // 4.43: viagem vista 3 min (mapa na frente depois) e próxima corrida 57 min depois: conta como feita
        Rota77Ledger m = new Rota77Ledger(Files.createTempDirectory("f443").toFile());
        long s0 = 1794870045000L;
        String a1 = m.observe("792432739", "y", s0 - 5000, 1210, 2); m.sent(a1, s0 - 4000); m.confirm("792432739", s0); m.trackTrip("792432739", s0 + 1000); m.trackTrip("792432739", s0 + 204000);
        String a2 = m.observe("792452164", "z", s0 + 3415000, 980, 2); m.sent(a2, s0 + 3415500); m.confirm("792452164", s0 + 3415800); m.trackTrip("792452164", s0 + 3415900);
        ok(m.production(s0 + 3416000, null).getLong("counted_cents") >= 1210, "corrida de 12,10 contada");
        // 4.44: motorista marca no Histórico que a corrida foi cancelada
        long before = m.production(s0 + 3416000, null).getLong("counted_cents");
        ok(m.driverCanceled(a1, s0 + 3417000), "marcada como cancelada");
        ok(m.production(s0 + 3418000, null).getLong("counted_cents") == before - 1210, "saiu dos ganhos");
        ok(!m.driverCanceled(a1, s0 + 3419000), "não marca duas vezes");
        // 4.46: número curto (#0495) na tela de viagem não é OS e não quebra o vínculo da corrida negociada
        ok(Rota77App.order("Embarque #0495\nRua A").isEmpty(), "#0495 não é OS");
        ok(Rota77App.order("OS 792508944\nCódigo #0495").equals("792508944"), "OS real continua lida");
        // 4.51: listas iniciais de alertas
        ok(Alertas.message(Arrays.asList("Embarque: Via Atacadista - Rua Bento Gonçalves"), Alertas.DEFAULT_BAIRROS, Alertas.DEFAULT_MERCADOS) != null, "Via Atacadista");
        ok(Alertas.message(Arrays.asList("Destino: Rua Pinheiro, Bairro das Nações"), Alertas.DEFAULT_BAIRROS, Alertas.DEFAULT_MERCADOS).contains("Nações"), "Nações sem acento na tela também");
        ok(Alertas.message(Arrays.asList("Rua Júlio de Castilhos, 120 - Centro"), Alertas.DEFAULT_BAIRROS, Alertas.DEFAULT_MERCADOS) == null, "endereço comum sem alerta");
        ok(Alertas.message(Arrays.asList("SUPERMERCADO DESCO"), Alertas.DEFAULT_BAIRROS, Alertas.DEFAULT_MERCADOS) != null, "qualquer supermercado");
        System.out.println(n + " 4.37 total checks passed");
    }
}
