import br.com.corridacerta.*;
import java.util.*;
import org.json.*;
/** 5.263 (Eric, 29/12 14:21): passageiro a até 1 km e oferta dentro do R$1,50: toca no 3º valor da 99. */
public class Terceira5263Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static Negocia99.Plan plan(String of, String k1, String k2, boolean neg, String... chips) {
        List<String> l = new ArrayList<>(Arrays.asList((neg ? "Negocia • " : "") + "Pgto. no app", of, "4,89 • 187 corridas", "2 min (" + k1 + ")", "Rua A, 10 - Centro", "9 min (" + k2 + ")", "Rua B, 20 - Americano, Lajeado", neg ? "Aceitar por " + of : "Aceitar")); l.addAll(Arrays.asList(chips));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(i < 8 ? new int[]{0, i * 100, 800, i * 100 + 60} : new int[]{(i - 8) * 260, 900, (i - 8) * 260 + 220, 960});
        return Negocia99.terceira(Negocia99.barrinha(Negocia99.planAll(l, b).get(0)), neg);
    }
    public static void main(String[] z) throws Exception {
        Negocia99.reguaOn = true; Negocia99.so99 = true; Negocia99.neg99 = true; Negocia99.n99Cents = 150; Negocia99.reguaCents = 150; Negocia99.curtaCents = 200; Negocia99.min99 = 900; Negocia99.de99 = 120; Negocia99.barsOn = false; Negocia99.maxRaisePct = 100; Negocia99.picoOn = false; Negocia99.peakNow = false; Negocia99.mediaRateCents = 0; Negocia99.applyRegua(); Negocia99.idleNow = false; Negocia99.inTrip = false; Negocia99.terceiraOn = true;
        String[] c = {"R$10,70", "R$11,00", "R$11,20"};
        Negocia99.Plan p = plan("R$10,20", "600 m", "4,9 km", true, c); ok(p.kind == 1 && p.cents == 1120 && p.box[0] > 520 && p.box[1] > 890 && p.offerCents == 1020 && p.why.startsWith("3ª oferta"), "perto: 3º valor: " + p.kind + " " + p.cents + " " + p.why);
        p = plan("R$10,20", "990 m", "4,9 km", true, c); ok(p.kind == 1 && p.cents == 1120, "990 m conta"); p = plan("R$10,20", "1,0 km", "4,9 km", true, c); ok(p.kind == 3, "1 km certo já aceita direto"); p = plan("R$10,20", "1,1 km", "4,9 km", true, c); ok(p.kind == 3, "passou de 1 km: aceita direto: " + p.why);
        p = plan("R$10,20", "600 m", "4,9 km", false); ok(p.kind == 3, "sem Negocia (valor fixo): aceita direto: " + p.kind + " " + p.why); p = plan("R$10,20", "600 m", "4,9 km", true, "R$10,70", "R$11,00"); ok(p.kind == 3, "só leu 2 valores: aceita direto");
        p = plan("R$10,20", "600 m", "4,9 km", true, "R$10,70", "R$11,00", "R$71,20"); ok(p.kind == 3, "valor lido torto não vira pedido: " + p.why); p = plan("R$9,10", "600 m", "9,4 km", true, "R$9,50", "R$9,80", "R$10,00"); ok(p.kind == 0 || p.cents >= 1500, "abaixo da régua não muda: " + p.kind + " " + p.cents);
        Negocia99.terceiraOn = false; ok(plan("R$10,20", "600 m", "4,9 km", true, c).kind == 3, "desligado: aceita direto"); Negocia99.terceiraOn = true;
        ok(!Negocia99.terceiraVolta(null, 9000) && !Negocia99.terceiraVolta(1000L, 5000) && Negocia99.terceiraVolta(1000L, 9000) && !Negocia99.terceiraVolta(Long.MAX_VALUE, 99000), "voltou: aceita uma vez só");
        long t = 10_000_000L; JSONArray a = new JSONArray().put(new JSONObject().put("how", "3ª oferta").put("result", "aceita").put("at", t - 1000)).put(new JSONObject().put("how", "3ª oferta").put("result", "aguardando").put("at", t - 1000)).put(new JSONObject().put("how", "3ª oferta").put("result", "aguardando").put("at", t - 2_000_000)).put(new JSONObject().put("how", "botão").put("result", "aceita").put("at", t - 5000)); int[] r = Negocia99.terceiraConta(a, t); ok(r[0] == 1 && r[1] == 2, "conta " + r[0] + "/" + r[1]);
        // 5.264: de R$2,00/km pra cima aceita direto
        for (String[] k : new String[][]{{"600 m", "4,5 km"}, {"600 m", "4,2 km"}, {"300 m", "3,1 km"}, {"900 m", "2,5 km"}}) { p = plan("R$10,20", k[0], k[1], true, c); ok(p.kind == 3 && p.cents == 1020, "paga R$2 ou mais: aceita direto " + k[1] + ": " + p.kind + " " + p.why); }
        for (String[] k : new String[][]{{"600 m", "4,6 km"}, {"600 m", "5,4 km"}, {"400 m", "6,4 km"}}) { p = plan("R$10,20", k[0], k[1], true, c); ok(p.kind == 1 && p.cents == 1120, "entre R$1,50 e R$2: 3ª oferta " + k[1] + ": " + p.kind + " " + p.why); }
        ok(Negocia99.jaEBoa(1050, 5.0) && Negocia99.jaEBoa(1000, 5.0) && !Negocia99.jaEBoa(990, 5.0) && Negocia99.jaEBoa(1000, 0), "limite");
        System.out.println("ok 5.263 e 5.264");
    }
}
