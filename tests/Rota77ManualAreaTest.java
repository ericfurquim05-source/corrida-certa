import br.com.corridacerta.*;import java.nio.file.*;
public class Rota77ManualAreaTest{
 static int n;static void ok(boolean b,String m){n++;if(!b)throw new AssertionError(m);}
 public static void main(String[] args)throws Exception{
 for(String s:new String[]{"Destino: Bairro Santo Antônio","SANTO ANTONIO","Busca Santo Antônio, 123","Santo\nAntônio","Rua Santo-Antonio","Santo   Antônio","santo\u00a0antônio"})ok(Rota77Policy.manualArea(s),"Área especial: "+s);
 for(String s:new String[]{null,"","Santos Antônio","Santo Antonios","Antônio Santo","São Cristóvão","R$1,80/km"})ok(!Rota77Policy.manualArea(s),"unrelated "+s);
 java.io.File d=Files.createTempDirectory("manual-area").toFile();Rota77Ledger l=new Rota77Ledger(d);String id=l.observe("30001","offer",1000,3800,2);ok(l.canAttempt(id),"normal offer eligible to attempt");l.blockArea(id);ok(!l.canAttempt(id),"area blocks even high fare");l.attempt(id,1001);ok(l.snapshot().getJSONArray("offers").getJSONObject(0).optInt("attempts")==0,"blocked no command");l.observe("30001","short OCR no area",1100,3800,2);ok(l.areaBlocked(id),"short reread cannot clear block");l=new Rota77Ledger(d);ok(!l.canAttempt(id),"restart retains same ride block");String other=l.observe("30002","new offer",1200,3800,2);ok(l.canAttempt(other),"distinct OS unaffected");ok(l.production(1300,null).getInt("count")==0,"manual area never goal without finishing");
 System.out.println(n+" manual-area checks passed");
 }
}
