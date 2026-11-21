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
 /** 4.51: listas iniciais pedidas pelo motorista (somadas às que ele já tinha). Feito uma vez. */
 public static final String DEFAULT_BAIRROS="Santo Antônio\nNações\nConservas",DEFAULT_MERCADOS="Via Atacadista\nRede Super\nRede Polo\nAtacadão\nImec\nSTR\nSupermercado\nMercado\nAtacado\nAtacadista\nStok Center\nTreze de Junho\n13 de Junho\nFlores da Cunha 155";
 public static void defaults(Context c){try{android.content.SharedPreferences p=Store.prefs(c);int v=p.getInt("alertaDefaults",0);if(v>=3)return;if(v>=1){p.edit().putString(MERCADOS,merge(p.getString(MERCADOS,""),"Stok Center\nTreze de Junho\n13 de Junho\nFlores da Cunha 155")).putInt("alertaDefaults",3).apply();return;}p.edit().putString(BAIRROS,merge(p.getString(BAIRROS,""),DEFAULT_BAIRROS)).putString(MERCADOS,merge(p.getString(MERCADOS,""),DEFAULT_MERCADOS)).putBoolean("alertaBloqueia",true).putInt("alertaDefaults",3).apply();}catch(Throwable ignored){}}
 static String merge(String have,String add){List<String> out=new ArrayList<>(names(have));Set<String> seen=new HashSet<>();for(String n:out)seen.add(Rota77Policy.normalize(n).trim());for(String n:names(add))if(seen.add(Rota77Policy.normalize(n).trim()))out.add(n);return String.join("\n",out);}
 /** 4.51: oferta com bairro ou mercado da lista não é aceita nem negociada sozinha (Ajustes > Alertas). Devolve o motivo ou null. */
 public static String blockReason(String raw){try{Context c=CopilotService.instance;if(c==null||raw==null)return null;android.content.SharedPreferences p=Store.prefs(c);if(!p.getBoolean("alertaBloqueia",true))return null;return message(Collections.singletonList(raw),p.getString(BAIRROS,""),p.getString(MERCADOS,""));}catch(Throwable t){return null;}}
 public static boolean blocksAuto(String raw){return blockReason(raw)!=null;}
 /** 4.71: oferta para mercado (sem bairro da lista) pode ser aceita/negociada, mas só a partir deste R$/km (centavos). */
 public static final long MARKET_MIN_CENTS=1100;
 /** 4.72: R$/km mínimo para mercado conforme o valor: abaixo de R$10 precisa de R$3,00/km. */
 public static long marketRateFor(long fareCents){return fareCents>=0&&fareCents<1000?Math.max(300,marketRateCents()):marketRateCents();}
 public static long marketRateCents(){try{Context c=CopilotService.instance;return c==null?270:Store.prefs(c).getLong("alertaMercadoRate",270);}catch(Throwable t){return 270;}}
 public static boolean marketOnly(String raw){try{Context c=CopilotService.instance;if(c==null||raw==null)return false;android.content.SharedPreferences p=Store.prefs(c);if(!p.getBoolean("alertaBloqueia",true))return false;java.util.List<String> one=Collections.singletonList(raw);String j=String.join(" \n ",one);return match(j,names(p.getString(MERCADOS,"")))!=null&&match(j,names(p.getString(BAIRROS,"")))==null;}catch(Throwable t){return false;}}
 static void check(Offer offer,List<String> texts){try{final Context c=CopilotService.instance;if(c==null||offer==null)return;android.content.SharedPreferences p=Store.prefs(c);String mercados=p.getString(MERCADOS,""),bairros=p.getString(BAIRROS,"");if(mercados.isEmpty()&&bairros.isEmpty())return;
   final String msg=message(texts,bairros,mercados);if(msg==null)return;if(msg.startsWith("Mercado"))offer.marketPickup=true;
   String key=msg+"|"+Math.round(offer.price*100);long now=System.currentTimeMillis();synchronized(Alertas.class){if(key.equals(lastKey)&&now-lastAt<60000)return;lastKey=key;lastAt=now;}
   Fala.alert(c,"Atenção. "+msg.replace(" • ",". "));new Handler(Looper.getMainLooper()).post(()->{try{Toast.makeText(c,"⚠ "+msg,Toast.LENGTH_LONG).show();}catch(Throwable ignored){}});Trail.log(c.getFilesDir(),"alerta",msg);
  }catch(Throwable ignored){}}
}
