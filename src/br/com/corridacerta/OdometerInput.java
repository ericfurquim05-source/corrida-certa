package br.com.corridacerta;
/** Brazilian odometer entries; a blank end is a day still in progress. */
public final class OdometerInput {
 public static double parse(String raw){String s=raw.trim().replace(" ","");if(s.isEmpty())throw new IllegalArgumentException("Preencha o odômetro inicial.");if(s.contains(","))s=s.replace(".","").replace(',','.');else if(s.matches("[0-9]{1,3}(\\.[0-9]{3})+"))s=s.replace(".","");try{double n=Double.parseDouble(s);if(!Double.isFinite(n)||n<0||n>10000000)throw new Exception();return n;}catch(Exception e){throw new IllegalArgumentException("Informe o número que aparece no odômetro.");}}
 public static double end(String raw,double start){if(raw.trim().isEmpty())return Double.NaN;double n=parse(raw);if(n<start)throw new IllegalArgumentException("O final precisa ser maior ou igual ao inicial.");return n;}
 public static String format(double n){return n==Math.rint(n)?String.format(java.util.Locale.ROOT,"%.0f",n):String.format(java.util.Locale.ROOT,"%.1f",n).replace('.',',');}
}
