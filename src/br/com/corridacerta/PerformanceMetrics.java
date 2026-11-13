package br.com.corridacerta;
import org.json.*;
/** Ratio of sums over the same period; no averaging of individual ride rates. */
public final class PerformanceMetrics {
 public static double perHour(JSONObject s,JSONObject t){long ms=t.optLong("elapsed_ms");return ms>0&&t.optInt("missing_time")==0&&s.optInt("cut_periods")==0?s.optLong("income_cents")*3600000.0/ms/100.0:Double.NaN;}
 public static double perKm(JSONObject s){double km=s.optDouble("km");return km>0&&s.optInt("missing_km")==0&&s.optInt("cut_periods")==0?s.optLong("income_cents")/100.0/km:Double.NaN;}
 public static double perDay(JSONObject s){int days=s.optInt("days");return days>0&&s.optInt("cut_periods")==0?s.optLong("income_cents")/100.0/days:Double.NaN;}
 public static boolean costsKnown(JSONObject s){return s.optInt("missing_km")==0&&s.optInt("cut_periods")==0&&s.optInt("days")>0;}
 public static double profit(JSONObject s){return costsKnown(s)?(s.optLong("income_cents")-s.optLong("cost_cents"))/100.0:Double.NaN;}
 public static double margin(JSONObject s){return costsKnown(s)&&s.optLong("income_cents")>0?100.0*(s.optLong("income_cents")-s.optLong("cost_cents"))/s.optLong("income_cents"):Double.NaN;}
 public static double factor(JSONObject s){return costsKnown(s)&&s.optLong("cost_cents")>0?s.optLong("income_cents")/(double)s.optLong("cost_cents"):Double.NaN;}
}
