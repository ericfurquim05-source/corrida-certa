import br.com.corridacerta.Negocia99;
import br.com.corridacerta.VoltaCentro;
import java.util.*;
/** 5.124 (Eric, 07/12 07:18): buscar em São Bento e terminar na Hidráulica é corrida boa. Fora do pico, destino central aceita a partir de R$1,60/km
 *  (até corrida pequena); a voz diz o motivo. Hidráulica é central; Santo Antônio e Jardim do Cedro são longe. */
public class Centro5124Test {
    static Negocia99.Plan plan(long offer, double pick, double trip, String from, String to, boolean peak) {
        Negocia99.picoOn = true; Negocia99.turnosOn = true; Negocia99.peakNow = peak; Negocia99.idleNow = false; Negocia99.inTrip = false; Negocia99.morningNow = !peak;
        Negocia99.picoRateCents = 240; Negocia99.picoMinCents = 1000; Negocia99.minCents = peak ? 1000 : 900; Negocia99.foraRateCents = 150; Negocia99.foraMinCents = 900; Negocia99.foraLongFareCents = 1500; Negocia99.foraShortRateCents = 170;
        Negocia99.rateCents = 185; Negocia99.smallRateCents = 185; Negocia99.nearRateCents = 185; Negocia99.nearMinCents = 1000; Negocia99.manhaRateCents = 150; Negocia99.manhaMinCents = 900; Negocia99.maxRaisePct = 100; Negocia99.nearKm = 1.5;
        Negocia99.encaixeOn = false; Negocia99.maiorPerto = true; Negocia99.picoNegFromCents = 170;
        String p = String.format(Locale.ROOT, "R$%d,%02d", offer / 100, offer % 100), k1 = String.format(new Locale("pt", "BR"), "%.1f", pick), k2 = String.format(new Locale("pt", "BR"), "%.1f", trip);
        List<String> l = Arrays.asList(p, "Dinheiro", "6 min (" + k1 + " km)", "Rua A, 10 - " + from, "9 min (" + k2 + " km)", "Rua B, 20 - " + to + ", Lajeado", "Aceitar");
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(new int[]{0, i * 100, 800, i * 100 + 60});
        return Negocia99.planAll(l, b).get(0);
    }
    public static void main(String[] a) {
        VoltaCentro.simDefaults = true;
        Negocia99.Plan p = plan(1300, 3.5, 4.5, "São Bento", "Hidráulica", false); // R$13 em 8 km = R$1,63/km
        if (p.kind != 3 || !p.why.contains("termina em Hidráulica")) throw new AssertionError("São Bento → Hidráulica a R$1,63 aceita: " + p.why);
        if (!"termina em Hidráulica".equals(VoltaCentro.spoken(p.why))) throw new AssertionError("voz: " + VoltaCentro.spoken(p.why));
        p = plan(1300, 3.5, 4.5, "Centro", "Bom Pastor", false); // destino médio: precisa R$1,70
        if (p.kind == 3) throw new AssertionError("Bom Pastor a R$1,63 não aceita: " + p.why);
        p = plan(1300, 3.5, 4.5, "Centro", "Santo Antônio", false);
        if (p.kind == 3) throw new AssertionError("Santo Antônio é longe (R$1,90): " + p.why);
        p = plan(1300, 3.5, 4.5, "São Bento", "Hidráulica", true);
        if (p.kind == 3) throw new AssertionError("no pico vale a regra do pico: " + p.why);
        if (!"de São Bento pro Centro".equals(VoltaCentro.spoken("aceitar R$12 [volta pro centro: São Bento → Centro]"))) throw new AssertionError("voz volta: " + VoltaCentro.spoken("aceitar R$12 [volta pro centro: São Bento → Centro]"));
        if (!"de Planalto pro Centro".equals(VoltaCentro.spoken("volta pro centro: você está em Planalto → Centro"))) throw new AssertionError("voz gps");
        String lst = VoltaCentro.withNames("Floresta\nNações", "Santo Antônio", "Nações");
        if (!lst.equals("Floresta\nNações\nSanto Antônio")) throw new AssertionError("lista: " + lst);
        System.out.println("ok 5.124 destino central fora do pico a partir de R$1,60/km, com o motivo na voz");
    }
}
