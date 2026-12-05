import br.com.corridacerta.*;
public class Fecha5105Test {
    public static void main(String[] a) throws Exception {
        Compensa.Result r = new Compensa.Result(); r.rides = 5;
        Compensa.dayTotals(r, 53291, 268.2); // 04/12: R$532,91 em 268 km -> faltam ~R$30
        if (!BubbleFace.label(r).equals("-30")) throw new AssertionError("bolinha -30: " + BubbleFace.label(r));
        if (!r.line().contains("faltam R$30,")) throw new AssertionError(r.line());
        java.lang.reflect.Method own = Class.forName("br.com.corridacerta.Shot99").getDeclaredMethod("own", String.class); own.setAccessible(true);
        if (!(Boolean) own.invoke(null, "compensacao: 48 de 82 corridinhas (faltam 34 a r$2,50/ km)")) throw new AssertionError("linha do cartão");
        if ((Boolean) own.invoke(null, "Aceitar por R$15,09")) throw new AssertionError("linha da 99");
        System.out.println("ok 5.105 contador em reais e leitura sem o cartão");
    }
}
