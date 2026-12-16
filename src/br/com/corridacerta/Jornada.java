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
    public static boolean abrir(Context c) { try { return p(c).getBoolean(ABRIR, true); } catch (Throwable t) { return true; } }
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
    public static long elapsed(Context c, long now) { roll(c, now); try { SharedPreferences q = p(c); return elapsed(q.getInt(STATE, PARADA), q.getLong(ACC, 0), q.getLong(SINCE, 0), now); } catch (Throwable t) { return 0; } }
    public static String label(Context c) { int s = state(c); return s == ANDAMENTO ? "Em andamento" : s == PAUSADA ? "Pausada" : "Parada"; }

    public static void iniciar(Context c, String origem) {
        long now = System.currentTimeMillis(); roll(c, now); SharedPreferences q = p(c); String day = Rota77Ledger.day(now);
        long acc = q.getInt(STATE, PARADA) == PARADA && !day.equals(q.getString(DAY, "")) ? 0 : q.getLong(ACC, 0);
        if (q.getInt(STATE, PARADA) == ANDAMENTO) return;
        q.edit().putInt(STATE, ANDAMENTO).putLong(SINCE, now).putLong(ACC, acc).putString(DAY, day).apply();
        manualOff.clear(); lastTry.clear();
        setAceita(c, true);
        Conecta.log(c, "jornada iniciada (" + origem + ")");
        if (abrir(c)) Conecta.run(c, true, new String[]{Conecta.N99, Conecta.UBER, Conecta.ROTA}, "iniciar jornada", true);
    }
    public static void pausar(Context c, String origem) { parar(c, PAUSADA, origem); }
    public static void finalizar(Context c, String origem) { parar(c, PARADA, origem); try { Destino.off(c, "jornada finalizada"); } catch (Throwable ignored) { } } // 5.191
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
    public static void status(String app, int st) { if (st != Conecta.UNKNOWN) status.put(app, new long[]{st, System.currentTimeMillis()}); }
    /** 1 online, 0 offline, -1 não sabe (visto há mais de 2 h conta como não sabe). */
    public static int status(String app) { long[] v = status.get(app); return v == null || System.currentTimeMillis() - v[1] > 2 * 3600_000L ? Conecta.UNKNOWN : (int) v[0]; }

    /** Texto da tela de um dos apps (99, Uber ou Rota) acabou de ser lido. */
    public static void saw(CopilotService s, String app, List<String> texts, long now) {
        try {
            Long lk = lastLook.get(app); if (lk != null && now - lk < 1500) return; lastLook.put(app, now);
            int st = Conecta.state(app, texts); status(app, st);
            if (st != Conecta.OFF || Conecta.running()) return;
            boolean ligado = p(s).getBoolean(RECONECTA, true), cut = false;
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
            if (Conecta.running() || !shouldReconnect(ativa(s), p(s).getBoolean(RECONECTA, true), Conecta.OFF, busy(s, now), cut, manualOff.containsKey(app), lt == null ? 0 : lt, now)) return;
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
