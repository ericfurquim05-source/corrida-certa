import br.com.corridacerta.OfferCard;
/** 4.39: lucro da corrida no cartão = valor - gasolina dos km totais. */
public class OfferCard439Test {
    static int n; static void ok(boolean b,String m){n++;if(!b)throw new AssertionError(m);}
    public static void main(String[] a){
        ok(Math.abs(OfferCard.profit(10.30,6.1,0.5122)-7.18)<0.01,"oferta 10,30 / 6,1 km");
        ok(Double.isNaN(OfferCard.profit(10.30,6.1,Double.NaN)),"sem custo configurado");
        ok(Double.isNaN(OfferCard.profit(0,6.1,0.5)),"sem valor");
        ok(OfferCard.profitBand(7.18,10.30)==2,"70% verde");
        ok(OfferCard.profitBand(5.5,10)==1,"55% amarelo");
        ok(OfferCard.profitBand(4,10)==0,"40% vermelho");
        ok(OfferCard.hourBand(44,40,30)==2 && OfferCard.hourBand(35,40,30)==1 && OfferCard.hourBand(20,40,30)==0,"R$/hora");
        ok(OfferCard.money(7.184).equals("7,18"),"formato");
        br.com.corridacerta.core.Offer o=new br.com.corridacerta.core.Offer();o.price=10.30;o.pickupKm=1.2;o.tripKm=4.9;o.pickupMin=6;o.tripMin=8;
        ok(OfferCard.readable(o),"oferta lida inteira");
        o.tripMin=0;o.pickupMin=0; ok(!OfferCard.readable(o),"sem minutos não mostra cartão");
        o.pickupMin=6;o.partial=true; ok(!OfferCard.readable(o),"leitura parcial não mostra cartão");
        o.partial=false;o.price=0; ok(!OfferCard.readable(o),"sem valor não mostra cartão");
        System.out.println(n+" offer card checks passed");
    }
}
