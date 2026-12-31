package br.com.corridacerta;

import android.content.Context;
import br.com.corridacerta.core.Offer;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** 5.275 (diagnóstico de 31/12 07:48: "[travou] o app parou 5 s em Store.save"): a cada oferta o histórico inteiro (até 3.000) era regravado na linha da tela.
 *  Agora junta os pedidos e grava uma vez só, numa linha separada; a tela, a voz e o toque não esperam. */
public final class Grava {
    private Grava() { }
    static final long JUNTA_MS = 3000; private static final java.util.concurrent.atomic.AtomicBoolean MARCADO = new java.util.concurrent.atomic.AtomicBoolean(); private static volatile long demorou;
    public static void depois(Context ctx) {
        if (ctx == null) return; final Context c = ctx.getApplicationContext() == null ? ctx : ctx.getApplicationContext(); if (!MARCADO.compareAndSet(false, true)) return;
        try { Olhos.linha("grava").postDelayed(() -> { MARCADO.set(false); ja(c); }, JUNTA_MS); } catch (Throwable t) { MARCADO.set(false); Store.saveNow(c); }
    }
    private static void ja(Context c) {
        long t0 = System.currentTimeMillis();
        try { List<Offer> l; synchronized (Store.class) { l = new ArrayList<>(Store.history(c)); }
            File t = new File(c.getFilesDir(), "historico.json.tmp"); StringBuilder b = new StringBuilder("["); boolean um = true; for (Offer o : l) { if (!um) b.append(','); um = false; b.append(Store.toJson(o)); } b.append(']');
            try (FileOutputStream f = new FileOutputStream(t)) { f.write(b.toString().getBytes(StandardCharsets.UTF_8)); } if (!t.renameTo(new File(c.getFilesDir(), "historico.json"))) throw new java.io.IOException("não trocou o arquivo");
        } catch (Throwable e) { try { Store.saveNow(c); } catch (Throwable ignored) { } try { Trail.log(c.getFilesDir(), "histórico", "gravou do jeito antigo: " + e); } catch (Throwable ignored) { } }
        demorou = System.currentTimeMillis() - t0;
    }
    static long demorou() { return demorou; }
}
