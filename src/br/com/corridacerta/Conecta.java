package br.com.corridacerta;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.Intent;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 5.170 (Eric, 09/12 21:48, olhando o Gentilly): "iniciar jornada liga a 99, o Uber e o Rota"; "pausar e finalizar desligam todos os aplicativos".
 * Abre cada app, acha pelo texto da tela o botão de ficar online (ou offline) e toca nele; depois volta para o app que estava na frente.
 * Só toca em botões com o nome exato da lista (nunca "Sair", "Iniciar", "Aceitar", "Recusar", "Cancelar"). Tudo vai pro diagnóstico.
 * O Rota é às cegas na primeira vez: o app nunca viu a tela de conectar dele; se não achar, grava os textos da tela para a próxima versão.
 */
public final class Conecta {
    private Conecta() {}
    public static final String N99 = "99", UBER = "Uber", ROTA = "Rota";
    public static final int ON = 1, OFF = 0, UNKNOWN = -1;

    // ---------- funções puras (testadas) ----------
    public static String norm(String s) {
        if (s == null) return "";
        String n = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        return n.toLowerCase(Locale.ROOT).replace(' ', ' ').replaceAll("\\s+", " ").trim();
    }
    static final String[] ONLINE = {"ficar online", "voltar a ficar online", "ficar on-line", "voltar a ficar on-line", "conectar", "conecte-se", "ficar disponivel", "ir online", "ficar online agora"};
    static final String[] OFFLINE = {"ficar offline", "ficar off-line", "desconectar", "sim, desconectar", "desconectar agora", "ficar indisponivel", "sim, ficar offline", "ficar offline agora"};
    static final String[] NEVER = {"sair", "iniciar", "aceitar", "recusar", "cancelar", "excluir", "apagar", "encerrar"};

    /** O texto é exatamente um botão de ligar (online=true) ou desligar? */
    public static boolean isTarget(String label, boolean online) {
        String n = norm(label);
        if (n.isEmpty() || n.length() > 30) return false;
        for (String bad : NEVER) if (n.contains(bad)) return false;
        for (String t : online ? ONLINE : OFFLINE) if (n.equals(t)) return true;
        return false;
    }

    /** 5.175 (Eric, 10/12 00:59: "o Rota só tem que apertar Começar e responder Sim, para ficar online e para ficar offline"):
     *  botão que liga E desliga. Só no Rota, e só com o estado lido (senão poderia ligar quando era para desligar). */
    public static boolean isToggle(String app, String label) { return ROTA.equals(app) && norm(label).equals("comecar"); }
    /** A pergunta da tela vai no sentido certo? ("Você quer ficar online?" só quando é para ligar.) Pura. */
    public static boolean confirmOk(List<String> texts, boolean online) {
        boolean asksOn = false, asksOff = false;
        for (String t : texts) { String n = norm(t); if (!n.contains("?")) continue; /* só a pergunta da tela */ if (n.contains("ficar offline") || n.contains("ficar off-line") || n.contains("desconectar") || n.contains("ficar desconectad") || n.contains("parar de receber")) asksOff = true; else if (n.contains("ficar online") || n.contains("ficar on-line") || n.contains("conectar") || n.contains("ficar conectad") || n.contains("receber corridas")) asksOn = true; }
        return online ? !asksOff : !asksOn;
    }
    /** Pela tela do app: online (1), offline (0) ou não dá pra saber (-1). */
    public static int state(String app, List<String> texts) {
        boolean on = false, off = false;
        if (texts == null) return UNKNOWN;
        for (String t : texts) {
            String n = norm(t);
            if (n.isEmpty()) continue;
            if (UBER.equals(app)) {
                if (n.startsWith("voce esta offline") || n.startsWith("voce esta off-line")) off = true;
                else if (n.startsWith("voce esta online") || n.startsWith("voce esta on-line")) on = true;
            } else if (N99.equals(app)) {
                if (n.contains("conecte-se para") || n.equals("desconectado") || n.startsWith("voce esta desconectad") || n.startsWith("voce esta offline")) off = true;
                else if (n.equals("conectado") || n.startsWith("voce esta conectad") || n.startsWith("buscando") || n.startsWith("voce esta online")) on = true;
            } else {
                if (n.equals("desconectado") || n.equals("offline") || n.equals("indisponivel") || n.startsWith("voce esta desconectad") || n.startsWith("voce esta offline")) off = true;
                else if (n.equals("conectado") || n.equals("online") || n.equals("disponivel") || n.startsWith("voce esta conectad") || n.startsWith("voce esta online")) on = true;
            }
        }
        if (off && !on) return OFF;
        if (on && !off) return ON;
        if (UBER.equals(app) && !on && !off) { // o botão diz o contrário do estado
            for (String t : texts) { String n = norm(t); if (n.equals("ficar offline")) on = true; if (n.equals("ficar online") || n.equals("voltar a ficar online")) off = true; }
            if (off != on) return off ? OFF : ON;
        }
        return UNKNOWN;
    }

    /** Onde tocar quando o botão não aparece na acessibilidade (só com o offline confirmado): proporção da tela, do Gentilly (1080 x 2340). */
    public static float[] fallback(String app) {
        if (N99.equals(app)) return new float[]{0.5f, 1916.5f / 2340f};
        if (UBER.equals(app)) return new float[]{0.5f, 1923.5f / 2340f};
        return null; // Rota: às cegas, sem toque no escuro
    }

    /** Pura: na foto, qual texto é o botão? conf = a confirmação ("Sim"). Só nome exato, como na tela. */
    public static int acha(String app, List<String> l, boolean online, boolean conf, int st, List<String> tudo) { for (int k = l.size() - 1; k >= 0; k--) { String t = l.get(k).replaceAll("[^\\p{L}\\p{N}, -]", "").trim(); if (conf ? isConfirm(t) : isTarget(t, online) || st == (online ? OFF : ON) && isToggle(app, t)) return k; } return -1; }

    // ---------- pacotes ----------
    public static String[] pkgs(Context c, String app) {
        if (N99.equals(app)) return new String[]{"com.app99.driver", "com.taxis99"};
        if (UBER.equals(app)) return new String[]{"com.ubercab.driver"};
        String x = null; try { x = Store.prefs(c).getString("pkg_rota77", ""); } catch (Throwable ignored) { }
        return x != null && !x.trim().isEmpty() && !x.trim().equals("br.com.rota77.taxi.drivermachine") ? new String[]{x.trim(), "br.com.rota77.taxi.drivermachine"} : new String[]{"br.com.rota77.taxi.drivermachine"};
    }
    public static String appOf(Context c, CharSequence pkg) {
        if (pkg == null) return null; String p = pkg.toString();
        for (String a : new String[]{N99, UBER, ROTA}) for (String k : pkgs(c, a)) if (k.equalsIgnoreCase(p)) return a;
        return null;
    }

    // ---------- execução ----------
    private static volatile boolean running; private static volatile long runningSince;
    public static volatile String last = "";
    public static boolean running() { return running && System.currentTimeMillis() - runningSince < 90_000L; }
    private static Handler h;

    /** Liga (online=true) ou desliga os apps, um de cada vez, e volta pro app que estava na frente. */
    public static void run(Context any, final boolean online, final String[] apps, final String why, final boolean goBack) {
        final CopilotService s = CopilotService.instance;
        Context c = s != null ? s : any;
        if (s == null) { log(c, "sem a acessibilidade ligada: não deu para " + (online ? "conectar" : "desconectar") + " os apps"); toast(c, "Ligue a acessibilidade do Corrida Certa para o app " + (online ? "ligar" : "desligar") + " a 99, o Uber e o Rota"); return; }
        toast(s, (online ? "Ligando " : "Desligando ") + String.join(", ", apps) + "…");
        if (running()) { log(s, "já está conectando/desconectando; pedido ignorado: " + why); return; }
        running = true; runningSince = System.currentTimeMillis();
        if (h == null) h = new Handler(Looper.getMainLooper());
        String prev = null; try { AccessibilityNodeInfo r = s.getRootInActiveWindow(); if (r != null && r.getPackageName() != null) prev = r.getPackageName().toString(); } catch (Throwable ignored) { }
        log(s, (online ? "conectar " : "desconectar ") + String.join(", ", apps) + " (" + why + ")");
        new Job(s, online, apps, goBack ? prev : null).next();
    }

    interface Fim { void com(java.util.Map<String, Integer> r); }
    /** 5.278 (Eric, 31/12 08:52): só porque ele mandou, por voz. Mais ligeiro, conta o resultado de cada app e volta para o que estava na tela. */
    static void voz(Context c, final boolean online, final String[] apps, final Fim fim) {
        final CopilotService s = CopilotService.instance; final java.util.LinkedHashMap<String, Integer> r = new java.util.LinkedHashMap<>(); for (String a : apps) r.put(a, 0); if (s == null) { fim.com(r); return; }
        Olhos.tela().post(() -> { if (online && Jornada.busy(s, System.currentTimeMillis())) { for (String a : apps) r.put(a, -1); fim.com(r); return; } if (running()) { fim.com(r); return; }
            running = true; runningSince = System.currentTimeMillis(); if (h == null) h = new Handler(Looper.getMainLooper()); String prev = Olhos.ativo(s); log(s, (online ? "ligar " : "desligar ") + String.join(", ", apps) + " (voz)"); Job j = new Job(s, online, apps, prev); j.rapido = true; j.r = r; j.fim = fim; j.fila().post(j::next); });
    }

    /** App já na frente (reconectar): só procura e toca, sem abrir nada nem voltar. */
    public static void here(final CopilotService s, final String app, final boolean online, final String why) {
        if (s == null || running() || !front(s, app)) return; // só com o app na frente
        running = true; runningSince = System.currentTimeMillis();
        if (h == null) h = new Handler(Looper.getMainLooper());
        log(s, (online ? "reconectar " : "desconectar ") + app + " (" + why + ")");
        Job j = new Job(s, online, new String[]{app}, null); j.i = 0; j.launched = true; h.postDelayed(j::check, 300);
    }

    private static final class Job {
        final CopilotService s; final boolean online; final String[] apps; final String back;
        int i = -1, tries, clicks, checks; boolean fallbackDone, launched, swiped, toggled; String pkg; boolean rapido; java.util.Map<String, Integer> r; Fim fim; long passo() { return rapido ? 600 : 1200; }
        /** 5.279 (31/12 09:24: a busca do botão travou o app 3 s): por voz roda fora da linha da tela. */ Handler fila() { return rapido ? Olhos.linha("conecta") : h; }
        private List<String> fl; private List<int[]> fb; private volatile boolean fotografando; private int fotos; private String fotoErro = ""; private long clicouEm, comecouEm;
        /** Pura fora daqui: o botão certo na foto. */ private int naFoto(boolean conf, int st, List<String> tudo) { return fl == null ? -1 : acha(apps[i], fl, online, conf, st, tudo); }
        /** Por voz: a tela, a foto e o aviso do próprio app; toca, espera ficar e só então sai. */
        private boolean ligeiro(String app, List<String> texts, int st) {
            long now = System.currentTimeMillis(); if (comecouEm == 0) comecouEm = now; List<String> tudo = new ArrayList<>(texts); if (fl != null) tudo.addAll(fl); if (st == UNKNOWN && fl != null) st = state(app, fl);
            int av = Jornada.statusDesde(app, clicouEm > 0 ? clicouEm : now + 1); if (st == UNKNOWN && av == (online ? ON : OFF)) st = av;
            if (st == (online ? ON : OFF)) { log(s, app + (clicks > 0 ? ": ficou " : ": já estava ") + (online ? "online" : "offline") + " em " + (now - comecouEm) + " ms"); r.put(app, clicks > 0 ? 1 : 2); Jornada.status(app, st); next(); return true; }
            if (now - comecouEm > 28_000L) { String t = String.join(" | ", tudo); log(s, app + ": não deu para " + (online ? "ligar" : "desligar") + " • toques " + clicks + " • fotos " + fotos + " " + fotoErro + " • tela: " + (t.length() > 600 ? t.substring(0, 600) : t)); next(); return true; }
            boolean pode = clicks < 4 && (clicouEm == 0 || now - clicouEm > (clicks > 0 && naFoto(true, st, tudo) >= 0 ? 700 : 3500)); int k = pode && clicks > 0 && confirmOk(tudo, online) ? naFoto(true, st, tudo) : -1; if (pode && k < 0) k = naFoto(false, st, tudo);
            if (k >= 0) { int[] q = fb.get(k); String n = fl.get(k); fl = null; fb = null; clicks++; clicouEm = now; UberReader.tapAt(s, (q[0] + q[2]) / 2, (q[1] + q[3]) / 2, 90); log(s, app + ": toquei em \"" + n + "\" pela foto"); posta(900); return true; }
            fl = null; fb = null; if (!fotografando) { fotografando = true; Foto.le(s, app, (l, c, e) -> { fl = l; fb = c; fotoErro = e == null ? "" : e; if (e == null) fotos++; fotografando = false; }); } return false;
        }
        private void posta(long ms) { fila().postDelayed(this::check, ms); }
        Job(CopilotService s, boolean online, String[] apps, String back) { this.s = s; this.online = online; this.apps = apps; this.back = back; }
        void next() {
            i++; fl = null; fb = null; fotos = 0; clicouEm = comecouEm = 0; tries = 0; clicks = 0; checks = 0; fallbackDone = false; launched = false; swiped = false; toggled = false;
            if (i >= apps.length) { finish(); return; }
            String app = apps[i];
            Intent in = null; pkg = null;
            for (String p : pkgs(s, app)) { in = launch(s, p); if (in != null) { pkg = p; break; } }
            if (in == null) { log(s, app + ": app não encontrado no celular"); toast(s, app + ": não achei o app no celular"); next(); return; }
            try { in.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED); s.startActivity(in); launched = true; } catch (Throwable t) { log(s, app + ": não abriu (" + t.getClass().getSimpleName() + ")"); next(); return; }
            fila().postDelayed(this::check, rapido ? 900 : 2600);
        }
        void check() {
            try {
                if (online && Jornada.busy(s, System.currentTimeMillis())) { running = false; if (fim != null) { for (int k = Math.max(0, i); k < apps.length; k++) r.put(apps[k], -1); fim.com(r); fim = null; return; } log(s, (i >= 0 && i < apps.length ? apps[i] : "apps") + ": corrida em andamento, parei de mexer nos apps"); return; } // 5.208 (15/12 21:56: o reconectar puxou o painel do Uber 1 s depois do aceite)
                String app = apps[i];
                AccessibilityNodeInfo root = rootOf(s, app);
                if (root == null) { if (++tries >= (rapido ? 26 : 12)) { log(s, app + ": a tela do app não apareceu"); next(); } else fila().postDelayed(this::check, passo()); return; }
                List<String> texts = new ArrayList<>(); collect(root, texts, 0);
                int st = state(app, texts);
                if (st == (online ? ON : OFF)) { log(s, app + (clicks > 0 ? ": ficou " : ": já estava ") + (online ? "online" : "offline")); if (r != null) r.put(app, clicks > 0 ? 1 : 2); Jornada.status(app, st); next(); return; }
                if (++checks > (rapido ? 80 : 25)) { log(s, app + ": demorou demais, desisti"); next(); return; }
                boolean loading = false; for (String t : texts) if (norm(t).startsWith("carregando")) loading = true;
                if (loading) { fila().postDelayed(this::check, passo()); return; } // 5.175: a 99 mostra "Carregando…" depois do Conectar: espera
                if (rapido && ligeiro(app, texts, st)) return; // 5.279
                AccessibilityNodeInfo b = null;
                if (rapido && clicouEm > 0 && System.currentTimeMillis() - clicouEm < 1500) { posta(500); return; }
                if (clicks > 0 && clicks < 4) { b = confirm(root, 0); if (b != null && !confirmOk(texts, online)) { log(s, app + ": a pergunta da tela é para o outro lado; não confirmei"); b = null; } } // "Você quer ficar online? Sim"
                if (b == null && clicks < 3) b = find(root, online, 0);
                if (b == null && clicks == 0 && st != UNKNOWN) { AccessibilityNodeInfo tg = findToggle(root, app, 0); if (tg != null) { b = tg; toggled = true; } } // Rota: "Começar" (5.177: uma vez só; tocar de novo desfazia)
                if (b == null && UBER.equals(app) && !swiped && front(s, app)) {
                    if (rapido && tries < 2) { tries++; fila().postDelayed(this::check, passo()); return; } /* 5.278: a tela do Uber ainda está montando */ swiped = true; swipeUp(s); log(s, "Uber: puxei o painel de baixo pra cima"); fila().postDelayed(this::check, 1500); return; } // 5.175: o botão fica no painel de baixo
                if (b != null) {
                    String label = label(b); boolean ok = click(s, b); clicks++; clicouEm = System.currentTimeMillis();
                    log(s, app + ": toquei em \"" + label + "\"" + (ok ? "" : " (pela tela)"));
                    fila().postDelayed(this::check, toggled && clicks == 1 ? 2500 : rapido ? 900 : 1800); return;
                }
                float[] fb = fallback(app);
                int stFb = st != UNKNOWN ? st : N99.equals(app) && tries >= (rapido ? 9 : 3) ? Jornada.status(app) : UNKNOWN; // 5.177: a 99 avisa "Desconectado" na notificação mesmo sem mostrar a tela
                if (online && stFb == OFF && !fallbackDone && fb != null && front(s, app)) { // toque no escuro só com o app na frente
                    fallbackDone = true; clicks++; clicouEm = System.currentTimeMillis(); android.util.DisplayMetrics m = new android.util.DisplayMetrics();
                    try { ((android.view.WindowManager) s.getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay().getRealMetrics(m); } catch (Throwable t) { m = s.getResources().getDisplayMetrics(); }
                    int x = Math.round(m.widthPixels * fb[0]), y = Math.round(m.heightPixels * fb[1]);
                    UberReader.tapAt(s, x, y, 90); log(s, app + ": offline e sem botão com nome; toque no botão de baixo (" + x + "," + y + ")");
                    fila().postDelayed(this::check, 1800); return;
                }
                if (++tries >= (toggled ? 6 : 8) && !rapido) { // 5.177: a 99 demora a mostrar o botão (só o mapa aparece no começo)
                    String sample = String.join(" | ", texts.subList(0, Math.min(30, texts.size())));
                    log(s, app + ": não achei o botão de " + (online ? "ficar online" : "ficar offline") + (st == UNKNOWN ? " (estado não lido)" : "") + ". Tela: " + (sample.length() > 500 ? sample.substring(0, 500) : sample));
                    next(); return;
                }
                fila().postDelayed(this::check, passo());
            } catch (Throwable t) { log(s, "erro ao conectar: " + t); next(); }
        }
        void finish() {
            running = false; if (fim != null) { fim.com(r); if (back != null && !back.equals(pkg)) volta(); return; } toast(s, last);
            if (back == null || appOf(s, back) != null) return; volta();
        }
        private void volta() {
            try { Intent in = s.getPackageManager().getLaunchIntentForPackage(back); if (in != null) { in.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED); s.startActivity(in); } else s.performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME); } catch (Throwable ignored) { }
        }
    }

    static AccessibilityNodeInfo rootOf(CopilotService s, String app) {
        try { AccessibilityNodeInfo r = s.getRootInActiveWindow(); if (r != null && app.equals(appOf(s, r.getPackageName()))) return r; } catch (Throwable ignored) { }
        try { List<AccessibilityWindowInfo> ws = s.getWindows(); if (ws != null) for (AccessibilityWindowInfo w : ws) { AccessibilityNodeInfo r = w.getRoot(); if (r != null && app.equals(appOf(s, r.getPackageName()))) return r; } } catch (Throwable ignored) { }
        return null;
    }
    /** Intent para abrir o app; 5.172: com o &lt;queries&gt; no manifesto e, se o Android não der, pela tela inicial do app. */
    static Intent launch(Context c, String pkg) {
        try { Intent in = c.getPackageManager().getLaunchIntentForPackage(pkg); if (in != null) return in; } catch (Throwable ignored) { }
        try { Intent q = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(pkg);
            List<android.content.pm.ResolveInfo> r = c.getPackageManager().queryIntentActivities(q, 0);
            if (r != null && !r.isEmpty()) return new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setClassName(pkg, r.get(0).activityInfo.name); } catch (Throwable ignored) { }
        return null;
    }
    static void toast(final Context c, final String m) { try { new Handler(Looper.getMainLooper()).post(() -> { try { android.widget.Toast.makeText(c, m, android.widget.Toast.LENGTH_LONG).show(); } catch (Throwable ignored) { } }); } catch (Throwable ignored) { } }
    static boolean front(CopilotService s, String app) { try { AccessibilityNodeInfo r = s.getRootInActiveWindow(); return r != null && app.equals(appOf(s, r.getPackageName())); } catch (Throwable t) { return false; } }
    static void collect(AccessibilityNodeInfo n, List<String> out, int depth) {
        if (n == null || depth > 40 || out.size() > 400) return;
        CharSequence t = n.getText(), d = n.getContentDescription();
        if (t != null && t.length() > 0) out.add(t.toString()); else if (d != null && d.length() > 0) out.add(d.toString());
        for (int k = 0; k < n.getChildCount(); k++) { AccessibilityNodeInfo ch = n.getChild(k); if (ch != null) collect(ch, out, depth + 1); }
    }
    static String label(AccessibilityNodeInfo n) { CharSequence t = n.getText(), d = n.getContentDescription(); return String.valueOf(t != null && t.length() > 0 ? t : d); }
    static AccessibilityNodeInfo findToggle(AccessibilityNodeInfo n, String app, int depth) {
        if (n == null || depth > 40) return null;
        CharSequence t = n.getText(), d = n.getContentDescription();
        if (((t != null && isToggle(app, t.toString())) || (d != null && isToggle(app, d.toString()))) && n.isVisibleToUser()) return n;
        for (int k = 0; k < n.getChildCount(); k++) { AccessibilityNodeInfo r = findToggle(n.getChild(k), app, depth + 1); if (r != null) return r; }
        return null;
    }
    /** 5.175: arrasta o painel de baixo do Uber pra cima (onde ficam "Ficar online"/"Ficar offline"). */
    static void swipeUp(CopilotService s) {
        try {
            android.util.DisplayMetrics m = new android.util.DisplayMetrics(); ((android.view.WindowManager) s.getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay().getRealMetrics(m);
            android.graphics.Path p = new android.graphics.Path(); p.moveTo(m.widthPixels / 2f, m.heightPixels * 0.90f); p.lineTo(m.widthPixels / 2f, m.heightPixels * 0.50f);
            s.dispatchGesture(new android.accessibilityservice.GestureDescription.Builder().addStroke(new android.accessibilityservice.GestureDescription.StrokeDescription(p, 0, 350)).build(), null, null);
        } catch (Throwable ignored) { }
    }
    static AccessibilityNodeInfo find(AccessibilityNodeInfo n, boolean online, int depth) {
        if (n == null || depth > 40) return null;
        CharSequence t = n.getText(), d = n.getContentDescription();
        if ((t != null && isTarget(t.toString(), online)) || (d != null && isTarget(d.toString(), online))) { if (n.isVisibleToUser()) return n; }
        for (int k = 0; k < n.getChildCount(); k++) { AccessibilityNodeInfo r = find(n.getChild(k), online, depth + 1); if (r != null) return r; }
        return null;
    }
    static final String[] CONFIRM = {"sim", "confirmar", "ok", "sim, desconectar", "sim, ficar offline"};
    public static boolean isConfirm(String label) { String n = norm(label); for (String c : CONFIRM) if (n.equals(c)) return true; return false; }
    /** 5.177 (diagnóstico 10/12 06:03: o "Sim" do "Ficar Conectado?" do Rota não estava marcado como visível): procura visível e, se não tiver, qualquer um. */
    static AccessibilityNodeInfo confirm(AccessibilityNodeInfo n, int depth) { AccessibilityNodeInfo v = confirm(n, depth, true); return v != null ? v : confirm(n, depth, false); }
    static AccessibilityNodeInfo confirm(AccessibilityNodeInfo n, int depth, boolean visible) {
        if (n == null || depth > 40) return null;
        CharSequence t = n.getText(), d = n.getContentDescription();
        if (((t != null && isConfirm(t.toString())) || (d != null && isConfirm(d.toString()))) && (!visible || n.isVisibleToUser())) return n;
        for (int k = 0; k < n.getChildCount(); k++) { AccessibilityNodeInfo r = confirm(n.getChild(k), depth + 1, visible); if (r != null) return r; }
        return null;
    }
    static boolean click(CopilotService s, AccessibilityNodeInfo n) {
        AccessibilityNodeInfo c = n; for (int up = 0; c != null && up < 5; up++) { if (c.isClickable() && c.isEnabled()) { try { if (c.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true; } catch (Throwable ignored) { } break; } c = c.getParent(); }
        try { Rect r = new Rect(); n.getBoundsInScreen(r); UberReader.tapAt(s, r.centerX(), r.centerY(), 90); } catch (Throwable ignored) { }
        return false;
    }
    static void log(Context c, String msg) {
        last = new java.text.SimpleDateFormat("HH:mm", Locale.ROOT).format(new java.util.Date()) + " " + msg;
        try { if (c != null) Trail.log(c.getFilesDir(), "jornada", msg); } catch (Throwable ignored) { }
    }
}
