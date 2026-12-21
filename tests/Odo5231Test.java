import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.List;
/** 5.231 (Eric, 21/12): trip 237 km e app 250: o dia começou com o número velho de ontem. E a lista de carregadores. */
public class Odo5231Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static boolean eq(double a, double b) { return Math.abs(a - b) < 0.01; }
    public static void main(String[] a) throws Exception {
        ok(eq(Geo.fimDoDia(26440, 26718, 291, 278, 0), 26731), "rodou 13 km depois de fechar o dia: amanhã começa em 26.731");
        ok(eq(Geo.fimDoDia(26440, 26718, 291, -1, 0), 26718), "sem marca do GPS: não inventa");
        ok(eq(Geo.fimDoDia(26731, Double.NaN, 100, -1, 5), 26826), "só o início anotado, com o GPS já em 5 km");
        String w = Geo.avisoOdometro(26718, 26718, 26968, 241.9);
        ok(w.contains("250") && w.contains("242"), "250 x 242 avisa: " + w);
        ok(Geo.avisoOdometro(26718, 26731, 26968, 241.9).isEmpty(), "237 x 242 (2%) é erro normal do GPS");
        ok(Geo.avisoOdometro(26945, 26440, 26718, 278).contains("menor"), "início menor que o último anotado avisa");
        ok(Geo.avisoOdometro(Double.NaN, 0, 200, 100).isEmpty() && Geo.avisoOdometro(Double.NaN, 100, 300, 0).isEmpty(), "sem início ou sem GPS: não avisa");
        // correção do dia 21: uma vez só, e só nos números do diagnóstico
        java.io.File d = Files.createTempDirectory("t5231").toFile(); long now = 1797888810000L;
        Rota77Finance f = new Rota77Finance(d, now, 0); f.odometer("2026-12-21", 26718, 26968);
        ok(f.fixOdo20261221(), "corrige"); ok(eq(f.odometer("2026-12-21").getDouble("end") - f.odometer("2026-12-21").getDouble("start"), 237), "237 km");
        ok(!new Rota77Finance(d, now, 0).fixOdo20261221(), "uma vez só");
        java.io.File d2 = Files.createTempDirectory("t5231b").toFile(); Rota77Finance g = new Rota77Finance(d2, now, 0); g.odometer("2026-12-21", 26731, 26990);
        ok(!g.fixOdo20261221() && g.odometer("2026-12-21").getDouble("end") == 26990, "se ele já mexeu, não toca");
        // carregadores
        List<Carregadores.Lugar> l = Carregadores.parse(Carregadores.DEFAULT);
        ok(l.size() == 2 && l.get(0).busca.contains("Sertório") && l.get(0).info.contains("1,59"), "lista inicial");
        l = Carregadores.parse("Tabaí\n\n | x\nPosto | Rua A, 10"); ok(l.size() == 2 && l.get(0).busca.equals("Tabaí") && l.get(1).info.isEmpty(), "linha sem endereço busca pelo nome");
        String p = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Painel.java")), "UTF-8");
        ok(p.contains("book().odometer(day, k, Double.NaN); Geo.markStart(this, day);"), "Começar guarda o GPS do início");
        ok(p.contains("Math.max(en, k)); if (!Double.isNaN(en)) Geo.markOdometer(this, day);"), "recomeçar no mesmo dia não conta o GPS duas vezes");
        System.out.println("ok 5.231");
    }
}
