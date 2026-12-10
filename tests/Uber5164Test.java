import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.164 (Eric, 09/12 12:49, diagnóstico 12:44): o Uber aceitou corridas ruins lendo "R$22,01" do topo da tela (o preço do cartão era
 *  R$8,06, R$6,07, R$10,01, R$16,04) e lendo o próprio aviso "UBER • RUIM ✗ R$27,01 • 27,0 km rodados • R$1,00/km"; em corrida deixava
 *  oferta na tela; o X às vezes saía 15 s a 100 s depois; e o "Religar internet" fazia o app esquecer a corrida. Fora do pico volta R$1,80/km. */
public class Uber5164Test {
    static int n; static void ok(boolean c, String m) { if (!c) throw new AssertionError(m); n++; }
    static String src(String f) throws Exception { return new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/" + f)), "UTF-8"); }
    public static void main(String[] a) throws Exception {
        int H = 2340;
        // cartão de 10:47: "R$22,01" no topo, nosso aviso, e o preço de verdade R$ 8,06 em cima do "4 min (1.2 km)"
        List<String> t = Arrays.asList("R$22,01", "UBER • RUIM ✗", "R$27,01 • 27,0 km rodados • R$1,00/km", "sua regra: R$10,00 e R$2,60/km", "Olarias", "2 UberX", "R$ 8,06", "★ 4,96 (113)", "4 min (1.2 km)", "Churrascaria Boi e Brasa", "8 minutos (5.5 km)", "Rodovia RSC-453, Montanha, Lajeado", "Aceitar", "X");
        List<int[]> b = Arrays.asList(new int[]{400, 120, 680, 190}, new int[]{60, 230, 600, 300}, new int[]{60, 310, 1000, 370}, new int[]{60, 380, 900, 420}, new int[]{700, 700, 900, 740},
            new int[]{60, 1250, 300, 1300}, new int[]{60, 1320, 420, 1420}, new int[]{60, 1440, 400, 1480}, new int[]{60, 1520, 500, 1570}, new int[]{60, 1580, 800, 1620}, new int[]{60, 1660, 600, 1710}, new int[]{60, 1720, 900, 1760}, new int[]{220, 2050, 1020, 2170}, new int[]{60, 2080, 160, 2140});
        int pl = UberReader.priceLineOf(t, b, H);
        ok(pl == 6, "preço do cartão é a linha R$ 8,06: " + pl);
        double[] f = UberReader.parse(t, pl);
        ok(f != null && Math.abs(f[0] - 8.06) < 0.001, "R$8,06, não R$22,01 nem R$27,01: " + (f == null ? null : f[0]));
        ok(Math.abs(f[1] - 1.2) < 0.01 && Math.abs(f[2] - 5.5) < 0.01, "busca 1,2 e viagem 5,5");
        // sem a posição (leitura de acessibilidade): o nosso aviso não entra
        double[] g = UberReader.parse(Arrays.asList("UBER • RUIM ✗", "R$27,01 • 27,0 km rodados • R$1,00/km", "UberX", "R$ 18,07", "8 min (4.3 km)", "12 minutos (6.4 km)", "Aceitar"));
        ok(g != null && Math.abs(g[0] - 18.07) < 0.001, "aviso nosso ignorado: " + (g == null ? null : g[0]));
        // "7.8 km" lido "78 km": 78 km em 13 min não existe
        double[] k = UberReader.parse(Arrays.asList("UberX", "R$ 22,01", "13 min (78 km)", "9 minutos (7.7 km)", "Aceitar"));
        ok(k != null && Math.abs(k[1] - 7.8) < 0.01, "busca 7,8 km: " + (k == null ? null : k[1]));
        // decisão: em corrida, X em tudo (até a que paga)
        Negocia99.picoOn = false; Negocia99.turnosOn = false; Negocia99.minCents = 1000; Negocia99.rateCents = 180; Negocia99.smallRateCents = 180; Negocia99.nearRateCents = 180;
        Uber.Offer o = Uber.parse("UberX R$ 22,01 3 min (1.7 km) 8 minutos (2.6 km) Aceitar");
        String[] w = {""};
        ok(Uber.decide(o, true, w) == Uber.REFUSE, "em corrida: X — " + w[0]);
        ok(Uber.decide(o, false, w) == Uber.ACCEPT, "livre e paga: aceita — " + w[0]);
        Uber.Offer bad = Uber.parse("UberX R$ 8,06 4 min (1.2 km) 8 minutos (5.5 km) Aceitar");
        ok(Uber.decide(bad, false, w) == Uber.REFUSE, "R$8,06 em 6,7 km: X — " + w[0]);
        // X na hora, sem aviso na tela no automático
        String ur = src("UberReader.java");
        ok(ur.contains("if (!Uber.on(s)) { act(s, card(s, f, text)); return; }"), "no automático não gera o aviso");
        ok(ur.contains("tocou no X na hora"), "X na hora pela posição lida");
        ok(ur.contains("priceLine(read, boxes"), "a leitura por imagem usa o preço do cartão");
        // religar internet não esquece a corrida
        long ride = 1_000_000L, botao = ride + 60_000;
        ok(Bloqueio.netOffFor(ride, botao, botao + 5000), "corrida de antes do botão: internet fica ligada");
        ok(!Bloqueio.netOffFor(botao + 1000, botao, botao + 5000), "corrida nova depois do botão: corta");
        ok(!Bloqueio.netOffFor(ride, 0, botao), "sem botão: corta");
        String bm = src("BubbleMenu.java");
        ok(bm.contains("Bloqueio.releaseNow(c); liberouAt") && src("Painel.java").contains("Bloqueio.releaseInternet(this)"), "bolinha: Liberar = tudo (5.174, um botão); Início: Religar = só internet");
        ok(src("Painel.java").contains("Bloqueio.releaseInternet(this)"), "Painel: religar só a internet");
        // 99: em corrida da 99 também leva X; fora do pico R$1,80
        String n99 = src("Negocia99.java");
        ok(n99.contains("Uber.inRide(now) || Busy.in99(s.getFilesDir(), now));"), "99 em corrida de qualquer app: X");
        ok(n99.contains("putInt(\"n99_fora_rate\", 180)") && n99.contains("n99_v5164"), "fora do pico R$1,80/km");
        ok(Negocia99.foraNegFromCents == 180, "abaixo de R$1,80/km fora do pico continua X (como pedido em 08/12)");
        System.out.println("ok 5.164 Uber lê o preço certo e dá X na hora; em corrida X em tudo; religar não esquece a corrida; fora do pico R$1,80 (" + n + ")");
    }
}
