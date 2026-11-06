package br.com.corridacerta.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lê os textos que aparecem na tela da oferta (Uber, 99, inDrive) e extrai
 * valor, tempo/distância de busca e de viagem, nota do passageiro e alertas.
 *
 * Não depende do layout interno dos apps: trabalha só com o texto visível,
 * por isso continua funcionando quando os apps mudam de visual.
 */
public final class OfferParser {

    private OfferParser() {}

    // ---------- Plataforma pelo nome do pacote ----------
    public static String platformFor(String pkg) {
        if (pkg == null) return null;
        String p = pkg.toLowerCase(Locale.ROOT);
        if (p.startsWith("com.ubercab.driver")) return Offer.UBER;
        if (p.startsWith("com.app99") || (p.contains("99") && (p.contains("driver") || p.contains("motorista")))) return Offer.P99;
        if (p.contains("indriver")) return Offer.INDRIVE;
        return null;
    }

    // ---------- Padrões ----------
    private static final String DUR = "(?:(\\d{1,2})\\s*h(?:oras?|rs?)?\\s*)?(\\d{1,3})\\s*min(?:utos?|s)?\\.?";
    private static final String DIST = "(\\d{1,3}(?:[.,]\\d{1,2})?)\\s*(km|m)\\b";
    // separador entre tempo e distância: símbolos ou poucas palavras ("de distância", "de viagem"), nunca outro número
    private static final String SEP = "[^\\d]{0,25}?";

    // "6 min (2,4 km)"  |  "57 minutos (41,0 km)"  |  "3 min · 1,2 km"
    private static final Pattern DUR_THEN_DIST = Pattern.compile(DUR + SEP + "\\(?\\s*" + DIST + "\\s*\\)?", Pattern.CASE_INSENSITIVE);
    // "1,2 km · 3 min"  |  "1,2 km (3 min)"
    private static final Pattern DIST_THEN_DUR = Pattern.compile(DIST + SEP + "\\(?\\s*" + DUR + "\\s*\\)?", Pattern.CASE_INSENSITIVE);

    private static final Pattern PRICE = Pattern.compile("R\\$\\s*([\\d.,]+)");

    private static final Pattern RATING_WITH_COUNT = Pattern.compile("(?<![\\d.,$])([1-5][.,]\\d{1,2})\\s*\\(\\s*([\\d.]+)\\s*\\)");
    private static final Pattern RATING_STAR = Pattern.compile("[★⭐]\\s*([1-5][.,]\\d{1,2})");
    private static final Pattern RATING_NOTA = Pattern.compile("(?i)nota\\s*:?\\s*([1-5][.,]\\d{1,2})");
    private static final Pattern RATING_LOOSE = Pattern.compile("(?<![\\d.,$])([3-5][.,]\\d{2})(?![\\d.,]|\\s*(?:km|min|/|%|x|h\\b))");

    private static final Pattern ACCEPT = Pattern.compile("(?i)(aceitar|selecionar|aceite|toque para aceitar|confirmar corrida|nova corrida|nova solicita|nova viagem|recusar)");
    private static final Pattern STOP = Pattern.compile("(?i)\\bparadas?\\b");
    private static final Pattern NEW_PAX = Pattern.compile("(?i)(passageiro novo|novo passageiro|novo usu[aá]rio|iniciante|primeira viagem|sem avalia)");
    private static final Pattern CASH = Pattern.compile("(?i)\\bdinheiro\\b");
    private static final Pattern LONG = Pattern.compile("(?i)viagem longa");
    private static final Pattern EXCL = Pattern.compile("(?i)exclusiv");
    private static final Pattern MARKET = Pattern.compile("(?i)(supermercado|hipermercado|atacad|mercado |assa[ií]|carrefour|atacad[aã]o)");
    private static final Pattern ADDRESS = Pattern.compile("(?i)^(r\\.|rua|av\\.?|avenida|al\\.|alameda|rod\\.|rodovia|estr\\.|estrada|pra[cç]a|p[cç]a\\.?|travessa|tv\\.|largo|via|setor|quadra|qd\\.?)\\s");

    /** Categorias conhecidas: o texto procurado e o rótulo que aparece no app. */
    private static final String[][] CATEGORIES = {
            {"uber\\s*black", "Black"}, {"uberx|uber\\s+x\\b", "UberX"}, {"priority", "Priority"},
            {"comfort", "Comfort"}, {"uber\\s*flash|\\bflash\\b", "Flash"}, {"uber\\s*moto", "Moto"},
            {"juntos", "Juntos"}, {"envios", "Envios"},
            {"99\\s*pop|\\bpop\\b", "99Pop"}, {"99\\s*taxi|\\btáxi\\b|\\btaxi\\b", "99Taxi"},
            {"negocia", "99Negocia"}, {"99\\s*moto", "99Moto"}, {"entrega", "Entrega"},
            {"\\bblack\\b", "Black"},
    };

    // ---------- API ----------

    /** Devolve a oferta ou null se a tela não parece uma oferta de corrida. */
    public static Offer parse(String platform, List<String> rawTexts) {
        if (rawTexts == null || rawTexts.isEmpty()) return null;
        List<String> texts = new java.util.ArrayList<>(rawTexts.size());
        for (String t : rawTexts) texts.add(normalize(t));
        String joined = String.join("\n", texts);
        boolean hasAccept = ACCEPT.matcher(joined).find();

        // Tela com várias ofertas (ex.: lista "Solicitações" da 99): lê um cartão por vez,
        // do valor de um até o valor do próximo, para não misturar km de uma com valor de outra.
        List<int[]> prices = pricePositions(joined);
        if (prices.size() >= 2) {
            for (int i = 0; i < prices.size(); i++) {
                int st = prices.get(i)[0];
                int a = joined.lastIndexOf('\n', Math.max(0, st - 1));
                int b = a > 0 ? joined.lastIndexOf('\n', a - 1) : -1;
                int from = a < 0 ? 0 : b + 1;                    // inclui a linha de cima (categoria)
                int to = i + 1 < prices.size() ? prices.get(i + 1)[0] : joined.length();
                Offer o = parseSegment(platform, java.util.Arrays.asList(joined.substring(from, to).split("\n")), hasAccept);
                if (o != null) return o;
            }
            return null;
        }
        return parseSegment(platform, texts, hasAccept);
    }

    /** Posições dos valores "de corrida" (ignora "+R$ 3,00" de bônus e "R$ 1,22/km"). */
    static List<int[]> pricePositions(String s) {
        List<int[]> out = new ArrayList<>();
        Matcher m = PRICE.matcher(s);
        while (m.find()) {
            int k = m.start() - 1;
            while (k >= 0 && s.charAt(k) == ' ') k--;
            if (k >= 0 && s.charAt(k) == '+') continue;
            if (s.substring(m.end()).matches("(?s)^\\s*/.*")) continue;
            Double v = num(m.group(1));
            if (v == null || v <= 0) continue;
            out.add(new int[]{m.start(), m.end()});
        }
        return out;
    }

    private static Offer parseSegment(String platform, List<String> texts, boolean hasAccept) {
        String joined = String.join("\n", texts);
        Double price = findPrice(joined);
        // nenhuma corrida custa menos de R$ 4: valor menor é leitura errada (ex.: "R$0,67" de outro campo)
        if (price == null || price < 4 || price > 5000) return null;

        List<double[]> legs = findLegs(joined); // cada item: {min, km}
        if (legs.isEmpty()) return null;
        if (legs.size() < 2 && !hasAccept) return null;

        Offer o = new Offer();
        o.platform = platform;
        o.price = price;
        if (legs.size() == 1) {
            o.tripMin = legs.get(0)[0];
            o.tripKm = legs.get(0)[1];
            o.partial = true;
        } else {
            o.pickupMin = legs.get(0)[0];
            o.pickupKm = legs.get(0)[1];
            for (int i = 1; i < legs.size(); i++) { // trechos extras = paradas
                o.tripMin += legs.get(i)[0];
                o.tripKm += legs.get(i)[1];
            }
        }

        fixKm(o, joined);
        findRating(joined, o);
        o.category = findCategory(joined);
        o.hasStop = STOP.matcher(joined).find() || legs.size() > 2;
        o.newPassenger = NEW_PAX.matcher(joined).find() || (o.ratingCount >= 0 && o.ratingCount < 10);
        o.cash = CASH.matcher(joined).find();
        o.longTrip = LONG.matcher(joined).find();
        o.exclusive = EXCL.matcher(joined).find();
        o.marketPickup = MARKET.matcher(joined).find();
        for (String t : texts) {
            String s = t.trim();
            if (ADDRESS.matcher(s).find() && o.addresses.size() < 2 && !o.addresses.contains(s)) o.addresses.add(s);
        }
        return o;
    }

    // ---------- Helpers ----------

    private static final Pattern RS_PER_KM = Pattern.compile("R\\$\\s*(\\d{1,2}[.,]\\d{1,2})\\s*/\\s*km");

    /**
     * Confere os km lidos. Às vezes o app de corrida entrega "3,6" quebrado e vira 36.
     * 1) km impossível para o tempo (mais de 150 km/h) → provavelmente perdeu a vírgula: divide por 10.
     * 2) Se a tela mostra o R$/km do próprio app (99: "R$1,22/km", Uber: "R$1,48/km aprox."),
     *    o total de km tem que bater com valor ÷ R$/km; se não bater, usa o do app.
     */
    static void fixKm(Offer o, String joined) {
        if (o.pickupMin > 0 && o.pickupKm >= 10 && o.pickupKm / o.pickupMin > 2.5) { o.pickupKm /= 10; o.kmCorrected = true; }
        if (o.tripMin > 0 && o.tripKm >= 10 && o.tripKm / o.tripMin > 2.5) { o.tripKm /= 10; o.kmCorrected = true; }
        Matcher m = RS_PER_KM.matcher(joined);
        if (!m.find()) return;
        Double rate = num(m.group(1));
        if (rate == null || rate <= 0) return;
        o.platformRsKm = rate;
        double implied = o.price / rate;
        double total = o.pickupKm + o.tripKm;
        if (implied <= 0 || total <= 0 || Math.abs(total - implied) / implied <= 0.15) return;
        // tenta consertar só a viagem; se a busca sozinha já passa do total, escala os dois
        if (o.pickupKm > 0 && o.pickupKm < implied) {
            o.tripKm = implied - o.pickupKm;
        } else {
            double k = implied / total;
            o.pickupKm *= k;
            o.tripKm *= k;
        }
        o.kmCorrected = true;
    }

    static Double findPrice(String s) {
        Matcher m = PRICE.matcher(s);
        while (m.find()) {
            // ignora "+R$ 3,00" (bônus) e "R$ 1,48/km"
            int st = m.start();
            int k = st - 1;
            while (k >= 0 && s.charAt(k) == ' ') k--;
            if (k >= 0 && s.charAt(k) == '+') continue;
            String rest = s.substring(m.end());
            if (rest.matches("(?s)^\\s*/.*")) continue;
            Double v = num(m.group(1));
            if (v != null && v > 0) return v;
        }
        return null;
    }

    static List<double[]> findLegs(String s) {
        List<int[]> spans = new ArrayList<>();
        List<double[]> vals = new ArrayList<>();
        collect(DUR_THEN_DIST.matcher(s), true, spans, vals);
        collect(DIST_THEN_DUR.matcher(s), false, spans, vals);

        // ordena pela posição no texto e remove sobreposições
        Integer[] idx = new Integer[spans.size()];
        for (int i = 0; i < idx.length; i++) idx[i] = i;
        java.util.Arrays.sort(idx, (a, b) -> spans.get(a)[0] != spans.get(b)[0]
                ? Integer.compare(spans.get(a)[0], spans.get(b)[0])
                : Integer.compare(spans.get(b)[1], spans.get(a)[1]));
        List<double[]> out = new ArrayList<>();
        int lastEnd = -1;
        for (Integer i : idx) {
            int[] sp = spans.get(i);
            if (sp[0] < lastEnd) continue;
            out.add(vals.get(i));
            lastEnd = sp[1];
        }
        return out;
    }

    private static void collect(Matcher m, boolean durFirst, List<int[]> spans, List<double[]> vals) {
        while (m.find()) {
            String h, mi, d, unit;
            if (durFirst) { h = m.group(1); mi = m.group(2); d = m.group(3); unit = m.group(4); }
            else { d = m.group(1); unit = m.group(2); h = m.group(3); mi = m.group(4); }
            double min = (h != null ? Integer.parseInt(h) * 60 : 0) + Integer.parseInt(mi);
            Double km = num(d);
            if (km == null) continue;
            if ("m".equalsIgnoreCase(unit)) km = km / 1000.0;
            if (km > 500 || min > 600) continue;
            spans.add(new int[]{m.start(), m.end()});
            vals.add(new double[]{min, km});
        }
    }

    static void findRating(String s, Offer o) {
        Matcher m = RATING_WITH_COUNT.matcher(s);
        while (m.find()) {
            if (precededByMoney(s, m.start())) continue;
            o.rating = num(m.group(1));
            Double c = num(m.group(2).replace(".", ""));
            o.ratingCount = c == null ? -1 : (int) Math.round(c);
            return;
        }
        for (Pattern p : new Pattern[]{RATING_STAR, RATING_NOTA, RATING_LOOSE}) {
            m = p.matcher(s);
            while (m.find()) {
                if (precededByMoney(s, m.start(1))) continue;
                Double v = num(m.group(1));
                if (v != null && v >= 1 && v <= 5) { o.rating = v; return; }
            }
        }
    }

    private static boolean precededByMoney(String s, int pos) {
        String before = s.substring(Math.max(0, pos - 4), pos).replace(" ", "");
        return before.endsWith("R$") || before.endsWith("+") || before.endsWith("$");
    }

    static String findCategory(String s) {
        String low = s.toLowerCase(Locale.forLanguageTag("pt-BR"));
        for (String[] c : CATEGORIES) {
            if (Pattern.compile(c[0]).matcher(low).find()) return c[1];
        }
        return null;
    }

    /**
     * Os apps usam espaços "especiais" (sem quebra, finos) e caracteres invisíveis:
     * o Uber escreve "R$\u00a019,37" e "11\u00a0min". Troca tudo por espaço comum.
     */
    public static String normalize(String t) {
        if (t == null) return "";
        return t.replaceAll("[\\u00A0\\u2000-\\u200A\\u202F\\u205F\\u3000]", " ")
                .replaceAll("[\\u200B-\\u200F\\u2060\\uFEFF]", "");
    }

    /** "1.234,56" → 1234.56 · "2,4" → 2.4 · "2.4" → 2.4 */
    public static Double num(String raw) {
        if (raw == null) return null;
        String t = raw.trim().replaceAll("[.,]+$", "");
        if (t.isEmpty()) return null;
        try {
            if (t.contains(",")) return Double.parseDouble(t.replace(".", "").replace(",", "."));
            if (t.matches("\\d+\\.\\d{1,2}")) return Double.parseDouble(t);
            return Double.parseDouble(t.replace(".", ""));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
