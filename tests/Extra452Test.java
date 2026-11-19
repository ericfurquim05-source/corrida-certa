import br.com.corridacerta.*;
import java.nio.file.Files;
/** 4.52: gasto extra num dia entra nos custos daquele dia. */
public class Extra452Test {
    static int n; static void ok(boolean b,String m){n++;if(!b)throw new AssertionError(m);}
    public static void main(String[] a) throws Exception {
        java.io.File dir=Files.createTempDirectory("e452").toFile();
        long now=Rota77Finance.time("2026-11-19")+12*3600000L;
        Rota77Finance f=new Rota77Finance(dir,now,15000);
        f.configure("2026-11-05","2026-11-05",101160,589,1.0,11.5,15000);
        Rota77Ledger l=new Rota77Ledger(Files.createTempDirectory("e452l").toFile());
        long before=f.day("2026-11-18",l).optLong("cost_cents");
        f.addExtra("2026-11-18",75000,"multa devolução");
        ok(f.extras("2026-11-18")==75000,"guardado");
        ok(f.day("2026-11-18",l).optLong("cost_cents")==before+75000,"entra no custo do dia");
        ok(f.day("2026-11-17",l).optLong("extra_cents")==0,"outro dia não muda");
        f.removeExtra("2026-11-18",0); ok(f.extras("2026-11-18")==0,"apagado");
        try{f.addExtra("2026-11-18",0,"");ok(false,"zero");}catch(IllegalArgumentException e){ok(true,"");}
        System.out.println(n+" extra cost checks passed");
    }
}
