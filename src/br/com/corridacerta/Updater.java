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
import java.io.File;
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
            "https://raw.githubusercontent.com/ericfurquim05-source/corrida-certa-apk/main/version.json",
            /* 5.258 (Eric, 28/12 21:32: "a 57 não tá disponível no aplicativo"): o endereço acima fica até 5 min com a resposta velha; a API do GitHub mostra na hora */ "https://api.github.com/repos/ericfurquim05-source/corrida-certa/contents/version.json?ref=apk-rota77"};
    /** Pura: só baixa instalador dos projetos dele no GitHub. */
    public static boolean allowed(String url) { return url != null && (url.startsWith("https://raw.githubusercontent.com/ericfurquim05-source/corrida-certa") || url.startsWith("https://github.com/ericfurquim05-source/corrida-certa")); }
    /** Pura: das respostas dos canais, a versão mais nova que serve; null se nenhuma. */
    public static JSONObject best(String... bodies) { JSONObject b = null; for (String s : bodies) { JSONObject o = s == null ? null : parse(s); if (o != null && allowed(o.optString("url")) && (b == null || o.optLong("versionCode") > b.optLong("versionCode"))) b = o; } return b; }
    private static String fetch(String url) {
        try { HttpURLConnection h = (HttpURLConnection) new URL(url + (url.contains("?") ? "&t=" : "?t=") + (System.currentTimeMillis() / 60000)).openConnection();
            h.setConnectTimeout(8000); h.setReadTimeout(8000); h.setUseCaches(false); if (url.contains("api.github.com")) h.setRequestProperty("Accept", "application/vnd.github.raw"); if (h.getResponseCode() != 200) return null;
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
    /** " (13 MB, uma vez só)" ou " (já baixado)". */
    public static String peso(Context c) { JSONObject k = pedaco(c); long s = k != null ? k.optLong("size") : p(c).getLong("upd_size", 0); return pronto(c) != null ? " • já baixado, não gasta internet" : s > 0 ? " • " + Math.max(1, Math.round(s / 1048576.0)) + " MB" : ""; }
    public static String notes(Context c) { return p(c).getString("upd_notes", ""); }

    /** Procura versão nova em segundo plano (no máximo a cada 'gapMs'). */
    public static void maybeCheck(final Context c, long gapMs) {
        if (c == null || checking) return;
        final Context app = c.getApplicationContext() != null ? c.getApplicationContext() : c;
        long now = System.currentTimeMillis();
        if (now - p(app).getLong("upd_at", 0) < gapMs) return;
        checking = true; limpa(app);
        new Thread(() -> {
            try {
                JSONObject o = best(fetch(VERSION_URLS[2]), fetch(VERSION_URLS[0]), fetch(VERSION_URLS[1])); if (o == null) return;
                guarda(app, o);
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
    public static String progresso(long feito, long total) { long mb = 1048576; if (total > 0 && total < 10 * mb) return String.format(java.util.Locale.ROOT, "Baixando %.1f de %.1f MB (%d%%)", feito / (double) mb, total / (double) mb, Math.min(100, feito * 100 / total)).replace('.', ','); return total > 0 ? "Baixando " + feito / mb + " de " + total / mb + " MB (" + Math.min(100, feito * 100 / total) + "%)" : "Baixando " + feito / mb + " MB"; }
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
            janela = new android.app.AlertDialog.Builder(a).setTitle("Atualização").setMessage(m).setPositiveButton("Instalar", null).setNeutralButton(pronto(a) != null ? null : "Baixar pelo navegador", (d, w) -> navegador(a)).setNegativeButton("Fechar", null).show(); // já baixado: sem oferecer baixar de novo
            final android.widget.Button b = janela.getButton(android.app.AlertDialog.BUTTON_POSITIVE);
            b.setOnClickListener(v -> { Intent k = confirmar; if (k != null) try { a.startActivity(k); return; } catch (Throwable ignored) { } if (!installing || preso(passoAt, System.currentTimeMillis())) { installing = false; install(a); } });
        } catch (Throwable ignored) { }
    }
    static void navegador(Activity a) { log(a, "baixar pelo navegador"); try { a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(LINK + "?t=" + System.currentTimeMillis() / 60000))); } catch (Throwable t) { toast(a, "Não achei um navegador"); } }

    /** Botão "Procurar atualização": sempre responde alguma coisa. */
    public static void procurar(final Activity a) {
        final Context app = a.getApplicationContext(); abre(a, "Procurando…"); final android.app.AlertDialog j = janela; try { j.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setVisibility(android.view.View.GONE); } catch (Throwable ignored) { }
        new Thread(() -> {
            final JSONObject o = best(fetch(VERSION_URLS[2]), fetch(VERSION_URLS[0]), fetch(VERSION_URLS[1])); if (o != null) guarda(app, o); final boolean nova = o != null && newer(o.optLong("versionCode"), current(app));
            log(app, "procurei: " + (o == null ? "sem resposta" : o.optString("versionName") + (nova ? " é nova" : ", já estou nela")));
            new Handler(Looper.getMainLooper()).post(() -> { try { if (a.isFinishing() || janela != j || !j.isShowing()) return; if (nova) install(a); else j.setMessage(o == null ? "Não consegui procurar. Confira a internet, ou baixe pelo navegador." : "Você já está na versão mais nova (" + Diag.VERSION + ")."); } catch (Throwable ignored) { } });
        }, "cc-update-find").start();
    }
    private static void guarda(Context app, JSONObject o) { p(app).edit().putLong("upd_at", System.currentTimeMillis()).putLong("upd_code", o.optLong("versionCode")).putString("upd_name", o.optString("versionName")).putString("upd_url", o.optString("url")).putString("upd_notes", o.optString("notes")).putLong("upd_size", o.optLong("size")).putString("upd_sha", o.optString("sha256")).putString("upd_patch", o.optJSONObject("patch") == null ? "" : o.optJSONObject("patch").toString()).apply(); } // 5.292: o pedaço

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
        final Context app = a.getApplicationContext(); final long vez = ++corrida; installing = true; confirmar = null; sessao = -1;
        final File ja = pronto(app); final String ini = ja != null ? "Já está baixado. Instalando…" : "Baixando a versão " + name(a) + "…"; abre(a, ini); passo(app, ini);
        new Thread(() -> {
            try {
                File f = ja;
                if (f == null) { f = arquivo(app, p(app).getLong("upd_code", 0));
                    final Anda anda = (feito, total) -> { if (vez != corrida) throw new IllegalStateException("outra tentativa começou"); passoAt = System.currentTimeMillis(); mostra(progresso(feito, total)); };
                    final long tam = p(app).getLong("upd_size", 0); final String sha = p(app).getString("upd_sha", ""); JSONObject k = pedaco(app); String r = null;
                    if (k != null) { r = menor(k, url, new File(app.getApplicationInfo().sourceDir), f, tam, sha, anda); if (vez != corrida) return; log(app, r == null ? "baixou só o que mudou: " + k.optLong("size") / 1024 + " KB" : "não deu para baixar só o que mudou (" + r + "): vai inteiro"); }
                    if (k == null || r != null) { baixa(url, f, tam, sha, anda); log(app, "baixou inteiro: " + f.length() / 1048576 + " MB (fica guardado até instalar)"); } }
                if (vez == corrida) entrega(app, f, 0, vez);
            } catch (Throwable t) { if (vez != corrida) return; installing = false; passo(app, "A internet caiu (" + t.getMessage() + "). O que já baixou está guardado: toque em Instalar e continua de onde parou."); }
        }, "cc-update-install").start();
    }

    // ---------- 5.246 (Eric, 27/12 12:20, no 4G: "tive que baixar 3 vezes pra instalar... gastei 150 MB"): baixa uma vez só ----------
    // ---------- 5.292 (Eric, 02/01 07:51: "atualização tem que ser só uma atualização, não baixar todo o aplicativo de volta"): baixa só o que mudou ----------
    /** O pedaço da versão nova, ou null. */ static JSONObject pedaco(Context c) { try { JSONObject k = new JSONObject(p(c).getString("upd_patch", "")); return allowed(k.optString("url")) && k.optLong("size") > 0 && k.optString("sha256").length() == 64 ? k : null; } catch (Throwable t) { return null; } }
    public static final long MAX_BUSCA = 12L * 1048576;
    /** Baixa o pedaço e monta o instalador com o que já está no celular. Devolve null se deu certo, ou o motivo para baixar inteiro. Queda de internet sai como exceção (não vira 49 MB). Testável sem Android. */
    public static String menor(JSONObject k, final String url, File instalado, File destino, long tam, String sha, Anda anda) throws Exception {
        if (tam <= 0 || sha == null || sha.length() != 64) return "sem conferência"; File g = new File(destino.getPath() + ".ccp"), novo = new File(destino.getPath() + ".novo");
        try { baixa(k.optString("url"), g, k.optLong("size"), k.optString("sha256"), anda); } catch (java.io.IOException e) { String m = String.valueOf(e.getMessage()); if (m.startsWith("resposta 4") || m.contains("defeito")) { g.delete(); return m; } throw e; }
        try { Pedaco.monta(g, instalado, novo, tam, (de, n) -> trecho(url, de, n), MAX_BUSCA); if (!sha.equalsIgnoreCase(sha(novo))) return "montado diferente"; destino.delete(); return novo.renameTo(destino) ? null : "não guardou"; }
        catch (java.io.IOException e) { return String.valueOf(e.getMessage()); } finally { g.delete(); novo.delete(); }
    }
    private static byte[] trecho(String url, long de, int n) throws java.io.IOException {
        HttpURLConnection h = (HttpURLConnection) new URL(url).openConnection(); try { h.setRequestProperty("Accept-Encoding", "identity"); h.setConnectTimeout(15000); h.setReadTimeout(30000); h.setRequestProperty("Range", "bytes=" + de + "-" + (de + n - 1)); if (h.getResponseCode() != 206) throw new java.io.IOException("resposta " + h.getResponseCode()); try (InputStream in = h.getInputStream()) { passoAt = System.currentTimeMillis(); return readAll(in); } } finally { h.disconnect(); } }
    private static volatile long corrida; private static volatile int sessao = -1, tentou;
    public interface Anda { void em(long feito, long total); }
    static File arquivo(Context c, long code) { File d = new File(c.getNoBackupFilesDir(), "atualizacao"); d.mkdirs(); return new File(d, "cc_" + code + ".apk"); }
    /** O instalador da versão nova já baixado e conferido, ou null. */
    static File pronto(Context c) { try { File f = arquivo(c, p(c).getLong("upd_code", 0)); return f.exists() && available(c) ? f : null; } catch (Throwable t) { return null; } }
    /** Apaga instalador de versão que já está instalada (ou mais velha). */
    static void limpa(Context c) { try { File[] l = new File(c.getNoBackupFilesDir(), "atualizacao").listFiles(); if (l == null) return; long cur = current(c); for (File f : l) if (velho(f.getName(), cur)) f.delete(); } catch (Throwable ignored) { } }
    public static boolean velho(String nome, long atual) { java.util.regex.Matcher m = java.util.regex.Pattern.compile("cc_(\\d+)\\.apk(?:\\.ccp|\\.novo)?(?:\\.part)?").matcher(nome); return !m.matches() || Long.parseLong(m.group(1)) <= atual; }
    public static String sha(File f) throws Exception {
        java.security.MessageDigest d = java.security.MessageDigest.getInstance("SHA-256"); try (InputStream in = new java.io.FileInputStream(f)) { byte[] b = new byte[65536]; int n; while ((n = in.read(b)) > 0) d.update(b, 0, n); }
        StringBuilder s = new StringBuilder(); for (byte x : d.digest()) s.append(String.format("%02x", x)); return s.toString();
    }
    public static volatile long PAUSA_MS = 3000;
    /** Baixa para "destino.part" e só troca o nome quando está inteiro. Se cair, continua de onde parou (até 6 quedas seguidas sem andar). Testável sem Android. */
    public static void baixa(String url, File destino, long tamanho, String sha256, Anda anda) throws Exception {
        File part = new File(destino.getPath() + ".part"); int quedas = 0; boolean refez = false;
        while (true) {
            long tem = part.length(), antes = tem; if (tamanho > 0 && tem > tamanho) { part.delete(); tem = 0; }
            if (!(tamanho > 0 && tem == tamanho)) {
                HttpURLConnection h = null;
                try {
                    h = (HttpURLConnection) new URL(url).openConnection(); h.setRequestProperty("Accept-Encoding", "identity"); h.setConnectTimeout(15000); h.setReadTimeout(30000);
                    if (tem > 0) h.setRequestProperty("Range", "bytes=" + tem + "-");
                    int code = h.getResponseCode(); if (code == 416) { part.delete(); if (++quedas > 6) throw new java.io.IOException("resposta 416"); continue; }
                    if (code != 200 && code != 206) throw new java.io.IOException("resposta " + code);
                    String cr = h.getHeaderField("Content-Range"); boolean segue = code == 206 && cr != null && cr.startsWith("bytes " + tem + "-"); if (!segue && code == 206) { part.delete(); throw new java.io.IOException("pedaço errado"); }
                    if (!segue) tem = 0; long falta = h.getContentLengthLong(), total = falta >= 0 ? tem + falta : tamanho, mostrado = tem;
                    try (InputStream in = h.getInputStream(); OutputStream out = new java.io.FileOutputStream(part, segue)) {
                        byte[] b = new byte[65536]; int n; while ((n = in.read(b)) > 0) { out.write(b, 0, n); tem += n; if (tem - mostrado >= 524288) { mostrado = tem; if (anda != null) anda.em(tem, total); } }
                    }
                    if (total > 0 && tem < total) throw new java.io.IOException("caiu no meio");
                } catch (java.io.IOException e) {
                    quedas = part.length() > antes ? 1 : quedas + 1; if (quedas > 6) throw e;
                    if (anda != null) anda.em(part.length(), tamanho); Thread.sleep(PAUSA_MS); continue;
                } finally { if (h != null) h.disconnect(); }
            }
            boolean ok = (tamanho <= 0 || part.length() == tamanho) && (sha256 == null || sha256.isEmpty() || sha256.equalsIgnoreCase(sha(part)));
            if (!ok) { part.delete(); if (refez) throw new java.io.IOException("arquivo veio com defeito"); refez = true; continue; }
            destino.delete(); if (!part.renameTo(destino)) throw new java.io.IOException("não consegui guardar o arquivo"); return;
        }
    }
    /** "Session files in use" (26/12 18:12 e 27/12 12:12 e 12:13): o celular ainda mexia no arquivo. Tenta de novo com o mesmo arquivo, esperando mais. */
    public static final long[] ESPERA_MS = {1500, 8000, 20_000};
    public static boolean tentaDeNovo(int st, String msg, int vez) { return st != PackageInstaller.STATUS_SUCCESS && msg != null && (msg.contains("files in use") || msg.contains("INVALID_URI") || msg.contains("INTERNAL_ERROR")) && vez + 1 < ESPERA_MS.length; }
    private static void entrega(final Context app, final File f, final int n, final long vez) {
        PackageInstaller.Session s = null;
        try {
            tentou = n; PackageInstaller pi = app.getPackageManager().getPackageInstaller();
            for (PackageInstaller.SessionInfo v : pi.getMySessions()) try { pi.abandonSession(v.getSessionId()); } catch (Throwable ignored) { } // tentativa velha presa
            PackageInstaller.SessionParams sp = new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL); sp.setAppPackageName(app.getPackageName()); sp.setSize(f.length());
            int id = pi.createSession(sp); s = pi.openSession(id);
            try (InputStream in = new java.io.FileInputStream(f); OutputStream out = s.openWrite("cc.apk", 0, f.length())) { byte[] b = new byte[65536]; int k; while ((k = in.read(b)) > 0) out.write(b, 0, k); s.fsync(out); }
            passo(app, n == 0 ? "Baixado. Preparando a instalação…" : "O celular ainda estava mexendo no arquivo. Tentando de novo SEM baixar (" + (n + 1) + " de " + ESPERA_MS.length + ")…");
            Thread.sleep(ESPERA_MS[n]); if (vez != corrida) { s.abandon(); s = null; return; }
            registerReceiver(app); sessao = id;
            Intent cb = new Intent(ACTION).setPackage(app.getPackageName());
            PendingIntent pend = PendingIntent.getBroadcast(app, id, cb, PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0));
            passo(app, "Pronto. Se a pergunta do Android não abrir, toque em Instalar.");
            s.commit(pend.getIntentSender()); s.close(); s = null;
        } catch (Throwable t) {
            if (s != null) try { s.abandon(); } catch (Throwable ignored) { }
            if (vez != corrida) return; installing = false; passo(app, "Não consegui instalar (" + t.getMessage() + "). O arquivo está guardado: toque em Instalar, não baixa de novo.");
        }
    }

    private static BroadcastReceiver receiver;
    private static synchronized void registerReceiver(final Context app) {
        if (receiver != null) return;
        receiver = new BroadcastReceiver() { @Override public void onReceive(final Context c, Intent i) {
            int st = i.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE), id = i.getIntExtra(PackageInstaller.EXTRA_SESSION_ID, -1);
            if (id != -1 && id != sessao) return; // 5.246: resposta de uma tentativa velha não derruba a de agora
            if (st == PackageInstaller.STATUS_PENDING_USER_ACTION) {
                Intent k = i.getParcelableExtra(Intent.EXTRA_INTENT); passoAt = System.currentTimeMillis(); log(c, "o Android pediu a confirmação");
                if (k != null) { Activity a = tela.get(); confirmar = k; try { if (a != null && !a.isFinishing()) a.startActivity(k); else c.startActivity(new Intent(k).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (Throwable t) { passo(c, "Toque em Instalar para continuar."); } }
                return;
            }
            confirmar = null; sessao = -1; if (st == PackageInstaller.STATUS_SUCCESS) { installing = false; return; }
            String msg = i.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE); final File f = pronto(app); final long vez = corrida; final int n = tentou + 1;
            log(c, "o Android respondeu: " + motivo(st, msg));
            if (f != null && tentaDeNovo(st, msg, tentou)) { passoAt = System.currentTimeMillis(); new Thread(() -> entrega(app, f, n, vez), "cc-update-retry").start(); return; }
            installing = false; String m = motivo(st, msg) + (f != null ? "\n\nO arquivo está guardado: toque em Instalar, não baixa de novo." : ""); passo(c, m); toast(c, m);
        } };
        IntentFilter f = new IntentFilter(ACTION);
        if (Build.VERSION.SDK_INT >= 33) app.registerReceiver(receiver, f, Context.RECEIVER_NOT_EXPORTED); else app.registerReceiver(receiver, f);
    }

    private static void toast(final Context c, final String s) { new Handler(Looper.getMainLooper()).post(() -> { try { Toast.makeText(c, s, Toast.LENGTH_LONG).show(); } catch (Throwable ignored) { } }); }
    private static byte[] readAll(InputStream in) throws java.io.IOException { java.io.ByteArrayOutputStream o = new java.io.ByteArrayOutputStream(); byte[] b = new byte[8192]; int n; while ((n = in.read(b)) > 0) o.write(b, 0, n); return o.toByteArray(); }
}
