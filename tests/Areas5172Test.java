import br.com.corridacerta.*;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

/** 5.172 (Eric, 10/12 00:07, vídeo das áreas da Gentilly): áreas no mapa pelo destino. Verde = regra da volta (R$1,60/km); rosa = local da lista (R$2,80/km). */
public class Areas5172Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String read(String p) throws Exception { return new String(Files.readAllBytes(Paths.get(p)), "UTF-8"); }
    static String sq(String t, String n, double la, double lo, double r) { return "{\"t\":\"" + t + "\",\"n\":\"" + n + "\",\"p\":[[" + (la - r) + "," + (lo - r) + "],[" + (la - r) + "," + (lo + r) + "],[" + (la + r) + "," + (lo + r) + "],[" + (la + r) + "," + (lo - r) + "]]}"; }
    public static void main(String[] a) throws Exception {
        // geometria
        double[][] tri = {{0, 0}, {0, 10}, {10, 0}};
        ok(Areas.inside(tri, 2, 2) && !Areas.inside(tri, 8, 8) && !Areas.inside(tri, -1, 2), "ponto dentro/fora");
        List<Areas.Area> as = Areas.parse("[" + sq("verde", "Centro", -29.47, -51.96, 0.01) + "," + sq("rosa", "Vila", -29.47, -51.96, 0.003) + "]");
        ok(as.size() == 2 && Areas.summary(as).equals("1 verde e 1 rosa"), "lê as áreas: " + Areas.summary(as));
        ok(Areas.at(as, -29.47, -51.96).name.equals("Vila"), "rosa por cima da verde: vale a rosa");
        ok(Areas.at(as, -29.478, -51.952).name.equals("Centro"), "só na verde: verde");
        ok(Areas.at(as, -29.40, -51.90) == null, "fora de tudo");
        ok(Areas.parse("lixo").isEmpty() && Areas.parse("[{\"t\":\"rosa\",\"p\":[[1,1],[2,2]]}]").isEmpty(), "json ruim ou área com 2 pontos não vale");

        // com o mapa de ruas: o destino da corrida cai na área
        try (FileInputStream in = new FileInputStream("apktool/assets/mapa_vale.tsv")) { Mapa.load(in); }
        String ride = "Negocia • Dinheiro \n R$14,00 \n 4 min (1,2 km) \n Rua Bento Gonçalves, 100 - Centro, Lajeado \n 8 min (4,3 km) \n Rua Júlio de Castilhos, 200 - Centro, Lajeado \n Aceitar por R$14,00";
        double[] p = Areas.destPoint(ride);
        ok(p != null, "achou o destino no mapa de ruas");
        Areas.sim = Areas.parse("[" + sq("verde", "Meu centro", p[0], p[1], 0.004) + "]");
        ok("área verde: Meu centro".equals(Areas.greenReason(ride)) && Areas.pinkReason(ride) == null, "destino na verde");
        VoltaCentro.simDefaults = true;
        String v = VoltaCentro.applies(null, ride); ok(v != null && (v.contains("área verde") || v.contains("volta")), "verde entra na regra da volta: " + v);
        Areas.sim = Areas.parse("[" + sq("rosa", "Evitar", p[0], p[1], 0.004) + "]");
        ok("Área rosa: Evitar".equals(Areas.pinkReason(ride)) && Areas.greenReason(ride) == null, "destino na rosa");
        Alertas.sim280 = true; String br = Alertas.blockReason(ride); ok(br != null && br.contains("Área rosa: Evitar"), "rosa vira local da lista (R$2,80/km): " + br);
        Areas.sim = Areas.parse("[" + sq("rosa", "Longe", p[0] + 0.05, p[1] + 0.05, 0.004) + "]");
        ok(Areas.pinkReason(ride) == null, "rosa em outro lugar não pega");
        Areas.sim = null;

        String s = read("src/br/com/corridacerta/Areas.java");
        ok(s.contains("leaflet/1.9.4") && s.contains("Desenhar verde") && s.contains("Desenhar rosa") && s.contains("Apagar uma") && s.contains("Limpar tudo"), "tela de desenhar");
        ok(s.contains("onclick=function(){try{Android.save") && s.indexOf("getElementById('ok').onclick") < s.indexOf("if(!window.L)"), "Pronto funciona mesmo sem internet pro mapa");
        ok(read("src/br/com/corridacerta/Painel.java").contains("Areas.open(this, this::render)"), "botão no Início");
        ok(read("java-classes.txt").contains("\nAreas"), "Areas no APK");
        System.out.println("ok 5.172 áreas no mapa (verde e rosa, pelo destino)");
    }
}
