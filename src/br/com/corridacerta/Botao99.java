package br.com.corridacerta;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** 5.292 (Eric, 02/01 07:47: R$8,80 paga no dinheiro, "99 boa, aceita. O aceite é automático, não precisa falar"): a leitura da foto trouxe o cartão inteiro menos a palavra
 *  "Aceitar". O botão da 99 é uma faixa amarela larga: agora o app acha o botão pela cor quando a palavra não vem. */
public final class Botao99 {
    private Botao99() { }
    public static final int W = 72, H = 156;
    private static final Pattern PERNA = Pattern.compile("\\d\\s*k?m\\s*\\)");
    /** Pura: amarelo do botão, aceso ou meio apagado. */
    public static boolean amarelo(int p) { int r = p >> 16 & 255, g = p >> 8 & 255, b = p & 255, mx = Math.max(r, Math.max(g, b)), mn = Math.min(r, Math.min(g, b)); if (mx < 90 || mx - mn < mx * 0.65) return false; if (mx != r && mx != g || mn != b) return false; double h = r >= g ? 60.0 * (g - b) / (mx - mn) : 120 - 60.0 * (r - b) / (mx - mn); return h >= 40 && h <= 65; }
    /** Pura: a faixa do botão {esquerda, cima, direita, baixo} na grade W x H; null se não tem ou se tem mais de uma. */
    public static int[] faixa(int[] px) {
        int[] out = null; int ini = -1, l = W, r = 0; if (px == null || px.length < W * H) return null;
        for (int y = 0; y <= H; y++) { int a = -1, z = -1, n = 0; if (y < H) for (int x = 0; x < W; x++) if (amarelo(px[y * W + x])) { if (a < 0) a = x; z = x; n++; }
            boolean ok = n > 0 && z - a + 1 >= W * 0.55 && n >= (z - a + 1) * 0.45; if (ok) { if (ini < 0) { ini = y; l = W; r = 0; } l = Math.min(l, a); r = Math.max(r, z); continue; }
            if (ini >= 0) { int alt = y - ini; if (alt >= 4 && alt <= 15) { if (out != null) return null; out = new int[]{l, ini, r + 1, y}; } ini = -1; } }
        return out; }
    /** Pura: a faixa, na tela, vira a linha "Aceitar" quando a leitura perdeu a palavra. Só abaixo dos dois trechos da corrida, e nunca se já tem outro botão lido. Devolve a caixa ou null. */
    public static int[] falta(List<String> lines, List<int[]> boxes, int[] faixa) {
        if (faixa == null || lines == null) return null; int n = 0, baixo = -1;
        for (int i = 0; i < lines.size() && i < boxes.size(); i++) { String t = Receipt99.normalized(lines.get(i)); if (t.contains("aceit") || t.contains("confirmar") || t.contains("escolher") || t.contains("iniciar") || t.contains("finalizar") || t.contains("cheguei") || t.contains("expirou")) return null;
            if (PERNA.matcher(t).find()) { n++; if (boxes.get(i) != null) baixo = Math.max(baixo, boxes.get(i)[3]); } }
        return n >= 2 && baixo > 0 && faixa[1] >= baixo ? faixa : null; }
}
