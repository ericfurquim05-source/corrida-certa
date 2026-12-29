package br.com.corridacerta;

import android.accessibilityservice.AccessibilityService;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.os.Build;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognizer;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 5.265 (Eric, 29/12 17:41: "é só olhar o saldo lá em cima e atualizar sozinho"; a 99 em R$133 e o app parado em R$118): um leitor só para o saldo da 99.
 * A 5.264 lia da foto inteira e desistia quando a tela inicial tinha "Solicitações (1)" ou "Negocia", que aparecem quase sempre.
 * Este recorta só o pedacinho de cima da 99 onde fica o saldo e lê a cada poucos segundos enquanto a 99 estiver na tela.
 */
public final class Saldo99 {
    private Saldo99() {}
    private static final ExecutorService OBRA = Executors.newSingleThreadExecutor();
    private static volatile boolean ocupado; private static volatile long pediu, leuEm, lidas, fotos, valor = -1, mudouEm; private static volatile String viu = "", motivo = "ainda não leu";
    private static TextRecognizer leitor;
    /** Avisa a tela Início para se redesenhar quando o saldo muda. */
    static volatile Runnable mudou;

    /** Pura: de quanto em quanto tempo olha o saldo: logo depois de um valor novo 1 s (para confirmar); normal 3 s; igual há mais de 1 min, 6 s. */
    public static long intervalo(boolean confirmar, long parado) { return confirmar ? 1000L : parado < 60_000L ? 3000L : 6000L; }
    /** Pura: a tela da 99 (textos da acessibilidade) pode ter o saldo em cima? As telas de ganhos (semana, mês) e de recibo não. */
    public static boolean podeTer(List<String> textos) {
        String t = Receipt99.normalized(String.join(" ", textos));
        return !(t.contains("semanais") || t.contains("diarios") || t.contains("seus ganhos") || t.contains("cobrar do passageiro") || t.contains("como foi sua corrida") || t.contains("escolha uma") || t.contains("sua oferta") || t.contains("aceitar por"));
    }
    /** Pura: o recorte onde fica o saldo: no meio, entre 4% e 13% da altura da janela (no print dele, de 5,5% a 11,5%). */
    public static int[] recorte(int w, int h) { return new int[]{w * 22 / 100, h * 4 / 100, w * 56 / 100, h * 9 / 100}; }
    /** Pura: o valor no recorte: tem que ter um valor só, em R$ com centavos. */
    public static long valor(List<String> linhas) { long v = -1; for (String l : linhas) { long x = Ganhos.pilulaValor(l); if (x < 0) continue; if (v >= 0 && v != x) return -1; v = x; } return v; }

    /** Chamado a cada olhada na janela da 99. */
    static void olha(final CopilotService s, final int window, List<String> textos, final long now) {
        if (Build.VERSION.SDK_INT < 34) return;
        if (ocupado && now - pediu > 9000) ocupado = false;
        if (ocupado || now - pediu < intervalo(confirmar, now - mudouEm)) return;
        if (Negocia99.dialogActive() || Shot99.comPressa(now)) return; // oferta boa na tela: a vez é dela
        if (!podeTer(textos)) { motivo = "outra tela da 99"; return; }
        if (!ShotGate.take(android.os.SystemClock.uptimeMillis())) return;
        pediu = now; ocupado = true; fotos++;
        try {
            s.takeScreenshotOfWindow(window, OBRA, new AccessibilityService.TakeScreenshotCallback() {
                @Override public void onFailure(int e) { ocupado = false; motivo = "foto recusada (" + e + ")"; }
                @Override public void onSuccess(AccessibilityService.ScreenshotResult r) { le(s, r); }
            });
        } catch (Throwable t) { ocupado = false; motivo = "erro na foto: " + t; }
    }
    private static volatile boolean confirmar;

    private static void le(final CopilotService s, AccessibilityService.ScreenshotResult r) {
        Bitmap corte = null;
        try {
            Bitmap hw = null;
            try { hw = Bitmap.wrapHardwareBuffer(r.getHardwareBuffer(), r.getColorSpace()); if (hw == null) throw new IllegalStateException("foto vazia");
                Bitmap full = hw.copy(Bitmap.Config.ARGB_8888, false); int[] c = recorte(full.getWidth(), full.getHeight()); corte = Bitmap.createBitmap(full, c[0], c[1], c[2], c[3]); if (corte != full) full.recycle();
            } finally { if (hw != null) hw.recycle(); r.getHardwareBuffer().close(); }
            if (leitor == null) { Object o = Class.forName("com.google.mlkit.vision.text.latin.TextRecognizerOptions").getField("DEFAULT_OPTIONS").get(null);
                leitor = (TextRecognizer) Class.forName("com.google.mlkit.vision.text.TextRecognition").getMethod("getClient", Class.forName("com.google.mlkit.vision.text.TextRecognizerOptionsInterface")).invoke(null, o); }
            final Bitmap img = corte;
            leitor.process(InputImage.fromBitmap(img, 0)).addOnSuccessListener(OBRA, found -> {
                try { ArrayList<String> l = new ArrayList<>(); for (Text.TextBlock b : found.getTextBlocks()) for (Text.Line x : b.getLines()) l.add(x.getText()); chegou(s, l, System.currentTimeMillis()); }
                catch (Throwable t) { motivo = "erro: " + t; } finally { img.recycle(); ocupado = false; }
            }).addOnFailureListener(OBRA, e -> { img.recycle(); ocupado = false; motivo = "leitura falhou: " + e.getMessage(); });
        } catch (Throwable t) { if (corte != null) corte.recycle(); ocupado = false; motivo = "erro: " + t; }
    }
    static void chegou(CopilotService s, List<String> linhas, long now) {
        String j = String.join(" | ", linhas); viu = j.length() > 160 ? j.substring(0, 160) : j;
        long v = valor(linhas); if (v < 0) { confirmar = false; motivo = "sem valor no lugar do saldo"; return; }
        leuEm = now; lidas++; motivo = "ok"; confirmar = v != valor; if (confirmar) { valor = v; mudouEm = now; }
        Ganhos.take(s, Conecta.N99, v, now);
    }
    static void avisa() { final Runnable m = mudou; if (m != null) try { new android.os.Handler(android.os.Looper.getMainLooper()).post(m); } catch (Throwable ignored) { } }
    static org.json.JSONObject diag() throws org.json.JSONException {
        long now = System.currentTimeMillis();
        return new org.json.JSONObject().put("valor_centavos", valor).put("lido_ha_s", leuEm == 0 ? -1 : (now - leuEm) / 1000).put("lidas", lidas).put("fotos", fotos).put("situacao", motivo).put("ultimo_texto", viu);
    }
}
