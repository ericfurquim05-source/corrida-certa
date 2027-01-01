package br.com.corridacerta;

import android.content.Context;
import android.hardware.camera2.CameraCaptureSession;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.media.MediaRecorder;
import android.os.Handler;
import android.util.Range;
import android.util.Size;
import java.io.File;
import java.util.Collections;

/** 5.277 (Eric, 31/12 08:35: "tem que gravar a câmera frontal; se for ficar muito pesado, não faz"): vídeo pequeno e leve (até 640x480, 15 quadros) junto com a gravação da corrida.
 *  Grava em pedaços de uns 8 minutos: se o celular desligar, perde só o último. Celular quente, bateria baixa ou app travando: o vídeo para e o áudio continua. A câmera é sempre de quem está na frente (selfie da 99 ou do Uber). */
public final class Filme {
    private Filme() { }
    public static final String PREF = "gravar_video_5277"; static final long PEDACO = 36L << 20, DIAS3 = 3 * 86_400_000L, TETO_TOTAL = 4096L << 20, MIN_LIVRE = 1500L << 20; static final int BITS = 520_000;
    private static CameraDevice cam; private static CameraCaptureSession ses; private static MediaRecorder rec; private static android.view.Surface sup; private static File base, atual; private static int parte, falhas, travadasNoInicio; private static long tentaEm, comecou; private static volatile boolean quer, guarda; private static volatile String estado = "parado";
    private static Handler h() { return Olhos.linha("filme"); }
    static boolean ligado(Context c) { return Store.prefs(c).getBoolean(PREF, false); } static boolean permitido(Context c) { return c.checkSelfPermission("android.permission.CAMERA") == android.content.pm.PackageManager.PERMISSION_GRANTED; } static boolean gravando() { return rec != null; }
    /** 5.281 (Eric, 31/12 14:02: "não tá gravando vídeo"): ele permitiu a câmera, mas o app não ligava o vídeo sozinho depois. Uma vez só. */
    static void migra(Context c) { try { android.content.SharedPreferences p = Store.prefs(c); if (p.contains(PREF) || !permitido(c) || !Gravador.ligado(c)) return; p.edit().putBoolean(PREF, true).apply(); Trail.log(c.getFilesDir(), "gravação", "vídeo ligado: a câmera já estava permitida"); } catch (Throwable ignored) { } }
    /** Pura: motivo para não filmar agora, ou null. calor: 0 normal, 1 leve, 2 moderado, 3 forte... */
    public static String pesado(int calor, int bateria, boolean carregando, int travadas, long livre) { return calor >= 3 ? "celular quente" : bateria >= 0 && bateria < 15 && !carregando ? "bateria baixa" : travadas >= 3 ? "o celular estava travando" : livre < MIN_LIVRE ? "celular sem espaço" : null; }
    /** Pura: o tamanho mais perto de 640x480 sem passar de 720p. Área menor que 320x240 não serve. */
    public static int melhor(int[][] t) { int m = -1; long mn = Long.MAX_VALUE; for (int i = 0; t != null && i < t.length; i++) { long a = (long) t[i][0] * t[i][1]; if (a < 76_800 || a > 921_600) continue; long d = Math.abs(a - 307_200) * 10 + (t[i][0] * 3 == t[i][1] * 4 ? 0 : 1); if (d < mn) { mn = d; m = i; } } return m; }
    /** Pura: de pé ou deitado no suporte. */ public static int giro(int sensor, int tela) { return ((sensor + tela) % 360 + 360) % 360; }

    static void comeca(final Context c, final File audio, final boolean forcado) { if (!(forcado || ligado(c)) || !permitido(c)) return; quer = true; guarda = false; h().post(() -> { String n = audio.getName(); base = new File(audio.getParentFile(), n.substring(0, n.length() - 4)); parte = 0; falhas = 0; tentaEm = 0; travadasNoInicio = Vigia.travadas; abre(c); }); }
    static void para(final Context c, final boolean guardar) { if (!quer) return; quer = false; guarda = guardar; h().post(() -> { fecha(); estado = "parado"; if (guarda && base != null) { File[] l = base.getParentFile().listFiles(); if (l != null) for (File f : l) if (f.getName().startsWith(base.getName()) && f.getName().endsWith(".mp4")) f.renameTo(new File(f.getParentFile(), Gravador.GUARDADA + f.getName())); } }); }
    /** Chamado pela gravação do áudio (3 a 8 s). */
    static void vigia(final Context c) { if (!quer) return; h().post(() -> { if (!quer) return; String p = porque(c); if (p != null) { if (rec != null) { Trail.log(c.getFilesDir(), "gravação", "vídeo parou: " + p + " (o áudio continua)"); fecha(); } estado = "parado: " + p; if (p.contains("travando")) quer = false; else tentaEm = System.currentTimeMillis() + 180_000L; return; }
        if (rec == null && System.currentTimeMillis() > tentaEm && falhas < 2) abre(c); }); }
    private static String porque(Context c) { int calor = 0, bat = -1; boolean car = false; try { android.os.PowerManager m = (android.os.PowerManager) c.getSystemService(Context.POWER_SERVICE); if (android.os.Build.VERSION.SDK_INT >= 29) calor = m.getCurrentThermalStatus(); android.os.BatteryManager b = (android.os.BatteryManager) c.getSystemService(Context.BATTERY_SERVICE); bat = b.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY); car = b.isCharging(); } catch (Throwable ignored) { } return pesado(calor, bat, car, Vigia.travadas - travadasNoInicio, c.getFilesDir().getUsableSpace()); }
    private static void fecha() { MediaRecorder r = rec; rec = null; boolean curto = System.currentTimeMillis() - comecou < 3000; if (r != null) { try { r.stop(); } catch (Throwable t) { if (atual != null) atual.delete(); } } try { if (ses != null) ses.close(); } catch (Throwable ignored) { } ses = null; try { if (cam != null) cam.close(); } catch (Throwable ignored) { } cam = null; if (r != null) try { r.release(); } catch (Throwable ignored) { } if (sup != null) try { sup.release(); } catch (Throwable ignored) { } sup = null; if (curto && atual != null && atual.length() < 20_000) atual.delete(); }
    private static void falhou(Context c, String m) { fecha(); falhas++; tentaEm = System.currentTimeMillis() + 60_000L; estado = "sem câmera: " + m; Trail.log(c.getFilesDir(), "gravação", "vídeo: " + m + (falhas >= 2 ? " (desisti nesta corrida, para não ficar tentando)" : " (tento mais uma vez em 1 min)")); }
    private static void abre(final Context c) {
        if (!quer || rec != null || cam != null) return; String p = porque(c); if (p != null) { estado = "não começou: " + p; tentaEm = System.currentTimeMillis() + 180_000L; return; }
        try { final CameraManager m = (CameraManager) c.getSystemService(Context.CAMERA_SERVICE); String id = null; CameraCharacteristics k = null; for (String x : m.getCameraIdList()) { CameraCharacteristics y = m.getCameraCharacteristics(x); Integer l = y.get(CameraCharacteristics.LENS_FACING); if (l != null && l == CameraCharacteristics.LENS_FACING_FRONT) { id = x; k = y; break; } } if (id == null) { falhas = 9; estado = "sem câmera da frente"; return; }
            final CameraCharacteristics ch = k; tentaEm = System.currentTimeMillis() + 30_000L; m.openCamera(id, new CameraDevice.StateCallback() {
                @Override public void onOpened(CameraDevice d) { if (!quer) { d.close(); return; } cam = d; try { grava(c, d, ch); } catch (Throwable t) { falhou(c, String.valueOf(t)); } }
                @Override public void onDisconnected(CameraDevice d) { cam = d; falhou(c, "outro app pegou a câmera"); }
                @Override public void onError(CameraDevice d, int e) { cam = d; falhou(c, "erro " + e + " da câmera"); }
            }, h());
        } catch (Throwable t) { falhou(c, String.valueOf(t)); }
    }
    private static File proximo() { return new File(base.getParentFile(), base.getName() + "_v" + (++parte) + ".mp4"); }
    private static void grava(final Context c, final CameraDevice d, CameraCharacteristics k) throws Exception {
        StreamConfigurationMap map = k.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP); Size[] s = map.getOutputSizes(MediaRecorder.class); int[][] t = new int[s.length][]; for (int i = 0; i < s.length; i++) t[i] = new int[]{s[i].getWidth(), s[i].getHeight()}; int b = melhor(t); if (b < 0) throw new IllegalStateException("sem tamanho de vídeo");
        Range<Integer> fps = null; Range<Integer>[] rs = k.get(CameraCharacteristics.CONTROL_AE_AVAILABLE_TARGET_FPS_RANGES); if (rs != null) for (Range<Integer> r : rs) if (r.getUpper() >= 15 && (fps == null || r.getUpper() < fps.getUpper() || r.getUpper().equals(fps.getUpper()) && r.getLower() < fps.getLower())) fps = r;
        int tela = 0; try { tela = ((android.hardware.display.DisplayManager) c.getSystemService(Context.DISPLAY_SERVICE)).getDisplay(0).getRotation() * 90; } catch (Throwable ignored) { } Integer so = k.get(CameraCharacteristics.SENSOR_ORIENTATION);
        final MediaRecorder r = android.os.Build.VERSION.SDK_INT >= 31 ? new MediaRecorder(c) : new MediaRecorder(); rec = r; r.setAudioSource(MediaRecorder.AudioSource.VOICE_RECOGNITION); r.setVideoSource(MediaRecorder.VideoSource.SURFACE); r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4); r.setVideoEncoder(MediaRecorder.VideoEncoder.H264); r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC); r.setAudioChannels(1); r.setAudioSamplingRate(44100); r.setAudioEncodingBitRate(48000); r.setVideoSize(t[b][0], t[b][1]); r.setVideoFrameRate(15); r.setVideoEncodingBitRate(BITS); r.setOrientationHint(giro(so == null ? 270 : so, tela)); r.setMaxFileSize(PEDACO); atual = proximo(); r.setOutputFile(atual);
        r.setOnInfoListener((x, o, e) -> h().post(() -> { if (rec != x) return; try { if (o == 802 /* perto do tamanho */) x.setNextOutputFile(proximo()); else if (o == 801 /* chegou no tamanho sem o próximo */) { fecha(); abre(c); } } catch (Throwable z) { falhou(c, "troca de arquivo: " + z); } })); r.setOnErrorListener((x, o, e) -> h().post(() -> { if (rec == x) falhou(c, "erro " + o + " na gravação"); }));
        r.prepare(); sup = r.getSurface(); final CaptureRequest.Builder q = d.createCaptureRequest(CameraDevice.TEMPLATE_RECORD); q.addTarget(sup); if (fps != null) q.set(CaptureRequest.CONTROL_AE_TARGET_FPS_RANGE, fps); q.set(CaptureRequest.CONTROL_VIDEO_STABILIZATION_MODE, CaptureRequest.CONTROL_VIDEO_STABILIZATION_MODE_OFF);
        d.createCaptureSession(Collections.singletonList(sup), new CameraCaptureSession.StateCallback() {
            @Override public void onConfigured(CameraCaptureSession x) { if (rec != r || !quer) { x.close(); fecha(); return; } ses = x; try { x.setRepeatingRequest(q.build(), null, h()); r.start(); comecou = System.currentTimeMillis(); estado = "filmando"; Trail.log(c.getFilesDir(), "gravação", "vídeo da frente começou"); } catch (Throwable z) { falhou(c, String.valueOf(z)); } }
            @Override public void onConfigureFailed(CameraCaptureSession x) { falhou(c, "a câmera não aceitou"); }
        }, h());
    }
    /** Vídeo ocupa muito: 3 dias, e no máximo 4 GB (some o mais velho). Os guardados ficam. */
    static void limpa(Context c) { File[] l = Gravador.pasta(c).listFiles(); if (l == null) return; java.util.Arrays.sort(l, (a, b) -> Long.compare(b.lastModified(), a.lastModified())); long soma = 0, now = System.currentTimeMillis(); for (File f : l) { if (!f.getName().endsWith(".mp4") || f.getName().startsWith(Gravador.GUARDADA)) continue; soma += f.length(); if (soma > TETO_TOTAL || now - f.lastModified() > DIAS3) f.delete(); } }
    static String estado() { return estado; }
}
