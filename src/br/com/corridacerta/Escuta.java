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

    private static SpeechRecognizer sr; private static int falhas, sons, mortes; private static long inicio, proxima, parou, chamouEm; private static boolean google, baixou, local, ativa, pronta, tremeu; private static volatile long ultimoSom;
    static volatile String estado = "desligada"; /** O reconhecimento de dentro do celular já entendeu alguma coisa aqui. */ static volatile boolean provado; private static volatile int voltas, chamadas; private static volatile float somMax;
    private static final int[] ERROS = new int[20]; private static volatile long surdoSoma, surdoPior; private static volatile int surdoVezes;
    /** 5.279 (31/12 09:22: "comando", pausa, "ligar 99" dava erro 11 e demorava): depois do "comando" sozinho, o que vier nos próximos segundos é o comando, no mesmo microfone. */ static final long ARMA_MS = 8000; private static long armadaAte; private static boolean armada(long now) { return now < armadaAte; }
    /** Pura: o que vale como comando nesta frase: o que vem depois de "comando", ou a frase toda se ele já chamou. */
    public static List<String> vale(List<String> ouvido, boolean armada) { List<String> l = chamou(ouvido); if (!l.isEmpty() || !armada || ouvido == null) return l; ArrayList<String> r = new ArrayList<>(); for (String x : ouvido) if (x != null && !x.trim().isEmpty()) r.add(x.trim()); return r; }
    /** Pura: a escuta morreu calada? O microfone manda o volume o tempo todo; se parou de mandar, abre outra. */
    public static boolean morta(boolean pronta, int sons, long desdeInicio, long desdeSom) { return !pronta ? desdeInicio > 4000 : sons >= 5 ? desdeSom > 4000 : desdeSom > 15_000; }
    // ---------- 5.282 (Eric, 31/12 15:02: "falei comando 22 mil vezes, não deu certo") ----------
    /** O reconhecimento de dentro do celular morria calado (abriu 19 vezes, não ouviu nada) e isso não contava como falha: nunca passava para o do Google. Agora conta. */
    static final long GOOGLE_MS = 3600_000L; static final String PREF_G = "escuta_google_ate_5282";
    /** Pura: tantas falhas seguidas, sem ouvir nada no meio: troca de reconhecimento? */
    public static boolean troca(boolean noGoogle, int falhas, int erro) { return falhas >= (noGoogle || erro == 11 ? 5 : 3); /* 5.279: o erro 11 solto é o Android reiniciando o reconhecimento e passa sozinho; 5 seguidos não é passageiro (31/12: foram 12 e ele ficou surdo) */ }
    /** Pura: ainda usa o do Google? Vale por 1 hora, mesmo se o app reiniciar; depois tenta o do celular de novo. */
    public static boolean usaGoogle(long ate, long now) { return ate > now && ate - now <= GOOGLE_MS; }
    private static void vaiGoogle(Context c, boolean sim, String porque) { google = sim; falhas = 0; fecha(); try { Store.prefs(c).edit().putLong(PREF_G, sim ? System.currentTimeMillis() + GOOGLE_MS : 0).apply(); } catch (Throwable ignored) { } if (sim) { provado = false; baixa(c); } Trail.log(c.getFilesDir(), "voz", "escuta: " + porque + "; usando o reconhecimento " + (sim ? "do Google" : "de dentro do celular")); }
    // ---------- 5.281: microfone quieto, reconhecimento só quando alguém fala ----------
    private static volatile boolean canoRuim, canoProvado; private static int canoErros, semTexto; private static Ouvido.Frase cano; private static boolean leuTexto;
    /** Pura: o cano não serve neste celular? Entupiu (o reconhecimento não lê), errou 4 vezes seguidas, ou 25 frases sem uma palavra. */
    public static boolean naoServe(boolean entupiu, int erros, int semTexto, boolean provado) { return entupiu || erros >= 4 || !provado && semTexto >= 25; }
    /** 5.282: neste celular o reconhecimento não responde ao som entregue pelo cano (4 frases, nenhuma resposta): fica desligado. */ static final boolean CANO = false;
    static boolean noCano(Context c) { return CANO && Build.VERSION.SDK_INT >= 33 && !google && !canoRuim && SpeechRecognizer.isOnDeviceRecognitionAvailable(c); }
    /** Chegou uma frase do microfone. */
    static void frase(Context c, Ouvido.Frase f) { if (f.fechada && f.comVoz < 3 || ativa || parado(c) != null || !noCano(c)) { f.solta(); Ouvido.livre(); return; } cano = f; leuTexto = false; abre(c); }
    private static void fimDoCano(Context c, int erro) {
        Ouvido.Frase f = cano; cano = null; if (f == null) return; boolean normal = erro == 0 || erro == SpeechRecognizer.ERROR_NO_MATCH || erro == SpeechRecognizer.ERROR_SPEECH_TIMEOUT; if (normal) canoErros = 0; else canoErros++; if (leuTexto) { canoProvado = true; semTexto = 0; } else if (normal && f.comVoz >= 12) semTexto++;
        if (naoServe(f.entupiu, canoErros, semTexto, canoProvado)) { canoRuim = true; Ouvido.para(); Trail.log(c.getFilesDir(), "voz", "escuta quieta não serviu (entupiu=" + f.entupiu + ", erros=" + canoErros + ", último " + erro + ", sem texto=" + semTexto + "): voltei para a escuta antiga"); } else Ouvido.livre();
    }
    /** Chamado pelo relógio do app (3 a 8 s) e quando algo muda. */
    static void confere(final Context c) { if (!ligada(c) && sr == null) { if (!"desligada".equals(estado)) { estado = "desligada"; if (!Comando.ocupado()) Ouvindo.esconde(); } return; } Olhos.tela().post(() -> { try { confereJa(c); } catch (Throwable t) { estado = "erro: " + t; } }); }
    private static String parado(Context c) {
        if (!ligada(c)) return "desligada"; if (!(c instanceof android.accessibilityservice.AccessibilityService)) return "serviço desligado"; if (!Comando.permitido(c)) return "falta a permissão do microfone";
        try { if (!((android.os.PowerManager) c.getSystemService(Context.POWER_SERVICE)).isInteractive()) return "tela apagada"; if (((android.media.AudioManager) c.getSystemService(Context.AUDIO_SERVICE)).getMode() != android.media.AudioManager.MODE_NORMAL) return "em ligação"; } catch (Throwable ignored) { }
        if (Gravador.calaEscuta()) return "gravando a corrida (use dois toques na bolinha)"; if (Comando.ocupado()) return "ouvindo um comando"; if (Voz.falando()) return "o app está falando"; return null;
    }
    private static void confereJa(Context c) {
        String p = parado(c); long now = System.currentTimeMillis(); if (p != null) { fecha(); if (Voz.falando() && !Comando.ocupado() && ligada(c)) Ouvido.surdo(true); else Ouvido.para(); parou = 0; estado = "parada: " + p; if (Voz.falando() || Comando.ocupado()) { if (!Comando.ocupado()) Ouvindo.mostra(c, Ouvindo.ABRINDO, null); deNovo(c, 200); } else Ouvindo.esconde(); return; }
        if (noCano(c)) {
            if (ativa) { if (cano != null && (cano.fechada && now - cano.fechouEm > 5000 || now - inicio > 28_000)) { fimDoCano(c, SpeechRecognizer.ERROR_CLIENT); fecha(); } return; }
            Ouvido.liga(c); estado = "esperando a palavra (quieto)"; if (armadaAte > 0 && !armada(now)) { armadaAte = 0; Ouvindo.mostra(c, Ouvindo.NAO, "Não ouvi"); } Ouvindo.mostra(c, armada(now) ? Ouvindo.FALA : Ouvindo.ESCUTANDO, null); return;
        }
        if (ativa) { if (morta(pronta, sons, now - inicio - (google ? 5000 : 0) /* o do Google demora mais para abrir */, now - ultimoSom)) { fecha(); proxima = 0; mortes++; falhas++; if (troca(google, falhas, 0)) vaiGoogle(c, !google, "parou de responder sem avisar"); } else return; }
        if (now < proxima) return; abre(c);
    }
    private static void deNovo(final Context c, long ms) { proxima = System.currentTimeMillis() + ms; Olhos.tela().postDelayed(() -> { try { confereJa(c); } catch (Throwable ignored) { } }, ms + 5); }
    static void pausa() { Ouvido.para(); if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) fecha(); else Olhos.tela().post(Escuta::fecha); }
    static void volta(Context c, long ms) { if (ligada(c)) deNovo(c, ms); }
    private static void fecha() { if (cano != null) { cano = null; Ouvido.livre(); } ativa = false; SpeechRecognizer s = sr; sr = null; if (s != null) { try { s.cancel(); } catch (Throwable ignored) { } try { s.destroy(); } catch (Throwable ignored) { } } }
    /** 5.275: o mesmo microfone segue valendo; antes fechava e abria outro a cada frase, e nesse buraco ele falava e ninguém ouvia. */
    private static void abre(final Context c) {
        Apps.prepara(c); Zap.prepara(c); inicio = ultimoSom = System.currentTimeMillis(); voltas++; sons = 0; pronta = tremeu = false; if (!armada(inicio)) { chamouEm = 0; if (armadaAte > 0) { armadaAte = 0; Ouvindo.mostra(c, Ouvindo.NAO, "Não ouvi"); } } final int eu = voltas;
        try {
            if (sr == null) { if (!Store.prefs(c).contains(PREF_G)) Store.prefs(c).edit().putLong(PREF_G, inicio + GOOGLE_MS).apply(); /* primeira vez na 5.282: já começa no do Google, o do celular estava morto hoje */ google = usaGoogle(Store.prefs(c).getLong(PREF_G, 0), inicio) || google && !SpeechRecognizer.isOnDeviceRecognitionAvailable(c); local = !google && Build.VERSION.SDK_INT >= 31 && SpeechRecognizer.isOnDeviceRecognitionAvailable(c); if (!local) google = true; sr = local ? SpeechRecognizer.createOnDeviceSpeechRecognizer(c) : SpeechRecognizer.createSpeechRecognizer(c); sr.setRecognitionListener(ouvido(c, sr, local)); }
            Intent pede = Comando.pedido(); if (cano != null) pede.putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE, cano.le).putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_CHANNEL_COUNT, 1).putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_ENCODING, android.media.AudioFormat.ENCODING_PCM_16BIT).putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_SAMPLING_RATE, Ouvido.HZ);
            ativa = true; sr.startListening(pede.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true).putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true).putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, c.getPackageName()));
            Olhos.tela().postDelayed(() -> { if (eu == voltas && ativa && !pronta && cano == null) Ouvindo.mostra(c, Ouvindo.ABRINDO, null); }, 1000);
        } catch (Throwable t) { vaiGoogle(c, true, "não abriu: " + t.getClass().getSimpleName()); estado = "erro: " + t; deNovo(c, 10_000L); }
    }
    private static RecognitionListener ouvido(final Context c, final SpeechRecognizer meu, final boolean aqui) {
        return new RecognitionListener() {
            private boolean fora() { return meu != sr || !ativa; }
            private void ouviu(Bundle b, boolean fim) {
                if (fora()) return; falhas = 0; ultimoSom = System.currentTimeMillis(); final long ag = System.currentTimeMillis(); if (cano != null && b != null && !Comando.primeira(b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)).isEmpty()) { leuTexto = canoProvado = true; semTexto = 0; } if (fim) fimDoCano(c, 0); List<String> l = vale(b == null ? null : b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION), armada(ag));
                if (!l.isEmpty()) { if (!tremeu) { tremeu = true; if (!armada(ag)) { chamadas++; chamouEm = ag; Comando.vibra(c); } } int k = Comando.entende(l); if (k != Comando.SOCORRO) Ouvindo.mostra(c, Ouvindo.FALA, Comando.primeira(l)); // cortar, religar, fase, abrir: age na hora
                    if (k != Comando.NADA && (fim || Comando.jaPode(k, l))) { fecha(); parou = 0; armadaAte = 0; Comando.desde = chamouEm; Comando.executa(c, k, l); volta(c, 200); return; }
                    if (fim) { boolean so = true; for (String x : l) if (!x.isEmpty()) so = false; if (so) { armadaAte = ag + ARMA_MS; ativa = false; parou = ag; deNovo(c, 30); if (noCano(c)) Olhos.tela().postDelayed(() -> { try { confereJa(c); } catch (Throwable ignored) { } }, ARMA_MS + 100); return; } fecha(); parou = 0; armadaAte = 0; { Comando.desde = chamouEm; Comando.executa(c, Comando.NADA, l); volta(c, 200); } return; } }
                if (fim) { falhas = 0; ativa = false; parou = System.currentTimeMillis(); deNovo(c, 30); }
            }
            @Override public void onReadyForSpeech(Bundle p) { if (fora()) return; pronta = true; long now = System.currentTimeMillis(); ultimoSom = now; if (cano == null) estado = "escutando " + (aqui ? "(dentro do celular)" : "(pelo Google)"); if (parou > 0) { long s = now - parou; surdoSoma += s; surdoVezes++; surdoPior = Math.max(surdoPior, s); } if (armada(now)) Ouvindo.mostra(c, Ouvindo.FALA, null); else Ouvindo.mostra(c, Ouvindo.ESCUTANDO, null); }
            @Override public void onPartialResults(Bundle b) { ouviu(b, false); }
            @Override public void onResults(Bundle b) { if (aqui) provado = true; ouviu(b, true); }
            @Override public void onError(int e) { if (fora()) return; if (e >= 0 && e < ERROS.length) ERROS[e]++; ativa = false; parou = System.currentTimeMillis(); fimDoCano(c, e);
                if (tremeu && (e == SpeechRecognizer.ERROR_NO_MATCH || e == SpeechRecognizer.ERROR_SPEECH_TIMEOUT)) { if (armadaAte == 0) armadaAte = parou + ARMA_MS; } // ouviu "comando" e o resto não: segue ouvindo
                if (armadaAte > 0 && !armada(parou) && !noCano(c)) { armadaAte = 0; Ouvindo.mostra(c, Ouvindo.NAO, "Não ouvi"); }
                if (e == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) { fecha(); Ouvindo.esconde(); estado = "o Android não deixou usar o microfone"; proxima = System.currentTimeMillis() + 60_000L; return; }
                boolean normal = e == SpeechRecognizer.ERROR_NO_MATCH || e == SpeechRecognizer.ERROR_SPEECH_TIMEOUT; if (normal) { falhas = 0; deNovo(c, 30); return; } falhas++; fecha();
                if (aqui && (e == 12 || e == 13 || e == 14) || troca(google, falhas, e) && !(google && (e == SpeechRecognizer.ERROR_NETWORK || e == SpeechRecognizer.ERROR_NETWORK_TIMEOUT))) vaiGoogle(c, aqui, "não serve agora (erro " + e + ")");
                estado = "erro " + e + ", tentando de novo"; if (!noCano(c)) Ouvindo.mostra(c, Ouvindo.ABRINDO, null); deNovo(c, falhas > 5 ? 20_000L : falhas <= 3 && (e == SpeechRecognizer.ERROR_RECOGNIZER_BUSY || e == SpeechRecognizer.ERROR_CLIENT || e == 11) ? 250 * falhas : espera(e)); }
            @Override public void onRmsChanged(float v) { if (fora()) return; sons++; ultimoSom = System.currentTimeMillis(); if (v > somMax) somMax = v; } @Override public void onBeginningOfSpeech() { } @Override public void onBufferReceived(byte[] b) { } @Override public void onEndOfSpeech() { } @Override public void onEvent(int t, Bundle b) { }
        };
    }
    /** Pede o português para usar dentro do celular da próxima vez. */
    private static void baixa(Context c) { if (baixou || Build.VERSION.SDK_INT < 33) return; baixou = true; try { SpeechRecognizer s = SpeechRecognizer.createOnDeviceSpeechRecognizer(c); s.triggerModelDownload(Comando.pedido()); s.destroy(); } catch (Throwable ignored) { } }
    static org.json.JSONObject diag(Context c) throws org.json.JSONException { return new org.json.JSONObject().put("ligada", ligada(c)).put("estado", estado).put("quieta", noCano(c)).put("microfone_quieto", Ouvido.diag()).put("vezes_que_abriu", voltas).put("ouviu_comando", chamadas).put("parou_calada", mortes).put("som_mais_alto", somMax).put("pelo_google", google).put("sem_ouvir_ms_medio", surdoVezes == 0 ? -1 : surdoSoma / surdoVezes).put("sem_ouvir_ms_pior", surdoPior).put("erros", erros()).put("aplicativos_que_abre", Apps.quantos()).put("contatos_na_memoria", Zap.naAgenda()).put("altura_da_voz", Voz.parte(c)).put("voz_comecou_em_ms", Voz.atraso).put("gravar_historico_ms", Grava.demorou()); }
    private static String erros() { StringBuilder b = new StringBuilder(); for (int i = 0; i < ERROS.length; i++) if (ERROS[i] > 0) b.append(b.length() == 0 ? "" : ", ").append(i).append("=").append(ERROS[i]); return b.toString(); }
}
