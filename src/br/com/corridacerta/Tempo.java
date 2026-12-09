package br.com.corridacerta;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 5.136 (Eric, 07/12 21:21: "o tempo agora é mais importante que o km; o tempo tem que pagar bem"). Escolheu: R$1,00 por minuto,
 *  sempre (pico e fora), e só o tempo decide. Vale na 99 e no Rota, com o minuto que a própria plataforma mostra (busca + viagem).
 *  Continuam: a corrida mínima (R$8,50; R$10 no pico), o piso de destino em bairro longe e o piso de segurança de R$1,10/km.
 *  5.137 (Eric, 07/12 21:34: "bairro longe tem que passar no tempo e no km, 1,90 no mínimo, até no pico"): o piso de bairro longe vale sempre.
 *  Abaixo de R$1,00/min: a partir de R$0,65/min negocia pedindo o valor do tempo; abaixo disso vai pro X/Recusar. */
public final class Tempo {
    private Tempo() { }
    public static volatile boolean on = false; // Negocia99.load liga pelo ajuste (padrão ligado); os testes antigos rodam com a regra por km
    public static volatile long rateCents = 100, negCents = 65;
    /** 5.142 (Eric, 08/12 11:43: "no mínimo R$0,90 o minuto fora do pico e R$1 no pico"): rateCents vale no pico, rateOffCents fora. */
    public static volatile long rateOffCents = 100;
    public static final String PREF_RATE_OFF = "tempo_rate_fora";
    /** 5.155 (Eric, 08/12 22:51: "no pico corridinha curta dá dinheiro; corrida que prende muito tempo não aceita no pico"): no pico só o km decide (R$2,60/km);
     *  fora do pico vale o tempo (R$1,10/min) ou o km, o mais perto. Parado no pico volta a valer o tempo. */
    public static boolean active() { return on && !(Negocia99.picoOn && Negocia99.peakNow && !Negocia99.idleNow); }
    public static long rateNow() { return Negocia99.picoOn && Negocia99.peakNow && !Negocia99.idleNow ? rateCents : rateOffCents; }
    public static final long KM_FLOOR_CENTS = 110; // minuto lido errado nunca faz aceitar corrida longa barata
    public static final String PREF_ON = "tempo_on", PREF_RATE = "tempo_rate", PREF_NEG = "tempo_neg";
    /** "9 min (4,57 km)", "(2,80 km)", "(8 min 3,6 km)", "4 min (850 m)". */
    private static final Pattern LEG = Pattern.compile("(?:(\\d{1,3})\\s*min(?:utos)?\\s*)?\\(\\s*(?:(\\d{1,3})\\s*min(?:utos)?\\s*)?(\\d{1,3}(?:[.,]\\d{1,3})?)\\s*(km|m)\\s*\\)");

    /** Pura: {minutos da busca, minutos da viagem, km da busca, km da viagem}, pelos dois primeiros trechos do texto da oferta.
     *  Trecho sem minutos (a busca do Rota) usa a velocidade do outro trecho. null se não der para ler com segurança. */
    public static double[] legs(String raw) {
        if (raw == null) return null;
        Matcher m = LEG.matcher(raw.toLowerCase(Locale.ROOT));
        double[] min = {-1, -1}, km = {-1, -1}; int n = 0;
        while (m.find() && n < 2) {
            String mm = m.group(1) != null ? m.group(1) : m.group(2);
            double k = Double.parseDouble(m.group(3).replace(',', '.')); if ("m".equals(m.group(4))) k /= 1000.0;
            km[n] = k; min[n] = mm == null ? -1 : Double.parseDouble(mm); n++;
        }
        if (n < 2 || km[1] <= 0 || km[0] < 0) return null;
        if (min[0] < 0 && min[1] < 0) return null;
        if (min[0] < 0) min[0] = km[1] > 0 ? Math.max(1, Math.round(km[0] * min[1] / km[1])) : -1;
        if (min[1] < 0) min[1] = km[0] > 0 ? Math.max(1, Math.round(km[1] * min[0] / km[0])) : -1;
        if (min[0] < 0 || min[1] <= 0) return null;
        double tot = min[0] + min[1], kt = km[0] + km[1];
        if (tot <= 0 || kt <= 0 || tot / kt < 0.4 || tot / kt > 8) return null; // minuto ou km lido errado
        for (int i = 0; i < 2; i++) if (km[i] >= 1 && (min[i] / km[i] < 0.5 || min[i] / km[i] > 6)) return null; // trecho com minuto que não bate com o km (leitura da imagem)
        return new double[]{min[0], min[1], km[0], km[1]};
    }

    /** Pura: quanto a corrida tem que pagar (centavos): R$/min × minutos, a mínima, o piso de bairro longe (R$/km) e o de segurança. */
    public static long need(double minutes, double km, long minFare, long longeCents) {
        long n = Math.max(minFare, (long) Math.ceil(minutes * rateNow() - 1e-6));
        if (km > 0) { if (longeCents > 0) n = Math.max(n, (long) Math.ceil(km * longeCents - 1e-6)); n = Math.max(n, (long) Math.ceil(km * KM_FLOOR_CENTS - 1e-6)); }
        return n;
    }
    public static long needCents(String raw, long minFare, long longeCents) { double[] l = legs(raw); return l == null ? -1 : need(l[0] + l[1], l[2] + l[3], minFare, longeCents); }
    /** Pura: a oferta paga pelo menos R$0,65 por minuto (vale pedir o valor do tempo)? */
    public static boolean worthAsking(long offerCents, double minutes) { return offerCents > 0 && minutes > 0 && offerCents >= minutes * negCents - 1e-6; }
    /** "R$0,97/min". */
    public static String perMin(long cents, double minutes) { return minutes > 0 ? String.format(new Locale("pt", "BR"), "R$%.2f/min", cents / 100.0 / minutes) : "R$?/min"; }
    public static String rateTxt() { return String.format(new Locale("pt", "BR"), "R$%.2f/min", rateNow() / 100.0); }
    public static String negTxt() { return String.format(new Locale("pt", "BR"), "R$%.2f/min", negCents / 100.0); }
    public static String brief(long cents, double minutes) { return Math.round(minutes) + " min, " + perMin(cents, minutes); }
}
