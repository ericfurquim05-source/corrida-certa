package br.com.corridacerta;

import android.content.Context;

/**
 * 5.264 (Eric, 29/12 14:38: "o aplicativo tá travando"; o Android fechou o app às 14:24 porque ele ficou 30 s sem responder).
 * Fica de olho no app: se ele parar de responder por mais de 2,5 s, guarda no diagnóstico quanto tempo parou e o que ele estava fazendo.
 */
public final class Vigia {
    private Vigia() {}
    public static final long LIMITE_MS = 2500, PASSO_MS = 3000;
    private static volatile boolean ligado; private static volatile long resposta; static volatile int travadas; static volatile long pior;
    static void liga(final Context c) {
        if (ligado || c == null) return; synchronized (Vigia.class) { if (ligado) return; ligado = true; }
        final java.io.File dir = c.getApplicationContext().getFilesDir();
        final android.os.Handler h = new android.os.Handler(android.os.Looper.getMainLooper());
        Thread t = new Thread(() -> { long ultimo = 0;
            while (true) try {
                final long ida = android.os.SystemClock.uptimeMillis(); h.post(() -> resposta = android.os.SystemClock.uptimeMillis());
                Thread.sleep(PASSO_MS); if (resposta >= ida) continue;
                String onde = resumo(android.os.Looper.getMainLooper().getThread().getStackTrace());
                while (resposta < ida) Thread.sleep(250);
                long durou = resposta - ida; travadas++; pior = Math.max(pior, durou);
                if (ida - ultimo > 60_000L || durou > 8000) { ultimo = ida; Trail.log(dir, "travou", "o app parou " + durou / 1000 + " s em: " + onde); }
            } catch (InterruptedException e) { return; } catch (Throwable e) { try { Thread.sleep(PASSO_MS); } catch (InterruptedException x) { return; } }
        }, "vigia"); t.setDaemon(true); t.start();
    }
    /** Pura: onde estava (as 3 primeiras linhas e as 5 primeiras do nosso app). */
    public static String resumo(StackTraceElement[] st) {
        StringBuilder b = new StringBuilder(); int n = 0, nosso = 0;
        if (st != null) for (StackTraceElement e : st) { boolean meu = e.getClassName().startsWith("br.com.corridacerta"); if (n >= 3 && (!meu || nosso >= 5)) { n++; continue; } if (meu) nosso++; n++;
            String k = e.getClassName(); if (b.length() > 0) b.append(" < "); b.append(k.substring(k.lastIndexOf('.') + 1)).append('.').append(e.getMethodName()).append(':').append(e.getLineNumber()); }
        return b.length() == 0 ? "?" : b.toString();
    }
    /** Pura: a parte da linha principal no relatório de travada que o Android guarda. */
    public static String principal(String trace) {
        if (trace == null) return ""; int i = trace.indexOf("\"main\""); if (i < 0) return ""; StringBuilder b = new StringBuilder(); int n = 0;
        for (String l : trace.substring(i).split("\n")) { l = l.trim(); if (l.isEmpty()) break; if (l.startsWith("at ") || l.startsWith("- waiting") || l.startsWith("native:")) { if (b.length() > 0) b.append(" < "); b.append(l.length() > 110 ? l.substring(0, 110) : l); if (++n >= 16) break; } }
        return b.toString();
    }
    /** O relatório da última vez que o Android fechou o app por travada. */
    static String anr(android.app.ApplicationExitInfo x) {
        try (java.io.InputStream in = x.getTraceInputStream()) { if (in == null) return ""; java.io.ByteArrayOutputStream o = new java.io.ByteArrayOutputStream(); byte[] b = new byte[16384]; int n; while ((n = in.read(b)) > 0 && o.size() < 3_000_000) o.write(b, 0, n); return principal(o.toString("UTF-8")); } catch (Throwable t) { return ""; }
    }
}
