package br.com.corridacerta;
import java.math.*;import java.util.regex.*;
public final class RotaNegociaPolicy {
 private static final Pattern LEG=Pattern.compile("\\(\\s*(\\d{1,3}(?:[.,]\\d{1,3})?)\\s*(km|m)\\s*\\)",Pattern.CASE_INSENSITIVE);
 public static BigDecimal distance(String raw){Matcher m=LEG.matcher(raw);BigDecimal sum=BigDecimal.ZERO;int n=0;while(m.find()){BigDecimal v=new BigDecimal(m.group(1).replace(',','.'));if(m.group(2).equalsIgnoreCase("m"))v=v.movePointLeft(3);sum=sum.add(v);n++;}return n==2 && sum.signum()>0?sum:null;}
 /** 4.40: R$/km do aceite automático (centavos). Abaixo dele o app negocia pedindo 10 centavos a mais. Padrão 1,80. */
 public static volatile long acceptRateCents=200; // 5.15: começa em R$2,00 (antes 1,80 até abrir o app: a proposta podia sair a R$1,90/km)
 /** 4.69: o motorista só quer aceite automático no Rota 77 a partir de R$2,00/km (no Rota o passageiro não paga taxa). */
 public static final long ROTA_FLOOR_CENTS=120; // 5.61: o Eric aceita Rota a partir de ~R$1,60–1,65/km (antes travado em R$2,00)
 /** 5.39: modo pagar o carro também no Rota 77: R$/km de aceite do momento (pagando o carro ou carro pago); 0 = desligado. */
 public static volatile long carRateCents=0;
 static long acceptNow(){long own=Math.max(acceptRateCents,ROTA_FLOOR_CENTS);return carRateCents>0?Math.max(carRateCents,own):own;}
 public static void floor(android.content.Context c){try{android.content.SharedPreferences p=Store.prefs(c);if(p.getInt("rotaFloorVersion",0)<1||p.getLong("rota77RateMinCents",0)<ROTA_FLOOR_CENTS)p.edit().putInt("rotaFloorVersion",1).putLong("rota77RateMinCents",Math.max(ROTA_FLOOR_CENTS,p.getLong("rota77RateMinCents",0))).apply();if(acceptRateCents<ROTA_FLOOR_CENTS)acceptRateCents=ROTA_FLOOR_CENTS;if(p.getInt("rotaMinVersion",0)<1){if(p.getLong("rota77MinFareCents",0)<1000)p.edit().putLong("rota77MinFareCents",1000).apply();p.edit().putInt("rotaMinVersion",1).apply();}}catch(Throwable ignored){} /* 5.15: corrida mínima do Rota 77 em R$10 (uma vez; depois você muda à vontade) */}
 /** 4.45: menor R$/km que a negociação pede (Meu carro e meta; padrão R$1,70 quando o carro foi cadastrado). */
 public static volatile long negotiateMinCents=0;
 /** 5.15: a proposta do Rota 77 nunca pede menos de R$2,10/km (no Rota não tem taxa: o que você pede é o que recebe). */
 public static final long ROTA_ASK_FLOOR_CENTS=210;
 public static long askRate(boolean special,long configuredRate){return Math.max(Math.max(Math.max(special?221:acceptNow()+10,negotiateMinCents),configuredRate),ROTA_ASK_FLOOR_CENTS);}
 public static void load(android.content.Context c){android.content.SharedPreferences p=Store.prefs(c);negotiateMinCents=p.getLong("rota77NegociaMinCents",p.getBoolean("car_set",false)?170:0);}
 public static long target(BigDecimal km,boolean special,long configuredFare,long configuredRate){if(km==null)return -1;long lo=km.multiply(BigDecimal.valueOf(special?220:acceptNow())).setScale(0,java.math.RoundingMode.CEILING).longValue();long hi=km.multiply(BigDecimal.valueOf(special?221:ROTA_ASK_FLOOR_CENTS)).setScale(0,java.math.RoundingMode.CEILING).longValue();long ask=lastFare>0?Math.min(raiseAsk(lastFare),Math.max(hi,lo)):Math.max(lo,hi);return Math.max(Math.max(1000,configuredFare),Math.max(lo,ask));}
 /** 5.61 (Eric, 30/11): proposta = oferta + 25% (no máximo R$2,10/km), e só se com esses 25% chega no R$/km de aceitar. */
 static volatile long lastFare=-1;
 public static final int RAISE_PCT=25;
 public static long raiseAsk(long fare){return (long)Math.ceil(fare*(100+RAISE_PCT)/100.0/10.0)*10;}
 public static boolean needs(long fare,BigDecimal km,boolean special){lastFare=fare;if(fare<0 || km==null)return false;long need=km.multiply(BigDecimal.valueOf(special?220:acceptNow())).longValue();if(fare>=need)return false;return raiseAsk(fare)>=need;}
 public static long amount(String raw){try{return new BigDecimal(raw.replace("R$","").trim().replace(',','.')).movePointRight(2).longValueExact();}catch(Exception e){return -1;}}
 public static String input(long cents){return BigDecimal.valueOf(cents,2).toPlainString().replace('.',',');}
 public static String order(String raw){Matcher m=Pattern.compile("(?:\\bos\\s*[:#-]?\\s*|#\\s*)(\\d{6,})(?!\\d)").matcher(Rota77Policy.normalize(raw));String found="";while(m.find()){if(!found.isEmpty()&&!found.equals(m.group(1)))return "";found=m.group(1);}return found;}
}
