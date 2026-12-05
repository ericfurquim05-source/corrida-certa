package br.com.corridacerta;

import android.content.Context;
import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 5.88 (Eric, 02/12 21:36): quando estou num bairro longe (ou em Estrela/Arroio do Meio) e a corrida me leva de volta
 *  para a parte central de Lajeado, aceita a partir de R$1,50/km rodado (busca + viagem), em vez de ficar 30 min parado.
 *  "Estou longe" = o embarque é num bairro da lista de longe e a busca é curta (até 4 km). */
public final class VoltaCentro {
    private VoltaCentro() { }
    public static final String PREF_LONGE = "volta_longe", PREF_CENTRO = "volta_centro", PREF_ON = "volta_on";
    public static final String DEFAULT_LONGE = "Floresta\nPlanalto\nCentenário\nConventos\nOlarias\nImigrantes\nCampestre\nNações\nMoinhos d'Água\nSão Bento\nEstrela (cidade)\nArroio do Meio (cidade)";
    public static final String DEFAULT_CENTRO = "Centro\nAmericano\nSão Cristóvão\nFlorestal\nAv. Benjamin Constant\nMontanha\nMoinhos\nUniversitário\nCarneiros"; // 5.103: + Montanha, Moinhos, Universitário, Carneiros
    public static final long RATE_CENTS = 160, MAX_PICKUP_KM_X10 = 40; // 5.103 (Eric, 04/12 21:25): volta pro centro a partir de R$1,60/km
    public static final String PREF_RATE = "volta_rate";
    /** R$/km da volta pro centro (Ajustes); load() do Negocia99 atualiza. */
    public static volatile long voltaRateCents = RATE_CENTS;
    private static final Pattern KM = Pattern.compile("\\((?:\\d+\\s*min\\s*)?(\\d+(?:[.,]\\d+)?)\\s*(km|m)\\)");
    private static final Pattern CUT = Pattern.compile("77promo|r\\$|aceitar|negocia|recusar|mapa do google|perfil essencial|corridas");

    static String norm(String s) {
        String n = Normalizer.normalize(s == null ? "" : s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
        return n.replace('\'', ' ').replace('’', ' ').replaceAll("\\bav\\.?\\s", "avenida ").replaceAll("\\s+", " ");
    }

    /** [embarque, destino, km até o embarque] a partir do texto da oferta (Rota 77 ou 99); null se não der para separar. */
    static String[] split(String raw) {
        String t = norm(raw).replace('\n', ' ');
        Matcher m = KM.matcher(t);
        int[] st = new int[2], en = new int[2]; double pick = -1; int n = 0;
        while (m.find() && n < 2) { st[n] = m.start(); en[n] = m.end(); if (n == 0) { pick = Double.parseDouble(m.group(1).replace(',', '.')); if ("m".equals(m.group(2))) pick /= 1000; } n++; }
        if (n < 2) return null;
        String a = t.substring(en[0], st[1]), b = t.substring(en[1]);
        Matcher c = CUT.matcher(b); if (c.find()) b = b.substring(0, c.start());
        if (b.length() > 160) b = b.substring(0, 160);
        return new String[]{a, b, String.valueOf(pick)};
    }

    /** Algum nome da lista aparece no trecho? Itens "(cidade)" só valem como cidade (", Estrela" ou "- Estrela"), nunca "Passo Estrela". */
    static String hit(String segment, String list) {
        if (segment == null || list == null) return null;
        for (String line : list.split("[\\n;]")) {
            String item = line.trim(); if (item.length() < 3) continue;
            boolean city = item.toLowerCase(Locale.ROOT).endsWith("(cidade)");
            String name = norm(city ? item.substring(0, item.lastIndexOf('(')) : item).trim(); if (name.isEmpty()) continue;
            String q = Pattern.quote(name);
            Pattern p = city ? Pattern.compile("(?:^|[,-]\\s*)(?<!passo )" + q + "\\b") : Pattern.compile("(?<![a-z])" + q + "(?![a-z])");
            if (p.matcher(segment).find()) return item.replace(" (cidade)", "");
        }
        return null;
    }

    /** Pura (testável): "volta de X para Y" quando embarca num lugar longe, com busca curta, e o destino é central; senão null. */
    public static String match(String raw, String longe, String centro) {
        String[] s = split(raw); if (s == null) return null;
        double pick = Double.parseDouble(s[2]); if (pick < 0 || pick * 10 > MAX_PICKUP_KM_X10) return null;
        String from = hit(s[0], longe); if (from == null) return null;
        if (hit(s[1], longe) != null) return null; // destino também longe: não é volta
        String to = hit(s[1], centro); if (to == null) return null;
        return "volta pro centro: " + from + " → " + to;
    }

    /** 5.100 (Eric, 04/12 19:40): destino num bairro longe (mesma lista do "longe") = a volta vem mais barata e às vezes demora;
     *  fora do pico só aceita a partir de R$1,90/km (a corrida grande a R$1,50 não vale para esses destinos). */
    public static final String PREF_LONGE_RATE = "destino_longe_rate", PREF_LONGE_ON = "destino_longe_on";
    public static final long LONGE_RATE_CENTS = 190;
    /** Pura (testável): nome do bairro longe do destino, ou null. */
    public static String farDestination(String raw, String longe) {
        String[] s = split(raw); if (s == null) return null;
        return hit(s[1], longe);
    }
    /** Piso em centavos/km para esta oferta (0 = não se aplica). */
    /** Simulação (testes): sem Android, usa as listas padrão. */
    public static boolean simDefaults = false;
    public static long longeFloor(Context c, String raw) {
        try {
            if (c == null) c = CopilotService.instance;
            if (c == null) return simDefaults && farDestination(raw, DEFAULT_LONGE) != null ? LONGE_RATE_CENTS : 0;
            android.content.SharedPreferences p = Store.prefs(c);
            if (!p.getBoolean(PREF_LONGE_ON, true)) return 0;
            return farDestination(raw, p.getString(PREF_LONGE, DEFAULT_LONGE)) != null ? p.getLong(PREF_LONGE_RATE, LONGE_RATE_CENTS) : 0;
        } catch (Throwable t) { return 0; }
    }

    public static String applies(Context c, String raw) {
        try {
            if (c == null) c = CopilotService.instance; if (c == null) return simDefaults ? match(raw, DEFAULT_LONGE, DEFAULT_CENTRO) : null;
            android.content.SharedPreferences p = Store.prefs(c);
            if (!p.getBoolean(PREF_ON, true)) return null;
            return match(raw, p.getString(PREF_LONGE, DEFAULT_LONGE), p.getString(PREF_CENTRO, DEFAULT_CENTRO));
        } catch (Throwable t) { return null; }
    }
}
