import br.com.corridacerta.Receipt99;
import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
public class Ask99Test {
    public static void main(String[] a) throws Exception {
        File dir = Files.createTempDirectory("ask").toFile();
        Receipt99 b = new Receipt99(dir);
        long t = 1795100000000L;
        b.observe(Arrays.asList("negocia", "R$9,12", "(3 min 1,3 km) Rua A", "(5 min 2,2 km) Rua B", "Aceitar por R$9,12"), t);
        b.noteAsk(912, 1160, t + 5000);
        b.observe(Arrays.asList("a caminho do embarque", "finalizar corrida"), t + 360000);
        org.json.JSONObject act = b.snapshot().optJSONObject("active");
        if (act == null || act.optLong("price_cents") != 1160) throw new AssertionError(String.valueOf(act));
        System.out.println("ok");
    }
}
