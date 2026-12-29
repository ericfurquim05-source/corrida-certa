import br.com.corridacerta.*;
import java.nio.file.*;
/** 5.264 (Eric, 29/12 14:38: "acaba a corrida às vezes e não volta a internet dos outros aplicativos; e às vezes começa a corrida e não corta"). */
public class Corte5264Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String read(String p) throws Exception { return new String(Files.readAllBytes(Paths.get(p)), "UTF-8"); }
    public static void main(String[] a) throws Exception {
        long m = 60_000L, now = System.currentTimeMillis();
        // relógio próprio
        ok(Bloqueio.passo(6, true) < 5000 && Bloqueio.passo(0, true) < 5000 && Bloqueio.passo(6, false) < 5000, "em corrida ou com corte: confere a cada 3 s");
        ok(Bloqueio.passo(0, false) <= 10_000 && Bloqueio.passo(-1, false) < 10_000, "sem corrida: devagar");
        String b = read("src/br/com/corridacerta/Bloqueio.java");
        ok(b.contains("if (mask == 0) { solta(c);") && !b.contains("putExtra(\"mask\", 0)"), "volta a internet fechando direto, sem mandar pedido pro serviço");
        ok(b.contains("o corte não tinha pegado: cortou de novo") && b.contains("a VPN tinha ficado aberta sem corrida"), "confere a VPN de verdade");
        // forçar: a corrida presa fica livre; a corrida nova corta
        long botao = now, ate = botao + Bloqueio.FORCE_MS;
        ok(Bloqueio.forcadoPara(botao - m, ate, botao + 5000), "corrida de antes do botão: sem corte");
        ok(Bloqueio.forcadoPara(0, ate, botao + 5000), "sem hora: sem corte");
        ok(!Bloqueio.forcadoPara(botao + m, ate, botao + 2 * m), "corrida nova: corta");
        ok(!Bloqueio.forcadoPara(botao - m, ate, ate + 1), "passou 15 min");
        // Uber: botão de terminar visto e tela inicial por 20 s
        String home = "voce esta online | oportunidades", fim = "finalizar comfort | r. bento goncalves", ir = "encontro com maria | r. x";
        long t = now - 40 * m;
        Uber.accepted(t, 20, "x"); Uber.screen(null, ir, t + m); Uber.screen(null, home, t + 2 * m); Uber.screen(null, home, t + 2 * m + 10_000); Uber.screen(null, home, t + 2 * m + 25_000);
        ok(Uber.inRide(t + 3 * m), "antes de embarcar a tela inicial não solta (16/12)");
        long s0 = Uber.rideSince(); ok(s0 == t, "hora do aceite");
        Uber.screen(null, fim, t + 10 * m); Uber.screen(null, home, t + 10 * m + 5000); ok(Uber.inRide(t + 10 * m + 5000), "uma leitura não solta");
        Uber.screen(null, home, t + 10 * m + 15_000); ok(Uber.inRide(t + 10 * m + 15_000), "10 s não solta");
        Uber.screen(null, home, t + 10 * m + 26_000); ok(!Uber.inRide(t + 10 * m + 26_000), "20 s na tela inicial depois do Finalizar: acabou");
        Uber.screen(null, ir, t + 20 * m); ok(Uber.inRide(t + 20 * m) && Uber.rideSince() == t + 20 * m, "corrida nova: hora nova");
        Uber.release(); Uber.screen(null, fim, t + 25 * m); ok(Uber.rideSince() == t + 20 * m, "botão no meio da corrida: continua a mesma corrida (o Forçar vale)");
        ok(Uber.inRide(t + 25 * m), "e a trava de uma corrida por vez volta");
        // 99
        ok(Receipt99.fimText("deslize para finalizar") && !Receipt99.fimText("a caminho do embarque"), "botão de terminar da 99");
        ok(!Receipt99.foraDaCorrida(true, 19_000, 5) && !Receipt99.foraDaCorrida(true, 30_000, 2) && Receipt99.foraDaCorrida(true, 20_000, 3), "99 com passageiro já embarcado: 20 s");
        ok(!Receipt99.foraDaCorrida(false, 60_000, 30) && Receipt99.foraDaCorrida(false, 76_000, 3), "99 antes de embarcar: 75 s");
        ok(!Busy.naoPegou(true, now - 20_000, 0, 9, now) && Busy.naoPegou(true, now - 25_000, 0, 4, now) && !Busy.naoPegou(true, now - 60_000, 0, 3, now), "aceite que não pegou");
        ok(!Busy.naoPegou(false, 0, now - 40_000, 9, now) && Busy.naoPegou(false, 0, now - 45_000, 4, now) && !Busy.naoPegou(false, 0, 0, 9, now), "pedido que não pegou");
        // travadas: procura do Uber mais leve
        ok(UberReader.cegoGap(true, 0) == UberReader.CEGO_MS && UberReader.cegoGap(false, 0) == 6000 && UberReader.cegoGap(true, 2 | 4) >= 6000, "menos fotos da tela");
        ok(UberReader.cegoGap(true, 7) == 60_000, "Uber sem internet não toca: não procura");
        System.out.println("ok 5.264 corte e volta da internet");
    }
}
