package br.com.corridacerta;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.media.AudioFormat;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/** 5.286 (Eric, 01/01 08:28: "viu quantas vezes eu tive que falar? não escuta"; "fazer tudo de uma vez só"). O microfone do app ouve bem (pegou "comando, mandar mensagem" todas as vezes); quem falha é o Google abrindo o microfone dele depois.
 *  Então o microfone é um só, o do app, e o som dele vai para um reconhecedor do celular escrever. Nem todo reconhecedor aceita isso: o app descobre qual aceita com uma frase falada pela própria voz do Android, em silêncio, sem ele precisar fazer nada. */
public final class Leitor {
    private Leitor() { }
    /** De onde vem o som: pedaços de 16 kHz; null = acabou. Pode esperar. */ interface Fonte { short[] pedaco(int i) throws InterruptedException; }
    interface Leu { void com(List<String> l, String como, long ms); } interface Parte { void com(String s); }
    static final String PREF = "leitor_5286", PREF_N = "leitor_vezes_5286", PREF_EM = "leitor_em_5286", PREF_RES = "leitor_resultado_5286", PREF_BAIXA = "leitor_baixa_5286";
    static final String FRASE = "avisa que eu chego em casa em dez minutos", PADRAO = "padrao", CELULAR = "celular", TRECHOS = "|t"; static final int HZ = Ouvido.HZ;
    static String motor(Context c) { return android.os.Build.VERSION.SDK_INT < 33 ? "" : Store.prefs(c).getString(PREF, ""); } static boolean pronto(Context c) { return !motor(c).isEmpty(); }
    /** Pura: 0 a 1, quanto do que foi dito apareceu no que ele escreveu. */
    public static double nota(String leu, String disse) { String a = " " + Zap.chave(leu).replace(" 10 ", " dez ") + " "; String[] p = Zap.chave(disse).split(" "); int n = 0; for (String x : p) if (!x.isEmpty() && a.contains(" " + x + " ")) n++; return p.length == 0 ? 0 : n / (double) p.length; }
    /** Pura: aumenta som baixo (até 8 vezes) sem estourar. */
    public static double ganho(int pico) { return pico <= 0 ? 1 : Math.max(1, Math.min(8, 20000.0 / pico)); } static int pico(short[] p) { int m = 0; for (short x : p) m = Math.max(m, Math.abs((int) x)); return m; }
    static Fonte fonte(final short[] p) { return i -> i * 1600 >= p.length ? null : java.util.Arrays.copyOfRange(p, i * 1600, Math.min(p.length, i * 1600 + 1600)); }

    private static SpeechRecognizer cria(Context c, String m) { m = m.replace(TRECHOS, ""); return CELULAR.equals(m) ? SpeechRecognizer.createOnDeviceSpeechRecognizer(c) : PADRAO.equals(m) ? SpeechRecognizer.createSpeechRecognizer(c) : SpeechRecognizer.createSpeechRecognizer(c, ComponentName.unflattenFromString(m)); }
    private static List<String> texto(Bundle b) { ArrayList<String> x = b == null ? null : b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION); return x == null ? new ArrayList<>() : x; }
    /** Na linha da tela. Devolve o botão de parar. */
    static Runnable le(final Context c, final String m, final Fonte f, final double ganho, final Parte parte, final long espera, final Leu r) {
        final boolean[] foi = {false}; final long t0 = System.currentTimeMillis(); final SpeechRecognizer[] s = {null}; final ParcelFileDescriptor[][] p = {null}; final long[] acabou = {0}; final List<String>[] ult = new List[]{new ArrayList<String>()}; final StringBuilder junto = new StringBuilder();
        final java.util.function.BiConsumer<List<String>, String> fim = (l, como) -> { if (foi[0]) return; foi[0] = true; try { s[0].cancel(); } catch (Throwable ignored) { } try { s[0].destroy(); } catch (Throwable ignored) { } try { p[0][0].close(); } catch (Throwable ignored) { } List<String> x = l; if (junto.length() > 0) { x = new ArrayList<>(); x.add(junto.toString().trim()); } else if (Comando.primeira(x).isEmpty()) x = ult[0]; r.com(x, como, System.currentTimeMillis() - t0); };
        try {
            p[0] = ParcelFileDescriptor.createPipe(); s[0] = cria(c, m); s[0].setRecognitionListener(new RecognitionListener() {
                @Override public void onPartialResults(Bundle b) { List<String> l = texto(b); if (Comando.primeira(l).isEmpty() || foi[0]) return; ult[0] = l; if (parte != null) parte.com((junto + " " + Comando.primeira(l)).trim()); }
                @Override public void onResults(Bundle b) { fim.accept(texto(b), "ok"); } @Override public void onError(int e) { fim.accept(new ArrayList<>(), "erro " + e); }
                @Override public void onSegmentResults(Bundle b) { String t = Comando.primeira(texto(b)); if (!t.isEmpty()) { junto.append(t).append(' '); ult[0] = new ArrayList<>(); } } @Override public void onEndOfSegmentedSession() { fim.accept(new ArrayList<>(), "ok"); }
                @Override public void onReadyForSpeech(Bundle b) { } @Override public void onBeginningOfSpeech() { } @Override public void onRmsChanged(float v) { } @Override public void onBufferReceived(byte[] b) { } @Override public void onEndOfSpeech() { } @Override public void onEvent(int t, Bundle b) { } });
            Intent i = Comando.pedido().putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true).putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, c.getPackageName()).putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE, p[0][0]).putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_CHANNEL_COUNT, 1).putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_ENCODING, AudioFormat.ENCODING_PCM_16BIT).putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_SAMPLING_RATE, HZ);
            if (m.endsWith(TRECHOS)) i.putExtra(RecognizerIntent.EXTRA_SEGMENTED_SESSION, RecognizerIntent.EXTRA_AUDIO_SOURCE); s[0].startListening(i);
            Thread w = new Thread(() -> { try (java.io.OutputStream o = new ParcelFileDescriptor.AutoCloseOutputStream(p[0][1])) { o.write(new byte[HZ / 2]); short[] q; for (int k = 0; !foi[0] && (q = f.pedaco(k)) != null; k++) { byte[] x = new byte[q.length * 2]; for (int j = 0; j < q.length; j++) { int v = (int) Math.max(-32000, Math.min(32000, q[j] * ganho)); x[j * 2] = (byte) v; x[j * 2 + 1] = (byte) (v >> 8); } o.write(x); } o.write(new byte[HZ * 2]); } catch (Throwable ignored) { } acabou[0] = System.currentTimeMillis(); }, "leitor"); w.setDaemon(true); w.start();
            Olhos.tela().postDelayed(new Runnable() { @Override public void run() { if (foi[0]) return; long n = System.currentTimeMillis(); if (acabou[0] > 0 && n - acabou[0] > espera || n - t0 > 110_000L) fim.accept(new ArrayList<>(), "não respondeu"); else Olhos.tela().postDelayed(this, 200); } }, 200);
        } catch (Throwable e) { Olhos.tela().post(() -> fim.accept(new ArrayList<>(), "não abriu: " + e.getClass().getSimpleName())); }
        return () -> fim.accept(new ArrayList<>(), "parado");
    }
    private static int falhas; /** Tinha voz e não veio texto: depois de 4 seguidas, procura outro reconhecedor. */
    static void conta(Context c, boolean ok, String como, long ms) { log(c, "leitor: " + (ok ? "entendeu" : "não entendeu (" + como + ")") + " • " + ms + " ms"); if (ok || "parado".equals(como)) { if (ok) falhas = 0; return; } if (++falhas >= 4) { falhas = 0; Store.prefs(c).edit().remove(PREF).putInt(PREF_N, 0).putLong(PREF_EM, 0).apply(); log(c, "leitor: 4 falhas seguidas, procurando outro"); } }

    // ---------- descobre qual serve ----------
    private static volatile boolean provando; private static Runnable para; static boolean provando() { return provando; }
    /** Ele pediu uma coisa: a prova fica para depois. */ static void corta() { if (!provando) return; provando = false; Runnable r = para; para = null; if (r != null) r.run(); }
    /** Pura: hora de provar? No máximo 4 vezes, com meia hora entre elas. */
    public static boolean hora(boolean tem, int vezes, long ultima, long now) { return !tem && vezes < 4 && now - ultima > 30 * 60_000L; }
    static void confere(Context c) { if (android.os.Build.VERSION.SDK_INT < 33 || provando || Comando.ocupado() || Voz.falando() || !Voz.pronta()) return; android.content.SharedPreferences s = Store.prefs(c); if (hora(pronto(c), s.getInt(PREF_N, 0), s.getLong(PREF_EM, 0), System.currentTimeMillis())) prova(c); }
    static List<String> candidatos(Context c) {
        ArrayList<String> l = new ArrayList<>(); String padrao = ""; try { padrao = String.valueOf(android.provider.Settings.Secure.getString(c.getContentResolver(), "voice_recognition_service")); } catch (Throwable ignored) { }
        try { for (android.content.pm.ResolveInfo r : c.getPackageManager().queryIntentServices(new Intent("android.speech.RecognitionService"), 0)) { String n = new ComponentName(r.serviceInfo.packageName, r.serviceInfo.name).flattenToString(); if (r.serviceInfo.exported && !l.contains(n)) { if (r.serviceInfo.packageName.equals("com.google.android.googlequicksearchbox")) l.add(0, n); else l.add(n); } } } catch (Throwable ignored) { }
        ComponentName d = ComponentName.unflattenFromString(padrao); if (d == null || !l.contains(d.flattenToString())) l.add(0, PADRAO); log(c, "reconhecedores do celular: " + l + " • padrão " + padrao); try { if (SpeechRecognizer.isOnDeviceRecognitionAvailable(c)) l.add(CELULAR); } catch (Throwable ignored) { } int n = l.size(); for (int i = 0; i < n; i++) l.add(l.get(i) + TRECHOS); return l;
    }
    static void prova(final Context c) {
        provando = true; Store.prefs(c).edit().putInt(PREF_N, Store.prefs(c).getInt(PREF_N, 0) + 1).putLong(PREF_EM, System.currentTimeMillis()).apply(); apoio(c); final File f = new File(c.getCacheDir(), "prova.wav");
        Voz.arquivo(c, FRASE, f, () -> Olhos.linha("audio").post(() -> { short[] p = null; try { p = wav(Files.readAllBytes(f.toPath())); } catch (Throwable e) { log(c, "leitor: sem a frase de prova: " + e.getClass().getSimpleName()); } f.delete(); final short[] q = p; Olhos.tela().post(() -> { if (q == null || q.length < HZ / 2) { log(c, "leitor: a voz do Android não gravou a frase de prova"); provando = false; return; } proximo(c, candidatos(c), 0, q, "", 0, new StringBuilder()); }); }));
    }
    private static void proximo(final Context c, final List<String> l, final int i, final short[] p, final String melhor, final double nota, final StringBuilder res) {
        if (!provando) { log(c, "leitor: prova interrompida"); Store.prefs(c).edit().putInt(PREF_N, Math.max(0, Store.prefs(c).getInt(PREF_N, 1) - 1)).apply(); return; }
        if (i >= l.size() || nota >= 0.85) { provando = false; para = null; log(c, "leitor: " + (melhor.isEmpty() ? "nenhum reconhecedor deste celular lê gravação" : "escolhido " + curto(melhor))); android.content.SharedPreferences.Editor e = Store.prefs(c).edit().putString(PREF_RES, res.toString()); if (!melhor.isEmpty()) e.putString(PREF, melhor); e.apply(); return; }
        final String m = l.get(i); para = le(c, m, fonte(p), ganho(pico(p)), null, 5000, (x, como, ms) -> { double n = nota(Comando.primeira(x), FRASE); String o = curto(m) + ": " + (n > 0 ? Math.round(n * 100) + "%" : como) + " em " + ms + " ms"; log(c, "leitor: " + o); res.append(o).append("; "); boolean ok = n >= 0.6 && n > nota; Olhos.tela().postDelayed(() -> proximo(c, l, i + 1, p, ok ? m : melhor, ok ? n : nota, res), 400); });
    }
    private static String curto(String m) { int b = m.indexOf('/'); return b < 0 ? m : m.substring(0, b) + (m.endsWith(TRECHOS) ? TRECHOS : ""); }
    /** O português de dentro do celular está instalado? Se só falta baixar, aparece um botão nos Ajustes (não baixa sozinho). */
    private static void apoio(final Context c) { try { if (!SpeechRecognizer.isOnDeviceRecognitionAvailable(c)) { log(c, "leitor: sem reconhecedor dentro do celular"); return; } final SpeechRecognizer s = SpeechRecognizer.createOnDeviceSpeechRecognizer(c); s.checkRecognitionSupport(Comando.pedido(), c.getMainExecutor(), new android.speech.RecognitionSupportCallback() {
        @Override public void onSupportResult(android.speech.RecognitionSupport r) { boolean tem = r.getInstalledOnDeviceLanguages().contains("pt-BR"), da = r.getSupportedOnDeviceLanguages().contains("pt-BR"); log(c, "leitor: português dentro do celular " + (tem ? "instalado" : da ? "falta baixar" : r.getPendingOnDeviceLanguages().contains("pt-BR") ? "baixando" : "não tem")); Store.prefs(c).edit().putBoolean(PREF_BAIXA, !tem && da).apply(); s.destroy(); }
        @Override public void onError(int e) { log(c, "leitor: português dentro do celular: erro " + e); s.destroy(); } }); } catch (Throwable e) { log(c, "leitor: " + e.getClass().getSimpleName()); } }
    static void baixa(Context c) { try { final SpeechRecognizer s = SpeechRecognizer.createOnDeviceSpeechRecognizer(c); s.triggerModelDownload(Comando.pedido()); Store.prefs(c).edit().putBoolean(PREF_BAIXA, false).putInt(PREF_N, 0).putLong(PREF_EM, System.currentTimeMillis() - 20 * 60_000L).apply(); Olhos.tela().postDelayed(s::destroy, 60_000L); } catch (Throwable e) { log(c, "leitor: não baixou: " + e.getClass().getSimpleName()); } }
    /** Pura: arquivo .wav → som de 16 kHz, um canal. */
    public static short[] wav(byte[] b) {
        java.nio.ByteBuffer q = java.nio.ByteBuffer.wrap(b).order(java.nio.ByteOrder.LITTLE_ENDIAN); int i = 12, hz = 0, can = 1, bits = 16; while (i + 8 <= b.length) { String t = new String(b, i, 4, java.nio.charset.StandardCharsets.US_ASCII); int n = q.getInt(i + 4); if (n < 0 || n > b.length - i - 8) n = b.length - i - 8; if (t.equals("fmt ")) { can = q.getShort(i + 10); hz = q.getInt(i + 12); bits = q.getShort(i + 22); } else if (t.equals("data")) { if (bits != 16 || hz <= 0 || can < 1) return null; int m = n / 2 / can, z = (int) ((long) m * HZ / hz); short[] r = new short[z]; for (int k = 0; k < z; k++) { double x = k * (double) hz / HZ; int a = (int) x; short u = q.getShort(i + 8 + a * 2 * can), v = a + 1 < m ? q.getShort(i + 8 + (a + 1) * 2 * can) : u; r[k] = (short) (u + (v - u) * (x - a)); } return r; } i += 8 + n + (n & 1); } return null;
    }
    static String estado(Context c) { return android.os.Build.VERSION.SDK_INT < 33 ? "precisa do Android 13" : provando ? "testando" : pronto(c) ? "funcionando" : Store.prefs(c).getInt(PREF_N, 0) == 0 ? "ainda não testou" : "este celular não aceitou"; }
    static org.json.JSONObject diag(Context c) throws org.json.JSONException { return new org.json.JSONObject().put("estado", estado(c)).put("motor", motor(c)).put("prova", Store.prefs(c).getString(PREF_RES, "")).put("vezes", Store.prefs(c).getInt(PREF_N, 0)); }
    private static void log(Context c, String m) { try { Trail.log(c.getFilesDir(), "voz", m); } catch (Throwable ignored) { } }
}
