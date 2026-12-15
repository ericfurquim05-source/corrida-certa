import br.com.corridacerta.*;
import java.nio.file.*;
public class ForaKm5203Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        // 15/12 12:45: "andamos 200 km, fez 100 e poucos pila, a média tá 80 centavos... tira 200 km da conta"
        ok(Negocia99.mediaKm(230, 200) == 30, "230 km do dia − 200 de viagem = 30 km na média");
        ok(Negocia99.mediaKm(150, 200) == 0, "nunca negativo");
        ok(Negocia99.mediaKm(120, 0) == 120, "sem viagem, tudo conta");
        double kt = Negocia99.mediaKm(230, 200);
        ok(Negocia99.mediaDay(13300, kt) == 443, "R$133 em 30 km de corrida: R$4,43/km");
        ok(Negocia99.mediaNeed(13300, kt, 250, 210, 210, 300) == 210, "com a viagem fora, a 99 fica no R$2,10");
        ok(Negocia99.mediaNeed(13300, 230, 250, 210, 210, 300) == 300, "com a viagem dentro iria pro teto (o erro que ele apontou)");
        String n = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Negocia99.java")), "UTF-8");
        ok(n.contains("putFloat(PREF_FORA_KM + \"2026-12-15\", 200f)"), "hoje: 200 km fora da média");
        String pn = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Painel.java")), "UTF-8");
        ok(pn.contains("this::foraKmDialog"), "botão no painel");
        System.out.println("ok 5.203 km de viagem fora da média");
    }
}
