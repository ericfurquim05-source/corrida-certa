import br.com.corridacerta.*;import java.nio.file.*;import java.util.*;import org.json.*;
public class Rota77DailyUpdateTest{
 static int n;static void ok(boolean b,String s){n++;if(!b)throw new AssertionError(s);}
 public static void main(String[] a)throws Exception{
 TimeZone.setDefault(TimeZone.getTimeZone("America/Sao_Paulo"));long day=Rota77Finance.time("2026-11-10");
 java.io.File dir=Files.createTempDirectory("daily-update").toFile();Rota77Ledger l=new Rota77Ledger(dir);
 String id=l.observe("788887590","old offer",day-10000,799,2);l.completed(id,2300,day);l.importRequestedMorning();JSONObject p=l.production(day,null);ok(p.optLong("estimated_cents")==4688,"correct total");ok(p.optInt("count")==3,"three rides");ok(l.snapshot().getJSONArray("offers").length()==3,"no duplicate existing ride");
 l.importRequestedMorning();ok(l.snapshot().getJSONArray("offers").length()==3,"idempotent import");Rota77Ledger reopened=new Rota77Ledger(dir);reopened.importRequestedMorning();ok(reopened.production(day,null).optLong("estimated_cents")==4688,"restart retains correction");
 JSONObject old=l.snapshot().getJSONArray("offers").getJSONObject(0);ok(old.optLong("paid_cents")==700,"requested seven");ok(old.optLong("receipt_before_print_correction_cents")==2300,"audit retained");ok(!l.claimAcceptSound(id,day),"manual completed import never sounds");
 Rota77Finance f=new Rota77Finance(dir,day,15000);f.odometer("2026-11-10",10597,Double.NaN);ok(f.odometer("2026-11-10").optDouble("start")==10597,"start only");ok(!f.odometer("2026-11-10").has("end"),"no invented final");ok(!f.day("2026-11-10",l).optBoolean("km_known"),"pending km");
 f.record("2026-11-10",4688,1000,0,180,0);f.odometer("2026-11-10",10597,10797);JSONObject d=f.day("2026-11-10",l);ok(d.optDouble("km")==200,"odometer difference");ok(d.optLong("income_cents")==5688,"income kept");ok(d.optLong("fuel_cents")==Rota77Finance.fuel(200,d.getJSONObject("costs")),"fuel recalculated");
 Rota77Finance f2=new Rota77Finance(dir,day,15000);ok(f2.day("2026-11-10",l).getJSONObject("odometer").optDouble("end")==10797,"readings survive restart");
 boolean bad=false;try{f2.odometer("2026-11-10",10797,10597);}catch(IllegalArgumentException e){bad=true;}ok(bad,"reverse rejected");ok(f2.day("2026-11-10",l).optDouble("km")==200,"bad update preserves valid entry");
 f2.record("2026-11-10",4688,1000,0,150,0);ok(!f2.odometer("2026-11-10").has("end"),"manual total replaces pair explicitly");ok(f2.day("2026-11-10",l).optDouble("km")==150,"manual total honored");
 String auto=l.observe("new","new",day+10000,1200,2);l.attempt(auto,day+10010,1200,2,"accessibility");l.sent(auto,day+10020);ok(!l.claimAcceptSound(auto,day+10030),"command alone silent");l.confirm("new",day+10100);ok(l.claimAcceptSound(auto,day+10110),"confirmed automatic sounds");ok(!l.claimAcceptSound(auto,day+10120),"no repeat");ok(!new Rota77Ledger(dir).claimAcceptSound(auto,day+10130),"no repeat restart");ok(l.production(day,null).optInt("count")==3,"accept sound does not count goal");
 System.out.println(n+" daily odometer, corrections and sound checks passed");
 }
}
