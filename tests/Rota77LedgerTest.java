import br.com.corridacerta.*;
import org.json.*;
import java.nio.file.*;

public final class Rota77LedgerTest {
    static int checks;
    static void check(boolean c,String m){checks++;if(!c)throw new AssertionError(m);}
    static JSONObject find(Rota77Ledger l,String id){JSONArray a=l.snapshot().getJSONArray("offers");for(int i=0;i<a.length();i++)if(id.equals(a.getJSONObject(i).getString("id")))return a.getJSONObject(i);throw new AssertionError("missing "+id);}
    public static void main(String[] args)throws Exception{
        java.io.File dir=Files.createTempDirectory("rota-ledger-test").toFile();long now=1794170000000L;
        Rota77Ledger l=new Rota77Ledger(dir);String shift=l.startShift(now,1200,true,10000);
        check(l.activeShift()!=null,"shift starts");check(Rota77Ledger.elapsed(l.activeShift(),now+3600000)==3600000,"elapsed starts");
        l.pauseShift(now+3600000);check(Rota77Ledger.elapsed(l.activeShift(),now+7200000)==3600000,"pause excludes inactive time");
        l.resumeShift(now+7200000);check(Rota77Ledger.elapsed(l.activeShift(),now+9000000)==5400000,"resume adds only working time");
        String a=l.observe("788352499","native",now+100,1300,2);
        check(l.observe("788352499","image with extra text",now+200,1300,2).equals(a),"OS deduplicates OCR/native");
        check(l.snapshot().getJSONArray("offers").length()==1,"one logical ride");
        l.attempt(a,now+300);check("tentativa".equals(find(l,a).getString("state")),"click is attempt");
        check(l.receipt(shift)==0,"click never creates receipt");
        check(l.confirm("another-order",now+400).isEmpty(),"different order cannot confirm pending ride");
        check(l.confirm("788352499",now+500).equals(a),"matching trip state confirms");
        check("aceita".equals(find(l,a).getString("state")),"accepted is distinct");
        check(l.receipt(shift)==0,"accepted is not paid");
        l.gone(now+9000);check("aceita".equals(find(l,a).getString("state")),"accepted not expired after offer disappears");
        l.completed(a,1300,now+10000);check(l.receipt(shift)==1300,"confirmed completion counts actual payment");
        l.completed(a,1300,now+11000);check(l.receipt(shift)==1300,"repeated completion never duplicates payment");
        l.completed(a,1500,now+12000);check(l.receipt(shift)==1500,"payment correction replaces value");
        String b=l.observe("second","native",now+13000,990,1);l.manual(b,"abaixo do mínimo");
        check("manual".equals(find(l,b).getString("state")),"below min remains manual");
        l.gone(now+14000);check("manual".equals(find(l,b).getString("state")),"short UI gap does not expire");
        l.gone(now+17000);check("expirada".equals(find(l,b).getString("state")),"disappearance recorded without fake rejection");
        check(!l.canAttempt(b),"expired ride not retriggered");
        String c=l.observe("third","native",now+18000,3800,1);
        check(l.canAttempt(c),"new order eligible");l.attempt(c,now+18100);l.attempt(c,now+18200);l.attempt(c,now+18300);
        check(!l.canAttempt(c),"bounded retries persist in ledger");
        l.canceled(c,now+19000);check(l.receipt(shift)==1500,"cancel does not add paid price");
        String d=l.observe("fourth","native",now+20000,1200,2);l.completed(d,1200,now+21000);
        check(l.receipt(shift)==2700,"sum actual completions in cents");
        l.received(shift,14426);check(l.receipt(shift)==14426,"reconciled receipt replaces sum, never adds to it");
        l.expenses(shift,3520);l.odometer(shift,10100.5);
        check(Math.abs(Rota77Ledger.kilometers(l.activeShift())-100.5)<0.0001,"odometer includes full travel");
        boolean bad=false;try{l.odometer(shift,9999);}catch(IllegalArgumentException ex){bad=true;}check(bad,"odometer cannot go below start");
        l.modeChanged(0,true);check(l.activeShift().optBoolean("mixed"),"mid-shift rule change identified");
        l.endShift(now+10800000);check(l.activeShift()==null,"closed shift persists without active marker");
        Rota77Ledger reload=new Rota77Ledger(dir);check(reload.receipt(shift)==14426,"received survives process restart");
        check(reload.snapshot().getJSONArray("offers").length()==4,"orders survive restart without duplicates");
        check(!reload.canAttempt(c),"terminal state survives restart");
        check(Rota77Ledger.remaining(40000,14426)==25574,"goal progress exact cents");
        check(Rota77Ledger.remaining(40000,45000)==0,"goal remaining never negative");
        check(Rota77Ledger.allocatedFee(15000,30)==500,"fixed monthly allocation 30 days");
        check(Rota77Ledger.allocatedFee(15000,26)==577,"explicit planned-days allocation");
        check(Double.isNaN(Rota77Ledger.perHour(1300,0)),"zero work time does not invent hourly income");
        check(Double.isNaN(Rota77Ledger.perKm(1300,0)),"unknown/zero km does not invent km average");
        check(Rota77Ledger.perHour(40000,8*3600000L)==50,"received per working hour");
        check(Rota77Ledger.perKm(40000,200)==2,"received per total km");
        // Same minimum fare on a later order is a different ride.
        String s2=reload.startShift(now+20000000,1200,true,10200);
        String e=reload.observe("fifth","native",now+20000100,990,2);String f=reload.observe("sixth","native",now+20000200,990,2);
        check(!e.equals(f),"same amount never merges distinct OS");
        check(reload.receipt(s2)==0,"fresh shift does not inherit yesterday's money");
        String noid=reload.observe("","plain button",now+20010000,1300,2);
        check(reload.observe("","ocr alternative text",now+20010100,1300,2).equals(noid),"unidentified same visible offer deduplicates source");
        check(reload.confirm("",now+20100000).isEmpty(),"stale offer cannot confirm a later trip");
        // Recovery preserves the last valid backup instead of silently deleting data.
        reload.expenses(s2,0);Files.write(new java.io.File(dir,"rota77_ledger_v3.json").toPath(),"invalid".getBytes("UTF-8"));
        Rota77Ledger recovered=new Rota77Ledger(dir);check(recovered.recoveredBackup,"corrupt primary recovers backup");check(recovered.snapshot().getJSONArray("offers").length()>=6,"recovered orders remain available");
        check(new JSONObject(recovered.export()).getInt("schema")==3,"export is valid structured data");
        java.util.Calendar calendar=java.util.Calendar.getInstance();calendar.set(2026,10,8,10,0,0);long morning=calendar.getTimeInMillis();
        Rota77Ledger daily=new Rota77Ledger(Files.createTempDirectory("rota-metrics-test").toFile());
        String one=daily.startShift(morning,1200,true,10000);daily.received(one,14426);daily.expenses(one,3520);daily.odometer(one,10100);daily.endShift(morning+3600000);
        String two=daily.startShift(morning+7200000,1200,true,10100);daily.received(two,5000);daily.expenses(two,0);daily.odometer(two,10150);daily.endShift(morning+10800000);
        JSONObject metrics=daily.metrics(morning+12000000,15000,26);
        check(metrics.getLong("received_cents")==19426,"multiple shifts aggregate actual receipts once");
        check(metrics.getLong("allocated_fee_cents")==577,"daily fee allocated once, not per shift or trip");
        check(metrics.getLong("day_balance_cents")==15329,"daily expenses and one allocation");
        check(metrics.getLong("month_balance_cents")==906,"monthly full fee once without adding daily allocations");
        check(metrics.getLong("elapsed_ms")==7200000,"working time across shifts");
        check(metrics.getDouble("km")==150,"full odometer kilometers across shifts");
        check(!metrics.getBoolean("missing_km") && !metrics.getBoolean("missing_expenses"),"complete inputs identified");
        System.out.println(checks+" ledger integration checks passed");
    }
}
