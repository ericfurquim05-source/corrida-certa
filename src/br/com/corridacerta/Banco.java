package br.com.corridacerta;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

/** 5.274 (Eric, 31/12 07:15: "o Sicredi não deixou eu acessar minha conta por causa do aplicativo"): Modo banco.
 *  Banco costuma barrar o acesso enquanto um app de fora da loja está com a acessibilidade ligada. Aqui ela é desligada DE VERDADE
 *  (nada de se esconder do banco): o app para de ler a tela, solta a VPN e para de escutar. Só ele religa, na tela do Android. */
public final class Banco {
    private Banco() { }
    static final String PREF = "modo_banco_em", CH = "modo_banco"; static final int NOTA = 7741; static final long FOLGA_MS = 5000;
    /** Pura: está no modo banco? em = hora do toque (0 = não); servico = leitura de tela ligada. Nos primeiros segundos o serviço ainda está saindo. */
    public static boolean vale(long em, boolean servico, long now) { return em > 0 && (!servico || now - em < FOLGA_MS); }
    static boolean ativo(Context c) { try { return vale(Store.prefs(c).getLong(PREF, 0), CopilotService.instance != null, System.currentTimeMillis()); } catch (Throwable t) { return false; } }

    static void liga(final Context ctx, String de) {
        final Context c = ctx.getApplicationContext() == null ? ctx : ctx.getApplicationContext(); final CopilotService s = CopilotService.instance;
        Store.prefs(c).edit().putLong(PREF, System.currentTimeMillis()).apply();
        try { Trail.log(c.getFilesDir(), "banco", "modo banco ligado (" + de + "): leitura de tela, VPN e escuta desligadas"); } catch (Throwable ignored) { }
        try { Bloqueio.fecha(c); } catch (Throwable ignored) { } try { Gravador.termina(c, "modo banco"); /* solta microfone e câmera */ } catch (Throwable ignored) { } try { Escuta.pausa(); } catch (Throwable ignored) { } try { BubbleMenu.hide(); } catch (Throwable ignored) { }
        nota(c); if (s != null) Olhos.tela().postDelayed(() -> { try { s.disableSelf(); } catch (Throwable t) { try { Trail.log(c.getFilesDir(), "banco", "não desligou: " + t); } catch (Throwable ignored) { } } }, 400);
    }
    /** O relógio do app chama: ele religou a acessibilidade, acabou o modo banco. */
    static void confere(Context c) {
        try { SharedPreferences p = Store.prefs(c); long em = p.getLong(PREF, 0); if (em <= 0 || CopilotService.instance == null || vale(em, true, System.currentTimeMillis())) return;
            p.edit().remove(PREF).apply(); NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE); if (nm != null) nm.cancel(NOTA); Trail.log(c.getFilesDir(), "banco", "religou depois de " + (System.currentTimeMillis() - em) / 1000 + " s"); } catch (Throwable ignored) { }
    }
    static Intent religar() { return new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); }
    /** Fica na barra até ele religar: sem isso ele sai do banco e roda com o app cego. */
    private static void nota(Context c) {
        try { NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE); if (nm == null) return;
            if (nm.getNotificationChannel(CH) == null) { NotificationChannel ch = new NotificationChannel(CH, "Modo banco", NotificationManager.IMPORTANCE_DEFAULT); ch.setSound(null, null); ch.enableVibration(false); nm.createNotificationChannel(ch); }
            nm.notify(NOTA, new Notification.Builder(c, CH).setSmallIcon(android.R.drawable.ic_lock_lock).setContentTitle("Modo banco: Corrida Certa desligado").setContentText("Terminou no banco? Toque aqui e ligue o Corrida Certa")
                    .setContentIntent(PendingIntent.getActivity(c, NOTA, religar(), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT)).setOngoing(true).build()); } catch (Throwable ignored) { }
    }
}
