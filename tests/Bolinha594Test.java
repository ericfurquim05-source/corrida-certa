import br.com.corridacerta.BubbleFace;
import br.com.corridacerta.Compensa;
public class Bolinha594Test {
    public static void main(String[] a) throws Exception {
        Compensa.Result r = new Compensa.Result();
        if (!"R$".equals(BubbleFace.label(r))) throw new AssertionError("sem corrida: R$");
        Compensa.dayTotals(r, 29327, 136.77); // 17:14 do Eric: R$293,27 em 136,8 km = 2,14 -> em dia
        if (!"✓".equals(BubbleFace.label(r))) throw new AssertionError("em dia: " + r.line());
        Compensa.Result s = new Compensa.Result(); Compensa.dayTotals(s, 26000, 136.77); // 1,90/km: falta R$27,22 -> 18
        s.total = Compensa.episode(0, s.faltam);
        if (!"-27".equals(BubbleFace.label(s)) || s.faltam != 18) throw new AssertionError("5.105: com 18 corridinhas mostra -27 (reais): " + BubbleFace.label(s));
        // episódio: começa em 6, piora para 8, melhora (mantém 8), zera em dia
        int ep = Compensa.episode(0, 6); ep = Compensa.episode(ep, 8); ep = Compensa.episode(ep, 5);
        if (ep != 8) throw new AssertionError("de 8: " + ep);
        if (Compensa.episode(ep, 0) != 0) throw new AssertionError("zera em dia");
        System.out.println("ok 5.94 bolinha: " + BubbleFace.label(s));
    }
}
