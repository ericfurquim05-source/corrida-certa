import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.Calendar;
/** 5.223 (Eric, 20/12 11:51): "como eu não conheço muito Porto Alegre, às vezes eu aceito corridas que vão pra regiões que eu não queria estar... me dar direcionamento". */
public class Poa5223Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        // POA x Lajeado
        ok(PoaGuia.inPoa(-30.0277, -51.2287), "centro de POA");
        ok(PoaGuia.inPoa(-29.9939, -51.1711), "aeroporto");
        ok(!PoaGuia.inPoa(-29.4669, -51.9614), "Lajeado não é POA");
        ok(!PoaGuia.inPoa(-29.6783, -51.1309), "Novo Hamburgo não é POA");
        // bairro de atenção no texto da oferta (sem acento, palavra inteira)
        String l = PoaGuia.DEFAULT_RISCO;
        ok("Restinga".equals(PoaGuia.risco("UberX R$ 32,40 • 18 min (14,2 km)\nAv. Economista Nilo Wulff, 1200 - Restinga, Porto Alegre", l)), "Restinga");
        ok("Mário Quintana".equals(PoaGuia.risco("Rua X, 55 - Mario Quintana", l)), "sem acento também");
        ok(PoaGuia.risco("Rua Padre Chagas, 300 - Moinhos de Vento, Porto Alegre", l) == null, "Moinhos não é atenção");
        ok(PoaGuia.risco("Restingada Rua", l) == null, "palavra inteira (não pega pedaço)");
        ok(PoaGuia.emPoa("Rua A - Centro, Porto Alegre", false, Double.NaN, Double.NaN), "texto com Porto Alegre vale sem GPS");
        ok(!PoaGuia.emPoa("Rua A - Centro, Lajeado", true, -29.4669, -51.9614), "Lajeado: não vale");
        // direção pela hora
        ok(PoaGuia.sugestao(Calendar.SUNDAY, 12) == PoaGuia.IGUATEMI, "domingo meio-dia: shopping");
        ok(PoaGuia.sugestao(Calendar.SUNDAY, 18) == PoaGuia.AERO, "domingo de tarde/noite: aeroporto (volta do fim de semana)");
        ok(PoaGuia.sugestao(Calendar.SATURDAY, 23) == PoaGuia.CIDADE_BAIXA, "sábado 23h: bares");
        ok(PoaGuia.sugestao(Calendar.SUNDAY, 1) == PoaGuia.CIDADE_BAIXA, "madrugada de domingo = noite de sábado");
        ok(PoaGuia.sugestao(Calendar.MONDAY, 1) == PoaGuia.AERO, "madrugada de segunda: aeroporto");
        ok(PoaGuia.sugestao(Calendar.TUESDAY, 6) == PoaGuia.MOINHOS, "cedo: bairro nobre (saída pro aeroporto)");
        for (int d = 1; d <= 7; d++) for (int h = 0; h < 24; h++) ok(PoaGuia.sugestao(d, h) != null && PoaGuia.inPoa(PoaGuia.sugestao(d, h).lat, PoaGuia.sugestao(d, h).lon), "sempre um ponto dentro de POA " + d + " " + h);
        // quando falar
        long t = 1_800_000_000_000L;
        ok(PoaGuia.falar(true, true, false, 6, "Aeroporto", "", 0, t), "longe e livre: fala");
        ok(!PoaGuia.falar(true, true, true, 6, "Aeroporto", "", 0, t), "em corrida: não fala");
        ok(!PoaGuia.falar(true, true, false, 1.5, "Aeroporto", "", 0, t), "já está perto: não fala");
        ok(!PoaGuia.falar(true, true, false, 6, "Aeroporto", "Aeroporto", t - 5 * 60_000L, t), "não repete o mesmo ponto em 20 min");
        ok(PoaGuia.falar(true, true, false, 6, "Aeroporto", "Aeroporto", t - 25 * 60_000L, t), "repete depois de 20 min");
        ok(!PoaGuia.falar(true, false, false, 6, "Aeroporto", "", 0, t), "fora de POA: não fala");
        ok(!PoaGuia.falar(false, true, false, 6, "Aeroporto", "", 0, t), "desligado: não fala");
        // ligações no app
        String g = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Geo.java")), "UTF-8");
        ok(g.contains("PoaGuia.tick(c, lat, lon, now)"), "GPS chama o guia");
        String u = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/UberReader.java")), "UTF-8");
        ok(u.contains("\"  ⚠ \" + risco.toUpperCase"), "cartão mostra o bairro de atenção");
        ok(u.contains("\"Corrida boa, mas atenção: \" + risco"), "voz avisa na corrida boa");
        ok(!u.contains("PoaGuia.tap") && !new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/PoaGuia.java")), "UTF-8").contains("dispatchGesture"), "o guia nunca toca no Uber");
        String p = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Painel.java")), "UTF-8");
        ok(p.contains("poaCard(); // 5.223"), "cartão no Início");
        ok(new String(Files.readAllBytes(Paths.get("java-classes.txt")), "UTF-8").contains("PoaGuia"), "classe registrada");
        System.out.println("ok 5.223 POA: direção boa e bairros de atenção");
    }
}
