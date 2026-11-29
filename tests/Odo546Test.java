import br.com.corridacerta.Geo;
/** 5.46: depois de corrigir o hodômetro, a sugestão conta a partir do número digitado (28/11: GPS perdeu 50 km de manhã). */
public class Odo546Test {
    public static void main(String[] a) {
        // sem correção: início + GPS
        if (Geo.suggest(59516, Double.NaN, 164.5, -1) != 59516 + 164.5) throw new AssertionError("início + GPS");
        // 18:20 corrigiu para 59.729 com o GPS em 164,5; às 22:03 o GPS estava em 202,6 -> 59.767 (carro: 59.766)
        double s = Geo.suggest(59516, 59729, 202.6, 164.5);
        if (Math.abs(s - 59767.1) > 0.01) throw new AssertionError("ancorado: " + s);
        // antes (5.45) sugeria 59.718,6: 47 km a menos
        // final já digitado sem âncora (versão velha): não sugere menos que o digitado
        if (Geo.suggest(59516, 59729, 150, -1) != 59729) throw new AssertionError("nunca abaixo do digitado");
        System.out.println("ok hodômetro ancorado 5.46");
    }
}
