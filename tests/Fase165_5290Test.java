import br.com.corridacerta.*;
import java.util.*;
/** 5.290 (Eric, 02/01 07:27): a fase 1 aceita a partir de R$1,65/km, não R$1,50. */
public class Fase165_5290Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        Map<String, Integer> n = Fases.padrao(1); ok(n.get(Negocia99.PREF_ROTA) == 165 && n.get(Negocia99.PREF_99) == 165 && n.get(Negocia99.PREF_CURTA) == 200 && n.get(Negocia99.PREF_DE99) == 130 && Fases.padrao(2).get(Negocia99.PREF_DE99) == 160 && Fases.padrao(3).get(Negocia99.PREF_ROTA) == 250, "fase 1 nova, 2 e 3 iguais: " + n);
        Map<String, Integer> v = new LinkedHashMap<>(n); v.put(Negocia99.PREF_ROTA, 150); v.put(Negocia99.PREF_99, 150); v.put(Negocia99.PREF_CURTA, 200); v.put(Negocia99.PREF_DE99, 120); for (String k : new ArrayList<>(v.keySet())) if (v.get(k) == 165) v.put(k, 150); else if (v.get(k) == 130) v.put(k, 120);
        ok(Fases.sobe(v).equals(n), "valores antigos sobem: " + Fases.sobe(v)); v.put(Negocia99.PREF_99, 180); ok(Fases.sobe(v).get(Negocia99.PREF_99) == 180 && Fases.sobe(v).get(Negocia99.PREF_ROTA) == 165, "o que ele mudou com a mão fica"); ok(Fases.sobe(n).equals(n), "duas vezes não muda"); ok(Fases.perto(165) == 1, "continua fase 1");
        Negocia99.reguaOn = true; Negocia99.reguaCents = 165; Negocia99.n99Cents = 165; Negocia99.so99 = true; ok(Negocia99.n99Ok(1650, 10) && !Negocia99.n99Ok(1600, 10) && Negocia99.rotaOk(1650, 1.65, false) && !Negocia99.rotaOk(1600, 1.60, false), "R$1,60 não entra, R$1,65 entra"); System.out.println("ok 5.290");
    }
}
