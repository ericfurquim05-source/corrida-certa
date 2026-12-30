package br.com.corridacerta;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * 5.270 (Eric, 30/12 07:12: "quando eu tiver 1 km perto do destino, pode liberar o bloqueio do VPN... vou aproveitar mais oportunidades no caminho, principalmente do Rota").
 * Faltando 1 km para o destino, com o passageiro a bordo, devolve a internet dos outros apps, e a oferta deles com busca curta pode ser aceita pela régua (o encaixe).
 * Dois jeitos de saber: a distância até o endereço do destino no mapa, e o km já rodado desde o aceite contra o km da oferta (busca + viagem).
 * Sem certeza de qual é a corrida, não solta: o bloqueio segue até o fim, como antes.
 */
public final class Chegando {
    private Chegando() {}
    public static final String PREF_ON = "solta_1km_5270"; public static final double FALTA_KM = 1.0; static final long MIN_MS = 3 * 60_000L;
    static boolean ligado(Context c) { try { return Store.prefs(c).getBoolean(PREF_ON, true); } catch (Throwable t) { return true; } }

    /** Pura: já embarcou? Rodou a busca e mais um pedaço da viagem. rodado -1 = não sabe. */
    public static boolean embarcado(double rodado, double busca, double viagem) { return rodado >= 0 && viagem > 0 && busca >= 0 && rodado >= busca + Math.min(viagem * 0.4, 2.0); }
    /**
     * Pura: falta 1 km ou menos? dKm = distância até o destino no mapa (-1 = não achou). Com o mapa: a até 1 km e já embarcado.
     * Sem o mapa, ou se o mapa errou o ponto: pelo km rodado (busca + viagem da oferta).
     */
    public static boolean perto(double dKm, double rodado, double busca, double viagem, long corridaMs) {
        if (corridaMs < MIN_MS || !embarcado(rodado, busca, viagem)) return false;
        double falta = busca + viagem - rodado; if (dKm >= 0) return dKm <= FALTA_KM || falta <= -0.5; return falta <= FALTA_KM;
    }

    private static volatile long soltou, vistoEm; private static volatile String como = "";
    /** Pura: é a mesma corrida que mudou de "aceita" para "viagem vista na tela"? Então o km continua do aceite. */
    public static boolean mesma(boolean eraProvisoria, boolean agoraProvisoria, String appAntes, String app, long antes, long since) { return eraProvisoria && !agoraProvisoria && app.equals(appAntes) && antes > 0 && since >= antes - 5000 && since - antes < Busy.ACEITE_NAV_MS; }
    /** Km rodado desde o aceite desta corrida; -1 se o app não viu o começo. */
    private static double rodado(Context c, long since, String app, boolean prov, long now) {
        SharedPreferences p = Store.prefs(c); double km = Geo.kmToday(c); long antes = p.getLong("chega_since", 0);
        if (antes != since && mesma(p.getBoolean("chega_prov", false), prov, p.getString("chega_app", ""), app, antes, since)) p.edit().putLong("chega_since", since).putBoolean("chega_prov", false).apply();
        else if (antes != since) { boolean viu = now - since < 90_000L; p.edit().putBoolean("chega_prov", prov).putString("chega_app", app).apply(); p.edit().putLong("chega_since", since).putFloat("chega_km", viu ? (float) km : -1f).apply(); return viu ? 0 : -1; }
        float b = p.getFloat("chega_km", -1f); return b < 0 || km < b - 0.01 ? -1 : km - b;
    }
    /** Chamado pelo corte a cada conferida, com a corrida que está valendo. */
    static boolean confere(Context c, long since, boolean rota, boolean r99, boolean uber, boolean prov, long now) {
        if (since <= 0) { soltou = 0; return false; }
        double r = rodado(c, since, rota ? "rota" : r99 ? "99" : "uber", prov, now); if (!ligado(c)) return false;
        if (soltou == since) { vistoEm = now; return true; } // já soltou nesta corrida: não corta de novo
        if (prov) return false;
        double busca = -1, viagem = -1; double[] dest = null;
        try {
            if (rota) { String t = Rota77App.ledger(c).activeRideText(now); double[] l = Tempo.legs(t); if (l == null) return false; busca = l[2]; viagem = l[3]; if (embarcado(r, busca, viagem)) dest = Geo.destRota(c, t); }
            else if (r99) { if (!Busy.ride99Firme()) return false; String t = Busy.ride99Text(); double[] l = Tempo.legs(t); if (l == null) return false; busca = l[2]; viagem = l[3]; if (embarcado(r, busca, viagem)) { double[] pos = Busy.ride99Pos(); dest = Geo.dest99(c, t, pos[0], pos[1], busca); } }
            else if (uber) { double[] k = Uber.kmAtual(); if (k == null) return false; busca = k[0]; viagem = k[1]; }
        } catch (Throwable t) { return false; }
        double d = dest != null && dest.length >= 2 && Geo.live() && !Double.isNaN(Geo.lat) ? Geo.distKm(Geo.lat, Geo.lon, dest[0], dest[1]) : -1;
        if (!perto(d, r, busca, viagem, now - since)) return false;
        soltou = since; vistoEm = now; como = d >= 0 && d <= FALTA_KM ? "a " + Geo.km1(d) + " km do destino" : "rodou " + Geo.km1(r) + " de " + Geo.km1(busca + viagem) + " km"; return true;
    }
    static String como() { return "chegando: " + como; }
    /** Está nos últimos 1 km de uma corrida agora? */
    static boolean agora(long now) { return soltou > 0 && now - vistoEm < 15_000L; }
    /** Pura: a oferta do outro app encaixa? Busca lida e de até 2 km. */
    public static boolean buscaOk(double busca) { return busca >= 0 && busca <= Geo.NEAR_KM; }
    /** O outro app pode aceitar esta oferta agora? Nunca se já aceitou a próxima. */
    static boolean pode(Context c, boolean noRota, double busca, long now) {
        try { if (!agora(now) || !Geo.crossOn(c) || !buscaOk(busca) || Busy.justAccepted99(now)) return false;
            return noRota ? !Busy.inRota(c, now) && !Busy.pendingAsk99(now) : !Busy.in99(c.getFilesDir(), now); } catch (Throwable t) { return false; }
    }
}
