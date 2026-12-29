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
    public static final String PREF_ON = "poa_guia_on"; // 5.229: a lista de risco foi pro RiscoMetro (região metropolitana)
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
        if (h == IGUATEMI) return new Hub[] { IGUATEMI, PETROPOLIS, MOINHOS, BARRA, PRAIA_DE_BELAS };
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
    /** Fala a direção? Ligado, em POA, fora de corrida, lugar seco (15 min sem oferta), ponto nem perto demais nem longe demais, sem repetir. */
    public static boolean falar(boolean on, boolean poa, boolean busy, double distKm, long secoMs, String hub, String lastHub, long lastAt, long now) {
        if (!on || !poa || busy || distKm <= NEAR_HUB_KM || distKm > MAX_HUB_KM || secoMs < SECO_MS) return false;
        long since = now - lastAt; return hub.equals(lastHub) ? since > SAY_GAP_MS : since > SAY_MIN_MS;
    }
    public static String frase(Hub h) { return "Parado aqui? Sugestão: " + h.name; } // 5.226: é sugestão pela hora, não corrida vista

    // ---------- no app ----------
    public static boolean on(Context c) { try { return Store.prefs(c).getBoolean(PREF_ON, true); } catch (Throwable t) { return false; } }
    public static Hub agora(long now) { Calendar k = Calendar.getInstance(); k.setTimeInMillis(now); int h = k.get(Calendar.HOUR_OF_DAY); Hub u = sugestao(k.get(Calendar.DAY_OF_WEEK), h); return seguro(u, h) ? u : MOINHOS; }
    // ---------- 5.254 (Eric, 28/12 20:11: "agora eu tô parado, por que não me deu nenhuma dica?... às vezes eu tô rodando e ele me dá dica") ----------
    /** O GPS só manda posição quando o carro anda 10 m, e a dica só era conferida ali: parado, nunca rodava. Agora um relógio de 30 s confere (GeoService), e a dica só sai com o carro parado de verdade. */
    public static final long PARADO_MS = 5 * 60_000L, PARADO_RUIM_MS = 2 * 60_000L, PARADO_MUITO_MS = 10 * 60_000L /* 5.261: eram 20 min, a mesma hora em que a jornada pausa sozinha */, SECO_PARADO_MS = 10 * 60_000L, MESMO_MS = 30 * 60_000L, RUIM_GAP_MS = 10 * 60_000L; public static final double PARADO_KM = 0.12, MUITO_KM = 6.0;
    public static final int NADA = 0, SAIA = 1, SUGERE = 2, FIQUE = 3;
    /** Pura: o que dizer. ruim = o bairro onde está parado alerta nesta hora. */
    public static int decide(boolean on, boolean poa, boolean busy, long paradoMs, boolean ruim, double distKm, long secoMs, long desdeFalaMs, long desdeRuimMs, boolean mesmo) {
        if (!on || !poa || busy) return NADA;
        if (ruim) return paradoMs >= PARADO_RUIM_MS && desdeRuimMs >= RUIM_GAP_MS ? SAIA : NADA; // segurança: não espera ficar seco e não tem limite de distância
        if (paradoMs < PARADO_MS || secoMs < SECO_PARADO_MS || desdeFalaMs < (mesmo ? MESMO_MS : SAY_MIN_MS)) return NADA;
        if (distKm <= NEAR_HUB_KM) return paradoMs >= PARADO_MUITO_MS ? FIQUE : NADA;
        return distKm <= (paradoMs >= PARADO_MUITO_MS ? MUITO_KM : MAX_HUB_KM) ? SUGERE : NADA;
    }
    /** Pura: ponto que pode ser sugerido nesta hora. À noite só bairro bom; o Barra fica no Cristal, que está no mapa de perigo. */
    public static boolean seguro(Hub h, int hour) { return h != BARRA && (!RiscoMetro.noite(hour) || h == MOINHOS || h == PETROPOLIS || h == IGUATEMI || h == PRAIA_DE_BELAS); }
    /** Pura: o ponto seguro mais perto; com a lista da hora toda insegura, o bairro bom mais perto. */
    public static Hub pertoSeguro(int dow, int hour, double lat, double lon) {
        Hub best = null; double bd = Double.MAX_VALUE; for (Hub[] g : new Hub[][] { opcoes(dow, hour), { MOINHOS, PETROPOLIS, IGUATEMI, PRAIA_DE_BELAS } }) { for (Hub h : g) { if (!seguro(h, hour)) continue; double d = Geo.distKm(lat, lon, h.lat, h.lon); if (d < bd) { bd = d; best = h; } } if (best != null) return best; } return MOINHOS;
    }
    /** 5.261 (Eric, 29/12 06:01: "tô 20 minutos parado e ele não deu dica nenhuma"): a jornada pausa SOZINHA com 20 min sem oferta, e a dica só saía com ela rodando. Pausa automática das 5h às 23h não cala a dica; pausa ou parada que ele apertou, cala. Pura. */
    public static boolean trabalhando(int estado, boolean pausaAuto, int hora) { return estado == Jornada.ANDAMENTO || estado == Jornada.PAUSADA && pausaAuto && hora >= 5 && hora < 23; }
    /** Pura: dentro do aeroporto (terminal e fila): o bairro é o Anchieta, "só de dia", mas ali não é lugar ruim. */
    public static boolean noAeroporto(double lat, double lon) { return Geo.distKm(lat, lon, AERO.lat, AERO.lon) < 1.5; }
    /** Por que a última conferida não falou (vai no diagnóstico). */
    public static volatile String motivo = "ainda não conferiu";
    private static boolean lido; private static final String PARADO = "poa_parado";
    /** O app reabriu com o carro no mesmo lugar: continua contando de onde estava (até 3 h). */
    private static void retoma(Context c, double lat, double lon, long now) { if (lido) return; lido = true; try { String[] v = Store.prefs(c).getString(PARADO, "").split(","); if (v.length != 4) return; double a = Double.parseDouble(v[0]), o = Double.parseDouble(v[1]); long d = Long.parseLong(v[2]), u = Long.parseLong(v[3]); if (continua(a, o, d, u, lat, lon, now)) synchronized (PoaGuia.class) { pLat = a; pLon = o; paradoDesde = d; } } catch (Throwable ignored) { } }
    /** Pura. */
    public static boolean continua(double a, double o, long desde, long visto, double lat, double lon, long now) { return desde > 0 && desde <= now && now - visto >= 0 && now - visto < 60 * 60_000L && Geo.distKm(a, o, lat, lon) <= PARADO_KM; }
    private static long gravou;
    private static double pLat = Double.NaN, pLon = Double.NaN; private static long paradoDesde;
    /** Pura no uso: anda mais de 120 m = não está parado. Devolve há quanto tempo está parado. */
    public static synchronized long parado(double lat, double lon, long now) { if (Double.isNaN(pLat) || Geo.distKm(pLat, pLon, lat, lon) > PARADO_KM) { pLat = lat; pLon = lon; paradoDesde = now; } return now - paradoDesde; }
    private static volatile String lastHub = ""; private static volatile long lastAt, ruimAt;
    /** Cada leitura do GPS (Geo.onFix) e o relógio de 30 s com o carro parado (GeoService). */
    public static synchronized void tick(Context c, double lat, double lon, long now) {
        try {
            if (c == null) return; if (Double.isNaN(lat)) { motivo = "sem posição do GPS"; return; } retoma(c, lat, lon, now); long parado = parado(lat, lon, now);
            if (now - gravou > 60_000L) { gravou = now; Store.prefs(c).edit().putString(PARADO, pLat + "," + pLon + "," + paradoDesde + "," + now).apply(); }
            if (!inPoa(lat, lon)) { motivo = "fora de Porto Alegre"; return; } if (!on(c)) { motivo = "dica desligada no Painel"; return; } if (parado < PARADO_RUIM_MS) { motivo = "não está parado"; return; }
            Calendar k0 = Calendar.getInstance(); k0.setTimeInMillis(now); int est = Jornada.state(c); if (!trabalhando(est, Store.prefs(c).getBoolean(Jornada.AUTO, false), k0.get(Calendar.HOUR_OF_DAY))) { motivo = "jornada " + Jornada.label(c); return; } // 5.261
            boolean busy = Uber.inRide(now) || AlertaApps.emCorridaIndrive(now); CopilotService s = CopilotService.instance; if (!busy && s != null) try { busy = Uber.busy(s, now); } catch (Throwable ignored) { }
            Calendar k = Calendar.getInstance(); k.setTimeInMillis(now); int hora = k.get(Calendar.HOUR_OF_DAY); Hub h = pertoSeguro(k.get(Calendar.DAY_OF_WEEK), hora, lat, lon); double d = Geo.distKm(lat, lon, h.lat, h.lon);
            LocalPoa.ensure(c); String onde = Geo.hereText == null ? "" : Geo.hereText; LocalPoa.Local l = onde.isEmpty() ? null : LocalPoa.local(LocalPoa.doGps(onde), null); boolean ruim = l != null && l.agora(hora) == LocalPoa.PERIGO && d > 0.7 && !noAeroporto(lat, lon);
            long lw = Math.max(Jornada.lastWork, Store.prefs(c).getLong(Jornada.LAST_WORK, 0)); long seco = lw > 0 ? now - lw : Long.MAX_VALUE;
            int q = decide(true, true, busy, parado, ruim, d, seco, now - lastAt, now - ruimAt, h.name.equals(lastHub)); if (q == NADA) { motivo = busy ? "em corrida" : "esperando: parado há " + parado / 60_000L + " min, última oferta há " + (seco == Long.MAX_VALUE ? "muito tempo" : seco / 60_000L + " min") + ", " + h.name + " a " + String.format(Locale.ROOT, "%.1f", d) + " km" + (lastAt > 0 ? ", última dica há " + (now - lastAt) / 60_000L + " min" : ""); return; } motivo = "falou";
            String f = q == SAIA ? "Atenção: você está parado em " + l.nome + ". Melhor sair daí. Vá para " + h.name : q == FIQUE ? "Aqui perto já é ponto bom: " + h.name + ". Pode esperar" : frase(h) + ", uns " + Math.max(1, Math.round(d * 1.35)) + " quilômetros"; // 5.261: distância de rua, aproximada
            if (q == SAIA) ruimAt = now; lastHub = h.name; lastAt = now; Voz.say(c, f, true); if (q != FIQUE) notificar(c, h, d);
            Trail.log(c.getFilesDir(), "poa", "voz: " + f + " (" + String.format(Locale.ROOT, "%.1f", d) + " km, parado há " + parado / 60_000L + " min)");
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
