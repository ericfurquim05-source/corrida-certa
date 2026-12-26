import br.com.corridacerta.*; import java.nio.file.*;
/** 5.242 (Eric, 26/12 17:03): oferta boa da Rota não pode sumir porque a negociação não leu as distâncias. */
public class Trava5242Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        ok(!RotaNegociaPolicy.trava(0, false), "sem botão no texto: segue e lê pela imagem");
        ok(!RotaNegociaPolicy.trava(1, true), "tem valor e R$/km: a régua decide");
        ok(RotaNegociaPolicy.trava(1, false), "sem R$/km não aceita no escuro"); ok(RotaNegociaPolicy.trava(2, true), "dois botões: não arrisca");
        long r = Negocia99.reguaCents; try { Negocia99.reguaCents = 200; ok(Negocia99.reguaOk(3200, 32 / 2.32) && !Negocia99.reguaOk(3200, 32 / 1.9), "R$32 a R$2,32 passa na régua de R$2,00"); } finally { Negocia99.reguaCents = r; }
        String n = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/RotaNegociator.java")), "UTF-8");
        ok(n.contains("blocked=RotaNegociaPolicy.trava("), "negociador usa a regra nova");
        System.out.println("ok 5.242");
    }
}
