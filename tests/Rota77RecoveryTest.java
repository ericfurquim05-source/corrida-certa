import br.com.corridacerta.Rota77Policy;
import java.util.Arrays;
public class Rota77RecoveryTest {
 static int count;
 static void check(boolean value){count++;if(!value)throw new AssertionError("recovery "+count);}
 public static void main(String[] args){
  check(!Rota77Policy.offerEvidence(Arrays.asList("77Promo X Economia, Negocia 77","R$ 73,16","R$ 0,00","Taxa de aceitação")));
  check(!Rota77Policy.offerEvidence(Arrays.asList("Taxa de recusa","Corrida aceita","R$ 0,00")));
  check(Rota77Policy.offerEvidence(Arrays.asList("Aceitar corrida")));
  check(Rota77Policy.offerEvidence(Arrays.asList("Aceitar por R$ 15,90")));
  check(Rota77Policy.offerEvidence(Arrays.asList("Recusar")));
  check(Rota77Policy.offerEvidence(Arrays.asList("R$ 2,54 por km")));
  check(Rota77Policy.offerEvidence(Arrays.asList("R$ 2,54/km")));
  check(Rota77Policy.needsImageFallback(false,true,false));
  check(Rota77Policy.needsImageFallback(true,false,false));
  check(!Rota77Policy.needsImageFallback(false,true,true));
  check(!Rota77Policy.needsImageFallback(false,false,false));
  check(!Rota77Policy.eligible(901,902,2.50,191));
  check(!Rota77Policy.eligible(1500,902,1.90,191));
  check(Rota77Policy.eligible(902,902,1.91,191));
  check(!Rota77Policy.eligible(902,902,Double.NaN,191));
  check(Rota77Policy.manualArea("Embarque - Nações"));
  check(Rota77Policy.manualArea("Destino - nacoes, Lajeado"));
  check(Rota77Policy.manualArea("1º destino - Centenário"));
  check(Rota77Policy.manualArea("CENTENARIO"));
  check(Rota77Policy.manualArea("Santo Antônio"));
  check(!Rota77Policy.manualArea("Santo André"));
  check(!Rota77Policy.manualArea("Doações - Centro"));
  System.out.println(count+" recovery checks passed");
 }
}
