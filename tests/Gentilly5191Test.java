import br.com.corridacerta.*;
public class Gentilly5191Test {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); }
    public static void main(String[] a) {
        // destino definido: ponto no centro de Lajeado; carro a ~5 km
        double tLat = -29.4669, tLon = -51.9613, cLat = -29.5100, cLon = -51.9613;
        check(Destino.reason(new double[]{-29.4700, -51.9613}, true, cLat, cLon, tLat, tLon) == null, "termina a 0,3 km do ponto: serve");
        check(Destino.reason(new double[]{-29.4900, -51.9613}, true, cLat, cLon, tLat, tLon) == null, "chega 2 km mais perto: serve");
        String r = Destino.reason(new double[]{-29.5400, -51.9613}, true, cLat, cLon, tLat, tLon);
        check(r != null && r.startsWith("Destino definido: termina a"), "vai pro outro lado: R$2,80/km " + r);
        check(Destino.reason(null, true, cLat, cLon, tLat, tLon) != null, "destino não achado: não aceita barato");
        check(Destino.reason(new double[]{-29.5000, -51.9613}, true, cLat, cLon, tLat, tLon) == null, "1,1 km mais perto: serve");
        check(Destino.reason(new double[]{-29.5055, -51.9613}, true, cLat, cLon, tLat, tLon) != null, "só 0,5 km mais perto: R$2,80/km");
        check(Destino.chegou(true, -29.4700, -51.9613, tLat, tLon) && !Destino.chegou(true, cLat, cLon, tLat, tLon) && !Destino.chegou(false, tLat, tLon, tLat, tLon), "desliga ao chegar");
        // OCR do km no Uber
        check(UberReader.fixKm("4 min (2,l km)").equals("4 min (2,1 km)"), UberReader.fixKm("4 min (2,l km)"));
        check(UberReader.fixKm("I2 min (3,| km) de distância").equals("12 min (3,1 km) de distância"), UberReader.fixKm("I2 min (3,| km) de distância"));
        check(UberReader.fixKm("Hotel 5 km").equals("Hotel 5 km") && UberReader.fixKm("Rua Il km").equals("Rua Il km"), "palavra não muda");
        // aceite da 99 que não pegou: toca de novo uma vez
        check(Negocia99.retryAccept(1000, 2300, 2400, false), "tela nova com a oferta ainda lá: toca de novo");
        check(!Negocia99.retryAccept(1000, 1500, 2400, false), "tela antiga (antes do aceite fazer efeito): espera");
        check(!Negocia99.retryAccept(1000, 2300, 2400, true), "só uma vez");
        check(!Negocia99.retryAccept(1000, 9000, 9000, false), "depois de 7 s não toca");
        System.out.println("ok 5.191 destino definido, km do OCR e aceite conferido (ideias da Gentilly)");
    }
}
