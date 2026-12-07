import br.com.corridacerta.OfferCard;
import br.com.corridacerta.core.Offer;
/** 5.120 (Eric, 07/12): R$ por hora de corrida no cartão. R$21,42 em 4 + 13 min = R$75,6/h (amarelo); R$9 em 5 min = R$108/h (verde). */
public class Hora5120Test {
    public static void main(String[] a) throws Exception {
        Offer o = new Offer(); o.price = 21.42; o.pickupMin = 4; o.tripMin = 13;
        double ph = OfferCard.perHour(o);
        if (Math.abs(ph - 75.6) > 0.1) throw new AssertionError("R$/h " + ph);
        if (OfferCard.hourBand(ph, 90, 60) != 1) throw new AssertionError("amarelo");
        o.price = 9; o.pickupMin = 2; o.tripMin = 3;
        if (OfferCard.hourBand(OfferCard.perHour(o), 90, 60) != 2) throw new AssertionError("verde");
        o.pickupMin = 0; o.tripMin = 0;
        if (!Double.isNaN(OfferCard.perHour(o))) throw new AssertionError("sem tempo");
        System.out.println("ok 5.120 R$/hora no cartão: verde de R$90, amarelo de R$60");
    }
}
