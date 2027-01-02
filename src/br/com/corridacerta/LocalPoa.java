package br.com.corridacerta;

import android.content.Context;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 5.252 (Eric, 28/12 16:38, depois de parar na Vila Farrapos: "não existe bairro fora das listas... pega todas as ruas, tem que ter um mapeamento completo").
 * A Vila Farrapos estava na lista só como "de noite", e de dia o app ficou calado. A regra virou ao contrário: só fica calado no que ele SABE que é bom.
 *  - Porto Alegre: os 94 bairros oficiais classificados e as 10.294 ruas da prefeitura com o bairro de cada faixa de números (assets/mapa_poa.tsv, tools/mapa_poa.py);
 *  - cidades vizinhas: qualquer endereço alerta, menos os poucos bairros de OK_VIZINHO;
 *  - não reconheceu a rua nem o bairro: também avisa ("que não reconheci").
 * BOM = calado; DIA = cartão amarelo de dia e alerta das 20h às 6h; PERIGO e NAO_SEI = alerta a qualquer hora. A classificação é estimativa (SSP/RS, RS Seguro, e o que já aconteceu com ele), não garantia.
 */
public final class LocalPoa {
    private LocalPoa() { }
    public static final int FORA = -1, BOM = 0, DIA = 1, NAO_SEI = 2, PERIGO = 3; public static final String ASSET = "mapa_poa.tsv", NAO = "que não reconheci";
    public static final class Local { public int nivel; public String nome = "", cidade = "porto alegre", perto; /** 5.259: o nome que o Uber/99 escreveu e que engana ("Chácara das Pedras" no Morro Santana). */ public String escrito, talvez; public boolean rua;
        Local(int n, String s) { nivel = n; nome = s; }
        /** Com a hora: o que é só de dia vira perigo das 20h às 6h. */
        public int agora(int hora) { return menosAgora(hora) ? DIA : nivel == DIA && !medio() && RiscoMetro.noite(hora) ? PERIGO : nivel; }
        /** 5.261: bairro ruim, mas das 6h às 20h dá pra levar (avenida; ou rua, nos que não estão entre os mais violentos). */
        public boolean menos; public boolean menosAgora(int hora) { return menos && nivel == PERIGO && escrito == null && talvez == null && !RiscoMetro.noite(hora); }
        /** Bairro médio, ou bairro bom na divisa com um perigoso (rua com o lugar certo): de noite avisa, mas não é "não vai". */
        public boolean medio() { return nivel == DIA && talvez == null && escrito == null && cidade.equals("porto alegre") && (divisa || perto == null && MEDIO.contains(";" + nome + ";")); } public boolean divisa;
        public boolean alerta(int hora) { return agora(hora) >= NAO_SEI; }
        public String dito() { return talvez != null ? nome + ", mas a avenida está sem número e pode ser " + talvez : escrito != null ? nome + ", o endereço diz " + escrito + " mas não é" : perto != null && nivel != PERIGO ? nome + " (perto de " + perto + ")" : nome; } }

    static final String BONS = "Auxiliadora;Bela Vista;Boa Vista;Bom Fim;Chácara das Pedras;Higienópolis;Independência;Jardim Europa;Menino Deus;Moinhos de Vento;Mont'Serrat;Petrópolis;Praia de Belas;Rio Branco;Santa Cecília;Três Figueiras;"
            + "Jardim Lindóia;Vila Assunção;Vila Conceição;Tristeza;Pedra Redonda;Jardim Isabel;Ipanema"; // 5.260: residenciais com pouco crime (SSP/RS 2026) davam alerta falso de noite
    static final String SO_DIA = "Aberta dos Morros;Anchieta;Azenha;Belém Novo;Camaquã;Cavalhada;Centro Histórico;Cidade Baixa;Cristo Redentor;Espírito Santo;Farroupilha;Floresta;Guarujá;Hípica;Jardim Botânico;Jardim do Salso;Jardim Floresta;Jardim Itu;"
            + "Jardim Sabará;Jardim São Pedro;Passo d'Areia;Santa Maria Goretti;Santana;São Geraldo;São João;São Sebastião;Vila Ipiranga";
    static final String SEMPRE = "Agronomia;Arquipélago;Belém Velho;Boa Vista do Sul;Bom Jesus;Campo Novo;Cascata;Chapéu do Sol;Aparício Borges;Costa e Silva;Cristal;Extrema;Farrapos;Glória;Humaitá;Jardim Carvalho;Jardim Leopoldina;Lageado;Lami;Lomba do Pinheiro;Medianeira;Morro Santana;Mário Quintana;"
            + "Navegantes;Nonoai;Parque Santa Fé;Partenon;Passo das Pedras;Pitinga;Ponta Grossa;Restinga;Rubem Berta;Santa Rosa de Lima;Santa Tereza;Santo Antônio;Sarandi;Serraria;São Caetano;Sétimo Céu;Teresópolis;Vila Jardim;Vila João Pessoa;Vila Nova;Vila São José";
    /** 5.260 (Eric, 28/12 23:21: "vários erros como esse"): de noite não é "perigo", é "médio: deixa e sai". Centro, Floresta, São Geraldo, Azenha, Cidade Baixa, Santana etc. continuam alertando de noite. */
    static final String MEDIO = ";" + "Passo d'Areia;Cristo Redentor;São João;Jardim Botânico;Jardim São Pedro;Santa Maria Goretti;Vila Ipiranga;Jardim Itu;Jardim Sabará;Jardim do Salso;Jardim Floresta;São Sebastião;Espírito Santo" + ";";
    /** 5.261 (Eric, 29/12 05:56: "entre os piores escolher os melhores"; 05:58: "dá pra botar menos pior"): de dia, deixa e sai. Partenon, Sarandi e Cristal estão entre os 10 com mais homicídio (SSP/RS): só em avenida.
     *  Beco, acesso, passagem, travessa e endereço sem rua reconhecida continuam "não vai"; os outros de SEMPRE também, a qualquer hora. */
    static final String MENOS_AV = ";Partenon;Sarandi;Cristal;", MENOS_RUA = ";Teresópolis;Nonoai;Medianeira;Santo Antônio;Glória;Navegantes;Humaitá;Vila Nova;";
    private static final Pattern AVENIDA = Pattern.compile("^(?:avenida|av|ave|estrada|estr|rodovia)\\b.*"), RUA_AV = Pattern.compile("^(?:avenida|av|ave|estrada|estr|rodovia|rua|r|alameda|al|praca|pca|largo|lg)\\b.*"), DENTRO = Pattern.compile("(?<![a-z])(?:beco|bc|acesso|ac|passagem|psg|servidao|escadaria|vila|vl|viela|travessa|trav|tv|condominio|cohab|casa \\d+|quadra|qd|lote)(?![a-z])");
    static Local marca(Local l, String endereco) {
        if (l.nivel != PERIGO || !l.rua || !l.cidade.equals("porto alegre") || l.escrito != null) return l; boolean av = MENOS_AV.contains(";" + l.nome + ";"), ru = MENOS_RUA.contains(";" + l.nome + ";"); if (!av && !ru) return l;
        String t = limpo(endereco); List<String> r = ruasDe(t); if (r.isEmpty()) return l; Matcher t0 = TIPO.matcher(t); if (t0.find()) r.add(t.substring(t0.start())); /* a primeira rua escrita também conta: "R. A, Av. Assis Brasil" é rua de dentro */ for (String x : r) if (!(av ? AVENIDA : RUA_AV).matcher(x).matches()) return l;
        String semBairro = t.replaceAll("(?<![a-z])vila nova(?![a-z])", " "); if (DENTRO.matcher(semBairro).find()) return l; l.menos = true; return l;
    }
    /** Pura: tira da lista de risco o bairro que agora é "menos pior". Só quando as duas pontas foram reconhecidas (senão o nome pode ser da outra). */
    public static List<RiscoMetro.Item> semMenos(List<RiscoMetro.Item> itens, int hora, Local... ls) {
        Set<String> tira = new HashSet<>(); for (Local l : ls) { if (l == null || l.nivel == NAO_SEI) return itens; if (l.menosAgora(hora)) tira.add(l.nome); } for (Local l : ls) if (l.nivel == PERIGO && !l.menosAgora(hora)) tira.remove(l.nome); if (tira.isEmpty()) return itens;
        List<RiscoMetro.Item> out = new ArrayList<>(); for (RiscoMetro.Item i : itens) if (!((i.cidade == null || i.cidade.equals("porto alegre")) && tira.contains(oficial(i.nome.replaceAll("\\s*@.*", ""))))) out.add(i); return out; }
    /** Nomes que os apps e o povo usam e não são bairro oficial. */
    private static final String APELIDOS = "centro=Centro Histórico;sao jose=Vila São José;montserrat=Mont'Serrat;mont serrat=Mont'Serrat;passo da areia=Passo d'Areia;passo dareia=Passo d'Areia;chac pedras=Chácara das Pedras;jardim itu sabara=Jardim Itu;itu sabara=Jardim Itu;iapi=Passo d'Areia;"
            + "vila farrapos=Farrapos;vila cruzeiro=Santa Tereza;cruzeiro do sul=Santa Tereza;morro da cruz=Vila São José;timbauva=Mário Quintana;parque dos maias=Rubem Berta;jardim planalto=Passo das Pedras;restinga nova=Restinga;restinga velha=Restinga;leopoldina=Jardim Leopoldina;"
            + "ilha da pintada=Arquipélago;ilha das flores=Arquipélago;ilha grande dos marinheiros=Arquipélago;ilha do pavao=Arquipélago;porto seco=Sarandi;lajeado=Lageado;parque sao sebastiao=São Sebastião;cohab cavalhada=Cavalhada;humaita navegantes=Humaitá;vila safira=Mário Quintana;mato sampaio=Bom Jesus;alto petropolis=Morro Santana;protasio alves=Mário Quintana;jardim protasio alves=Mário Quintana;chacara da fumaca=Mário Quintana;vila ipe=Jardim Carvalho;alto teresopolis=Teresópolis;jardim bento goncalves=Partenon";
    /** Nas cidades vizinhas, só estes não alertam de dia. O resto da cidade alerta sempre. */
    static final String OK_VIZINHO = "canoas:centro,marechal rondon,moinhos de vento,nossa senhora das gracas,igara;gravatai:centro,alphaville;cachoeirinha:centro;esteio:centro;sapucaia:centro;sao leopoldo:centro,morro do espelho;novo hamburgo:centro,hamburgo velho;guaiba:centro;eldorado do sul:centro;nova santa rita:centro";
    private static final Set<String> VALE = new HashSet<>(Arrays.asList("lajeado", "estrela", "arroio do meio", "cruzeiro do sul", "teutonia", "santa clara do sul", "encantado", "venancio aires", "bom retiro do sul", "taquari"));

    private static final Map<String, Integer> NIVEL = new HashMap<>(); private static final Map<String, String> NOME = new HashMap<>();
    static { for (String b : BONS.split(";")) poe(b, BOM); for (String b : SO_DIA.split(";")) poe(b, DIA); for (String b : SEMPRE.split(";")) poe(b, PERIGO);
        for (String a : APELIDOS.split(";")) { String[] p = a.split("="); String k = solto(p[0]); if (!NIVEL.containsKey(k)) { NIVEL.put(k, NIVEL.get(solto(p[1]))); NOME.put(k, p[1]); } } }
    private static void poe(String b, int n) { NIVEL.put(solto(b), n); NOME.put(solto(b), b); }
    static String solto(String s) { return RiscoMetro.igual(Receipt99.normalized(s).replace("'", "").replaceAll("[^a-z0-9]+", " ").trim().replaceAll("\\bd a?reia\\b", "dareia")); }

    // ---------- 5.259: conferir o bairro escrito pela distância ----------
    private static final Map<Integer, double[]> CENTRO = new HashMap<>(); private static final Map<String, Map<Integer, double[]>> PARTES = new HashMap<>();
    private static double[] par(String[] w, int i) { return new double[]{Double.parseDouble(w[i]), Double.parseDouble(w[i + 1])}; }
    private static int id(String bairro) { String k = solto(bairro); for (int i = 0; i < BAIRROS.size(); i++) if (solto(nome(BAIRROS.get(i))).equals(k)) return i; return -1; }
    /** Primeira rua do endereço, igualada, ou "". */
    private static String ruaDe(String end) { List<String> r = ruasDe(limpo(end)); return r.isEmpty() ? "" : semTipo(r.get(0).split(",")[0]); }
    private static boolean temNumero(String end) { return Pattern.compile("[a-z][a-z.' ]*[ ,]+\\d{2,5}(?=\\s*(?:,|-|$))").matcher(limpo(end).trim()).find(); }
    static double[] ponto(String end) { Local l = calcula(end, null); if (l.nivel == NAO_SEI || !l.cidade.equals("porto alegre")) return null; int b = id(l.nome); Map<Integer, double[]> m = PARTES.get(ruaDe(end)); double[] p = m == null ? null : m.get(b); return p != null ? p : CENTRO.get(b); }
    /** 5.259 (Eric, 28/12 21:59: "Av. Protásio Alves, Chácara das Pedras", 7,5 km, e era no Morro Santana, CEP 91260-000). Pura: a avenida não tem número, passa em mais de um bairro e a distância da viagem
     *  não fecha com o bairro escrito? Devolve o bairro perigoso onde ela fecha, ou null (nada a corrigir). */
    public static Local confere(String destino, String busca, double viagemKm) {
        if (!(viagemKm > 0) || destino == null || busca == null || temNumero(destino)) return null; synchronized (RUAS) { Map<Integer, double[]> m = PARTES.get(ruaDe(destino)); if (m == null) return null;
            Local dito = marca(calcula(destino, null), destino); if (!dito.cidade.equals("porto alegre") || dito.nivel == PERIGO && !dito.menos || dito.nivel == NAO_SEI) return null; double[] de = ponto(busca); if (de == null) return null;
            double min = viagemKm * 0.5 - 0.7, max = viagemKm + 0.8; double[] w = m.get(id(dito.nome)); if (w != null) { double d = Geo.distKm(de[0], de[1], w[0], w[1]); if (d >= min && d <= max) { // o bairro escrito fecha: mas em avenida comprida, sem número, um trecho perigoso pode fechar também
                if (dito.menos || m.size() < 4 || dito.nivel == DIA && !dito.medio()) return null; String pode = null; double f0 = 1e9; for (Map.Entry<Integer, double[]> e : m.entrySet()) { double x = Geo.distKm(de[0], de[1], e.getValue()[0], e.getValue()[1]); if (x < 0.5 || viagemKm < x * 1.05 || viagemKm > x * 1.9 + 0.3) continue; String n = nome(BAIRROS.get(e.getKey())); if (NIVEL.get(solto(n)) == PERIGO && Math.abs(viagemKm / x - 1.35) < f0) { f0 = Math.abs(viagemKm / x - 1.35); pode = n; } }
                if (pode == null) return null; Local l = new Local(DIA, dito.nome); l.rua = true; l.talvez = pode; return l; } }
            Local best = null; double falta = 1e9; for (Map.Entry<Integer, double[]> e : m.entrySet()) { double d = Geo.distKm(de[0], de[1], e.getValue()[0], e.getValue()[1]); if (d < min || d > max) continue; String n = nome(BAIRROS.get(e.getKey())); if (NIVEL.get(solto(n)) != PERIGO || dito.menos && (MENOS_AV + MENOS_RUA).contains(";" + n + ";")) continue; double f = Math.abs(d - viagemKm * 0.72); if (f < falta) { falta = f; best = new Local(PERIGO, n); } }
            if (best != null) { best.rua = true; best.escrito = dito.nome; } return best; }
    }
    private static final Pattern PERNA = Pattern.compile("(\\d+(?:[.,]\\d+)?) ?km\\b(?! ?/)");
    /** Pura: o destino do cartão do Uber, já conferido pela distância. */
    public static Local destinoDe(String texto) { String[] p = pontas(texto); Local l = local(p[1], null); Matcher k = Pattern.compile("\\d ?min\\w*\\W{0,5}" + PERNA.pattern()).matcher(Receipt99.normalized(texto)); double v = -1; int n = 0; while (k.find()) if (++n == 2) v = Double.parseDouble(k.group(1).replace(',', '.')); Local c = n == 2 ? confere(p[1], p[0], v) : null; return c != null ? c : l; }

    // ---------- ruas ----------
    private static final Map<String, int[][]> RUAS = new HashMap<>(); private static final List<String> BAIRROS = new ArrayList<>(); private static final Map<String, int[]> LUGARES = new HashMap<>(); private static volatile boolean tentou;
    public static int ruas() { return RUAS.size(); }
    public static void ensure(Context c) { if (tentou || c == null) return; synchronized (RUAS) { if (tentou) return; try (InputStream in = c.getAssets().open(ASSET)) { load(in); } catch (Throwable t) { try { Trail.log(c.getFilesDir(), "mapa", "ruas de Porto Alegre não abriram: " + t); } catch (Throwable ignored) { } } tentou = true; } }
    /** Abre o mapa sem segurar a tela. */
    static void aquece(final Context c) { if (Achador.app == null && c != null) Achador.app = c.getApplicationContext(); if (tentou || aquecendo) return; if (!Double.isNaN(Geo.lat) && !RiscoMetro.emMetro("", true, Geo.lat, Geo.lon)) return; /* 5.264: longe de Porto Alegre não carrega as 10 mil ruas na memória */ aquecendo = true; new Thread(() -> ensure(c)).start(); } private static volatile boolean aquecendo;
    public static void load(InputStream in) throws java.io.IOException {
        synchronized (RUAS) { RUAS.clear(); BAIRROS.clear(); LUGARES.clear(); CENTRO.clear(); PARTES.clear(); BufferedReader r = new BufferedReader(new InputStreamReader(in, "UTF-8")); String l;
            while ((l = r.readLine()) != null) { String[] f = l.split("\t"); if (f.length < 3) continue;
                if (f[0].equals("B")) BAIRROS.add(f[2]); else if (f[0].equals("C")) CENTRO.put(Integer.parseInt(f[1]), par(f[2].split(","), 0));
                else if (f[0].equals("X")) { Map<Integer, double[]> m = new HashMap<>(); for (String v : f[2].split(";")) { String[] w = v.split(","); m.put(Integer.parseInt(w[0]), par(w, 1)); } PARTES.put(chave(f[1].substring(f[1].indexOf(' ') + 1)), m); }
                else if (f[0].equals("P")) { String[] v = f[2].split(","); LUGARES.put(solto(f[1]), new int[]{Integer.parseInt(v[0]), Integer.parseInt(v[1])}); }
                else if (f[0].equals("R")) { String[] v = f[2].split(";"); int[][] a = new int[v.length][4]; for (int i = 0; i < v.length; i++) { String[] w = v[i].split(","); for (int k = 0; k < 4; k++) a[i][k] = Integer.parseInt(w[k]); }
                    int e = f[1].indexOf(' '); String key = chave(e < 0 ? f[1] : f[1].substring(e + 1)); if (key.isEmpty()) continue; int[][] o = RUAS.get(key);
                    if (o != null) { int[][] n = Arrays.copyOf(o, o.length + a.length); System.arraycopy(a, 0, n, o.length, a.length); a = n; } RUAS.put(key, a); } } }
    }
    private static final String[] UN = {"", "um", "dois", "tres", "quatro", "cinco", "seis", "sete", "oito", "nove", "dez", "onze", "doze", "treze", "quatorze", "quinze", "dezesseis", "dezessete", "dezoito", "dezenove"}, DZ = {"", "", "vinte", "trinta", "quarenta", "cinquenta", "sessenta", "setenta", "oitenta", "noventa"};
    private static String extenso(int n) { return n < 20 ? UN[n] : n < 100 ? (DZ[n / 10] + " " + UN[n % 10]).trim() : String.valueOf(n); }
    private static final Map<String, String> CURTO = new HashMap<>();
    static { for (String p : ("doutor=dr doutora=dra professor=prof professora=profa coronel=cel general=gen marechal=mal engenheiro=eng padre=pe senador=sen deputado=dep vereador=ver capitao=cap tenente=ten major=maj presidente=pres almirante=alm brigadeiro=brig visconde=visc barao=bar "
            + "conselheiro=cons desembargador=des comendador=com sargento=sgt governador=gov santo=sto santa=sta sao=s dom=d dona=da nossa=n senhora=sra ns=n_sra jose=j joao=jo jardim=jd loteamento=lot vila=vl").split(" ")) { String[] a = p.split("="); CURTO.put(a[0], a[1].replace("_", "")); } }
    /** Pura: a rua sem tipo, títulos abreviados, sem de/da/do, números por extenso e letras que a imagem troca igualadas. */
    static String chave(String nome) {
        StringBuilder b = new StringBuilder(); for (String w : Receipt99.normalized(nome).replace("'", "").replaceAll("[^a-z0-9]+", " ").trim().split(" ")) {
            if (w.isEmpty() || w.matches("de|do|dos|das|e|d") || w.equals("da")) continue; if (w.matches("0*[1-9]\\d?")) w = extenso(Integer.parseInt(w)).replace(" ", ""); String c = CURTO.get(w); b.append(c == null ? w : c); }
        return RiscoMetro.igual(b.toString());
    }
    private static final Pattern TIPO = Pattern.compile("(?<![a-z0-9])(?:rua|r|avenida|av|ave|travessa|trav|tv|estrada|estr|alameda|al|beco|bc|acesso|ac|praca|pca|largo|lg|rodovia|via|passagem|psg)\\b\\.? +(?=[a-z0-9])");
    private static int dist(String a, String b, int max) { if (Math.abs(a.length() - b.length()) > max) return max + 1; int[] p = new int[b.length() + 1], c = new int[b.length() + 1]; for (int j = 0; j < p.length; j++) p[j] = j;
        for (int i = 1; i <= a.length(); i++) { c[0] = i; int m = i; for (int j = 1; j <= b.length(); j++) { c[j] = Math.min(Math.min(c[j - 1], p[j]) + 1, p[j - 1] + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1)); m = Math.min(m, c[j]); } if (m > max) return max + 1; int[] t = p; p = c; c = t; } return p[b.length()]; }
    private static final Map<String, int[][]> VISTAS = new HashMap<>(); // a procura aproximada é cara: guarda
    private static int[][] acha(String k) {
        if (k.length() < 3) return null; synchronized (RUAS) { int[][] r = RUAS.get(k); if (r != null || k.length() < 7) return r; if (VISTAS.containsKey(k)) return VISTAS.get(k); int max = k.length() >= 14 ? 2 : 1, best = max + 1; List<int[]> a = new ArrayList<>();
            for (Map.Entry<String, int[][]> e : RUAS.entrySet()) { int d = dist(k, e.getKey(), max); if (d > max || d > best) continue; if (d < best) { best = d; a.clear(); } a.addAll(Arrays.asList(e.getValue())); }
            r = a.isEmpty() ? null : a.toArray(new int[0][]); if (VISTAS.size() > 300) VISTAS.clear(); VISTAS.put(k, r); return r; }
    }
    private static final Pattern NUM_LOJA = Pattern.compile("^(.*?[a-z]{3,}) (\\d{1,5}) .*$"); // 5.258: "carlos gomes 11 lj1"
    private static final String TITULO = "^(?:dra?|profa?|cel|gen|mal|eng|pe|sen|dep|ver|cap|ten|maj|pres|alm|brig|visc|bar|cons|des|com|sgt|gov|dom|dona)";
    /** 5.258. Pura: a rua sem o tipo ("Rua", "Av."), igualada para comparar. */
    static String semTipo(String r) { String t = " " + Receipt99.normalized(r == null ? "" : r).trim() + " "; Matcher m = TIPO.matcher(t); if (m.find()) t = t.substring(m.end()); return chave(t.replaceAll("[ ,]\\d{1,5} *$", "")); }
    /** 5.258. Pura: a rua que o mapa devolveu é a que foi lida? Aceita poucas letras trocadas, título faltando e nome cortado no fim. */
    static boolean mesmaRua(String lida, String mapa) { if (lida.length() < 4 || mapa.length() < 4) return false; if (lida.equals(mapa)) return true; int max = Math.min(4, Math.max(1, lida.length() / 5)); if (dist(lida, mapa, max) <= max) return true;
        String a = lida.replaceFirst(TITULO, ""), b = mapa.replaceFirst(TITULO, ""); if (a.length() >= 6 && b.length() >= 6 && dist(a, b, max) <= max) return true; return lida.length() >= 8 && mapa.startsWith(lida) || a.length() >= 8 && b.startsWith(a) || lida.length() >= 9 && mapa.endsWith(lida); }
    /** 5.258. Pura: o bairro lido (inteiro, cortado ou com letra trocada) parece este? */
    static boolean parecido(String lido, String b) { String x = solto(lido).replace(" ", ""), y = solto(b).replace(" ", ""); return x.length() >= 5 && y.length() >= 4 && (x.equals(y) || y.startsWith(x) || x.contains(y) || dist(x, y, 2) <= 2); }
    /** 5.258: nome cortado ou sem o título: só vale quando todas as ruas que servem dão no mesmo nível de risco. */
    private static int[][] achaParte(String k) {
        String sem = k.replaceFirst(TITULO, ""); if (k.length() < 9 && sem.length() < 9) return null; List<int[]> a = new ArrayList<>(); int nv = -9; String kk = "~" + k;
        synchronized (RUAS) { if (VISTAS.containsKey(kk)) return VISTAS.get(kk); int[][] r = null; boolean ok = true;
            for (Map.Entry<String, int[][]> e : RUAS.entrySet()) { String m = e.getKey(); if (!(k.length() >= 9 && (m.startsWith(k) || m.endsWith(k)) || sem.length() >= 9 && m.replaceFirst(TITULO, "").equals(sem))) continue;
                for (int[] x : e.getValue()) { int v = NIVEL.get(solto(nome(BAIRROS.get(x[2])))); if (x[3] >= 0 && v == BOM) v = DIA; if (nv != -9 && nv != v) ok = false; nv = v; a.add(x); } }
            if (ok && !a.isEmpty()) r = a.toArray(new int[0][]); if (VISTAS.size() > 300) VISTAS.clear(); VISTAS.put(kk, r); return r; } }
    /** Pura: os trechos da rua citada neste endereço (o do número, se ele foi lido), ou null. */
    static int[][] trechos(String t) {
        Matcher m = TIPO.matcher(t); int[][] ach = null; int n = -1, tam = 0; boolean beco = false, primeira = true; // 5.260: "passagem X av. Guaíba" que não achou a passagem não vale pela avenida
        while (m.find()) { String s = t.substring(m.end()); Matcher f = Pattern.compile("[,(]| - ").matcher(s); String nome = (f.find() ? s.substring(0, f.start()) : s).trim(), resto = s.substring(Math.min(nome.length(), s.length()));
            int num = -1; Matcher d = Pattern.compile("^(.*[a-z].*?) (\\d{1,5})$").matcher(nome); int[][] r = null; if (d.matches()) { r = acha(chave(d.group(1))); num = Integer.parseInt(d.group(2)); } if (r == null) { r = acha(chave(nome)); num = -1; } if (r == null) { if (d.matches()) { r = achaParte(chave(d.group(1))); if (r != null) num = Integer.parseInt(d.group(2)); } if (r == null) r = achaParte(chave(nome)); } if (r == null) { Matcher g = NUM_LOJA.matcher(nome); if (g.find()) { r = acha(chave(g.group(1))); if (r != null) num = Integer.parseInt(g.group(2)); } }
            Matcher q = Pattern.compile("^[ ,]*(\\d{1,5})(?!\\d)").matcher(resto); if (num < 0 && q.find()) num = Integer.parseInt(q.group(1)); if (primeira) { primeira = false; beco = r == null && m.group().matches("(?:psg|passagem|beco|bc)\\b.*"); } if (r != null && nome.length() >= tam) { ach = r; n = num; tam = nome.length(); } } // "acesso dois trevo av. dos estados": vale o nome mais comprido
        if (beco) return null; if (ach == null || n < 0) return ach; List<int[]> c = new ArrayList<>(); int perto = Integer.MAX_VALUE; for (int[] a : ach) if (a[0] > 0 && n >= a[0] && n <= a[1]) c.add(a);
        if (c.isEmpty()) { for (int[] a : ach) if (a[0] > 0) perto = Math.min(perto, Math.min(Math.abs(a[0] - n), Math.abs(a[1] - n))); if (perto <= 300) for (int[] a : ach) if (a[0] > 0 && Math.min(Math.abs(a[0] - n), Math.abs(a[1] - n)) == perto) c.add(a); }
        return c.isEmpty() ? ach : c.toArray(new int[0][]);
    }
    private static final Pattern CID;
    static { StringBuilder b = new StringBuilder(); for (String c : RiscoMetro.CIDADES) b.append(b.length() == 0 ? "" : "|").append(c.replace(" ", "\\s*")); for (String c : VALE) b.append('|').append(c.replace(" ", "\\s*")); CID = Pattern.compile("(?:[,\\-]\\s*|(?<=[a-z] ))(" + b + ")(?![a-z])"); }
    /** Pura: este nome é de bairro de Porto Alegre? */
    static boolean ePoa(String n) { return NOME.containsKey(solto(n)); }
    /** Pura: um pedaço por "Rua/Av/..." do texto (o que vem antes do primeiro, nome de lugar ou do mapa, fica de fora). */
    static List<String> ruasDe(String t) { List<String> out = new ArrayList<>(); Matcher m = TIPO.matcher(t); int i = -1; while (m.find()) { if (i >= 0) out.add(t.substring(i, m.start())); i = m.start(); } if (i >= 0) out.add(t.substring(i)); java.util.Iterator<String> it = out.iterator(); while (it.hasNext()) if (it.next().replaceAll("[^a-z]", "").length() < 6) it.remove(); return out; }
    static String oficial(String k) { return nome(k); }
    private static String nome(String k) { String n = NOME.get(solto(k)); return n == null ? k : n; }
    private static final Map<String, String> ACENTO = new HashMap<>(); static { for (String a : "viamao=Viamão;gravatai=Gravataí;guaiba=Guaíba;sao leopoldo=São Leopoldo;niteroi=Niterói;nossa senhora das gracas=Nossa Senhora das Graças;eldorado do sul=Eldorado do Sul".split(";")) { String[] p = a.split("="); ACENTO.put(p[0], p[1]); } }
    private static String titulo(String s) { String ac = ACENTO.get(s.trim().replaceAll("\\s+", " ")); if (ac != null) return ac; StringBuilder b = new StringBuilder(); for (String w : s.trim().split("\\s+")) if (!w.isEmpty()) b.append(b.length() == 0 ? "" : " ").append(w.length() < 3 ? w : Character.toUpperCase(w.charAt(0)) + w.substring(1)); return b.toString(); }

    /** Pura: que lugar é este endereço? aqui = cidade do GPS quando o app não escreve a cidade (null = Porto Alegre; "" = fora da região). */
    public static Local local(String endereco, String aqui) { // 5.253: a mesma oferta é relida a cada 2 s: guarda a resposta pra não pesar no celular
        Local pend; String k = RUAS.size() + "|" + aqui + "|" + endereco; synchronized (PRONTOS) { Local l = PRONTOS.get(k); if (l == null) { if (PRONTOS.size() > 200) PRONTOS.clear(); PRONTOS.put(k, l = marca(calcula(endereco, aqui), endereco)); } if (l.nivel != NAO_SEI) return l; pend = l; }
        if (ADIANTA.get()) { Achador.ver(endereco, false); return pend; } Local g = Achador.ver(endereco); return g != null ? g : pend; // 5.258: não está no mapa da prefeitura: pergunta ao mapa do Android
    }
    private static final ThreadLocal<Boolean> ADIANTA = new ThreadLocal<Boolean>() { @Override protected Boolean initialValue() { return false; } };
    /** 5.295: deixa a busca do endereço andando, sem esperar. */ static void adianta(String endereco, String aqui) { ADIANTA.set(true); try { local(endereco, aqui); } catch (Throwable ignored) { } finally { ADIANTA.set(false); } }
    private static final Map<String, Local> PRONTOS = new HashMap<>();
    /** Pura: o texto do endereço sem preço, km, botões e sinais, com vírgula entre as partes. */
    static String limpo(String endereco) { return " " + Receipt99.normalized(endereco == null ? "" : endereco).replaceAll("(?:\\bpor )?\\br ?[$s] ?\\d+(?:[.,]\\d{1,2})?(?: ?/ ?km)?", " , ").replaceAll("\\(?\\s*(?:\\d+ ?min\\w*\\.?)?\\s*[•,(]?\\s*\\d+(?:[.,]\\d+)? ?k?m\\b\\s*\\)?", " , ").replaceAll("\\b(?:tentando encontrar|a solicitacao de corrida expirou|nao afeta a ta|agendadas|ir agora|escolher|aceitar|verificad[oa]|esperando passageiro|bairro|exclusivo|tenho interesse)\\b", " , ").replaceAll("[|•·]", " ").replaceAll(" [-–—] ", " , ").replaceAll("[()]", " , ").replaceAll("(?:\\s*,)+\\s*", ", ").replaceAll("\\s+", " ") + " "; }
    /** 5.260 (print do Eric, 28/12 23:20: "Aeroporto Internacional de Porto Alegre, Dropoff, São João" deu PERIGO: DESTINO ANCHIETA): o terminal não é o bairro. Só quando o endereço COMEÇA pelo aeroporto e não tem rua
     *  ("Av. Senador Salgado Filho" é em Viamão e "aeroporto" solto é nome do mapa). Shopping é "de dia pode", qualquer que seja o bairro em volta. */
    private static final Pattern AERO = Pattern.compile("^[ ,]*(?:aeroporto|terminal \\d,? aeroporto) +(?:internacional|salgado|de porto|poa|\\(?poa)"), SHOP = Pattern.compile("^[ ,]*(?:shopping (?:iguatemi|total|praia de belas)|barra ?shopping(?: ?sul)?|bourbon|praia de belas shopping|moinhos shopping|iguatemi|pucrs|puc rs|hospital sao lucas)(?![a-z])");
    private static Local ponto24(String t) { if (TIPO.matcher(t).find() || Pattern.compile("viamao|canoas|alvorada|gravatai|cachoeirinha|novo hamburgo|sao leopoldo|caxias").matcher(t).find()) return null;
        if (AERO.matcher(t).find()) { Local l = new Local(BOM, "Aeroporto"); l.rua = true; return l; } Matcher m = SHOP.matcher(t); if (m.find()) { Local l = new Local(DIA, titulo(m.group().replaceAll("^[ ,]+", ""))); l.rua = true; return l; } return null; }
    static Local calcula(String endereco, String aqui) {
        String t = limpo(endereco); if (aqui == null || aqui.equals("porto alegre")) { Local p24 = ponto24(t); if (p24 != null) return p24; }
        String cid = null; int fim = t.length(); Matcher c = CID.matcher(t); while (c.find()) { String resto = t.substring(c.end()); if (resto.replaceAll("\\brs\\b|\\brio grande do sul\\b|brasil|\\bdo sul\\b", "").replaceAll("[^a-z]", "").length() > 3) continue; cid = c.group(1).replaceAll("\\s+", " "); fim = c.start(); break; }
        if (cid == null) { int v = t.lastIndexOf(',') < 0 ? -1 : t.replaceAll("[ ,\\-]+(?:rs)?[ ,\\-]*$", "").lastIndexOf(','); if (v > 0) { String u = t.substring(v + 1).replaceAll("\\brs\\b", "").replaceAll("[^a-z ]", "").trim(); if (u.length() >= 7 && bairro(u) == null) for (String z : RiscoMetro.CIDADES) if (z.length() >= 7 && dist(u, z, 1) <= 1) { cid = z; fim = v; break; } } } // 5.258: "alvvorada"
        if (cid == null) { if (aqui != null && aqui.isEmpty()) return new Local(FORA, ""); cid = aqui == null ? "porto alegre" : aqui; } if (VALE.contains(cid)) { Local f = new Local(FORA, titulo(cid)); f.cidade = cid; return f; }
        String h = t.substring(0, fim).replaceAll(", rio grande do sul", "").replaceAll("[ ,]+$", ""); String[] partes = h.split(","); String ult = partes.length == 0 ? "" : partes[partes.length - 1].trim();
        if (!cid.equals("porto alegre")) { String k = solto(ult); for (String z : OK_VIZINHO.split(";")) if (z.startsWith(cid + ":")) for (String b : z.substring(cid.length() + 1).split(",")) if (solto(b).equals(k)) { Local l = new Local(DIA, titulo(ult) + " de " + titulo(cid)); l.cidade = cid; return l; }
            boolean temB = !ult.isEmpty() && !ult.matches(".*\\d.*") && !TIPO.matcher(ult + " x").find() && ult.length() < 32; Local l = new Local(PERIGO, titulo(cid) + (temB && partes.length > 1 ? ", " + titulo(ult) : "")); l.cidade = cid; return l; }
        // bairro escrito: de trás pra frente, o primeiro pedaço que é um bairro (e não uma rua com nome de bairro)
        String esc = null; for (int i = partes.length - 1; i >= 0 && i >= partes.length - 3 && esc == null; i--) { String p = partes[i].trim(); if (p.isEmpty() || TIPO.matcher(p + " x").find()) continue; esc = bairro(p); }
        int[][] tr = trechos(h.trim() + " "); int[] lug = null; if (tr == null) { String k = solto(h); int tam = 0; for (Map.Entry<String, int[]> e : LUGARES.entrySet()) if (e.getKey().length() > tam && (" " + k + " ").contains(" " + e.getKey() + " ")) { lug = e.getValue(); tam = e.getKey().length(); } }
        if (lug != null) tr = new int[][]{{0, 0, lug[0], lug[1]}};
        // 5.257: sem cidade escrita, com um bairro que não é de Porto Alegre ("Av. Sen. Salgado Filho, 1820 - Cecília" é Viamão): a rua de mesmo nome da capital não vale, só se o número existir nela
        if (tr != null && lug == null && esc == null && fim == t.length() && partes.length > 1 && ult.matches("[a-z' ]{4,40}") && !TIPO.matcher(ult + " x").find() && !(tr.length > 0 && noNumero(h, tr))) tr = null;
        if (esc != null && tr != null) { List<int[]> so = new ArrayList<>(); for (int[] a : tr) if (solto(nome(BAIRROS.get(a[2]))).equals(solto(esc))) so.add(a); if (!so.isEmpty()) tr = so.toArray(new int[0][]); }
        Local best = null; if (tr != null) { // sem o número, a rua que passa por vários bairros vale pelo pior
            for (int[] a : tr) { String b = nome(BAIRROS.get(a[2])); Local l = new Local(NIVEL.get(solto(b)), b); l.rua = true; if (a[3] >= 0) { l.perto = nome(BAIRROS.get(a[3])); if (l.nivel == BOM) { l.nivel = DIA; l.divisa = true; } } if (best == null || l.nivel > best.nivel) best = l; } }
        if (esc != null) { Local e = new Local(NIVEL.get(solto(esc)), esc); if (best == null) best = e; else if (e.nivel >= best.nivel) { e.rua = true; e.perto = best.perto; e.divisa = best.divisa && e.nome.equals(best.nome); best = e; } } // o app diz um bairro e a prefeitura outro: vale o pior
        if (best == null) best = new Local(NAO_SEI, NAO); return best;
    }
    private static boolean noNumero(String h, int[][] tr) { Matcher q = Pattern.compile("[ ,](\\d{1,5})(?=\\s*,|\\s*$|\\s+-)").matcher(h); int n = -1; while (q.find()) n = Integer.parseInt(q.group(1)); if (n < 0) return false; for (int[] a : tr) if (a[0] > 0 && n >= a[0] && n <= a[1]) return true; return false; }
    /** 5.259. Pura: "Alto Petrópolis", "Vila Bom Fim", "Boa Vista do Norte": tem o nome de um bairro bom, mas é outro lugar. */
    private static boolean engana(String k, String b) { if (NIVEL.get(b) == PERIGO) return false; String r = (" " + k + " ").replace(" " + b + " ", " | "); return r.matches(".*\\b(?:a[l1]to|vl|vi[l1]a|v[l1][l1]a|jardlm|parque|morro|[l1]oteamento|novo|nova|cohab|conjunto|beco|chacara|recanto) \\|.*") || r.matches(".*\\| (?:do su[l1]|do norte|ve[l1]ho|ve[l1]ha|novo|nova|ll|lll)\\b.*"); }
    private static String bairro(String p) {
        String k = solto(p); if (NOME.containsKey(k)) return NOME.get(k); String m = null; for (String b : NOME.keySet()) if (b.length() >= 6 && !engana(k, b) && (" " + k + " ").contains(" " + b + " ") && (m == null || b.length() > m.length())) m = b; if (m != null) return NOME.get(m);
        { String u = null; int nv = -9; boolean ok = true; if (k.replace(" ", "").length() >= 5) for (String b : NOME.keySet()) { if (!b.startsWith(k)) continue; if (nv != -9 && nv != NIVEL.get(b)) ok = false; nv = NIVEL.get(b); u = b; } if (ok && u != null) return NOME.get(u); } // 5.258: bairro cortado no fim ("rubem", "chacara das")
        String j = k.replace(" ", ""); if (j.length() < 7) return null; int best = 2; for (String b : NOME.keySet()) { int d = dist(j, b.replace(" ", ""), 1); if (d < best) { best = d; m = b; } } return best < 2 ? NOME.get(m) : null; // leitura da imagem com 1 letra errada
    }

    /** Pura: o endereço do GPS ("Petrópolis, Porto Alegre, Av. Dr. Nilo Peçanha, 384 - Petrópolis, Porto Alegre - RS, 90470-001, Brasil") no formato das ofertas: do primeiro "Rua/Av" até a cidade. */
    public static String doGps(String g) { String t = Receipt99.normalized(g == null ? "" : g).replaceAll(",? *\\d{5}-?\\d{3}.*$", "").replaceAll(" *- *rs\\b.*$", ""); Matcher m = TIPO.matcher(t); if (m.find()) return t.substring(m.start()); int k = t.lastIndexOf(", porto alegre"); return k > 0 ? t.substring(0, k) + ", porto alegre" : t; }

    // ---------- as duas pontas da oferta do Uber (cada endereço termina em ", cidade") ----------
    private static final Pattern FIM = Pattern.compile("(?:[,\\-]\\s*|(?<=[a-z] ))(?:" + String.join("|", RiscoMetro.CIDADES).replace(" ", "\\s+") + "|" + String.join("|", VALE).replace(" ", "\\s+") + ")(?![a-z])(?! alegre)");
    /** Pura: {busca, destino}; "" quando não dá pra separar. */
    public static String[] pontas(String text) {
        String t = Receipt99.normalized(text == null ? "" : text); List<int[]> f = new ArrayList<>(); Matcher m = FIM.matcher(t); int ant = 0;
        while (m.find()) { String c = t.substring(m.start(), m.end()); boolean certo = c.startsWith(",") || c.startsWith("-") || c.trim().startsWith("porto"); /* 5.259: "Alvorada"/"Viamão" soltos são nomes do mapa, só valem com uma rua antes */ if (!certo && !TIPO.matcher(t.substring(ant, m.start()) + " x").find()) continue; f.add(new int[]{m.start(), m.end()}); ant = m.end(); } int n = f.size(); if (n == 0) return new String[]{"", ""};
        String d = t.substring(n > 1 ? f.get(n - 2)[1] : 0, f.get(n - 1)[1]); if (n == 1) return BairroBom.destino(t) != null ? new String[]{"", corta(d)} : new String[]{corta(d), ""}; return new String[]{corta(t.substring(n > 2 ? f.get(n - 3)[1] : 0, f.get(n - 2)[1])), corta(d)};
    }
    /** Tira o que vem antes do endereço (preço, nota, nomes do mapa): começa no último "12 minutos 4,2 km" ou no último "Rua". */
    private static String corta(String s) { int i = 0; Matcher k = Pattern.compile("\\d ?k?m\\b\\s*\\)?").matcher(s); while (k.find()) if (s.substring(k.end()).replaceAll("[^a-z]", "").length() >= 10) i = k.end(); s = s.substring(i); int r = -1; Matcher t = TIPO.matcher(s); while (t.find()) r = t.start(); return r > 0 ? s.substring(r) : s; }
}
