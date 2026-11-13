package br.com.corridacerta;
import java.math.*;import java.util.*;import java.util.regex.*;
public final class Negocia99Policy {
 public static final Pattern LEGS=Pattern.compile("(?i)\\b\\d{1,3}\\s*min\\s*\\(\\s*(\\d{1,3}(?:[.,]\\d{1,3})?)\\s*(km|m)\\s*\\)");
 public static BigDecimal distance(String raw){Matcher m=LEGS.matcher(raw);BigDecimal total=BigDecimal.ZERO;int count=0;while(m.find()){BigDecimal km=new BigDecimal(m.group(1).replace(',','.'));if(m.group(2).equalsIgnoreCase("m"))km=km.movePointLeft(3);if(km.signum()<0)return null;total=total.add(km);count++;}return count==2 && total.signum()>0?total:null;}
 public static long target(BigDecimal km){if(km==null || km.signum()<=0)return -1;return Math.max(1000,km.multiply(new BigDecimal("190")).setScale(0,RoundingMode.CEILING).longValueExact());}
 public static long amount(String raw){try{return new BigDecimal(raw.replace("R$","").trim().replace(',','.')).movePointRight(2).longValueExact();}catch(Exception e){return -1;}}
 public static String input(long cents){return BigDecimal.valueOf(cents,2).toPlainString().replace('.',',');}
 public static int flag(double rate,boolean partial,int current){if(partial || !Double.isFinite(rate))return -1;return rate<=1.80+1e-9 && current==2?1:current;}
 public static boolean green(double rate,boolean partial){return !partial && Double.isFinite(rate) && rate>1.80+1e-9;}
}
