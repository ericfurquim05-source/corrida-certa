package br.com.corridacerta;

import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Leitura passiva da 99 (recibos e painel de ganhos), inclusive com o aceite automático em pausa.
 * 4.20: além dos eventos de acessibilidade, observa a janela da 99 a cada 1,5 s enquanto ela está visível
 * (telas rápidas e telas que não geram evento) e procura a janela da 99 mesmo quando ela não é a "ativa"
 * (ex.: com painel flutuante por cima). Nunca envia toques.
 */
public final class Receipt99Reader {
    private static final long POLL_MS = 700; // 5.72: lia a 99 a cada 1,5 s e o X demorava; agora 0,7 s
    private static long last;
    private static volatile String previous = "", status = "Aguardando 99";
    private static volatile int lastNodes;
    private static volatile String sample = "";
    private static volatile long lastReadAt, lastEventAt, polls, reads, misses;
    private static final Handler handler = new Handler(Looper.getMainLooper());
    private static boolean polling, panelMigrated;
    private static int emptyTicks;
    private static final ThreadPoolExecutor worker = new ThreadPoolExecutor(1, 1, 30, TimeUnit.SECONDS, new ArrayBlockingQueue<Runnable>(8), new ThreadPoolExecutor.DiscardOldestPolicy());

    static boolean is99(CharSequence p) { return p != null && (p.toString().equals("com.app99.driver") || p.toString().equals("com.taxis99")); }
    public static String status() { return status; }

    public static String diagnostic() {
        long now = System.currentTimeMillis();
        return status + " • nós: " + lastNodes
                + " • leituras: " + reads + " • por tempo: " + polls + " • sem janela: " + misses
                + " • último evento há " + age(now, lastEventAt) + " • última leitura há " + age(now, lastReadAt)
                + "\n" + sample;
    }

    private static String age(long now, long at) { return at == 0 ? "nunca" : ((now - at) / 1000) + " s"; }

    private static final Runnable tick = new Runnable() {
        @Override public void run() {
            CopilotService service = CopilotService.instance;
            if (service == null) { polling = false; return; }
            boolean found = false;
            try {
                polls++;
                found = read(service, System.currentTimeMillis(), true);
            } catch (Throwable t) {
                status = "99: " + t.getMessage();
            }
            emptyTicks = found ? 0 : emptyTicks + 1;
            if (emptyTicks >= 4) { polling = false; return; } // a 99 saiu da tela: para de observar
            handler.postDelayed(this, POLL_MS);
        }
    };

    public static void event(CopilotService service, AccessibilityEvent event) {
        if (event == null) return;
        if (event.getEventType() == AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED) { notification(service, event); return; } // 5.159
        if (event.getEventType() == AccessibilityEvent.TYPE_VIEW_CLICKED) { try { StringBuilder cb = new StringBuilder(); for (CharSequence ct : event.getText()) if (ct != null) cb.append(ct); if (cb.length() == 0 && event.getContentDescription() != null) cb.append(event.getContentDescription()); Jornada.clicked(service, Conecta.appOf(service, event.getPackageName()), cb.toString()); } catch (Throwable ignored) { } } // 5.170
        UberReader.event(service, event); // 5.54: Uber só leitura
        AlertaApps.event(service, event); // 5.249: alerta de perigo no inDrive
        LocalPoa.aquece(service); // 5.252
        if (!panelMigrated) {
            panelMigrated = true;
            // 4.22: cartões da oferta ficam só o tempo de ler (4 s) em vez de 30 s. Feito uma única vez.
            try {
                android.content.SharedPreferences p = Store.prefs(service);
                if (p.getInt("panelTimeVersion", 0) < 1) p.edit().putInt("autoHideSec", 4).putInt("panelTimeVersion", 1).apply();
                // 4.28: Rota77 aceita a partir de R$ 1,80/km (negociação pede 1,90). Feito uma única vez.
                if (p.getInt("simplesVersion", 0) < 1 && p.getLong("rota77RateMinCents", 191) != 180) p.edit().putLong("rota77RateMinCents", 180).putInt("simplesVersion", 1).commit();
            } catch (Throwable ignored) { }
        }
        // 4.29, pedido do motorista: o app só trabalha no Rota 77. A 99 não é mais lida, fotografada nem tocada.
        try { android.content.SharedPreferences p = Store.prefs(service); if (p.getInt("simplesVersion", 0) < 2) p.edit().putBoolean("on_99", false).putBoolean("on_uber", false).putBoolean("on_indrive", false).putBoolean("autoAccept99", false).putInt("simplesVersion", 2).commit(); } catch (Throwable ignored) { }
        // 4.49, pedido do motorista: a 99 volta a ser lida só para o semáforo (aceita/analisa/recusa) e para guardar
        // as corridas feitas. Sem aceite automático na 99. Desliga em Ajustes ("Ler ofertas da 99").
        try { android.content.SharedPreferences p = Store.prefs(service); if (p.getInt("simplesVersion", 0) < 3) p.edit().putBoolean("on_99", true).putBoolean("autoAccept99", false).putInt("simplesVersion", 3).commit(); } catch (Throwable ignored) { }
        Rota77Ledger.backgroundSave = true; Trail.async = true; // 5.159
        try { Bloqueio.tick(service); } catch (Throwable t) { Bloqueio.failed(service, t); } // 5.150: corta a internet do outro app durante a corrida (5.154: erro vai pro diagnóstico)
        try { Watch77.event(service, event); } catch (Throwable ignored) { } // 4.30: total do dia do Rota 77 volta a ser lido
        try { if (!Store.prefs(service).getBoolean("on_99", true)) return; } catch (Throwable ignored) { return; }
        TagPanel99.elsewhere(service, event.getPackageName());
        if (!is99(event.getPackageName())) return;
        long now = System.currentTimeMillis();
        // 5.135 (Eric, 07/12 20:49): aceite na mão na 99 (toque em "Aceitar") trava o Rota na hora, mesmo sem o app ter lido a oferta.
        if (event.getEventType() == AccessibilityEvent.TYPE_VIEW_CLICKED) {
            StringBuilder b = new StringBuilder(); for (CharSequence c : event.getText()) if (c != null) b.append(c).append(' '); if (event.getContentDescription() != null) b.append(event.getContentDescription());
            if (Receipt99.normalized(b.toString()).contains("aceitar")) { Busy.acceptedReal99(now); Trail.log(service.getFilesDir(), "99", "toque no Aceitar da 99 visto: Rota travado"); }
        }
        lastEventAt = now;
        if (!polling) { polling = true; emptyTicks = 0; handler.postDelayed(tick, POLL_MS); }
        if (now - last < 350) return;
        read(service, now, false);
    }

    /** 5.159 (Eric, 09/12: "o aceite foi mais devagar que o dedo"): notificação do Rota, da 99 ou do Uber. Anota a hora (com ms)
     *  para comparar com a hora em que a oferta apareceu na tela, e já manda o Rota olhar a tela. Nada de outros apps é lido. */
    /** 5.242: canal e tipo da notificação, para saber qual delas é corrida tocando. */
    private static String canal(AccessibilityEvent e) { try { android.os.Parcelable d = e.getParcelableData(); if (d instanceof android.app.Notification) { android.app.Notification n = (android.app.Notification) d; return " • canal " + n.getChannelId() + (n.category == null ? "" : "/" + n.category) + ((n.flags & android.app.Notification.FLAG_ONGOING_EVENT) != 0 ? " fixa" : ""); } } catch (Throwable ignored) { } return ""; }
    private static String lastNote = "";
    static void notification(CopilotService service, AccessibilityEvent event) {
        try {
            CharSequence p = event.getPackageName(); if (p == null) return;
            String pkg = p.toString(), app = Store.platformFor(service, pkg);
            boolean rota = "rota77".equals(app), n99 = is99(pkg), uber = UberReader.isUber(pkg);
            if (!rota && !n99 && !uber) return;
            StringBuilder b = new StringBuilder(); for (CharSequence c : event.getText()) if (c != null) b.append(c).append(' ');
            String t = b.toString().trim(); if (t.length() > 160) t = t.substring(0, 160);
            String cn = canal(event); try { if (n99 && cn.contains("navigation") && Busy.nav99(System.currentTimeMillis())) { Trail.log(service.getFilesDir(), "99", "a 99 abriu a navegação: corrida começou, cortando os outros apps"); Bloqueio.jaConfere(service); } } catch (Throwable ignored) { } // 5.264
            String key = pkg + "|" + t + "|" + cn; if (key.equals(lastNote)) return; lastNote = key;
            if (rota) try { Rota77Acceptor.scan(service); } catch (Throwable ignored) { }
            try { Jornada.notification(service, rota ? Conecta.ROTA : n99 ? Conecta.N99 : Conecta.UBER, t); } catch (Throwable ignored) { } // 5.170: reconectar
            if (!rota && !n99) try { UberReader.notified(service); } catch (Throwable ignored) { } // 5.184: a oferta do Uber chega com notificação: lê a tela várias vezes
            Trail.log(service.getFilesDir(), "notificação", (rota ? "Rota" : n99 ? "99" : "Uber") + " " + new java.text.SimpleDateFormat("HH:mm:ss.SSS", java.util.Locale.ROOT).format(new java.util.Date()) + ": " + (t.isEmpty() ? "(sem texto)" : t) + cn);
        } catch (Throwable ignored) { }
    }

    /** Janela da 99: a ativa ou, se outra janela estiver por cima, qualquer janela visível do pacote da 99. */
    private static AccessibilityNodeInfo root99(CopilotService service) {
        AccessibilityNodeInfo root = null;
        try {
            root = service.getRootInActiveWindow();
            if (root != null && is99(root.getPackageName())) return root;
        } catch (Exception ignored) { }
        if (root != null) root.recycle();
        try {
            List<AccessibilityWindowInfo> windows = service.getWindows();
            if (windows != null) for (AccessibilityWindowInfo w : windows) {
                AccessibilityNodeInfo r = w.getRoot();
                if (r == null) continue;
                if (is99(r.getPackageName())) return r;
                r.recycle();
            }
        } catch (Exception ignored) { }
        return null;
    }

    /** 4.63: leitura extra pedida pela negociação enquanto a tela "Sua oferta" está aberta. */
    static void poke(CopilotService service) { try { read(service, System.currentTimeMillis(), false); } catch (Throwable ignored) { } }
    private static boolean read(CopilotService service, long now, boolean poll) {
        last = now;
        AccessibilityNodeInfo root = null;
        try {
            root = root99(service);
            if (root == null) {
                misses++;
                if (!poll) status = "99: janela não disponível";
                return false;
            }
            ArrayList<String> lines = new ArrayList<>();
            String[] period = {"unknown"};
            int[] nodes = {0};
            collect(root, lines, nodes, 0, period);
            lastNodes = nodes[0];
            try { Jornada.saw(service, Conecta.N99, lines, now); Ganhos.n99Saw(service, lines, now); } catch (Throwable ignored) { } // 5.170
            lastReadAt = now;
            reads++;
            String key = period[0] + "\n" + String.join("\n", lines);
            sample = key.length() > 2000 ? key.substring(0, 2000) : key;
            TagPanel99.read(service, lines, now); AlertaApps.tela99(service, lines, now); // 5.249
            try { Saldo99.olha(service, root.getWindowId(), lines, now); } catch (Throwable ignored) { } // 5.265
            Shot99.fromEvent = !poll;
            Shot99.request(service, root.getWindowId(), period[0], lines, now);
            if (key.equals(previous)) return true;
            previous = key;
            submit(service.getFilesDir(), lines, period[0], now);
            return true;
        } catch (Exception e) {
            status = "99: " + e.getMessage();
            Trail.log(service.getFilesDir(), "leitura", "99: erro ao ler a janela: " + e);
            return false;
        } finally {
            if (root != null) root.recycle();
        }
    }

    /** 5.265: a 99 parada na tela às vezes não manda evento nenhum e ninguém olhava; o relógio do app acorda a leitura. */
    static void acorda() { handler.post(() -> { try { if (polling || CopilotService.instance == null || !Store.prefs(CopilotService.instance).getBoolean("on_99", true)) return; polling = true; emptyTicks = 3; handler.post(tick); } catch (Throwable ignored) { } }); }
    static void submit(java.io.File dir, List<String> text, String period, long now) {
        // 4.49: guarda as corridas feitas na 99. 4.50: também lê "Seus ganhos > Diários" e salva o total do dia
        // (só com a data do dia na tela, e nunca abaixo do valor já salvo).
        worker.execute(() -> {
            try {
                Receipt99 book = new Receipt99(dir);
                book.earningsScreen(text, period, now);
                java.util.Set<String> before = finished(book.snapshot());
                org.json.JSONObject prBefore = book.snapshot().optJSONObject("pending_rating");
                book.observe(text, now);
                // 5.111 (Eric, 05/12): o aviso "Quanto você ganhou?" travava a tela e perguntava o que o app já sabia. Não pergunta mais nada:
                // a corrida é salva sozinha (Receipt99.guessRide); sem nenhuma pista, o total do dia vem do painel "Seus ganhos" da 99.
                org.json.JSONArray all = book.snapshot().optJSONArray("offers");
                if (all != null) for (int i = 0; i < all.length(); i++) {
                    org.json.JSONObject o = all.optJSONObject(i);
                    if (o != null && o.has("finished_at") && !before.contains(o.optString("id")) && o.optLong("paid_cents") > 0 && CopilotService.instance != null)
                        announce(o.optLong("paid_cents"), o.optBoolean("estimated"));
                }
                String next = book.snapshot().optString("status", "Aguardando conclusão 99");
                if (!next.equals(status)) Trail.log(dir, "99", next);
                status = next;
            } catch (Exception e) {
                status = "99: " + e.getMessage();
                previous = "";
                Trail.log(dir, "99", "falha ao registrar leitura: " + e);
            }
        });
    }

    /** 5.111: em vez da caixa "Você fez a corrida?", só fala que salvou (sem tocar na tela). */
    private static void announce(final long cents, final boolean estimated) {
        handler.post(() -> { try { Voz.say(CopilotService.instance, "Corrida da 99 salva, " + Voz.reais(cents)); } catch (Throwable ignored) { } });
    }

    private static java.util.Set<String> finished(org.json.JSONObject snap) {
        java.util.Set<String> out = new java.util.HashSet<>();
        org.json.JSONArray a = snap.optJSONArray("offers");
        if (a != null) for (int i = 0; i < a.length(); i++) { org.json.JSONObject o = a.optJSONObject(i); if (o != null && o.has("finished_at")) out.add(o.optString("id")); }
        return out;
    }

    static void failure(String value) {
        if (!value.equals(status)) Trail.log(null, "leitura", value);
        status = value;
    }

    private static void collect(AccessibilityNodeInfo n, List<String> out, int[] count, int depth, String[] period) {
        if (n == null || depth > 35 || ++count[0] > 500) return;
        if (n.isVisibleToUser()) {
            CharSequence t = n.getText(), d = n.getContentDescription();
            String label = Receipt99.normalized(t != null ? t.toString() : d == null ? "" : d.toString());
            if (n.isSelected() || n.isChecked()) {
                if (label.trim().equals("diarios")) period[0] = "day";
                else if (label.trim().equals("semanais")) period[0] = "week";
                else if (label.trim().equals("mensais")) period[0] = "month";
            }
            if (t != null && t.length() > 0) out.add(t.toString());
            if (d != null && d.length() > 0 && !d.equals(t)) out.add(d.toString());
        }
        for (int i = 0; i < n.getChildCount() && count[0] < 500; i++) {
            AccessibilityNodeInfo child = n.getChild(i);
            if (child != null) {
                try { collect(child, out, count, depth + 1, period); } finally { child.recycle(); }
            }
        }
    }
}
