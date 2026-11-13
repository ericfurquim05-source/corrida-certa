package br.com.corridacerta;
import org.json.*;import java.util.*;
/** Presentation data only. Does not change receipt or acceptance rules. */
public final class DashboardData {
 public static long otherIncome(JSONObject row){return row.optLong("other_income_cents")-row.optLong("uber_cents");}
 public static boolean matches(JSONObject o,int platform){String app=o.optString("platform","rota");return platform==0||platform==2&&"99".equals(app)||platform==3&&"uber".equals(app)||platform==1&&!"99".equals(app)&&!"uber".equals(app);}
 public static long revenue(JSONObject row,int platform){return row.optLong(platform==1?"rota_cents":platform==2?"other99_cents":platform==3?"uber_cents":"income_cents");}
 public static JSONObject filtered(JSONObject all,int platform){JSONArray a=new JSONArray(),src=all.getJSONArray("offers");for(int i=0;i<src.length();i++)if(matches(src.getJSONObject(i),platform))a.put(src.getJSONObject(i));return new JSONObject().put("offers",a);}
 public static long end(JSONObject o){return o.optLong("finished_at",o.optLong("completed_at"));}
 public static long fare(JSONObject o){return o.optLong("paid_cents",o.optLong("proposed_cents",o.optLong("price_cents")));}
 public static JSONArray rides(JSONObject all,int platform,int state,String from,String to){ArrayList<JSONObject> a=new ArrayList<>();JSONArray src=all.getJSONArray("offers");for(int i=0;i<src.length();i++){JSONObject o=src.getJSONObject(i);if(!matches(o,platform)||"cancelada".equals(o.optString("state")))continue;boolean done=end(o)>0,accepted=o.has("confirmed_at"),sent=o.has("click_sent_at")||o.has("proposal_sent_at");if(state==0&&!done||state==1&&(done||!accepted)||state==2&&(done||accepted||!sent||"expirada".equals(o.optString("state"))))continue;long at=done?end(o):o.optLong("first_seen");String d=Rota77Ledger.day(at);if(d.compareTo(from)>=0&&d.compareTo(to)<=0)a.add(o);}Collections.sort(a,(x,y)->Long.compare(end(y)>0?end(y):y.optLong("first_seen"),end(x)>0?end(x):x.optLong("first_seen")));JSONArray result=new JSONArray();for(JSONObject o:a)result.put(o);return result;}
 public static double totalKm(JSONObject o){double n=o.optDouble("total_km",Double.NaN);if(n>0&&Double.isFinite(n))return n;double[] d=Receipt99.distances(o.optString("fingerprint"));return d==null?Double.NaN:d[0]+d[1];}
 public static int color(JSONObject o){double km=totalKm(o),rate=fare(o)/100.0/km;int band=FareColors.band(rate,!Double.isFinite(km)||km<=0);return band==1?0xffa36900:FareColors.color(band);}

 /** At most twelve contiguous buckets; grouped settlements remain grouped. */
 public static JSONArray chart(JSONObject summary,int platform){JSONArray rows=summary.getJSONArray("rows"),valid=new JSONArray(),out=new JSONArray();for(int i=0;i<rows.length();i++)if(!rows.getJSONObject(i).optBoolean("cut"))valid.put(rows.getJSONObject(i));int step=Math.max(1,(valid.length()+11)/12);for(int i=0;i<valid.length();i+=step){long sum=0;String first=valid.getJSONObject(i).optString("label"),last=first;for(int j=i;j<Math.min(valid.length(),i+step);j++){JSONObject r=valid.getJSONObject(j);sum+=revenue(r,platform);last=r.optString("label");}out.put(new JSONObject().put("label",first.equals(last)?first:first+" a "+last).put("cents",sum));}return out;}
}
