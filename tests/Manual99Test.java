import br.com.corridacerta.Receipt99;
import java.io.File;
import java.nio.file.Files;
public class Manual99Test {
    public static void main(String[] a) throws Exception {
        File dir = Files.createTempDirectory("m99").toFile();
        Receipt99 b = new Receipt99(dir);
        long now = 1795100000000L;
        b.observe(java.util.Arrays.asList("como foi sua corrida?", "avaliar como anonimo"), now);
        if (b.snapshot().optJSONObject("pending_rating") == null) throw new AssertionError("pending_rating");
        String id = b.manualValue(1250, now + 5000);
        org.json.JSONArray o = b.snapshot().getJSONArray("offers");
        org.json.JSONObject last = o.getJSONObject(o.length() - 1);
        if (last.optLong("paid_cents") != 1250 || !id.equals(last.optString("id"))) throw new AssertionError(last.toString());
        b.observe(java.util.Arrays.asList("como foi sua corrida?", "avaliar como anonimo"), now + 9000);
        if (b.snapshot().getJSONArray("offers").length() != o.length()) throw new AssertionError("dup");
        if (b.snapshot().optJSONObject("pending_rating") != null) throw new AssertionError("still pending");
        System.out.println("ok");
    }
}
