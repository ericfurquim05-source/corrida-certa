import br.com.corridacerta.*;
import java.nio.file.Files;
import java.nio.file.Paths;

/** 5.178 (Eric, 10/12 06:26, diagnóstico: corte_internet.ligado=false com corrida do Rota): o corte em corrida fica sempre ligado, sem botão de desligar. */
public class Corte5178Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        ok(Bloqueio.enabled(null), "sempre ligado, mesmo sem ler o ajuste");
        String p = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Painel.java")), "UTF-8");
        ok(!p.contains("putBoolean(Bloqueio.PREF, false)"), "não existe mais botão que desliga o corte");
        ok(p.contains("Desligar o outro app na corrida: sempre ligado"), "Ajustes mostra que está sempre ligado");
        System.out.println("ok 5.178 corte em corrida sempre ligado");
    }
}
