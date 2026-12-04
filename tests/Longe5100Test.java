import br.com.corridacerta.VoltaCentro;
public class Longe5100Test {
    public static void main(String[] a) {
        String L = VoltaCentro.DEFAULT_LONGE;
        // 04/12 16:35: Centro -> Olarias a R$1,68/km (corrida grande, aceita pela regra de R$1,50)
        String olarias = "recusar r$ 17,10 r$ 1,68 por km 5,0 1.1x embarque - (4,79 km) r. saldanha marinho, 167 - centro destino - (5,36 km) 10 min r. venancio aires, 320 - olarias, lajeado 77promo x economia pix aceitar corrida #800348589";
        if (!"Olarias".equals(VoltaCentro.farDestination(olarias, L))) throw new AssertionError("destino Olarias: " + VoltaCentro.farDestination(olarias, L));
        // 04/12 11:45: Centenário -> Centro (volta pro centro): destino não é longe
        String volta = "recusar ver rota r$ 20,41 r$ 1,71 por km 5,0 1.1x embarque - (5,39 km) r. albino wolf, 665 - centenario destino - (6,54 km) 12 min imec supermercados, r. julio de castilhos, 1157 - centro, lajeado 77promo x economia dinheiro aceitar";
        if (VoltaCentro.farDestination(volta, L) != null) throw new AssertionError("volta pro centro não é destino longe");
        // Campestre
        String camp = "recusar r$ 16,49 r$ 1,75/km 1.3x 5,0 (5,29 km) r. julio de castilhos, 868 - centro 9 min (4,15 km) renan padilha barbearia, r. paul harris, 390 - campestre, lajeado 77promo x economia pix aceitar os 800383068";
        if (!"Campestre".equals(VoltaCentro.farDestination(camp, L))) throw new AssertionError("destino Campestre");
        System.out.println("ok 5.100 destino longe a R$1,90");
    }
}
