import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.267 (Eric, 29/12 20:54): R$375 por dia até 10/01, redistribuindo o que faltou (e o que sobrou), sempre. */
public class MetaDia5267Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static MetaDia.R c(String hoje, Object... g) { Map<String, Long> m = new LinkedHashMap<>(); for (int i = 0; i < g.length; i += 2) m.put((String) g[i], ((Number) g[i + 1]).longValue()); return MetaDia.conta(37500, "2026-12-28", "2027-01-10", hoje, m); }
    public static void main(String[] z) throws Exception {
        MetaDia.R r = c("2026-12-29", "2026-12-28", 17000, "2026-12-29", 29000);
        ok(r.dias == 14 && r.total == 525000 && r.faltam == 13, "14 dias = R$5.250"); ok(r.alvo == 39100 && r.faltaHoje == 10100 && !r.batida, "hoje já com o que faltou ontem: " + r.alvo); ok(r.amanha == 40000, "amanhã: R$400: " + r.amanha);
        r = c("2026-12-30", "2026-12-28", 17000, "2026-12-29", 29000); ok(r.alvo == 40000 && r.faltaHoje == 40000 && r.faltam == 12, "30/12 abre em R$400: " + r.alvo);
        r = c("2026-12-31", "2026-12-28", 17000, "2026-12-29", 29000, "2026-12-30", 50000); ok(r.alvo == 39000, "passou da meta: os outros descem: " + r.alvo);
        r = c("2026-12-31", "2026-12-28", 17000, "2026-12-29", 29000); ok(r.alvo == 43600, "dia sem trabalhar: os outros sobem: " + r.alvo);
        r = c("2027-01-10", "2026-12-28", 500000, "2027-01-10", 25000); ok(r.alvo == 25000 && r.batida && r.periodo && r.amanha == -1, "último dia");
        r = c("2027-01-05", "2026-12-28", 600000); ok(r.alvo == 0 && r.batida && r.faltaHoje == 0, "período garantido");
        // depois do dia 10 continua sozinha até o fim do mês
        r = c("2027-01-11", "2026-12-28", 17000, "2027-01-11", 10000); ok(r.ini.equals("2027-01-11") && r.fim.equals("2027-01-31") && r.alvo == 37500, "período novo começa limpo: " + r.ini + " " + r.fim + " " + r.alvo);
        r = c("2027-02-03", "2027-01-31", 90000); ok(r.ini.equals("2027-02-01") && r.fim.equals("2027-02-28"), "mês seguinte");
        String p = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Painel.java")), "UTF-8"); ok(p.contains("metaDiaCard(false)") && p.contains("metaDiaCard(true)") && !p.contains("para faturar hoje: "), "no Início e em Metas, um número só");
        ok(new String(Files.readAllBytes(Paths.get("java-classes.txt")), "UTF-8").contains("MetaDia"), "entra no APK");
        System.out.println("ok 5.267 meta do dia");
    }
}
