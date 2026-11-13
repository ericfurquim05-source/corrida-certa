import br.com.corridacerta.*;
public class Rota77FloorTest {
 static int n;static void check(boolean b){n++;if(!b)throw new AssertionError("floor check "+n);}
 public static void main(String[] args){
  for(long fare:new long[]{0,800,1199,1200,1600,3800,100000})for(long min:new long[]{0,1200,2000})for(long rateMin:new long[]{0,100,170,200}){
   for(double rate:new double[]{Double.NaN,Double.POSITIVE_INFINITY,Double.NEGATIVE_INFINITY,-1,0,1.32,1.49,1.4999})check(!Rota77Policy.eligible(fare,min,rate,rateMin));
  }
  check(!Rota77Policy.eligible(1600,1200,1.50,170));check(!Rota77Policy.eligible(990,1200,1.50,170));check(!Rota77Policy.eligible(990,1200,1.70,170));
  check(!Rota77Policy.eligible(1600,1200,1.49999999999999,170));check(!Rota77Policy.eligible(-1,0,2,170));
  System.out.println(n+" mandatory-floor checks passed");
 }
}
