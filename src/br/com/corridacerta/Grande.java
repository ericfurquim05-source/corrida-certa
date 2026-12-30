package br.com.corridacerta;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 5.269 (Eric, 30/12 06:26: tocou R$30 a R$1,50/km, "vou andar 20 km e aí vou voltar como? tem que ter um limitador de não aceitar automático... entre 20 e 25 pila, vê o que tu acha").
 * Corrida grande não é aceita sozinha: a partir de R$25, ou com mais de 12 km de viagem. Só passa se pagar também a volta vazia (busca + viagem + viagem de volta) na régua dele.
 * Pelos números dele (Rota, 21/11 a 29/12, ofertas a R$1,50/km ou mais): de R$20 a R$25 foram 43, todas dentro da região e com no máximo 7,4 km de viagem; acima de 12 km de viagem, 5 de 7 iam para outra cidade.
 * No Rota o destino vem com a cidade: se termina em Lajeado, Estrela ou Arroio do Meio, não tem volta vazia e vale a régua normal.
 */
public final class Grande {
    private Grande() {}
    public static final String PREF_ON = "grande_on", PREF_VALOR = "grande_cents", PREF_KM = "grande_km10";
    public static final int VALOR = 2500, KM10 = 120;
    public static volatile boolean on = true; public static volatile long valor = VALOR; public static volatile double km = KM10 / 10.0;
    static void load(android.content.SharedPreferences p) { on = p.getBoolean(PREF_ON, true); valor = p.getInt(PREF_VALOR, VALOR); km = p.getInt(PREF_KM, KM10) / 10.0; }

    /** Pura: é grande? */
    public static boolean grande(long oferta, double viagem) { return on && (oferta >= valor || viagem > km + 1e-9); }
    /** Pura: quanto tem que pagar para valer com a volta vazia (centavos). */
    public static long precisa(double busca, double viagem, long regua) { return Math.round((Math.max(0, busca) + 2 * viagem) * regua); }

    private static final Pattern CIDADE = Pattern.compile(", ?(lajeado|estrela|arroio do meio|cruzeiro do sul|santa clara do sul|venancio aires|colinas|teutonia|encantado|bom retiro do sul|imigrante|forquetinha|marques de souza|roca sales|travesseiro|capitao|mato leitao|fazenda vilanova|taquari|tabai|porto alegre|santa cruz do sul|progresso|serio|canudos do vale|nova brescia|coqueiro baixo|muçum|mucum|westfalia|garibaldi|bento goncalves|caxias do sul)\\b");
    /** Pura: a cidade do destino no texto do Rota ("destino - (9,41 km) ... - florestal, lajeado"), ou null. */
    public static String cidade(String texto) {
        if (texto == null) return null; String t = Receipt99.normalized(texto); int i = t.lastIndexOf("destino"); if (i < 0) return null;
        t = t.substring(i, Math.min(t.length(), i + 260)); Matcher m = CIDADE.matcher(t); String c = null; while (m.find()) c = m.group(1); return c;
    }
    /** Pura: dentro da região (não fica parado longe). */
    public static boolean daRegiao(String cidade) { return "lajeado".equals(cidade) || "estrela".equals(cidade) || "arroio do meio".equals(cidade); }

    static final String WHY = "corrida grande";
    /** Pura: null = segue a régua normal; senão, o motivo de não aceitar sozinho. pede = o que o passageiro pagaria (a oferta, ou o valor que o app ia pedir). */
    public static String barra(long oferta, long pede, double busca, double viagem, String cidade, long regua) {
        if (!(viagem > 0) || oferta <= 0 || !grande(oferta, viagem) || daRegiao(cidade)) return null;
        long p = precisa(busca, viagem, regua); if (pede >= p) return null;
        return WHY + " (" + String.format(new Locale("pt", "BR"), "%.1f", viagem) + " km de viagem" + (cidade != null ? " até " + cidade : "") + "): com a volta vazia teria que pagar " + Ultima.money(p) + "; você decide";
    }
    /** Fora de Porto Alegre e região (lá a volta não é vazia). */
    static boolean vale() { return on && (Double.isNaN(Geo.lat) || !RiscoMetro.emMetro("", true, Geo.lat, Geo.lon)); }
    static String rota(String texto, long fare) { try { if (!vale() || fare <= 0) return null; double[] l = Tempo.legs(texto); if (l == null) return null; return barra(fare, fare, l[2], l[3], cidade(texto), Negocia99.reguaCents); } catch (Throwable t) { return null; } }
    /** Rota com Negocia: quanto pedir para valer a volta, até 50% acima da oferta; -1 = não pede, você decide. Pura. */
    public static long pedeRota(long fare, double busca, double viagem, long regua) { long p = (precisa(busca, viagem, regua) + 9) / 10 * 10; return p > fare && p <= fare * 3 / 2 ? p : -1; }

    private static final java.util.LinkedHashMap<String, Long> FALADAS = new java.util.LinkedHashMap<>();
    /** Fala uma vez por oferta, para você decidir enquanto ela está na tela. */
    static void avisa(android.content.Context c, String app, String chave, long cents, double viagem) {
        try { long now = System.currentTimeMillis(); synchronized (FALADAS) { Long a = FALADAS.get(chave); if (a != null && now - a < 180_000L) return; if (FALADAS.size() > 40) FALADAS.clear(); FALADAS.put(chave, now); }
            Trail.log(c.getFilesDir(), "corrida grande", app + ": " + Ultima.money(cents) + ", " + Math.round(viagem) + " km de viagem: não aceitou sozinho"); Voz.say(c, "Corrida grande " + app + ", " + Voz.reais(cents) + ", " + Math.round(viagem) + " quilômetros. Tu decide", true); } catch (Throwable ignored) { }
    }
}
