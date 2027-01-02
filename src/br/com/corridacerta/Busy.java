package br.com.corridacerta;

import android.content.Context;
import java.io.File;
import org.json.JSONObject;

/**
 * 5.08: corrida em andamento numa plataforma pausa o aceite e a negociação automáticos da outra.
 * Volta sozinho quando a corrida termina (ou, se o fim não for visto, depois de um tempo sem a tela da viagem).
 */
public final class Busy {
    private Busy() {}
    static final long MAX_RIDE_MS = 90 * 60_000L;
    private static volatile long ride99Since, ride99Seen, releasedAt = -1; private static volatile boolean init99;
    static final long SEEN_MS = 20 * 60_000L;

    public static boolean enabled(Context c) {
        try {
            if (releasedAt < 0) releasedAt = Store.prefs(c).getLong("pausa_liberada", 0);
            return true; // 5.149 (Eric, 08/12 20:39: "aceitando 2 corridas ao mesmo tempo, isso nunca pode acontecer. Nunca."): a trava estava desligada (botão de um toque no Ajustes). Agora não desliga mais.
        } catch (Throwable t) { return true; }
    }

    /** 5.09: botão "Liberar agora": ignora a corrida em andamento; a próxima corrida que começar pausa de novo. */
    public static long releasedAt() { return Math.max(0, releasedAt); }
    public static void release(Context c) {
        releasedAt = System.currentTimeMillis();
        try { Store.prefs(c).edit().putLong("pausa_liberada", releasedAt).apply(); } catch (Throwable ignored) { }
    }

    /** Texto do que está pausado agora, ou null. */
    public static String status(Context c) {
        if (!enabled(c)) return null;
        long now = System.currentTimeMillis();
        if (inRota(c, now)) return onlyAsk(c, now) ? "99 pausada: " + ASK_WHY : "99 pausada: corrida do Rota 77 em andamento";
        if (in99(c.getFilesDir(), now)) return "Rota 77 pausado: corrida da 99 em andamento";
        return null;
    }

    /** Receipt99 avisa a cada gravação se tem corrida da 99 em andamento. */
    // 5.13: texto da oferta da 99 aceita (para saber o destino da corrida da 99 em andamento)
    private static volatile String last99Text = "", accepted99Text = "", ride99Text = ""; private static volatile long last99At, accepted99At;
    public static void saw99Offer(String text, long now) { if (text != null && !text.isEmpty()) { try { Zonas.offer("99", text.substring(0, Math.min(60, text.length())), now); } catch (Throwable ignored) { } last99Text = text; last99At = now; last99Lat = Geo.live() ? Geo.lat : Double.NaN; last99Lon = Geo.lon; } }
    /** 5.146: onde o carro estava quando a oferta da corrida da 99 em andamento apareceu (para saber qual endereço é o destino). */
    private static volatile double last99Lat = Double.NaN, last99Lon, ride99Lat = Double.NaN, ride99Lon;
    public static double[] ride99Pos() { return new double[]{ride99Lat, ride99Lon}; }
    public static long ride99Since() { return ride99Since; }
    public static void accepted99(String text, long now) { if (text != null && !text.isEmpty()) { accepted99Text = text; accepted99At = now; last99Lat = Geo.live() ? Geo.lat : Double.NaN; last99Lon = Geo.lon; } }
    /** Texto da oferta da corrida da 99 em andamento (para o destino), ou "". */
    public static String ride99Text() { return ride99Text; }
    /** 5.271: a oferta que acabou de ser aceita, enquanto a tela da viagem ainda não foi reconhecida. */ static String aceita99Text(long now) { return accepted99At > 0 && now - accepted99At < 15 * 60_000L ? accepted99Text : ""; }
    /** 5.86 (Eric, 02/12 19:07): UMA corrida por vez, sem exceção. Aceitou na 99 = 3 min sem aceitar nada (nem Rota nem outra 99) até a tela da viagem aparecer;
     *  pediu valor na 99 = 60 s sem aceitar o Rota (o passageiro pode aceitar o pedido e cair duas corridas juntas). */
    private static volatile long real99At, ask99At;
    public static void acceptedReal99(long now) { acceptedReal99(now, 0); }
    /** 5.135: aceite na 99 (do app ou na mão) trava o Rota como um pedido: até a 99 mostrar outra oferta, a corrida aparecer ou 25 min (antes eram só 3 min). */
    public static void acceptedReal99(long now, long cents) { real99At = now; ask99At = now; askOffer = cents; askAsked = cents; }
    public static void asked99(long now) { ask99At = now; }
    /** 5.158: a corrida da 99 foi cancelada / acabou sem recibo: solta o aceite recente e o pedido (a internet volta). */
    public static void cancelled99() { nav99At = 0; real99At = 0; ask99At = 0; }
    /** 5.133 (Eric, 07/12 19:08: pediu R$11,11 na 99, o passageiro aceitou, e às 19:15 o Rota aceitou outra por cima):
     *  depois de um pedido, o Rota fica travado até a 99 mostrar outra oferta (o pedido não pegou), a corrida da 99 aparecer
     *  (aí vale a corrida em andamento) ou 25 min. Antes eram só 90 s, e a tela da viagem da 99 pode não aparecer (navegação por cima). */
    static final long ASK_MAX_MS = 25 * 60_000L, ASK_MIN_MS = 20_000L;
    private static volatile long askOffer, askAsked, askFreeAt;
    public static void askValues(long offer, long asked) { askOffer = offer; askAsked = asked; }
    /** Outra oferta da 99 na tela depois do pedido = o pedido não virou corrida. */
    public static void saw99Price(long cents, long now) {
        // 5.149: o valor que ficou no pedido pode passar um pouco do alvo (toques de +R$0,50: alvo R$10,00, pediu R$10,43); entre a oferta e o pedido + R$1,50 é a mesma corrida
        long lo = Math.min(askOffer, askAsked) - 5, hi = Math.max(askOffer, askAsked) + 150;
        if (ask99At > 0 && now - ask99At > ASK_MIN_MS && cents > 0 && (cents < lo || cents > hi)) askFreeAt = now;
        if (cents > 0 && (cents < lo || cents > hi) && outraDepois(real99At, nav99At, home99Em, ride99Since, now)) { cancelled99(); home99N = 0; Pegou.nao("outra oferta na tela"); } // 5.295
    }
    /** 5.295. Pura: aceite sem navegação nem tela da viagem, a 99 já voltou para "Buscando" e 20 s depois mostra outra oferta: o aceite não pegou (em 02/01 a trava teria barrado a seguinte, de R$13,79). */
    public static boolean outraDepois(long aceite, long nav, long casa, long viagem, long now) { return aceite > 0 && viagem == 0 && nav < aceite - 1000 && casa > aceite + 8_000L && now - aceite > 20_000L && now - aceite < ACEITE_MS; }
    /** 5.295: a 99 mostrou que a corrida existe (navegação ou tela da viagem)? Só o toque em Aceitar não basta para gravar. */
    static boolean certa99(long now) { return ride99Since > 0 || nav99At > 0 && nav99At >= real99At - 1000 && now - nav99At < ACEITE_NAV_MS; }
    /** 5.206 (Eric, 15/12 16:44: "vi corrida a R$3 o km e ele não aceitou"): aceite na lista "Solicitações / escolha uma" é só um lance; se a lista continua
     *  mostrando ofertas, ninguém escolheu ainda. Lá a trava do aceite dura 20 s, não 3 min. */
    public static volatile boolean list99; public static final long LIST_LOCK_MS = 20_000L;
    /** Pura: o texto aceito era da lista de solicitações (negocia)? */
    public static boolean isList99(String t) { String n = t == null ? "" : Receipt99.normalized(t); return n.contains("escolha uma") || n.contains("solicitacoes"); }
    public static boolean justAccepted99(long now) { return real99At > 0 && now - real99At < travaAceite(list99, nav99At > 0 && nav99At >= real99At - 1000) && real99At > releasedAt; }
    public static boolean pendingAsk99(long now) { return ask99At > 0 && now - ask99At < ASK_MAX_MS && ask99At > releasedAt && askFreeAt < ask99At; } // 5.94: 90 s (03/12 16:54: pediu na 99 e o Rota aceitou 15 s depois)

    /** 5.264: hora do último aceite na 99 (do app ou na mão). */
    public static long aceite99At() { return real99At; }
    private static volatile long home99Em; private static volatile int home99N;
    /** 5.264: a 99 voltou pra "Buscando" sem corrida aberta: o aceite não pegou (ou o pedido não foi aceito). Antes os outros apps ficavam 3 min sem internet, e o Rota até 25 min travado. */
    static String home99(long now) {
        if (ride99Since > 0) { home99N = 0; return null; } Pegou.casa(now); if (now - home99Em > 60_000L) home99N = 0; if (home99N == 0 || now - home99Em >= 1500L) { home99N++; home99Em = now; }
        boolean ac = justAccepted99(now); if (!naoPegou(ac, real99At, pendingAsk99(now) ? ask99At : 0, home99N, now)) return null;
        cancelled99(); home99N = 0; return ac ? "o aceite da 99 não virou corrida (voltou pra Buscando): solta os outros apps" : "o pedido na 99 não foi aceito (voltou pra Buscando): solta o Rota"; }
    /** 5.264: o aviso fixo de navegação da 99 aparece quando a corrida começa (29/12: 13:16, 14:03, 14:19), antes de o app ver a tela da viagem (1 a 3 min depois). */
    private static volatile long nav99At, fim99At;
    static boolean nav99(long now) { if (ride99Since > 0 || now - fim99At < 60_000L || nav99At > 0 && now - nav99At < ACEITE_NAV_MS && real99At > releasedAt) return false; nav99At = now; if (!justAccepted99(now)) real99At = now; home99N = 0; Pegou.sim(); return true; }
    /** Pura: por quanto tempo o aceite na 99 segura os outros apps sem ver a tela da viagem: lance na lista 20 s; aceite 6 min (era 3: em 29/12 13:18 a internet voltou no meio da busca); com o aviso de navegação 12 min. */
    public static final long ACEITE_MS = 6 * 60_000L, ACEITE_NAV_MS = 12 * 60_000L;
    public static long travaAceite(boolean lista, boolean navegando) { return navegando ? ACEITE_NAV_MS : lista ? LIST_LOCK_MS : ACEITE_MS; }
    private static volatile boolean ride99Firme; static boolean ride99Firme() { return ride99Firme; }
    static void saiuHome99() { home99N = 0; }
    /** Pura: 4 leituras seguidas da tela inicial, 25 s depois do aceite ou 45 s depois do pedido. */
    public static boolean naoPegou(boolean aceitou, long aceiteAt, long pedidoAt, int leituras, long now) { if (leituras < 4) return false; if (aceitou) return aceiteAt > 0 && now - aceiteAt >= 25_000L; return pedidoAt > 0 && now - pedidoAt >= 45_000L; }

    static void note99(JSONObject active) {
        init99 = true;
        long since = active == null ? 0 : Math.max(1, active.optLong("confirmed_at"));
        if (since != ride99Since) {
            long now = System.currentTimeMillis();
            ride99Text = since == 0 ? "" : now - accepted99At < 5 * 60_000L ? accepted99Text : now - last99At < 3 * 60_000L ? last99Text : "";
            ride99Firme = since > 0 && !ride99Text.isEmpty() && (now - accepted99At < 5 * 60_000L || now - last99At < 75_000L); // 5.270: a oferta é mesmo a desta corrida (na lista podia ser outra)
            ride99Lat = ride99Text.isEmpty() ? Double.NaN : last99Lat; ride99Lon = last99Lon;
            if (!ride99Text.isEmpty()) Geo.prefetch(ride99Text);
        }
        if (since > 0 && since != ride99Since && init99) Pegou.sim(); // 5.295
        if (since > 0 && since != ride99Since && active != null) { try { Ultima.started(CopilotService.instance, "99", active.optLong("price_cents"), -1, -1, ride99Text); } catch (Throwable ignored) { } } // 5.170: aceite na mão também vai pro Dados da corrida
        if (since > 0 && since != ride99Since) { try { CopilotService s = CopilotService.instance; if (s != null && enabled(s) && inRota(s, System.currentTimeMillis())) conflict(System.currentTimeMillis()); } catch (Throwable ignored) { } } // 5.135
        if (ride99Since > 0 && since == 0) { fim99At = System.currentTimeMillis(); if (real99At <= ride99Since + 60_000L) { real99At = 0; nav99At = 0; } } // 5.264: acabou: o aceite dela não segura mais nada
        ride99Since = since;
        if (since > 0 && ask99At > 0 && since >= ask99At - 5000) askFreeAt = Math.max(askFreeAt, since); // 5.133: o pedido virou a corrida em andamento: daqui em diante vale o in99
        ride99Seen = active == null ? 0 : Math.max(ride99Since, active.optLong("trip_seen_at"));
    }

    public static boolean in99(File dir, long now) {
        if (!init99) { try { note99(new Receipt99(dir).snapshot().optJSONObject("active")); } catch (Throwable t) { init99 = true; } }
        long s = ride99Since;
        // 5.11: além de no máximo 90 min, a tela da viagem da 99 tem que ter aparecido nos últimos 20 min (fim não visto não trava o Rota)
        return s > 0 && now - s < MAX_RIDE_MS && now - ride99Seen < SEEN_MS && s > releasedAt;
    }

    /** Para o código antigo (negociação do Rota 77): pode agir? Não, se tiver corrida da 99 em andamento. */
    public static boolean rotaAllowed(Context c) { try { long now = System.currentTimeMillis(); return !(enabled(c) && (in99(c.getFilesDir(), now) || justAccepted99(now) || pendingAsk99(now) || inRota(c, now))); } catch (Throwable t) { return true; } }

    public static boolean inRota(Context c, long now) {
        try {
            Rota77Ledger l = Rota77App.ledger(c); long s = l.activeRideSince(now); if (s > 0 && s > releasedAt) return true;
            // 5.135 (Eric, 07/12 20:49: o app aceitou R$15,61 no Rota com a 99 na frente; a tela da viagem do Rota nunca apareceu,
            // então a 99 seguiu negociando às 20:56 e 20:58): o toque no aceitar do Rota já conta como corrida do Rota até resolver.
            long tap = Math.max(l.pendingTapSince(now), rotaManualAt); if (tap > 0 && l.lastConfirmedAt() >= tap - 5000) tap = 0;
            if (tapPending(tap, rotaOfferAt, releasedAt, now)) return true;
            return askPending(rotaAskAt, rotaOfferAt, releasedAt, l.lastConfirmedAt(), now);
        } catch (Throwable t) { return false; }
    }
    /** 5.135: toque no aceitar do Rota sem a tela da viagem: vale por até 15 min, até a viagem aparecer ou até o Rota mostrar outra oferta (1 min depois do toque). */
    public static final long ROTA_TAP_MS = 15 * 60_000L;
    private static volatile long rotaManualAt, rotaOfferAt, conflictAt;
    public static void rotaManualTap(long now) { rotaManualAt = now; }
    /** 5.190 (Eric, 11/12 11:44: a 99 recusou duas vezes uma de R$12,17 a R$2,97/km "corrida do Rota em andamento" — era a proposta de R$28,60
     *  no Rota esperando o passageiro, que travava a 99 por até 15 min). Proposta enviada trava só 5 min: as aceitas no histórico vieram em 12 s a 4,8 min. */
    public static final long ROTA_ASK_MS = 5 * 60_000L;
    private static volatile long rotaAskAt;
    public static void rotaAsked(long now) { rotaAskAt = now; }
    /** Pura (testável): proposta do Rota ainda pode virar corrida? */
    public static boolean askPending(long askAt, long lastOfferAt, long released, long lastConfirmed, long now) {
        return askAt > 0 && askAt > released && now >= askAt && now - askAt < ROTA_ASK_MS && !(lastOfferAt > askAt + 60_000L) && lastConfirmed < askAt - 5000;
    }
    /** A trava do Rota agora é só a proposta esperando o passageiro (sem corrida nem toque no aceitar). */
    public static boolean onlyAsk(Context c, long now) {
        try { Rota77Ledger l = Rota77App.ledger(c); if (l.activeRideSince(now) > 0) return false;
            long tap = Math.max(l.pendingTapSince(now), rotaManualAt); if (tap > 0 && l.lastConfirmedAt() >= tap - 5000) tap = 0;
            if (tapPending(tap, rotaOfferAt, releasedAt, now)) return false;
            return askPending(rotaAskAt, rotaOfferAt, releasedAt, l.lastConfirmedAt(), now);
        } catch (Throwable t) { return false; }
    }
    public static final String ASK_WHY = "proposta no Rota esperando o passageiro (até 5 min)";
    public static void rotaOfferSeen(long now) { try { if (now - rotaOfferAt > 30_000L) Zonas.offer("Rota", String.valueOf(now / 30_000L), now); } catch (Throwable ignored) { } rotaOfferAt = now; }
    /** 5.146: o encaixe entre apps liberou uma oferta (chegando no destino da corrida da outra plataforma). */
    static final long ENCAIXE_MS = 15 * 60_000L; private static volatile long encaixeAt;
    public static void encaixe(long now) { encaixeAt = now; }
    /** O encaixe acabou de liberar (as travas finais do aceite deixam passar). */
    public static boolean encaixeNow(long now) { return encaixeAt > 0 && now - encaixeAt < 20_000L; }
    /** Pura (testável). */
    public static boolean tapPending(long tapAt, long lastOfferAt, long released, long now) { return tapAt > 0 && tapAt > released && now >= tapAt && now - tapAt < ROTA_TAP_MS && !(lastOfferAt > tapAt + 60_000L); }
    /** 5.135: corrida nas duas plataformas ao mesmo tempo: avisa na hora (uma vez a cada 2 min) para cancelar uma. */
    public static boolean conflict(long now) {
        if (encaixeAt > 0 && now - encaixeAt < ENCAIXE_MS) return false; // 5.146: foi encaixe entre apps (chegando no destino): não é erro
        if (now - conflictAt < 120_000L) return false; conflictAt = now;
        try { CopilotService s = CopilotService.instance; if (s != null) { Trail.log(s.getFilesDir(), "uma por vez", "corrida na 99 e no Rota ao mesmo tempo"); Voz.say(s, "Atenção: corrida na 99 e no Rota ao mesmo tempo. Cancela uma."); } } catch (Throwable ignored) { }
        return true;
    }
}
