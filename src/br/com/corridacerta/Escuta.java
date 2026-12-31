package br.com.corridacerta;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import java.util.ArrayList;
import java.util.List;

/**
 * 5.273 (Eric, 31/12 06:43: "se eu falo, ele não me escuta. Tem que botar um gatilho: comando, religar a internet; comando, fase 2").
 * Ligado nos Ajustes, escuta com a tela acesa e só age no que vem depois da palavra "comando". O que não tem "comando" é jogado fora: não grava, não guarda, não vai para o diagnóstico.
 * Primeiro tenta o reconhecimento que roda dentro do celular; se o aparelho não tiver em português, usa o do Google.
 */
public final class Escuta {
    private Escuta() {}
    public static final String PREF = "escuta_5273"; static boolean ligada(Context c) { try { return Store.prefs(c).getBoolean(PREF, false); } catch (Throwable t) { return false; } }
    private static final java.util.regex.Pattern GATILHO = java.util.regex.Pattern.compile("(?iu)(?<![\\p{L}])(?:comandos?|comandou?|comanda|commando|com mando)(?![\\p{L}])[\\s,.:;!-]*");
    /** Pura: o que vem depois do último "comando" (vazio = só chamou); null = não chamou. */
    public static String depois(String frase) { if (frase == null) return null; java.util.regex.Matcher m = GATILHO.matcher(frase); int f = -1; while (m.find()) f = m.end(); return f < 0 ? null : frase.substring(f).trim(); }
    /** Pura: das versões do que ouviu, as que têm o gatilho, já sem ele. Vazia = não chamou. */
    public static List<String> chamou(List<String> versoes) { ArrayList<String> l = new ArrayList<>(); if (versoes != null) for (String v : versoes) { String d = depois(v); if (d != null) l.add(d); } return l; }
    /** Pura: quanto esperar para escutar de novo depois do erro e. */
    public static long espera(int e) { return e == SpeechRecognizer.ERROR_NO_MATCH || e == SpeechRecognizer.ERROR_SPEECH_TIMEOUT ? 150 : e == SpeechRecognizer.ERROR_NETWORK || e == SpeechRecognizer.ERROR_NETWORK_TIMEOUT || e == SpeechRecognizer.ERROR_SERVER ? 5000 : e == SpeechRecognizer.ERROR_TOO_MANY_REQUESTS ? 30_000 : 1500; }

    private static SpeechRecognizer sr; private static int vez, falhas; private static long inicio, proxima; private static boolean google, baixou; static volatile String estado = "desligada"; /** O reconhecimento de dentro do celular já entendeu alguma coisa aqui. */ static volatile boolean provado; private static volatile int voltas, chamadas; private static volatile float somMax;
    /** Chamado pelo relógio do app (3 a 8 s) e quando algo muda. */
    static void confere(final Context c) { if (!ligada(c) && sr == null) { estado = "desligada"; return; } Olhos.tela().post(() -> { try { confereJa(c); } catch (Throwable t) { estado = "erro: " + t; } }); }
    private static String parado(Context c) {
        if (!ligada(c)) return "desligada"; if (!(c instanceof android.accessibilityservice.AccessibilityService)) return "serviço desligado"; if (!Comando.permitido(c)) return "falta a permissão do microfone";
        try { if (!((android.os.PowerManager) c.getSystemService(Context.POWER_SERVICE)).isInteractive()) return "tela apagada"; if (((android.media.AudioManager) c.getSystemService(Context.AUDIO_SERVICE)).getMode() != android.media.AudioManager.MODE_NORMAL) return "em ligação"; } catch (Throwable ignored) { }
        if (Comando.ocupado()) return "ouvindo um comando"; if (Voz.falando()) return "o app está falando"; return null;
    }
    private static void confereJa(Context c) {
        String p = parado(c); long now = System.currentTimeMillis(); if (p != null) { fecha(); estado = "parada: " + p; if (Voz.falando() || Comando.ocupado()) deNovo(c, 700); return; }
        if (sr != null) { if (now - inicio > 30_000L) { fecha(); proxima = 0; } else return; } // ficou mudo: abre outro
        if (now < proxima) return; abre(c);
    }
    private static void deNovo(final Context c, long ms) { proxima = System.currentTimeMillis() + ms; Olhos.tela().postDelayed(() -> { try { confereJa(c); } catch (Throwable ignored) { } }, ms + 20); }
    static void pausa() { if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) fecha(); else Olhos.tela().post(Escuta::fecha); }
    static void volta(Context c, long ms) { if (ligada(c)) deNovo(c, ms); }
    private static void fecha() { vez++; SpeechRecognizer s = sr; sr = null; if (s != null) { try { s.cancel(); } catch (Throwable ignored) { } try { s.destroy(); } catch (Throwable ignored) { } } }
    private static void abre(final Context c) {
        final int eu = ++vez; inicio = System.currentTimeMillis(); voltas++;
        try {
            boolean local = !google && Build.VERSION.SDK_INT >= 31 && SpeechRecognizer.isOnDeviceRecognitionAvailable(c); if (!local) google = true;
            sr = local ? SpeechRecognizer.createOnDeviceSpeechRecognizer(c) : SpeechRecognizer.createSpeechRecognizer(c); final boolean aqui = local;
            sr.setRecognitionListener(new RecognitionListener() {
                private boolean feito, tremeu;
                private void ouviu(Bundle b, boolean fim) {
                    if (feito || eu != vez) return; List<String> l = chamou(b == null ? null : b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION));
                    if (!l.isEmpty()) { if (!tremeu) { tremeu = true; chamadas++; Comando.vibra(c); } int k = Comando.entende(l); // cortar, religar, fase, abrir: age na hora
                        if (k != Comando.NADA && (fim || !Comando.temTexto(k))) { feito = true; fecha(); Comando.executa(c, k, l); volta(c, 1500); return; }
                        if (fim) { feito = true; fecha(); boolean so = true; for (String x : l) if (!x.isEmpty()) so = false; if (so) Comando.fala(c); else { Comando.executa(c, Comando.NADA, l); volta(c, 1500); } return; } }
                    if (fim) { feito = true; falhas = 0; fecha(); deNovo(c, 150); }
                }
                @Override public void onReadyForSpeech(Bundle p) { if (eu == vez) { estado = "escutando " + (aqui ? "(dentro do celular)" : "(pelo Google)"); inicio = System.currentTimeMillis(); } }
                @Override public void onPartialResults(Bundle b) { ouviu(b, false); }
                @Override public void onResults(Bundle b) { if (aqui) provado = true; ouviu(b, true); }
                @Override public void onError(int e) { if (feito || eu != vez) return; feito = true; fecha();
                    if (e == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) { estado = "o Android não deixou usar o microfone"; proxima = System.currentTimeMillis() + 60_000L; return; }
                    boolean normal = e == SpeechRecognizer.ERROR_NO_MATCH || e == SpeechRecognizer.ERROR_SPEECH_TIMEOUT; if (normal) falhas = 0; else falhas++;
                    if (aqui && (e == 12 || e == 13 || e == 14 || falhas >= 3)) { google = true; falhas = 0; baixa(c); Trail.log(c.getFilesDir(), "voz", "escuta: o reconhecimento de dentro do celular não serve (erro " + e + "); usando o do Google"); }
                    if (!normal) estado = "erro " + e + ", tentando de novo"; deNovo(c, falhas > 5 ? 20_000L : espera(e)); }
                @Override public void onRmsChanged(float v) { if (v > somMax) somMax = v; } @Override public void onBeginningOfSpeech() { } @Override public void onBufferReceived(byte[] b) { } @Override public void onEndOfSpeech() { } @Override public void onEvent(int t, Bundle b) { }
            });
            sr.startListening(Comando.pedido().putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true).putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true).putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, c.getPackageName()));
        } catch (Throwable t) { fecha(); google = true; estado = "erro: " + t; deNovo(c, 10_000L); }
    }
    /** Pede o português para usar dentro do celular da próxima vez. */
    private static void baixa(Context c) { if (baixou || Build.VERSION.SDK_INT < 33) return; baixou = true; try { SpeechRecognizer s = SpeechRecognizer.createOnDeviceSpeechRecognizer(c); s.triggerModelDownload(Comando.pedido()); s.destroy(); } catch (Throwable ignored) { } }
    static org.json.JSONObject diag(Context c) throws org.json.JSONException { return new org.json.JSONObject().put("ligada", ligada(c)).put("estado", estado).put("vezes_que_abriu", voltas).put("ouviu_comando", chamadas).put("som_mais_alto", somMax).put("pelo_google", google); }
}
