import br.com.corridacerta.Negocia99;
import java.util.*;
public class Pop496Test {
    public static void main(String[] a) {
        Negocia99.minCents=1000;Negocia99.smallRateCents=210;Negocia99.nearRateCents=230;Negocia99.nearKm=1.5;Negocia99.smallBelowCents=2000;Negocia99.rateCents=190;
        List<String> l=Arrays.asList("X Não afeta a TA","Pgto. no app","R$8,50","R$1,45/km","R$3,72 por embarque distante incl.","5,00 • 17 corridas","7 min (3,3 km)","RESIDENCIAL MODENA","5 min (2,6 km)","EMEI Sonho de criança");
        List<int[]> b=new ArrayList<>();for(int i=0;i<l.size();i++)b.add(new int[]{0,i*100,800,i*100+60});
        List<Negocia99.Plan> ps=Negocia99.planAll(l,b);
        Negocia99.Plan p=ps.get(0);
        if(p.kind!=0||!p.why.startsWith("abaixo da regra e sem Negocia"))throw new AssertionError(p.why);
        List<String> l2=Arrays.asList("Dinheiro","R$8,30","R$1,49/km","R$2,23 por espera longa incl.","4,98 • 532 corridas","6 min (1,7 km)","Rua Cristiano Grün","6 min (3,9 km)","R. Felippe Schneider");
        List<int[]> b2=new ArrayList<>();for(int i=0;i<l2.size();i++)b2.add(new int[]{0,i*100,800,i*100+60});
        p=Negocia99.planAll(l2,b2).get(0);
        if(p.kind!=0||!p.why.startsWith("abaixo da regra e sem Negocia"))throw new AssertionError("x-only "+p.why);
        System.out.println("ok "+p.why);
    }
}
