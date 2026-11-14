package br.com.corridacerta;
import java.util.*;import java.util.regex.*;import br.com.corridacerta.core.Offer;
/** Pure parsing for visual analysis only. No clicking, acceptance or finance writes. */
public final class TagOffer99 {
 private static final String VALUE="([0-9]+(?:\\.[0-9]{3})*,[0-9]{2})(?![0-9])";
 private static double money(String s){return Double.parseDouble(s.replace(".","").replace(',','.'));}
 /**
  * 4.26: lista "Solicitações" da 99 (print de 14/11): várias ofertas na mesma tela, cada uma com uma linha só de valor
  * ("R$10,48") seguida de dois trechos "(9 min 3 km)" / "(11 min 6,7 km)". Os botões de negociação (R$11,00...) vêm
  * depois dos trechos e por isso nunca são o valor da oferta. Só entra oferta com valor e os dois trechos lidos.
  */
 public static List<Offer> parseAll(List<String> lines){ArrayList<Offer> out=new ArrayList<>();if(lines==null)return out;
  Pattern priceLine=Pattern.compile("^\\s*r[$s]\\s?"+VALUE+"\\s*$"),leg=Pattern.compile("(?:([0-9]{1,3})\\s*min(?:utos?)?\\s*)?[(\\[{]\\s*(?:([0-9]{1,3})\\s*min(?:utos?)?\\s*)?([0-9]{1,3}(?:[.,][0-9]{1,2})?)\\s*(km|m)\\s*[)\\]}]");
  double price=Double.NaN;ArrayList<double[]> legs=new ArrayList<>();StringBuilder block=new StringBuilder();
  for(String rawLine:lines){String line=Receipt99.normalized(rawLine);Matcher p=priceLine.matcher(line);
   if(p.find()){if(legs.isEmpty()){price=money(p.group(1));block.setLength(0);}continue;} // depois do 1º trecho, linha de valor é botão de negociação
   block.append(' ').append(line);Matcher m=leg.matcher(line);
   while(m.find()){double km=Double.parseDouble(m.group(3).replace(',','.'));if(m.group(4).equals("m"))km/=1000;String min=m.group(2)!=null?m.group(2):m.group(1);legs.add(new double[]{km,min==null?Double.NaN:Double.parseDouble(min)});
    if(legs.size()==2){if(Double.isFinite(price)&&price>0&&legs.get(1)[0]>0){Offer o=new Offer();o.platform="99";o.price=price;o.partial=false;o.pickupKm=legs.get(0)[0];o.tripKm=legs.get(1)[0];o.pickupMin=legs.get(0)[1];o.tripMin=legs.get(1)[1];o.rating=Double.NaN;String t=block.toString();o.cash=t.contains("dinheiro");o.hasStop=Pattern.compile("\\bparadas?\\b").matcher(t).find();o.newPassenger=t.contains("novo passageiro")||t.contains("novo usuario");o.exclusive=t.contains("exclusiv");o.longTrip=t.contains("viagem longa");out.add(o);}
     legs.clear();price=Double.NaN;block.setLength(0);}}}
  return out;}
 /** Melhor oferta da lista pelo R$/km (busca + viagem). */
 public static Offer best(List<Offer> all){Offer b=null;for(Offer o:all)if(b==null||FareColors.rate(o)>FareColors.rate(b))b=o;return b;}
 public static Offer parse(List<String> lines){String text=Receipt99.normalized(String.join(" ",lines));if(text.contains("seus ganhos")||text.contains("confirmar oferta")||text.contains("aguardando passageiro")||text.contains("passageiro confirmando"))return null;Matcher accept=Pattern.compile("aceitar (?:por\\s*r\\$\\s*"+VALUE+"|corrida)").matcher(text);if(!accept.find())return null;double fare;if(accept.group(1)!=null)fare=money(accept.group(1));else{fare=Double.NaN;for(String line:lines){Matcher m=Pattern.compile("^r\\$\\s*"+VALUE+"$").matcher(Receipt99.normalized(line));if(m.find()){fare=money(m.group(1));break;}}}if(!Double.isFinite(fare)||fare<=0)return null;
  Offer o=new Offer();o.platform="99";o.price=fare;double[] d=Receipt99.distances(text);o.partial=d==null;o.pickupKm=d==null?Double.NaN:d[0];o.tripKm=d==null?Double.NaN:d[1];o.pickupMin=o.tripMin=Double.NaN;o.rating=Double.NaN;
  Matcher time=Pattern.compile("([0-9]+)\\s*min(?:utos)?\\s*\\(\\s*[0-9]+(?:[.,][0-9]+)?\\s*(?:km|m)\\s*\\)").matcher(text);ArrayList<Double> mins=new ArrayList<>();while(time.find())mins.add(Double.parseDouble(time.group(1)));if(mins.size()==2){o.pickupMin=mins.get(0);o.tripMin=mins.get(1);}
  if(o.partial){List<Offer> all=parseAll(lines);if(all.size()==1&&Math.abs(all.get(0).price-fare)<0.005)return all.get(0);}
  o.cash=text.contains("dinheiro");o.hasStop=Pattern.compile("\\bparadas?\\b").matcher(text).find();o.newPassenger=text.contains("novo passageiro")||text.contains("novo usuario");o.exclusive=text.contains("exclusiv");o.longTrip=text.contains("viagem longa");return o;
 }
 public static double hourly(Offer o){double min=o.pickupMin+o.tripMin;return !o.partial&&Double.isFinite(min)&&min>0?o.price*60/min:Double.NaN;}
}
