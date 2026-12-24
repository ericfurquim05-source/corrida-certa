package br.com.corridacerta;

import android.accessibilityservice.AccessibilityService;
import android.graphics.Bitmap;
import android.hardware.HardwareBuffer;
import android.os.Build;
import android.os.SystemClock;
import android.view.Display;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import br.com.corridacerta.core.Analyzer;
import br.com.corridacerta.core.Offer;
import br.com.corridacerta.core.OfferParser;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

/**
 * Lê o texto visível do Uber Driver, 99 Motorista e inDrive (permissão de Acessibilidade),
 * reconhece a oferta, calcula o semáforo e mostra o cartão flutuante.
 * Opcionalmente aceita ou recusa sozinho (gesto de acessibilidade) quando o motorista liga
 * as opções de auto-aceite / auto-recusa nos Ajustes.
 */
public class CopilotService extends AccessibilityService {

    public static CopilotService instance;

    /** Diagnóstico: últimos pacotes vistos e último texto lido de um app de corrida. */
    public static final LinkedHashSet<String> recentPackages = new LinkedHashSet<>();
    public static String lastCapture = "";
    /** Diagnóstico extra: tela com "Aceitar", janelas lidas e leitura por imagem (OCR). */
    public static String lastOfferScreen = "", lastWindows = "", lastOcrText = "", lastOcrError = "";
    public static long a11yOffers, ocrOffers, ocrRuns;
    /** Texto exato da última oferta reconhecida (para conferir erros de leitura). */
    public static String lastOfferRaw = "";

    /** Leitura pela imagem da tela: usada quando o app de corrida esconde o texto da oferta. */
    private static final long OCR_MIN_INTERVAL_MS = 800, OCR_IDLE_INTERVAL_MS = 2500, OCR_CARD_MS = 12_000;
    private static final Pattern ACCEPT_WORD = Pattern.compile("(?i)(aceitar|selecionar|toque para aceitar)");
    private TextRecognizer recognizer;
    private boolean ocrBusy, shownByOcr;
    private long lastOcrAt;
    private int lastTreeHash;

    /** Intervalo mínimo entre leituras. Não é "debounce": a leitura acontece mesmo com a tela mudando sem parar (contador da oferta). */
    private static final long SCAN_INTERVAL_MS = 300;
    /** Enquanto o app de corrida está aberto, lê a tela também por tempo, mesmo sem eventos. */
    private static final long HEARTBEAT_MS = 1500;
    private static final long HIDE_AFTER_GONE_MS = 1500;
    private static final long ACCEPT_WINDOW_MS = 120_000;
    private static final int MAX_NODES = 1200;

    private static final Pattern ACCEPT_CLICK = Pattern.compile("(?i)^\\s*(aceitar|selecionar|aceite|confirmar)\\b.*");
    private static final Pattern IN_TRIP = Pattern.compile("(?i)(iniciar viagem|a caminho do|indo at[eé]|indo buscar|buscar (o )?passageiro|buscando passageiro|cheguei|chegou ao local|aguardando (o )?passageiro|confirmar embarque|embarque do passageiro|iniciar corrida|finalizar (viagem|corrida)|cancelar corrida|ligar para (o )?passageiro|passageiro a bordo)");

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Overlay overlay;
    private TextToSpeech tts;
    private boolean ttsReady;

    private Offer current;
    private String currentSig = "";
    private long lastSeenOfferAt;

    private boolean scanPending;
    private long lastScanAt;
    public static long scans, lastScanTime, offersSeen;
    private final Runnable scanRunnable = () -> {
        scanPending = false;
        lastScanAt = android.os.SystemClock.uptimeMillis();
        try {
            scan();
        } catch (Exception ignored) {
        }
    };
    private final Runnable heartbeat = new Runnable() {
        @Override
        public void run() {
            if (overlay != null && overlay.isBubbleShowing()) {
                requestScan();
                handler.postDelayed(this, HEARTBEAT_MS);
            }
        }
    };

    private void requestScan() {
        if (scanPending) return; // já tem uma leitura agendada: não adia
        scanPending = true;
        long wait = Math.max(0, SCAN_INTERVAL_MS - (android.os.SystemClock.uptimeMillis() - lastScanAt));
        handler.postDelayed(scanRunnable, wait);
    }
    private final Runnable staleCheck = new Runnable() {
        @Override
        public void run() {
            if (overlay != null && overlay.isShowing() && System.currentTimeMillis() - lastSeenOfferAt > HIDE_AFTER_GONE_MS) {
                overlay.hide();
            }
        }
    };
    private final Runnable autoHide = () -> { if (overlay != null) overlay.hide(); };

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
        overlay = new Overlay(this);
        try {
            recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
        } catch (Exception e) {
            lastOcrError = "OCR indisponível: " + e;
        }
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.forLanguageTag("pt-BR"));
                ttsReady = true;
            }
        });
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent e) {
        if (e == null) return;
        CharSequence pkg = e.getPackageName();
        if (pkg != null) {
            synchronized (recentPackages) {
                recentPackages.remove(pkg.toString());
                recentPackages.add(pkg.toString());
                while (recentPackages.size() > 15) recentPackages.remove(recentPackages.iterator().next());
            }
        }
        String platform = Store.platformFor(this, pkg);

        // Motorista tocou em "Aceitar"/"Selecionar" dentro do app de corrida → marca como aceita
        if (platform != null && e.getEventType() == AccessibilityEvent.TYPE_VIEW_CLICKED) {
            String clicked = e.getText() == null ? "" : e.getText().toString().replace("[", "").replace("]", "");
            CharSequence cd = e.getContentDescription();
            boolean acc = ACCEPT_CLICK.matcher(clicked).matches() || (cd != null && ACCEPT_CLICK.matcher(cd).matches());
            if (!acc) {
                try {
                    AccessibilityNodeInfo src = e.getSource();
                    if (src != null) {
                        CharSequence st = src.getText() != null ? src.getText() : src.getContentDescription();
                        acc = st != null && ACCEPT_CLICK.matcher(st).matches();
                    }
                } catch (Exception ignored) {
                }
            }
            if (acc) markAccepted();
        }

        if (platform != null || (overlay != null && (overlay.isShowing() || overlay.isBubbleShowing()))) {
            requestScan();
        }
    }

    /** Percorre as janelas visíveis, junta o texto dos apps de corrida e tenta reconhecer uma oferta. */
    private void scan() {
        Map<String, List<String>> byPlatform = new LinkedHashMap<>();
        List<AccessibilityWindowInfo> windows;
        try {
            windows = getWindows();
        } catch (Exception ex) {
            windows = new ArrayList<>();
        }
        for (AccessibilityWindowInfo w : windows) {
            AccessibilityNodeInfo root = w.getRoot();
            if (root == null) continue;
            String pl = Store.platformFor(this, root.getPackageName());
            if (pl == null || !Store.platformEnabled(this, pl)) continue;
            List<String> out = byPlatform.get(pl);
            if (out == null) { out = new ArrayList<>(); byPlatform.put(pl, out); }
            collect(root, out, new int[]{0});
        }
        if (byPlatform.isEmpty()) {
            AccessibilityNodeInfo root = getRootInActiveWindow();
            if (root != null) {
                String pl = Store.platformFor(this, root.getPackageName());
                if (pl != null && Store.platformEnabled(this, pl)) {
                    List<String> out = new ArrayList<>();
                    collect(root, out, new int[]{0});
                    byPlatform.put(pl, out);
                }
            }
        }

        // bolinha indicadora: aparece enquanto o app de corrida está na tela
        scans++;
        lastScanTime = System.currentTimeMillis();
        if (!byPlatform.isEmpty() && Store.prefs(this).getBoolean("bubble", true)) {
            boolean wasShowing = overlay.isBubbleShowing();
            overlay.showBubble();
            if (!wasShowing) {
                handler.removeCallbacks(heartbeat);
                handler.postDelayed(heartbeat, HEARTBEAT_MS);
            }
        } else {
            overlay.hideBubble();
        }

        Offer found = null;
        StringBuilder win = new StringBuilder();
        int treeHash = 17;
        String clock = new java.text.SimpleDateFormat("HH:mm:ss", Locale.ROOT).format(new java.util.Date());
        for (Map.Entry<String, List<String>> en : byPlatform.entrySet()) {
            List<String> texts = en.getValue();
            String joined = String.join("\n", texts);
            treeHash = treeHash * 31 + joined.hashCode();
            win.append(en.getKey()).append(": ").append(texts.size()).append(" textos\n");
            if (joined.contains("R$")) lastCapture = "[" + en.getKey() + "] " + clock + "\n" + joined;
            if (ACCEPT_WORD.matcher(joined).find()) lastOfferScreen = "[" + en.getKey() + "] " + clock + "\n" + joined;
            found = OfferParser.parse(en.getKey(), texts);
            if (found != null) {
                lastOfferRaw = "[" + en.getKey() + "] " + clock + "\n" + joined;
                break;
            }
            // sem oferta na tela: se a viagem começou logo depois da oferta, marca como aceita
            if (current != null && !current.accepted && System.currentTimeMillis() - current.id < ACCEPT_WINDOW_MS
                    && IN_TRIP.matcher(joined).find()) {
                markAccepted();
            }
        }
        lastWindows = win.toString();

        if (found != null) {
            a11yOffers++;
            onOffer(found, false);
            return;
        }

        boolean driverVisible = !byPlatform.isEmpty();
        // O texto não trouxe a oferta: lê pela imagem da tela (mesma coisa que o motorista vê)
        if (driverVisible && !overlay.isShowing()) {
            boolean changed = treeHash != lastTreeHash;
            lastTreeHash = treeHash;
            maybeOcr(byPlatform.keySet().iterator().next(), changed);
        }
        noOffer(driverVisible);
    }

    /** Oferta reconhecida (pelo texto ou pela imagem). */
    private long partialSince;

    private void onOffer(Offer found, boolean viaOcr) {
        long now = System.currentTimeMillis();
        // leitura incompleta (sem a busca): espera até 1,5 s pela leitura completa antes de mostrar
        if (found.partial) {
            if (partialSince == 0) partialSince = now;
            if (now - partialSince < 1500) return;
        } else {
            partialSince = 0;
        }
        lastSeenOfferAt = now;
        String sig = found.signature();
        boolean duplicate = current != null && sig.equals(current.signature()) && now - current.id < 60_000;
        if (duplicate) return;
        Analyzer.Result a = Analyzer.analyze(found, Store.rules(this));
        offersSeen++;
        currentSig = sig;
        found.id = now;
        current = found;
        shownByOcr = viaOcr;
        Store.add(this, found);
        speak(found, a);
        vibrate(a.verdict);
        overlay.show(found, a);
        int secs = Store.prefs(this).getInt("autoHideSec", 30);
        if (viaOcr) secs = (int) Math.min(secs > 0 ? secs : 999, OCR_CARD_MS / 1000);
        handler.removeCallbacks(autoHide);
        if (secs > 0) handler.postDelayed(autoHide, secs * 1000L);
        maybeAutoAccept(found, a, viaOcr);
    }

    // ---------------- Aceite / recusa automática (opcional, desligado por padrão) ----------------
    public static long autoAccepted, autoRejected;
    public static String lastAutoAccept = "", lastAutoReject = "";
    private static final Pattern ACCEPT_BUTTON = Pattern.compile(
            "(?i)^\s*(aceitar|aceitar corrida|aceite|toque para aceitar|tenho interesse|selecionar)\s*$");
    private static final Pattern CLOSE_DESC = Pattern.compile(
            "(?i)(fechar|close|dismiss|recusar|recusa|cancelar oferta|ignorar)");

    /**
     * Aceita sozinho se: opção ligada, plataforma Uber ou 99, leitura por texto (não OCR),
     * cartão VERDE e R$/km >= limite. Recusa sozinho se autoReject ligado e cartão VERMELHO.
     */
    private void maybeAutoAccept(Offer o, Analyzer.Result a, boolean viaOcr) {
        android.content.SharedPreferences p = Store.prefs(this);
        if (viaOcr) return; // OCR é menos confiável para gesto

        boolean isUberOr99 = Offer.UBER.equals(o.platform) || Offer.P99.equals(o.platform);
        if (!isUberOr99) return;

        final String sig = o.signature();
        final String platform = o.platform;

        // ---- ACEITAR (verde) ----
        if (p.getBoolean("autoAccept", false)
                && a.verdict == Analyzer.GREEN
                && !Double.isNaN(a.rsKm)
                && a.rsKm >= p.getFloat("autoAcceptKm", 1.70f)) {
            long delay = 700 + (long) (Math.random() * 700);
            handler.postDelayed(() -> {
                if (current == null || !sig.equals(current.signature())) return;
                if (System.currentTimeMillis() - lastSeenOfferAt > 1500) return;
                if (clickAccept(platform)) {
                    autoAccepted++;
                    lastAutoAccept = new java.text.SimpleDateFormat("HH:mm:ss", Locale.ROOT).format(new java.util.Date())
                            + "  " + platform + "  R$ " + Analyzer.money(o.price)
                            + "  R$ " + Analyzer.dec(a.rsKm, 2) + "/km";
                    markAccepted();
                    if (overlay != null) overlay.hide();
                }
            }, delay);
            return; // não recusa no mesmo ciclo
        }

        // ---- RECUSAR (vermelho) ----
        if (p.getBoolean("autoReject", false) && a.verdict == Analyzer.RED) {
            long delay = 500 + (long) (Math.random() * 500);
            handler.postDelayed(() -> {
                if (current == null || !sig.equals(current.signature())) return;
                if (System.currentTimeMillis() - lastSeenOfferAt > 1500) return;
                if (clickReject(platform)) {
                    autoRejected++;
                    lastAutoReject = new java.text.SimpleDateFormat("HH:mm:ss", Locale.ROOT).format(new java.util.Date())
                            + "  " + platform + "  R$ " + Analyzer.money(o.price)
                            + "  R$ " + Analyzer.dec(a.rsKm, 2) + "/km";
                    if (overlay != null) overlay.hide();
                }
            }, delay);
        }
    }

    /** Toca no botão Aceitar / Tenho interesse / Selecionar. */
    private boolean clickAccept(String platform) {
        return clickByText(platform, new String[]{"Aceit", "Tenho interesse", "Selecionar"}, ACCEPT_BUTTON);
    }

    /**
     * Toca no X / fechar da oferta.
     * Procura primeiro por contentDescription/texto de fechar; depois pelo botão no canto superior direito do card.
     */
    private boolean clickReject(String platform) {
        List<AccessibilityWindowInfo> windows;
        try {
            windows = getWindows();
        } catch (Exception e) {
            return false;
        }
        for (AccessibilityWindowInfo w : windows) {
            AccessibilityNodeInfo root = w.getRoot();
            if (root == null || !platform.equals(Store.platformFor(this, root.getPackageName()))) continue;

            // 1) Por texto / descrição ("Fechar", "Close", etc.)
            for (String q : new String[]{"Fechar", "Close", "✕", "×", "X"}) {
                List<AccessibilityNodeInfo> nodes = root.findAccessibilityNodeInfosByText(q);
                if (nodes == null) continue;
                for (AccessibilityNodeInfo n : nodes) {
                    if (!n.isVisibleToUser()) continue;
                    CharSequence t = n.getText() != null ? n.getText() : n.getContentDescription();
                    String s = t == null ? "" : t.toString().trim();
                    if (s.length() <= 12 && (CLOSE_DESC.matcher(s).find() || s.matches("(?i)^[x×✕]$"))) {
                        if (tapNode(n)) return true;
                    }
                }
            }

            // 2) Qualquer nó clicável com contentDescription de fechar
            if (tapCloseByDescription(root)) return true;

            // 3) Fallback: canto superior direito da tela (onde fica o X do Uber)
            try {
                android.util.DisplayMetrics dm = getResources().getDisplayMetrics();
                float x = dm.widthPixels * 0.92f;
                float y = dm.heightPixels * 0.18f;
                android.graphics.Path path = new android.graphics.Path();
                path.moveTo(x, y);
                android.accessibilityservice.GestureDescription g = new android.accessibilityservice.GestureDescription.Builder()
                        .addStroke(new android.accessibilityservice.GestureDescription.StrokeDescription(path, 0, 50))
                        .build();
                if (dispatchGesture(g, null, null)) return true;
            } catch (Exception ignored) {
            }
        }
        return false;
    }

    private boolean clickByText(String platform, String[] queries, Pattern exact) {
        List<AccessibilityWindowInfo> windows;
        try {
            windows = getWindows();
        } catch (Exception e) {
            return false;
        }
        for (AccessibilityWindowInfo w : windows) {
            AccessibilityNodeInfo root = w.getRoot();
            if (root == null || !platform.equals(Store.platformFor(this, root.getPackageName()))) continue;
            for (String q : queries) {
                List<AccessibilityNodeInfo> nodes = root.findAccessibilityNodeInfosByText(q);
                if (nodes == null) continue;
                for (AccessibilityNodeInfo n : nodes) {
                    CharSequence t = n.getText() != null ? n.getText() : n.getContentDescription();
                    if (t == null || !n.isVisibleToUser()) continue;
                    if (exact != null && !exact.matcher(t).matches()) continue;
                    if (tapNode(n)) return true;
                }
            }
        }
        return false;
    }

    private boolean tapCloseByDescription(AccessibilityNodeInfo n) {
        if (n == null) return false;
        CharSequence d = n.getContentDescription();
        if (d != null && CLOSE_DESC.matcher(d).find() && n.isVisibleToUser()) {
            if (tapNode(n)) return true;
        }
        for (int i = 0; i < n.getChildCount(); i++) {
            if (tapCloseByDescription(n.getChild(i))) return true;
        }
        return false;
    }

    private boolean tapNode(AccessibilityNodeInfo n) {
        AccessibilityNodeInfo c = n;
        for (int i = 0; i < 5 && c != null && !c.isClickable(); i++) c = c.getParent();
        if (c != null && c.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true;
        android.graphics.Rect r = new android.graphics.Rect();
        n.getBoundsInScreen(r);
        if (r.isEmpty()) return false;
        android.graphics.Path path = new android.graphics.Path();
        path.moveTo(r.exactCenterX(), r.exactCenterY());
        android.accessibilityservice.GestureDescription g = new android.accessibilityservice.GestureDescription.Builder()
                .addStroke(new android.accessibilityservice.GestureDescription.StrokeDescription(path, 0, 60))
                .build();
        return dispatchGesture(g, null, null);
    }

    private void noOffer(boolean driverVisible) {
        partialSince = 0;
        if (shownByOcr) {
            // cartão veio da imagem: o texto nunca "vê" a oferta, então só some ao sair do app ou pelo tempo
            if (!driverVisible && overlay.isShowing()) overlay.hide();
            return;
        }
        handler.removeCallbacks(staleCheck);
        handler.postDelayed(staleCheck, HIDE_AFTER_GONE_MS);
    }

    private void maybeOcr(String platform, boolean screenChanged) {
        if (Build.VERSION.SDK_INT < 30 || recognizer == null || ocrBusy) return;
        if (!Store.prefs(this).getBoolean("ocr", true)) return;
        long now = SystemClock.uptimeMillis();
        long wait = screenChanged ? OCR_MIN_INTERVAL_MS : OCR_IDLE_INTERVAL_MS;
        if (now - lastOcrAt < wait) return;
        lastOcrAt = now;
        ocrBusy = true;
        ocrRuns++;
        try {
            takeScreenshot(Display.DEFAULT_DISPLAY, getMainExecutor(), new TakeScreenshotCallback() {
                @Override
                public void onSuccess(ScreenshotResult result) {
                    Bitmap bmp = null;
                    try {
                        HardwareBuffer hb = result.getHardwareBuffer();
                        Bitmap hw = Bitmap.wrapHardwareBuffer(hb, result.getColorSpace());
                        if (hw != null) {
                            // só a parte de baixo (onde fica o cartão da oferta), reduzida para ser rápido
                            int w = hw.getWidth(), h = hw.getHeight();
                            int top = (int) (h * 0.35);
                            Bitmap soft = hw.copy(Bitmap.Config.ARGB_8888, false);
                            Bitmap crop = Bitmap.createBitmap(soft, 0, top, w, h - top);
                            if (w > 1080) {
                                float k = 1080f / w;
                                crop = Bitmap.createScaledBitmap(crop, 1080, Math.round((h - top) * k), true);
                            }
                            bmp = crop;
                        }
                        hb.close();
                    } catch (Exception e) {
                        lastOcrError = "imagem: " + e;
                    }
                    if (bmp == null) {
                        ocrBusy = false;
                        return;
                    }
                    recognizer.process(InputImage.fromBitmap(bmp, 0))
                            .addOnSuccessListener(text -> {
                                ocrBusy = false;
                                List<String> lines = new ArrayList<>();
                                for (Text.TextBlock blk : text.getTextBlocks()) {
                                    for (Text.Line ln : blk.getLines()) {
                                        String t = ln.getText().trim();
                                        if (t.matches("(?i)R\\$?S?")) continue; // a própria bolinha "R$"
                                        lines.add(t);
                                    }
                                }
                                lastOcrText = String.join("\n", lines);
                                Offer o = OfferParser.parse(platform, lines);
                                if (o != null) lastOfferRaw = "[" + platform + " · imagem]\n" + lastOcrText;
                                if (o != null && !overlay.isShowing()) {
                                    ocrOffers++;
                                    onOffer(o, true);
                                }
                            })
                            .addOnFailureListener(e -> {
                                ocrBusy = false;
                                lastOcrError = "OCR: " + e.getMessage();
                            });
                }

                @Override
                public void onFailure(int errorCode) {
                    ocrBusy = false;
                    lastOcrError = "captura de tela falhou (código " + errorCode + ")";
                }
            });
        } catch (Exception e) {
            ocrBusy = false;
            lastOcrError = "captura: " + e;
        }
    }

    private void collect(AccessibilityNodeInfo n, List<String> out, int[] count) {
        if (n == null || count[0]++ > MAX_NODES) return;
        if (n.isVisibleToUser()) {
            CharSequence t = n.getText();
            CharSequence d = n.getContentDescription();
            if (t != null && t.length() > 0) out.add(t.toString());
            if (d != null && d.length() > 0 && (t == null || !d.toString().equals(t.toString()))) out.add(d.toString());
        }
        for (int i = 0; i < n.getChildCount(); i++) {
            collect(n.getChild(i), out, count);
        }
    }

    private void markAccepted() {
        if (current == null || current.accepted) return;
        if (System.currentTimeMillis() - current.id > ACCEPT_WINDOW_MS) return;
        current.accepted = true;
        Store.save(this);
    }

    /** Verde: um toque curto. Vermelho: dois toques longos. Dá para saber sem olhar. */
    private void vibrate(int verdict) {
        if (!Store.prefs(this).getBoolean("vibrate", true)) return;
        try {
            android.os.Vibrator v = (android.os.Vibrator) getSystemService(VIBRATOR_SERVICE);
            if (v == null) return;
            long[] pattern = verdict == Analyzer.RED ? new long[]{0, 400, 150, 400} : new long[]{0, 120};
            v.vibrate(android.os.VibrationEffect.createWaveform(pattern, -1));
        } catch (Exception ignored) {
        }
    }

    private void speak(Offer o, Analyzer.Result a) {
        if (!ttsReady || !Store.prefs(this).getBoolean("voice", false)) return;
        String msg = a.verdictLabel().toLowerCase(Locale.forLanguageTag("pt-BR")) + ". "
                + Analyzer.dec(a.rsKm, 2) + " por quilômetro. "
                + Analyzer.dec(a.rsHour, 0) + " reais por hora.";
        tts.speak(msg, TextToSpeech.QUEUE_FLUSH, null, "oferta");
    }

    /** Mostra um cartão de exemplo (botão "Testar cartão" na tela inicial). */
    public void showTest() {
        Offer o = OfferParser.parse(Offer.P99, java.util.Arrays.asList(
                "99Pop", "R$ 18,40", "★ 4,92", "4 min · 1,6 km", "16 min · 8,4 km", "Aceitar"));
        if (o == null) return;
        Analyzer.Result a = Analyzer.analyze(o, Store.rules(this));
        overlay.show(o, a);
        speak(o, a);
        handler.removeCallbacks(autoHide);
        handler.postDelayed(autoHide, 8000);
    }

    @Override
    public void onInterrupt() {
    }

    @Override
    public void onDestroy() {
        if (overlay != null) { overlay.hide(); overlay.hideBubble(); }
        if (tts != null) tts.shutdown();
        if (recognizer != null) recognizer.close();
        handler.removeCallbacksAndMessages(null);
        instance = null;
        super.onDestroy();
    }
}
