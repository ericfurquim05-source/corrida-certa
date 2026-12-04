import br.com.corridacerta.Extras;
import java.io.File;
import java.nio.file.Files;
public class Extras597Test {
    public static void main(String[] a) throws Exception {
        File dir = Files.createTempDirectory("ex").toFile();
        Extras x = new Extras(dir);
        if (x.products().length() < 8) throw new AssertionError("produtos iniciais");
        x.addSale("2026-12-04", "Perfume", 1, 5000, 2190, 1000);            // o primeiro perfume do Eric
        x.addSale("2026-12-04", "Bala fina (canudinho)", 2, 250, 125, 2000);
        x.addInvest("2026-12-04", "7 amostras de perfume", 15330, 3000);
        x.addSale("2026-11-30", "Bala de goma", 1, 200, 100, 500);           // fora do período
        Extras y = new Extras(dir); // relê do arquivo
        Extras.Sum s = Extras.sum(y.data, "2026-12-01", "2026-12-31");
        if (s.salesCents != 5500 || s.costCents != 2440 || s.units != 3) throw new AssertionError("soma " + s.salesCents + " " + s.costCents + " " + s.units);
        if (s.profit() != 3060 || s.investCents != 15330 || s.result() != 3060 - 15330) throw new AssertionError("lucro/resultado");
        if (s.byProduct.get("Perfume")[2] != 2810) throw new AssertionError("lucro do perfume 28,10");
        if (Extras.recent(y.data, "2026-12-01", "2026-12-31", 6).get(0).optString("what").isEmpty()) throw new AssertionError("mais novo primeiro");
        if (!"7 amostras de perfume".equals(y.undoLast())) throw new AssertionError("desfaz o último");
        if (Extras.sum(new Extras(dir).data, "2026-12-01", "2026-12-31").investCents != 0) throw new AssertionError("desfeito salvo");
        System.out.println("ok 5.97 ganhos extras");
    }
}
