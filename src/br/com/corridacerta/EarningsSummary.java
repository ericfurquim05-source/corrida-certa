package br.com.corridacerta;
import org.json.*;import java.util.*;
/** Read-only range accounting; grouped settlements are never prorated or counted twice. */
public final class EarningsSummary {
 public static JSONObject range(Rota77Finance book,Rota77Ledger ledger,String from,String to,String today){
  Rota77Finance.time(from);Rota77Finance.time(to);if(from.compareTo(to)>0)throw new IllegalArgumentException("A data inicial deve vir antes da final.");
  if(to.compareTo(today)>0)to=today;
  JSONObject out=new JSONObject();String[] sums={"income_cents","fuel_cents","rent_cents","fee_cents","extra_cents","rota_cents","other99_cents","other_income_cents","uber_cents","reported99_rides","reported_rota_rides"};for(String k:sums)out.put(k,0L);
  int days=0,missing=0,missingKm=0,cut=0;double km=0;JSONArray rows=new JSONArray();Set<String> seen=new HashSet<>();String rentalStart=book.snapshot().getString("start_day");
  int guard=0;for(String d=from;d.compareTo(to)<=0;d=Rota77Finance.next(d)){
   if(++guard>3660)throw new IllegalArgumentException("Escolhe um período de até 10 anos.");
   JSONObject p=book.covering(d),row;
   if(p!=null){String id=p.getString("id");if(!seen.add(id))continue;if(p.getString("start").compareTo(from)<0 || p.getString("end").compareTo(to)>0){cut++;rows.put(new JSONObject().put("label",p.getString("start")+" a "+p.getString("end")).put("cut",true));continue;}
    row=new JSONObject(p.toString());row.put("label",p.getString("start")+" a "+p.getString("end"));days+=p.optInt("days");
   }else{if(d.compareTo(rentalStart)<0)continue;row=book.day(d,ledger);row.put("label",d);days++;if(!row.optBoolean("saved"))missing++;if(!row.optBoolean("km_known"))missingKm++;}
   for(String k:sums)out.put(k,out.optLong(k)+row.optLong(k));km+=row.optDouble("km",0);rows.put(row);
  }
  int finished=0,pending=0;JSONArray offers=ledger.snapshotRecent(Rota77Finance.time(from)-2*86400000L).getJSONArray("offers");/* 5.116: só o período pedido */for(int i=0;i<offers.length();i++){JSONObject o=offers.getJSONObject(i);if("cancelada".equals(o.optString("state")))continue;long at=o.optLong("finished_at",o.optLong("completed_at"));boolean done=at>0;if(!done)at=o.optLong("confirmed_at",o.optLong("first_seen"));String d=Rota77Ledger.day(at);if(d.compareTo(from)<0||d.compareTo(to)>0)continue;if(done)finished++;else if(o.has("confirmed_at"))pending++;}
  long cost=out.optLong("fuel_cents")+out.optLong("rent_cents")+out.optLong("fee_cents")+out.optLong("extra_cents");
  return out.put("from",from).put("to",to).put("days",days).put("missing_days",missing).put("missing_km",missingKm).put("cut_periods",cut).put("km",km).put("cost_cents",cost).put("balance_cents",out.optLong("income_cents")-cost).put("car_cents",out.optLong("fuel_cents")+out.optLong("rent_cents")).put("finished",finished).put("pending",pending).put("rows",rows);
 }
 public static String[] window(String mode,String anchor,String today){Calendar c=Calendar.getInstance();c.setTimeInMillis(Rota77Finance.time(anchor));String from,to;if("week".equals(mode)){int offset=(c.get(Calendar.DAY_OF_WEEK)+5)%7;c.add(Calendar.DATE,-offset);from=Rota77Ledger.day(c.getTimeInMillis());c.add(Calendar.DATE,6);to=Rota77Ledger.day(c.getTimeInMillis());}else if("today".equals(mode)){from=to=anchor;}else{c.set(Calendar.DAY_OF_MONTH,1);from=Rota77Ledger.day(c.getTimeInMillis());c.set(Calendar.DAY_OF_MONTH,c.getActualMaximum(Calendar.DAY_OF_MONTH));to=Rota77Ledger.day(c.getTimeInMillis());}if(to.compareTo(today)>0)to=today;return new String[]{from,to};}
 /** Revenue by offer/start time, never earnings per worked hour. */
 public static JSONArray timeBands(JSONObject ledger,String from,String to){
  JSONArray bands=new JSONArray();for(int i=0;i<8;i++)bands.put(new JSONObject().put("hour",i*3).put("income_cents",0L).put("rides",0).put("estimated",0));
  JSONArray offers=ledger.optJSONArray("offers");if(offers==null)return bands;
  for(int i=0;i<offers.length();i++){JSONObject o=offers.getJSONObject(i);if("cancelada".equals(o.optString("state"))||o.optLong("finished_at",o.optLong("completed_at"))<=0)continue;
   long start=o.optLong("first_seen");if(start<=0)continue;String day=Rota77Ledger.day(start);if(day.compareTo(from)<0||day.compareTo(to)>0)continue;
   Calendar c=Calendar.getInstance();c.setTimeInMillis(start);int hour=c.get(Calendar.HOUR_OF_DAY);String history=o.optString("history_time");if(history.matches("(?:[01][0-9]|2[0-3]):[0-5][0-9]"))hour=Integer.parseInt(history.substring(0,2));
   JSONObject b=bands.getJSONObject(hour/3);boolean paid=o.has("paid_cents");long value=paid?o.optLong("paid_cents"):o.optLong("proposed_cents",o.optLong("price_cents"));b.put("income_cents",b.optLong("income_cents")+value).put("rides",b.optInt("rides")+1).put("estimated",b.optInt("estimated")+(paid?0:1));
  }return bands;
 }
 public static double carPerKm(JSONObject r){double km=r.optDouble("km");return km>0&&r.optInt("missing_km")==0&&r.optInt("cut_periods")==0?r.optLong("car_cents")/100.0/km:Double.NaN;}
}
