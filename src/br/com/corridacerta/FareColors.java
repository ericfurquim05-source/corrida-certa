package br.com.corridacerta;
import br.com.corridacerta.core.Offer;
/** Presentation only: never changes the acceptance verdict. */
public final class FareColors {
 public static int band(double rate,boolean partial){if(partial||!Double.isFinite(rate)||rate<0)return -1;if(rate>=2.00-1e-9)return 3;if(rate>=1.90-1e-9)return 2;if(rate>=1.50-1e-9)return 1;return 0;}
 public static double rate(Offer o){double km=o.totalKm();return km>0&&Double.isFinite(o.price)?o.price/km:Double.NaN;}
 public static int band(Offer o){return band(rate(o),o.partial);}
 public static int color(int band){switch(band){case 3:return 0xff1565c0;case 2:return 0xff15803d;case 1:return 0xfffbbf24;case 0:return 0xffdc2626;default:return 0xff64748b;}}
 public static int background(Offer o){return color(band(o));}
 public static int foreground(Offer o){return band(o)==1?0xff172e36:0xffffffff;}
 public static String label(Offer o){switch(band(o)){case 3:return "ÓTIMA TARIFA";case 2:return "BOA TARIFA";case 1:return "ANALISA";case 0:return "TARIFA BAIXA";default:return "LEITURA INCOMPLETA";}}
}
