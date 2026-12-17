import br.com.corridacerta.*;
import java.nio.file.*;
/** 5.213 (Eric, 17/12 04:38): "se ficar mais de 20 minutos sem coisa o app pausa sozinho"; e o "valor máximo R$20" recusava R$24,66 e R$32,78. */
public class Pausa5213Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        long t = 1_800_000_000_000L, m = 60_000L;
        ok(!Jornada.autoPause(Jornada.ANDAMENTO, t, t + 10 * m, t + 25 * m, false), "15 min parado: não pausa");
        ok(Jornada.autoPause(Jornada.ANDAMENTO, t, t + 10 * m, t + 31 * m, false), "21 min sem oferta nem corrida: pausa");
        ok(!Jornada.autoPause(Jornada.ANDAMENTO, t, t + 10 * m, t + 90 * m, true), "em corrida nunca pausa");
        ok(!Jornada.autoPause(Jornada.PAUSADA, t, 0, t + 90 * m, false), "pausada fica pausada");
        ok(Jornada.autoPause(Jornada.ANDAMENTO, t, 0, t + 21 * m, false), "iniciou e nada aconteceu: pausa em 20 min");
        Filtros.Cfg f = new Filtros.Cfg(); f.valorOn = true; f.valorMax = 2000;
        ok(Filtros.block(f, 1.4, 7.6, 2466) != null, "o filtro de valor máximo recusava R$24,66 (o bug)");
        String n = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Negocia99.java")), "UTF-8");
        ok(n.contains("putBoolean(Filtros.VALOR_ON, false).putBoolean(Filtros.BUSCA_ON, false).putBoolean(Filtros.CORRIDA_ON, false).putBoolean(\"n99_v5213\", true)"), "desliga todos os filtros Só perto");
        String tr = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Trail.java")), "UTF-8");
        ok(tr.contains("Jornada.trail(source, message, now)"), "oferta e corrida contam como atividade");
        String j = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Jornada.java")), "UTF-8");
        ok(j.contains("roll(c, now); idleCheck(c, now);"), "confere a pausa ao contar o tempo");
        System.out.println("ok 5.213 pausa sozinha com 20 min sem oferta nem corrida; sem valor máximo; não liga apps sozinho");
    }
}
