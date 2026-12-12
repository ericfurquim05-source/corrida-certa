import br.com.corridacerta.*;
import java.nio.file.Files;
import java.nio.file.Paths;

/** 5.178 (Eric, 10/12 06:26, diagnóstico: corte_internet.ligado=false com corrida do Rota): o corte em corrida fica sempre ligado, sem botão de desligar. */
public class Corte5178Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        ok(Bloqueio.enabled(null), "ligado por padrão");
        String p = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Painel.java")), "UTF-8");
        ok(!p.contains("putBoolean(Bloqueio.PREF, false)"), "não existe mais botão que desliga o corte");
        ok(p.contains("Bloqueio.setEnabled(this, x)") && !new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Bloqueio.java")), "UTF-8").contains("PREF_ON, false)"), "5.196: botão de desligar o VPN volta, ligado por padrão");
        System.out.println("ok 5.178 corte em corrida sempre ligado");
    }
}
