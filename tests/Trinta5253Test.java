import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.253 (Eric, 28/12 18:01): aviso de passageiro só abaixo de 30 corridas, e quantidade de corrida nunca recusa. */
public class Trinta5253Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        List<RiscoMetro.Item> R = RiscoMetro.parse(RiscoMetro.DEFAULT), B = RiscoMetro.parse(BairroBom.DEFAULT); LocalPoa.load(new java.io.FileInputStream("apktool/assets/mapa_poa.tsv"));
        for (int v : new int[]{1, 5, 20, 29, 30, 31, 45, 200}) { boolean avisa = v < 30;
            ok((RiscoMetro.passageiro("UberX R$ 20,00 ★ 4,95 (" + v + ") Verificado", 480) != null) == avisa, "Uber " + v); ok((AlertaApps.passageiro99("4,95 • " + v + " corridas", 480) != null) == avisa, "99 " + v);
            AlertaApps.Cartao3 c = AlertaApps.cartao3(Arrays.asList("Pedido de viagem", "4.96", "(" + v + ")", "R$ 2,1/km", "R$ 17", "Rua Anita Garibaldi 2099 (Mont'Serrat)", "Rua Padre Chagas, 300 (Moinhos de Vento)", "Aceitar por R$ 17", "Pular"), R, B, true, "porto alegre", 17, false, true);
            ok(c.cor == (avisa ? AlertaApps.AMARELO : AlertaApps.VERDE) && (c.aviso != null) == avisa, "inDrive " + v + ": " + c.cabeca); ok(c.aviso == null || !c.aviso.lugar && !c.aviso.pular, "nunca pula pela quantidade: " + v); }
        ok(!UberReader.temCartao("Preferências | Black | UberX | Aceitar dinheiro | Redefinir") && UberReader.temCartao("2 Black | R$ 14,39 | Aceitar"), "tela de preferências não é oferta");
        String s = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/AlertaApps.java")), "UTF-8"); ok(s.contains("a != null && a.lugar && a.pular && !imagem"), "Pular exige lugar perigoso");
        System.out.println("ok 5.253");
    }
}
