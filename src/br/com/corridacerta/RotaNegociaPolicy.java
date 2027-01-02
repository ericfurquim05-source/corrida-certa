package br.com.corridacerta;
import java.math.*;import java.util.regex.*;
public final class RotaNegociaPolicy {
 private static final Pattern LEG=Pattern.compile("\\(\\s*(\\d{1,3}(?:[.,]\\d{1,3})?)\\s*(km|m)\\s*\\)",Pattern.CASE_INSENSITIVE);
 /** 5.235: R$/km da negociação; na régua única, área especial não pede menos que a régua. */
 static long wantRate(boolean special,long fare){return special?(Negocia99.reguaOn?Math.max(220,wantFor(fare)):220):wantFor(fare);}
 /** 5.242 (Eric, 26/12 17:03: "tocou uma de R$32 a 2,32 e o Rota não aceitou sozinho"): quando o texto da tela vinha sem as distâncias ou sem o botão, a negociação travava tudo e o
  *  app nem chegava a ler a oferta pela imagem. Agora só trava se tem botão de aceitar e nenhum R$/km para conferir; no resto a leitura e a régua seguem. Pura. */
 public static boolean trava(int accepts,boolean temRate){return accepts>1||(accepts==1&&!temRate);}
 public static BigDecimal distance(String raw){Matcher m=LEG.matcher(raw);BigDecimal sum=BigDecimal.ZERO;int n=0;while(m.find()){BigDecimal v=new BigDecimal(m.group(1).replace(',','.'));if(m.group(2).equalsIgnoreCase("m"))v=v.movePointLeft(3);sum=sum.add(v);n++;}return n==2 && sum.signum()>0?sum:null;}
 /** 4.40: R$/km do aceite automático (centavos). Abaixo dele o app negocia pedindo 10 centavos a mais. Padrão 1,80. */
 public static volatile long acceptRateCents=200; // 5.15: começa em R$2,00 (antes 1,80 até abrir o app: a proposta podia sair a R$1,90/km)
 /** 4.69: o motorista só quer aceite automático no Rota 77 a partir de R$2,00/km (no Rota o passageiro não paga taxa). */
 public static final long ROTA_FLOOR_CENTS=120; // 5.61: o Eric aceita Rota a partir de ~R$1,60–1,65/km (antes travado em R$2,00)
 /** 5.39: modo pagar o carro também no Rota 77: R$/km de aceite do momento (pagando o carro ou carro pago); 0 = desligado. */
 public static volatile long carRateCents=0;
 /** 5.75 (Eric, 01/12 13:32): fora do pico, corrida curta (abaixo de R$16) só a partir de R$1,85/km; R$16 ou mais aceita a partir do R$/km normal (R$1,55). */
 /** 5.81 (Eric, 01/12 20:45): no Rota negocia TODA corrida que tiver Negocia mirando esse R$/km (fora do pico R$2,00, no pico o do pico); o passageiro paga exatamente o que a gente pede. */
 public static volatile long negTargetCents=0;
 public static volatile boolean shortRuleOn=false; public static volatile long shortFareCents=1500,shortRateCents=200,minFareCents=0; // 5.76 (Eric, 13:33): R$1,50/km só a partir de R$15; abaixo de R$15, R$2,00/km
 static long wantFor(long fare){return Math.max(acceptFor(fare),negTargetCents);}
 static long acceptFor(long fare){long a=acceptNow();if(!Negocia99.reguaOn&&fare>=0&&fare<Negocia99.CURTA_FARE_CENTS)a=Math.max(a,Negocia99.CURTA_RATE_CENTS);/* 5.131: corridinha até R$10 só a R$2,70/km */return shortRuleOn&&fare>=0&&fare<shortFareCents?Math.max(a,shortRateCents):a;}
 static long acceptNow(){long own=Math.max(acceptRateCents,ROTA_FLOOR_CENTS);own=Math.max(own,longeCents);return carRateCents>0?Math.max(carRateCents,own):own;}
 /** 5.100: piso do destino longe da oferta atual (0 = não se aplica). */
 public static volatile long longeCents=0;
 public static void floor(android.content.Context c){try{android.content.SharedPreferences p=Store.prefs(c);if(p.getInt("rotaFloorVersion",0)<1||p.getLong("rota77RateMinCents",0)<ROTA_FLOOR_CENTS)p.edit().putInt("rotaFloorVersion",1).putLong("rota77RateMinCents",Math.max(ROTA_FLOOR_CENTS,p.getLong("rota77RateMinCents",0))).apply();if(acceptRateCents<ROTA_FLOOR_CENTS)acceptRateCents=ROTA_FLOOR_CENTS;if(p.getInt("rotaMinVersion",0)<1){if(p.getLong("rota77MinFareCents",0)<1000)p.edit().putLong("rota77MinFareCents",1000).apply();p.edit().putInt("rotaMinVersion",1).apply();}}catch(Throwable ignored){} /* 5.15: corrida mínima do Rota 77 em R$10 (uma vez; depois você muda à vontade) */}
 /** 4.45: menor R$/km que a negociação pede (Meu carro e meta; padrão R$1,70 quando o carro foi cadastrado). */
 public static volatile long negotiateMinCents=0;
 /** 5.15: a proposta do Rota 77 nunca pede menos de R$2,10/km (no Rota não tem taxa: o que você pede é o que recebe). */
 public static final long ROTA_ASK_FLOOR_CENTS=210;
 public static long askRate(boolean special,long configuredRate){return Math.max(Math.max(Math.max(special?221:acceptNow()+10,negotiateMinCents),configuredRate),ROTA_ASK_FLOOR_CENTS);}
 public static void load(android.content.Context c){android.content.SharedPreferences p=Store.prefs(c);negotiateMinCents=p.getLong("rota77NegociaMinCents",p.getBoolean("car_set",false)?170:0);maxRaisePct=p.getInt("rota77_max_raise",25);}
 /** 5.67 (Eric, 01/12 06:50): a proposta do Rota sobe no máximo esse % em cima da oferta (igual à 99), sem passar do R$/km de aceite do momento. */
 public static volatile int maxRaisePct=25;
 public static long target(BigDecimal km,boolean special,long configuredFare,long configuredRate){return target(km,special,configuredFare,configuredRate,lastFare);}
 public static long target(BigDecimal km,boolean special,long configuredFare,long configuredRate,long fare){if(km==null)return -1;long lo=km.multiply(BigDecimal.valueOf(wantRate(special,fare))).setScale(0,java.math.RoundingMode.CEILING).longValue();lo=(lo+9)/10*10;if(fare>0&&maxRaisePct>0)lo=Math.min(lo,Math.max(fare+10,(fare*(100+maxRaisePct)/100)/10*10));return Math.max(Math.max(1000,configuredFare),lo);}
 /** 5.62 (Eric, 30/11): no Rota o passageiro paga exatamente o que o motorista pede, e o app paga melhor que a 99: não baixar o preço.
  *  Aceita a partir de R$1,80/km. Oferta de R$1,50 a 1,79/km: propõe chegar a R$1,80/km. Abaixo de R$1,50/km: nem propõe (quase ninguém aceita). */
 static volatile long lastFare=-1;
 public static final long NEGOTIATE_FROM_CENTS=110 /* 5.82: só recusa abaixo de R$1,10/km; acima sempre tenta negociar */;
    /** 5.119: a partir de quanto vale negociar agora (pico: R$1,70/km; fora: R$1,10/km). */
    /** 5.217 (17/12 06:35–07:10: R$17,36 a R$1,87, R$16,40 a R$1,67 e R$13,96 a R$1,54 levaram "abaixo de R$1,90/km (não vale negociar)" no horário de pico): na régua única não tem pico, negocia a partir de R$1,50/km. */
    public static long negotiateFromNow(){if(Negocia99.reguaOn)return Negocia99.REGUA_NEG_FROM;return Negocia99.picoOn&&Negocia99.peakNow?Math.max(NEGOTIATE_FROM_CENTS,Negocia99.picoNegFromCents):NEGOTIATE_FROM_CENTS;}
 public static boolean needs(long fare,BigDecimal km,boolean special){lastFare=fare;if(fare<0 || km==null || km.signum()<=0)return false;if(Negocia99.reguaOn&&Curta.pequena(fare))return false; /* 5.291: abaixo de R$10 aceita ou recusa, não negocia */if(Negocia99.reguaOn){double r=fare/100.0/km.doubleValue();return !Negocia99.rotaOk(fare,r,false)&&r*100>=Negocia99.REGUA_NEG_FROM-1e-6;} /* 5.235: corridinha de R$9 a R$3,00/km não paga R$3,50, mas a R$10 paga: propõe */boolean pk=Negocia99.picoOn&&Negocia99.peakNow;if(!pk&&fare>=600&&fare<minFareCents&&fare>=km.doubleValue()*250)return false; /* 5.87: curta que paga R$2,50/km+ aceita direto */long need=km.multiply(BigDecimal.valueOf(wantRate(special,fare))).longValue();if(fare>=need&&fare>=minFareCents)return false;return fare>=km.multiply(BigDecimal.valueOf(pk?Math.max(NEGOTIATE_FROM_CENTS,Negocia99.picoNegFromCents):NEGOTIATE_FROM_CENTS)).longValue();} /* 5.112 (Eric, 05/12): no pico só negocia a partir de R$1,70/km */
 public static long amount(String raw){try{return new BigDecimal(raw.replace("R$","").trim().replace(',','.')).movePointRight(2).longValueExact();}catch(Exception e){return -1;}}
 public static String input(long cents){return BigDecimal.valueOf(cents,2).toPlainString().replace('.',',');}
 public static String order(String raw){Matcher m=Pattern.compile("(?:\\bos\\s*[:#-]?\\s*|#\\s*)(\\d{6,})(?!\\d)").matcher(Rota77Policy.normalize(raw));String found="";while(m.find()){if(!found.isEmpty()&&!found.equals(m.group(1)))return "";found=m.group(1);}return found;}
}
