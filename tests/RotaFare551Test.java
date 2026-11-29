import br.com.corridacerta.Rota77Acceptor;
import java.util.*;
/** 5.51: oferta do Rota com botão só "Aceitar (10)" (sem "por R$"): o preço vem do cartão, conferido pelo R$/km × km. */
public class RotaFare551Test {
    public static void main(String[] a) {
        List<String> promo = Arrays.asList("Recusar", "R$ 40,30", "R$ 2,43/km", " (8,12 km) R. Geraldo Pereira, 415  - Alto da Bronze, Estrela", "13 min (8,45 km) R. Ervino Arthur Thomas, 21 - Universitário, Lajeado", "Aceitar (10)");
        if (Rota77Acceptor.cardFareCents(promo, 2.43) != 4030) throw new AssertionError("R$40,30: " + Rota77Acceptor.cardFareCents(promo, 2.43));
        List<String> near = Arrays.asList("Recusar", "R$ 11,43", "R$ 6,69/km", "(258m) R. Quintino Bocaiuva, 99", "5 min (1,45 km) R. Arthur Bernardes, 74", "Aceitar");
        if (Rota77Acceptor.cardFareCents(near, 6.69) != 1143) throw new AssertionError("metros");
        // valor que não bate com R$/km × km (ex.: saldo da carteira) -> não confirma
        List<String> wrong = Arrays.asList("Recusar", "R$ 152,00", "R$ 2,43/km", "(8,12 km) A", "13 min (8,45 km) B", "Aceitar (10)");
        if (Rota77Acceptor.cardFareCents(wrong, 2.43) != -1) throw new AssertionError("não bate");
        if (Rota77Acceptor.cardFareCents(promo, Double.NaN) != -1) throw new AssertionError("sem R$/km não confirma");
        System.out.println("ok preço do Rota pelo cartão 5.51");
    }
}
