import br.com.corridacerta.*;
import java.io.File;
import java.nio.file.*;
import java.util.*;
import org.json.*;
/** 5.264 (Eric, 29/12 14:41, print com R$118,68 em cima e o app marcando R$98,69): o saldo da 99 manda. */
public class Saldo5264Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static final long D = Rota77Finance.time("2026-12-29"), M = 60_000L; static final String DAY = "2026-12-29";
    static JSONObject ride(String id, long fim, long cents, String why) { return new JSONObject().put("id", id).put("platform", "99").put("state", "concluída").put("finished_at", fim).put("completed_at", fim).put("paid_cents", cents).put("reason", why); }
    static File dir(JSONObject o) throws Exception { File d = Files.createTempDirectory("saldo").toFile(); Files.write(new File(d, "receipts99_v1.json").toPath(), o.put("schema", 1).toString().getBytes("UTF-8")); return d; }
    static JSONObject row(File d, String id) { JSONArray a = new Receipt99(d).snapshot().getJSONArray("offers"); for (int i = 0; i < a.length(); i++) if (id.equals(a.getJSONObject(i).optString("id"))) return a.getJSONObject(i); return null; }
    public static void main(String[] z) throws Exception {
        String ch = "Avaliação 99 vista; valor da oferta aceita", ex = "Recibo 99 com Seus ganhos; leitura passiva";
        // foto da tela inicial (print das 14:39 e texto lido às 14:31)
        List<String> l = Arrays.asList("Lajeado Shopping", "RESTAL", "R$118,68 ▼", "Lajeado", "HIDRÁULICA", "-211", "Sem recomendações por enquanto", "Recarregar", "Buscando");
        ok(Ganhos.pilula(l, new int[]{40, 190, 170, 340, 360, 320, 1700, 1850, 2080}, 2340) == 11868, "R$118,68");
        ok(Ganhos.pilula(Arrays.asList("R$105,79", "Buscando"), null, 0) == 10579 && Ganhos.pilula(Arrays.asList("R$ 1.105,79 v", "Buscando"), null, 0) == 110579, "105,79 e milhar");
        ok(Ganhos.pilula(Arrays.asList("R$31,20", "Como foi sua corrida com Cauã?", "Buscando"), null, 0) == -1, "na avaliação o saldo ainda é o velho");
        ok(Ganhos.pilula(Arrays.asList("R$118,68", "Aceitar por R$12,00", "Buscando"), null, 0) == -1, "oferta na tela: não lê");
        ok(Ganhos.pilula(Arrays.asList("R$118,68", "Lajeado"), null, 0) == -1, "sem Buscando não é a tela inicial");
        ok(Ganhos.pilula(Arrays.asList("R$118,68", "R$20,00", "Buscando"), null, 0) == -1, "dois valores: não arrisca");
        ok(Ganhos.pilula(Arrays.asList("R$118,68", "R$20,00", "Buscando"), new int[]{170, 1500, 2080}, 2340) == 11868, "só vale o de cima");
        // uma corrida entre duas leituras: o valor é o quanto o saldo subiu
        File d = dir(new JSONObject().put("offers", new JSONArray().put(ride("a", D + 600 * M, 1587, ch)).put(ride("b", D + 660 * M, 1533, ch))));
        new Receipt99(d).saldo(DAY, 3120, D + 665 * M); ok(row(d, "a").optLong("paid_cents") == 1587 && row(d, "b").optLong("paid_cents") == 1533, "bate com o saldo: não mexe");
        JSONObject j = new Receipt99(d).snapshot(); j.getJSONArray("offers").put(ride("c", D + 700 * M, 1623, ch)); Files.write(new File(d, "receipts99_v1.json").toPath(), j.toString().getBytes("UTF-8"));
        ok(new Receipt99(d).saldo(DAY, 3120, D + 700 * M + 20_000) == null && row(d, "c").optLong("paid_cents") == 1623, "saldo ainda não subiu: espera");
        ok(new Receipt99(d).saldo(DAY, 3946, D + 700 * M + 20_000) == null, "menos de 45 s: espera");
        ok(new Receipt99(d).saldo(DAY, 3946, D + 701 * M) != null && row(d, "c").optLong("paid_cents") == 826, "corrigida: R$8,26");
        ok(new Receipt99(d).saldo(DAY, 3946, D + 705 * M) == null, "não mexe de novo");
        // recibo exato não muda; a sem valor entra pelo que falta
        j = new Receipt99(d).snapshot(); j.getJSONArray("offers").put(ride("e", D + 720 * M, 1217, ex)); j.put("sem_valor", new JSONArray().put(new JSONObject().put("id", "f").put("start", D + 730 * M).put("at", D + 740 * M)));
        Files.write(new File(d, "receipts99_v1.json").toPath(), j.toString().getBytes("UTF-8"));
        ok(new Receipt99(d).saldo(DAY, 3946 + 1217 + 1289, D + 742 * M) != null && row(d, "e").optLong("paid_cents") == 1217 && row(d, "f") != null && row(d, "f").optLong("paid_cents") == 1289, "corrida sem valor na tela: R$12,89 pelo saldo");
        // total do dia = saldo, sem somar a corrida de novo
        Receipt99 r = new Receipt99(d); r.dailyTotal(DAY, 6452, D + 739 * M); r.saldo(DAY, 6452, D + 745 * M);
        ok(Receipt99.supplement(d, DAY, new JSONObject(), new JSONObject()).optLong("other99_cents") == 6452, "total da 99 = saldo de cima");
        // ---- a corrida de verdade: avaliação sem valor solta os outros apps e não vira fantasma
        long n = System.currentTimeMillis();
        File g = dir(new JSONObject().put("offers", new JSONArray()).put("active", new JSONObject().put("id", "x1").put("confirmed_at", n - 9 * M).put("platform", "99").put("state", "aceita").put("trip_seen_at", n - M)));
        String av = "como foi sua corrida com joseane? seu feedback sincero pode ajudar outros motoristas avaliar como anonimo pular";
        new Receipt99(g).observe(Arrays.asList("deslize para finalizar"), n - 1000); ok(Busy.in99(g, n), "em corrida"); new Receipt99(g).observe(Arrays.asList(av), n);
        ok(!Busy.in99(g, n) && new Receipt99(g).snapshot().optJSONArray("sem_valor").length() == 1, "29/12 14:31: avaliação sem valor = acabou, internet de volta");
        new Receipt99(g).observe(Arrays.asList(av), n + 40_000); ok(new Receipt99(g).snapshot().optJSONArray("sem_valor").length() == 1 && new Receipt99(g).snapshot().getJSONArray("offers").length() == 0, "a mesma avaliação não conta de novo");
        // foto atrasada da viagem depois do recibo
        JSONObject last = new JSONObject().put("at", n); ok(Receipt99.restoDaTela(last, null, n + 3000) && !Receipt99.restoDaTela(last, null, n + 30_000) && !Receipt99.restoDaTela(last, new JSONObject().put("seen", n + 1000), n + 3000) && !Receipt99.restoDaTela(null, null, n), "resto da tela");
        File h = dir(new JSONObject().put("offers", new JSONArray()).put("active", new JSONObject().put("id", "y").put("price_cents", 1661).put("confirmed_at", n - 9 * M).put("trip_seen_at", n - M)));
        new Receipt99(h).observe(Arrays.asList(av), n); new Receipt99(h).observe(Arrays.asList("deslize para finalizar pagamento em dinheiro"), n + 3000);
        ok(!new Receipt99(h).snapshot().has("active") && new Receipt99(h).snapshot().getJSONArray("offers").length() == 1, "29/12 11:37: sem corrida fantasma");
        new Receipt99(h).observe(Arrays.asList("a caminho do embarque"), n + 5 * M); ok(new Receipt99(h).snapshot().has("active"), "a próxima corrida abre normal");
        // acerto de 29/12
        File k = dir(new JSONObject().put("offers", new JSONArray().put(ride("1", D + 386 * M, 1587, ch)).put(ride("2", D + 478 * M, 1533, ch)).put(ride("3", D + 697 * M, 1661, ch)).put(ride("99-9c55d85e-82de-44c2-b9f8-180155f8324d", D + 709 * M, 1623, ch)).put(ride("5", D + 724 * M, 1623, ex)).put(ride("6", D + 814 * M, 1217, ex)).put(ride("99-9f55c842-9754-4ac1-805a-55180cd9001a", D + 852 * M, 625, ch))));
        ok(new Receipt99(k).arruma29() && !new Receipt99(k).arruma29(), "uma vez só"); long s = 0; JSONArray a = new Receipt99(k).snapshot().getJSONArray("offers"); for (int i = 0; i < a.length(); i++) s += a.getJSONObject(i).optLong("paid_cents");
        ok(a.length() == 8 && s == 11868, "8 corridas = R$118,68, igual ao print: " + s);
        // trava do aceite e travadas
        ok(Busy.travaAceite(false, false) == 6 * M && Busy.travaAceite(true, false) == 20_000 && Busy.travaAceite(true, true) == 12 * M, "29/12 13:18: aceitou e a internet voltou em 3 min, no meio da busca");
        ok(Vigia.resumo(new StackTraceElement[]{new StackTraceElement("android.os.BinderProxy", "transact", "x", 1), new StackTraceElement("br.com.corridacerta.Bloqueio", "abre", "x", 9)}).contains("Bloqueio.abre:9"), "diz onde parou");
        ok(Vigia.principal("x\n\"main\" prio=5 tid=1 Native\n  | group\n  native: #00 pc\n  at android.os.Binder.x(B.java:1)\n\n\"outra\"").endsWith("at android.os.Binder.x(B.java:1)"), "relatório do Android");
int[] p1 = new int[UberReader.MINI_W * UberReader.MINI_H], p2 = p1.clone(); Arrays.fill(p1, 0xff000000); Arrays.fill(p2, 0xffffffff);
        ok(Shot99.poupa(true, false, p1.clone(), p1, 1000) && !Shot99.poupa(true, false, p2, p1, 1000) && !Shot99.poupa(false, false, p1, p1, 1000) && !Shot99.poupa(true, true, p1, p1, 1000) && !Shot99.poupa(true, false, p1, p1, 4000), "foto igual não é lida de novo");
        String b = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Bloqueio.java")), "UTF-8"); ok(b.contains("OBRA.execute(") && b.indexOf("b.establish()") > b.indexOf("private void abre("), "a VPN abre fora da linha principal");
        System.out.println("ok 5.264 saldo da 99");
    }
}
