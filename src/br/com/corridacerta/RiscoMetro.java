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
    /** 5.245: conferida com os territórios do RS Seguro COMunidade (governo do RS, mar/2026). Faltavam Cascata (real, 23/12 13:34: R$16,74 com destino Cascata e o app
     *  só falou da busca no Partenon), Bom Jesus de dia, Jardim Carvalho, Leopoldina, Umbu, Santos Dumont... "Fração" de bairro grande fica só de noite. */
    static final String SEMPRE_5245 = "Cascata @ Porto Alegre\nBom Jesus @ Porto Alegre\nJardim Carvalho @ Porto Alegre\nJardim Leopoldina\nCosta e Silva @ Porto Alegre\nAparício Borges @ Porto Alegre\nVila João Pessoa\n"
            + "Umbu @ Alvorada\nPiratini @ Alvorada\nBrigadeira @ Canoas\nSantos Dumont @ São Leopoldo\nRio dos Sinos @ São Leopoldo\nSanto Afonso @ Novo Hamburgo\n"
            + "Jari @ Viamão\nAugusta @ Viamão\nSaint Hilaire @ Viamão\nEsmeralda @ Viamão\n";
    static final String NOITE_5245 = "Santo Antônio @ Porto Alegre\nNavegantes @ Porto Alegre\nMedianeira @ Porto Alegre\nTeresópolis @ Porto Alegre\nNonoai @ Porto Alegre\nCampina @ São Leopoldo\nScharlau @ São Leopoldo\n"
            + "Industrial @ Novo Hamburgo\nLiberdade @ Novo Hamburgo\nGravataí\nVista Alegre @ Cachoeirinha\nGranja Esperança @ Cachoeirinha\nAnair @ Cachoeirinha\nSanta Rita @ Guaíba\nColina @ Guaíba\n";
    /** 5.247 (Eric, 28/12 08:52: "Canoas, Gravataí... tem bocada ali; de dia é mais de boa, à noite vou rodar só nos bairros nobres"): cidades em volta de Porto Alegre.
     *  De dia falam só os bairros com homicídio/facção em notícia da polícia ou SSP; das 20h às 6h, qualquer cidade vizinha inteira. */
    static final String SEMPRE_5247 = "Rincão da Madalena @ Gravataí\nMorada do Vale II @ Gravataí\nCaveira @ Gravataí\nVila Rica @ Gravataí\nSanta Cruz @ Gravataí\n"
            + "Primavera @ Esteio\nTrês Marias @ Esteio\nBetânia @ Cachoeirinha\nVila da Paz @ Eldorado do Sul\n";
    static final String NOITE_5247 = "Morada do Vale @ Gravataí\nHípica @ Esteio\nCohab @ Guaíba\nCanoas\nEsteio\nSapucaia\nCachoeirinha\nGuaíba\nEldorado do Sul\nNova Santa Rita\nSão Leopoldo\nNovo Hamburgo\n";
    public static final String DEFAULT =
            "# SEMPRE (alerta a qualquer hora)\n"
            + "Rubem Berta\nPasso das Pedras\nSanta Rosa de Lima\nRestinga\nMário Quintana\nLomba do Pinheiro\nSanta Tereza @ Porto Alegre\nPartenon\nSarandi @ Porto Alegre\nMorro da Cruz\nVila Cruzeiro\n"
            + "Formosa @ Alvorada\nMaria Regina @ Alvorada\nAparecida @ Alvorada\nAlgarve @ Alvorada\nAmericana @ Alvorada\nSumaré @ Alvorada\n"
            + "Santa Isabel @ Viamão\nKrahe @ Viamão\nViamópolis @ Viamão\nCecília @ Viamão\n"
            + "Guajuviras @ Canoas\nMathias Velho @ Canoas\n" + SEMPRE_5245 + SEMPRE_5247
            + "# NOITE (alerta das 20h às 6h; de dia só o ⚠ no cartão)\n"
            + "Alvorada\nViamão\nCristal @ Porto Alegre\nAgronomia @ Porto Alegre\nFarrapos @ Porto Alegre\nHumaitá @ Porto Alegre\nVila Jardim @ Porto Alegre\nGlória @ Porto Alegre\nSão José @ Porto Alegre\n"
            + "Niterói @ Canoas\nEstância Velha @ Canoas\nHarmonia @ Canoas\nRio Branco @ Canoas\nMato Grande @ Canoas\n"
            + "Vargas @ Sapucaia\nCamboim @ Sapucaia\nNova Sapucaia\nCapão da Cruz @ Sapucaia\nLomba da Palmeira @ Sapucaia\n"
            + "Feitoria @ São Leopoldo\nArroio da Manteiga @ São Leopoldo\nVicentina @ São Leopoldo\n"
            + "Canudos @ Novo Hamburgo\n" + NOITE_5245 + NOITE_5247.trim();
    /** Pura: quem já editou a lista também recebe os bairros novos (sem repetir), na seção certa. */
    public static String juntar(String lista, String sempre, String noite) {
        java.util.Set<String> tem = new java.util.HashSet<>(); for (Item i : parse(lista)) tem.add(i.bairro + "@" + i.cidade + (i.noite ? "n" : ""));
        StringBuilder s = new StringBuilder("# SEMPRE\n"), n = new StringBuilder("\n# NOITE\n");
        for (Item i : parse(sempre)) if (!tem.contains(i.bairro + "@" + i.cidade)) s.append(i.nome).append(i.nome.contains("@") || i.cidade == null ? "" : " @ " + i.cidade).append('\n');
        for (Item i : parse(noite)) if (!tem.contains(i.bairro + "@" + i.cidade) && !tem.contains(i.bairro + "@" + i.cidade + "n")) n.append(i.nome).append(i.nome.contains("@") || i.cidade == null ? "" : " @ " + i.cidade).append('\n');
        return s + lista.trim() + n.toString().replaceAll("\\s+$", "");
    }
    static final String[] CIDADES = { "porto alegre", "alvorada", "viamao", "canoas", "sapucaia", "esteio", "sao leopoldo", "novo hamburgo", "gravatai", "cachoeirinha", "guaiba", "eldorado do sul", "nova santa rita" };

    public static final class Item { public final String nome, bairro, cidade; public final boolean noite;
        Item(String nome, String bairro, String cidade, boolean noite) { this.nome = nome; this.bairro = bairro; this.cidade = cidade; this.noite = noite; } }
    public static final class Alerta { /** 5.252: o endereço não foi reconhecido (ainda). */ public boolean duvida; public final String motivo; public final boolean forte, lugar; /** 5.245: lugares perigosos (fortes) desta oferta. */ public final java.util.Set<String> nomes = new java.util.LinkedHashSet<>();
        public Alerta(String m, boolean f, boolean l) { motivo = m; forte = f; lugar = l; if (f && l) nomes.add(m); } }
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
    // ---------- 5.245: onde o bairro aparece (endereço de busca, de destino, rua com o mesmo nome ou só escrito no mapa) ----------
    /** A leitura da imagem troca I/1/l, 0/O e rn/m ("canud0s", "lpiranga", "Rubern"): compara igualando. */
    static String igual(String s) { return s.replace('i', 'l').replace('1', 'l').replace('0', 'o').replace("rn", "m"); }
    private static final String TIPO = "r|rua|av|avenida|estr|estrada|trav|travessa|tv|praca|pca|rodovia|rod|beco|alameda|largo|viela|acesso|ponte|viaduto|elevada";
    private static final Pattern RUA = Pattern.compile("(?:^|[ ,])(?:" + igual(TIPO) + ") (?:(?:" + igual("cel|coronel|dr|dra|gen|general|prof|professor|cap|capitao|mal|marechal|padre|pe|dom") + ") )?(?:(?:de|da|do|das|dos) )?$");
    private static final Pattern NOSSO = Pattern.compile("(?:alerta|perlgo)(?: [a-z]+){0,6} ?$");
    private static final Pattern CID;
    static { StringBuilder b = new StringBuilder(); for (String c : CIDADES) b.append(b.length() == 0 ? "" : "|").append(igual(c).replace(" ", " ?")); CID = Pattern.compile("(?<![a-z])(" + b + ")(?![a-z])"); }
    /** Texto só com letras, espaço e vírgula (o traço entre partes do endereço vira vírgula; a vírgula de "2,5 km" some). */
    static String limpo(String text) {
        String t = Receipt99.normalized(text == null ? "" : text).replaceAll("(\\d)[.,](?=\\d)", "$1 ").replaceAll("\\s[-–—]\\s", " , ").replaceAll("[^a-z0-9,]+", " ").replaceAll(" ?(?:, ?)+", ",").trim();
        return igual(t);
    }
    public static final int MAPA = 0, ENDERECO = 1, BUSCA = 2, DESTINO = 3;
    public static final class Lugar { public final Item item; public final int onde; Lugar(Item i, int o) { item = i; onde = o; } String nome() { return item.nome.replaceAll("\\s*@.*", ""); } }
    /** Pura: todos os lugares da lista que estão num ENDEREÇO da oferta (e os que só aparecem no mapa, como MAPA).
     *  Vale: "Partenon, Porto Alegre" ou "..., Partenon". Não vale: "Av. Farrapos" (rua), "Rio Branco, Porto Alegre" para o Rio Branco de Canoas. */
    public static List<Lugar> lugares(String text, List<Item> items) {
        String t = limpo(text); List<Lugar> out = new ArrayList<>(); List<Integer> fim = new ArrayList<>(); boolean temCidade = false;
        Matcher c = CID.matcher(t); while (c.find()) { temCidade = true; String antes = t.substring(0, c.start()); if (antes.endsWith(",") || c.group(1).startsWith("porto") && !antes.isEmpty()) fim.add(c.end()); }
        int corte = fim.size() >= 2 ? fim.get(fim.size() - 2) : -1;
        for (Item it : items) {
            boolean eCidade = false; for (String x : CIDADES) if (x.equals(it.bairro)) eCidade = true;
            String cid = it.cidade == null ? null : igual(it.cidade); int melhor = -1;
            Matcher m = Pattern.compile("(?<![a-z0-9])" + igual(it.bairro).replace(" ", " ?") + "(?![a-z0-9])").matcher(t);
            while (m.find()) {
                String antes = t.substring(0, m.start()), depois = t.substring(m.end()); if (RUA.matcher(antes).find()) continue; if (NOSSO.matcher(antes).find()) continue; // o nosso próprio cartão na tela
                Matcher p = CID.matcher(depois); String prox = p.find() && depois.substring(0, p.start()).matches(" ?,? ?") ? p.group(1).replace(" ", "") : null;
                boolean certo;
                if (eCidade) certo = antes.endsWith(","); // a cidade no fim do endereço
                else if (prox != null) { if (cid != null && !cid.replace(" ", "").equals(prox)) continue; certo = true; }
                else { if (cid != null && temCidade && !t.replace(" ", "").contains(cid.replace(" ", ""))) continue; certo = antes.endsWith(",") || depois.startsWith(","); }
                if (!certo && eCidade) continue;
                int onde = !certo ? MAPA : corte < 0 ? ENDERECO : m.start() > corte ? DESTINO : BUSCA; if (onde > melhor) melhor = onde;
                if (onde == BUSCA || onde == DESTINO) { boolean ja = false; for (Lugar l : out) if (l.item == it && l.onde == onde) ja = true; if (!ja) out.add(new Lugar(it, onde)); melhor = 9; }
            }
            if (melhor == MAPA || melhor == ENDERECO) out.add(new Lugar(it, melhor));
        }
        return out;
    }
    /** Pura: o primeiro lugar num endereço (os de SEMPRE antes dos de NOITE). */
    public static Item match(String text, List<Item> items) { Item noite = null; for (Lugar l : lugares(text, items)) { if (l.onde == MAPA) continue; if (!l.item.noite) return l.item; if (noite == null) noite = l.item; } return noite; }
    /** Pura: "destino Cascata e busca Partenon". Bairro ganha da cidade inteira ("Viamão" não repete com "Santa Isabel"). */
    private static String frase(List<Lugar> ls) {
        StringBuilder b = new StringBuilder(); for (int onde : new int[]{DESTINO, BUSCA, ENDERECO, MAPA}) { Lugar w = null;
            for (Lugar l : ls) if (l.onde == onde && (w == null || w.item.cidade == null && l.item.cidade != null && igual(l.item.cidade).equals(igual(w.item.bairro)))) w = l;
            if (w == null) continue; if (onde == ENDERECO && b.length() > 0) continue;
            if (b.length() > 0) b.append(" e "); b.append(onde == DESTINO ? "destino " : onde == BUSCA ? "busca " : "").append(w.nome()); }
        return b.toString();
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
    /** 5.253 (Eric, 28/12 18:01: "tem que ser tipo umas 30 no mínimo... não vai recusar por quantidade de corrida, né?"): era 50. Só avisa; nunca recusa nem pula por isso. */
    public static final int VIAGENS_MIN = 30;
    /** Pura: alerta de passageiro: menos de 30 viagens, nota abaixo do mínimo, ou (sem o número) 5,00 sem "Verificado". */
    public static String passageiro(String text, int min) {
        int n = nota(text); if (n < 0) return null; boolean ver = Receipt99.normalized(text).contains("verificad"); int v = viagens(text);
        if (v >= 0 && v < VIAGENS_MIN) return "passageiro com " + v + (v == 1 ? " viagem" : " viagens");
        if (n < notaMin(v, min)) return "passageiro com nota " + (n / 100) + "," + String.format("%02d", n % 100);
        if (v < 0 && n == 500 && !ver) return "passageiro novo, sem verificação";
        return null;
    }
    /** 5.260 (print do Eric, 23:20: nota 4,78 com 2.425 corridas, verificado, saiu junto do PERIGO). Pura: quem já tem 100 corridas ou mais só preocupa abaixo de 4,65. */
    public static int notaMin(int corridas, int min) { return corridas >= 100 ? Math.min(min, 465) : min; }
    /** Pura: junta tudo. 5.245: olha os dois endereços e diz qual é o perigoso. */
    public static Alerta alerta(String text, List<Item> items, boolean metro, int hour, boolean checaPassageiro, int notaMin) {
        List<Lugar> fortes = new ArrayList<>(), fracos = new ArrayList<>(), mapa = new ArrayList<>();
        if (metro) for (Lugar l : lugares(text, items)) { if (l.onde == MAPA) { if (!l.item.noite) mapa.add(l); } else if (!l.item.noite || noite(hour)) fortes.add(l); else fracos.add(l); }
        String pas = checaPassageiro ? passageiro(text, notaMin) : null;
        if (!fortes.isEmpty()) { Alerta a = new Alerta(frase(fortes) + (pas != null ? " e " + pas : ""), true, true); a.nomes.clear(); for (Lugar l : fortes) a.nomes.add(l.nome()); return a; }
        if (pas != null) return new Alerta(pas, true, false);
        if (!fracos.isEmpty()) return new Alerta(frase(fracos) + " (à noite)", false, true);
        if (!mapa.isEmpty()) return new Alerta("perto de " + frase(mapa.subList(0, 1)), false, true);
        return null;
    }

    /** 5.260 */ public static final String MEDIO = " (médio: deixa e sai)";
    /** 5.261 */ public static final String MENOS = " (menos pior: deixa e sai)";
    public static final long DUVIDA_MS = 2200; private static volatile long duvidaDesde, duvidaAte;
    static boolean ja(java.util.Set<String> nomes, LocalPoa.Local l) { String n = LocalPoa.solto(l.nome); for (String x : nomes) { if (LocalPoa.oficial(x).equals(l.nome)) return true; String y = LocalPoa.solto(x); if (y.length() > 3 && (n.contains(y) || y.contains(n) || !l.cidade.equals("porto alegre") && y.contains(LocalPoa.solto(l.cidade)))) return true; } return false; }
    /** 5.252. Pura: junta o mapa completo (rua, bairro e cidade) ao alerta da lista. Sempre vale o pior dos dois. firme = a dúvida já conta como alerta. */
    public static Alerta comRuas(Alerta a, LocalPoa.Local busca, LocalPoa.Local destino, int hora, boolean firme) {
        StringBuilder f = new StringBuilder(), d = new StringBuilder(), n = new StringBuilder(); java.util.Set<String> nomes = new java.util.LinkedHashSet<>(); boolean menos = false, lugarForte = a != null && a.forte && a.lugar; if (lugarForte) nomes.addAll(a.nomes);
        for (int i = 0; i < 2; i++) { LocalPoa.Local l = i == 0 ? destino : busca; if (l == null) continue; String q = i == 0 ? "destino " : "busca "; int v = l.agora(hora); if (v == LocalPoa.PERIGO && lugarForte && ja(a.nomes, l)) continue;
            if (v == LocalPoa.PERIGO || v == LocalPoa.NAO_SEI && firme) { f.append(f.length() > 0 ? " e " : "").append(q).append(l.dito()); nomes.add(l.nome); } else if (v == LocalPoa.NAO_SEI) n.append(n.length() > 0 ? " e " : "").append(q).append(l.nome); else if (v == LocalPoa.DIA) d.append(d.length() > 0 ? " e " : "").append(q).append(l.dito()); if (l.menosAgora(hora)) menos = true; }
        if (f.length() > 0) { Alerta r = new Alerta((lugarForte ? a.motivo + " e " + f : a != null && a.forte ? f + " e " + a.motivo : f.toString()), true, true); r.nomes.clear(); r.nomes.addAll(nomes); return r; }
        if (lugarForte) return a;
        if (n.length() > 0) { if (a != null && a.forte) return a; Alerta r = new Alerta(n + ": confira", false, true); r.duvida = true; return r; }
        if (menos) { Alerta r = new Alerta((a != null && a.forte ? a.motivo + " e " : "") + d + MENOS, a != null && a.forte, a == null || !a.forte); return r; } // 5.261
        if (a != null) return a; return d.length() > 0 ? new Alerta(d + (noite(hora) /* de noite só sobra aqui o médio */ ? MEDIO : " (só de dia)"), false, true) : null;
    }
    public static String lista(Context c) { try { android.content.SharedPreferences p = Store.prefs(c);
        if (p.contains(PREF) && !p.getBoolean("risco_v5245", false)) p.edit().putString(PREF, juntar(p.getString(PREF, DEFAULT), SEMPRE_5245, NOITE_5245)).putBoolean("risco_v5245", true).apply(); // 5.245
        if (p.contains(PREF) && !p.getBoolean("risco_v5247", false)) p.edit().putString(PREF, juntar(p.getString(PREF, DEFAULT), SEMPRE_5247, NOITE_5247)).putBoolean("risco_v5247", true).apply(); // 5.247
        return p.getString(PREF, DEFAULT); } catch (Throwable t) { return DEFAULT; } }
    /** Para a oferta do Uber. */
    public static Alerta alerta(Context c, String text, long now) {
        try { if (c == null) return null; android.content.SharedPreferences p = Store.prefs(c);
            boolean metro = p.getBoolean(PREF_ON, true) && emMetro(text, !Double.isNaN(Geo.lat) /* 5.254: parado o GPS fica velho, mas o lugar é o mesmo */, Geo.lat, Geo.lon);
            Calendar k = Calendar.getInstance(); k.setTimeInMillis(now);
            int h = k.get(Calendar.HOUR_OF_DAY); List<Item> its = parse(lista(c)); if (metro) { LocalPoa.ensure(c); String[] q = LocalPoa.pontas(text); if (!q[0].isEmpty() && !q[1].isEmpty()) its = LocalPoa.semMenos(its, h, LocalPoa.local(q[0], null), LocalPoa.destinoDe(text)); } /* 5.261 */
            Alerta a = alerta(text, its, metro, h, p.getBoolean(PREF_PASSAGEIRO, true), NOTA_MIN); if (!metro) return a;
            LocalPoa.ensure(c); String[] pt = LocalPoa.pontas(text); LocalPoa.Local dst = LocalPoa.destinoDe(text); Alerta r = comRuas(a, pt[0].isEmpty() ? null : LocalPoa.local(pt[0], null), dst, h, false);
            if (r == null || !r.duvida) { if (r != null || now - duvidaAte > 30_000L) duvidaDesde = 0; return r; } // 5.252: a 1ª foto às vezes vem sem o endereço: só vira alerta falado se continuar sem reconhecer
            if (duvidaDesde == 0 || now - duvidaAte > 30_000L) duvidaDesde = now; duvidaAte = now; return now - duvidaDesde < DUVIDA_MS ? r : comRuas(a, pt[0].isEmpty() ? null : LocalPoa.local(pt[0], null), dst, h, true);
        } catch (Throwable t) { return null; }
    }
}
