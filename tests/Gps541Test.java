import java.lang.reflect.Method;
/** 5.41: GPS não soma km parado (27/11: GPS 243 km, painel 228 km). */
public class Gps541Test {
    public static void main(String[] a) throws Exception {
        Class<?> g = Class.forName("br.com.corridacerta.Geo");
        Method m = g.getDeclaredMethod("step", double.class, float.class, float.class, boolean.class, double.class); m.setAccessible(true);
        // parado esperando corrida: ponto pula 25 m com precisão de 15 m -> não soma
        if ((int) m.invoke(null, 0.025, 15f, 15f, true, 5 / 3600.0) != 0) throw new AssertionError("parado não soma");
        // sem velocidade, pulo de 28 m com precisão 15+15 m -> é ruído
        if ((int) m.invoke(null, 0.028, 15f, 15f, false, 5 / 3600.0) != 0) throw new AssertionError("dentro do erro");
        // andando: 70 m em 5 s (50 km/h) -> soma
        if ((int) m.invoke(null, 0.07, 8f, 8f, false, 5 / 3600.0) != 1) throw new AssertionError("andando soma");
        // salto impossível (5 km em 5 s) -> descarta
        if ((int) m.invoke(null, 5.0, 8f, 8f, false, 5 / 3600.0) != 2) throw new AssertionError("salto");
        // 5.44: buraco de 4 min no sinal, 3,2 km andados (48 km/h) -> soma (antes sumia)
        if ((int) m.invoke(null, 3.2, 10f, 10f, false, 4 / 60.0) != 1) throw new AssertionError("buraco no sinal soma");
        // 12 km em 10 min (72 km/h, BR) -> soma
        if ((int) m.invoke(null, 12.0, 10f, 10f, false, 10 / 60.0) != 1) throw new AssertionError("estrada soma");
        // 20 km em 5 min (240 km/h) -> salto
        if ((int) m.invoke(null, 20.0, 10f, 10f, false, 5 / 60.0) != 2) throw new AssertionError("salto rápido");
        System.out.println("ok gps 5.41/5.44");
    }
}
