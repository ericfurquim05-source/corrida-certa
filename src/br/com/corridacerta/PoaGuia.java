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
    public static final double NEAR_HUB_KM = 2.0, MAX_HUB_KM = 3.5; // 5.228 (Eric, 20/12 19:51: "tô 8 km do Barra Shopping Sul... não faz sentido voltar 8 km vazio"): 4,8 km em linha reta eram 8 km de rua; agora só ponto a até 3,5 km em linha reta (uns 5 km de rua), senão fica quieto
    /** 5.226 (Eric, 20/12 17:48: "tocou direção boa aeroporto... não tá nem tocando corrida, o bagulho tá viajando"): falou "Aeroporto" 4 vezes em 2 h
     *  estando na Cavalhada, a 12 km. Agora: só sugere quando o lugar está seco (15 min sem oferta), escolhe o ponto bom MAIS PERTO entre os da hora,
     *  não manda pra mais de 9 km, e não repete o mesmo ponto em 1 h (outro ponto: no mínimo 20 min depois). */
    public static final long SAY_GAP_MS = 60 * 60_000L, SAY_MIN_MS = 20 * 60_000L, SECO_MS = 15 * 60_000L;

    public static final class Hub { public final String name, why; public final double lat, lon;
        Hub(String name, String why, double lat, double lon) { this.name = name; this.why = why; this.lat = lat; this.lon = lon; } }
    public static final Hub AERO = new Hub("Aeroporto", "fila do Black e chegadas", -29.9939, -51.1711);
    public static final Hub MOINHOS = new Hub("Moinhos de Vento", "bairro nobre, saídas pro aeroporto e hospitais", -30.0247, -51.2010);
    public static final Hub IGUATEMI = new Hub("Iguatemi e Bourbon Country", "shoppings", -30.0262, -51.1628);
    public static final Hub PETROPOLIS = new Hub("Petrópolis e Bela Vista", "bairros nobres", -30.0380, -51.1885);
    public static final Hub CIDADE_BAIXA = new Hub("Cidade Baixa e Moinhos", "bares e saída da noite", -30.0405, -51.2205);
    public static final Hub BARRA = new Hub("Barra Shopping Sul", "shopping da zona sul", -30.0846, -51.2455);
    public static final Hub PRAIA_DE_BELAS = new Hub("Praia de Belas e Menino Deus", "shopping e bairro bom", -30.0490, -51.2290);
    /** 5.226: os pontos bons da hora (o app escolhe o mais perto). O primeiro é o principal. */
    public static Hub[] opcoes(int dow, int hour) {
        Hub h = sugestao(dow, hour);
        if (h == IGUATEMI) return new Hub[] { IGUATEMI, BARRA, PRAIA_DE_BELAS };
        if (h == AERO) return hour >= 22 || hour < 4 ? new Hub[] { AERO, MOINHOS } : new Hub[] { AERO, IGUATEMI, BARRA };
        if (h == MOINHOS || h == PETROPOLIS) return new Hub[] { h, h == MOINHOS ? PETROPOLIS : MOINHOS, PRAIA_DE_BELAS };
        return new Hub[] { h };
    }
    /** Pura: o ponto bom da hora mais perto de onde está. */
    public static Hub perto(int dow, int hour, double lat, double lon) {
        Hub best = null; double bd = Double.MAX_VALUE; for (Hub h : opcoes(dow, hour)) { double d = Geo.distKm(lat, lon, h.lat, h.lon); if (d < bd) { bd = d; best = h; } } return best;
    }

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
    /** Fala a direção? Ligado, em POA, fora de corrida, lugar seco (15 min sem oferta), ponto nem perto demais nem longe demais, sem repetir. */
    public static boolean falar(boolean on, boolean poa, boolean busy, double distKm, long secoMs, String hub, String lastHub, long lastAt, long now) {
        if (!on || !poa || busy || distKm <= NEAR_HUB_KM || distKm > MAX_HUB_KM || secoMs < SECO_MS) return false;
        long since = now - lastAt; return hub.equals(lastHub) ? since > SAY_GAP_MS : since > SAY_MIN_MS;
    }
    public static String frase(Hub h) { return "Parado aqui? Sugestão: " + h.name; } // 5.226: é sugestão pela hora, não corrida vista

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
            Calendar k = Calendar.getInstance(); k.setTimeInMillis(now); Hub h = perto(k.get(Calendar.DAY_OF_WEEK), k.get(Calendar.HOUR_OF_DAY), lat, lon); double d = Geo.distKm(lat, lon, h.lat, h.lon);
            long lw = Math.max(Jornada.lastWork, Store.prefs(c).getLong(Jornada.LAST_WORK, 0)); long seco = lw > 0 ? now - lw : Long.MAX_VALUE;
            if (!falar(true, true, busy, d, seco, h.name, lastHub, lastAt, now)) return;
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
