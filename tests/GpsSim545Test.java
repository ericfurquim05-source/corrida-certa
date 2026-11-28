import br.com.corridacerta.Geo;
import java.util.Random;

/**
 * 5.45: simulação de um dia de trabalho (~210 km em Lajeado) passando pela mesma conta de km do app (Geo.feed).
 * GPS do celular como o Android entrega: leitura a cada 5 s se andou 10 m, erro de posição que "passeia",
 * 10% das leituras com precisão ruim, buracos de sinal de 2 a 6 min, esperas paradas de 5 a 25 min.
 *  A) GPS ligado o dia todo;  B) app atualizado às 8h e GPS parado até abrir o painel às 10:42 (o que aconteceu em 28/11);
 *  C) igual ao B, mas com o religar automático da 5.45 (volta em até 2 min).
 */
public class GpsSim545Test {
    static final double LAT0 = -29.4669, LON0 = -51.9614; // Lajeado
    static double toLat(double yM) { return LAT0 + yM / 111_320.0; }
    static double toLon(double xM) { return LON0 + xM / (111_320.0 * Math.cos(Math.toRadians(LAT0))); }

    static double[] run(long seed, long deadFrom, long deadTo, long restartAfterMs) {
        Random r = new Random(seed), g = new Random(seed * 7919 + 1); // r = trajeto (igual nos 3 casos), g = GPS
        Geo.resetTrack();
        double x = 0, y = 0, head = 0, trueKm = 0, gpsKm = 0, deadTrue = 0;
        double ex = 0, ey = 0; // erro do GPS (anda devagar, como no celular)
        double lastRepX = Double.NaN, lastRepY = Double.NaN; long lastRep = -1;
        long t = 5 * 3600_000L; // 05:00
        long end = 19 * 3600_000L;
        long gapUntil = 0;
        boolean alive = true; long deadSeen = -1;
        while (t < end) {
            // espera parada entre corridas
            long wait = (5 + r.nextInt(21)) * 60_000L;
            // corrida (busca + viagem): 3 a 11 km
            double legKm = 3 + r.nextDouble() * 8;
            double done = 0;
            double v = 0; long phaseEnd = t + wait; boolean driving = false;
            while (t < end) {
                if (!driving && t >= phaseEnd) { driving = true; v = 8 + r.nextDouble() * 9; }
                if (driving && done >= legKm * 1000) break;
                double dt = 1.0; // simula de 1 em 1 s
                if (driving) {
                    if (r.nextDouble() < 0.004) v = 0; // sinal fechado
                    else if (v < 1 && r.nextDouble() < 0.05) v = 8 + r.nextDouble() * 9;
                    else if (r.nextDouble() < 0.02) v = Math.max(3, Math.min(20, v + r.nextGaussian() * 3));
                    head += r.nextGaussian() * 0.05 + (r.nextDouble() < 0.01 ? (r.nextBoolean() ? 1.57 : -1.57) : 0);
                    double step = v * dt; x += Math.cos(head) * step; y += Math.sin(head) * step; done += step; trueKm += step / 1000;
                    if (t >= deadFrom && t < deadTo) deadTrue += step / 1000;
                    if (gapUntil < t && g.nextDouble() < 0.0006) gapUntil = t + (2 + g.nextInt(5)) * 60_000L; // buraco de sinal
                } else v = 0;
                ex += g.nextGaussian() * 0.6 - ex * 0.02; ey += g.nextGaussian() * 0.6 - ey * 0.02; // erro de ~4-10 m que passeia
                // serviço do GPS: parado entre deadFrom e deadTo; com religar, volta restartAfterMs depois de morrer
                boolean dead = t >= deadFrom && t < deadTo;
                if (dead && restartAfterMs > 0) { if (deadSeen < 0) deadSeen = t; dead = t - deadSeen < restartAfterMs; }
                if (dead) { if (alive) { Geo.resetTrack(); alive = false; } }
                else alive = true;
                boolean delivers = alive && t >= gapUntil && (lastRep < 0 || t - lastRep >= 5000);
                if (delivers) {
                    boolean bad = g.nextDouble() < 0.10;
                    float acc = bad ? 26 + g.nextInt(35) : 4 + g.nextInt(15);
                    double bx = bad ? g.nextGaussian() * acc : 0, by = bad ? g.nextGaussian() * acc : 0;
                    double rx = x + ex + bx, ry = y + ey + by;
                    double moved = Double.isNaN(lastRepX) ? 99 : Math.hypot(rx - lastRepX, ry - lastRepY);
                    if (moved >= 10) { // minDistance 10 m do pedido de localização
                        double spd = Math.max(0, v + g.nextGaussian() * 0.5);
                        gpsKm += Geo.feed(toLat(ry), toLon(rx), true, acc, spd < 1.0, t);
                        lastRepX = rx; lastRepY = ry;
                    }
                    lastRep = t;
                }
                t += 1000;
            }
        }
        return new double[]{trueKm, gpsKm, deadTrue};
    }

    public static void main(String[] a) {
        long d0 = 8 * 3600_000L, d1 = 10 * 3600_000L + 42 * 60_000L;
        double worstA = 0, worstC = 0;
        System.out.println("dia   | hodômetro | A: GPS ligado | B: parou 8h-10:42 | C: com religar");
        for (long seed = 1; seed <= 5; seed++) {
            double[] A = run(seed, Long.MAX_VALUE, Long.MAX_VALUE, 0);
            double[] B = run(seed, d0, d1, 0);
            double[] C = run(seed, d0, d1, 120_000L);
            double ea = (A[1] - A[0]) / A[0] * 100, eb = (B[1] - B[0]) / B[0] * 100, ec = (C[1] - C[0]) / C[0] * 100;
            worstA = Math.max(worstA, Math.abs(ea)); worstC = Math.max(worstC, Math.abs(ec));
            System.out.printf("dia %d | %6.1f km | %6.1f (%+.1f%%) | %6.1f (%+.1f%%) | %6.1f (%+.1f%%)%n", seed, A[0], A[1], ea, B[1], eb, C[1], ec);
            if (eb > -10) throw new AssertionError("B deveria perder km: " + eb);
        }
        if (worstA > 7) throw new AssertionError("GPS ligado: erro " + worstA + "%");
        if (worstC > 8) throw new AssertionError("com religar: erro " + worstC + "%");
        System.out.println("ok simulação gps 5.45 (pior erro: ligado " + Math.round(worstA * 10) / 10.0 + "%, com religar " + Math.round(worstC * 10) / 10.0 + "%)");
    }
}
