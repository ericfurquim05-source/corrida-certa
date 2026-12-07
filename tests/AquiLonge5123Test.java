import br.com.corridacerta.VoltaCentro;
/** 5.123 (Eric, 07/12): onde o carro está pelo GPS (endereço do Android). Em bairro longe, a oferta perto que volta pro centro vale a partir de R$1,40. */
public class AquiLonge5123Test {
    public static void main(String[] a) {
        String L = VoltaCentro.DEFAULT_LONGE, C = VoltaCentro.DEFAULT_CENTRO;
        if (!"Planalto".equals(VoltaCentro.hereFar("Planalto, Lajeado, R. Tal, 120 - Planalto, Lajeado - RS, 95900-000, Brasil", L))) throw new AssertionError("Planalto");
        if (!"Moinhos d'Água".equals(VoltaCentro.hereFar("Moinhos d'Água, Lajeado, R. Ana Judite Pitol, 45 - Moinhos d'Água, Lajeado - RS", L))) throw new AssertionError("Moinhos d'Água");
        if (VoltaCentro.hereFar("Moinhos, Lajeado, R. X, 10 - Moinhos, Lajeado - RS", L) != null) throw new AssertionError("Moinhos (central) não é longe");
        if (VoltaCentro.hereFar("Centro, Lajeado, R. Júlio de Castilhos, 500 - Centro, Lajeado - RS", L) != null) throw new AssertionError("Centro");
        if (!"Estrela".equals(VoltaCentro.hereFar("Centro, Estrela, R. Isidoro Schun, 169 - Centro, Estrela - RS", L))) throw new AssertionError("Estrela cidade");
        if (VoltaCentro.hereFar("Passo Estrela, Cruzeiro do Sul, R. da Divisa - Passo Estrela, Cruzeiro do Sul - RS", L) != null) throw new AssertionError("Passo Estrela não é Estrela");
        long now = 1796600000000L;
        String prox = "recusar r$ 12,00 r$ 1,45 por km embarque - (0,90 km) r. daniela mendes da silva, 11 - bom pastor destino - (6,30 km) 12 min r. silva jardim, 371 - centro, lajeado aceitar corrida";
        String m = VoltaCentro.match(prox, L, C, VoltaCentro.hereFar("Planalto, Lajeado", L), now, now);
        if (m == null || !m.contains("Planalto")) throw new AssertionError("volta do Planalto: " + m);
        System.out.println("ok 5.123 bairro pelo GPS: longe/central, Estrela cidade, Passo Estrela não");
    }
}
