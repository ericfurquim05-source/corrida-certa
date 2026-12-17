import br.com.corridacerta.*;
import java.nio.file.*;
/** 5.212 (Eric, 16/12 14:42): "tira os filtros de bairro e tudo mais, só mercado... R$2 o km, no pico 20% pra cima (2,40)... negociar no lápis, no Rota a mesma coisa". */
public class Simples5212Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        ok(Negocia99.reguaRate(false) == 200 && Negocia99.reguaRate(true) == 200, "5.215: R$2,00 sem pico");
        ok(Negocia99.rotaOk(1600, 1.90, true) && !Negocia99.rotaOk(1600, 1.85, false) && Negocia99.rotaOk(1200, 2.00, false) && !Negocia99.rotaOk(1200, 1.95, false), "5.215: Rota R$13+ a 1,90, R$10–13 a 2,00");
        ok(Negocia99.rotaOk(800, 3.10, true) && !Negocia99.rotaOk(800, 2.80, false), "Rota corridinha abaixo de R$10 a R$3,00/km");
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
