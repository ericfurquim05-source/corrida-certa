package br.com.corridacerta;

import android.accessibilityservice.AccessibilityService;
import android.graphics.Bitmap;
import android.os.Build;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognizer;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 5.271 (Eric, 30/12 08:00: "na tela sempre tem o tempo e os quilômetros que faltam para terminar a corrida... faltava 700, 800 metros e ele não tinha desfeito o bloqueio").
 * Lê esse número na tela da navegação (99, Rota, Uber, Google Maps ou Waze) enquanto tem corrida, e é ele que manda na hora de soltar os outros apps.
 * O mesmo número aparece indo buscar o passageiro; por isso só vale depois de saber que o passageiro embarcou: pelo botão de terminar a corrida, pelo número que chegou
 * perto de zero e pulou para o km da viagem, ou pelo km rodado.
 */
public final class Falta {
    private Falta() {}
    private static final String NUM = "([0-9]{1,3}(?:[.,][0-9]{1,2})?) ?(km|m)\\b(?! ?[/)])";
    /** "8 min 6,2 km", "8 min • 6,2 km", "1 h 5 min 62 km", "1 min 27 m"; e ao contrário, "6,2 km • 8 min". Com parêntese é oferta. */
    private static final Pattern TEMPO_KM = Pattern.compile("(?<![(0-9])[0-9]{1,3} ?min(?:utos?)?\\b[^a-z0-9(]{0,8}" + NUM), COLADO = Pattern.compile("(?<![(0-9])[0-9]{1,3} ?min" + NUM), KM_TEMPO = Pattern.compile("(?<![(0-9.,])" + NUM + "[^a-z0-9(]{0,8}[0-9]{1,3} ?min(?:utos?)?\\b(?! ?\\()");
    /** Pura: a tela é de oferta (ou de lista de ofertas), não de navegação? */
    public static boolean oferta(String t) { return t.contains("aceitar") || t.contains("recusar") || t.contains("tenho interesse") || t.contains("escolher") || t.contains("escolha uma") || t.contains("77promo") || t.contains("negocia 77") || t.contains("sua oferta") || t.contains("/km") || t.contains("por km"); }
    /** Pura: quantos km a navegação diz que faltam; -1 se não está na tela ou se tem dois números diferentes. */
    public static double km(String texto) {
        String t = Receipt99.normalized(texto); if (oferta(t)) return -1;
        for (Pattern p : new Pattern[]{TEMPO_KM, COLADO, KM_TEMPO}) { double v = -1; Matcher m = p.matcher(t); while (m.find()) { double x = Double.parseDouble(m.group(1).replace(',', '.')); if (m.group(2).equals("m")) x /= 1000; if (v >= 0 && Math.abs(v - x) > 0.05) return -1; v = x; } if (v >= 0) return v; }
        return -1;
    }
    private static final Pattern BUSCANDO = Pattern.compile("cheguei (?:no|ao) (?:embarque|local)|iniciar (?:corrida|viagem|uber|comfort|black|electric)|deslize para iniciar|indo buscar|buscar o usuario|a caminho do (?:passageiro|embarque)|confirmar embarque|embarcar passageiro|encontro com|aguardando usuario");
    private static final Pattern LEVANDO = Pattern.compile("(?:finalizar|encerrar|concluir) (?:corrida|viagem|uber|comfort|black|electric)|deslize para (?:finalizar|encerrar|concluir)|passageiro a bordo|destino de [a-z]");
    /** Pura: 1 = levando o passageiro, -1 = indo buscar, 0 = a tela não diz. */
    public static int fase(String texto) { String t = Receipt99.normalized(texto); boolean b = BUSCANDO.matcher(t).find(), l = LEVANDO.matcher(t).find(); return b == l ? 0 : l ? 1 : -1; }

    /** O que já se sabe desta corrida. */
    public static final class Estado {
        public boolean bordo, encaixe; public double menor = -1, ultima = -1; public long ultimaEm; int subiu, perto; long pertoEm; public String porque = "";
        /** Pura (só mexe nela mesma): mais uma leitura da tela. Devolve true quando falta 1 km ou menos para o DESTINO, visto em duas leituras seguidas. rodado, busca e viagem = -1 se não sabe. */
        public boolean leu(double km, int fase, double busca, double viagem, double rodado, long now) {
            if (fase < 0) { bordo = false; subiu = 0; perto = 0; }
            // corrida aceita no fim da outra (encaixe): a tela ainda é da outra, então só o km rodado conta
            if (!bordo && !encaixe && fase > 0) { bordo = true; porque = "tela de levar o passageiro"; }
            if (!bordo && fase >= 0 && rodado >= 0 && busca >= 0 && viagem > 0 && rodado >= busca + (encaixe ? 1.0 : 0) + Math.max(0.5, Math.min(viagem * 0.4, 2.0))) { bordo = true; porque = "km rodado"; }
            if (km < 0) return false;
            if (!bordo) {
                boolean pulou = !encaixe && fase >= 0 && menor >= 0 && menor <= 0.5 && km >= menor + 0.7 && (viagem > 0 ? Math.abs(km - viagem) <= Math.max(1.0, viagem * 0.35) : menor <= 0.25);
                subiu = pulou ? subiu + 1 : 0; if (subiu >= 2) { bordo = true; porque = "o km da tela pulou de " + Geo.km1(menor) + " para " + Geo.km1(km); }
                if (menor < 0 || km < menor) menor = km;
            }
            ultima = km; ultimaEm = now;
            if (!bordo || km > Chegando.FALTA_KM) { perto = 0; return false; }
            perto = perto > 0 && now - pertoEm < 40_000L ? perto + 1 : 1; pertoEm = now; return perto >= 2;
        }
        /** Leitura da tela ainda vale? Então é ela que manda, e não a conta do mapa. */
        public boolean fresca(long now) { return ultimaEm > 0 && now - ultimaEm < 45_000L; }
    }
    /** Pura: de quanto em quanto tempo olhar: longe do fim quase nada, perto do fim a cada 3 s. */
    public static long passo(double ultima) { return ultima < 0 ? 6000L : ultima > 4 ? 20_000L : ultima > 1.8 ? 8000L : 2900L; }

    static volatile Estado estado = new Estado(); private static volatile double busca = -1, viagem = -1, rodado = -1; private static volatile boolean chegou, lendo, fotografando; private static volatile long olhouEm, fotoEm;
    private static final java.util.ArrayDeque<String> AMOSTRAS = new java.util.ArrayDeque<>(); private static volatile String ultimaAmostra = "";
    /** Corrida nova. */
    static void nova(boolean encaixe) { Estado e = new Estado(); e.encaixe = encaixe; estado = e; chegou = false; olhouEm = 0; busca = viagem = rodado = -1; }
    static boolean chegou() { return chegou; }

    static boolean navega(String p) { return p != null && (Receipt99Reader.is99(p) || UberReader.isUber(p) || p.equals("com.google.android.apps.maps") || p.equals("com.waze")); }
    /** Chamado pelo relógio do corte (3 s) enquanto tem corrida e ainda não soltou. */
    static void olha(final CopilotService s, double b, double v, double r, long now) {
        busca = b; viagem = v; rodado = r; if (s == null) return;
        if (lendo && now - olhouEm > 15_000L) lendo = false; if (lendo || now - olhouEm < passo(estado.fresca(now) ? estado.ultima : -1)) return;
        olhouEm = now; lendo = true; final Estado e = estado;
        Olhos.linha("falta").post(() -> { try { janelas(s, e); } catch (Throwable ignored) { } finally { lendo = false; } });
    }
    private static void janelas(CopilotService s, Estado e) {
        List<AccessibilityWindowInfo> ws = s.getWindows(); if (ws == null) return; int foto = -1; String fotoApp = null;
        for (AccessibilityWindowInfo w : ws) {
            String p = Olhos.dono(w); if (!navega(p) && !"rota77".equals(Store.platformFor(s, p))) continue;
            ArrayList<String> l = new ArrayList<>(); AccessibilityNodeInfo r = null;
            try { r = w.getRoot(); int[] n = {0}; if (r != null) colhe(r, l, n, 0, android.os.SystemClock.uptimeMillis() + 900); } catch (Throwable ignored) { } finally { if (r != null) try { r.recycle(); } catch (Throwable ignored) { } }
            if (chega(s, e, p, String.join(" ", l), "tela") >= 0) return;
            if (foto < 0 || w.isActive()) { foto = w.getId(); fotoApp = p; }
        }
        if (foto >= 0) fotografa(s, e, foto, fotoApp);
    }
    private static void colhe(AccessibilityNodeInfo n, List<String> out, int[] count, int depth, long prazo) {
        if (n == null || depth > 35 || ++count[0] > 500 || android.os.SystemClock.uptimeMillis() > prazo) return;
        if (n.isVisibleToUser()) { CharSequence t = n.getText(), d = n.getContentDescription(); if (t != null && t.length() > 0) out.add(t.toString()); else if (d != null && d.length() > 0) out.add(d.toString()); }
        for (int i = 0; i < n.getChildCount() && count[0] < 500; i++) { AccessibilityNodeInfo c = n.getChild(i); if (c != null) try { colhe(c, out, count, depth + 1, prazo); } finally { c.recycle(); } }
    }
    /** O aviso fixo do Google Maps e do Waze também traz "8 min · 6,2 km". */
    static void aviso(CopilotService s, String pkg, android.view.accessibility.AccessibilityEvent ev) {
        try { if (Chegando.acompanhando() <= 0 || !navega(pkg)) return; StringBuilder b = new StringBuilder(); for (CharSequence c : ev.getText()) if (c != null) b.append(c).append(' ');
            android.os.Parcelable d = ev.getParcelableData(); if (d instanceof android.app.Notification) { android.os.Bundle x = ((android.app.Notification) d).extras; if (x != null) for (String k : new String[]{"android.title", "android.text", "android.subText", "android.bigText", "android.infoText"}) { CharSequence c = x.getCharSequence(k); if (c != null) b.append(c).append(' '); } }
            if (km(b.toString()) >= 0) chega(s, estado, pkg, b.toString(), "aviso"); } catch (Throwable ignored) { }
    }
    /** Uma leitura chegou (texto da tela, foto ou aviso). Devolve o km lido. */
    private static double chega(CopilotService s, Estado e, String app, String texto, String de) {
        String t = Receipt99.normalized(texto); if (t.isEmpty() || oferta(t)) return -1; long now = System.currentTimeMillis(); double k = km(t); int f = fase(t);
        amostra(app, de, k, f, t, now); if (e != estado || k < 0 && f == 0) return k;
        boolean antes = e.bordo, fim; synchronized (e) { fim = e.leu(k, f, busca, viagem, rodado, now); }
        if (e.bordo && !antes) Trail.log(s.getFilesDir(), "corte de internet", "passageiro a bordo (" + e.porque + ")" + (k >= 0 ? ", faltam " + Geo.km1(k) + " km" : ""));
        if (fim && !chegou) { chegou = true; Trail.log(s.getFilesDir(), "corte de internet", "a tela mostra " + Geo.km1(k) + " km para o destino"); Bloqueio.jaConfere(s); }
        return k;
    }
    private static void amostra(String app, String de, double k, int f, String t, long now) {
        String x = (app == null ? "?" : app.substring(app.lastIndexOf('.') + 1)) + " " + de + " km=" + k + " fase=" + f + ": " + (t.length() > 420 ? t.substring(0, 200) + " ... " + t.substring(t.length() - 220) : t);
        if (x.equals(ultimaAmostra)) return; ultimaAmostra = x;
        synchronized (AMOSTRAS) { AMOSTRAS.addLast(new java.text.SimpleDateFormat("dd/MM HH:mm:ss", java.util.Locale.ROOT).format(new java.util.Date(now)) + " " + x); while (AMOSTRAS.size() > 60) AMOSTRAS.removeFirst(); }
    }

    // ---------- foto: a navegação da 99 é desenhada como imagem e nem sempre entrega o texto ----------
    private static final java.util.concurrent.ExecutorService OBRA = java.util.concurrent.Executors.newSingleThreadExecutor(); private static TextRecognizer leitor;
    private static void fotografa(final CopilotService s, final Estado e, int window, final String app) {
        long now = System.currentTimeMillis(); if (fotografando && now - fotoEm < 9000) return;
        if (Build.VERSION.SDK_INT < 34 || Negocia99.dialogActive() || Shot99.comPressa(now) || !ShotGate.take(android.os.SystemClock.uptimeMillis())) { olhouEm = 0; return; } // a vez é da oferta: tenta de novo na próxima volta
        fotografando = true; fotoEm = now;
        try {
            s.takeScreenshotOfWindow(window, OBRA, new AccessibilityService.TakeScreenshotCallback() {
                @Override public void onFailure(int err) { fotografando = false; amostra(app, "foto recusada " + err, -1, 0, "", System.currentTimeMillis()); }
                @Override public void onSuccess(AccessibilityService.ScreenshotResult r) { le(s, e, app, r); }
            });
        } catch (Throwable t) { fotografando = false; amostra(app, "foto deu erro: " + t.getClass().getSimpleName(), -1, 0, "", System.currentTimeMillis()); }
    }
    /** Pura: a parte da tela onde fica o tempo e o km: de um terço para baixo. */
    public static int[] recorte(int w, int h) { return new int[]{0, h * 33 / 100, w, h - h * 33 / 100}; }
    private static void le(final CopilotService s, final Estado e, final String app, AccessibilityService.ScreenshotResult r) {
        Bitmap b = null;
        try {
            Bitmap hw = null;
            try { hw = Bitmap.wrapHardwareBuffer(r.getHardwareBuffer(), r.getColorSpace()); if (hw == null) throw new IllegalStateException("foto vazia");
                Bitmap full = hw.copy(Bitmap.Config.ARGB_8888, false); int[] c = recorte(full.getWidth(), full.getHeight()); b = Bitmap.createBitmap(full, c[0], c[1], c[2], c[3]); if (b != full) full.recycle();
            } finally { if (hw != null) hw.recycle(); r.getHardwareBuffer().close(); }
            if (leitor == null) { Object o = Class.forName("com.google.mlkit.vision.text.latin.TextRecognizerOptions").getField("DEFAULT_OPTIONS").get(null);
                leitor = (TextRecognizer) Class.forName("com.google.mlkit.vision.text.TextRecognition").getMethod("getClient", Class.forName("com.google.mlkit.vision.text.TextRecognizerOptionsInterface")).invoke(null, o); }
            final Bitmap img = b;
            leitor.process(InputImage.fromBitmap(img, 0)).addOnSuccessListener(OBRA, found -> {
                try { ArrayList<String> l = new ArrayList<>(); ArrayList<int[]> cx = new ArrayList<>(); for (Text.TextBlock k : found.getTextBlocks()) for (Text.Line x : k.getLines()) { l.add(x.getText()); android.graphics.Rect q = x.getBoundingBox(); cx.add(q == null ? null : new int[]{q.left, q.top, q.right, q.bottom}); }
                    chega(s, e, app, emLinhas(l, cx), "foto"); }
                catch (Throwable ignored) { } finally { img.recycle(); fotografando = false; }
            }).addOnFailureListener(OBRA, x -> { img.recycle(); fotografando = false; });
        } catch (Throwable t) { if (b != null) b.recycle(); fotografando = false; }
    }
    /** Pura: junta na ordem de leitura o que está na mesma altura ("8 min" de um lado e "6,2 km" do outro). caixas = {esquerda, topo, direita, base}. */
    public static String emLinhas(List<String> textos, List<int[]> caixas) {
        ArrayList<Integer> ix = new ArrayList<>(); for (int i = 0; i < textos.size(); i++) ix.add(i);
        StringBuilder out = new StringBuilder(); boolean[] foi = new boolean[textos.size()];
        ix.sort((a, b) -> { int[] p = caixas.get(a), q = caixas.get(b); return p == null || q == null ? (p == q ? 0 : p == null ? 1 : -1) : Integer.compare(p[1], q[1]); });
        for (int i : ix) { if (foi[i]) continue; ArrayList<Integer> li = new ArrayList<>(); li.add(i); foi[i] = true; int[] p = caixas.get(i);
            if (p != null) for (int j : ix) { int[] q = caixas.get(j); if (foi[j] || q == null) continue; int c = (q[1] + q[3]) / 2, m = (p[1] + p[3]) / 2; if (c >= p[1] && c <= p[3] || m >= q[1] && m <= q[3]) { li.add(j); foi[j] = true; } }
            li.sort((a, b) -> caixas.get(a) == null || caixas.get(b) == null ? 0 : Integer.compare(caixas.get(a)[0], caixas.get(b)[0])); for (int j : li) out.append(textos.get(j)).append(' '); }
        return out.toString().trim();
    }

    static org.json.JSONObject diag() throws org.json.JSONException {
        Estado e = estado; long now = System.currentTimeMillis(); org.json.JSONArray a = new org.json.JSONArray(); synchronized (AMOSTRAS) { for (String x : AMOSTRAS) a.put(x); }
        return new org.json.JSONObject().put("a_bordo", e.bordo).put("porque", e.porque).put("encaixe", e.encaixe).put("falta_km", e.ultima).put("lido_ha_s", e.ultimaEm == 0 ? -1 : (now - e.ultimaEm) / 1000).put("menor_na_busca", e.menor).put("busca", busca).put("viagem", viagem).put("rodado", rodado).put("chegando", Chegando.situacao()).put("telas", a);
    }
}
