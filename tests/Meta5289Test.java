import br.com.corridacerta.*;
import java.util.*;
/** 5.289 (Eric, 01/01 20:35): meta de R$365 por dia em janeiro. */
public class Meta5289Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        ok(MetaDia.DIA == 36500 && MetaDia.dias(MetaDia.INI, MetaDia.FIM) == 31, "365 por dia, janeiro inteiro");
        Map<String, Long> g = new LinkedHashMap<>(); g.put("2026-12-29", 5000L); g.put("2027-01-01", 34500L);
        MetaDia.R r = MetaDia.conta(MetaDia.DIA, MetaDia.INI, MetaDia.FIM, "2027-01-01", g); ok(r.hoje == 34500 && r.faltaHoje == 2000 && r.amanha == 36600, "R$345 hoje: amanhã R$366, sem dívida de dezembro: " + r.amanha);
        r = MetaDia.conta(MetaDia.DIA, MetaDia.INI, MetaDia.FIM, "2027-01-02", g); ok(r.alvo == 36600, "sábado"); System.out.println("ok 5.289");
    }
}
