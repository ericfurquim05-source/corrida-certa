import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.256 (Eric, 28/12 21:00: "tá travando", com a 5.255 procurando oferta por cima do mapa o tempo todo): menos leitura, sem perder o cartão. */
public class Leve5256Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static final int W = UberReader.MINI_W, H = UberReader.MINI_H;
    static int[] mapa(int fundo, int rua, int desloca) { int[] a = new int[W * H]; for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) a[y * W + x] = ((x + desloca) % 12 == 0 || (y + desloca) % 14 == 0) ? rua : fundo; return a; }
    static int[] cartao(int[] base, int cor, int botao) { int[] a = base.clone(); for (int y = H * 45 / 100; y < H * 95 / 100; y++) for (int x = 1; x < W - 1; x++) a[y * W + x] = y > H * 85 / 100 ? botao : cor; return a; }
    public static void main(String[] z) throws Exception {
        int[][] temas = {{0xFFF5F3F3, 0xFFD5DDE3, 0xFFFFFFFF, 0xFF000000}, {0xFF212A37, 0xFF38414E, 0xFF141414, 0xFFFFFFFF}, {0xFFF5F3F3, 0xFFD5DDE3, 0xFF141414, 0xFF276EF1}, {0xFFFFFFFF, 0xFFD5DDE3, 0xFFFFFFFF, 0xFF000000}};
        for (int[] t : temas) { int[] m = mapa(t[0], t[1], 0), c = cartao(m, t[2], t[3]); ok(!UberReader.poupaCego(c, m, 900), "cartão que abre sempre é lido na hora: " + UberReader.mudou(c, m)); ok(UberReader.poupaCego(m.clone(), m, 900), "mapa parado: não lê de novo"); ok(!UberReader.poupaCego(m.clone(), m, 5000), "no máximo 5 s sem ler"); }
        ok(!UberReader.poupaCego(mapa(1, 2, 0), null, 100), "primeira vez lê");
        // carro parado: quantas leituras por hora, e o pior caso (cartão que a miniatura não percebe) com oferta de 8 s
        int antes = 0, agora = 0; long u = -99999; for (long t = 0; t < 3_600_000; t += 2700) { antes++; if (t - u >= UberReader.CEGO_MAX_MS) { u = t; agora++; } } ok(agora * 100 <= antes * 55, antes + " -> " + agora);
        for (int ini = 0; ini < 6000; ini += 100) { long lida = -99999, pri = -1; for (long t = 0; t < 30_000; t += UberReader.CEGO_MS) if (t - lida >= UberReader.CEGO_MAX_MS) { lida = t; if (t >= ini && pri < 0) pri = t - ini; } ok(pri >= 0 && pri <= 5400 + 100, "pior caso " + pri); }
        // oferta parada na tela
        ok(UberReader.espera(800, 0) == 800 && UberReader.espera(800, 2) == 800 && UberReader.espera(800, 3) == 2200 && UberReader.espera(1800, 5) == 2200, "oferta já lida 3 vezes: 2,2 s");
        long aviso = 0; boolean lembrou = false; for (long t = 2200; t < 12_000; t += 2200 + 900) if (UberReader.lembrar(1, false, t + 1)) lembrou = true; ok(lembrou, "o 2º aviso continua saindo");
        System.out.println("ok 5.256: mapa parado " + antes + " -> " + agora + " leituras por hora");
    }
}
