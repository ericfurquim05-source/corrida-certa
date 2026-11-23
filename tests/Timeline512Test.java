import br.com.corridacerta.DayTimeline;
import br.com.corridacerta.Online;
import org.json.*;
/** 5.12: corridas "finalizada" do Rota 77 entram no tempo do dia (caso real de 23/11: 3 do Rota + 1 da 99). */
public class Timeline512Test {
    public static void main(String[] a) throws Exception {
        java.util.Calendar k = java.util.Calendar.getInstance(); k.set(2026, 10, 23, 0, 0, 0); k.set(java.util.Calendar.MILLISECOND, 0);
        long d0 = k.getTimeInMillis(), m = 60_000L;
        JSONArray o = new JSONArray();
        o.put(new JSONObject().put("state", "concluída").put("platform", "99").put("confirmed_at", d0 + (5 * 60 + 55) * m).put("finished_at", d0 + (5 * 60 + 58) * m).put("paid_cents", 740));
        o.put(new JSONObject().put("state", "finalizada").put("platform", "rota77").put("confirmed_at", d0 + (6 * 60 + 4) * m).put("finished_at", d0 + (6 * 60 + 17) * m).put("price_cents", 1570));
        o.put(new JSONObject().put("state", "finalizada").put("platform", "rota77").put("confirmed_at", d0 + (6 * 60 + 57) * m).put("finished_at", d0 + (7 * 60 + 36) * m).put("price_cents", 1519));
        o.put(new JSONObject().put("state", "finalizada").put("platform", "rota77").put("confirmed_at", d0 + (7 * 60 + 36) * m).put("finished_at", d0 + (8 * 60 + 1) * m).put("price_cents", 1740));
        o.put(new JSONObject().put("state", "cancelada").put("platform", "rota77").put("confirmed_at", d0 + 9 * 60 * m).put("finished_at", d0 + (9 * 60 + 5) * m).put("price_cents", 900));
        DayTimeline.Day d = DayTimeline.build(new JSONObject().put("offers", o), d0);
        if (d.rides.size() != 4) throw new AssertionError("4 corridas: " + d.rides.size());
        if (d.busyMs != (3 + 13 + 39 + 25) * m) throw new AssertionError("80 min em corrida: " + d.busyMs / m);
        if (Online.working(d) != 80 * m + 4 * Online.MARGIN_MS) throw new AssertionError("trabalhando 1h30");
        if (d.incomeCents != 740 + 1570 + 1519 + 1740) throw new AssertionError("ganho");
        System.out.println("ok timeline 5.12");
    }
}
