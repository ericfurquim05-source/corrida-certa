import br.com.corridacerta.*;
import org.json.*;
import java.io.File;
import java.nio.file.Files;
import java.util.*;
/** 5.38: corrida da 99 que andou e sumiu sem recibo conta pelo valor da oferta (27/11: R$9,30 e R$11,80 ficaram fora do ganho). */
public class NoReceipt538Test {
    static void see(Receipt99 b, long t, String... s) { b.observe(Arrays.asList(s), t); }
    public static void main(String[] a) throws Exception {
        File dir = Files.createTempDirectory("norec").toFile();
        Receipt99 b = new Receipt99(dir);
        long t = 1795770000000L, MIN = 60000L;
        see(b, t, "Pgto. no app", "R$9,30", "Aceitar por R$9,30", "8 min (3,6 km)", "9 min (3,9 km)");
        see(b, t + 5000, "Cheguei no embarque");
        see(b, t + 9 * MIN, "Finalizar corrida");
        // sem tela de recibo; 35 min depois aparece uma oferta nova
        see(b, t + 44 * MIN, "Pgto. no app", "R$16,60", "Aceitar por R$16,60", "9 min (4,8 km)", "14 min (8,9 km)");
        JSONArray rows = b.snapshot().getJSONArray("offers");
        if (rows.length() != 1 || rows.getJSONObject(0).optLong("paid_cents") != 930) throw new AssertionError("conta R$9,30: " + rows);
        // segunda corrida, que começa com tela de viagem depois de 40 min sem recibo da anterior
        see(b, t + 50 * MIN, "Pgto. no app", "R$11,80", "Aceitar por R$11,80", "6 min (3,0 km)", "12 min (7,4 km)");
        see(b, t + 51 * MIN, "Cheguei no embarque");
        see(b, t + 60 * MIN, "Finalizar corrida");
        see(b, t + 100 * MIN, "Pgto. no app", "R$12,00", "Aceitar por R$12,00", "3 min (1,0 km)", "10 min (5,0 km)");
        see(b, t + 101 * MIN, "Cheguei no embarque");
        rows = b.snapshot().getJSONArray("offers");
        if (rows.length() != 2 || rows.getJSONObject(1).optLong("paid_cents") != 1180) throw new AssertionError("conta R$11,80: " + rows);
        System.out.println("ok sem recibo 5.38");
    }
}
