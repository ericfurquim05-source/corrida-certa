import br.com.corridacerta.*;
import java.nio.file.*;
/** 5.160 (Eric, 09/12 06:32, print: "Cortada: 99 Uber" — "apertei religar, não voltou"): o botão religava e o conferir de 3 s
 *  cortava de novo a mesma corrida do Rota (toque de 05:57 que não virou corrida). Agora a corrida de antes do botão não corta mais. */
public class Religar5160Test {
    public static void main(String[] a) throws Exception {
        long tap = 1_796_806_653_847L, botao = tap + 10_000, nova = botao + 60_000;
        if (Bloqueio.afterRelease(tap, botao) != 0) throw new AssertionError("toque antes do botão: não corta mais");
        if (Bloqueio.afterRelease(nova, botao) != nova) throw new AssertionError("corrida nova depois do botão: corta");
        if (Bloqueio.afterRelease(tap, 0) != tap) throw new AssertionError("sem botão: corta normal");
        if (Bloqueio.afterRelease(0, botao) != 0) throw new AssertionError("sem corrida: nada");
        // simulação: o tick depois do botão, com o toque pendente, não pede corte
        long now = botao + 3_000;
        long t2 = Bloqueio.afterRelease(tap, botao);
        boolean rota = t2 > 0 && now - t2 < 180_000L;
        if (Bloqueio.want(true, rota, false, false, false, rota ? t2 : 0, now) != 0) throw new AssertionError("depois do botão: internet fica ligada");
        long t3 = Bloqueio.afterRelease(nova, botao);
        if (Bloqueio.want(true, t3 > 0, false, false, false, t3, nova + 1000) == 0) throw new AssertionError("corrida nova do Rota: corta 99 e Uber");
        String s = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Bloqueio.java")), "UTF-8");
        if (!s.contains("rs = afterRelease(rs, rel); tap = afterRelease(tap, rel);")) throw new AssertionError("o conferir respeita o botão");
        System.out.println("ok 5.160 religar internet fica religado");
    }
}
