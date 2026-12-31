import br.com.corridacerta.*;
import java.nio.file.*;
public class Banco5274Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String rd(String p) throws Exception { return new String(Files.readAllBytes(Paths.get(p)), "UTF-8"); }
    public static void main(String[] a) throws Exception {
        long t = 1_000_000L;
        ok(!Banco.vale(0, false, t) && !Banco.vale(0, true, t), "sem toque não é modo banco");
        ok(Banco.vale(t, true, t + 1000), "o serviço ainda está saindo"); ok(Banco.vale(t, false, t + 3_600_000L), "fica até ele religar");
        ok(!Banco.vale(t, true, t + 6000), "religou: acabou");
        String b = rd("src/br/com/corridacerta/Banco.java"), q = rd("src/br/com/corridacerta/Bloqueio.java"), x = rd("apktool/res/xml/copilot_service.xml");
        ok(b.contains("s.disableSelf()") && b.contains("Bloqueio.fecha(c)") && b.contains("Escuta.pausa()"), "desliga leitura, VPN e escuta de verdade");
        ok(q.contains("if (Banco.ativo(c)) return;") && q.indexOf("if (Banco.ativo(c)) return;") < q.indexOf("VEZ.compareAndSet(false, true)"), "não corta de novo no meio do banco");
        ok(!x.contains("isAccessibilityTool"), "não se declara ferramenta para deficiente");
        ok(rd("src/br/com/corridacerta/BubbleMenu.java").contains("\"Modo banco\"") && rd("src/br/com/corridacerta/Painel.java").contains("Banco.liga(this, \"painel\")"), "botão na bolinha e no app");
        ok(rd("java-classes.txt").contains("Banco"), "classe vai no APK");
        System.out.println("ok");
    }
}
