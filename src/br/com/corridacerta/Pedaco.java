package br.com.corridacerta;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.GZIPInputStream;

/** 5.292 (Eric, 02/01 07:51: "por que a atualização pesa 49 MB? tem que baixar só a atualização"): de uma versão para a outra muda menos de 1 MB; o resto (a voz, a leitura de imagem)
 *  já está no celular. O servidor publica só os pedaços novos e a lista do que copiar; aqui o instalador é montado igualzinho ao original (conferido pelo SHA-256 antes de instalar). Sem Android. */
public final class Pedaco {
    private Pedaco() { }
    public static final int MAGIA = 0x43435031; // "CCP1"
    public interface Busca { /** Traz estes bytes do instalador inteiro, pela internet. */ byte[] traz(long de, int quantos) throws IOException; }
    /** Os arquivos de dentro do instalador: nome|crc|tamanho -> onde começam os dados. */
    public static Map<String, Long> indice(RandomAccessFile f) throws IOException {
        long len = f.length(); int cauda = (int) Math.min(len, 65557); byte[] b = new byte[cauda]; f.seek(len - cauda); f.readFully(b); int e = -1;
        for (int i = cauda - 22; i >= 0; i--) if (u4(b, i) == 0x06054b50L) { e = i; break; } if (e < 0) throw new IOException("instalador sem índice");
        int n = u2(b, e + 10); long tam = u4(b, e + 12), ini = u4(b, e + 16); if (ini + tam > len || tam > 20_000_000) throw new IOException("índice torto"); byte[] c = new byte[(int) tam]; f.seek(ini); f.readFully(c);
        Map<String, Long> m = new HashMap<>(); byte[] h = new byte[30]; int p = 0;
        for (int i = 0; i < n; i++) { if (u4(c, p) != 0x02014b50L) throw new IOException("índice torto"); long crc = u4(c, p + 16), cs = u4(c, p + 20), lo = u4(c, p + 42); int nl = u2(c, p + 28), xl = u2(c, p + 30), cl = u2(c, p + 32); String nome = new String(c, p + 46, nl, "UTF-8"); p += 46 + nl + xl + cl;
            f.seek(lo); f.readFully(h); m.put(chave(nome, crc, cs), lo + 30 + u2(h, 26) + u2(h, 28)); }
        return m; }
    static String chave(String nome, long crc, long tam) { return nome + "|" + crc + "|" + tam; }
    private static int u2(byte[] b, int i) { return b[i] & 255 | (b[i + 1] & 255) << 8; }
    private static long u4(byte[] b, int i) { return (u2(b, i) | (long) u2(b, i + 2) << 16) & 0xffffffffL; }
    /** Monta o instalador novo: copia do que está no celular e põe os pedaços novos. O que faltar no celular vem por "busca" (até "maxBusca" bytes). Devolve quantos bytes vieram por ela. */
    public static long monta(File pedaco, File instalado, File destino, long tamanho, Busca busca, long maxBusca) throws IOException {
        long veio = 0, feito = 0; byte[] b = new byte[65536];
        try (RandomAccessFile v = new RandomAccessFile(instalado, "r"); DataInputStream in = new DataInputStream(new BufferedInputStream(new GZIPInputStream(new FileInputStream(pedaco)), 65536)); OutputStream out = new FileOutputStream(destino)) {
            Map<String, Long> m = indice(v); if (in.readInt() != MAGIA) throw new IOException("pedaço de outro tipo");
            while (true) { int t = in.readUnsignedByte(); if (t == 2) break;
                if (t == 0) { int n = in.readInt(); if (n < 0) throw new IOException("pedaço torto"); feito += n; while (n > 0) { int k = in.read(b, 0, Math.min(n, b.length)); if (k < 0) throw new IOException("pedaço cortado"); out.write(b, 0, k); n -= k; } }
                else if (t == 1) { String nome = in.readUTF(); long crc = in.readInt() & 0xffffffffL, n = in.readInt() & 0xffffffffL; Long de = m.get(chave(nome, crc, n));
                    if (de != null) { v.seek(de); long falta = n; while (falta > 0) { int k = v.read(b, 0, (int) Math.min(falta, b.length)); if (k < 0) throw new IOException("instalado cortado"); out.write(b, 0, k); falta -= k; } }
                    else { veio += n; if (busca == null || veio > maxBusca) throw new IOException("mudou muita coisa"); byte[] x = busca.traz(feito, (int) n); if (x == null || x.length != n) throw new IOException("pedaço errado"); out.write(x); }
                    feito += n; }
                else throw new IOException("pedaço torto");
                if (tamanho > 0 && feito > tamanho) throw new IOException("passou do tamanho"); }
        }
        if (tamanho > 0 && feito != tamanho) throw new IOException("tamanho errado"); return veio; }
}
