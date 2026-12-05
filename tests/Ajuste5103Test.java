import br.com.corridacerta.VoltaCentro;
public class Ajuste5103Test {
    public static void main(String[] a) {
        String L = VoltaCentro.DEFAULT_LONGE, C = VoltaCentro.DEFAULT_CENTRO;
        // Conventos -> Montanha agora conta como volta pro centro
        String r = "r$ 16,00 r$ 1,62/km (2,10 km) r. erno maurer, 68 - conventos 12 min (7,80 km) r. donga menezes, 156 - montanha, lajeado 77promo aceitar";
        if (VoltaCentro.match(r, L, C) == null) throw new AssertionError("Conventos -> Montanha é volta pro centro");
        // destino Moinhos d'Água continua longe (não confunde com Moinhos)
        String m = "r$ 16,00 (2,10 km) r. erno maurer, 68 - conventos 12 min (7,80 km) r. carlos spohr filho, 3480 - moinhos d'agua, lajeado 77promo";
        if (VoltaCentro.match(m, L, C) != null) throw new AssertionError("Moinhos d'Água não é centro");
        if (VoltaCentro.RATE_CENTS != 160) throw new AssertionError("R$1,60");
        System.out.println("ok 5.103 volta pro centro a R$1,60 e centro maior");
    }
}
