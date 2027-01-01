package br.com.corridacerta;

import android.app.Notification;
import android.app.PendingIntent;
import android.app.RemoteInput;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 5.273 (Eric, 31/12 06:43: "comando de voz para responder no WhatsApp... abrir o WhatsApp e escrever para a pessoa").
 * Ler: fala as últimas mensagens que chegaram. Responder: usa o "Responder" da própria notificação. Mandar: abre a conversa já escrita e aperta enviar.
 * Nada é enviado sem ele ouvir o texto e dizer "enviar". As mensagens ficam só na memória, por 2 horas: não vão para o disco nem para o diagnóstico.
 */
public final class Zap {
    private Zap() {}
    static final String ZAP = "com.whatsapp", W4B = "com.whatsapp.w4b"; static boolean eh(String p) { return ZAP.equals(p) || W4B.equals(p); }
    static final class Nota { String pkg, de, texto; boolean grupo; long em; PendingIntent responde; RemoteInput[] campos; boolean lida; }
    private static final ArrayDeque<Nota> NOTAS = new ArrayDeque<>(); static final long GUARDA_MS = 2 * 3600_000L;

    /** Pura: "Karina (3 mensagens)" → "Karina"; "Grupo: João" fica. */
    public static String nome(String titulo) { return titulo == null ? "" : titulo.replaceAll("(?iu)\\s*\\(\\d+ (?:mensage\\w+|messages?|nova\\w*)[^)]*\\)", "").replaceAll("[\\p{So}\\p{Cn}\\p{Cs}\u200e\u200f\u202a-\u202e]", "").trim(); }
    static void chegou(String pkg, Notification n, long now) {
        try {
            if (!eh(pkg) || n == null || (n.flags & Notification.FLAG_GROUP_SUMMARY) != 0) return; Bundle x = n.extras; if (x == null) return; CharSequence ti = x.getCharSequence("android.title"), te = x.getCharSequence("android.text"); if (ti == null || te == null) return;
            Nota o = new Nota(); o.pkg = pkg; o.de = nome(ti.toString()); o.texto = te.toString(); o.em = now; o.grupo = x.getBoolean("android.isGroupConversation", false);
            if (n.actions != null) for (Notification.Action a : n.actions) { RemoteInput[] r = a.getRemoteInputs(); if (r != null) for (RemoteInput i : r) if (i.getAllowFreeFormInput() && o.responde == null) { o.responde = a.actionIntent; o.campos = r; } }
            if (o.responde == null || o.de.isEmpty()) return; // "procurando novas mensagens", ligação, cópia de segurança
            synchronized (NOTAS) { Nota u = NOTAS.peekLast(); if (u != null && u.de.equals(o.de) && u.texto.equals(o.texto)) { u.responde = o.responde; u.campos = o.campos; return; } NOTAS.addLast(o); while (NOTAS.size() > 12) NOTAS.removeFirst(); }
        } catch (Throwable ignored) { }
    }
    private static List<Nota> recentes(long now) { ArrayList<Nota> l = new ArrayList<>(); synchronized (NOTAS) { while (!NOTAS.isEmpty() && now - NOTAS.peekFirst().em > GUARDA_MS) NOTAS.removeFirst(); l.addAll(NOTAS); } return l; }
    static int guardadas() { synchronized (NOTAS) { return NOTAS.size(); } }

    // ---------- ler ----------
    static String le(long now) {
        List<Nota> l = recentes(now), novas = new ArrayList<>(); for (Nota n : l) if (!n.lida) novas.add(n); if (novas.isEmpty()) return l.isEmpty() ? "Nenhuma mensagem nova no WhatsApp" : "Nenhuma mensagem nova. A última foi de " + l.get(l.size() - 1).de;
        StringBuilder b = new StringBuilder(); int q = 0; for (Nota n : novas.subList(Math.max(0, novas.size() - 3), novas.size())) { String t = n.texto.length() > 180 ? n.texto.substring(0, 180) + "… continua" : n.texto; b.append(q++ == 0 ? "" : ". ").append(n.de).append(": ").append(t); } for (Nota n : novas) n.lida = true; return b.toString();
    }

    // ---------- responder ----------
    static void responde(final Context c, final String texto) {
        if (aqui(c, texto)) return; // 5.280: com a conversa aberta, responde nela
        List<Nota> l = recentes(System.currentTimeMillis()); if (l.isEmpty()) { Voz.say(c, Avisos.ligado(c) ? "Nenhuma mensagem para responder" : "Falta liberar as notificações do WhatsApp nos ajustes", true); return; }
        final Nota n = l.get(l.size() - 1);
        if (texto.isEmpty()) { Comando.pergunta(c, "O que eu respondo para " + n.de + "?", r -> { String t = Comando.primeira(r); if (t.isEmpty() || Comando.sim(r) < 0 && t.split(" ").length < 3) Voz.say(c, "Não enviei", true); else confirma(c, n, t); }); return; }
        confirma(c, n, texto);
    }
    private static void confirma(final Context c, final Nota n, final String t) {
        manda(c, n.grupo ? "o grupo " + n.de : n.de, t, true, () -> {
            try { Intent i = new Intent(); Bundle b = new Bundle(); for (RemoteInput x : n.campos) b.putCharSequence(x.getResultKey(), maiuscula(t)); RemoteInput.addResultsToIntent(n.campos, i, b); n.responde.send(c, 0, i); log(c, "resposta enviada"); Ouvindo.mostra(c, Ouvindo.FEITO, "Mensagem enviada"); Voz.responde(c, "Enviada"); }
            catch (Throwable e) { log(c, "a resposta não foi: " + e.getClass().getSimpleName()); Voz.say(c, "Não consegui enviar", true); } });
    }

    // ---------- mandar para um contato ----------
    public static final class Contato { public final String nome, fone; final String k; /* 5.280: já limpo, para não limpar milhares de nomes a cada pedido */ public Contato(String n, String f) { nome = n; fone = f; k = chave(n); } }
    /** Pura: número do jeito do WhatsApp (55 + DDD + número); null se não der. Sem DDD vale o 51, daqui. */
    public static String fone(String f) { String d = f == null ? "" : f.replaceAll("\\D", ""); boolean inter = f != null && f.trim().startsWith("+"); if (inter) return d.length() >= 10 ? d : null; if (d.startsWith("00")) return d.length() >= 12 ? d.substring(2) : null; if (d.startsWith("0")) d = d.length() == 13 || d.length() == 14 ? d.substring(3) : d.substring(1); if (d.length() == 8 || d.length() == 9) d = "51" + d; if (d.length() == 10 || d.length() == 11) return "55" + d; return d.length() == 12 || d.length() == 13 ? d : null; }
    private static final Pattern LIGACAO = Pattern.compile("(?iu)^(?:[\\s,.:;-]*(?:dizendo|falando|avisando|perguntando|escrevendo|assim|que|e fala|e diz)(?![\\p{L}]))+[\\s,.:;-]*");
    static final class Separado { final List<Contato> quem = new ArrayList<>(); String texto = "", falado = ""; /** Nome igual ou começo igual: não precisa perguntar. */ boolean certo; }
    static String chave(String s) { return Receipt99.normalized(s == null ? "" : s).replaceAll("[^a-z0-9 ]", " ").replaceAll(" +", " ").trim(); }
    /** Pura: separa "Karina dizendo que tô chegando" em quem (pelos contatos do celular) e o texto. Vale o nome mais comprido que existe na agenda. */
    static Separado separa(String resto, List<Contato> agenda) { return separa(resto, agenda, java.util.Collections.<String, String>emptyMap()); }
    private static final String[] FAMILIA = {"esposa mulher amor", "marido esposo amor", "mae mamae", "pai papai", "irma mana", "irmao mano", "sogra", "sogro"};
    private static String semMeu(String n) { return n.replaceFirst("^(?:meu|minha) ", ""); }
    private static final Pattern CORTE = Pattern.compile("(?iu)^(.{1,40}?)\\s+(?:que|dizendo|falando|avisando|perguntando|assim)\\s+(.*)$");
    /** apelidos: o que ele já ensinou ("esposa" = nome da agenda). */
    static Separado separa(String resto, List<Contato> agenda, java.util.Map<String, String> apelidos) {
        { String r0 = resto.replaceFirst("(?iu)^(?:a minha|o meu|minha|meu)\\s+", "").trim(); String[] q = r0.split("\\s+"); String w = q.length == 0 ? "" : chave(q[0]), nm = apelidos.get(w); if (nm != null) for (Contato c : agenda) if (c.nome.equals(nm)) { Separado a = new Separado(); a.quem.add(c); a.certo = true; a.falado = q[0]; a.texto = LIGACAO.matcher(r0.substring(q[0].length()).trim()).replaceFirst("").trim(); return a; } }
        Separado s = new Separado(); String r = resto.replaceFirst("(?iu)^(?:a minha|o meu|minha|meu)\\s+", "").trim(); String[] p = r.split("\\s+");
        for (int k = Math.min(4, p.length); k >= 1; k--) {
            StringBuilder nb = new StringBuilder(); for (int i = 0; i < k; i++) nb.append(i == 0 ? "" : " ").append(p[i]); String alvo = chave(nb.toString()); if (alvo.isEmpty()) continue; int melhor = 0; List<Contato> l = new ArrayList<>();
            for (Contato c : agenda) { String n = c.k; int v = n.equals(alvo) ? 3 : n.startsWith(alvo + " ") ? 2 : (" " + n + " ").contains(" " + alvo + " ") ? 1 : 0; if (v == 0 || v < melhor) continue; if (v > melhor) { melhor = v; l.clear(); } boolean tem = false; for (Contato o : l) if (fim8(o.fone).equals(fim8(c.fone))) tem = true; if (!tem) l.add(c); }
            if (!l.isEmpty()) { s.certo = melhor >= 2; s.quem.addAll(l); s.falado = nb.toString(); StringBuilder t = new StringBuilder(); for (int i = k; i < p.length; i++) t.append(i == k ? "" : " ").append(p[i]); s.texto = LIGACAO.matcher(t.toString()).replaceFirst("").trim(); return s; }
        }
        s.falado = p.length > 0 ? p[0] : ""; Matcher m = CORTE.matcher(r); if (m.find()) { s.falado = m.group(1).trim(); s.texto = m.group(2).trim(); }
        String w = chave(s.falado); for (String g : FAMILIA) if (s.quem.isEmpty() && (" " + g + " ").contains(" " + w + " ")) for (String x : g.split(" ")) if (s.quem.isEmpty()) for (Contato c : agenda) if (semMeu(c.k).equals(x)) { boolean tem = false; for (Contato o : s.quem) if (fim8(o.fone).equals(fim8(c.fone))) tem = true; if (!tem) s.quem.add(c); }
        if (s.quem.isEmpty()) { String[] q = w.split(" "); String so = Apps.som(q[0]); if (so.length() >= 4) for (Contato c : agenda) { String pn = Apps.som(c.k.split(" ")[0]); if (!(pn.equals(so) || so.length() >= 5 && pn.length() >= 5 && Apps.distancia(pn, so) <= 1)) continue; boolean tem = false; for (Contato o : s.quem) if (fim8(o.fone).equals(fim8(c.fone))) tem = true; if (!tem) s.quem.add(c); } if (!s.quem.isEmpty() && s.texto.isEmpty() && p.length > 1) { StringBuilder t = new StringBuilder(); for (int i = 1; i < p.length; i++) t.append(i == 1 ? "" : " ").append(p[i]); s.texto = LIGACAO.matcher(t.toString()).replaceFirst("").trim(); } } // 5.279: "Carina" acha Karina; ele ouve o nome antes de confirmar
        return s;
    }
    /** Pura (testada): "nome|texto" quando achou um só; "?N" quando achou vários; "" quando não achou. */
    public static String separaTxt(String resto, List<Contato> agenda) { Separado s = separa(resto, agenda); return s.quem.isEmpty() ? "" : s.quem.size() > 1 ? "?" + s.quem.size() : s.quem.get(0).nome + "|" + s.texto; }
    private static String fim8(String f) { return f.length() > 8 ? f.substring(f.length() - 8) : f; }
    static boolean contatosOk(Context c) { return c.checkSelfPermission("android.permission.READ_CONTACTS") == PackageManager.PERMISSION_GRANTED; }
    /** 5.280 (31/12 10:19: 9 a 11 s só lendo a agenda a cada mensagem): lê antes e guarda na memória. */
    private static volatile List<Contato> AGENDA = new ArrayList<>(); private static volatile java.util.Map<String, String[]> NO_ZAP = new java.util.HashMap<>(); private static volatile long agendaEm;
    static void prepara(final Context c) { long now = System.currentTimeMillis(); if (now - agendaEm < 15 * 60_000L || !contatosOk(c)) return; agendaEm = now; Olhos.linha("agenda").post(() -> le(c)); }
    private static synchronized void le(Context c) {
        ArrayList<Contato> l = new ArrayList<>(); try (android.database.Cursor q = c.getContentResolver().query(android.provider.ContactsContract.CommonDataKinds.Phone.CONTENT_URI, new String[]{"display_name", "data1"}, null, null, null)) { while (q != null && q.moveToNext() && l.size() < 8000) { String f = fone(q.getString(1)); if (f != null && q.getString(0) != null) l.add(new Contato(q.getString(0), f)); } } catch (Throwable t) { log(c, "agenda: " + t.getClass().getSimpleName()); } if (!l.isEmpty()) AGENDA = l; else agendaEm = 0;
        java.util.HashMap<String, String[]> m = new java.util.HashMap<>(); try (android.database.Cursor q = c.getContentResolver().query(android.provider.ContactsContract.Data.CONTENT_URI, new String[]{"_id", "data1"}, "mimetype=?", new String[]{PERFIL}, null)) { while (q != null && q.moveToNext()) { String j = q.getString(1); int a = j == null ? -1 : j.indexOf('@'); if (a > 8 && j.endsWith("@s.whatsapp.net")) m.put(fim8(j.substring(0, a)), new String[]{q.getString(0), j}); } } catch (Throwable ignored) { } NO_ZAP = m;
    }
    static final String PERFIL = "vnd.android.cursor.item/vnd.com.whatsapp.profile";
    private static List<Contato> agenda(Context c) { if (AGENDA.isEmpty()) le(c); return AGENDA; } static int naAgenda() { return AGENDA.size(); }
    /** {linha da agenda, endereço no WhatsApp} ou null. */ static String[] noZap(Contato q) { return NO_ZAP.get(fim8(q.fone)); }
    static void manda(final Context c, final String resto) {
        if (!contatosOk(c)) { Voz.say(c, "Falta liberar os contatos nos ajustes", true); return; }
        if (resto.isEmpty()) { Olhos.linha("zap").post(() -> pergunta(c, true)); return; }
        Olhos.linha("zap").post(() -> { try {
            final List<Contato> ag = agenda(c); final Separado s = separa(resto, ag, Apelidos.todos(c)); if (s.quem.size() == 1) segue(c, s.quem.get(0), s.texto, null, s.certo); else qual(c, s, ag, (q, ap) -> segue(c, q, s.texto, ap, true));
        } catch (Throwable t) { Voz.say(c, "Não consegui", true); } });
    }
    /** 5.286 (Eric, 01/01 08:28: "comando, enviar mensagem para a esposa... tudo de uma vez só"): procura o nome na própria fala que chamou. Se depois do nome ele já ditou a mensagem, ela vai. Só pergunta o que faltou. */
    static void pede(final Context c, final String o, final Ditado.Som u, final boolean audio) {
        if (!contatosOk(c)) { Voz.say(c, "Falta liberar os contatos nos ajustes", true); return; } Ouvindo.mostra(c, Ouvindo.FALA, "Entendendo…");
        Olhos.linha("zap").post(() -> { try { List<Contato> ag = agenda(c); java.util.Map<String, String> ap = Apelidos.todos(c); long t0 = System.currentTimeMillis(); Ouvido.Nome n = u == null ? null : Ouvido.procura(u.pcm, curtos(c, ag, ap), comuns(ag), audio ? "áudio" : "mensagem");
            log(c, (n == null ? "não achei o nome na frase" : "nome na frase, certeza " + Math.round(n.certeza * 100) + "%") + " • " + (System.currentTimeMillis() - t0) + " ms"); Separado s = n == null || n.certeza < 0.7 ? new Separado() : separa(n.nome, ag, ap);
            if (s.quem.isEmpty()) { if (audio) audio(c, ""); else { double fm = u == null ? 0 : Ouvido.fimDe(u.pcm, "mensagem"); pergunta(c, soPediu(o) && (u == null || fm > 0 && !vozDepois(u.pcm, (int) (fm * Ouvido.HZ), 3))); } return; }
            final boolean certo = n.certeza >= 0.85 && !n.outro; Achou a = (x, ape) -> { if (audio) { AudioZap.grava(c, x, certo ? null : ""); return; } int de = (int) (n.fim * Ouvido.HZ); java.io.File f = vozDepois(u.pcm, de) ? Ogg.faz(c, u.pcm, de) : null; if (f == null) { segue(c, x, "", null, certo); return; } Ditado.Som r = new Ditado.Som(); r.voz = true; r.ogg = f; r.pcm = java.util.Arrays.copyOfRange(u.pcm, de, u.pcm.length); audioEmVez(c, x, r, null, certo); };
            if (s.quem.size() == 1) a.e(s.quem.get(0), null); else desempata(c, s.quem, n.nome, a);
        } catch (Throwable e) { log(c, "na frase: " + e); pergunta(c, false); } });
    }
    /** Pura: só disse "mandar mensagem", sem mais nada? Só assim vale a conversa que está aberta; se disse um nome que eu não entendi, pergunto. */ public static boolean soPediu(String o) { return o != null && o.trim().matches(".*(?:mensagem|mensagens|escrever)"); }
    /** Pura: tem pelo menos 0,8 s de fala depois deste ponto? */
    public static boolean vozDepois(short[] p, int de) { return vozDepois(p, de, 8); } public static boolean vozDepois(short[] p, int de, int minimo) { int n = p.length / Ouvido.QUADRO, v = 0; if (n < 5) return false; int[] h = new int[n]; for (int i = 0; i < n; i++) h[i] = Ouvido.rms(java.util.Arrays.copyOfRange(p, i * Ouvido.QUADRO, (i + 1) * Ouvido.QUADRO), Ouvido.QUADRO); int[] o = h.clone(); java.util.Arrays.sort(o); int chao = o[n / 10], corte = Math.max(chao * 2, chao + 150); for (int i = de / Ouvido.QUADRO + 1; i < n; i++) if (h[i] > corte) v++; return v >= minimo; }
    private static final String[][] ACENTO = {{"mae", "mãe"}, {"mamae", "mamãe"}, {"irma", "irmã"}, {"irmao", "irmão"}, {"vo", "vó"}, {"avo", "avó"}, {"patrao", "patrão"}};
    /** As pessoas com quem ele fala: o "Quem é quem", a família que está na agenda e quem já recebeu mensagem. Lista curta acerta; a agenda inteira não. Como se escreve, com acento. */
    static java.util.Set<String> curtos(Context c, List<Contato> ag, java.util.Map<String, String> ap) { return curtos(ag, ap, Apelidos.vezes(c)); }
    public static java.util.Set<String> curtos(List<Contato> ag, java.util.Map<String, String> ap, java.util.Map<String, Integer> vezes) {
        java.util.LinkedHashSet<String> l = new java.util.LinkedHashSet<>(); java.util.Set<String> nomes = new java.util.HashSet<>(); for (Contato q : ag) nomes.add(q.nome); for (java.util.Map.Entry<String, String> e : ap.entrySet()) if (nomes.contains(e.getValue())) l.add(acento(e.getKey()));
        for (String g : FAMILIA) for (String x : g.split(" ")) if (!separa(x, ag, ap).quem.isEmpty()) l.add(acento(x)); List<String> v = new ArrayList<>(vezes.keySet()); v.sort((a, b) -> vezes.get(b) - vezes.get(a));
        for (String x : v) { if (l.size() > 60) break; if (!nomes.contains(x)) continue; String[] p = x.toLowerCase(new Locale("pt", "BR")).replaceAll("[^\\p{L} ]", " ").trim().split("\\s+"); if (p[0].length() < 3) continue; l.add(p[0]); if (p.length > 1) l.add(p[0] + " " + p[1]); } return l;
    }
    private static volatile List<Contato> comunsDe; private static volatile List<String> COMUNS = new ArrayList<>();
    /** Os primeiros nomes que mais aparecem na agenda. */ static List<String> comuns(List<Contato> ag) { if (comunsDe != ag) { COMUNS = comuns(ag, 130); comunsDe = ag; } return COMUNS; }
    public static List<String> comuns(List<Contato> ag, int max) { java.util.HashMap<String, Integer> m = new java.util.HashMap<>(); for (Contato q : ag) { String p = q.nome.toLowerCase(new Locale("pt", "BR")).replaceAll("[^\\p{L} ]", " ").trim().split("\\s+")[0]; if (p.length() >= 3) m.merge(p, 1, Integer::sum); } List<String> l = new ArrayList<>(m.keySet()); l.sort((a, b) -> m.get(a).equals(m.get(b)) ? a.compareTo(b) : m.get(b) - m.get(a)); return l.size() > max ? new ArrayList<>(l.subList(0, max)) : l; }
    private static String acento(String x) { for (String[] a : ACENTO) if (a[0].equals(x)) return a[1]; return x; }
    private static void pergunta(Context c, boolean podeAqui) { if (podeAqui && aqui(c, "")) return; log(c, "perguntei para quem"); quem(c, "Para quem?", "", 0); }
    /** Pura: das versões do que ouviu, a que bate melhor com a agenda. */
    static Separado melhor(List<String> l, List<Contato> ag, java.util.Map<String, String> ap) { Separado m = null; int mn = -1; if (l != null) for (int i = 0; i < l.size() && i < 5; i++) { if (l.get(i) == null || l.get(i).trim().isEmpty()) continue; Separado s = separa(pedido(l.get(i)), ag, ap); int n = s.quem.size() == 1 ? s.certo ? 3 : 2 : s.quem.isEmpty() ? 0 : 1; if (n > mn) { mn = n; m = s; } } return m == null ? new Separado() : m; }
    public static String melhorTxt(List<String> l, List<Contato> ag) { Separado s = melhor(l, ag, java.util.Collections.<String, String>emptyMap()); return s.quem.isEmpty() ? "" : s.quem.size() > 1 ? "?" + s.quem.size() : s.quem.get(0).nome + "|" + s.texto; }
    private static void quem(final Context c, String diz, final String texto, final int tent) {
        Comando.perguntaSom(c, diz, false, (l, som) -> Olhos.linha("zap").post(() -> { try {
            String x = Comando.primeira(l); if (!x.isEmpty() && cancela(x)) { Voz.say(c, "Não enviei", true); return; } List<Contato> ag = agenda(c); java.util.Map<String, String> ap = Apelidos.todos(c); Separado m = melhor(l, ag, ap);
            if (m.quem.isEmpty() && som != null && som.voz) { Ouvindo.mostra(c, Ouvindo.FALA, "Entendendo…"); Ouvido.Nome n = Ouvido.procura(som.pcm, curtos(c, ag, ap), comuns(ag), null); boolean curta = n != null && n.certeza >= 0.7; String nm = curta ? n.nome : Leitor.pronto(c) ? "" : Ouvido.le(som.pcm, frases(ag, ap), 0.8); if (!nm.isEmpty()) { Separado y = separa(nm, ag, ap); y.texto = ""; /* 01/01 08:26: a sobra do nome virou "mensagem" e foi enviada; daqui só sai o nome */ if (!y.quem.isEmpty()) { y.certo = curta && n.certeza >= 0.85 && !n.outro; m = y; log(c, "nome achado pelo detector do app" + (curta ? ", certeza " + Math.round(n.certeza * 100) + "%" : ", na agenda inteira")); } } }
            final String t = texto.isEmpty() ? m.texto : texto; final String fal = m.falado; if (m.quem.size() == 1) { segue(c, m.quem.get(0), t, null, m.certo); return; } if (m.quem.size() > 1) { desempata(c, m.quem, fal, (q, a) -> segue(c, q, t, a, true)); return; }
            if (tent == 0) { log(c, x.isEmpty() ? "não ouvi o nome: perguntei de novo" : "não achei na agenda: perguntei de novo"); quem(c, x.isEmpty() ? "Não ouvi. Para quem?" : "Não achei " + fal + ". Para quem?", t, 1); return; }
            List<Contato> rec = recentesDaAgenda(c, ag); if (rec.isEmpty()) { log(c, "não descobri para quem"); Voz.responde(c, "Não achei. Não enviei"); return; } final String ape = chave(fal).contains(" ") ? null : chave(fal); log(c, "mostrei os mais falados para tocar"); mostra(c, rec, "Toca no nome", (q, a) -> segue(c, q, t, ape, true));
        } catch (Throwable e) { Voz.say(c, "Não consegui", true); } }));
    }
    /** Nomes da agenda para o detector do app: o primeiro e os dois primeiros. */
    static java.util.Collection<String> frases(List<Contato> ag, java.util.Map<String, String> ap) { java.util.LinkedHashSet<String> l = new java.util.LinkedHashSet<>(ap.keySet()); for (String g : FAMILIA) l.addAll(java.util.Arrays.asList(g.split(" "))); for (Contato c : ag) { String[] p = c.nome.toLowerCase(new Locale("pt", "BR")).replaceAll("[^\\p{L} ]", " ").trim().split("\\s+"); if (p[0].length() >= 3) { l.add(p[0]); if (p.length > 1) l.add(p[0] + " " + p[1]); } if (l.size() > 8000) break; } return l; }
    private static List<Contato> recentesDaAgenda(Context c, List<Contato> ag) { java.util.Map<String, Integer> v = Apelidos.vezes(c); java.util.Map<String, String> ap = Apelidos.todos(c); List<Contato> l = new ArrayList<>(); java.util.Set<String> ja = new java.util.HashSet<>(); for (Contato q : ag) if ((v.containsKey(q.nome) || ap.containsValue(q.nome)) && ja.add(q.nome)) l.add(q); l = ordena(l, v, NO_ZAP.keySet()); return l.size() > 4 ? new ArrayList<>(l.subList(0, 4)) : l; }
    /** Pura: quem tem WhatsApp primeiro (os outros saem), depois com quem ele mais fala, depois o nome mais curto. */
    public static List<Contato> ordena(List<Contato> l, java.util.Map<String, Integer> vezes, java.util.Set<String> noZap) { List<Contato> o = new ArrayList<>(); for (Contato q : l) if (noZap.contains(fim8(q.fone))) o.add(q); if (o.isEmpty()) o.addAll(l); o.sort((a, b) -> { int x = Integer.compare(vezes.getOrDefault(b.nome, 0), vezes.getOrDefault(a.nome, 0)); return x != 0 ? x : a.nome.length() != b.nome.length() ? Integer.compare(a.nome.length(), b.nome.length()) : a.nome.compareTo(b.nome); }); return o; }
    /** Pura: dá para escolher sozinho? Só um tem WhatsApp, ou só com um ele costuma falar. */
    public static boolean sozinho(List<Contato> o, java.util.Map<String, Integer> vezes) { return o.size() == 1 || o.size() > 1 && vezes.getOrDefault(o.get(0).nome, 0) >= 2 && vezes.getOrDefault(o.get(1).nome, 0) == 0; }
    /** Pura: "o segundo", "2", "dois" → 2; 0 = não é número. */
    public static int numero(String t) { String x = " " + chave(t) + " "; String[] n = {" (?:1|um|uma|primeir[oa]) ", " (?:2|dois|duas|segund[oa]) ", " (?:3|tres|terceir[oa]) ", " (?:4|quatro|quart[oa]) "}; int r = 0; for (int i = 0; i < n.length; i++) if (Pattern.compile(n[i]).matcher(x).find()) { if (r > 0) return 0; r = i + 1; } return r; }
    private static final List<String> ESCOLHAS = java.util.Arrays.asList("um", "dois", "três", "quatro", "primeiro", "segundo", "terceiro", "quarto", "o primeiro", "o segundo", "o terceiro", "o quarto", "não", "cancela");
    static void desempata(final Context c, List<Contato> l, final String falado, final Achou a) { java.util.Map<String, Integer> v = Apelidos.vezes(c); List<Contato> o = ordena(l, v, NO_ZAP.keySet()); if (sozinho(o, v)) { log(c, "vários com esse nome: fui no único do WhatsApp ou no que ele mais fala"); a.e(o.get(0), null); return; } log(c, "vários com esse nome: mostrei na tela"); if (o.size() > 4) o = new ArrayList<>(o.subList(0, 4)); mostra(c, o, "Qual?", a); }
    /** Nomes grandes na tela: toca, diz o número ou o nome. */
    private static void mostra(final Context c, final List<Contato> o, String pergunta, final Achou a) {
        final java.util.concurrent.atomic.AtomicBoolean foi = new java.util.concurrent.atomic.AtomicBoolean(); List<String> n = new ArrayList<>(); StringBuilder diz = new StringBuilder(pergunta); String[] num = {"Primeiro", "Segundo", "Terceiro", "Quarto"}; /* medido: "um" e "três" o detector do app perde; "primeiro" e "terceiro" ele ouve */ for (int i = 0; i < o.size(); i++) { n.add(o.get(i).nome); if (i < 3) diz.append(" ").append(num[i]).append(", ").append(o.get(i).nome).append("."); }
        Escolha.mostra(c, n, i -> { if (!foi.compareAndSet(false, true)) return; Comando.desiste(c); if (i < 0) { Voz.responde(c, "Não enviei"); return; } log(c, "escolheu na tela"); Olhos.linha("zap").post(() -> a.e(o.get(i), null)); });
        Comando.perguntaSom(c, diz.toString(), false, false, true, (l, som) -> Olhos.linha("zap").post(() -> { if (foi.get()) return; int k = 0; if (l != null) for (String t : l) if (k == 0) k = numero(t); String x = Comando.primeira(l); if (!x.isEmpty() && k == 0 && cancela(x)) { foi.set(true); Escolha.tira(); Voz.responde(c, "Não enviei"); return; }
            Contato q = k >= 1 && k <= o.size() ? o.get(k - 1) : null; if (q == null && l != null) { Separado s = melhor(l, o, java.util.Collections.<String, String>emptyMap()); if (s.quem.size() == 1) q = s.quem.get(0); } if (q == null && som != null && som.voz) { String e = Ouvido.le(som.pcm, ESCOLHAS, 0.5); k = numero(e); if (k >= 1 && k <= o.size()) q = o.get(k - 1); else if (!e.isEmpty() && cancela(e)) { foi.set(true); Escolha.tira(); Voz.responde(c, "Não enviei"); return; } }
            if (q == null) { log(c, "não entendi qual: os nomes ficaram na tela"); Voz.responde(c, "Toca no nome na tela"); return; } if (!foi.compareAndSet(false, true)) return; Escolha.tira(); log(c, "escolheu por voz"); a.e(q, null); }));
    }
    /** O Google não entendeu a mensagem, mas a gravação tem voz: vai o áudio. */
    private static void audioEmVez(final Context c, final Contato q, final Ditado.Som som, final String apelido, boolean certo) {
        log(c, "sem o texto: mandando o áudio (" + som.segundos() + " s)"); final java.io.File f = som.ogg; Comando.Ouviu r = x -> { if (Comando.sim(x) <= 0) { f.delete(); Ouvindo.mostra(c, Ouvindo.NAO, "Não enviei"); Voz.responde(c, "Não enviei"); return; } Apelidos.guarda(c, apelido, q.nome); Olhos.linha("zap").post(() -> AudioZap.envia(c, q, f)); };
        if (pergunta(Comando.pref(c, PREF_PERGUNTA), certo)) Comando.confirma(c, "Mando o áudio para " + q.nome + "?", r); else Comando.janela(c, "Mandando o áudio para " + q.nome, "áudio de " + som.segundos() + " s", r);
    }
    /** 5.285: "mensagem" vai sempre como áudio, se ele preferir. */ public static final String PREF_AUDIO = "zap_vai_audio_5285";
    /** Pura: ele desistiu? "não vou conseguir ir hoje" é mensagem, não desistência. */ public static boolean cancela(String t) { return t.trim().split("\\s+").length < 3 && Comando.sim(java.util.Collections.singletonList(t)) < 0; }
    /** Pura: tira a ordem repetida ("mandar mensagem para a Karina oi" → "Karina oi"). */ public static String pedido(String t) { String d = Comando.destino(t); return d != null && !d.isEmpty() ? d : semPara(t); }
    /** Não tem ninguém da agenda no que ele falou, nem "Fulano dizendo...": é só a mensagem. */ private static boolean soTexto(Separado s, String x) { return s.quem.isEmpty() && s.texto.isEmpty() && x.trim().contains(" "); }
    /** Pura (testada). */ public static boolean soTextoTxt(String t, List<Contato> ag) { String x = pedido(t); return soTexto(separa(x, ag), x); }
    /** Pura: "para a Karina" → "Karina". */ public static String semPara(String t) { return t == null ? "" : t.trim().replaceFirst("(?iu)^(?:é |e )?(?:para|pra|pro)\\s+(?:(?:o|a)\\s+)?", ""); }
    interface Achou { void e(Contato q, String apelido); }
    /** 5.277: áudio. para = nome, "" = pergunta, "*" = quem mandou a última. */
    static void audio(final Context c, final String para) {
        if (!contatosOk(c)) { Voz.say(c, "Falta liberar os contatos nos ajustes", true); return; } String p = para;
        if ("*".equals(p)) { Nota u = null; for (Nota n : recentes(System.currentTimeMillis())) if (!n.grupo) u = n; if (u == null) { Voz.say(c, "Nenhuma mensagem para responder", true); return; } p = u.de; String f = p.startsWith("+") ? fone(p) : null; if (f != null) { AudioZap.grava(c, new Contato(p, f), null); return; } }
        if (p.isEmpty()) { Comando.pergunta(c, "Áudio para quem?", r -> { String t = Comando.primeira(r); if (t.isEmpty() || Comando.sim(r) < 0) Voz.say(c, "Não enviei", true); else audio(c, semPara(t)); }); return; }
        final String quem = p; Olhos.linha("zap").post(() -> { try { List<Contato> ag = agenda(c); Separado s = separa(quem, ag, Apelidos.todos(c)); if (s.quem.size() == 1) AudioZap.grava(c, s.quem.get(0), s.certo ? null : ""); else qual(c, s, ag, (q, ap) -> AudioZap.grava(c, q, ap)); } catch (Throwable t) { Voz.say(c, "Não consegui", true); } });
    }
    /** Não achou, ou achou vários: pergunta em vez de desistir. */
    private static void qual(final Context c, final Separado s, final List<Contato> ag, final Achou a) {
        if (!s.quem.isEmpty()) { desempata(c, s.quem, s.falado, a); return; } log(c, "não achei na agenda: perguntei o nome"); final String ape = chave(s.falado).contains(" ") ? null : chave(s.falado);
        Comando.perguntaSom(c, "Não achei " + s.falado + ". Como está na agenda?", false, (l, som) -> Olhos.linha("zap").post(() -> { Separado m = melhor(l, ag, Apelidos.todos(c)); if (m.quem.size() == 1) { a.e(m.quem.get(0), ape); return; } if (m.quem.size() > 1) { desempata(c, m.quem, m.falado, (q, x) -> a.e(q, ape)); return; } List<Contato> rec = recentesDaAgenda(c, ag); if (rec.isEmpty()) { log(c, "não descobri para quem"); Voz.responde(c, "Não achei. Não enviei"); } else mostra(c, rec, "Toca no nome", (q, x) -> a.e(q, ape)); }));
    }
    /** 5.280: por padrão não pergunta "mando?": fala o que vai mandar e dá um tempinho para ele dizer "não". */ public static final String PREF_PERGUNTA = "zap_pergunta_5280";
    /** Pura: pergunta e espera o "sim"? Só se ele ligou isso, ou se o nome não bateu certinho. */ public static boolean pergunta(boolean ligada, boolean certo) { return ligada || !certo; }
    /** Pura: a fala antes de mandar. Texto comprido ele lê na etiqueta. */ public static String aviso(String nome, String t) { return t.length() <= 60 ? "Para " + nome + ": " + t : "Mandando para " + nome; }
    private static void manda(final Context c, String nome, final String t, boolean certo, final Runnable vai) {
        final boolean per = pergunta(Comando.pref(c, PREF_PERGUNTA), certo); log(c, per ? "pedi para confirmar" : "avisei e esperei o não"); Comando.Ouviu r = x -> { if (Comando.sim(x) <= 0) { log(c, x == null ? "sem resposta: não enviei" : "ele disse não"); Ouvindo.mostra(c, Ouvindo.NAO, "Não enviei"); Voz.responde(c, "Não enviei"); largou(c); } else vai.run(); };
        if (per) Comando.confirma(c, "Para " + nome + ": " + t + ". Mando?", r); else Comando.janela(c, aviso(nome, t), t, r);
    }
    private static void segue(final Context c, final Contato q, String texto, final String apelido, final boolean certo) {
        if (!texto.isEmpty()) { confirmaNovo(c, q, texto, apelido, certo); return; } if (Comando.pref(c, PREF_AUDIO)) { AudioZap.grava(c, q, certo ? apelido : ""); return; } abre(c, q); log(c, "perguntei o texto"); texto(c, certo ? "Fala a mensagem" : "O que eu escrevo para " + q.nome + "?", 0, (t, som) -> { if (t != null) confirmaNovo(c, q, t, apelido, certo); else audioEmVez(c, q, som, apelido, certo); });
    }
    private interface Falou { /** t = o texto; null = só tem o áudio. */ void com(String t, Ditado.Som som); }
    /** Pergunta a mensagem. Não ouviu nada: pergunta mais uma vez. Ouviu mas não entendeu: entrega o áudio. */
    private static void texto(final Context c, String diz, final int tent, final Falou f) {
        Comando.perguntaSom(c, diz, true, (l, som) -> { String t = Comando.primeira(l); if (!t.isEmpty()) { if (som != null) som.apaga(); if (cancela(t)) { Voz.say(c, "Não enviei", true); largou(c); } else f.com(t, null); return; } if (som != null && som.voz && som.ogg != null) { f.com(null, som); return; } if (tent == 0) { log(c, "não ouvi a mensagem: perguntei de novo"); texto(c, "Não ouvi. Fala a mensagem", 1, f); return; } log(c, "não ouvi a mensagem: desisti"); Ouvindo.mostra(c, Ouvindo.NAO, "Não ouvi"); Voz.responde(c, "Não ouvi. Não enviei"); largou(c); });
    }
    private static void confirmaNovo(final Context c, final Contato q, final String t, final String apelido, boolean certo) { abre(c, q); manda(c, q.nome, t, certo, () -> { Apelidos.guarda(c, apelido, q.nome); Olhos.linha("zap").post(() -> envia(c, q, maiuscula(t))); }); }
    /** Conversa aberta na tela: escreve nela. texto vazio = pergunta. false = não tem conversa aberta. */
    static boolean aqui(final Context c, final String texto) {
        final CopilotService s = CopilotService.instance; if (s == null) return false; final String nome = Conversa.titulo(Conversa.tela(s)); if (nome == null || !eh(Olhos.ativo(s))) return false;
        if (texto.isEmpty()) { log(c, "conversa aberta: perguntei o texto"); texto(c, "Fala a mensagem", 0, (t, som) -> { if (t != null) { vaiAqui(c, s, nome, t); return; } Olhos.linha("zap").post(() -> { Contato q = null; for (Contato x : agenda(c)) if (Conversa.mesmo(nome, x.nome) && (q == null || noZap(x) != null)) q = x; if (q != null) { audioEmVez(c, q, som, null, true); return; } som.apaga(); log(c, "não peguei o texto, e o nome da conversa não está na agenda"); Voz.responde(c, "Não entendi. Não enviei"); }); }); return true; } vaiAqui(c, s, nome, texto); return true;
    }
    private static void vaiAqui(final Context c, final CopilotService s, final String nome, final String t) { manda(c, nome, t, true, () -> Olhos.linha("zap").post(() -> { long t0 = System.currentTimeMillis(); if (!Conversa.mesmo(Conversa.titulo(Conversa.tela(s)), nome)) { log(c, "a conversa mudou: não enviei"); Voz.responde(c, "A conversa mudou. Não enviei"); return; } fim(c, Conversa.manda(s, maiuscula(t)), t0, "na conversa aberta", null); })); }
    private static volatile String paraQuem;
    private static void fim(final Context c, boolean foi, long t0, String como, final String antes) { log(c, (foi ? "mensagem enviada em " : "não enviou, ") + (System.currentTimeMillis() - t0) + " ms (" + como + ")"); Ouvindo.mostra(c, foi ? Ouvindo.FEITO : Ouvindo.NAO, foi ? "Mensagem enviada" : "Não consegui enviar"); Voz.responde(c, foi ? "Enviada" : "Não consegui enviar"); if (foi && paraQuem != null) Apelidos.conta(c, paraQuem); paraQuem = null; if (foi && antes != null) Olhos.linha("zap").postDelayed(() -> volta(c, antes), 700); }
    static String maiuscula(String t) { return t.isEmpty() ? t : t.substring(0, 1).toUpperCase(new Locale("pt", "BR")) + t.substring(1); }
    /** 5.286 (Eric, 01/01: "se ele for enviar mensagem, tem que abrir o WhatsApp, né?"): abre a conversa assim que sabe quem é; enquanto ele dita, ela já vai carregando. */
    private static final class Aberta { String fone, antes; volatile String titulo; long em; } private static volatile Aberta aberta;
    private static String numero(Contato q) { String[] z = noZap(q); return z != null && z[1].indexOf('@') > 8 ? z[1].substring(0, z[1].indexOf('@')) : q.fone; }
    private static void abre(final Context c, final Contato q) {
        final CopilotService s = CopilotService.instance; if (s == null) return; final Aberta v = aberta; if (v != null && v.fone.equals(q.fone) && System.currentTimeMillis() - v.em < 120_000L) return;
        final Aberta a = new Aberta(); a.fone = q.fone; a.em = System.currentTimeMillis(); String at = Olhos.ativo(s); a.antes = eh(at) ? v != null && a.em - v.em < 180_000L ? v.antes : null : at; final String era = Conversa.titulo(Conversa.tela(s)); aberta = a; if (Conversa.mesmo(era, q.nome)) { a.titulo = era; if (eh(at)) return; }
        try { c.startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://wa.me/" + numero(q))).setPackage(c.getPackageManager().getLaunchIntentForPackage(ZAP) != null ? ZAP : W4B).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP)); } catch (Throwable e) { aberta = null; log(c, "não abriu a conversa: " + e.getClass().getSimpleName()); return; }
        Olhos.linha("abre").post(() -> { try { for (int i = 0; i < 80 && aberta == a && a.titulo == null; i++) { Thread.sleep(100); String ti = Conversa.titulo(Conversa.tela(s)); if (ti != null && (Conversa.mesmo(ti, q.nome) || !ti.equals(era))) { a.titulo = ti; log(c, "conversa aberta em " + (System.currentTimeMillis() - a.em) + " ms"); } } } catch (Throwable ignored) { } });
    }
    /** O aplicativo que estava na frente antes de o app abrir a conversa. */ static String veio(String at) { Aberta a = aberta; aberta = null; return a != null && eh(at) && System.currentTimeMillis() - a.em < 180_000L ? a.antes : at; }
    /** Desistiu: volta para o aplicativo que estava na frente. */ private static void largou(Context c) { Aberta a = aberta; aberta = null; if (a != null && a.antes != null) Olhos.linha("zap").postDelayed(() -> volta(c, a.antes), 900); }
    private static void envia(final Context c, final Contato q, final String t) {
        final CopilotService s = CopilotService.instance; if (s == null) { Voz.say(c, "O serviço do aplicativo está desligado", true); return; }
        String p = c.getPackageManager().getLaunchIntentForPackage(ZAP) != null ? ZAP : W4B; final String antes = Olhos.ativo(s); final long t0 = System.currentTimeMillis(); paraQuem = q.nome;
        final Aberta ab = aberta; aberta = null; if (Conversa.mesmo(Conversa.titulo(Conversa.tela(s)), q.nome) && eh(antes)) { if (Conversa.manda(s, t)) { fim(c, true, t0, "já estava na conversa", ab != null && ab.fone.equals(q.fone) ? ab.antes : null); return; } }
        if (ab != null && ab.fone.equals(q.fone) && t0 - ab.em < 180_000L) try { boolean la = false; for (int i = 0; i < 50 && !la; i++) { String ti = Conversa.titulo(Conversa.tela(s)); la = ti != null && ti.equals(ab.titulo); if (!la) Thread.sleep(100); } // só escreve se a conversa na tela é a que o app abriu
            if (la && Conversa.manda(s, t)) { fim(c, true, t0, "na conversa que já estava abrindo", ab.antes); return; } log(c, (la ? "a conversa abriu, mas não escreveu" : "a conversa não abriu (" + (eh(Olhos.ativo(s)) ? Conversa.tela(s) == null ? "WhatsApp aberto sem conversa" : Conversa.titulo(Conversa.tela(s)) == null ? "conversa sem nome" : "outra conversa na tela" : "WhatsApp não veio para a frente") + ")") + ": tentei pelo link"); } catch (Throwable e) { log(c, "conversa: " + e.getClass().getSimpleName() + ", tentei pelo link"); }
        try { c.startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://wa.me/" + numero(q) + "?text=" + android.net.Uri.encode(t))).setPackage(p).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP)); } catch (Throwable e) { Voz.say(c, "Não achei o WhatsApp", true); return; }
        procura(c, s, q, t, ab != null && ab.antes != null ? ab.antes : antes, System.currentTimeMillis());
    }
    /** Só aperta enviar com a conversa aberta e exatamente o texto confirmado no campo. */
    private static void procura(final Context c, final CopilotService s, final Contato q, final String t, final String antes, final long desde) {
        Olhos.linha("zap").postDelayed(() -> {
            boolean foi = false; try { for (AccessibilityWindowInfo w : s.getWindows()) { if (!eh(Olhos.dono(w))) continue; AccessibilityNodeInfo r = w.getRoot(); if (r == null) continue; String pk = String.valueOf(r.getPackageName()); AccessibilityNodeInfo campo = um(r, pk + ":id/entry"), bt = um(r, pk + ":id/send"); if (campo != null && bt != null && campo.getText() != null && campo.getText().toString().trim().equals(t.trim())) { AccessibilityNodeInfo k = bt; while (k != null && !k.isClickable()) k = k.getParent(); foi = k != null && k.performAction(AccessibilityNodeInfo.ACTION_CLICK); } if (foi) break; } } catch (Throwable ignored) { }
            if (foi) { paraQuem = null; Apelidos.conta(c, q.nome); log(c, "mensagem enviada em " + (System.currentTimeMillis() - desde) + " ms (pelo link)"); Ouvindo.mostra(c, Ouvindo.FEITO, "Mensagem enviada"); Voz.responde(c, "Enviada"); Olhos.linha("zap").postDelayed(() -> volta(c, antes), 1200); return; }
            if (System.currentTimeMillis() - desde > 12_000L) { log(c, "não achou o botão de enviar"); Voz.say(c, "Ficou escrito no WhatsApp, mas não consegui enviar", true); return; }
            procura(c, s, q, t, antes, desde); }, 400);
    }
    private static AccessibilityNodeInfo um(AccessibilityNodeInfo r, String id) { List<AccessibilityNodeInfo> l = r.findAccessibilityNodeInfosByViewId(id); return l == null || l.isEmpty() ? null : l.get(0); }
    /** Volta para o app que estava na frente (mapa, 99, Rota, Uber). */
    static void volta(Context c, String antes) { try { if (antes == null || !(Falta.navega(antes) || "rota77".equals(Store.platformFor(c, antes)))) return; Intent i = c.getPackageManager().getLaunchIntentForPackage(antes); if (i != null) c.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (Throwable ignored) { } }
    /** Nunca o nome nem o texto. */
    private static void log(Context c, String m) { try { Trail.log(c.getFilesDir(), "whatsapp", m); } catch (Throwable ignored) { } }
}
