import br.com.corridacerta.*;
/** 5.244 (Eric, 26/12 21:24): 79 km no carro, 70 no app. */
public class Km5244Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static final double KM = 1 / 111.195; // graus de latitude por km
    public static void main(String[] a) {
        long t = 1_800_000_000_000L;
        // app fechado no meio do caminho: 3 km depois
        Geo.resetTrack(); Geo.feed(-29.45, -51.97, true, 8, false, t, 14); String p = Geo.ponto(); Geo.resetTrack();
        ok(Geo.feed(-29.45 + 3 * KM, -51.97, true, 8, false, t + 240_000, 14) == 0, "antes: o trecho sumia");
        Geo.resetTrack(); Geo.retoma(p, t + 240_000); double d = Geo.feed(-29.45 + 3 * KM, -51.97, true, 8, false, t + 240_000, 14); ok(d > 3.5 && d < 3.7, "agora conta: " + d);
        Geo.resetTrack(); Geo.retoma(p, t + 3 * 3600_000L); ok(Geo.ponto().isEmpty(), "parado horas: não inventa km"); Geo.retoma("lixo", t); ok(Geo.ponto().isEmpty(), "texto ruim não quebra");
        // celular travando: o GPS mediu a cada 5 s, mas entregou tudo junto
        long boot = 1_000_000L; double soma = 0; Geo.resetTrack();
        for (int i = 0; i <= 60; i++) { long medido = boot + i * 5000L, entregue = boot + (i / 6 * 6 + 6) * 5000L + i % 6 * 100; soma += Geo.feed(-29.45 + i * 0.07 * KM, -51.97, true, 8, false, Geo.horaDoFix(t + entregue, entregue, medido), 14); }
        ok(Math.abs(soma - 4.2) < 0.05, "leituras atrasadas contam: " + soma);
        ok(Geo.horaDoFix(t, 5000, 0) == t && Geo.horaDoFix(t, 5000, 9000) == t, "sem hora do GPS usa a do celular");
        // curva: velocidade x tempo, com teto; buraco: 20%
        ok(Math.abs(Geo.trecho(0.060, 5 / 3600.0, 14, 14) - 0.070) < 1e-9 && Math.abs(Geo.trecho(0.040, 5 / 3600.0, 14, 14) - 0.050) < 1e-9 && Geo.trecho(0.07, 5 / 3600.0, 10, 10) == 0.07, "curva");
        ok(Math.abs(Geo.trecho(2, 0.1, 10, 10) - 2.4) < 1e-9 && Geo.trecho(0.1, 0.1, 0, 5) == 0.1, "buraco");
        // parado com o GPS tremendo não soma
        Geo.resetTrack(); double z = 0; java.util.Random r = new java.util.Random(7); for (int i = 0; i < 400; i++) z += Geo.feed(-29.45 + r.nextGaussian() * 0.006 * KM, -51.97, true, 10, true, t + i * 5000L, 0.2); ok(z == 0, "parado: " + z);
        Geo.resetTrack(); System.out.println("ok 5.244");
    }
}
