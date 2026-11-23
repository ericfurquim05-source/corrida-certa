import br.com.corridacerta.*;
import java.io.File;
import java.nio.file.Files;
import org.json.*;
/** 5.07: turno liga sozinho na primeira corrida; trabalhando = corridas + 2,5 min cada. */
public class Online507Test {
    public static void main(String[] a) throws Exception {
        File dir = Files.createTempDirectory("online").toFile();
        long now = System.currentTimeMillis();
        String day = Rota77Ledger.day(now);
        Online.rideStarted(dir, now - 60_000L);
        WorkTime wt = new WorkTime(dir);
        if (!wt.running(now)) throw new AssertionError("ligou sozinho");
        if (Online.firstRide(dir, day) != now - 60_000L) throw new AssertionError("primeira corrida");
        Online.rideStarted(dir, now - 30_000L); // segunda corrida não muda a primeira hora
        if (Online.firstRide(dir, day) != now - 60_000L) throw new AssertionError("primeira corrida mantida");
        JSONArray offers = new JSONArray();
        offers.put(new JSONObject().put("state", "concluída").put("platform", "99").put("confirmed_at", now - 3_600_000L).put("finished_at", now - 3_000_000L).put("paid_cents", 1500));
        offers.put(new JSONObject().put("state", "concluída").put("platform", "rota77").put("confirmed_at", now - 2_000_000L).put("finished_at", now - 1_400_000L).put("price_cents", 1800));
        java.util.Calendar k = java.util.Calendar.getInstance(); k.set(java.util.Calendar.HOUR_OF_DAY, 0); k.set(java.util.Calendar.MINUTE, 0); k.set(java.util.Calendar.SECOND, 0); k.set(java.util.Calendar.MILLISECOND, 0);
        DayTimeline.Day d = DayTimeline.build(new JSONObject().put("offers", offers), k.getTimeInMillis());
        long w = Online.working(d);
        if (d.rides.size() == 2 && w != 600_000L * 2 + 2 * Online.MARGIN_MS) throw new AssertionError("trabalhando: " + w);
        System.out.println("ok online 5.07");
    }
}
