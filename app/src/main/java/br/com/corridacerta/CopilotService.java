package br.com.corridacerta;

import android.accessibilityservice.AccessibilityService;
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

/**
 * Lê o texto visível do Uber Driver, 99 Motorista e inDrive (permissão de Acessibilidade),
 * reconhece a oferta, calcula o semáforo e mostra o cartão flutuante.
 * Só lê: nunca clica, nunca aceita nem recusa corrida.
 */
public class CopilotService extends AccessibilityService {

    public static CopilotService instance;

    /** Diagnóstico: últimos pacotes vistos e último texto lido de um app de corrida. */
    public static final LinkedHashSet<String> recentPackages = new LinkedHashSet<>();
    public static String lastCapture = "";

    /** Intervalo mínimo entre leituras. Não é "debounce": a leitura acontece mesmo com a tela mudando sem parar (contador da oferta). */
    private static final long SCAN_INTERVAL_MS = 300;
    /** Enquanto o app de corrida está aberto, lê a tela também por tempo, mesmo sem eventos. */
    private static final long HEARTBEAT_MS = 1500;
    private static final long HIDE_AFTER_GONE_MS = 1500;
    private static final long ACCEPT_WINDOW_MS = 120_000;
    private static final int MAX_NODES = 1200;

    private static final Pattern ACCEPT_CLICK = Pattern.compile("(?i)^\\s*(aceitar|selecionar|aceite|confirmar)\\b.*");
    private static final Pattern IN_TRIP = Pattern.compile("(?i)(iniciar viagem|a caminho do|indo at[eé]|buscando passageiro|cheguei|chegou ao local|aguardando (o )?passageiro|confirmar embarque|embarque do passageiro|iniciar corrida|finalizar (viagem|corrida))");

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
            if (ACCEPT_CLICK.matcher(clicked).matches() || (cd != null && ACCEPT_CLICK.matcher(cd).matches())) {
                markAccepted();
            }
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
        for (Map.Entry<String, List<String>> en : byPlatform.entrySet()) {
            List<String> texts = en.getValue();
            if (!texts.isEmpty()) {
                String joined = String.join("\n", texts);
                if (joined.contains("R$")) lastCapture = "[" + en.getKey() + "]\n" + joined;
            }
            found = OfferParser.parse(en.getKey(), texts);
            if (found != null) break;
            // sem oferta na tela: se a viagem começou logo depois da oferta, marca como aceita
            if (current != null && !current.accepted && System.currentTimeMillis() - current.id < ACCEPT_WINDOW_MS
                    && IN_TRIP.matcher(String.join("\n", texts)).find()) {
                markAccepted();
            }
        }

        long now = System.currentTimeMillis();
        if (found != null) {
            lastSeenOfferAt = now;
            Analyzer.Result a = Analyzer.analyze(found, Store.rules(this));
            String sig = found.signature();
            if (!sig.equals(currentSig)) {
                offersSeen++;
                currentSig = sig;
                found.id = now;
                current = found;
                Store.add(this, found);
                speak(found, a);
                vibrate(a.verdict);
                overlay.show(found, a);
                int secs = Store.prefs(this).getInt("autoHideSec", 30);
                handler.removeCallbacks(autoHide);
                if (secs > 0) handler.postDelayed(autoHide, secs * 1000L);
            }
        } else {
            if (now - lastSeenOfferAt > 4000) currentSig = ""; // mesma oferta reaparecendo depois conta como nova
            handler.removeCallbacks(staleCheck);
            handler.postDelayed(staleCheck, HIDE_AFTER_GONE_MS);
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
        handler.removeCallbacksAndMessages(null);
        instance = null;
        super.onDestroy();
    }
}
