package br.com.corridacerta;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageInstaller;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;

/** 5.99 (Eric, 04/12 16:58): o app avisa quando tem versão nova e se atualiza com um toque, sem baixar o arquivo pelo chat.
 *  Lê version.json do repositório público corrida-certa-apk (só o instalador; o código continua privado), baixa o APK e
 *  entrega ao instalador do Android, que pede a confirmação ("Atualizar?"). */
public final class Updater {
    private Updater() { }
    /** 5.237 (Eric, 24/12 20:55: "quero que a atualização seja diretamente dentro do aplicativo... a pessoa aperte o botão lá e atualize", no mesmo projeto):
     *  o GitHub publica version.json junto do APK na branch apk-rota77 a cada versão que passa nos testes. O segundo endereço é o canal só com o
     *  instalador (5.99), para o dia em que o projeto do código voltar a ser fechado. */
    public static final String[] VERSION_URLS = {"https://raw.githubusercontent.com/ericfurquim05-source/corrida-certa/apk-rota77/version.json",
            "https://raw.githubusercontent.com/ericfurquim05-source/corrida-certa-apk/main/version.json"};
    /** Pura: só baixa instalador dos projetos dele no GitHub. */
    public static boolean allowed(String url) { return url != null && (url.startsWith("https://raw.githubusercontent.com/ericfurquim05-source/corrida-certa") || url.startsWith("https://github.com/ericfurquim05-source/corrida-certa")); }
    /** Pura: das respostas dos canais, a versão mais nova que serve; null se nenhuma. */
    public static JSONObject best(String... bodies) { JSONObject b = null; for (String s : bodies) { JSONObject o = s == null ? null : parse(s); if (o != null && allowed(o.optString("url")) && (b == null || o.optLong("versionCode") > b.optLong("versionCode"))) b = o; } return b; }
    private static String fetch(String url) {
        try { HttpURLConnection h = (HttpURLConnection) new URL(url + "?t=" + (System.currentTimeMillis() / 60000)).openConnection();
            h.setConnectTimeout(8000); h.setReadTimeout(8000); h.setUseCaches(false); if (h.getResponseCode() != 200) return null;
            try (InputStream in = h.getInputStream()) { return new String(readAll(in), StandardCharsets.UTF_8); } } catch (Throwable t) { return null; }
    }
    static final String ACTION = "br.com.corridacerta.rota77.UPDATE_STATUS", CHANNEL = "atualizacoes";
    static final long EVERY_MS = 3 * 3600_000L;
    private static volatile boolean checking, installing;
    /** 5.239 (Eric, 24/12 21:34: "não tá atualizando"): achava a versão nova e a tela aberta não mostrava o botão. */
    static volatile Runnable achou;

    /** Pura (testável): a versão do servidor é mais nova? */
    public static boolean newer(long remote, long local) { return remote > 0 && remote > local; }

    /** Pura (testável): lê o version.json; null se não servir. */
    public static JSONObject parse(String json) {
        try { JSONObject o = new JSONObject(json); if (o.optLong("versionCode") > 0 && o.optString("url").startsWith("https://")) return o; } catch (Throwable ignored) { }
        return null;
    }

    static long current(Context c) {
        try { android.content.pm.PackageInfo p = c.getPackageManager().getPackageInfo(c.getPackageName(), 0); return Build.VERSION.SDK_INT >= 28 ? p.getLongVersionCode() : p.versionCode; } catch (Throwable t) { return Long.MAX_VALUE; }
    }

    private static SharedPreferences p(Context c) { return Store.prefs(c); }
    public static boolean available(Context c) { return newer(p(c).getLong("upd_code", 0), current(c)); }
    public static String name(Context c) { return p(c).getString("upd_name", ""); }
    public static String notes(Context c) { return p(c).getString("upd_notes", ""); }

    /** Procura versão nova em segundo plano (no máximo a cada 'gapMs'). */
    public static void maybeCheck(final Context c, long gapMs) {
        if (c == null || checking) return;
        final Context app = c.getApplicationContext() != null ? c.getApplicationContext() : c;
        long now = System.currentTimeMillis();
        if (now - p(app).getLong("upd_at", 0) < gapMs) return;
        checking = true;
        new Thread(() -> {
            try {
                JSONObject o = best(fetch(VERSION_URLS[0]), fetch(VERSION_URLS[1])); if (o == null) return;
                p(app).edit().putLong("upd_at", System.currentTimeMillis()).putLong("upd_code", o.optLong("versionCode")).putString("upd_name", o.optString("versionName"))
                        .putString("upd_url", o.optString("url")).putString("upd_notes", o.optString("notes")).apply();
                Runnable r = achou; if (r != null && newer(o.optLong("versionCode"), current(app))) new Handler(Looper.getMainLooper()).post(r);
                if (newer(o.optLong("versionCode"), current(app)) && p(app).getLong("upd_notified", 0) != o.optLong("versionCode")) {
                    p(app).edit().putLong("upd_notified", o.optLong("versionCode")).apply();
                    notifyNew(app, o.optString("versionName"), o.optString("notes"));
                }
            } catch (Throwable ignored) {
            } finally { checking = false; }
        }, "cc-update-check").start();
    }

    private static void notifyNew(Context c, String name, String notes) {
        try {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE); if (nm == null) return;
            if (nm.getNotificationChannel(CHANNEL) == null) nm.createNotificationChannel(new NotificationChannel(CHANNEL, "Atualizações", NotificationManager.IMPORTANCE_DEFAULT));
            Intent i = new Intent(); i.setClassName(c, "br.com.corridacerta.Painel"); i.putExtra("atualizar", true); i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            PendingIntent pi = PendingIntent.getActivity(c, 7701, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            Notification n = new Notification.Builder(c, CHANNEL).setSmallIcon(c.getApplicationInfo().icon)
                    .setContentTitle("Corrida Certa " + name + " disponível").setContentText(notes == null || notes.isEmpty() ? "Toque para atualizar" : notes)
                    .setStyle(new Notification.BigTextStyle().bigText((notes == null || notes.isEmpty() ? "" : notes + "\n") + "Toque para atualizar"))
                    .setContentIntent(pi).setAutoCancel(true).build();
            nm.notify(7701, n);
        } catch (Throwable ignored) { }
    }

    /** 5.240 (Eric, 25/12 15:32: "baixar a versão automática não tá funcionando"): antes só havia um aviso rápido na tela e, se a confirmação do Android não abrisse, o botão
     *  ficava preso em "já estou baixando". Agora a janela mostra cada passo com a %, tudo vai pro diagnóstico, destrava sozinho e dá pra baixar pelo navegador. */
    public static final String LINK = "https://raw.githubusercontent.com/ericfurquim05-source/corrida-certa/apk-rota77/CorridaCerta_Rota77.apk";
    static final long PRESO_MS = 60_000L;
    private static volatile long passoAt; private static volatile Intent confirmar;
    private static java.lang.ref.WeakReference<Activity> tela = new java.lang.ref.WeakReference<>(null);
    private static android.app.AlertDialog janela;
    /** Pura: tentativa parada há mais de 1 min não segura o botão. */
    public static boolean preso(long passo, long now) { return now - passo > PRESO_MS || now < passo; }
    /** Pura: "Baixando 12 de 44 MB (27%)". */
    public static String progresso(long feito, long total) { long mb = 1048576; return total > 0 ? "Baixando " + feito / mb + " de " + total / mb + " MB (" + Math.min(100, feito * 100 / total) + "%)" : "Baixando " + feito / mb + " MB"; }
    /** Pura: o que cada resposta do instalador quer dizer. */
    public static String motivo(int st, String msg) {
        String m = st == PackageInstaller.STATUS_FAILURE_BLOCKED ? "O celular bloqueou a instalação. No Samsung, veja Configurações → Segurança e privacidade → Bloqueador automático."
                : st == PackageInstaller.STATUS_FAILURE_ABORTED ? "A instalação foi cancelada." : st == PackageInstaller.STATUS_FAILURE_STORAGE ? "Falta espaço no celular."
                : st == PackageInstaller.STATUS_FAILURE_CONFLICT ? "A assinatura não bate com a do app instalado." : st == PackageInstaller.STATUS_FAILURE_INVALID ? "O arquivo veio com defeito. Tente de novo." : "A instalação falhou.";
        return msg == null || msg.isEmpty() ? m : m + "\n(" + msg + ")";
    }
    private static void log(Context c, String m) { try { Trail.log(c.getFilesDir(), "atualização", m); } catch (Throwable ignored) { } }
    private static void passo(Context c, String m) { passoAt = System.currentTimeMillis(); log(c, m); mostra(m); }
    private static void mostra(final String m) { new Handler(Looper.getMainLooper()).post(() -> { try { if (janela != null && janela.isShowing()) janela.setMessage(m); } catch (Throwable ignored) { } }); }
    private static void abre(final Activity a, String m) {
        try { if (janela != null) janela.dismiss(); } catch (Throwable ignored) { } janela = null; tela = new java.lang.ref.WeakReference<>(a);
        try {
            janela = new android.app.AlertDialog.Builder(a).setTitle("Atualização").setMessage(m).setPositiveButton("Instalar", null).setNeutralButton("Baixar pelo navegador", (d, w) -> navegador(a)).setNegativeButton("Fechar", null).show();
            final android.widget.Button b = janela.getButton(android.app.AlertDialog.BUTTON_POSITIVE);
            b.setOnClickListener(v -> { Intent k = confirmar; if (k != null) try { a.startActivity(k); return; } catch (Throwable ignored) { } if (!installing || preso(passoAt, System.currentTimeMillis())) { installing = false; install(a); } });
        } catch (Throwable ignored) { }
    }
    static void navegador(Activity a) { log(a, "baixar pelo navegador"); try { a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(LINK + "?t=" + System.currentTimeMillis() / 60000))); } catch (Throwable t) { toast(a, "Não achei um navegador"); } }

    /** Botão "Procurar atualização": sempre responde alguma coisa. */
    public static void procurar(final Activity a) {
        final Context app = a.getApplicationContext(); abre(a, "Procurando…"); final android.app.AlertDialog j = janela; try { j.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setVisibility(android.view.View.GONE); } catch (Throwable ignored) { }
        new Thread(() -> {
            final JSONObject o = best(fetch(VERSION_URLS[0]), fetch(VERSION_URLS[1])); if (o != null) guarda(app, o); final boolean nova = o != null && newer(o.optLong("versionCode"), current(app));
            log(app, "procurei: " + (o == null ? "sem resposta" : o.optString("versionName") + (nova ? " é nova" : ", já estou nela")));
            new Handler(Looper.getMainLooper()).post(() -> { try { if (a.isFinishing() || janela != j || !j.isShowing()) return; if (nova) install(a); else j.setMessage(o == null ? "Não consegui procurar. Confira a internet, ou baixe pelo navegador." : "Você já está na versão mais nova (" + Diag.VERSION + ")."); } catch (Throwable ignored) { } });
        }, "cc-update-find").start();
    }
    private static void guarda(Context app, JSONObject o) { p(app).edit().putLong("upd_at", System.currentTimeMillis()).putLong("upd_code", o.optLong("versionCode")).putString("upd_name", o.optString("versionName")).putString("upd_url", o.optString("url")).putString("upd_notes", o.optString("notes")).apply(); }

    /** Baixa e instala (o Android pede a confirmação). */
    public static void install(final Activity a) {
        final String url = p(a).getString("upd_url", "");
        if (!allowed(url)) { procurar(a); return; }
        if (installing && !preso(passoAt, System.currentTimeMillis())) { abre(a, "Já estou baixando…"); return; }
        if (!a.getPackageManager().canRequestPackageInstalls()) {
            log(a, "falta permitir instalar apps desconhecidos");
            new android.app.AlertDialog.Builder(a).setTitle("Falta uma permissão").setMessage("Na próxima tela, ligue a chave do Corrida Certa. Depois volte e toque em Atualizar de novo. É uma vez só.")
                    .setPositiveButton("Abrir", (d, w) -> { try { a.startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + a.getPackageName()))); } catch (Throwable t) { navegador(a); } })
                    .setNeutralButton("Baixar pelo navegador", (d, w) -> navegador(a)).setNegativeButton("Fechar", null).show();
            return;
        }
        installing = true; confirmar = null; abre(a, "Baixando a versão " + name(a) + "…");
        final Context app = a.getApplicationContext(); passo(app, "Baixando a versão " + name(a) + "…");
        new Thread(() -> {
            PackageInstaller.Session s = null; HttpURLConnection h = null;
            try {
                PackageInstaller pi = app.getPackageManager().getPackageInstaller();
                for (PackageInstaller.SessionInfo v : pi.getMySessions()) try { pi.abandonSession(v.getSessionId()); } catch (Throwable ignored) { } // tentativa velha presa
                PackageInstaller.SessionParams sp = new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
                sp.setAppPackageName(app.getPackageName());
                int id = pi.createSession(sp); s = pi.openSession(id);
                h = (HttpURLConnection) new URL(url).openConnection(); h.setRequestProperty("Accept-Encoding", "identity"); h.setConnectTimeout(15000); h.setReadTimeout(30000);
                int code = h.getResponseCode(); if (code != 200) throw new IllegalStateException("resposta " + code);
                long total = h.getContentLengthLong(), feito = 0, mostrado = 0;
                try (InputStream in = h.getInputStream(); OutputStream out = s.openWrite("cc.apk", 0, total)) {
                    byte[] b = new byte[65536]; int n; while ((n = in.read(b)) > 0) { out.write(b, 0, n); feito += n; passoAt = System.currentTimeMillis(); if (feito - mostrado >= 1048576) { mostrado = feito; mostra(progresso(feito, total)); } } s.fsync(out);
                }
                if (total > 0 && feito != total) throw new IllegalStateException("veio pela metade");
                registerReceiver(app);
                Intent cb = new Intent(ACTION).setPackage(app.getPackageName());
                PendingIntent pend = PendingIntent.getBroadcast(app, id, cb, PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0));
                passo(app, "Baixou. Se a pergunta do Android não abrir, toque em Instalar.");
                s.commit(pend.getIntentSender()); s.close(); s = null;
            } catch (Throwable t) {
                installing = false;
                if (s != null) try { s.abandon(); } catch (Throwable ignored) { }
                passo(app, "Não consegui baixar (" + t.getMessage() + "). Confira a internet e toque em Instalar, ou baixe pelo navegador.");
            } finally { if (h != null) h.disconnect(); }
        }, "cc-update-install").start();
    }

    private static BroadcastReceiver receiver;
    private static synchronized void registerReceiver(Context app) {
        if (receiver != null) return;
        receiver = new BroadcastReceiver() { @Override public void onReceive(Context c, Intent i) {
            int st = i.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE);
            if (st == PackageInstaller.STATUS_PENDING_USER_ACTION) {
                Intent k = i.getParcelableExtra(Intent.EXTRA_INTENT); passoAt = System.currentTimeMillis(); log(c, "o Android pediu a confirmação");
                if (k != null) { Activity a = tela.get(); confirmar = k; try { if (a != null && !a.isFinishing()) a.startActivity(k); else c.startActivity(new Intent(k).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (Throwable t) { passo(c, "Toque em Instalar para continuar."); } }
                return;
            }
            installing = false; confirmar = null;
            if (st != PackageInstaller.STATUS_SUCCESS) { String m = motivo(st, i.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)); passo(c, m); toast(c, m); }
        } };
        IntentFilter f = new IntentFilter(ACTION);
        if (Build.VERSION.SDK_INT >= 33) app.registerReceiver(receiver, f, Context.RECEIVER_NOT_EXPORTED); else app.registerReceiver(receiver, f);
    }

    private static void toast(final Context c, final String s) { new Handler(Looper.getMainLooper()).post(() -> { try { Toast.makeText(c, s, Toast.LENGTH_LONG).show(); } catch (Throwable ignored) { } }); }
    private static byte[] readAll(InputStream in) throws java.io.IOException { java.io.ByteArrayOutputStream o = new java.io.ByteArrayOutputStream(); byte[] b = new byte[8192]; int n; while ((n = in.read(b)) > 0) o.write(b, 0, n); return o.toByteArray(); }
}
