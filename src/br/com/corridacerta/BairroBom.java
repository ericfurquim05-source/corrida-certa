package br.com.corridacerta;

import android.content.Context;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 5.233 (Eric, 23/12 12:10: "preciso que tu faça um sistema de alerta também para os bairros que são bons... fui no Bela Vista, fiz 3, 4 tirinhos de
 * Black de 10, 15 pila só dentro do bairro, pagando 2,50, 3 o km"). Olha só o DESTINO da oferta do Uber (onde ele vai ficar depois da corrida):
 *  - cartão: "★ BELA VISTA" em qualquer cor;
 *  - voz: na verde, "Pode aceitar! Bairro bom: X"; nas outras, a partir de R$10 e R$2,00/km rodado, "Bairro bom: X".
 * Alerta de risco/passageiro ganha sempre. Nunca toca no Uber. A lista é sugestão e dá pra editar.
 */
public final class BairroBom {
    private BairroBom() {}
    public static final String PREF = "bairros_bons_v1";
    public static final long MIN_CENTS = 1000;
    public static final String DEFAULT = "Bela Vista @ Porto Alegre\nMoinhos de Vento @ Porto Alegre\nMoinhos Shopping @ Porto Alegre\nMont'Serrat @ Porto Alegre\nRio Branco @ Porto Alegre\nAuxiliadora @ Porto Alegre\n"
            + "Petrópolis @ Porto Alegre\nTrês Figueiras @ Porto Alegre\nChácara das Pedras @ Porto Alegre\nBoa Vista @ Porto Alegre\nHigienópolis @ Porto Alegre\nIndependência @ Porto Alegre\n"
            + "Jardim Europa @ Porto Alegre\nMenino Deus @ Porto Alegre\nPraia de Belas @ Porto Alegre\nSanta Cecília @ Porto Alegre\nBom Fim @ Porto Alegre";
    private static final String[] TODAS = (String.join(";", RiscoMetro.CIDADES) + ";lajeado;estrela;arroio do meio").split(";");
    private static final Pattern CIDADE = Pattern.compile("[,\\-]\\s*(?:" + String.join("|", TODAS) + ")\\b|(?<=[a-z] )porto alegre\\b"); // 5.234: na quebra de linha a vírgula some ("Vila Ipiranga | Porto Alegre")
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
    /** O Uber escreve "Shopping Praia Belas" (diagnóstico 23/12 14:06), sem o "de": tira shopping/center e de/da/do dos dois lados. */
    private static String liso(String s) { return RiscoMetro.norm(s).replaceAll(" (?:sh[o0]pp[il1]ng|center|de|da|do)(?= )", ""); }
    /** Pura: alerta de lugar com destino bom = o perigo é na BUSCA (20/12 21:03: Partenon → Petrópolis, R$21,05, só falou "Alerta: Partenon"). Mantém o alerta e diz o destino. */
    public static String junto(RiscoMetro.Alerta al, String bairro) { return al != null && al.lugar && bairro != null ? ". Destino bom: " + bairro : ""; }
    /** 5.234: a leitura da imagem troca I por l ("Vila lpiranga"): compara sem diferenciar. */
    private static String igual(String s) { return RiscoMetro.igual(s); }
    /** Pura: nome do bairro bom do destino, ou null. O bairro tem que estar colado na cidade ("..., Bela Vista, Porto Alegre"): "Av. Independência, 100, Centro" não vale.
     *  5.234 (Eric, 23/12 14:31: corrida pro Praia de Belas e ele não avisou): lugar com nome vem sem bairro ("Praia de Belas Shopping, Porto Alegre"); também vale. */
    public static String nome(String text, List<RiscoMetro.Item> lista) {
        String d = destino(text); if (d == null) return null; String n = igual(liso(d));
        for (RiscoMetro.Item it : lista) { String b = " " + igual(liso(it.bairro)).trim() + " ";
            if (it.cidade != null) { if (n.endsWith(b + igual(liso(it.cidade).trim()) + " ")) return it.nome; continue; }
            for (String c : TODAS) if (n.endsWith(b + igual(liso(c).trim()) + " ")) return it.nome; }
        return null;
    }
    /** 5.255. Pura: em Porto Alegre o "bom" só vale se a rua também for (a Protásio Alves 5451 vem escrita "Petrópolis" e é Vila Jardim), e vale pela rua quando o bairro não veio escrito. */
    public static String comRua(String nome, String text) { String d = destino(text); if (d == null) return nome; if (!Receipt99.normalized(d).contains("porto alegre")) return nome; LocalPoa.Local l = LocalPoa.local(LocalPoa.pontas(text)[1], null); return l.nivel == LocalPoa.BOM ? l.nome : null; }
    /** Pura: o que falar pelo destino, ou null. 5.234: a partir de R$10 e R$2,00 por km rodado (os tirinhos dele pagam R$2 a R$3). */
    public static final long MIN_RATE = 200;
    public static String fala(String bairro, RiscoMetro.Alerta al, long cents, double kmRodado) {
        return bairro == null || al != null && al.forte || !(kmRodado > 0) || cents < MIN_CENTS || cents < kmRodado * MIN_RATE - 1e-6 ? null : "Bairro bom: " + bairro;
    }
    /** 5.255 (Eric, 28/12 20:40: "ele tem que me dizer, ó, é bom"): destino bom sempre é dito, mesmo se a corrida paga pouco. Pura. */
    public static String mesmoBarata(String bairro, RiscoMetro.Alerta al) { return bairro == null || al != null && (al.forte || al.duvida) ? null : "Destino bom: " + bairro + ". Paga pouco"; }
    public static String lista(Context c) { try { return Store.prefs(c).getString(PREF, DEFAULT); } catch (Throwable t) { return DEFAULT; } }
    public static String nome(Context c, String text) { try { if (c == null || !PoaGuia.on(c)) return null; String n = nome(text, RiscoMetro.parse(lista(c))); LocalPoa.ensure(c); return comRua(n, text); } catch (Throwable t) { return null; } }
}
