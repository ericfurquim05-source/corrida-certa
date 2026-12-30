package br.com.corridacerta;
import android.view.accessibility.*;import android.graphics.Rect;import android.os.*;import java.util.*;import java.util.regex.*;import java.math.*;
/** Native nodes only; each transition rechecks package, automatic mode and values. */
public final class RotaNegociator {
 private static boolean blocked;private static String record="",order="";private static String key="",sent="",status="aguardando Negocia 77";private static long until,target,original,sentAt,next,lastStep,previousValue=-1;private static int phase;
 private static double sayKm,sayMin=-1; private static String sayDest; /* 5.135: para falar a proposta enviada */
private static android.accessibilityservice.AccessibilityService owner;
 public static String status(){return status;} public static boolean blocksAcceptance(){return blocked;}
 private static String norm(String s){return Rota77Policy.normalize(s);}
 private static void collect(AccessibilityNodeInfo n,List<AccessibilityNodeInfo> nodes,int[] count){if(n==null || count[0]++>500)return;if(n.isVisibleToUser() && !label(n).isEmpty()){boolean duplicate=false;for(int i=0;i<n.getChildCount();i++){AccessibilityNodeInfo c=n.getChild(i);if(c!=null && c.isVisibleToUser() && label(c).equals(label(n)))duplicate=true;}if(!duplicate)nodes.add(n);}else if(n.isVisibleToUser())nodes.add(n);for(int i=0;i<n.getChildCount();i++)collect(n.getChild(i),nodes,count);}
 private static String label(AccessibilityNodeInfo n){return n.getText()!=null && n.getText().length()>0?n.getText().toString():n.getContentDescription()==null?"":n.getContentDescription().toString();}
 private static boolean click(AccessibilityNodeInfo n){for(int i=0;i<3 && n!=null;i++,n=n.getParent())if(n.isVisibleToUser() && n.isEnabled() && n.isClickable() && n.refresh())return n.performAction(AccessibilityNodeInfo.ACTION_CLICK);return false;}
 private static boolean enabled(CopilotService s){return Rota77App.automatic(s) && Store.platformEnabled(s,"rota77");}
 private static AccessibilityNodeInfo root(CopilotService s){AccessibilityNodeInfo n=Rota77Acceptor.negotiationRoot(s);return n!=null && "rota77".equals(Store.platformFor(s,n.getPackageName()))?n:null;}
 private static String logged="",lastSeen="";
 public static void tick(CopilotService s){try{run(s);}catch(Exception e){phase=0;blocked=true;status="Rota: conferir manualmente ("+e.getClass().getSimpleName()+")";}
  try{if(!status.equals(logged)){logged=status;if(status.startsWith("Rota"))Trail.log(s.getFilesDir(),"rota negocia",status);}}catch(Throwable ignored){} /* 5.71: motivo de cada proposta (ou de não propor) vai pro diagnóstico */}
 private static void run(CopilotService s){/* 5.200 travava a negociação do Rota na régua única; 5.212 (Eric, 16/12 14:42: "no Rota a mesma coisa, negociar"): voltou */long now=SystemClock.uptimeMillis();if(owner!=s){owner=s;phase=0;key="";sent="";next=0;previousValue=-1;}if(now<next)return;next=now+250;
  blocked=false;AccessibilityNodeInfo root=root(s);if(root==null){phase=0;return;}
  List<AccessibilityNodeInfo> nodes=new ArrayList<>();collect(root,nodes,new int[]{0});StringBuilder b=new StringBuilder();for(AccessibilityNodeInfo n:nodes)b.append(label(n)).append('\n');String raw=b.toString(),normal=norm(raw);
  if(!enabled(s)){phase=0;status="Rota pausado";return;}
  boolean dialog=(normal.contains("sua oferta") || normal.contains("faca sua oferta") || normal.contains("oferta minima")) && normal.contains("confirmar oferta");
  if(dialog){blocked=true;if(phase==0 || now>until){status="Rota: oferta customizada sem vínculo; manual";return;}
   String currentOrder=RotaNegociaPolicy.order(raw);if(!order.isEmpty()&&!currentOrder.isEmpty()&&!order.equals(currentOrder)){phase=0;status="Rota: pedido mudou; manual";return;}
   Matcher base=Pattern.compile("(?i)oferta (?:do passageiro|minima).{0,20}?r\\$\\s*(\\d+(?:[.,]\\d{1,2})?)").matcher(normal);if(!base.find() || RotaNegociaPolicy.amount(base.group(1))!=original){phase=0;status="Rota: oferta mínima mudou; manual";return;}
   AccessibilityNodeInfo field=null,confirm=null,plus=null,valueNode=null;int fields=0;long shown=-1;Rect plusBox=new Rect();
   for(AccessibilityNodeInfo n:nodes){String l=norm(label(n)).trim();if(n.isEditable() && n.isEnabled()){field=n;fields++;}if(l.equals("confirmar oferta"))confirm=n;if(l.matches("\\+\\s*0[,.]5(?:0)?"))plus=n;}
   if(confirm==null){status="Rota: confirmação indisponível; manual";return;}
   if(plus!=null){plus.getBoundsInScreen(plusBox);for(AccessibilityNodeInfo n:nodes){Rect r=new Rect();n.getBoundsInScreen(r);long amount=RotaNegociaPolicy.amount(label(n));if(amount>=0 && r.centerX()<plusBox.left && Math.abs(r.centerY()-plusBox.centerY())<Math.max(r.height(),plusBox.height())/2){if(valueNode!=null && shown!=amount){status="Rota: valor ambíguo; manual";phase=0;return;}valueNode=n;shown=amount;}}}
   if(fields==1 && field!=null){valueNode=field;shown=RotaNegociaPolicy.amount(label(field));}
   if(valueNode==null || shown<0){status="Rota: valor do campo não identificado; manual";return;}
   if(phase==1 && fields==1 && field!=null){Bundle args=new Bundle();args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,RotaNegociaPolicy.input(target));if(field.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT,args)){phase=2;lastStep=now;status="Rota: conferindo contraproposta de R$"+RotaNegociaPolicy.input(target);return;}}
   if(phase==2 && shown!=target){if(now-lastStep<1200)return;phase=3;previousValue=-1;}
   if(phase==1)phase=3;
   if(phase==3){
    if(previousValue>=0){if(shown==previousValue){if(now-lastStep<1500)return;phase=0;status="Rota: botão +0,5 não alterou o valor; manual";return;}if(shown!=previousValue+50){phase=0;status="Rota: valor mudou fora do passo previsto; manual";return;}previousValue=-1;}
    if(shown<target){if(plus==null){phase=0;status="Rota: ajuste de valor indisponível; manual";return;}if(enabled(s) && root(s)!=null && click(plus)){previousValue=shown;lastStep=now;status="Rota: ajustando proposta para R$"+RotaNegociaPolicy.input(target);}return;}
    if(shown>=target+50){phase=0;status="Rota: valor acima do ajuste esperado; manual";return;}
   }
   if((phase==2 && shown==target) || (phase==3 && shown>=target && shown<target+50)){
    if(enabled(s) && root(s)!=null && click(confirm)){sent=key;sentAt=now;phase=0;Busy.rotaAsked(System.currentTimeMillis());/* 5.190: proposta trava 5 min (era o toque, 15 min); 5.135: proposta enviada no Rota = o passageiro pode aceitar; trava a 99 até resolver */try{Voz.say(s,sayMin>0?Voz.corridaTempo("do Rota",shown,sayMin,sayDest):Voz.corrida("do Rota",shown,sayKm>0?Math.round(shown/sayKm):0,sayDest));}catch(Throwable ignored){}status="Rota: proposta de R$"+RotaNegociaPolicy.input(shown)+" enviada; aguardando passageiro";Rota77App.ledger(s).proposal(record,shown,System.currentTimeMillis());android.widget.Toast.makeText(s,status,android.widget.Toast.LENGTH_LONG).show();}return;
   }
   return;
  }
  if(phase!=0){if(now<until){blocked=true;return;}phase=0;}
  if(!normal.contains("negocia"))return;
  long fare=-1;int accepts=0;Pattern action=Pattern.compile("(?i)^aceitar por r\\$\\s*(\\d+(?:[.,]\\d{1,2})?)(?:\\s*\\(\\d+\\))?$");
  for(AccessibilityNodeInfo n:nodes){Matcher m=action.matcher(label(n).trim());if(m.matches()){fare=RotaNegociaPolicy.amount(m.group(1));accepts++;}}
  BigDecimal km=RotaNegociaPolicy.distance(raw);if(accepts!=1 || fare<0 || km==null){blocked=RotaNegociaPolicy.trava(accepts,Rota77Policy.hasRate(Arrays.asList(raw.split("\n"))));status="Rota: busca, viagem ou valor incompletos; manual";return;}
  boolean special=Rota77Policy.manualArea(raw);long volta=-1;if(Grande.rota(raw,fare)!=null){double[] gl=Tempo.legs(raw);volta=fare>=km.doubleValue()*100?Grande.pedeRota(fare,gl[2],gl[3],Negocia99.reguaCents):-1;if(volta<0){status="Rota: corrida grande (você decide)";return;}} // 5.269: grande só pedindo o que paga a volta
  if(!Negocia99.reguaOn&&!Tempo.on&&!(Negocia99.picoOn&&Negocia99.peakNow&&!Negocia99.idleNow)&&VoltaCentro.applies(s,normal)!=null&&fare>=km.doubleValue()*VoltaCentro.voltaRateCents){status="Rota: "+VoltaCentro.applies(s,normal)+" (aceita sem negociar)";blocked=false;return;} // 5.88
  if(!Busy.rotaAllowed(s)){status="Rota: uma corrida por vez (corrida em andamento ou pedido na 99 aguardando)";return;} // 5.86
  {long lg=Negocia99.peakNow&&!Negocia99.idleNow?0:VoltaCentro.longeFloor(s,normal);RotaNegociaPolicy.longeCents=lg;if(lg>0&&!(Negocia99.peakNow&&!Negocia99.idleNow))RotaNegociaPolicy.negTargetCents=Math.max(RotaNegociaPolicy.negTargetCents,lg);} // 5.100: destino longe
  long tNeed=-1;double tMin=-1;if(Tempo.active()&&!special){ /* 5.155: no pico só o km */boolean pk0=Negocia99.picoOn&&Negocia99.peakNow&&!Negocia99.idleNow;double[] tl=Tempo.legs(raw);if(tl!=null){tMin=tl[0]+tl[1];tNeed=Tempo.need(tMin,tl[2]+tl[3],Negocia99.rotaMinCents(pk0,Rota77App.minimum(s)),VoltaCentro.longeFloor(s,normal)); /* 5.137: bairro longe sempre */}} // 5.136: regra por tempo
  boolean kmNeed=RotaNegociaPolicy.needs(fare,km,special);long kmWant=RotaNegociaPolicy.target(km,special,Rota77App.minimum(s),Rota77App.rateMinimum(s));boolean tWorth=tNeed>0&&fare<tNeed&&Tempo.worthAsking(fare,tMin)&&tNeed<=Negocia99.maxAsk(fare);
  boolean farB=tNeed>0&&VoltaCentro.longeFloor(s,normal)>0;long farWant=-1; /* 5.145 (Eric, 08/12 13:51): bairro longe tem que fechar tempo E km */
  if(farB){boolean pk1=Negocia99.picoOn&&Negocia99.peakNow;boolean kmLow=!kmNeed&&fare<km.doubleValue()*(pk1?Math.max(RotaNegociaPolicy.NEGOTIATE_FROM_CENTS,Negocia99.picoNegFromCents):RotaNegociaPolicy.NEGOTIATE_FROM_CENTS);boolean tShort=fare<tNeed;
    if(!tShort&&!kmNeed&&!kmLow){status="Rota: bairro longe paga o tempo e o km (aceita sem negociar)";blocked=false;return;}
    if(kmLow||(tShort&&!tWorth)){status="Rota: bairro longe abaixo do tempo ou do km (não vale negociar)";return;}
    farWant=Math.max(tShort?(tNeed+9)/10*10:0,kmNeed?kmWant:0);}
  if(!farB&&tNeed>0&&fare>=tNeed){status="Rota: paga o tempo (aceita sem negociar)";blocked=false;return;}
  if(!farB&&tNeed>0&&kmNeed&&tWorth&&kmWant<tNeed){tNeed=-1;} /* 5.143: o km está mais perto: negocia pelo km */
  boolean need=farB?farWant>0:(tNeed>0?(tWorth||kmNeed):kmNeed);if(!farB&&tNeed>0&&!tWorth&&kmNeed)tNeed=-1;if(tNeed>0)try{String k3="t|"+fare+"|"+km;if(!k3.equals(lastSeen)){lastSeen=k3;Trail.log(s.getFilesDir(),"rota negocia","Negocia visto (tempo): R$"+RotaNegociaPolicy.input(fare)+" em "+Tempo.brief(fare,tMin)+" • "+(need?"vai propor R$"+RotaNegociaPolicy.input((tNeed+9)/10*10):fare>=tNeed?"não precisa (já paga o tempo)":"não vale negociar"));}}catch(Throwable ignored){}try{String k2=fare+"|"+km;if(tNeed<=0&&!k2.equals(lastSeen)){lastSeen=k2;Trail.log(s.getFilesDir(),"rota negocia","Negocia visto: R$"+RotaNegociaPolicy.input(fare)+" em "+km+" km • "+(need?"vai propor R$"+RotaNegociaPolicy.input(RotaNegociaPolicy.target(km,special,Rota77App.minimum(s),Rota77App.rateMinimum(s),fare)):"não precisa (já paga a regra)"));}}catch(Throwable ignored){} // 5.80
  if(!need&&volta<0)return;
  blocked=true;
  long wanted=volta>0?volta:farB?farWant:tNeed>0?(tNeed+9)/10*10:RotaNegociaPolicy.target(km,special,Rota77App.minimum(s),Rota77App.rateMinimum(s)); // 5.136: pede o valor do tempo; 5.145: bairro longe, o que fecha os dois
  String current=Rota77Policy.fingerprint(raw);if(current.equals(sent) && now-sentAt<120000){status="Rota: proposta já enviada; aguardando passageiro";return;}
  AccessibilityNodeInfo custom=null;int matches=0;
  for(AccessibilityNodeInfo n:nodes){String l=norm(label(n));if(l.equals("oferta customizada") || l.equals("fazer oferta") || l.equals("editar oferta")){custom=n;matches++;}}
  if(matches!=1){status="Rota: botão Oferta customizada não identificado; manual";blocked=fare<km.multiply(BigDecimal.valueOf(RotaNegociaPolicy.acceptFor(fare))).longValue()||fare<RotaNegociaPolicy.minFareCents;return;} // 5.81: sem como propor, se já paga o aceite deixa aceitar
  key=current;target=wanted;original=fare;order=RotaNegociaPolicy.order(raw);try{sayKm=km.doubleValue();sayDest=VoltaCentro.destName(raw);sayMin=tMin;}catch(Throwable ignored){sayKm=0;sayDest=null;sayMin=-1;}
  if(enabled(s) && root(s)!=null && click(custom)){
   record=Rota77App.ledger(s).observe(order,current,System.currentTimeMillis(),fare,-1);
   Rota77App.ledger(s).manual(record,"negociando proposta; aguardando confirmação do passageiro");
   phase=1;until=now+15000;previousValue=-1;status="Rota: abrindo proposta de R$"+RotaNegociaPolicy.input(target);
  }
 }
}
