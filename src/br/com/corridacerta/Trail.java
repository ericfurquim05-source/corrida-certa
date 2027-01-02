package br.com.corridacerta;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Trilha curta de eventos para o diagnóstico: o que foi visto, o que entrou nos ganhos e o que foi descartado (com motivo).
 * Limitada em memória e em disco para não pesar no telefone. Nunca lança exceção para quem chama.
 */
public final class Trail {
    private static final int MAX_MEMORY = 400;
    private static final long MAX_FILE = 256 * 1024;
    private static final ArrayDeque<String> lines = new ArrayDeque<>();
    private static File dir;
    private static String lastKey = "";
    private static long lastAt;

    private Trail() {}

    public static synchronized void init(File directory) {
        if (directory != null && dir == null) dir = directory;
    }

    /** source: rota77 | 99 | leitura | diag. Repetições idênticas em menos de 20 s são ignoradas. */
    public static synchronized void log(File directory, String source, String message) {
        try {
            init(directory);
            long now = System.currentTimeMillis();
            String key = source + "|" + message;
            if (key.equals(lastKey) && now - lastAt < 20000) return;
            lastKey = key;
            lastAt = now;
            if (!"jornada".equals(source)) { if (async) IO.execute(() -> { try { Jornada.trail(source, message, now); } catch (Throwable ignored) { } }); /* 5.295: a conta da jornada não segura o toque */ else try { Jornada.trail(source, message, now); } catch (Throwable ignored) { } } // 5.213
            SimpleDateFormat f = new SimpleDateFormat("dd/MM HH:mm:ss", Locale.ROOT);
            String line = f.format(new Date(now)) + " [" + source + "] " + message.replace('\n', ' ');
            lines.addLast(line);
            while (lines.size() > MAX_MEMORY) lines.removeFirst();
            if (dir == null) return;
            if (async) { final File d = dir; final String l = line; IO.execute(() -> append(d, l)); return; } // 5.159: o toque no aceitar não espera o arquivo
            append(dir, line);
        } catch (Throwable ignored) {
        }
    }
    /** 5.159: no aparelho grava o arquivo em segundo plano, na ordem (os testes continuam gravando na hora). */
    public static volatile boolean async;
    private static final java.util.concurrent.ExecutorService IO = java.util.concurrent.Executors.newSingleThreadExecutor(r -> { Thread t = new Thread(r, "trilha"); t.setDaemon(true); return t; });
    private static final Object FILE_LOCK = new Object();
    private static void append(File dir, String line) {
        synchronized (FILE_LOCK) { try {
            File file = new File(dir, "trilha_eventos.txt");
            if (file.length() > MAX_FILE) {
                File old = new File(dir, "trilha_eventos_anterior.txt");
                if (old.exists()) old.delete();
                file.renameTo(old);
            }
            try (FileOutputStream out = new FileOutputStream(file, true)) {
                out.write((line + "\n").getBytes(StandardCharsets.UTF_8));
            }
        } catch (Throwable ignored) {
        } }
    }

    /** Últimas linhas (da memória e, se preciso, do arquivo), mais recentes no fim. */
    public static synchronized List<String> recent(File directory, int max) {
        ArrayList<String> out = new ArrayList<>();
        try {
            init(directory);
            if (dir != null) {
                for (String name : new String[]{"trilha_eventos_anterior.txt", "trilha_eventos.txt"}) {
                    File f = new File(dir, name);
                    if (!f.exists()) continue;
                    try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
                        String l;
                        while ((l = r.readLine()) != null) out.add(l);
                    }
                }
            }
            if (out.isEmpty()) out.addAll(lines);
        } catch (Throwable ignored) {
            out.clear();
            out.addAll(lines);
        }
        return out.size() > max ? new ArrayList<>(out.subList(out.size() - max, out.size())) : out;
    }
}
