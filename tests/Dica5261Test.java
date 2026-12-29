import br.com.corridacerta.*;
/** 5.261 (Eric, 29/12 06:01: parado 20 min no aeroporto e nenhuma dica). */
public class Dica5261Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] z) throws Exception {
        final long M = 60_000L, N = Long.MAX_VALUE; double la = PoaGuia.AERO.lat, lo = PoaGuia.AERO.lon; PoaGuia.Hub h = PoaGuia.pertoSeguro(3, 6, la, lo); double d = Geo.distKm(la, lo, h.lat, h.lon); System.out.println(h.name + " " + d);
        // o caso de hoje: aeroporto, 6h, minuto a minuto, com a pausa automática aos 20 min: a dica sai entre 5 e 11 min, e continua valendo depois da pausa
        int quando = -1; for (int m = 0; m <= 40; m++) { int est = Jornada.autoPause(Jornada.ANDAMENTO, 0, 0, m * M, false) ? Jornada.PAUSADA : Jornada.ANDAMENTO; if (!PoaGuia.trabalhando(est, true, 6)) { ok(false, "calou aos " + m); } if (PoaGuia.decide(true, true, false, m * M, false, d, m * M, N, N, false) == PoaGuia.SUGERE) { quando = m; break; } } ok(quando >= 5 && quando <= 11, "sai aos " + quando + " min");
        ok(PoaGuia.trabalhando(Jornada.PAUSADA, true, 6) && PoaGuia.decide(true, true, false, 25 * M, false, d, 25 * M, N, N, false) == PoaGuia.SUGERE, "já pausada sozinha: fala"); ok(PoaGuia.decide(true, true, false, 45 * M, false, d, 45 * M, 31 * M, N, true) == PoaGuia.SUGERE && PoaGuia.decide(true, true, false, 45 * M, false, d, 45 * M, 20 * M, N, true) == PoaGuia.NADA, "repete em 30 min");
        ok(!PoaGuia.trabalhando(Jornada.PAUSADA, false, 10) && !PoaGuia.trabalhando(Jornada.PARADA, false, 10), "ele parou: quieto"); for (int x : new int[]{23, 0, 2, 4}) ok(!PoaGuia.trabalhando(Jornada.PAUSADA, true, x), "dormindo às " + x + "h: quieto");
        ok(PoaGuia.noAeroporto(la, lo) && !PoaGuia.noAeroporto(-30.02, -51.17), "aeroporto não é lugar pra sair correndo"); ok(PoaGuia.decide(true, true, false, 60 * M, false, 8, 60 * M, N, N, false) == PoaGuia.NADA, "8 km vazio continua sem mandar");
        long t = 1_800_000_000_000L; ok(PoaGuia.continua(la, lo, t - 15 * M, t - M, la, lo, t) && !PoaGuia.continua(la, lo, t - 15 * M, t - M, la + 0.01, lo, t) && !PoaGuia.continua(la, lo, t - 200 * M, t - 90 * M, la, lo, t), "reabriu o app no mesmo lugar: continua contando");
        System.out.println("ok 5.261 dica aos " + quando + " min");
    }
}
