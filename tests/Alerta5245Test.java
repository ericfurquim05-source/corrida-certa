import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.245 (Eric, 27/12 11:07: "a gente tá falando da minha segurança pessoal... testa até tu ter 100% de certeza"): todos os bairros da lista, na busca e no destino, em vários jeitos
 *  de o cartão ser lido, passando pelo mesmo caminho da oferta de verdade (linhas → preço/km → texto → alerta → voz e cartão). */
public class Alerta5245Test {
    static int n = 0; static final List<String> CID = Arrays.asList("alvorada", "viamao", "gravatai", "canoas", "esteio", "sapucaia", "cachoeirinha", "guaiba", "eldorado do sul", "nova santa rita", "sao leopoldo", "novo hamburgo");
    static void ok(boolean b, String m) { n++; if (!b) throw new AssertionError(m); }
    static final List<RiscoMetro.Item> R = RiscoMetro.parse(RiscoMetro.DEFAULT), B = RiscoMetro.parse(BairroBom.DEFAULT);
    static String nome(RiscoMetro.Item i) { return i.nome.replaceAll("\\s*@.*", ""); }
    static String cidade(RiscoMetro.Item i) { return i.cidade == null ? "Porto Alegre" : i.cidade.equals("sapucaia") ? "Sapucaia do Sul" : i.cidade; }
    /** O mesmo tratamento do app para o texto lido. */
    static String texto(String linhas) { return Receipt99.normalized(linhas).replace('\n', ' '); }
    static String[] formatos(String busca, String dest) {
        return new String[]{
            "2 Black Exclusivo\nR$ 30,00\nEst. de R$2,60/km\n4 min 1.3 km\n* 4,95 (640)\n" + busca + "\nVerificado\n15 minutos• 6.7 km\n|||\n" + dest + "\nAceitar\nX",
            "UberX\nR$ 30,00\n4 min (1.3 km)\n" + busca + "\n★ 4,95 (640) Verificado\n15 minutos (6.7 km)\n" + dest + "\nTenho interesse",
            "13:34\nComfort Exclusivo\nR$ 30,00\n* 4,95 (640)\n:4 min • l.3 km\n15 minutos • 6,7 km\n" + busca + "\n040\n" + dest + "\nAceitar\n<",
            // endereço quebrado na vírgula, como nas leituras reais
            "2 Comfort Exclusivo\nR$ 30,00\n4 min • 1.3 km\n* 4,95 (640)\n" + busca.replace(", ", ",\n") + "\n15 minutos • 6.7 km\n" + dest.replace(", ", ",\n") + "\nAceitar\nX\n<",
            // o nosso próprio cartão de uma oferta anterior e nomes escritos no mapa entram na mesma imagem
            "UBER • NO LIMITE\nR$ 12,00 • 5,0 km • R$ 2,40/km\nFloresta\nBR-290\n2 Comfort Exclusivo\nR$ 30,00\n4 min • 1.3 km\n* 4,95 (640)\n" + busca + "\n15 minutos • 6.7 km\n" + dest + "\nAceitar" };
    }
    static String[] ocr(String s) { return new String[]{ s, s.replace('I', 'l'), s.replace("i", "l"), s.replace("m", "rn"), s.replace('o', '0'), s.toUpperCase(), s.replace("ç", "c").replace("ã", "a").replace("é", "e") }; }
    static RiscoMetro.Alerta al(String t, int h) { return RiscoMetro.alerta(t, R, RiscoMetro.emMetro(t, true, -30.03, -51.2), h, true, 480); }
    public static void main(String[] a) throws Exception {
        final String neutro = "Rua Padre Chagas, 300, Moinhos de Vento, Porto Alegre", neutro2 = "Av. Assis Brasil, 2000, Passo d'Areia, Porto Alegre";
        for (RiscoMetro.Item it : R) {
            String b = nome(it), c = cidade(it); boolean eCid = CID.contains(it.bairro);
            for (String nm : ocr(b)) { String end = eCid ? "Rua das Flores, 120, Centro, " + nm : "Rua das Flores, 120, " + nm + ", " + c;
                for (int lado = 0; lado < 2; lado++) for (String f : formatos(lado == 0 ? end : neutro, lado == 0 ? neutro2 : end)) {
                    String t = texto(f); RiscoMetro.Alerta x = al(t, 23);
                    ok(x != null && x.forte && x.lugar, "não alertou " + b + " (" + nm + ") lado " + lado + ": " + f);
                    ok(x.motivo.contains((lado == 0 ? "busca " : "destino ") + b), "lado errado: " + x.motivo + " em " + b + " lado " + lado + ": " + f);
                    ok(RiscoMetro.fala(x, UberReader.VERMELHO) != null && UberReader.titulo(false, true, false, x).startsWith("⚠ PERIGO") && !UberReader.titulo(false, true, false, x).contains("aceita"), "voz e cartão: " + b);
                    ok(BairroBom.fala(BairroBom.nome(t, B), x, 3000, 8) == null, "nunca fala só 'bairro bom' com perigo: " + b);
                    RiscoMetro.Alerta d = al(t, 14); ok(d != null && d.lugar && d.forte == !it.noite, "de dia: " + b);
                } }
        }
        // preço e km das mesmas ofertas saem certos no leitor de verdade
        for (String f : formatos("Rua A, 1, Partenon, Porto Alegre", "Rua B, 2, Cascata, Porto Alegre")) { double[] p = UberReader.parse(UberReader.fixMoney(Arrays.asList(f.split("\n")))); ok(p != null && p[0] == 30.0 && Math.abs(p[1] - 1.3) < .01 && Math.abs(p[2] - 6.7) < .01, "preço/km: " + f); ok(al(texto(f), 14).motivo.equals("destino Cascata e busca Partenon"), "os dois: " + al(texto(f), 14).motivo); }
        // bairro bom: todos, em todos os formatos
        for (RiscoMetro.Item it : B) for (String nm : ocr(nome(it))) for (String f : formatos(neutro2, "Rua das Flores, 120, " + nm + ", Porto Alegre")) {
            String t = texto(f); ok(al(t, 23) == null, "alarme falso em " + it.nome + ": " + (al(t, 23) == null ? "" : al(t, 23).motivo));
            ok(it.nome.equals(BairroBom.nome(t, B)), "bairro bom não achado: " + nm + " -> " + BairroBom.nome(t, B) + " em " + f); ok(BairroBom.fala(it.nome, null, 3000, 8.0) != null, "fala"); }
        // alarme falso: rua com nome de bairro, bairro homônimo de outra cidade, nome só no mapa
        for (String r : new String[]{"Av. Farrapos, 1500, Floresta", "Rua da Glória, 20, Moinhos de Vento", "R. São José, 5, Bela Vista", "R. Cel. Aparício Borges, 50, Petrópolis", "Av. Alvorada, 9, Boa Vista", "Rua Santa Isabel, 80, Rio Branco", "Travessa Cristal, 3, Auxiliadora", "Estrada de Viamão, 3, Petrópolis", "R. Dr. Campos Velho, 1, Bom Fim"})
            for (String f : formatos(neutro, r + ", Porto Alegre")) ok(al(texto(f), 23) == null, "alarme falso: " + r + " -> " + (al(texto(f), 23) == null ? "" : al(texto(f), 23).motivo));
        ok(al(texto(formatos("Rua A, 1, Rio Branco, Porto Alegre", "Rua B, 2, Centro, Canoas")[0]), 23).motivo.equals("destino Canoas"), "Rio Branco de Porto Alegre indo pra Canoas não é o Rio Branco de Canoas");
        ok(al(texto(formatos("Rua A, 1, Santa Cecília, Porto Alegre", "Rua B, 2, Centro, Canoas")[0]), 23).motivo.equals("destino Canoas"), "Santa Cecília de Porto Alegre");
        // 5.247 (Eric, 28/12 08:52): as cidades em volta. De dia só bairro perigoso fala; de noite, a cidade inteira
        String[][] viz = {{"Rincão da Madalena", "Gravataí"}, {"Morada do Vale II", "Gravataí"}, {"Caveira", "Gravataí"}, {"Santa Cruz", "Gravataí"}, {"Parque Primavera", "Esteio"}, {"Jardim Betânia", "Cachoeirinha"}, {"Vila da Paz", "Eldorado do Sul"}, {"Mathias Velho", "Canoas"}, {"Guajuviras", "Canoas"}, {"Umbu", "Alvorada"}, {"Santa Isabel", "Viamão"}};
        for (String[] v : viz) for (String f : formatos(neutro, "Rua B, 20, " + v[0] + ", " + v[1])) { RiscoMetro.Alerta d = al(texto(f), 14); ok(d != null && d.forte && d.motivo.startsWith("destino "), "de dia fala: " + v[0] + ", " + v[1]); }
        for (String c : new String[]{"Canoas", "Gravataí", "Cachoeirinha", "Esteio", "Sapucaia do Sul", "Alvorada", "Viamão", "Guaíba", "Eldorado do Sul", "Nova Santa Rita", "São Leopoldo", "Novo Hamburgo"}) for (String f : formatos(neutro, "Av. Central, 20, Centro, " + c)) {
            RiscoMetro.Alerta d = al(texto(f), 14), z = al(texto(f), 21); ok(d != null && !d.forte, "de dia o Centro de " + c + " não fala"); ok(z != null && z.forte && z.motivo.equals("destino " + (c.startsWith("Sapucaia") ? "Sapucaia" : c)), "de noite fala " + c + ": " + (z == null ? "" : z.motivo)); }
        ok(al(texto(formatos(neutro, "Rua B, 20, Santa Rita, Guaíba")[0]), 22).motivo.equals("destino Santa Rita"), "o bairro ganha da cidade"); ok(al(texto(formatos(neutro, "Rua Canoas, 20, Bela Vista, Porto Alegre")[0]), 23) == null, "Rua Canoas não é Canoas");
        // reais dos diagnósticos
        String cas = texto("iel\n13:34\n3° Regimento de\nGuarda de\nCavalaria\n2 Comfort Exclusivo\nR$ 16,74\nEst. de R$2,79/km\n9 +R$ 7,25 incluído\n:5 min • l6 km\n* 4,84 (271)\nAvenida Ipiranga, Partenon,\nPorto Alegre\n12 minutos • 4,4 km\n040\nAceitar\nTravessa das Camélias, 280,\nCascata, Porto Alegre\nC\nX\n<\n136");
        ok(al(cas, 13).motivo.equals("destino Cascata e busca Partenon"), "23/12 13:34 real: " + al(cas, 13).motivo);
        String cas0 = texto("iel\n13:34\nUBER NO LIMITE A ALERTA:\nPARTENON\n2 Comfort Exclusivo\nR$ 16,74 • 6,0 km • R$ 2,79/km\nR$ 16,74\n:5 min • l6 km\n* 4,84 (271)\n12 minutos • 4,4 km\nAvenida Ipiranga, Partenon,\nPorto Alegre\nAceitar\nX\nTravessa das Camélias, 280,\nCascata, Porto Alegre\n<");
        ok(al(cas0, 13).nomes.contains("Cascata") && al(cas0, 13).nomes.contains("Partenon"), "com o nosso cartão na imagem");
        String sap = texto("e99 • uber driver ancia velha da eiga boa saude novo hamburgo uberx exclusivo r$ 52,19 est. de r$1,18/km 6 min • 2.4 km ★ 4,91  rs-239 canud0s 45 minutos • 42.0 km rua octavio silveira borges, olimpica, esteio campo bom verificado viagem longa (mais de 30 min) rua jardim, 253, sapiranga, sapiranga aceitar x");
        ok(!al(sap, 22).nomes.contains("Canudos") && !al(sap, 14).forte, "Canudos só escrito no mapa não é endereço");
        String lav = texto("uber• boa / aceita a alerta: partenon r$ 21,05•6,8 km 2 black exclusivo r$ 21,05 8 3 min •1.2 km r. cel. aparicio borges, partenon, porto alegre ★ 4,96 (853) verificado o 13 minutos • 5.6 km avenida lavras, 328, petropolis, porto alegre x rts");
        ok(al(lav, 21).motivo.equals("busca Partenon") && "Petrópolis".equals(BairroBom.nome(lav, B)), "20/12 real: " + al(lav, 21).motivo);
        String velho = texto("⚠ PERIGO: DESTINO RESTINGA\nR$ 12,00 • 5,0 km\n2 Comfort\nR$ 30,00\n4 min • 1.3 km\n" + neutro + "\n15 minutos • 6.7 km\n" + neutro2 + "\nAceitar"); ok(al(velho, 13) == null, "o nosso cartão velho na tela não vira alerta na oferta seguinte");
        // releitura: a busca já falada não esconde o destino que apareceu depois
        String so1 = texto("Comfort R$ 16,74 5 min 1.6 km Avenida Ipiranga, Partenon, Porto Alegre 12 minutos 4,4 km Aceitar");
        ok(UberReader.novidade(al(so1, 13), null, al(cas, 13), null) == 2 && UberReader.novidade(al(cas, 13), null, al(cas, 13), null) == 0 && UberReader.novidade(al(cas, 13), null, al(so1, 13), null) == 0, "destino perigoso que aparece na 2ª leitura fala");
        // passageiro
        RiscoMetro.Alerta p = al(texto(formatos(neutro, neutro2)[0].replace("4,95 (640)", "5,00 (7)")), 14); ok(p.forte && !p.lugar && UberReader.titulo(false, true, false, p).equals("UBER • PAGA BEM, CUIDADO") && UberReader.titulo(false, true, false, null).contains("aceita"), "passageiro novo não fica 'BOA aceita'");
        // lista que ele já editou recebe os novos
        String ed = "# SEMPRE\nRestinga\nMinha Rua\n# NOITE\nBom Jesus @ Porto Alegre\nGravataí"; List<RiscoMetro.Item> j = RiscoMetro.parse(RiscoMetro.juntar(ed, "Cascata @ Porto Alegre\nRestinga\nBom Jesus @ Porto Alegre", "Gravataí\nNonoai @ Porto Alegre"));
        int cas1 = 0, res = 0, gra = 0, non = 0, min = 0, bj = 0; for (RiscoMetro.Item i : j) { if (i.bairro.equals("cascata") && !i.noite && "porto alegre".equals(i.cidade)) cas1++; if (i.bairro.equals("restinga")) res++; if (i.bairro.equals("gravatai") && i.noite) gra++; if (i.bairro.equals("nonoai") && i.noite) non++; if (i.bairro.equals("minha rua") && !i.noite) min++; if (i.bairro.equals("bom jesus") && !i.noite) bj++; }
        ok(cas1 == 1 && res == 1 && gra == 1 && non == 1 && min == 1 && bj == 1, "juntar: " + cas1 + res + gra + non + min + bj);
        // botão de teste: as três ofertas de mentira dão os três avisos
        ok(al(UberReader.ofertaTeste(0).text, 14).motivo.equals("destino Restinga e busca Partenon"), "teste 1"); ok(al(UberReader.ofertaTeste(1).text, 14) == null && "Bela Vista".equals(BairroBom.nome(UberReader.ofertaTeste(1).text, B)), "teste 2"); ok(al(UberReader.ofertaTeste(2).text, 14).motivo.equals("passageiro com 7 viagens"), "teste 3");
        ok(Voz.refazer(true, false, 9000) && !Voz.refazer(true, true, 99999) && !Voz.refazer(true, false, 1000) && !Voz.refazer(false, false, 9000), "voz que morreu é refeita");
        String u = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/UberReader.java")), "UTF-8");
        ok(u.split("alertaSemPreco\\(s, joined\\)").length == 4, "3 saídas sem preço ainda alertam"); ok(u.contains("\"⚠ CUIDADO\" : \"✓ ACEITA\""), "notificação");
        System.out.println("ok 5.245: " + n + " conferências, " + R.size() + " lugares");
    }
}
