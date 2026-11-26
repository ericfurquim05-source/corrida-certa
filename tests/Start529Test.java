import br.com.corridacerta.*;
import java.io.File;
import java.nio.file.Files;
import org.json.JSONObject;
/** 5.29: ajustar o início do turno ligado (26/11: começou 05:12, ligou à mão 05:51). */
public class Start529Test {
    public static void main(String[] a) throws Exception {
        File dir = Files.createTempDirectory("start").toFile();
        File f = new File(dir, "work_time_v1.json");
        long now = 1795683795401L, since = 1795683075401L, fix = since - 39 * 60000L;
        Files.write(f.toPath(), new JSONObject().put("schema", 1).put("days", new JSONObject()).put("running_since", since).toString().getBytes("UTF-8"));
        if (!Online.setStart(dir, fix, now)) throw new AssertionError("ajuste no mesmo dia");
        if (new JSONObject(new String(Files.readAllBytes(f.toPath()), "UTF-8")).getLong("running_since") != fix) throw new AssertionError("gravou");
        if (Online.setStart(dir, now + 60000, now)) throw new AssertionError("não aceita hora futura");
        if (Online.setStart(dir, now - 30L * 3600000, now)) throw new AssertionError("não aceita outro dia");
        Files.write(f.toPath(), new JSONObject().put("schema", 1).put("days", new JSONObject()).toString().getBytes("UTF-8"));
        if (Online.setStart(dir, fix, now)) throw new AssertionError("turno parado não ajusta");
        System.out.println("ok início 5.29");
    }
}
