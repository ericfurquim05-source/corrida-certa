package br.com.corridacerta;
import android.content.Context;import android.os.Handler;import android.os.Looper;import android.widget.Toast;import java.util.*;import br.com.corridacerta.core.Offer;
/**
 * 4.32: alertas do motorista para ofertas do Rota 77. Ele cadastra nomes de bairros e de mercados; quando um deles
 * aparece no texto da oferta, o app avisa por voz e por um aviso na tela. Só avisa: não muda aceite nem negociação.
 */
public final class Alertas {
 public static final String BAIRROS="alertaBairros",MERCADOS="alertaMercados";
 private static String lastKey="";private static long lastAt;
 /** Nomes cadastrados, um por linha ou separados por vírgula. */
 public static List<String> names(String raw){ArrayList<String> out=new ArrayList<>();if(raw==null)return out;for(String part:raw.split("[\\n,;]")){String t=part.trim();if(t.length()>=3)out.add(t);}return out;}
 /** Primeiro nome da lista que aparece no texto como palavra inteira (sem diferenciar acento ou maiúscula); null se nenhum. */
 public static String match(String text,List<String> names){String hay=" "+Rota77Policy.normalize(text).replaceAll("[^a-z0-9]+"," ")+" ";for(String name:names){String n=Rota77Policy.normalize(name).replaceAll("[^a-z0-9]+"," ").trim();if(!n.isEmpty()&&hay.contains(" "+n+" "))return name;}return null;}
 /** Mensagem do alerta para essa oferta, ou null. Função pura (testada). */
 public static String message(List<String> texts,String bairros,String mercados){String joined=texts==null?"":String.join(" \n ",texts);String m=match(joined,names(mercados)),b=match(joined,names(bairros));if(m==null&&b==null)return null;return (m!=null?"Mercado: "+m:"")+(m!=null&&b!=null?" • ":"")+(b!=null?"Bairro: "+b:"");}
 static void check(Offer offer,List<String> texts){try{final Context c=CopilotService.instance;if(c==null||offer==null)return;android.content.SharedPreferences p=Store.prefs(c);String mercados=p.getString(MERCADOS,""),bairros=p.getString(BAIRROS,"");if(mercados.isEmpty()&&bairros.isEmpty())return;
   final String msg=message(texts,bairros,mercados);if(msg==null)return;if(msg.startsWith("Mercado"))offer.marketPickup=true;
   String key=msg+"|"+Math.round(offer.price*100);long now=System.currentTimeMillis();synchronized(Alertas.class){if(key.equals(lastKey)&&now-lastAt<60000)return;lastKey=key;lastAt=now;}
   Fala.alert(c,"Atenção. "+msg.replace(" • ",". "));new Handler(Looper.getMainLooper()).post(()->{try{Toast.makeText(c,"⚠ "+msg,Toast.LENGTH_LONG).show();}catch(Throwable ignored){}});Trail.log(c.getFilesDir(),"alerta",msg);
  }catch(Throwable ignored){}}
}
