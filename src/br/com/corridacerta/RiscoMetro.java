package br.com.corridacerta;

import android.content.Context;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 5.229 (Eric, 20/12 20:14: "não adianta pagar bem o km se eu vou pra uma zona perigosa... faz o mapeamento de Porto Alegre, Alvorada, Viamão,
 * Gravataí, Esteio... e alerta pra cliente com menos de 50 viagens; em vez de falar aceita, falar alerta").
 *
 * Mapa de risco da região metropolitana montado com dados da SSP/RS (boletins de ocorrência) compilados pelo Crime Brasil:
 *  - Porto Alegre, bairros com maior taxa de homicídio (abr/2023–mar/2026): Rubem Berta 48,9/100 mil, Passo das Pedras 48,5, Santa Rosa de Lima 24,1,
 *    Restinga 21,9, Mário Quintana 19,7, Santa Tereza 19,1, Cristal 18,8, Lomba do Pinheiro 18,0, Partenon 17,6, Sarandi 15,5 (média da cidade 13,4).
 *  - Cidades, homicídios/100 mil (média 2020–2024, DataSUS): Alvorada 39,6, Viamão 23,8, Porto Alegre 22,2, Canoas 21,5, Sapucaia 20,1,
 *    São Leopoldo 15,4, Gravataí 14,6, Novo Hamburgo 14,0, Cachoeirinha 12,3.
 *  - Bairros das outras cidades: os de mais ocorrências na SSP (dez/2025–nov/2026). É contagem, não taxa: por isso a maioria fica só "de noite".
 * O Uber não mostra quantas viagens o passageiro tem; mostra a nota e o selo "Verificado". Alerta de passageiro: nota abaixo de 4,80,
 * ou 5,00 sem "Verificado" (jeito de conta nova).
 * O app nunca toca no Uber: só fala "Alerta" em vez de "Pode aceitar" e marca o cartão.
 */
public final class RiscoMetro {
    private RiscoMetro() {}
    public static final String PREF = "risco_metro_v1", PREF_ON = "poa_guia_on", PREF_PASSAGEIRO = "alerta_passageiro_on";
    public static final int NOTA_MIN = 480;
    public static final String DEFAULT =
            "# SEMPRE (alerta a qualquer hora)\n"
            + "Rubem Berta\nPasso das Pedras\nSanta Rosa de Lima\nRestinga\nMário Quintana\nLomba do Pinheiro\nSanta Tereza @ Porto Alegre\nPartenon\nSarandi @ Porto Alegre\nMorro da Cruz\nVila Cruzeiro\n"
            + "Formosa @ Alvorada\nMaria Regina @ Alvorada\nAparecida @ Alvorada\nAlgarve @ Alvorada\nAmericana @ Alvorada\nSumaré @ Alvorada\n"
            + "Santa Isabel @ Viamão\nKrahe @ Viamão\nViamópolis @ Viamão\nCecília @ Viamão\n"
            + "Guajuviras @ Canoas\nMathias Velho @ Canoas\n"
            + "# NOITE (alerta das 20h às 6h; de dia só o ⚠ no cartão)\n"
            + "Alvorada\nViamão\nCristal @ Porto Alegre\nBom Jesus @ Porto Alegre\nAgronomia @ Porto Alegre\nFarrapos @ Porto Alegre\nHumaitá @ Porto Alegre\nVila Jardim @ Porto Alegre\nGlória @ Porto Alegre\nSão José @ Porto Alegre\n"
            + "Niterói @ Canoas\nEstância Velha @ Canoas\nHarmonia @ Canoas\nRio Branco @ Canoas\nMato Grande @ Canoas\n"
            + "Vargas @ Sapucaia\nCamboim @ Sapucaia\nNova Sapucaia\nCapão da Cruz @ Sapucaia\nLomba da Palmeira @ Sapucaia\n"
            + "Santos Dumont @ São Leopoldo\nFeitoria @ São Leopoldo\nArroio da Manteiga @ São Leopoldo\nVicentina @ São Leopoldo\n"
            + "Canudos @ Novo Hamburgo\nSanto Afonso @ Novo Hamburgo";
    static final String[] CIDADES = { "porto alegre", "alvorada", "viamao", "canoas", "sapucaia", "esteio", "sao leopoldo", "novo hamburgo", "gravatai", "cachoeirinha", "guaiba", "eldorado do sul" };

    public static final class Item { public final String nome, bairro, cidade; public final boolean noite;
        Item(String nome, String bairro, String cidade, boolean noite) { this.nome = nome; this.bairro = bairro; this.cidade = cidade; this.noite = noite; } }
    public static final class Alerta { public final String motivo; public final boolean forte, lugar; public Alerta(String m, boolean f, boolean l) { motivo = m; forte = f; lugar = l; } }
    /** 5.232 (Eric, 23/12 01:07: tocou Santa Cecília, em Viamão, e ele não ouviu nada: a voz só falava nas verdes). Pura: o que falar numa oferta que
     *  NÃO é verde, ou null. Lugar perigoso fala em qualquer cor; só o passageiro (poucas viagens/nota) fala no amarelo, pra não falar em toda corrida ruim. */
    public static String fala(Alerta al, int cor) { return al == null || !al.forte || !al.lugar && cor < UberReader.AMARELO ? null : "Alerta: " + al.motivo; }

    static String norm(String s) { return " " + Receipt99.normalized(s == null ? "" : s).replaceAll("[^a-z0-9]+", " ").trim() + " "; }
    /** Pura: lê a lista (seções "# SEMPRE" e "# NOITE"; "Bairro @ Cidade" exige a cidade no texto). */
    public static List<Item> parse(String raw) {
        List<Item> out = new ArrayList<>(); boolean noite = false; if (raw == null) return out;
        for (String l : raw.split("\n")) { String t = l.trim(); if (t.isEmpty()) continue;
            if (t.startsWith("#")) { noite = Receipt99.normalized(t).contains("noite"); continue; }
            String[] p = t.split("@", 2); String b = norm(p[0]).trim(), cid = p.length > 1 ? norm(p[1]).trim() : null;
            if (b.length() >= 4) out.add(new Item(p[0].trim(), b, cid == null || cid.isEmpty() ? null : cid, noite)); }
        return out;
    }
    /** Pura: primeiro item que aparece no texto (os de SEMPRE antes dos de NOITE). */
    public static Item match(String text, List<Item> items) {
        String n = norm(text); Item noite = null;
        for (Item it : items) { if (!n.contains(" " + it.bairro + " ")) continue; if (it.cidade != null && !n.contains(" " + it.cidade + " ")) continue; if (!it.noite) return it; if (noite == null) noite = it; }
        return noite;
    }
    public static boolean noite(int hour) { return hour >= 20 || hour < 6; }
    /** Região metropolitana (GPS) ou o texto fala uma das cidades. */
    public static boolean emMetro(String text, boolean live, double lat, double lon) {
        if (live && lat > -30.30 && lat < -29.60 && lon > -51.40 && lon < -50.85) return true;
        String n = norm(text); for (String c : CIDADES) if (n.contains(" " + c + " ")) return true; return false;
    }
    private static final Pattern NOTA = Pattern.compile("(?:★|\\*|\\bt)\\s*([1-5])[,.](\\d{2})\\b");
    /** Pura: nota do passageiro no cartão do Uber (x100), ou -1. */
    public static int nota(String text) { if (text == null) return -1; Matcher m = NOTA.matcher(text.toLowerCase()); return m.find() ? Integer.parseInt(m.group(1)) * 100 + Integer.parseInt(m.group(2)) : -1; }
    /** 5.230 (print do Eric, 21/12 12:26: o cartão do Uber mostra "★ 5,00 (7)", o número entre parênteses é quantas avaliações/viagens o passageiro tem;
     *  ele pediu: "no mínimo umas 50 viagens"). Pura: o número logo depois da nota, ou -1 (não confunde com "4 min" / "5.7 km"). */
    private static final Pattern VIAGENS = Pattern.compile("(?:★|\\*|\\bt)\\s*[1-5][,.]\\d{2}\\s*\\(?\\s*(\\d{1,5})\\s*\\)?(?!\\d|\\s*(?:min|km|m\\b|h\\b|[,.]\\d))");
    public static int viagens(String text) { if (text == null) return -1; Matcher m = VIAGENS.matcher(text.toLowerCase()); return m.find() ? Integer.parseInt(m.group(1)) : -1; }
    public static final int VIAGENS_MIN = 50;
    /** Pura: alerta de passageiro: menos de 50 viagens, nota abaixo do mínimo, ou (sem o número) 5,00 sem "Verificado". */
    public static String passageiro(String text, int min) {
        int n = nota(text); if (n < 0) return null; boolean ver = Receipt99.normalized(text).contains("verificad"); int v = viagens(text);
        if (v >= 0 && v < VIAGENS_MIN) return "passageiro com " + v + (v == 1 ? " viagem" : " viagens");
        if (n < min) return "passageiro com nota " + (n / 100) + "," + String.format("%02d", n % 100);
        if (v < 0 && n == 500 && !ver) return "passageiro novo, sem verificação";
        return null;
    }
    /** Pura: junta tudo. */
    public static Alerta alerta(String text, List<Item> items, boolean metro, int hour, boolean checaPassageiro, int notaMin) {
        Item it = metro ? match(text, items) : null; String pas = checaPassageiro ? passageiro(text, notaMin) : null;
        if (it != null && (!it.noite || noite(hour))) return new Alerta(it.nome.replaceAll("\\s*@.*", "") + (pas != null ? " e " + pas : ""), true, true);
        if (pas != null) return new Alerta(pas, true, false);
        if (it != null) return new Alerta(it.nome.replaceAll("\\s*@.*", "") + " (à noite)", false, true);
        return null;
    }

    public static String lista(Context c) { try { return Store.prefs(c).getString(PREF, DEFAULT); } catch (Throwable t) { return DEFAULT; } }
    /** Para a oferta do Uber. */
    public static Alerta alerta(Context c, String text, long now) {
        try { if (c == null) return null; android.content.SharedPreferences p = Store.prefs(c);
            boolean metro = p.getBoolean(PREF_ON, true) && emMetro(text, Geo.live(), Geo.lat, Geo.lon);
            Calendar k = Calendar.getInstance(); k.setTimeInMillis(now);
            return alerta(text, parse(lista(c)), metro, k.get(Calendar.HOUR_OF_DAY), p.getBoolean(PREF_PASSAGEIRO, true), NOTA_MIN);
        } catch (Throwable t) { return null; }
    }
}
