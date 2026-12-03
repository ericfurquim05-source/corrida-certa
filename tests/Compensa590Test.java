import br.com.corridacerta.Compensa;
import org.json.*;
public class Compensa590Test {
    static JSONObject ride(long t, long cents, double km) throws Exception { return new JSONObject().put("state", "concluída").put("finished_at", t).put("paid_cents", cents).put("total_km", km); }
    public static void main(String[] a) throws Exception {
        JSONArray o = new JSONArray();
        o.put(ride(1000, 2250, 15)); // R$22,50 em 15 km = 1,50: saldo -9,00 -> faltam 6 (R$1,60 cada)
        Compensa.Result r = Compensa.compute(o, 0);
        if (r.faltam != 6 || r.total != 6) throw new AssertionError("grande a 1,50 pede 6: " + r.faltam + "/" + r.total);
        o.put(ride(2000, 1000, 4)); // +R$1,60
        r = Compensa.compute(o, 0);
        if (r.faltam != 5 || r.feitas() != 1) throw new AssertionError("1 de 6: " + r.line());
        for (int i = 3; i <= 7; i++) o.put(ride(i * 1000, 1000, 4));
        r = Compensa.compute(o, 0);
        if (r.faltam != 0) throw new AssertionError("compensado: " + r.line());
        System.out.println("ok 5.90 compensação: " + r.line());
    }
}
