import br.com.corridacerta.*;
import java.nio.file.*;
/** 5.213 (Eric, 17/12 04:33): "app tenta ligar os aplicativos sozinho, tira essa opção". */
public class SemLigar5213Test {
    public static void main(String[] a) throws Exception {
        if (Jornada.AUTO_LIGAR || Jornada.abrir(null)) throw new AssertionError("não liga os apps sozinho");
        String j = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Jornada.java")), "UTF-8");
        if (j.split("AUTO_LIGAR && p\\(s\\).getBoolean\\(RECONECTA, true\\)", -1).length != 3) throw new AssertionError("reconectar desligado nos dois caminhos");
        String b = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Bloqueio.java")), "UTF-8");
        if (!b.contains("if (Jornada.AUTO_LIGAR) try { Conecta.run(")) throw new AssertionError("forçar não mexe nos apps");
        String p = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Painel.java")), "UTF-8");
        if (p.contains("Abrir e ligar 99, Uber e Rota ao iniciar")) throw new AssertionError("opção saiu do painel");
        System.out.println("ok 5.213 o app não liga nem reconecta os apps sozinho");
    }
}
