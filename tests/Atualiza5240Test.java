import br.com.corridacerta.*; import java.nio.file.*;
/** 5.240 (Eric, 25/12 15:32): o botão de atualizar mostra cada passo, não fica preso e tem saída pelo navegador. */
public class Atualiza5240Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        ok(!Updater.preso(1000, 30_000) && Updater.preso(1000, 62_000), "1 min parado solta o botão");
        ok(Updater.progresso(12 * 1048576L, 48 * 1048576L).equals("Baixando 12 de 48 MB (25%)") && Updater.progresso(5 * 1048576L, -1).equals("Baixando 5 MB"), "mostra a %");
        ok(Updater.motivo(2, null).contains("Bloqueador automático") && Updater.motivo(3, "").contains("cancelada") && Updater.motivo(5, "x").contains("assinatura") && Updater.motivo(1, "abc").contains("abc"), "diz o motivo");
        ok(Updater.allowed(Updater.LINK), "link do navegador é o do projeto dele");
        String u = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Updater.java")), "UTF-8"), p = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Painel.java")), "UTF-8");
        ok(p.contains("else Updater.procurar(this);") && u.contains("abandonSession") && u.contains("Baixar pelo navegador"), "botão sempre responde");
        System.out.println("ok 5.240");
    }
}
