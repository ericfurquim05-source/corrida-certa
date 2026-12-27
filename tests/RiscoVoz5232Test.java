import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.List;
/** 5.232 (Eric, 23/12 01:07): oferta pra Santa Cecília, Viamão, de madrugada e fora do verde: tem que falar "Alerta". */
public class RiscoVoz5232Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        List<RiscoMetro.Item> l = RiscoMetro.parse(RiscoMetro.DEFAULT);
        String via = "Comfort R$ 18,40 * 4,95 (312) Verificado 6 min (2.1 km) Av. Sertório, Porto Alegre 25 min (14.8 km) R. das Flores, Santa Cecília, Viamão";
        RiscoMetro.Alerta v = RiscoMetro.alerta(via, l, true, 1, true, 480);
        ok(v != null && v.forte && v.lugar, "Santa Cecília em Viamão é alerta forte");
        for (int c : new int[]{UberReader.VERMELHO, UberReader.AMARELO}) { String f = RiscoMetro.fala(v, c); ok(f != null && f.startsWith("Alerta: destino Cecília"), "fala na cor " + c + ": " + f); }
        ok(RiscoMetro.fala(RiscoMetro.alerta(via, l, true, 14, true, 480), UberReader.VERMELHO) != null, "de dia também (é da lista SEMPRE)");
        RiscoMetro.Alerta outro = RiscoMetro.alerta("UberX R$ 20,00 * 4,95 (312) R. A, Centro, Viamão", l, true, 1, true, 480);
        ok(RiscoMetro.fala(outro, UberReader.VERMELHO) != null, "Viamão de noite, qualquer bairro");
        ok(RiscoMetro.fala(RiscoMetro.alerta("UberX R$ 20,00 * 4,95 (312) R. A, Centro, Viamão", l, true, 14, true, 480), UberReader.AMARELO) == null, "Viamão centro de dia: só no cartão");
        ok(RiscoMetro.alerta("Black R$ 25,00 * 4,95 (312) R. Ramiro Barcelos, Santa Cecília, Porto Alegre", l, true, 1, true, 480) == null, "Santa Cecília de Porto Alegre não é a de Viamão");
        RiscoMetro.Alerta p = RiscoMetro.alerta("UberX R$ 9,00 * 5,00 (7) R. A, Moinhos de Vento, Porto Alegre", l, true, 14, true, 480);
        ok(p != null && RiscoMetro.fala(p, UberReader.VERMELHO) == null && RiscoMetro.fala(p, UberReader.AMARELO) != null, "só o passageiro: fala no amarelo, não no vermelho");
        ok(RiscoMetro.fala(null, UberReader.AMARELO) == null, "sem alerta não fala");
        String u = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/UberReader.java")), "UTF-8");
        ok(u.split("falaRisco\\(s, o, cr, key, now\\);", -1).length == 5, "nas 3 saídas (e na releitura, 5.234) sem 'Pode aceitar'");
        ok(u.contains("if (!emCorrida) falaRisco("), "com passageiro no carro não fala");
        System.out.println("ok 5.232");
    }
}
