import br.com.corridacerta.Compensa;
import org.json.*;
public class Compensa590Test {
    static JSONObject ride(long t, long cents, double km) throws Exception { return new JSONObject().put("state", "concluída").put("finished_at", t).put("paid_cents", cents).put("total_km", km); }
    public static void main(String[] a) throws Exception {
        JSONArray o = new JSONArray();
        o.put(ride(1000, 2250, 15)); // R$22,50 em 15 km = 1,50: saldo -7,50 -> faltam 4
        Compensa.Result r = Compensa.compute(o, 0);
        if (r.faltam != 4 || r.total != 4) throw new AssertionError("grande a 1,50 pede 4: " + r.faltam + "/" + r.total);
        o.put(ride(2000, 1000, 4)); // +R$2
        r = Compensa.compute(o, 0);
        if (r.faltam != 3 || r.feitas() != 1) throw new AssertionError("1 de 4: " + r.line());
        o.put(ride(3000, 1000, 4)); o.put(ride(4000, 1000, 4)); o.put(ride(5000, 1000, 4));
        r = Compensa.compute(o, 0);
        if (r.faltam != 0) throw new AssertionError("compensado: " + r.line());
        System.out.println("ok 5.90 compensação: " + r.line());
    }
}
