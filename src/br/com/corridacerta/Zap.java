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
        List<Nota> l = recentes(System.currentTimeMillis()); if (l.isEmpty()) { Voz.say(c, Avisos.ligado(c) ? "Nenhuma mensagem para responder" : "Falta liberar as notificações do WhatsApp nos ajustes", true); return; }
        final Nota n = l.get(l.size() - 1);
        if (texto.isEmpty()) { Comando.pergunta(c, "O que eu respondo para " + n.de + "?", r -> { String t = Comando.primeira(r); if (t.isEmpty() || Comando.sim(r) < 0 && t.split(" ").length < 3) Voz.say(c, "Não enviei", true); else confirma(c, n, t); }); return; }
        confirma(c, n, texto);
    }
    private static void confirma(final Context c, final Nota n, final String t) {
        log(c, "pedi para confirmar"); Comando.confirma(c, (n.grupo ? "No grupo " : "Para ") + n.de + ": " + t + ". Mando?", r -> {
            if (Comando.sim(r) <= 0) { Voz.say(c, "Não enviei", true); return; }
            try { Intent i = new Intent(); Bundle b = new Bundle(); for (RemoteInput x : n.campos) b.putCharSequence(x.getResultKey(), maiuscula(t)); RemoteInput.addResultsToIntent(n.campos, i, b); n.responde.send(c, 0, i); log(c, "resposta enviada"); Ouvindo.mostra(c, Ouvindo.FEITO, "Mensagem enviada"); Voz.responde(c, "Feito, enviada"); }
            catch (Throwable e) { log(c, "a resposta não foi: " + e.getClass().getSimpleName()); Voz.say(c, "Não consegui enviar", true); } });
    }

    // ---------- mandar para um contato ----------
    public static final class Contato { public final String nome, fone; public Contato(String n, String f) { nome = n; fone = f; } }
    /** Pura: número do jeito do WhatsApp (55 + DDD + número); null se não der. Sem DDD vale o 51, daqui. */
    public static String fone(String f) { String d = f == null ? "" : f.replaceAll("\\D", ""); boolean inter = f != null && f.trim().startsWith("+"); if (inter) return d.length() >= 10 ? d : null; if (d.startsWith("00")) return d.length() >= 12 ? d.substring(2) : null; if (d.startsWith("0")) d = d.length() == 13 || d.length() == 14 ? d.substring(3) : d.substring(1); if (d.length() == 8 || d.length() == 9) d = "51" + d; if (d.length() == 10 || d.length() == 11) return "55" + d; return d.length() == 12 || d.length() == 13 ? d : null; }
    private static final Pattern LIGACAO = Pattern.compile("(?iu)^(?:[\\s,.:;-]*(?:dizendo|falando|avisando|perguntando|escrevendo|assim|que|e fala|e diz)(?![\\p{L}]))+[\\s,.:;-]*");
    static final class Separado { final List<Contato> quem = new ArrayList<>(); String texto = "", falado = ""; }
    private static String chave(String s) { return Receipt99.normalized(s == null ? "" : s).replaceAll("[^a-z0-9 ]", " ").replaceAll(" +", " ").trim(); }
    /** Pura: separa "Karina dizendo que tô chegando" em quem (pelos contatos do celular) e o texto. Vale o nome mais comprido que existe na agenda. */
    static Separado separa(String resto, List<Contato> agenda) { return separa(resto, agenda, java.util.Collections.<String, String>emptyMap()); }
    private static final String[] FAMILIA = {"esposa mulher amor", "marido esposo amor", "mae mamae", "pai papai", "irma mana", "irmao mano", "sogra", "sogro"};
    private static String semMeu(String n) { return n.replaceFirst("^(?:meu|minha) ", ""); }
    private static final Pattern CORTE = Pattern.compile("(?iu)^(.{1,40}?)\\s+(?:que|dizendo|falando|avisando|perguntando|assim)\\s+(.*)$");
    /** apelidos: o que ele já ensinou ("esposa" = nome da agenda). */
    static Separado separa(String resto, List<Contato> agenda, java.util.Map<String, String> apelidos) {
        { String r0 = resto.replaceFirst("(?iu)^(?:a minha|o meu|minha|meu)\\s+", "").trim(); String[] q = r0.split("\\s+"); String w = q.length == 0 ? "" : chave(q[0]), nm = apelidos.get(w); if (nm != null) for (Contato c : agenda) if (c.nome.equals(nm)) { Separado a = new Separado(); a.quem.add(c); a.falado = q[0]; a.texto = LIGACAO.matcher(r0.substring(q[0].length()).trim()).replaceFirst("").trim(); return a; } }
        Separado s = new Separado(); String r = resto.replaceFirst("(?iu)^(?:a minha|o meu|minha|meu)\\s+", "").trim(); String[] p = r.split("\\s+");
        for (int k = Math.min(4, p.length); k >= 1; k--) {
            StringBuilder nb = new StringBuilder(); for (int i = 0; i < k; i++) nb.append(i == 0 ? "" : " ").append(p[i]); String alvo = chave(nb.toString()); if (alvo.isEmpty()) continue; int melhor = 0; List<Contato> l = new ArrayList<>();
            for (Contato c : agenda) { String n = chave(c.nome); int v = n.equals(alvo) ? 3 : n.startsWith(alvo + " ") ? 2 : (" " + n + " ").contains(" " + alvo + " ") ? 1 : 0; if (v == 0 || v < melhor) continue; if (v > melhor) { melhor = v; l.clear(); } boolean tem = false; for (Contato o : l) if (fim8(o.fone).equals(fim8(c.fone))) tem = true; if (!tem) l.add(c); }
            if (!l.isEmpty()) { s.quem.addAll(l); s.falado = nb.toString(); StringBuilder t = new StringBuilder(); for (int i = k; i < p.length; i++) t.append(i == k ? "" : " ").append(p[i]); s.texto = LIGACAO.matcher(t.toString()).replaceFirst("").trim(); return s; }
        }
        s.falado = p.length > 0 ? p[0] : ""; Matcher m = CORTE.matcher(r); if (m.find()) { s.falado = m.group(1).trim(); s.texto = m.group(2).trim(); }
        String w = chave(s.falado); for (String g : FAMILIA) if (s.quem.isEmpty() && (" " + g + " ").contains(" " + w + " ")) for (String x : g.split(" ")) if (s.quem.isEmpty()) for (Contato c : agenda) if (semMeu(chave(c.nome)).equals(x)) { boolean tem = false; for (Contato o : s.quem) if (fim8(o.fone).equals(fim8(c.fone))) tem = true; if (!tem) s.quem.add(c); }
        if (s.quem.isEmpty()) { String[] q = w.split(" "); String so = Apps.som(q[0]); if (so.length() >= 4) for (Contato c : agenda) { String pn = Apps.som(chave(c.nome).split(" ")[0]); if (!(pn.equals(so) || so.length() >= 5 && pn.length() >= 5 && Apps.distancia(pn, so) <= 1)) continue; boolean tem = false; for (Contato o : s.quem) if (fim8(o.fone).equals(fim8(c.fone))) tem = true; if (!tem) s.quem.add(c); } if (!s.quem.isEmpty() && s.texto.isEmpty() && p.length > 1) { StringBuilder t = new StringBuilder(); for (int i = 1; i < p.length; i++) t.append(i == 1 ? "" : " ").append(p[i]); s.texto = LIGACAO.matcher(t.toString()).replaceFirst("").trim(); } } // 5.279: "Carina" acha Karina; ele ouve o nome antes de confirmar
        return s;
    }
    /** Pura (testada): "nome|texto" quando achou um só; "?N" quando achou vários; "" quando não achou. */
    public static String separaTxt(String resto, List<Contato> agenda) { Separado s = separa(resto, agenda); return s.quem.isEmpty() ? "" : s.quem.size() > 1 ? "?" + s.quem.size() : s.quem.get(0).nome + "|" + s.texto; }
    private static String fim8(String f) { return f.length() > 8 ? f.substring(f.length() - 8) : f; }
    static boolean contatosOk(Context c) { return c.checkSelfPermission("android.permission.READ_CONTACTS") == PackageManager.PERMISSION_GRANTED; }
    private static List<Contato> agenda(Context c) {
        ArrayList<Contato> l = new ArrayList<>(); try (android.database.Cursor q = c.getContentResolver().query(android.provider.ContactsContract.CommonDataKinds.Phone.CONTENT_URI, new String[]{"display_name", "data1"}, null, null, null)) { while (q != null && q.moveToNext() && l.size() < 8000) { String f = fone(q.getString(1)); if (f != null && q.getString(0) != null) l.add(new Contato(q.getString(0), f)); } } catch (Throwable t) { log(c, "agenda: " + t.getClass().getSimpleName()); } return l;
    }
    static void manda(final Context c, final String resto) {
        if (!contatosOk(c)) { Voz.say(c, "Falta liberar os contatos nos ajustes", true); return; }
        if (resto.isEmpty()) { log(c, "perguntei para quem"); Comando.pergunta(c, "Mensagem para quem?", r -> { String t = Comando.primeira(r); if (t.isEmpty() || Comando.sim(r) < 0) Voz.say(c, "Não enviei", true); else manda(c, semPara(t)); }); return; }
        Olhos.linha("zap").post(() -> { try {
            final List<Contato> ag = agenda(c); final Separado s = separa(resto, ag, Apelidos.todos(c)); if (s.quem.size() == 1) segue(c, s.quem.get(0), s.texto, null); else qual(c, s, ag, (q, ap) -> segue(c, q, s.texto, ap));
        } catch (Throwable t) { Voz.say(c, "Não consegui", true); } });
    }
    /** Pura: "para a Karina" → "Karina". */ public static String semPara(String t) { return t == null ? "" : t.trim().replaceFirst("(?iu)^(?:é |e )?(?:para|pra|pro)\\s+(?:(?:o|a)\\s+)?", ""); }
    interface Achou { void e(Contato q, String apelido); }
    /** 5.277: áudio. para = nome, "" = pergunta, "*" = quem mandou a última. */
    static void audio(final Context c, final String para) {
        if (!contatosOk(c)) { Voz.say(c, "Falta liberar os contatos nos ajustes", true); return; } String p = para;
        if ("*".equals(p)) { Nota u = null; for (Nota n : recentes(System.currentTimeMillis())) if (!n.grupo) u = n; if (u == null) { Voz.say(c, "Nenhuma mensagem para responder", true); return; } p = u.de; String f = p.startsWith("+") ? fone(p) : null; if (f != null) { AudioZap.grava(c, new Contato(p, f), null); return; } }
        if (p.isEmpty()) { Comando.pergunta(c, "Áudio para quem?", r -> { String t = Comando.primeira(r); if (t.isEmpty() || Comando.sim(r) < 0) Voz.say(c, "Não enviei", true); else audio(c, semPara(t)); }); return; }
        final String quem = p; Olhos.linha("zap").post(() -> { try { List<Contato> ag = agenda(c); Separado s = separa(quem, ag, Apelidos.todos(c)); if (s.quem.size() == 1) AudioZap.grava(c, s.quem.get(0), null); else qual(c, s, ag, (q, ap) -> AudioZap.grava(c, q, ap)); } catch (Throwable t) { Voz.say(c, "Não consegui", true); } });
    }
    /** Não achou, ou achou vários: pergunta em vez de desistir. */
    private static void qual(final Context c, final Separado s, final List<Contato> ag, final Achou a) {
        final boolean nenhum = s.quem.isEmpty(); log(c, nenhum ? "não achei na agenda: perguntei o nome" : "vários com esse nome: perguntei qual");
        Comando.pergunta(c, nenhum ? "Não achei " + s.falado + ". Como está na agenda?" : "Tem " + s.quem.size() + " " + s.falado + ". Qual?", r -> Olhos.linha("zap").post(() -> {
            if (r != null) for (int volta = nenhum ? 1 : 0; volta < 2; volta++) for (String v : r) { Separado x = separa(semPara(v), volta == 0 ? s.quem : ag); if (x.quem.size() == 1) { a.e(x.quem.get(0), nenhum ? chave(s.falado) : null); return; } }
            log(c, "não descobri para quem"); Voz.say(c, "Não achei. Não enviei", true); }));
    }
    private static void segue(final Context c, final Contato q, String texto, final String apelido) {
        if (!texto.isEmpty()) { confirmaNovo(c, q, texto, apelido); return; } log(c, "perguntei o texto");
        Comando.pergunta(c, "O que eu escrevo para " + q.nome + "?", r -> { String t = Comando.primeira(r); if (t.isEmpty() || Comando.sim(r) < 0 && t.split(" ").length < 3) Voz.say(c, "Não enviei", true); else confirmaNovo(c, q, t, apelido); });
    }
    private static void confirmaNovo(final Context c, final Contato q, final String t, final String apelido) { log(c, "pedi para confirmar"); Comando.confirma(c, "Para " + q.nome + ": " + t + ". Mando?", r -> { if (Comando.sim(r) <= 0) { log(c, r == null ? "sem resposta: não enviei" : "ele disse não"); Voz.say(c, "Não enviei", true); } else { Apelidos.guarda(c, apelido, q.nome); envia(c, q, maiuscula(t)); } }); }
    static String maiuscula(String t) { return t.isEmpty() ? t : t.substring(0, 1).toUpperCase(new Locale("pt", "BR")) + t.substring(1); }
    private static void envia(final Context c, final Contato q, final String t) {
        final CopilotService s = CopilotService.instance; if (s == null) { Voz.say(c, "O serviço do aplicativo está desligado", true); return; }
        String p = c.getPackageManager().getLaunchIntentForPackage(ZAP) != null ? ZAP : W4B; final String antes = Olhos.ativo(s);
        try { c.startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://wa.me/" + q.fone + "?text=" + android.net.Uri.encode(t))).setPackage(p).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP)); } catch (Throwable e) { Voz.say(c, "Não achei o WhatsApp", true); return; }
        procura(c, s, q, t, antes, System.currentTimeMillis());
    }
    /** Só aperta enviar com a conversa aberta e exatamente o texto confirmado no campo. */
    private static void procura(final Context c, final CopilotService s, final Contato q, final String t, final String antes, final long desde) {
        Olhos.linha("zap").postDelayed(() -> {
            boolean foi = false; try { for (AccessibilityWindowInfo w : s.getWindows()) { if (!eh(Olhos.dono(w))) continue; AccessibilityNodeInfo r = w.getRoot(); if (r == null) continue; String pk = String.valueOf(r.getPackageName()); AccessibilityNodeInfo campo = um(r, pk + ":id/entry"), bt = um(r, pk + ":id/send"); if (campo != null && bt != null && campo.getText() != null && campo.getText().toString().trim().equals(t.trim())) { AccessibilityNodeInfo k = bt; while (k != null && !k.isClickable()) k = k.getParent(); foi = k != null && k.performAction(AccessibilityNodeInfo.ACTION_CLICK); } if (foi) break; } } catch (Throwable ignored) { }
            if (foi) { log(c, "mensagem enviada em " + (System.currentTimeMillis() - desde) + " ms"); Ouvindo.mostra(c, Ouvindo.FEITO, "Mensagem enviada"); Voz.responde(c, "Feito, enviada"); Olhos.linha("zap").postDelayed(() -> volta(c, antes), 1200); return; }
            if (System.currentTimeMillis() - desde > 12_000L) { log(c, "não achou o botão de enviar"); Voz.say(c, "Ficou escrito no WhatsApp, mas não consegui enviar", true); return; }
            procura(c, s, q, t, antes, desde); }, 400);
    }
    private static AccessibilityNodeInfo um(AccessibilityNodeInfo r, String id) { List<AccessibilityNodeInfo> l = r.findAccessibilityNodeInfosByViewId(id); return l == null || l.isEmpty() ? null : l.get(0); }
    /** Volta para o app que estava na frente (mapa, 99, Rota, Uber). */
    static void volta(Context c, String antes) { try { if (antes == null || !(Falta.navega(antes) || "rota77".equals(Store.platformFor(c, antes)))) return; Intent i = c.getPackageManager().getLaunchIntentForPackage(antes); if (i != null) c.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (Throwable ignored) { } }
    /** Nunca o nome nem o texto. */
    private static void log(Context c, String m) { try { Trail.log(c.getFilesDir(), "whatsapp", m); } catch (Throwable ignored) { } }
}
