import br.com.corridacerta.*;import java.nio.file.*;
public class Rota77CombinedRuleTest{
 static int n;static void ok(boolean b,String m){n++;if(!b)throw new AssertionError(m);}
 public static void main(String[] a)throws Exception{
  for(long fare:new long[]{0,799,899,900,901,950,999,1000,1200,2000,100000})for(double rate:new double[]{0,1.13,1.49,1.50,1.60,1.79,1.80,2.50,Double.NaN,Double.POSITIVE_INFINITY})ok(Rota77Policy.eligible(fare,901,rate,180)==(fare>=901 && Double.isFinite(rate) && rate>=1.8),"joint rule "+fare+" "+rate);
  ok(Rota77Policy.eligible(999,901,2.5,180),"user 9.99 at 2.50");ok(!Rota77Policy.eligible(900,901,2.5,180),"strictly above 9");ok(!Rota77Policy.eligible(4330,901,1.79,180),"high fare never overrides rate");ok(!Rota77Policy.eligible(999,901,Double.NaN,180),"unknown rate");ok(!Rota77Policy.eligible(-1,901,2.5,180),"unknown fare");
  ok(Rota77Policy.manualArea("Santo Antônio"),"area accents");ok(Rota77Policy.manualArea("santo antonio"),"area plain");
  Rota77Ledger l=new Rota77Ledger(Files.createTempDirectory("joint").toFile());l.startShift(1000,901,true,0,180);ok(l.activeShift().getString("mode").equals("conjunta 901 180 piso150"),"strategy persisted");l.modeChanged(1000,true,180);ok(l.activeShift().optBoolean("mixed"),"mode change");
  System.out.println(n+" joint-rule checks passed");
 }
}
