package br.com.corridacerta;

import android.content.Context;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 5.179 (Eric, 10/12 07:03: "corrida com parada não é aceita, na 99 e no Rota, a menos que pague R$3 o km; se não for, é só recusar.
 * Coloca a opção já ativada, sempre"). A 99 mostra "1 parada(s)" e o Rota "→ 1 parada →". Conta o km rodado (busca + viagem).
 */
public final class Paradas {
    private Paradas() {}
    public static final int RATE_CENTS = 300;
    private static final Pattern P = Pattern.compile("(\\d+)\\s*paradas?(?:\\(s\\))?");

    /** Pura: quantas paradas a oferta tem (0 = nenhuma). */
    public static int count(String raw) {
        if (raw == null) return 0;
        Matcher m = P.matcher(Conecta.norm(raw)); int n = 0;
        while (m.find()) { try { n = Math.max(n, Integer.parseInt(m.group(1))); } catch (Exception ignored) { } }
        return n;
    }
    /** Pura: motivo para recusar, ou null. Com parada, só passa com R$3,00 por km rodado. */
    public static String block(String raw, long cents, double kmRodado) {
        int n = count(raw); if (n <= 0) return null;
        if (kmRodado > 0 && cents >= kmRodado * RATE_CENTS - 0.5) return null;
        return String.format(new Locale("pt", "BR"), "corrida com %d parada%s: %s (precisa R$3,00/km rodado)", n, n > 1 ? "s" : "", kmRodado > 0 ? String.format(new Locale("pt", "BR"), "R$%.2f/km", cents / 100.0 / kmRodado) : "km não lido");
    }
}
