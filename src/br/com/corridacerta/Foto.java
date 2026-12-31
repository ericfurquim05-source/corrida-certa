package br.com.corridacerta;

import android.accessibilityservice.AccessibilityService;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.os.Build;
import android.view.accessibility.AccessibilityWindowInfo;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognizer;
import java.util.ArrayList;
import java.util.List;

/** 5.279: lê uma tela por foto, com o lugar de cada texto (a 99 desenha o botão "Conectar" e não entrega o nome dele). A foto não é guardada. */
public final class Foto {
    private Foto() { }
    interface Leu { /** null = não deu. caixas = {esquerda, topo, direita, base} na tela. */ void com(List<String> textos, List<int[]> caixas, String erro); }
    private static final java.util.concurrent.ExecutorService OBRA = java.util.concurrent.Executors.newSingleThreadExecutor(); private static TextRecognizer leitor;
    static void le(final CopilotService s, final String app, final Leu f) {
        try { int id = -1; final Rect lugar = new Rect(); for (AccessibilityWindowInfo w : s.getWindows()) if (app.equals(Conecta.appOf(s, Olhos.dono(w)))) { Rect q = new Rect(); w.getBoundsInScreen(q); if (id < 0 || q.width() * (long) q.height() > lugar.width() * (long) lugar.height()) { id = w.getId(); lugar.set(q); } } if (id < 0) { f.com(null, null, "o app não está na tela"); return; }
            AccessibilityService.TakeScreenshotCallback cb = new AccessibilityService.TakeScreenshotCallback() {
                @Override public void onFailure(int e) { f.com(null, null, "foto recusada " + e); }
                @Override public void onSuccess(AccessibilityService.ScreenshotResult r) { processa(r, Build.VERSION.SDK_INT >= 34 ? lugar : new Rect(), f); } };
            if (Build.VERSION.SDK_INT >= 34) s.takeScreenshotOfWindow(id, OBRA, cb); else if (Build.VERSION.SDK_INT >= 30) s.takeScreenshot(0, OBRA, cb); else f.com(null, null, "Android antigo");
        } catch (Throwable t) { f.com(null, null, String.valueOf(t)); }
    }
    private static void processa(AccessibilityService.ScreenshotResult r, final Rect lugar, final Leu f) {
        try { Bitmap hw = Bitmap.wrapHardwareBuffer(r.getHardwareBuffer(), r.getColorSpace()); final Bitmap img = hw.copy(Bitmap.Config.ARGB_8888, false); hw.recycle(); r.getHardwareBuffer().close();
            if (leitor == null) { Object o = Class.forName("com.google.mlkit.vision.text.latin.TextRecognizerOptions").getField("DEFAULT_OPTIONS").get(null); leitor = (TextRecognizer) Class.forName("com.google.mlkit.vision.text.TextRecognition").getMethod("getClient", Class.forName("com.google.mlkit.vision.text.TextRecognizerOptionsInterface")).invoke(null, o); }
            leitor.process(InputImage.fromBitmap(img, 0)).addOnSuccessListener(OBRA, t -> { ArrayList<String> l = new ArrayList<>(); ArrayList<int[]> c = new ArrayList<>(); for (Text.TextBlock b : t.getTextBlocks()) for (Text.Line x : b.getLines()) { Rect q = x.getBoundingBox(); if (q == null) continue; l.add(x.getText()); c.add(new int[]{q.left + lugar.left, q.top + lugar.top, q.right + lugar.left, q.bottom + lugar.top}); } img.recycle(); f.com(l, c, null); }).addOnFailureListener(OBRA, e -> { img.recycle(); f.com(null, null, "leitura: " + e.getClass().getSimpleName()); });
        } catch (Throwable t) { f.com(null, null, String.valueOf(t)); }
    }
}
