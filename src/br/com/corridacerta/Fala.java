package br.com.corridacerta;
import android.content.Context;import android.speech.tts.TextToSpeech;import java.util.Locale;import br.com.corridacerta.core.Offer;
/** 4.25: fala "Aceita", "Analisa" ou "Recusa" uma vez por oferta, na mesma faixa de cor do cartão. Só fala; não toca em nada. */
public final class Fala {
 private static TextToSpeech tts;private static boolean ready;private static String pending="",lastKey="";private static long lastAt;
 public static synchronized void say(Context context,Offer offer){if(true)return; /* 4.88: sem voz de veredito */ try{if(context==null||offer==null)return;String word=FareColors.spoken(FareColors.band(offer));if(word.isEmpty()||FareColors.band(offer)!=2)return; // 4.27: só fala o aceite; analisa e recusa ficam só na cor
   if(!Store.prefs(context).getBoolean("falaVeredito",true))return;
   String key=Math.round(offer.price*100)+"|"+Math.round(offer.totalKm()*100);long now=System.currentTimeMillis();if(key.equals(lastKey)&&now-lastAt<60000)return;lastKey=key;lastAt=now;
   if(tts==null){pending=word;final Context app=context.getApplicationContext();tts=new TextToSpeech(app,status->{synchronized(Fala.class){if(status!=TextToSpeech.SUCCESS){tts=null;return;}try{tts.setLanguage(Locale.forLanguageTag("pt-BR"));}catch(Exception ignored){}ready=true;if(!pending.isEmpty()){speak(pending);pending="";}}});return;}
   if(ready)speak(word);else pending=word;}catch(Throwable ignored){}}
 /** Lista com várias ofertas: fala a melhor ("Aceita a de 15 reais") ou "Recusa todas". */
 public static synchronized void sayList(Context context,Offer best,String key){if(true)return; /* 4.88 */ try{if(context==null||best==null)return;int band=FareColors.band(best);if(band!=2||!Store.prefs(context).getBoolean("falaVeredito",true))return;long now=System.currentTimeMillis();if(key.equals(lastKey)&&now-lastAt<60000)return;lastKey=key;lastAt=now;
   long reais=(long)Math.floor(best.price),cents=Math.round(best.price*100)%100;String value=reais+(cents>0?" e "+cents:" reais");String word=band==0?"Recusa todas":(band==2?"Aceita a de ":"Analisa a de ")+value;
   if(tts==null){pending=word;final Context app=context.getApplicationContext();tts=new TextToSpeech(app,status->{synchronized(Fala.class){if(status!=TextToSpeech.SUCCESS){tts=null;return;}try{tts.setLanguage(Locale.forLanguageTag("pt-BR"));}catch(Exception ignored){}ready=true;if(!pending.isEmpty()){speak(pending);pending="";}}});return;}
   if(ready)speak(word);else pending=word;}catch(Throwable ignored){}}
 /** Aviso falado que não corta o "Aceita" (entra na fila). */
 public static synchronized void alert(Context context,String text){try{if(context==null||text==null||text.isEmpty())return;
   if(tts==null){pending=text;final Context app=context.getApplicationContext();tts=new TextToSpeech(app,status->{synchronized(Fala.class){if(status!=TextToSpeech.SUCCESS){tts=null;return;}try{tts.setLanguage(Locale.forLanguageTag("pt-BR"));}catch(Exception ignored){}ready=true;if(!pending.isEmpty()){speak(pending);pending="";}}});return;}
   if(ready)tts.speak(text,TextToSpeech.QUEUE_ADD,null,"alerta");else pending=text;}catch(Throwable ignored){}}
 private static void speak(String word){try{tts.speak(word,TextToSpeech.QUEUE_FLUSH,null,"veredito");}catch(Throwable ignored){}}
}
