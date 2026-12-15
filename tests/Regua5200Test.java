import br.com.corridacerta.*;
import java.nio.file.*;
public class Regua5200Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        // 15/12 11:59: "corrida mínima R$10, mínimo no km rodado 2,20, pra longe, pra perto, pra tudo"; Rota "só corridão, 20, 30 pila"
        Negocia99.reguaOn = true; Negocia99.applyRegua();
        ok(Negocia99.reguaOk(1100, 5.0), "R$11 em 5 km (R$2,20/km) aceita");
        ok(!Negocia99.reguaOk(1090, 5.0), "R$10,90 em 5 km (R$2,18/km) não");
        ok(!Negocia99.reguaOk(950, 3.0), "R$9,50 abaixo da mínima de R$10 não, nem a R$3,17/km");
        ok(!Negocia99.reguaOk(4000, 25.0), "corrida longa a R$1,60/km não (pra longe também R$2,20)");
        long[] fw = Negocia99.fixedWant(2000, 0.5, 8.0, "");
        ok(fw[0] == 1760 && fw[1] == 220, "valor fixo e Uber: 8 km pede R$17,60 a R$2,20/km: " + fw[0] + " " + fw[1]);
        ok(Negocia99.fixedWant(800, 0.3, 2.0, "")[0] == 1000, "curtinha pede a mínima de R$10");
        ok(Negocia99.rateFor(0.3) == 220 && Negocia99.rateFor(4.0, 3000) == 220 && Negocia99.minCents == 1000, "perto, longe, pequena ou grande: R$2,20 e R$10");
        ok(Negocia99.picoRateCents == 220 && Negocia99.foraRateCents == 220 && Negocia99.picoMinCents == 1000, "pico e fora do pico iguais");
        ok(!Negocia99.encaixeOn && !Tempo.on && !Negocia99.analisaOn, "sem encaixe, sem regra por tempo e sem 'analise' falado");
        ok(Negocia99.rotaCorridaoOk(2500, 2.30), "Rota R$25 a R$2,30/km aceita");
        ok(!Negocia99.rotaCorridaoOk(1800, 3.00), "Rota R$18 não é corridão");
        ok(!Negocia99.rotaCorridaoOk(3000, 2.10), "Rota R$30 a R$2,10/km não");
        ok(!Negocia99.rotaCorridaoOk(3000, Double.NaN), "Rota sem R$/km não");
        String ac = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Rota77Acceptor.java")), "UTF-8");
        ok(ac.contains("if(Negocia99.reguaOn){boolean ok=Negocia99.rotaCorridaoOk(fare,rate)") && ac.contains("hardRefuse=!ok"), "Rota: corridão ou Recusar");
        String rn = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/RotaNegociator.java")), "UTF-8");
        ok(rn.contains("if(Negocia99.reguaOn){phase=0;blocked=false;"), "Rota não negocia na régua única");
        String n = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Negocia99.java")), "UTF-8");
        ok(n.contains("if (reguaOn) { Plan u = planRest2("), "99 decide só pela régua");
        ok(n.contains("return !reguaOn && offer >= SHORT_OK_MIN_CENTS"), "sem corridinha abaixo de R$10");
        String pn = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Painel.java")), "UTF-8");
        ok(pn.contains("Negocia99.setRegua(this, x)"), "botão no painel");
        Negocia99.reguaOn = false;
        System.out.println("ok 5.200 régua única R$10 e R$2,20/km; Rota só corridão");
    }
}
