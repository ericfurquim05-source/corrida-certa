import br.com.corridacerta.*;
import java.nio.file.*;
/** 5.262 (Eric, 29/12 09:11): Rota e 99 a R$1,50/km rodado em Lajeado. */
public class Regua5262Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] z) throws Exception {
        String s = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Negocia99.java")), "UTF-8"); int m = s.indexOf("\"n99_v5262\", false"), v = s.indexOf("\"n99_v5243\", false"), l = s.indexOf("n99Cents = p.getInt(PREF_99"), c = s.indexOf("\"n99_v5235\", false");
        ok(v > 0 && m > v && l > m, "muda depois das regras antigas e antes de ler"); 
        Negocia99.reguaOn = true; Negocia99.so99 = true; Negocia99.neg99 = true; Negocia99.reguaCents = Negocia99.n99Cents = Negocia99.V5262_RATE; Negocia99.curtaCents = Negocia99.V5262_CURTA; Negocia99.min99 = 900; Negocia99.de99 = 120;
        ok(Negocia99.rotaOk(1500, 1.50, false) && Negocia99.rotaOk(1000, 1.50, true) && Negocia99.rotaOk(3200, 1.62, false), "Rota R$1,50 aceita"); ok(!Negocia99.rotaOk(1500, 1.49, false) && !Negocia99.rotaOk(4000, 1.20, false), "abaixo não"); ok(Negocia99.rotaOk(800, 2.00, false) && !Negocia99.rotaOk(800, 1.70, false) && !Negocia99.rotaOk(500, 3.00, false), "curta no Rota a R$2");
        ok(Negocia99.n99Ok(900, 6.0) && Negocia99.n99Ok(1800, 12.0) && !Negocia99.n99Ok(890, 3) && !Negocia99.n99Ok(1700, 12.0), "99"); ok(Negocia99.precisa99(8) == 1200 && Negocia99.precisa99(3) == 900, "pede até a régua");
        ok(s.contains("putLong(\"rota77RateMinCents\", V5262_RATE)"), "o piso próprio do Rota acompanha"); ok(c > 0 && s.indexOf("\"n99_v5235\", true") > 0, "cores");
        System.out.println("ok 5.262");
    }
}
