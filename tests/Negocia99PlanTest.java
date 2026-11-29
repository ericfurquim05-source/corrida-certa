import br.com.corridacerta.Negocia99;
import java.util.*;
public class Negocia99PlanTest {
    static List<int[]> boxes(int n){ArrayList<int[]> b=new ArrayList<>();for(int i=0;i<n;i++)b.add(new int[]{0,i*50,500,i*50+40});return b;}
    public static void main(String[] a){
        Negocia99.smallBelowCents=1000;Negocia99.smallRateCents=220;Negocia99.maxRaisePct=200;Negocia99.negFloorCents=0;Negocia99.rateCents=185;Negocia99.nearKm=1.2;Negocia99.minCents=900;Negocia99.nearRateCents=250;
        List<String> l=Arrays.asList("Negocia • Dinheiro","R$9,77","R$1,63/km","4,95 • 45 corridas","8 min (2,9 km)","Stok Center, Res. Res M","6 min (3,1 km)","Merlyn Pousadas, Rua Padre Theodoro","Aceitar por R$9,77","R$10,26","R$10,55","R$10,75");
        List<int[]> b=boxes(l.size());
        b.set(8,new int[]{75,1820,1005,1940});b.set(9,new int[]{75,1980,310,2100});b.set(10,new int[]{335,1980,570,2100});b.set(11,new int[]{595,1980,830,2100});
        Negocia99.Plan p=Negocia99.planBoxes(l,b);
        if(p.kind!=2||p.cents!=1320)throw new AssertionError(p.kind+" "+p.cents+" "+p.why);
        if(Math.abs((p.box[0]+p.box[2])/2-972)>5||Math.abs((p.box[1]+p.box[3])/2-2040)>5)throw new AssertionError("pencil "+(p.box[0]+p.box[2])/2+","+(p.box[1]+p.box[3])/2);
        List<String> l2=new ArrayList<>(l);l2.set(10,"R$13,40");
        p=Negocia99.planBoxes(l2,b);if(p.kind!=1||p.cents!=1340)throw new AssertionError("chip "+p.kind+" "+p.cents+" "+p.why);
        List<String> l3=new ArrayList<>(l);l3.set(0,"Dinheiro");
        if(Negocia99.planBoxes(l3,b).kind!=0)throw new AssertionError("not negocia");
        List<String> l4=new ArrayList<>(l);l4.set(8,"Aceitar por R$12,00");l4.set(1,"R$12,00");
        if(Negocia99.planBoxes(l4,b).kind!=3)throw new AssertionError("already good -> accept");
        // ordem da leitura trocada e dois valores numa linha só (diagnóstico 15:58)
        List<String> l5=Arrays.asList("Negocia • Dinheiro","R$6,64","7 min (3 km)","3 min (1,9 km)","R$6,97 R$7,17","Aceitar por R$6,64","R$7,30");
        List<int[]> b5=boxes(l5.size());b5.set(4,new int[]{75,1980,570,2100});b5.set(5,new int[]{75,1820,1005,1940});b5.set(6,new int[]{595,1980,830,2100});
        p=Negocia99.planBoxes(l5,b5);
        if(p.kind!=2||p.cents!=1078)throw new AssertionError("merged "+p.kind+" "+p.cents+" "+p.why);
        int x=(p.box[0]+p.box[2])/2;if(x<852||x>1005)throw new AssertionError("pencil x "+x);
        List<String> l6=new ArrayList<>(l);l6.set(4,"3 min (800 m)");l6.set(1,"R$8,00");l6.set(8,"Aceitar por R$8,00");
        p=Negocia99.planBoxes(l6,b);if(p.kind!=1||p.cents!=1026)throw new AssertionError("near "+p.cents+" "+p.why);
        // oferta de R$10 ou mais: R$1,85/km
        List<String> l7=new ArrayList<>(l);l7.set(1,"R$10,20");l7.set(8,"Aceitar por R$10,20");
        p=Negocia99.planBoxes(l7,b);if(p.kind!=2||p.cents!=1110)throw new AssertionError("big "+p.kind+" "+p.cents+" "+p.why);
        // 5.27/5.43: R$7,90 em 2,6 km, abaixo do mínimo: pede R$10 (botão R$10,26, dentro de R$1 acima)
        List<String> l8=new ArrayList<>(l);l8.set(1,"R$7,90");l8.set(8,"Aceitar por R$7,90");l8.set(4,"4 min (1,5 km)");l8.set(6,"3 min (1,1 km)");
        Negocia99.minCents=1000; // 5.43: abaixo do mínimo (R$10) pede o mínimo
        p=Negocia99.planBoxes(l8,b);if(p.kind!=1||p.cents!=1026)throw new AssertionError("corridinha "+p.kind+" "+p.cents+" "+p.why);
        Negocia99.minCents=900;
        // Solicitações com dois cartões: o de cima já paga (aceita), o de baixo é Negocia barato (lápis)
        List<String> m=Arrays.asList("Escolha uma","Negocia","R$12,00","(3 min 1,5 km) Rua A","(5 min 4,5 km) Rua B","Aceitar por R$12,00","R$12,60","R$12,96","R$13,20",
                                     "Negocia","R$6,68","(9 min 3 km) Rua C","(5 min 2,6 km) Rua D","Aceitar por R$6,68","R$7,01","R$7,21","R$7,35");
        List<int[]> mb=new ArrayList<>();int[] ys={100,200,300,380,460,560,680,680,680,900,1000,1100,1180,1280,1400,1400,1400};int[] xs={0,0,0,0,0,0,0,260,520,0,0,0,0,0,0,260,520};
        for(int i=0;i<m.size();i++){boolean wide=m.get(i).startsWith("Aceitar")||m.get(i).startsWith("(")||m.get(i).startsWith("Esc");mb.add(new int[]{xs[i]+60,ys[i],wide?860:xs[i]+260,ys[i]+80});}
        List<Negocia99.Plan> ps=Negocia99.planAll(m,mb);
        if(ps.size()!=2||ps.get(0).kind!=3||ps.get(1).kind!=2)throw new AssertionError("multi "+ps.size()+" "+(ps.size()>0?ps.get(0).kind+" "+ps.get(0).why:"")+" / "+(ps.size()>1?ps.get(1).kind+" "+ps.get(1).why:""));
        if(ps.get(1).cents!=1232)throw new AssertionError("multi cents "+ps.get(1).cents);
        // dois cartões, o segundo "aceitar nor" ilegível: o primeiro ainda é negociado (17:12)
        List<String> q=Arrays.asList("Escolha uma","Negocia","R$12,21","(8 min 3 km) Havan","(10 min 4,7 km) Jardim do Cedro","Aceitar por R$12,21","R$12,82","R$13,19","R$13,43",
                                     "Negocia","R$6,68","(9 min 3 km) Rua C","(5 min 2,6 km) Santo Antonio","aceitar nor r6 68");
        List<int[]> qb=new ArrayList<>();int[] qy={100,200,300,380,460,560,680,680,680,900,1000,1100,1180,1280};int[] qx={0,0,0,0,0,0,0,260,520,0,0,0,0,0};
        for(int i=0;i<q.size();i++){boolean wide=q.get(i).startsWith("Aceitar")||q.get(i).startsWith("aceitar")||q.get(i).startsWith("(")||q.get(i).startsWith("Esc");qb.add(new int[]{qx[i]+60,qy[i],wide?860:qx[i]+260,qy[i]+80});}
        ps=Negocia99.planAll(q,qb);
        if(ps.size()!=2||ps.get(0).kind!=2)throw new AssertionError("fuzzy "+ps.size()+" "+ps.get(0).kind+" "+ps.get(0).why);
        // um cartão só lido, mas o texto tem os trechos do outro: usa os dois logo acima do botão
        List<String> r=Arrays.asList("Negocia","R$12,21","(8 min 3 km)","(10 min 4,7 km)","Aceitar por R$12,21","R$12,82","R$13,19","R$13,43","(9 min 3 km)","(5 min 2,6 km)");
        List<int[]> rb=new ArrayList<>();int[] ry={200,300,380,460,560,680,680,680,1100,1180};int[] rx={0,0,0,0,0,0,260,520,0,0};
        for(int i=0;i<r.size();i++){boolean wide=r.get(i).startsWith("Aceitar")||r.get(i).startsWith("(");rb.add(new int[]{rx[i]+60,ry[i],wide?860:rx[i]+260,ry[i]+80});}
        p=Negocia99.planBoxes(r,rb);if(p.kind!=2||p.cents!=1425)throw new AssertionError("near legs "+p.kind+" "+p.cents+" "+p.why);
        // mercado: refaz a conta a R$2,70/km
        Negocia99.Plan mk=Negocia99.planBoxes(l,b).replan(270);
        if(mk.kind!=2||mk.cents!=1620)throw new AssertionError("market "+mk.kind+" "+mk.cents+" "+mk.why);
        Negocia99.Plan mk3=Negocia99.planBoxes(l8,b).replan(300,1100);
        if(mk3.kind!=2||mk3.cents!=1100)throw new AssertionError("market min 11 "+mk3.kind+" "+mk3.cents+" "+mk3.why);
        Negocia99.Plan mk2=Negocia99.planBoxes(l4,b).replan(270);
        if(mk2.kind!=2||mk2.cents!=1620)throw new AssertionError("market accept->negotiate "+mk2.kind+" "+mk2.cents);
        // campo mal lido (diagnóstico 22:10–22:52)
        long[][] fv={{Negocia99.fieldValue("rs)o,2"),1020},{Negocia99.fieldValue("rs|1,0"),1100},{Negocia99.fieldValue("rs|0,6"),1060},{Negocia99.fieldValue("rs|2,5"),1250},{Negocia99.fieldValue("r$9,8"),980},{Negocia99.fieldValue("r$,3"),-1},{Negocia99.fieldValue("r$p,8"),-1}};
        for(long[] f:fv)if(f[0]!=f[1])throw new AssertionError("field "+f[0]+" != "+f[1]);
        if(Negocia99.plausible(1110,1020,1925)!=-1)throw new AssertionError("plaus 1110");
        if(Negocia99.plausible(1120,1020,1925)!=1120)throw new AssertionError("plaus 1120");
        // botões de valor não lidos: lápis pela posição do "Aceitar por"
        List<String> nb=Arrays.asList("Negocia","R$9,77","(8 min 2,9 km)","(6 min 3,1 km)","Aceitar por R$9,77");
        List<int[]> nbb=Arrays.asList(new int[]{60,800,300,860},new int[]{60,900,400,1000},new int[]{60,1400,600,1460},new int[]{60,1540,600,1600},new int[]{73,1818,1005,1943});
        p=Negocia99.planBoxes(nb,nbb);
        if(p.kind!=0)throw new AssertionError("no chips -> no tap "+p.kind+" "+p.why);
        // máximo da 99: o dobro da oferta
        if(Negocia99.maxAsk(977)!=1950)throw new AssertionError("cap 977");
        List<String> c2=new ArrayList<>(l);c2.set(1,"R$6,00");c2.set(8,"Aceitar por R$6,00");
        p=Negocia99.planBoxes(c2,b);if(p.kind!=2||p.cents!=1200)throw new AssertionError("capped "+p.kind+" "+p.cents+" "+p.why);
        // 4.90: teto +30% e piso R$1,80/km para negociar
        Negocia99.maxRaisePct=30;Negocia99.negFloorCents=180;Negocia99.minCents=900;
        List<String> r1=new ArrayList<>(l);r1.set(1,"R$9,77");r1.set(8,"Aceitar por R$9,77"); // 6 km, 1,63/km -> +30% = 12,70 (2,12/km)
        p=Negocia99.planBoxes(r1,b);if(p.kind!=2||p.cents!=1280)throw new AssertionError("raise30 "+p.kind+" "+p.cents+" "+p.why);
        List<String> r2=new ArrayList<>(l);r2.set(1,"R$7,00");r2.set(8,"Aceitar por R$7,00"); // 6 km, 1,17/km -> +30% = 9,10 (1,52/km) < 1,80
        p=Negocia99.planBoxes(r2,b);if(p.kind==0||p.cents<900||p.cents>1100)throw new AssertionError("5.43/5.47 abaixo do mínimo pede o mínimo (e o R$/km) "+p.kind+" "+p.cents+" "+p.why);
        // 5.22: perto também respeita o teto de %: R$10,62, busca 0,47 + 7,2 km, perto R$2,80/km -> +40% = R$14,90
        Negocia99.nearKm=1.5;Negocia99.nearRateCents=280;Negocia99.minCents=1200;Negocia99.maxRaisePct=40;
        List<String> e1=new ArrayList<>(l);e1.set(1,"R$10,62");e1.set(8,"Aceitar por R$10,62");e1.set(4,"2 min (470 m)");e1.set(6,"12 min (7,2 km)");
        p=Negocia99.planBoxes(e1,b);if(p.kind!=2||p.cents!=1490)throw new AssertionError("near respects % cap "+p.kind+" "+p.cents+" "+p.why);
        Negocia99.idleNow=true;Negocia99.encaixeOn=true;Negocia99.encaixeRateCents=180;
        p=Negocia99.planBoxes(e1,b);if(p.kind!=2||p.cents!=1490)throw new AssertionError("encaixe must not lower ask "+p.kind+" "+p.cents+" "+p.why);
        Negocia99.idleNow=false;
        System.out.println("ok");
    }
}
