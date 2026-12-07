import br.com.corridacerta.VoltaCentro;
/** 5.122 (Eric, 07/12): deixou passageiro em bairro longe → a próxima oferta perto, indo pro centro, vale como volta (R$1,60) mesmo embarcando num bairro fora da lista. */
public class VoltaLonge5122Test {
    public static void main(String[] a) {
        String L = VoltaCentro.DEFAULT_LONGE, C = VoltaCentro.DEFAULT_CENTRO; long now = 1796600000000L;
        String ida = "recusar r$ 9,86 r$ 1,95 por km embarque - (1,28 km) r. a, 11 - centro destino - (3,60 km) 9 min r. ana judite pitol, 45 - moinhos d'agua, lajeado aceitar corrida";
        if (!"Moinhos d'Água".equals(VoltaCentro.farDestination(ida, L))) throw new AssertionError("destino longe: " + VoltaCentro.farDestination(ida, L));
        String prox = "recusar r$ 12,00 r$ 1,62 por km embarque - (1,10 km) r. daniela mendes da silva, 11 - bom pastor destino - (6,30 km) 12 min r. silva jardim, 371 - centro, lajeado aceitar corrida";
        if (VoltaCentro.match(prox, L, C) != null) throw new AssertionError("sem lembrar, Bom Pastor não é volta");
        String m = VoltaCentro.match(prox, L, C, "Moinhos d'Água", now - 30 * 60_000L, now);
        if (m == null || !m.contains("Moinhos")) throw new AssertionError("lembrando, é volta: " + m);
        if (VoltaCentro.match(prox, L, C, "Moinhos d'Água", now - 100 * 60_000L, now) != null) throw new AssertionError("passou 90 min");
        String longeDeNovo = prox.replace("centro, lajeado", "floresta, lajeado");
        if (VoltaCentro.match(longeDeNovo, L, C, "Moinhos d'Água", now - 10 * 60_000L, now) != null) throw new AssertionError("destino longe de novo não é volta");
        System.out.println("ok 5.122 lembra do bairro longe onde deixou o passageiro");
    }
}
