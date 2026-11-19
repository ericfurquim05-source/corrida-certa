import br.com.corridacerta.*;
import java.nio.file.Files;
import org.json.JSONObject;
/** 4.48: corrigir consumo de um período passado muda só aqueles dias. */
public class Recost448Test {
    static int n; static void ok(boolean b,String m){n++;if(!b)throw new AssertionError(m);}
    public static void main(String[] a) throws Exception {
        java.io.File dir=Files.createTempDirectory("r448").toFile();
        long now=Rota77Finance.time("2026-11-18")+12*3600000L;
        Rota77Finance f=new Rota77Finance(dir,now,15000);
        f.configure("2026-11-05","2026-11-05",101160,589,1.0,11.5,15000);
        f.record("2026-11-10",20000,0,0,200,0);
        f.configure("2026-11-18","2026-11-05",147000,169,1.0,7.4,15000);
        int days=f.recostFuel("2026-11-05","2026-11-17",589,9.0);
        ok(days==1,"1 dia fechado corrigido");
        ok(Math.abs(f.profile("2026-11-12").getDouble("tank_km")-9.0)<1e-9,"perfil do período com 9 km/l");
        ok(Math.abs(f.profile("2026-11-18").getDouble("tank_km")-7.4)<1e-9 && f.profile("2026-11-18").getLong("tank_cents")==169,"carro novo não mudou");
        ok(Math.abs(f.profile("2026-11-04").getDouble("tank_km")-11.5)<1e-9 || f.profile("2026-11-04").getString("effective").equals("2026-11-05"),"antes do período fica como estava");
        long gas=Rota77Finance.fuel(200,f.entry("2026-11-10").getJSONObject("costs"));
        ok(Math.abs(gas-Math.round(200*589/9.0))<=1,"gasolina do dia 10 refeita: "+gas);
        try{f.recostFuel("2026-11-17","2026-11-05",589,9);ok(false,"datas invertidas");}catch(IllegalArgumentException e){ok(true,"");}
        // 4.54: aluguel também, e fechamento por período dentro do intervalo
        f.putPeriod("p1","2026-11-05","2026-11-09",50000,0,0,20000,60000,500,true);
        f.recostCar("2026-11-05","2026-11-17",101160,589,9.0);
        ok(f.profile("2026-11-17").getLong("weekly_cents")==101160,"aluguel do Mobi no dia 17");
        ok(f.profile("2026-11-18").getLong("weekly_cents")==147000,"elétrico a partir do 18 continua");
        org.json.JSONObject per=f.periods().getJSONObject(0);
        ok(per.getLong("fuel_cents")==Math.round(500*589/9.0),"gasolina do período refeita: "+per.getLong("fuel_cents"));
        System.out.println(n+" recost checks passed");
    }
}
