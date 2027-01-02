package br.com.corridacerta;

import android.content.Context;
import android.content.Intent;
import android.net.VpnService;
import android.os.ParcelFileDescriptor;

/**
 * 5.150 (Eric, 08/12 20:58, vídeo do Gentilly "Auto Reconectar": a 99 mostra "Falha de conexão" enquanto a corrida do Uber está em andamento):
 * "em vez de deixar os dois aplicativos ligados, quando aceita desliga o outro; tem que desligar o aplicativo mesmo, ele não toca".
 * Uma VPN só dentro do celular (nada sai pra fora): os apps escolhidos passam por ela e os pacotes são jogados fora = o app fica sem internet
 * e não toca corrida. Corrida do Rota: corta a 99 e o Uber. Corrida da 99: corta o Rota e o Uber. Acabou a corrida (ou chegando no destino,
 * para o encaixe): volta a internet. Precisa da permissão de VPN do Android uma vez (Início → cartão "Permitir").
 */
public final class Bloqueio extends VpnService {
    public static final String PREF = "bloqueio_on";
    public static final int B99 = 1, BROTA = 2, BUBER = 4;
    static final long MAX_MS = 90 * 60_000L, TAP_MS = Busy.ROTA_TAP_MS, TICK_MS = 3000L; // 5.168 (Eric, 09/12 18:09): era 3 min; a corrida do Rota de 18:01 não teve a tela de viagem vista e a internet voltou no meio dela (a trava da corrida segue o mesmo tempo, 15 min)
    private static volatile int applied = 0; private static volatile long lastTick, since;
    private static volatile Bloqueio inst;
    private ParcelFileDescriptor tun; private volatile Thread drain;

    /** Pura: o que cortar. {@code rota}/{@code r99}: corrida (ou aceite recente) em andamento em cada plataforma; {@code arriving}: chegando no destino. */
    public static int want(boolean on, boolean rota, boolean r99, boolean arriving, long rideSince, long now) { return want(on, rota, r99, false, arriving, rideSince, now); }
    /** 5.153: com o Uber: corrida do Uber corta o Rota e a 99. */
    public static int want(boolean on, boolean rota, boolean r99, boolean uber, boolean arriving, long rideSince, long now) {
        if (!on || arriving) return 0;
        if (uber && !rota && !r99) return rideSince > 0 && now - rideSince > MAX_MS ? 0 : B99 | BROTA;
        if (uber) return 0; // duas plataformas ao mesmo tempo (não deveria): não esconde nenhuma
        if (rideSince > 0 && now - rideSince > MAX_MS) return 0; // corrida "presa" há mais de 90 min: não deixa ninguém sem internet
        if (rota && r99) return BUBER; // as duas ao mesmo tempo (não deveria): não esconde nenhuma das duas
        if (rota) return B99 | BUBER;
        if (r99) return BROTA | BUBER;
        return 0;
    }
    /** Pura (testada): corrida que começou antes do "Religar internet"/"Liberar agora" não corta mais (0); corrida nova depois do botão corta. */
    public static long afterRelease(long since, long releasedAt) { return since > 0 && releasedAt > 0 && since <= releasedAt ? 0 : since; }
    public static String names(int m) { StringBuilder b = new StringBuilder(); if ((m & B99) != 0) b.append("99 "); if ((m & BROTA) != 0) b.append("Rota "); if ((m & BUBER) != 0) b.append("Uber "); return b.toString().trim(); }

    /** 5.178 (Eric, 10/12 06:26: "ainda recebo ofertas de outros apps"; o diagnóstico mostrou o corte desligado em Ajustes, o botão fica logo
     *  abaixo do "Avisar corridão do Uber"): sempre ligado, igual a "uma corrida por vez" (5.149). Só o Forçar pausa (15 min). */
    /** 5.196 (Eric, 12/12 09:03: "só faz a opção de desligar o VPN, só pra mim testar hoje"): volta o botão, ligado por padrão (chave nova). */
    public static final String PREF_ON = "corte_on_5196";
    public static boolean enabled(Context c) { try { return c == null || Store.prefs(c).getBoolean(PREF_ON, true); } catch (Throwable t) { return true; } }
    public static void setEnabled(Context c, boolean on) {
        try { Store.prefs(c).edit().putBoolean(PREF_ON, on).apply(); log(c, on ? "corte de internet LIGADO no botão" : "corte de internet DESLIGADO no botão (os outros apps ficam com internet em corrida; uma corrida por vez continua)");
            lastTick = 0; tick(c); } catch (Throwable ignored) { }
    }
    public static boolean permitted(Context c) { try { return VpnService.prepare(c) == null; } catch (Throwable t) { return false; } }
    public static int applied() { return applied; }
    /** 5.157 (Eric, 08/12 22:54: "cancelei uma corrida na 99 e não voltou a funcionar os aplicativos; precisa de um botão pra religar"):
     *  solta a trava da corrida que está valendo (Liberar agora) e devolve a internet de todos os apps na hora. A próxima corrida corta de novo. */
    /** 5.164 (Eric, 09/12 12:49): religava a internet no meio da corrida do Uber e o app esquecia a corrida, aí as ofertas da 99 e do Uber
     *  apareciam sem X. Agora "Religar internet dos apps" só religa a internet: a corrida continua travada e as ofertas levam X.
     *  "Liberar agora" é que solta tudo (corrida cancelada/terminada que o app não viu). */
    static volatile long netRelAt;
    /** Pura (testada): a corrida desta hora começou antes do botão de religar? (sem hora da corrida: vale por 30 min depois do botão) */
    public static boolean netOffFor(long rideSince, long releasedAt, long now) { return releasedAt > 0 && (rideSince > 0 ? rideSince <= releasedAt : now - releasedAt < 30 * 60_000L); }
    public static void releaseInternet(Context c) {
        netRelAt = System.currentTimeMillis(); manual = 0; solta(c);
        lastTick = System.currentTimeMillis(); log(c, "internet religada na mão (só a internet: a corrida continua travada e as ofertas levam X)");
    }
    public static void releaseNow(Context c) {
        try { Busy.release(c); } catch (Throwable ignored) { }
        try { Uber.release(); } catch (Throwable ignored) { }
        manual = 0; solta(c); lastTick = System.currentTimeMillis(); log(c, "internet religada na mão (botão)");
    }
    // ---------- 5.272 (Eric, 31/12 06:15: "cortar a internet, religar a internet, tem que ter ambos os comandos") ----------
    /** O que ele mandou cortar na mão (0 = nada): vale até mandar religar, até essa corrida acabar, até começar outra, ou por 1 h. */
    private static volatile int manual; private static volatile long manualRide, manualEm; public static final long MANUAL_MS = 60 * 60_000L;
    /** Pura: corta todos menos o app da corrida. */
    public static int menos(int daCorrida) { return (B99 | BROTA | BUBER) & ~daCorrida; }
    /** Pura: o corte na mão ainda vale? */
    public static boolean manualVale(int mask, long ride, long em, long rideAgora, long now) { return mask != 0 && now - em < MANUAL_MS && ride == rideAgora; }
    private static int bit(String app) { return app == null ? 0 : app.toLowerCase(java.util.Locale.ROOT).contains("99") ? B99 : app.toLowerCase(java.util.Locale.ROOT).contains("rota") ? BROTA : app.toLowerCase(java.util.Locale.ROOT).contains("uber") ? BUBER : 0; }
    private static int bitPacote(String p) { return p == null ? 0 : Receipt99Reader.is99(p) ? B99 : UberReader.isUber(p) ? BUBER : "rota77".equals(Store.platformFor(CopilotService.instance, p)) ? BROTA : 0; }
    /** De qual app é a corrida de agora: a que o app acompanha; senão o que está na tela; senão a última aceita (até 90 min). */
    private static int daCorrida(Context c, boolean rota, boolean r99, boolean ru, long now) {
        if (rota || r99 || ru) return (rota ? BROTA : 0) | (r99 ? B99 : 0) | (ru ? BUBER : 0);
        try { CopilotService s = CopilotService.instance; if (s != null) { int b = bitPacote(Olhos.ativo(s)); if (b != 0) return b; for (android.view.accessibility.AccessibilityWindowInfo w : s.getWindows()) { b = bitPacote(Olhos.dono(w)); if (b != 0) return b; } } } catch (Throwable ignored) { }
        try { Ultima.R u = Ultima.get(now); if (u != null && now - u.at < 90 * 60_000L) return bit(u.app); } catch (Throwable ignored) { } return 0;
    }
    /** "Cortar a internet". Devolve o que falar. */
    static String cortaVoz(Context c) {
        if (!permitted(c)) return "Falta a permissão de VPN no aplicativo";
        long now = System.currentTimeMillis(); boolean[] r = new boolean[3]; long ride = corrida(c, now, r); int app = daCorrida(c, r[0], r[1], r[2], now);
        manualRide = ride; manualEm = now; manual = menos(app); netRelAt = 0; forceUntil = 0; apply(c, manual, null);
        log(c, "cortou na mão: " + names(manual) + (app == 0 ? " (sem corrida vista: todos)" : " (corrida no " + names(app) + ")")); Olhos.maos().postDelayed(() -> jaConfere(c), 500); return app == 0 ? "Cortei os três" : "Cortada";
    }
    /** "Religar a internet". Com a corrida ainda longe do fim (a tela mostra), só devolve a internet e não solta a trava, para não pegar duas corridas. */
    static String religaVoz(Context c) {
        long now = System.currentTimeMillis(); Falta.Estado e = Falta.estado; boolean longe = Chegando.acompanhando() > 0 && e.fresca(now) && (!e.bordo || e.ultima > Chegando.FALTA_KM);
        if (longe) { releaseInternet(c); return "Religada"; }
        if (forcarAgora(BubbleMenu.liberouAt, now)) { BubbleMenu.liberouAt = 0; forcar(c); return "Forçando"; } // pediu de novo em até 3 min: não tinha voltado
        releaseNow(c); BubbleMenu.liberouAt = now; return "Religada";
    }
    /** Pura: "Rota e Uber", do jeito que se fala. */
    public static String nomes(int m) { java.util.List<String> l = new java.util.ArrayList<>(); if ((m & B99) != 0) l.add("noventa e nove"); if ((m & BROTA) != 0) l.add("Rota"); if ((m & BUBER) != 0) l.add("Uber"); StringBuilder b = new StringBuilder(); for (int i = 0; i < l.size(); i++) b.append(i == 0 ? "" : i == l.size() - 1 ? " e " : ", ").append(l.get(i)); return b.toString(); }
    /** A corrida de agora: r = {rota, 99, uber}; devolve desde quando (0 = nenhuma). */
    private static long corrida(Context c, long now, boolean[] r) {
        Rota77Ledger l = Rota77App.ledger(c); long rs = l.activeRideSince(now), tap = l.pendingTapSince(now); try { Busy.in99(c.getFilesDir(), now); } catch (Throwable ignored) { } long rel = Busy.releasedAt(); rs = afterRelease(rs, rel); tap = afterRelease(tap, rel);
        r[0] = rs > 0 || (tap > 0 && now - tap < TAP_MS); r[1] = Busy.in99(c.getFilesDir(), now) || Busy.justAccepted99(now); r[2] = Uber.inRide(now);
        return r[0] ? (rs > 0 ? rs : tap) : r[1] ? (Busy.ride99Since() > 0 ? Busy.ride99Since() : Busy.aceite99At()) : r[2] ? Uber.rideSince() : 0;
    }
    /** 5.171 (Eric, 09/12 22:39: "caso não venha funcionar, forçar os aplicativos voltar a funcionar"): libera tudo, derruba a VPN
     *  de vez, não corta de novo por 15 min e deixa 99, Uber e Rota online. */
    public static final long FORCE_MS = 15 * 60_000L; static volatile long forceUntil;
    public static boolean forced(long now) { return now < forceUntil; }
    /** 5.174: na bolinha, tocar em Liberar de novo em até 3 min = forçar. Pura. */
    public static boolean forcarAgora(long lastRelease, long now) { return lastRelease > 0 && now - lastRelease < 3 * 60_000L; }
    public static void forcar(Context c) {
        long now = System.currentTimeMillis(); forceUntil = now + FORCE_MS; netRelAt = now;
        releaseNow(c);
        try { c.stopService(new Intent(c, Bloqueio.class)); } catch (Throwable ignored) { }
        try { Bloqueio b = inst; if (b != null) { b.close(); b.stopSelf(); } } catch (Throwable ignored) { }
        applied = 0; log(c, "FORÇAR: corte desligado por 15 min, VPN derrubada, apps ficando online");
        if (Jornada.AUTO_LIGAR) try { Conecta.run(c, true, new String[]{Conecta.N99, Conecta.UBER, Conecta.ROTA}, "forçar apps a voltar", true); } catch (Throwable ignored) { } // 5.213: só religa a internet, não mexe nos apps
    }
    /** 5.154: o que o corte viu na última vez (diagnóstico). */
    private static volatile String lastState = "nunca conferiu"; private static volatile boolean failedLogged;
    public static String state() { return lastState; }
    public static void failed(Context c, Throwable t) { lastState = "erro: " + t; if (!failedLogged) { failedLogged = true; log(c, "erro ao conferir: " + t); } }

    // ---------- 5.264 (Eric, 29/12 14:38: "acaba a corrida e não volta a internet dos outros; às vezes começa e não corta") ----------
    /** O corte só era conferido quando a tela mudava ou o carro andava 10 m. Agora tem relógio próprio: 3 s com corrida ou corte, 8 s sem. */
    private static volatile android.os.Handler relogio; private static volatile Context ctx; private static final Runnable confere = new Runnable() { @Override public void run() { Context c = ctx; try { if (c != null) tick(c); } catch (Throwable ignored) { } try { if (CopilotService.instance != null) { Escuta.confere(CopilotService.instance); Socorro.confere(CopilotService.instance); } } catch (Throwable ignored) { } try { Receipt99Reader.acorda(); } catch (Throwable ignored) { } android.os.Handler h = relogio; if (h != null) h.postDelayed(this, passo(applied, lastRide)); } };
    private static volatile boolean lastRide; static boolean emCorrida() { return lastRide; }
    /** Pura. */
    public static long passo(int aplicado, boolean corrida) { return aplicado != 0 || corrida ? TICK_MS + 100 : 8000L; }
    static void liga(Context c) { if (relogio != null || c == null) return; synchronized (Bloqueio.class) { if (relogio != null) return; Vigia.liga(c); Voz.confere(c); Voz.aquece(c); /* 5.275 */ ctx = c.getApplicationContext(); relogio = Olhos.maos(); /* 5.266 */ relogio.postDelayed(confere, TICK_MS); } }
    /** A VPN está aberta de verdade (não só anotada)? */
    private static boolean aberta() { Bloqueio b = inst; return b != null && b.tun != null; }
    /** Fecha a VPN direto, sem depender de o Android entregar o pedido ao serviço (com o celular travando ele demorava ou se perdia). */
    private static void solta(Context c) { try { Bloqueio b = inst; if (b != null) { b.close(); b.stopSelf(); } } catch (Throwable ignored) { } try { c.stopService(new Intent(c, Bloqueio.class)); } catch (Throwable ignored) { } applied = 0; }
    /** Pura: o "Forçar" (15 min) vale para a corrida que estava presa; corrida que começou depois do botão corta normal. */
    public static boolean forcadoPara(long rideSince, long forceUntil, long now) { return now < forceUntil && !(rideSince > 0 && rideSince > forceUntil - FORCE_MS); }

    /** 5.274: Modo banco: sem VPN e sem corte à mão. */ static void fecha(Context c) { releaseNow(c); solta(c); }
    static void jaConfere(Context c) { lastTick = 0; tick(c); }
    /** Chamado a cada evento de tela e de GPS (no máximo a cada 3 s): liga, troca ou desliga o corte. */
    public static void tick(Context c) {
        liga(c); long now = System.currentTimeMillis(); if (Banco.ativo(c)) return; /* 5.274 */ Banco.confere(c);
        if (now - lastTick < TICK_MS || !VEZ.compareAndSet(false, true)) return; lastTick = now;
        try {
            boolean on = enabled(c) && Busy.enabled(c);
            Rota77Ledger l = Rota77App.ledger(c);
            long rs = l.activeRideSince(now), tap = l.pendingTapSince(now);
            try { Busy.in99(c.getFilesDir(), now); } catch (Throwable ignored) { } long rel = Busy.releasedAt(); /* 5.160: carrega a hora do botão gravada */ rs = afterRelease(rs, rel); tap = afterRelease(tap, rel); // 5.160 (Eric, 09/12 06:32: "apertei religar e não voltou"): o próximo conferir cortava de novo a mesma corrida
            boolean rota = rs > 0 || (tap > 0 && now - tap < TAP_MS);
            boolean r99 = Busy.in99(c.getFilesDir(), now) || Busy.justAccepted99(now);
            boolean ru = Uber.inRide(now);
            long rideSince = rota ? (rs > 0 ? rs : tap) : r99 ? (Busy.ride99Since() > 0 ? Busy.ride99Since() : Busy.aceite99At()) : ru ? Uber.rideSince() : 0;
            boolean arriving = Chegando.confere(c, rideSince, rota, r99, ru, rota ? rs <= 0 : r99 && Busy.ride99Since() <= 0, now); // 5.270 (30/12): volta a soltar faltando 1 km (de 08/12 a 29/12 só no fim: 5.152)
            int m = want(on, rota, r99, ru, arriving, rideSince, now);
            lastRide = rota || r99 || ru; try { Gravador.confere(c, rota || ru || r99 && Busy.certa99(now), rideSince, rota ? "Rota" : r99 ? "99" : "Uber"); } catch (Throwable ignored) { } /* 5.277 */ if (m != 0 && forcadoPara(rideSince, forceUntil, now)) m = 0; // 5.171: forçar = 15 min sem corte; 5.264: só a corrida presa
            if (m != 0 && netOffFor(rideSince, netRelAt, now)) m = 0; // 5.164: "Religar internet" vale para a corrida em andamento (a trava continua)
            if (manual != 0) { if (Chegando.mesma(true, false, "", "", manualRide, rideSince)) manualRide = rideSince; /* o aceite que agora apareceu na tela */ if (manualVale(manual, manualRide, manualEm, rideSince, now)) m = manual; else { manual = 0; log(c, "acabou o corte na mão"); } } // 5.272
            lastState = new java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.ROOT).format(new java.util.Date(now)) + " ligado=" + on + " rota=" + rota + " 99=" + r99 + " uber=" + ru + " corta=" + names(m) + " aplicado=" + names(Math.max(0, applied)) + (applied < 0 ? " (sem permissão)" : "");
            apply(c, m, arriving ? Chegando.como() : null);
        } catch (Throwable t) { log(c, "erro: " + t); } finally { VEZ.set(false); }
    }
    private static final java.util.concurrent.atomic.AtomicBoolean VEZ = new java.util.concurrent.atomic.AtomicBoolean(); // 5.266: um de cada vez
    private static double[] dest99(Context c) { String rt = Busy.ride99Text(); double[] pos = Busy.ride99Pos(); double[] lg = Tempo.legs(rt); return Geo.dest99(c, rt, pos[0], pos[1], lg == null ? -1 : lg[2]); }

    static java.util.List<String> packages(Context c, int mask) {
        java.util.List<String> p = new java.util.ArrayList<>();
        if ((mask & B99) != 0) { p.add("com.app99.driver"); p.add("com.taxis99"); String x = pref(c, "pkg_99"); if (x != null) p.add(x); }
        if ((mask & BROTA) != 0) { p.add("br.com.rota77.taxi.drivermachine"); String x = pref(c, "pkg_rota77"); if (x != null) p.add(x); }
        if ((mask & BUBER) != 0) { p.add("com.ubercab.driver"); String x = pref(c, "pkg_uber"); if (x != null) p.add(x); }
        java.util.List<String> out = new java.util.ArrayList<>(); for (String s : p) if (s != null && !s.isEmpty() && !out.contains(s) && !s.equals(c.getPackageName())) out.add(s);
        return out;
    }
    private static String pref(Context c, String k) { try { String v = Store.prefs(c).getString(k, null); return v == null || v.trim().isEmpty() ? null : v.trim(); } catch (Throwable t) { return null; } }

    static void apply(Context c, int mask, String why) {
        if (mask == 0 && applied <= 0 && aberta()) { solta(c); log(c, "a VPN tinha ficado aberta sem corrida: internet de volta"); return; } // 5.264
        if (mask == applied) { if (mask > 0 && !aberta() && System.currentTimeMillis() - since > (abrindo ? 45_000L : 7000L)) { since = System.currentTimeMillis(); try { c.startService(new Intent(c, Bloqueio.class).putExtra("mask", mask)); log(c, "o corte não tinha pegado: cortou de novo " + names(mask)); } catch (Throwable t) { log(c, "não conseguiu ligar o corte: " + t); } } return; } // 5.264
        if (mask != 0 && !permitted(c)) { if (applied != -1) log(c, "não cortou a internet (" + names(mask) + "): falta a permissão de VPN (Início → Permitir)"); applied = -1; return; }
        if (mask == 0 && applied <= 0) { applied = 0; return; }
        if (mask == 0) { solta(c); log(c, "internet de volta" + (why != null ? " (" + why + ")" : "")); since = System.currentTimeMillis(); return; } // 5.264: fecha na hora
        try {
            Intent i = new Intent(c, Bloqueio.class).putExtra("mask", mask);
            c.startService(i);
            log(c, mask == 0 ? "internet de volta" + (why != null ? " (" + why + ")" : "") : "cortou a internet: " + names(mask));
            applied = mask; since = System.currentTimeMillis();
        } catch (Throwable t) { log(c, "não conseguiu ligar o corte: " + t); }
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        inst = this;
        int mask = intent == null ? 0 : intent.getIntExtra("mask", 0);
        if (mask == 0) { close(); stopSelf(); return START_NOT_STICKY; }
        // 5.264: abrir a VPN esperava o Android na linha principal do app; em 29/12 14:22 ela ficou mais de 30 s parada e o Android fechou o app. Agora abre em separado.
        final int ger = ++geracao; abrindo = true; OBRA.execute(() -> { try { if (ger == geracao) abre(mask, ger); } finally { if (ger == geracao) abrindo = false; } });
        return START_NOT_STICKY;
    }
    private static final java.util.concurrent.ExecutorService OBRA = java.util.concurrent.Executors.newSingleThreadExecutor();
    private static volatile int geracao; private static volatile boolean abrindo;
    private void abre(int mask, int ger) {
        try {
            Builder b = new Builder();
            b.setSession("Corrida Certa • uma corrida por vez");
            b.addAddress("10.77.0.1", 32); b.addRoute("0.0.0.0", 0);
            try { b.addAddress("fd77::1", 128); b.addRoute("::", 0); } catch (Throwable ignored) { }
            int n = 0;
            for (String p : packages(this, mask)) { try { b.addAllowedApplication(p); n++; } catch (Throwable ignored) { } } // só esses apps passam pela VPN
            if (n == 0) { close(); stopSelf(); return; }
            ParcelFileDescriptor nt = b.establish();
            if (nt == null) { log(this, "a VPN não abriu (permissão retirada?)"); applied = -1; stopSelf(); return; }
            if (ger != geracao) { try { nt.close(); } catch (Throwable ignored) { } return; } // a corrida acabou enquanto abria
            ParcelFileDescriptor old = tun; tun = nt; startDrain(nt);
            if (old != null) try { old.close(); } catch (Throwable ignored) { }
        } catch (Throwable t) { log(this, "erro na VPN: " + t); applied = -1; close(); stopSelf(); }
    }
    /** Lê e descarta tudo o que os apps cortados tentam mandar (sem resposta = "falha de conexão"). */
    private void startDrain(final ParcelFileDescriptor fd) {
        Thread t = new Thread(() -> {
            byte[] buf = new byte[32767];
            try (java.io.FileInputStream in = new java.io.FileInputStream(fd.getFileDescriptor())) {
                while (tun == fd && !Thread.currentThread().isInterrupted()) { int n = in.read(buf); if (n < 0) break; if (n == 0) Thread.sleep(250); /* 5.264: era 50 ms o tempo todo da corrida */ }
            } catch (Throwable ignored) { }
        }, "bloqueio-drain");
        t.setDaemon(true); drain = t; t.start();
    }
    private void close() { geracao++; abrindo = false; ParcelFileDescriptor t = tun; tun = null; Thread d = drain; drain = null; if (d != null) d.interrupt(); if (t != null) { Thread f = new Thread(() -> { try { t.close(); } catch (Throwable ignored) { } }, "bloqueio-fecha"); f.start(); } }
    @Override public void onRevoke() { log(this, "permissão de VPN retirada (outra VPN ligou ou você desligou)"); applied = -1; close(); stopSelf(); }
    @Override public void onDestroy() { close(); if (inst == this) inst = null; if (applied > 0) applied = 0; super.onDestroy(); }
    private static void log(Context c, String m) { try { Trail.log(c.getFilesDir(), "corte de internet", m); } catch (Throwable ignored) { } }
}
