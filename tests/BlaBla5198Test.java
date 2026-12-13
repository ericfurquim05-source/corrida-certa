import br.com.corridacerta.*;
import java.io.File;
import java.nio.file.*;
public class BlaBla5198Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        File dir = Files.createTempDirectory("bb").toFile();
        ok(BlaBla.dayCents(dir, "2026-12-13") == 0, "vazio");
        org.json.JSONObject t1 = BlaBla.add(dir, "2026-12-13", 4000, 2, true, 1000);
        BlaBla.add(dir, "2026-12-13", 2500, 1, false, 2000);
        BlaBla.add(dir, "2026-12-12", 2000, 1, true, 500);
        ok(BlaBla.dayCents(dir, "2026-12-13") == 6500, "subida R$40 + descida R$25");
        ok(BlaBla.rangeCents(dir, "2026-12-07", "2026-12-13") == 8500 && BlaBla.rangeTrips(dir, "2026-12-07", "2026-12-13") == 3, "7 dias");
        ok(BlaBla.remove(dir, t1.getString("id")) && BlaBla.dayCents(dir, "2026-12-13") == 2500, "apagar");
        boolean threw = false; try { BlaBla.add(dir, "2026-12-13", 0, 1, true, 3000); } catch (IllegalArgumentException e) { threw = true; } ok(threw, "valor zero não");
        threw = false; try { BlaBla.add(dir, "2026-12-13", 2000, 5, true, 3000); } catch (IllegalArgumentException e) { threw = true; } ok(threw, "5 passageiros não");
        String r = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Receipt99.java")), "UTF-8");
        ok(r.contains("BlaBla.dayCents(dir,day)"), "entra no ganho do dia");
        String n = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Negocia99.java")), "UTF-8");
        ok(n.contains("carIncomeCents += BlaBla.dayCents("), "paga o carro");
        String p = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Painel.java")), "UTF-8");
        ok(p.contains("blablaCard();") && p.contains("\"BlaBla\""), "cartão e quadradinho no topo");
        // 5.199: pedágio
        BlaBla.addCost(dir, "2026-12-13", 630, "Pedágio", 4000); BlaBla.addCost(dir, "2026-12-13", 630, "", 5000);
        ok(BlaBla.dayCostCents(dir, "2026-12-13") == 1260 && BlaBla.dayCents(dir, "2026-12-13") == 2500, "pedágio ida e volta é custo, não ganho");
        ok(BlaBla.rangeTrips(dir, "2026-12-07", "2026-12-13") == 2 && BlaBla.rangeCostCents(dir, "2026-12-07", "2026-12-13") == 1260, "custo não conta como viagem");
        ok(r.contains("BlaBla.dayCostCents(dir,day)") && r.contains("\"cost_cents\""), "pedágio entra no custo do dia");
        System.out.println("ok 5.198/5.199 BlaBlaCar: ganhos e pedágio");
    }
}
