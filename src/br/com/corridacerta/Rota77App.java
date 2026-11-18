package br.com.corridacerta;
import android.content.*;
import android.widget.*;
import android.accessibilityservice.AccessibilityService;
import java.util.*;
import java.util.regex.*;

public final class Rota77App {
    private static Rota77Ledger ledger;
    public static boolean redirectLauncher(android.app.Activity activity){
        if(!Intent.ACTION_MAIN.equals(activity.getIntent().getAction()))return false;
        Intent i=new Intent();i.setClassName(activity,"br.com.corridacerta.Rota77Dashboard");activity.startActivity(i);activity.finish();return true;
    }
    public static synchronized Rota77Ledger ledger(Context c){if(ledger==null){ledger=new Rota77Ledger(c.getFilesDir());ledger.importRequestedMorning();ledger.importRequestedNov11();}return ledger;}
    public static synchronized void migrateRule(Context c){SharedPreferences p=Store.prefs(c);if(p.getInt("rota77StrictRuleVersion",0)<45)p.edit().putLong("rota77MinFareCents",902).putLong("rota77RateMinCents",191).putInt("rota77StrictRuleVersion",45).commit();}
    public static long minimum(Context c){migrateRule(c);return Math.max(0,Store.prefs(c).getLong("rota77MinFareCents",902));}
    public static long rateMinimum(Context c){migrateRule(c);return Math.max(150,Store.prefs(c).getLong("rota77RateMinCents",191));}
    public static long fee(Context c){return Math.max(0,Store.prefs(c).getLong("rota77MonthlyFeeCents",15000));}
    public static int workDays(Context c){return Math.max(1,Math.min(31,Store.prefs(c).getInt("rota77WorkDays",26)));}
    public static long goal(Context c){return Math.max(0,Store.prefs(c).getLong("rota77GoalCents",40000));}
    public static boolean automatic(Context c){return Store.prefs(c).getBoolean("autoAcceptRota77",false);}
    public static String money(long cents){return String.format(Locale.forLanguageTag("pt-BR"),"R$ %.2f",cents/100.0);}
    public static String order(String raw){Matcher m=Pattern.compile("(?:\\bos\\s*[:#-]?\\s*|#\\s*)(\\d{6,})(?!\\d)").matcher(Rota77Policy.normalize(raw));String found="";while(m.find()){String next=m.group(1);if(!found.isEmpty() && !found.equals(next))return "";found=next;}return found;}
    public static void cleanOffer(br.com.corridacerta.core.Offer offer){if("rota77".equals(offer.platform) && "99Negocia".equals(offer.category))offer.category="Negocia77";}
    public static String orderFromList(java.util.List<String> texts){return order(String.join("\n",texts));}
    public static String rule(Context c){return automatic(c)?"Automático • a partir de "+money(minimum(c))+" E "+money(rateMinimum(c))+"/km • Santo Antônio, Nações e Centenário: acima de R$2,20/km":"Automático pausado • escolha manual";}
    public static void setAutomatic(Context c,boolean on){Store.prefs(c).edit().putBoolean("autoAcceptRota77",on).apply();ledger(c).modeChanged(minimum(c),on,rateMinimum(c));}
    public static void toggle(Context c){setAutomatic(c,!automatic(c));Toast.makeText(c,rule(c),Toast.LENGTH_SHORT).show();}
    public static void bubbleToggle(Context c){
        if(c instanceof AccessibilityService && Rota77Acceptor.isForegroundPlatform((CopilotService)c,"rota77"))toggle(c);
    }
    public static void bubble(TextView v){
        Context c=v.getContext();boolean rota=c instanceof CopilotService && Rota77Acceptor.isForegroundPlatform((CopilotService)c,"rota77");
        v.setText(rota?(automatic(c)?"AUTO":"PAUSA"):"R$");v.setTextSize(rota?9:12);
        v.setContentDescription(rota?rule(c)+". Toque para pausar ou retomar.":"Corrida Certa");
    }
    public static long parseAmount(String text){
        String s=text.trim().replace("R$","").trim();if(!s.matches("\\d{1,6}(?:[.,]\\d{1,2})?"))throw new IllegalArgumentException("Use um valor como 12,00");
        return new java.math.BigDecimal(s.replace(',','.')).movePointRight(2).longValueExact();
    }
    public static String modeLabel(String mode){if(mode.startsWith("conjunta "))try{String[] p=mode.split(" ");return money(Long.parseLong(p[1]))+" E "+money(Long.parseLong(p[2]))+"/km";}catch(Exception e){}if(mode.startsWith("combinada "))try{String[] p=mode.split(" ");return money(Long.parseLong(p[1]))+" ou "+money(Long.parseLong(p[2]))+"/km"+(p.length>3?" • piso R$1,50/km":"");}catch(Exception e){}if("todas piso150".equals(mode))return "Todas com piso R$1,50/km";if("manual".equals(mode))return "Manual";if("todas".equals(mode))return "Todas";if(mode.startsWith("mínimo "))try{return "A partir de "+money(Long.parseLong(mode.substring(7)));}catch(Exception e){}return mode;}
}
