import br.com.corridacerta.Geo;
/** 5.13: embarque e destino lidos do texto das ofertas (Rota 77 real e 99). */
public class Geo513Test {
    public static void main(String[] a) {
        Geo.Trip r = Geo.parse("recusar r$ 17,40 r$ 2,05/km 5,0 (3,62 km) r. alfredo jaeger, 323 - olarias 12 min (4,87 km) r. saldanha marinho, 770 - centro, lajeado 77promo x economia dinhei");
        if (!r.pickup.equals("r. alfredo jaeger, 323 - olarias")) throw new AssertionError("embarque rota: [" + r.pickup + "]");
        if (!r.dest.equals("r. saldanha marinho, 770 - centro, lajeado")) throw new AssertionError("destino rota: [" + r.dest + "]");
        if (Math.abs(r.pickupKm - 3.62) > 1e-9 || r.etaMin != -1) throw new AssertionError("busca rota " + r.pickupKm + " " + r.etaMin);
        Geo.Trip n = Geo.parse("Negocia R$16,00 R$3,20/km 5,00 • 17 corridas 3 min (1,0 km) Rua Júlio de Castilhos, 500 - Centro 9 min (4,0 km) Av. Benjamin Constant, 1200 - São Cristóvão Aceitar por R$16,00");
        if (!n.pickup.equals("Rua Júlio de Castilhos, 500 - Centro")) throw new AssertionError("embarque 99: [" + n.pickup + "]");
        if (!n.dest.equals("Av. Benjamin Constant, 1200 - São Cristóvão")) throw new AssertionError("destino 99: [" + n.dest + "]");
        if (n.etaMin != 3 || Math.abs(n.pickupKm - 1.0) > 1e-9) throw new AssertionError("busca 99 " + n.etaMin + " " + n.pickupKm);
        Geo.Trip x = Geo.parse("sem distâncias aqui");
        if (!x.pickup.isEmpty() || !x.dest.isEmpty()) throw new AssertionError("vazio");
        double d = Geo.distKm(-29.4669, -51.9614, -29.4569, -51.9614);
        if (Math.abs(d - 1.11) > 0.02) throw new AssertionError("distância " + d);
        System.out.println("ok geo 5.13");
    }
}
