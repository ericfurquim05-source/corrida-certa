package br.com.corridacerta;

import android.content.Context;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** 5.285 (Eric, 01/01 07:51: "não tá conseguindo enviar mensagem; tem que funcionar"). No diagnóstico o Google não ouviu 5 das 8 respostas: quando outro app segura o microfone no modo privado, o Android entrega silêncio para o Google,
 *  mas não para um serviço de acessibilidade com a fonte VOICE_RECOGNITION. Então o app grava a resposta junto: se o Google não ouviu, ele recebe esta gravação; se nem assim, a mensagem vai como áudio.
 *  O som fica na memória (e o áudio da mensagem num arquivo temporário, apagado em 1 hora). */
public final class Ditado implements Leitor.Fonte {
    static final class Som { short[] pcm = new short[0]; boolean voz; File ogg; int segundos() { return Math.max(1, pcm.length / Ouvido.HZ); } void apaga() { if (ogg != null) ogg.delete(); ogg = null; } }
    interface Fim { void com(Som s); }
    private final Context c; final boolean msg; private volatile boolean para, joga, parou; private final List<short[]> l = new ArrayList<>(); private Thread t; private final Som som = new Som();
    Ditado(Context c, boolean msg) { this.c = c; this.msg = msg; }
    /** Pura, em passos de 100 ms: terminou? Falou e calou 1,5 s (1 s num nome); ou não falou nada em 7 s; ou chegou no teto. */
    public static boolean acabou(int falou, int calado, int total, boolean msg) { return falou >= 3 ? calado >= (msg ? 15 : 10) || total >= (msg ? 900 : 120) : total >= 70; }
    void comeca() { if (t != null) return; t = new Thread(() -> { try { roda(); } catch (Throwable e) { Trail.log(c.getFilesDir(), "voz", "gravação da resposta: " + e); } finally { synchronized (l) { parou = true; l.notifyAll(); } } }, "ditado"); t.setDaemon(true); t.start(); }
    private void roda() throws Exception {
        int min = AudioRecord.getMinBufferSize(Ouvido.HZ, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT); AudioRecord a = new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, Ouvido.HZ, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, Math.max(min, Ouvido.HZ * 2)); MediaRecorder r = null; File f = null; int falou = 0, pico = 0; final Ouvido.Nivel n = new Ouvido.Nivel(Ouvido.chao()); /* já sabe o barulho do carro: antes, quem respondia ligeiro virava "barulho" */
        try { if (a.getState() != AudioRecord.STATE_INITIALIZED) return; a.startRecording(); if (msg) try { f = AudioZap.arquivo(c); r = AudioZap.gravador(c, f); r.start(); } catch (Throwable e) { Trail.log(c.getFilesDir(), "voz", "áudio da mensagem: " + e); if (r != null) r.release(); r = null; }
            short[] b = new short[Ouvido.QUADRO]; int calado = 0, total = 0, ruins = 0; while (!para) { int k = a.read(b, 0, b.length); if (k <= 0) { if (++ruins > 20) break; Thread.sleep(40); continue; } synchronized (l) { l.add(Arrays.copyOf(b, k)); l.notifyAll(); } int nivel = Ouvido.rms(b, k); pico = Math.max(pico, nivel); boolean v = n.passo(nivel); total++; if (v) { falou++; calado = 0; } else calado++; if (acabou(falou, calado, total, msg)) break; }
        } finally { try { a.stop(); } catch (Throwable ignored) { } a.release(); boolean ok = r != null; if (r != null) { try { r.stop(); } catch (Throwable e) { ok = false; } r.release(); }
            int q = 0; for (short[] x : l) q += x.length; short[] p = new short[q]; q = 0; for (short[] x : l) { System.arraycopy(x, 0, p, q, x.length); q += x.length; } som.pcm = p; som.voz = falou >= 3; if (!joga) Trail.log(c.getFilesDir(), "voz", "resposta: " + falou / 10.0 + " s de voz em " + l.size() / 10.0 + " s • altura " + pico + " • barulho " + n.chao()); som.ogg = ok ? f : null; if (joga || !ok || falou < 8 /* barulhinho não vira áudio para ninguém */) { if (f != null) f.delete(); som.ogg = null; } }
    }
    @Override public short[] pedaco(int i) throws InterruptedException { synchronized (l) { while (i >= l.size() && !parou && !joga) l.wait(500); return joga || i >= l.size() ? null : l.get(i); } }
    /** Chega de gravar; o que tem vale. */ void chega() { para = true; }
    /** O Google já entendeu: esta gravação não serve mais. */ void larga() { joga = para = true; }
    /** Espera ele terminar de falar e entrega (na linha da tela). */
    void espera(final Fim f) { new Thread(() -> { try { if (t != null) t.join(95_000); } catch (Throwable ignored) { } Olhos.tela().post(() -> f.com(som)); }, "ditado-fim").start(); }
}
