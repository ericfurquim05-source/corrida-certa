import br.com.corridacerta.*;import android.view.accessibility.AccessibilityNodeInfo;import android.graphics.Rect;import android.os.SystemClock;
public class RotaNegociaFlowTest {
 static int checks;static void check(boolean b){checks++;if(!b)throw new AssertionError("flow "+checks+": "+RotaNegociator.status());}
 static AccessibilityNodeInfo n(String t,int l,int top,int r,int bottom,boolean click){AccessibilityNodeInfo n=new AccessibilityNodeInfo();n.text=t;n.box=new Rect(l,top,r,bottom);n.clickable=click;return n;}
 static AccessibilityNodeInfo value,confirm,plus,pencil,accept;static CopilotService s;
 static void tick(){SystemClock.now+=300;RotaNegociator.tick(s);}
 static void card(){s=new CopilotService();s.root=n("",0,0,700,1500,false);s.root.add(n("Negocia 77 Dinheiro",0,0,600,50,false)).add(n("3 min (265 m)",0,100,600,130,false)).add(n("8 min (4,1 km)",0,200,600,230,false));accept=n("Aceitar por R$7,96",40,900,650,980,true);s.root.add(accept);s.root.add(n("R$8,36",40,1000,190,1080,true)).add(n("R$8,60",210,1000,360,1080,true)).add(n("R$8,76",380,1000,530,1080,true));pencil=n("Oferta customizada",550,1000,650,1080,true);s.root.add(pencil);}
 static void dialog(boolean edit,boolean set){s.root=n("Faça sua oferta",0,0,700,1500,false);s.root.add(n("A oferta mínima é de R$7,96.",0,850,700,900,false));value=n("R$8,0",210,1000,490,1080,false);value.editable=edit;value.setWorks=set;plus=n("+0,5",540,1000,680,1080,true);plus.onClick=()->value.text=RotaNegociaPolicy.input(RotaNegociaPolicy.amount(value.text)+50);confirm=n("Confirmar oferta",30,1200,680,1300,true);s.root.add(value).add(plus).add(confirm);}
 public static void main(String[] a){
 card();tick();check(pencil.clicks==1);dialog(true,true);tick();check(value.text.equals("10,00")&&confirm.clicks==0);tick();check(confirm.clicks==1&&RotaNegociator.status().contains("aguardando passageiro"));tick();check(confirm.clicks==1);
 card();tick();dialog(false,false);for(int i=0;i<6;i++)tick();check(plus.clicks==4&&confirm.clicks==1&&RotaNegociaPolicy.amount(value.text)==1000);
 card();tick();dialog(true,false);for(int i=0;i<6;i++)tick();check(confirm.clicks==1&&plus.clicks==4);
 card();tick();dialog(false,false);value.text="R$7,96";for(int i=0;i<7;i++)tick();check(confirm.clicks==1&&RotaNegociaPolicy.amount(value.text)==1046);
 card();tick();dialog(false,false);plus.onClick=()->{};for(int i=0;i<9;i++)tick();check(confirm.clicks==0&&plus.clicks==1);
 card();tick();dialog(true,true);s.auto=false;tick();check(confirm.clicks==0&&value.text.equals("R$8,0"));
 card();tick();dialog(true,true);s.root.pkg="chatgpt";tick();check(confirm.clicks==0&&value.text.equals("R$8,0"));
 card();tick();dialog(true,true);s.root.children.get(0).text="A oferta mínima é de R$9,00.";tick();check(confirm.clicks==0&&value.text.equals("R$8,0"));
 card();tick();dialog(true,true);SystemClock.now+=16000;tick();check(confirm.clicks==0);
 card();dialog(true,true);tick();check(confirm.clicks==0);
 card();accept.text="Aceitar por R$10,00";tick();check(pencil.clicks==0 && !RotaNegociator.blocksAcceptance());
 card();AccessibilityNodeInfo child=n("Aceitar por R$7,96",50,920,640,960,false);accept.add(child);tick();check(pencil.clicks==1);
 card();s.root.children.remove(2);tick();check(pencil.clicks==0&&RotaNegociator.blocksAcceptance());
 card();s.root.children.get(0).text="77Promo X Economia";tick();check(pencil.clicks==0&&!RotaNegociator.blocksAcceptance());
 card();s.root.pkg="99";tick();check(pencil.clicks==0);
 card();tick();check(RotaNegociator.blocksAcceptance());dialog(true,true);tick();tick();check(s.ledger.proposals==1&&s.ledger.proposed==1000);
 System.out.println(checks+" simulated Rota flow checks passed");
 }
}
