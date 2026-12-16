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
 public static String blockReason(String raw){try{Context c=CopilotService.instance;if(raw==null)return null;if(c==null){String sx=sim280&&VoltaCentro.simDefaults?extra280(raw,"",VoltaCentro.DEFAULT_LONGE):null;String sa=Areas.pinkReason(raw);return sx==null?sa:sa==null?sx:sx+" • "+sa;} /* 5.170: simulações */android.content.SharedPreferences p=Store.prefs(c);
  if(soMercado(c)){String mm=p.getBoolean("alertaBloqueia",true)?message(Collections.singletonList(raw),"",p.getString(MERCADOS,"")):null;String dd=Destino.blockReason(raw);return mm==null?dd:dd==null?mm:mm+" • "+dd;} // 5.212
  String m=p.getBoolean("alertaBloqueia",true)?message(Collections.singletonList(raw),p.getString(BAIRROS,""),p.getString(MERCADOS,"")):null;
  {String ar=Areas.pinkReason(raw);if(ar!=null)m=m==null?ar:m+" • "+ar;} // 5.172: área rosa no mapa (destino) = local da lista
  {String dd=Destino.blockReason(raw);if(dd!=null)m=m==null?dd:m+" • "+dd;} // 5.191: destino definido (Gentilly): corrida que não leva pro ponto = R$2,80/km
  if(!lista280(c))return m;
  // 5.170 (Eric, 09/12 21:48: "tirar auto-rejeite de todos os bairros... bairro e vila R$2,80 km rodado"): perigoso e destino longe também viram "local da lista" (R$2,80/km), sem X
  String extra=extra280(raw,p.getString(PERIGOSOS,""),p.getString(VoltaCentro.PREF_LONGE,VoltaCentro.DEFAULT_LONGE));
  return m==null?extra:extra==null?m:m+" • "+extra;}catch(Throwable t){return null;}}
 /** 5.170: perigoso (embarque ou destino) e destino num bairro longe, como item da lista. Função pura (testada). */
 public static String extra280(String raw,String perigosos,String longe){String out=null;String d=dangerMatch(raw,perigosos);if(d!=null)out="Perigoso: "+d;
  try{String f=VoltaCentro.farDestination(raw,longe);if(f!=null)out=(out==null?"":out+" • ")+"Destino longe: "+f;}catch(Throwable ignored){}return out;}
 /** 5.170: a regra única dos bairros/vilas/mercados/perigosos/longe: R$2,80 por km rodado e R$10, nunca X só pelo lugar. Ajustes desliga. */
 /** 5.212 (Eric, 16/12 14:42: "tirar todos os filtros de bairro e tudo mais; só deixar o de mercado, que o mercado é bem chato"): só mercado (e o destino
  *  que ele marcar) cobra mais; bairro da lista, área rosa, perigoso e destino longe deixam de cobrar R$2,80. */
 public static final String PREF_SO_MERCADO="so_mercado_5212";
 public static boolean soMercado(Context c){try{return c!=null&&Store.prefs(c).getBoolean(PREF_SO_MERCADO,true);}catch(Throwable t){return true;}}
 public static final String PREF_280="lista_280";
 public static boolean lista280(Context c){try{return c==null?sim280:Store.prefs(c).getBoolean(PREF_280,true);}catch(Throwable t){return true;}}
 public static boolean lista280(){return lista280(CopilotService.instance);}
 public static volatile boolean sim280=true;
 public static void migrate5170(Context c){try{android.content.SharedPreferences p=Store.prefs(c);if(p.getBoolean("alerta_v5170",false))return;p.edit().putInt("alertaRate",280).putInt("alertaMin",1000).putBoolean(PREF_280,true).putBoolean("alerta_v5170",true).apply();}catch(Throwable ignored){}}
 /** 5.43 (pedido do Eric, 28/11): mercado só conta quando é o EMBARQUE. Mercado no destino segue a regra normal.
  * Devolve 1 = mercado no embarque, 0 = mercado só no destino, -1 = não deu para separar embarque e destino. Função pura (testada). */
 private static final java.util.regex.Pattern LEG=java.util.regex.Pattern.compile("\\(\\s*(?:\\d{1,3}\\s*min\\s*)?\\d+(?:[.,]\\d+)?\\s*k?m\\s*\\)",java.util.regex.Pattern.CASE_INSENSITIVE);
 /** Texto do embarque: entre a 1ª e a 2ª distância "(2,1 km)"/"(628 m)" (a 99 mostra busca e depois viagem). null se não tiver as duas. */
 static String pickupText(String text){if(text==null)return null;String s=text.replace('\n',' ');java.util.regex.Matcher m=LEG.matcher(s);if(!m.find())return null;int a=m.end();if(!m.find())return null;String p=s.substring(a,m.start()).replaceAll("(?:\\d+\\s*h\\s*)?\\d+\\s*min\\s*$","").trim();return p.isEmpty()?null:p;}
 public static int marketAtPickup(String text,String mercados){String p=pickupText(text);if(p==null)return -1;return match(p,names(mercados))!=null?1:0;}
 public static int marketAtPickup(String text){try{Context c=CopilotService.instance;if(c==null)return -1;return marketAtPickup(text,Store.prefs(c).getString(MERCADOS,""));}catch(Throwable t){return -1;}}
 /** Tira o "Mercado: ..." da mensagem e deixa só o bairro (ou null). */
 public static String withoutMarket(String msg){if(msg==null||!msg.startsWith("Mercado"))return msg;int i=msg.indexOf("Bairro:");return i<0?null:msg.substring(i);}
 /** 5.52: locais perigosos (embarque ou destino): nunca aceita nem negocia, vai direto pro X. Uma linha por bairro, com a cidade entre parênteses
  *  para não confundir (ex.: "São José (Porto Alegre)" não pega o São José de Canoas). Confere só o bairro do endereço ("Rua X, 10 - Bairro, Cidade"),
  *  assim "Av. Farrapos" (rua) não conta como o bairro Farrapos. Função pura (testada). */
 public static final String PERIGOSOS="alertaPerigosos";
 private static final java.util.regex.Pattern ADDR_BAIRRO=java.util.regex.Pattern.compile("\\s[-–]\\s+([^,\\n()\\-–]+?)\\s*(?:,\\s*([^,\\n()\\-–0-9]+?))?\\s*(?=$|\\n|\\(|\\d+\\s*min|aceitar|recusar|\\s{2}|,)",java.util.regex.Pattern.CASE_INSENSITIVE);
 static String norm(String x){return x==null?"":Rota77Policy.normalize(x).replaceAll("[^a-z0-9]+"," ").trim();}
 public static String dangerMatch(String text,String list){if(text==null||list==null||list.trim().isEmpty())return null;
  List<String[]> spots=new ArrayList<>();java.util.regex.Matcher m=ADDR_BAIRRO.matcher(text.replace('\n',' ')+" ");while(m.find())spots.add(new String[]{norm(m.group(1)),norm(m.group(2))});
  if(spots.isEmpty())return null;
  for(String line:list.split("[\\n;]")){String t=line.trim();if(t.length()<3)continue;String city="";int p=t.indexOf('(');String b=t;if(p>0&&t.endsWith(")")){city=norm(t.substring(p+1,t.length()-1));b=t.substring(0,p);}String nb=norm(b);if(nb.isEmpty())continue;
   for(String[] sp:spots){if(!sp[0].equals(nb))continue;if(!city.isEmpty()&&!sp[1].isEmpty()&&!sp[1].equals(city))continue;return t;}}
  return null;}
 public static String dangerReason(String raw){try{Context c=CopilotService.instance;if(c==null||raw==null)return null;if(lista280(c))return null; /* 5.170: perigoso vira local da lista (R$2,80/km) */String hit=dangerMatch(raw,Store.prefs(c).getString(PERIGOSOS,""));return hit==null?null:"local perigoso: "+hit;}catch(Throwable t){return null;}}
 /** Lista inicial da região metropolitana de Porto Alegre: territórios do programa RS Seguro Comunidade (governo do RS, 2026). O Eric edita em Ajustes. */
 public static final String DEFAULT_PERIGOSOS="Restinga (Porto Alegre)\nRubem Berta (Porto Alegre)\nMário Quintana (Porto Alegre)\nJardim Leopoldina (Porto Alegre)\nBom Jesus (Porto Alegre)\nJardim Carvalho (Porto Alegre)\nVila Jardim (Porto Alegre)\nFarrapos (Porto Alegre)\nSanta Tereza (Porto Alegre)\nPartenon (Porto Alegre)\nSanto Antônio (Porto Alegre)\nGlória (Porto Alegre)\nCoronel Aparício Borges (Porto Alegre)\nVila João Pessoa (Porto Alegre)\nSanta Rosa de Lima (Porto Alegre)\nPasso das Pedras (Porto Alegre)\nCosta e Silva (Porto Alegre)\nCascata (Porto Alegre)\nGuajuviras (Canoas)\nBrigadeira (Canoas)\nUmbu (Alvorada)\nFormosa (Alvorada)\nMaria Regina (Alvorada)\nSumaré (Alvorada)\nPiratini (Alvorada)\nSantos Dumont (São Leopoldo)\nRio dos Sinos (São Leopoldo)\nCampina (São Leopoldo)\nScharlau (São Leopoldo)\nSanto Afonso (Novo Hamburgo)\nIndustrial (Novo Hamburgo)\nLiberdade (Novo Hamburgo)\nJari (Viamão)\nAugusta (Viamão)\nSanta Isabel (Viamão)\nParque Saint Hilaire (Viamão)\nEsmeralda (Viamão)\nSanta Cecília (Viamão)";
 public static void dangerDefaults(Context c){try{android.content.SharedPreferences p=Store.prefs(c);if(p.getBoolean("perigososDefaults",false))return;p.edit().putString(PERIGOSOS,merge(p.getString(PERIGOSOS,""),DEFAULT_PERIGOSOS)).putBoolean("perigososDefaults",true).apply();}catch(Throwable ignored){}}
 public static boolean blocksAuto(String raw){return blockReason(raw)!=null;}
 /** 4.99: bairro ou mercado da lista é aceito sozinho só com valor e R$/km mínimos (Ajustes > Bairros e mercados); abaixo disso vai pro X. */
 public static final int DEFAULT_RATE_CENTS=280,DEFAULT_MIN_CENTS=1000; // 5.68 (Eric, 01/12): bairro da lista só a partir de R$2,20/km
 /** 5.68 (Eric, 01/12 06:57): bairro da lista (Santo Antônio, Conservas, Jardim do Céu, Nações) só até as 16h; depois disso e de madrugada vai direto pro X / Recusar. */
 public static final int DEFAULT_NIGHT_HOUR=18; // 5.69 (Eric, 01/12 07:46): até as 18h
 public static boolean nightHour(int hour,int from){return hour>=from||hour<5;}
 public static boolean bairroAtNight(String alert){if(alert==null||!alert.contains("Bairro:")||lista280())return false; /* 5.170: de noite também R$2,80/km, sem X */try{Context c=CopilotService.instance;int from=c==null?DEFAULT_NIGHT_HOUR:Store.prefs(c).getInt("alertaNoite",DEFAULT_NIGHT_HOUR);return nightHour(java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY),from);}catch(Throwable t){return false;}}
 public static String bairroName(String alert){int i=alert==null?-1:alert.indexOf("Bairro:");return i<0?"":alert.substring(i+7).trim();}
 public static void migrate569(Context c){try{android.content.SharedPreferences p=Store.prefs(c);if(p.getBoolean("alerta_v569",false))return;p.edit().putInt("alertaNoite",18).putBoolean("alerta_v569",true).apply();}catch(Throwable ignored){}}
 public static void migrate568(Context c){try{android.content.SharedPreferences p=Store.prefs(c);if(p.getBoolean("alerta_v568",false))return;p.edit().putInt("alertaRate",DEFAULT_RATE_CENTS).putInt("alertaMin",DEFAULT_MIN_CENTS).putInt("alertaNoite",DEFAULT_NIGHT_HOUR).putString(BAIRROS,merge(p.getString(BAIRROS,""),"Santo Antônio\nConservas\nJardim do Céu\nNações")).putBoolean("alerta_v568",true).apply();}catch(Throwable ignored){}}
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
