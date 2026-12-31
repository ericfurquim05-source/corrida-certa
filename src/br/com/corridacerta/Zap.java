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
        if (resto.isEmpty()) { pede(c); return; }
        Olhos.linha("zap").post(() -> { try {
            final List<Contato> ag = agenda(c); final Separado s = separa(resto, ag, Apelidos.todos(c)); if (s.quem.size() == 1) segue(c, s.quem.get(0), s.texto, null, s.certo); else qual(c, s, ag, (q, ap) -> segue(c, q, s.texto, ap, true));
        } catch (Throwable t) { Voz.say(c, "Não consegui", true); } });
    }
    /** 5.284: "mandar mensagem" sem dizer para quem: uma pergunta só. Com a conversa aberta, só falta o texto. */
    static void pede(final Context c) {
        if (aqui(c, "")) return; if (!contatosOk(c)) { Voz.say(c, "Falta liberar os contatos nos ajustes", true); return; } log(c, "perguntei para quem e o quê");
        Comando.pergunta(c, "Para quem e qual a mensagem?", r -> { final String t = Comando.primeira(r); if (t.isEmpty() || cancela(t)) { Voz.say(c, "Não enviei", true); return; } Olhos.linha("zap").post(() -> { try {
            final List<Contato> ag = agenda(c); final String x = pedido(t); Separado s = separa(x, ag, Apelidos.todos(c)); if (!soTexto(s, x)) { manda(c, x); return; }
            log(c, "ouvi só a mensagem: perguntei para quem"); Comando.pergunta(c, "Para quem?", q -> { String n = Comando.primeira(q); if (n.isEmpty() || cancela(n)) Voz.say(c, "Não enviei", true); else Olhos.linha("zap").post(() -> { try { Separado y = separa(pedido(n), agenda(c), Apelidos.todos(c)); if (y.quem.size() == 1) segue(c, y.quem.get(0), t, null, y.certo); else qual(c, y, agenda(c), (o, ap) -> segue(c, o, t, ap, true)); } catch (Throwable e) { Voz.say(c, "Não consegui", true); } }); });
        } catch (Throwable e) { Voz.say(c, "Não consegui", true); } }); });
    }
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
        final boolean nenhum = s.quem.isEmpty(); log(c, nenhum ? "não achei na agenda: perguntei o nome" : "vários com esse nome: perguntei qual");
        Comando.pergunta(c, nenhum ? "Não achei " + s.falado + ". Como está na agenda?" : "Tem " + s.quem.size() + " " + s.falado + ". Qual?", r -> Olhos.linha("zap").post(() -> {
            if (r != null) for (int volta = nenhum ? 1 : 0; volta < 2; volta++) for (String v : r) { Separado x = separa(semPara(v), volta == 0 ? s.quem : ag); if (x.quem.size() == 1) { a.e(x.quem.get(0), nenhum ? chave(s.falado) : null); return; } }
            log(c, "não descobri para quem"); Voz.say(c, "Não achei. Não enviei", true); }));
    }
    /** 5.280: por padrão não pergunta "mando?": fala o que vai mandar e dá um tempinho para ele dizer "não". */ public static final String PREF_PERGUNTA = "zap_pergunta_5280";
    /** Pura: pergunta e espera o "sim"? Só se ele ligou isso, ou se o nome não bateu certinho. */ public static boolean pergunta(boolean ligada, boolean certo) { return ligada || !certo; }
    /** Pura: a fala antes de mandar. Texto comprido ele lê na etiqueta. */ public static String aviso(String nome, String t) { return t.length() <= 60 ? "Para " + nome + ": " + t : "Mandando para " + nome; }
    private static void manda(final Context c, String nome, final String t, boolean certo, final Runnable vai) {
        final boolean per = pergunta(Comando.pref(c, PREF_PERGUNTA), certo); log(c, per ? "pedi para confirmar" : "avisei e esperei o não"); Comando.Ouviu r = x -> { if (Comando.sim(x) <= 0) { log(c, x == null ? "sem resposta: não enviei" : "ele disse não"); Ouvindo.mostra(c, Ouvindo.NAO, "Não enviei"); Voz.responde(c, "Não enviei"); } else vai.run(); };
        if (per) Comando.confirma(c, "Para " + nome + ": " + t + ". Mando?", r); else Comando.janela(c, aviso(nome, t), t, r);
    }
    private static void segue(final Context c, final Contato q, String texto, final String apelido, final boolean certo) {
        if (!texto.isEmpty()) { confirmaNovo(c, q, texto, apelido, certo); return; } log(c, "perguntei o texto");
        Comando.pergunta(c, certo ? "Fala a mensagem" : "O que eu escrevo para " + q.nome + "?", r -> { String t = Comando.primeira(r); if (t.isEmpty() || Comando.sim(r) < 0 && t.split(" ").length < 3) Voz.say(c, "Não enviei", true); else confirmaNovo(c, q, t, apelido, certo); });
    }
    private static void confirmaNovo(final Context c, final Contato q, final String t, final String apelido, boolean certo) { manda(c, q.nome, t, certo, () -> { Apelidos.guarda(c, apelido, q.nome); Olhos.linha("zap").post(() -> envia(c, q, maiuscula(t))); }); }
    /** Conversa aberta na tela: escreve nela. texto vazio = pergunta. false = não tem conversa aberta. */
    static boolean aqui(final Context c, final String texto) {
        final CopilotService s = CopilotService.instance; if (s == null) return false; final String nome = Conversa.titulo(Conversa.tela(s)); if (nome == null || !eh(Olhos.ativo(s))) return false;
        if (texto.isEmpty()) { log(c, "conversa aberta: perguntei o texto"); Comando.pergunta(c, "Fala a mensagem", r -> { String t = Comando.primeira(r); if (t.isEmpty() || Comando.sim(r) < 0 && t.split(" ").length < 3) Voz.say(c, "Não enviei", true); else vaiAqui(c, s, nome, t); }); return true; } vaiAqui(c, s, nome, texto); return true;
    }
    private static void vaiAqui(final Context c, final CopilotService s, final String nome, final String t) { manda(c, nome, t, true, () -> Olhos.linha("zap").post(() -> { long t0 = System.currentTimeMillis(); if (!Conversa.mesmo(Conversa.titulo(Conversa.tela(s)), nome)) { log(c, "a conversa mudou: não enviei"); Voz.responde(c, "A conversa mudou. Não enviei"); return; } fim(c, Conversa.manda(s, maiuscula(t)), t0, "na conversa aberta", null); })); }
    private static void fim(final Context c, boolean foi, long t0, String como, final String antes) { log(c, (foi ? "mensagem enviada em " : "não enviou, ") + (System.currentTimeMillis() - t0) + " ms (" + como + ")"); Ouvindo.mostra(c, foi ? Ouvindo.FEITO : Ouvindo.NAO, foi ? "Mensagem enviada" : "Não consegui enviar"); Voz.responde(c, foi ? "Enviada" : "Não consegui enviar"); if (foi && antes != null) Olhos.linha("zap").postDelayed(() -> volta(c, antes), 700); }
    static String maiuscula(String t) { return t.isEmpty() ? t : t.substring(0, 1).toUpperCase(new Locale("pt", "BR")) + t.substring(1); }
    private static void envia(final Context c, final Contato q, final String t) {
        final CopilotService s = CopilotService.instance; if (s == null) { Voz.say(c, "O serviço do aplicativo está desligado", true); return; }
        String p = c.getPackageManager().getLaunchIntentForPackage(ZAP) != null ? ZAP : W4B; final String antes = Olhos.ativo(s); final long t0 = System.currentTimeMillis();
        String era = Conversa.titulo(Conversa.tela(s)); if (Conversa.mesmo(era, q.nome) && eh(antes)) { if (Conversa.manda(s, t)) { fim(c, true, t0, "já estava na conversa", null); return; } }
        String[] pz = ZAP.equals(p) ? noZap(q) : null; if (pz != null) try { // abre a conversa direto pela agenda: não passa pela internet como o link
            c.startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(android.net.Uri.parse("content://com.android.contacts/data/" + pz[0]), PERFIL).setPackage(p).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP)); boolean la = false; for (int i = 0; i < 35 && !la; i++) { Thread.sleep(100); String ti = Conversa.titulo(Conversa.tela(s)); la = ti != null && (Conversa.mesmo(ti, q.nome) || i > 8 && !ti.equals(era)); }
            if (la) { Thread.sleep(120); if (Conversa.manda(s, t)) { fim(c, true, t0, "abriu a conversa", antes); return; } } log(c, la ? "a conversa abriu, mas não escreveu: tentei pelo link" : "a conversa não abriu pela agenda (" + (eh(Olhos.ativo(s)) ? Conversa.tela(s) == null ? "WhatsApp aberto sem conversa" : Conversa.titulo(Conversa.tela(s)) == null ? "conversa sem nome" : "nome diferente do da agenda" : "WhatsApp não veio para a frente") + "): tentei pelo link"); } catch (Throwable e) { log(c, "agenda: " + e.getClass().getSimpleName() + ", tentei pelo link"); }
        try { c.startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://wa.me/" + q.fone + "?text=" + android.net.Uri.encode(t))).setPackage(p).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP)); } catch (Throwable e) { Voz.say(c, "Não achei o WhatsApp", true); return; }
        procura(c, s, q, t, antes, System.currentTimeMillis());
    }
    /** Só aperta enviar com a conversa aberta e exatamente o texto confirmado no campo. */
    private static void procura(final Context c, final CopilotService s, final Contato q, final String t, final String antes, final long desde) {
        Olhos.linha("zap").postDelayed(() -> {
            boolean foi = false; try { for (AccessibilityWindowInfo w : s.getWindows()) { if (!eh(Olhos.dono(w))) continue; AccessibilityNodeInfo r = w.getRoot(); if (r == null) continue; String pk = String.valueOf(r.getPackageName()); AccessibilityNodeInfo campo = um(r, pk + ":id/entry"), bt = um(r, pk + ":id/send"); if (campo != null && bt != null && campo.getText() != null && campo.getText().toString().trim().equals(t.trim())) { AccessibilityNodeInfo k = bt; while (k != null && !k.isClickable()) k = k.getParent(); foi = k != null && k.performAction(AccessibilityNodeInfo.ACTION_CLICK); } if (foi) break; } } catch (Throwable ignored) { }
            if (foi) { log(c, "mensagem enviada em " + (System.currentTimeMillis() - desde) + " ms"); Ouvindo.mostra(c, Ouvindo.FEITO, "Mensagem enviada"); Voz.responde(c, "Enviada"); Olhos.linha("zap").postDelayed(() -> volta(c, antes), 1200); return; }
            if (System.currentTimeMillis() - desde > 12_000L) { log(c, "não achou o botão de enviar"); Voz.say(c, "Ficou escrito no WhatsApp, mas não consegui enviar", true); return; }
            procura(c, s, q, t, antes, desde); }, 400);
    }
    private static AccessibilityNodeInfo um(AccessibilityNodeInfo r, String id) { List<AccessibilityNodeInfo> l = r.findAccessibilityNodeInfosByViewId(id); return l == null || l.isEmpty() ? null : l.get(0); }
    /** Volta para o app que estava na frente (mapa, 99, Rota, Uber). */
    static void volta(Context c, String antes) { try { if (antes == null || !(Falta.navega(antes) || "rota77".equals(Store.platformFor(c, antes)))) return; Intent i = c.getPackageManager().getLaunchIntentForPackage(antes); if (i != null) c.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (Throwable ignored) { } }
    /** Nunca o nome nem o texto. */
    private static void log(Context c, String m) { try { Trail.log(c.getFilesDir(), "whatsapp", m); } catch (Throwable ignored) { } }
}
