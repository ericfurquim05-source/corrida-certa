import br.com.corridacerta.*;
import java.util.*;
/** 5.261 (Eric, 29/12 05:56/05:58): "entre os piores escolher os melhores... dá pra botar menos pior". Das 6h às 20h, avenida (ou rua, nos menos violentos). Os piores continuam "não vai" a qualquer hora. */
public class MenosPior5261Test {
    static int n; static void ok(boolean b, String m) { n++; if (!b) throw new AssertionError(m); }
    static final List<RiscoMetro.Item> R = RiscoMetro.parse(RiscoMetro.DEFAULT);
    static LocalPoa.Local L(String s) { return LocalPoa.local(s, null); }
    static String uber(String b, String d, int h) { String t = "Comfort Exclusivo R$ 24,31 6 min • 2.0 km " + b + ", Porto Alegre ★ 4,95 (425) Verificado 12 minutos • 5.0 km " + d + ", Porto Alegre Aceitar"; LocalPoa.Local x = L(LocalPoa.pontas(t)[0]), y = LocalPoa.destinoDe(t);
        RiscoMetro.Alerta a = RiscoMetro.comRuas(RiscoMetro.alerta(t, LocalPoa.semMenos(R, h, x, y), true, h, true, 480), x, y, h, true); return a == null ? "" : (a.forte ? "!" : "") + a.motivo; }
    static AlertaApps.Cartao3 ind(String b, String d, int h) { return AlertaApps.cartao3(Arrays.asList("Pedido de viagem", "R$ 2,4/km ~5,0 km", "R$ 12", b, d, "Aceitar por R$ 12"), R, new ArrayList<>(), true, "porto alegre", h, false, false); }
    public static void main(String[] z) throws Exception {
        LocalPoa.load(new java.io.FileInputStream("apktool/assets/mapa_poa.tsv")); String M = " (menos pior: deixa e sai)", bom = "Rua Mostardeiro, 333, Rio Branco";
        // Uber de dia: avenida nos três da lista dos 10; avenida ou rua nos outros
        for (String s : new String[]{"Av. Bento Gonçalves, 2500, Partenon|Partenon", "Av. Assis Brasil, 7000, Sarandi|Sarandi", "Av. Diário de Notícias, 300, Cristal|Cristal", "Av. Nonoai, 800, Nonoai|Nonoai", "Av. Teresópolis, 3000, Teresópolis|Teresópolis", "Av. Professor Oscar Pereira, 3000, Glória|Glória"}) { String[] p = s.split("\\|");
            for (int h : new int[]{6, 13, 19}) { ok(uber(bom, p[0], h).equals("destino " + p[1] + M), p[0] + " " + h + "h: " + uber(bom, p[0], h)); ok(uber(p[0], bom, h).equals("busca " + p[1] + M), "busca " + uber(p[0], bom, h)); }
            for (int h : new int[]{5, 20, 23, 2}) ok(uber(bom, p[0], h).startsWith("!") && uber(p[0], bom, h).startsWith("!"), p[0] + " de noite é não vai: " + h); }
        // os piores: nunca, nem avenida
        for (String b : new String[]{"Mário Quintana", "Rubem Berta", "Restinga", "Lomba do Pinheiro", "Santa Rosa de Lima", "Passo das Pedras", "Santa Tereza", "Bom Jesus", "Farrapos", "Cascata", "Aparício Borges", "Vila São José", "Morro Santana", "Belém Velho", "Jardim Carvalho", "Vila Jardim", "Agronomia", "Jardim Leopoldina", "Costa e Silva", "Vila João Pessoa"}) for (int h : new int[]{8, 14, 19, 23}) ok(uber(bom, "Av. Qualquer Nova, 10, " + b, h).startsWith("!") && uber("Rua Qualquer Nova, 10, " + b, bom, h).startsWith("!"), b + " " + h);
        for (String c : new String[]{"Rua Americana, 10, Americana, Alvorada", "Rua X Y Z, 10, Santa Isabel, Viamão"}) ok(L(c).alerta(14), c);
        // rua de dentro, beco, acesso e endereço sem rua conhecida
        int av = 0, ru = 0, dentro = 0; for (String l : java.nio.file.Files.readAllLines(java.nio.file.Paths.get("apktool/assets/mapa_poa.tsv"))) { if (!l.startsWith("R\t")) continue; String nome = l.split("\t")[1]; for (String b : new String[]{"Partenon", "Sarandi", "Cristal", "Glória", "Nonoai", "Humaitá"}) { LocalPoa.Local x = L(nome + ", " + b + ", Porto Alegre"); if (!x.menosAgora(14)) continue; boolean tres = b.equals("Partenon") || b.equals("Sarandi") || b.equals("Cristal");
            ok(x.nome.equals(b) && x.nivel == LocalPoa.PERIGO && x.alerta(23), nome + " " + x.nome); if (nome.startsWith("av ") || nome.startsWith("estr")) av++; else { ru++; ok(!tres, "rua de dentro no " + b + ": " + nome); } ok(!nome.matches("(?:bc|beco|ac|acesso|psg|passagem|tv|trav|travessa|vl|vila|escadaria|servidao)\\b.*"), "beco: " + nome); } }
        ok(av > 30 && ru > 100, "avenidas " + av + ", ruas " + ru);
        ok(uber(bom, "Rua Qualquer Nova, 10, Partenon", 14).startsWith("!") && uber(bom, "Beco Qualquer Novo, 10, Glória", 14).startsWith("!"), "sem rua conhecida: não vai"); ok(uber(bom, "Av. Bento Gonçalves, 2500, Acesso 3, Partenon", 14).startsWith("!"), "acesso dentro da avenida");
        // uma ponta menos pior e a outra ruim: manda a ruim
        ok(uber("Av. Bento Gonçalves, 2500, Partenon", "Rua Qualquer Nova, 10, Bom Jesus", 14).startsWith("!"), "Bom Jesus ganha"); ok(uber("Av. Bento Gonçalves, 2500, Partenon", "Beco Qualquer Novo, 9, Partenon", 14).startsWith("!destino Partenon"), "mesmo bairro, beco: " + uber("Av. Bento Gonçalves, 2500, Partenon", "Beco Qualquer Novo, 9, Partenon", 14));
        // voz
        RiscoMetro.Alerta a = RiscoMetro.comRuas(null, L(bom + ", Porto Alegre"), L("Av. Bento Gonçalves, 2500, Partenon, Porto Alegre"), 14, true); ok(UberReader.deDia(a).equals("Menos pior: destino Partenon. Deixa e sai. Paga pouco"), UberReader.deDia(a));
        a = RiscoMetro.comRuas(new RiscoMetro.Alerta("passageiro com nota 4,55", true, false), L(bom + ", Porto Alegre"), L("Av. Bento Gonçalves, 2500, Partenon, Porto Alegre"), 14, true); ok(a.forte && !a.lugar && a.motivo.contains("nota 4,55") && a.motivo.contains("menos pior"), a.motivo);
        // inDrive: cartão amarelo, sem Pular de dia; roxo de noite
        AlertaApps.Cartao3 c = ind("Rua Mostardeiro, 333 (Rio Branco)", "Av. Bento Gonçalves, 2500 (Partenon)", 14); ok(c.cor == AlertaApps.AMARELO && c.cabeca.equals("MENOS PIOR, DEIXA E SAI: PARTENON") && c.aviso == null, c.cabeca); ok(ind("Av. Bento Gonçalves, 2500 (Partenon)", "Rua Mostardeiro, 333 (Rio Branco)", 14).cabeca.equals("MENOS PIOR, DEIXA E SAI: BUSCA PARTENON"), "busca");
        c = ind("Rua Mostardeiro, 333 (Rio Branco)", "Av. Bento Gonçalves, 2500 (Partenon)", 22); ok(c.cor == AlertaApps.ROXO && c.aviso.pular, "de noite pula"); c = ind("Av. Bento Gonçalves, 2500 (Partenon)", "Rua Carumbé 337 (Bom Jesus)", 14); ok(c.cor == AlertaApps.ROXO && c.aviso.pular, "Bom Jesus pula de dia");
        // 99: avisa, mas o automático não aceita sozinho
        String t = "pgto. no app r$19,40 2 min (499 m) rua mostardeiro, 333, rio branco 9 min (5,8 km) av. bento goncalves, 2500, partenon aceitar"; AlertaApps.Oferta o = AlertaApps.ofertas(Arrays.asList(t)).get(0); ok("99, menos pior: destino Partenon. Deixa e sai".equals(AlertaApps.bom99(o, R, null, 14, false)), AlertaApps.bom99(o, R, null, 14, false) + ""); ok(!AlertaApps.motivos99(t, R, null, 14).isEmpty(), "automático não aceita"); ok(AlertaApps.avalia(o, R, true, null, 22, false) != null, "99 de noite alerta");
        ok(L("PUCRS, Partenon, Porto Alegre").nivel == LocalPoa.DIA, "PUCRS");
        System.out.println("ok 5.261: " + n + " • avenidas " + av + ", ruas " + ru);
    }
}
