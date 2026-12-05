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
    public static String reais(long cents) { long r = cents / 100, c = cents % 100; return r + (r == 1 ? " real" : " reais") + (c > 0 ? " e " + c : ""); }
}
