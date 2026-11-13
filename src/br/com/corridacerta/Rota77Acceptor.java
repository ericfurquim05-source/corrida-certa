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

/** Runs on the accessibility main thread. Rota77 autoaccept requires a confirmed fare meeting the configured minimum. */
public final class Rota77Acceptor implements Runnable {
    private static Rota77Acceptor instance;
    private final CopilotService service;
    private final Rota77Ledger ledger;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Rota77Policy.Gate gate = new Rota77Policy.Gate();
    private boolean stopped, scanning, ocrBusy;
    private long lastOcr;
    private final Rota77Policy.CaptureGate captureGate=new Rota77Policy.CaptureGate();
    private int captureFailures,lastCaptureError,ocrResults,ocrLines,ocrButtons,ocrErrors,captureWindow=-1,resultWindow=-1,windowDrops;
    private long lastTextAt,lastOcrAgeMs;
    private int staleResults;
    private final org.json.JSONArray readingSamples=new org.json.JSONArray();
    private long lastReadingNative,lastReadingImage;
    private String foregroundPackage="";
    private String readStage="aguardando captura",ocrError="";
    private long captureSuccessAt;
    public static org.json.JSONObject captureDiagnostic(){Rota77Acceptor a=instance;return new org.json.JSONObject().put("failures",a==null?0:a.captureFailures).put("last_error",a==null?0:a.lastCaptureError).put("last_success_at",a==null?0:a.captureSuccessAt).put("ocr_results",a==null?0:a.ocrResults).put("last_ocr_lines",a==null?0:a.ocrLines).put("last_accept_buttons",a==null?0:a.ocrButtons).put("ocr_errors",a==null?0:a.ocrErrors).put("last_text_at",a==null?0:a.lastTextAt).put("stage",a==null?"serviço desconectado":a.readStage).put("ocr_error",a==null?"":a.ocrError).put("capture_window",a==null?-1:a.captureWindow).put("result_window",a==null?-1:a.resultWindow).put("window_drops",a==null?0:a.windowDrops).put("foreground_package",a==null?"":a.foregroundPackage).put("last_ocr_age_ms",a==null?0:a.lastOcrAgeMs).put("stale_results",a==null?0:a.staleResults).put("reading_samples",a==null?new org.json.JSONArray():a.readingSamples);}
    private boolean pulseQueued;
    private final Runnable pulse=new Runnable(){public void run(){pulseQueued=false;if(!stopped)tick();}};
    private String offerKey = "", offerId = "", sentId = "";
    private Offer savedOffer, sentOffer;
    private String lastMessage = "Aguardando oferta do Rota 77";
    private static final String LOG = "rota77_events.jsonl";

    private Rota77Acceptor(CopilotService s) { service = s; ledger=Rota77App.ledger(s); }
    public static String status(){return instance==null?"Serviço não conectado":RotaNegociator.blocksAcceptance()?RotaNegociator.status():instance.lastMessage;}
    public static void start(CopilotService s) {
        SharedPreferences p = Store.prefs(s);
        if (p.getInt("rota77AllVersion", 0) < 24) {
            p.edit().putInt("rota77AllVersion", 24).putBoolean("autoAcceptRota77", true)
                .putBoolean("on_rota77", true).remove("rota77GreenOnly").apply();
        }
        if (instance != null) instance.stopped = true;
        instance = new Rota77Acceptor(s);
        instance.ledger.modeChanged(Rota77App.minimum(s),Rota77App.automatic(s),Rota77App.rateMinimum(s));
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
        if (instance != null && instance.service == s) instance.tick();
    }
    public static void event(CopilotService s,android.view.accessibility.AccessibilityEvent e){
        if(instance==null || e==null || !"rota77".equals(Store.platformFor(s,e.getPackageName())))return;
        int type=e.getEventType();
        if(type==android.view.accessibility.AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED || type==android.view.accessibility.AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED || type==android.view.accessibility.AccessibilityEvent.TYPE_VIEW_CLICKED){if(!instance.pulseQueued){instance.pulseQueued=true;instance.handler.postDelayed(instance.pulse,40);}}
        if(type!=android.view.accessibility.AccessibilityEvent.TYPE_VIEW_CLICKED || !isForegroundPlatform(s,"rota77"))return;
        for(CharSequence label:e.getText())if(Rota77Policy.isFinishAction(label)){instance.ledger.finishRequested(System.currentTimeMillis());instance.lastMessage="Finalização acionada; aguardando avaliação do cliente";break;}
    }
    private boolean finalScreen(String raw,String source){if(!Rota77Policy.isFinishScreen(raw))return false;String id=ledger.finishScreen(Rota77App.order(raw),System.currentTimeMillis(),source);lastMessage=id.isEmpty()?"Etapa final sem vínculo seguro; aguardando identificação da corrida":"Corrida finalizada • contabilizada na meta";return true;}
    @Override public void run() {
        if (stopped) return;
        tick();
        if (!stopped) handler.postDelayed(this, 200);
    }
    private boolean enabled() {
        SharedPreferences p = Store.prefs(service);
        return !stopped && Store.platformEnabled(service, "rota77") && p.getBoolean("autoAcceptRota77", false);
    }
    public static boolean isForegroundPlatform(CopilotService service,String expected) {
        AccessibilityNodeInfo active=visibleRoot(service);
        return active!=null && Rota77Policy.livePlatform(Store.platformFor(service,active.getPackageName()),expected);
    }
    public static String currentPlatform(CopilotService service,CharSequence candidate) {
        String platform=Store.platformFor(service,candidate);
        return isForegroundPlatform(service,platform)?platform:null;
    }
    public static boolean rideForeground(CopilotService service) {
        AccessibilityNodeInfo active=visibleRoot(service);
        String platform=active==null?null:Store.platformFor(service,active.getPackageName());
        return platform!=null && Store.platformEnabled(service,platform);
    }
    public static boolean ocrAllowed(CopilotService service,String platform) {
        return isForegroundPlatform(service,platform) && SystemClock.uptimeMillis()-service.rotaLastOcrAt()<1800;
    }
    private static AccessibilityNodeInfo visibleRoot(CopilotService s){
        AccessibilityNodeInfo active=s.getRootInActiveWindow();
        List<AccessibilityWindowInfo> windows=s.getWindows();
        AccessibilityWindowInfo top=null;
        if(windows!=null)for(AccessibilityWindowInfo w:windows){
            AccessibilityNodeInfo root=w.getRoot();if(root==null)continue;
            // Our indicator must not hide the real top window. Other app windows
            // and system dialogs remain authoritative, including a Rota floating offer.
            if(w.getType()==AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY && String.valueOf(root.getPackageName()).equals(s.getPackageName()))continue;
            boolean rota="rota77".equals(Store.platformFor(s,root.getPackageName()));
            if(w.getType()!=AccessibilityWindowInfo.TYPE_APPLICATION && !rota && !w.isActive() && !w.isFocused())continue;
            Rect bounds=new Rect();w.getBoundsInScreen(bounds);if(bounds.isEmpty())continue;
            if(top==null || w.getLayer()>top.getLayer())top=w;
        }
        return top==null?active:top.getRoot();
    }

    private void readingSample(List<String> labels,String source){long now=System.currentTimeMillis();boolean nativeSource="accessibility".equals(source);if(now-(nativeSource?lastReadingNative:lastReadingImage)<1000)return;if(!Rota77Policy.offerEvidence(labels))return;org.json.JSONArray hints=new org.json.JSONArray();for(String label:labels){String n=Rota77Policy.normalize(label);if(n.contains("r$") || Rota77Policy.isAccept(n) || n.matches("recusar(?: corrida)?") || Rota77Policy.manualArea(n) || n.matches(".*\\b(?:embarque|destino|negocia|km)\\b.*")){hints.put(label.length()>180?label.substring(0,180):label);if(hints.length()>=20)break;}}if(hints.length()==0)return;if(nativeSource)lastReadingNative=now;else lastReadingImage=now;if(readingSamples.length()>=10)readingSamples.remove(0);readingSamples.put(new org.json.JSONObject().put("at",now).put("source",source).put("hints",hints));}
    private boolean target(AccessibilityNodeInfo root) {
        return root != null && "rota77".equals(Store.platformFor(service, root.getPackageName()));
    }
    public static AccessibilityNodeInfo negotiationRoot(CopilotService s){return visibleRoot(s);}
    private void tick() {
        if(stopped)return;
        RotaNegociator.tick(service);if(RotaNegociator.blocksAcceptance())return;
        if (scanning || stopped) return;
        scanning = true;
        try {
            if (!Store.platformEnabled(service, "rota77")) return;
            List<AccessibilityNodeInfo> roots = new ArrayList<>();
            Set<Integer> ids = new HashSet<>();
            AccessibilityNodeInfo active = visibleRoot(service);
            if (!target(active)) return;
            if (target(active)) { roots.add(active); ids.add(active.getWindowId()); }
            List<AccessibilityWindowInfo> windows = service.getWindows();
            if (windows != null) for (AccessibilityWindowInfo w : windows) {
                AccessibilityNodeInfo r = w.getRoot();
                if (target(r) && ids.add(r.getWindowId())) roots.add(r);
            }
            boolean hasButton = false;
            StringBuilder screen = new StringBuilder();
            for (AccessibilityNodeInfo root : roots) {
                List<String> texts = new ArrayList<>();
                List<AccessibilityNodeInfo> buttons = new ArrayList<>();
                collect(root, texts, buttons, new int[]{0});
                readingSample(texts,"accessibility");
                screen.append(String.join("\n", texts)).append('\n');
                if (buttons.isEmpty()) {
                    if(Rota77Policy.liveOffer(texts)){String raw=String.join("\n",texts);observe("a11y:"+Rota77Policy.fingerprint(raw),texts,"accessibility",-1);if(areaGuard(raw))return;lastMessage="Oferta lida; localizando botão pela imagem";}
                    continue;
                }
                hasButton = true;
                String raw = String.join("\n", texts);
                String key = "a11y:" + Rota77Policy.fingerprint(raw);
                observe(key, texts, "accessibility",readOfferCents(buttons.get(0)));
                if(areaGuard(raw))return;
                // Financial flags remain in the normal offer renderer and history.
                if (!enabled()) {ledger.manual(offerId,"automático pausado");lastMessage="Manual • automático pausado";return;}
                if(!ledger.canAttempt(offerId) || !gate.allows(offerId,SystemClock.uptimeMillis()))return;
                boolean missingFare=false,eligibleSeen=false,clickSent=false;
                for (AccessibilityNodeInfo button : buttons) {
                    long fare=readOfferCents(button);
                    double rate=readOfferRate(button);
                    if(!eligible(fare,rate)) {
                        missingFare |= fare<0 || Double.isNaN(rate);
                        ledger.manual(offerId,manualReason(fare,rate));
                        lastMessage="Manual • "+manualReason(fare,rate);
                        continue;
                    }
                    eligibleSeen=true;
                    if (click(button)) { clickSent=true; sent(key, "accessibility"); break; }
                }
                if(Rota77Policy.needsImageFallback(missingFare,eligibleSeen,clickSent))screenshot(root.getWindowId());
                // Under R$12 or unreadable: retain flags/history; leave acceptance manual.
                return;
            }
            if (!hasButton && !roots.isEmpty()) {
                if (offerKey.startsWith("a11y:")) { gate.gone(); offerKey=""; }
                if(finalScreen(screen.toString(),"accessibility"))return;
                if(Rota77Policy.isTrip(screen)) {
                    ledger.trackTrip(Rota77App.order(screen.toString()),System.currentTimeMillis());
                    String confirmed=ledger.confirm(Rota77App.order(screen.toString()),System.currentTimeMillis());
                    if(!confirmed.isEmpty()){acceptSound(confirmed);if(!sentId.isEmpty())confirm();lastMessage="Aceite identificado na tela • conclusão ainda não informada";}
                }
                ledger.gone(System.currentTimeMillis());
                // OCR still checks final screens when native text exposes only trip controls.
            }
            // Canvas-rendered buttons may have no accessibility text: full-screen OCR.
            if (target(active)) screenshot(active.getWindowId());
        } catch (Exception e) {
            lastMessage = "Rota77: " + e.getClass().getSimpleName();
        } finally { scanning = false; }
    }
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
    private void observe(String key,List<String> texts,String source,long fare) {
        if(!key.equals(offerKey) || savedOffer==null){savedOffer=service.rotaObserve(texts);offerKey=key;}
        int flag=savedOffer==null?-1:service.rotaVerdict(savedOffer);
        String id=ledger.observe(Rota77App.order(String.join("\n",texts)),Rota77Policy.fingerprint(String.join("\n",texts)),System.currentTimeMillis(),fare,flag);
        if(Rota77Policy.manualArea(String.join("\n",texts)))ledger.blockArea(id);
        if("accessibility".equals(source))ledger.rate(id,Rota77Policy.uniqueRate(texts));
        if(!id.equals(offerId)){offerId=id;log("offer_seen",offerId,source,savedOffer);}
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
    private boolean eligible(long fare,double rate){return Rota77Policy.eligible(fare,Rota77App.minimum(service),rate,Rota77App.rateMinimum(service));}
    private String manualReason(long fare,double rate){
        if(fare<0)return "preço não confirmado";
        if(Double.isNaN(rate) || Double.isInfinite(rate))return "R$/km não confirmado; piso obrigatório de R$1,50/km";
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
    private boolean click(AccessibilityNodeInfo button) {
        if (!enabled() || !button.refresh() || !button.isVisibleToUser() || !button.isEnabled()) return false;
        if(nativeAreaGuard())return false;
        long fare=readOfferCents(button);
        double checkedRate=readOfferRate(button);
        if(!eligible(fare,checkedRate))return false;
        if(!ledger.canAttempt(offerId) || !gate.allows(offerId,SystemClock.uptimeMillis()))return false;
        ledger.attempt(offerId,System.currentTimeMillis(),fare,checkedRate,"accessibility");gate.attempted(SystemClock.uptimeMillis());
        // If ACTION_CLICK was acknowledged but the same offer remains, try a real tap.
        if(ledger.attempts(offerId)>1){Rect retry=new Rect();button.getBoundsInScreen(retry);return tap(retry,button.getWindowId());}
        AccessibilityNodeInfo node = button;
        for (int i = 0; i < 5 && node != null; i++, node = node.getParent()) {
            if (node.isClickable() && node.isEnabled() && node.isVisibleToUser() && node.performAction(AccessibilityNodeInfo.ACTION_CLICK)){ledger.actionResult(offerId,System.currentTimeMillis(),"accessibility_action_accepted");return true;}
        }
        Rect bounds = new Rect(); button.getBoundsInScreen(bounds);
        return tap(bounds, button.getWindowId());
    }
    private boolean tap(Rect rect, int windowId) {
        if (!enabled() || rect == null || rect.isEmpty() || nativeAreaGuard()) return false;
        AccessibilityNodeInfo active = visibleRoot(service);
        if (!target(active) || active.getWindowId() != windowId) return false;
        Rect window = new Rect(); active.getBoundsInScreen(window);
        int x = rect.centerX(), y = rect.centerY();
        if (!window.contains(x, y)) return false;
        Path path = new Path(); path.moveTo(x, y);
        GestureDescription gesture = new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(path, 0, 70)).build();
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
        try{for(AccessibilityWindowInfo window:service.getWindows())if(window.getType()==AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY && window.getRoot()!=null && String.valueOf(window.getRoot().getPackageName()).equals(service.getPackageName())){Rect bounds=new Rect();window.getBoundsInScreen(bounds);if(!bounds.isEmpty())masks.add(bounds);}}catch(Exception ignored){}
        return masks;
    }
    private boolean overlayLine(Rect line,float sx,float sy,List<Rect> masks){
        Rect screen=new Rect(Math.round(line.left*sx),Math.round(line.top*sy),Math.round(line.right*sx),Math.round(line.bottom*sy));
        for(Rect mask:masks)if(Rect.intersects(screen,mask))return true;
        return false;
    }
    private void screenshot(final int windowId) {
        if (!Store.prefs(service).getBoolean("ocr",true) || Build.VERSION.SDK_INT < 30 || ocrBusy) return;
        final TextRecognizer recognizer = service.rotaRecognizer();
        if (recognizer == null) return;
        AccessibilityNodeInfo captureRoot=visibleRoot(service);if(!target(captureRoot))return;
        final int actualWindow=captureRoot.getWindowId();captureWindow=actualWindow;
        if(!captureGate.reserve(SystemClock.uptimeMillis()))return;
        ocrBusy = true; lastOcr = SystemClock.uptimeMillis();
        final long captureAt = lastOcr;
        final List<Rect> masks=overlayMasks();
        try {
            service.takeScreenshot(0, service.getMainExecutor(), new AccessibilityService.TakeScreenshotCallback() {
                @Override public void onFailure(int code) { ocrBusy=false;captureFailures++;lastCaptureError=code;captureGate.failed(code,SystemClock.uptimeMillis());lastMessage=code==3?"Leitura visual aguardando intervalo do Android; leitura direta ativa":"Captura visual indisponível ("+code+"); leitura direta ativa"; }
                @Override public void onSuccess(AccessibilityService.ScreenshotResult result) {
                    captureGate.succeeded();captureSuccessAt=System.currentTimeMillis();
                    Bitmap frame = null, image = null;
                    HardwareBuffer buffer = result.getHardwareBuffer();
                    try {
                        frame = Bitmap.wrapHardwareBuffer(buffer, result.getColorSpace());
                        if (frame == null) { ocrBusy = false; return; }
                        final int sw = frame.getWidth(), sh = frame.getHeight();
                        image = frame.copy(Bitmap.Config.ARGB_8888, false);
                        if (image == null) { ocrBusy = false; return; }
                        if (image.getWidth() > 1080) {
                            Bitmap scaled = Bitmap.createScaledBitmap(image, 1080, Math.round(sh * 1080f / sw), true);
                            if (scaled != image) image.recycle(); image = scaled;
                        }
                        final Bitmap input = image;
                        final float scaleX = (float) sw / input.getWidth(), scaleY = (float) sh / input.getHeight();
                        recognizer.process(InputImage.fromBitmap(input, 0))
                            .addOnSuccessListener(service.getMainExecutor(), new OnSuccessListener<Text>() {
                                @Override public void onSuccess(Text text) {
                                    try { onOcr(text, scaleX, scaleY, actualWindow, captureAt, masks); }
                                    catch(Exception e){ocrFailed(e);}
                                    finally { input.recycle(); ocrBusy = false; }
                                }
                            }).addOnFailureListener(service.getMainExecutor(), new OnFailureListener() {
                                @Override public void onFailure(Exception e) { input.recycle(); ocrBusy = false;ocrFailed(e); }
                            });
                        image = null; // owned by task listeners
                    } catch (Exception e) { ocrBusy = false; if (image != null) image.recycle();ocrFailed(e); }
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
        observe(key,texts,"image",fare);
        if(areaGuard(imageRaw) || nativeAreaGuard())return;
        if(!enabled()){ledger.manual(offerId,"automático pausado");lastMessage="Manual • automático pausado";return;}
        if(!ledger.canAttempt(offerId))return;
        Rect rateScreen=new Rect();active.getBoundsInScreen(rateScreen);
        List<String> rateLabels=new ArrayList<>();
        for(Text.Line line:imageLines){Rect r=line.getBoundingBox();if(r==null)continue;
            if(r.bottom*sy<buttons.get(0).top && r.centerY()*sy>rateScreen.top+rateScreen.height()*0.30)rateLabels.add(line.getText());
        }
        double rate=Rota77Policy.uniqueRate(rateLabels);
        ledger.rate(offerId,rate);
        if(!eligible(fare,rate)) {
            ledger.manual(offerId,manualReason(fare,rate));
            lastMessage="Manual • "+manualReason(fare,rate);
            return;
        }
        if(windowChanged){lastMessage="Oferta lida; atualizando imagem antes do aceite";return;}
        if(gate.allows(offerId,SystemClock.uptimeMillis())) {
            ledger.attempt(offerId,System.currentTimeMillis(),fare,rate,"image");gate.attempted(SystemClock.uptimeMillis());
            if(tap(buttons.get(0),windowId))sent(key,"image");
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
            try (FileWriter writer = new FileWriter(new File(service.getFilesDir(), LOG), true)) { writer.write(j.toString()); writer.write('\n'); }
        } catch (Exception ignored) { lastMessage = "Rota77: registro local indisponível"; }
    }
    public static View summaryButton(final Context context) {
        TextView v=new TextView(context);v.setText("Abrir painel Rota 77");v.setTextColor(0xff52dfad);v.setTextSize(15);int pad=(int)(16*context.getResources().getDisplayMetrics().density);v.setPadding(pad,pad,pad,pad);
        v.setOnClickListener(new View.OnClickListener(){public void onClick(View view){Intent intent=new Intent();intent.setClassName(context,"br.com.corridacerta.Rota77Dashboard");if(!(context instanceof android.app.Activity))intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);context.startActivity(intent);}});
        return v;
    }
}
