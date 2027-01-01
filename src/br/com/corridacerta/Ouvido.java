package br.com.corridacerta;

import android.content.Context;
import android.media.AudioFormat;
import android.media.AudioRecord;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;
import org.vosk.Model;
import org.vosk.Recognizer;

/** 5.283 (Eric, 31/12 15:47: "como que o Google escuta o OK Google e só funciona quando eu falo? É só ligar quando tem um comando"): detector próprio da palavra "comando".
 *  O microfone abre uma vez e fica aberto; quem reconhece é um modelo pequeno que roda dentro do app, sem internet e sem chamar o Google (era ele abrindo e fechando que fazia o barulhinho).
 *  O som passa pela memória e some: nada é gravado, nada sai do celular. */
public final class Ouvido {
    private Ouvido() { }
    static final int HZ = 16000, QUADRO = 1600 /* 100 ms */, ANTES = 15; static final long CALA_MS = 1200, SO_MS = 700, ARMA_MS = 6000 /* depois do "comando" sozinho ele respira antes da ordem: espera aqui mesmo, sem chamar o Google */, TETO_MS = 12_000;
    /** Pura: tem voz agora? O barulho do carro é o chão; precisa passar dele em 2 dos últimos 3 pedacinhos. */
    public static final class Nivel {
        private final int[] h = new int[60]; private int n; private boolean a, b; public Nivel() { } /** Começa sabendo o barulho de antes. */ public Nivel(int[] antes) { if (antes != null && antes.length == 60) { System.arraycopy(antes, 0, h, 0, 60); n = 60; } } int[] copia() { return n < 60 ? null : h.clone(); } int chao() { int k = Math.min(n, h.length); if (k == 0) return 0; int[] o = Arrays.copyOf(h, k); Arrays.sort(o); return o[k / 5]; }
        public boolean passo(int rms) { h[n++ % h.length] = rms; int k = Math.min(n, h.length); int[] o = Arrays.copyOf(h, k); Arrays.sort(o); int chao = o[k / 5]; boolean v = n > 5 && rms > Math.max(chao * 3 / 2, chao + 120), r = v && (a || b) || a && b; b = a; a = v; return r; }
    }
    public static int rms(short[] q, int n) { double s = 0; for (int i = 0; i < n; i++) s += (double) q[i] * q[i]; return n == 0 ? 0 : (int) Math.sqrt(s / n); }

    /** As frases que ele resolve sozinho, na hora. O resto ("mandar mensagem...", "abrir...") ele só chama e o reconhecimento completo ouve. */
    public static final String[] FRASES = {"fase um", "fase dois", "fase três", "cortar internet", "cortar a internet", "desligar a internet", "religar internet", "religar a internet", "ligar a internet", "quanto fiz hoje", "ler mensagens", "ler mensagem", "gravar", "parar de gravar",
            "ligar noventa e nove", "desligar noventa e nove", "ligar rota", "desligar rota", "ligar a rota", "desligar a rota",
            "aceitar corrida", "aceitar a corrida", "recusar corrida", "recusar a corrida", "pode aceitar", "pode recusar", "aceitar noventa e nove", "recusar noventa e nove", "aceitar rota", "recusar rota", "recusar uber" /* 5.288 */};
    /** Só chamam: "socorro" sozinho disparava com conversa parecida no teste. */ static final String[] CHAMAM = {"socorro", "mandar mensagem", "enviar mensagem", "mandar áudio", "abrir", "ir para", "responder", "escrever"};
    /** CHAMA: ordem livre, abre o reconhecimento completo; vem com o que ouviu ("?mandar mensagem"), para não esquecer do que se trata. ARMOU: só "comando", espera a ordem. NAO: "comando" e uma conversa qualquer. */ public static final String CHAMA = "?", ARMOU = "!", NAO = "x";
    private static final java.util.regex.Pattern LIVRE = java.util.regex.Pattern.compile("\\b(?:socorro|aceitar|recusar|manda|mandar|enviar|mensagem|mensagens|abrir|ir|para|pra|parar|rua|responder|escrever|gravar|ligar|desligar|cortar|religar|fase|internet)\\b");
    /** Pura: a lista de palavras para o modelo. As outras palavras da língua entram para "comendo" e "recomendo" não virarem "comando". */
    public static String gramatica(String outras) { JSONArray a = new JSONArray(); for (int i = 0; i < 3; i++) { a.put("comando"); for (String f : FRASES) a.put("comando " + f); for (String f : CHAMAM) a.put("comando " + f); } for (String f : FRASES) a.put(f); for (String p : outras.trim().split("\\s+")) a.put(p); a.put("[unk]"); return a.toString(); }
    /** Pura: o que fazer com o que ouviu? null = nada. "comando" tem que ser a primeira palavra, a não ser que ele já tenha chamado (armado). */
    public static String decide(List<String> p, List<Double> c, boolean armado) {
        int de = 0; if (!p.isEmpty() && "comando".equals(p.get(0)) && c.get(0) >= 0.55) de = 1; else if (!armado) return null; else while (de < p.size() && "[unk]".equals(p.get(de))) de++;
        double chamou = de == 1 && "comando".equals(p.get(0)) ? c.get(0) : 1; if (de >= p.size()) return de == 1 && "comando".equals(p.get(0)) && chamou >= 0.55 ? ARMOU : null;
        String r = String.join(" ", p.subList(de, p.size())); boolean tem = false; for (String f : FRASES) if (f.replace(" a ", " ").equals(r.replace(" a ", " "))) tem = true; if (!tem) return chamou < 0.9 ? null : LIVRE.matcher(r).find() ? CHAMA + r : NAO;
        double pede = r.contains("ligar") && !r.contains("internet") ? 0.92 : r.contains("aceitar") ? 0.85 : 0.7; for (int i = de; i < p.size(); i++) if (!"a".equals(p.get(i)) && !"e".equals(p.get(i)) && c.get(i) < pede) return CHAMA; return r;
    }

    /** O motor, sem nada de Android: entra som, sai decisão. É este mesmo código que o teste com voz e barulho roda (tools/voz). */
    public static final class Motor {
        private final Recognizer r; private final Nivel n = new Nivel(); private final ArrayDeque<short[]> antes = new ArrayDeque<>(); private final List<String> p = new ArrayList<>(); private final List<Double> c = new ArrayList<>(); private boolean falando, longa; private int calado, total, arma; public int frases; /** Quantos pedaços tem a última fala decidida. */ public int tamanho; int[] chao() { return n.copia(); }
        private static final int SO = (int) (SO_MS / 100), CALA = (int) (CALA_MS / 100), TETO = (int) (TETO_MS / 100), ARMA = (int) (ARMA_MS / 100), LONGA = 320; /* 5.286: mensagem ditada de uma vez pode passar de 12 s */
        public Motor(Recognizer r) { this.r = r; r.setWords(true); }
        private void acaba() { falando = longa = false; p.clear(); c.clear(); } public void esquece() { antes.clear(); arma = 0; acaba(); }
        /** 100 ms de som. Volta a decisão, ou null. */
        public String passo(short[] q) throws Exception {
            boolean v = n.passo(rms(q, q.length));
            if (!falando) { antes.addLast(q); while (antes.size() > (arma > 0 ? 6 : ANTES)) antes.removeFirst(); if (!v) { if (arma > 0 && --arma == 0) return NAO; return null; } falando = true; frases++; calado = total = 0; p.clear(); c.clear(); r.reset(); for (short[] x : antes) poe(x); antes.clear(); return null; }
            total++; calado = v ? 0 : calado + 1; poe(q); if (calado != SO && calado < CALA && total < (longa ? LONGA : TETO)) return null;
            junta(r.getFinalResult()); boolean fim = calado >= CALA || total >= (longa ? LONGA : TETO); if (fim && !longa && calado < CALA && p.contains("mensagem") && ("comando".equals(p.get(0)) || arma > 0)) { longa = true; return null; } String d = decide(p, c, arma > 0);
            if (d == null) { if (fim || arma == 0) acaba(); return null; } if (!fim && (d.startsWith(CHAMA) || NAO.equals(d))) return null; // pode ter mais
            tamanho = total + ANTES + 2; acaba(); arma = ARMOU.equals(d) ? ARMA : 0; return d;
        }
        private void poe(short[] x) throws Exception { if (r.acceptWaveForm(x, x.length)) junta(r.getResult()); }
        private void junta(String j) throws Exception { JSONArray a = new JSONObject(j).optJSONArray("result"); if (a == null || a.length() == 0) return; if (!p.isEmpty() && ("comando".equals(a.getJSONObject(0).optString("word")) || arma == 0 && !"comando".equals(p.get(0)))) { p.clear(); c.clear(); } for (int i = 0; i < a.length(); i++) { p.add(a.getJSONObject(i).optString("word")); c.add(a.getJSONObject(i).optDouble("conf", 0)); } }
    }

    private static volatile int vez; private static volatile boolean ligado, surdo, pronto; private static volatile String estado = "parado", falha; private static volatile int frases, ouviu; private static volatile Model modelo; static boolean temModelo() { return modelo != null; }
    static final String PREF_ABRINDO = "ouvido_abrindo_5283", PASTA = "vosk-pt-0.3", TUDO = "ok";
    static boolean pronto() { return ligado && pronto; } static String estado() { return falha != null ? falha : estado; } static boolean falhou() { return falha != null; } static void surdo(boolean s) { surdo = s; }
    static void para() { vez++; ligado = pronto = false; }
    static synchronized void liga(final Context c) { surdo = false; if (ligado || falha != null) return; ligado = true; final int eu = ++vez; Thread t = new Thread(() -> { try { roda(c, eu); } catch (Throwable e) { estado = "erro: " + e; if (modelo == null) { falha = "não abriu neste celular: " + e; Trail.log(c.getFilesDir(), "voz", "ouvido: " + falha); } } finally { if (eu == vez) ligado = pronto = false; } }, "ouvido"); t.setDaemon(true); t.start(); }
    /** Abre o modelo uma vez. Se o app morrer 2 vezes bem nessa hora, não tenta mais: o resto do app não pode cair por causa da voz. */
    private static synchronized Model modelo(Context c) throws Exception {
        if (modelo != null) return modelo; android.content.SharedPreferences s = Store.prefs(c); long versao = Updater.current(c); int n = s.getLong(PREF_ABRINDO + "_v", 0) == versao ? s.getInt(PREF_ABRINDO, 0) : 0; if (n >= 2) throw new IllegalStateException("o app fechou 2 vezes ao abrir");
        s.edit().putInt(PREF_ABRINDO, n + 1).putLong(PREF_ABRINDO + "_v", versao).commit(); estado = "preparando"; long t = System.currentTimeMillis(); try { modelo = new Model(copia(c).getAbsolutePath()); } finally { s.edit().putInt(PREF_ABRINDO, 0).commit(); } Trail.log(c.getFilesDir(), "voz", "ouvido: detector do \"comando\" pronto em " + (System.currentTimeMillis() - t) + " ms"); return modelo;
    }
    /** O modelo vem dentro do APK; o reconhecedor precisa dele em arquivo. */
    private static File copia(Context c) throws Exception { File d = new File(c.getNoBackupFilesDir(), PASTA); if (new File(d, TUDO).exists()) return d; apaga(d); copia(c, PASTA, d); if (!new File(d, TUDO).createNewFile()) throw new java.io.IOException("sem espaço"); return d; }
    private static void copia(Context c, String de, File para) throws Exception { String[] l = c.getAssets().list(de); if (l != null && l.length > 0) { if (!para.isDirectory() && !para.mkdirs()) throw new java.io.IOException("sem espaço"); for (String x : l) copia(c, de + "/" + x, new File(para, x)); return; } try (InputStream i = c.getAssets().open(de); java.io.OutputStream o = new java.io.FileOutputStream(para)) { byte[] b = new byte[65536]; int k; while ((k = i.read(b)) > 0) o.write(b, 0, k); } }
    private static void apaga(File f) { File[] l = f.listFiles(); if (l != null) for (File x : l) apaga(x); f.delete(); }
    private static String outras(Context c) throws Exception { try (InputStream i = c.getAssets().open("ouvido_palavras.txt")) { java.io.ByteArrayOutputStream o = new java.io.ByteArrayOutputStream(); byte[] b = new byte[8192]; int k; while ((k = i.read(b)) > 0) o.write(b, 0, k); return o.toString("UTF-8"); } }

    private static void roda(final Context c, int eu) throws Exception {
        Model m = modelo(c); if (eu != vez) return; int min = AudioRecord.getMinBufferSize(HZ, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT); AudioRecord a = null; Recognizer rec = null;
        try { rec = new Recognizer(m, HZ, gramatica(outras(c))); Motor k = new Motor(rec); a = new AudioRecord(android.media.MediaRecorder.AudioSource.VOICE_RECOGNITION, HZ, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, Math.max(min, HZ * 4)); if (a.getState() != AudioRecord.STATE_INITIALIZED) { estado = "o microfone não abriu"; Thread.sleep(3000); return; }
            a.startRecording(); pronto = true; estado = "esperando a palavra"; short[] b = new short[QUADRO]; int ruins = 0, zeros = 0; ArrayDeque<short[]> roda = new ArrayDeque<>();
            while (eu == vez) {
                int q = a.read(b, 0, QUADRO); if (q <= 0) { if (++ruins > 20) { estado = "o microfone parou"; return; } Thread.sleep(50); continue; } ruins = 0; if (surdo) { k.esquece(); continue; }
                short[] x = Arrays.copyOf(b, q); zeros = rms(x, q) == 0 ? zeros + 1 : 0; if (zeros == 50) estado = "outro aplicativo está com o microfone"; else if (zeros == 0) estado = "esperando a palavra";
                roda.addLast(x); while (roda.size() > 340) roda.removeFirst(); String d = k.passo(x); frases = k.frases; if (d == null || eu != vez) continue; ouviu++; chao = k.chao(); if (d.startsWith(CHAMA)) { while (roda.size() > k.tamanho) roda.removeFirst(); int n = 0; for (short[] z : roda) n += z.length; short[] u = new short[n]; n = 0; for (short[] z : roda) { System.arraycopy(z, 0, u, n, z.length); n += z.length; } ultima = u; ultimaEm = System.currentTimeMillis(); } roda.clear(); final String f = d; Olhos.tela().post(() -> Escuta.ouviu(c, f));
            }
        } finally { if (a != null) { try { a.stop(); } catch (Throwable ignored) { } a.release(); } if (rec != null) rec.close(); }
    }
    /** 5.285: a última frase que chamou, só na memória, para o Google ler "mandar mensagem para Fulano..." de uma vez. */ private static volatile short[] ultima; private static volatile long ultimaEm;
    static Ditado.Som ultima() { short[] u = ultima; ultima = null; if (u == null || System.currentTimeMillis() - ultimaEm > 4000) return null; Ditado.Som s = new Ditado.Som(); s.pcm = u; s.voz = true; return s; }
    /** Lê uma gravação sabendo o que pode vir (nomes da agenda, "o primeiro"...). "" = não deu certeza. */
    static String le(short[] pcm, java.util.Collection<String> frases, double minimo) {
        Model m = modelo; if (m == null || pcm == null || pcm.length == 0 || frases.isEmpty()) return ""; JSONArray g = new JSONArray(); for (String f : frases) g.put(f); g.put("[unk]"); try (Recognizer r = new Recognizer(m, HZ, g.toString())) { r.setWords(true); List<String> p = new ArrayList<>(); double soma = 0; for (int i = 0; i < pcm.length; i += QUADRO) { short[] x = Arrays.copyOfRange(pcm, i, Math.min(pcm.length, i + QUADRO)); if (r.acceptWaveForm(x, x.length)) soma += poe(r.getResult(), p); } soma += poe(r.getFinalResult(), p); return p.isEmpty() || soma / p.size() < minimo ? "" : String.join(" ", p); } catch (Throwable t) { return ""; }
    }
    private static double poe(String j, List<String> p) throws Exception { double s = 0; JSONArray a = new JSONObject(j).optJSONArray("result"); if (a != null) for (int i = 0; i < a.length(); i++) { String w = a.getJSONObject(i).optString("word"); if (w.isEmpty() || w.startsWith("[")) continue; p.add(w); s += a.getJSONObject(i).optDouble("conf", 0); } return s; }
    private static volatile int[] chao; static int[] chao() { return chao; }
    /** Uma palavra ouvida, com a certeza e o tempo em segundos. */ public static final class P { public final String w; public final double c, ini, fim; public P(String w, double c, double i, double f) { this.w = w; this.c = c; ini = i; fim = f; } }
    public static final class Nome { public final String nome; public final double certeza, fim; /** Não é da lista curta: é um nome comum da agenda. */ public boolean outro; Nome(String n, double c, double f) { nome = n; certeza = c; fim = f; } }
    /** Pura: o primeiro nome da lista que vem depois de "mensagem" (ou "áudio", "para"). depois = false: pode vir em qualquer lugar. */
    public static Nome nome(List<P> l, java.util.Set<String> nomes, boolean depois) { boolean ja = !depois; double fimCoisa = -1; for (int i = 0; i < l.size(); i++) { String w = l.get(i).w; if (!ja) { ja = w.equals("mensagem") || w.equals("áudio") || w.equals("para"); if (ja) fimCoisa = l.get(i).fim; continue; } if (w.equals("mensagem") || w.equals("áudio")) { fimCoisa = l.get(i).fim; continue; } if (depois && l.get(i).ini - fimCoisa > PERTO) return null; /* "pode jantar" lá no fim da mensagem virava "João" */ for (int k = 3; k >= 1; k--) { if (i + k > l.size()) continue; StringBuilder b = new StringBuilder(); double c = 0; for (int j = i; j < i + k; j++) { b.append(j == i ? "" : " ").append(l.get(j).w); c += l.get(j).c; } if (nomes.contains(b.toString())) return new Nome(b.toString(), c / k, l.get(i + k - 1).fim); } } return null; }
    /** Pura: as frases que ele pode dizer com esses nomes. Frase inteira acerta muito mais que palavras soltas (medido: 27 de 27 contra 15 de 24). */
    public static List<String> frases(java.util.Collection<String> nomes, String coisa) { ArrayList<String> l = new ArrayList<>(); if (coisa != null) for (String v : new String[]{"mandar ", "enviar "}) { l.add(v + coisa); l.add("comando " + v + coisa + " para"); } l.add("comando"); for (String n : nomes) { if (coisa == null) l.add(n); for (String a : new String[]{"para a ", "para o ", "para "}) l.add((coisa == null ? "" : coisa + " ") + a + n); } return l; }
    /** O nome vem logo depois de "mensagem para a". */ static final double PERTO = 1.1;
    /** O nome dentro da fala. Com mensagem grudada, lê de novo só o comecinho. */
    static Nome procura(short[] pcm, java.util.Set<String> nomes, java.util.Collection<String> outros, String coisa) { return procura(modelo, pcm, nomes, outros, coisa); }
    /** outros: nomes comuns da agenda. Sem eles, "Sandra" virava "sogra". */
    public static Nome procura(Model mo, short[] pcm, java.util.Set<String> curtos, java.util.Collection<String> outros, String coisa) { java.util.LinkedHashSet<String> t = new java.util.LinkedHashSet<>(curtos); t.addAll(outros); Nome n = procura(mo, pcm, t, coisa); if (n != null) n.outro = !curtos.contains(n.nome); return n; }
    private static Nome procura(Model mo, short[] pcm, java.util.Set<String> nomes, String coisa) {
        if (mo == null || nomes.isEmpty() || pcm == null) return null; List<String> f = frases(nomes, coisa); List<P> l = palavras(mo, pcm, f); Nome m = nome(l, nomes, coisa != null); if (coisa == null || m != null && m.certeza >= 0.85) return m; double fim = -1; for (P p : l) if (p.w.equals(coisa)) { fim = p.fim; break; } if (fim < 0) return m; long t0 = System.currentTimeMillis();
        for (double d : new double[]{0.9, 1.3, 1.7}) { int k = (int) ((fim + d) * HZ); if (k >= pcm.length || System.currentTimeMillis() - t0 > 2500) break; /* 5.288: no celular dele chegou a 14 s */ Nome n = nome(palavras(mo, Arrays.copyOf(Arrays.copyOf(pcm, k), k + HZ / 2), f), nomes, true); if (n != null && (m == null || n.certeza > m.certeza)) m = n; } return m;
    }
    /** Quando ele terminou de dizer essa palavra, em segundos; -1 = não achei. */ static double fimDe(short[] pcm, String w) { double f = -1; for (P p : palavras(modelo, pcm, Arrays.asList("comando", "mandar " + w, "enviar " + w, "comando mandar " + w, "comando enviar " + w))) if (p.w.equals(w)) f = p.fim; return f; }
    private static List<P> palavras(Model m, short[] pcm, List<String> frases) { ArrayList<P> l = new ArrayList<>(); JSONArray g = new JSONArray(); for (String f : frases) g.put(f); g.put("[unk]"); try (Recognizer r = new Recognizer(m, HZ, g.toString())) { r.setWords(true); for (int i = 0; i < pcm.length; i += QUADRO) { short[] x = Arrays.copyOfRange(pcm, i, Math.min(pcm.length, i + QUADRO)); if (r.acceptWaveForm(x, x.length)) poe2(r.getResult(), l); } poe2(r.getFinalResult(), l); } catch (Throwable ignored) { } return l; }
    private static void poe2(String j, List<P> l) throws Exception { JSONArray a = new JSONObject(j).optJSONArray("result"); if (a != null) for (int i = 0; i < a.length(); i++) { JSONObject o = a.getJSONObject(i); String w = o.optString("word"); if (!w.isEmpty() && !w.startsWith("[")) l.add(new P(w, o.optDouble("conf", 0), o.optDouble("start", 0), o.optDouble("end", 0))); } }
    static JSONObject diag() throws org.json.JSONException { return new JSONObject().put("estado", estado()).put("ligado", ligado).put("pronto", pronto).put("falas", frases).put("ouviu_comando", ouviu); }
}
