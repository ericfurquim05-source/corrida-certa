import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.List;
/** 5.234 (Eric, 23/12 14:31): "peguei uma corrida pro Praia de Belas e ele não avisou". */
public class BairroBom5234Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String o(String busca, String dest) { return ("2 Black Exclusivo | R$ 13,00 | Est. de R$2,60/km | : 4 min 1.3 km | * 4,80 (64) | " + busca + " | Verificado | 15 minutos• 3.7 km | ||| | " + dest + " | Aceitar | X | rts | Ro").replace(" | ", "\n"); }
    public static void main(String[] a) throws Exception {
        List<RiscoMetro.Item> l = RiscoMetro.parse(BairroBom.DEFAULT); String b = "Rua Malgaxe, Vila lpiranga, | Porto Alegre";
        for (String d : new String[]{"Praia de Belas Shopping, Porto Alegre", "Praia de Belas Shopping Center, | Porto Alegre", "Shopping Praia de Belas, Porto Alegre", "Shopping Praia Belas, Porto Alegre", "Av. Praia de Belas, 1181, Praia | de Belas, Porto Alegre", "Av. Borges de Medeiros, 2500, | Praia de Belas | Porto Alegre"})
            ok("Praia de Belas".equals(BairroBom.nome(o(b, d), l)), d + " -> " + BairroBom.nome(o(b, d), l));
        ok("Moinhos Shopping".equals(BairroBom.nome(o(b, "Moinhos Shopping, Porto Alegre"), l)), "Moinhos Shopping");
        ok("Independência".equals(BairroBom.nome(o(b, "R. Mostardeiro, 62, lndependência, | Porto Alegre"), l)), "l no lugar do I");
        ok(BairroBom.nome(o("Praia de Belas Shopping, Porto Alegre", "R. A, 10, Restinga, Porto Alegre"), l) == null, "sai do Praia de Belas: não");
        ok(BairroBom.nome(o("R. A, Bela Vista, Porto Alegre", "Shopping lguatemi, Porto Alegre"), l) == null, "Iguatemi não está na lista (não achou corrida lá)");
        // leitura real (20/12 13:49:55), com a lista editada
        String real = "elu | 13:49 9 | oria | atć | Bah Beach Sports | UBER• BOA / aceita | R$ 22,03 | 8,4 km R$ 2,62/km | lucro R$ 20,47• busca 1,3 + viagem 7,1 km | 2 Black Exclusivo | R$ 22,03 | Est. de R$2,62/km | : 4 min 1.3 km | * 4,80 (64) | Rua Malgaxe, Vila Ipiranga, | Porto Alegre | 15 minutos7.1 km | Tque Gabriel | Verificado | 95:1!52 | ||| | LndolaTe is | Cube | Av. Pernambuco, 2346, São | Geraldo, Porto Alegre | Aceitar | X | rts | Ro".replace(" | ", "\n");
        ok("São Geraldo".equals(BairroBom.nome(real, RiscoMetro.parse("Vila Ipiranga @ Porto Alegre\nSão Geraldo @ Porto Alegre"))), "cartão real");
        // a busca é no Partenon, o destino é Petrópolis (leitura real, 20/12 21:03)
        String par = "2 black exclusivo r$ 21,05 est. de r$3,10/km 8 3 min •1.2 km r. cel. aparicio borges, partenon, porto alegre ★ 4,96 (853) 9verificado o 13 minutos • 5.6 km avenida lavras, 328, petropolis, porto alegre x rts";
        RiscoMetro.Alerta al = RiscoMetro.alerta(par, RiscoMetro.parse(RiscoMetro.DEFAULT), true, 13, true, 480);
        ok(al != null && al.lugar && ". Destino bom: Petrópolis".equals(BairroBom.junto(al, BairroBom.nome(par, l))), "alerta na busca + destino bom");
        ok(BairroBom.junto(al, null).isEmpty() && BairroBom.junto(new RiscoMetro.Alerta("passageiro com 7 viagens", true, false), "Petrópolis").isEmpty(), "sem destino bom ou alerta de passageiro: só o alerta");
        // releitura
        RiscoMetro.Alerta lug = new RiscoMetro.Alerta("Restinga", true, true);
        ok(UberReader.novidade(null, null, null, "Bela Vista") == 1 && UberReader.novidade(null, "Bela Vista", null, "Bela Vista") == 0, "bairro bom só quando aparece");
        ok(UberReader.novidade(null, null, lug, null) == 2 && UberReader.novidade(lug, null, lug, null) == 0 && UberReader.novidade(null, null, lug, "Bela Vista") == 2, "perigoso ganha");
        String u = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/UberReader.java")), "UTF-8");
        ok(u.contains("rever(s, joined.replace(") && u.contains("if (Uber.busyOther(s, now)) return; o.text = t;"), "relê a mesma oferta, nunca com passageiro no carro");
        ok(u.contains("if (now - pollSeen > 5000 && !vigia(s))") && u.contains("if (!polling && vigia(s)) poll(s);"), "a vigia continua com outro app na frente");
        ok(UberReader.OCR_TRAVA_MS <= 3000, "destrava em até 3 s");
        System.out.println("ok 5.234");
    }
}
