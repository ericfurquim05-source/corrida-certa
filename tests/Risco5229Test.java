import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.List;
/** 5.229 (Eric, 20/12 20:14): mapa de risco da Grande POA + alerta de passageiro; "em vez de falar aceita, falar alerta". */
public class Risco5229Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        List<RiscoMetro.Item> l = RiscoMetro.parse(RiscoMetro.DEFAULT);
        ok(l.size() > 40, "lista grande: " + l.size());
        // cartões reais do Uber: "rua, bairro, cidade"
        String rest = "uberx r$ 32,40 ★ 4,95 verificado 6 min (2.1 km) 18 minutos (14.0 km) av. economista nilo wulff, 1200, restinga, porto alegre aceitar";
        RiscoMetro.Alerta x = RiscoMetro.alerta(rest, l, true, 14, true, 480);
        ok(x != null && x.forte && x.motivo.equals("Restinga"), "Restinga: alerta a qualquer hora");
        String alv = "uberx r$ 25,00 ★ 4,93 verificado rua x, 10, centro, alvorada aceitar";
        ok(!RiscoMetro.alerta(alv, l, true, 14, true, 480).forte, "Alvorada centro de dia: só ⚠ (fraco)");
        ok(RiscoMetro.alerta(alv, l, true, 21, true, 480).forte, "Alvorada à noite: alerta");
        String bvPoa = "comfort r$ 30,00 ★ 4,96 verificado rua x, 10, bela vista, porto alegre";
        ok(RiscoMetro.alerta(bvPoa, l, true, 22, true, 480) == null, "Bela Vista de POA (nobre) não é a Bela Vista de Alvorada");
        String guaj = "uberx r$ 20,00 ★ 4,90 verificado rua x, guajuviras, canoas";
        ok(RiscoMetro.alerta(guaj, l, true, 10, true, 480).forte, "Guajuviras (Canoas): sempre");
        String moinhos = "black r$ 60,00 ★ 4,98 verificado rua padre chagas, 300, moinhos de vento, porto alegre";
        ok(RiscoMetro.alerta(moinhos, l, true, 23, true, 480) == null, "Moinhos: sem alerta");
        ok(RiscoMetro.alerta(rest, l, false, 14, true, 480) == null, "fora da região metropolitana (Lajeado): sem mapa");
        ok(RiscoMetro.alerta("uberx r$ 9,00 ★ 4,95 verificado r. bom jesus, 236 - santo antonio, lajeado", l, false, 22, true, 480) == null, "Rua Bom Jesus em Lajeado: nada");
        // passageiro
        ok(RiscoMetro.nota("uberx r$ 6,01 ★ 4,96 4 min") == 496 && RiscoMetro.nota("2 uberx r$ 11,20 * 4,94 14 min") == 494 && RiscoMetro.nota("uberx r$ 8,05 t 5,00 386") == 500, "lê a nota (★, * e t do OCR)");
        ok(RiscoMetro.nota("uberx r$ 5,00 4 min") == -1, "preço não é nota");
        ok("passageiro com nota 4,62".equals(RiscoMetro.passageiro("uberx r$ 20,00 ★ 4,62 verificado", 480)), "nota baixa");
        ok("passageiro novo, sem verificação".equals(RiscoMetro.passageiro("uberx r$ 8,05 t 5,00 av. dos 15", 480)), "5,00 sem verificado e sem número: conta nova (5.230: com o número vale a regra das 50 viagens)");
        ok(RiscoMetro.passageiro("uberx r$ 8,05 t 5,00 verificado", 480) == null, "5,00 verificado: ok");
        ok(RiscoMetro.alerta("uberx r$ 20,00 ★ 4,50 verificado rua x, centro, lajeado", l, false, 10, true, 480).forte, "passageiro vale em qualquer cidade");
        ok(RiscoMetro.alerta("uberx r$ 20,00 ★ 4,50 verificado rua x, centro, lajeado", l, false, 10, false, 480) == null, "alerta de passageiro desligado");
        ok(RiscoMetro.emMetro("rua x, olimpica, esteio", false, Double.NaN, Double.NaN) && !RiscoMetro.emMetro("rua x, centro, lajeado", true, -29.4669, -51.9614), "região metropolitana");
        String u = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/UberReader.java")), "UTF-8");
        ok(u.contains("\"Alerta: \" + risco : \"Uber boa, aceita\""), "a voz fala Alerta em vez de Pode aceitar");
        ok(u.contains("(al.forte ? \"ALERTA: \" : \"\") + al.motivo"), "cartão mostra ALERTA");
        ok(new String(Files.readAllBytes(Paths.get("java-classes.txt")), "UTF-8").contains("RiscoMetro"), "classe registrada");
        System.out.println("ok 5.229 mapa de risco + alerta de passageiro");
    }
}
