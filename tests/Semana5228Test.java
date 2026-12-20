import br.com.corridacerta.*;
/** 5.228 (diag 20/12 19:49): Uber "hoje" lido como R$996 e R$1.152 (era a semana) e direção boa mandando 4,8 km (8 km de rua) pro Barra. */
public class Semana5228Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) {
        ok(Ganhos.pareceSemana(99610, -1, 11), "R$996 de manhã: semana");
        ok(Ganhos.pareceSemana(115251, 34200, 18), "R$1.152: semana");
        ok(Ganhos.pareceSemana(80100, 79000, 20), "acima de R$800 num dia: semana");
        ok(Ganhos.pareceSemana(45000, 4000, 15), "pulou R$410 de uma vez: semana");
        ok(!Ganhos.pareceSemana(34200, 31000, 18), "dia normal subindo: grava");
        ok(!Ganhos.pareceSemana(56007, 52000, 23), "o dia de R$560 (18/12) continua valendo");
        ok(!Ganhos.pareceSemana(17200, -1, 10), "R$172 às 10h na primeira leitura: grava");
        ok(Ganhos.pareceSemana(30000, -1, 8), "R$300 às 8h na primeira leitura: semana");
        long t = 1_800_000_000_000L, m = 60_000L;
        ok(!PoaGuia.falar(true, true, false, 4.8, 60 * m, "Barra Shopping Sul", "", 0, t), "Ipanema → Barra (4,8 km reto, 8 de rua): não manda mais");
        ok(PoaGuia.falar(true, true, false, 3.0, 60 * m, "Barra Shopping Sul", "", 0, t), "3 km: pode sugerir");
        System.out.println("ok 5.228 Uber semana não vira dia; direção boa só perto");
    }
}
