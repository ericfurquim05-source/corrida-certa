import br.com.corridacerta.VoltaCentro;
/** 5.132 (Eric, 07/12 17:45): ao negociar, o app fala o valor e o destino. */
public class Destino5132Test {
    public static void main(String[] a) {
        String r = "Negocia • Dinheiro \n R$14,44 \n 9 min (2,4 km) \n Rua Ibiaçu, 400 - Santo Antônio \n 10 min (4,6 km) \n Rodoviária Lajeado, Travessa da Paz - Florestal, Lajeado \n Aceitar por R$14,44";
        String d = VoltaCentro.destName(r);
        if (!"Florestal".equals(d)) throw new AssertionError("destino: " + d);
        String r2 = "R$9,10 \n 4 min (1,2 km) \n Rua A, 10 - Centro \n 6 min (2,0 km) \n Escola, Av. Henrique Stein Filho, 269 - Conservas, Lajeado \n Aceitar por R$9,10";
        if (!"Conservas".equals(VoltaCentro.destName(r2))) throw new AssertionError("destino 2: " + VoltaCentro.destName(r2));
        if (VoltaCentro.destName("sem km nenhum") != null) throw new AssertionError("sem leitura tem que ser null");
        System.out.println("ok 5.132 destino falado: " + d);
    }
}
