package br.com.corridacerta;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 5.05: todas as ofertas da 99 que apareceram na tela (uma vez cada) e o que o app fez com elas:
 * aceitou sozinho, negociou, apertou o X, ou nada (ficou para você / sumiu).
 * Arquivo próprio, só acrescentando linhas (rápido), gravado fora da hora do toque para não atrasar o X.
 * Linhas: "s;quando;oferta;mínimo;busca;km;chave" (oferta vista) e "m;quando;resultado;chave" (o que o app fez).
 */
public final class OfferLog99 {
    private OfferLog99() {}
    static final String FILE = "ofertas99.log";
    static final long KEEP_MS = 62L * 86_400_000L, MAX_BYTES = 1_500_000L;
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();

    public static final String ACEITOU = "aceitou", NEGOCIOU = "negociou", X = "x", NADA = "nada";

    public static final class Entry {
        public long at, offer, min; public double pickup, km; public String out = NADA; String key;
        public double perKm() { return km > 0 ? offer / 100.0 / km : Double.NaN; }
    }

    public static void seen(File dir, String key, long offer, long min, double pickup, double km, long now) {
        if (dir == null || key == null || key.isEmpty() || offer <= 0) return;
        final String line = "s;" + now + ";" + offer + ";" + min + ";" + String.format(Locale.ROOT, "%.2f", pickup) + ";" + String.format(Locale.ROOT, "%.2f", km) + ";" + clean(key);
        IO.execute(() -> append(dir, line, now));
    }

    public static void mark(File dir, String key, String out, long now) {
        if (dir == null || key == null || key.isEmpty()) return;
        final String line = "m;" + now + ";" + out + ";" + clean(key);
        IO.execute(() -> append(dir, line, now));
    }

    private static String clean(String key) { return key.replace('\n', ' ').replace(';', ','); }

    private static synchronized void append(File dir, String line, long now) {
        try {
            File f = new File(dir, FILE);
            if (f.length() > MAX_BYTES) prune(f, now);
            try (FileWriter w = new FileWriter(f, true)) { w.write(line); w.write('\n'); }
        } catch (Throwable ignored) { }
    }

    /** Arquivo grande: fica só com os últimos ~2 meses. */
    private static void prune(File f, long now) {
        try {
            List<String> keep = new ArrayList<>();
            try (BufferedReader r = new BufferedReader(new FileReader(f))) {
                String l;
                while ((l = r.readLine()) != null) { String[] p = l.split(";", 3); if (p.length >= 2) try { if (now - Long.parseLong(p[1]) < KEEP_MS) keep.add(l); } catch (NumberFormatException ignored) { } }
            }
            File tmp = new File(f.getParentFile(), FILE + ".tmp");
            try (FileWriter w = new FileWriter(tmp, false)) { for (String l : keep) { w.write(l); w.write('\n'); } }
            if (!tmp.renameTo(f)) { f.delete(); tmp.renameTo(f); }
        } catch (Throwable ignored) { }
    }

    static int rank(String out) { return ACEITOU.equals(out) ? 3 : NEGOCIOU.equals(out) ? 2 : X.equals(out) ? 1 : 0; }

    /** Ofertas vistas entre from (incluso) e to (excluso), já com o resultado. Função pura sobre as linhas (testada). */
    public static List<Entry> parse(List<String> lines, long from, long to) {
        List<Entry> out = new ArrayList<>();
        Map<String, Entry> last = new HashMap<>();
        for (String l : lines) {
            try {
                { int f = l.indexOf(';', 2); if (f > 2) { long q = Long.parseLong(l.substring(2, f)); if (q < from - 1_000_000L || q > to + 1_000_000L) continue; } } // 5.279 (31/12 09:15, "[travou] 5 s"): só abre as linhas da hora pedida; antes desmontava o histórico todo a cada corrida
                if (l.startsWith("s;")) {
                    String[] p = l.split(";", 7); if (p.length < 7) continue;
                    long at = Long.parseLong(p[1]);
                    Entry prev = last.get(p[6]);
                    if (prev != null && at - prev.at < 180_000L) continue; // a mesma oferta lida de novo
                    Entry e = new Entry(); e.at = at; e.offer = Long.parseLong(p[2]); e.min = Long.parseLong(p[3]);
                    e.pickup = Double.parseDouble(p[4]); e.km = Double.parseDouble(p[5]); e.key = p[6];
                    last.put(e.key, e);
                    if (at >= from && at < to) out.add(e);
                } else if (l.startsWith("m;")) {
                    String[] p = l.split(";", 4); if (p.length < 4) continue;
                    long at = Long.parseLong(p[1]);
                    Entry e = last.get(p[3]);
                    if (e != null && at - e.at >= 0 && at - e.at < 900_000L && rank(p[2]) > rank(e.out)) e.out = p[2];
                }
            } catch (Throwable ignored) { }
        }
        return out;
    }

    /** Pura: a hora da linha, ou -1. */ static long hora(String l) { try { int f = l.indexOf(';', 2); return f > 2 ? Long.parseLong(l.substring(2, f)) : -1; } catch (Throwable t) { return -1; } }
    /** Pura: primeira posição com hora >= t (as linhas são gravadas em ordem). */ public static int acha(long[] h, long t) { int a = 0, b = h.length; while (a < b) { int m = (a + b) >>> 1; if (h[m] < t) a = m + 1; else b = m; } return a; }
    /** Pura: a hora de cada linha, sempre subindo; hora maluca (relógio errado) não conta. */ public static long[] horas(List<String> l, long teto) { long[] h = new long[l.size()]; long u = 0; for (int i = 0; i < h.length; i++) { long q = hora(l.get(i)); if (q > u && q <= teto) u = q; h[i] = u; } return h; }
    private static long[] horas = new long[0];
    private static List<String> cache = new ArrayList<>(); private static long cacheLen = -1, cacheMod = -1;
    public static synchronized List<Entry> read(File dir, long from, long to) {
        File f = new File(dir, FILE);
        if (f.length() != cacheLen || f.lastModified() != cacheMod) { // só relê o arquivo quando ele mudou
            List<String> lines = new ArrayList<>();
            try (BufferedReader r = new BufferedReader(new FileReader(f))) { String l; while ((l = r.readLine()) != null) lines.add(l); } catch (Throwable ignored) { }
            long fimLog = f.lastModified(); for (int i = lines.size() - 1; i >= 0; i--) { long q = hora(lines.get(i)); if (q > 0) { fimLog = Math.max(fimLog, q); break; } } horas = horas(lines, fimLog + 3600_000L); // 5.285 (01/01 07:46, "[travou] 9 s"): cada corrida percorria o histórico inteiro; agora vai direto na hora
            cache = lines; cacheLen = f.length(); cacheMod = f.lastModified();
        }
        return parse(cache.subList(acha(horas, from - 1_000_000L), acha(horas, to + 1_000_000L)), from, to);
    }
}
