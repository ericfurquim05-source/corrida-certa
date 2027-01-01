package br.com.corridacerta;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;
import org.json.*;

/** Durable bookkeeping. No click or on-screen estimate is treated as payment. */
public final class Rota77Ledger {
    private String lastUnlinked="";private long lastUnlinkedAt=0;
    private final File file,backup;
    private JSONObject data;
    public boolean recoveredBackup;
    public Rota77Ledger(File directory) {
        directory.mkdirs();file=new File(directory,"rota77_ledger_v3.json");backup=new File(directory,"rota77_ledger_v3.bak");
        if(!file.exists() && !backup.exists()) data=empty();
        else try {data=read(file);}catch(Exception e){try{data=read(backup);recoveredBackup=true;}catch(Exception bad){throw new IllegalStateException("Não foi possível ler os registros. Dados preservados para recuperação.",bad);}}
        recoverActions(new File(directory,"rota77_events.jsonl"));
    }
    /** 5.105 (Eric, 05/12 00:16): corridas do Rota que começaram em 04/12 e terminaram na madrugada de 05/12 (até 6h) contam em 04/12. */
    public synchronized int fixNight20261205(){if(Novo.sim||data.optBoolean("fix_noite_20261205"))return 0;int n=0;
        long a=dayStart("2026-12-05"),b=a+6*3600_000L,last=a-1000;JSONArray offers=data.getJSONArray("offers");
        for(int i=0;i<offers.length();i++){JSONObject o=offers.optJSONObject(i);if(o==null)continue;String st=o.optString("state");if(!("finalizada".equals(st)||"concluída".equals(st)))continue;
            for(String k:new String[]{"finished_at","completed_at"}){long t=o.optLong(k);if(t>=a&&t<b){o.put(k+"_real",t).put(k,last);n++;}}}
        data.put("fix_noite_20261205",true);save();if(n>0)log("corridas da madrugada de 05/12 lançadas em 04/12: "+n);return n;}
    private static long dayStart(String day){try{SimpleDateFormat f=new SimpleDateFormat("yyyy-MM-dd",Locale.ROOT);f.setTimeZone(TimeZone.getTimeZone("America/Sao_Paulo"));return f.parse(day).getTime();}catch(Exception e){throw new IllegalStateException(e);}}
    public synchronized boolean claimAcceptSound(String id,long now){JSONObject o=offer(id);if(o==null || !"aceita".equals(o.optString("state")) || !o.has("click_sent_at") || o.optInt("attempts")==0 || o.has("accept_sound_at") || now-o.optLong("confirmed_at")>5000 || now-o.optLong("click_sent_at")>45000)return false;o.put("accept_sound_at",now);save();return true;}
    private static long morningTime(String hm){try{SimpleDateFormat f=new SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.ROOT);f.setTimeZone(TimeZone.getTimeZone("America/Sao_Paulo"));return f.parse("2026-11-10 "+hm).getTime();}catch(Exception e){throw new IllegalStateException(e);}}
    public synchronized void importRequestedMorning(){
        if(Novo.sim||data.optBoolean("import_eric_morning_20261110_v42"))return;
        String[] times={"07:46","08:03","09:19"},names={"r. cristiano grun, 87 - florestal → av. benjamin constant, 1126 - centro","r. julio de castilhos, 810 - centro → r. benno jose zart, 905 - jardim do cedro","r. pedro albino muller, 533 - americano → r. carlos henrique schmitt, 321 - bom pastor"};
        long[] values={700,1660,2328};double[] km={3.36,5.44,9.24};JSONArray all=data.getJSONArray("offers");
        for(int n=0;n<times.length;n++){
            String key="manual-print-20261110-"+times[n].replace(":","");JSONObject row=offer(key);
            if(row==null)for(int i=0;i<all.length();i++){JSONObject x=all.getJSONObject(i);String fp=x.optString("fingerprint");if(n==0 && "788887590".equals(x.optString("order")) || "2026-11-10".equals(day(x.optLong("first_seen"))) && fp.contains(names[n].split(" → ")[0])){row=x;break;}}
            if(row==null){row=new JSONObject().put("id",key).put("order","").put("first_seen",morningTime(times[n])).put("seen",morningTime(times[n])).put("attempts",0).put("shift","");all.put(row);}
            if(row.has("paid_cents"))row.put("receipt_before_print_correction_cents",row.optLong("paid_cents"));
            if(!row.has("price_cents"))row.put("price_cents",n==0?799:values[n]);
            row.put("fingerprint",names[n]).put("state","concluída").put("paid_cents",values[n]).put("completed_at",morningTime("09:54")).put("manual_import_source","print 10/11/2026, corrigido pelo motorista").put("history_time",times[n]).put("history_trip_km",km[n]).put("reason",n==0?"Valor corrigido para R$7,00 por solicitação do motorista":"Conclusão e valor confirmados pelo print do motorista");
            if(!row.has("finished_at"))row.put("finished_at",morningTime("09:54"));
            if(row.getString("id").equals(data.optString("active_trip")))data.remove("active_trip");
            if(row.getString("id").equals(data.optString("current_offer")))data.remove("current_offer");
        }
        data.put("import_eric_morning_20261110_v42",true);save();
    }
    private static long nov11(String hm){try{SimpleDateFormat f=new SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.ROOT);f.setTimeZone(TimeZone.getTimeZone("America/Sao_Paulo"));return f.parse("2026-11-11 "+hm).getTime();}catch(Exception e){throw new IllegalStateException(e);}}
    public synchronized void importRequestedNov11(){
        if(Novo.sim||data.optBoolean("import_eric_morning_20261111_v47"))return;
        String[] times={"06:09","06:38","07:06"};
        String[] pickup={"4050","3010","641"};
        String[] streets={"pasqualini","pasqualini","leopoldina"};
        String[] names={"Av. Senador Alberto Pasqualini, 4050 - Universitário → R. Alfredo Ereno Dörr, 3 - Universitário, Lajeado","Rua Senador Alberto Pasqualini, 3010 - Universitário → 1 parada → R. Germano Berner, 941 - Florestal, Lajeado","R. Dona Leopoldina, 641 - Florestal → Avenida Erli José Bach, 328 - Centenário, Lajeado"};
        long[] values={1040,1500,1830};double[] km={7.37,4.94,6.16};JSONArray all=data.getJSONArray("offers");
        for(int n=0;n<3;n++){
            String key="manual-print-20261111-"+times[n].replace(":","");JSONObject row=offer(key);
            if(row==null)for(int i=0;i<all.length();i++){
                JSONObject x=all.getJSONObject(i);long seen=x.optLong("first_seen");String fp=Rota77Policy.normalize(x.optString("fingerprint"));
                boolean known=n==0 && "789318775".equals(x.optString("order"));
                boolean route=Math.abs(seen-nov11(times[n]))<600000 && fp.contains(streets[n]) && fp.contains(pickup[n]);
                boolean manual=times[n].equals(x.optString("history_time")) && Math.abs(seen-nov11(times[n]))<600000 && x.optLong("paid_cents")==values[n];
                if(known || route || manual){row=x;break;}
            }
            if(row==null){row=new JSONObject().put("id",key).put("order",n==0?"789318775":"").put("first_seen",nov11(times[n])).put("seen",nov11(times[n])).put("attempts",0).put("shift","");all.put(row);}
            if(row.has("paid_cents"))row.put("receipt_before_print_correction_cents",row.optLong("paid_cents"));
            if(!row.has("price_cents"))row.put("price_cents",values[n]);
            row.put("fingerprint",names[n]).put("state","concluída").put("paid_cents",values[n]).put("completed_at",nov11("07:19")).put("finished_at",nov11("07:19")).put("history_time",times[n]).put("history_trip_km",km[n]).put("manual_import_source","print 11/11/2026 confirmado pelo motorista").put("reason","Conclusão e recebimento conferidos pelo print; horário de fim estimado pelo print");
            if(row.optString("id").equals(data.optString("active_trip")))data.remove("active_trip");
            if(row.optString("id").equals(data.optString("current_offer")))data.remove("current_offer");
        }
        data.put("import_eric_morning_20261111_v47",true);save();
    }
    private static JSONObject empty(){return new JSONObject().put("schema",3).put("offers",new JSONArray()).put("shifts",new JSONArray());}
    private static JSONObject read(File f)throws Exception{
        JSONObject j=new JSONObject(new String(Files.readAllBytes(f.toPath()),StandardCharsets.UTF_8));
        if(j.optInt("schema")!=3 || j.optJSONArray("offers")==null || j.optJSONArray("shifts")==null)throw new IOException("Formato inválido");return j;
    }
    /**
     * 4.34: no aparelho a gravação vai para uma fila em segundo plano. Antes, cada leitura de oferta gravava o arquivo
     * inteiro (com sync e cópia de segurança) na frente do toque de aceitar, atrasando o aceite.
     * Os testes e qualquer uso sem a flag continuam gravando na hora.
     */
    public static volatile boolean backgroundSave;
    private static final java.util.concurrent.ScheduledExecutorService DISK=java.util.concurrent.Executors.newSingleThreadScheduledExecutor();
    private boolean savePending;
    private void save(){
        if(!backgroundSave){write(data.toString());return;}
        if(savePending)return;savePending=true;
        // 4.35: espera 1,5 s antes de montar o texto do arquivo. Montar segura o registro, e o toque de aceitar
        // (que consulta o registro logo depois de ver a oferta) ficava esperando essa montagem terminar.
        DISK.schedule(new Runnable(){public void run(){String text;try{text=serializeInPieces();}catch(Throwable bad){synchronized(Rota77Ledger.this){savePending=false;text=data.toString();}}try{synchronized(DISK){write(text);}}catch(Throwable t){try{Trail.log(null,"rota77","falha ao gravar registros: "+t);}catch(Throwable ignored){}}}},1500,java.util.concurrent.TimeUnit.MILLISECONDS);
    }
    /** 5.159 (Eric, 09/12: "o aceite foi mais devagar que o dedo"): montar o texto de ~1,4 MB segurava o registro por centenas de ms
     *  no celular, e a oferta que chegasse nessa hora esperava para tocar no aceitar. Agora monta corrida por corrida, soltando o registro entre elas. */
    public String serializeInPieces()throws Exception{
        java.util.ArrayList<String> keys=new java.util.ArrayList<>();java.util.ArrayList<Object> offers=new java.util.ArrayList<>();
        synchronized(this){savePending=false;java.util.Iterator<String> it=data.keys();while(it.hasNext())keys.add(it.next());JSONArray a=data.optJSONArray("offers");if(a!=null)for(int i=0;i<a.length();i++)offers.add(a.opt(i));}
        StringBuilder b=new StringBuilder(1<<20).append('{');boolean first=true;
        for(String k:keys){
            if(!first)b.append(',');first=false;b.append(JSONObject.quote(k)).append(':');
            if("offers".equals(k)){b.append('[');for(int i=0;i<offers.size();i++){if(i>0)b.append(',');Object o=offers.get(i);synchronized(this){b.append(value(o));}}b.append(']');}
            else synchronized(this){b.append(value(data.opt(k)));}
        }
        return b.append('}').toString();
    }
    private static String value(Object v)throws Exception{if(v==null||v==JSONObject.NULL)return "null";if(v instanceof String)return JSONObject.quote((String)v);if(v instanceof Number)return JSONObject.numberToString((Number)v);return v.toString();}
    private void write(String text){
        File temp=new File(file.getPath()+".tmp");
        try{
            try(FileOutputStream out=new FileOutputStream(temp)){out.write(text.getBytes(StandardCharsets.UTF_8));out.getFD().sync();}
            if(file.exists() && !recoveredBackup)Files.copy(file.toPath(),backup.toPath(),StandardCopyOption.REPLACE_EXISTING);
            try{Files.move(temp.toPath(),file.toPath(),StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
            catch(AtomicMoveNotSupportedException ex){Files.move(temp.toPath(),file.toPath(),StandardCopyOption.REPLACE_EXISTING);}
            recoveredBackup=false;
        }catch(Exception e){throw new IllegalStateException("Falha ao salvar registros",e);}
    }
    /** 5.280 (31/12 10:07, "[travou] 6 s"): criava um formatador de data por corrida, milhares por tela. */
    private static final ThreadLocal<SimpleDateFormat> DIA=new ThreadLocal<>();
    public static String day(long time){SimpleDateFormat f=DIA.get();TimeZone z=TimeZone.getDefault();if(f==null||!f.getTimeZone().equals(z)){f=new SimpleDateFormat("yyyy-MM-dd",Locale.ROOT);f.setTimeZone(z);DIA.set(f);}return f.format(new Date(time));}
    public static String month(long time){return new SimpleDateFormat("yyyy-MM",Locale.ROOT).format(new Date(time));}
    public synchronized JSONObject snapshot(){return new JSONObject(data.toString());}
    /** 5.116 (Eric, 05/12 21:46: "o app tá pesando, aparece mau funcionamento"): cópia só com as ofertas que tiveram algo a partir de 'from'.
     *  O histórico inteiro (1.700 ofertas, 1,2 MB) era copiado a cada 15–30 s só para as contas do dia. */
    public synchronized JSONObject snapshotRecent(long from){try{JSONObject out=new JSONObject();java.util.Iterator<String> it=data.keys();
        while(it.hasNext()){String k=it.next();Object v=data.opt(k);
            if("offers".equals(k)&&v instanceof JSONArray){JSONArray a=(JSONArray)v,b=new JSONArray();for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null&&lastTime(o)>=from)b.put(new JSONObject(o.toString()));}out.put(k,b);}
            else if(v instanceof JSONObject)out.put(k,new JSONObject(v.toString()));else if(v instanceof JSONArray)out.put(k,new JSONArray(v.toString()));else out.put(k,v);}
        return out;}catch(Exception e){return snapshot();}}
    /** Pura: o último horário (ms) que aparece na oferta. */
    public static long lastTime(JSONObject o){long t=0;java.util.Iterator<String> it=o.keys();while(it.hasNext()){Object v=o.opt(it.next());if(v instanceof Number){long x=((Number)v).longValue();if(x>1_500_000_000_000L&&x>t)t=x;}}return t;}
    /** 5.13: texto da oferta da corrida do Rota 77 em andamento (embarque e destino), ou "". */
    public synchronized String activeRideText(long now){long since=activeRideSince(now);if(since<=0)return "";JSONArray a=data.optJSONArray("offers");if(a==null)return "";for(int i=a.length()-1;i>=0&&i>=a.length()-40;i--){JSONObject o=a.optJSONObject(i);if(o!=null&&o.optLong("confirmed_at")==since)return o.optString("fingerprint");}return "";}
    /** 5.08: hora do aceite da corrida do Rota 77 em andamento (aceita, sem fim, com a tela da viagem vista há pouco), ou 0. */
    public synchronized long activeRideSince(long now){JSONArray a=data.optJSONArray("offers");if(a==null)return 0;long lastFin=0;for(int j=a.length()-1;j>=0&&j>=a.length()-40;j--){JSONObject x=a.optJSONObject(j);if(x!=null)lastFin=Math.max(lastFin,x.optLong("finished_at"));}for(int i=a.length()-1;i>=0&&i>=a.length()-40;i--){JSONObject o=a.optJSONObject(i);if(o==null||!"aceita".equals(o.optString("state"))||o.has("finished_at"))continue;long c=o.optLong("confirmed_at");if(c<=0||now-c>=90*60000L)continue;long seen=o.optLong("trip_seen_at");if(lastFin>c&&seen<=lastFin)continue;{long newer=0;for(int k=a.length()-1;k>i;k--){JSONObject y=a.optJSONObject(k);if(y!=null&&!y.has("confirmed_at"))newer=Math.max(newer,y.optLong("first_seen"));}if(newer>Math.max(c,seen)+60000L)continue;} /* 5.158: oferta nova do Rota mais de 1 min depois da última tela da viagem = a corrida acabou (cancelada) */ /* 5.84 (02/12): outra corrida terminou depois desta ser confirmada e a tela dela não voltou: era aceite fantasma (travou a 99 das 13h15 às 13h28) */if(seen>0&&now-seen<6*60000L)return c;if(now-c<rideMinutes(o.optString("fingerprint"))*60000L)return c;}return 0;}
    /** 5.135: hora do último toque no aceitar (do app) que ainda não virou viagem vista, ou 0. Para no primeiro toque mais recente:
     *  se ele já virou corrida, expirou ou foi recusado, não tem toque pendente. Oferta nova vista mais de 1 min depois do toque = o toque não pegou. */
    public synchronized long pendingTapSince(long now){JSONArray a=data.optJSONArray("offers");if(a==null)return 0;long newer=0;for(int i=a.length()-1;i>=0&&i>=a.length()-40;i--){JSONObject o=a.optJSONObject(i);if(o==null)continue;long t=o.optLong("click_sent_at");if(t<=0){newer=Math.max(newer,o.optLong("first_seen"));continue;}if(!"tentativa".equals(o.optString("state"))||o.has("confirmed_at")||o.has("finished_at"))return 0;if(now<t||now-t>=Busy.ROTA_TAP_MS||newer>t+60000L)return 0;return t;}return 0;}
    /** 5.135: hora da última viagem confirmada (para saber se um toque já virou corrida). */
    public synchronized long lastConfirmedAt(){JSONArray a=data.optJSONArray("offers");if(a==null)return 0;long best=0;for(int i=a.length()-1;i>=0&&i>=a.length()-40;i--){JSONObject o=a.optJSONObject(i);if(o!=null)best=Math.max(best,o.optLong("confirmed_at"));}return best;}
    /** 5.95: última vez que a tela da corrida ativa do Rota apareceu (viagem ou confirmação); 0 sem corrida ativa. */
    public synchronized long activeRideLastSeen(long now){long c=activeRideSince(now);if(c<=0)return 0;JSONArray a=data.optJSONArray("offers");long best=c;if(a!=null)for(int i=a.length()-1;i>=0&&i>=a.length()-40;i--){JSONObject o=a.optJSONObject(i);if(o!=null&&o.optLong("confirmed_at")==c)best=Math.max(best,o.optLong("trip_seen_at"));}return best;}
    /** Pura: a corrida do Rota está mesmo na tela? (vista há menos de 90 s) */
    public static boolean tripLive(long lastSeen,long now){return lastSeen>0&&now-lastSeen<90_000L;}
    /** 5.47: quanto tempo a corrida do Rota deve durar (busca + viagem a ~3 min/km + 8 min de embarque), entre 12 e 60 min.
     *  Antes ficava "em andamento" até 25 min depois da última tela de viagem: em 28/11 uma corrida de 1,7 km travou a 99 por 25 min. */
    public static long rideMinutes(String text){double km=0;java.util.regex.Matcher m=java.util.regex.Pattern.compile("\\((\\d+(?:[.,]\\d+)?)\\s*(km|m)\\)").matcher(text==null?"":text.toLowerCase(Locale.ROOT));while(m.find()){double v=Double.parseDouble(m.group(1).replace(',','.'));km+="m".equals(m.group(2))?v/1000:v;}if(km<=0)return 25;return Math.max(12,Math.min(60,Math.round(km*3+8)));}
    /** 5.122: texto lido da oferta (com os endereços). */
    public synchronized String fingerprintOf(String id){try{JSONObject o=offer(id);return o==null?"":o.optString("fingerprint");}catch(Exception e){return "";}}
    private JSONObject offer(String id){JSONArray a=data.getJSONArray("offers");for(int i=a.length()-1;i>=0;i--)if(id.equals(a.getJSONObject(i).optString("id")))return a.getJSONObject(i);return null;}
    private JSONObject shift(String id){JSONArray a=data.getJSONArray("shifts");for(int i=a.length()-1;i>=0;i--)if(id.equals(a.getJSONObject(i).optString("id")))return a.getJSONObject(i);return null;}
    public synchronized JSONObject activeShift(){JSONObject s=shift(data.optString("active_shift"));return s==null?null:new JSONObject(s.toString());}
    public synchronized String startShift(long now,long minimumCents,boolean automatic,double odometer){
        if(activeShift()!=null)throw new IllegalStateException("Já existe um turno em aberto.");
        String id=UUID.randomUUID().toString();JSONObject s=new JSONObject().put("id",id).put("start",now).put("running_since",now).put("elapsed_ms",0).put("end",0).put("mode",mode(minimumCents,automatic)).put("expenses_cents",-1).put("received_cents",-1);
        if(validKm(odometer))s.put("odometer_start",odometer).put("odometer_last",odometer);
        data.getJSONArray("shifts").put(s);data.put("active_shift",id);save();return id;
    }
    public synchronized String startShift(long now,long minimum,boolean automatic,double km,long rateMinimum){
        String id=startShift(now,minimum,automatic,km);shift(id).put("mode",mode(minimum,automatic,rateMinimum));save();return id;
    }
    public static String mode(long minimum,boolean automatic,long rateMinimum){return !automatic?"manual":"conjunta "+minimum+" "+rateMinimum+" piso150";}
    public synchronized void modeChanged(long minimum,boolean automatic,long rateMinimum){JSONObject s=shift(data.optString("active_shift"));if(s!=null && !s.optBoolean("mixed") && !s.optString("mode").equals(mode(minimum,automatic,rateMinimum))){s.put("mixed",true);save();}}
    public static String mode(long minimumCents,boolean automatic){return !automatic?"manual":minimumCents==0?"todas":"mínimo "+minimumCents;}
    public synchronized void modeChanged(long minimum,boolean automatic){JSONObject s=shift(data.optString("active_shift"));if(s!=null && !s.optBoolean("mixed") && !s.optString("mode").equals(mode(minimum,automatic))){s.put("mixed",true);save();}}
    public synchronized void pauseShift(long now){JSONObject s=requiredShift();long since=s.optLong("running_since");if(since>0){s.put("elapsed_ms",s.optLong("elapsed_ms")+Math.max(0,now-since)).put("running_since",0);save();}}
    public synchronized void resumeShift(long now){JSONObject s=requiredShift();if(s.optLong("running_since")==0){s.put("running_since",now);save();}}
    public synchronized void endShift(long now){JSONObject s=requiredShift();pauseShift(now);s.put("end",now);data.remove("active_shift");save();}
    private JSONObject requiredShift(){JSONObject s=shift(data.optString("active_shift"));if(s==null)throw new IllegalStateException("Inicia um turno primeiro.");return s;}
    public synchronized void received(String shiftId,long cents){if(cents<0)throw new IllegalArgumentException("Valor inválido");JSONObject s=shift(shiftId);if(s==null)throw new IllegalStateException("Turno não encontrado");s.put("received_cents",cents);save();}
    public synchronized void expenses(String shiftId,long cents){if(cents<0)throw new IllegalArgumentException("Valor inválido");JSONObject s=shift(shiftId);if(s==null)throw new IllegalStateException("Turno não encontrado");s.put("expenses_cents",cents);save();}
    public static boolean validKm(double value){return !Double.isNaN(value) && !Double.isInfinite(value) && value>=0;}
    public synchronized void odometer(String shiftId,double km){JSONObject s=shift(shiftId);if(s==null || !validKm(km))throw new IllegalArgumentException("Quilometragem inválida");if(!s.has("odometer_start"))s.put("odometer_start",km);if(km<s.optDouble("odometer_start"))throw new IllegalArgumentException("Hodômetro final menor que o inicial");s.put("odometer_last",km);save();}
    public synchronized String observe(String order,String fingerprint,long now,long cents,int flag){
        if(order==null)order="";
        JSONObject record=null;
        JSONArray all=data.getJSONArray("offers");
        if(order!=null && !order.isEmpty())for(int i=all.length()-1;i>=0&&i>=all.length()-400;i--){JSONObject o=all.getJSONObject(i);if(order.equals(o.optString("order"))){record=o;break;}} /* 5.159: só as 400 últimas (o número da OS não volta dias depois) */
        JSONObject active=offer(data.optString("current_offer"));
        if(record==null && active!=null && (order.isEmpty() || active.optString("order").isEmpty()) && !terminal(active.optString("state")) && !"aceita".equals(active.optString("state")) && now-active.optLong("seen")<5000 && (fingerprint.equals(active.optString("fingerprint")) || (order.isEmpty() && cents>=0 && cents==active.optLong("price_cents",-1))))record=active;
        if(record==null){String id=UUID.randomUUID().toString();Busy.rotaOfferSeen(now);/* 5.135 */record=new JSONObject().put("id",id).put("order",order==null?"":order).put("fingerprint",fingerprint).put("first_seen",now).put("state","observada").put("attempts",0).put("shift",data.optString("active_shift"));all.put(record);}
        if(!order.isEmpty() && record.optString("order").isEmpty())record.put("order",order);
        long oldSeen=record.optLong("seen");long oldPrice=record.optLong("price_cents",-1);int oldFlag=record.optInt("flag",-1);
        record.put("seen",now);if(cents>=0)record.put("price_cents",cents);record.put("flag",flag);
        data.put("current_offer",record.getString("id"));
        if(now-oldSeen>=5000 || (cents>=0 && oldPrice!=cents) || oldFlag!=flag || oldSeen==0)save();
        return record.getString("id");
    }
    public synchronized void proposal(String id,long cents,long now){JSONObject o=offer(id);if(o==null)return;o.put("proposed_cents",cents).put("proposal_sent_at",now).put("seen",now).put("click_sent_at",now).put("reason","proposta enviada; aguardando confirmação do passageiro");save();}
    public synchronized void manual(String id,String reason){JSONObject o=offer(id);if(o!=null && !terminal(o.optString("state")) && !"aceita".equals(o.optString("state"))){if(!reason.equals(o.optString("reason")) || !"manual".equals(o.optString("state"))){o.put("state","manual").put("reason",reason);save();}}}
    public synchronized boolean areaBlocked(String id){JSONObject o=offer(id);return o!=null && o.optBoolean("manual_area");}
    public synchronized boolean specialArea(String id){JSONObject o=offer(id);return o!=null && (o.optBoolean("special_area") || o.optBoolean("manual_area"));}
    public synchronized void allowArea(String id){JSONObject o=offer(id);if(o!=null && o.optBoolean("manual_area")){o.put("manual_area",false).put("special_area",true);save();}}
    public synchronized void blockArea(String id){JSONObject o=offer(id);if(o!=null && !o.optBoolean("manual_area")){o.put("manual_area",true).put("special_area",true).put("reason","Bairro manual mencionado na oferta; escolha manual");if(!terminal(o.optString("state")) && !"aceita".equals(o.optString("state")))o.put("state","manual");save();}}
    public synchronized int attempts(String id){JSONObject o=offer(id);return o==null?0:o.optInt("attempts");}
    public synchronized boolean canAttempt(String id){JSONObject o=offer(id);return o!=null && !o.optBoolean("manual_area") && !terminal(o.optString("state")) && !"aceita".equals(o.optString("state")) && o.optInt("attempts")<3;}
    public synchronized void attempt(String id,long now){JSONObject o=offer(id);if(o==null || !canAttempt(id))return;o.put("attempts",o.optInt("attempts")+1).put("attempt_at",now).put("state","tentativa").put("reason","critério automático atendido; tentativa de acionar aceite");save();}
    public synchronized void attempt(String id,long now,long fare,double rate,String source){JSONObject o=offer(id);if(o==null || !canAttempt(id))return;o.put("checked_fare_cents",fare).put("checked_rate_cents",Double.isNaN(rate)||Double.isInfinite(rate)?-1:Math.round(rate*100)).put("decision_source",source).put("decision_delay_ms",Math.max(0,now-o.optLong("first_seen")));attempt(id,now);}
    public synchronized void actionResult(String id,long now,String result){JSONObject o=offer(id);if(o!=null){o.put("action_result",result).put("action_result_at",now);save();}}
    /**
     * A tela de viagem confirma o aceite. Além da oferta atual, recupera a oferta que saiu da tela antes
     * de a viagem aparecer (aceite manual, passageiro demorando para confirmar a proposta): 4.19 marcava
     * essas ofertas como "expirada" depois de 2,2 s e a corrida nunca mais era contabilizada.
     */
    public synchronized String confirm(String observedOrder,long now){
        JSONObject o=offer(data.optString("current_offer"));
        long window=o!=null && o.has("proposal_sent_at")?300000L:45000L;
        boolean usable=o!=null && !terminal(o.optString("state")) && now-o.optLong("seen")<=window;
        if(usable){String order=o.optString("order");if(observedOrder!=null && !observedOrder.isEmpty() && !order.isEmpty() && !order.equals(observedOrder))usable=false;}
        if(!usable){
            o=recoverable(observedOrder,now,0);
            if(o==null)return "";
            data.put("current_offer",o.getString("id"));
            o.put("recovered_link",observedOrder!=null && !observedOrder.isEmpty() && observedOrder.equals(o.optString("order"))?"os":"recente");
            if(!o.has("click_sent_at"))o.put("manual_accept",true);
            log("aceite recuperado pela tela de viagem ("+o.optString("recovered_link")+"): "+brief(o));
        }
        if(observedOrder!=null && !observedOrder.isEmpty() && o.optString("order").isEmpty() && !knownOrder(observedOrder))o.put("order",observedOrder);
        if(!"aceita".equals(o.optString("state"))){o.put("state","aceita").put("confirmed_at",now).put("reason",o.optBoolean("manual_accept")?"aceite manual identificado pela tela de viagem":"estado de viagem identificado na tela");save();log("viagem confirmada: "+brief(o));try{if(CopilotService.instance!=null&&Busy.in99(file.getParentFile(),now))Busy.conflict(now);}catch(Throwable ignored){}/* 5.135 */if(!o.has("click_sent_at")&&now-o.optLong("first_seen",now)<5000){log("corrida do Rota começou sem o app ter tocado no aceitar");/* 5.270: sem voz */}/* 5.132 (Eric, 07/12: R$7,23 às 16:51 e R$21,89 às 17:30 entraram sem oferta na tela) */if(o.optLong("proposed_cents")>0&&!o.has("click_sent_at"))try{if(Ultima.voiceOn(CopilotService.instance))Voz.say(null,Voz.aceitei("Rota 77"),true);}catch(Throwable ignored){}/* 5.270: o passageiro aceitou a proposta do app */Online.rideStarted(file.getParentFile(),now);Geo.prefetch(o.optString("fingerprint"));if(!o.has("click_sent_at"))try{Ultima.started(CopilotService.instance,"Rota 77",o.optLong("price_cents"),-1,-1,o.optString("fingerprint"));}catch(Throwable ignored){}/* 5.170: aceite na mão também vai pro Dados da corrida */}
        return o.getString("id");
    }
    private static String money(long cents){return String.format(Locale.ROOT,"R$%.2f",cents/100.0).replace('.',',');}
    private boolean knownOrder(String order){JSONArray all=data.getJSONArray("offers");for(int i=all.length()-1;i>=0;i--)if(order.equals(all.getJSONObject(i).optString("order")))return true;return false;}
    private void log(String message){Trail.log(file.getParentFile(),"rota77",message);}
    private static String brief(JSONObject o){return (o.optString("order").isEmpty()?"sem OS":"OS "+o.optString("order"))+" "+(o.optLong("price_cents",-1)<0?"valor não lido":money(o.optLong("price_cents")))+" ["+o.optString("state")+"]";}
    /**
     * Oferta que pode ser a corrida em viagem: mesma OS (vínculo seguro) ou, sem OS na tela,
     * a oferta mais recente vista nos últimos 45 s (5 min se havia proposta aguardando o passageiro) que saiu sem aceite reconhecido.
     */
    private JSONObject recoverable(String order,long now,long newerThan){
        JSONArray all=data.getJSONArray("offers");
        boolean hasOrder=order!=null && !order.isEmpty();
        if(hasOrder)for(int i=all.length()-1;i>=0;i--){JSONObject x=all.getJSONObject(i);if(order.equals(x.optString("order"))){String st=x.optString("state");if("concluída".equals(st)||"finalizada".equals(st)||"cancelada".equals(st)||now-x.optLong("first_seen")>43200000L)return null;return x;}}
        JSONObject active=offer(data.optString("active_trip"));
        if(newerThan==0 && active!=null && !terminal(active.optString("state")) && now-active.optLong("trip_seen_at")<120000)return null;
        for(int i=all.length()-1;i>=0;i--){JSONObject x=all.getJSONObject(i);long seen=x.optLong("seen");
            if(now-seen>(x.has("proposal_sent_at")?300000L:45000L)){if(now-seen>300000L)break;continue;}
            if(seen<=newerThan)continue;
            String st=x.optString("state");
            boolean open="expirada".equals(st)||"manual".equals(st)||"observada".equals(st)||"tentativa".equals(st);
            if(open && x.optString("reason").startsWith("recusou"))continue; // 5.87: oferta que o app RECUSOU não vira corrida (em 02/12 20:25 duas recusadas viraram "aceitas" e travaram a 99)
            if(open && x.optLong("price_cents",-1)>=0 && (!hasOrder || x.optString("order").isEmpty()))return x;
        }
        return null;
    }
    /** A corrida anterior ficou sem avaliação vista e outra começou: não vira receita presumida, fica para conferência. */
    /** Viagem acompanhada na tela por pelo menos 4 minutos e não cancelada: a corrida aconteceu, mesmo sem a avaliação ter sido vista. */
    private static boolean travelled(JSONObject o){long start=o.optLong("confirmed_at"),last=o.optLong("trip_seen_at");return start>0 && last-start>=240000 && !o.has("canceled_at");}
    /**
     * 4.43: viagem vista por pelo menos 1 min e outra corrida só começou 10 min ou mais depois do aceite: conta como feita.
     * (Com o mapa na frente, a tela de viagem do Rota some e o acompanhamento parava antes dos 4 min.)
     */
    private static boolean travelled(JSONObject o,long now){long start=o.optLong("confirmed_at"),last=o.optLong("trip_seen_at");return travelled(o) || (start>0 && !o.has("canceled_at") && last-start>=60000 && now-start>=minRideMs(o));}
    /** 5.125 (Eric, 07/12: R$14,13 de 06:28 feita em 8 min ficou fora do histórico): tempo mínimo para contar a corrida sem avaliação vista =
     *  metade do tempo esperado (km totais × 2,4 min/km), entre 4 e 10 min. Pura. */
    public static long minRideMs(JSONObject o){long p=o.optLong("price_cents"),r=o.optLong("rate_cents");double km=p>0&&r>0?p/(double)r:0;long exp=Math.round(km*2.4*60000);return Math.max(240000L,Math.min(600000L,exp/2));}
    /** 5.125: refaz "sem conclusão" dos últimos 3 dias com a regra nova (viagem vista ≥ 1 min e tempo até a próxima ≥ minRideMs). */
    public synchronized int repairShort20261207(long now){if(Novo.sim||data.optBoolean("repair_short_20261207"))return 0;JSONArray all=data.getJSONArray("offers");int n=0;
        for(int i=0;i<all.length();i++){JSONObject o=all.getJSONObject(i);long ab=o.optLong("abandoned_at");if(!"sem conclusão".equals(o.optString("state"))||ab<=0||now-ab>3*86400000L)continue;
            try{if(travelled(o,ab)){finishUnseen(o,"corrigida 5.125: corrida curta, viagem vista e outra aceita depois");n++;}}catch(Exception ignored){}}
        data.put("repair_short_20261207",true);if(n>0)save();return n;}
    private void finishUnseen(JSONObject old,String why){long last=old.optLong("trip_seen_at");old.put("finished_at",last).put("finish_source","viagem acompanhada").put("finish_link","viagem vista por "+Math.round((last-old.optLong("confirmed_at"))/60000.0)+" min; avaliação não vista ("+why+")").put("state","finalizada").put("reason","viagem acompanhada até o fim; a tela de avaliação não foi vista");old.remove("abandoned_at");}
    /** Conserta corridas marcadas "sem conclusão" pelas versões até 4.33 que tinham viagem acompanhada. Devolve quantas mudaram. */
    public synchronized int repairAbandoned(){JSONArray all=data.getJSONArray("offers");int n=0;for(int i=0;i<all.length();i++){JSONObject o=all.getJSONObject(i);if("sem conclusão".equals(o.optString("state")) && o.has("abandoned_at") && travelled(o,o.optLong("abandoned_at"))){finishUnseen(o,"corrigida depois");log("FINALIZADA (correção): "+brief(o));n++;}}if(n>0)save();return n;}
    private void abandon(JSONObject old,long now,String why){
        if(travelled(old,now)){finishUnseen(old,why);if(old.optString("id").equals(data.optString("active_trip")))data.remove("active_trip");data.remove("trip_ambiguous");log("FINALIZADA e contabilizada sem avaliação vista: "+brief(old)+" • "+old.optString("finish_link"));return;}
        old.put("state","sem conclusão").put("abandoned_at",now).put("reason","Outra corrida começou sem a avaliação desta ter sido vista ("+why+"). Confira pelo total do dia.");if(old.optString("id").equals(data.optString("active_trip")))data.remove("active_trip");data.remove("trip_ambiguous");log("corrida sem conclusão vista: "+brief(old)+" • "+why);}
    public synchronized void gone(long now){JSONObject o=offer(data.optString("current_offer"));if(o!=null && now-o.optLong("seen")>2200 && !o.has("click_sent_at") && !terminal(o.optString("state")) && !"aceita".equals(o.optString("state"))){o.put("state","expirada").put("reason","oferta saiu sem confirmação de aceite");data.remove("current_offer");save();log("oferta saiu da tela: "+brief(o));}}
    /** A successfully dispatched command contributes only to provisional production. */
    public synchronized void sent(String id,long now){JSONObject o=offer(id);if(o==null || "cancelada".equals(o.optString("state")))return;if(!o.has("click_sent_at")){o.put("click_sent_at",now);save();}}
    public synchronized void rate(String id,double rate){JSONObject o=offer(id);if(o==null || Double.isNaN(rate)||Double.isInfinite(rate)||rate<=0)return;long cents=Math.round(rate*100);if(o.optLong("rate_cents")!=cents){o.put("rate_cents",cents);save();}}
    private void recoverActions(File log){
        if(data.optBoolean("actions_recovered_v32"))return;
        if(log.exists())try(BufferedReader reader=new BufferedReader(new InputStreamReader(new FileInputStream(log),StandardCharsets.UTF_8))){
            String line;while((line=reader.readLine())!=null)try{JSONObject e=new JSONObject(line);JSONObject o=offer(e.optString("offer_id"));if(o==null)continue;long time=e.optLong("time");if(time<=0)continue;
                if("click_sent".equals(e.optString("event")) && !o.has("click_sent_at"))o.put("click_sent_at",time);
                if("trip_state_observed".equals(e.optString("event")) && !o.has("confirmed_at"))o.put("confirmed_at",time);
            }catch(Exception malformed){/* preserve other valid records */}
        }catch(IOException error){return;}
        data.put("actions_recovered_v32",true);save();
    }
    public synchronized void trackTrip(String order,long now){
        JSONObject active=offer(data.optString("active_trip"));
        JSONObject current=offer(data.optString("current_offer"));
        boolean noOrder=order==null || order.isEmpty();
        if(active!=null && !terminal(active.optString("state"))){
            boolean stale=now-active.optLong("trip_seen_at")>180000 || active.has("finish_requested_at");
            if(!noOrder && active.optString("order").isEmpty() && !knownOrder(order))active.put("order",order);
            if(!noOrder && !active.optString("order").isEmpty() && !order.equals(active.optString("order"))){abandon(active,now,"tela de viagem de outra OS");active=null;}
            else if(noOrder && stale){
                JSONObject next=current!=null && !current.optString("id").equals(active.optString("id")) && current.has("click_sent_at") && !terminal(current.optString("state"))?current:recoverable("",now,Math.max(active.optLong("confirmed_at"),active.optLong("trip_seen_at"))+60000);
                if(next!=null && !next.optString("id").equals(active.optString("id"))){abandon(active,now,"nova corrida aceita");active=null;}
            }
        }
        if((order==null || order.isEmpty()) && active!=null && !terminal(active.optString("state")) && current!=null && !active.optString("id").equals(current.optString("id")) && current.has("click_sent_at") && !terminal(current.optString("state"))){if(!data.optBoolean("trip_ambiguous"))log("viagem ambígua: duas corridas possíveis sem OS na tela");data.put("trip_ambiguous",true);save();return;}
        if(order!=null && !order.isEmpty())data.remove("trip_ambiguous");
        if(active!=null && !terminal(active.optString("state")) && (order==null || order.isEmpty() || order.equals(active.optString("order")))){active.put("trip_seen_at",now);if(now-active.optLong("trip_saved_at")>30000){active.put("trip_saved_at",now);save();}return;}
        String id=confirm(order,now);if(id.isEmpty()){String m="tela de viagem sem oferta vinculável"+(noOrder?"":" (OS "+order+")");boolean logIt=noOrder?now-lastUnlinkedAt>300_000:(!m.equals(lastUnlinked)||now-lastUnlinkedAt>300_000);if(logIt){if(!noOrder)lastUnlinked=m;lastUnlinkedAt=now;log(m);}return;} /* 5.105: com e sem número da OS alternando logava 100x por minuto */ /* 5.80: sem repetir a cada segundo */JSONObject o=offer(id);o.put("trip_seen_at",now);data.put("active_trip",id);data.remove("trip_ambiguous");save();log("viagem ativa: "+brief(o));
    }
    public synchronized String finishScreen(String order,long now,String source){
        JSONObject o=offer(data.optString("active_trip"));String link="OS";
        if(order!=null && !order.isEmpty()){o=null;JSONArray all=data.getJSONArray("offers");for(int i=all.length()-1;i>=0;i--){JSONObject candidate=all.getJSONObject(i);if(order.equals(candidate.optString("order"))){o=candidate;break;}}}
        else{
            if(o==null){log("avaliação vista sem corrida ativa: não contabilizada (use o total do dia)");return "";}
            if(o.has("finished_at"))return o.optString("id");
            if(data.optBoolean("trip_ambiguous")){log("avaliação vista com viagem ambígua: não contabilizada");return "";}
            long since=o.optLong("confirmed_at",o.optLong("click_sent_at"));
            boolean recent=now-o.optLong("trip_seen_at")<=120000;
            boolean requested=o.has("finish_requested_at") && now-o.optLong("finish_requested_at")<=900000;
            // Navegando por outro app (Maps/Waze) a tela de viagem fica minutos sem ser vista: a 4.19 perdia a corrida aqui.
            boolean single=!terminal(o.optString("state")) && since>0 && now-since<=14400000L && !acceptedAfter(o,since);
            if(!(recent||requested||single)){log("avaliação vista sem vínculo seguro com "+brief(o));return "";}
            link=recent?"viagem vista há pouco":requested?"finalização acionada":"única corrida ativa";
        }
        if(o==null){JSONObject active=offer(data.optString("active_trip"));if(active!=null && !terminal(active.optString("state")) && active.optString("order").isEmpty() && !data.optBoolean("trip_ambiguous")){o=active;o.put("order",order);link="corrida ativa sem OS lida";}}
        if(o==null){log("avaliação com OS "+order+" sem registro da oferta: não contabilizada");return "";}
        if("cancelada".equals(o.optString("state")) || o.optLong("price_cents",-1)<0){log("avaliação sem valor/cancelada: "+brief(o));return "";}
        if(o.has("finished_at"))return o.optString("id");
        long accepted=o.optLong("confirmed_at",o.optLong("click_sent_at"));
        if(accepted<=0 && order!=null && !order.isEmpty() && now-o.optLong("first_seen")<=43200000L){accepted=o.optLong("seen",now);o.put("confirmed_at",accepted).put("manual_accept",true);}
        if(accepted<=0 || now<accepted || now-accepted>43200000){log("avaliação fora da janela de tempo: "+brief(o));return "";}
        o.put("finished_at",now).put("finish_source",source).put("finish_link",link).put("state","finalizada").put("reason","avaliação do cliente identificada na tela da mesma corrida");
        if(o.optString("id").equals(data.optString("active_trip")))data.remove("active_trip");
        save();log("FINALIZADA e contabilizada: "+brief(o)+" • vínculo: "+link);return o.getString("id");
    }
    private boolean acceptedAfter(JSONObject o,long since){JSONArray all=data.getJSONArray("offers");for(int i=all.length()-1;i>=0;i--){JSONObject x=all.getJSONObject(i);if(x==o || x.optString("id").equals(o.optString("id")))continue;if(x.optLong("first_seen")<since)break;if("cancelada".equals(x.optString("state")))continue;if(x.optLong("confirmed_at")>since || x.optLong("click_sent_at")>since)return true;}return false;}
    public synchronized void finishRequested(long now){JSONObject o=offer(data.optString("active_trip"));if(o!=null && !terminal(o.optString("state"))){o.put("finish_requested_at",now);save();}}
    public synchronized JSONObject production(long now,String shiftId){
        long total=0,first=0,knownFare=0,afterOfficial=0;double km=0;int count=0,pending=0,known=0,afterCount=0;
        JSONObject totals=data.optJSONObject("daily_totals"),official=shiftId==null && totals!=null?totals.optJSONObject(day(now)):null;
        JSONArray offers=data.getJSONArray("offers");
        for(int i=0;i<offers.length();i++){JSONObject o=offers.getJSONObject(i);String state=o.optString("state");
            if("cancelada".equals(state))continue;
            long at=o.optLong("finished_at",o.optLong("completed_at"));
            if(at<=0 || o.optLong("price_cents",-1)<0)continue;
            if(shiftId==null?!day(at).equals(day(now)):!shiftId.equals(o.optString("shift")))continue;
            // Proposta negociada e confirmada: o valor da corrida é o proposto (mesmo critério já usado nos horários).
            long fare="concluída".equals(state)&&o.has("paid_cents")?o.optLong("paid_cents"):o.optLong("proposed_cents")>0?o.optLong("proposed_cents"):o.optLong("price_cents");
            total+=fare;count++;if(official!=null && at>official.optLong("saved_at")){afterOfficial+=fare;afterCount++;}if(o.optLong("confirmed_at")==0 && !"concluída".equals(state))pending++;
            long started=o.optLong("click_sent_at",o.optLong("confirmed_at",at));if(first==0 || started<first)first=started;
            double rate=o.optLong("rate_cents")/100.0;if(rate>0){km+=o.optLong("price_cents")/100.0/rate;knownFare+=o.optLong("price_cents");known++;}
        }
        long time=0;boolean measured=true;
        if(shiftId!=null){JSONObject s=shift(shiftId);if(s!=null)time=elapsed(s,now);}
        else{JSONArray shifts=data.getJSONArray("shifts");for(int i=0;i<shifts.length();i++){JSONObject s=shifts.getJSONObject(i);if(day(s.optLong("start")).equals(day(now)))time+=elapsed(s,now);}
            // Unassigned accepts have no measured working clock. Use an explicit observation window.
            for(int i=0;i<offers.length();i++){JSONObject o=offers.getJSONObject(i);long at=o.optLong("click_sent_at",o.optLong("confirmed_at",o.optLong("completed_at")));if(at>0 && day(at).equals(day(now)) && o.optString("shift").isEmpty() && !"cancelada".equals(o.optString("state"))){measured=false;break;}}
            if(!measured || time==0){time=first>0?Math.max(0,now-first):0;measured=false;}
        }
        long counted=total;
        // Total oficial do dia (conferido pelo motorista ou lido da tela do Rota77) substitui as corridas até aquele
        // instante; só as finalizadas depois são somadas. Nenhuma corrida fictícia é criada.
        if(official!=null)total=official.optLong("cents")+afterOfficial;
        JSONObject out=new JSONObject().put("counted_cents",counted);
        if(official!=null)out.put("official_cents",official.optLong("cents")).put("official_at",official.optLong("saved_at")).put("official_source",official.optString("source")).put("after_official_cents",afterOfficial).put("after_official_count",afterCount);
        return out.put("estimated_cents",total).put("count",count).put("pending",pending).put("first",first).put("elapsed_ms",time).put("measured_time",measured).put("offered_km",km).put("known_distance_count",known).put("known_distance_fare_cents",knownFare);
    }
    public synchronized void completed(String id,long paidCents,long now){JSONObject o=offer(id);if(o==null || paidCents<0)throw new IllegalArgumentException("Recebimento inválido");o.put("finished_at",o.optLong("finished_at",now)).put("state","concluída").put("paid_cents",paidCents).put("completed_at",now).put("reason","conclusão e valor confirmados pelo motorista");save();}
    /** 4.44: o motorista marca no Histórico que a corrida foi cancelada (passageiro cancelou no caminho). Sai dos ganhos. */
    public synchronized boolean driverCanceled(String id,long now){JSONObject o=offer(id);if(o==null || "cancelada".equals(o.optString("state")))return false;o.put("prev_state",o.optString("state")).put("state","cancelada").put("canceled_at",now).put("canceled_by_driver",true).put("reason","marcada como cancelada pelo motorista no Histórico");if(o.has("paid_cents")){o.put("prev_paid_cents",o.optLong("paid_cents"));o.remove("paid_cents");}if(id.equals(data.optString("active_trip")))data.remove("active_trip");save();log("marcada como cancelada pelo motorista: "+brief(o));return true;}
    public synchronized void canceled(String id,long now){JSONObject o=offer(id);if(o==null)return;o.put("state","cancelada").put("canceled_at",now).remove("paid_cents");save();}
    public static boolean terminal(String state){return "finalizada".equals(state)||"concluída".equals(state)||"cancelada".equals(state)||"expirada".equals(state)||"sem conclusão".equals(state);}
    public static long elapsed(JSONObject shift,long now){return shift.optLong("elapsed_ms")+(shift.optLong("running_since")>0?Math.max(0,now-shift.optLong("running_since")):0);}
    public static double kilometers(JSONObject shift){return shift.has("odometer_start")&&shift.has("odometer_last")?Math.max(0,shift.optDouble("odometer_last")-shift.optDouble("odometer_start")):Double.NaN;}
    public synchronized long receipt(String shiftId){JSONObject s=shift(shiftId);if(s==null)return 0;if(s.optLong("received_cents",-1)>=0)return s.optLong("received_cents");long total=0;JSONArray offers=data.getJSONArray("offers");for(int i=0;i<offers.length();i++){JSONObject o=offers.getJSONObject(i);if(shiftId.equals(o.optString("shift")) && "concluída".equals(o.optString("state")))total+=o.optLong("paid_cents");}return total;}
    public static double perHour(long cents,long elapsedMs){return elapsedMs>0?cents*3600000.0/elapsedMs/100.0:Double.NaN;}
    public static double perKm(long cents,double km){return validKm(km)&&km>0?cents/100.0/km:Double.NaN;}
    public static long remaining(long goal,long received){return Math.max(0,goal-received);}
    public static long allocatedFee(long monthly,int workDays){if(monthly<0 || workDays<1 || workDays>31)throw new IllegalArgumentException("Dias inválidos");return Math.round((double)monthly/workDays);}
    public synchronized JSONObject metrics(long now,long monthly,int workDays){
        long received=0,expenses=0,time=0,monthReceived=0,monthExpenses=0;double km=0;boolean missingExpense=false,missingKm=false;int count=0;
        JSONArray shifts=data.getJSONArray("shifts");
        for(int i=0;i<shifts.length();i++){
            JSONObject s=shifts.getJSONObject(i);long value=receipt(s.getString("id"));
            if(month(s.optLong("start")).equals(month(now))){monthReceived+=value;monthExpenses+=Math.max(0,s.optLong("expenses_cents",-1));}
            if(!day(s.optLong("start")).equals(day(now)))continue;
            count++;received+=value;time+=elapsed(s,now);if(s.optLong("expenses_cents",-1)<0)missingExpense=true;else expenses+=s.optLong("expenses_cents");double distance=kilometers(s);if(Double.isNaN(distance))missingKm=true;else km+=distance;
        }
        long allocation=count>0?allocatedFee(monthly,workDays):0;
        return new JSONObject().put("received_cents",received).put("expenses_cents",expenses).put("elapsed_ms",time).put("km",km).put("missing_expenses",missingExpense).put("missing_km",missingKm)
            .put("allocated_fee_cents",allocation).put("day_balance_cents",received-expenses-allocation).put("month_received_cents",monthReceived).put("month_balance_cents",monthReceived-monthExpenses-monthly);
    }
    /** Define o total oficial do Rota77 no dia. Reabrir o mesmo valor não desloca o instante de corte. */
    public synchronized boolean dailyTotal(String day,long cents,long now,String source){
        Rota77Finance.time(day);if(cents<0)throw new IllegalArgumentException("Valor inválido");
        JSONObject totals=data.optJSONObject("daily_totals");if(totals==null){totals=new JSONObject();data.put("daily_totals",totals);}
        JSONObject old=totals.optJSONObject(day);
        if(old!=null && old.optLong("cents")==cents)return false;
        JSONObject row=new JSONObject().put("cents",cents).put("saved_at",now).put("source",source);
        if(old!=null)row.put("previous_cents",old.optLong("cents")).put("previous_at",old.optLong("saved_at")).put("previous_source",old.optString("source"));
        totals.put(day,row);save();log("total do dia "+day+" = "+money(cents)+" ("+source+")");return true;
    }
    /**
     * 4.37: total automático lido da tela inicial que ficou menor que as corridas já finalizadas no dia
     * (ex.: valor de uma oferta aberta por cima da tela inicial) é descartado. Total conferido pelo motorista nunca é mexido.
     */
    public synchronized boolean dropBadAutoTotal(String day,long now){
        JSONObject totals=data.optJSONObject("daily_totals"),row=totals==null?null:totals.optJSONObject(day);
        if(row==null || !row.optString("source").contains("automático"))return false;
        long counted=0;JSONArray offers=data.getJSONArray("offers");
        for(int i=0;i<offers.length();i++){JSONObject o=offers.getJSONObject(i);String state=o.optString("state");if("cancelada".equals(state))continue;long at=o.optLong("finished_at",o.optLong("completed_at"));if(at<=0 || !day(at).equals(day) || o.optLong("price_cents",-1)<0)continue;counted+="concluída".equals(state)&&o.has("paid_cents")?o.optLong("paid_cents"):o.optLong("proposed_cents")>0?o.optLong("proposed_cents"):o.optLong("price_cents");}
        if(row.optLong("cents")>=counted)return false;
        totals.remove(day);save();log("total automático do dia "+day+" ("+money(row.optLong("cents"))+") menor que as corridas finalizadas ("+money(counted)+"); descartado");return true;
    }
    public synchronized JSONObject dailyTotal(String day){JSONObject totals=data.optJSONObject("daily_totals"),row=totals==null?null:totals.optJSONObject(day);return row==null?null:new JSONObject(row.toString());}
    public synchronized void clearDailyTotal(String day){JSONObject totals=data.optJSONObject("daily_totals");if(totals!=null && totals.has(day)){totals.remove(day);save();log("total do dia "+day+" removido; voltou a somar só as corridas registradas");}}
    /** Valor que o Rota77 mostrava na tela inicial. Fica como sugestão; só vira total se o motorista confirmar ou ligar o automático. */
    public synchronized void officialSeen(long cents,long now){JSONObject old=data.optJSONObject("official_seen");if(old!=null && old.optLong("cents")==cents && day(old.optLong("at")).equals(day(now)))return;data.put("official_seen",new JSONObject().put("cents",cents).put("at",now));save();log("tela inicial do Rota77 mostrava "+money(cents));}
    public synchronized JSONObject officialSeen(){JSONObject o=data.optJSONObject("official_seen");return o==null?null:new JSONObject(o.toString());}
    public synchronized String export(){return data.toString(2);}
}
