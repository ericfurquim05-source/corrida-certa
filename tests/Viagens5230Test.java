import br.com.corridacerta.*;
/** 5.230 (print 21/12 12:26: "★ 5,00 (7)"; Eric: "alerta pra cliente com menos de 50 viagens"). */
public class Viagens5230Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) {
        ok(RiscoMetro.viagens("comfort r$ 16,07 ★ 5,00 (7) 11 min (5.7 km)") == 7, "lê (7)");
        ok(RiscoMetro.viagens("uberx r$ 8,05 t 5,00 386 av. dos 15") == 386, "lê 386 sem parênteses (OCR)");
        ok(RiscoMetro.viagens("uberx r$ 6,01 ★ 4,96 4 min (1.2 km)") == -1, "4 min não é viagem");
        ok(RiscoMetro.viagens("uberx r$ 6,01 ★ 4,96 12 min (1.2 km)") == -1, "12 min não vira 1");
        ok(RiscoMetro.viagens("uberx r$ 6,01 ★ 4,96 verificado 4 min") == -1, "sem número");
        ok("passageiro com 7 viagens".equals(RiscoMetro.passageiro("comfort r$ 16,07 ★ 5,00 (7) 11 min", 480)), "7 viagens: alerta");
        ok(RiscoMetro.passageiro("comfort r$ 16,07 ★ 4,95 (120) verificado 11 min", 480) == null, "120 viagens: ok");
        ok(RiscoMetro.passageiro("uberx r$ 8,05 t 5,00 386 av", 480) == null, "5,00 com 386 viagens: ok (não é conta nova)");
        ok("passageiro com 1 viagem".equals(RiscoMetro.passageiro("x r$ 9,00 ★ 5,00 (1) 3 min", 480)), "singular");
        ok("passageiro com nota 4,62".equals(RiscoMetro.passageiro("x ★ 4,62 (300) 3 min", 480)), "nota baixa com muitas viagens");
        ok("passageiro novo, sem verificação".equals(RiscoMetro.passageiro("x ★ 5,00 3 min", 480)), "sem número: regra antiga");
        System.out.println("ok 5.230 passageiro com menos de 50 viagens");
    }
}
