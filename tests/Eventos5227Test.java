import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.List;
/** 5.227 (Eric, 20/12 19:10: "esses eventos é muito tri... vamos fazer esses eventos aí"). */
public class Eventos5227Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        List<EventosPoa.Ev> all = EventosPoa.todos();
        ok(all.size() >= 7, "agenda de 20/12 a 31/12");
        for (EventosPoa.Ev e : all) ok(PoaGuia.inPoa(e.lat, e.lon) && e.saida > 0, "local em POA e hora válida: " + e.nome);
        long now = Online.at("2026-12-20", 19, 10);
        List<EventosPoa.Ev> pr = EventosPoa.proximos(now);
        ok(pr.get(0).id.equals("marcito20"), "o próximo é o Marcito hoje às 22h");
        for (int i = 1; i < pr.size(); i++) ok(pr.get(i).saida >= pr.get(i - 1).saida, "em ordem");
        long s = Online.at("2026-12-20", 22, 0), m = 60_000L;
        ok(!EventosPoa.avisar(true, true, false, false, s, s - 60 * m), "1 h antes: ainda não");
        ok(EventosPoa.avisar(true, true, false, false, s, s - 30 * m), "30 min antes: avisa");
        ok(!EventosPoa.avisar(true, true, true, false, s, s - 30 * m), "em corrida: espera");
        ok(!EventosPoa.avisar(true, true, false, true, s, s - 20 * m), "uma vez só");
        ok(!EventosPoa.avisar(true, false, false, false, s, s - 20 * m), "jornada parada: não avisa");
        ok(!EventosPoa.avisar(true, true, false, false, s, s + 30 * m), "passou: não avisa");
        EventosPoa.Ev rev = null; for (EventosPoa.Ev e : all) if (e.id.equals("reveillon31")) rev = e;
        ok(rev != null && EventosPoa.quando(rev).equals("01/01 00:30"), "réveillon: saída 00:30 do dia 1º -> " + (rev == null ? "" : EventosPoa.quando(rev)));
        ok(EventosPoa.frase(all.get(0)).contains("22 horas"), "voz fala a hora: " + EventosPoa.frase(all.get(0)));
        ok(new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Geo.java")), "UTF-8").contains("EventosPoa.tick(c, lat, lon, now)"), "GPS chama");
        ok(new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Painel.java")), "UTF-8").contains("eventosCard(); // 5.227"), "cartão no Início");
        ok(new String(Files.readAllBytes(Paths.get("java-classes.txt")), "UTF-8").contains("EventosPoa"), "classe registrada");
        System.out.println("ok 5.227 eventos em POA");
    }
}
