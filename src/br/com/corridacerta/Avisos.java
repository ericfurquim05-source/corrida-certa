package br.com.corridacerta;

import android.content.ComponentName;
import android.content.Context;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

/** 5.273: recebe as notificações, só depois que ele libera no Android, e só usa as do WhatsApp (ler e responder por voz). */
public final class Avisos extends NotificationListenerService {
    @Override public void onNotificationPosted(StatusBarNotification n) { try { if (n != null && Zap.eh(n.getPackageName())) Zap.chegou(n.getPackageName(), n.getNotification(), System.currentTimeMillis()); } catch (Throwable ignored) { } }
    @Override public void onListenerConnected() { try { for (StatusBarNotification n : getActiveNotifications()) onNotificationPosted(n); } catch (Throwable ignored) { } }
    static boolean ligado(Context c) { try { String l = android.provider.Settings.Secure.getString(c.getContentResolver(), "enabled_notification_listeners"); return l != null && l.contains(new ComponentName(c, Avisos.class).flattenToString()); } catch (Throwable t) { return false; } }
}
