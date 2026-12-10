package br.com.corridacerta;

import android.content.Context;
import java.io.File;
import java.util.Iterator;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import org.json.JSONObject;

/**
 * 5.175 (Eric, 10/12 01:01: "a Gentilly faz o mapeamento sozinha, conforme quantas corridas tocam na região; chama de zona seca"):
 * o app aprende sozinho. Divide o mapa em quadrados de ~500 m e, fora de corrida, conta quanto tempo o carro ficou em cada um e
 * quantas ofertas tocaram ali (99, Uber e Rota). Ofertas por hora baixas com tempo suficiente = zona seca; altas = zona boa.
 * Por enquanto só aprende e mostra no mapa (Início → Áreas no mapa); não muda nenhuma regra.
 */
public final class Zonas {
    private Zonas() {}
    static final String FILE = "zonas_v1.json";
    public static final double DLAT = 0.0045, DLON = 0.0052; // ~500 m em Lajeado
    public static final long MIN_OBS_S = 30 * 60; // 30 min de observação para dizer algo
    public static final double SECA_POR_H = 10.0, BOA_POR_H = 15.0; // 5.176 (Eric, 10/12 01:16: "menos de 10 por hora já é uma merda; zona boa toca uns 15 por hora ou mais")

    // ---------- puras (testadas) ----------
    public static String cell(double lat, double lon) { return (long) Math.floor(lat / DLAT) + "_" + (long) Math.floor(lon / DLON); }
    public static double[] bounds(String cell) { String[] p = cell.split("_"); long a = Long.parseLong(p[0]), b = Long.parseLong(p[1]); return new double[]{a * DLAT, b * DLON, (a + 1) * DLAT, (b + 1) * DLON}; }
    public static double perHour(long offers, long seconds) { return seconds <= 0 ? 0 : offers * 3600.0 / seconds; }
    /** -1 seca, 1 boa, 0 normal ou pouco tempo observado. */
    public static int kind(long offers, long seconds) { if (seconds < MIN_OBS_S) return 0; double r = perHour(offers, seconds); return r < SECA_POR_H ? -1 : r >= BOA_POR_H ? 1 : 0; }

    // ---------- coleta ----------
    private static final ConcurrentHashMap<String, long[]> data = new ConcurrentHashMap<>(); // célula -> {segundos, ofertas}
    private static volatile boolean loaded; private static volatile long lastTick, savedAt; private static volatile String lastCell;
    private static final ConcurrentHashMap<String, Long> seenKeys = new ConcurrentHashMap<>();
    static File file(Context c) { return new File(c.getFilesDir(), FILE); }
    static void load(Context c) {
        if (loaded || c == null) return; loaded = true;
        try { File f = file(c); if (!f.exists()) return; JSONObject o = new JSONObject(new String(java.nio.file.Files.readAllBytes(f.toPath()), "UTF-8"));
            for (Iterator<String> it = o.keys(); it.hasNext(); ) { String k = it.next(); org.json.JSONArray a = o.optJSONArray(k); if (a != null) data.put(k, new long[]{a.optLong(0), a.optLong(1)}); } } catch (Throwable ignored) { }
    }
    static void save(Context c, long now) {
        if (c == null || now - savedAt < 60_000L) return; savedAt = now;
        try { JSONObject o = new JSONObject(); for (java.util.Map.Entry<String, long[]> e : data.entrySet()) o.put(e.getKey(), new org.json.JSONArray().put(e.getValue()[0]).put(e.getValue()[1]));
            File f = file(c), tmp = new File(f + ".tmp"); java.nio.file.Files.write(tmp.toPath(), o.toString().getBytes("UTF-8")); tmp.renameTo(f); } catch (Throwable ignored) { }
    }
    /** Cada leitura do GPS: soma o tempo no quadrado (fora de corrida). */
    public static void tick(Context c, double lat, double lon, long now) {
        try {
            load(c);
            String cl = cell(lat, lon); long dt = lastTick > 0 ? Math.min(120_000L, now - lastTick) : 0; lastTick = now;
            CopilotService s = CopilotService.instance;
            boolean free = s != null && !Jornada.busy(s, now);
            if (free && dt > 0 && cl.equals(lastCell)) { long[] v = data.computeIfAbsent(cl, k -> new long[2]); v[0] += dt / 1000; }
            lastCell = cl; save(c, now);
        } catch (Throwable ignored) { }
    }
    /** Oferta tocou (99, Uber ou Rota): conta no quadrado onde o carro está. A mesma oferta só conta uma vez. */
    public static void offer(String app, String key, long now) {
        try {
            if (!Geo.live()) return;
            String k = app + "|" + (key == null ? "" : key); Long t = seenKeys.get(k); if (t != null && now - t < 60_000L) return; seenKeys.put(k, now);
            if (seenKeys.size() > 200) seenKeys.values().removeIf(x -> now - x > 120_000L);
            CopilotService s = CopilotService.instance; if (s != null && Jornada.busy(s, now)) return; // em corrida não conta (oferta não serve)
            long[] v = data.computeIfAbsent(cell(Geo.lat, Geo.lon), x -> new long[2]); v[1]++;
        } catch (Throwable ignored) { }
    }
    /** Para o mapa: [{b:[lat1,lon1,lat2,lon2], k:-1|0|1, r: ofertas/h, m: minutos}] dos quadrados com 30+ min. */
    public static String json(Context c) {
        load(c); org.json.JSONArray a = new org.json.JSONArray();
        try { for (java.util.Map.Entry<String, long[]> e : data.entrySet()) { long[] v = e.getValue(); if (v[0] < MIN_OBS_S) continue; double[] b = bounds(e.getKey());
            a.put(new JSONObject().put("b", new org.json.JSONArray().put(b[0]).put(b[1]).put(b[2]).put(b[3])).put("k", kind(v[1], v[0])).put("r", Math.round(perHour(v[1], v[0]) * 10) / 10.0).put("m", v[0] / 60)); } } catch (Throwable ignored) { }
        return a.toString();
    }
    public static String summary(Context c) { load(c); int seca = 0, boa = 0; for (long[] v : data.values()) { int k = kind(v[1], v[0]); if (k < 0) seca++; else if (k > 0) boa++; } return String.format(Locale.ROOT, "%d zonas secas e %d boas aprendidas", seca, boa); }
}
