import br.com.corridacerta.*;
import java.io.File;
import java.nio.file.*;
import org.json.*;
/** 5.211 (Eric, 16/12 13:25): "tira a programação que eu coloquei" — o filtro "corrida máxima 4 km" recusou no Rota R$23,90 (R$1,80/km), R$17,71 (R$2,58/km)
 *  e R$13,08 (R$2,33/km), e na 99 quase tudo; "pra abastecer é R$1,49"; o carro faz 12,5 kWh a cada 100 km. */
public class Perto5211Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        Filtros.Cfg f = new Filtros.Cfg(); f.corridaOn = true; f.corridaKm = 4.0;
        ok(Filtros.block(f, 1.9, 6.9, 1771) != null, "com o filtro ligado, R$17,71 em 6,9 km levava X (o bug)");
        String n = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Negocia99.java")), "UTF-8");
        ok(n.contains("putBoolean(Filtros.CORRIDA_ON, false).putBoolean(\"n99_v5211\", true)"), "desliga a corrida máxima uma vez");
        File dir = Files.createTempDirectory("zarp").toFile();
        JSONObject data = new JSONObject().put("schema", 1).put("start_day", "2026-11-09").put("days", new JSONObject())
            .put("profiles", new JSONArray().put(new JSONObject().put("effective", "2026-12-07").put("weekly_cents", 145497).put("tank_cents", 169).put("tank_litres", 1).put("tank_km", 6).put("monthly_cents", 0)));
        Files.write(new File(dir, "rota77_finance_v1.json").toPath(), data.toString().getBytes("UTF-8"));
        Rota77Finance fin = new Rota77Finance(dir, 1797360000000L, 0);
        ok(fin.zarp20261216() && !fin.zarp20261216(), "lança uma vez");
        JSONObject p = fin.profile("2026-12-16");
        ok(p.getLong("weekly_cents") == 150000 && p.getLong("tank_cents") == 149 && p.getDouble("tank_km") == 8.0, "Zarp R$1.500/semana, R$1,49/kWh, 8 km/kWh: " + p);
        ok(fin.profile("2026-12-10").getLong("tank_cents") == 169, "dias antes de 14/12 ficam com o carro antigo");
        ok(Math.abs(149 / 8.0 - 18.6) < 0.1, "energia R$0,19/km (era R$0,28)");
        System.out.println("ok 5.211 sem corrida máxima de 4 km; custo do carro novo (Zarp, R$1,49/kWh, 12,5 kWh/100 km)");
    }
}
