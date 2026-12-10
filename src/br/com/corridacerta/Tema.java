package br.com.corridacerta;

/**
 * 5.147 (Eric, 08/12 19:15: "fundo preto é bem melhor que fundo branco, parece mais premium; bota um dourado, uma cor meio premium").
 * 5.170 (Eric, 09/12 21:54: "mesmo tom de cor... pode deixar idêntico", igual ao Gentilly): azul-marinho escuro e amarelo.
 * Antes (5.147): preto e dourado. Paleta única do app. Texto sobre o dourado (botões) é quase preto.
 */
public final class Tema {
    private Tema() {}
    public static final int BG = 0xff0b1322, CARD = 0xff132036, SOFT = 0xff1b2a45, LINE = 0xff253552,
            INK = 0xfff1f5f9, MUTED = 0xff94a3b8,
            GOLD = 0xfffacc15, GOLD_LIGHT = 0xfffde68a, GOLD_SOFT = 0xff302a12, ON_GOLD = 0xff0b1322,
            GOOD = 0xff4ade80, BAD = 0xfff87171, WARN = 0xfffb923c,
            HEAD = 0xff15284a, HEAD2 = 0xff0b1322, NAV = 0xff0e1829, DIM = 0xff64748b;
}
