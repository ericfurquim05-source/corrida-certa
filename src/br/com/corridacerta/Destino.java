package br.com.corridacerta;

import android.content.Context;
import java.util.Locale;

/**
 * 5.191 (Eric, 11/12 15:22: "tira o que é positivo deles e implementa"): "destino definido", igual a Gentilly.
 * Marca um ponto no mapa (casa, eletroposto, centro) e liga: na 99 e no Rota, corrida que não leva para perto
 * desse ponto vira "local da lista" (só com R$2,80/km rodado e R$10), igual à área rosa. Desliga sozinho ao chegar
 * perto do ponto (1,2 km) e ao finalizar a jornada.
 */
public final class Destino {
    private Destino() { }
    public static final String PREF_ON = "destino_on", PREF_LAT = "destino_lat", PREF_LON = "destino_lon";
    /** Destino da corrida até 1,5 km do ponto: serve. Ou chega pelo menos 1 km mais perto do ponto do que o carro está agora. */
    public static final double PERTO_KM = 1.5, GANHO_KM = 1.0, CHEGOU_KM = 1.2;

    /** Pura (testável): motivo para pedir R$2,80/km, ou null se a corrida leva para o destino. */
    public static String reason(double[] dest, boolean gps, double carLat, double carLon, double tLat, double tLon) {
        if (dest == null) return "Destino definido: fim da corrida não achado no mapa";
        double dt = Geo.distKm(dest[0], dest[1], tLat, tLon);
        if (dt <= PERTO_KM) return null;
        if (!gps) return "Destino definido: sem GPS para comparar";
        double now = Geo.distKm(carLat, carLon, tLat, tLon);
        if (dt <= now - GANHO_KM) return null;
        return "Destino definido: termina a " + km1(dt) + " km do teu ponto (tu tá a " + km1(now) + " km)";
    }
    /** Pura (testável): chegou perto do ponto, desliga. */
    public static boolean chegou(boolean gps, double carLat, double carLon, double tLat, double tLon) { return gps && Geo.distKm(carLat, carLon, tLat, tLon) <= CHEGOU_KM; }
    static String km1(double v) { return String.format(Locale.ROOT, "%.1f", v).replace('.', ','); }

    public static boolean on(Context c) { try { android.content.SharedPreferences p = Store.prefs(c); return p.getBoolean(PREF_ON, false) && p.contains(PREF_LAT); } catch (Throwable t) { return false; } }
    public static double[] point(Context c) {
        try { android.content.SharedPreferences p = Store.prefs(c); if (!p.contains(PREF_LAT)) return null;
            return new double[]{Double.longBitsToDouble(p.getLong(PREF_LAT, 0)), Double.longBitsToDouble(p.getLong(PREF_LON, 0))}; } catch (Throwable t) { return null; }
    }
    public static void set(Context c, double lat, double lon) {
        try { Store.prefs(c).edit().putLong(PREF_LAT, Double.doubleToRawLongBits(lat)).putLong(PREF_LON, Double.doubleToRawLongBits(lon)).putBoolean(PREF_ON, true).apply();
            Trail.log(c.getFilesDir(), "destino", String.format(Locale.ROOT, "destino definido ligado (%.5f, %.5f)", lat, lon)); } catch (Throwable ignored) { }
    }
    public static void off(Context c, String why) {
        try { if (!Store.prefs(c).getBoolean(PREF_ON, false)) return; Store.prefs(c).edit().putBoolean(PREF_ON, false).apply(); Trail.log(c.getFilesDir(), "destino", "destino definido desligado: " + why); } catch (Throwable ignored) { }
    }
    /** Para Alertas.blockReason (99 e Rota): motivo ou null. */
    public static String blockReason(String raw) {
        try {
            Context c = CopilotService.instance; if (c == null || raw == null || !on(c)) return null;
            double[] t = point(c); if (t == null) return null;
            boolean gps = Geo.live();
            if (chegou(gps, Geo.lat, Geo.lon, t[0], t[1])) { off(c, "chegou perto do ponto"); try { Voz.say(c, "Chegou no destino definido. Modo destino desligado."); } catch (Throwable ignored) { } return null; }
            return reason(Areas.destPoint(raw), gps, Geo.lat, Geo.lon, t[0], t[1]);
        } catch (Throwable e) { return null; }
    }
    public static String json(Context c) {
        double[] t = point(c); if (t == null) return "{\"on\":false}";
        return String.format(Locale.ROOT, "{\"on\":%s,\"lat\":%.6f,\"lon\":%.6f}", on(c) ? "true" : "false", t[0], t[1]);
    }
}
