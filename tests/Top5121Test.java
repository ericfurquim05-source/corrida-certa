import br.com.corridacerta.OfferCard;
import br.com.corridacerta.core.Offer;
/** 5.121 (Eric, 07/12): cartão roxo só quando paga o R$/km verde (R$1,81+) E R$90/h ou mais; o resto que não é ruim fica amarelo. */
public class Top5121Test {
    static Offer o(double price, double km, double min) { Offer o = new Offer(); o.price = price; o.pickupKm = 1; o.tripKm = km - 1; o.pickupMin = 2; o.tripMin = min - 2; return o; }
    public static void main(String[] a) {
        Offer t = o(21.42, 8.1, 13); // R$2,64/km, R$98,9/h
        if (!OfferCard.top(t, 90) || OfferCard.edge(t, 90) != 0xff7c3aed) throw new AssertionError("top roxo");
        Offer slow = o(21.42, 8.1, 20); // R$2,64/km, R$64/h: trânsito
        if (OfferCard.top(slow, 90) || OfferCard.edge(slow, 90) != 0xfffacc15) throw new AssertionError("lenta fica amarela");
        Offer cheap = o(14, 9.0, 8); // R$1,56/km, R$105/h: rápida mas barata por km
        if (OfferCard.top(cheap, 90)) throw new AssertionError("barata por km não é top");
        Offer bad = o(8, 8.0, 10); // R$1,00/km
        if (OfferCard.edge(bad, 90) != 0xffdc2626) throw new AssertionError("ruim vermelha");
        System.out.println("ok 5.121 cartão roxo só para R$/km verde + R$90/h");
    }
}
