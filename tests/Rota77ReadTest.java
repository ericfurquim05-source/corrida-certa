import br.com.corridacerta.*;import java.util.*;
public class Rota77ReadTest{
 static int n;static void ok(boolean b,String s){n++;if(!b)throw new AssertionError(s);}
 public static void main(String[] a){
 ok(Rota77Policy.isAccept("Aceitar corrida #788702096"),"order suffix");
 ok(Rota77Policy.isAccept("Aceitar por R$ 13,00 (5)"),"original button");
 ok(Rota77Policy.isAccept("Aceitar por R$ 13,00 #788702096"),"fare with order");
 ok(Rota77Policy.buttonFareCents("Aceitar por R$ 13,00 #788702096")==1300,"fare parsed");
 ok(!Rota77Policy.isAccept("Quero aceitar corrida"),"not narrative");
 ok(!Rota77Policy.isAccept("Aceitar por R$13,00 14,00"),"not counteroffers");
 ok(Rota77Policy.liveOffer(Arrays.asList("Recusar","R$ 15,00","R$ 2,03/km","OS 788684934")),"read independent from exact button");
 ok(!Rota77Policy.liveOffer(Arrays.asList("Histórico de ganhos","R$ 15,00","R$ 2,03/km","OS 788684934")),"history not offer");
 ok(!Rota77Policy.liveOffer(Arrays.asList("Recusar","R$ 2,03/km")),"incomplete not live");
 ok(!Rota77Policy.eligible(900,901,2.50,180),"fare boundary");ok(Rota77Policy.eligible(999,901,2.5,180),"user example");ok(!Rota77Policy.eligible(4330,901,1.79,180),"rate floor");
 System.out.println(n+" reading regression checks passed");
 }
}
