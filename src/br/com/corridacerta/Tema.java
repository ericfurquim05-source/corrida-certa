package br.com.corridacerta;

/**
 * 5.147 (Eric, 08/12 19:15: "fundo preto é bem melhor que fundo branco, parece mais premium; bota um dourado, uma cor meio premium").
 * Paleta única do app: preto, cartões grafite e dourado. Texto sobre o dourado (botões) é quase preto.
 */
public final class Tema {
    private Tema() {}
    public static final int BG = 0xff0a0a0c, CARD = 0xff151518, SOFT = 0xff1e1e23, LINE = 0xff2a2a31,
            INK = 0xfff4f0e6, MUTED = 0xff9d988c,
            GOLD = 0xffd4af37, GOLD_LIGHT = 0xffe9cf7a, GOLD_SOFT = 0xff2a2314, ON_GOLD = 0xff15120a,
            GOOD = 0xff4ade80, BAD = 0xfff87171, WARN = 0xfffbbf24,
            HEAD = 0xff1b170e, HEAD2 = 0xff0a0a0c, NAV = 0xff0f0f12, DIM = 0xff6b675e;
}
