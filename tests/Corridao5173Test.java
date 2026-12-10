import br.com.corridacerta.*;
import java.nio.file.Files;
import java.nio.file.Paths;

/** 5.173 (Eric, 10/12 00:19): Uber avisa só o corridão (R$20+ pagando R$2/km rodado); Iniciar jornada acha os apps (Android 11+). */
public class Corridao5173Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String read(String p) throws Exception { return new String(Files.readAllBytes(Paths.get(p)), "UTF-8"); }
    public static void main(String[] a) throws Exception {
        long min = UberReader.ALERTA_MIN_DEFAULT, rate = UberReader.ALERTA_RATE_DEFAULT;
        ok(min == 2000 && rate == 200, "padrão R$20 e R$2,00/km");
        ok(UberReader.corridao(3704, 7.24 + 1.5, min, rate), "R$37,04 em 8,7 km: avisa");
        ok(UberReader.corridao(4000, 20.0, min, rate), "R$40 a R$2/km: avisa");
        ok(!UberReader.corridao(1900, 5.0, min, rate), "menos de R$20: não avisa (normal)");
        ok(!UberReader.corridao(3000, 18.0, min, rate), "R$30 a R$1,67/km: não avisa");
        ok(!UberReader.corridao(2500, 0, min, rate), "sem km: não avisa");
        String u = read("src/br/com/corridacerta/UberReader.java");
        ok(u.contains("Corridão no Uber!") && u.contains("if (Uber.busy(s, now)) return;") && u.contains("Filtros.block(o.pickupKm, o.km(), o.cents) != null) return;"), "fala só o corridão, nunca em corrida, respeita o Só perto");
        String m = read("apktool/AndroidManifest.xml");
        ok(m.contains("<queries>") && m.contains("com.app99.driver") && m.contains("com.ubercab.driver") && m.contains("br.com.rota77.taxi.drivermachine") && m.contains("android.intent.category.LAUNCHER\"/></intent>"), "manifesto deixa ver a 99, o Uber e o Rota");
        ok(read("src/br/com/corridacerta/Conecta.java").contains("queryIntentActivities(q, 0)"), "abre o app mesmo sem a intent padrão");
        ok(read("src/br/com/corridacerta/Painel.java").contains("corridaoCard();"), "Corridão no Uber no Início");
        System.out.println("ok 5.173 corridão no Uber e iniciar acha os apps");
    }
}
