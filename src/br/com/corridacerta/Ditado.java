package br.com.corridacerta;

import android.content.Context;
import android.content.Intent;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** 5.285 (Eric, 01/01 07:51: "não tá conseguindo enviar mensagem; tem que funcionar"). No diagnóstico o Google não ouviu 5 das 8 respostas: quando outro app segura o microfone no modo privado, o Android entrega silêncio para o Google,
 *  mas não para um serviço de acessibilidade com a fonte VOICE_RECOGNITION. Então o app grava a resposta junto: se o Google não ouviu, ele recebe esta gravação; se nem assim, a mensagem vai como áudio.
 *  O som fica na memória (e o áudio da mensagem num arquivo temporário, apagado em 1 hora). */
public final class Ditado {
    static final class Som { short[] pcm = new short[0]; boolean voz; File ogg; int segundos() { return Math.max(1, pcm.length / Ouvido.HZ); } void apaga() { if (ogg != null) ogg.delete(); ogg = null; } }
    interface Fim { void com(Som s); } interface Texto { void com(List<String> l); }
    private final Context c; final boolean msg; private volatile boolean para, joga; private Thread t; private final Som som = new Som();
    Ditado(Context c, boolean msg) { this.c = c; this.msg = msg; }
    /** Pura, em passos de 100 ms: terminou? Falou e calou 1,5 s; ou não falou nada em 7 s; ou chegou no teto. */
    public static boolean acabou(int falou, int calado, int total, boolean msg) { return falou >= 3 ? calado >= 15 || total >= (msg ? 900 : 120) : total >= 70; }
    void comeca() { if (t != null) return; t = new Thread(() -> { try { roda(); } catch (Throwable e) { Trail.log(c.getFilesDir(), "voz", "gravação da resposta: " + e); } }, "ditado"); t.setDaemon(true); t.start(); }
    private void roda() throws Exception {
        int min = AudioRecord.getMinBufferSize(Ouvido.HZ, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT); AudioRecord a = new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, Ouvido.HZ, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, Math.max(min, Ouvido.HZ * 2)); MediaRecorder r = null; File f = null; ArrayList<short[]> l = new ArrayList<>(); int falou = 0;
        try { if (a.getState() != AudioRecord.STATE_INITIALIZED) return; a.startRecording(); if (msg) try { f = AudioZap.arquivo(c); r = AudioZap.gravador(c, f); r.start(); } catch (Throwable e) { Trail.log(c.getFilesDir(), "voz", "áudio da mensagem: " + e); if (r != null) r.release(); r = null; }
            Ouvido.Nivel n = new Ouvido.Nivel(); short[] b = new short[Ouvido.QUADRO]; int calado = 0, total = 0, ruins = 0; while (!para) { int k = a.read(b, 0, b.length); if (k <= 0) { if (++ruins > 20) break; Thread.sleep(40); continue; } l.add(Arrays.copyOf(b, k)); boolean v = n.passo(Ouvido.rms(b, k)); total++; if (v) { falou++; calado = 0; } else calado++; if (acabou(falou, calado, total, msg)) break; }
        } finally { try { a.stop(); } catch (Throwable ignored) { } a.release(); boolean ok = r != null; if (r != null) { try { r.stop(); } catch (Throwable e) { ok = false; } r.release(); }
            int q = 0; for (short[] x : l) q += x.length; short[] p = new short[q]; q = 0; for (short[] x : l) { System.arraycopy(x, 0, p, q, x.length); q += x.length; } som.pcm = p; som.voz = falou >= 3; som.ogg = ok ? f : null; if (joga || !ok || falou < 8 /* barulhinho não vira áudio para ninguém */) { if (f != null) f.delete(); som.ogg = null; } }
    }
    /** Chega de gravar; o que tem vale. */ void chega() { para = true; }
    /** O Google já entendeu: esta gravação não serve mais. */ void larga() { joga = para = true; }
    /** Espera ele terminar de falar e entrega (na linha da tela). */
    void espera(final Fim f) { new Thread(() -> { try { if (t != null) t.join(95_000); } catch (Throwable ignored) { } Olhos.tela().post(() -> f.com(som)); }, "ditado-fim").start(); }

    // ---------- o Google lendo a gravação ----------
    static final String PREF_CANO = "ditado_cano_5285"; /** 1 = já funcionou neste celular; negativo = quantas vezes falhou. */ static int cano(Context c) { return Store.prefs(c).getInt(PREF_CANO, 0); }
    /** Pura: ainda vale a pena testar? */ public static boolean tenta(int cano) { return cano <= 0 && cano > -3; }
    static boolean falta(Context c) { return android.os.Build.VERSION.SDK_INT >= 33 && tenta(cano(c)); }
    /** Pura: a leitura da gravação bate com o que ele disse? Metade das palavras. Se o Google ignorar a gravação e abrir o microfone, não bate. */
    public static boolean parecido(String leu, String disse) { String a = " " + Zap.chave(leu) + " "; String[] p = Zap.chave(disse).split(" "); int n = 0; for (String x : p) if (!x.isEmpty() && a.contains(" " + x + " ")) n++; return n > 0 && n * 2 >= p.length; }
    private static volatile Runnable corta; /** Ele pediu outra coisa: larga o teste. */ static void corta() { Runnable r = corta; corta = null; if (r != null) Olhos.tela().post(r); }
    /** Com o app parado, confere se o Google deste celular lê gravação: dá a mesma fala que ele já entendeu ao vivo. No máximo 3 vezes. */
    static void aprende(Context c, Som s, String disse) { aprende(c, s, disse, 0); }
    private static void aprende(final Context c, final Som s, final String disse, final int n) { if (n > 12 || s.pcm.length == 0) return; Olhos.tela().postDelayed(() -> { if (!falta(c)) return; if (Comando.ocupado() || Voz.falando()) { aprende(c, s, disse, n + 1); return; } google(c, s, disse, l -> { }); }, 5000); }
    /** disse = null quando é para valer. */
    static void google(final Context c, final Som s, final String disse, final Texto f) {
        if (android.os.Build.VERSION.SDK_INT < 33 || s.pcm.length == 0) { f.com(new ArrayList<>()); return; } if (android.os.Looper.myLooper() != android.os.Looper.getMainLooper()) { Olhos.tela().post(() -> google(c, s, disse, f)); return; }
        try {
            final ParcelFileDescriptor[] p = ParcelFileDescriptor.createPipe(); final SpeechRecognizer sr = SpeechRecognizer.createSpeechRecognizer(c); final boolean[] foi = {false}; final List<String>[] parte = new List[]{new ArrayList<String>()}; final long t0 = System.currentTimeMillis();
            final java.util.function.BiConsumer<List<String>, String> fim = (l, como) -> { if (foi[0]) return; foi[0] = true; corta = null; try { sr.cancel(); sr.destroy(); } catch (Throwable ignored) { } try { p[0].close(); } catch (Throwable ignored) { } boolean ok = !Comando.primeira(l).isEmpty() && (disse == null || parecido(Comando.primeira(l), disse)); if (disse != null && !"interrompido".equals(como)) Store.prefs(c).edit().putInt(PREF_CANO, ok ? 1 : cano(c) - 1).apply(); Trail.log(c.getFilesDir(), "voz", (disse == null ? "Google leu a gravação: " : "teste, Google lê gravação: ") + (ok ? "sim" : "não (" + como + ")") + " • " + (System.currentTimeMillis() - t0) + " ms"); f.com(ok ? l : new ArrayList<>()); };
            if (disse != null) corta = () -> fim.accept(new ArrayList<>(), "interrompido");
            sr.setRecognitionListener(new RecognitionListener() {
                private List<String> l(Bundle b) { ArrayList<String> x = b == null ? null : b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION); return x == null ? new ArrayList<>() : x; }
                @Override public void onPartialResults(Bundle b) { if (!Comando.primeira(l(b)).isEmpty()) parte[0] = l(b); } @Override public void onResults(Bundle b) { fim.accept(Comando.primeira(l(b)).isEmpty() ? parte[0] : l(b), "vazio"); } @Override public void onError(int e) { fim.accept(parte[0], "erro " + e); }
                @Override public void onReadyForSpeech(Bundle b) { } @Override public void onBeginningOfSpeech() { } @Override public void onRmsChanged(float v) { } @Override public void onBufferReceived(byte[] b) { } @Override public void onEndOfSpeech() { } @Override public void onEvent(int t, Bundle b) { } });
            sr.startListening(Comando.pedido().putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true).putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, c.getPackageName()).putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE, p[0]).putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_CHANNEL_COUNT, 1).putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_ENCODING, AudioFormat.ENCODING_PCM_16BIT).putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_SAMPLING_RATE, Ouvido.HZ));
            Thread w = new Thread(() -> { try (java.io.OutputStream o = new ParcelFileDescriptor.AutoCloseOutputStream(p[1])) { o.write(new byte[Ouvido.HZ * 2 / 4]); byte[] x = new byte[3200]; for (int i = 0; i < s.pcm.length; ) { int n = 0; for (; n < 1600 && i < s.pcm.length; n++, i++) { x[n * 2] = (byte) s.pcm[i]; x[n * 2 + 1] = (byte) (s.pcm[i] >> 8); } o.write(x, 0, n * 2); } o.write(new byte[Ouvido.HZ * 2]); } catch (Throwable ignored) { } }, "ditado-cano"); w.setDaemon(true); w.start();
            Olhos.tela().postDelayed(() -> fim.accept(parte[0], "não respondeu"), 6000 + s.pcm.length / (Ouvido.HZ / 1000) / 2);
        } catch (Throwable e) { Trail.log(c.getFilesDir(), "voz", "Google com a gravação: " + e); f.com(new ArrayList<>()); }
    }
}
