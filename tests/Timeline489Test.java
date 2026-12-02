import br.com.corridacerta.DayTimeline;
import br.com.corridacerta.Negocia99;
import org.json.*;
import java.util.*;
public class Timeline489Test {
    public static void main(String[] a) throws Exception {
        long d0 = 1795100000000L;
        JSONArray o = new JSONArray();
        o.put(new JSONObject().put("platform","99").put("state","concluída").put("confirmed_at", d0+3600000).put("finished_at", d0+4200000).put("paid_cents", 1200)); // 10 min
        o.put(new JSONObject().put("platform","99").put("state","concluída").put("confirmed_at", d0+5400000).put("finished_at", d0+6000000).put("paid_cents", 1500)); // parado 20 min
        o.put(new JSONObject().put("platform","99").put("state","concluída").put("confirmed_at", d0+6000000+3600000).put("finished_at", d0+6000000+4200000).put("paid_cents", 1000)); // pausa 60 min
        o.put(new JSONObject().put("platform","99").put("state","concluída").put("confirmed_at", d0+6000000+3600000).put("finished_at", d0+6000000+4210000).put("paid_cents", 1000)); // duplicada
        DayTimeline.Day d = DayTimeline.build(new JSONObject().put("offers", o), d0);
        if (d.rides.size() != 3) throw new AssertionError("rides " + d.rides.size());
        if (d.idleMs != 20*60000L || d.pauseMs != 60*60000L || d.busyMs != 30*60000L) throw new AssertionError(d.idleMs+" "+d.pauseMs+" "+d.busyMs);
        if (Math.abs(d.perHour() - 44.4) > 0.01) throw new AssertionError("ph " + d.perHour());
        // encaixe: parado -> R$1,80/km
        Negocia99.smallBelowCents=1000;Negocia99.smallRateCents=220;Negocia99.minCents=900;
        List<String> l=Arrays.asList("Negocia • Dinheiro","R$11,00","R$1,83/km","(8 min 2,9 km)","Stok","(6 min 3,1 km)","Merlyn","Aceitar por R$11,00","R$11,55","R$11,88","R$12,10");
        List<int[]> b=new ArrayList<>();for(int i=0;i<l.size();i++)b.add(new int[]{0,i*50,500,i*50+40});
        b.set(7,new int[]{75,1820,1005,1940});b.set(8,new int[]{75,1980,310,2100});b.set(9,new int[]{335,1980,570,2100});b.set(10,new int[]{595,1980,830,2100});
        Negocia99.idleNow=false; Negocia99.Plan p=Negocia99.planBoxes(l,b);
        if (p.kind==3) throw new AssertionError("should not accept without encaixe");
        Negocia99.idleNow=true; p=Negocia99.planBoxes(l,b);
        if (p.kind==0) throw new AssertionError("5.82: parado, corrida abaixo de R$15 a menos de R$2,00/km: negocia, não ignora "+p.kind+" "+p.why);
        Negocia99.idleNow=false;
        System.out.println("ok");
    }
}
