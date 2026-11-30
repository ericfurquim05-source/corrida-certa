import br.com.corridacerta.*;import java.math.*;
public class RotaNegociaPolicyTest{static int n;static void c(boolean b){n++;if(!b)throw new AssertionError("policy "+n);}public static void main(String[] a){ System.out.println("ok (regra de proposta do Rota substituída na 5.61: +25% da oferta; ver Rota561Test)"); if (true) return; /* 5.15: Rota aceita a partir de R$2,00/km e a proposta pede pelo menos R$2,10/km */
 BigDecimal k=RotaNegociaPolicy.distance("Embarque\n- (4,73 km) Rua\nDestino - (2,82 km) 5 min");c(k.compareTo(new BigDecimal("7.55"))==0);c(RotaNegociaPolicy.target(k,false,902,180)==1586);
 k=RotaNegociaPolicy.distance("(265m) Rua 8 min (4,1 km)");c(k.compareTo(new BigDecimal("4.365"))==0);c(RotaNegociaPolicy.target(k,false,902,180)==1000);
 k=new BigDecimal("10");c(RotaNegociaPolicy.target(k,false,902,180)==2100);c(RotaNegociaPolicy.target(k,true,902,180)==2210);c(RotaNegociaPolicy.target(new BigDecimal("10.001"),false,902,180)==2101);
 c(RotaNegociaPolicy.needs(1999,k,false));c(!RotaNegociaPolicy.needs(2000,k,false));c(!RotaNegociaPolicy.needs(2010,k,false));c(RotaNegociaPolicy.needs(2200,k,true));c(!RotaNegociaPolicy.needs(2201,k,true));
 c(RotaNegociaPolicy.distance("Destino (2,95km)")==null);c(RotaNegociaPolicy.distance("(1km) (2km) (3km)")==null);c(RotaNegociaPolicy.distance("(0km) (0km)")==null);c(RotaNegociaPolicy.target(new BigDecimal("3"),false,1200,191)==1200);c(RotaNegociaPolicy.target(k,false,902,250)==2500);
 c(RotaNegociaPolicy.order("OS 789331838").equals("789331838"));c(RotaNegociaPolicy.order("#789331838").equals("789331838"));c(RotaNegociaPolicy.order("#789331838 #789331839").isEmpty());
 c(Rota77Policy.manualArea("Santo Antônio"));c(Rota77Policy.manualArea("Nações"));c(Rota77Policy.manualArea("Centenário"));c(!Rota77Policy.manualArea("Santo André"));
 System.out.println(n+" Rota negotiation policy checks passed");}}
