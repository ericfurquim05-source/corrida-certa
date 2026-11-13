package br.com.corridacerta;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/** Independent from color classification: automatic acceptance requires the minimum fare. */
public final class Rota77Policy {
    private static final Pattern ACCEPT = Pattern.compile("^(?:aceitar(?: (?:corrida|viagem|solicitacao|chamada))?(?: por r\\$ ?\\d{1,6}(?:[.,]\\d{2})?)?|aceite|toque para aceitar)(?:\\s*\\(?\\d{1,3}\\s*(?:s|seg|segundos)?\\)?)?$", Pattern.CASE_INSENSITIVE);
    private static final Pattern TRIP = Pattern.compile("\\b(iniciar (?:corrida|viagem)|finalizar (?:corrida|viagem)|passageiro a bordo|a caminho do passageiro|indo buscar|cheguei ao local|confirmar embarque)\\b");
    public static String normalize(CharSequence value) {
        if (value == null) return "";
        return Normalizer.normalize(value.toString(), Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "").replace('\u00a0', ' ').replaceAll("[\\u200B-\\u200F\\uFEFF]", "")
            .toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
    }
    public static final long AUTO_MIN_CENTS = 1200;
    private static final Pattern MONEY_ONLY = Pattern.compile("^r\\$\\s*(\\d{1,6}(?:[.,]\\d{2})?)$");
    private static long parseMoney(String value) {
        try { return new java.math.BigDecimal(value.replace(',','.')).movePointRight(2).longValueExact(); }
        catch(Exception e) { return -1; }
    }
    public static long buttonFareCents(String label) {
        if(!isAccept(label))return -1;
        java.util.regex.Matcher m=Pattern.compile("\\bpor r\\$\\s*(\\d{1,6}(?:[.,]\\d{2})?)").matcher(acceptLabel(label));
        return m.find()?parseMoney(m.group(1)):-1;
    }
    public static long moneyLabelCents(String label) {
        java.util.regex.Matcher m=MONEY_ONLY.matcher(normalize(label));
        return m.matches()?parseMoney(m.group(1)):-1;
    }
    public static long uniqueFareCents(java.util.List<String> labels) {
        long found=-1;
        for(String label:labels){long cents=moneyLabelCents(label);if(cents<0)continue;if(found>=0 && found!=cents)return -1;found=cents;}
        return found;
    }
    public static boolean autoFare(long cents) { return autoFare(cents,AUTO_MIN_CENTS); }
    public static boolean autoFare(long cents,long minimum) { return cents>=0 && minimum>=0 && cents>=minimum; }
    private static final Pattern RATE=Pattern.compile("r\\$\\s*(\\d{1,3}(?:[.,]\\d{1,2})?)\\s*(?:/|por)\\s*km\\b");
    public static boolean hasRate(java.util.List<String> labels){for(String label:labels)if(RATE.matcher(normalize(label)).find())return true;return false;}
    public static double rateLabel(String label){return uniqueRate(java.util.Collections.singletonList(label));}
    public static double uniqueRate(java.util.List<String> labels){
        double result=Double.NaN;
        for(String label:labels){java.util.regex.Matcher m=RATE.matcher(normalize(label));while(m.find()){
            double value;try{value=Double.parseDouble(m.group(1).replace(',','.'));}catch(Exception e){return Double.NaN;}
            if(!Double.isNaN(result) && Math.abs(result-value)>1e-9)return Double.NaN;result=value;
        }}
        return result;
    }
    public static boolean manualArea(CharSequence text){return Pattern.compile("\\b(?:santo[\\s\\p{Pd}]+antonio|nacoes|centenario)\\b").matcher(normalize(text)).find();}
    public static boolean areaRateAllowed(double rate){return !Double.isNaN(rate) && !Double.isInfinite(rate) && rate>2.20+1e-7;}
    public static boolean eligible(long fareCents,long minimumFare,double rsKm,long minimumRateCents){
        if(fareCents<0 || minimumFare<0 || minimumRateCents<0)return false;
        if(Double.isNaN(rsKm) || Double.isInfinite(rsKm) || rsKm*100<150-1e-7)return false;
        return fareCents>=minimumFare && rsKm*100>=minimumRateCents-1e-7;
    }
    public static boolean livePlatform(String current,String offer) {
        return current!=null && offer!=null && current.equals(offer);
    }
    public static boolean alwaysGreen(double rsKm) {
        return !Double.isNaN(rsKm) && !Double.isInfinite(rsKm) && rsKm >= 1.8 - 1e-9;
    }
    public static String acceptLabel(CharSequence value){return normalize(value).replaceFirst("\\s+#\\d{4,}$","").replaceAll("aceitar(?=por|corrida|viagem)","aceitar ").replaceAll("por\\s*r\\$\\s*",java.util.regex.Matcher.quoteReplacement("por r$ ")).replaceFirst("^(aceitar(?: corrida| viagem)?) r\\$\\s*","$1 por r\\$ ").replaceAll("\\(\\s*(\\d{1,3})\\s*\\)","($1)").replaceFirst("\\s+00:(\\d{2})$"," ($1)");}
    public static boolean liveOffer(java.util.List<String> labels){boolean refuse=false,money=false;for(String s:labels){String n=normalize(s);if(isAccept(n))return true;if(n.matches("recusar(?: corrida)?"))refuse=true;if(moneyLabelCents(s)>=0)money=true;}return refuse && money && hasRate(labels);}
    public static boolean isAccept(CharSequence value) { return ACCEPT.matcher(acceptLabel(value)).matches(); }
    /** Diagnostic evidence only; never authorizes an acceptance. */
    public static boolean offerEvidence(java.util.List<String> labels){
        for(String label:labels){String n=normalize(label);
            if(isAccept(n) || n.matches("recusar(?: corrida)?") || RATE.matcher(n).find())return true;
        }
        return false;
    }
    public static boolean needsImageFallback(boolean missingValues,boolean eligibleSeen,boolean clickSent){
        return missingValues || (eligibleSeen && !clickSent);
    }
    public static boolean isTrip(CharSequence value) { return TRIP.matcher(normalize(value)).find(); }
    public static boolean isFinishAction(CharSequence value){return normalize(value).matches("(?:finalizar|encerrar) (?:corrida|viagem)");}
    public static boolean isFinishScreen(CharSequence value){if(value==null)return false;for(String line:value.toString().split("\\r?\\n")){String label=normalize(line);if(label.matches("(?:avaliar|avalie|avaliacao (?:do|da)) (?:o |a )?(?:cliente|passageiro|passageira)(?:[.!?:]| com estrelas)?") || label.matches("(?:de|dar) (?:uma )?nota (?:ao|para o) (?:cliente|passageiro)"))return true;}return false;}
    public static String fingerprint(String value) {
        return normalize(value).replaceAll("\\b(aceitar(?: (?:corrida|viagem|solicitacao|chamada))?|aceite)\\s*\\(?\\d{1,3}(?:\\s*(?:s|seg|segundos))?\\)?", "$1").replaceAll("\\b\\d{1,2}:\\d{2}\\b", "").replaceAll("\\b\\d+\\s*(?:s|seg|segundos)\\b", "").replaceAll("\\(\\d+\\)", "");
    }
    public static final class CaptureGate {
        private long next;
        private int shortFailures;
        public boolean reserve(long now){if(now<next)return false;next=now+600;return true;}
        public void failed(int code,long now){if(code==3)shortFailures=Math.min(3,shortFailures+1);next=now+(code==3?600L*(1L<<shortFailures):2000);}
        public void succeeded(){shortFailures=0;}
    }
    public static final class Gate {
        private String key = "";
        private long last = Long.MIN_VALUE / 2;
        private int attempts;
        public boolean allows(String next, long now) {
            if (!next.equals(key)) { key = next; attempts = 0; last = Long.MIN_VALUE / 2; }
            return attempts < 3 && now - last >= 500;
        }
        public void attempted(long now) { last = now; attempts++; }
        public void gone() { key = ""; attempts = 0; }
    }
}
