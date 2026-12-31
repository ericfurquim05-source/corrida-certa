import br.com.corridacerta.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;

/** 5.175 (Eric, 10/12 00:59, diagnóstico 00:57): o Rota liga/desliga em "Começar" + "Sim"; o Uber tem o botão no painel de baixo; a 99 mostra "Carregando…". */
public class Conecta5175Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        // tela do Rota no diagnóstico de 00:56:11
        java.util.List<String> rota = Arrays.asList("Começar", "Mapa", "Você está desconectado", "Corridas", "Mapa do Google", "R$", "0,00");
        ok(Conecta.state("Rota", rota) == Conecta.OFF, "Rota: 'Você está desconectado' = offline");
        ok(Conecta.state("Rota", Arrays.asList("Começar", "Você está conectado")) == Conecta.ON, "Rota: conectado");
        ok(Conecta.isToggle("Rota", "Começar") && !Conecta.isToggle("99", "Começar") && !Conecta.isToggle("Uber", "Começar"), "Começar só no Rota");
        ok(Conecta.confirmOk(Arrays.asList("Você quer ficar online?", "Sim", "Não"), true), "ligar: confirma 'ficar online?'");
        ok(!Conecta.confirmOk(Arrays.asList("Você quer ficar online?", "Sim", "Não"), false), "desligar: não confirma 'ficar online?'");
        ok(Conecta.confirmOk(Arrays.asList("Você quer ficar offline?", "Sim"), false) && !Conecta.confirmOk(Arrays.asList("Você quer ficar offline?", "Sim"), true), "desligar: confirma 'ficar offline?'");
        ok(Conecta.confirmOk(Arrays.asList("Desconectar", "Sim"), true), "sem pergunta na tela: não bloqueia");
        String c = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Conecta.java")), "UTF-8");
        ok(c.contains("st != UNKNOWN) { AccessibilityNodeInfo tg = findToggle("), "Começar só com o estado lido (senão ligaria em vez de desligar)");
        ok(c.contains("swipeUp(s);") && c.contains("UBER.equals(app) && !swiped && front(s, app)"), "Uber: puxa o painel de baixo, uma vez, com o Uber na frente");
        ok(c.contains("norm(t).startsWith(\"carregando\")"), "99: espera o Carregando");
        ok(c.contains("if (++tries >= (rapido ? 26 : 12))"), "Uber demora para abrir: espera mais");
        // zonas que o app aprende
        ok(Zonas.cell(-29.4678, -51.9626).equals(Zonas.cell(-29.4670, -51.9620)) && !Zonas.cell(-29.4678, -51.9626).equals(Zonas.cell(-29.4800, -51.9626)), "quadrados de ~500 m");
        double[] bb = Zonas.bounds(Zonas.cell(-29.4678, -51.9626)); ok(bb[0] <= -29.4678 && -29.4678 <= bb[2] && bb[1] <= -51.9626 && -51.9626 <= bb[3], "quadrado contém o ponto");
        ok(Zonas.kind(0, 20 * 60) == 0, "pouco tempo: não diz nada");
        ok(Zonas.kind(9, 3600) == -1 && Zonas.kind(15, 3600) == 1 && Zonas.kind(12, 3600) == 0, "5.176: menos de 10 ofertas/h = seca, 15+/h = boa");
        ok(new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Geo.java")), "UTF-8").contains("Zonas.tick(c, lat, lon, now)"), "aprende com o GPS");
        // 5.177: diagnóstico 10/12 06:03 — o Rota tocou "Começar" duas vezes e não achou o "Sim" de "Ficar Conectado?"
        ok(Conecta.confirmOk(Arrays.asList("Confirmar", "Ficar Conectado?", "Sim", "Não"), true), "5.177: 'Ficar Conectado?' confirma para ligar");
        ok(!Conecta.confirmOk(Arrays.asList("Confirmar", "Ficar Conectado?", "Sim", "Não"), false), "5.177: 'Ficar Conectado?' não confirma para desligar");
        ok(Conecta.confirmOk(Arrays.asList("Ficar Desconectado?", "Sim"), false) && !Conecta.confirmOk(Arrays.asList("Ficar Desconectado?", "Sim"), true), "5.177: 'Ficar Desconectado?'");
        String c2 = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Conecta.java")), "UTF-8");
        ok(c2.contains("if (b == null && clicks == 0 && st != UNKNOWN) { AccessibilityNodeInfo tg = findToggle("), "5.177: Começar só uma vez");
        ok(c2.contains("return v != null ? v : confirm(n, depth, false);"), "5.177: acha o Sim mesmo sem marca de visível");
        System.out.println("ok 5.175 conectar Rota (Começar + Sim), Uber (painel de baixo) e 99 (Carregando)");
    }
}
