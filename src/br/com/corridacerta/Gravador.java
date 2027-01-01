package br.com.corridacerta;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.media.MediaRecorder;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** 5.277 (Eric, 31/12 08:13: "gravar áudio quando começa uma corrida; pode ajudar se tem algo ruim"): grava o som do carro do aceite até o fim da corrida.
 *  Desligado até ele ligar. Fica só no celular, some sozinho em 7 dias (menos o que ele guardar). 5.282: na corrida o "comando" tem preferência; no socorro, a gravação. */
public final class Gravador {
    private Gravador() { }
    public static final String PREF = "gravar_corrida_5277", CH = "gravando", GUARDADA = "GUARDADA_"; static final int NOTA = 7742; static final long DEPOIS_MS = 120_000L, SOLTA_MS = 30 * 60_000L, MANUAL_MS = 2 * 3600_000L, DIAS7 = 7 * 86_400_000L, MIN_LIVRE = 500L << 20, MIN_MS = 45_000L;
    private static MediaRecorder rec; private static File arq; private static long desde, viuEm, corridaDe; private static boolean manual; private static String app = ""; private static int mudas; private static volatile boolean calaEscuta, gravando; /** 5.280 (Eric, 31/12 10:28: "só tem que gravar quando estiver em corrida"): pediu fora de corrida, vale para a próxima. */ private static volatile boolean proxima, proximaVideo, pedida;
    /** Pura: grava agora? */ public static boolean grava(boolean corrida, boolean ligado, boolean proxima) { return corrida && (ligado || proxima); }
    /** "comando, gravar": 1 = gravando, 2 = começa na próxima corrida, 0 = não deu. */ static int pede(Context c, boolean video) { if (video && !Filme.permitido(c) || !Comando.permitido(c)) return 0; if (Bloqueio.emCorrida()) { boolean ok = video ? video(c) : comeca(c, "comando"); return ok ? 1 : 0; } proxima = true; proximaVideo = video; return 2; } private static volatile String estado = "parado";
    static boolean ligado(Context c) { return Store.prefs(c).getBoolean(PREF, false); } static boolean gravando() { return gravando; } /** A escuta do "comando" tem que ficar quieta? */ static boolean calaEscuta() { return gravando && calaEscuta; }
    static File pasta(Context c) { File f = new File(c.getNoBackupFilesDir(), "corridas"); /* fora da cópia automática do Google: fica só no celular */ f.mkdirs(); return f; }
    /** Pura: já pode parar? "Religar a internet" no meio solta a trava e o app deixa de ver a corrida: aí segue gravando mais 30 min, ou até a próxima. */
    public static boolean acabou(boolean corrida, boolean manual, boolean soltouNoMeio, long semVerMs, long totalMs) { return manual ? totalMs > MANUAL_MS : !corrida && semVerMs > (soltouNoMeio ? SOLTA_MS : DEPOIS_MS); }
    /** Pura: outra corrida começou: arquivo novo. */
    public static boolean outra(long antes, long agora) { return antes > 0 && agora > 0 && Math.abs(agora - antes) > 90_000L; }
    /** Pura: apaga? */
    public static boolean vence(String nome, long idadeMs) { return !nome.startsWith(GUARDADA) && idadeMs > DIAS7; }

    /** Chamado a cada conferida da corrida (3 a 8 s). */
    static synchronized void confere(Context c, boolean corrida, long de, String qual) {
        long now = System.currentTimeMillis(); if (rec == null) { if (grava(corrida, ligado(c), proxima)) { boolean pv = proximaVideo, pr = proxima; proxima = proximaVideo = false; if (pv) video(c); else comeca(c, qual); if (pr) pedida = true; corridaDe = de; } return; }
        if (corrida) { viuEm = now; Filme.vigia(c); if (!manual && outra(corridaDe, de)) { termina(c, "outra corrida"); if (ligado(c)) comeca(c, qual); } corridaDe = de; if (rec == null) return; }
        if (acabou(corrida, manual, Busy.releasedAt() > desde, now - viuEm, now - desde)) { termina(c, "acabou a corrida"); return; } if (!corrida) Filme.vigia(c); vigia(c, now);
    }
    /** 5.282 (Eric, 31/12 15:02: o "comando" não funcionava na corrida). Pura: a gravação cala a escuta? Só no socorro. Nas corridas de 31/12 a escuta parou e a gravação seguiu muda: parava o comando à toa. */
    public static boolean calaPara(boolean socorro, int mudas) { return socorro && mudas >= 2; }
    private static void vigia(Context c, long now) {
        try { if (now - desde < 3000) return; int amp = rec.getMaxAmplitude(); boolean cala = false; try { android.media.AudioRecordingConfiguration k = android.os.Build.VERSION.SDK_INT >= 29 ? rec.getActiveRecordingConfiguration() : null; cala = k != null && k.isClientSilenced(); } catch (Throwable ignored) { }
            if (!cala && amp > 0) { if (mudas >= 5) nota(c, "Gravando o áudio da corrida (" + app + ")"); mudas = 0; estado = "gravando"; return; } if (Comando.ocupado() || AudioZap.gravando()) return; mudas++; // ouvindo um comando dele: uns segundos sem som é normal
            if (calaPara(manual, mudas) && !calaEscuta && Escuta.ligada(c)) { calaEscuta = true; Escuta.pausa(); Trail.log(c.getFilesDir(), "gravação", "a escuta do comando estava deixando a gravação muda: escuta parada até o fim do socorro"); }
            if (mudas == 5) { estado = "SEM SOM: o Android não está entregando o microfone"; if (++semSom == 1) Trail.log(c.getFilesDir(), "gravação", estado + " • microfones abertos: " + quem(c)); /* 5.281: uma vez por corrida, não a cada minuto */ nota(c, "Atenção: a gravação está sem som"); } } catch (Throwable t) { estado = "erro: " + t; }
    }
    private static int semSom; /** Quais usos do microfone estão abertos agora (o Android não diz de qual app). */
    static String quem(Context c) { StringBuilder b = new StringBuilder(); try { for (android.media.AudioRecordingConfiguration k : ((android.media.AudioManager) c.getSystemService(Context.AUDIO_SERVICE)).getActiveRecordingConfigurations()) b.append("fonte ").append(k.getClientAudioSource()).append(k.isClientSilenced() ? " muda" : " com som").append("; "); } catch (Throwable t) { b.append(t.getClass().getSimpleName()); } return b.toString(); }
    /** qual: "99", "Rota", "Uber", "comando" ou "socorro" (o socorro grava também fora de corrida, até 2 h). */
    static synchronized boolean comeca(Context ctx, String qual) {
        final Context c = CopilotService.instance != null ? CopilotService.instance : ctx; boolean m = "socorro".equals(qual); /* só o socorro grava fora de corrida */ if (rec != null) { if ("comando".equals(qual)) pedida = true; if (m) manual = true; if ("socorro".equals(qual)) app = qual; /* o que já estava gravando fica guardado */ return true; }
        if (!Comando.permitido(c)) { estado = "falta a permissão do microfone"; return false; } limpa(c); if (c.getFilesDir().getUsableSpace() < MIN_LIVRE) { estado = "celular sem espaço"; Trail.log(c.getFilesDir(), "gravação", estado); return false; }
        try { arq = new File(pasta(c), new java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.ROOT).format(new java.util.Date()) + "_" + qual + ".aac"); MediaRecorder r = android.os.Build.VERSION.SDK_INT >= 31 ? new MediaRecorder(c) : new MediaRecorder();
            r.setAudioSource(MediaRecorder.AudioSource.VOICE_RECOGNITION); /* 5.285: era MIC e ficava muda quando outro app abria o microfone privado (01/01: "fonte 1 muda, fonte 6 com som"); esta é a que o Android libera para acessibilidade */ r.setOutputFormat(MediaRecorder.OutputFormat.AAC_ADTS); /* abre mesmo se o celular desligar no meio */ r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC); r.setAudioChannels(1); r.setAudioSamplingRate(44100); r.setAudioEncodingBitRate(64000); r.setOutputFile(arq); r.prepare(); r.start();
            rec = r; desde = viuEm = System.currentTimeMillis(); corridaDe = 0; manual = m; pedida = "comando".equals(qual); app = qual; mudas = semSom = 0; Filme.migra(c); calaEscuta = false; gravando = true; estado = "gravando"; nota(c, "Gravando o áudio" + (m ? "" : " da corrida (" + qual + ")")); Trail.log(c.getFilesDir(), "gravação", "começou (" + qual + ")"); Filme.comeca(c, arq, false); return true;
        } catch (Throwable t) { estado = "não começou: " + t; Trail.log(c.getFilesDir(), "gravação", estado); rec = null; gravando = false; if (arq != null) arq.delete(); return false; }
    }
    static synchronized boolean termina(Context c, String porque) {
        MediaRecorder r = rec; rec = null; gravando = false; calaEscuta = false; if (r == null) { boolean p = proxima; proxima = proximaVideo = false; return p; } Filme.para(c, "socorro".equals(app)); long d = System.currentTimeMillis() - desde; boolean ok = true; try { r.stop(); } catch (Throwable t) { ok = false; } try { r.release(); } catch (Throwable ignored) { }
        if (!manual && !pedida && d < MIN_MS || !ok && arq.length() < 4096) arq.delete(); else if ("socorro".equals(app)) arq.renameTo(new File(arq.getParentFile(), GUARDADA + arq.getName())); estado = "parado"; Trail.log(c.getFilesDir(), "gravação", "terminou: " + d / 60000 + " min (" + porque + ")"); try { ((NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(NOTA); } catch (Throwable ignored) { } return true;
    }
    static void limpa(Context c) { File[] l = pasta(c).listFiles(); if (l != null) for (File f : l) if (!f.equals(arq) && vence(f.getName(), System.currentTimeMillis() - f.lastModified())) f.delete(); Filme.limpa(c); }
    /** "comando gravar vídeo": filma mesmo com o vídeo desligado nos Ajustes. */ static synchronized boolean video(Context c) { if (!Filme.permitido(c) || !comeca(c, "comando")) return false; if (!Filme.gravando() && !Filme.ligado(c)) Filme.comeca(CopilotService.instance != null ? CopilotService.instance : c, arq, true); return true; }
    static List<File> lista(Context c) { File[] l = pasta(c).listFiles(); ArrayList<File> r = new ArrayList<>(); if (l != null) for (File f : l) if (!gravando || !f.getName().startsWith(arq.getName().replace(".aac", ""))) r.add(f); r.sort((a, b) -> Long.compare(b.lastModified(), a.lastModified())); return r; }
    /** Pura: "2026-12-31_08-12-05_99.aac" → "31/12 08:12 • 99". */
    public static String titulo(String n) { boolean g = n.startsWith(GUARDADA); String x = g ? n.substring(GUARDADA.length()) : n; java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d{4})-(\\d\\d)-(\\d\\d)_(\\d\\d)-(\\d\\d)-\\d\\d_([A-Za-z0-9]+?)(?:_v(\\d+))?\\.(?:aac|mp4)").matcher(x); return (g ? "🔒 " : "") + (m.matches() ? m.group(3) + "/" + m.group(2) + " " + m.group(4) + ":" + m.group(5) + " • " + m.group(6) + (m.group(7) == null ? " • áudio" : " • vídeo " + m.group(7)) : x); }
    /** Pura: minutos, pelo tamanho. */ public static long minutos(String nome, long bytes) { return Math.max(1, bytes / (nome.endsWith(".mp4") ? 4_260_000L : 480_000L)); }
    private static void nota(Context c, String t) { try { NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE); if (nm.getNotificationChannel(CH) == null) { NotificationChannel ch = new NotificationChannel(CH, "Gravação da corrida", NotificationManager.IMPORTANCE_LOW); nm.createNotificationChannel(ch); } nm.notify(NOTA, new Notification.Builder(c, CH).setSmallIcon(android.R.drawable.ic_btn_speak_now).setContentTitle(t).setContentText("Fica só neste celular").setOngoing(true).build()); } catch (Throwable ignored) { } }
    static org.json.JSONObject diag(Context c) throws org.json.JSONException { long b = 0; List<File> l = lista(c); for (File f : l) b += f.length(); return new org.json.JSONObject().put("ligado", ligado(c)).put("estado", estado).put("escuta_parada_por_ela", calaEscuta()).put("vezes_sem_som", semSom).put("camera_permitida", Filme.permitido(c)).put("video", Filme.ligado(c)).put("video_estado", Filme.estado()).put("arquivos", l.size()).put("mb", b >> 20); }
}
