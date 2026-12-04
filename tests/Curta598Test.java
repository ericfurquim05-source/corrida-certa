import br.com.corridacerta.Negocia99;
public class Curta598Test {
    public static void main(String[] a) throws Exception {
        java.lang.reflect.Method m = Negocia99.class.getDeclaredMethod("shortOk", long.class, double.class, long.class); m.setAccessible(true);
        // 04/12 09:33: Rota R$7,67 em 1,7 km (R$4,47/km) era recusada pela mínima de R$8
        if (!(Boolean) m.invoke(null, 767L, 1.717, 900L)) throw new AssertionError("R$7,67 a R$4,47/km aceita");
        if ((Boolean) m.invoke(null, 767L, 3.67, 900L)) throw new AssertionError("R$7,67 a R$2,09/km continua fora");
        if ((Boolean) m.invoke(null, 690L, 1.0, 900L)) throw new AssertionError("abaixo de R$7 continua fora");
        System.out.println("ok 5.98 corridinha a partir de R$7");
    }
}
