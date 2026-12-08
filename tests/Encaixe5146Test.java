import br.com.corridacerta.*;
import java.io.FileInputStream;
import java.nio.file.*;
import java.util.*;

/** 5.146 (Eric, 08/12 17:20): "quero que tenha o mapa de Arroio do Meio, Estrela e Lajeado para que o encaixe entre apps funcione".
 *  Mapa offline do Vale (OpenStreetMap) no app; encaixe entre apps só chegando no destino da corrida atual (até 1,5 km, GPS)
 *  e com a busca da oferta curta (até 2 km). Fora disso continua uma corrida por vez. */
public class Encaixe5146Test {
    static double km(double[] a, double[] b) { return Geo.distKm(a[0], a[1], b[0], b[1]); }
    static double[] p(String addr, String city) { double[] r = Mapa.point(addr, city); if (r == null) throw new AssertionError("mapa não achou: " + addr); return r; }
    public static void main(String[] a) throws Exception {
        try (FileInputStream in = new FileInputStream("apktool/assets/mapa_vale.tsv")) { Mapa.load(in); }
        if (Mapa.streetCount() < 1500) throw new AssertionError("mapa com poucas ruas: " + Mapa.streetCount());
        double[] laj = {-29.4669, -51.9614}, est = {-29.5017, -51.9606}, adm = {-29.3986, -51.9447}; // centros (aprox.)

        // 1) endereços reais das ofertas caem na cidade certa
        String[][] casos = {
            {"R. Isidoro Schun, 169 - Centro, Estrela", "est"},
            {"rua carlos von kozeritz, 79, centro estrela", "est"},
            {"Rua Júlio de Castilhos, 300 - Centro, Estrela", "est"},
            {"R. Tiradentes, 382 - Centro, Estrela", "est"},
            {"Av. Benjamin Constant, 1000 - Centro, Lajeado", "laj"},
            {"R. Júlio de Castilhos, 500 - Centro, Lajeado", "laj"},
            {"Rua Bento Rosa, 100 - Hidráulica, Lajeado", "laj"},
            {"R. Antônio Firnkes, 509 - Centro, Lajeado", "laj"},
            {"Rua Visconde do Rio Branco, 200 - Centro, Arroio do Meio", "adm"},
        };
        for (String[] c : casos) {
            double[] r = p(c[0], "Lajeado"); double[] ref = c[1].equals("est") ? est : c[1].equals("adm") ? adm : laj;
            if (km(r, ref) > 6) throw new AssertionError(c[0] + ": caiu a " + km(r, ref) + " km do centro esperado");
            if (r[2] > 3) throw new AssertionError(c[0] + ": impreciso demais (" + r[2] + " km)");
        }
        // mesma rua em duas cidades: a cidade dita no endereço decide
        double[] jcL = p("R. Júlio de Castilhos, 500 - Centro, Lajeado", null), jcE = p("Rua Júlio de Castilhos, 300 - Centro, Estrela", null);
        if (km(jcL, jcE) < 2) throw new AssertionError("Júlio de Castilhos de Lajeado e de Estrela no mesmo lugar");
        // sem cidade no endereço (99): vale a cidade de agora
        double[] sc = p("rua parana, 1279, sao cristovao", "Lajeado"); if (km(sc, laj) > 6) throw new AssertionError("São Cristóvão é em Lajeado");
        if (Mapa.point("Rua Que Não Existe Nunca, 10 - Bairro Inventado", "Lajeado") != null) throw new AssertionError("endereço inventado não pode virar ponto");

        // 2) destino da corrida da 99 no texto da imagem: o embarque é o que estava perto do carro, o destino é o outro
        String ocr = "negocia r$11,55 r$1,40/km 3 min (1,2 km) 12 min (7,1 km) x nao afeta a ta rua tiradentes, 300, centro estrela rua bento rosa, 100, hidraulica aceitar por r$11,55 r$12,13";
        List<String> ad = Mapa.addresses(ocr);
        if (ad.size() < 2) throw new AssertionError("endereços da 99: " + ad);
        List<double[]> pts = new ArrayList<>(); for (String s : ad) { double[] r = Mapa.point(s, "Lajeado"); if (r != null) pts.add(r); }
        double[] hid = p("Rua Bento Rosa, 100 - Hidráulica, Lajeado", null), tir = p("R. Tiradentes, 382 - Centro, Estrela", null);
        double[] car = {hid[0] + 0.008, hid[1]}; // ~0,9 km do embarque
        double[] d = Geo.pickDest(pts, car[0], car[1], 1.2);
        if (d == null || km(d, tir) > 1.5) throw new AssertionError("destino da 99 tinha que ser Estrela: " + Arrays.toString(d) + " " + ad);
        if (Geo.pickDest(pts, -29.60, -52.20, 1.2) != null) throw new AssertionError("carro longe dos dois endereços: não sabe qual é o destino");
        if (Geo.pickDest(pts.subList(0, 1), car[0], car[1], 1.2) != null) throw new AssertionError("um endereço só: não sabe");

        // 3) a regra do encaixe
        long now = 1_800_000_000_000L, m = 60_000L; String[] w = {""};
        double[] dest = tir;
        if (Geo.encaixeRule(false, dest, true, dest[0], dest[1], now - 10 * m, now, 0.8, w) != Geo.BLOCK) throw new AssertionError("desligado");
        if (Geo.encaixeRule(true, dest, true, dest[0] + 0.005, dest[1], now - 10 * m, now, 0.8, w) != Geo.ALLOW) throw new AssertionError("chegando (0,6 km) e busca 0,8 km: encaixa: " + w[0]);
        if (Geo.encaixeRule(true, dest, true, dest[0] + 0.03, dest[1], now - 10 * m, now, 0.8, w) != Geo.BLOCK || !w[0].startsWith("faltam")) throw new AssertionError("a 3,3 km do destino: não: " + w[0]);
        if (Geo.encaixeRule(true, dest, true, dest[0], dest[1], now - 10 * m, now, 2.6, w) != Geo.BLOCK) throw new AssertionError("busca de 2,6 km: não");
        if (Geo.encaixeRule(true, dest, true, dest[0], dest[1], now - 2 * m, now, 0.5, w) != Geo.BLOCK) throw new AssertionError("corrida começou há 2 min: não (pode estar indo buscar o passageiro)");
        if (Geo.encaixeRule(true, dest, false, Double.NaN, Double.NaN, now - 10 * m, now, 0.5, w) != Geo.BLOCK) throw new AssertionError("sem GPS: não");
        if (Geo.encaixeRule(true, new double[0], true, dest[0], dest[1], now - 10 * m, now, 0.5, w) != Geo.BLOCK) throw new AssertionError("destino não achado: não");
        if (Geo.encaixeRule(true, null, true, dest[0], dest[1], now - 10 * m, now, 0.5, w) != Geo.WAIT) throw new AssertionError("procurando: espera");
        if (Geo.encaixeRule(true, dest, true, dest[0], dest[1], 0, now, 0.5, w) != Geo.BLOCK) throw new AssertionError("sem corrida confirmada (só toque/pedido): não");

        // 4) ligado nos dois apps; aviso de "duas corridas" não toca no encaixe
        String n99 = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Negocia99.java")), "UTF-8");
        if (!n99.contains("putBoolean(\"encaixe_apps_on\", true).putBoolean(\"n99_v5146\", true)")) throw new AssertionError("encaixe ligado (5.146)");
        if (!n99.contains("Geo.encaixeRule(true, rs > 0 ? Geo.destRota(s, cur)")) throw new AssertionError("99 durante corrida do Rota usa o encaixe");
        String ac = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Rota77Acceptor.java")), "UTF-8");
        if (!ac.contains("Geo.encaixeRule(true,Geo.dest99(")) throw new AssertionError("Rota durante corrida da 99 usa o encaixe");
        if (ac.split("busy99\\(\\)&&!Busy.encaixeNow").length != 3) throw new AssertionError("travas finais do Rota deixam passar o encaixe");
        String jc = new String(Files.readAllBytes(Paths.get("java-classes.txt")), "UTF-8");
        if (!jc.contains("\nMapa")) throw new AssertionError("Mapa no APK");
        Busy.encaixe(now); if (Busy.conflict(now + 60_000L)) throw new AssertionError("encaixe não é conflito");
        System.out.println("ok 5.146 mapa do Vale (" + Mapa.streetCount() + " ruas) e encaixe entre apps chegando no destino");
    }
}
