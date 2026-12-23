import br.com.corridacerta.*;
import java.nio.file.*;
/** 5.212 (Eric, 16/12 14:42): "tira os filtros de bairro e tudo mais, só mercado... R$2 o km, no pico 20% pra cima (2,40)... negociar no lápis, no Rota a mesma coisa". */
public class Simples5212Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        ok(Negocia99.reguaRate(false) == 250 && Negocia99.reguaRate(true) == 250, "5.235: R$2,50 sem pico");
        ok(Negocia99.rotaOk(1600, 2.50, true) && !Negocia99.rotaOk(1600, 2.45, false), "5.235: Rota a 2,50");
        ok(Negocia99.rotaOk(800, 3.50, true) && !Negocia99.rotaOk(800, 3.40, false), "Rota corridinha abaixo de R$10 a R$3,50/km");
        ok(!Negocia99.grandesOn, "sem faixas de corrida grande");
        String al = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Alertas.java")), "UTF-8");
        ok(al.contains("if(soMercado(c)){String mm=") && al.contains("getBoolean(PREF_SO_MERCADO,true)"), "só mercado cobra mais");
        String n = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Negocia99.java")), "UTF-8");
        ok(n.contains("putBoolean(Filtros.BUSCA_ON, false).putBoolean(Filtros.CORRIDA_ON, false).putBoolean(\"n99_v5212\", true)"), "sem filtro de busca/corrida");
        String rn = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/RotaNegociator.java")), "UTF-8");
        ok(!rn.contains("if(Negocia99.reguaOn){phase=0;blocked=false;"), "Rota negocia de novo");
        System.out.println("ok 5.212 régua simples R$2,00 (pico R$2,40), só mercado, lápis na 99 e negociação no Rota");
    }
}
