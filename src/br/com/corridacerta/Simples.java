package br.com.corridacerta;
import android.app.Activity;import android.content.*;import android.os.Bundle;import android.provider.Settings;import android.view.*;import android.widget.*;
/** 4.28: única tela do app. Só os dois aceites automáticos; ganhos, histórico e custos saíram da tela (dados continuam guardados). */
public final class Simples extends Activity {
 private TextView status;
 private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private TextView text(String v,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(v);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);t.setPadding(0,dp(6),0,dp(6));return t;}
 private Switch toggle(String label,boolean on,CompoundButton.OnCheckedChangeListener l){Switch s=new Switch(this);s.setText(label);s.setTextSize(19);s.setTextColor(0xffffffff);s.setChecked(on);s.setPadding(0,dp(16),0,dp(16));s.setOnCheckedChangeListener(l);return s;}
 @Override protected void onCreate(Bundle b){super.onCreate(b);
  SharedPreferences p=Store.prefs(this);if(p.getInt("simplesVersion",0)<1)p.edit().putLong("rota77RateMinCents",180).putInt("simplesVersion",1).commit();
  LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(0xff0f172a);root.setPadding(dp(22),dp(48),dp(22),dp(22));
  root.addView(text("Corrida Certa "+Diag.VERSION,24,0xffffffff,true));
  status=text("",16,0xffffffff,true);root.addView(status);
  Button open=new Button(this);open.setText("Abrir Acessibilidade");open.setOnClickListener(v->{try{startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));}catch(Exception ignored){}});root.addView(open);
  root.addView(toggle("Rota 77 automático",Rota77App.automatic(this),(v,on)->{try{Rota77App.setAutomatic(this,on);}catch(Throwable t){Store.prefs(this).edit().putBoolean("autoAcceptRota77",on).apply();}}));
  root.addView(text("Aceita sozinho a partir de R$ 1,80 por km (corrida mínima de "+String.format(java.util.Locale.forLanguageTag("pt-BR"),"R$ %.2f",Rota77App.minimum(this)/100.0)+"). Abaixo de 1,80 manda proposta pedindo R$ 1,90 por km.",14,0xffcbd5e1,false));
  root.addView(toggle("99 automático",Auto99.enabled(this),(v,on)->Store.prefs(this).edit().putBoolean("autoAccept99",on).apply()));
  root.addView(text("Toca em \"Aceitar por\" quando a corrida dá R$ 2,00 por km ou mais (busca + viagem). Depende de fotografar a tela da 99: quando não conseguir ler, não aceita.",14,0xffcbd5e1,false));
  root.addView(text("Cartão: verde acima de 1,80 • amarelo de 1,51 a 1,80 • vermelho abaixo. A voz só fala no aceite.",14,0xffcbd5e1,false));
  ScrollView sc=new ScrollView(this);sc.addView(root);sc.setBackgroundColor(0xff0f172a);setContentView(sc);}
 @Override protected void onResume(){super.onResume();boolean on=CopilotService.instance!=null;status.setText(on?"● Leitura de tela LIGADA":"● Leitura de tela DESLIGADA — ative na Acessibilidade");status.setTextColor(on?0xff22c55e:0xffef4444);}
}
