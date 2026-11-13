import br.com.corridacerta.*;
public class Rota77ButtonFormatsTest{
 public static void main(String[] a){int n=0;for(String s:new String[]{"Aceitar R$ 13,00","Aceitarpor R$13,00 ( 5 )","Aceitar corrida 00:05","Aceitar porR$ 13,00","Aceitar por R$ 13,00 (5)"}){if(!Rota77Policy.isAccept(s))throw new AssertionError(s);n++;}for(String s:new String[]{"Aceitar R$13,00 14,00","Eu quero aceitar corrida","Aceitar ou recusar"}){if(Rota77Policy.isAccept(s))throw new AssertionError(s);n++;}if(Rota77Policy.buttonFareCents("Aceitar R$ 13,00")!=1300)throw new AssertionError("fare");System.out.println((n+1)+" button-format checks passed");}
}
