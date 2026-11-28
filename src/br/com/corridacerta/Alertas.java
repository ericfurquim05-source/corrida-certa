package br.com.corridacerta;
import android.content.Context;import java.util.*;import br.com.corridacerta.core.Offer;
/**
 * 4.32: alertas do motorista para ofertas do Rota 77. Ele cadastra nomes de bairros e de mercados; quando um deles
 * aparece no texto da oferta, o aceite automático exige o valor e o R$/km da seção "Bairros e mercados" (4.99: sem aviso falado).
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
 /** 4.51: listas iniciais pedidas pelo motorista (somadas às que ele já tinha). Feito uma vez. */
 public static final String DEFAULT_BAIRROS="Santo Antônio\nNações\nConservas",DEFAULT_MERCADOS="Via Atacadista\nRede Super\nRede Polo\nAtacadão\nImec\nSTR\nSupermercado\nMercado\nAtacado\nAtacadista\nStok Center\nTreze de Junho\n13 de Junho\nFlores da Cunha 155";
 public static void defaults(Context c){try{android.content.SharedPreferences p=Store.prefs(c);int v=p.getInt("alertaDefaults",0);if(v>=3)return;if(v>=1){p.edit().putString(MERCADOS,merge(p.getString(MERCADOS,""),"Stok Center\nTreze de Junho\n13 de Junho\nFlores da Cunha 155")).putInt("alertaDefaults",3).apply();return;}p.edit().putString(BAIRROS,merge(p.getString(BAIRROS,""),DEFAULT_BAIRROS)).putString(MERCADOS,merge(p.getString(MERCADOS,""),DEFAULT_MERCADOS)).putBoolean("alertaBloqueia",true).putInt("alertaDefaults",3).apply();}catch(Throwable ignored){}}
 static String merge(String have,String add){List<String> out=new ArrayList<>(names(have));Set<String> seen=new HashSet<>();for(String n:out)seen.add(Rota77Policy.normalize(n).trim());for(String n:names(add))if(seen.add(Rota77Policy.normalize(n).trim()))out.add(n);return String.join("\n",out);}
 /** 4.51: oferta com bairro ou mercado da lista não é aceita nem negociada sozinha (Ajustes > Alertas). Devolve o motivo ou null. */
 public static String blockReason(String raw){try{Context c=CopilotService.instance;if(c==null||raw==null)return null;android.content.SharedPreferences p=Store.prefs(c);if(!p.getBoolean("alertaBloqueia",true))return null;return message(Collections.singletonList(raw),p.getString(BAIRROS,""),p.getString(MERCADOS,""));}catch(Throwable t){return null;}}
 /** 5.43 (pedido do Eric, 28/11): mercado só conta quando é o EMBARQUE. Mercado no destino segue a regra normal.
  * Devolve 1 = mercado no embarque, 0 = mercado só no destino, -1 = não deu para separar embarque e destino. Função pura (testada). */
 private static final java.util.regex.Pattern LEG=java.util.regex.Pattern.compile("\\(\\s*(?:\\d{1,3}\\s*min\\s*)?\\d+(?:[.,]\\d+)?\\s*k?m\\s*\\)",java.util.regex.Pattern.CASE_INSENSITIVE);
 /** Texto do embarque: entre a 1ª e a 2ª distância "(2,1 km)"/"(628 m)" (a 99 mostra busca e depois viagem). null se não tiver as duas. */
 static String pickupText(String text){if(text==null)return null;String s=text.replace('\n',' ');java.util.regex.Matcher m=LEG.matcher(s);if(!m.find())return null;int a=m.end();if(!m.find())return null;String p=s.substring(a,m.start()).replaceAll("(?:\\d+\\s*h\\s*)?\\d+\\s*min\\s*$","").trim();return p.isEmpty()?null:p;}
 public static int marketAtPickup(String text,String mercados){String p=pickupText(text);if(p==null)return -1;return match(p,names(mercados))!=null?1:0;}
 public static int marketAtPickup(String text){try{Context c=CopilotService.instance;if(c==null)return -1;return marketAtPickup(text,Store.prefs(c).getString(MERCADOS,""));}catch(Throwable t){return -1;}}
 /** Tira o "Mercado: ..." da mensagem e deixa só o bairro (ou null). */
 public static String withoutMarket(String msg){if(msg==null||!msg.startsWith("Mercado"))return msg;int i=msg.indexOf("Bairro:");return i<0?null:msg.substring(i);}
 public static boolean blocksAuto(String raw){return blockReason(raw)!=null;}
 /** 4.99: bairro ou mercado da lista é aceito sozinho só com valor e R$/km mínimos (Ajustes > Bairros e mercados); abaixo disso vai pro X. */
 public static final int DEFAULT_RATE_CENTS=280,DEFAULT_MIN_CENTS=1400;
 public static long rateCents(){try{Context c=CopilotService.instance;return c==null?DEFAULT_RATE_CENTS:Store.prefs(c).getInt("alertaRate",DEFAULT_RATE_CENTS);}catch(Throwable t){return DEFAULT_RATE_CENTS;}}
 public static long minCents(){try{Context c=CopilotService.instance;return c==null?DEFAULT_MIN_CENTS:Store.prefs(c).getInt("alertaMin",DEFAULT_MIN_CENTS);}catch(Throwable t){return DEFAULT_MIN_CENTS;}}
 /** Valor e R$/km pedidos para local da lista. Função pura (testada). */
 public static boolean passes(long fareCents,double ratePerKm,long minCents,long rateCents){return fareCents>=minCents&&ratePerKm>=rateCents/100.0-1e-9;}
 static void check(Offer offer,List<String> texts){try{final Context c=CopilotService.instance;if(c==null||offer==null)return;android.content.SharedPreferences p=Store.prefs(c);String mercados=p.getString(MERCADOS,""),bairros=p.getString(BAIRROS,"");if(mercados.isEmpty()&&bairros.isEmpty())return;
   final String msg=message(texts,bairros,mercados);if(msg==null)return;if(msg.startsWith("Mercado")&&marketAtPickup(String.join(" \n ",texts),mercados)!=0)offer.marketPickup=true;
   String key=msg+"|"+Math.round(offer.price*100);long now=System.currentTimeMillis();synchronized(Alertas.class){if(key.equals(lastKey)&&now-lastAt<60000)return;lastKey=key;lastAt=now;}
   Trail.log(c.getFilesDir(),"alerta",msg); // 4.99: sem voz e sem aviso na tela

  }catch(Throwable ignored){}}
}
