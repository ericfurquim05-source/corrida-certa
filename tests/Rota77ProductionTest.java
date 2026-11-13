import br.com.corridacerta.*;import java.nio.file.*;import java.io.*;
public class Rota77ProductionTest{
 static int n;static void ok(boolean b,String m){n++;if(!b)throw new AssertionError(m);}
 public static void main(String[] args)throws Exception{
 long t=1794211200000L;File d=Files.createTempDirectory("finish").toFile();Rota77Ledger l=new Rota77Ledger(d);
 String a=l.observe("10001","a",t,1600,2);l.sent(a,t+1);l.rate(a,2);ok(l.production(t+2,null).getInt("count")==0,"sent never goal");
 l.trackTrip("10001",t+100);ok(l.production(t+101,null).getInt("count")==0,"trip never goal");l.finishRequested(t+200);ok(l.production(t+201,null).getInt("count")==0,"finish click never goal");
 ok(l.finishScreen("99999",t+300,"rating").isEmpty(),"different order blocked");ok(l.finishScreen("",t+300,"rating").equals(a),"linked active trip rating accepted");
 ok(l.production(t+301,null).getLong("estimated_cents")==1600,"rating counts fare");ok(l.production(t+301,null).getInt("count")==1,"one finished");l.finishScreen("10001",t+302,"rating");ok(l.production(t+303,null).getInt("count")==1,"repeated rating dedup");
 l=new Rota77Ledger(d);ok(l.production(t+400,null).getInt("count")==1,"restart retained");l.canceled(a,t+401);ok(l.production(t+402,null).getInt("count")==0,"cancel excludes");
 String b=l.observe("10002","b",t+500,3800,2);l.sent(b,t+501);ok(l.finishScreen("",t+502,"rating").isEmpty(),"no active matching trip not guessed");ok(l.finishScreen("10002",t+503,"rating").equals(b),"exact OS binds rating to sent trip");ok(l.production(t+504,null).getLong("estimated_cents")==3800,"same order value");
 String c=l.observe("10003","c",t+600,1300,2);l.sent(c,t+601);l.trackTrip("10003",t+602);l=new Rota77Ledger(d);ok(l.finishScreen("",t+603,"rating").equals(c),"active survives restart");
 String e=l.observe("10004","e",t+700,990,2);l.sent(e,t+701);l.trackTrip("10004",t+702);/* 4.20: única corrida ativa, sem outra aceita depois, é finalizada mesmo com a tela de viagem fora de vista (Maps/Waze). */ok(l.finishScreen("",t+121000,"rating").equals(e),"single active trip is attributed even when the trip screen was out of view");
 ok(l.production(t+86400000,null).getInt("count")==0,"day rollover");
 for(String label:new String[]{"Avaliar cliente","Avaliar passageiro","Avalie o passageiro","Avaliação do passageiro","Dar nota ao cliente","Mapa\nAvaliar cliente\nEnviar"})ok(Rota77Policy.isFinishScreen(label),"rating label "+label);
 for(String label:new String[]{"Finalizar corrida","Cobrar cliente","Corrida finalizada","Aceitar por R$16,00 (5)","5,0 ★★★★★","Passageiro novo","Como avaliar cliente?","Avaliar motorista"})ok(!Rota77Policy.isFinishScreen(label),"not rating "+label);
 File multi=Files.createTempDirectory("ambiguous").toFile();Rota77Ledger m=new Rota77Ledger(multi);String x=m.observe("20001","x",t,1200,2);m.sent(x,t+1);m.trackTrip("20001",t+2);String y=m.observe("20002","y",t+3,1300,2);m.sent(y,t+4);m.trackTrip("",t+5);ok(m.finishScreen("",t+6,"rating").isEmpty(),"two possible trips without OS rejected");ok(m.finishScreen("20001",t+7,"rating").equals(x),"exact order resolves ambiguity");
 String z=m.observe("20003","z",t+10,1400,2);m.sent(z,t+11);m.trackTrip("",t+12);ok(m.finishScreen("",t+13,"rating").equals(z),"next trip after previous finished can bind");
 System.out.println(n+" finalization checks passed");
 }
}
