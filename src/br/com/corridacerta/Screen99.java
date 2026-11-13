package br.com.corridacerta;
import java.util.*;import java.util.regex.*;import org.json.*;
/** Parse the earnings dashboard, never offer prices or per-km/per-trip metrics. */
public final class Screen99 {
 private static final String MONEY="r\\$\\s*([0-9]+(?:\\.[0-9]{3})*,[0-9]{2})(?![0-9])";
 private static long cents(String s){try{return new java.math.BigDecimal(s.replace(".","").replace(',','.')).movePointRight(2).longValueExact();}catch(Exception e){return -1;}}
 private static long after(String text,String label){Matcher m=Pattern.compile(Pattern.quote(label)+"\\s*"+MONEY).matcher(text);return m.find()?cents(m.group(1)):-1;}
 private static long before(String text,String label){Matcher m=Pattern.compile(MONEY+"\\s*"+Pattern.quote(label)).matcher(text);return m.find()?cents(m.group(1)):-1;}
 public static JSONObject parse(List<String> lines,String period,long now){String text=Receipt99.normalized(String.join(" ",lines));if(!text.contains("seus ganhos")||(!text.contains("ganhos pagos")&&!text.contains("detalhamento de ganhos")&&!text.contains("painel de ganhos")))return null;
  long total=-1;int boundary=text.indexOf("ganhos pagos");if(boundary>0){Matcher m=Pattern.compile(MONEY).matcher(text.substring(0,boundary));while(m.find())if(total<0)total=cents(m.group(1));}
  long components=0;boolean complete=true;for(String label:new String[]{"valor da solicitacao","recompensa","gorjeta","compensacao","outro"}){long n=after(text,label);if(n<0)complete=false;else components+=n;}
  if(total<0&&complete)total=components;if(total<0)return null;if(complete&&total!=components)return null;
  if(!complete){long cash=before(text,"ganhos pagos em dinheiro"),app=before(text,"ganhos pagos no app");if(cash<0)cash=after(text,"ganhos pagos em dinheiro");if(app<0)app=after(text,"ganhos pagos no app");if(cash<0||app<0||cash+app!=total)return null;}
  JSONObject out=new JSONObject().put("cents",total).put("observed_at",now).put("period",period==null?"unknown":period);
  String day=null;if("day".equals(period)){Matcher date=Pattern.compile("(?<![0-9])([0-3]?[0-9])[/.-]([01]?[0-9])[/.-](20[0-9]{2})(?![0-9])").matcher(text);if(date.find())day=String.format(Locale.ROOT,"%s-%02d-%02d",date.group(3),Integer.parseInt(date.group(2)),Integer.parseInt(date.group(1)));else if(Pattern.compile("\\bhoje\\b").matcher(text).find())day=Rota77Ledger.day(now);
   if(day!=null){try{Rota77Finance.time(day);if(day.compareTo(Rota77Ledger.day(now))>0)day=null;}catch(Exception e){day=null;}}}
  if(day!=null)out.put("day",day);
  Matcher count=Pattern.compile("(?<![0-9])([0-9]+)\\s+solicitacoes|solicitacoes\\s+([0-9]+)").matcher(text);if(count.find())try{out.put("rides",Integer.parseInt(count.group(1)!=null?count.group(1):count.group(2)));}catch(Exception ignored){}
  return out;
 }
}
