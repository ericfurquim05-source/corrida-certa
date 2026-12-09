package br.com.corridacerta;
import java.io.*;import java.nio.file.*;import java.nio.charset.StandardCharsets;import java.util.*;import java.util.regex.*;import org.json.*;
/** Passive 99 receipt journal. No clicks, negotiation or offer revenue. */
public final class Receipt99 {
 private static String cachePath="";private static long cacheTime=-1,cacheLength=-1;private static JSONObject cached;
 private static synchronized void invalidate(){cached=null;}
 public static synchronized JSONObject completedSnapshot(File dir){File f=new File(dir,"receipts99_v1.json");String path=f.getAbsolutePath();if(cached==null||!path.equals(cachePath)||cacheTime!=f.lastModified()||cacheLength!=f.length()){cached=new Receipt99(dir).snapshot();cachePath=path;cacheTime=f.lastModified();cacheLength=f.length();}return cached;}
 private final File file,backup;private JSONObject data;private boolean recovered;
 public Receipt99(File dir){file=new File(dir,"receipts99_v1.json");backup=new File(dir,"receipts99_v1.bak");if(file.exists()||backup.exists()){try{data=read(file);}catch(Exception e){try{data=read(backup);recovered=true;}catch(Exception x){throw new IllegalStateException("Registros 99 preservados; falha na leitura",x);}}}else data=new JSONObject().put("schema",1).put("offers",new JSONArray());}
 private JSONObject read(File f)throws Exception{JSONObject o=new JSONObject(new String(Files.readAllBytes(f.toPath()),StandardCharsets.UTF_8));if(o.optInt("schema")!=1||o.optJSONArray("offers")==null)throw new IOException("Formato 99 inválido");return o;}
 private void save(){try{Busy.note99(data.optJSONObject("active"));}catch(Throwable ignored){}try{File tmp=new File(file+".tmp");try(FileOutputStream o=new FileOutputStream(tmp)){o.write(data.toString().getBytes(StandardCharsets.UTF_8));o.getFD().sync();}if(file.exists()&&!recovered)Files.copy(file.toPath(),backup.toPath(),StandardCopyOption.REPLACE_EXISTING);Files.move(tmp.toPath(),file.toPath(),StandardCopyOption.REPLACE_EXISTING);recovered=false;invalidate();}catch(Exception e){throw new IllegalStateException("Não foi possível salvar corrida 99",e);}}
 public JSONObject snapshot(){return new JSONObject(data.toString());}
 public static String normalized(String s){return java.text.Normalizer.normalize(s,java.text.Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT).replaceAll("\\s+"," ").trim();}
 private static long cents(String s){try{return new java.math.BigDecimal(s.replace(".","").replace(',','.')).movePointRight(2).longValueExact();}catch(Exception e){return -1;}}
 /** 5.135: tela de corrida da 99 (indo buscar, embarque, em viagem). Pura (testável); usada também pelo Rota antes de aceitar. */
 /** 5.158: tela inicial da 99 (procurando corrida), fora a espera do passageiro confirmar. */
 public static boolean homeText(String text){if(text==null||tripText(text)||text.contains("passageiro confirmando")||text.contains("sua oferta"))return false;return text.contains("buscando")||text.contains("quero indicar")||text.contains("indicando um motora");}
 public static boolean tripText(String text){if(text==null)return false;return text.contains("iniciar corrida")||text.contains("finalizar corrida")||text.contains("encerrar corrida")||text.contains("cheguei no embarque")||text.contains("cheguei ao embarque")||text.contains("embarcar passageiro")||text.contains("iniciar viagem")||text.contains("finalizar viagem")||text.contains("deslize para iniciar")||text.contains("deslize para finalizar")||text.contains("a caminho do embarque")||text.contains("concluir corrida")||text.contains("pagamento no aplicativo")||text.contains("pagamento em dinheiro");}
 /** 5.135: amostras das telas da 99 que o app não reconheceu (nem oferta, nem corrida, nem avaliação), para o diagnóstico mostrar como é a tela
  *  de ir buscar o passageiro. Guarda as 8 últimas diferentes, no máximo uma a cada 20 s. */
 private void keepScreen(String text,long now){try{if(text==null||text.length()<20)return;String cut=text.length()>400?text.substring(0,400):text;JSONArray a=data.optJSONArray("screens");if(a==null){a=new JSONArray();data.put("screens",a);}if(a.length()>0){JSONObject l=a.optJSONObject(a.length()-1);if(l!=null&&(now-l.optLong("at")<20000||cut.regionMatches(0,l.optString("text"),0,Math.min(120,Math.min(cut.length(),l.optString("text").length())))))return;}a.put(new JSONObject().put("at",now).put("text",cut));while(a.length()>8)a.remove(0);save();}catch(Throwable ignored){}}
 /** Only money immediately attached to Seus ganhos. Never Cobrar do passageiro. */
 public static long earnings(String raw){Matcher m=Pattern.compile("seus ganhos\\s*(?:r\\$\\s*)?([0-9]+(?:\\.[0-9]{3})*,[0-9]{2})(?![0-9])").matcher(normalized(raw));long found=-1;while(m.find()){long v=cents(m.group(1));if(found>=0&&found!=v)return -1;found=v;}return found;}
 public static double[] distances(String raw){Matcher m=Pattern.compile("\\(\\s*(?:[0-9]{1,3}\\s*min(?:utos?)?\\s*)?([0-9]+(?:[.,][0-9]+)?)\\s*(km|m)\\s*\\)").matcher(normalized(raw));ArrayList<Double>a=new ArrayList<>();while(m.find()){double v=Double.parseDouble(m.group(1).replace(',','.'));if(m.group(2).equals("m"))v/=1000;a.add(v);}return a.size()==2&&a.get(0)>=0&&a.get(1)>0?new double[]{a.get(0),a.get(1)}:null;}
 private void reload(){if(!recovered&&file.exists())try{data=read(file);}catch(Exception e){throw new IllegalStateException("Não foi possível atualizar registros 99",e);}}
 /**
  * Oferta da 99 (texto de acessibilidade ou de imagem): {valor, km de busca, km de viagem} ou null.
  * Exige dois trechos "N min (X km)". Havendo o R$/km da 99 na tela, o valor escolhido é o que bate com valor ÷ R$/km.
  */
 public static double[] offerFacts(String raw){String text=normalized(raw);
  Matcher leg=Pattern.compile("([0-9]{1,3})\\s*min(?:utos?)?\\s*[(\\[{]?\\s*([0-9]{1,3}(?:[.,][0-9]{1,2})?)\\s*(km|m)\\b").matcher(text);ArrayList<Double> km=new ArrayList<>();
  while(leg.find()){double v=Double.parseDouble(leg.group(2).replace(',','.'));if(leg.group(3).equals("m"))v/=1000;km.add(v);}
  if(km.size()!=2||km.get(1)<=0)return null;double total=km.get(0)+km.get(1);
  Matcher rm=Pattern.compile("r[$s]\\s?([0-9]{1,2},[0-9]{2})\\s?/\\s?km").matcher(text);double rate=rm.find()?Double.parseDouble(rm.group(1).replace(',','.')):Double.NaN;
  Matcher by=Pattern.compile("aceitar por\\s*r[$s]\\s?([0-9]{1,4}(?:,[0-9]{2})?)").matcher(text);
  if(by.find())return new double[]{Double.parseDouble(by.group(1).replace(',','.')),km.get(0),km.get(1)};
  Matcher pm=Pattern.compile("r[$s]\\s?([0-9]{1,4},[0-9]{2})(?!\\s?/|[0-9])").matcher(text);double first=Double.NaN,match=Double.NaN;
  while(pm.find()){double v=Double.parseDouble(pm.group(1).replace(',','.'));if(v<=0)continue;if(Double.isNaN(first))first=v;if(rate>0&&Double.isNaN(match)&&Math.abs(v/rate-total)/total<=0.12)match=v;}
  double price=!Double.isNaN(match)?match:rate>0?Double.NaN:first; // com R$/km na tela, só aceita o valor coerente com ele
  return Double.isNaN(price)?null:new double[]{price,km.get(0),km.get(1)};}
 private static String lastSample="";
 /** Guarda no diagnóstico o texto exato que foi lido quando algo não pôde ser reconhecido (uma vez por texto). */
 private void sample(String why,String text){String cut=text.length()>700?text.substring(0,700):text;String key=why+"|"+cut;synchronized(Receipt99.class){if(key.equals(lastSample))return;lastSample=key;}log("TEXTO LIDO ("+why+"): "+cut);}
 /**
  * Valor de "Seus ganhos" na tela de avaliação quando o texto não vem colado ao rótulo (leitura por imagem).
  * Só decide em dois casos sem ambiguidade: (1) "Cobrar do passageiro" e "Seus ganhos" com exatamente dois valores,
  * na mesma ordem dos rótulos, e o ganho não maior que o cobrado; (2) só "Seus ganhos" e um único valor na tela.
  */
 public static long ratingValue(String raw){String text=normalized(raw);int gain=text.indexOf("seus ganhos");if(gain<0)return -1;int charge=text.indexOf("cobrar do passageiro");
  Matcher m=Pattern.compile("r[$s]\\s?([0-9]{1,4},[0-9]{2})(?![0-9])").matcher(text);ArrayList<Long> values=new ArrayList<>();while(m.find()){long v=cents(m.group(1));if(v>=0)values.add(v);}
  if(charge>=0){if(values.size()!=2)return -1;long net=gain>charge?values.get(1):values.get(0),gross=gain>charge?values.get(0):values.get(1);return net>0&&net<=gross?net:-1;}
  return values.size()==1&&values.get(0)>0?values.get(0):-1;}
 private void log(String message){Trail.log(file.getParentFile(),"99",message);}
 private static String money(long cents){return String.format(Locale.ROOT,"R$%.2f",cents/100.0).replace('.',',');}
 private void status(String value){if(!value.equals(data.optString("status")))log(value);data.put("status",value);}
 /**
  * Leitura passiva das telas da 99. Estados: oferta -> viagem ativa -> recibo ("Seus ganhos") + avaliação -> receita.
  * 4.20: o valor e a avaliação podem chegar em telas/eventos separados (até 3 min); a trava "receipt_latched",
  * que só era solta ao ver uma tela de viagem e bloqueava todas as corridas seguintes, foi substituída por
  * deduplicação da própria tela do recibo.
  */
 public void observe(List<String> lines,long now){synchronized(Receipt99.class){reload();String text=normalized(String.join("\n",lines));
  if(!tripText(text)&&!text.contains("aceitar por")&&!text.contains("aceitar corrida")&&!text.contains("como foi sua corrida")&&!text.contains("avalie"))keepScreen(text,now); /* 5.135 */
  boolean rating=text.contains("como foi sua corrida")||text.contains("avaliar como anonimo")||text.contains("avalie o passageiro")||text.contains("avaliar passageiro")||text.contains("avalie sua corrida");
  boolean dashboard=text.contains("ganhos pagos")||text.contains("detalhamento de ganhos")||text.contains("painel de ganhos");
  boolean marker=text.contains("cobrar do passageiro")||text.contains("cobre do passageiro")||text.contains("receber do passageiro")||text.contains("corrida finalizada")||text.contains("corrida concluida")||text.contains("viagem finalizada");
  long value=dashboard?-1:earnings(text);
  // Leitura por imagem: rótulos e valores podem vir em colunas separadas ("Cobrar do passageiro", "Seus ganhos", "R$28,05", "R$23,24").
  int chargeAt=text.indexOf("cobrar do passageiro"),gainAt=text.indexOf("seus ganhos");
  // Em colunas, o valor logo depois de "Seus ganhos" é o cobrado do passageiro: nunca usar esse.
  boolean columns=!dashboard&&chargeAt>=0&&gainAt>chargeAt&&!Pattern.compile("r[$s]\\s?[0-9]").matcher(text.substring(chargeAt,gainAt)).find();
  if(columns)value=ratingValue(text);else if(value<0&&rating&&!dashboard)value=ratingValue(text);
  JSONObject active=data.optJSONObject("active");if(active!=null&&now-active.optLong("confirmed_at")>12*3600000L){data.remove("active");active=null;}
  // 5.38: corrida da 99 que andou (tela de viagem vista) e sumiu sem recibo há 30 min: conta pelo valor da oferta aceita (antes ficava de fora do ganho do dia)
  if(active!=null&&active.optLong("price_cents")>0&&active.optLong("trip_seen_at")>0){long lastT=Math.max(active.optLong("trip_seen_at"),active.optLong("confirmed_at"));if(now-lastT>1800000L){receipt(active.optLong("price_cents"),lastT+60000L,active,"corrida sem tela de recibo; valor da oferta aceita (estimado)");active=data.optJSONObject("active");}}
  if(value>0){
   // "Seus ganhos" sozinho (pode ser estimativa no meio da viagem) não basta: precisa da avaliação ou do recibo.
   if(rating||marker){receipt(value,now,active,rating?"Avaliação 99 + Seus ganhos; leitura passiva":"Recibo 99 com Seus ganhos; leitura passiva");return;}
   JSONObject pr=data.optJSONObject("pending_rating");
   if(pr!=null&&now-pr.optLong("at")<=180000){receipt(value,now,null,"Avaliação 99 e Seus ganhos em telas separadas; leitura passiva");return;}
   JSONObject pv=data.optJSONObject("pending_value");
   if(pv==null||pv.optLong("cents")!=value||now-pv.optLong("at")>30000){data.put("pending_value",new JSONObject().put("cents",value).put("at",now));status("Seus ganhos "+money(value)+" visto sem avaliação/recibo; aguardando confirmação");save();}
   return;
  }
  if(rating){
   JSONObject pv=data.optJSONObject("pending_value");
   if(pv!=null&&now-pv.optLong("at")<=180000){receipt(pv.optLong("cents"),now,active,"Seus ganhos e avaliação 99 em telas separadas; leitura passiva");return;}
   JSONObject last=data.optJSONObject("last_receipt");
   if(last!=null&&!data.optBoolean("trip_since_receipt")&&now-last.optLong("seen")<=180000){last.put("seen",now);save();return;}
   // Print real (14/11): a avaliação da 99 não mostra valor. A receita é o valor da oferta da corrida acompanhada.
   if(active!=null&&active.optLong("price_cents")>0){receipt(active.optLong("price_cents"),now,active,"Avaliação 99 vista; valor da oferta aceita");return;}
   {List<OfferLog99.Entry> lg=OfferLog99.read(file.getParentFile(),Math.max(last==null?0:last.optLong("at"),now-GUESS_MS),now+1);JSONObject g=guessRide(data.optJSONArray("negs"),lg,data.optJSONObject("candidate"),last==null?0:last.optLong("at"),now);
    if(g!=null){if(active!=null)g.put("id",active.optString("id",g.optString("id")));receipt(g.optLong("price_cents"),now,g,"Avaliação 99 sem a corrida acompanhada; "+g.optString("guess"));return;}} /* 5.111 */
   JSONObject pr=data.optJSONObject("pending_rating");
   if(pr==null||now-pr.optLong("at")>30000){data.put("pending_rating",new JSONObject().put("at",now));status(active==null?"Avaliação 99 vista, mas a corrida não foi acompanhada; use Editar 99":"Avaliação 99 vista; valor da oferta não identificado; use Editar 99");save();}
   sample("avaliação sem valor reconhecido",text);
   return;
  }
  if(text.contains("corrida cancelada")||text.contains("passageiro cancelou")||text.contains("viagem cancelada")||text.contains("voce cancelou")||text.contains("cancelamento confirmado")){boolean had=data.has("active")||data.has("candidate");Busy.cancelled99();data.remove("active");data.remove("candidate");data.remove("pending_value");data.remove("pending_rating");if(had||!"99 cancelada; sem receita".equals(data.optString("status"))){status("99 cancelada; sem receita");save();}return;}
  boolean acceptText=text.contains("aceitar por")||text.contains("aceitar corrida");
  double[] facts=offerFacts(text);
  if(acceptText||facts!=null){if(!data.optBoolean("trip_since_receipt")&&data.has("last_receipt"))data.put("trip_since_receipt",true);
   if(facts==null){data.put("status","Oferta 99: valor ou distâncias incompletos");save();sample("oferta incompleta",text);return;}
   String key=Math.round(facts[0]*100)+"|"+Math.round(facts[2]*100);JSONObject candidate=data.optJSONObject("candidate");
   if(candidate==null||!key.equals(candidate.optString("key"))){candidate=new JSONObject().put("first_seen",now).put("id","99-"+UUID.randomUUID());log("oferta vista: "+money(Math.round(facts[0]*100))+" • busca "+facts[1]+" km • viagem "+facts[2]+" km");}
   candidate.put("key",key).put("seen",now).put("price_cents",Math.round(facts[0]*100)).put("pickup_km",facts[1]).put("trip_km",facts[2]).put("total_km",facts[1]+facts[2]);data.put("candidate",candidate);save();return;}
  boolean trip=tripText(text);
  /* 5.158 (Eric, 08/12 23:18: "o app não identifica sozinho quando eu cancelo uma corrida?"): cancelando, a 99 volta pra tela inicial sem dizer "cancelada".
     Com a corrida acompanhada, a tela inicial da 99 por mais de 75 s seguidos (sem a tela da viagem): a corrida acabou. */
  boolean home99=homeText(text); /* durante a corrida a 99 mostra navegação ("vire à esquerda") e outras telas: só a tela inicial ("Buscando", "Ganhe R$1.000 indicando") conta */
  if(active!=null&&!trip&&home99){long last=data.optLong("off_trip_last"),ns=data.optLong("off_trip_since");if(ns<=0||now-last>20000||ns<active.optLong("confirmed_at"))ns=now;data.put("off_trip_since",ns).put("off_trip_last",now);
   if(now-ns>75000&&now-active.optLong("confirmed_at")>90000){log("99: tela inicial (Buscando) há mais de 1 min; corrida encerrada (cancelada?)");data.remove("active");data.remove("candidate");data.remove("off_trip_since");data.remove("off_trip_last");Busy.cancelled99();status("99 encerrada sem recibo (voltou pra tela inicial)");save();return;}}
  else if(trip){data.remove("off_trip_since");data.remove("off_trip_last");}
  if(trip){JSONObject candidate=data.optJSONObject("candidate");JSONObject prT=data.optJSONObject("pending_rating");if(active!=null&&prT!=null&&prT.optLong("at")<now){log("corrida 99 anterior terminou sem valor; começando a nova");data.remove("active");data.remove("pending_rating");active=null;}if(active!=null){long last=Math.max(active.optLong("trip_seen_at"),Math.max(active.optLong("confirmed_at"),active.optLong("first_seen")));if(now-last>1800000L){log("corrida 99 anterior ficou aberta (sem tela de viagem há "+((now-last)/60000)+" min); começando a nova");if(active.optLong("price_cents")>0&&active.optLong("trip_seen_at")>0){receipt(active.optLong("price_cents"),last+60000L,active,"corrida sem tela de recibo; valor da oferta aceita (estimado)");}else{data.remove("active");data.remove("pending_rating");}active=null;}}/* 5.29: corrida de ontem aberta impedia o turno de ligar */boolean changed=!data.optBoolean("trip_since_receipt")&&data.has("last_receipt");if(changed)data.put("trip_since_receipt",true);if(active==null){active=new JSONObject().put("id","99-"+UUID.randomUUID()).put("first_seen",now);if(candidate!=null&&now-candidate.optLong("seen")<=900000)active=new JSONObject(candidate.toString());active.remove("key");{JSONObject ng=negFor(active.optLong("price_cents"),now);if(ng!=null){ng.put("result","aceita").put("started_at",now);active.put("neg_id",ng.optString("id"));}long asked=askFor(active.optLong("price_cents"),now);if(asked>active.optLong("price_cents")){active.put("offer_cents",active.optLong("price_cents")).put("price_cents",asked).put("negotiated",true);log("corrida 99 começou depois do pedido do app: valor negociado "+money(asked)+" (oferta era "+money(active.optLong("offer_cents"))+")");Negocia99.negotiatedStarted(asked);/* 5.151: a voz só agora *//* 5.135: sem voz aqui (Eric: só uma frase por corrida, já falada no pedido) */}}active.put("confirmed_at",now).put("platform","99").put("state","aceita");data.put("active",active).put("last_active",active);data.remove("candidate");data.remove("pending_value");data.remove("pending_rating");data.put("receipt_latched",false);Online.rideStarted(file.getParentFile(),now);status(active.optLong("price_cents")>0?"Acompanhando corrida 99 de "+money(active.optLong("price_cents"))+"; aguardando avaliação":"Acompanhando corrida 99 sem valor da oferta; aguardando avaliação");save();}else{active.put("trip_seen_at",now);if(changed||now-active.optLong("trip_saved_at")>60000){active.put("trip_saved_at",now);save();Online.rideStarted(file.getParentFile(),now);/* 5.29: em viagem e turno desligado: liga */}}}
 }}
 /** 5.111 (Eric, 05/12 08:07: "não faz sentido ele negociar e no final me perguntar quanto a corrida deu"): avaliação da 99 sem a corrida
  *  acompanhada nunca mais pergunta. Usa o que o próprio app fez nos 90 min antes (e depois do recibo anterior), o mais recente:
  *  valor pedido na negociação (o passageiro aceitou, senão não teria corrida) ou oferta aceita; sem isso, a última oferta vista.
  *  Pura (testável). Devolve a corrida (price_cents, km, guess, estimated) ou null. */
 public static final long GUESS_MS=90*60000L;
 public static JSONObject guessRide(JSONArray negs,List<OfferLog99.Entry> log,JSONObject candidate,long notBefore,long now){try{long from=Math.max(notBefore,now-GUESS_MS);JSONObject best=null;long bestAt=-1;
  if(negs!=null)for(int i=0;i<negs.length();i++){JSONObject n=negs.optJSONObject(i);if(n==null)continue;long at=n.optLong("at");if(at<from||at>now||at<=bestAt||n.optLong("asked")<=0||"recusada".equals(n.optString("result")))continue;
   double km=n.optDouble("km",0),pk=n.optDouble("pickup",0);best=new JSONObject().put("id","99-"+UUID.randomUUID()).put("first_seen",at).put("price_cents",n.optLong("asked")).put("offer_cents",n.optLong("offer")).put("negotiated",true).put("neg_id",n.optString("id")).put("guess","valor que o app pediu ("+money(n.optLong("asked"))+" na oferta de "+money(n.optLong("offer"))+")");if(km>0)best.put("pickup_km",pk).put("trip_km",Math.max(0,km-pk)).put("total_km",km);bestAt=at;}
  if(log!=null)for(OfferLog99.Entry e:log){if(!OfferLog99.ACEITOU.equals(e.out)||e.at<from||e.at>now||e.at<=bestAt||e.offer<=0)continue;best=new JSONObject().put("id","99-"+UUID.randomUUID()).put("first_seen",e.at).put("price_cents",e.offer).put("guess","oferta aceita pelo app ("+money(e.offer)+")");if(e.km>0)best.put("pickup_km",e.pickup).put("trip_km",Math.max(0,e.km-e.pickup)).put("total_km",e.km);bestAt=e.at;}
  if(best==null&&candidate!=null&&candidate.optLong("price_cents")>0&&candidate.optLong("seen")>=from&&candidate.optLong("seen")<=now){best=new JSONObject(candidate.toString());best.remove("key");best.put("guess","última oferta vista ("+money(candidate.optLong("price_cents"))+")");}
  if(best!=null)best.put("estimated",true);return best;}catch(Throwable t){return null;}}
 /** Grava um recibo confirmado ou reconhece que é a mesma tela ainda aberta. Chamado com o monitor da classe. */
 /** 5.92 (Eric, 03/12): recibo da 99 sem a corrida acompanhada (não viu a tela de viagem) ficava sem km. Pega busca + viagem da última oferta
  *  que o app aceitou ou negociou nos 50 min antes do recibo (e depois do recibo anterior). Devolve {busca, total} ou null. */
 public static double[] kmFromLog(File dir,long finishedAt,long notBefore){try{OfferLog99.Entry best=null;for(OfferLog99.Entry e:OfferLog99.read(dir,Math.max(notBefore,finishedAt-50*60000L),finishedAt+1)){if(!OfferLog99.ACEITOU.equals(e.out)||e.km<=0)continue; /* só aceite de verdade: "negociou" não quer dizer que o passageiro aceitou */if(best==null||e.at>best.at)best=e;}return best==null?null:new double[]{best.pickup,best.km};}catch(Throwable t){return null;}}
 private void receipt(long value,long now,JSONObject active,String reason){
  if(active!=null){JSONObject ng=negById(active.optString("neg_id",null));if(ng!=null)ng.put("paid_cents",value).put("paid_at",now);}
  JSONObject last=data.optJSONObject("last_receipt");
  if(last!=null&&!data.optBoolean("trip_since_receipt")&&now-last.optLong("seen")<=180000){
   // Mesma tela de recibo ainda aberta (ou reaberta em seguida): não conta de novo.
   last.put("seen",now);
   if(last.optLong("cents")!=value){JSONArray a=data.getJSONArray("offers");for(int i=a.length()-1;i>=0;i--)if(last.optString("id").equals(a.getJSONObject(i).optString("id"))){a.getJSONObject(i).put("paid_cents",value).put("value_updated_at",now);if(a.getJSONObject(i).has("total_km"))a.getJSONObject(i).put("actual_rate_cents",value/a.getJSONObject(i).optDouble("total_km"));break;}log("recibo da mesma tela atualizado de "+money(last.optLong("cents"))+" para "+money(value));last.put("cents",value);}
   data.remove("pending_value");data.remove("pending_rating");save();return;
  }
  JSONObject row=active==null?new JSONObject().put("id","99-"+UUID.randomUUID()).put("first_seen",now):new JSONObject(active.toString());
  row.put("platform","99").put("state","concluída").put("finished_at",now).put("completed_at",now).put("paid_cents",value).put("reason",reason).put("source","accessibility");
  if(active==null)row.put("manual_or_unseen_start",true);
  if(!row.has("total_km")){JSONObject la=data.optJSONObject("last_active");long lat=la==null?0:Math.max(la.optLong("confirmed_at"),la.optLong("trip_seen_at"));if(la!=null&&la.optDouble("total_km",0)>0&&now-lat<=60*60000L&&(last==null||lat>last.optLong("at"))){row.put("pickup_km",la.optDouble("pickup_km",0)).put("trip_km",la.optDouble("trip_km",0)).put("total_km",la.optDouble("total_km")).put("km_from","corrida acompanhada (tela de viagem)");}}
  if(!row.has("total_km")){double[] k=kmFromLog(file.getParentFile(),now,last==null?0:last.optLong("at"));if(k!=null&&k[1]>0){row.put("pickup_km",k[0]).put("trip_km",Math.max(0,k[1]-k[0])).put("total_km",k[1]).put("km_from","oferta aceita/negociada na 99");}} /* 5.92 */
  if(!row.has("total_km")){try{JSONObject g=guessRide(data.optJSONArray("negs"),OfferLog99.read(file.getParentFile(),Math.max(last==null?0:last.optLong("at"),now-GUESS_MS),now+1),null,last==null?0:last.optLong("at"),now);if(g!=null&&g.optDouble("total_km",0)>0){row.put("pickup_km",g.optDouble("pickup_km",0)).put("trip_km",g.optDouble("trip_km",0)).put("total_km",g.optDouble("total_km")).put("km_from",g.optString("guess"));if(g.has("neg_id")&&!row.has("neg_id")){row.put("neg_id",g.optString("neg_id"));JSONObject ng=negById(g.optString("neg_id"));if(ng!=null)ng.put("result","aceita").put("paid_cents",value).put("paid_at",now);}}}catch(Throwable ignored){}} /* 5.111: km da negociação */
  if(!row.has("total_km"))row.put("distance_status","Km não identificado");else row.put("actual_rate_cents",value/row.optDouble("total_km"));
  data.getJSONArray("offers").put(row);data.remove("active");data.remove("candidate");data.remove("pending_value");data.remove("pending_rating");
  data.put("last_receipt",new JSONObject().put("id",row.optString("id")).put("cents",value).put("at",now).put("seen",now)).put("trip_since_receipt",false).put("receipt_latched",false);
  status(row.has("total_km")?"Corrida 99 salva com busca + viagem":"Ganho 99 salvo; km não identificado");
  log("RECIBO contabilizado: "+money(value)+(active==null?" (início não visto)":"")+" • "+reason);
  save();
 }
 /** 4.57: valor digitado pelo motorista no aviso "Quanto ganhou?" depois de uma avaliação 99 sem valor. */
 /** 4.84: valor que o app pediu na negociação de uma oferta (o passageiro pode aceitar esse valor). */
 /** 4.94: registro de todas as negociações (oferta, km, pedido, se o passageiro aceitou e quanto pagou). */
 public void noteNeg(long offerCents,long askedCents,double pickupKm,double km,String how,long now){synchronized(Receipt99.class){reload();JSONArray a=data.optJSONArray("negs");if(a==null)a=new JSONArray();a.put(new JSONObject().put("id","n"+now).put("at",now).put("offer",offerCents).put("asked",askedCents).put("pickup",pickupKm).put("km",km).put("how",how).put("result","aguardando"));while(a.length()>400)a.remove(0);data.put("negs",a);JSONArray b=data.optJSONArray("asks");if(b==null)b=new JSONArray();b.put(new JSONObject().put("offer",offerCents).put("asked",askedCents).put("at",now));while(b.length()>12)b.remove(0);data.put("asks",b);save();}}
 public static JSONArray negs(File dir){try{return new Receipt99(dir).snapshot().optJSONArray("negs");}catch(Throwable t){return null;}}
 private JSONObject negFor(long offerCents,long now){JSONArray a=data.optJSONArray("negs");if(a==null)return null;for(int i=a.length()-1;i>=0;i--){JSONObject o=a.optJSONObject(i);if(o!=null&&Math.abs(o.optLong("offer")-offerCents)<=1&&now-o.optLong("at")>=0&&now-o.optLong("at")<=900000)return o;}return null;}
 private JSONObject negById(String id){JSONArray a=data.optJSONArray("negs");if(a==null||id==null)return null;for(int i=a.length()-1;i>=0;i--){JSONObject o=a.optJSONObject(i);if(o!=null&&id.equals(o.optString("id")))return o;}return null;}
 public void noteAsk(long offerCents,long askedCents,long now){synchronized(Receipt99.class){reload();JSONArray a=data.optJSONArray("asks");if(a==null)a=new JSONArray();a.put(new JSONObject().put("offer",offerCents).put("asked",askedCents).put("at",now));while(a.length()>12)a.remove(0);data.put("asks",a);save();}}
 /** Pedido recente (até 15 min) para uma oferta deste valor; -1 se não houver. */
 private long askFor(long offerCents,long now){JSONArray a=data.optJSONArray("asks");if(a==null||offerCents<=0)return -1;for(int i=a.length()-1;i>=0;i--){JSONObject o=a.optJSONObject(i);if(o!=null&&Math.abs(o.optLong("offer")-offerCents)<=1&&now-o.optLong("at")>=0&&now-o.optLong("at")<=900000)return o.optLong("asked");}return -1;}
 public String manualValue(long cents,long now){synchronized(Receipt99.class){reload();if(cents<=0)throw new IllegalArgumentException("Valor inválido");JSONObject active=data.optJSONObject("active");data.remove("last_receipt");receipt(cents,now,active,"Valor digitado pelo motorista");JSONObject last=data.optJSONObject("last_receipt");return last==null?"":last.optString("id");}}
 public void correct(String id,long paid){synchronized(Receipt99.class){reload();if(paid<0)throw new IllegalArgumentException("Valor inválido");JSONArray a=data.getJSONArray("offers");for(int i=0;i<a.length();i++)if(id.equals(a.getJSONObject(i).optString("id"))){a.getJSONObject(i).put("paid_cents",paid);save();return;}throw new IllegalArgumentException("Corrida não encontrada");}}
 public static JSONObject merge(File dir,JSONObject rota){JSONObject out=new JSONObject(rota.toString());JSONArray a=out.getJSONArray("offers"),b=completedSnapshot(dir).getJSONArray("offers");for(int i=0;i<b.length();i++)a.put(b.getJSONObject(i));return out;}
 /** Set today's total without closing the day or inventing odometer readings. */
 public void dailyTotal(String day,long value,long now){synchronized(Receipt99.class){Rota77Finance.time(day);if(value<0)throw new IllegalArgumentException("Valor inválido");reload();JSONObject totals=data.optJSONObject("daily_totals");if(totals==null){totals=new JSONObject();data.put("daily_totals",totals);}totals.put(day,new JSONObject().put("cents",value).put("saved_at",now));save();}}
 public void earningsScreen(List<String> lines,String period,long now){synchronized(Receipt99.class){reload();JSONObject screen=Screen99.parse(lines,period,now);if(screen==null)return;String day=screen.optString("day");data.put("last_earnings_screen",screen);if("month".equals(period)||"week".equals(period)){data.remove("pending_earnings");data.put("status","Painel 99 do período lido; abra Diários para sincronizar o dia.");save();return;}if(day.isEmpty()){data.put("pending_earnings",screen).put("status","Painel 99 lido; confirme a data em Ganhos");save();return;}JSONObject totals=data.optJSONObject("daily_totals"),old=totals==null?null:totals.optJSONObject(day);if(old!=null&&old.optLong("cents")==screen.optLong("cents")){data.remove("pending_earnings");return;}if(old!=null&&old.optLong("cents")>screen.optLong("cents")){data.put("pending_earnings",screen).put("status","Total 99 menor que o salvo; confira em Ganhos");save();return;}dailyTotal(day,screen.optLong("cents"),now);reload();totals=data.getJSONObject("daily_totals");totals.getJSONObject(day).put("source","earnings_screen");if(screen.has("rides"))totals.getJSONObject(day).put("rides",screen.optInt("rides"));data.remove("pending_earnings");data.put("status","Total diário 99 sincronizado: "+day);save();}}
 public void confirmScreen(String day,JSONObject screen,long now){synchronized(Receipt99.class){dailyTotal(day,screen.getLong("cents"),now);reload();if(screen.has("rides"))data.getJSONObject("daily_totals").getJSONObject(day).put("rides",screen.optInt("rides"));data.remove("pending_earnings");save();}}
 public void importPrint13(){synchronized(Receipt99.class){reload();if(data.optBoolean("import_print_20261113"))return;long at=Rota77Finance.time("2026-11-13")+20*60000L;JSONObject totals=data.optJSONObject("daily_totals"),old=totals==null?null:totals.optJSONObject("2026-11-13");if(old==null||old.optLong("saved_at")<at&&old.optLong("cents")<=14988){dailyTotal("2026-11-13",14988,at);reload();data.getJSONObject("daily_totals").getJSONObject("2026-11-13").put("rides",16).put("reported_rate_cents",170).put("source","print 13/11 às 12:20");}data.put("import_print_20261113",true);save();}}
 /** 5.156 (Eric, 08/12 22:52: "tem que salvar automático o que a gente faz no Uber"): soma uma corrida do Uber no total do dia (uma vez por corrida). */
 public boolean addUber(String day,String key,long cents,double km,long now){synchronized(Receipt99.class){try{if(cents<=0)return false;reload();JSONObject rides=data.optJSONObject("uber_rides");if(rides==null){rides=new JSONObject();data.put("uber_rides",rides);}if(rides.has(key))return false;JSONObject totals=data.optJSONObject("uber_totals");if(totals==null){totals=new JSONObject();data.put("uber_totals",totals);}JSONObject t=totals.optJSONObject(day);long before=t==null?0:t.optLong("cents");totals.put(day,new JSONObject().put("cents",before+cents).put("saved_at",now).put("auto",true));rides.put(key,new JSONObject().put("day",day).put("cents",cents).put("km",km).put("at",now));save();return true;}catch(Exception e){return false;}}}
 public void uberTotal(String day,long value,long now){synchronized(Receipt99.class){Rota77Finance.time(day);if(value<0)throw new IllegalArgumentException("Valor inválido");reload();JSONObject totals=data.optJSONObject("uber_totals");if(totals==null){totals=new JSONObject();data.put("uber_totals",totals);}totals.put(day,new JSONObject().put("cents",value).put("saved_at",now));save();}}
 public static JSONObject supplement(File dir,String day,JSONObject entry,JSONObject summary){JSONObject journal=completedSnapshot(dir);JSONArray a=journal.getJSONArray("offers");JSONObject totals=journal.optJSONObject("daily_totals"),manual=totals==null?null:totals.optJSONObject(day);long cutoff=entry.optLong("saved_at"),base=summary.optLong("other99_cents");boolean override=manual!=null&&manual.optLong("saved_at")>cutoff;if(override){cutoff=manual.optLong("saved_at");base=manual.optLong("cents");}long extra=0;for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);long at=o.optLong("finished_at");if(day.equals(Rota77Ledger.day(at))&&at>cutoff)extra+=o.optLong("paid_cents");}long delta=base+extra-summary.optLong("other99_cents");summary.put("auto99_cents",extra).put("other99_cents",base+extra).put("reported99_rides",manual!=null&&manual.optLong("saved_at")>=entry.optLong("saved_at")?manual.optInt("rides"):0);for(String k:new String[]{"income_cents","balance_cents","after_fuel_cents"})summary.put(k,summary.optLong(k)+delta);JSONObject uber=journal.optJSONObject("uber_totals");JSONObject u=uber==null?null:uber.optJSONObject(day);long uberValue=u==null?0:u.optLong("cents");summary.put("uber_cents",uberValue);if(uberValue>0){summary.put("other_income_cents",summary.optLong("other_income_cents")+uberValue);for(String k:new String[]{"income_cents","balance_cents","after_fuel_cents"})summary.put(k,summary.optLong(k)+uberValue);}if(extra>0||override)summary.put("saved",false);return summary;}
}
