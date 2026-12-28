import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.255 (Eric, 28/12 20:40, dirigindo com o mapa na frente: Black "Partenon pra Agronomia" e "Jardim Carvalho pra Agronomia" sem alerta). Cartões montados no formato dos lidos antes; o de hoje não foi guardado. */
public class PorCimaMapa5255Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static List<RiscoMetro.Item> R = RiscoMetro.parse(RiscoMetro.DEFAULT), B = RiscoMetro.parse(BairroBom.DEFAULT);
    static String[] MAPA = {"Vire à direita", "Rua João Berutti", "200 m", "Moinhos de Vento", "R. Gen. Francisco de Paula Cidade", "12 min", "4,2 km • 20:52", "Restinga"};
    static Object[] tela(String cat, String botao, boolean marca, String busca, String dest) {
        List<String> r = new ArrayList<>(Arrays.asList(MAPA)); List<int[]> b = new ArrayList<>(); for (int i = 0; i < r.size(); i++) b.add(new int[]{40, 100 + 90 * i, 900, 140 + 90 * i});
        List<String> c = new ArrayList<>(Arrays.asList(cat, "R$ 21,30", marca ? "Est. de R$2,60/km" : "4,96 (853)", "4 min • 1.3 km")); c.addAll(Arrays.asList(busca.split("\\|"))); if (marca) c.add("Verificado"); c.add("14 minutos • 6.7 km"); c.addAll(Arrays.asList(dest.split("\\|"))); c.add(botao);
        for (int i = 0; i < c.size(); i++) { r.add(c.get(i)); b.add(new int[]{40, 1000 + 70 * i, 900, 1045 + 70 * i}); } return new Object[]{r, b}; }
    static String so(Object[] t, boolean exige) { List<String> r = (List<String>) t[0]; List<Integer> q = UberReader.soCartao(r, (List<int[]>) t[1], exige); if (q == null) return null; StringBuilder s = new StringBuilder(); for (int i : q) s.append(r.get(i)).append('\n'); return s.toString(); }
    static RiscoMetro.Alerta al(String txt, int h) { String t = Receipt99.normalized(txt).replace('\n', ' '); String[] p = LocalPoa.pontas(t); return RiscoMetro.comRuas(RiscoMetro.alerta(t, R, true, h, true, 480), p[0].isEmpty() ? null : LocalPoa.local(p[0], null), LocalPoa.local(p[1], null), h, true); }
    public static void main(String[] a) throws Exception {
        LocalPoa.load(new java.io.FileInputStream("apktool/assets/mapa_poa.tsv")); int n = 0;
        for (String cat : new String[]{"2 Black", "Black", "Comfort", "2 Comfort Exclusivo", "UberX", "Uber X", "UberX Priority", "UberX • Exclusivo", "Uber Black", "Priority", "UberX Electric"}) for (String bt : new String[]{"Aceitar", "Aceitar X", "Tenho interesse"}) for (boolean m : new boolean[]{true, false}) {
            for (String[] q : new String[][]{{"Av. Bento Gonçalves, 4000, Partenon,|Porto Alegre", "Rua X, 10, Agronomia,|Porto Alegre"}, {"Av. Ipiranga, 8000, Jardim Carvalho,|Porto Alegre", "Rua X, 10, Agronomia,|Porto Alegre"}, {"Shopping Bourbon, Passo d'Areia,|Porto Alegre", "Rua Y, 5, Bom Jesus,|Porto Alegre"}, {"Shopping Iguatemi, Porto Alegre", "Rua Z, 7, Intersul,|Alvorada"}}) {
                Object[] t = tela(cat, bt, m, q[0], q[1]); ok(UberReader.pista((List<String>) t[0]), "pista " + cat + " " + bt); String c = so(t, false); ok(c != null && !c.contains("Restinga") && !c.contains("Vire"), "cartão por cima do mapa: " + cat + " / " + bt + " / " + m + ": " + c);
                double[] f = UberReader.parse(Arrays.asList(c.split("\n"))); ok(f != null && f[0] == 21.30 && f[1] == 1.3 && f[2] == 6.7, "preço e km: " + Arrays.toString(f)); RiscoMetro.Alerta x = al(c, 20); ok(x != null && x.forte && x.lugar && x.motivo.contains("destino"), "alerta: " + q[1] + " -> " + (x == null ? "nada" : x.motivo)); n++; }
            String c = so(tela(cat, bt, m, "Rua Mostardeiro, 333, Rio Branco,|Porto Alegre", "Rua Padre Chagas, 300, Moinhos de Vento,|Porto Alegre"), false); ok(al(c, 20) == null, "bom à noite não alerta"); String nm = BairroBom.comRua(BairroBom.nome(c, B), c); ok("Moinhos de Vento".equals(nm) && "Destino bom: Moinhos de Vento. Paga pouco".equals(BairroBom.mesmoBarata(nm, null)), "diz que é bom: " + nm); }
        // mapa, conversa, inDrive e 99 sozinhos não são Uber
        List<int[]> mb = new ArrayList<>(); for (int i = 0; i < 12; i++) mb.add(new int[]{40, 100 * i, 900, 100 * i + 40}); ok(UberReader.soCartao(Arrays.asList(MAPA), mb, false) == null && !UberReader.pista(Arrays.asList(MAPA)), "mapa");
        ok(UberReader.soCartao(Arrays.asList("vamos ligar o Comfort", "R$ 20", "3 km", "tem que aceitar"), mb, false) == null, "conversa"); ok(UberReader.soCartao(Arrays.asList("Pedido de viagem", "R$ 8", "5 km", "Aceitar por R$ 8"), mb, false) == null, "inDrive"); ok(UberReader.soCartao(Arrays.asList("Comfort", "R$ 8,00", "(6 min 2,8 km)", "Aceitar"), mb, true) == null, "99 com exigência de marca");
        // rua ruim com bairro bom escrito
        String p = "Black R$ 20,00 3 min (0.8 km) Rua Padre Chagas, 300, Moinhos de Vento, Porto Alegre 9 min (3.0 km) Av. Protásio Alves, 5451, Petrópolis, Porto Alegre Aceitar"; ok(BairroBom.comRua(BairroBom.nome(p, B), p) == null, "5451 não é bom");
        ok(BairroBom.comRua("Americano", "UberX R$ 12,00 3 min (0.8 km) R. A, Centro, Lajeado 9 min (3.0 km) R. B, 5 - Americano, Lajeado Aceitar").equals("Americano"), "Lajeado continua");
        String u = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/UberReader.java")), "UTF-8"); ok(!u.contains("vigia(s) && coberto(s)") && !u.contains("!Uber.inRide(now) && vigia"), "procura com qualquer app na frente");
        System.out.println("ok 5.255: " + n + " ofertas por cima do mapa");
    }
}
