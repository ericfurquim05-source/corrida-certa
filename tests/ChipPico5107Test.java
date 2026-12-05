import br.com.corridacerta.Negocia99;
public class ChipPico5107Test {
    public static void main(String[] a) {
        // 05/12 06:49, pico: R$8,28 em 5,2 km, botão R$9,11 (R$1,75/km) -> não pede
        if (Negocia99.chipOk(911, 5.2, true, 240, 1000)) throw new AssertionError("pico: R$1,75/km não vale");
        if (!Negocia99.chipOk(1300, 5.2, true, 240, 1000)) throw new AssertionError("pico: R$13 em 5,2 km (2,50) vale");
        if (Negocia99.chipOk(990, 3.5, true, 240, 1000)) throw new AssertionError("pico: abaixo da mínima R$10");
        if (!Negocia99.chipOk(911, 5.2, false, 240, 1000)) throw new AssertionError("fora do pico vale o maior botão");
        System.out.println("ok 5.107 botão mais caro respeita o pico");
    }
}
