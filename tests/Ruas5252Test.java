import br.com.corridacerta.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
/** 5.252 (Eric, 28/12 16:38: parou na Vila Farrapos sem alerta; "pega todas as ruas... pra esse tipo de erro não acontecer"). */
public class Ruas5252Test {
    static int n = 0; static void ok(boolean b, String m) { n++; if (!b) throw new AssertionError(m); }
    static final List<RiscoMetro.Item> R = RiscoMetro.parse(RiscoMetro.DEFAULT), B = RiscoMetro.parse(BairroBom.DEFAULT);
    static int nv(String e) { return LocalPoa.local(e, null).nivel; }
    static AlertaApps.Cartao3 ind(String a, String b, int h) { return AlertaApps.cartao3(Arrays.asList("Pedido de viagem", "Fulana", "4.96", "(172)", "R$ 2,1/km", "~603 m", "R$ 17", a, b, "Aceitar por R$ 17", "Pular"), R, B, true, "porto alegre", h, false, true); }
    static RiscoMetro.Alerta uber(String busca, String dest, int h, boolean firme) { String t = Receipt99.normalized("2 Black Exclusivo\nR$ 30,00\n4 min 1.3 km\n★ 4,96 (853)\n" + busca + "\nVerificado\n12 minutos 4.7 km\n" + dest + "\nAceitar").replace('\n', ' ');
        String[] p = LocalPoa.pontas(t); return RiscoMetro.comRuas(RiscoMetro.alerta(t, R, true, h, true, 480), p[0].isEmpty() ? null : LocalPoa.local(p[0], null), LocalPoa.local(p[1], null), h, firme); }
    public static void main(String[] x) throws Exception {
        ok(LocalPoa.local("R. Adelino Machado de Souza, 136 (Farrapos, Porto Alegre - RS)", null).nivel == LocalPoa.PERIGO, "Farrapos sem o mapa de ruas (só pelo bairro)");
        LocalPoa.load(new FileInputStream("apktool/assets/mapa_poa.tsv")); ok(LocalPoa.ruas() > 9900, "ruas: " + LocalPoa.ruas());
        // a corrida de hoje, 16:20 → 16:35, de dia, com e sem o bairro escrito
        for (String e : new String[]{"R. Adelino Machado de Souza, 136 (Farrapos)", "R. Adelino Machado de Souza, 136 (Farrapos, Porto Alegre - RS)", "Rua Adelino Machado de Souza 136 (Porto Alegre - RS)"}) { AlertaApps.Cartao3 c = ind("Avenida Cristóvão Colombo, 1980 (Floresta, Porto Alegre - RS)", e, 16);
            ok(c.cor == AlertaApps.ROXO && c.aviso.pular && c.aviso.frase.equals("destino Farrapos"), "corrida de hoje: " + c.cabeca); }
        RiscoMetro.Alerta u = uber("Avenida Cristóvão Colombo, 1980, Floresta, Porto Alegre", "R. Adelino Machado de Souza, 136, Farrapos, Porto Alegre", 16, false); ok(u.forte && u.lugar && u.motivo.equals("destino Farrapos") && UberReader.titulo(false, true, false, u).startsWith("⚠ PERIGO"), "a mesma no Uber: " + u.motivo);
        // cada um dos 94 bairros oficiais tem nível, e cada uma das ruas cai num bairro com nível
        Map<Integer, String> bs = new HashMap<>(); int rr = 0, per = 0, calada = 0; Set<String> bons = new HashSet<>();
        for (String l : Files.readAllLines(Paths.get("apktool/assets/mapa_poa.tsv"))) { String[] f = l.split("\t");
            if (f[0].equals("B")) { bs.put(Integer.parseInt(f[1]), f[2]); LocalPoa.Local a = LocalPoa.local("Rua Que Nao Existe Nunca Xyz, 10, " + f[2] + ", Porto Alegre", null); ok(a.nivel != LocalPoa.NAO_SEI && a.nivel != LocalPoa.FORA, "bairro sem classificação: " + f[2]); if (a.nivel == LocalPoa.BOM) bons.add(f[2]); }
            else if (f[0].equals("R")) { rr++; int e = f[1].indexOf(' '); String tipo = f[1].substring(0, e); if (!tipo.matches("r|av|bc|ac|trav|pca|estr|al|lg|psg")) continue; if (tipo.equals("trav")) tipo = "travessa"; String nome = f[1].substring(e + 1); if (nome.matches(".*\\d.*") || nome.length() < 4) continue;
                for (String s : f[2].split(";")) { String[] v = s.split(","); int lo = Integer.parseInt(v[0]), hi = Integer.parseInt(v[1]); String b = bs.get(Integer.parseInt(v[2])); LocalPoa.Local a = LocalPoa.local(tipo + " " + nome + (lo > 0 ? ", " + (lo + hi) / 2 : "") + ", Porto Alegre", null);
                    boolean ruim = !bons.contains(b) && LocalPoa.local("Rua Que Nao Existe Nunca Xyz, 1, " + b + ", Porto Alegre", null).nivel == LocalPoa.PERIGO; if (!ruim) continue; per++; if (a.nivel < LocalPoa.NAO_SEI) { calada++; if (calada < 45) System.out.println("calada: " + tipo + " " + nome + " " + lo + "-" + hi + " = " + b + ", achou " + a.nome); } } } }
        ok(bs.size() == 94 && bons.size() == 23, "94 bairros, 23 bons (5.260): " + bs.size() + " " + bons); System.out.println(rr + " ruas, " + per + " trechos em bairro perigoso, " + calada + " calados"); ok(calada * 1000L < per * 5L, "trecho perigoso calado: " + calada + " de " + per);
        // avenida comprida: vale o trecho do número
        ok(nv("Av. Protásio Alves, 2600, Petrópolis, Porto Alegre") == LocalPoa.BOM && nv("avenida protasio alves 5451 (petropolis)") == LocalPoa.PERIGO && nv("Av. Protásio Alves, Porto Alegre") == LocalPoa.PERIGO, "Protásio: 2600 bom, 5451 é Vila Jardim, sem número vale o pior");
        // dúvida nunca fica calada
        ok(ind("Rua Padre Chagas, 300 (Moinhos de Vento)", "Rua Inventada do Zé, 33 (Porto Alegre - RS)", 14).cor == AlertaApps.ROXO && !ind("Rua Padre Chagas, 300 (Moinhos de Vento)", "Rua Inventada do Zé, 33 (Porto Alegre - RS)", 14).aviso.pular, "rua desconhecida: alerta, sem pular");
        u = uber("Rua Padre Chagas, 300, Moinhos de Vento, Porto Alegre", "Rua Inventada do Zé, 33, Porto Alegre", 14, false); ok(u != null && u.duvida && !UberReader.titulo(false, true, false, u).contains("aceita"), "Uber, dúvida na 1ª foto: não diz aceita"); ok(uber("Rua Padre Chagas, 300, Moinhos de Vento, Porto Alegre", "Rua Inventada do Zé, 33, Porto Alegre", 14, true).forte, "continuou sem reconhecer: alerta");
        // cidades vizinhas: qualquer lugar alerta de dia, e não pula sozinho
        for (String c : new String[]{"Alvorada", "Viamão", "Canoas", "Gravataí", "Cachoeirinha", "Esteio", "Sapucaia do Sul", "São Leopoldo", "Novo Hamburgo", "Guaíba", "Eldorado do Sul", "Nova Santa Rita"}) { AlertaApps.Cartao3 k = ind("Rua Padre Chagas, 300 (Moinhos de Vento)", "Rua Sem Nome, 5 (Bairro Qualquer, " + c + " - RS)", 14); ok(k.cor == AlertaApps.ROXO && !k.aviso.pular, c + ": " + k.cabeca); u = uber("Rua Padre Chagas, 300, Moinhos de Vento, Porto Alegre", "Rua Sem Nome, 5, Bairro Qualquer, " + c, 14, false); ok(u != null && u.forte && u.lugar, "Uber pra " + c); }
        // bom continua bom, e à noite só os bons ficam calados
        ok(ind("Rua Mostardeiro, 333 (Rio Branco)", "Rua Padre Chagas, 300 (Moinhos de Vento, Porto Alegre - RS)", 23).cor == AlertaApps.VERDE && uber("Rua Mostardeiro, 333, Rio Branco, Porto Alegre", "Rua Padre Chagas, 300, Moinhos de Vento, Porto Alegre", 23, true) == null, "Moinhos à noite: verde");
        ok(ind("Rua Mostardeiro, 333 (Rio Branco)", "Av. Cristóvão Colombo, 1200 (Floresta)", 14).cor == AlertaApps.AMARELO && ind("Rua Mostardeiro, 333 (Rio Branco)", "Av. Cristóvão Colombo, 1200 (Floresta)", 21).cor == AlertaApps.ROXO, "Floresta: só de dia");
        ok(ind("Rua Mostardeiro, 333 (Rio Branco)", "Rua X, 10 (Centro, Lajeado - RS)", 14).cor == AlertaApps.CINZA, "Lajeado está fora do mapa");
        ok(LocalPoa.local("Rua X, 10 (Florestal)", "").nivel == LocalPoa.FORA, "GPS em Lajeado não vira Porto Alegre");
        System.out.println("ok 5.252: " + n + " conferências");
    }
}
