import br.com.corridacerta.*;
import java.util.Calendar;
/** 5.226 (Eric, 20/12 17:48: "tocou direção boa aeroporto... não tá nem tocando corrida, o bagulho tá viajando"): falou "Aeroporto" 4x em 2 h estando na Cavalhada (12 km). */
public class Poa5226Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) {
        double cavLat = -30.1015, cavLon = -51.2280; // Cavalhada (zona sul)
        PoaGuia.Hub h = PoaGuia.perto(Calendar.SUNDAY, 17, cavLat, cavLon);
        ok(h == PoaGuia.BARRA, "domingo 17h na Cavalhada: Barra Shopping (perto), não o aeroporto a 12 km -> " + h.name);
        ok(Geo.distKm(cavLat, cavLon, h.lat, h.lon) < 5, "ponto perto");
        ok(PoaGuia.perto(Calendar.SUNDAY, 17, -30.0050, -51.1700) == PoaGuia.AERO, "perto do aeroporto: aeroporto");
        ok(PoaGuia.sugestao(Calendar.SUNDAY, 18) == PoaGuia.AERO, "o principal da hora continua o mesmo");
        long t = 1_800_000_000_000L, m = 60_000L;
        ok(!PoaGuia.falar(true, true, false, 6, 5 * m, "Barra Shopping Sul", "", 0, t), "teve oferta há 5 min: fica onde está, não fala");
        ok(PoaGuia.falar(true, true, false, 6, 16 * m, "Barra Shopping Sul", "", 0, t), "15 min seco: sugere");
        ok(!PoaGuia.falar(true, true, false, 12.5, 60 * m, "Aeroporto", "", 0, t), "mais de 9 km: não manda (era o caso de hoje)");
        ok(!PoaGuia.falar(true, true, false, 6, 60 * m, "Aeroporto", "Aeroporto", t - 40 * m, t), "mesmo ponto: não repete em 1 h (hoje repetiu a cada 20 min)");
        ok(PoaGuia.falar(true, true, false, 6, 90 * m, "Aeroporto", "Aeroporto", t - 61 * m, t), "depois de 1 h pode lembrar");
        ok(!PoaGuia.falar(true, true, false, 6, 60 * m, "Iguatemi e Bourbon Country", "Aeroporto", t - 10 * m, t), "outro ponto: no mínimo 20 min depois");
        ok(PoaGuia.frase(PoaGuia.BARRA).startsWith("Parado aqui? Sugestão:"), "a voz deixa claro que é sugestão, não corrida vista");
        for (int d = 1; d <= 7; d++) for (int hr = 0; hr < 24; hr++) for (PoaGuia.Hub x : PoaGuia.opcoes(d, hr)) ok(PoaGuia.inPoa(x.lat, x.lon), "pontos dentro de POA");
        System.out.println("ok 5.226 direção boa: perto, só com o lugar seco, sem repetir");
    }
}
