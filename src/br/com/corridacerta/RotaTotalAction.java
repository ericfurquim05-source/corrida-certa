package br.com.corridacerta;

import android.app.Activity;

/** Botão "Editar Rota" em Ganhos de hoje (ligado ao painel por um pequeno trecho em smali). */
final class RotaTotalAction implements Rota77Dashboard.Action {
    private final Activity activity;
    RotaTotalAction(Activity activity) { this.activity = activity; }
    @Override public void run() { RotaTotal.edit(activity); }
}
