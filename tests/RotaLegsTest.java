import br.com.corridacerta.RotaLegs;
import br.com.corridacerta.core.Offer;
import java.util.*;

/** 4.21: oferta real do Rota77 de 13/11/2026 21:00 (busca só com distância). */
public class RotaLegsTest {
    static int n;
    static void ok(boolean b, String m) { n++; if (!b) throw new AssertionError(m); }
    static Offer wrong() { Offer o = new Offer(); o.price = 10.10; o.platformRsKm = 1.70; o.partial = true; o.kmCorrected = true; o.pickupKm = 0; o.tripKm = 5.94; o.tripMin = 6; o.pickupMin = 0; return o; }

    static void alertChecks() {
        java.util.List<String> t = java.util.Arrays.asList("R$ 12,00", "(3,22 km) Imec Supermercados - Centro", "6 min (2,73 km) Rua Getúlio Vargas, Jardim do Cedro");
        if (!"Mercado: imec • Bairro: Jardim do Cedro".equals(br.com.corridacerta.Alertas.message(t, "Conservas\nJardim do Cedro", "imec, STR"))) throw new AssertionError("market and district alert");
        if (br.com.corridacerta.Alertas.message(t, "Cedro Alto", "Desco") != null) throw new AssertionError("no partial-name alert");
        if (br.com.corridacerta.Alertas.message(t, "", "") != null) throw new AssertionError("empty lists");
        if (!"Bairro: centro".equals(br.com.corridacerta.Alertas.message(t, "centro", ""))) throw new AssertionError("accent/case-insensitive whole word");
    }
    public static void main(String[] a) {
        alertChecks();
        List<String> screen = Arrays.asList("R$ 10,10", "R$ 1,70/km", "(3,22 km) Av. Benjamin Constant, 3599  - Montanha", "6 min (2,73 km) R. Oscár Pedro Scherer, 338 - Planalto, Lajeado", "77Promo X Economia", "Dinheiro", "Novo", "Aceitar (5)", "OS 790695067");
        Offer o = wrong();
        RotaLegs.fix(o, screen);
        ok(!o.partial, "no longer incomplete");
        ok(Math.abs(o.pickupKm - 3.22) < 1e-9 && Math.abs(o.tripKm - 2.73) < 1e-9, "pickup 3,22 and trip 2,73");
        ok(Math.abs(o.price / (o.pickupKm + o.tripKm) - 1.6975) < 0.001, "R$1,70/km on pickup + trip");
        ok(o.tripMin == 6 && o.pickupMin == 7, "trip time kept; pickup time estimated from trip speed");
        ok(!o.kmCorrected, "no correction warning");

        o = wrong();
        RotaLegs.fix(o, Arrays.asList("R$ 10,10", "R$ 1,70/km", "3 min (265 m) Rua A", "8 min (5,68 km) Rua B", "Aceitar (5)"));
        ok(Math.abs(o.pickupKm - 0.265) < 1e-9 && o.pickupMin == 3 && o.tripMin == 8, "metres and explicit pickup minutes");

        o = wrong();
        RotaLegs.fix(o, Arrays.asList("R$ 10,10", "R$ 1,70/km", "6 min (2,73 km) Rua B", "Aceitar (5)"));
        ok(o.partial && o.tripKm == 5.94, "single leg: nothing invented");

        o = wrong();
        RotaLegs.fix(o, Arrays.asList("R$ 10,10", "R$ 1,70/km", "(9,00 km) Rua A", "6 min (2,73 km) Rua B"));
        ok(o.partial, "legs that contradict the app's R$/km are not applied");

        o = wrong();
        RotaLegs.fix(o, Arrays.asList("R$ 10,10", "R$ 1,70/km", "(1 km) A", "(2 km) parada", "6 min (2,94 km) B"));
        ok(o.partial, "three legs (stop) left to the general reader");

        o = wrong(); o.platformRsKm = Double.NaN;
        RotaLegs.fix(o, Arrays.asList("R$ 10,10", "(3,22 km) Rua A", "6 min (2,73 km) Rua B"));
        ok(!o.partial && Math.abs(o.pickupKm + o.tripKm - 5.95) < 1e-9, "works without the app's R$/km");
        RotaLegs.fix(null, null);
        System.out.println(n + " Rota77 leg checks passed");
    }
}
