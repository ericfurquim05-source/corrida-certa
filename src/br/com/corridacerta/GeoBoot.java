package br.com.corridacerta;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** 5.44: liga o GPS de novo depois de atualizar o app ou reiniciar o celular (antes só voltava ao abrir o painel). */
public class GeoBoot extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) { try { GeoService.ensure(c.getApplicationContext()); } catch (Throwable ignored) { } }
}
