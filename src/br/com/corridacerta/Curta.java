package br.com.corridacerta;

import java.util.ArrayDeque;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 5.291 (Eric, 02/01 07:32: "abaixo de 10 pila tem que ser 2 critérios: tem que pagar R$1 o minuto e ficar acima de R$2 o km. Se passar nos dois, aceito. Se não passar, recuso"):
 *  corrida abaixo de R$10 (a partir de R$6) na 99 e no Rota. Minuto e km contam a busca e a viagem. Não negocia: passou, aceita; não passou, recusa. */
public final class Curta {
    private Curta() { }
    public static final String PREF_MIN = "curta_min_rate"; public static final int MIN_PADRAO = 100; /** Os testes antigos rodam com a regra de antes; Negocia99.load liga. */ public static volatile boolean on = false; public static volatile long minCents = MIN_PADRAO;
    /** Sem o minuto na tela. 5.293: era 2,8 e nas pequenas que pagam o km 1 de cada 4 aceitas não pagava o minuto; com 3,5 cai para 1 em 18 (265 ofertas do Rota dele). */ public static final double MIN_POR_KM = 3.5;
    private static final Pattern DEPOIS = Pattern.compile("\\(\\s*(\\d{1,3}(?:[.,]\\d{1,3})?)\\s*(km|m)\\s*\\)(?:\\s*(\\d{1,3})\\s*min)?");
    /** Pura: minutos da busca mais a viagem; -1 = não deu para ler. O Rota às vezes escreve o minuto depois do km, e não mostra o da busca. */
    public static double minutos(String raw, double km) {
        if (raw == null) return -1; double[] l = Tempo.legs(raw); if (l != null && perto(l[2] + l[3], km)) return l[0] + l[1];
        Matcher m = DEPOIS.matcher(raw.toLowerCase(Locale.ROOT)); double[] k = new double[2]; double t = -1; int n = 0; while (m.find() && n < 2) { k[n] = Double.parseDouble(m.group(1).replace(',', '.')); if ("m".equals(m.group(2))) k[n] /= 1000; if (n == 1 && m.group(3) != null) t = Double.parseDouble(m.group(3)); n++; }
        if (n < 2 || t <= 0 || k[1] <= 0 || !perto(k[0] + k[1], km) || t / k[1] > 12 || t / k[1] < 0.5) return -1; return t + Math.max(1, Math.round(k[0] * t / k[1]));
    }
    private static boolean perto(double a, double b) { return Math.abs(a - b) <= 0.06 + b * 0.02; }
    private static final ArrayDeque<double[]> LIDAS = new ArrayDeque<>(); // {km, minutos, quando}
    /** Guarda os minutos desta oferta, para todas as contas dela usarem o mesmo número. */
    public static void anota(String raw, double km) { if (!(km > 0)) return; double t = minutos(raw, km); long now = System.currentTimeMillis(); synchronized (LIDAS) { if (t <= 0) return; java.util.Iterator<double[]> i = LIDAS.iterator(); while (i.hasNext()) if (perto(i.next()[0], km)) i.remove(); LIDAS.addLast(new double[]{km, t, now}); while (LIDAS.size() > 30) LIDAS.removeFirst(); } }
    /** Os minutos que foram lidos, ou a conta pelo km. */
    public static double min(double km) { long now = System.currentTimeMillis(); double[] b = null; synchronized (LIDAS) { for (double[] x : LIDAS) if (now - x[2] < 90_000 && perto(x[0], km) && (b == null || Math.abs(x[0] - km) < Math.abs(b[0] - km))) b = x; } return b != null ? b[1] : km * MIN_POR_KM; }
    /** 5.294: os minutos desta oferta foram lidos na tela? */ public static boolean leu(double km) { long now = System.currentTimeMillis(); synchronized (LIDAS) { for (double[] x : LIDAS) if (now - x[2] < 90_000 && perto(x[0], km)) return true; } return false; }
    public static boolean pequena(long cents) { return on && cents > 0 && cents < Negocia99.REGUA_MIN_CENTS; }
    /** Pura: passa nos dois? */
    public static boolean passa(long cents, double km, double min, long porKm, long porMin) { return km > 0 && cents >= Negocia99.REGUA_CURTA_MIN && cents >= km * porKm - 1e-6 && cents >= min * porMin - 1e-6; }
    public static boolean ok(long cents, double km) { return km > 0 && passa(cents, km, min(km), Negocia99.curtaCents, minCents); }
    public static String regra() { return "abaixo de R$10, " + Negocia99.money(Negocia99.curtaCents) + "/km e " + Negocia99.money(minCents) + "/min"; }
    public static String conta(long cents, double km) { double m = min(km); return Negocia99.money(cents) + ": " + Negocia99.money(Math.round(cents / km)) + "/km e " + Negocia99.money(Math.round(cents / Math.max(1, m))) + "/min (" + Math.round(m) + (leu(km) ? " min)" : " min calculados, não estavam na tela)"); }
}
