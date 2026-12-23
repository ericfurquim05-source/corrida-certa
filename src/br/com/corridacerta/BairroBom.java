package br.com.corridacerta;

import android.content.Context;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 5.233 (Eric, 23/12 12:10: "preciso que tu faça um sistema de alerta também para os bairros que são bons... fui no Bela Vista, fiz 3, 4 tirinhos de
 * Black de 10, 15 pila só dentro do bairro, pagando 2,50, 3 o km"). Olha só o DESTINO da oferta do Uber (onde ele vai ficar depois da corrida):
 *  - cartão: "★ BELA VISTA" em qualquer cor;
 *  - voz: na verde, "Pode aceitar! Bairro bom: X"; no amarelo (R$2,20/km+) a partir de R$10, "Bairro bom: X". Na vermelha não fala.
 * Alerta de risco/passageiro ganha sempre. Nunca toca no Uber. A lista é sugestão e dá pra editar.
 */
public final class BairroBom {
    private BairroBom() {}
    public static final String PREF = "bairros_bons_v1";
    public static final long MIN_CENTS = 1000;
    public static final String DEFAULT = "Bela Vista @ Porto Alegre\nMoinhos de Vento @ Porto Alegre\nMont'Serrat @ Porto Alegre\nRio Branco @ Porto Alegre\nAuxiliadora @ Porto Alegre\n"
            + "Petrópolis @ Porto Alegre\nTrês Figueiras @ Porto Alegre\nChácara das Pedras @ Porto Alegre\nBoa Vista @ Porto Alegre\nHigienópolis @ Porto Alegre\nIndependência @ Porto Alegre\n"
            + "Jardim Europa @ Porto Alegre\nMenino Deus @ Porto Alegre\nPraia de Belas @ Porto Alegre\nSanta Cecília @ Porto Alegre\nBom Fim @ Porto Alegre";
    private static final Pattern CIDADE = Pattern.compile("[,\\-]\\s*(" + String.join("|", RiscoMetro.CIDADES) + "|lajeado|estrela|arroio do meio)\\b");
    private static final Pattern PERNA = Pattern.compile("\\(?\\s*\\d+(?:[.,]\\d+)?\\s*km\\s*\\)?");

    /** Pura: o endereço de destino (até a cidade), ou null se não dá pra ter certeza. O cartão traz busca e destino, cada um terminando em ", cidade". */
    public static String destino(String text) {
        if (text == null) return null; String t = Receipt99.normalized(text).replace('\n', ' ');
        int prev = -1, last = -1; Matcher m = CIDADE.matcher(t); while (m.find()) { prev = last; last = m.end(); }
        if (last < 0) return null; if (prev >= 0) return t.substring(prev, last);
        // só uma cidade lida: é o destino se vier depois da 2ª perna e houver um endereço entre as duas pernas
        int fim1 = -1, ini2 = -1, fim2 = -1; Matcher k = PERNA.matcher(t); while (k.find()) { fim1 = fim2; ini2 = k.start(); fim2 = k.end(); }
        if (fim1 < 0 || fim2 > last || t.substring(fim1, ini2).replaceAll("\\b(?:min|minutos?|h|horas?|viagem|de|distancia)\\b", "").replaceAll("[^a-z]", "").length() < 6) return null;
        return t.substring(fim2, last);
    }
    /** Pura: nome do bairro bom do destino, ou null. O bairro tem que estar colado na cidade ("..., Bela Vista, Porto Alegre"): "Av. Independência, 100, Centro" não vale. */
    public static String nome(String text, List<RiscoMetro.Item> lista) {
        String d = destino(text); if (d == null) return null; String n = RiscoMetro.norm(d);
        for (RiscoMetro.Item it : lista) {
            if (it.cidade != null) { if (n.endsWith(" " + it.bairro + " " + it.cidade + " ")) return it.nome; continue; }
            for (String c : RiscoMetro.CIDADES) if (n.endsWith(" " + it.bairro + " " + c + " ")) return it.nome;
            for (String c : new String[]{"lajeado", "estrela", "arroio do meio"}) if (n.endsWith(" " + it.bairro + " " + c + " ")) return it.nome;
        }
        return null;
    }
    /** Pura: o que falar numa oferta que não é verde, ou null. */
    public static String fala(String bairro, RiscoMetro.Alerta al, int cor, long cents) {
        return bairro == null || al != null && al.forte || cor < UberReader.AMARELO || cents < MIN_CENTS ? null : "Bairro bom: " + bairro;
    }
    public static String lista(Context c) { try { return Store.prefs(c).getString(PREF, DEFAULT); } catch (Throwable t) { return DEFAULT; } }
    public static String nome(Context c, String text) { try { return c == null || !PoaGuia.on(c) ? null : nome(text, RiscoMetro.parse(lista(c))); } catch (Throwable t) { return null; } }
}
