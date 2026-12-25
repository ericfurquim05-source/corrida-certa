import br.com.corridacerta.*;
import java.nio.file.*;
import org.json.JSONObject;
/** 5.237 (Eric, 24/12 20:55): atualizar pelo botão do app, no mesmo projeto do GitHub. */
public class Atualiza5237Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String j(long c, String url) { return "{\"versionCode\":" + c + ",\"versionName\":\"x\",\"url\":\"" + url + "\"}"; }
    public static void main(String[] a) throws Exception {
        String g = "https://raw.githubusercontent.com/ericfurquim05-source/corrida-certa/apk-rota77/CorridaCerta_Rota77.apk?v=364", k = "https://github.com/ericfurquim05-source/corrida-certa-apk/releases/download/v1/CorridaCerta.apk";
        ok(Updater.best(j(364, g), null).optLong("versionCode") == 364, "canal novo sozinho");
        ok(Updater.best(null, j(365, k)).optLong("versionCode") == 365, "projeto fechado: usa o outro canal");
        ok(Updater.best(j(364, g), j(370, k)).optLong("versionCode") == 370, "vale a mais nova");
        ok(Updater.best(null, null) == null && Updater.best("404: Not Found", "lixo") == null, "fora do ar: não faz nada");
        ok(Updater.best(j(999, "https://site-estranho.com/CorridaCerta.apk"), null) == null && !Updater.allowed("https://github.com/outro/corrida-certa/x.apk") && !Updater.allowed(null), "só instala do GitHub dele");
        Process p = new ProcessBuilder("python3", "tools/version_json.py", "5.237: teste com \"aspas\"").redirectErrorStream(true).start();
        java.util.Scanner s = new java.util.Scanner(p.getInputStream(), "UTF-8").useDelimiter("\\A"); JSONObject o = Updater.best(s.hasNext() ? s.next() : ""); p.waitFor();
        String y = new String(Files.readAllBytes(Paths.get("apktool/apktool.yml")), "UTF-8");
        ok(o != null && y.contains("versionCode: '" + o.optLong("versionCode") + "'") && y.contains("versionName: '" + o.optString("versionName") + "'") && o.optString("notes").equals("teste com \"aspas\""), "version.json do GitHub serve pro app: " + o);
        String w = new String(Files.readAllBytes(Paths.get(".github/workflows/build-rota77.yml")), "UTF-8");
        ok(w.contains("tools/version_json.py") && w.contains("job.status") && w.contains("FETCH_HEAD:$f"), "versão que falha nos testes não vai pro botão");
        System.out.println("ok 5.237");
    }
}
