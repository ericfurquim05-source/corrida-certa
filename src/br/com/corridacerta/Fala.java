package br.com.corridacerta;
import android.content.Context;import android.speech.tts.TextToSpeech;import java.util.Locale;import br.com.corridacerta.core.Offer;
/** 4.25: fala "Aceita", "Analisa" ou "Recusa" uma vez por oferta, na mesma faixa de cor do cartão. Só fala; não toca em nada. */
public final class Fala {
 private static TextToSpeech tts;private static boolean ready;private static String pending="",lastKey="";private static long lastAt;
 public static synchronized void say(Context context,Offer offer){try{if(context==null||offer==null)return;String word=FareColors.spoken(FareColors.band(offer));if(word.isEmpty())return;
   if(!Store.prefs(context).getBoolean("falaVeredito",true))return;
   String key=Math.round(offer.price*100)+"|"+Math.round(offer.totalKm()*100);long now=System.currentTimeMillis();if(key.equals(lastKey)&&now-lastAt<60000)return;lastKey=key;lastAt=now;
   if(tts==null){pending=word;final Context app=context.getApplicationContext();tts=new TextToSpeech(app,status->{synchronized(Fala.class){if(status!=TextToSpeech.SUCCESS){tts=null;return;}try{tts.setLanguage(Locale.forLanguageTag("pt-BR"));}catch(Exception ignored){}ready=true;if(!pending.isEmpty()){speak(pending);pending="";}}});return;}
   if(ready)speak(word);else pending=word;}catch(Throwable ignored){}}
 private static void speak(String word){try{tts.speak(word,TextToSpeech.QUEUE_FLUSH,null,"veredito");}catch(Throwable ignored){}}
}
