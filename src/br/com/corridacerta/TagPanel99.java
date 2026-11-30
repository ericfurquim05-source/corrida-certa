package br.com.corridacerta;
import android.os.*;import android.view.*;import android.view.accessibility.*;import android.widget.*;import android.graphics.drawable.GradientDrawable;import java.util.*;import br.com.corridacerta.core.Offer;
/** Independent read-only panel: available while acceptance stays disabled. */
public final class TagPanel99 {
 private static final Handler main=new Handler(Looper.getMainLooper());private static WindowManager manager;private static LinearLayout view;private static CopilotService owner;private static long generation,newest;
 private static boolean foreground(CopilotService s){AccessibilityNodeInfo root=null;try{root=s.getRootInActiveWindow();return root!=null&&Receipt99Reader.is99(root.getPackageName());}catch(Exception e){return false;}finally{if(root!=null)root.recycle();}}
 public static void elsewhere(CopilotService service,CharSequence eventPackage){if(eventPackage!=null&&eventPackage.toString().equals(service.getPackageName()))return;main.post(()->{if(!foreground(service)){newest=System.currentTimeMillis();hideNow();}});}
 public static void read(CopilotService service,List<String> labels,long observed){final List<Offer> all=TagOffer99.parseAll(labels);final Offer single=TagOffer99.parse(labels);final Offer offer=all.size()>1?TagOffer99.best(all):all.size()==1&&(single==null||single.partial)?all.get(0):single;final String raw=Receipt99.normalized(String.join(" ",labels));final boolean clear=raw.contains("seus ganhos")||raw.contains("confirmar oferta")||raw.contains("aguardando passageiro")||raw.contains("passageiro confirmando")||raw.contains("iniciar corrida")||raw.contains("finalizar corrida")||raw.contains("buscando")||raw.contains("corrida cancelada");main.post(()->{if(observed<newest)return;if(System.currentTimeMillis()-observed>4000||!foreground(service)){hideNow();return;}if(offer==null){if(clear){newest=observed;hideNow();}return;}newest=observed;
  // 4.22: aparece uma vez por oferta e some sozinho em poucos segundos; a mesma oferta não volta a cobrir a tela.
  String key=Math.round(offer.price*100)+"|"+Math.round(offer.tripKm*100)+"|"+offer.partial+"|"+all.size();long now=System.currentTimeMillis();
  if(key.equals(shownKey)&&now-shownAt<90000)return;
  shownKey=key;shownAt=now;
  try{if(all.size()<=1)Alertas.check(offer,labels);if(all.size()>1){showList(service,all);Fala.sayList(service,offer,key);}else{show(service,offer);Fala.say(service,offer);}long token=++generation;main.postDelayed(()->{if(token==generation)hideNow();},seconds(service)*1000L);}catch(Exception e){hideNow();Receipt99Reader.failure("99: painel não pôde ser exibido");}});}
 private static String shownKey="";private static long shownAt;
 /** Tempo do cartão na tela (Ajuste "autoHideSec"), entre 2 e 15 s; padrão 4 s. */
 static int seconds(CopilotService s){int n=4;try{n=Store.prefs(s).getInt("autoHideSec",4);}catch(Exception ignored){}return n<2?4:Math.min(n,15);}
 private static int dp(CopilotService s,float n){return Math.round(n*s.getResources().getDisplayMetrics().density);}
 private static TextView text(CopilotService s,String value,int size,int color){TextView v=new TextView(s);v.setText(value);v.setTextSize(size);v.setTextColor(color);v.setPadding(0,dp(s,3),0,dp(s,3));return v;}
 private static String money(double n){return String.format(Locale.forLanguageTag("pt-BR"),"R$ %.2f",n);}
 private static void show(CopilotService s,Offer offer){if(owner!=s){hideNow();owner=s;}if(view==null){manager=(WindowManager)s.getSystemService(android.content.Context.WINDOW_SERVICE);view=new LinearLayout(s);view.setOrientation(1);view.setPadding(dp(s,14),dp(s,10),dp(s,14),dp(s,10));WindowManager.LayoutParams p=new WindowManager.LayoutParams(s.getResources().getDisplayMetrics().widthPixels-dp(s,28),-2,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,android.graphics.PixelFormat.TRANSLUCENT);p.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL;p.y=dp(s,78);manager.addView(view,p);}
 view.removeAllViews();
 // 4.49: mesmo cartão do Rota 77 (R$/km, R$/hora, lucro); oferta não lida inteira não aparece.
 if(offer.platform==null)offer.platform="99";if(!OfferCard.readable(offer)){view.setVisibility(android.view.View.GONE);return;}/* 4.98: com o 99 automático ligado, oferta ruim (abaixo do mínimo para negociar) não mostra cartão: o app só aperta o X. */if(Negocia99.enabled(s)&&Negocia99.willDismiss(Math.round(offer.price*100),offer.pickupKm,offer.totalKm())){view.setVisibility(android.view.View.GONE);return;}OfferCard.fill(view,s,offer,null);}
 /** Várias ofertas na tela: uma linha colorida por oferta, na ordem em que aparecem. */
 private static void showList(CopilotService s,List<Offer> all){show(s,all.get(0));view.setVisibility(android.view.View.VISIBLE);view.removeAllViews();GradientDrawable bg=new GradientDrawable();bg.setColor(0xee111827);bg.setCornerRadius(dp(s,20));view.setBackground(bg);
  for(int i=0;i<Math.min(all.size(),4);i++){Offer o=all.get(i);TextView row=text(s,(i+1)+"ª  "+money(o.price)+"  •  "+money(FareColors.rate(o))+"/km  •  "+FareColors.label(o),23,FareColors.foreground(o));GradientDrawable rb=new GradientDrawable();rb.setColor(FareColors.background(o));rb.setCornerRadius(dp(s,12));row.setBackground(rb);row.setPadding(dp(s,10),dp(s,7),dp(s,10),dp(s,7));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=i==0?0:dp(s,5);view.addView(row,lp);}}
 public static void stop(){main.post(()->hideNow());}
 private static void hideNow(){generation++;if(view!=null&&manager!=null)try{manager.removeView(view);}catch(Exception ignored){}view=null;manager=null;owner=null;}
}
