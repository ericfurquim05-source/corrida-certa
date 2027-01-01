package br.com.corridacerta;

import android.content.Context;
import android.media.MediaCodec;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import java.io.File;
import java.nio.ByteBuffer;

/** 5.286: transforma um pedaço do som que já está na memória em áudio do WhatsApp (ogg/opus), para mandar só a mensagem de dentro de "comando, mandar mensagem para Fulano, ...". */
final class Ogg {
    private Ogg() { }
    static File faz(Context c, short[] p, int de) {
        if (android.os.Build.VERSION.SDK_INT < 29 || de >= p.length) return null; File f = AudioZap.arquivo(c); MediaCodec k = null; MediaMuxer x = null; boolean abriu = false, ok = false; double g = Leitor.ganho(Leitor.pico(p));
        try {
            MediaFormat m = MediaFormat.createAudioFormat("audio/opus", Ouvido.HZ, 1); m.setInteger(MediaFormat.KEY_BIT_RATE, 24000); k = MediaCodec.createEncoderByType("audio/opus"); k.configure(m, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE); k.start(); x = new MediaMuxer(f.getPath(), 4 /* OGG */); MediaCodec.BufferInfo b = new MediaCodec.BufferInfo(); int i = de, tr = -1; boolean acabou = false; long t0 = System.currentTimeMillis();
            while (System.currentTimeMillis() - t0 < 10_000) {
                if (!acabou) { int q = k.dequeueInputBuffer(5000); if (q >= 0) { ByteBuffer o = k.getInputBuffer(q); o.clear(); o.order(java.nio.ByteOrder.LITTLE_ENDIAN); int n = Math.min(o.remaining() / 2, Math.min(960, p.length - i)); for (int j = 0; j < n; j++) o.putShort((short) Math.max(-32000, Math.min(32000, p[i + j] * g))); acabou = i + n >= p.length; k.queueInputBuffer(q, 0, n * 2, (i - de) * 1_000_000L / Ouvido.HZ, acabou ? MediaCodec.BUFFER_FLAG_END_OF_STREAM : 0); i += n; } }
                int s = k.dequeueOutputBuffer(b, 5000); if (s == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) { tr = x.addTrack(k.getOutputFormat()); x.start(); abriu = true; } else if (s >= 0) { if (abriu && b.size > 0 && (b.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) x.writeSampleData(tr, k.getOutputBuffer(s), b); k.releaseOutputBuffer(s, false); if ((b.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) { ok = abriu; break; } }
            }
        } catch (Throwable e) { Trail.log(c.getFilesDir(), "voz", "áudio da frase: " + e); ok = false; }
        finally { if (k != null) { try { k.stop(); } catch (Throwable ignored) { } k.release(); } if (x != null) { if (abriu) try { x.stop(); } catch (Throwable e) { ok = false; } x.release(); } }
        if (!ok || f.length() < 400) { f.delete(); return null; } return f;
    }
}
