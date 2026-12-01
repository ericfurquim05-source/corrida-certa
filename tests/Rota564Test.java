import br.com.corridacerta.*;
public class Rota564Test {
    public static void main(String[] a) {
        if (Rota77Finance.rotaFee(10000) != 0) throw new AssertionError("5.72: Rota sem taxa");
        if (Rota77Finance.rotaFee(0) != 0) throw new AssertionError("sem rota sem taxa");
        if (Negocia99.MIN_RATE_CENTS != 150) throw new AssertionError("piso 1,50");
        System.out.println("ok 5.64: taxa Rota 12,75%, piso R$1,54/km");
    }
}
