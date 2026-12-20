package br.com.corridacerta;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * 5.223 (Eric, 20/12 11:51, rodando Comfort/Black em POA: "como eu não conheço muito Porto Alegre, às vezes eu aceito corridas que vão pra
 * regiões que eu não queria estar... me dar direcionamento pras regiões melhores, rota boa, quando eu tô em Porto Alegre").
 * Duas coisas, só em Porto Alegre, sem nunca tocar em nada no Uber:
 *  1) Oferta do Uber que passa por um bairro da lista de atenção: o cartão mostra "⚠ bairro" e, se for corrida boa, a voz avisa.
 *  2) Fora de corrida, longe do ponto bom da hora: a voz diz pra onde ir ("Direção boa: Iguatemi") e a notificação silenciosa abre o mapa.
 * As listas são sugestão (dá pra editar no Início → Porto Alegre).
 */
public final class PoaGuia {
    private PoaGuia() {}
    public static final String PREF_ON = "poa_guia_on", PREF_RISCO = "poa_risco";
    public static final String DEFAULT_RISCO = "Restinga\nRubem Berta\nMário Quintana\nSarandi\nBom Jesus\nLomba do Pinheiro\nFarrapos\nHumaitá\nArquipélago\nIlha da Pintada\n"
            + "Santa Tereza\nVila Cruzeiro\nMorro da Cruz\nAgronomia\nVila Jardim\nPartenon\nAlvorada";
    public static final double NEAR_HUB_KM = 2.5;
    public static final long SAY_GAP_MS = 20 * 60_000L;

    public static final class Hub { public final String name, why; public final double lat, lon;
        Hub(String name, String why, double lat, double lon) { this.name = name; this.why = why; this.lat = lat; this.lon = lon; } }
    public static final Hub AERO = new Hub("Aeroporto", "fila do Black e chegadas", -29.9939, -51.1711);
    public static final Hub MOINHOS = new Hub("Moinhos de Vento", "bairro nobre, saídas pro aeroporto e hospitais", -30.0247, -51.2010);
    public static final Hub IGUATEMI = new Hub("Iguatemi e Bourbon Country", "shoppings", -30.0262, -51.1628);
    public static final Hub PETROPOLIS = new Hub("Petrópolis e Bela Vista", "bairros nobres", -30.0380, -51.1885);
    public static final Hub CIDADE_BAIXA = new Hub("Cidade Baixa e Moinhos", "bares e saída da noite", -30.0405, -51.2205);

    // ---------- puras (testadas) ----------
    /** Dentro de Porto Alegre (retângulo da capital). */
    public static boolean inPoa(double lat, double lon) { return lat > -30.27 && lat < -29.93 && lon > -51.31 && lon < -51.01; }
    /** Ponto bom pela hora e pelo dia da semana (Calendar.SUNDAY = 1 ... SATURDAY = 7). */
    public static Hub sugestao(int dow, int hour) {
        boolean fimDeSemana = dow == Calendar.SATURDAY || dow == Calendar.SUNDAY, sexta = dow == Calendar.FRIDAY, domingo = dow == Calendar.SUNDAY;
        if (hour >= 4 && hour < 8) return MOINHOS;
        if (hour >= 8 && hour < 11) return domingo ? AERO : MOINHOS;
        if (hour >= 11 && hour < 15) return IGUATEMI;
        if (hour >= 15 && hour < 17) return domingo ? AERO : fimDeSemana ? IGUATEMI : PETROPOLIS;
        if (hour >= 17 && hour < 22) return domingo || sexta ? AERO : IGUATEMI;
        boolean noite = dow == Calendar.THURSDAY || sexta || dow == Calendar.SATURDAY; // 22h às 4h: quinta, sexta e sábado é a noite dos bares
        if (hour < 4) { int ontem = dow == Calendar.SUNDAY ? Calendar.SATURDAY : dow - 1; noite = ontem == Calendar.THURSDAY || ontem == Calendar.FRIDAY || ontem == Calendar.SATURDAY; }
        return noite ? CIDADE_BAIXA : AERO;
    }
    public static List<String> lista(String raw) { List<String> out = new ArrayList<>(); if (raw == null) return out; for (String l : raw.split("\n")) { String t = l.trim(); if (!t.isEmpty()) out.add(t); } return out; }
    /** Primeiro bairro da lista que aparece no texto da oferta (palavra inteira, sem acento), ou null. */
    public static String risco(String text, String lista) {
        if (text == null || text.isEmpty()) return null; String n = " " + Receipt99.normalized(text).replaceAll("[^a-z0-9]+", " ") + " ";
        for (String b : lista(lista)) { String k = Receipt99.normalized(b).replaceAll("[^a-z0-9]+", " ").trim(); if (k.length() >= 4 && n.contains(" " + k + " ")) return b; }
        return null;
    }
    /** Vale em Porto Alegre: GPS na capital ou o texto da oferta fala "Porto Alegre". */
    public static boolean emPoa(String text, boolean live, double lat, double lon) { return (live && inPoa(lat, lon)) || (text != null && Receipt99.normalized(text).contains("porto alegre")); }
    /** Fala a direção? Ligado, em POA, fora de corrida, longe do ponto e sem ter falado do mesmo ponto há pouco. */
    public static boolean falar(boolean on, boolean poa, boolean busy, double distKm, String hub, String lastHub, long lastAt, long now) {
        return on && poa && !busy && distKm > NEAR_HUB_KM && (!hub.equals(lastHub) || now - lastAt > SAY_GAP_MS);
    }
    public static String frase(Hub h) { return "Direção boa: " + h.name; }

    // ---------- no app ----------
    public static boolean on(Context c) { try { return Store.prefs(c).getBoolean(PREF_ON, true); } catch (Throwable t) { return false; } }
    public static String listaRisco(Context c) { try { return Store.prefs(c).getString(PREF_RISCO, DEFAULT_RISCO); } catch (Throwable t) { return DEFAULT_RISCO; } }
    /** Para a oferta do Uber: bairro de atenção, só em POA e com o guia ligado. */
    public static String riscoOferta(Context c, String text) {
        try { if (c == null || !on(c) || !emPoa(text, Geo.live(), Geo.lat, Geo.lon)) return null; return risco(text, listaRisco(c)); } catch (Throwable t) { return null; }
    }
    public static Hub agora(long now) { Calendar k = Calendar.getInstance(); k.setTimeInMillis(now); return sugestao(k.get(Calendar.DAY_OF_WEEK), k.get(Calendar.HOUR_OF_DAY)); }
    private static volatile String lastHub = ""; private static volatile long lastAt;
    /** Cada leitura do GPS (Geo.onFix). */
    public static void tick(Context c, double lat, double lon, long now) {
        try {
            if (c == null || !inPoa(lat, lon) || !on(c)) return;
            if (!Jornada.ativa(c)) return; // só com a jornada rodando
            boolean busy = Uber.inRide(now); CopilotService s = CopilotService.instance; if (!busy && s != null) try { busy = Uber.busy(s, now); } catch (Throwable ignored) { }
            Hub h = agora(now); double d = Geo.distKm(lat, lon, h.lat, h.lon);
            if (!falar(true, true, busy, d, h.name, lastHub, lastAt, now)) return;
            lastHub = h.name; lastAt = now;
            Voz.say(c, frase(h), true); notificar(c, h, d);
            Trail.log(c.getFilesDir(), "poa", "direção boa: " + h.name + " (" + h.why + "), a " + String.format(Locale.ROOT, "%.1f", d) + " km");
        } catch (Throwable ignored) { }
    }
    static final String CH = "poa_direcao";
    /** Notificação silenciosa (sem pular na tela); tocar abre a navegação até o ponto. */
    static void notificar(Context c, Hub h, double distKm) {
        try {
            android.app.NotificationManager nm = (android.app.NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE); if (nm == null) return;
            if (nm.getNotificationChannel(CH) == null) { android.app.NotificationChannel ch = new android.app.NotificationChannel(CH, "Direção boa em Porto Alegre", android.app.NotificationManager.IMPORTANCE_LOW); ch.setSound(null, null); ch.enableVibration(false); nm.createNotificationChannel(ch); }
            android.app.PendingIntent pi = android.app.PendingIntent.getActivity(c, 7731, navIntent(h), android.app.PendingIntent.FLAG_IMMUTABLE | android.app.PendingIntent.FLAG_UPDATE_CURRENT);
            android.app.Notification n = new android.app.Notification.Builder(c, CH).setSmallIcon(android.R.drawable.ic_menu_directions)
                    .setContentTitle("🧭 Direção boa: " + h.name).setContentText(h.why + " • " + String.format(new Locale("pt", "BR"), "%.1f km", distKm) + " • toque pra abrir o mapa")
                    .setContentIntent(pi).setAutoCancel(true).setTimeoutAfter(30 * 60_000L).build();
            nm.notify(7731, n);
        } catch (Throwable ignored) { }
    }
    public static android.content.Intent navIntent(Hub h) {
        android.content.Intent i = new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("geo:" + h.lat + "," + h.lon + "?q=" + h.lat + "," + h.lon + "(" + android.net.Uri.encode(h.name) + ")"));
        i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK); return i;
    }
}
