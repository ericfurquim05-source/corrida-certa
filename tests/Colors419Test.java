import br.com.corridacerta.*;import br.com.corridacerta.core.*;import java.util.*;import org.json.*;
public class Colors419Test{
 static int n;static void ok(boolean b,String m){n++;if(!b)throw new AssertionError(m);}
 public static void main(String[] args)throws Exception{
 double[] rates={0,1.49,1.50,1.504,1.51,1.60,1.80,1.804,1.81,1.90,2.00,2.50};int[] bands={0,0,0,0,1,1,1,1,2,2,2,2};
 for(int i=0;i<rates.length;i++)ok(FareColors.band(rates[i],false)==bands[i],"band "+rates[i]);
 ok(FareColors.band(3,true)==-1,"partial gray");ok(FareColors.band(Double.NaN,false)==-1,"missing gray");ok(FareColors.band(Double.POSITIVE_INFINITY,false)==-1,"infinite gray");ok(FareColors.band(1.81-0.00000000001,false)==2,"float tolerance");ok(FareColors.label(2).equals("ACEITA")&&FareColors.label(1).equals("ANALISA")&&FareColors.label(0).equals("RECUSA"),"three simple verdicts");ok(FareColors.spoken(2).equals("Aceita")&&FareColors.spoken(0).equals("Recusa")&&FareColors.spoken(-1).isEmpty(),"spoken verdict, silent when incomplete");
 List<String> offer=Arrays.asList("Negocia Dinheiro","R$7,96","R$1,84/km","3 min (265 m) Rua Osvaldo Cruz","8 min (4,1 km) UPA","Aceitar por R$7,96","R$8,36","R$8,60","R$8,76");
 Offer o=TagOffer99.parse(offer);ok(o!=null&&Math.abs(o.price-7.96)<.00001,"base fare not negotiation choices");ok(Math.abs(o.totalKm()-4.365)<.00001,"pickup + trip");ok(!o.partial&&o.cash,"complete cash");ok(Math.abs(TagOffer99.hourly(o)-7.96*60/11)<.00001,"hour includes pickup");ok(FareColors.band(o)==2,"1.82 green");List<String> tags=OfferTags.labels(o);ok(tags.contains("DINHEIRO")&&tags.size()==3,"visible pickup trip payment labels");
 o=TagOffer99.parse(Arrays.asList("Aceitar corrida","R$10,20","Embarque (2,48 km)","Destino (2,95 km)"));ok(o!=null&&Math.abs(FareColors.rate(o)-10.2/5.43)<.00001,"no trip-only inflated rate");ok(Double.isNaN(TagOffer99.hourly(o)),"no made-up hourly estimate");
 o=TagOffer99.parse(Arrays.asList("Aceitar por R$10,00","(5 km)","(0,01 km)"));ok(FareColors.band(o)==2,"2.00 green");
 o=TagOffer99.parse(Arrays.asList("Aceitar por R$10,00","(1 km)","(4 km)","1 parada","Novo usuário"));ok(FareColors.band(o)==2,"2 exactly green");ok(OfferTags.labels(o).contains("COM PARADA")&&OfferTags.labels(o).contains("NOVO PASSAGEIRO"),"stop and passenger flags");
 o=TagOffer99.parse(Arrays.asList("Aceitar por R$10,00","Destino (4 km)"));ok(o.partial&&FareColors.band(o)==-1&&OfferTags.labels(o).contains("LEITURA INCOMPLETA"),"partial tag and gray");
 ok(TagOffer99.parse(Arrays.asList("Seus ganhos","Aceitar por R$10,00","(1 km)","(4 km)"))==null,"earnings screen not offer");ok(TagOffer99.parse(Arrays.asList("Confirmar oferta","Aceitar por R$10,00","(1 km)","(4 km)"))==null,"negotiation modal hidden");ok(TagOffer99.parse(Arrays.asList("Seus ganhos R$149,88","16 Solicitações"))==null,"no phantom offer on dashboard");
 JSONObject row=new JSONObject().put("paid_cents",1000).put("total_km",5.0);row.put("total_km",1000/190.0);ok(DashboardData.color(row)==FareColors.color(2),"same green in history");row.put("total_km",1000/180.0);ok(DashboardData.color(row)==0xffa36900,"readable yellow history");
ok(TagOffer99.parse(Arrays.asList("99 • BOA TARIFA","R$7,96 • R$1,82/km","Aceitar corrida","R$10,20","(2,48 km)","(2,95 km)")).price==10.20,"OCR ignores own combined price/rate line");
 System.out.println(n+" fare colors and visible tag checks passed");
 }
}
