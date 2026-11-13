package br.com.corridacerta;
import java.util.*;import java.util.regex.*;import br.com.corridacerta.core.Offer;
/** Pure parsing for visual analysis only. No clicking, acceptance or finance writes. */
public final class TagOffer99 {
 private static final String VALUE="([0-9]+(?:\\.[0-9]{3})*,[0-9]{2})(?![0-9])";
 private static double money(String s){return Double.parseDouble(s.replace(".","").replace(',','.'));}
 public static Offer parse(List<String> lines){String text=Receipt99.normalized(String.join(" ",lines));if(text.contains("seus ganhos")||text.contains("confirmar oferta")||text.contains("aguardando passageiro")||text.contains("passageiro confirmando"))return null;Matcher accept=Pattern.compile("aceitar (?:por\\s*r\\$\\s*"+VALUE+"|corrida)").matcher(text);if(!accept.find())return null;double fare;if(accept.group(1)!=null)fare=money(accept.group(1));else{fare=Double.NaN;for(String line:lines){Matcher m=Pattern.compile("^r\\$\\s*"+VALUE+"$").matcher(Receipt99.normalized(line));if(m.find()){fare=money(m.group(1));break;}}}if(!Double.isFinite(fare)||fare<=0)return null;
  Offer o=new Offer();o.platform="99";o.price=fare;double[] d=Receipt99.distances(text);o.partial=d==null;o.pickupKm=d==null?Double.NaN:d[0];o.tripKm=d==null?Double.NaN:d[1];o.pickupMin=o.tripMin=Double.NaN;o.rating=Double.NaN;
  Matcher time=Pattern.compile("([0-9]+)\\s*min(?:utos)?\\s*\\(\\s*[0-9]+(?:[.,][0-9]+)?\\s*(?:km|m)\\s*\\)").matcher(text);ArrayList<Double> mins=new ArrayList<>();while(time.find())mins.add(Double.parseDouble(time.group(1)));if(mins.size()==2){o.pickupMin=mins.get(0);o.tripMin=mins.get(1);}
  o.cash=text.contains("dinheiro");o.hasStop=Pattern.compile("\\bparadas?\\b").matcher(text).find();o.newPassenger=text.contains("novo passageiro")||text.contains("novo usuario");o.exclusive=text.contains("exclusiv");o.longTrip=text.contains("viagem longa");return o;
 }
 public static double hourly(Offer o){double min=o.pickupMin+o.tripMin;return !o.partial&&Double.isFinite(min)&&min>0?o.price*60/min:Double.NaN;}
}
