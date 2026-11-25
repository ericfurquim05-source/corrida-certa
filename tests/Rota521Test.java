import br.com.corridacerta.*;
/** 5.21: oferta bloqueada pela corrida do Rota vai pro X; encaixe pelo GPS quando já está chegando no destino. */
public class Rota521Test {
    public static void main(String[] a) throws Exception {
        if (!Negocia99.xReason(Negocia99.ROTA_WHY + " (embarque da oferta não lido)")) throw new AssertionError("bloqueada pelo Rota vai pro X");
        java.lang.reflect.Method m = Geo.class.getDeclaredMethod("arriving", double.class, double.class, double[].class, double.class);
        m.setAccessible(true);
        double[] dest = {-29.4669, -51.9614};
        // carro a ~0,9 km do destino, busca de 1,2 km: encaixa
        if (!(Boolean) m.invoke(null, -29.4600, -51.9560, dest, 1.2)) throw new AssertionError("chegando + busca curta");
        // carro a ~3 km do destino: não
        if ((Boolean) m.invoke(null, -29.4400, -51.9560, dest, 1.2)) throw new AssertionError("longe do destino");
        // busca de 3 km: não
        if ((Boolean) m.invoke(null, -29.4600, -51.9560, dest, 3.0)) throw new AssertionError("busca longa");
        // sem GPS: não
        if ((Boolean) m.invoke(null, Double.NaN, Double.NaN, dest, 1.0)) throw new AssertionError("sem GPS");
        System.out.println("ok rota 5.21");
    }
}
