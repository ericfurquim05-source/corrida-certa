import br.com.corridacerta.*;
import java.nio.file.*;
public class Regua5201Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        // 15/12 12:25: "recusa tudo abaixo de R$2,10 km rodado a partir de R$10; abaixo de 10 tem que pagar R$3 o km; pico só acima de 2,60, 2,80; negocia o que for viável (começa no 1,50)"
        Negocia99.reguaOn = true; Negocia99.so99 = false; Negocia99.picoOn = false; Negocia99.peakNow = false; Negocia99.applyRegua();
        ok(Negocia99.reguaOk(1000, 5.0), "R$10 em 5 km (R$2,00/km) aceita (5.212)");
        ok(!Negocia99.reguaOk(1040, 5.3), "R$10,40 em 5,3 km (R$1,96/km) não");
        ok(Negocia99.reguaOk(750, 2.5), "corridinha R$7,50 em 2,5 km (R$3,00/km) aceita");
        ok(!Negocia99.reguaOk(750, 2.6), "R$7,50 em 2,6 km (R$2,88/km) não");
        ok(!Negocia99.reguaOk(550, 1.0), "abaixo de R$6 não, nem a R$5,50/km");
        ok(Negocia99.reguaOk(2000, 10.0, true) && !Negocia99.reguaOk(1900, 10.0, true), "5.215: sem régua de pico, R$2,00/km");
        ok(Negocia99.reguaOk(4000, 20.0) && !Negocia99.reguaOk(3900, 20.0), "longa também R$2,00/km");
        long[] fw = Negocia99.fixedWant(2000, 0.5, 8.0, "");
        ok(fw[0] == 1600 && fw[1] == 200, "valor fixo e Uber: 8 km pede R$16,00: " + fw[0] + " " + fw[1]);
        ok(Negocia99.fixedWant(800, 0.3, 2.0, "")[0] == 800, "corridinha R$8 em 2 km (R$4/km) passa");
        ok(Negocia99.fixedWant(800, 0.3, 3.0, "")[0] == 1000, "R$8 em 3 km (R$2,67/km) pede R$10");
        ok(Negocia99.rateFor(0.3) == 200 && Negocia99.rateFor(4.0, 3000) == 200 && Negocia99.minCents == 1000, "perto, longe, pequena ou grande: R$2,00 e R$10");
        ok(!Negocia99.curtaRuim(750, 2.5) && Negocia99.curtaRuim(750, 3.0), "corridinha pela régua de R$3,00/km");
        ok(Negocia99.curtaNeed(2.8) == 840, "corridinha de 2,8 km pede R$8,40: " + Negocia99.curtaNeed(2.8));
        ok(!Negocia99.willDismiss(800, 1.0, 5.0) && Negocia99.willDismiss(700, 1.0, 5.0), "R$8 em 5 km (R$1,60/km) ainda negocia; R$7 (R$1,40/km) recusa");
        ok(!Negocia99.encaixeOn && !Tempo.on && !Negocia99.analisaOn, "sem encaixe, sem regra por tempo e sem 'analise' falado");
        Negocia99.picoOn = true; Negocia99.peakNow = true; Negocia99.applyRegua();
        ok(Negocia99.rateFor(3.0, 3000) == 200 && Negocia99.fixedWant(3000, 1.0, 10.0, "")[0] == 2000, "5.215: no pico também R$2,00/km");
        ok(Negocia99.fixedWant(900, 0.3, 2.5, "")[0] == 900, "no pico a corridinha a R$3,60/km passa");
        Negocia99.picoOn = false; Negocia99.peakNow = false; Negocia99.applyRegua();
        ok(Negocia99.rotaCorridaoOk(2500, 2.00) && Negocia99.rotaCorridaoOk(900, 3.00) && !Negocia99.rotaCorridaoOk(1900, 1.85) && !Negocia99.rotaCorridaoOk(3000, Double.NaN), "Rota (5.212: R$10+ a 2,00; corridinha a 3,00)");
        String ac = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Rota77Acceptor.java")), "UTF-8");
        ok(ac.contains("if(Negocia99.reguaOn){boolean ok=Negocia99.rotaCorridaoOk(fare,rate)") && ac.contains("hardRefuse=!ok&&(Double.isNaN(rate)||rate<1.5)"), "Rota: régua; abaixo de R$1,50/km Recusar, entre negocia");
        String rn = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/RotaNegociator.java")), "UTF-8");
        ok(!rn.contains("if(Negocia99.reguaOn){phase=0;blocked=false;"), "5.212: Rota negocia na régua única");
        String pn = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Painel.java")), "UTF-8");
        ok(pn.contains("Negocia99.setRegua(this, x)"), "botão no painel");
        Negocia99.reguaOn = false;
        System.out.println("ok 5.201 régua R$2,10 (pico R$2,70), corridinha R$3,00/km, negocia a partir de R$1,50/km");
    }
}
