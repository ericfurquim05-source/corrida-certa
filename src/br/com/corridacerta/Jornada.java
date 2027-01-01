package br.com.corridacerta;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 5.170 (Eric, 09/12 21:48 e 21:54, olhando o Gentilly): jornada na tela inicial com o tempo trabalhado e os botões
 * Iniciar, Pausar e Finalizar. Iniciar liga a 99, o Uber e o Rota (fica online em cada um) e o automático;
 * Pausar e Finalizar desligam todos os apps ("eu quero que ele desligue todos os aplicativos também") e o automático.
 * Com a jornada em andamento, o app reconecta sozinho o app que cair (no máximo 1 vez a cada 3 min por app),
 * nunca com corrida em andamento nem com a internet dos apps cortada, e nunca o app que o Eric desligou na mão.
 */
public final class Jornada {
    private Jornada() {}
    public static final int PARADA = 0, ANDAMENTO = 1, PAUSADA = 2;
    public static final String STATE = "jornada_estado", SINCE = "jornada_desde", ACC = "jornada_acum", DAY = "jornada_dia", LAST = "jornada_ultima",
            REJEITA = "auto_rejeita", RECONECTA = "auto_reconecta", ABRIR = "jornada_abrir_apps";
    /** 5.174 (Eric, 10/12 00:29, print da Gentilly "Abrir apps ao iniciar jornada"): liga/desliga; ligado por padrão. */
    /** 5.213 (Eric, 17/12 04:33: "app tenta ligar os aplicativos sozinho, tira essa opção"): o app não abre nem liga 99, Uber e Rota sozinho,
     *  nem ao iniciar a jornada nem quando um app cai. Quem liga os apps é ele. */
    public static final boolean AUTO_LIGAR = false;
    public static boolean abrir(Context c) { return AUTO_LIGAR; }
    public static final long RECONNECT_MS = 3 * 60_000L;

    // ---------- puras (testadas) ----------
    public static long elapsed(int state, long acc, long since, long now) { return Math.max(0, acc) + (state == ANDAMENTO && since > 0 && now > since ? now - since : 0); }
    public static String hms(long ms) { long s = Math.max(0, ms) / 1000; return String.format(Locale.ROOT, "%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60); }
    public static String curto(long ms) { long m = Math.max(0, ms) / 60000; return m < 60 ? m + " min" : String.format(Locale.ROOT, "%dh%02d", m / 60, m % 60); }
    /** Reconectar sozinho agora? */
    public static boolean shouldReconnect(boolean ativa, boolean ligado, int st, boolean busy, boolean cut, boolean manualOff, long lastTry, long now) {
        return ativa && ligado && st == Conecta.OFF && !busy && !cut && !manualOff && (lastTry <= 0 || now - lastTry >= RECONNECT_MS);
    }

    // ---------- estado ----------
    static SharedPreferences p(Context c) { return Store.prefs(c); }
    public static int state(Context c) { try { return p(c).getInt(STATE, PARADA); } catch (Throwable t) { return PARADA; } }
    public static boolean ativa(Context c) { return state(c) == ANDAMENTO; }
    /** 5.207 (Eric, 16/12 05:58: "o dia do aplicativo nunca se encerra... tá trabalhando 72 horas; quando finalizou o dia, começa outro dia na contagem"):
     *  virou o dia, a contagem da jornada recomeça do zero (sem desligar nada). Pura: {acc, since} do dia novo, ou null se é o mesmo dia. */
    public static long[] roll(int state, String storedDay, String today, long now) {
        if (storedDay == null || storedDay.isEmpty() || storedDay.equals(today)) return null;
        return new long[]{0, state == ANDAMENTO ? now : 0};
    }
    static void roll(Context c, long now) {
        try { SharedPreferences q = p(c); String today = Rota77Ledger.day(now); int st = q.getInt(STATE, PARADA); long[] r = roll(st, q.getString(DAY, ""), today, now);
            if (r == null) return; long total = elapsed(st, q.getLong(ACC, 0), q.getLong(SINCE, 0), now);
            q.edit().putLong(ACC, r[0]).putLong(SINCE, r[1]).putString(DAY, today).putLong(LAST, total).apply();
            Conecta.log(c, "virou o dia: jornada de ontem fechou com " + curto(total) + "; contagem de hoje começa do zero"); } catch (Throwable ignored) { }
    }
    /** 5.213 (Eric, 17/12 04:38: "se ficar mais de 20 minutos sem coisa o app pausa sozinho; tá 4 horas ligado e eu nem tava trabalhando"):
     *  20 min sem oferta nenhuma (99, Uber, Rota) e sem corrida, a jornada pausa sozinha e conta só até a última atividade.
     *  Volta sozinha quando ele aceita uma corrida. Não desliga nada (aceite automático e apps continuam como estão). */
    public static final long AUTO_PAUSE_MS = 20 * 60_000L; public static final String LAST_WORK = "jornada_ultima_atividade", AUTO = "jornada_pausa_auto";
    static volatile long lastWork = 0, lastWorkSaved = 0;
    /** Pura: pausa sozinha? */
    public static boolean autoPause(int st, long since, long lastWork, long now, boolean busy) { return st == ANDAMENTO && !busy && now - Math.max(since, lastWork) > AUTO_PAUSE_MS; }
    static void idleCheck(Context c, long now) {
        try { SharedPreferences q = p(c); int st = q.getInt(STATE, PARADA); if (st != ANDAMENTO) return;
            long since = q.getLong(SINCE, 0), lw = Math.max(lastWork, q.getLong(LAST_WORK, 0)); boolean b = false;
            try { CopilotService s = CopilotService.instance; if (s != null) b = busy(s, now); } catch (Throwable ignored) { }
            if (!autoPause(st, since, lw, now, b)) return;
            long end = Math.max(since, lw); long acc = q.getLong(ACC, 0) + Math.max(0, end - since);
            q.edit().putInt(STATE, PAUSADA).putLong(ACC, acc).putLong(SINCE, 0).putBoolean(AUTO, true).putLong(PAUSED_AT, end).apply();
            Conecta.log(c, "pausei sozinho: 20 min sem oferta nem corrida (contei até " + new java.text.SimpleDateFormat("HH:mm", java.util.Locale.ROOT).format(new java.util.Date(end)) + ")"); } catch (Throwable ignored) { }
    }
    /** 5.218 (Eric, 17/12 07:27: "tem que ter quanto tempo tu esperou e quanto tempo tu trabalhou"): tempo em corrida (do aceite ao fim) e o resto da
     *  jornada é espera. Início: "corrida aceita"; fim: Rota finalizada, recibo da 99, Uber salvo/encerrado. */
    public static final String RIDE_MS = "jornada_em_corrida_ms", RIDE_START = "jornada_corrida_desde", RIDE_DAY = "jornada_corrida_dia";
    public static final long RIDE_MAX_MS = 2 * 3600_000L;
    static long dayStartOf(long now) { java.util.Calendar k = java.util.Calendar.getInstance(); k.setTimeInMillis(now); k.set(java.util.Calendar.HOUR_OF_DAY, 0); k.set(java.util.Calendar.MINUTE, 0); k.set(java.util.Calendar.SECOND, 0); k.set(java.util.Calendar.MILLISECOND, 0); return k.getTimeInMillis(); }
    /** Pura: a mensagem do Trail encerra a corrida em andamento? */
    public static boolean rideEnds(String source, String m) { if (m == null) return false; return m.contains("FINALIZADA e contabilizada") || m.contains("RECIBO contabilizado") || m.startsWith("corrida do Uber salva") || m.startsWith("corrida do Uber encerrada") || ("rota77".equals(source) && m.contains("[sem conclusão]")); }
    /** Pura: soma da corrida que terminou (no máximo 2 h, pra um fim perdido não estragar o dia). */
    public static long rideAdd(long start, long end) { return start <= 0 || end <= start ? 0 : Math.min(RIDE_MAX_MS, end - start); }
    static void rideTrail(Context c, String source, String message, boolean accepted, long now) {
        SharedPreferences q = p(c); String today = Rota77Ledger.day(now); SharedPreferences.Editor e = q.edit(); boolean ch = false;
        long ms = today.equals(q.getString(RIDE_DAY, "")) ? q.getLong(RIDE_MS, 0) : 0; long st = q.getLong(RIDE_START, 0);
        if (!today.equals(q.getString(RIDE_DAY, ""))) { e.putString(RIDE_DAY, today).putLong(RIDE_MS, 0); if (st > 0 && !today.equals(Rota77Ledger.day(st))) { st = dayStartOf(now); e.putLong(RIDE_START, st); } ch = true; }
        if (accepted && st <= 0) { e.putLong(RIDE_START, now); ch = true; }
        else if (!accepted && st > 0 && rideEnds(source, message)) { e.putLong(RIDE_MS, ms + rideAdd(st, now)).putLong(RIDE_START, 0); ch = true; }
        if (ch) e.apply();
        if (!accepted && rideEnds(source, message)) Bateria.lembrar(c, now, false); // 5.239
    }
    /** Tempo em corrida hoje (ms). */
    public static long rideMs(Context c, long now) { try { SharedPreferences q = p(c); String today = Rota77Ledger.day(now); long ms = today.equals(q.getString(RIDE_DAY, "")) ? q.getLong(RIDE_MS, 0) : 0; long st = q.getLong(RIDE_START, 0); return ms + (st > 0 ? rideAdd(Math.max(st, dayStartOf(now)), now) : 0); } catch (Throwable t) { return 0; } }
    /** "Em corrida 1h20 • esperando 45min". */
    public static String split(Context c, long now) { long tot = elapsed(c, now), r = Math.min(tot, rideMs(c, now)); return "Em corrida " + curto(r) + " • esperando " + curto(Math.max(0, tot - r)); }
    /** 5.222 (Eric, 18/12 23:09: "tá dizendo que eu trabalhei 2 horas... subi a Porto Alegre, desci, subi, desci"): o dia todo no Uber em POA e a
     *  jornada ficava pausada. Causas: (1) pausada sozinha, só "corrida aceita" tirava da pausa (oferta vista não); (2) corrida longa do Uber sem oferta
     *  nem tela do Uber na frente (navegando no Waze) pausava e o tempo da viagem se perdia. Agora qualquer atividade (oferta, corrida, tela de viagem do
     *  Uber) tira da pausa automática, e se voltou em até 2 h o intervalo conta (era corrida longa ou espera, não folga). */
    public static final long GAP_FILL_MS = 2 * 3600_000L; public static final String PAUSED_AT = "jornada_pausa_desde";
    /** Pura: tempo acumulado ao sair da pausa automática (o intervalo conta se foi de até 2 h). */
    public static long resumeAcc(long acc, long pausedAt, long now) { return pausedAt > 0 && now > pausedAt && now - pausedAt <= GAP_FILL_MS ? acc + (now - pausedAt) : acc; }
    /** Atividade de trabalho agora (oferta, corrida, tela de viagem): marca e tira da pausa automática. */
    public static void work(Context c, long now) {
        try { lastWork = now; if (c == null) return; SharedPreferences q = p(c);
            if (now - lastWorkSaved > 60_000L) { lastWorkSaved = now; q.edit().putLong(LAST_WORK, now).apply(); }
            if (q.getInt(STATE, PARADA) == PAUSADA && q.getBoolean(AUTO, false)) { long pa = q.getLong(PAUSED_AT, 0), acc = resumeAcc(q.getLong(ACC, 0), pa, now);
                q.edit().putInt(STATE, ANDAMENTO).putLong(SINCE, now).putLong(ACC, acc).putBoolean(AUTO, false).putLong(LAST_WORK, now).remove(PAUSED_AT).apply();
                Conecta.log(c, "voltei sozinho da pausa (trabalho de novo)" + (pa > 0 && now - pa <= GAP_FILL_MS ? ": o intervalo de " + curto(now - pa) + " contou" : "")); } } catch (Throwable ignored) { }
    }
    /** Chamado pelo Trail: oferta vista ou corrida aceita conta como atividade e tira da pausa automática. */
    public static void trail(String source, String message, long now) {
        try { if (source == null || message == null || source.equals("jornada")) return; boolean ride = source.equals("corrida aceita");
            boolean offer = !ride && (message.contains("oferta") || source.endsWith("decisão") || source.equals("99 negocia") || message.startsWith("corrida do Uber"));
            Context c0 = CopilotService.instance; if (c0 != null && (ride || rideEnds(source, message))) try { rideTrail(c0, source, message, ride, now); } catch (Throwable ignored) { } // 5.218
            if (!ride && !offer) return; work(CopilotService.instance, now); } catch (Throwable ignored) { }
    }
    public static long elapsed(Context c, long now) { roll(c, now); idleCheck(c, now); try { SharedPreferences q = p(c); return elapsed(q.getInt(STATE, PARADA), q.getLong(ACC, 0), q.getLong(SINCE, 0), now); } catch (Throwable t) { return 0; } }
    /** 5.222: 18/12 a jornada perdeu o dia no Uber; conta desde as 06:00 (saída pra POA). Uma vez só. */
    public static final String FIX_1218 = "jornada_fix_20261218";
    public static void fix20261218(Context c, long now) {
        try { SharedPreferences q = p(c); if (Novo.sim || q.getBoolean(FIX_1218, false)) return; String today = Rota77Ledger.day(now); long six = Online.at("2026-12-18", 6, 0);
            SharedPreferences.Editor e = q.edit().putBoolean(FIX_1218, true);
            if ("2026-12-18".equals(today) && now > six) { e.putInt(STATE, ANDAMENTO).putLong(SINCE, six).putLong(ACC, 0).putString(DAY, today).putBoolean(AUTO, false).putLong(LAST_WORK, now).remove(PAUSED_AT); lastWork = now; }
            else if ("2026-12-19".equals(today)) e.putLong(LAST, Math.max(q.getLong(LAST, 0), Online.FIX_1218_MS));
            e.apply(); Conecta.log(c, "jornada de 18/12 contando desde as 06:00"); } catch (Throwable ignored) { }
    }
    public static String label(Context c) { int s = state(c); return s == ANDAMENTO ? "Em andamento" : s == PAUSADA ? "Pausada" : "Parada"; }

    public static void iniciar(Context c, String origem) {
        long now = System.currentTimeMillis(); roll(c, now); SharedPreferences q = p(c); String day = Rota77Ledger.day(now);
        long acc = q.getInt(STATE, PARADA) == PARADA && !day.equals(q.getString(DAY, "")) ? 0 : q.getLong(ACC, 0);
        if (q.getInt(STATE, PARADA) == ANDAMENTO) return;
        q.edit().putInt(STATE, ANDAMENTO).putLong(SINCE, now).putLong(ACC, acc).putString(DAY, day).putBoolean(AUTO, false).putLong(LAST_WORK, now).apply(); lastWork = now;
        manualOff.clear(); lastTry.clear();
        setAceita(c, true);
        Conecta.log(c, "jornada iniciada (" + origem + ")");
        if (abrir(c)) Conecta.run(c, true, new String[]{Conecta.N99, Conecta.UBER, Conecta.ROTA}, "iniciar jornada", true);
    }
    public static void pausar(Context c, String origem) { parar(c, PAUSADA, origem); }
    public static void finalizar(Context c, String origem) { parar(c, PARADA, origem); Bateria.lembrar(c, System.currentTimeMillis(), true); try { Destino.off(c, "jornada finalizada"); } catch (Throwable ignored) { } } // 5.191
    private static void parar(Context c, int to, String origem) {
        long now = System.currentTimeMillis(); roll(c, now); SharedPreferences q = p(c);
        long total = elapsed(q.getInt(STATE, PARADA), q.getLong(ACC, 0), q.getLong(SINCE, 0), now);
        SharedPreferences.Editor e = q.edit().putInt(STATE, to).putLong(SINCE, 0);
        if (to == PARADA) e.putLong(ACC, 0).putLong(LAST, total); else e.putLong(ACC, total);
        e.apply();
        setAceita(c, false);
        Conecta.log(c, "jornada " + (to == PARADA ? "finalizada" : "pausada") + " com " + curto(total) + " (" + origem + ")");
        if (abrir(c)) Conecta.run(c, false, new String[]{Conecta.N99, Conecta.UBER, Conecta.ROTA}, to == PARADA ? "finalizar jornada" : "pausar jornada", true);
    }

    // ---------- auto aceita / auto rejeita (bolinha) ----------
    public static boolean aceita(Context c) { try { return Rota77App.automatic(c) || p(c).getBoolean(Negocia99.PREF, false); } catch (Throwable t) { return false; } }
    public static void setAceita(Context c, boolean on) {
        try { Rota77App.setAutomatic(c, on); } catch (Throwable ignored) { }
        try { p(c).edit().putBoolean(Negocia99.PREF, on).apply(); Negocia99.load(c); } catch (Throwable ignored) { }
    }
    public static boolean rejeita(Context c) { try { return c == null || p(c).getBoolean(REJEITA, true); } catch (Throwable t) { return true; } }
    public static void setRejeita(Context c, boolean on) {
        try { p(c).edit().putBoolean(REJEITA, on).putBoolean("n99_dismiss", on).apply(); Negocia99.load(c); } catch (Throwable ignored) { }
        Conecta.log(c, "auto rejeita " + (on ? "ligado" : "desligado (em corrida o X continua: uma corrida por vez)"));
    }
    /** Pode tocar em Recusar/X agora? Auto rejeita ligado, ou corrida em andamento (nunca duas corridas). */
    public static boolean rejeitaAgora() {
        CopilotService s = CopilotService.instance; if (s == null || rejeita(s)) return true;
        return busy(s, System.currentTimeMillis());
    }
    static boolean busy(CopilotService s, long now) {
        try { return Busy.inRota(s, now) || Busy.in99(s.getFilesDir(), now) || Busy.justAccepted99(now) || Busy.pendingAsk99(now) || Uber.inRide(now); } catch (Throwable t) { return true; }
    }

    // ---------- situação de cada app e reconectar ----------
    private static final ConcurrentHashMap<String, long[]> status = new ConcurrentHashMap<>(); // app -> {estado, hora}
    private static final ConcurrentHashMap<String, Long> lastTry = new ConcurrentHashMap<>(), manualOff = new ConcurrentHashMap<>(), lastLook = new ConcurrentHashMap<>();
    /** 5.279: o que o próprio app avisou depois de t (-1 = nada). */ static int statusDesde(String app, long t) { long[] v = status.get(app); return v == null || v[1] < t ? Conecta.UNKNOWN : (int) v[0]; }
    /** 5.278: desligou por voz: não reconecta. */ static void naMao(String app) { manualOff.put(app, System.currentTimeMillis()); }
    public static void status(String app, int st) { if (st != Conecta.UNKNOWN) status.put(app, new long[]{st, System.currentTimeMillis()}); }
    /** 1 online, 0 offline, -1 não sabe (visto há mais de 2 h conta como não sabe). */
    public static int status(String app) { long[] v = status.get(app); return v == null || System.currentTimeMillis() - v[1] > 2 * 3600_000L ? Conecta.UNKNOWN : (int) v[0]; }

    /** Texto da tela de um dos apps (99, Uber ou Rota) acabou de ser lido. */
    public static void saw(CopilotService s, String app, List<String> texts, long now) {
        try {
            Long lk = lastLook.get(app); if (lk != null && now - lk < 1500) return; lastLook.put(app, now);
            int st = Conecta.state(app, texts); status(app, st);
            if (st != Conecta.OFF || Conecta.running()) return;
            boolean ligado = AUTO_LIGAR && p(s).getBoolean(RECONECTA, true), cut = false;
            try { cut = Bloqueio.applied() != 0; } catch (Throwable ignored) { }
            Long lt = lastTry.get(app);
            if (!shouldReconnect(ativa(s), ligado, st, busy(s, now), cut, manualOff.containsKey(app), lt == null ? 0 : lt, now)) return;
            lastTry.put(app, now);
            Conecta.here(s, app, true, "app caiu com a jornada em andamento");
        } catch (Throwable ignored) { }
    }
    /** Notificação de um dos apps: a 99 avisa "Desconectado". Abre a 99, reconecta e volta. */
    public static void notification(CopilotService s, String app, String text) {
        try {
            String n = Conecta.norm(text);
            if (n.startsWith("voce esta conectad") || n.startsWith("conectado")) { status(app, Conecta.ON); return; }
            if (!(n.startsWith("desconectad") || n.contains("voce esta desconectad") || n.contains("voce esta offline"))) return;
            status(app, Conecta.OFF);
            long now = System.currentTimeMillis(); boolean cut = false; try { cut = Bloqueio.applied() != 0; } catch (Throwable ignored) { }
            Long lt = lastTry.get(app);
            if (Conecta.running() || !shouldReconnect(ativa(s), AUTO_LIGAR && p(s).getBoolean(RECONECTA, true), Conecta.OFF, busy(s, now), cut, manualOff.containsKey(app), lt == null ? 0 : lt, now)) return;
            lastTry.put(app, now);
            Conecta.run(s, true, new String[]{app}, "aviso de desconectado com a jornada em andamento", true);
        } catch (Throwable ignored) { }
    }
    /** O Eric tocou em "Desconectar"/"Ficar offline" com a mão: esse app não é reconectado até iniciar a jornada de novo. */
    public static void clicked(Context c, String app, String label) {
        if (app == null || Conecta.running() || !Conecta.isTarget(label, false)) return;
        manualOff.put(app, System.currentTimeMillis()); Conecta.log(c, app + " desligado por você: não reconecto esse até iniciar a jornada de novo");
    }
}
