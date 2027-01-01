package br.com.corridacerta;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 5.272 (Eric, 31/12 06:12 e 06:15: "comando de voz: religar a internet, cortar a internet, fase 2... uns comandos bem simples").
 * Dois toques na bolinha (ou "Falar" no menu dela) e ele fala. O microfone só abre nessa hora, por uns segundos: não fica ouvindo o passageiro.
 */
public final class Comando {
    private Comando() {}
    public static final int NADA = 0, FASE1 = 1, FASE2 = 2, FASE3 = 3, RELIGAR = 10, CORTAR = 11, ABRIR = 20, LER = 30, RESPONDER = 31, MANDAR = 32, AUDIO = 33, AQUI = 34, GRAVAR = 40, PARAR = 41, SOCORRO = 50, APPS_ON = 60, QUANTO = 70, IR = 71, ACEITAR = 80, RECUSAR = 81; // 5.273/5.277
    public static boolean temTextoTeste(int k) { return temTexto(k); }
    /** Comandos com texto livre: só agem com a frase inteira. */ static boolean temTexto(int k) { return k == RESPONDER || k == MANDAR || k == AUDIO || k == AQUI || k == APPS_ON || k == IR || k == QUANTO; /* "ligar 99 e Uber": espera a frase inteira */ }
    private static final java.util.regex.Pattern RESP = java.util.regex.Pattern.compile("(?iu)^(?:responder|responde|responda|respondi)(?![\\p{L}])[\\s,.:]*(?:(?:a |essa |esta |à )?mensagem(?![\\p{L}])[\\s,.:]*)?(?:(?:no|pelo) (?:whats?\\s?app|whats|zap)(?![\\p{L}])[\\s,.:]*)?(?:(?:dizendo|falando|que)(?![\\p{L}])[\\s,.:]*)*(.*)$"),
            MAND = java.util.regex.Pattern.compile("(?iu)^(?:(?:mandar?|mande|enviar?|envie|escrever?|escreva)\\s+)?(?:uma?\\s+)?(?:mensagem|whats?\\s?app|whats|zap)\\s+(?:(?:no|pelo) (?:whats?\\s?app|whats|zap)\\s+)?(?:para|pra|pro|ao|à|a)\\s+(?:(?:o|a)\\s+)?(.+)$"),
            /* 5.274 (Eric, 31/12 07:18: "fala para minha esposa que eu vou demorar uns 15 minutos") */ FALA = java.util.regex.Pattern.compile("(?iu)^(?:(?:fala|falar|fale|avisa|avisar|avise|diz|diga|dizer|conta|contar|pergunta|perguntar|pergunte|manda|mandar|mande|escreve|escrever|escreva)\\s+(?:para|pra|pro|ao|à|a)|(?:responde|responder|responda)\\s+(?:para|pra|pro))\\s+(?:(?:o|a)\\s+)?(.+?\\s(?:que|dizendo|falando|se|assim)\\s.+)$"),
            SOLTA = java.util.regex.Pattern.compile("(?iu)^(?:mandar?|mande|enviar?|envie|escrever?|escreva)\\s+(?:uma?\\s+)?(?:mensagem|whats?\\s?app|whats|zap)(?:\\s+(.+))?[.!?]*$"),
            LE = java.util.regex.Pattern.compile("^(?:ler|le|leia|lei|ver|quais|qual)\\b.*\\b(?:mensage(?:m|ns)|whats\\w*|zap)\\b"),
            ABRE = java.util.regex.Pattern.compile("^(?:abrir?|abre|abra|abri)\\b(?: o| a| os)?(?: aplicativo| app)?(?: do| da| de)? (.+)$");
    static final String[][] APPS = {{"whats|zap", "com.whatsapp", "WhatsApp"}, {"99|noventa e nove", "com.app99.driver", "noventa e nove"}, {"uber", "com.ubercab.driver", "Uber"}, {"rota", "br.com.rota77.taxi.drivermachine", "Rota"}, {"waze|ueise|weise", "com.waze", "Waze"}, {"maps|mapas?|google maps", "com.google.android.apps.maps", "mapa"}, {"corrida certa", "", "Corrida Certa"}};
    /** Pura: qual app ele mandou abrir (posição em APPS) ou -1. */
    public static int app(String frase) { java.util.regex.Matcher m = ABRE.matcher(limpa(frase)); if (!m.find()) return -1; for (int i = 0; i < APPS.length; i++) if (java.util.regex.Pattern.compile("\\b(?:" + APPS[i][0] + ")").matcher(m.group(1)).find()) return i; return -1; }
    private static String limpa(String f) { return Receipt99.normalized(f == null ? "" : f).replaceAll("[^a-z0-9 ]", " ").replaceAll(" +", " ").trim(); }
    /** Pura: o texto da resposta, com acento e tudo; null se não é "responder". */
    public static String resposta(String f) { java.util.regex.Matcher m = RESP.matcher(f == null ? "" : f.trim()); return m.find() ? m.group(1).trim() : null; }
    /** Pura: "Karina dizendo que..." de "manda mensagem para a Karina dizendo que..."; null se não é isso. */
    public static String destino(String f) { java.util.regex.Matcher m = MAND.matcher(f == null ? "" : f.trim()); if (m.find()) return m.group(1).trim(); m = FALA.matcher(f == null ? "" : f.trim()); if (m.find()) return m.group(1).trim(); m = SOLTA.matcher(f == null ? "" : f.trim()); /* 5.279 (08:39): "enviar mensagem contato esposa", "enviar mensagem" */ return m.find() ? m.group(1) == null ? "" : m.group(1).trim().replaceFirst("(?iu)^(?:(?:no|pelo) (?:whats?\\s?app|whats|zap)\\s*)?(?:(?:para|pra|pro|ao|à|a|o)\\s+)*(?:contato\\s*(?:(?:da|do|de)\\s+)?)?(?:(?:minha|meu)\\s+)?", "").trim() : null; }
    /** Pura: 1 = enviar, -1 = não, 0 = não entendi (não envia). O "não" ganha. */
    public static int sim(List<String> versoes) { int r = 0; if (versoes != null) for (String v : versoes) { String t = limpa(v); if (t.matches(".*\\b(nao|cancelar?|cancele|errado|apaga|deixa)\\b.*|para(?: tudo| ai)?")) return -1; if (t.matches("(?:.*\\b)?(enviar?|envie|enviou|enviado|envio|sim|mandar?|mande|mandou|pode|isso|confirmar?|confirmo|confirmado|ok|certo|vai|claro|beleza|positivo)\\b.*") && t.split(" ").length <= 4) r = 1; } return r; }
    /** Já dá para agir com a frase pela metade? */ static boolean jaPode(int k, List<String> l) { return k != NADA && !temTexto(k) && (k != ABRIR || Apps.certo(primeira(l), Apps.rotulos())); }
    static boolean pref(Context c, String k) { return Store.prefs(c).getBoolean(k, false); }
    private static final java.util.regex.Pattern AQ = java.util.regex.Pattern.compile("(?iu)^(?:(?:mandar?|mande|enviar?|envie|fala|falar|diz|diga|avisa|responde|responder)\\s+(?:aqui|a[ií]|nessa conversa|(?:para|pra)\\s+el[ea])|(?:escrever?|escreva|digitar?|digite)(?:\\s+(?:aqui|a[ií]))?)(?:[\\s,.:]+(?:que|dizendo|assim|mensagem))*[\\s,.:]*(.*)$");
    /** 5.280. Pura: texto para a conversa aberta ("manda aqui tô chegando", "escreve já vou"); null = não é isso. */ public static String aqui(String f) { java.util.regex.Matcher m = AQ.matcher(f == null ? "" : f.trim()); return m.find() ? m.group(1).trim() : null; }
    private static final java.util.regex.Pattern AUD = java.util.regex.Pattern.compile("(?iu)^(?:(?:mandar?|mande|enviar?|envie|gravar?|grave|fazer?|abrir?)\\s+)?(?:uma?\\s+|o\\s+)?(?:[aá]udios?|mensagem de (?:[aá]udio|voz))(?:\\s+(?:no|pelo) (?:whats?\\s?app|whats|zap))?(?:\\s+(?:para|pra|pro|ao|à|a)\\s+(?:(?:o|a)\\s+)?(.+))?$"), AUDR = java.util.regex.Pattern.compile("(?iu)^(?:responder?|responde|responda)\\s+(?:com|por|em|no)\\s+(?:um\\s+)?[aá]udio$"),
            GRAVA = java.util.regex.Pattern.compile("^(?:comecar? a |comeca a |iniciar? )?(?:gravar?|grave|gravacao)(?: (?:a |o |essa |esta |um )?(?:corrida|viagem|conversa|video(?: da (?:corrida|viagem))?))?$"), PARA = java.util.regex.Pattern.compile("^(?:parar?|pare|para|terminar?|encerrar?|desligar?) (?:de |a )?(?:gravar|gravacao)$"), SOS = java.util.regex.Pattern.compile("^(?:socorro|pedir socorro|me ajuda|preciso de ajuda|emergencia|alerta vermelho)$");
    /** Pura: para quem é o áudio: nome, "" = não disse, "*" = quem mandou a última mensagem, null = não é áudio. */
    public static String audio(String f) { String x = f == null ? "" : f.trim().replaceAll("[.!?]+$", ""); if (AUDR.matcher(x).find()) return "*"; java.util.regex.Matcher m = AUD.matcher(x); return m.find() ? m.group(1) == null ? "" : m.group(1).trim() : null; }
    static String primeira(List<String> l) { return l == null || l.isEmpty() || l.get(0) == null ? "" : l.get(0).trim(); }
    private static final String ALVO = "(?: \\w+){0,4} (?:internet|net|apps?|aplicativos?)\\b";
    private static final java.util.regex.Pattern LIGA = java.util.regex.Pattern.compile("\\b(?:re ?lig(?:ar|a|ue)|lig(?:ar|a|ue)|relegar|restaur(?:ar|a|e)|volt(?:ar|a|e)|liber(?:ar|a|e)|solt(?:ar|a|e)|devolv(?:er|e))" + ALVO),
            CORTA = java.util.regex.Pattern.compile("\\b(?:cort(?:ar|a|e)|deslig(?:ar|a|ue)|bloque(?:ar|ia|ie)|tir(?:ar|a|e)|par(?:ar|a|e))" + ALVO),
            FASE = java.util.regex.Pattern.compile("\\b(?:fase|face|faze|frase|fazer?|fases) ?(?:numero )?(1|2|3|um|uma|dois|duas|tres)\\b"), ORDEM = java.util.regex.Pattern.compile("\\b(primeira|segunda|terceira) fase\\b");
    /** Pura: o que ele mandou fazer. Na dúvida (duas ordens na mesma frase, ou "não"), nada. */
    public static int entende(String frase) {
        { int o = Aceita.ordem(frase); if (o != 0) return o == Aceita.ACEITAR ? ACEITAR : RECUSAR; } // 5.288
        if (audio(frase) != null) return AUDIO; if (aqui(frase) != null && !limpa(frase).matches("^\\w+ (?:uma )?(?:mensagem|whats\\w*|zap)\\b.*") && !limpa(frase).matches("^\\w+ (?:para|pra|pro) (?!el[ea]\\b).*")) return AQUI; { String s = limpa(frase); if (SOS.matcher(s).find()) return SOCORRO; if (PARA.matcher(s).find()) return PARAR; if (GRAVA.matcher(s).find()) return GRAVAR; } if (Ajudante.liga(frase) >= 0) return APPS_ON; if (Ajudante.quanto(frase)) return QUANTO; if (Ajudante.ir(frase) != null) return IR; if (destino(frase) != null) return MANDAR; if (resposta(frase) != null) return RESPONDER; String t = limpa(frase); if (LE.matcher(t).find()) return LER; if (Apps.nome(t) != null) return ABRIR; // 5.276: qualquer aplicativo
        switch (t) { case "cortar": case "corta": return CORTAR; case "religar": case "religa": case "liberar": case "libera": return RELIGAR; case "1": case "um": return FASE1; case "2": case "dois": return FASE2; case "3": case "tres": return FASE3; default: } // uma palavra só já vale
        if (t.isEmpty() || t.matches(".*\\bnao\\b.*")) return NADA;
        int r = NADA, n = 0; if (LIGA.matcher(t).find()) { r = RELIGAR; n++; } if (CORTA.matcher(t).find()) { r = CORTAR; n++; }
        java.util.regex.Matcher m = FASE.matcher(t); int f = 0; while (m.find()) { String x = m.group(1); int k = x.equals("1") || x.startsWith("um") ? 1 : x.equals("2") || x.startsWith("d") ? 2 : 3; if (f != 0 && f != k) return NADA; f = k; }
        m = ORDEM.matcher(t); while (m.find()) { int k = m.group(1).startsWith("p") ? 1 : m.group(1).startsWith("s") ? 2 : 3; if (f != 0 && f != k) return NADA; f = k; }
        if (f != 0) { r = f; n++; } return n == 1 ? r : NADA;
    }
    /** Pura: o celular manda algumas versões do que ouviu, da mais provável para a menos: vale a primeira que é um comando. */
    public static int entende(List<String> versoes) { if (versoes != null) for (String v : versoes) { int k = entende(v); if (k != NADA) return k; } return NADA; }

    static void executa(Context c, int k, List<String> l) {
        String o = primeira(l); if (l != null) for (String v : l) if (entende(v) == k) { o = v; break; }
        if (k == ACEITAR || k == RECUSAR) { log(c, k == ACEITAR ? "aceitar corrida" : "recusar corrida"); Aceita.faz(c, k == ACEITAR ? Aceita.ACEITAR : Aceita.RECUSAR, o); return; } // 5.288
        if (k == RESPONDER) { log(c, "responder"); final String x = resposta(o); Olhos.linha("zap").post(() -> Zap.responde(c, x)); return; } if (k == MANDAR) { log(c, "mandar mensagem"); final String x = destino(o); Olhos.linha("zap").post(() -> Zap.manda(c, x)); return; } if (k == LER) { log(c, "ler mensagens"); Ouvindo.mostra(c, Ouvindo.FEITO, "Lendo"); Voz.responde(c, Zap.le(System.currentTimeMillis())); return; }
        if (k == APPS_ON) { log(c, "ouvi \"" + o + "\""); Ajudante.apps(c, o); return; } if (k == QUANTO) { Ajudante.fiz(c); return; } if (k == IR) { Ajudante.leva(c, o); return; } // 5.278
        if (k == AQUI) { log(c, "mensagem na conversa aberta"); final String x = aqui(o); Olhos.linha("zap").post(() -> { if (!Zap.aqui(c, x)) { Ouvindo.mostra(c, Ouvindo.NAO, "Abre a conversa antes"); Voz.responde(c, "Não tem conversa aberta"); } }); return; } // 5.280
        if (k == SOCORRO) { Socorro.dispara(c, "voz"); Ouvindo.esconde(); return; } /* sem fala e sem etiqueta */ if (k == AUDIO) { log(c, "mandar áudio"); Zap.audio(c, audio(o)); return; }
        if (k == GRAVAR || k == PARAR) { boolean vid = k == GRAVAR && limpa(o).contains("video"); int g = k == GRAVAR ? Gravador.pede(c, vid) : Gravador.termina(c, "comando") ? 1 : 0; boolean ok = g > 0; String f = k == GRAVAR ? ok ? g == 2 ? vid ? "Feito, filmo na próxima corrida" : "Feito, gravo na próxima corrida" : vid ? "Feito, filmando" : "Feito, gravando" : vid && !Filme.permitido(c) ? "Falta permitir a câmera nos ajustes" : "Não consegui gravar" : ok ? "Feito, parei de gravar" : "Não estava gravando"; log(c, f); Ouvindo.mostra(c, ok ? Ouvindo.FEITO : Ouvindo.NAO, f); Voz.responde(c, f); return; }
        if (k == ABRIR) { long t = desde; desde = 0; Apps.abre(c, l, t); return; } // 5.276
        executa(c, k, o);
    }
    private static void log(Context c, String m) { try { Trail.log(c.getFilesDir(), "voz", m); } catch (Throwable ignored) { } }
    /** 5.275: hora em que ele disse "comando" (0 = não veio da escuta), para medir a demora. */ static volatile long desde;
    /** Pura: deu certo? */ public static boolean feito(String diz) { return diz != null && !diz.startsWith("Não") && !diz.startsWith("Falta"); }
    /** 5.275 (Eric, 31/12 07:49: "quando ele fizer a ação ele tem que falar também: feito"). Pura. */
    public static String falaFeito(int k, String diz) { return k == ABRIR || diz.isEmpty() ? "Feito" : k == CORTAR && diz.equals("Cortada") ? "Feito, internet cortada" : k == RELIGAR && diz.equals("Religada") ? "Feito, internet religada" : "Feito, " + diz.substring(0, 1).toLowerCase(new Locale("pt", "BR")) + diz.substring(1); }
    static void executa(Context c, int k, String ouviu) {
        String diz; long t0 = desde; desde = 0;
        if (k >= FASE1 && k <= FASE3) { Fases.muda(c, k, "voz"); diz = Fases.fala(k); }
        else if (k == RELIGAR) diz = Bloqueio.religaVoz(c);
        else if (k == CORTAR) diz = Bloqueio.cortaVoz(c);
        else if (k == ABRIR) { Apps.abre(c, java.util.Collections.singletonList(ouviu), t0); return; }
        else diz = "Não entendi";
        try { Trail.log(c.getFilesDir(), "voz", "ouvi \"" + (ouviu == null ? "" : ouviu.length() > 80 ? ouviu.substring(0, 80) : ouviu) + "\" → " + diz + (t0 > 0 ? " • " + (System.currentTimeMillis() - t0) + " ms depois do \"comando\"" : "")); } catch (Throwable ignored) { }
        final boolean ok = feito(diz); final String f = ok ? falaFeito(k, diz) : diz; if (c instanceof AccessibilityService) Ouvindo.mostra(c, ok ? Ouvindo.FEITO : Ouvindo.NAO, f); else try { android.widget.Toast.makeText(c, f, android.widget.Toast.LENGTH_SHORT).show(); } catch (Throwable ignored) { } Voz.responde(c, f);
    }

    /** 5.282 (31/12 15:00:57: tocou, disse "comando", respirou e veio "Não entendi"). Pura: só disse a palavra? Então abre de novo e espera a ordem. */
    public static boolean soChamou(List<String> l) { String d = Escuta.depois(primeira(l)); return d != null && d.isEmpty(); }
    /** 5.284: o detector já sabe do que se trata; pergunta só o que falta. */
    /** 5.286: ele já disse tudo ("comando, mandar mensagem para a esposa, tô chegando"). Lê essa mesma fala, sem abrir outro microfone e sem perguntar de novo. */
    static void continua(final Context c, final int k, final String o) {
        Leitor.corta(); final Ditado.Som u = Ouvido.ultima(); if (u == null || !Leitor.pronto(c) || k == MANDAR && pref(c, Zap.PREF_AUDIO)) { continua(c, k, o, u); return; }
        final int ro = ++rodada; perguntando = true; Escuta.pausa(); Ouvindo.mostra(c, Ouvindo.FALA, "Entendendo…"); Leitor.le(c, Leitor.motor(c), Leitor.fonte(u.pcm), Leitor.ganho(Leitor.pico(u.pcm)), null, 4000, (l, como, ms) -> {
            Leitor.conta(c, !primeira(l).isEmpty(), como, ms); if (ro != rodada) return; perguntando = false; ArrayList<String> x = new ArrayList<>(); for (String v : l) { String d = Escuta.depois(v); x.add(d == null || d.isEmpty() ? v : d); } int q = entende(x);
            if (q != NADA && !(q == MANDAR && soOrdem(x))) { desde = System.currentTimeMillis(); executa(c, q, x); Escuta.volta(c, 300); } else if (q == MANDAR) continua(c, k == AUDIO ? AUDIO : MANDAR, "mandar mensagem", null); /* 5.288 (13:58:19, 14 s): ele só disse "mandar mensagem"; não procura um nome que não foi dito */ else continua(c, k, o, u); });
    }
    private static boolean soOrdem(List<String> l) { String d = destino(primeira(l)); return d != null && d.isEmpty(); }
    private static void continua(Context c, int k, String o, Ditado.Som u) {
        if (k == MANDAR) { log(c, "mandar mensagem"); Zap.pede(c, o, u, false); return; } if (k == AUDIO) { log(c, "mandar áudio"); Zap.pede(c, o, u, true); return; } if (k == RESPONDER) { log(c, "responder"); Olhos.linha("zap").post(() -> Zap.responde(c, "")); return; }
        if (k == ABRIR || k == IR) { pergunta(c, k == ABRIR ? "Abrir o quê?" : "Ir para onde?", r -> { if (r == null) return; List<String> l = completa(k, r); executa(c, entende(l), l); }); return; } fala(c);
    }
    /** Pura: "Waze" → "abrir Waze"; se ele repetiu a ordem inteira, fica como está. */
    public static List<String> completa(int k, List<String> r) { ArrayList<String> l = new ArrayList<>(); for (String v : r) if (v != null && !v.trim().isEmpty()) l.add(entende(v) == k ? v.trim() : (k == ABRIR ? "abrir " : "ir para ") + v.trim()); return l; }
    // ---------- ouvir ----------
    static boolean permitido(Context c) { return c.checkSelfPermission("android.permission.RECORD_AUDIO") == PackageManager.PERMISSION_GRANTED; }
    private static SpeechRecognizer sr; static boolean ocupado() { return sr != null || perguntando || AudioZap.gravando(); } private static volatile boolean perguntando; private static long repetiu; private static int vez; private static View aviso; private static WindowManager wm;
    interface Ouviu { void com(List<String> versoes); }
    /** Fala a pergunta, espera terminar e ouve a resposta. */
    static void pergunta(Context c, String diz, Ouviu r) { pergunta(c, diz, false, 0, r); }
    /** sn = espera "enviar" ou "não". Não ouviu: pergunta de novo, até 3 vezes (31/12 07:18: silêncio cancelava na primeira). */
    static void confirma(Context c, String diz, Ouviu r) { confirma(c, diz, r, 0); }
    /** 5.280 (Eric, 31/12 10:25: "tem muita confirmação"): fala e segue; só para se ele disser "não" no tempinho. */ static final int JANELA = 9; static final long JANELA_MS = 2000; private static String naEtiqueta;
    static void janela(Context c, String diz, String mostra, Ouviu r) { naEtiqueta = mostra; pergunta(c, diz, true, JANELA, r); }
    private static void semResposta(Context c, Ouviu r, boolean sn, int tent) { if (tent == JANELA) { r.com(java.util.Collections.singletonList("sim")); return; } if (tent >= 2) { log(c, "não ouvi a resposta: desisti"); r.com(null); return; } log(c, "não ouvi a resposta: perguntei de novo"); pergunta(c, sn ? tent == 0 ? "Mando?" : "Mando ou não?" : tent == 0 ? "Fala de novo" : "Pode falar", sn, tent + 1, r); }
    // ---------- 5.285: pergunta que não depende só do Google ----------
    interface OuviuSom { /** l = o que entendeu (null = nada); s = a gravação, quando não entendeu. */ void com(List<String> l, Ditado.Som s); }
    static final int SOM = 20; private static Ditado ditado; private static OuviuSom paraSom; private static boolean curta; private static int rodada;
    /** msg = é a mensagem (guarda também o áudio). */
    static void perguntaSom(Context c, String diz, boolean msg, OuviuSom r) { perguntaSom(c, diz, msg, false, false, r); }
    /** rapida = só pode ser "sim", "não" ou um número: a gravação vai direto para o detector do app, sem passar pelo Google. */
    static void perguntaSom(final Context c, final String diz, final boolean msg, final boolean sn, final boolean rapida, final OuviuSom r) { Olhos.tela().post(() -> { soltaSom(); ditado = new Ditado(c, msg); paraSom = r; curta = rapida; pergunta(c, diz, sn, SOM, l -> { }); }); }
    private static void soltaSom() { if (ditado != null) ditado.larga(); ditado = null; paraSom = null; }
    private static void fimSom(final Context c, List<String> l) {
        final Ditado d = ditado; final OuviuSom r = paraSom; final boolean rapida = curta; final int ro = rodada; ditado = null; paraSom = null; if (d == null || r == null) return;
        if (!primeira(l).isEmpty()) { d.larga(); r.com(l, null); Escuta.volta(c, 200); return; }
        perguntando = true; Ouvindo.mostra(c, Ouvindo.FALA, "Ouvindo…"); final String mic = Gravador.quem(c); Olhos.tela().postDelayed(d::chega, d.msg ? 20_000 : 6_000);
        d.espera(s -> { if (ro != rodada) { s.apaga(); return; } if (!s.voz) { log(c, "ninguém falou (nem o Google nem a gravação ouviram voz)"); perguntando = false; Escuta.volta(c, 300); r.com(null, s); return; }
            log(c, "o Google não ouviu, mas a gravação tem voz • microfones abertos: " + mic); perguntando = false; Escuta.volta(c, 300); r.com(null, s); });
    }
    /** 5.286: um microfone só, o do app, desde o primeiro instante. O som vai direto para o reconhecedor escrever; a gravação fica de reserva. */
    private static void ouveNosso(final Context c) {
        final int ro = rodada; final Ditado d = ditado; final OuviuSom r = paraSom; if (d == null || r == null) return; ++vez; perguntando = true; d.comeca(); vibra(c); mostra(c, "🎤  Responde");
        final Runnable para = Leitor.le(c, Leitor.motor(c), d, Leitor.ganho(alto), p -> { if (ro == rodada) mostra(c, "🎤  Responde: " + p); }, 4000, (l, como, ms) -> { if (!primeira(l).isEmpty()) d.chega(); /* leitor que caiu não corta a fala dele no meio */ d.espera(s -> { if (s.voz) { Leitor.conta(c, !primeira(l).isEmpty(), como, ms); alto = Leitor.pico(s.pcm); } if (ro != rodada) { s.apaga(); return; } ditado = null; paraSom = null; perguntando = false; fecha(); if (!primeira(l).isEmpty()) { s.apaga(); r.com(l, null); } else r.com(null, s); Escuta.volta(c, 200); }); });
        d.espera(s -> { if (!s.voz) para.run(); else if (ro == rodada) mostra(c, "Responde: entendendo…"); });
    }
    /** O pico da última fala dele, para aumentar o som na medida. */ private static int alto = 6000;
    /** Ele escolheu com o dedo, ou desistiu: para de ouvir. */ static void desiste(Context c) { Olhos.tela().post(() -> para(c)); }
    private static void para(Context c) { rodada++; perguntando = false; soltaSom(); fecha(); Escuta.volta(c, 300); }
    /** Medido em 01/01: o detector do app ouve "não manda" como "manda". Por isso ele só serve para PARAR ("não", "cancela"); quem autoriza o envio é o Google ou o dedo. */
    private static final List<String> NEGA = java.util.Arrays.asList("não", "cancela", "sim"); private static boolean negou(Ditado.Som s) { return s != null && s.voz && /* 5.288: silêncio não precisa de detector, eram 3 s a mais */ sim(java.util.Collections.singletonList(Ouvido.le(s.pcm, NEGA, 0.7))) < 0; }
    /** "Mando?": voz (Google) ou um toque no botão grande. Sem resposta clara não envia. */
    private static void confirma(final Context c, final String diz, final Ouviu r, final int n) {
        final int[] foi = {0}; if (c instanceof AccessibilityService) Escolha.mostra(c, java.util.Collections.singletonList("Mandar"), i -> { if (foi[0]++ > 0) return; para(c); log(c, "respondeu na tela"); r.com(java.util.Collections.singletonList(i == 0 ? "sim" : "não")); }, false);
        perguntaSom(c, diz, false, true, true, (l, s) -> { if (foi[0] > 0) return; if (sim(l) != 0) { foi[0]++; Escolha.tira(); r.com(l); return; } Olhos.linha("zap").post(() -> { final boolean nao = negou(s); Olhos.tela().post(() -> {
            if (foi[0]++ > 0) return; if (nao) { Escolha.tira(); log(c, "não, pelo detector do app"); r.com(java.util.Collections.singletonList("não")); } else if (n >= 2) { Escolha.tira(); log(c, "não ouvi a resposta: desisti"); r.com(null); } else { log(c, "não ouvi a resposta: perguntei de novo"); confirma(c, n == 0 ? "Mando?" : "Mando ou não?", r, n + 1); } }); }); });
    }
    /** O tempinho para dizer "não": ouvem o Google e o detector do app ao mesmo tempo. Se um dos dois ouvir "não" ou "cancela", para. */
    private static void janelaNossa(final Context c, final Ouviu r) {
        final int eu = ++vez; perguntando = true; mostra(c, "Mandando: " + curto(naEtiqueta) + "\n🎤  diz CANCELA ou toca aqui para parar"); final Ditado d = new Ditado(c, false); d.comeca(); final Runnable nao = () -> { if (eu != vez) return; d.larga(); perguntando = false; fecha(); r.com(java.util.Collections.singletonList("não")); Escuta.volta(c, 200); };
        final boolean nosso = Leitor.pronto(c); if (nosso) Leitor.le(c, Leitor.motor(c), d, Leitor.ganho(alto), p -> { if (eu == vez && sim(java.util.Collections.singletonList(p)) < 0) nao.run(); }, 1200, (l, como, ms) -> { if (eu == vez && sim(l) < 0) nao.run(); });
        try { if (!nosso && SpeechRecognizer.isRecognitionAvailable(c)) { sr = SpeechRecognizer.createSpeechRecognizer(c); sr.setRecognitionListener(new RecognitionListener() {
            private void v(Bundle b) { if (eu == vez && b != null && sim(b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)) < 0) nao.run(); } @Override public void onPartialResults(Bundle b) { v(b); } @Override public void onResults(Bundle b) { v(b); } @Override public void onError(int e) { }
            @Override public void onReadyForSpeech(Bundle b) { } @Override public void onBeginningOfSpeech() { } @Override public void onRmsChanged(float x) { } @Override public void onBufferReceived(byte[] b) { } @Override public void onEndOfSpeech() { } @Override public void onEvent(int t, Bundle b) { } }); sr.startListening(pedido().putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true).putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, c.getPackageName())); } } catch (Throwable t) { log(c, "tempinho sem o Google: " + t.getClass().getSimpleName()); }
        Olhos.tela().postDelayed(() -> { if (eu != vez) return; d.chega(); d.espera(s -> { if (eu != vez) return; Olhos.linha("zap").post(() -> { final boolean n = negou(s); Olhos.tela().postDelayed(() -> { if (eu != vez) return; if (n) { nao.run(); return; } perguntando = false; fecha(); r.com(java.util.Collections.singletonList("sim")); Escuta.volta(c, 200); }, nosso && s.voz ? 900 : 0); }); }); }, JANELA_MS + 300);
    }
    private static String curto(String s) { return s == null ? "" : s.length() > 140 ? s.substring(0, 140) + "…" : s; }
    private static void pergunta(final Context c, final String diz, final boolean sn, final int tent, final Ouviu r) { final int ro = ++rodada; perguntando = true; Escuta.pausa(); Ouvindo.esconde(); Voz.responde(c, diz); final long t0 = System.currentTimeMillis(); Olhos.tela().postDelayed(new Runnable() { @Override public void run() { if (ro != rodada) return; long d = System.currentTimeMillis() - t0; if (d < 25_000L && (Voz.falando() || d < 700 || !Voz.pronta() && d < 4000)) { Olhos.tela().postDelayed(this, 80); return; } Olhos.tela().postDelayed(() -> { if (ro != rodada) return; perguntando = false; fala(c, r, sn, tent); }, 200); /* o finzinho da própria voz não entra na resposta */ } }, 300); }
    static void fala(final Context c) { if (AudioZap.chega()) return; if (perguntando) { Olhos.tela().post(() -> { para(c); Escolha.tira(); Ouvindo.mostra(c, Ouvindo.NAO, "Cancelado"); }); return; } /* 5.285: toque no meio de uma pergunta = desiste */ fala(c, null, false, 0); }
    private static void fala(final Context c, final Ouviu r, final boolean sn, final int tent) { if (android.os.Looper.myLooper() != android.os.Looper.getMainLooper()) { Olhos.tela().post(() -> fala(c, r, sn, tent)); return; }
        Escuta.pausa(); Ouvindo.esconde();
        if (sr != null) { soltaSom(); fecha(); return; } // tocou de novo: desiste
        Leitor.corta(); if (tent == JANELA && Ouvido.temModelo() && permitido(c) && c instanceof AccessibilityService) { janelaNossa(c, r); return; }
        if (!permitido(c) || !(c instanceof AccessibilityService)) { tela(c, false); return; }
        if (tent == SOM && Leitor.pronto(c)) { ouveNosso(c); return; }
        if (!SpeechRecognizer.isRecognitionAvailable(c)) { tela(c, true); return; }
        final int eu = ++vez;
        try {
            /* 5.283: sempre o do Google; o de dentro do celular morria calado (31/12) */ sr = SpeechRecognizer.createSpeechRecognizer(c);
            if (tent == SOM && ditado != null) ditado.comeca();
            sr.setRecognitionListener(new RecognitionListener() {
                private boolean feito; private List<String> parcial = new ArrayList<>();
                private void vai(int k, List<String> l) { if (feito || eu != vez) return; feito = true; fecha(); if (tent == SOM) { fimSom(c, l); return; } if (r == null && k == NADA && tent < 2 && soChamou(l)) { fala(c, null, false, tent + 1); return; } if (r != null && (primeira(l).isEmpty() || sn && sim(l) == 0)) semResposta(c, r, sn, tent); else if (r != null) r.com(l); else executa(c, k, l); Escuta.volta(c, 200); }
                private void resultado(Bundle b, boolean fim) { ArrayList<String> l = b == null ? null : b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION); if (l != null && !l.isEmpty()) { ArrayList<String> x = new ArrayList<>(); for (String v : l) { String d = Escuta.depois(v); x.add(d == null || d.isEmpty() ? v : d); } l = x; if (!primeira(l).isEmpty()) parcial = l; } if (tent != JANELA && l != null && !primeira(l).isEmpty() && eu == vez && !feito && entende(l) != SOCORRO) mostra(c, (r != null ? "🎤  Responde: " : "🎤  ") + primeira(l)); if (sn && !fim && l != null) { int q = sim(l); if (q < 0) { vai(NADA, l); return; } if (q > 0 && tent != JANELA) Olhos.tela().postDelayed(() -> vai(NADA, parcial), 500); } int k = r != null ? NADA : entende(l); if (fim || jaPode(k, parcial)) vai(k, parcial); }
                @Override public void onReadyForSpeech(Bundle p) { if (eu == vez) { if (tent == JANELA) { mostra(c, "Mandando: " + curto(naEtiqueta) + "\n🎤  diz NÃO para parar"); Olhos.tela().postDelayed(() -> { if (eu == vez && !feito) vai(NADA, new ArrayList<>()); }, JANELA_MS); return; } mostra(c, r != null ? "🎤  Responde" : "🎤  Fala agora"); vibra(c); } }
                @Override public void onPartialResults(Bundle b) { resultado(b, false); }
                @Override public void onResults(Bundle b) { resultado(b, true); }
                @Override public void onError(int e) { if (feito || eu != vez) return; Trail.log(c.getFilesDir(), "voz", "erro " + e + " do reconhecimento"); 
                    if (e == SpeechRecognizer.ERROR_NO_MATCH || e == SpeechRecognizer.ERROR_SPEECH_TIMEOUT) { vai(NADA, parcial); return; }
                    if ((e == SpeechRecognizer.ERROR_RECOGNIZER_BUSY || e == SpeechRecognizer.ERROR_CLIENT || e == 11) && System.currentTimeMillis() - repetiu > 5000) { repetiu = System.currentTimeMillis(); feito = true; fecha(); Olhos.tela().postDelayed(() -> fala(c, r, sn, tent), 250); return; } // 5.275 (07:37:26, erro 11): o Android derrubou o reconhecimento, abre de novo
                    if (tent == SOM) { vai(NADA, parcial); return; } // sem internet ou ocupado: a gravação continua valendo
                    feito = true; fecha(); if (e == SpeechRecognizer.ERROR_NETWORK || e == SpeechRecognizer.ERROR_NETWORK_TIMEOUT) { Voz.say(c, "Sem internet para ouvir", true); Escuta.volta(c, 5000); return; }
                    if (r != null) { Voz.say(c, "Não consegui ouvir. Não enviei", true); Escuta.volta(c, 3000); return; }
                    tela(c, true); } // o Android não deixou ouvir por trás: abre a caixa de voz do Google
                @Override public void onBeginningOfSpeech() { } @Override public void onRmsChanged(float v) { } @Override public void onBufferReceived(byte[] b) { } @Override public void onEndOfSpeech() { } @Override public void onEvent(int t, Bundle b) { }
            });
            sr.startListening(pedido().putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true).putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, c.getPackageName())); mostra(c, "🎤  Abrindo…");
            Olhos.tela().postDelayed(() -> { if (eu == vez && sr != null) { fecha(); if (tent == SOM) { fimSom(c, null); return; } if (r != null) semResposta(c, r, sn, tent); else Voz.say(c, "Não entendi", true); Escuta.volta(c, 2000); } }, tent == SOM ? 60_000 : tent == JANELA ? 5000 : r != null ? 15_000 : 12_000);
        } catch (Throwable t) { fecha(); if (tent == SOM) { fimSom(c, null); return; } tela(c, true); }
    }
    static Intent pedido() { return new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM).putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR").putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5).putExtra(RecognizerIntent.EXTRA_PROMPT, "Cortar internet • Religar internet • Fase 1, 2 ou 3"); }
    private static void fecha() { vez++; SpeechRecognizer s = sr; sr = null; if (s != null) { try { s.cancel(); } catch (Throwable ignored) { } try { s.destroy(); } catch (Throwable ignored) { } } View v = aviso; aviso = null; if (v != null && wm != null) try { wm.removeViewImmediate(v); } catch (Throwable ignored) { } }
    static void tela(Context c, boolean google) { try { c.startActivity(new Intent().setClassName(c, "br.com.corridacerta.ComandoTela").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).putExtra("google", google)); } catch (Throwable t) { try { Trail.log(c.getFilesDir(), "voz", "não abriu a tela de voz: " + t); } catch (Throwable ignored) { } } }
    static void vibra(Context c) { try { ((android.os.Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE)).vibrate(android.os.VibrationEffect.createOneShot(60, 160)); } catch (Throwable ignored) { } }
    private static String ajuda(String s) { return s.startsWith("Mandando") ? "" : s.contains("Responde") ? "\nenviar • cancelar" : "\ncortar internet • religar internet\nfase 1 • fase 2 • fase 3\nligar 99 • desligar Uber • ir para...\nmensagem para... • escreve... • áudio para... • abrir (qualquer app)"; }
    private static void mostra(final Context c, String s) {
        try {
            if (aviso instanceof TextView) { ((TextView) aviso).setText(s + ajuda(s)); return; }
            float d = c.getResources().getDisplayMetrics().density; TextView t = new TextView(c); t.setText(s + ajuda(s)); t.setTextColor(0xFFF1F5F9); t.setTextSize(17); t.setGravity(Gravity.CENTER); t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            t.setPadding((int) (22 * d), (int) (14 * d), (int) (22 * d), (int) (14 * d)); GradientDrawable g = new GradientDrawable(); g.setColor(0xF50E1829); g.setCornerRadius(20 * d); g.setStroke((int) (2 * d), 0xFFFACC15); t.setBackground(g); t.setOnClickListener(v -> { para(c); Escolha.tira(); Ouvindo.mostra(c, Ouvindo.NAO, "Cancelado"); });
            WindowManager.LayoutParams lp = new WindowManager.LayoutParams(-2, -2, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSLUCENT); lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL; lp.y = (int) (70 * d);
            wm = (WindowManager) c.getSystemService(Context.WINDOW_SERVICE); wm.addView(t, lp); aviso = t;
        } catch (Throwable ignored) { }
    }
}
