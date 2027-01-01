package br.com.corridacerta;

import android.content.Context;
import android.media.AudioManager;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import java.util.Locale;

/** 5.104 (Eric, 04/12 21:38): o celular fica no silencioso. O app fala o que fez ("Corrida aceita na 99, onze reais")
 *  e pede para olhar quando deixa a oferta para ele analisar.
 *  5.190 (Eric, 11/12 11:46): sobe o volume de mídia até 20% só para falar e depois volta para onde estava (0), para o toque das ofertas não ficar alto. */
public final class Voz {
    private Voz() { }
    public static final String PREF_ON = "voz_on";
    private static TextToSpeech tts; private static boolean ready; private static String pending;
    private static long lastAt; private static String lastText = "";

    public static void say(Context c, String text) { say(c, text, false); }
    /** always: fala mesmo com a voz desligada nos Ajustes (aviso do corridão do Uber). */
    public static void say(Context c, String text, boolean always) { say(c, text, always, false); }
    /** 5.245: alerta de perigo: volume de pelo menos 60% (os outros avisos: 20%) e sempre fala, mesmo se a frase acabou de ser dita para outra oferta. */
    public static void perigo(Context c, String text) { say(c, naoVai(text), true, true); }
    /** 5.259 (Eric, 28/12 23:01: "não posso ficar na dúvida. Se tu falar que é ruim, tudo certo"): a primeira coisa que ele ouve é a decisão. Pura. */
    public static String naoVai(String t) { java.util.regex.Matcher m = java.util.regex.Pattern.compile("^Alerta( no [^:]{1,10})?: (.*)$").matcher(t == null ? "" : t); if (!m.find()) return t; String app = m.group(1) == null ? "" : m.group(1) + ","; boolean sei = !m.group(2).replaceAll("(?:destino|busca|endereço) " + LocalPoa.NAO + "(?: e )?", "").trim().isEmpty(); return "Não vai" + app + (app.isEmpty() ? "! " : " ") + (sei ? "Lugar ruim: " : "Na dúvida, não: ") + m.group(2); }
    /** 5.280 (Eric, 31/12 10:25: "ele tem que falar mais alto"): era 20% do volume; agora 50%, ajustável. */ public static final String PREF_ALTURA = "voz_altura", PREF_ALTURA_ON = "voz_altura_on"; public static final int ALTURA = 50; static double parte(Context c) { try { return Math.max(10, Math.min(100, Store.prefs(c).getInt(PREF_ALTURA, ALTURA))) / 100.0; } catch (Throwable t) { return 0.5; } }
    private static long criadaAt; static volatile String estado = "ainda não usada";
    /** Pura: a voz do Android morreu ou nunca ficou pronta? Então cria outra (antes ficava muda até reiniciar o celular). */
    public static boolean refazer(boolean existe, boolean pronta, long desdeCriada) { return existe && !pronta && desdeCriada > 8000; }
    private static void solta() { try { if (tts != null) tts.shutdown(); } catch (Throwable ignored) { } tts = null; ready = false; }
    private static void say(Context c, String text, boolean always, boolean alto) {
        try {
            if (c == null) c = CopilotService.instance; if (c == null || text == null) return;
            if (!always && !Store.prefs(c).getBoolean(PREF_ON, true)) return;
            long now = System.currentTimeMillis();
            if (!alto && text.equals(lastText) && now - lastAt < 8000) return; // não repete a mesma frase
            lastText = text; lastAt = now;
            { double v = parte(c); volume(c, alto ? Math.max(0.6, v) : v); }
            final Context app = c.getApplicationContext() != null ? c.getApplicationContext() : c;
            if (refazer(tts != null, ready, now - criadaAt)) { estado = "não respondeu: refeita"; solta(); }
            if (tts == null) {
                pending = text; cria(app); return;
            }
            if (!ready) { pending = text; return; }
            if (!speak(text)) { estado = "caiu: refeita"; solta(); say(c, text, always, true); } // 5.245
        } catch (Throwable ignored) { }
    }
    /** 5.275: liga a voz quando o app começa, não na primeira frase. */
    static void aquece(Context c) { try { if (tts == null) cria(c.getApplicationContext() != null ? c.getApplicationContext() : c); } catch (Throwable ignored) { } }
    /** Resposta a um comando: fala mesmo se acabou de dizer a mesma frase. */
    static void responde(Context c, String t) { lastText = ""; say(c, t, true); }
    static boolean pronta() { return tts != null && ready; } static volatile long atraso = -1; private static volatile long pediu;
    private static void localBr() { try { android.speech.tts.Voice v = tts.getVoice(); if (v == null || !v.isNetworkConnectionRequired()) return; for (android.speech.tts.Voice x : tts.getVoices()) if (!x.isNetworkConnectionRequired() && x.getLocale().getLanguage().equals("pt") && "BR".equals(x.getLocale().getCountry()) && !x.getFeatures().contains("notInstalled")) { tts.setVoice(x); return; } } catch (Throwable ignored) { } }
    private static void cria(final Context app) {
                criadaAt = System.currentTimeMillis();
                tts = new TextToSpeech(app, st -> {
                    ready = st == TextToSpeech.SUCCESS;
                    estado = ready ? "pronta" : "falhou ao abrir (" + st + ")"; if (!ready) criadaAt = 0;
                    if (ready) { try { tts.setLanguage(new Locale("pt", "BR")); localBr(); tts.setSpeechRate(1.15f); /* 5.273: mais ligeiro */ } catch (Throwable ignored) { } listen(app); if (pending != null) { speak(pending); pending = null; } }
                });
    }

    private static boolean speak(String t) {
        Bundle b = new Bundle(); b.putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC);
        pediu = System.currentTimeMillis(); return tts.speak(t, TextToSpeech.QUEUE_FLUSH, b, "cc" + System.nanoTime()) == TextToSpeech.SUCCESS;
    }

    /** 5.273 */ static boolean falando() { try { return tts != null && ready && tts.isSpeaking(); } catch (Throwable t) { return false; } }

    /** 5.190: volume que estava antes da fala (-1 = não mexeu) e o que o app pôs. */
    private static volatile int restoreTo = -1, setTo = -1; private static volatile long restoreGen;
    private static android.os.Handler h;
    private static android.os.Handler handler() { if (h == null) h = Olhos.maos(); return h; }
    /** 5.270 (Eric, 30/12 07:16: "sempre que tu falar, volta pro volume 0... esse barulho do 99 o dia todo, eu odeio"): depois de qualquer fala o volume de mídia vai para 0, não importa quanto estava. */
    public static final String PREF_ZERO = "voz_zera_5270", SUBIU = "voz_subiu"; public static boolean zera(Context c) { try { return Store.prefs(c).getBoolean(PREF_ZERO, true); } catch (Throwable t) { return true; } }
    /** O app foi fechado no meio de uma fala e o volume ficou alto: ao voltar, põe em 0. */
    static void confere(Context c) { try { if (Store.prefs(c).getBoolean(SUBIU, false)) { setTo = -1; restoreTo = 0; restore(c); } } catch (Throwable ignored) { } }
    /** Pura: para quanto volta depois de falar. */
    public static int volta(boolean zera, int antes) { return zera ? 0 : antes; }
    /** Volume de mídia no mínimo em 20% enquanto fala. */
    static void volume(Context c, double parte) {
        try {
            AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE); if (am == null) return;
            int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC), want = (int) Math.ceil(max * parte - 1e-9), cur = am.getStreamVolume(AudioManager.STREAM_MUSIC);
            restoreGen++; final boolean z = zera(c); if (z) { if (restoreTo < 0) restoreTo = 0; setTo = Math.max(cur, want); Store.prefs(c).edit().putBoolean(SUBIU, true).apply(); }
            if (cur < want) { if (restoreTo < 0) restoreTo = cur; setTo = want; am.setStreamVolume(AudioManager.STREAM_MUSIC, want, 0); }
            final Context app = c.getApplicationContext() != null ? c.getApplicationContext() : c; final long g = restoreGen;
            handler().postDelayed(() -> { if (g == restoreGen) restore(app); }, 12_000L); // se o fim da fala não avisar
        } catch (Throwable ignored) { }
    }
    /** Volta o volume de antes (se o motorista não mexeu no meio). */
    static void restore(Context c) {
        try {
            int back = restoreTo; if (back < 0) return; restoreTo = -1;
            AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE); if (am == null) return;
            final boolean z = zera(c); if (!z && keep(am.getStreamVolume(AudioManager.STREAM_MUSIC), setTo)) return;
            am.setStreamVolume(AudioManager.STREAM_MUSIC, volta(z, back), 0); if (z) Store.prefs(c).edit().putBoolean(SUBIU, false).apply();
        } catch (Throwable ignored) { }
    }
    /** Pura (testável): o motorista mudou o volume durante a fala? Então não mexe. */
    public static boolean keep(int now, int setTo) { return setTo >= 0 && now != setTo; }
    private static volatile Runnable doArquivo; private static boolean arq(String id) { if (id == null || !id.startsWith("arq")) return false; Runnable r = doArquivo; doArquivo = null; if (r != null) Olhos.tela().post(r); return true; }
    /** 5.286: grava a frase num arquivo, sem som. Pronto ou não em 8 s, chama. */
    static void arquivo(Context c, String t, java.io.File f, final Runnable pronto) { doArquivo = pronto; boolean ok = false; try { f.delete(); ok = tts != null && ready && tts.synthesizeToFile(t, new Bundle(), f, "arq" + System.nanoTime()) == TextToSpeech.SUCCESS; } catch (Throwable ignored) { } Olhos.tela().postDelayed(() -> { if (doArquivo == pronto) { doArquivo = null; pronto.run(); } }, ok ? 8000 : 10); }
    private static void listen(final Context app) {
        try {
            tts.setOnUtteranceProgressListener(new android.speech.tts.UtteranceProgressListener() {
                @Override public void onStart(String id) { atraso = System.currentTimeMillis() - pediu; }
                @Override public void onDone(String id) { if (arq(id)) return; later(app); }
                @Override public void onError(String id) { if (arq(id)) return; later(app); }
            });
        } catch (Throwable ignored) { }
    }
    private static void later(final Context app) { final long g = restoreGen; handler().postDelayed(() -> { try { if (g == restoreGen && (tts == null || !tts.isSpeaking())) restore(app); } catch (Throwable ignored) { } }, 600); }
    /** Pura (testável): 20% do volume máximo, arredondado para cima. */
    public static int target(int max) { return (int) Math.ceil(max * 0.2); }

    /** "R$11,42" falado como "onze reais e quarenta e dois" fica a cargo do TTS; aqui só "11 reais e 42". */
    /** 5.135 (Eric, 07/12 21:01: "só falar: corrida R$17 a 1,80 pra tal lugar"): o mesmo formato para aceite e pedido, no Rota e na 99.
     *  Ex.: "Corrida do Rota, 15 reais e 61, a 2 e 12 o km, pra Olarias". Pura (testável). */
    /** 5.270 (Eric, 30/12 07:16: "só precisa falar: aceitei uma corrida no 99, não precisa ser tão detalhado"). Pura. */
    public static String aceitei(String app) { return "Aceitei uma corrida " + ("99".equals(app) ? "no noventa e nove" : "Uber".equals(app) ? "no Uber" : "no Rota"); }
    public static String corrida(String app, long cents, long rateCents, String dest) {
        StringBuilder b = new StringBuilder("Corrida"); if (app != null && !app.isEmpty()) b.append(' ').append(app);
        b.append(", ").append(reais(cents));
        if (rateCents > 0) b.append(", a ").append(rate(rateCents)).append(" o km");
        if (dest != null && !dest.trim().isEmpty()) b.append(", pra ").append(dest.trim());
        return b.toString();
    }
    /** 5.136: na regra por tempo: "Corrida da 99, 17 reais, 15 minutos, pra Florestal". Pura (testável). */
    public static String corridaTempo(String app, long cents, double minutes, String dest) {
        StringBuilder b = new StringBuilder("Corrida"); if (app != null && !app.isEmpty()) b.append(' ').append(app);
        b.append(", ").append(reais(cents));
        long m = Math.round(minutes); if (m > 0) b.append(", ").append(m).append(m == 1 ? " minuto" : " minutos");
        if (dest != null && !dest.trim().isEmpty()) b.append(", pra ").append(dest.trim());
        return b.toString();
    }
    /** "2 e 12" (R$2,12/km); "2 reais" quando é redondo. */
    public static String rate(long cents) { long r = cents / 100, c = cents % 100; return c == 0 ? r + (r == 1 ? " real" : " reais") : r + " e " + (c < 10 ? "0" + c : String.valueOf(c)); }
    public static String reais(long cents) { long r = cents / 100, c = cents % 100; return r + (r == 1 ? " real" : " reais") + (c > 0 ? " e " + c : ""); }
}
