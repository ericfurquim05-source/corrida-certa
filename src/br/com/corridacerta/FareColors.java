package br.com.corridacerta;
import br.com.corridacerta.core.Offer;
/** Presentation only: never changes the acceptance verdict. */
public final class FareColors {
 /** 4.25, pedido do motorista: verde acima de R$1,80/km, amarelo de 1,51 a 1,80, vermelho abaixo de 1,51. Compara o valor como aparece na tela (centavos). */
 /** 4.40: limites ajustáveis pela tela "Meu carro e meta" (verde a partir de, amarelo a partir de; centavos por km). Padrão: 1,81 e 1,51. */
 static volatile long greenFrom=181,yellowFrom=151;
 public static void set(long green,long yellow){if(green>0&&yellow>0&&yellow<green){greenFrom=green;yellowFrom=yellow;}}
 public static void load(android.content.Context c){android.content.SharedPreferences p=Store.prefs(c);long g=p.getLong("fareGreenCents",-1),y=p.getLong("fareYellowCents",-1);if(g>0&&y>0)set(g,y);}
 public static long greenFrom(){return greenFrom;}
 public static long yellowFrom(){return yellowFrom;}
 public static int band(double rate,boolean partial){if(partial||!Double.isFinite(rate)||rate<0)return -1;long c=Math.round(rate*100);return c>=greenFrom?2:c>=yellowFrom?1:0;}
 public static double rate(Offer o){double km=o.totalKm();return km>0&&Double.isFinite(o.price)?o.price/km:Double.NaN;}
 public static int band(Offer o){return band(rate(o),o.partial);}
 public static int color(int band){switch(band){case 2:return 0xff15803d;case 1:return 0xfffbbf24;case 0:return 0xffdc2626;default:return 0xff64748b;}}
 public static int background(Offer o){return color(band(o));}
 public static int foreground(Offer o){return band(o)==1?0xff172e36:0xffffffff;}
 public static String label(Offer o){return label(band(o));}
 public static String label(int band){switch(band){case 2:return "ACEITA";case 1:return "ANALISA";case 0:return "RECUSA";default:return "LEITURA INCOMPLETA";}}
 /** Palavra falada; vazio quando a leitura está incompleta (não se fala o que não se sabe). */
 public static String spoken(int band){switch(band){case 2:return "Aceita";case 1:return "Analisa";case 0:return "Recusa";default:return "";}}
}
