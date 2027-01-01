package br.com.corridacerta;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.graphics.Rect;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 5.153 (Eric, 08/12 21:39, print do Uber: "UberX R$ 8,01 ★5,00 · 5 min (2.0 km) Rua Cristiano Grun, Floresta · 8 minutos (4.3 km) rst-453…
 * Aceitar", com um X em cima à direita): "igual a 99: se não tem interesse, aperta o xizinho; a gente tem que recusar mais rápido".
 * O Uber é valor fixo: mesma regra da 99 sem Negocia (R$1/min ou a regra do km, o mais perto; bairro longe os dois; mercado/bairro da lista;
 * local perigoso = X). Paga: toca em Aceitar. Não paga: toca no X na hora. Uma corrida por vez: com corrida (ou pedido) no Rota ou na 99,
 * não aceita (o X das ruins continua).
 */
public final class Uber {
    private Uber() {}
    public static final String PREF = "uber_auto", PKG = "com.ubercab.driver";
    private static final Pattern PRICE = Pattern.compile("r\\$\\s*(\\d{1,3}(?:\\.\\d{3})*,\\d{2})");
    private static String lastKey = ""; private static long lastKeyAt, lastRun;
    private static volatile long uberUntil, uberSince; private static volatile String uberText = "";

    public static boolean on(android.content.Context c) { try { return Store.prefs(c).getBoolean(PREF, true); } catch (Throwable t) { return false; } }
    static boolean isUber(CharSequence p, android.content.Context c) {
        if (p == null) return false; String s = p.toString();
        if (s.equals(PKG)) return true;
        try { String x = Store.prefs(c).getString("pkg_uber", null); return x != null && s.equals(x.trim()); } catch (Throwable t) { return false; }
    }
    /** Corrida do Uber aceita pelo app: trava o Rota e a 99 pelo tempo da corrida (busca + viagem) + 8 min, no máximo 75 min. */
    public static boolean inRide(long now) { return uberUntil > now && uberSince > Busy.releasedAt(); }
    /** 5.264: quando esta corrida começou de verdade (o "Liberar/Forçar" vale até ela acabar; a próxima corta de novo). */
    private static volatile long comecou; public static long rideSince() { return comecou > 0 ? comecou : uberSince; }
    public static void accepted(long now, double minutes, String text) { if (lastSeen != null) { chosen = lastSeen; chosenAt = now; } uberSince = now; comecou = now; uberUntil = now + Math.min(75, Math.max(15, Math.round(minutes) + 8)) * 60_000L; uberText = text == null ? "" : text; }
    public static void release() { uberUntil = 0; }
    // 5.156: corrida do Uber feita (pelo app ou na mão) entra sozinha nos ganhos quando a tela "Como foi a viagem?" aparece
    /** 5.270: {busca, viagem} em km da corrida em andamento, ou null se o app não leu a oferta. */
    static double[] kmAtual() { Offer o = chosen; return o == null || !(o.tripKm > 0) || o.pickupKm < 0 || comecou <= 0 || Math.abs(chosenAt - comecou) > 5 * 60_000L ? null : new double[]{o.pickupKm, o.tripKm}; }
    private static volatile Offer lastSeen, chosen; private static volatile long lastSeenAt, chosenAt, tripAt, savedAt;
    /** Toda oferta lida do Uber (a última antes da viagem começar é a que ele pegou, se foi na mão). */
    public static void seen(Offer o, long now) { lastSeen = o; lastSeenAt = now; try { Zonas.offer("Uber", o.cents + "|" + Math.round(o.km() * 10), now); } catch (Throwable ignored) { } }
    private static final Pattern TRIP = Pattern.compile("aguardando usuario|(?:iniciar|finalizar|concluir|encerrar) (?:uber|comfort|black|electric|viagem|corrida)|viagem em dinheiro|encontro com|deslize para|chegou ao local|buscar o usuario");
    /** 5.264: o botão de terminar apareceu nesta corrida (passageiro a bordo). */
    private static final Pattern FIM = Pattern.compile("(?:finalizar|concluir|encerrar) (?:uber|comfort|black|electric|viagem|corrida)|deslize para (?:finalizar|concluir|encerrar)");
    private static volatile long fimAt, homeAt; private static volatile int homeN;
    /** 5.264 (antes eram 4 min parado na tela inicial até a internet dos outros voltar). Pura: já viu o botão de terminar nesta corrida e a tela inicial continua por 20 s, em 3 leituras: acabou. */
    public static boolean acabou(long fimAt, long since, long tripAt, long homeAt, int homeN, long now) { return fimAt > 0 && fimAt >= since && homeAt >= tripAt && homeN >= 3 && now - homeAt >= 20_000L; }
    /** Telas da viagem do Uber (leitura de tela): trava os outros apps enquanto aparecem (aceite na mão também). */
    public static void screen(CopilotService s, String joinedNorm, long now) {
        if (FIM.matcher(joinedNorm).find()) fimAt = now; if (TRIP.matcher(joinedNorm).find() || !joinedNorm.contains("voce esta online")) homeN = 0; else { if (homeN == 0) homeAt = now; homeN++; if (!inRide(now) && homeN >= 3 && now - homeAt >= 20_000L) comecou = 0; } // 5.264
        if (TRIP.matcher(joinedNorm).find()) {
            if (now - tripAt > 30 * 60_000L || tripAt < savedAt) { if (chosen == null && lastSeen != null && now - lastSeenAt < 5 * 60_000L) { chosen = lastSeen; chosenAt = lastSeenAt; }
                Offer ch = chosen; if (ch != null && now - chosenAt < 5 * 60_000L) try { Ultima.started(s, "Uber", ch.cents, ch.km(), ch.minutes(), ch.text); } catch (Throwable ignored) { } } // 5.170: corrida do Uber no Dados da corrida
            if (now - tripAt > 30 * 60_000L || tripAt < savedAt) { if (lastSeen == null || now - lastSeenAt > 5 * 60_000L) log(s, "corrida começou sem a oferta ter sido lida • " + UberReader.estadoLeitura(now) + " • janelas: " + UberReader.windowsDesc(s)); // 5.234
                try { Online.rideStarted(s.getFilesDir(), now); } catch (Throwable ignored) { } // 5.222: corrida do Uber liga o turno
            }
            try { Jornada.work(s, now); } catch (Throwable ignored) { } // 5.222: viagem do Uber é trabalho (tira da pausa)
            if (comecou <= 0 || now - tripAt > 30 * 60_000L && now - comecou > 30 * 60_000L || comecou < savedAt) comecou = now;
            tripAt = now; if (uberUntil < now + 10 * 60_000L) { if (!inRide(now)) uberSince = now; uberUntil = now + 10 * 60_000L; }
        }
        if (joinedNorm.contains("como foi a viagem") || joinedNorm.contains("avaliar usuario")) finished(s, now);
        else if (inRide(now) && (joinedNorm.contains("viagem cancelada") || joinedNorm.contains("cancelou a viagem") || (joinedNorm.contains("voce esta online") && !TRIP.matcher(joinedNorm).find() && (homeEnds(tripAt, uberSince, now) || acabou(fimAt, uberSince, tripAt, homeAt, homeN, now))))) {
            release(); comecou = 0; chosen = null; log(s, "corrida do Uber encerrada (cancelada ou voltou pra tela inicial): internet de volta"); } // 5.158
    }
    /** 5.208 (Eric, 16/12 06:10: "o VPN não está funcionando"; 15/12 21:56 aceitou no Uber e 73 s depois a internet voltou): a tela inicial do Uber
     *  ("você está online") só encerra a corrida depois de 4 min sem nenhuma tela da viagem. Cancelamento continua soltando na hora. Pura. */
    public static final long HOME_END_MS = 240_000L;
    public static boolean homeEnds(long tripAt, long since, long now) { return now - Math.max(tripAt, since) > HOME_END_MS; }
    static void finished(CopilotService s, long now) {
        Offer o = chosen; long at = chosenAt;
        boolean ride = o != null && now - at < 3 * 3600_000L && at > savedAt && (tripAt > at || inRide(now));
        if (!ride) return;
        String key = o.cents + "|" + Math.round(o.pickupKm * 10) + "|" + Math.round(o.tripKm * 10) + "|" + (at / 60_000L);
        boolean somar = Ganhos.lido(s, Conecta.UBER) < 0; // 5.187: com o ganho lido da tela do Uber, não soma em cima (só guarda no Histórico)
        try { if (new Receipt99(s.getFilesDir()).addUberRide(Rota77Ledger.day(now), key, o.cents, o.km(), now, o.text, at, somar)) log(s, (somar ? "corrida do Uber salva nos ganhos e no Histórico: " : "corrida do Uber salva no Histórico (o ganho vem da tela do Uber): ") + money(o.cents) + " (" + String.format(new Locale("pt", "BR"), "%.1f", o.km()) + " km)"); } catch (Throwable t) { log(s, "não salvou a corrida do Uber: " + t); }
        savedAt = now; chosen = null; release();
    }
    /** Corrida ou pedido em andamento em outra plataforma (ou do próprio Uber): não aceita. */
    /** 5.192 (Eric, 11/12 18:29: as corridinhas boas de R$13 vieram no fim de uma viagem do Uber e o app disse "em corrida"):
     *  ocupado só com Rota ou 99. A próxima corrida do próprio Uber (fila do fim da viagem) é avaliada e falada normal. */
    public static boolean busyOther(CopilotService s, long now) { return Busy.enabled(s) && (Busy.inRota(s, now) || Busy.in99(s.getFilesDir(), now) || Busy.justAccepted99(now) || Busy.pendingAsk99(now)); }
    public static boolean busy(CopilotService s, long now) { return Busy.enabled(s) && (Busy.inRota(s, now) || Busy.in99(s.getFilesDir(), now) || Busy.justAccepted99(now) || Busy.pendingAsk99(now) || inRide(now)); }

    /** Uma oferta lida do Uber. */
    public static final class Offer { public long cents = -1; public double pickupMin, tripMin, pickupKm, tripKm; public String text = "";
        public double km() { return pickupKm + tripKm; } public double minutes() { return pickupMin + tripMin; } }
    /** Pura: lê o cartão do Uber (texto juntado). null se não é uma oferta completa. */
    public static Offer parse(String raw) {
        if (raw == null) return null;
        String t = Receipt99.normalized(raw).replace('\n', ' ');
        if (!t.contains("aceitar")) return null;
        Matcher m = PRICE.matcher(t); if (!m.find()) return null;
        double[] lg = Tempo.legs(t); if (lg == null) return null;
        Offer o = new Offer();
        try { o.cents = Math.round(Double.parseDouble(m.group(1).replace(".", "").replace(',', '.')) * 100); } catch (Exception e) { return null; }
        o.pickupMin = lg[0]; o.tripMin = lg[1]; o.pickupKm = lg[2]; o.tripKm = lg[3]; o.text = t;
        if (o.cents <= 0 || o.km() <= 0 || o.cents < o.km() * 60) return null; // valor ou km lido errado
        return o;
    }

    /** 5.273 (Eric, 31/12 06:31: "corrida que vale a pena para ganhar esse bônus": +R$5 a R$7 por viagem): soma o bônus na conta do R$/km. Ligado sozinho em 31/12 e 01/01; depois é no botão. */
    public static final String BONUS_ON = "uber_bonus_on", BONUS = "uber_bonus_cents", BONUS_ALVO = "uber_bonus_alvo"; static volatile long bonus = 0, bonusAlvo = 200;
    static final String TIROU = "uber_bonus_tirou_5287"; /** 5.287 (Eric, 01/01 14:36: "tira esse Uber boa da promoção... tocou R$6 a R$1,10/km"): só liga se ele ligar no botão. */
    static boolean bonusLigado(android.content.SharedPreferences p) { return p.getBoolean(BONUS_ON, false); }
    static void carregaBonus(android.content.SharedPreferences p) { if (!p.getBoolean(TIROU, false)) p.edit().putBoolean(BONUS_ON, false).putBoolean(TIROU, true).apply(); bonusAlvo = p.getInt(BONUS_ALVO, 200); bonus = bonusLigado(p) ? p.getInt(BONUS, 500) : 0; }
    /** Pura: com o bônus, paga o R$/km? */
    public static boolean comBonus(long cents, double km, long bonus, long alvo) { return bonus > 0 && km > 0 && cents > 0 && cents + bonus >= km * alvo - 1e-6; }
    static boolean boaComBonus(Offer o) { return comBonus(o.cents, o.km(), bonus, bonusAlvo); }

    public static final int LEAVE = 0, ACCEPT = 1, REFUSE = 2;
    /** Decisão (usa as regras atuais da 99). why[0] = motivo para o diagnóstico. */
    public static int decide(Offer o, boolean busy, String[] why) {
        String danger = Alertas.dangerReason(o.text);
        if (danger != null) { why[0] = "local perigoso (" + danger + ")"; return REFUSE; }
        String fb = Filtros.block(o.pickupKm, o.km(), o.cents); if (fb != null) { why[0] = fb; return REFUSE; } // 5.170: filtros "Só perto"
        long[] fw = Negocia99.fixedWant(o.cents, o.pickupKm, o.km(), o.text);
        long want = fw[0];
        String list = Alertas.blockReason(o.text);
        if (list != null && list.startsWith("Mercado") && Alertas.marketAtPickup(o.text) == 0) list = Alertas.withoutMarket(list);
        if (list != null && Alertas.bairroAtNight(list)) { why[0] = "bairro depois das 18h: " + Alertas.bairroName(list); return REFUSE; }
        boolean listOk = list == null || Alertas.passes(o.cents, o.cents / 100.0 / o.km(), Alertas.minCents(), Alertas.rateCents());
        String brief = money(o.cents) + " em " + String.format(new Locale("pt", "BR"), "%.1f", o.km()) + " km (" + String.format(new Locale("pt", "BR"), "R$%.2f", o.cents / 100.0 / o.km()) + "/km), " + Tempo.brief(o.cents, o.minutes());
        if (busy) { why[0] = "em corrida (uma por vez): X na hora: " + brief; return REFUSE; } // 5.164 (Eric, 09/12 12:49: "quando eu estou em corrida, aperta em recusar")
        if (o.cents >= want && listOk) {
            why[0] = "paga a regra (pede " + money(want) + "): " + brief; return ACCEPT;
        }
        if (listOk && boaComBonus(o)) { why[0] = "paga com o bônus de " + money(bonus) + ": " + brief; return LEAVE; } // 5.273: não leva X; quem aceita é ele
        why[0] = (listOk ? "abaixo da regra (pede " + money(want) + ")" : "local da lista abaixo do mínimo (" + list + ")") + ": " + brief;
        return REFUSE;
    }

    /** Chamado a cada evento de tela. */
    public static void event(CopilotService s, AccessibilityEvent e) {
        try {
            if (e == null || !isUber(e.getPackageName(), s) || !on(s)) return;
            long now = System.currentTimeMillis();
            if (now - lastRun < 250) return; lastRun = now;
            List<String> texts = new ArrayList<>(); List<AccessibilityNodeInfo> nodes = new ArrayList<>();
            List<AccessibilityWindowInfo> ws = s.getWindows();
            if (ws != null) for (AccessibilityWindowInfo w : ws) { AccessibilityNodeInfo r = w.getRoot(); if (r != null && isUber(r.getPackageName(), s)) collect(r, texts, nodes, 0); }
            if (texts.isEmpty()) { AccessibilityNodeInfo r = s.getRootInActiveWindow(); if (r != null && isUber(r.getPackageName(), s)) collect(r, texts, nodes, 0); }
            String raw = String.join(" \n ", texts);
            Offer o = parse(raw); if (o == null) return;
            String key = o.cents + "|" + Math.round(o.pickupKm * 10) + "|" + Math.round(o.tripKm * 10);
            if (key.equals(lastKey) && now - lastKeyAt < 60_000L) return;
            boolean busy = Busy.enabled(s) && (Busy.inRota(s, now) || Busy.in99(s.getFilesDir(), now) || Busy.justAccepted99(now) || Busy.pendingAsk99(now) || inRide(now));
            String[] why = {""}; int d = decide(o, busy, why);
            log(s, "oferta vista: " + money(o.cents) + " • busca " + o.pickupKm + " km • viagem " + o.tripKm + " km");
            if (d == LEAVE) { lastKey = key; lastKeyAt = now; log(s, "deixou para você: " + why[0]); return; }
            if (d == ACCEPT) {
                AccessibilityNodeInfo a = find(nodes, "aceitar");
                if (a == null) { log(s, "paga, mas o botão Aceitar não foi achado: " + why[0]); return; }
                if (!click(s, a)) { log(s, "não conseguiu tocar em Aceitar"); return; }
                lastKey = key; lastKeyAt = now;
                accepted(now, o.minutes(), o.text);
                log(s, "aceitou sozinho: " + why[0]); log(s, "TEXTO DA ACEITA: " + o.text.substring(0, Math.min(420, o.text.length())));
                try { Ultima.set(s, "Uber", o.cents, o.km(), o.minutes(), why[0], raw, true); } catch (Throwable ignored) { } // 5.159
                return;
            }
            Rect x = xButton(nodes);
            if (x == null) { log(s, "não paga, mas o X não foi achado: " + why[0]); return; }
            lastKey = key; lastKeyAt = now;
            tap(s, x); log(s, "recusou no X em " + x.centerX() + "," + x.centerY() + ": " + why[0]);
        } catch (Throwable t) { log(s, "erro: " + t); }
    }

    private static void collect(AccessibilityNodeInfo n, List<String> texts, List<AccessibilityNodeInfo> nodes, int depth) {
        if (n == null || depth > 40 || nodes.size() > 600) return;
        nodes.add(n);
        CharSequence t = n.getText(), d = n.getContentDescription();
        if (t != null && t.length() > 0) texts.add(t.toString()); else if (d != null && d.length() > 0) texts.add(d.toString());
        for (int i = 0; i < n.getChildCount(); i++) collect(n.getChild(i), texts, nodes, depth + 1);
    }
    private static String label(AccessibilityNodeInfo n) { CharSequence t = n.getText(), d = n.getContentDescription(); return Receipt99.normalized((t != null ? t : "") + " " + (d != null ? d : "")).trim(); }
    private static AccessibilityNodeInfo find(List<AccessibilityNodeInfo> nodes, String word) {
        for (AccessibilityNodeInfo n : nodes) { String l = label(n); if (l.equals(word) || l.startsWith(word + " ")) return n; }
        return null;
    }
    private static final Pattern CLOSE = Pattern.compile("^(x|×|✕|✖|fechar|recusar|dispensar|ignorar|rejeitar|close|dismiss|decline)\\b.*");
    /** O X do cartão: um botão "Fechar/Recusar/X"; senão o botão clicável mais acima e à direita, acima do valor. */
    static Rect xButton(List<AccessibilityNodeInfo> nodes) {
        Rect price = null, accept = null;
        for (AccessibilityNodeInfo n : nodes) { String l = label(n); Rect r = new Rect(); n.getBoundsInScreen(r);
            if (CLOSE.matcher(l).matches() && r.width() > 0) return r;
            if (price == null && PRICE.matcher(l).find()) price = r;
            if (accept == null && (l.equals("aceitar") || l.startsWith("aceitar "))) accept = r; }
        if (price == null || accept == null) return null;
        Rect best = null;
        for (AccessibilityNodeInfo n : nodes) {
            if (!n.isClickable()) continue; Rect r = new Rect(); n.getBoundsInScreen(r);
            if (r.width() <= 0 || r.centerY() >= price.top + price.height() / 2 || r.centerX() < (accept.left + accept.right) / 2) continue;
            if (r.width() > accept.width() * 0.6 || r.bottom < price.top - accept.height() * 3) continue;
            if (best == null || r.centerX() > best.centerX()) best = r;
        }
        return best;
    }
    private static boolean click(AccessibilityService s, AccessibilityNodeInfo n) {
        for (AccessibilityNodeInfo p = n; p != null; p = p.getParent()) if (p.isClickable()) return p.performAction(AccessibilityNodeInfo.ACTION_CLICK);
        Rect r = new Rect(); n.getBoundsInScreen(r); if (r.width() <= 0) return false; tap(s, r); return true;
    }
    private static void tap(AccessibilityService s, Rect r) {
        Path p = new Path(); p.moveTo(r.exactCenterX(), r.exactCenterY());
        s.dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(p, 0, 60)).build(), null, null);
    }
    static String money(long c) { return String.format(new Locale("pt", "BR"), "R$%.2f", c / 100.0); }
    private static void log(android.content.Context c, String m) { try { Trail.log(c.getFilesDir(), "uber", m); } catch (Throwable ignored) { } }
}
