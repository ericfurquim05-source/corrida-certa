import br.com.corridacerta.*;
import java.nio.file.*;
/** 5.209 (Eric, 16/12 06:55): "corrida com parada não precisa aceitar nenhuma" (99 e Rota); "passou de 3 km de busca não pega". */
public class Busca5209Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        ok(Paradas.block("1 parada(s) R$40,00", 4000, 8.0) != null, "parada: recusa mesmo a R$5/km");
        Filtros.Cfg f = new Filtros.Cfg(); f.buscaOn = true;
        ok(f.buscaKm == 3.0, "busca máxima 3,0 km");
        ok(Filtros.block(f, 3.2, 12, 3000) != null && Filtros.block(f, 2.9, 12, 3000) == null, "busca 3,2 km recusa; 2,9 passa");
        String n = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Negocia99.java")), "UTF-8");
        ok(n.contains("putBoolean(Filtros.BUSCA_ON, true).putInt(Filtros.BUSCA_KM, Filtros.BUSCA_DEFAULT)"), "liga a busca máxima uma vez");
        String r = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Rota77Acceptor.java")), "UTF-8");
        int filt = r.indexOf("Paradas.block(lastRaw"), gate = r.indexOf("if(Negocia99.reguaOn){boolean ok=Negocia99.rotaCorridaoOk");
        ok(filt > 0 && gate > filt, "Rota: régua única depois da busca e da parada (antes pulava os dois)");
        ok(r.contains("if(Negocia99.reguaOn){if(Paradas.count(lastRaw)>0)"), "Rota sem km lido: parada recusa");
        System.out.println("ok 5.209 parada recusa sempre; busca máx 3 km; Rota respeita os dois");
    }
}
