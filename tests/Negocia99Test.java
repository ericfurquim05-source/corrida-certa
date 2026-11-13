import br.com.corridacerta.Negocia99Policy;import java.math.BigDecimal;
public class Negocia99Test{
 static int n;static void check(boolean b){n++;if(!b)throw new AssertionError("99 case "+n);}
 public static void main(String[] args){
 BigDecimal km=Negocia99Policy.distance("3 min (265 m) Rua Osvaldo Cruz, 46\n8 min (4,1 km) UPA");check(km.compareTo(new BigDecimal("4.365"))==0);check(Negocia99Policy.target(km)==1000);check(Negocia99Policy.target(new BigDecimal("10"))==1900);check(Negocia99Policy.target(new BigDecimal("10.001"))==1901);
 check(Negocia99Policy.distance("8 min (4,1 km)")==null);check(Negocia99Policy.distance("3 min (265 m) 8 min (4,1km) 2 min (1km)")==null);check(Negocia99Policy.amount("R$ 19,00")==1900);check(Negocia99Policy.amount("R$6,6")==660);check(Negocia99Policy.amount("19,001")==-1);check(Negocia99Policy.input(1900).equals("19,00"));check(Negocia99Policy.flag(1.6,false,2)==1);check(Negocia99Policy.flag(1.8,false,2)==1);check(Negocia99Policy.flag(1.81,false,2)==2);check(Negocia99Policy.flag(3,true,2)==-1);check(Negocia99Policy.flag(Double.NaN,false,2)==-1);System.out.println(n+" 99 policy checks passed");
 }
}
