import br.com.corridacerta.*;
public final class Rota77ConfigTest{
 static int checks;static void check(boolean c,String m){checks++;if(!c)throw new AssertionError(m);}
 public static void main(String[] args){
 check(Rota77Policy.autoFare(990,0),"all mode");check(!Rota77Policy.autoFare(-1,0),"all still requires price");check(Rota77Policy.autoFare(1200,1200),"minimum inclusive");check(!Rota77Policy.autoFare(1199,1200),"manual below minimum");check(Rota77Policy.autoFare(3800,1300),"new setting applies");check(!Rota77Policy.autoFare(1299,1300),"updated threshold");
 check(Rota77App.parseAmount("12,00")==1200,"Brazilian input");check(Rota77App.parseAmount("12.50")==1250,"decimal input");check(Rota77App.parseAmount("0")==0,"zero means all");boolean bad=false;try{Rota77App.parseAmount("-1");}catch(Exception e){bad=true;}check(bad,"negative rejected");bad=false;try{Rota77App.parseAmount("12,999");}catch(Exception e){bad=true;}check(bad,"no silent sub-cent rounding");check(Rota77App.order("OS 788352499").equals("788352499"),"backend identity from screenshot");check(Rota77App.order("OS\n788352499").equals("788352499"),"multiline identity");check(Rota77App.modeLabel("mínimo 1200").contains("12,00"),"human mode label");
 System.out.println(checks+" configuration checks passed");}
}
