import br.com.corridacerta.Negocia99;
public class Margem5109Test {
    public static void main(String[] a) {
        if (!Negocia99.peakMarginOk(1858, 7.87, 240, 1000)) throw new AssertionError("R$18,58 a R$2,36/km aceita");
        if (!Negocia99.peakMarginOk(974, 2.48, 240, 1000)) throw new AssertionError("R$9,74 a R$3,93/km aceita (mínima R$9,20)");
        if (Negocia99.peakMarginOk(900, 2.0, 240, 1000)) throw new AssertionError("R$9,00 abaixo da margem");
        if (Negocia99.peakMarginOk(1800, 8.0, 240, 1000)) throw new AssertionError("R$2,25/km fora da margem");
        System.out.println("ok 5.109 margem no pico");
    }
}
