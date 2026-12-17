import br.com.corridacerta.*;
import java.nio.file.*;
/** 5.214 (Eric, 17/12 05:23): "R$ 1.41…, R$ 2.57…, R$ 384,… — tudo que tem no aplicativo tem que dar pra pessoa ver". */
public class Letra5214Test {
    public static void main(String[] a) throws Exception {
        if (Painel.metricSp("3.663") != 17 || Painel.metricSp("R$ 384,10") != 13 || Painel.metricSp("R$ 1.410,51") != 12 || Painel.metricSp("R$ 83,04") != 15) throw new AssertionError("tamanhos");
        String p = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Painel.java")), "UTF-8");
        if (p.contains("TruncateAt.END")) throw new AssertionError("painel sem reticências");
        System.out.println("ok 5.214 valores dos blocos inteiros, letra menor quando é comprido");
    }
}
