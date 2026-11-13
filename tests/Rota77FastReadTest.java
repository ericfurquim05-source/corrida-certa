import br.com.corridacerta.*;import java.util.*;import java.nio.file.*;
public class Rota77FastReadTest{
 static int n;static void ok(boolean b,String m){n++;if(!b)throw new AssertionError(m);}
 public static void main(String[] args)throws Exception{
 for(String s:new String[]{"R$ 1,99 por km","R$ 2,40 por km","R$1,99/km","R$ 1,99 POR KM","R$ 7,99 R$ 1,99 por km"}){double rate=Rota77Policy.rateLabel(s);ok(rate>1.9,"rate parsed "+s);ok(!Rota77Policy.eligible(799,901,rate,180),"small offer remains manual under new rule");}
 ok(!Rota77Policy.eligible(1650,1200,Rota77Policy.rateLabel("R$ 1,13 por km"),160),"larger fare low rate still blocked");ok(!Rota77Policy.eligible(759,1200,1.58,160),"user's 1.60 setting retained");ok(Double.isNaN(Rota77Policy.uniqueRate(Arrays.asList("R$1,13/km","R$2,55 por km"))),"conflict not accepted");
 for(String s:new String[]{"#788605749","Aceitar corrida #788605749","OS: 788605749","OS #788605749","OS 788605749 #788605749"})ok(Rota77App.order(s).equals("788605749"),"same order "+s);
 ok(Rota77App.order("OS 788605749 #788605750").isEmpty(),"conflicting order rejected");ok(Rota77App.order("BR-386, 5651 799").isEmpty(),"street numbers not ride IDs");
 Rota77Policy.Gate g=new Rota77Policy.Gate();ok(g.allows("a",0),"immediate");g.attempted(0);ok(!g.allows("a",499),"no click spam");ok(g.allows("a",500),"bounded retry at 500ms");g.attempted(500);ok(g.allows("b",501),"new offer no inherited delay");g.attempted(501);ok(g.allows("b",1001),"second");g.attempted(1001);ok(g.allows("b",1501),"third");g.attempted(1501);ok(!g.allows("b",2001),"persistent max attempts gate");
 Rota77Ledger l=new Rota77Ledger(Files.createTempDirectory("decision").toFile());String id=l.observe("788605749","offer",1000,799,2);l.attempt(id,1100,799,1.99,"accessibility");l.actionResult(id,1120,"accessibility_action_accepted");org.json.JSONObject o=l.snapshot().getJSONArray("offers").getJSONObject(0);ok(o.optLong("checked_rate_cents")==199,"actual decision rate retained");ok(o.optLong("decision_delay_ms")==100,"decision pipeline timing");ok(o.optString("action_result").equals("accessibility_action_accepted"),"action acknowledgement separate");ok(l.production(1200,null).getInt("count")==0,"telemetry never creates completion");l.blockArea(id);l.attempt(id,1600,799,1.99,"image");ok(l.snapshot().getJSONArray("offers").getJSONObject(0).optInt("attempts")==1,"new attempt path honors area block");
 System.out.println(n+" diagnostic/fast-read checks passed");
 }
}
