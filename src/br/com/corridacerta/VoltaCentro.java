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
    public static final String DEFAULT_LONGE = "Floresta\nPlanalto\nCentenário\nConventos\nOlarias\nImigrantes\nCampestre\nNações\nMoinhos d'Água\nSão Bento\nSanto Antônio\nJardim do Cedro\nEstrela (cidade)\nArroio do Meio (cidade)"; // 5.124: + Santo Antônio, Jardim do Cedro
    public static final String DEFAULT_CENTRO = "Centro\nAmericano\nSão Cristóvão\nFlorestal\nAv. Benjamin Constant\nMontanha\nMoinhos\nUniversitário\nCarneiros\nHidráulica"; // 5.124: + Hidráulica // 5.103: + Montanha, Moinhos, Universitário, Carneiros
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
        int[] st = new int[2], en = new int[2]; double pick = -1, trip = -1; int n = 0;
        while (m.find() && n < 2) { st[n] = m.start(); en[n] = m.end(); double v = Double.parseDouble(m.group(1).replace(',', '.')); if ("m".equals(m.group(2))) v /= 1000; if (n == 0) pick = v; else trip = v; n++; }
        if (n < 2) return null;
        String a = t.substring(en[0], st[1]), b = t.substring(en[1]);
        Matcher c = CUT.matcher(b); if (c.find()) b = b.substring(0, c.start());
        if (b.length() > 160) b = b.substring(0, 160);
        return new String[]{a, b, String.valueOf(pick), String.valueOf(trip)};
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

    /** 5.165 (Eric, 09/12 12:57, na UPA do Moinhos d'Água: Jardim do Cedro → "SAE Lajeado, Rua Pi..." não aceitou): a 99 corta o endereço e o
     *  bairro do destino some. Sem bairro no texto: o mapa das ruas decide (até 3 km do Centro = centro); sem achar no mapa, destino em Lajeado
     *  com viagem de até 7 km conta como volta (bairro longe ou outra cidade escrita no destino nunca). */
    static String unknownDest(String seg, double tripKm) {
        if (seg == null) return null;
        String n = norm(seg);
        if (n.matches(".*\\b(estrela|arroio do meio|cruzeiro do sul|santa clara|forquetinha|marques de souza|colinas|teutonia|venancio aires|bom retiro)\\b.*")) return null;
        try { double[] p = Mapa.point(seg, "Lajeado"); if (p != null) { double d = Geo.distKm(p[0], p[1], CENTRO_LAT, CENTRO_LON); return d < 3.0 ? "perto do Centro (mapa, " + String.format(Locale.ROOT, "%.1f", d).replace('.', ',') + " km)" : null; } } catch (Throwable ignored) { }
        return tripKm > 0 && tripKm <= 7.0 ? "destino sem bairro no texto (" + String.format(Locale.ROOT, "%.1f", tripKm).replace('.', ',') + " km)" : null;
    }
    /** Pura (testável): "volta de X para Y" quando embarca num lugar longe, com busca curta, e o destino é central; senão null. */
    public static String match(String raw, String longe, String centro) {
        String[] s = split(raw); if (s == null) return null;
        double pick = Double.parseDouble(s[2]); if (pick < 0 || pick * 10 > MAX_PICKUP_KM_X10) return null;
        String from = hit(s[0], longe); if (from == null) return null;
        if (hit(s[1], longe) != null) return null; // destino também longe: não é volta
        String to = hit(s[1], centro); if (to == null) to = unknownDest(s[1], Double.parseDouble(s[3])); if (to == null) return null;
        return "volta pro centro: " + from + " → " + to;
    }

    /** 5.100 (Eric, 04/12 19:40): destino num bairro longe (mesma lista do "longe") = a volta vem mais barata e às vezes demora;
     *  fora do pico só aceita a partir de R$1,90/km (a corrida grande a R$1,50 não vale para esses destinos). */
    public static final String PREF_LONGE_RATE = "destino_longe_rate", PREF_LONGE_ON = "destino_longe_on";
    public static final long LONGE_RATE_CENTS = 190;
    /** Pura (testável): nome do bairro longe do destino, ou null. */
    public static String farDestination(String raw, String longe) {
        String[] s = split(raw); if (s == null) return null;
        String h = hit(s[1], longe); if (h != null) return h;
        return cityAddress99(raw, longe, Double.parseDouble(s[2]));
    }
    /** 5.145 (Eric, 08/12 13:51: aceitou na 99 R$11,5x, 12 min, ~R$1,40/km pro Centro de Estrela). Na 99 o texto vem da imagem fora de ordem
     *  ("... r$ 9,36 rua carlos von kozeritz, 79, centro estrela aceitar por ..."): o destino fica depois de um "R$" e o trecho do destino era cortado,
     *  e "centro estrela" vem sem vírgula. Só na 99 (sem "recusar"), só cidades da lista "(cidade)", só num endereço (rua/av... , cidade) e com o
     *  embarque perto (até 4 km); se o carro está nessa cidade (GPS ou deixou alguém lá há pouco), não dá pra saber qual é o destino: não marca. */
    static String cityAddress99(String raw, String longe, double pickKm) {
        if (raw == null || longe == null || pickKm < 0 || pickKm > 4) return null;
        String t = norm(raw).replace('\n', ' ');
        if (t.contains("recusar")) return null; // Rota: o trecho do destino é confiável
        for (String line : longe.split("[\\n;]")) {
            String item = line.trim(); if (!item.toLowerCase(Locale.ROOT).endsWith("(cidade)")) continue;
            String name = norm(item.substring(0, item.lastIndexOf('('))).trim(); if (name.length() < 3) continue;
            Pattern p = Pattern.compile("(?:\\brua|\\br\\.|\\bavenida|\\btravessa|\\brodovia|\\bestr\\.|\\bestrada|\\bbr-\\d|\\brs-\\d)[^,]{1,60},(?:[^,]{0,40},)?\\s*(?:[a-z][a-z ]{1,28}?\\s+)?(?<!passo )(?<!rua )(?<!r\\. )(?<!avenida )(?<!travessa )" + Pattern.quote(name) + "\\b(?!\\s*-\\s*rede)");
            if (!p.matcher(t).find()) continue;
            String city = item.replace(" (cidade)", "");
            String here = Geo.hereFresh() ? hereFar(Geo.hereText, longe) : null; if (city.equals(here)) return null;
            if (city.equals(lastFarDrop) && System.currentTimeMillis() - lastFarDropAt < FAR_DROP_MS) return null;
            return city;
        }
        return cityByMap99(raw, longe, pickKm);
    }
    /**
     * 5.148 (Eric, 08/12 20:26: aceitou R$9,74→R$10,23 pra "Rua João Inácio Sulzbach, 1375, Estados" — Estrela — e ficou preso lá).
     * A 99 muitas vezes nem escreve a cidade. Pelo mapa do Vale: cada endereço da oferta vira ponto; o embarque é o mais perto do carro
     * (até a busca + 1,5 km); se o outro (o destino) fica numa cidade "(cidade)" da lista, é bairro longe. Sem GPS: basta um endereço
     * numa cidade da lista que não seja a cidade onde o carro está (na dúvida, fica exigente).
     */
    static String cityByMap99(String t, String longe, double pickKm) {
        try {
            android.content.Context c = CopilotService.instance; if (c != null) Mapa.ensure(c);
            java.util.Set<String> far = new java.util.HashSet<>();
            for (String line : longe.split("[\\n;]")) { String item = line.trim(); if (item.toLowerCase(Locale.ROOT).endsWith("(cidade)")) far.add(norm(item.substring(0, item.lastIndexOf('('))).trim()); }
            if (far.isEmpty()) return null;
            boolean live = Geo.live(); String here = live ? Mapa.cityNear(Geo.lat, Geo.lon) : null; if (here == null) here = "Lajeado";
            java.util.List<double[]> pts = new java.util.ArrayList<>(); java.util.List<String> cities = new java.util.ArrayList<>();
            for (String a : Mapa.addresses(t)) { String cy = Mapa.cityOf(a, here); double[] p = Mapa.point(a, here); if (cy == null || p == null) continue; pts.add(p); cities.add(cy); }
            if (pts.isEmpty()) return null;
            if (live) {
                double[] d = Geo.pickDest(pts, Geo.lat, Geo.lon, pickKm);
                if (d == null) return null;
                for (int i = 0; i < pts.size(); i++) if (pts.get(i) == d || (pts.get(i)[0] == d[0] && pts.get(i)[1] == d[1])) { String cy = cities.get(i); return far.contains(norm(cy)) && !norm(cy).equals(norm(here)) ? cy : null; }
                return null;
            }
            for (String cy : cities) if (far.contains(norm(cy)) && !norm(cy).equals(norm(here))) return cy;
        } catch (Throwable ignored) { }
        return null;
    }
    /** Piso em centavos/km para esta oferta (0 = não se aplica). */
    /** Simulação (testes): sem Android, usa as listas padrão. */
    public static boolean simDefaults = false;
    public static long longeFloor(Context c, String raw) {
        try {
            if (c == null) c = CopilotService.instance;
            if (Alertas.lista280(c)) return 0; // 5.170: destino longe agora é "local da lista" (R$2,80/km, só o km), não a regra de tempo E km
            if (c == null) return simDefaults && farDestination(raw, DEFAULT_LONGE) != null ? LONGE_RATE_CENTS : 0;
            android.content.SharedPreferences p = Store.prefs(c);
            if (!p.getBoolean(PREF_LONGE_ON, true)) return 0;
            return farDestination(raw, p.getString(PREF_LONGE, DEFAULT_LONGE)) != null ? p.getLong(PREF_LONGE_RATE, LONGE_RATE_CENTS) : 0;
        } catch (Throwable t) { return 0; }
    }

    /** 5.122 (Eric, 07/12: "quando eu tô num bairro longe ele tem que identificar"): onde o último passageiro aceito ia descer, se era bairro longe.
     *  Por até 90 min depois do aceite, a próxima oferta com busca curta conta como "volta" mesmo que o embarque seja num bairro fora da lista. */
    public static volatile String lastFarDrop; public static volatile long lastFarDropAt;
    public static final long FAR_DROP_MS = 90 * 60_000L;
    public static void noteAccepted(Context c, String raw, long now) {
        try { String l = DEFAULT_LONGE; if (c != null) l = Store.prefs(c).getString(PREF_LONGE, DEFAULT_LONGE); String f = farDestination(raw, l); lastFarDrop = f; lastFarDropAt = f == null ? 0 : now; } catch (Throwable ignored) { }
    }
    /** Pura (testável): como match, mas aceitando o "deixei alguém em X há pouco" como lugar de partida. */
    public static String match(String raw, String longe, String centro, String recentFar, long recentAt, long now) {
        String m = match(raw, longe, centro); if (m != null) return m;
        if (recentFar == null || recentAt <= 0 || now - recentAt > FAR_DROP_MS) return null;
        String[] s = split(raw); if (s == null) return null;
        double pick = Double.parseDouble(s[2]); if (pick < 0 || pick * 10 > MAX_PICKUP_KM_X10) return null;
        if (hit(s[1], longe) != null) return null;
        String to = hit(s[1], centro); if (to == null) to = unknownDest(s[1], Double.parseDouble(s[3])); if (to == null) return null;
        return "volta pro centro: você está em " + recentFar + " → " + to;
    }

    /** 5.162 (Eric, 09/12 08:19: deixou passageiro na BR-386, Montanha, e o app recusou as corridas de volta pra Av. Avelino Talini):
     *  bairro com nome "do centro" pode ser longe (Montanha vai até a BR). Em Lajeado, carro a 3,8 km ou mais do Centro = longe. */
    public static final double CENTRO_LAT = -29.46782, CENTRO_LON = -51.96267, FAR_GPS_KM = 3.8;
    public static String farByGps(double lat, double lon, String city) {
        if (Double.isNaN(lat) || city == null || !norm(city).equals("lajeado")) return null;
        double d = Geo.distKm(lat, lon, CENTRO_LAT, CENTRO_LON);
        return d >= FAR_GPS_KM && d < 12 ? String.format(Locale.ROOT, "%.1f km do Centro", d).replace('.', ',') : null;
    }
    /** 5.162: na volta pro centro, no pico vale a partir de R$1,90/km (fora do pico segue a da volta, R$1,60). */
    public static final long PICO_RATE_CENTS = 160; // 5.165 (Eric, 09/12 12:57): no pico também a partir de R$1,60/km (era R$1,90)
    public static long rateFor(boolean peak) { return peak ? Math.max(voltaRateCents, PICO_RATE_CENTS) : voltaRateCents; }
    /** Pura (testável): o endereço do GPS cai num bairro/cidade da lista "longe"? */
    public static String hereFar(String hereText, String longe) { if (hereText == null || hereText.isEmpty()) return null; return hit(norm(hereText), longe); }

    /** 5.124 (Eric, 07/12: "vou lá em São Bento e volto pra Hidráulica, tô dentro do centro: é corrida boa"): o que conta é onde termina.
     *  Fora do pico, destino central aceita a partir de R$1,60/km (até corrida pequena), venha de onde vier. */
    public static final String PREF_CENTRO_RATE = "centro_rate"; public static final long CENTRO_RATE_CENTS = 160;
    /** Pura (testável): nome do bairro central do destino (e destino não é longe), ou null. */
    public static String centralDestination(String raw, String centro, String longe) {
        String[] s = split(raw); if (s == null) return null;
        if (hit(s[1], longe) != null) return null;
        return hit(s[1], centro);
    }
    public static String centralName(Context c, String raw) {
        try {
            if (c == null) c = CopilotService.instance;
            if (c == null) return simDefaults ? centralDestination(raw, DEFAULT_CENTRO, DEFAULT_LONGE) : null;
            android.content.SharedPreferences p = Store.prefs(c);
            return centralDestination(raw, p.getString(PREF_CENTRO, DEFAULT_CENTRO), p.getString(PREF_LONGE, DEFAULT_LONGE));
        } catch (Throwable t) { return null; }
    }
    public static long centralFloor(Context c, String raw) {
        if (centralName(c, raw) == null) return 0;
        try { if (c == null) c = CopilotService.instance; return c == null ? CENTRO_RATE_CENTS : Store.prefs(c).getLong(PREF_CENTRO_RATE, CENTRO_RATE_CENTS); } catch (Throwable t) { return CENTRO_RATE_CENTS; }
    }
    /** Pura: o motivo falado ("de São Bento pro Centro"), ou "" se o aceite não veio da regra de lugar. */
    public static String spoken(String why) {
        if (why == null) return "";
        java.util.regex.Matcher m = Pattern.compile("volta pro centro: (?:você está em )?(.+?) → ([^\\]\\[]+)").matcher(why);
        if (m.find()) return "de " + m.group(1).trim() + " pro " + m.group(2).trim();
        m = Pattern.compile("termina em ([^\\]\\[•]+)").matcher(why);
        if (m.find()) return "termina em " + m.group(1).trim();
        return "";
    }
    /** Põe na lista guardada os nomes novos que ainda não estão lá (não tira nada que o Eric escreveu). */
    public static String withNames(String stored, String... names) {
        String s = stored == null ? "" : stored; String n = norm(s);
        for (String x : names) if (hit(n, x) == null) s = s.isEmpty() ? x : s + "\n" + x;
        return s;
    }

    /** 5.132: nome do bairro (ou cidade) do destino, para falar; null se não der para ler. Usa as listas (com acento) e depois o texto depois do "-". */
    private static final Pattern DEST = Pattern.compile("-\\s*([a-z][a-z ]{2,30}?)\\s*(?:,|$)");
    public static String destName(String raw) {
        String[] s = split(raw); if (s == null) return null;
        String h = hit(s[1], DEFAULT_CENTRO + "\n" + DEFAULT_LONGE + "\nSanto André\nBom Pastor\nBela Vista\nIgrejinha\nConservas\nJardim do Cedro"); if (h != null) return h;
        Matcher m = DEST.matcher(s[1].trim()); String last = null; while (m.find()) last = m.group(1).trim();
        return last == null || last.equals("lajeado") ? null : last;
    }
    public static String applies(Context c, String raw) {
        try {
            long now = System.currentTimeMillis();
            if (c == null) c = CopilotService.instance; if (c == null) { String r0 = simDefaults ? match(raw, DEFAULT_LONGE, DEFAULT_CENTRO, lastFarDrop, lastFarDropAt, now) : null; return r0 != null ? r0 : Areas.greenReason(raw); }
            android.content.SharedPreferences p = Store.prefs(c);
            // 5.172: volta desligada ainda deixa a área verde valer (conferido abaixo)
            String longe = p.getString(PREF_LONGE, DEFAULT_LONGE);
            // 5.123: o GPS manda. Se o endereço do GPS é recente, vale onde o carro está (longe ou não); senão, onde deixou o último passageiro.
            String far = lastFarDrop; long at = lastFarDropAt;
            if (Geo.hereFresh()) { far = hereFar(Geo.hereText, longe); at = far == null ? 0 : now; }
            if (far == null && Geo.live()) { String g = farByGps(Geo.lat, Geo.lon, Mapa.cityNear(Geo.lat, Geo.lon)); if (g != null) { far = g; at = now; } } // 5.162
            String r = p.getBoolean(PREF_ON, true) ? match(raw, longe, p.getString(PREF_CENTRO, DEFAULT_CENTRO), far, at, now) : null;
            return r != null ? r : Areas.greenReason(raw); // 5.172: destino numa área verde do mapa = mesma regra da volta (R$1,60/km)
        } catch (Throwable t) { return null; }
    }
}
