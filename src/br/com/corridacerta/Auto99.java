package br.com.corridacerta;
import android.accessibilityservice.GestureDescription;import android.graphics.Path;import android.graphics.Rect;import java.util.*;import java.util.regex.*;import br.com.corridacerta.core.Offer;
/**
 * 4.28, pedido do motorista: na 99, toca em "Aceitar por R$X" quando a oferta desse botão dá R$2,00/km ou mais
 * (busca + viagem). Só age com valor do botão igual ao da oferta lida e os dois trechos lidos; na dúvida não toca.
 */
public final class Auto99 {
 public static final long MIN_RATE_CENTS=200;
 private static String lastKey="";private static long lastAt;private static int attempts;
 private static final Pattern BUTTON=Pattern.compile("^aceitar por\\s*r[$s]\\s?([0-9]{1,4}(?:,[0-9]{2})?)$");
 /** Índice da linha do botão a tocar, ou -1. Função pura (testada). */
 public static int target(List<String> lines){int button=-1;long cents=-1;
  for(int i=0;i<lines.size();i++){Matcher m=BUTTON.matcher(Receipt99.normalized(lines.get(i)).trim());if(!m.find())continue;if(button>=0)return -1;button=i;String v=m.group(1);cents=Math.round(Double.parseDouble(v.replace(',','.'))*100);}
  if(button<0)return -1;Offer match=null;for(Offer o:TagOffer99.parseAll(lines.subList(0,button))){if(Math.round(o.price*100)==cents)match=o;}
  if(match==null||match.partial)return -1;double km=match.totalKm();if(!(km>0))return -1;
  return Math.round(match.price*100/km)>=MIN_RATE_CENTS?button:-1;}
 public static boolean enabled(android.content.Context c){try{return Store.prefs(c).getBoolean("autoAccept99",false)&&false;}catch(Throwable e){return false;}}
 static synchronized void consider(CopilotService service,List<String> lines,List<Rect> boxes,long shotAt){try{
   if(!enabled(service))return;int i=target(lines);if(i<0||i>=boxes.size()||boxes.get(i)==null)return;long now=System.currentTimeMillis();if(now-shotAt>2500)return; // tela pode ter mudado
   String key=Receipt99.normalized(lines.get(i));if(!key.equals(lastKey)||now-lastAt>120000){lastKey=key;attempts=0;lastAt=0;}
   if(attempts>=2||now-lastAt<1500)return;attempts++;lastAt=now;
   Rect r=boxes.get(i);Path p=new Path();p.moveTo(r.exactCenterX(),r.exactCenterY());
   boolean sent=service.dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(p,0,60)).build(),null,null);
   Trail.log(service.getFilesDir(),"99 auto",(sent?"toque enviado em \"":"toque NÃO enviado em \"")+lines.get(i)+"\" (tentativa "+attempts+")");
  }catch(Throwable t){Trail.log(null,"99 auto","erro: "+t);}}
}
