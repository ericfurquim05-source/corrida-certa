package br.com.corridacerta;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Path;
import android.graphics.Rect;
import android.hardware.HardwareBuffer;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import android.widget.TextView;
import br.com.corridacerta.core.Offer;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognizer;
import org.json.JSONObject;
import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Runs on the accessibility main thread. Rota77 autoaccept requires a confirmed fare meeting the configured minimum.
 * 4.35: compilado em Java (antes só smali). Para aceitar mais rápido: o toque sai antes de montar o cartão na tela,
 * a árvore da tela é lida uma vez por ciclo, a imagem é capturada na hora quando aparece oferta nova, o preparo da
 * imagem sai da linha principal e os registros em arquivo vão para segundo plano.
 */
public final class Rota77Acceptor implements Runnable {
    private static final java.util.concurrent.ExecutorService IO=java.util.concurrent.Executors.newSingleThreadExecutor();
    private static final java.util.concurrent.ExecutorService SHOT=java.util.concurrent.Executors.newSingleThreadExecutor();
    private static final long IDLE_CAPTURE_MS=600,URGENT_CAPTURE_MS=350;
    private long nextCapture,lastCaptureStart=Long.MIN_VALUE/2;
    private int shortFailures;
    private boolean pendingUrgent;
    private String screenPrint="";
    private static Rota77Acceptor instance;
    private final CopilotService service;
    private final Rota77Ledger ledger;
    private final Handler handler = Olhos.rota(); // 5.266: fora da linha principal
    private final Rota77Policy.Gate gate = new Rota77Policy.Gate();
    private boolean stopped, scanning;
    private volatile boolean ocrBusy;
    private long lastOcr;
    private int captureFailures,lastCaptureError,ocrResults,ocrLines,ocrButtons,ocrErrors,captureWindow=-1,resultWindow=-1,windowDrops;
    private long lastTextAt,lastOcrAgeMs;
    private int staleResults;
    private final org.json.JSONArray readingSamples=new org.json.JSONArray();
    private long lastReadingNative,lastReadingImage;
    private String foregroundPackage="";
    private String readStage="aguardando captura",ocrError="";
    private long captureSuccessAt;
    public static org.json.JSONObject captureDiagnostic(){Rota77Acceptor a=instance;return new org.json.JSONObject().put("failures",a==null?0:a.captureFailures).put("last_error",a==null?0:a.lastCaptureError).put("last_success_at",a==null?0:a.captureSuccessAt).put("ocr_results",a==null?0:a.ocrResults).put("last_ocr_lines",a==null?0:a.ocrLines).put("last_accept_buttons",a==null?0:a.ocrButtons).put("ocr_errors",a==null?0:a.ocrErrors).put("last_text_at",a==null?0:a.lastTextAt).put("stage",a==null?"serviço desconectado":a.readStage).put("ocr_error",a==null?"":a.ocrError).put("capture_window",a==null?-1:a.captureWindow).put("result_window",a==null?-1:a.resultWindow).put("window_drops",a==null?0:a.windowDrops).put("foreground_package",a==null?"":a.foregroundPackage).put("last_ocr_age_ms",a==null?0:a.lastOcrAgeMs).put("stale_results",a==null?0:a.staleResults).put("reading_samples",a==null?new org.json.JSONArray():a.readingSamples).put("rota_negociacao_status",RotaNegociator.status());}
    private boolean pulseQueued,rotaVista; private long rotaVistaAt;
    private final Runnable pulse=new Runnable(){public void run(){pulseQueued=false;if(!stopped)tick();}};
    private String offerKey = "", offerId = "", sentId = "";
    private Offer savedOffer, sentOffer;
    private String lastMessage = "Aguardando oferta do Rota 77";
    private static final String LOG = "rota77_events.jsonl";

    private Rota77Acceptor(CopilotService s) { service = s; ledger=Rota77App.ledger(s); }
    public static String status(){return instance==null?"Serviço não conectado":RotaNegociator.blocksAcceptance()?RotaNegociator.status():instance.lastMessage;}
    /** 5.244: por que o Android fechou o app da última vez (memória, erro, atualização...), uma vez por fechamento. */
    private static void porQueFechou(Context c){
        if(Build.VERSION.SDK_INT<30)return;
        try{List<android.app.ApplicationExitInfo> l=((android.app.ActivityManager)c.getSystemService(Context.ACTIVITY_SERVICE)).getHistoricalProcessExitReasons(null,0,1);if(l==null||l.isEmpty())return;android.app.ApplicationExitInfo x=l.get(0);
            SharedPreferences p=Store.prefs(c);if(p.getLong("saida_vista",0)==x.getTimestamp())return;p.edit().putLong("saida_vista",x.getTimestamp()).apply();
            Trail.log(c.getFilesDir(),"app fechado",new java.text.SimpleDateFormat("dd/MM HH:mm:ss",java.util.Locale.ROOT).format(new java.util.Date(x.getTimestamp()))+" motivo "+x.getReason()+" importância "+x.getImportance()+" memória "+x.getRss()/1024+" MB: "+x.getDescription());if(x.getReason()==6){final android.app.ApplicationExitInfo xf=x;final java.io.File df=c.getFilesDir();new Thread(()->{String tr=Vigia.anr(xf);if(!tr.isEmpty())Trail.log(df,"app fechado","estava parado em: "+tr);}).start();}/* 5.264 */}catch(Throwable ignored){}
    }
    public static void start(CopilotService s) {
        SharedPreferences p = Store.prefs(s);
        try { RotaNegociaPolicy.floor(s); FareColors.load(s); RotaNegociaPolicy.acceptRateCents = Rota77App.rateMinimum(s); RotaNegociaPolicy.load(s); Alertas.defaults(s); } catch (Throwable ignored) { }
        if (p.getInt("rota77AllVersion", 0) < 24) {
            p.edit().putInt("rota77AllVersion", 24).putBoolean("autoAcceptRota77", true)
                .putBoolean("on_rota77", true).remove("rota77GreenOnly").apply();
        }
        if (instance != null) instance.stopped = true;
        instance = new Rota77Acceptor(s);
        instance.ledger.modeChanged(Rota77App.minimum(s),Rota77App.automatic(s),Rota77App.rateMinimum(s));
        porQueFechou(s);
        try{Trail.log(s.getFilesDir(),"rota77","leitura (re)iniciada pelo Android • Auto Aceita "+(Rota77App.automatic(s)?"ligado":"desligado"));}catch(Throwable ignored){} // 5.242
        instance.handler.post(instance);
    }
    public static void stop(CopilotService s) {
        if (instance != null && instance.service == s) {
            instance.stopped = true;
            instance.handler.removeCallbacks(instance);
            instance = null;
        }
    }
    public static void scan(CopilotService s) {
        final Rota77Acceptor a = instance; if (a == null || a.service != s || a.pediu) return; a.pediu = true; a.handler.post(() -> { a.pediu = false; if (!a.stopped) a.tick(); });
    }
    private volatile boolean pediu;
    public static void event(CopilotService s,android.view.accessibility.AccessibilityEvent e){if(instance==null||e==null||!"rota77".equals(Store.platformFor(s,e.getPackageName())))return;Olhos.passa("rota",Olhos.rota(),e,x->evento(s,x));} // 5.266
    private static void evento(CopilotService s,android.view.accessibility.AccessibilityEvent e){
        if(instance==null || e==null || !"rota77".equals(Store.platformFor(s,e.getPackageName())))return;
        int type=e.getEventType();
        if(type==android.view.accessibility.AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED || type==android.view.accessibility.AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED || type==android.view.accessibility.AccessibilityEvent.TYPE_VIEW_CLICKED){if(!instance.pulseQueued){instance.pulseQueued=true;long since=SystemClock.uptimeMillis()-instance.lastTickAt;instance.handler.postDelayed(instance.pulse,Math.max(0,30-since));}}
        if(type==android.view.accessibility.AccessibilityEvent.TYPE_VIEW_CLICKED){for(CharSequence label:e.getText())if(label!=null&&Rota77Policy.normalize(label.toString()).contains("aceitar")){Busy.rotaManualTap(System.currentTimeMillis());break;}} // 5.135: aceite na mão no Rota também trava a 99
        if(type!=android.view.accessibility.AccessibilityEvent.TYPE_VIEW_CLICKED || !isForegroundPlatform(s,"rota77"))return;
        for(CharSequence label:e.getText())if(Rota77Policy.isFinishAction(label)){instance.ledger.finishRequested(System.currentTimeMillis());instance.lastMessage="Finalização acionada; aguardando avaliação do cliente";break;}
    }
    private boolean finalScreen(String raw,String source){if(!Rota77Policy.isFinishScreen(raw))return false;String id=ledger.finishScreen(Rota77App.order(raw),System.currentTimeMillis(),source);lastMessage=id.isEmpty()?"Etapa final sem vínculo seguro; aguardando identificação da corrida":"Corrida finalizada • contabilizada na meta";return true;}
    @Override public void run() {
        if (stopped) return;
        tick();
        if (!stopped) handler.postDelayed(this, rotaVista ? 100 : 250); // 5.266: sem o Rota na tela, olha menos (o aviso do Rota acorda na hora)
    }
    private boolean enabled() {
        SharedPreferences p = Store.prefs(service);
        return !stopped && Store.platformEnabled(service, "rota77") && p.getBoolean("autoAcceptRota77", false);
    }
    /** 5.08: corrida da 99 em andamento pausa o aceite automático do Rota 77; volta sozinho quando ela termina. */
    private boolean busy99() { long now=System.currentTimeMillis(); return Busy.enabled(service) && (Busy.in99(service.getFilesDir(), now) || Busy.justAccepted99(now) || Busy.pendingAsk99(now) || Uber.inRide(now) || window99Trip()); } /* 5.153: corrida do Uber */
    /** 5.135 (Eric, 07/12 20:49): a 99 está na tela (por baixo da oferta do Rota) mostrando uma corrida? Lê a janela da 99 na hora. */
    /** 5.159 (Eric, 09/12: "o aceite foi mais devagar que o dedo"): olhar as janelas da 99 custa várias chamadas ao Android; era feito 2 vezes antes de cada toque. Guarda por 1,5 s. */
    private long w99At;private boolean w99;
    private boolean window99Trip(){long t=SystemClock.uptimeMillis();if(t-w99At<1500)return w99;w99=window99TripNow();w99At=SystemClock.uptimeMillis();return w99;}
    private boolean window99TripNow(){try{List<android.view.accessibility.AccessibilityWindowInfo> ws=service.getWindows();if(ws==null)return false;for(android.view.accessibility.AccessibilityWindowInfo w:ws){if(!Receipt99Reader.is99(Olhos.dono(w)))continue;AccessibilityNodeInfo r=w.getRoot();if(r==null)continue;List<String> t=new ArrayList<>();collect(r,t,new ArrayList<AccessibilityNodeInfo>(),new int[]{0});if(Receipt99.tripText(Receipt99.normalized(String.join(" ",t)))){Busy.acceptedReal99(System.currentTimeMillis());trail("a 99 está numa corrida na tela: não aceita o Rota");return true;}}}catch(Throwable ignored){}return false;}
    /** 5.136: oferta baixa demais para negociar? Regra por tempo: abaixo de R$0,65/min ou nem o dobro chega; senão o R$/km de antes. */
    private boolean lowForNeg(long fare,double rate){boolean kmLow=rate*100<RotaNegociaPolicy.negotiateFromNow();if(timeNeed>0&&timeMin>0){boolean tLow=fare<timeNeed&&(!Tempo.worthAsking(fare,timeMin)||timeNeed>Negocia99.maxAsk(fare));return longe>0?(kmLow||tLow):(kmLow&&tLow);}return kmLow;} /* 5.145: bairro longe: recusa se qualquer um não vale negociar */ // 5.143: recusa só se nem tempo nem km valem negociar
    private String lowTxt(double rate){if(timeNeed>0&&timeMin>0)return "tempo abaixo de "+Tempo.negTxt()+" (não vale negociar)";return "abaixo de "+money(RotaNegociaPolicy.negotiateFromNow())+"/km (não vale negociar)";}
    /** 5.135: destino falado ("pra Olarias"), ou null. */
    private static String destOf(String raw){try{return VoltaCentro.destName(raw==null?"":raw);}catch(Throwable t){return null;}} // 5.86: também logo depois de aceitar ou pedir valor na 99
    /** 5.13: com corrida da 99 em andamento, a oferta do Rota só passa se embarcar perto do destino dela. true = segue; false = parou aqui. */
    private boolean crossOk(String raw){
        // 5.94 (03/12 16:59): com corrida do Rota em andamento não aceita outra do Rota
        try{long now0=System.currentTimeMillis();if(Busy.enabled(service)&&Busy.inRota(service,now0)&&Rota77Ledger.tripLive(ledger.activeRideLastSeen(now0),now0)){ /* 5.95 (03/12 18:23): a corrida tinha acabado às 18:22 sem a tela de avaliação; só trava se a tela da viagem apareceu no último 1,5 min */String cur=Rota77App.order(raw),act=Rota77App.order(ledger.activeRideText(now0));if(cur.isEmpty()||!cur.equals(act)){String why="corrida do Rota 77 em andamento";ledger.manual(offerId,why);lastMessage="Manual • "+why;return false;}}}catch(Throwable ignored){}
        if(!busy99())return true;
        long now=System.currentTimeMillis();
        double bk=Geo.parse(raw).pickupKm;if(Chegando.pode(service,true,bk,now)){Busy.encaixe(now);trailOnce("encaixe "+offerId+": faltando 1 km para o destino e busca de "+Geo.km1(bk)+" km");return true;} // 5.270
        String enc=null;if(Geo.crossOn(service)&&Busy.in99(service.getFilesDir(),now)&&!Busy.justAccepted99(now)){ /* 5.146 (Eric, 08/12 17:20): encaixe entre apps: só chegando no destino da corrida da 99 */
          String[] w={""};String rt=Busy.ride99Text();double[] pos=Busy.ride99Pos();double[] lg=Tempo.legs(rt);
          int r=Geo.encaixeRule(true,Geo.dest99(service,rt,pos[0],pos[1],lg==null?-1:lg[2]),Geo.live(),Geo.lat,Geo.lon,Busy.ride99Since(),now,Geo.parse(raw).pickupKm,w);
          if(r==Geo.ALLOW){Busy.encaixe(now);trail("encaixe com a 99: "+w[0]);return true;}enc=w[0];}
        String why=enc!=null?"corrida da 99 em andamento ("+enc+")":Busy.in99(service.getFilesDir(),now)?"corrida da 99 em andamento":Busy.justAccepted99(now)?"acabou de aceitar uma corrida da 99":Busy.pendingAsk99(now)?"pedido ou aceite na 99 ainda sem resposta":"a 99 está numa corrida na tela";
        ledger.manual(offerId,why);lastMessage="Manual • "+why;return false; // 5.86: sem encaixe entre apps, uma corrida por vez
    }
    public static boolean isForegroundPlatform(CopilotService service,String expected) {
        String p=visiblePkg(service);
        return p!=null && Rota77Policy.livePlatform(Store.platformFor(service,p),expected);
    }
    public static String currentPlatform(CopilotService service,CharSequence candidate) {
        String platform=Store.platformFor(service,candidate);
        // 4.49: a 99 é lida só pelo painel próprio (TagPanel99), sem a análise antiga nem negociação/aceite automático.
        if("99".equals(platform))return null;
        return isForegroundPlatform(service,platform)?platform:null;
    }
    public static boolean rideForeground(CopilotService service) {
        String p=visiblePkg(service);
        String platform=p==null?null:Store.platformFor(service,p);
        return platform!=null && Store.platformEnabled(service,platform);
    }
    public static boolean ocrAllowed(CopilotService service,String platform) {
        return isForegroundPlatform(service,platform) && SystemClock.uptimeMillis()-service.rotaLastOcrAt()<1800;
    }
    /** Janela com menos de 12% da tela (bolinha/ícone flutuante). */
    static boolean smallWindow(CopilotService s,Rect r){
        android.util.DisplayMetrics m=s.getResources().getDisplayMetrics();
        double screen=(double)m.widthPixels*m.heightPixels;
        return screen>0 && (double)r.width()*r.height()<screen*0.12;
    }
    /** 5.266: o app da janela de cima, sem perguntar para ele. */
    public static String visiblePkg(CopilotService s){AccessibilityWindowInfo w=visibleWindow(s);return w==null?Olhos.ativo(s):Olhos.dono(w);}
    /** Só a tela do Rota (é a única que este leitor usa). */
    private static AccessibilityNodeInfo visibleRoot(CopilotService s){AccessibilityWindowInfo w=visibleWindow(s);if(w==null)return Olhos.raizAtiva(s);return Olhos.raiz(w,s);}
    private static AccessibilityWindowInfo visibleWindow(CopilotService s){
        List<AccessibilityWindowInfo> windows=s.getWindows();
        AccessibilityWindowInfo top=null;
        if(windows!=null)for(AccessibilityWindowInfo w:windows){
            String dn=Olhos.dono(w);if(dn==null)continue;
            // Our indicator must not hide the real top window. Other app windows
            // and system dialogs remain authoritative, including a Rota floating offer.
            if(w.getType()==AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY && dn.equals(s.getPackageName()))continue;
            boolean rota="rota77".equals(Store.platformFor(s,dn));
            if(w.getType()!=AccessibilityWindowInfo.TYPE_APPLICATION && !rota && !w.isActive() && !w.isFocused())continue;
            Rect bounds=new Rect();w.getBoundsInScreen(bounds);if(bounds.isEmpty())continue;
            // 4.56: a bolinha flutuante do Rota 77 (janela pequena por cima de outro app, ex.: a 99) não é a tela do Rota.
            // Antes ela virava a "tela do Rota" e o app tirava foto da 99, lia oferta da 99 como se fosse do Rota
            // e gastava as fotos que a leitura da 99 precisava. Oferta flutuante do Rota (janela grande) continua valendo.
            if(rota && w.getType()!=AccessibilityWindowInfo.TYPE_APPLICATION && smallWindow(s,bounds))continue;
            if(top==null || w.getLayer()>top.getLayer())top=w;
        }
        return top;
    }

    private void readingSample(List<String> labels,String source){long now=System.currentTimeMillis();boolean nativeSource="accessibility".equals(source);if(now-(nativeSource?lastReadingNative:lastReadingImage)<1000)return;if(!Rota77Policy.offerEvidence(labels))return;org.json.JSONArray hints=new org.json.JSONArray();for(String label:labels){String n=Rota77Policy.normalize(label);if(n.contains("r$") || Rota77Policy.isAccept(n) || n.matches("recusar(?: corrida)?") || Rota77Policy.manualArea(n) || n.matches(".*\\b(?:embarque|destino|negocia|km)\\b.*")){hints.put(label.length()>180?label.substring(0,180):label);if(hints.length()>=20)break;}}if(hints.length()==0)return;if(nativeSource)lastReadingNative=now;else lastReadingImage=now;if(readingSamples.length()>=10)readingSamples.remove(0);readingSamples.put(new org.json.JSONObject().put("at",now).put("source",source).put("hints",hints));}
    private boolean target(AccessibilityNodeInfo root) {
        return root != null && "rota77".equals(Store.platformFor(service, root.getPackageName()));
    }
    public static AccessibilityNodeInfo negotiationRoot(CopilotService s){return visibleRoot(s);}
    private long lastTickAt=Long.MIN_VALUE/2;
    /** 4.38: cartão some junto com a oferta (0,4 s sem oferta na leitura direta; 1,5 s quando a oferta só aparece na imagem). */
    private long offerSeenAt;private boolean cardUp,imageOffer;
    private void offerPresent(boolean image){offerSeenAt=SystemClock.uptimeMillis();imageOffer=image;}
    private void hideCardIfGone(){
        if(!cardUp)return;
        long gone=SystemClock.uptimeMillis()-offerSeenAt;
        if(gone<(imageOffer?1500:400))return;
        cardUp=false;
        Olhos.tela().post(()->{try{service.rotaHide();}catch(Throwable ignored){}});
    }
    private long tickT0; /* 5.159: início da leitura da tela (para medir leitura → toque) */
    private void tick() {
        if(stopped)return;
        lastTickAt=SystemClock.uptimeMillis();
        try{tickInner();}finally{if(!stopped)hideCardIfGone();}
    }
    private void tickInner(){
        RotaNegociator.tick(service);if(RotaNegociator.blocksAcceptance()){offerPresent(imageOffer);return;}
        if (scanning || stopped) return;
        scanning = true; tickT0=SystemClock.uptimeMillis();
        try {
            if (!Store.platformEnabled(service, "rota77")) return;
            List<AccessibilityNodeInfo> roots = new ArrayList<>();
            Set<Integer> ids = new HashSet<>();
            AccessibilityNodeInfo active = visibleRoot(service);
            boolean vejo=target(active);if(vejo!=rotaVista){rotaVista=vejo;long nv=System.currentTimeMillis();if(vejo&&nv-rotaVistaAt>30_000L){rotaVistaAt=nv;trail("tela da Rota apareceu: leitura ligada"+(enabled()?"":" (Auto Aceita desligado)"));}} // 5.242: diz no diagnóstico se o app viu ou não a tela
            if (!vejo) return;
            roots.add(active); ids.add(active.getWindowId());
            List<AccessibilityWindowInfo> windows = service.getWindows();
            if (windows != null) for (AccessibilityWindowInfo w : windows) {
                AccessibilityNodeInfo r = Olhos.raiz(w, service);
                if (target(r) && ids.add(r.getWindowId())) roots.add(r);
            }
            boolean hasButton = false, urgent = false;
            StringBuilder screen = new StringBuilder();
            for (AccessibilityNodeInfo root : roots) {
                List<String> texts = new ArrayList<>();
                List<AccessibilityNodeInfo> buttons = new ArrayList<>();
                collect(root, texts, buttons, new int[]{0});
                screen.append(String.join("\n", texts)).append('\n');
                if (buttons.isEmpty()) {
                    if(Rota77Policy.liveOffer(texts)){
                        urgent=true;offerPresent(false);
                        String raw=String.join("\n",texts);String key="a11y:"+Rota77Policy.fingerprint(raw);
                        record(key,texts,"accessibility",-1);
                        boolean blocked=areaGuard(raw);
                        // 4.35: botão só na imagem: captura já, antes de montar o cartão.
                        if(!blocked)screenshot(root.getWindowId(),true);
                        show(key,texts,"accessibility");
                        readingSample(texts,"accessibility");
                        if(blocked)return;
                        lastMessage="Oferta lida; localizando botão pela imagem";
                        continue;
                    }
                    readingSample(texts,"accessibility");
                    continue;
                }
                hasButton = true;offerPresent(false);
                String raw = String.join("\n", texts);
                String key = "a11y:" + Rota77Policy.fingerprint(raw);
                try { decide(key, texts, buttons, raw, root); }
                finally { show(key, texts, "accessibility"); readingSample(texts,"accessibility"); }
                return;
            }
            // Tela mudou fora da viagem (janela de oferta abrindo): captura na hora. Na viagem o texto muda o tempo todo.
            String print=Rota77Policy.fingerprint(screen.toString());
            if(!print.equals(screenPrint)){screenPrint=print;if(!Rota77Policy.isTrip(screen))urgent=true;}
            if (!hasButton && !roots.isEmpty()) {
                try{window99Trip();}catch(Throwable ignored){} /* 5.159: deixa pronto antes da oferta chegar */
                if (offerKey.startsWith("a11y:")) { gate.gone(); offerKey=""; }
                refreshCar();
                if(finalScreen(screen.toString(),"accessibility"))return;
                if(Rota77Policy.isTrip(screen)) {
                    ledger.trackTrip(Rota77App.order(screen.toString()),System.currentTimeMillis());
                    String confirmed=ledger.confirm(Rota77App.order(screen.toString()),System.currentTimeMillis());
                    if(!confirmed.isEmpty()){try{VoltaCentro.noteAccepted(service,ledger.fingerprintOf(confirmed),System.currentTimeMillis());}catch(Throwable ignored){} /* 5.122 */acceptSound(confirmed);if(!sentId.isEmpty())confirm();lastMessage="Aceite identificado na tela • conclusão ainda não informada";}
                }
                ledger.gone(System.currentTimeMillis());
                // OCR still checks final screens when native text exposes only trip controls.
            }
            // Canvas-rendered buttons may have no accessibility text: full-screen OCR.
            screenshot(active.getWindowId(), urgent);
        } catch (Exception e) {
            lastMessage = "Rota77: " + e.getClass().getSimpleName();
        } finally { scanning = false; }
    }
    private static String listedReason(String alert){return alert+": só a partir de R$"+String.format(java.util.Locale.ROOT,"%.2f",Alertas.minCents()/100.0).replace('.',',')+" e R$"+String.format(java.util.Locale.ROOT,"%.2f",Alertas.rateCents()/100.0).replace('.',',')+"/km";}
    /** 5.288: ordem dele por voz: vale para esta oferta, mesmo com o automático pausado. true = resolvido. */
    private boolean vozAgora;
    private boolean vozRota(String key,List<String> texts,String raw,long fare,AccessibilityNodeInfo botao,AccessibilityNodeInfo root,Rect aceita,Rect recusa,int windowId,boolean mudou){
        long now=System.currentTimeMillis();double rate=Rota77Policy.hasRate(texts)?Rota77Policy.uniqueRate(texts):Double.NaN;double km=fare>0&&rate>0?fare/100.0/rate:-1;
        Aceita.Vista v=Aceita.viu(Aceita.ROTA,fare,km,now);if(!Aceita.quer(Aceita.ROTA,now))return false;
        if(Aceita.trocou(v,Aceita.em)){Aceita.fim(service,false,"Mudou a corrida");return true;}
        if(mudou){pendingUrgent=true;return true;} // a janela mudou durante a foto: olha de novo antes de tocar
        vozAgora=true;try{
            if(Aceita.pede==Aceita.RECUSAR){boolean ok;if(botao!=null){AccessibilityNodeInfo r=findRefuse(root,0);if(r==null)return false;ok=r.performAction(AccessibilityNodeInfo.ACTION_CLICK);}else{if(recusa==null)return false;ok=tap(recusa,windowId);}
                refusedId=offerId;ledger.manual(offerId,"recusou por voz");lastMessage="Recusou • por voz";trail("recusou por voz "+offerId+": "+money(fare));Aceita.fim(service,ok,"Recusei");return true;}
            double pk=-1;try{double[] fl=Tempo.legs(raw);if(fl!=null)pk=fl[2];}catch(Throwable ignored){}
            if((busy99()||Busy.inRota(service,now))&&!Busy.encaixeNow(now)&&!Chegando.pode(service,true,pk,now)){trail("não aceitou por voz: já tem corrida");Aceita.fim(service,false,"Tu já está em corrida");return true;}
            lastRaw=raw;lastMessage="Aceita • você mandou por voz";boolean ok;
            if(botao!=null)ok=click(botao,fare,rate);else{ledger.attempt(offerId,now,fare,rate,"image");trail("aceitou por voz (imagem) "+money(fare)+" "+rateTxt(rate));if(fare>0)Ultima.set(service,"Rota 77",fare,kmOf(fare,rate),timeMin,"você mandou por voz",raw,false);gate.attempted(SystemClock.uptimeMillis());ok=tap(aceita,windowId);}
            if(ok)sent(key,"voz");Aceita.fim(service,ok,ok?"Aceitei":"O botão não respondeu");return true;
        }finally{vozAgora=false;}
    }
    /** 4.35: decisão e toque com os textos já lidos neste ciclo; o cartão da oferta é montado depois do toque. */
    private void decide(String key,List<String> texts,List<AccessibilityNodeInfo> buttons,String raw,AccessibilityNodeInfo root){
        long fare0=readOfferCents(buttons.get(0));
        if(fare0<0)fare0=cardFareCents(texts,Rota77Policy.hasRate(texts)?Rota77Policy.uniqueRate(texts):Double.NaN); // 5.51
        record(key, texts, "accessibility", fare0);
        if(vozRota(key,texts,raw,fare0,buttons.get(0),root,null,null,-1,false))return; // 5.288
        if(areaGuard(raw))return;
        // Financial flags remain in the normal offer renderer and history.
        if(!crossOk(raw))return;
        volta=VoltaCentro.applies(service,raw); // 5.88
        lastRaw=raw; longe=VoltaCentro.longeFloor(service,raw); centroName=VoltaCentro.centralName(service,raw); centro=centroName==null?0:VoltaCentro.centralFloor(service,raw); // 5.100 / 5.124
        if (!enabled()) {ledger.manual(offerId,"automático pausado");lastMessage="Manual • automático pausado";return;}
        String danger=Alertas.dangerReason(raw); // 5.52: local perigoso nunca é aceito sozinho
        if(danger!=null){ledger.manual(offerId,danger);lastMessage="Manual • "+danger;return;}
        String alert=Alertas.blockReason(raw);
        if(Alertas.bairroAtNight(alert)){String why="bairro depois das 18h: "+Alertas.bairroName(alert);if(!offerId.equals(refusedId)){AccessibilityNodeInfo rec=findRefuse(root,0);if(rec!=null){refusedId=offerId;boolean ok=rec.performAction(AccessibilityNodeInfo.ACTION_CLICK);ledger.manual(offerId,"recusou: "+why);lastMessage=(ok?"Recusou • ":"Manual • ")+why;return;}}ledger.manual(offerId,why);lastMessage="Manual • "+why;return;} // 5.68
        final boolean listed=alert!=null; // 4.99: bairro/mercado da lista só com R$14 e R$2,80/km (Ajustes > Bairros e mercados)
        if(!ledger.canAttempt(offerId) || !gate.allows(offerId,SystemClock.uptimeMillis()))return;
        double screenRate=Rota77Policy.hasRate(texts)?Rota77Policy.uniqueRate(texts):Double.NaN;
        boolean missingFare=false,eligibleSeen=false,clickSent=false;
        cardFare=-1;
        for (AccessibilityNodeInfo button : buttons) {
            long fare=readOfferCents(button);
            double rate=Double.isNaN(screenRate)?readOfferRate(button):screenRate;
            if(fare<0)fare=cardFareCents(texts,rate); // 5.51: botão só "Aceitar (10)"
            if(fare>0){cardFare=fare;cardRate=rate;}
            if(!eligible(fare,rate) || (listed && !Alertas.passes(fare,rate,Alertas.minCents(),Alertas.rateCents()))) {
                if(grandeWhy!=null&&!listed){ficaGrande(fare);continue;} // 5.269: não aceita nem recusa: você decide
                missingFare |= fare<0 || Double.isNaN(rate);
                if(listed && eligible(fare,rate)){ledger.manual(offerId,listedReason(alert));lastMessage="Manual • "+listedReason(alert);continue;}
                // 5.64 (Eric, 01/12): abaixo de R$1,50/km rodado nem propõe: aperta Recusar
                // 5.75 (Eric, 01/12 13:32): sem como negociar (não tem Negocia na tela), também aperta Recusar
                boolean canNegotiate=false;for(String t:texts){String n=Rota77Policy.normalize(String.valueOf(t));if(n.contains("negocia")||n.contains("oferta customizada")||n.contains("fazer oferta")){canNegotiate=true;break;}}
                boolean hard=hardRefuse;if(((fare>0 && !Double.isNaN(rate)) || hard) && (hard || lowForNeg(fare,rate) || (!canNegotiate && !listed)) && !offerId.equals(refusedId) /* 5.119: no pico abaixo de R$1,70 é Recusar; 5.136: tempo abaixo de R$0,65/min */){AccessibilityNodeInfo rec=findRefuse(root,0);if(rec!=null){refusedId=offerId;boolean ok=rec.performAction(AccessibilityNodeInfo.ACTION_CLICK);String rw=hard?lastMessage.replace("Recusa • ",""):lowForNeg(fare,rate)?lowTxt(rate):"abaixo da regra e sem Negocia ("+manualReason(fare,rate)+")";ledger.manual(offerId,"recusou: "+rw);lastMessage=ok?"Recusou • "+rw:"Manual • Recusar não respondeu";trail("recusou "+offerId+": "+money(fare)+" "+rateTxt(rate)+" • "+rw);return;}}
                ledger.manual(offerId,manualReason(fare,rate));
                lastMessage="Manual • "+manualReason(fare,rate);
                trailOnce("manual "+offerId+": "+money(fare)+" "+rateTxt(rate)+" • "+(listed?listedReason(alert):manualReason(fare,rate))+(canNegotiate?" • tem Negocia":" • sem Negocia"));
                continue;
            }
            eligibleSeen=true;
            if(!lastMessage.startsWith("Aceita"))lastMessage="Aceita • passou na regra do km"; /* 5.149: o diagnóstico mostrava o motivo da oferta anterior ("Recusou") */
            if (click(button,fare,rate)) { clickSent=true; sent(key, "accessibility"); break; }
        }
        rotaCard(clickSent);
        if(Rota77Policy.needsImageFallback(missingFare,eligibleSeen,clickSent))screenshot(root.getWindowId(),true);
        // Under R$12 or unreadable: retain flags/history; leave acceptance manual.
    }
    /** 5.190 (Eric, 11/12 11:46: "Rota 77 não tá aparecendo cartão"): cartão pequeno em toda oferta do Rota, com o que o app fez. */
    private long cardFare=-1;private double cardRate=Double.NaN;
    private void rotaCard(boolean accepted){try{if(cardFare<=0)return;String m=lastMessage==null?"":lastMessage;int v;String why=m.replaceFirst("^[^•]*•\\s*","");
        if(accepted||m.startsWith("Aceita"))v=Cartao.BOA;else if(m.startsWith("Recus"))v=Cartao.RUIM;else if(m.startsWith("Uma corrida")||m.contains("corrida do Rota 77 em andamento"))v=Cartao.EM_CORRIDA;else if(m.startsWith("Manual"))v=Cartao.MANUAL;else return;
        if(v==Cartao.BOA)why="";double km=!Double.isNaN(cardRate)&&cardRate>0?cardFare/100.0/cardRate:-1;double pk=-1;try{double[] fl=Tempo.legs(lastRaw);if(fl!=null){pk=fl[2];if(km<=0)km=fl[2]+fl[3];}}catch(Throwable ignored){}
        Cartao.show(service,"Rota",cardFare,km,pk,v,why);}catch(Throwable ignored){}}
    private String refusedId="";
    /** 5.80: cada decisão do Rota vai para o diagnóstico (antes só aparecia o "expirada", sem saber o porquê). */
    private String trailed="";
    private void trail(String msg){try{Trail.log(service.getFilesDir(),"rota77 decisão",msg);}catch(Throwable ignored){}}
    private void trailOnce(String msg){String k=msg.length()>60?msg.substring(0,60):msg;if(k.equals(trailed))return;trailed=k;trail(msg);}
    private static String money(long c){return c<0?"valor não lido":String.format(java.util.Locale.ROOT,"R$%.2f",c/100.0).replace('.',',');}
    private static String rateTxt(double r){return Double.isNaN(r)||Double.isInfinite(r)?"R$/km não lido":String.format(java.util.Locale.ROOT,"R$%.2f/km",r).replace('.',',');}
    private AccessibilityNodeInfo findRefuse(AccessibilityNodeInfo n,int depth){if(n==null||depth>40)return null;if(depth==0&&!vozAgora&&!Jornada.rejeitaAgora())return null; /* 5.170: auto rejeita desligado (em corrida o X continua) */CharSequence t=n.getText(),d=n.getContentDescription();String v=Rota77Policy.normalize(String.valueOf(t!=null?t:d!=null?d:"")).trim();if(v.matches("recusar(?: corrida)?")){AccessibilityNodeInfo c=n;int up=0;while(c!=null&&!c.isClickable()&&up<3){c=c.getParent();up++;}if(c!=null&&c.isClickable())return c;}for(int i=0;i<n.getChildCount();i++){AccessibilityNodeInfo r=findRefuse(n.getChild(i),depth+1);if(r!=null)return r;}return null;}
    private void collect(AccessibilityNodeInfo n, List<String> texts, List<AccessibilityNodeInfo> buttons, int[] count) {
        if (n == null || count[0]++ > 800) return;
        if (n.isVisibleToUser()) {
            CharSequence text = n.getText(), desc = n.getContentDescription();
            if (text != null) texts.add(text.toString());
            if (desc != null && !desc.equals(text)) texts.add(desc.toString());
            if (n.isEnabled() && (Rota77Policy.isAccept(text) || Rota77Policy.isAccept(desc))) buttons.add(n);
        }
        for (int i = 0; i < n.getChildCount(); i++) collect(n.getChild(i), texts, buttons, count);
    }
    /** Registro rápido da oferta (sem cartão na tela): só o necessário para decidir e tocar. */
    private void record(String key,List<String> texts,String source,long fare) {
        if(!key.equals(offerKey)){savedOffer=null;offerKey=key;}
        int flag=savedOffer==null?-1:service.rotaVerdict(savedOffer);
        String joined=String.join("\n",texts);
        String id=ledger.observe(Rota77App.order(joined),Rota77Policy.fingerprint(joined),System.currentTimeMillis(),fare,flag);
        if(Rota77Policy.manualArea(joined))ledger.blockArea(id);
        if("accessibility".equals(source))ledger.rate(id,Rota77Policy.uniqueRate(texts));
        if(!id.equals(offerId)){offerId=id;pendingSeenLog=true;}
    }
    private boolean pendingSeenLog;
    /** Cartão da oferta, cores, voz e alertas: depois da decisão, para não atrasar o toque. */
    private void show(String key,List<String> texts,String source){
        try{
            if(!key.equals(offerKey))return;
            if(savedOffer==null){
                savedOffer=service.rotaObserve(texts);
                if(savedOffer!=null){cardUp=true;if(offerSeenAt==0 || "image".equals(source))offerPresent("image".equals(source));}
                if(savedOffer!=null && !sentId.isEmpty() && sentId.equals(offerId) && sentOffer==null)sentOffer=savedOffer;
                if(savedOffer!=null){String joined=String.join("\n",texts);ledger.observe(Rota77App.order(joined),Rota77Policy.fingerprint(joined),System.currentTimeMillis(),-1,service.rotaVerdict(savedOffer));}
            }
            if(pendingSeenLog){pendingSeenLog=false;log("offer_seen",offerId,source,savedOffer);}
        }catch(Exception e){lastMessage="Rota77: cartão "+e.getClass().getSimpleName();}
    }
    private void observe(String key,List<String> texts,String source,long fare){record(key,texts,source,fare);show(key,texts,source);}
    /** 5.51: cartão sem "Aceitar por R$" (só "Aceitar (10)", ex.: corrida com 77promo/1.2x): o preço é o primeiro valor sozinho depois de "Recusar",
     *  e só vale se bater com o R$/km da tela × (busca + viagem) — assim saldo da carteira ou outro valor nunca vira preço. 29/11: R$40,30 a R$2,43/km ficou manual. */
    private static final java.util.regex.Pattern LEG_KM=java.util.regex.Pattern.compile("\\((\\d+(?:[.,]\\d+)?)\\s*(km|m)\\)");
    public static long cardFareCents(List<String> labels,double rate){
        if(labels==null||Double.isNaN(rate)||Double.isInfinite(rate)||rate<=0)return -1;
        int i=0;for(;i<labels.size();i++)if(Rota77Policy.normalize(labels.get(i)).trim().startsWith("recusar"))break;
        if(i>=labels.size())return -1;
        long fare=-1;for(int j=i+1;j<labels.size()&&j<=i+3;j++){long c=Rota77Policy.moneyLabelCents(labels.get(j));if(c>=0){fare=c;break;}}
        if(fare<=0)return -1;
        double km=0;for(String l:labels){java.util.regex.Matcher m=LEG_KM.matcher(Rota77Policy.normalize(l));while(m.find()){double v=Double.parseDouble(m.group(1).replace(',','.'));km+="m".equals(m.group(2))?v/1000:v;}}
        if(km<=0)return -1;
        double expected=rate*km*100;
        return Math.abs(fare-expected)<=Math.max(100,expected*0.05)?fare:-1;
    }
    private long readOfferCents(AccessibilityNodeInfo button) {
        CharSequence label=button.getText()!=null?button.getText():button.getContentDescription();
        long explicit=Rota77Policy.buttonFareCents(label==null?"":label.toString());
        if(explicit<0 && button.getContentDescription()!=null)explicit=Rota77Policy.buttonFareCents(button.getContentDescription().toString());
        if(explicit>=0)return explicit;
        AccessibilityNodeInfo active=visibleRoot(service);Rect screen=new Rect();if(active!=null)active.getBoundsInScreen(screen);
        AccessibilityNodeInfo parent=button.getParent();
        for(int i=0;i<5 && parent!=null;i++,parent=parent.getParent()){
            // Never infer the fare from the whole screen (it may include wallet balance).
            if(parent.getParent()==null)break;
            Rect bounds=new Rect();parent.getBoundsInScreen(bounds);
            if(!screen.isEmpty() && bounds.top<screen.top+screen.height()*0.15)continue;
            List<String> text=new ArrayList<>();
            collect(parent,text,new ArrayList<AccessibilityNodeInfo>(),new int[]{0});
            long amount=Rota77Policy.uniqueFareCents(text);
            if(amount>=0)return amount;
        }
        return -1;
    }
    /** 5.39: com o modo pagar o carro ligado, o Rota segue a mesma régua da 99: pagando o carro, a partir do custo do km e da corrida mínima; pago, a partir do R$/km de lucro. */
    private String volta=null;
    private long centro=0; private String centroName;
    /** 5.124: motivo falado quando o lugar decidiu ("de São Bento pro Centro" / "termina em Hidráulica"). */
    private String placeSpoken(){try{String v=VoltaCentro.applies(service,lastRaw==null?"":lastRaw);String sp=VoltaCentro.spoken(v);if(!sp.isEmpty())return ", "+sp;if(centroName!=null&&!Negocia99.peakNow)return ", termina em "+centroName;}catch(Throwable ignored){}return "";}
    private String lastRaw; // 5.124: destino central fora do pico, R$1,60/km
    private long longe=0; // 5.100: destino em bairro longe -> fora do pico a partir de R$1,90/km
    /** 5.136: regra por tempo da oferta atual (calculada no eligible): quanto tem que pagar e os minutos (busca + viagem); -1 sem a regra. */
    private long timeNeed=-1; private double timeMin=-1;
    private boolean hardRefuse; // 5.179: Só perto / corrida com parada = aperta Recusar (não deixa pra você nem negocia)
    private String grandeWhy; // 5.269
    private boolean eligible(long fare,double rate){grandeWhy=null;boolean ok=eligible0(fare,rate);if(ok){grandeWhy=Grande.rota(lastRaw,fare);if(grandeWhy!=null){lastMessage="Manual • "+grandeWhy;return false;}}return ok;}
    private void ficaGrande(long fare){ledger.manual(offerId,grandeWhy);double[] l=Tempo.legs(lastRaw);Grande.avisa(service,"no Rota",offerId,fare,l==null?0:l[3]);}
    private boolean eligible0(long fare,double rate){hardRefuse=false;if(fare>0&&rate>0)Curta.anota(lastRaw,fare/100.0/rate); // 5.291

        try{double[] fl=Tempo.legs(lastRaw);String fb=fl==null?null:Filtros.block(Filtros.buscaNoRota?fl[2]:-1,fl[2]+fl[3],fare);if(fb==null)fb=Paradas.block(lastRaw,fare,fl==null?-1:fl[2]+fl[3]);if(fb!=null){lastMessage="Recusa • "+fb;hardRefuse=true;return false;}if(Negocia99.reguaOn){boolean ok=Negocia99.rotaCorridaoOk(fare,rate);lastMessage=(ok?"Aceita • ":"Recusa • ")+"Rota: "+Negocia99.reguaTxt()+(ok?"":Curta.pequena(fare)&&rate>0?" ("+Curta.conta(fare,fare/100.0/rate)+")":(!Double.isNaN(rate)&&rate>=1.5?" (negocia)":""));hardRefuse=!ok&&(Double.isNaN(rate)||rate<1.5||Curta.pequena(fare));return ok;} /* 5.200; 5.209: depois do filtro de busca e das paradas */if(fl!=null&&Longa.ok(fl[2]+fl[3],fare)&&Longa.placeOk(lastRaw)){lastMessage="Aceita • corrida longa: "+String.format(java.util.Locale.ROOT,"%.1f",fl[2]+fl[3])+" km a "+money(Math.round(fare/(fl[2]+fl[3])))+"/km (a partir de R$18 e R$1,50/km rodado, no pico também)";return true;} /* 5.183 */}catch(Throwable ignored){} /* 5.170: filtros "Só perto"; 5.179: com parada só com R$3,00/km rodado */
        if(Negocia99.reguaOn){if(Paradas.count(lastRaw)>0){lastMessage="Recusa • corrida com parada";hardRefuse=true;return false;}boolean ok=Negocia99.rotaCorridaoOk(fare,rate);lastMessage=(ok?"Aceita • ":"Recusa • ")+"Rota: "+Negocia99.reguaTxt()+(ok?"":Curta.pequena(fare)&&rate>0?" ("+Curta.conta(fare,fare/100.0/rate)+")":(!Double.isNaN(rate)&&rate>=1.5?" (negocia)":""));hardRefuse=!ok&&(Double.isNaN(rate)||rate<1.5||Curta.pequena(fare));return ok;} // 5.209: km não lido
        timeNeed=-1;timeMin=-1;
        if(Tempo.active()){ // 5.155: no pico só o km • 5.136 (Eric, 07/12 21:21): só o tempo decide (R$1,00/min), com a mínima e o piso de bairro longe
            boolean pk0=Negocia99.picoOn&&Negocia99.peakNow&&!Negocia99.idleNow;
            double[] tl=Tempo.legs(lastRaw);
            if(tl!=null&&fare>0){timeMin=tl[0]+tl[1];timeNeed=Tempo.need(timeMin,tl[2]+tl[3],Negocia99.rotaMinCents(pk0,Rota77App.minimum(service)),longe); // 5.137: bairro longe: tempo e km (R$1,90/km), até no pico
                if(fare>=timeNeed){if(longe<=0){lastMessage="Aceita • tempo: "+Tempo.brief(fare,timeMin)+" (pede "+money(timeNeed)+")";return true;}} /* 5.145: bairro longe pagou o tempo: ainda tem que passar no km */
                else if(longe>0){lastMessage="Recusa • bairro longe: tem que pagar o tempo e o km (tempo: "+Tempo.brief(fare,timeMin)+"; pede "+money(timeNeed)+")";return false;}} /* 5.143: não passou no tempo, confere o km (vale o mais perto); 5.145: bairro longe não */
        }
        if(Negocia99.curtaRuim(fare,!Double.isNaN(rate)&&rate>0?fare/100.0/rate:0)||(fare>=0&&fare<Negocia99.CURTA_MIN_CENTS)){lastMessage="Recusa • corridinha abaixo de R$8,50 ou de R$2,70/km";return false;} // 5.131
        boolean pk=Negocia99.picoOn&&Negocia99.peakNow&&!Negocia99.idleNow; // 5.110: no pico vale só a regra do pico (volta e curta ficam pra fora do pico)
        if(volta!=null&&fare>=(pk?Math.max(Negocia99.foraMinCents,Negocia99.picoMinCents-Negocia99.TOL_MIN_CENTS):Negocia99.foraMinCents)&&!Double.isNaN(rate)&&Math.round(rate*100)>=VoltaCentro.rateFor(pk)){lastMessage="Aceita • "+volta+(pk?" (pico: a partir de R$1,90/km)":"");return true;} // 5.88: longe e voltando pro centro: R$1,50/km; 5.162: no pico também, a partir de R$1,90/km
        long[] car=carRule();
        if(!pk&&car!=null&&Negocia99.shortOk(fare,!Double.isNaN(rate)&&rate>0?fare/100.0/rate:0,car[1]))return true; // 5.87: curta a R$2,50/km+
        if(car!=null)return fare>=car[1] && !Double.isNaN(rate) && !Double.isInfinite(rate) && Math.round(rate*100)>=(RotaNegociaPolicy.shortRuleOn&&fare<RotaNegociaPolicy.shortFareCents?Math.max(car[0],RotaNegociaPolicy.shortRateCents):car[0]); // 5.75: curta (abaixo de R$16) fora do pico só a partir de R$1,85/km
        return Rota77Policy.eligible(fare,Rota77App.minimum(service),rate,Rota77App.rateMinimum(service));
    }
    private long carLoadedAt;
    /** 5.40: atualiza o modo pagar o carro só quando não tem oferta na tela (no máximo a cada 5 s). */
    private void refreshCar(){long now=SystemClock.uptimeMillis();if(carLoadedAt!=0&&now-carLoadedAt<5000)return;carLoadedAt=now;try{Negocia99.load(service);}catch(Throwable ignored){}}
    /** {R$/km em centavos, corrida mínima em centavos} do modo pagar o carro, ou null se desligado. */
    private long[] carRule(){
        // 5.40: nada de ler arquivo/preferências na hora do toque: usa o que já foi carregado (atualizado fora da oferta)
        if(carLoadedAt==0)refreshCar();
        if(Negocia99.picoOn){ // 5.66/5.82: pico R$2,50/km e R$12; fora do pico R$1,65/km (R$15+) ou R$2,00/km; parado 15 min vale o de fora do pico
            boolean peak=Negocia99.peakNow&&!Negocia99.idleNow;
            long lg=peak?0:longe; // 5.100: destino longe fora do pico: R$1,90/km (nem a grande a R$1,50 vale)
            long r=Math.max(peak?Negocia99.picoRateCents:Negocia99.foraRateCents,lg),m=Rota77App.minimum(service);
            m=Negocia99.rotaMinCents(peak,m); // 5.130 (Eric, 07/12 17:00: aceitou R$7,23 a ~R$2/km): fora do pico a mínima é a do app (R$8,50), não a do Rota (R$7); abaixo dela só a curta a R$2,50/km+
            if(peak){r-=Negocia99.TOL_RATE_CENTS;m-=Negocia99.TOL_MIN_CENTS;}
            if(!peak&&Negocia99.idleNow&&Negocia99.encaixeOn)r=Math.min(r,Math.max(Negocia99.encaixeRateCents,lg));
            long ct=peak||lg>0?0:centro; if(ct>0)r=Math.min(r,Math.max(ct,Negocia99.foraRateCents)); // 5.124 // 5.118: parado 10 min, R$15+ a partir de R$1,45/km (como na 99) // 5.109: margem no pico (R$0,08/km e R$0,80)
            RotaNegociaPolicy.carRateCents=r;RotaNegociaPolicy.shortRuleOn=!peak;RotaNegociaPolicy.minFareCents=m;RotaNegociaPolicy.shortFareCents=Negocia99.foraLongFareCents;RotaNegociaPolicy.shortRateCents=Math.max(ct>0?Math.min(Negocia99.foraShortRateCents,ct):Negocia99.foraShortRateCents,lg);RotaNegociaPolicy.longeCents=lg;RotaNegociaPolicy.negTargetCents=Negocia99.idleNow?0:(peak?Negocia99.picoRateCents:Math.max(Negocia99.rotaNegTargetCents,lg));return new long[]{r,m}; // 5.82: parado 15 min aceita direto o que paga o aceite
        }
        if(!Negocia99.carModeOn){RotaNegociaPolicy.carRateCents=0;return null;}
        long r=Negocia99.carPaid?Negocia99.tardeRateCents:Math.max(Negocia99.payRateCents,Negocia99.MIN_RATE_CENTS);
        r=Math.max(r,Rota77App.rateMinimum(service)); // 5.61: o R$/km próprio do Rota (Ajustes) vale como piso
        long m=Rota77App.minimum(service); // 5.42: corrida mínima própria do Rota (Ajustes > Corrida mínima)
        RotaNegociaPolicy.carRateCents=r;
        return new long[]{r,m};
    }
    /** 5.159: por que aceitou (cartão "Dados da corrida"). */
    private static double kmOf(long fare,double rate){return Double.isNaN(rate)||Double.isInfinite(rate)||rate<=0?-1:fare/100.0/rate;}
    private String acceptReason(long fare,double rate){
        if(lastMessage!=null&&lastMessage.startsWith("Aceita • "))return lastMessage.substring(9)+" • "+rateTxt(rate);
        StringBuilder b=new StringBuilder("pagou ").append(rateTxt(rate));
        try{if(timeMin>0)b.append(" • ").append(Tempo.brief(fare,timeMin));}catch(Throwable ignored){}
        try{long[] car=carRule();if(car!=null)b.append(" • régua: mínima R$").append(RotaNegociaPolicy.input(car[1])).append(" e R$").append(RotaNegociaPolicy.input(car[0])).append("/km");else b.append(" • acima do piso do Rota");}catch(Throwable ignored){}
        return b.toString();
    }
    private String manualReason(long fare,double rate){
        if(fare<0)return "preço não confirmado";
        if(timeNeed>0&&timeMin>0)return "abaixo de "+Tempo.rateTxt()+" (tempo: "+Tempo.brief(fare,timeMin)+"; pede "+money(timeNeed)+")"; // 5.136
        if(Double.isNaN(rate) || Double.isInfinite(rate))return "R$/km não confirmado; piso obrigatório de R$1,50/km";
        long[] car=carRule();
        if(car!=null)return fare<car[1]?"abaixo da corrida mínima de R$"+RotaNegociaPolicy.input(car[1])+(Negocia99.carPaid?" (carro pago)":" (pagando o carro)"):"abaixo de R$"+RotaNegociaPolicy.input(car[0])+"/km"+(RotaNegociaPolicy.longeCents>0?" (destino em bairro longe)":Negocia99.carPaid?" (carro pago)":" (pagando o carro)");
        if(rate<1.50)return "abaixo do piso obrigatório de R$1,50/km";
        return fare<Rota77App.minimum(service)?"valor abaixo do mínimo automático":"taxa abaixo do mínimo automático";
    }
    private double readOfferRate(AccessibilityNodeInfo button){
        AccessibilityNodeInfo root=visibleRoot(service);if(target(root)){List<String> labels=new ArrayList<>();collect(root,labels,new ArrayList<AccessibilityNodeInfo>(),new int[]{0});if(Rota77Policy.hasRate(labels))return Rota77Policy.uniqueRate(labels);}
        AccessibilityNodeInfo node=button;
        for(int i=0;i<7 && node!=null;i++,node=node.getParent()){
            List<String> text=new ArrayList<>();collect(node,text,new ArrayList<AccessibilityNodeInfo>(),new int[]{0});
            if(Rota77Policy.hasRate(text))return Rota77Policy.uniqueRate(text);
        }
        return Double.NaN;
    }
    private boolean areaGuard(String raw){
        if(Rota77Policy.manualArea(raw) || ledger.specialArea(offerId)){
            double rate=Rota77Policy.uniqueRate(java.util.Arrays.asList(raw.split("\n")));
            if(Rota77Policy.areaRateAllowed(rate)){ledger.allowArea(offerId);return false;}
            ledger.blockArea(offerId);lastMessage="Manual • bairro exige acima de R$2,20/km";return true;
        }
        return ledger.areaBlocked(offerId);
    }

    private boolean nativeAreaGuard(){AccessibilityNodeInfo root=visibleRoot(service);if(!target(root))return true;List<String> labels=new ArrayList<>();collect(root,labels,new ArrayList<AccessibilityNodeInfo>(),new int[]{0});return areaGuard(String.join("\n",labels));}
    /** 4.35: valor e R$/km já conferidos neste mesmo ciclo; aqui só confere se o botão continua o mesmo e toca. */
    private boolean click(AccessibilityNodeInfo button,long fare,double checkedRate) {
        if (!enabled() && !vozAgora || !button.refresh() || !button.isVisibleToUser() || !button.isEnabled()) return false;
        // 4.37: só desiste se o próprio botão mostrar outro valor. Texto vazio ou só na descrição não trava mais o toque.
        CharSequence t=button.getText(),dsc=button.getContentDescription();
        CharSequence label=Rota77Policy.isAccept(t)?t:Rota77Policy.isAccept(dsc)?dsc:null;
        long now=label==null?-1:Rota77Policy.buttonFareCents(label.toString());
        if(now>=0 && fare>=0 && now!=fare)return false;
        if(!vozAgora&&busy99()&&!Busy.encaixeNow(System.currentTimeMillis())){lastMessage="Uma corrida por vez • corrida ou pedido da 99 em andamento";trail("não aceitou "+(fare>=0?String.format(java.util.Locale.ROOT,"R$%d,%02d",fare/100,fare%100):"")+": corrida ou pedido da 99 em andamento");return false;} // 5.133: última trava antes do toque
        if(!vozAgora&&(!ledger.canAttempt(offerId) || !gate.allows(offerId,SystemClock.uptimeMillis())))return false;
        gate.attempted(SystemClock.uptimeMillis());
        trail("aceitou "+(fare>=0?String.format(java.util.Locale.ROOT,"R$%d,%02d",fare/100,fare%100):"valor não lido")+(Double.isNaN(checkedRate)?"":String.format(java.util.Locale.ROOT," a R$%.2f/km",checkedRate))+" • "+lastMessage+" • toque "+(SystemClock.uptimeMillis()-tickT0)+" ms depois de ler a tela"); // 5.133: o aceite rápido não aparecia no diagnóstico
        boolean retry=ledger.attempts(offerId)>=1;
        boolean done=false;
        // If ACTION_CLICK was acknowledged but the same offer remains, try a real tap.
        if(retry){Rect r=new Rect();button.getBoundsInScreen(r);done=tap(r,button.getWindowId());}
        else{
            AccessibilityNodeInfo node = button;
            for (int i = 0; i < 5 && node != null && !done; i++, node = node.getParent())
                if (node.isClickable() && node.isEnabled() && node.isVisibleToUser() && node.performAction(AccessibilityNodeInfo.ACTION_CLICK))done=true;
            if(!done){Rect bounds = new Rect(); button.getBoundsInScreen(bounds);done=tap(bounds, button.getWindowId());}
            else ledger.actionResult(offerId,System.currentTimeMillis(),"accessibility_action_accepted");
        }
        ledger.attempt(offerId,System.currentTimeMillis(),fare,checkedRate,"accessibility");
        if(fare>0)Ultima.set(service,"Rota 77",fare,kmOf(fare,checkedRate),timeMin,acceptReason(fare,checkedRate),lastRaw,true); // 5.159: cartão da bolinha (voz só se ligada)
        return done;
    }
    private boolean tap(Rect rect, int windowId) {
        if (!enabled() && !vozAgora || rect == null || rect.isEmpty()) return false;
        AccessibilityNodeInfo active = visibleRoot(service);
        if (!target(active) || active.getWindowId() != windowId) return false;
        Rect window = new Rect(); active.getBoundsInScreen(window);
        int x = rect.centerX(), y = rect.centerY();
        if (!window.contains(x, y)) return false;
        Path path = new Path(); path.moveTo(x, y);
        GestureDescription gesture = new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(path, 0, 40)).build();
        final String gestureOffer=offerId;
        return service.dispatchGesture(gesture, new AccessibilityService.GestureResultCallback(){
            @Override public void onCompleted(GestureDescription g){ledger.actionResult(gestureOffer,System.currentTimeMillis(),"gesture_completed");}
            @Override public void onCancelled(GestureDescription g){ledger.actionResult(gestureOffer,System.currentTimeMillis(),"gesture_cancelled");}
        },null);
    }
    private void sent(String key, String source) {
        ledger.sent(offerId,System.currentTimeMillis());
        sentId = offerId; sentOffer = savedOffer; 
        CopilotService.autoAccepted++;
        CopilotService.lastAutoAccept = "Rota77: toque enviado (" + source + ")";
        lastMessage = CopilotService.lastAutoAccept;
        log("click_sent", sentId, source, savedOffer);
    }
    public static void testSound(Context c){try{final android.media.ToneGenerator tone=new android.media.ToneGenerator(android.media.AudioManager.STREAM_NOTIFICATION,90);tone.startTone(android.media.ToneGenerator.TONE_PROP_ACK,600);new Handler(Looper.getMainLooper()).postDelayed(new Runnable(){public void run(){tone.release();}},900);}catch(Exception ignored){}}
    private void acceptSound(String id){if(Store.prefs(service).getBoolean("rota77AcceptSound",true) && ledger.claimAcceptSound(id,System.currentTimeMillis()))testSound(service);}
    private void confirm() {
        log("trip_state_observed", sentId, "trip_screen", sentOffer);
        if (sentOffer != null) service.rotaConfirm(sentOffer);
        sentId = "";
        lastMessage = "Rota77: aceite identificado na tela da corrida";
    }
    private List<Rect> overlayMasks(){
        List<Rect> masks=new ArrayList<>();
        try{for(AccessibilityWindowInfo window:service.getWindows())if(window.getType()==AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY && service.getPackageName().equals(Olhos.dono(window))){Rect bounds=new Rect();window.getBoundsInScreen(bounds);if(!bounds.isEmpty())masks.add(bounds);}}catch(Exception ignored){}
        return masks;
    }
    private boolean overlayLine(Rect line,float sx,float sy,List<Rect> masks){
        Rect screen=new Rect(Math.round(line.left*sx),Math.round(line.top*sy),Math.round(line.right*sx),Math.round(line.bottom*sy));
        for(Rect mask:masks)if(Rect.intersects(screen,mask))return true;
        return false;
    }
    /**
     * 4.35: captura urgente (oferta nova ou tela mudou) sai em até 350 ms da anterior, o mínimo que o Android aceita;
     * sem oferta, a cada 600 ms como antes. Se uma leitura antiga ainda está em andamento, a nova captura sai
     * assim que ela termina. O preparo da imagem (cópia e redução) roda fora da linha principal.
     */
    private boolean reserveCapture(long now,boolean urgent){
        long gap=urgent?URGENT_CAPTURE_MS:IDLE_CAPTURE_MS;
        if(now<nextCapture || now-lastCaptureStart<gap)return false;
        if(!ShotGate.take(now)){nextCapture=now+ShotGate.waitMs(now)+5;return false;}
        lastCaptureStart=now;return true;
    }
    private void captureFailed(int code,long now){
        if(code==3){shortFailures=Math.min(3,shortFailures+1);nextCapture=now+URGENT_CAPTURE_MS*shortFailures;}
        else nextCapture=now+1500;
    }
    private void ocrDone(){
        ocrBusy=false;
        if(pendingUrgent && !stopped){pendingUrgent=false;handler.post(new Runnable(){public void run(){if(stopped)return;AccessibilityNodeInfo r=visibleRoot(service);if(target(r))screenshot(r.getWindowId(),true);}});}
    }
    private void screenshot(final int windowId) { screenshot(windowId, false); }
    private void screenshot(final int windowId, boolean urgent) {
        if (!Store.prefs(service).getBoolean("ocr",true) || Build.VERSION.SDK_INT < 30) return;
        if (ocrBusy) { if (urgent) pendingUrgent = true; return; }
        final TextRecognizer recognizer = service.rotaRecognizer();
        if (recognizer == null) return;
        AccessibilityNodeInfo captureRoot=visibleRoot(service);if(!target(captureRoot))return;
        final int actualWindow=captureRoot.getWindowId();captureWindow=actualWindow;
        long now=SystemClock.uptimeMillis();
        if(!reserveCapture(now,urgent)){
            if(urgent && !pendingUrgent){pendingUrgent=true;long wait=Math.max(Math.max(nextCapture,lastCaptureStart+URGENT_CAPTURE_MS)-now,10);handler.postDelayed(new Runnable(){public void run(){if(!pendingUrgent || stopped || ocrBusy)return;pendingUrgent=false;AccessibilityNodeInfo r=visibleRoot(service);if(target(r))screenshot(r.getWindowId(),true);}},wait);}
            return;
        }
        ocrBusy = true; lastOcr = now;
        final long captureAt = lastOcr;
        final List<Rect> masks=overlayMasks();
        final java.util.concurrent.Executor main=r->handler.post(r); // 5.266
        try {
            service.takeScreenshot(0, SHOT, new AccessibilityService.TakeScreenshotCallback() {
                @Override public void onFailure(final int code) { handler.post(new Runnable(){public void run(){captureFailures++;lastCaptureError=code;captureFailed(code,SystemClock.uptimeMillis());lastMessage=code==3?"Leitura visual aguardando intervalo do Android; leitura direta ativa":"Captura visual indisponível ("+code+"); leitura direta ativa";ocrDone();}}); }
                @Override public void onSuccess(AccessibilityService.ScreenshotResult result) {
                    handler.post(new Runnable(){public void run(){shortFailures=0;captureSuccessAt=System.currentTimeMillis();}});
                    Bitmap frame = null, image = null;
                    HardwareBuffer buffer = result.getHardwareBuffer();
                    try {
                        frame = Bitmap.wrapHardwareBuffer(buffer, result.getColorSpace());
                        if (frame == null) { handler.post(new Runnable(){public void run(){ocrDone();}}); return; }
                        final int sw = frame.getWidth(), sh = frame.getHeight();
                        image = frame.copy(Bitmap.Config.ARGB_8888, false);
                        if (image == null) { handler.post(new Runnable(){public void run(){ocrDone();}}); return; }
                        // 4.35: 75% do tamanho (como na 99): letras da oferta continuam legíveis e o reconhecimento fica ~40% mais rápido.
                        if (image.getWidth() > 900) {
                            int w=Math.round(image.getWidth()*0.75f);
                            Bitmap scaled = Bitmap.createScaledBitmap(image, w, Math.round(sh * (float) w / sw), true);
                            if (scaled != image) image.recycle(); image = scaled;
                        }
                        final Bitmap input = image;
                        final float scaleX = (float) sw / input.getWidth(), scaleY = (float) sh / input.getHeight();
                        recognizer.process(InputImage.fromBitmap(input, 0))
                            .addOnSuccessListener(main, new OnSuccessListener<Text>() {
                                @Override public void onSuccess(Text text) {
                                    try { onOcr(text, scaleX, scaleY, actualWindow, captureAt, masks); }
                                    catch(Exception e){ocrFailed(e);}
                                    finally { input.recycle(); ocrDone(); }
                                }
                            }).addOnFailureListener(main, new OnFailureListener() {
                                @Override public void onFailure(Exception e) { input.recycle(); ocrFailed(e); ocrDone(); }
                            });
                        image = null; // owned by task listeners
                    } catch (final Exception e) { if (image != null) image.recycle(); handler.post(new Runnable(){public void run(){ocrFailed(e);ocrDone();}}); }
                    finally { if (frame != null) frame.recycle(); buffer.close(); }
                }
            });
        } catch (Exception e) { ocrBusy = false; }
    }
    private void ocrFailed(Exception e){ocrErrors++;ocrError=e.getClass().getSimpleName()+": "+String.valueOf(e.getMessage());readStage="falha no reconhecimento";lastMessage="Falha de leitura visual; confira diagnóstico";}
    private void onOcr(Text result, float sx, float sy, int windowId, long captureAt,List<Rect> masks) {
        if(RotaNegociator.blocksAcceptance())return;
        ocrResults++;lastTextAt=System.currentTimeMillis();readStage="texto reconhecido";
        if (stopped || !Store.platformEnabled(service,"rota77"))return;
        lastOcrAgeMs=SystemClock.uptimeMillis()-captureAt;
        boolean stale=lastOcrAgeMs>1800;
        AccessibilityNodeInfo active = visibleRoot(service);
        foregroundPackage=active==null?"":String.valueOf(active.getPackageName());
        resultWindow=active==null?-1:active.getWindowId();
        if (!target(active)){windowDrops++;readStage="Rota fora de primeiro plano";return;}
        final boolean windowChanged=active.getWindowId()!=windowId;
        if(windowChanged){windowDrops++;readStage="janela Rota atualizada; leitura sem toque antigo";}
        List<String> currentText=new ArrayList<>();collect(active,currentText,new ArrayList<AccessibilityNodeInfo>(),new int[]{0});
        String currentRaw=String.join("\n",currentText);
        List<String> texts = new ArrayList<>(); List<Rect> buttons = new ArrayList<>();
        List<String> buttonLabels=new ArrayList<>(); List<Text.Line> imageLines=new ArrayList<>();
        for (Text.TextBlock b : result.getTextBlocks()) for (Text.Line line : b.getLines()) {
            if(line.getBoundingBox()!=null && overlayLine(line.getBoundingBox(),sx,sy,masks))continue;
            texts.add(line.getText()); imageLines.add(line);
            if (Rota77Policy.isAccept(line.getText()) && line.getBoundingBox() != null) {
                Rect r = line.getBoundingBox();
                buttons.add(new Rect(Math.round(r.left*sx), Math.round(r.top*sy), Math.round(r.right*sx), Math.round(r.bottom*sy)));
                buttonLabels.add(line.getText());
            }
        }
        readingSample(texts,stale?"image_stale":"image");
        ocrLines=texts.size();ocrButtons=buttons.size();
        if(stale){staleResults++;readStage="resultado antigo descartado";return;}
        if(finalScreen(currentRaw,"accessibility"))return;
        if(Rota77Policy.isTrip(currentRaw))ledger.trackTrip(Rota77App.order(currentRaw),System.currentTimeMillis());

        if(buttons.isEmpty()){
            for(int i=0;i<imageLines.size();i++){
                Text.Line first=imageLines.get(i);Rect box=first.getBoundingBox();if(box==null)continue;
                String combined=first.getText();Rect joined=new Rect(box);
                for(int j=i+1;j<Math.min(i+3,imageLines.size());j++){
                    Text.Line next=imageLines.get(j);Rect nb=next.getBoundingBox();if(nb==null || nb.top<box.top || nb.top-joined.bottom>Math.max(32,box.height()*2) || Math.abs(nb.centerX()-box.centerX())>Math.max(box.width(),nb.width()))break;
                    combined+=" "+next.getText();joined.union(nb);
                    if(Rota77Policy.isAccept(combined)){buttons.add(new Rect(Math.round(joined.left*sx),Math.round(joined.top*sy),Math.round(joined.right*sx),Math.round(joined.bottom*sy)));buttonLabels.add(combined);break;}
                }
            }
        }
        ocrLines=texts.size();ocrButtons=buttons.size();readStage=buttons.isEmpty()?"sem botão de aceite na imagem":"botão localizado";
        String imageRaw=String.join("\n",texts);if(buttons.isEmpty() && finalScreen(imageRaw,"image"))return;
        if(buttons.isEmpty() && Rota77Policy.isTrip(imageRaw))ledger.trackTrip(Rota77App.order(imageRaw),System.currentTimeMillis());
        if (buttons.isEmpty()) { gate.gone(); if (offerKey.startsWith("ocr:")) offerKey=""; if(Rota77Policy.isTrip(String.join("\n",texts))){String id=ledger.confirm(Rota77App.order(String.join("\n",texts)),System.currentTimeMillis());if(!id.isEmpty()){acceptSound(id);if(!sentId.isEmpty())confirm();}} ledger.gone(System.currentTimeMillis()); }
        if(buttons.isEmpty() && Rota77Policy.liveOffer(texts)){observe("ocr:"+Rota77Policy.fingerprint(imageRaw),texts,"image",-1);areaGuard(imageRaw);lastMessage="Oferta lida; botão ainda não localizado";}
        if(Negocia99.uberScreen(imageRaw)){lastMessage="tela do Uber: não é oferta do Rota";return;} // 5.220 (17/12 09:53–10:09: ofertas do Uber lidas como Rota, \"R$/km não confirmado\")
        if (buttons.size() != 1) return; // avoid an ambiguous image or unrelated text
        String currentOrder=Rota77App.order(currentRaw),imageOrder=Rota77App.order(String.join("\n",texts));
        if(!currentOrder.isEmpty() && !imageOrder.isEmpty() && !currentOrder.equals(imageOrder))return;
        String key = "ocr:" + Rota77Policy.fingerprint(String.join("\n", texts));
        long fare=Rota77Policy.buttonFareCents(buttonLabels.get(0));
        if(fare<0) {
            Rect screen=new Rect();active.getBoundsInScreen(screen);
            List<String> fares=new ArrayList<>();
            for(Text.Line line:imageLines){
                Rect r=line.getBoundingBox();if(r==null)continue;
                if(r.bottom*sy<buttons.get(0).top && r.centerY()*sy>screen.top+screen.height()*0.30 && r.left*sx<buttons.get(0).centerX())fares.add(line.getText());
            }
            fare=Rota77Policy.uniqueFareCents(fares);
        }
        if(fare<0)fare=cardFareCents(texts,Rota77Policy.hasRate(texts)?Rota77Policy.uniqueRate(texts):Double.NaN); // 5.51
        offerPresent(true);
        record(key,texts,"image",fare);
        try { cardFare=-1; decideImage(key,texts,imageRaw,currentRaw,fare,buttons.get(0),imageLines,sx,sy,active,windowChanged,windowId); }
        finally { show(key,texts,"image"); rotaCard(lastMessage.startsWith("Aceita")); }
    }
    private void decideImage(String key,List<String> texts,String imageRaw,String currentRaw,long fare,Rect button,List<Text.Line> imageLines,float sx,float sy,AccessibilityNodeInfo active,boolean windowChanged,int windowId){
        {Rect rv=null;for(Text.Line line:imageLines){Rect r=line.getBoundingBox();if(r!=null&&Rota77Policy.normalize(line.getText()).trim().matches("recusar(?: corrida)?")){rv=new Rect(Math.round(r.left*sx),Math.round(r.top*sy),Math.round(r.right*sx),Math.round(r.bottom*sy));break;}}
            if(vozRota(key,texts,imageRaw+"\n"+currentRaw,fare,null,null,button,rv,windowId,windowChanged))return;} // 5.288
        if(areaGuard(imageRaw) || areaGuard(currentRaw)){trailOnce("sem ação (imagem) "+offerId+": "+lastMessage);return;}
        String danger=Alertas.dangerReason(imageRaw+"\n"+currentRaw); // 5.52
        if(danger!=null){ledger.manual(offerId,danger);lastMessage="Manual • "+danger;return;}
        String alert=Alertas.blockReason(imageRaw+"\n"+currentRaw);
        if(Alertas.bairroAtNight(alert)){String why="bairro depois das 18h: "+Alertas.bairroName(alert);ledger.manual(offerId,why);lastMessage="Manual • "+why;return;} // 5.68
        final boolean listed=alert!=null;
        if(!crossOk(imageRaw+"\n"+currentRaw)){trailOnce("sem ação (imagem) "+offerId+": "+lastMessage);return;}
        volta=VoltaCentro.applies(service,imageRaw+"\n"+currentRaw); // 5.88
        lastRaw=imageRaw+"\n"+currentRaw; // 5.136: a regra por tempo lê os minutos daqui
        longe=VoltaCentro.longeFloor(service,imageRaw+"\n"+currentRaw); centroName=VoltaCentro.centralName(service,imageRaw+"\n"+currentRaw); centro=centroName==null?0:VoltaCentro.centralFloor(service,imageRaw+"\n"+currentRaw); // 5.100 / 5.124
        if(!enabled()){ledger.manual(offerId,"automático pausado");lastMessage="Manual • automático pausado";return;}
        if(!ledger.canAttempt(offerId)){trailOnce("sem ação (imagem) "+offerId+": oferta já tentada/encerrada no registro");return;}
        Rect rateScreen=new Rect();active.getBoundsInScreen(rateScreen);
        List<String> rateLabels=new ArrayList<>();
        for(Text.Line line:imageLines){Rect r=line.getBoundingBox();if(r==null)continue;
            if(r.bottom*sy<button.top && r.centerY()*sy>rateScreen.top+rateScreen.height()*0.30)rateLabels.add(line.getText());
        }
        double rate=Rota77Policy.uniqueRate(rateLabels);
        ledger.rate(offerId,rate);
        if(fare>0){cardFare=fare;cardRate=rate;}
        if(!eligible(fare,rate)) {
            if(grandeWhy!=null){ficaGrande(fare);return;} // 5.269
            // 5.80: pela imagem também aperta Recusar (abaixo de R$1,50/km, ou sem Negocia para propor)
            String allTxt=Rota77Policy.normalize(imageRaw+"\n"+currentRaw);boolean canNeg=allTxt.contains("negocia")||allTxt.contains("oferta customizada");
            if(fare>0&&!Double.isNaN(rate)&&!listed&&((timeNeed>0?lowForNeg(fare,rate):rate*100<RotaNegociaPolicy.NEGOTIATE_FROM_CENTS)||!canNeg)&&!offerId.equals(refusedId)){
                Rect rec=null;for(Text.Line line:imageLines){Rect r=line.getBoundingBox();if(r==null)continue;String t=Rota77Policy.normalize(line.getText()).trim();if(t.matches("recusar(?: corrida)?")){rec=new Rect(Math.round(r.left*sx),Math.round(r.top*sy),Math.round(r.right*sx),Math.round(r.bottom*sy));break;}}
                String rw=lowForNeg(fare,rate)?lowTxt(rate):"abaixo da regra e sem Negocia ("+(Negocia99.reguaOn?Negocia99.rotaRuleTxt(fare,rate):manualReason(fare,rate))+")"; /* 5.219: na régua única o motivo é a régua (antes saía "R$2,32/km pagando o carro", do modo antigo) */
                if(rec!=null){refusedId=offerId;boolean ok=tap(rec,windowId);ledger.manual(offerId,"recusou: "+rw);lastMessage=(ok?"Recusou • ":"Manual • Recusar não respondeu • ")+rw;trail("recusou (imagem) "+offerId+": "+money(fare)+" "+rateTxt(rate)+" • "+rw);return;}
            }
            ledger.manual(offerId,manualReason(fare,rate));
            lastMessage="Manual • "+manualReason(fare,rate);
            trail("manual (imagem) "+offerId+": "+money(fare)+" "+rateTxt(rate)+" • "+manualReason(fare,rate)+(canNeg?" • tem Negocia":""));
            return;
        }
        if(listed && !Alertas.passes(fare,rate,Alertas.minCents(),Alertas.rateCents())){ledger.manual(offerId,listedReason(alert));lastMessage="Manual • "+listedReason(alert);trail("manual (imagem) "+offerId+": "+listedReason(alert));return;}
        if(windowChanged){lastMessage="Oferta lida; atualizando imagem antes do aceite";pendingUrgent=true;return;}
        if(gate.allows(offerId,SystemClock.uptimeMillis())) {
            if(busy99()&&!Busy.encaixeNow(System.currentTimeMillis())){lastMessage="Uma corrida por vez • corrida ou pedido da 99 em andamento";trail("não aceitou (imagem) "+money(fare)+": corrida ou pedido da 99 em andamento");return;} // 5.135: última trava também pela imagem
            ledger.attempt(offerId,System.currentTimeMillis(),fare,rate,"image");trail("aceitou (imagem) "+money(fare)+" "+rateTxt(rate));if(fare>0)Ultima.set(service,"Rota 77",fare,kmOf(fare,rate),timeMin,acceptReason(fare,rate),imageRaw+"\n"+currentRaw,true); // 5.135/5.136
gate.attempted(SystemClock.uptimeMillis());
            if(tap(button,windowId))sent(key,"image");
        }
    }
    private void log(String type, String id, String source, Offer offer) {
        try {
            JSONObject j = new JSONObject().put("event", type).put("offer_id", id).put("time", System.currentTimeMillis()).put("source", source);
            if (offer != null) {
                j.put("flag", service.rotaVerdict(offer));
                if (!Double.isNaN(offer.price) && !Double.isInfinite(offer.price)) j.put("price", offer.price);
                double km = offer.totalKm(); if (!offer.partial && km > 0 && !Double.isInfinite(km)) j.put("km", km);
            }
            final String line=j.toString();final File file=new File(service.getFilesDir(), LOG);
            IO.execute(new Runnable(){public void run(){try (FileWriter writer = new FileWriter(file, true)) { writer.write(line); writer.write('\n'); } catch (Exception ignored) { }}});
        } catch (Exception ignored) { lastMessage = "Rota77: registro local indisponível"; }
    }
    public static View summaryButton(final Context context) {
        TextView v=new TextView(context);v.setText("Abrir painel Rota 77");v.setTextColor(0xff52dfad);v.setTextSize(15);int pad=(int)(16*context.getResources().getDisplayMetrics().density);v.setPadding(pad,pad,pad,pad);
        v.setOnClickListener(new View.OnClickListener(){public void onClick(View view){Intent intent=new Intent();intent.setClassName(context,"br.com.corridacerta.Rota77Dashboard");if(!(context instanceof android.app.Activity))intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);context.startActivity(intent);}});
        return v;
    }
}
