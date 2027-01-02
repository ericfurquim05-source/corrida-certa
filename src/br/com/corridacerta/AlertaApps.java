package br.com.corridacerta;

import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 5.249 (Eric, 28/12 14:43: "tem que botar esse alerta de perigo também no 99... o certo era funcionar no inDrive também"):
 * o mesmo mapa de risco do Uber nas ofertas da 99 e do inDrive. Só lê e avisa (voz, vibração e cartão roxo); na 99 nunca toca na tela;
 * no inDrive só aperta "Pular" nos lugares perigosos (5.251). Nunca aceita.
 * Na 99 o bairro vem quase sempre sem a cidade ("Rua X, 100, Restinga (7 min 3 km)"). O inDrive nunca foi lido antes: a tela dele
 * vai para o diagnóstico para conferir com uma oferta de verdade.
 */
public final class AlertaApps {
    private AlertaApps() { }
    static final String INDRIVE = "sinet.startup.inDriver";
    public static final class Oferta { /** os dois endereços foram achados pela rua (não pela ordem dos trechos). */ public boolean soltos; /** km só da viagem. */ public double viagem = -1; public String texto = "", busca = "", destino = ""; public long cents = -1; public double km = 0; }
    public static final class Aviso { public String frase; public final Set<String> lugares = new LinkedHashSet<>(); public long cents = -1; public double km = 0; public boolean lugar = true, /** 5.252: bairro perigoso conhecido de Porto Alegre ou da lista (pode apertar Pular); cidade vizinha e endereço não reconhecido só avisam. */ pular;
        public String chave() { return cents + "|" + lugares + (lugar ? "" : frase); } }

    private static final Pattern LEG = Pattern.compile("(?:\\d{1,3}\\s*min\\w*\\s*)?\\(\\s*(?:\\d{1,3}\\s*min\\w*\\.?,?\\s*)?(\\d{1,3}(?:[.,]\\d{1,2})?)\\s*(km|m)\\s*\\)?");
    private static final Pattern MONEY = Pattern.compile("r\\s?[$s]\\s?(\\d{1,4})[,.](\\d{2})(?!\\d|\\s*/\\s*k)");
    private static final Pattern PASS = Pattern.compile("([1-5])[,.](\\d{2})\\D{0,4}(\\d{1,5})\\s*corridas?");
    private static long valor(Matcher m) { return Long.parseLong(m.group(1)) * 100 + Long.parseLong(m.group(2)); }

    /** Pura: separa a tela da 99 em ofertas (cada uma termina no seu botão "Aceitar"). Tela sem botão de aceitar ou sem trecho "(7 min 3 km)" não é oferta. */
    /** 5.257 (telas reais da 99 em Porto Alegre, 28/12 21:08): na lista o botão é "Escolher"; "Tentando encontrar" fica no rodapé e às vezes é a única pista. */
    private static final Pattern BOTAO99 = Pattern.compile("\\baceitar\\b|\\bescolher\\b|tentando encontrar");
    /** 5.257. Pura: tira o que vem depois do botão ("moinhos de vento x aceitar augusta": Augusta é nome do mapa), só quando a rua antes dele já foi reconhecida no mapa da prefeitura. */
    static String semRabo(String e) { Matcher m = RABO.matcher(e); if (!m.find() || m.start() < 6) return e; String c = e.substring(0, m.start()); LocalPoa.Local l = LocalPoa.local(c, null); return l.rua && l.nivel != LocalPoa.NAO_SEI ? c : e; }
    private static final Pattern RABO = Pattern.compile("(?:\\s[x×])?\\s(?:aceitar|escolher|tentando encontrar)\\b|\\s[x×]\\s*$");
    /** 5.257. Pura: acha os endereços depois do 1º trecho, um por "Rua/Av", em qualquer ordem que a imagem leia. O 1º é a busca, o último é o destino. */
    static void enderecos99(Oferta o, String x, int ini) {
        String t = LEG.matcher(x.substring(ini)).replaceAll(" ; ").replace('\n', ' '); List<String> ruas = new ArrayList<>();
        for (String p : t.split(";")) for (String e0 : LocalPoa.ruasDe(p)) { String e = semRabo(e0); LocalPoa.Local l = LocalPoa.local(e, null); if (l.nivel == LocalPoa.NAO_SEI && ruas.size() >= 2) continue; String c = e.replaceAll("[^a-z0-9]", ""); if (ruas.isEmpty() || !ruas.get(ruas.size() - 1).replaceAll("[^a-z0-9]", "").equals(c)) ruas.add(e); }
        if (ruas.size() < 2) return; o.busca = ruas.get(0); o.destino = ruas.get(ruas.size() - 1); o.soltos = true;
    }
    public static List<Oferta> ofertas(List<String> linhas) {
        List<Oferta> out = new ArrayList<>(); if (linhas == null) return out;
        String t = Receipt99.normalized(String.join(" \n ", linhas));
        if (!BOTAO99.matcher(t).find() || t.contains("regras da cidade") || t.contains("finalizar corrida") || t.contains("seus ganhos")) return out;
        String[] partes = t.split("(?<=\\baceitar\\b)|(?<=\\bescolher\\b)"); List<String> blocos = new ArrayList<>(); StringBuilder b = new StringBuilder();
        for (String p : partes) { b.append(p); if (LEG.matcher(b).find() || blocos.isEmpty()) { blocos.add(b.toString()); b.setLength(0); } }
        if (b.length() > 0 && !blocos.isEmpty()) blocos.set(blocos.size() - 1, blocos.get(blocos.size() - 1) + b); // o que vem depois do último botão (a imagem às vezes lê o endereço por último)
        for (int i = 0; i < blocos.size(); i++) {
            String x = blocos.get(i); Oferta o = new Oferta(); o.texto = x; List<int[]> pos = new ArrayList<>(); Matcher m = LEG.matcher(x);
            while (m.find()) { double k = Double.parseDouble(m.group(1).replace(',', '.')); if (m.group(2).equals("m")) k /= 1000; if (pos.size() < 2) o.km += k; if (pos.size() == 1) o.viagem = k; pos.add(new int[]{m.start(), m.end()}); }
            if (pos.isEmpty()) continue;
            Matcher v = MONEY.matcher(x); int ini = pos.get(0)[0]; while (v.find()) if (o.cents < 0 || v.start() < ini) o.cents = valor(v); // o preço fica antes do 1º trecho
            Matcher ac = Pattern.compile("^ (?:por )?\\s*" + MONEY.pattern()).matcher(i + 1 < partes.length && blocos.size() == partes.length - 1 ? partes[i + 1] : ""); if (ac.find()) o.cents = valor(ac);
            if (pos.size() == 2) { String meio = x.substring(pos.get(0)[1], pos.get(1)[0]), fim = x.substring(pos.get(1)[1]);
                if (meio.replaceAll("[^a-z]", "").length() >= 6 && fim.replaceAll("[^a-z]", "").replace("aceitar", "").length() >= 4) { o.busca = meio; o.destino = fim; } } // os dois endereços no lugar certo
            enderecos99(o, x, pos.get(0)[1]); // 5.257: a rua ganha da ordem (o "jardim sabara" do mapa virava a busca)
            out.add(o);
        }
        return out;
    }
    /** Pura: o endereço do jeito que o mapa de risco espera (bairro entre vírgulas; "(Bairro)" e quebra de linha viram vírgula). */
    public static String endereco(String t, boolean quebra) {
        String x = LEG.matcher(Receipt99.normalized(t == null ? "" : t)).replaceAll(" , ").replaceAll("\\baceitar\\b|\\besperando passageiro\\b|\\bbairro\\b", " , ").replaceAll("[()\\[\\]|•·]", " , ");
        return (quebra ? x.replace("\n", " , ") : x.replace("\n", " ")).replaceAll("r\\s?[$s]\\s?\\d", " , 0");
    }
    private static final int NADA = 0; // sem a checagem de passageiro do Uber
    private static Set<String> perigos(String t, boolean quebra, List<RiscoMetro.Item> mapa, boolean metro, int hora) {
        RiscoMetro.Alerta a = RiscoMetro.alerta(endereco(t, quebra), mapa, metro, hora, false, NADA); return a != null && a.forte && a.lugar ? a.nomes : new LinkedHashSet<>();
    }
    /** "Formosa", não "Formosa e Alvorada": o bairro ganha da cidade inteira. */
    private static String nomes(Set<String> s) { StringBuilder b = new StringBuilder(); List<String> cid = java.util.Arrays.asList(RiscoMetro.CIDADES); boolean tem = false; for (String n : s) if (!cid.contains(Receipt99.normalized(n))) tem = true;
        for (String n : s) { if (tem && cid.contains(Receipt99.normalized(n))) continue; boolean maior = false; for (String o : s) if (!o.equals(n) && o.startsWith(n + " ")) maior = true; if (maior) continue; if (b.length() > 0) b.append(" e "); b.append(n); } return b.toString(); }
    /** Pura: passageiro da 99 ("4,92 • 125 corridas"): nota abaixo do mínimo ou menos de 30 corridas, ou null. */
    public static String passageiro99(String t, int min) {
        Matcher m = PASS.matcher(Receipt99.normalized(t == null ? "" : t)); if (!m.find()) return null; int n = Integer.parseInt(m.group(1)) * 100 + Integer.parseInt(m.group(2)), v = Integer.parseInt(m.group(3));
        return v < RiscoMetro.VIAGENS_MIN ? "passageiro com " + v + (v == 1 ? " corrida" : " corridas") : n < RiscoMetro.notaMin(v, min) ? "passageiro com nota " + n / 100 + "," + String.format(Locale.ROOT, "%02d", n % 100) : null;
    }
    /** 5.252. Pura: "Rio Branco" sem cidade escrita, em Porto Alegre, não é o Rio Branco de Canoas: tira os nomes que são só de outra cidade. */
    private static void outraCidade(Set<String> s, LocalPoa.Local l, List<RiscoMetro.Item> mapa) { if (l == null || l.nivel == LocalPoa.NAO_SEI) return; java.util.Iterator<String> it = s.iterator(); while (it.hasNext()) { String n = it.next(); if (!LocalPoa.ePoa(n)) continue; /* 5.257: "Cecília" só existe em Viamão: continua valendo */ boolean outra = false, mesma = false; for (RiscoMetro.Item i : mapa) if (i.nome.replaceAll("\\s*@.*", "").equals(n)) { if (i.cidade != null && !i.cidade.equals(l.cidade)) outra = true; else mesma = true; } if (outra && !mesma) it.remove(); } }
    /** 5.252. Pura: põe no conjunto o que o mapa completo acha deste endereço (se ainda não está lá). */
    private static LocalPoa.Local ruas(Set<String> s, String endereco, String aqui, int hora) { LocalPoa.Local l = LocalPoa.local(endereco, aqui); if (l.alerta(hora) && !(l.nivel == LocalPoa.NAO_SEI && !s.isEmpty()) && !RiscoMetro.ja(s, l)) s.add(l.dito()); return l; }
    private static boolean conhecido(Set<String> s, LocalPoa.Local... ls) { for (LocalPoa.Local l : ls) if (l != null && l.nivel == LocalPoa.PERIGO && l.cidade.equals("porto alegre")) return true; List<String> cid = java.util.Arrays.asList(RiscoMetro.CIDADES); for (String n : s) { boolean c = n.startsWith(LocalPoa.NAO); for (String x : cid) if (Receipt99.normalized(n).startsWith(x)) c = true; if (!c && ls.length == 0) return true; } return false; }
    /** Pura: o que avisar numa oferta da 99, ou null. */
    public static Aviso avalia(Oferta o, List<RiscoMetro.Item> mapa, boolean metro, int hora, boolean checaPassageiro) { return avalia(o, mapa, metro, null, hora, checaPassageiro); }
    public static Aviso avalia(Oferta o, List<RiscoMetro.Item> mapa, boolean metro, String aqui, int hora, boolean checaPassageiro) {
        if (!metro) return null; Aviso a = new Aviso(); a.cents = o.cents; a.km = o.km; if (!o.destino.isEmpty() && !o.busca.isEmpty()) mapa = LocalPoa.semMenos(mapa, hora, LocalPoa.local(o.busca, aqui), LocalPoa.local(o.destino, aqui)); // 5.261
        Set<String> todos = perigos(o.soltos ? o.busca + " ; " + o.destino : o.texto, false, mapa, true, hora), d = o.destino.isEmpty() ? new LinkedHashSet<>() : perigos(o.destino, false, mapa, true, hora), b = o.busca.isEmpty() ? new LinkedHashSet<>() : perigos(o.busca, false, mapa, true, hora);
        if (!o.destino.isEmpty() && !o.busca.isEmpty()) { Set<String> antes = new LinkedHashSet<>(d); antes.addAll(b); outraCidade(d, LocalPoa.local(o.destino, aqui), mapa); outraCidade(b, LocalPoa.local(o.busca, aqui), mapa); for (String z : antes) if (!d.contains(z) && !b.contains(z)) todos.remove(z); }
        LocalPoa.Local cf = LocalPoa.confere(o.destino, o.busca, o.viagem); if (cf != null && cf.alerta(hora)) d.add(cf.dito()); /* 5.259 */ if (!o.destino.isEmpty()) ruas(d, o.destino, aqui, hora); if (!o.busca.isEmpty()) ruas(b, o.busca, aqui, hora); else if (o.destino.isEmpty() && todos.isEmpty()) todos.add("endereço " + LocalPoa.NAO); // 5.252
        a.lugares.addAll(d); a.lugares.addAll(b); boolean certo = a.lugares.containsAll(todos); a.lugares.addAll(todos);
        String p = checaPassageiro ? passageiro99(o.texto, RiscoMetro.NOTA_MIN) : null;
        if (a.lugares.isEmpty()) { if (p == null || !(o.km > 0) || o.cents < o.km * 170) return null; a.lugar = false; a.frase = p; return a; } // só o passageiro: fala nas que pagam alguma coisa
        if (certo) a.frase = (d.isEmpty() ? "" : "destino " + nomes(d)) + (d.isEmpty() || b.isEmpty() ? "" : " e ") + (b.isEmpty() ? "" : "busca " + nomes(b)); else a.frase = nomes(a.lugares);
        if (p != null) a.frase += " e " + p; return a;
    }
    private static final Map<Long, Long> duvidas = new java.util.HashMap<>();
    /** Pura: o aviso é só "não reconheci"? */
    public static boolean soDuvida(Aviso a) { if (!a.lugar || a.lugares.isEmpty()) return false; for (String n : a.lugares) if (!n.contains(LocalPoa.NAO)) return false; return true; }
    /** 5.257. Pura: "Destino bom na 99" quando as duas pontas foram reconhecidas e o destino é bom, ou null. */
    public static String bom99(Oferta o, List<RiscoMetro.Item> mapa, String aqui, int hora, boolean pas) { if (!o.soltos || avalia(o, mapa, true, aqui, hora, pas) != null) return null; LocalPoa.Local l = LocalPoa.local(o.destino, aqui), u = LocalPoa.local(o.busca, aqui); if (l.menosAgora(hora) || u.menosAgora(hora)) return "99, menos pior: " + (l.menosAgora(hora) ? "destino " + l.nome : "busca " + u.nome) + ". Deixa e sai"; return l.nivel == LocalPoa.BOM ? "99, destino bom: " + l.nome : null; }
    /** Pura: a frase falada (com mais de uma oferta na tela, diz de qual é). */
    public static String voz(String app, List<Aviso> as, int naTela) {
        StringBuilder b = new StringBuilder("Alerta " + app + ": "); int n = 0;
        for (Aviso a : as) { if (n++ > 0) b.append(". E "); if (naTela > 1 && a.cents > 0) b.append("a de ").append(Voz.reais(a.cents)).append(", "); b.append(a.frase); if (n == 3) break; }
        return b.toString();
    }
    /** Pura: oferta aberta no inDrive (print do Eric, 28/12 14:46: "Pedido de viagem", "R$ 1,4/km ~5,0 km", "R$ 8", A "Rua Carumbé 337 (Bom Jesus)", B "R. Dois, 454 (Jardim Carvalho, Porto Alegre - RS)",
     *  "Aceitar por R$ 8"). Na lista o endereço não aparece: só avalia com a oferta aberta. null = nada a avisar. */
    public static Aviso indrive(List<String> linhas, List<RiscoMetro.Item> mapa, boolean metro, int hora, boolean imagem, boolean checaPassageiro) { return indrive(linhas, mapa, metro, null, hora, imagem, checaPassageiro); }
    public static Aviso indrive(List<String> linhas, List<RiscoMetro.Item> mapa, boolean metro, String aqui, int hora, boolean imagem, boolean checaPassageiro) {
        String t = Receipt99.normalized(String.join(" \n ", linhas)); if (!metro || !t.contains("aceitar") || !MONEY_SOLTO.matcher(t).find() || ANDANDO.matcher(t).find()) return null;
        Aviso a = valores(t); Matcher m;
        List<String> par = enderecos(t); if (par.size() >= 2) { LocalPoa.Local[] ls = new LocalPoa.Local[par.size()]; for (int i = 0; i < ls.length; i++) ls[i] = LocalPoa.local(par.get(i), aqui); mapa = LocalPoa.semMenos(mapa, hora, ls); } /* 5.261 */ Set<String> todos = perigos(t, !imagem, mapa, true, hora); // "rua x 337 (bairro)"
        Set<String> b = new LinkedHashSet<>(), d = new LinkedHashSet<>(), antes = new LinkedHashSet<>();
        for (int i = 0; i < par.size(); i++) { Set<String> q = perigos(par.get(i), false, mapa, true, hora); antes.addAll(q); outraCidade(q, LocalPoa.local(par.get(i), aqui), mapa); (i == 0 ? b : d).addAll(q); } // com parada no meio: 1º é a busca, o resto é destino
        for (String z : antes) if (!b.contains(z) && !d.contains(z)) todos.remove(z); a.lugares.addAll(todos);
        a.pular = !todos.isEmpty() && conhecido(todos); // 5.252: rua por rua
        for (int i = 0; i < par.size(); i++) { LocalPoa.Local l = ruas(i == 0 ? b : d, par.get(i), aqui, hora); if (!l.menosAgora(hora) && conhecido(new LinkedHashSet<>(), l)) a.pular = true; }
        Set<String> dois = new LinkedHashSet<>(b); dois.addAll(d); a.lugares.addAll(dois); boolean certo = !dois.isEmpty() && dois.containsAll(todos);
        a.frase = certo ? (d.isEmpty() ? "" : "destino " + nomes(d)) + (d.isEmpty() || b.isEmpty() ? "" : " e ") + (b.isEmpty() ? "" : "busca " + nomes(b)) : nomes(a.lugares);
        if (t.contains("tenha cuidado ness")) { if (a.lugares.isEmpty()) { a.lugares.add("aviso do inDrive"); a.frase = "o próprio inDrive pede cuidado nesse percurso"; } }
        String p = null; if (checaPassageiro) { m = Pattern.compile("(?<!\\d)([1-5])[,.](\\d{2})\\s*\\(\\s*(\\d{1,5})\\s*\\)").matcher(t); if (m.find()) { int n = Integer.parseInt(m.group(1)) * 100 + Integer.parseInt(m.group(2)), v = Integer.parseInt(m.group(3));
            p = v < RiscoMetro.VIAGENS_MIN ? "passageiro com " + v + (v == 1 ? " corrida" : " corridas") : n < RiscoMetro.NOTA_MIN ? "passageiro com nota " + n / 100 + "," + String.format(Locale.ROOT, "%02d", n % 100) : null; } }
        if (a.lugares.isEmpty()) { if (p == null || !(a.km > 0) || a.cents < a.km * 170) return null; a.lugar = false; a.frase = p; return a; }
        if (p != null) a.frase += " e " + p; return a;
    }
    /** 5.254: em corrida do inDrive? A dica "Parado aqui?" saiu às 16:25 com passageiro do inDrive no carro. Pura: 1 começou, -1 acabou, 0 não diz nada. */
    public static int viagemIndrive(String t) { return t.contains("viagem concluida") || t.contains("pedidos de viagem") || t.contains("viagem cancelada") || t.contains("avalie") ? -1 : t.contains("a viagem comecou") || t.contains("aperte o cinto") || t.contains("passageiro esta a caminho") || t.contains("cancelar viagem") || t.contains("va ate o passageiro") ? 1 : 0; }
    private static volatile long corridaIndriveAt; static boolean emCorridaIndrive(long now) { return corridaIndriveAt > 0 && now - corridaIndriveAt < 60 * 60_000L; }
    private static final Pattern MONEY_SOLTO = Pattern.compile("r\\s?[$s]\\s?\\d|\\d\\s?(?:r[$]|brl)"), ANDANDO = Pattern.compile("cheguei|estou no local|iniciar (?:a )?(?:viagem|corrida)|(?:finalizar|concluir|terminar) (?:a )?(?:viagem|corrida)");

    // ---------- no aparelho ----------
    private static android.os.Handler h; private static android.os.Handler main() { if (h == null) h = new android.os.Handler(android.os.Looper.getMainLooper()); return h; }
    /** Sem GPS novo vale a última posição: na dúvida alerta. */
    private static boolean metro(CopilotService s, String t) { return Store.prefs(s).getBoolean(RiscoMetro.PREF_ON, true) && RiscoMetro.emMetro(t, !Double.isNaN(Geo.lat), Geo.lat, Geo.lon); }
    private static int hora(long now) { Calendar k = Calendar.getInstance(); k.setTimeInMillis(now); return k.get(Calendar.HOUR_OF_DAY); }
    private static final Map<String, Long> ditos = new java.util.HashMap<>(); private static String ultima = ""; private static Set<String> ultimosLugares = new LinkedHashSet<>(); private static long ultimaAt; private static boolean repetiu = true;
    private static final Map<String, Long> vetados = new java.util.HashMap<>();
    /** Pura: fala de novo? Cada aviso uma vez a cada "espera" ms. */
    public static boolean novo(Map<String, Long> ditos, String chave, long now, long espera) { Long t = ditos.get(chave); if (t != null && now - t < espera && now >= t) return false; if (ditos.size() > 200) ditos.clear(); ditos.put(chave, now); return true; }

    /** Toda leitura da tela da 99 (texto ou imagem) passa por aqui. */
    static synchronized void tela99(CopilotService s, List<String> linhas, long now) {
        try {
            List<Oferta> os = ofertas(linhas); if (os.isEmpty()) return; String tudo = String.join(" ", linhas); if (!metro(s, tudo)) return;
            LocalPoa.ensure(s); String aq = aqui(); List<RiscoMetro.Item> mapa = RiscoMetro.parse(RiscoMetro.lista(s)); boolean pas = Store.prefs(s).getBoolean(RiscoMetro.PREF_PASSAGEIRO, true);
            List<Aviso> novos = new ArrayList<>(); boolean mesma = false;
            for (Oferta o : os) { Aviso a = avalia(o, mapa, true, aq, hora(now), pas); if (a == null) continue;
                if (a.lugar && ultimosLugares.equals(a.lugares)) mesma = true;
                if (a.lugar && now - ultimaAt < 15_000L && ultimosLugares.containsAll(a.lugares)) continue; // a mesma oferta lida de outro jeito (texto e imagem)
                if (soDuvida(a)) { Long v = duvidas.get(o.cents); if (v == null || now - v > 30_000L) { if (duvidas.size() > 50) duvidas.clear(); duvidas.put(o.cents, now); continue; } if (now - v < 1500) continue; } // 5.257: a 1ª foto às vezes sai cortada: só fala que não reconheceu se continuar assim
                if (novo(ditos, a.chave(), now, 180_000L)) novos.add(a); }
            if (novos.isEmpty() && os.size() == 1) { String bom = bom99(os.get(0), mapa, aq, hora(now), pas); if (bom != null && novo(ditos, "bom99|" + os.get(0).cents, now, 120_000L)) { Trail.log(s.getFilesDir(), "99", "voz: " + bom); if (!calado(s, now)) Voz.say(s, bom, true); } }
            if (!novos.isEmpty()) avisa(s, "no 99", "99", novos, os.size(), now, true);
            else if (mesma && !repetiu && now - ultimaAt >= 4000 && now - ultimaAt <= 15_000) { repetiu = true; if (!calado(s, now)) { Trail.log(s.getFilesDir(), "99", "2º alerta de perigo: a oferta continua na tela"); UberReader.buzz(s); Voz.perigo(s, ultima); } }
        } catch (Throwable t) { try { Trail.log(s.getFilesDir(), "99", "alerta de perigo: erro " + t); } catch (Throwable ignored) { } }
    }
    /** 5.258: o mapa respondeu depois do "não reconheci": diz qual é o bairro. */
    static void achei(LocalPoa.Local l, long now) {
        try { CopilotService s = CopilotService.instance; if (s == null || !metro(s, "")) return; /* 5.270: em Lajeado falava "Achei o bairro: Lajeado, só de dia" */ String f = fraseAchei(l, hora(now)); Trail.log(s.getFilesDir(), "mapa", "voz: " + f); if (calado(s, now)) return; if (l.alerta(hora(now))) Voz.perigo(s, f); else Voz.say(s, f, true); } catch (Throwable ignored) { } }
    /** Pura. */
    public static String fraseAchei(LocalPoa.Local l, int hora) { return "Achei o bairro: " + l.dito() + (l.alerta(hora) ? ", perigo" : l.nivel == LocalPoa.BOM ? ", bairro bom" : l.menosAgora(hora) ? ", menos pior, deixa e sai" : ", só de dia"); }
    /** Com passageiro do Uber ou do Rota no carro não fala (mostra só o cartão). */
    private static boolean calado(CopilotService s, long now) { try { return Uber.inRide(now) || Busy.inRota(s, now); } catch (Throwable t) { return false; } }
    private static void avisa(CopilotService s, String onde, String app, List<Aviso> as, int naTela, long now, boolean desenha) {
        String f = voz(onde, as, naTela); boolean lugar = false; Set<String> ls = new LinkedHashSet<>(); for (Aviso a : as) if (a.lugar) { lugar = true; ls.addAll(a.lugares); }
        boolean mudo = calado(s, now); Trail.log(s.getFilesDir(), app, (mudo ? "cartão (em corrida, sem voz): " : "voz: ") + f);
        if (lugar) { ultima = f; ultimosLugares = ls; ultimaAt = now; repetiu = false; }
        if (!mudo) { UberReader.buzz(s); if (lugar) Voz.perigo(s, f); else Voz.say(s, f, true); }
        if (!desenha) return;
        StringBuilder c = new StringBuilder(); for (Aviso a : as) { if (c.length() > 0) c.append('\n'); c.append(a.lugar ? "⚠ PERIGO: " : "⚠ ").append(a.frase.toUpperCase(new Locale("pt", "BR"))); if (a.cents > 0) c.append('\n').append(app).append(" • ").append(Cartao.line(a.cents, a.km)); }
        final String txt = c.toString(); final boolean roxo = lugar; main().postDelayed(() -> cartao(s, txt, roxo ? ROXO : AMARELO, 12_000L), 200); // por cima dos outros cartões
    }
    /** 5.257. Pura: por que o automático não pode mexer nesta oferta (vazio = as duas ruas foram reconhecidas e nenhuma é de risco). Nome solto do mapa não conta. */
    public static Set<String> motivos99(String texto, List<RiscoMetro.Item> mapa, String aqui, int hora) {
        String t = Receipt99.normalized(texto); List<Oferta> os = ofertas(java.util.Arrays.asList(BOTAO99.matcher(t).find() ? texto : texto + " aceitar")); Set<String> p = new LinkedHashSet<>();
        for (Oferta o : os) if (!o.destino.isEmpty() && !o.busca.isEmpty()) { LocalPoa.adianta(o.busca, aqui); LocalPoa.adianta(o.destino, aqui); } // 5.295
        for (Oferta o : os) { if (o.destino.isEmpty() || o.busca.isEmpty()) { p.addAll(perigos(o.texto, false, mapa, true, hora)); p.add("endereço " + LocalPoa.NAO); continue; } Aviso a = avalia(o, mapa, true, aqui, hora, false); if (a != null) p.addAll(a.lugares); for (String e : new String[]{o.busca, o.destino}) { LocalPoa.Local l = LocalPoa.local(e, aqui); if (l.menosAgora(hora)) p.add(l.nome + " (menos pior: decide você)"); } /* 5.261: o automático não escolhe por ele */ }
        if (os.isEmpty()) p.add("endereço " + LocalPoa.NAO); return p;
    }
    /** O automático da 99 nunca aceita nem negocia corrida que passa por lugar perigoso (e lembra por 3 min, se a próxima leitura perder o bairro). */
    static synchronized String veta(CopilotService s, String texto, String chave, long now) {
        try {
            Long v = vetados.get(chave); if (v != null && now - v < 180_000L) return "lugar perigoso"; if (texto == null || !metro(s, texto)) return null;
            LocalPoa.ensure(s); Set<String> p = motivos99(texto, RiscoMetro.parse(RiscoMetro.lista(s)), aqui(), hora(now));
            if (p.isEmpty()) return null;
            boolean certo = false; for (String n : p) if (!n.contains(LocalPoa.NAO)) certo = true; if (certo) { if (vetados.size() > 100) vetados.clear(); vetados.put(chave, now); } /* 5.257: "não reconheci" não trava 3 min: a próxima foto pode ler direito */ return (certo ? "lugar perigoso: " : "") + nomes(p);
        } catch (Throwable t) { return null; }
    }
    private static android.view.WindowManager wm; private static android.widget.TextView view; private static int gen;
    /** Segura o cartão que já está na tela por mais este tempo. */
    private static void dura(long ms) { final int g = ++gen; main().postDelayed(() -> { if (g == gen) { some(); aberta = ""; } }, ms); }
    private static void cartao(CopilotService s, String txt, int cor, long ms) {
        try {
            some(); float d = s.getResources().getDisplayMetrics().density; wm = (android.view.WindowManager) s.getSystemService(android.content.Context.WINDOW_SERVICE);
            android.widget.TextView t = new android.widget.TextView(s); t.setText(txt); t.setTextColor(0xFFFFFFFF); t.setTextSize(20); t.setTypeface(null, android.graphics.Typeface.BOLD); int p = Math.round(14 * d); t.setPadding(p, p, p, p);
            android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable(); bg.setColor(cor); bg.setCornerRadius(18 * d); t.setBackground(bg);
            android.view.WindowManager.LayoutParams lp = new android.view.WindowManager.LayoutParams(s.getResources().getDisplayMetrics().widthPixels - Math.round(24 * d), -2, android.view.WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                    android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE, android.graphics.PixelFormat.TRANSLUCENT);
            lp.gravity = android.view.Gravity.TOP | android.view.Gravity.CENTER_HORIZONTAL; lp.y = Math.round(40 * d); wm.addView(t, lp); view = t;
            dura(ms);
        } catch (Throwable t) { try { Trail.log(s.getFilesDir(), "99", "cartão de perigo não abriu: " + t); } catch (Throwable ignored) { } }
    }
    private static void some() { gen++; if (view != null && wm != null) try { wm.removeView(view); } catch (Throwable ignored) { } view = null; }

    // ---------- 5.251 (Eric, 28/12 16:06: "se não aparecer o alerta, quer dizer que tá de boa?... precisa aparecer pelo menos o cartãozinho verde"): toda oferta aberta no inDrive tem cartão ----------
    public static final int VERDE = 0xF02E7D32, ROXO = 0xF07B1FA2, AMARELO = 0xF0B7791F, CINZA = 0xF0475569;
    public static final class Cartao3 { public Aviso aviso; public String cabeca = ""; public int cor; public long cents = -1; public double km = 0; public String texto() { return cabeca + (cents > 0 ? "\ninDrive • " + Cartao.line(cents, km) : ""); } }
    /** Pura: "tijuca, alvorada" de "rua esperanca, 139 (tijuca, alvorada - rs)". */
    static String bairroDe(String par) { String g = par.replaceAll("(?s).*\\(", "").replace(")", "").replaceAll("\\s+", " ").replaceAll("\\s*-\\s*rs\\b.*", "").trim(); int k = g.lastIndexOf(" - "); if (k >= 0) g = g.substring(k + 3); return g.replace(", rio grande do sul", "").trim(); }
    /** Pura: o cartão da oferta aberta, ou null se não há oferta aberta. "aqui" = cidade do GPS (o inDrive não escreve a cidade quando é a mesma). */
    public static Cartao3 cartao3(List<String> linhas, List<RiscoMetro.Item> mapa, List<RiscoMetro.Item> bons, boolean metro, String aqui, int hora, boolean imagem, boolean checaPassageiro) {
        String t = Receipt99.normalized(String.join(" \n ", linhas)); if (!metro || !ABERTA.matcher(t).find() || ANDANDO.matcher(t).find()) return null;
        Cartao3 c = new Cartao3(); Aviso a = indrive(linhas, mapa, true, aqui, hora, imagem, checaPassageiro); c.aviso = a; Aviso v = valores(t); c.cents = v.cents; c.km = v.km;
        if (a != null && a.lugar) { c.cor = ROXO; c.cabeca = "⚠ PERIGO: " + a.frase.toUpperCase(new Locale("pt", "BR")); return c; }
        List<String> par = enderecos(t); if (par.size() < 2) { c.cor = AMARELO; c.cabeca = "NÃO LI OS 2 ENDEREÇOS: CONFIRA VOCÊ"; return c; }
        String pas = a != null ? "  ⚠ " + a.frase.toUpperCase(new Locale("pt", "BR")) : ""; Set<String> dia = new LinkedHashSet<>(); LocalPoa.Local dest = null; // 5.252: verde só quando a rua e o bairro são bons nas duas pontas
        LocalPoa.Local pior = null; for (String p : par) { dest = LocalPoa.local(p, aqui); if (dest.nivel == LocalPoa.DIA) dia.add(dest.dito()); if (dest.menosAgora(hora)) pior = dest; }
        if (dest.nivel == LocalPoa.FORA) { c.cor = CINZA; c.cabeca = "FORA DO MAPA, CONFIRA" + (dest.nome.isEmpty() ? "" : ": " + dest.nome.toUpperCase(new Locale("pt", "BR"))) + pas; }
        else if (pior != null) { c.cor = AMARELO; c.cabeca = "MENOS PIOR, DEIXA E SAI: " + (pior == dest ? "" : "BUSCA ") + pior.dito().toUpperCase(new Locale("pt", "BR")) + pas; } // 5.261
        else if (dest.nivel == LocalPoa.DIA) { c.cor = AMARELO; c.cabeca = (dest.medio() && RiscoMetro.noite(hora) ? "MÉDIO, DEIXA E SAI: " : "SÓ DE DIA: ") + dest.dito().toUpperCase(new Locale("pt", "BR")) + pas; }
        else { c.cor = pas.isEmpty() ? VERDE : AMARELO; c.cabeca = "✓ DESTINO BOM: " + dest.nome.toUpperCase(new Locale("pt", "BR")) + (dia.isEmpty() ? "" : " (BUSCA SÓ DE DIA)") + pas; }
        return c;
    }
    private static final Pattern ABERTA = Pattern.compile("aceitar por\\s*r\\s?[$s]");
    private static List<String> enderecos(String t) { List<String> par = new ArrayList<>(); Matcher m = Pattern.compile("[^()]{4,160}\\([^()]{3,110}\\)").matcher(t); while (m.find()) if (m.group().replaceAll("(?s).*\\(", "").replaceAll("[^a-z]", "").length() >= 4) par.add(m.group()); return par; }
    private static Aviso valores(String t) {
        Aviso a = new Aviso(); Matcher m = Pattern.compile("aceitar por\\s*r\\s?[$s]\\s?(\\d{1,4})(?:[,.](\\d{2}))?(?!\\d)").matcher(t); if (m.find()) a.cents = Long.parseLong(m.group(1)) * 100 + (m.group(2) == null ? 0 : Long.parseLong(m.group(2)));
        m = Pattern.compile("r\\s?[$s]\\s?(\\d{1,2}(?:[,.]\\d{1,2})?)\\s*/\\s*km").matcher(t); if (m.find() && a.cents > 0) { double r = Double.parseDouble(m.group(1).replace(',', '.')); if (r > 0) a.km = a.cents / 100.0 / r; } // o R$/km do inDrive já conta a busca
        return a;
    }

    // ---------- inDrive ----------
    private static long lidoAt, fotoAt, amostraAt; private static boolean marcada; private static volatile boolean fotoBusy; private static Object recognizer; private static final java.util.concurrent.ExecutorService worker = java.util.concurrent.Executors.newSingleThreadExecutor();
    static boolean eIndrive(CharSequence p) { return p != null && p.toString().startsWith(INDRIVE); }
    static void event(final CopilotService s, AccessibilityEvent e) {
        try { if (!eIndrive(e.getPackageName()) || e.getEventType() == AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED) return;
            if (marcada) return; long falta = Math.max(150, 900 - (System.currentTimeMillis() - lidoAt)); marcada = true;
            Olhos.linha("indrive").postDelayed(() -> { marcada = false; leIndrive(s); }, falta); } catch (Throwable ignored) { }
    }
    private static void leIndrive(CopilotService s) {
        lidoAt = System.currentTimeMillis(); List<String> l = new ArrayList<>(); boolean achou = false;
        try { List<AccessibilityWindowInfo> ws = s.getWindows(); if (ws != null) for (AccessibilityWindowInfo w : ws) { if (!eIndrive(Olhos.dono(w))) continue; AccessibilityNodeInfo r = w.getRoot(); if (r == null) continue; achou = true; junta(r, l, 0); r.recycle(); } } catch (Throwable ignored) { }
        if (!achou) { if (!aberta.isEmpty()) { aberta = ""; main().post(() -> some()); } return; }
        if (String.join("", l).replaceAll("[^A-Za-z0-9]", "").length() >= 60) telaIndrive(s, l, lidoAt, false); else if (metro(s, "")) foto(s);
    }
    private static void junta(AccessibilityNodeInfo n, List<String> out, int prof) {
        if (n == null || prof > 35 || out.size() > 300) return;
        if (n.isVisibleToUser()) { CharSequence t = n.getText(), c = n.getContentDescription(); if (t != null && t.length() > 0) out.add(t.toString()); else if (c != null && c.length() > 0) out.add(c.toString()); }
        for (int i = 0; i < n.getChildCount(); i++) { AccessibilityNodeInfo f = n.getChild(i); if (f != null) { junta(f, out, prof + 1); f.recycle(); } }
    }
    static synchronized void telaIndrive(CopilotService s, List<String> l, long now, boolean imagem) {
        try {
            String t = Receipt99.normalized(String.join(" | ", l)).replaceAll("sinet\\.\\S+", "").replaceAll("[\\s|]*\\|[\\s|]*", " | ").replaceAll("\\s+", " ");
            int vi = imagem ? 0 : viagemIndrive(t); if (vi != 0) corridaIndriveAt = vi > 0 ? now : 0; // 5.254
            if (now - amostraAt > 60_000L && MONEY_SOLTO.matcher(t).find()) { amostraAt = now; Trail.log(s.getFilesDir(), "indrive", "TEXTO LIDO" + (imagem ? " (imagem)" : "") + ": " + t.substring(0, Math.min(700, t.length()))); }
            LocalPoa.ensure(s); Cartao3 c = cartao3(l, RiscoMetro.parse(RiscoMetro.lista(s)), RiscoMetro.parse(BairroBom.lista(s)), metro(s, t), aqui(), hora(now), imagem, Store.prefs(s).getBoolean(RiscoMetro.PREF_PASSAGEIRO, true));
            if (!(c != null && c.aviso != null && c.aviso.lugar) && !imagem) { Aviso v = pagaPouco(l, Store.prefs(s).getInt(PREF_PULAR_MIN, PULAR_MIN)); // 5.251: o perigoso é tratado (e falado) abaixo
                if (v != null && pula(s, v, now)) { aberta = ""; main().post(() -> some()); return; } }
            if (c == null) { if (!aberta.isEmpty()) { aberta = ""; main().post(() -> some()); } return; } // a oferta fechou: o cartão sai junto
            Aviso a = c.aviso; boolean pulou = false;
            if (a != null && a.lugar && a.pular && !imagem && Store.prefs(s).getBoolean(PREF_PULAR, true)) pulou = pula(s, a, now);
            boolean fala = a != null && novo(ditos, (pulou ? "pulei|" : "indrive|") + a.chave(), now, 60_000L);
            if (pulou) { if (fala) { String f = "Pulei no inDrive: " + a.frase; Trail.log(s.getFilesDir(), "inDrive", "voz: " + f); if (!calado(s, now)) Voz.say(s, f, true); } }
            else if (fala) { List<Aviso> as = new ArrayList<>(); as.add(a); avisa(s, "no inDrive", "inDrive", as, 1, now, false); }
            else if (a != null && a.lugar && ultimosLugares.equals(a.lugares) && !repetiu && now - ultimaAt >= 4000 && now - ultimaAt <= 15_000) { repetiu = true; if (!calado(s, now)) { UberReader.buzz(s); Voz.perigo(s, ultima); } }
            final String txt = c.texto(), chave = txt + pulou; final int cor = c.cor;
            if (pulou) { aberta = ""; main().post(() -> some()); } // tela livre
            else if (!chave.equals(aberta)) { aberta = chave; Trail.log(s.getFilesDir(), "inDrive", "cartão: " + txt.replace("\n", " • ")); main().post(() -> cartao(s, txt, cor, 6000L)); } else main().post(() -> dura(6000L));
            if (!imagem && !relendo) { relendo = true; Olhos.linha("indrive").postDelayed(() -> { relendo = false; try { leIndrive(s); } catch (Throwable ignored) { } }, 2000); } // enquanto a oferta está aberta o cartão fica
        } catch (Throwable x) { try { Trail.log(s.getFilesDir(), "indrive", "alerta de perigo: erro " + x); } catch (Throwable ignored) { } }
    }
    private static volatile String aberta = ""; private static boolean relendo;
    private static String aqui() { try { if (Geo.hereText == null) return null; /* 5.254: parado há mais de 5 min o GPS não manda nada, mas a última cidade continua valendo */ String h = Receipt99.normalized(Geo.hereText); if (h.isEmpty()) return null; String r = ""; for (String c : RiscoMetro.CIDADES) if (h.contains(", " + c)) r = c; return r; /* "" = o GPS está fora da região */ } catch (Throwable t) { return null; } }
    // ---------- 5.251: "Pular" (Eric, 28/12 16:07: "quando venha esses bairros perigosos, já aperte em pular sozinho... já sai da minha tela") ----------
    public static final String PREF_PULAR = "indrive_pular";
    /** 5.251 (Eric, 28/12 16:12: "abaixo de 1,90 vamos apertar em pular... acima de 1,90 eu dou uma avaliada"): centavos por km, do jeito que o inDrive mostra; 0 = desligado. */
    public static final String PREF_PULAR_MIN = "indrive_pular_min"; public static final int PULAR_MIN = 190; public static final int[] OPCOES = {190, 200, 220, 0, 150, 170, 180};
    /** Pura: oferta aberta que mostra menos que o mínimo por km, ou null (sem o R$/km na tela não pula: pode ser boa). */
    public static Aviso pagaPouco(List<String> linhas, int min) {
        String t = Receipt99.normalized(String.join(" \n ", linhas)); if (min <= 0 || !ABERTA.matcher(t).find() || ANDANDO.matcher(t).find()) return null;
        Matcher m = Pattern.compile("r\\s?[$s]\\s?(\\d{1,2}(?:[,.]\\d{1,2})?)\\s*/\\s*km").matcher(t); if (!m.find()) return null; long r = Math.round(Double.parseDouble(m.group(1).replace(',', '.')) * 100); if (r <= 0 || r >= min || m.find()) return null; // dois R$/km = não sei qual é
        Aviso a = valores(t); if (a.cents <= 0) return null; a.lugar = false; a.frase = "paga " + Voz.reais(a.cents) + " a " + Voz.rate(r) + " o km" + (enderecos(t).isEmpty() ? "" : " " + bairroDe(enderecos(t).get(enderecos(t).size() - 1))); return a;
    }
    private static final Map<String, long[]> pulos = new java.util.HashMap<>();
    /** Pura: é o botão Pular (com ou sem contagem) e nada mais. */
    public static boolean ePular(String t) { return Receipt99.normalized(t == null ? "" : t).trim().matches("pular(?:\\s*\\(?\\d{0,2}\\s*s?\\)?)?"); }
    private static AccessibilityNodeInfo acha(AccessibilityNodeInfo n, int prof) {
        if (n == null || prof > 35) return null; if (n.isVisibleToUser()) { CharSequence t = n.getText() != null ? n.getText() : n.getContentDescription(); if (t != null && ePular(t.toString())) return AccessibilityNodeInfo.obtain(n); }
        for (int i = 0; i < n.getChildCount(); i++) { AccessibilityNodeInfo f = n.getChild(i); if (f == null) continue; AccessibilityNodeInfo r = acha(f, prof + 1); f.recycle(); if (r != null) return r; } return null;
    }
    /** Aperta só o botão "Pular" do inDrive, no máximo 2 vezes por oferta. Nunca aceita nem oferece valor. true = apertou agora ou já tinha apertado. */
    /** 5.288: "comando, recusar" com o inDrive na frente. */ static boolean naFrente(CopilotService s) { try { return eIndrive(Olhos.ativo(s)); } catch (Throwable t) { return false; } } static boolean recusaVoz(CopilotService s) { Aviso a = new Aviso(); a.frase = "por voz " + System.currentTimeMillis(); return pula(s, a, System.currentTimeMillis()); }
    private static boolean pula(CopilotService s, Aviso a, long now) {
        String k = a.chave(); long[] v = pulos.get(k); if (v != null && now - v[0] < 1500) return true; if (v != null && v[1] >= 2 && now - v[0] < 60_000L) return false;
        AccessibilityNodeInfo b = null;
        try {
            List<AccessibilityWindowInfo> ws = s.getWindows(); if (ws != null) for (AccessibilityWindowInfo w : ws) { if (b != null || !eIndrive(Olhos.dono(w))) continue; AccessibilityNodeInfo r = w.getRoot(); if (r == null) continue; b = acha(r, 0); r.recycle(); }
            if (b == null) return false; boolean ok = false; AccessibilityNodeInfo n = b; for (int i = 0; i < 4 && n != null && !ok; i++) { if (n.isClickable()) ok = n.performAction(AccessibilityNodeInfo.ACTION_CLICK); if (!ok) n = n.getParent(); else break; if (n != null && n.isClickable() && temAceitar(n, 0)) break; }
            if (pulos.size() > 100) pulos.clear(); pulos.put(k, new long[]{now, v == null || now - v[0] >= 60_000L ? 1 : v[1] + 1});
            Trail.log(s.getFilesDir(), "inDrive", (ok ? "apertou Pular: " : "o botão Pular não respondeu: ") + a.frase); return ok;
        } catch (Throwable t) { return false; } finally { if (b != null) try { b.recycle(); } catch (Throwable ignored) { } }
    }
    /** O pai clicável também contém o Aceitar? Então não é o botão: não toca. */
    private static boolean temAceitar(AccessibilityNodeInfo n, int prof) {
        if (n == null || prof > 12) return false; CharSequence t = n.getText(), c = n.getContentDescription(); if (Receipt99.normalized((t == null ? "" : t) + " " + (c == null ? "" : c)).contains("aceitar")) return true;
        for (int i = 0; i < n.getChildCount(); i++) { AccessibilityNodeInfo f = n.getChild(i); if (f == null) continue; boolean r = temAceitar(f, prof + 1); f.recycle(); if (r) return true; } return false;
    }
    /** O inDrive não entregou o texto: lê pela imagem, no máximo a cada 2 s. */
    private static void foto(final CopilotService s) {
        final long now = System.currentTimeMillis(); if (android.os.Build.VERSION.SDK_INT < 30 || fotoBusy && now - fotoAt < 8000 || now - fotoAt < 2000 || !ShotGate.take(android.os.SystemClock.uptimeMillis())) return; fotoAt = now; fotoBusy = true;
        try { s.takeScreenshot(0, worker, new android.accessibilityservice.AccessibilityService.TakeScreenshotCallback() {
            public void onFailure(int e) { fotoBusy = false; }
            public void onSuccess(android.accessibilityservice.AccessibilityService.ScreenshotResult r) {
                try { android.graphics.Bitmap b = null; try { android.graphics.Bitmap hw = android.graphics.Bitmap.wrapHardwareBuffer(r.getHardwareBuffer(), r.getColorSpace()); if (hw != null) { b = hw.copy(android.graphics.Bitmap.Config.ARGB_8888, false); hw.recycle(); } } finally { r.getHardwareBuffer().close(); }
                    if (b == null) { fotoBusy = false; return; }
                    if (recognizer == null) { Class<?> o = Class.forName("com.google.mlkit.vision.text.latin.TextRecognizerOptions"); recognizer = Class.forName("com.google.mlkit.vision.text.TextRecognition").getMethod("getClient", Class.forName("com.google.mlkit.vision.text.TextRecognizerOptionsInterface")).invoke(null, o.getField("DEFAULT_OPTIONS").get(null)); }
                    final android.graphics.Bitmap img = b; ((com.google.mlkit.vision.text.TextRecognizer) recognizer).process(com.google.mlkit.vision.common.InputImage.fromBitmap(img, 0)).addOnSuccessListener(worker, f -> {
                        try { List<String> l = new ArrayList<>(); List<android.graphics.Rect> bx = new ArrayList<>(); for (com.google.mlkit.vision.text.Text.TextBlock k : f.getTextBlocks()) for (com.google.mlkit.vision.text.Text.Line x : k.getLines()) if (!Shot99.own(x.getText())) { l.add(x.getText()); bx.add(x.getBoundingBox()); }
                            if (!UberReader.porCima(s, l, bx)) /* 5.250: era o cartão do Uber por cima do inDrive */ telaIndrive(s, l, System.currentTimeMillis(), true); } finally { img.recycle(); fotoBusy = false; }
                    }).addOnFailureListener(worker, x -> { img.recycle(); fotoBusy = false; });
                } catch (Throwable t) { fotoBusy = false; } } });
        } catch (Throwable t) { fotoBusy = false; }
    }
    /** Botão "Testar os alertas": uma oferta da 99 de mentira pelo caminho de verdade. */
    public static final String[] TESTE = { "Negocia", "R$ 12,00", "4,96 • 320 corridas", "(4 min 1,2 km)", "Avenida Ipiranga, 1200, Azenha, Porto Alegre", "(12 min 5,1 km)", "Rua Sepé Tiaraju, 90, Rubem Berta, Porto Alegre", "Aceitar por R$12,00" };
    static void testar(CopilotService s) { try { synchronized (AlertaApps.class) { ditos.clear(); ultimaAt = 0; } tela99(s, java.util.Arrays.asList(TESTE), System.currentTimeMillis()); } catch (Throwable ignored) { } }
}
