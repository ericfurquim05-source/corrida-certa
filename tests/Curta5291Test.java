import br.com.corridacerta.*;
import java.math.BigDecimal;
import java.util.*;
/** 5.291 (Eric, 02/01 07:32): abaixo de R$10 só aceita se pagar R$1 por minuto E R$2 por km; não passou, recusa. */
public class Curta5291Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static Negocia99.Plan plano(String preco, String busca, String viagem) { List<String> l = Arrays.asList("R$" + preco, busca, "Rua A, 10 - Centro", viagem, "Rua B, 20 - Florestal", "Negocia", "Aceitar por R$" + preco, "R$" + "11,00", "R$12,00", "R$13,00"); List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(i < 7 ? new int[]{50, 100 + i * 80, 650, 150 + i * 80} : new int[]{50 + (i - 7) * 200, 700, 200 + (i - 7) * 200, 750}); return Negocia99.planBoxes(l, b); }
    public static void main(String[] a) throws Exception {
        // o minuto e o km, busca mais viagem
        ok(Curta.minutos("3 min (0,8 km) Rua A 6 min (2,2 km) Rua B", 3.0) == 9, "99"); ok(Curta.minutos("Embarque - (1,37 km) R. São Pedro Destino - (2,38 km) 8 min R. Felipe Craide", 3.75) == 13, "Rota, minuto depois do km"); ok(Curta.minutos("R$ 9,00 sem trechos", 3) < 0 && Curta.minutos("3 min (0,8 km) 6 min (2,2 km)", 9) < 0 && Curta.minutos(null, 3) < 0, "não leu, ou é de outra oferta");
        // os dois critérios
        ok(Curta.passa(900, 3.0, 9, 200, 100), "R$9, 3 km, 9 min: passa nos dois"); ok(!Curta.passa(900, 3.0, 15, 200, 100), "o exemplo dele: R$9 em 15 minutos não"); ok(!Curta.passa(900, 5.0, 8, 200, 100), "paga o minuto, não paga o km"); ok(Curta.passa(700, 2.0, 7, 200, 100) && Curta.passa(600, 1.5, 6, 200, 100) && !Curta.passa(590, 1, 3, 200, 100), "de R$6 para cima");
        Curta.on = true; Curta.minCents = 100; Negocia99.reguaOn = true; Negocia99.so99 = true; Negocia99.neg99 = true; Negocia99.min99 = 900; Negocia99.n99Cents = 165; Negocia99.reguaCents = 165; Negocia99.curtaCents = 200; Negocia99.de99 = 130; Negocia99.picoOn = true; Negocia99.turnosOn = true; Negocia99.peakNow = false; Tempo.on = false;
        // 99: aceita, recusa, e nunca negocia abaixo de R$10
        Negocia99.Plan p = plano("7,20", "2 min (0,5 km)", "5 min (1,6 km)"); ok(p.kind == 3, "99 R$7,20 em 7 min e 2,1 km: aceita (antes a mínima era R$9): " + p.why); p = plano("9,00", "5 min (1,0 km)", "10 min (2,5 km)"); ok(p.kind == 0 && Negocia99.xReason(p.why) && Negocia99.willDismiss(900, 1.0, 3.5), "99 R$9 em 15 min: recusa: " + p.why); p = plano("8,00", "2 min (1,0 km)", "5 min (4,0 km)"); ok(p.kind == 0 && Negocia99.xReason(p.why), "R$1,60/km: recusa sem negociar: " + p.why);
        p = plano("16,50", "3 min (1,0 km)", "20 min (9,0 km)"); ok(p.kind == 3, "R$10 ou mais continua só pelo km: " + p.why); p = plano("14,00", "3 min (1,0 km)", "20 min (9,0 km)"); ok(p.kind != 3 && p.kind != 0, "R$10 ou mais ainda negocia: " + p.kind + " " + p.why);
        // Rota
        Curta.anota("Embarque - (0,71 km) R. X Destino - (1,38 km) 6 min R. Y", 2.09); ok(Negocia99.rotaOk(930, 9.30 / 2.09, false), "Rota R$9,30 em 9 min"); Curta.anota("Embarque - (1,26 km) R. X Destino - (2,26 km) 9 min R. Y", 3.52); ok(!Negocia99.rotaOk(950, 9.5 / 3.52, false), "R$2,70/km mas 14 min: não"); ok(!RotaNegociaPolicy.needs(950, new BigDecimal("3.52"), false) && RotaNegociaPolicy.needs(1500, new BigDecimal("9.5"), false), "pequena não negocia, a maior sim");
        ok(!Negocia99.rotaOk(900, 9.0 / 4.4, false) && Negocia99.rotaOk(950, 9.5 / 2.5, false), "sem o minuto lido, conta pelo km"); ok(Negocia99.rotaOk(1650, 1.65, false), "de R$10 para cima nada muda");
        // fases
        ok(Fases.padrao(1).get(Negocia99.PREF_CURTA) == 200 && Fases.padrao(2).get(Negocia99.PREF_CURTA) == 200 && Fases.padrao(3).get(Negocia99.PREF_CURTA) == 250, "R$2,00 nas fases 1 e 2"); ok(Fases.curtaNova(1, 215) == 200 && Fases.curtaNova(2, 250) == 200 && Fases.curtaNova(1, 300) == 300, "o que ele mudou com a mão fica"); System.out.println("ok 5.291");
    }
}
