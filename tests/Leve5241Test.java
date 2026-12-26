import br.com.corridacerta.*;
import java.nio.file.*;
/** 5.241 (Eric, 24/12 21:32: "com os 3 aplicativos ligados meu celular trava demais"). */
public class Leve5241Test {
    static int n; static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); n++; }
    public static void main(String[] a) throws Exception {
        int w = UberReader.MINI_W, h = UberReader.MINI_H; int[] mapa = new int[w * h]; for (int i = 0; i < mapa.length; i++) mapa[i] = 0xFF000000 | (i * 7919 & 0x7F7F7F);
        int[] igual = mapa.clone(); for (int i = 0; i < 10; i++) igual[i] ^= 0x808080; // só o relógio mudou
        ok(UberReader.mesmaTela(mapa, igual), "relógio mudando não pede leitura nova");
        for (int linhas : new int[]{4, 12, 30}) { int[] c = mapa.clone(); for (int i = c.length - linhas * w; i < c.length; i++) c[i] = 0xFFFFFFFF; ok(!UberReader.mesmaTela(c, mapa), "cartão de " + linhas + " linhas é lido"); }
        ok(UberReader.poupa(igual, mapa, false, 900), "tela parada e sem oferta: poupa");
        ok(!UberReader.poupa(igual, mapa, true, 900), "com oferta na tela lê sempre (2º aviso e X)");
        ok(!UberReader.poupa(igual, mapa, false, 4000), "a cada 4 s lê de qualquer jeito");
        ok(!UberReader.poupa(igual, null, false, 900) && !UberReader.poupa(igual, mapa, false, -5), "sem referência lê");
        ok(UberReader.temCartao("R$ 12 | Aceitar") && !UberReader.temCartao("R$ 22,01 | Você está online"), "reconhece cartão");
        ok(!UberReader.destrava(true, true, 5000) && UberReader.destrava(true, true, 8001) && UberReader.destrava(true, false, 3001) && !UberReader.destrava(false, false, 9000), "leitura lenta não ganha outra por cima");
        String u = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/UberReader.java")), "UTF-8");
        ok(u.contains("NO_ACCEPT = true") && u.contains("if (id != ocrId) return;"), "Uber: aceite é no dedo");
        System.out.println("Leve5241Test ok " + n);
    }
}
