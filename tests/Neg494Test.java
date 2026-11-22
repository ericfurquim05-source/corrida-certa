import br.com.corridacerta.Receipt99;
import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
public class Neg494Test {
    public static void main(String[] a) throws Exception {
        File dir = Files.createTempDirectory("neg").toFile();
        Receipt99 b = new Receipt99(dir);
        long t = 1795100000000L;
        b.observe(Arrays.asList("negocia", "R$10,62", "(2 min 470 m) Rua A", "(12 min 7,2 km) Rua B", "Aceitar por R$10,62"), t);
        b.noteNeg(1062, 2120, 0.47, 7.67, "contado", t + 5000);
        b.observe(Arrays.asList("a caminho do embarque", "finalizar corrida"), t + 300000);
        b.observe(Arrays.asList("como foi sua corrida?", "avaliar como anonimo"), t + 1200000);
        org.json.JSONObject n = Receipt99.negs(dir).getJSONObject(0);
        if (!"aceita".equals(n.optString("result"))) throw new AssertionError(n.toString());
        System.out.println("ok " + n);
    }
}
