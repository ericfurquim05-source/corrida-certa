import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.List;
/** 5.233 (Eric, 23/12 12:10): avisa quando a corrida do Uber termina num bairro bom. */
public class BairroBom5233Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        List<RiscoMetro.Item> l = RiscoMetro.parse(BairroBom.DEFAULT), r = RiscoMetro.parse(RiscoMetro.DEFAULT);
        ok(l.size() == 17, "lista: " + l.size());
        String bom = "Black R$ 13,00 ★ 4,95 (312) 3 min (0.8 km) Av. Carlos Gomes, 300, Boa Vista, Porto Alegre 9 minutos (3.2 km) R. Dr. Barbosa Gonçalves, 10, Bela Vista, Porto Alegre Aceitar";
        ok("Bela Vista".equals(BairroBom.nome(bom, l)), "destino Bela Vista, não a busca: " + BairroBom.nome(bom, l));
        String juntas = "black r$ 13,00 ★ 4,95 (312) 3 min (0.8 km) 9 minutos (3.2 km) rua a, 10, centro historico, porto alegre rua b, 20, mont'serrat, porto alegre aceitar";
        ok("Mont'Serrat".equals(BairroBom.nome(juntas, l)), "pernas antes dos endereços");
        String sai = "Comfort R$ 22,00 ★ 4,95 (312) 3 min (0.8 km) R. A, 10, Bela Vista, Porto Alegre 25 minutos (12.0 km) R. B, 20, Restinga, Porto Alegre Aceitar";
        ok(BairroBom.nome(sai, l) == null, "sai da Bela Vista e vai pra Restinga: não é bom");
        ok(BairroBom.nome("Black R$ 20,00 3 min (0.8 km) R. A, Bela Vista, Porto Alegre 25 min (12.0 km) R. B, Bela Vista, Alvorada Aceitar", l) == null, "Bela Vista de Alvorada não");
        ok(BairroBom.nome("Black R$ 20,00 3 min (0.8 km) R. A, Bela Vista, Porto Alegre 9 min (3.0 km) Av. Independência, 100, Centro Histórico, Porto Alegre Aceitar", l) == null, "nome de rua não é bairro");
        ok(BairroBom.nome("Black R$ 20,00 3 min (0.8 km) R. A, Bela Vista, Porto Alegre 9 min (3.0 km) R. B, Rio Branco, Canoas Aceitar", l) == null, "Rio Branco de Canoas não");
        ok("Petrópolis".equals(BairroBom.nome("Black R$ 20,00 3 min (0.8 km) Av. Carlos Gomes, 300 9 min (3.0 km) R. B, Petrópolis, Porto Alegre Aceitar", l)), "só o destino com cidade");
        ok(BairroBom.nome("Black R$ 20,00 3 min (0.8 km) 9 min (3.0 km) R. B, Petrópolis, Porto Alegre Aceitar", l) == null, "um endereço só, não dá pra saber qual é: quieto");
        ok(BairroBom.nome((String) null, l) == null && BairroBom.nome("", l) == null, "vazio");
        ok("Americano".equals(BairroBom.nome("UberX R$ 12,00 3 min (0.8 km) R. A, Centro, Lajeado 9 min (3.0 km) R. B, 5 - Americano, Lajeado Aceitar", RiscoMetro.parse("Americano @ Lajeado"))), "lista editada serve em Lajeado");
        // voz
        RiscoMetro.Alerta sem = RiscoMetro.alerta(bom, r, true, 14, true, 480); ok(sem == null, "sem risco");
        ok("Bairro bom: Bela Vista".equals(BairroBom.fala("Bela Vista", sem, 1000, 5.0)), "R$10 a R$2/km fala (5.234)");
        ok(BairroBom.fala("Bela Vista", sem, 2000, 10.1) == null, "abaixo de R$2/km não fala");
        ok(BairroBom.fala("Bela Vista", sem, 999, 2.0) == null, "menos de R$10 não fala");
        RiscoMetro.Alerta pas = RiscoMetro.alerta(bom.replace("(312)", "(7)"), r, true, 14, true, 480);
        ok(pas != null && BairroBom.fala("Bela Vista", pas, 1300, 4.0) == null, "alerta de passageiro ganha");
        for (RiscoMetro.Item it : l) for (RiscoMetro.Item x : r) ok(!(it.bairro.equals(x.bairro) && (x.cidade == null || x.cidade.equals(it.cidade))), "bairro nas duas listas: " + it.nome);
        String u = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/UberReader.java")), "UTF-8");
        ok(u.contains("if (!emCorrida) falaBom("), "com passageiro no carro não fala");
        ok(!u.contains("c.append(\" Bairro bom: \")") && u.contains("(bom != null ? \"  ★ \" + bom.toUpperCase("), "5.273: na verde a fala é curta; o bairro bom fica escrito no cartão");
        ok(PoaGuia.perto(4, 12, -30.0330, -51.1900) == PoaGuia.PETROPOLIS, "na Bela Vista ao meio-dia não manda pro Iguatemi");
        ok(new String(Files.readAllBytes(Paths.get("java-classes.txt")), "UTF-8").contains("BairroBom"), "classe registrada");
        System.out.println("ok 5.233");
    }
}
