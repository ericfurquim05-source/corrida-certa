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
        System.out.println(n + " 4.37 total checks passed");
    }
}
