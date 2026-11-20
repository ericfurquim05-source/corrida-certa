import br.com.corridacerta.Receipt99;
import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
public class Next99Test {
    public static void main(String[] a) throws Exception {
        File dir = Files.createTempDirectory("n99").toFile();
        Receipt99 b = new Receipt99(dir);
        long t = 1795100000000L;
        b.observe(Arrays.asList("a caminho do embarque", "finalizar corrida"), t);
        String first = b.snapshot().getJSONObject("active").optString("id");
        b.observe(Arrays.asList("como foi sua corrida?", "avaliar como anonimo"), t + 600000);
        b.observe(Arrays.asList("a caminho do embarque", "finalizar corrida"), t + 900000);
        String second = b.snapshot().getJSONObject("active").optString("id");
        if (first.equals(second)) throw new AssertionError("old ride kept");
        System.out.println("ok");
    }
}
