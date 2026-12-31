package br.com.corridacerta;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 5.272 (Eric, 31/12 06:12 e 06:15: "comando de voz: religar a internet, cortar a internet, fase 2... uns comandos bem simples").
 * Dois toques na bolinha (ou "Falar" no menu dela) e ele fala. O microfone só abre nessa hora, por uns segundos: não fica ouvindo o passageiro.
 */
public final class Comando {
    private Comando() {}
    public static final int NADA = 0, FASE1 = 1, FASE2 = 2, FASE3 = 3, RELIGAR = 10, CORTAR = 11;
    private static final String ALVO = "(?: \\w+){0,4} (?:internet|net|apps?|aplicativos?)\\b";
    private static final java.util.regex.Pattern LIGA = java.util.regex.Pattern.compile("\\b(?:re ?lig(?:ar|a|ue)|lig(?:ar|a|ue)|relegar|restaur(?:ar|a|e)|volt(?:ar|a|e)|liber(?:ar|a|e)|solt(?:ar|a|e)|devolv(?:er|e))" + ALVO),
            CORTA = java.util.regex.Pattern.compile("\\b(?:cort(?:ar|a|e)|deslig(?:ar|a|ue)|bloque(?:ar|ia|ie)|tir(?:ar|a|e)|par(?:ar|a|e))" + ALVO),
            FASE = java.util.regex.Pattern.compile("\\b(?:fase|face|faze|frase|fazer?|fases) ?(?:numero )?(1|2|3|um|uma|dois|duas|tres)\\b"), ORDEM = java.util.regex.Pattern.compile("\\b(primeira|segunda|terceira) fase\\b");
    /** Pura: o que ele mandou fazer. Na dúvida (duas ordens na mesma frase, ou "não"), nada. */
    public static int entende(String frase) {
        String t = Receipt99.normalized(frase == null ? "" : frase).replaceAll("[^a-z0-9 ]", " ").replaceAll(" +", " ").trim(); if (t.isEmpty() || t.matches(".*\\bnao\\b.*")) return NADA;
        int r = NADA, n = 0; if (LIGA.matcher(t).find()) { r = RELIGAR; n++; } if (CORTA.matcher(t).find()) { r = CORTAR; n++; }
        java.util.regex.Matcher m = FASE.matcher(t); int f = 0; while (m.find()) { String x = m.group(1); int k = x.equals("1") || x.startsWith("um") ? 1 : x.equals("2") || x.startsWith("d") ? 2 : 3; if (f != 0 && f != k) return NADA; f = k; }
        m = ORDEM.matcher(t); while (m.find()) { int k = m.group(1).startsWith("p") ? 1 : m.group(1).startsWith("s") ? 2 : 3; if (f != 0 && f != k) return NADA; f = k; }
        if (f != 0) { r = f; n++; } return n == 1 ? r : NADA;
    }
    /** Pura: o celular manda algumas versões do que ouviu, da mais provável para a menos: vale a primeira que é um comando. */
    public static int entende(List<String> versoes) { if (versoes != null) for (String v : versoes) { int k = entende(v); if (k != NADA) return k; } return NADA; }

    static void executa(Context c, int k, String ouviu) {
        String diz;
        if (k >= FASE1 && k <= FASE3) { Fases.muda(c, k, "voz"); diz = Fases.fala(k, Negocia99.reguaCents); }
        else if (k == RELIGAR) diz = Bloqueio.religaVoz(c);
        else if (k == CORTAR) diz = Bloqueio.cortaVoz(c);
        else diz = "Não entendi";
        try { Trail.log(c.getFilesDir(), "voz", "ouvi \"" + (ouviu == null ? "" : ouviu.length() > 80 ? ouviu.substring(0, 80) : ouviu) + "\" → " + diz); } catch (Throwable ignored) { }
        try { android.widget.Toast.makeText(c, diz, android.widget.Toast.LENGTH_SHORT).show(); } catch (Throwable ignored) { } Voz.say(c, diz, true);
    }

    // ---------- ouvir ----------
    static boolean permitido(Context c) { return c.checkSelfPermission("android.permission.RECORD_AUDIO") == PackageManager.PERMISSION_GRANTED; }
    private static SpeechRecognizer sr; private static int vez; private static View aviso; private static WindowManager wm;
    static void fala(final Context c) { if (android.os.Looper.myLooper() != android.os.Looper.getMainLooper()) { Olhos.tela().post(() -> fala(c)); return; }
        if (sr != null) { fecha(); return; } // tocou de novo: desiste
        if (!permitido(c) || !(c instanceof AccessibilityService)) { tela(c, false); return; }
        if (!SpeechRecognizer.isRecognitionAvailable(c)) { tela(c, true); return; }
        final int eu = ++vez;
        try {
            sr = SpeechRecognizer.createSpeechRecognizer(c);
            sr.setRecognitionListener(new RecognitionListener() {
                private boolean feito; private String parcial = "";
                private void vai(int k, String o) { if (feito || eu != vez) return; feito = true; fecha(); executa(c, k, o); }
                private void resultado(Bundle b, boolean fim) { ArrayList<String> l = b == null ? null : b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION); int k = entende(l); String o = l == null || l.isEmpty() ? "" : l.get(0); if (!o.isEmpty()) parcial = o; if (k != NADA || fim) vai(k, parcial); }
                @Override public void onReadyForSpeech(Bundle p) { if (eu == vez) { mostra(c, "🎤  Fala agora"); vibra(c); } }
                @Override public void onPartialResults(Bundle b) { resultado(b, false); }
                @Override public void onResults(Bundle b) { resultado(b, true); }
                @Override public void onError(int e) { if (feito || eu != vez) return; Trail.log(c.getFilesDir(), "voz", "erro " + e + " do reconhecimento");
                    if (e == SpeechRecognizer.ERROR_NO_MATCH || e == SpeechRecognizer.ERROR_SPEECH_TIMEOUT) { vai(NADA, parcial); return; }
                    feito = true; fecha(); if (e == SpeechRecognizer.ERROR_NETWORK || e == SpeechRecognizer.ERROR_NETWORK_TIMEOUT) { Voz.say(c, "Sem internet para ouvir", true); return; }
                    tela(c, true); } // o Android não deixou ouvir por trás: abre a caixa de voz do Google
                @Override public void onBeginningOfSpeech() { } @Override public void onRmsChanged(float v) { } @Override public void onBufferReceived(byte[] b) { } @Override public void onEndOfSpeech() { } @Override public void onEvent(int t, Bundle b) { }
            });
            sr.startListening(pedido().putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)); mostra(c, "🎤  Abrindo…");
            Olhos.tela().postDelayed(() -> { if (eu == vez && sr != null) { fecha(); Voz.say(c, "Não entendi", true); } }, 9000);
        } catch (Throwable t) { fecha(); tela(c, true); }
    }
    static Intent pedido() { return new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM).putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR").putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5).putExtra(RecognizerIntent.EXTRA_PROMPT, "Cortar internet • Religar internet • Fase 1, 2 ou 3"); }
    private static void fecha() { vez++; SpeechRecognizer s = sr; sr = null; if (s != null) { try { s.cancel(); } catch (Throwable ignored) { } try { s.destroy(); } catch (Throwable ignored) { } } View v = aviso; aviso = null; if (v != null && wm != null) try { wm.removeViewImmediate(v); } catch (Throwable ignored) { } }
    static void tela(Context c, boolean google) { try { c.startActivity(new Intent().setClassName(c, "br.com.corridacerta.ComandoTela").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).putExtra("google", google)); } catch (Throwable t) { try { Trail.log(c.getFilesDir(), "voz", "não abriu a tela de voz: " + t); } catch (Throwable ignored) { } } }
    private static void vibra(Context c) { try { ((android.os.Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE)).vibrate(android.os.VibrationEffect.createOneShot(60, 160)); } catch (Throwable ignored) { } }
    private static void mostra(final Context c, String s) {
        try {
            if (aviso instanceof TextView) { ((TextView) aviso).setText(s + "\ncortar internet • religar internet\nfase 1 • fase 2 • fase 3"); return; }
            float d = c.getResources().getDisplayMetrics().density; TextView t = new TextView(c); t.setText(s + "\ncortar internet • religar internet\nfase 1 • fase 2 • fase 3"); t.setTextColor(0xFFF1F5F9); t.setTextSize(17); t.setGravity(Gravity.CENTER); t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            t.setPadding((int) (22 * d), (int) (14 * d), (int) (22 * d), (int) (14 * d)); GradientDrawable g = new GradientDrawable(); g.setColor(0xF50E1829); g.setCornerRadius(20 * d); g.setStroke((int) (2 * d), 0xFFFACC15); t.setBackground(g); t.setOnClickListener(v -> fecha());
            WindowManager.LayoutParams lp = new WindowManager.LayoutParams(-2, -2, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSLUCENT); lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL; lp.y = (int) (70 * d);
            wm = (WindowManager) c.getSystemService(Context.WINDOW_SERVICE); wm.addView(t, lp); aviso = t;
        } catch (Throwable ignored) { }
    }
}
