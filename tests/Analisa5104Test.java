import br.com.corridacerta.Negocia99;
import br.com.corridacerta.Voz;
import java.util.*;
public class Analisa5104Test {
    public static void main(String[] a) throws Exception {
        if (!Negocia99.analisa(1142, 7.0)) throw new AssertionError("R$11,42 em 7 km (1,63/km) fica para analisar");
        if (Negocia99.analisa(1000, 8.0)) throw new AssertionError("R$1,25/km vai pro X");
        if (Negocia99.analisa(700, 2.0)) throw new AssertionError("abaixo de R$8 vai pro X");
        if (Voz.target(15) != 3 || Voz.target(25) != 5) throw new AssertionError("20% do volume (5.190)");
        // opção mais cara: Aceitar por R$11,42 e, embaixo, três botões
        List<String> lines = Arrays.asList("Aceitar por R$11,42", "R$12,00", "R$12,80", "R$13,50");
        List<int[]> boxes = Arrays.asList(new int[]{100, 1000, 980, 1100}, new int[]{100, 1150, 360, 1230}, new int[]{400, 1150, 660, 1230}, new int[]{700, 1150, 960, 1230});
        java.lang.reflect.Method m = Negocia99.class.getDeclaredMethod("highestChip", List.class, List.class, int.class, long.class); m.setAccessible(true);
        Negocia99.Plan p = (Negocia99.Plan) m.invoke(null, lines, boxes, 0, 1142L);
        if (p == null || p.kind != 1 || p.cents != 1350) throw new AssertionError("pede R$13,50: " + (p == null ? null : p.cents));
        System.out.println("ok 5.104 analisar, voz e opção mais cara");
    }
}
