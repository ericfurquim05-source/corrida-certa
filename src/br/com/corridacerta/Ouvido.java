package br.com.corridacerta;

import android.content.Context;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.os.ParcelFileDescriptor;
import java.util.ArrayDeque;
import java.util.Arrays;

/** 5.281 (Eric, 31/12 14:02: "fica tentando toda hora, e fica um barulhinho, muito chato"): a escuta do "comando" abria e fechava o reconhecimento de voz a cada 5 s (518 vezes numa manhã).
 *  Agora o microfone fica aberto quieto aqui dentro, e o reconhecimento só é chamado quando alguém fala, já com o comecinho da frase. O som passa pela memória e some: nada é gravado. Também não briga mais com a gravação da corrida. */
public final class Ouvido {
    private Ouvido() { }
    static final int HZ = 16000, QUADRO = 1600 /* 100 ms */, ANTES = 15; static final long CALA_MS = 900, TETO_MS = 20_000;
    /** Pura: tem voz agora? O barulho do carro é o chão; precisa passar dele em 2 dos últimos 3 pedacinhos. */
    public static final class Nivel {
        private final int[] h = new int[60]; private int n; private boolean a, b;
        public boolean passo(int rms) { h[n++ % h.length] = rms; int k = Math.min(n, h.length); int[] o = Arrays.copyOf(h, k); Arrays.sort(o); int chao = o[k / 5]; boolean v = n > 5 && rms > Math.max(chao * 3 / 2, chao + 120), r = v && (a || b) || a && b; b = a; a = v; return r; }
    }
    public static int rms(short[] q, int n) { double s = 0; for (int i = 0; i < n; i++) s += (double) q[i] * q[i]; return n == 0 ? 0 : (int) Math.sqrt(s / n); }

    /** Uma frase indo para o reconhecimento por um cano (pipe). */
    static final class Frase {
        final ParcelFileDescriptor le; private final java.util.concurrent.LinkedBlockingQueue<short[]> fila = new java.util.concurrent.LinkedBlockingQueue<>(80); private static final short[] FIM = new short[0]; long desde = System.currentTimeMillis(), vozEm = desde; int comVoz; volatile boolean entupiu, fechada; volatile long fechouEm, bytes;
        Frase() throws java.io.IOException { ParcelFileDescriptor[] p = ParcelFileDescriptor.createPipe(); le = p[0]; final ParcelFileDescriptor w = p[1]; Thread t = new Thread(() -> { try (java.io.OutputStream o = new ParcelFileDescriptor.AutoCloseOutputStream(w)) { while (true) { short[] q = fila.take(); if (q == FIM) break; byte[] x = new byte[q.length * 2]; for (int i = 0; i < q.length; i++) { x[i * 2] = (byte) q[i]; x[i * 2 + 1] = (byte) (q[i] >> 8); } o.write(x); bytes += x.length; } } catch (Throwable ignored) { } }, "ouvido-cano"); t.setDaemon(true); t.start(); }
        void poe(short[] q) { if (!fechada && !fila.offer(q)) entupiu = true; }
        void fecha() { if (fechada) return; fechada = true; fechouEm = System.currentTimeMillis(); if (!fila.offer(FIM)) { fila.clear(); fila.offer(FIM); } }
        void solta() { fecha(); try { le.close(); } catch (Throwable ignored) { } }
    }
    private static volatile int vez; private static volatile boolean ligado, surdo, ocupado; private static volatile Frase frase; private static volatile String estado = "parado"; private static volatile int frases; private static volatile long kb;
    static boolean ligado() { return ligado; } static void surdo(boolean s) { surdo = s; }
    /** O reconhecimento terminou esta frase. */ static void livre() { Frase f = frase; frase = null; if (f != null) { kb += f.bytes >> 10; f.solta(); } ocupado = false; }
    static void para() { vez++; ligado = false; livre(); }
    static synchronized void liga(final Context c) { surdo = false; if (ligado) return; livre(); ligado = true; final int eu = ++vez; Thread t = new Thread(() -> { try { roda(c, eu); } catch (Throwable e) { estado = "erro: " + e; } finally { if (eu == vez) ligado = false; } }, "ouvido"); t.setDaemon(true); t.start(); }
    private static void roda(final Context c, int eu) throws Exception {
        int min = AudioRecord.getMinBufferSize(HZ, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT); AudioRecord a = new AudioRecord(android.media.MediaRecorder.AudioSource.VOICE_RECOGNITION, HZ, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, Math.max(min, HZ * 2));
        try { if (a.getState() != AudioRecord.STATE_INITIALIZED) { estado = "o microfone não abriu"; Thread.sleep(3000); return; } a.startRecording(); estado = "ouvindo quieto"; short[] b = new short[QUADRO]; ArrayDeque<short[]> antes = new ArrayDeque<>(); Nivel n = new Nivel(); int ruins = 0;
            while (eu == vez) {
                int k = a.read(b, 0, QUADRO); if (k <= 0) { if (++ruins > 20) { estado = "o microfone parou"; return; } Thread.sleep(50); continue; } ruins = 0; long now = System.currentTimeMillis(); short[] q = Arrays.copyOf(b, k); boolean v = n.passo(rms(q, k)); if (surdo) { antes.clear(); continue; }
                Frase f = frase; if (f != null && !f.fechada) { f.poe(q); if (v) { f.vozEm = now; f.comVoz++; } if (now - f.vozEm > CALA_MS || now - f.desde > TETO_MS || f.entupiu) f.fecha(); continue; }
                antes.addLast(q); while (antes.size() > (ocupado ? ANTES * 3 : ANTES)) antes.removeFirst(); if (!v || ocupado) continue;
                final Frase g = new Frase(); ocupado = true; frases++; g.comVoz = 2; for (short[] x : antes) g.poe(x); antes.clear(); frase = g; Olhos.tela().post(() -> Escuta.frase(c, g));
            }
        } finally { try { a.stop(); } catch (Throwable ignored) { } a.release(); }
    }
    static org.json.JSONObject diag() throws org.json.JSONException { return new org.json.JSONObject().put("estado", estado).put("ligado", ligado).put("frases", frases).put("kb_lidos", kb); }
}
