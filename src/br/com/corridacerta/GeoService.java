package br.com.corridacerta;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Looper;

/** 5.13: lê a localização enquanto o app está em uso (aviso fixo na barra), para o encaixe entre apps e os km pelo GPS. */
public final class GeoService extends Service implements LocationListener {
    static final String CHANNEL = "geo";

    public static boolean permitted(Context c) {
        return c.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || c.checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }
    /** Liga se a opção estiver ativa e a permissão dada; chamado com o app aberto. */
    public static void ensure(Context c) {
        try {
            if (!Geo.enabled(c) || !permitted(c)) return;
            c.startForegroundService(new Intent(c, GeoService.class));
        } catch (Throwable ignored) { }
    }
    public static void stop(Context c) { try { c.stopService(new Intent(c, GeoService.class)); } catch (Throwable ignored) { } }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        try {
            Geo.app = getApplicationContext();
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            if (nm != null && nm.getNotificationChannel(CHANNEL) == null) nm.createNotificationChannel(new NotificationChannel(CHANNEL, "Localização", NotificationManager.IMPORTANCE_LOW));
            Intent open = new Intent(this, Painel.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            PendingIntent pi = PendingIntent.getActivity(this, 0, open, PendingIntent.FLAG_IMMUTABLE);
            Notification n = new Notification.Builder(this, CHANNEL).setSmallIcon(android.R.drawable.ic_menu_mylocation)
                    .setContentTitle("Corrida Certa usando a localização").setContentText("Encaixe entre apps e km pelo GPS").setContentIntent(pi).setOngoing(true).build();
            if (Build.VERSION.SDK_INT >= 29) startForeground(77, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION); else startForeground(77, n);
            LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
            if (lm != null && permitted(this)) {
                lm.removeUpdates(this);
                if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 5_000L, 10f, this, Olhos.linha("gps").getLooper());
                if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 30_000L, 50f, this, Olhos.linha("gps").getLooper());
            }
            try { if (Double.isNaN(Geo.lat) && lm != null && permitted(this)) { Location best = null; for (String pr : lm.getProviders(true)) { Location x = lm.getLastKnownLocation(pr); if (x != null && System.currentTimeMillis() - x.getTime() < 2 * 3600_000L && (best == null || x.getTime() > best.getTime())) best = x; } if (best != null) { Geo.lon = best.getLongitude(); Geo.lat = best.getLatitude(); } } } catch (Throwable ignored) { } // 5.261: reabriu parado: usa a última posição conhecida
            relogio.removeCallbacks(confere); relogio.postDelayed(confere, 30_000L); // 5.254
        } catch (Throwable t) { stopSelf(); }
        return START_STICKY;
    }
    /** 5.254: parado, o GPS não manda posição nova (só a cada 10 m): confere a dica pelo relógio. */
    private final android.os.Handler relogio = Olhos.linha("gps"); /* 5.268: o GPS não espera mais a tela; com o app travado as leituras atrasavam e o km saía menor */ private final Runnable confere = new Runnable() { public void run() { try { PoaGuia.tick(GeoService.this, Geo.lat, Geo.lon, System.currentTimeMillis()); } catch (Throwable ignored) { } relogio.postDelayed(this, 30_000L); } };
    @Override public void onDestroy() { relogio.removeCallbacks(confere); try { ((LocationManager) getSystemService(LOCATION_SERVICE)).removeUpdates(this); } catch (Throwable ignored) { } super.onDestroy(); }
    @Override public IBinder onBind(Intent intent) { return null; }
    @Override public void onLocationChanged(Location l) { Geo.onFix(this, l); try { Bloqueio.tick(this); } catch (Throwable ignored) { } } // 5.150
    @Override public void onStatusChanged(String p, int s, Bundle b) { }
    @Override public void onProviderEnabled(String p) { }
    @Override public void onProviderDisabled(String p) { }
}
