import br.com.corridacerta.Alertas;
/** 5.52: locais perigosos pelo bairro do endereço, com cidade para não confundir. */
public class Danger552Test {
    public static void main(String[] a) {
        String L = Alertas.DEFAULT_PERIGOSOS;
        String t1 = "Negocia • Dinheiro R$22,40 4,9 • 300 corridas 6 min (2,1 km) Av. Guilherme Schell, 1200 - Centro, Canoas 25 min (14,2 km) Estr. João Antônio da Silveira, 3000 - Restinga, Porto Alegre Aceitar por R$22,40";
        if (Alertas.dangerMatch(t1, L) == null) throw new AssertionError("destino na Restinga");
        String t2 = "R$18,00 5 min (1,8 km) Av. Farrapos, 2000 - Floresta, Porto Alegre 12 min (6,0 km) R. Dona Laura, 100 - Rio Branco, Porto Alegre Aceitar";
        if (Alertas.dangerMatch(t2, L) != null) throw new AssertionError("Av. Farrapos é rua, não o bairro: " + Alertas.dangerMatch(t2, L));
        String t3 = "R$15,00 4 min (1,2 km) R. Ipiranga, 50 - Guajuviras, Canoas 10 min (5,1 km) R. Brasil, 10 - Centro, Esteio Aceitar";
        if (!"Guajuviras (Canoas)".equals(Alertas.dangerMatch(t3, L))) throw new AssertionError("embarque Guajuviras");
        String t4 = "R$15,00 (1,2 km) R. A, 50 - Liberdade, Esteio 10 min (5,1 km) R. B, 10 - Centro, Esteio Aceitar";
        if (Alertas.dangerMatch(t4, L) != null) throw new AssertionError("Liberdade de Esteio não é a de Novo Hamburgo");
        String t5 = "recusar r$ 30,00 r$ 2,00/km (2,0 km) r. x, 10 - santa tereza 13 min (13 km) r. y, 5 - centro historico aceitar";
        if (Alertas.dangerMatch(t5, L) == null) throw new AssertionError("sem cidade: conta (segurança)");
        System.out.println("ok locais perigosos 5.52");
    }
}
