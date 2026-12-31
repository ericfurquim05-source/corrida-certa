package br.com.corridacerta;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;

/** 5.272: tela invisível do comando de voz: pede o microfone (só na primeira vez) e, se o Android não deixar ouvir por trás, abre a caixa de voz do Google. */
public final class ComandoTela extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); if (b != null) return;
        try { if (getIntent().getBooleanExtra("contatos", false)) { requestPermissions(new String[]{"android.permission.READ_CONTACTS"}, 3); return; } if (!getIntent().getBooleanExtra("google", false) && !Comando.permitido(this)) requestPermissions(new String[]{"android.permission.RECORD_AUDIO"}, 1); else google(); } catch (Throwable t) { finish(); }
    }
    private void google() { try { startActivityForResult(Comando.pedido(), 2); } catch (Throwable t) { android.widget.Toast.makeText(this, "Este celular está sem o reconhecimento de voz do Google", android.widget.Toast.LENGTH_LONG).show(); finish(); } }
    @Override public void onRequestPermissionsResult(int req, String[] p, int[] r) {
        super.onRequestPermissionsResult(req, p, r); if (req == 3) { finish(); return; } final Context s = CopilotService.instance; boolean ok = Comando.permitido(this); finish();
        if (!ok) android.widget.Toast.makeText(this, "Sem o microfone o comando de voz não funciona", android.widget.Toast.LENGTH_LONG).show(); else if (s != null) new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> Comando.fala(s), 500);
    }
    @Override protected void onActivityResult(int req, int res, Intent d) {
        super.onActivityResult(req, res, d); final Context c = CopilotService.instance != null ? CopilotService.instance : getApplicationContext(); final java.util.ArrayList<String> l = d == null ? null : d.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS); finish();
        if (res == RESULT_OK) Comando.executa(c, Comando.entende(l), l);
    }
}
