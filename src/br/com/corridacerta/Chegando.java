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
    private static volatile long acompanha, avisado; private static volatile boolean acompanhaProv; private static volatile String acompanhaApp = "", situacao = "sem corrida";
    /** Desde quando é a corrida que está sendo acompanhada (0 = nenhuma). */
    static long acompanhando() { return acompanha; }
    static String situacao() { return situacao; }
    private static boolean nao(Context c, long since, String porque) { situacao = porque; return false; }
    /** Chamado pelo corte a cada conferida, com a corrida que está valendo. */
    static boolean confere(Context c, long since, boolean rota, boolean r99, boolean uber, boolean prov, long now) {
        if (since <= 0) { if (acompanha > 0) fim(c); acompanha = 0; return nao(c, 0, "sem corrida"); }
        String app = rota ? "rota" : r99 ? "99" : "uber"; boolean outra = (rota ? 1 : 0) + (r99 ? 1 : 0) + (uber ? 1 : 0) > 1; // aceitou esta no fim da outra, que ainda não acabou
        if (acompanha != since) { // corrida nova, a não ser que seja o mesmo aceite que agora apareceu na tela
            if (!(acompanha > 0 && mesma(acompanhaProv, prov, acompanhaApp, app, acompanha, since))) { Falta.nova(outra); soltou = 0; } else if (soltou == acompanha) soltou = since;
            acompanha = since; acompanhaProv = prov; acompanhaApp = app;
        }
        if (Falta.estado.encaixe && !outra) Falta.nova(false); // a outra acabou: a tela agora é desta
        double r = rodado(c, since, app, prov, now); if (!ligado(c)) return nao(c, since, "desligado nos ajustes");
        if (soltou == since) { vistoEm = now; return true; } // já soltou nesta corrida: não corta de novo
        double busca = -1, viagem = -1; double[] dest = null; boolean certa = !prov;
        try {
            if (rota) { String t = Rota77App.ledger(c).activeRideText(now); double[] l = Tempo.legs(t); if (l != null) { busca = l[2]; viagem = l[3]; if (certa && embarcado(r, busca, viagem)) dest = Geo.destRota(c, t); } }
            else if (r99) { certa &= Busy.ride99Firme(); String t = Busy.ride99Since() > 0 ? Busy.ride99Text() : Busy.aceita99Text(now); double[] l = certa || prov ? Tempo.legs(t) : null; if (l != null) { busca = l[2]; viagem = l[3]; if (certa && embarcado(r, busca, viagem)) { double[] pos = Busy.ride99Pos(); dest = Geo.dest99(c, t, pos[0], pos[1], busca); } } }
            else if (uber) { double[] k = Uber.kmAtual(); if (k != null) { busca = k[0]; viagem = k[1]; } }
        } catch (Throwable t) { situacao = "erro: " + t; }
        // 5.271: primeiro o que a tela da navegação mostra
        if (!(rota && prov)) Falta.olha(CopilotService.instance, busca, viagem, r, now);
        Falta.Estado e = Falta.estado;
        if (Falta.chegou()) { como = "a tela mostra " + Geo.km1(e.ultima) + " km para o destino"; return solta(since, now); }
        if (e.fresca(now)) return nao(c, since, "a tela mostra " + Geo.km1(e.ultima) + " km" + (e.bordo ? "" : ", mas ainda não sei se o passageiro embarcou"));
        // sem o número na tela: pela conta, como na 5.270
        if (!certa || viagem <= 0) return nao(c, since, "sem o km na tela e sem certeza da oferta desta corrida");
        double b = busca + (e.encaixe ? 1 : 0), d = dest != null && dest.length >= 2 && Geo.live() && !Double.isNaN(Geo.lat) ? Geo.distKm(Geo.lat, Geo.lon, dest[0], dest[1]) : -1;
        if (!perto(d, r, b, viagem, now - since)) return nao(c, since, "sem o km na tela; rodado " + Geo.km1(r) + " de " + Geo.km1(b + viagem) + " km, no mapa " + Geo.km1(d));
        como = d >= 0 && d <= FALTA_KM ? "a " + Geo.km1(d) + " km do destino" : "rodou " + Geo.km1(r) + " de " + Geo.km1(b + viagem) + " km"; return solta(since, now);
    }
    private static boolean solta(long since, long now) { soltou = since; vistoEm = now; situacao = "soltou: " + como; return true; }
    /** Acabou a corrida sem ter soltado antes: deixa escrito o porquê. */
    private static void fim(Context c) { try { if (soltou == 0 && ligado(c)) Trail.log(c.getFilesDir(), "corte de internet", "não soltou faltando 1 km: " + situacao); } catch (Throwable ignored) { } soltou = 0; }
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
