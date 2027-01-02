import br.com.corridacerta.*;
import java.nio.file.*;
/** 5.295 (02/01 09:23:45): tocou em Aceitar na R$12,33, falou "Aceitei", gravou e travou, mas a 99 não deu a corrida. */
public class Pegou5295Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String src(String f) throws Exception { return new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/" + f + ".java")), "UTF-8"); }
    public static void main(String[] a) throws Exception {
        long t = 1_798_892_625_000L;
        ok(Pegou.voltou(t, 2, t + 45_000) && !Pegou.voltou(t, 1, t + 45_000) && !Pegou.voltou(t, 5, t + 10_000) && !Pegou.voltou(0, 5, t) && !Pegou.voltou(t, 5, t + 7 * 60_000), "voltou para Buscando");
        ok(Busy.outraDepois(t, 0, t + 45_000, 0, t + 49_000), "09:24:37: outra oferta, a trava solta"); ok(!Busy.outraDepois(t, t + 3_000, t + 45_000, 0, t + 49_000), "com navegação é corrida"); ok(!Busy.outraDepois(t, 0, 0, 0, t + 49_000) && !Busy.outraDepois(t, 0, t - 5_000, 0, t + 49_000), "sem ter voltado para Buscando continua travado"); ok(!Busy.outraDepois(t, 0, t + 45_000, t + 30_000, t + 49_000) && !Busy.outraDepois(t, 0, t + 9_000, 0, t + 15_000), "viagem na tela ou cedo demais: nunca duas corridas");
        String n = src("Negocia99"); int toque = n.indexOf("tap(s, new Rect(p.box[0]"), nota = n.indexOf("tempo do aceite: "); ok(toque > 0 && nota > toque, "toca primeiro, anota depois");
        ok(src("Ultima").contains("\"99\".equals(app)) Pegou.espera(r.at)") && src("Bloqueio").contains("r99 && Busy.certa99(now)") && src("Trail").contains("if (async) IO.execute(() -> { try { Jornada.trail"), "ligado"); System.out.println("ok 5.295");
    }
}
