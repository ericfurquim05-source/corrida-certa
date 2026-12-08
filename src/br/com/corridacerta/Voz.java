package br.com.corridacerta;

import android.content.Context;
import android.media.AudioManager;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import java.util.Locale;

/** 5.104 (Eric, 04/12 21:38): o celular fica no silencioso. O app fala o que fez ("Corrida aceita na 99, onze reais")
 *  e pede para olhar quando deixa a oferta para ele analisar. Sobe o volume de mídia até 40% se estiver mais baixo. */
public final class Voz {
    private Voz() { }
    public static final String PREF_ON = "voz_on";
    private static TextToSpeech tts; private static boolean ready; private static String pending;
    private static long lastAt; private static String lastText = "";

    public static void say(Context c, String text) {
        try {
            if (c == null) c = CopilotService.instance; if (c == null || text == null) return;
            if (!Store.prefs(c).getBoolean(PREF_ON, true)) return;
            long now = System.currentTimeMillis();
            if (text.equals(lastText) && now - lastAt < 8000) return; // não repete a mesma frase
            lastText = text; lastAt = now;
            volume(c);
            final Context app = c.getApplicationContext() != null ? c.getApplicationContext() : c;
            if (tts == null) {
                pending = text;
                tts = new TextToSpeech(app, st -> {
                    ready = st == TextToSpeech.SUCCESS;
                    if (ready) { try { tts.setLanguage(new Locale("pt", "BR")); } catch (Throwable ignored) { } if (pending != null) { speak(pending); pending = null; } }
                });
                return;
            }
            if (ready) speak(text); else pending = text;
        } catch (Throwable ignored) { }
    }

    private static void speak(String t) {
        Bundle b = new Bundle(); b.putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC);
        tts.speak(t, TextToSpeech.QUEUE_FLUSH, b, "cc" + System.nanoTime());
    }

    /** Volume de mídia no mínimo em 40%. */
    static void volume(Context c) {
        try {
            AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE); if (am == null) return;
            int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC), want = target(max), cur = am.getStreamVolume(AudioManager.STREAM_MUSIC);
            if (cur < want) am.setStreamVolume(AudioManager.STREAM_MUSIC, want, 0);
        } catch (Throwable ignored) { }
    }
    /** Pura (testável): 40% do volume máximo, arredondado para cima. */
    public static int target(int max) { return (int) Math.ceil(max * 0.4); }

    /** "R$11,42" falado como "onze reais e quarenta e dois" fica a cargo do TTS; aqui só "11 reais e 42". */
    /** 5.135 (Eric, 07/12 21:01: "só falar: corrida R$17 a 1,80 pra tal lugar"): o mesmo formato para aceite e pedido, no Rota e na 99.
     *  Ex.: "Corrida do Rota, 15 reais e 61, a 2 e 12 o km, pra Olarias". Pura (testável). */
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
