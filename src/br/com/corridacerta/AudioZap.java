package br.com.corridacerta;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.media.MediaRecorder;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** 5.277 (Eric, 31/12 08:13: "comando de gravar áudio, para não precisar colocar a mão no telefone"): grava aqui, para sozinho quando ele cala, pergunta e manda pelo WhatsApp. */
public final class AudioZap {
    private AudioZap() { }
    private static volatile boolean gravando, chega; static boolean gravando() { return gravando; } /** Dois toques na bolinha: acabou de falar. */ static boolean chega() { if (!gravando) return false; chega = true; return true; }
    static final int PASSO = 100; static final long CALA_MS = 2500, NADA_MS = 8000, TETO_MS = 120_000L;
    /** Pura: volumes de 100 em 100 ms → 0 = segue, 1 = terminou de falar, -1 = não falou nada. O barulho do carro é o chão; a voz passa bem dele. */
    public static int fim(List<Integer> v) {
        long ms = v.size() * (long) PASSO; if (ms >= TETO_MS) return 1; if (v.size() < 8) return 0; ArrayList<Integer> o = new ArrayList<>(v); java.util.Collections.sort(o); int chao = Math.max(1, o.get(o.size() / 10)), corte = Math.max(chao * 11 / 5, chao + 400), ult = -1, n = 0; for (int i = 0; i < v.size(); i++) if (v.get(i) > corte) { ult = i; n++; }
        if (n >= 3) return (v.size() - 1 - ult) * (long) PASSO >= CALA_MS ? 1 : 0; return ms >= NADA_MS ? -1 : 0;
    }
    static File arquivo(Context c) { File d = new File(c.getCacheDir(), "audios"); d.mkdirs(); File[] velhos = d.listFiles(); if (velhos != null) for (File x : velhos) if (System.currentTimeMillis() - x.lastModified() > 3600_000L) x.delete(); return new File(d, "audio_" + System.currentTimeMillis() + ".ogg"); }
    static MediaRecorder gravador(Context c, File f) throws Exception { MediaRecorder r = android.os.Build.VERSION.SDK_INT >= 31 ? new MediaRecorder(c) : new MediaRecorder(); r.setAudioSource(MediaRecorder.AudioSource.VOICE_RECOGNITION); r.setOutputFormat(11 /* OGG */); r.setAudioEncoder(7 /* OPUS */); r.setAudioChannels(1); r.setAudioSamplingRate(48000); r.setAudioEncodingBitRate(32000); r.setOutputFile(f); r.prepare(); return r; }
    static void grava(final Context c, final Zap.Contato q, final String apelido) {
        gravando = true; chega = false; Escuta.pausa(); Ouvindo.esconde(); Voz.responde(c, "Pode falar");
        Olhos.linha("audio").postDelayed(() -> { File f = null; MediaRecorder r = null; int como = -1; final ArrayList<Integer> v = new ArrayList<>();
            try { long t0 = System.currentTimeMillis(); while (System.currentTimeMillis() - t0 < 5000 && (Voz.falando() || System.currentTimeMillis() - t0 < 500)) Thread.sleep(60); Thread.sleep(150);
                f = arquivo(c);
                r = gravador(c, f); r.start(); r.getMaxAmplitude();
                Comando.vibra(c); Ouvindo.mostra(c, Ouvindo.FALA, "Gravando áudio"); while (true) { Thread.sleep(PASSO); v.add(r.getMaxAmplitude()); como = chega && v.size() > 5 ? 1 : fim(v); if (como != 0) break; } r.stop();
            } catch (Throwable t) { log(c, "não gravou: " + t); como = -2; } finally { if (r != null) try { r.release(); } catch (Throwable ignored) { } gravando = false; }
            if (como != 1) { if (f != null) f.delete(); Ouvindo.mostra(c, Ouvindo.NAO, como == -2 ? "Não consegui gravar" : "Não ouvi nada"); Voz.responde(c, como == -2 ? "Não consegui gravar" : "Não ouvi nada. Não enviei"); Escuta.volta(c, 300); return; }
            final File g = f; int s = Math.max(1, (int) (v.size() / 10 - (v.size() * 100L >= TETO_MS ? 0 : 2))); log(c, "gravou " + s + " s"); final Comando.Ouviu resp = x -> { if (Comando.sim(x) <= 0) { g.delete(); Voz.responde(c, "Não enviei"); return; } Apelidos.guarda(c, apelido, q.nome); Olhos.linha("zap").post(() -> envia(c, q, g)); }; if (Zap.pergunta(Comando.pref(c, Zap.PREF_PERGUNTA), !"".equals(apelido))) Comando.confirma(c, "Áudio de " + s + (s == 1 ? " segundo" : " segundos") + " para " + q.nome + ". Mando?", resp); else Comando.janela(c, "Áudio para " + q.nome, "Áudio de " + s + " s", resp);
        }, 200);
    }
    /** O endereço certo da pessoa no WhatsApp está na agenda (número antigo pode estar sem o 9). */
    private static String jid(Context c, Zap.Contato q) { String[] z = Zap.noZap(q); if (z != null) return z[1]; String fim = q.fone.substring(Math.max(0, q.fone.length() - 8)); try (Cursor k = c.getContentResolver().query(android.provider.ContactsContract.Data.CONTENT_URI, new String[]{"data1"}, "mimetype=?", new String[]{"vnd.android.cursor.item/vnd.com.whatsapp.profile"}, null)) { while (k != null && k.moveToNext()) { String j = k.getString(0); if (j != null && j.endsWith("@s.whatsapp.net") && j.substring(0, j.indexOf('@')).endsWith(fim)) return j; } } catch (Throwable ignored) { } return q.fone + "@s.whatsapp.net"; }
    static void envia(final Context c, final Zap.Contato q, final File f) {
        final CopilotService s = CopilotService.instance; if (s == null) { Voz.responde(c, "O serviço está desligado"); return; } final String p = c.getPackageManager().getLaunchIntentForPackage(Zap.ZAP) != null ? Zap.ZAP : Zap.W4B, antes = Zap.veio(Olhos.ativo(s));
        try { android.net.Uri u = androidx.core.content.FileProvider.getUriForFile(c, "br.com.corridacerta.rota77.financefiles", f); c.startActivity(new Intent(Intent.ACTION_SEND).setType("audio/ogg").putExtra(Intent.EXTRA_STREAM, u).putExtra("jid", jid(c, q)).setPackage(p).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_CLEAR_TOP)); } catch (Throwable t) { log(c, "não abriu o WhatsApp: " + t.getClass().getSimpleName()); Voz.responde(c, "Não consegui abrir o WhatsApp"); return; }
        procura(c, s, antes, q.nome, System.currentTimeMillis(), false);
    }
    private static void procura(final Context c, final CopilotService s, final String antes, final String nome, final long t0, final boolean tocou) {
        Olhos.linha("zap").postDelayed(() -> { boolean agora = false, tem = false, lista = false; StringBuilder viu = new StringBuilder();
            try { for (AccessibilityWindowInfo w : s.getWindows()) { if (!Zap.eh(Olhos.dono(w))) continue; AccessibilityNodeInfo r = w.getRoot(); if (r == null) continue; String k = r.getPackageName() + ":id/"; if (um(r, k + "contactpicker_row_name") != null) lista = true; AccessibilityNodeInfo campo = um(r, k + "entry"); boolean rascunho = campo != null && campo.getText() != null && campo.getText().length() > 0 && !campo.isShowingHintText(); // um texto que ele tinha deixado escrito nunca sai junto
                for (String id : new String[]{k + "send", k + "send_media_btn", k + "ok", "android:id/button1"}) { AccessibilityNodeInfo b = um(r, id); if (b == null || lista || rascunho) continue; tem = true; viu.append(id.substring(id.indexOf('/') + 1)).append(' '); if (tocou) continue; while (b != null && !b.isClickable()) b = b.getParent(); if (b != null && b.performAction(AccessibilityNodeInfo.ACTION_CLICK)) { agora = true; break; } } if (agora) break; } } catch (Throwable ignored) { }
            long d = System.currentTimeMillis() - t0; if (agora) { procura(c, s, antes, nome, t0, true); return; }
            if (tocou && !tem) { log(c, "áudio enviado em " + d + " ms"); Ouvindo.mostra(c, Ouvindo.FEITO, "Áudio enviado"); Apelidos.conta(c, nome); Voz.responde(c, "Áudio enviado"); Olhos.linha("zap").postDelayed(() -> Zap.volta(c, antes), 1500); return; }
            if (d > 12_000L) { log(c, "não enviou: " + (lista ? "o WhatsApp pediu para escolher a pessoa" : tocou ? "o botão continuou na tela " + viu : "não achei o botão de enviar") + " • peças da tela: " + pecas(s)); Voz.responde(c, lista ? "Escolhe a pessoa na tela" : "Não consegui enviar. Está na tela do WhatsApp"); return; }
            procura(c, s, antes, nome, t0, tocou); }, 400);
    }
    private static AccessibilityNodeInfo um(AccessibilityNodeInfo r, String id) { List<AccessibilityNodeInfo> l = r.findAccessibilityNodeInfosByViewId(id); return l == null || l.isEmpty() ? null : l.get(0); }
    /** Só os nomes internos das peças (nunca o que está escrito), para acertar o botão no próximo diagnóstico. */
    private static String pecas(CopilotService s) { java.util.LinkedHashSet<String> l = new java.util.LinkedHashSet<>(); try { for (AccessibilityWindowInfo w : s.getWindows()) if (Zap.eh(Olhos.dono(w))) junta(w.getRoot(), l, 0); } catch (Throwable ignored) { } return String.join(" ", l); }
    private static void junta(AccessibilityNodeInfo n, java.util.Set<String> l, int p) { if (n == null || p > 30 || l.size() >= 45) return; String i = n.getViewIdResourceName(); if (i != null) l.add(i.substring(i.indexOf('/') + 1) + (n.isClickable() ? "*" : "")); for (int k = 0; k < n.getChildCount(); k++) junta(n.getChild(k), l, p + 1); }
    /** Nunca o nome. */ private static void log(Context c, String m) { try { Trail.log(c.getFilesDir(), "whatsapp", m); } catch (Throwable ignored) { } }
}
