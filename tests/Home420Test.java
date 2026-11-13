import br.com.corridacerta.*;
import java.lang.reflect.Method;
import java.util.*;

/** 4.20: leitura do total da tela inicial do Rota77 e entrada manual de valores (métodos internos do pacote). */
public class Home420Test {
    static int n;
    static void ok(boolean b, String m) { n++; if (!b) throw new AssertionError(m); }
    static long home(String... lines) throws Exception { Method m = Class.forName("br.com.corridacerta.Watch77").getDeclaredMethod("homeTotal", List.class); m.setAccessible(true); return (Long) m.invoke(null, Arrays.asList(lines)); }
    static long cents(String s) throws Exception { Method m = Class.forName("br.com.corridacerta.RotaTotal").getDeclaredMethod("cents", String.class); m.setAccessible(true); return (Long) m.invoke(null, s); }

    public static void main(String[] a) throws Exception {
        ok(home("R$ 149,96", "Mapa", "Conectado", "Corridas", "1.2x", "1.3x") == 14996, "home screen total");
        ok(home("R$ 35,20", "Mapa", "Conectado", "Corridas") == 3520, "print de 08/11");
        ok(home("R$ 1.234,56", "Mapa", "Desconectado", "Corridas") == 123456, "thousands");
        ok(home("R$ 149,96", "Mapa", "Corridas") == -1, "needs the connection state");
        ok(home("R$ 149,96", "R$ 12,00", "Mapa", "Conectado", "Corridas") == -1, "two values are ambiguous");
        ok(home("Aceitar por R$ 12,00", "Mapa", "Conectado", "Corridas") == -1, "offer price is not the total");
        ok(home("R$ 12,00", "Avaliar cliente") == -1, "other screens ignored");
        ok(home("Mapa", "Conectado", "Corridas") == -1, "no value");
        ok(cents("149,96") == 14996 && cents("R$ 149,96") == 14996 && cents("149.96") == 14996 && cents("1.234,56") == 123456 && cents("1.234") == 123400 && cents("150") == 15000, "money input formats");
        ok(cents("") == -1 && cents("abc") == -1 && cents(null) == -1, "invalid money rejected");
        System.out.println(n + " home/total checks passed");
    }
}
