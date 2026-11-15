import br.com.corridacerta.*;
import org.json.*;
import java.io.File;
import java.nio.file.Files;
import java.util.*;

/** 4.20: corridas manuais, avaliação fora de vista, total oficial do dia e recibos 99 sem trava. */
public class Fix420Test {
    static int n;
    static void ok(boolean b, String m) { n++; if (!b) throw new AssertionError(m); }
    static void see(Receipt99 b, long t, String... s) { b.observe(Arrays.asList(s), t); }
    static File tmp(String name) throws Exception { return Files.createTempDirectory(name).toFile(); }
    static int rides(Receipt99 b) { return b.snapshot().getJSONArray("offers").length(); }
    static JSONObject row(Rota77Ledger l, String id) { JSONArray a = l.snapshot().getJSONArray("offers"); for (int i = 0; i < a.length(); i++) if (id.equals(a.getJSONObject(i).optString("id"))) return a.getJSONObject(i); return null; }

    public static void main(String[] args) throws Exception {
        TimeZone.setDefault(TimeZone.getTimeZone("America/Sao_Paulo"));
        long t = Rota77Finance.time("2026-11-13"); // 12:00
        long MIN = 60000;

        // ---------- ROTA77 ----------
        // a) aceite MANUAL: a oferta sai da tela, é marcada expirada, e a tela de viagem aparece 6 s depois.
        Rota77Ledger l = new Rota77Ledger(tmp("manual"));
        String a = l.observe("", "rua a -> rua b", t, 1250, 2);
        l.manual(a, "automático pausado");
        l.gone(t + 3000);
        ok("expirada".equals(row(l, a).optString("state")), "offer expires when it leaves the screen");
        l.trackTrip("", t + 6000);
        ok("aceita".equals(row(l, a).optString("state")) && row(l, a).optBoolean("manual_accept"), "manual accept recovered by trip screen");
        ok(l.production(t + 7000, null).optInt("count") == 0, "accepted is not income");
        // 20 min navegando por outro app: nenhuma tela de viagem vista, depois a avaliação.
        ok(l.finishScreen("", t + 20 * MIN, "rating").equals(a), "rating after trip out of view still linked to the only active ride");
        ok(l.production(t + 21 * MIN, null).optLong("estimated_cents") == 1250, "manual ride counted after finish");
        ok(l.finishScreen("", t + 20 * MIN + 500, "rating").isEmpty() || l.production(t + 21 * MIN, null).optInt("count") == 1, "repeated rating does not duplicate");

        // b) proposta aguardando o passageiro por 2 min antes da viagem.
        l = new Rota77Ledger(tmp("proposal"));
        String p = l.observe("", "negocia x", t, 800, 2);
        l.proposal(p, 1000, t + 1000);
        l.gone(t + 5000);
        l.trackTrip("", t + 2 * MIN);
        ok("aceita".equals(row(l, p).optString("state")), "pending proposal confirmed by trip screen after two minutes");
        l.finishScreen("", t + 10 * MIN, "rating");
        ok(l.production(t + 11 * MIN, null).optLong("estimated_cents") == 1000, "negotiated ride counts the proposed fare");

        // c) oferta ignorada há mais de 45 s NÃO é ressuscitada.
        l = new Rota77Ledger(tmp("stale"));
        String old = l.observe("", "ignored", t, 900, 2);
        l.gone(t + 3000);
        l.trackTrip("", t + 90000);
        ok("expirada".equals(row(l, old).optString("state")), "old ignored offer is not revived");
        ok(l.finishScreen("", t + 100000, "rating").isEmpty(), "rating without any active ride is not income");

        // d) avaliação perdida não envenena as corridas seguintes.
        l = new Rota77Ledger(tmp("poison"));
        String r1 = l.observe("", "ride one", t, 1100, 2); l.sent(r1, t + 100); l.trackTrip("", t + 2000);
        String r2 = l.observe("", "ride two", t + 15 * MIN, 1400, 2); l.sent(r2, t + 15 * MIN + 100);
        l.trackTrip("", t + 15 * MIN + 3000);
        ok("sem conclusão".equals(row(l, r1).optString("state")), "ride whose rating was never seen is set aside, not counted");
        ok(l.finishScreen("", t + 25 * MIN, "rating").equals(r2), "next ride finishes normally");
        ok(l.production(t + 26 * MIN, null).optLong("estimated_cents") == 1400, "only the ride with seen conclusion counts");
        // d2) 4.34 (diagnóstico de 15/11): viagem acompanhada por minutos e emendada em outra corrida conta, mesmo sem avaliação vista.
        l = new Rota77Ledger(tmp("followed"));
        String f1 = l.observe("791482532", "ride followed", t, 2590, 2); l.sent(f1, t + 100);
        for (int k = 0; k <= 16; k++) l.trackTrip("791482532", t + 2000 + k * MIN);
        String f2 = l.observe("791490818", "next ride", t + 17 * MIN, 1210, 2); l.sent(f2, t + 17 * MIN + 100);
        l.trackTrip("791490818", t + 17 * MIN + 3000);
        ok("finalizada".equals(row(l, f1).optString("state")), "ride followed on the trip screen for 16 min is counted when the next one starts");
        ok(l.production(t + 18 * MIN, null).optLong("estimated_cents") == 2590, "its fare enters the day");
        ok(l.repairAbandoned() == 0, "nothing left to repair");

        // e) duas corridas possíveis, a anterior vista há segundos: continua ambíguo (sem chute).
        l = new Rota77Ledger(tmp("ambiguous"));
        String s1 = l.observe("", "first", t, 1000, 2); l.sent(s1, t + 100); l.trackTrip("", t + 2000);
        String s2 = l.observe("", "second", t + 30000, 2000, 2); l.sent(s2, t + 30100);
        l.trackTrip("", t + 32000);
        ok(l.snapshot().optBoolean("trip_ambiguous"), "stacked rides without OS remain ambiguous");
        ok(l.finishScreen("", t + 40000, "rating").isEmpty(), "ambiguous rating not guessed");
        ok(l.finishScreen(row(l, s1).optString("order").isEmpty() ? "" : "x", t + 41000, "rating").isEmpty(), "still not guessed");

        // f) oferta lida sem OS; a tela de viagem e a avaliação mostram a OS.
        l = new Rota77Ledger(tmp("adopt"));
        String g = l.observe("", "no order", t, 1700, 2); l.sent(g, t + 100);
        l.trackTrip("790001", t + 3000);
        ok("790001".equals(row(l, g).optString("order")), "order seen on the trip screen is adopted");
        ok(l.finishScreen("790001", t + 30 * MIN, "rating").equals(g), "rating with OS finishes it");

        // g) total oficial do dia.
        l = new Rota77Ledger(tmp("official"));
        String day = "2026-11-13";
        String o1 = l.observe("1", "one", t, 1000, 2); l.sent(o1, t + 1); l.trackTrip("1", t + 2); l.finishScreen("1", t + 5 * MIN, "rating");
        String o2 = l.observe("2", "two", t + 6 * MIN, 2000, 2); l.sent(o2, t + 6 * MIN + 1); l.trackTrip("2", t + 6 * MIN + 2); l.finishScreen("2", t + 10 * MIN, "rating");
        ok(l.production(t + 11 * MIN, null).optLong("estimated_cents") == 3000, "rides sum before reconciliation");
        ok(l.dailyTotal(day, 5000, t + 12 * MIN, "conferido pelo motorista"), "official total saved");
        JSONObject pr = l.production(t + 13 * MIN, null);
        ok(pr.optLong("estimated_cents") == 5000 && pr.optLong("counted_cents") == 3000 && pr.optInt("count") == 2, "official total replaces earlier rides without fictitious rides");
        String o3 = l.observe("3", "three", t + 14 * MIN, 1500, 2); l.sent(o3, t + 14 * MIN + 1); l.trackTrip("3", t + 14 * MIN + 2); l.finishScreen("3", t + 20 * MIN, "rating");
        ok(l.production(t + 21 * MIN, null).optLong("estimated_cents") == 6500, "later ride added on top of the official total");
        ok(!l.dailyTotal(day, 5000, t + 22 * MIN, "tela"), "re-reading the same value does not move the cutoff");
        ok(l.production(t + 23 * MIN, null).optLong("estimated_cents") == 6500, "later ride kept after same value is seen again");
        ok(l.dailyTotal(day, 6500, t + 24 * MIN, "tela"), "new official value accepted");
        ok(l.production(t + 25 * MIN, null).optLong("estimated_cents") == 6500, "new official value already includes the later ride");
        l.clearDailyTotal(day);
        ok(l.production(t + 26 * MIN, null).optLong("estimated_cents") == 4500, "clearing goes back to counted rides");
        ok(l.production(t + 86400000L, null).optLong("estimated_cents") == 0, "official total belongs to its day only");

        // h) o total conferido sobrevive a reabrir os registros.
        File keep = tmp("persist");
        Rota77Ledger k = new Rota77Ledger(keep);
        k.dailyTotal(day, 14996, t, "conferido pelo motorista");
        ok(new Rota77Ledger(keep).production(t + MIN, null).optLong("estimated_cents") == 14996, "official total persisted");

        // ---------- 99 ----------
        // a) duas corridas seguidas de MESMO valor, sem nenhuma tela de viagem lida (a trava antiga perdia a segunda).
        File dir = tmp("r99a");
        Receipt99 b = new Receipt99(dir);
        see(b, t, "Como foi sua corrida com Ana?", "Cobrar do passageiro R$28,05", "Seus ganhos", "R$23,24");
        ok(rides(b) == 1, "first receipt saved without seeing the start");
        ok(b.snapshot().getJSONArray("offers").getJSONObject(0).optLong("paid_cents") == 2324, "Seus ganhos, not Cobrar do passageiro");
        ok(!b.snapshot().getJSONArray("offers").getJSONObject(0).has("total_km"), "no invented km");
        see(b, t + 10 * MIN, "Como foi sua corrida com Ana?", "Cobrar do passageiro R$28,05", "Seus ganhos", "R$23,24");
        ok(rides(b) == 2, "second ride of the same value is not blocked by a stuck latch");
        // b) mesma tela repetida e app reiniciado logo depois.
        see(b, t + 10 * MIN + 20000, "Como foi sua corrida com Ana?", "Seus ganhos R$23,24");
        ok(rides(b) == 2, "same screen seen again is not counted twice");
        b = new Receipt99(dir);
        see(b, t + 10 * MIN + 60000, "Como foi sua corrida com Ana?", "Cobrar do passageiro R$28,05", "Seus ganhos R$23,24");
        ok(rides(b) == 2, "restart with the same screen still open does not duplicate");

        // c) valor e avaliação em telas separadas.
        Receipt99 c = new Receipt99(tmp("r99c"));
        see(c, t, "Cobrar do passageiro R$15,00");
        ok(rides(c) == 0, "gross alone is nothing");
        see(c, t + 1000, "Seus ganhos", "R$12,40");
        ok(rides(c) == 0, "net value alone waits for confirmation");
        see(c, t + 20000, "Como foi sua corrida com Bia?");
        ok(rides(c) == 1 && c.snapshot().getJSONArray("offers").getJSONObject(0).optLong("paid_cents") == 1240, "value first, rating later: linked");
        Receipt99 c2 = new Receipt99(tmp("r99c2"));
        see(c2, t, "Como foi sua corrida com Bia?");
        ok(rides(c2) == 0, "rating alone waits for the value");
        see(c2, t + 30000, "Seus ganhos R$9,80");
        ok(rides(c2) == 1, "rating first, value later: linked");
        see(c2, t + 31000, "Seus ganhos R$9,80");
        see(c2, t + 32000, "Como foi sua corrida com Bia?");
        ok(rides(c2) == 1, "the two halves of the same receipt are not counted again");
        Receipt99 c3 = new Receipt99(tmp("r99c3"));
        see(c3, t, "Seus ganhos R$9,80");
        see(c3, t + 10 * MIN, "Como foi sua corrida com Bia?");
        ok(rides(c3) == 0, "value and rating ten minutes apart are not joined");

        // d) painel de ganhos não é recibo.
        Receipt99 d = new Receipt99(tmp("r99d"));
        see(d, t, "Seus ganhos", "R$149,88", "Ganhos pagos em dinheiro", "R$59,76", "Ganhos pagos no app", "R$90,12", "Como foi sua corrida?");
        ok(rides(d) == 0, "earnings dashboard total is never a ride");

        // e) estimativa de ganhos no meio da viagem não vira receita; só o recibo final.
        Receipt99 e = new Receipt99(tmp("r99e"));
        see(e, t, "Aceitar por R$20", "3 min (1 km)", "8 min (3 km)");
        see(e, t + 5000, "Iniciar corrida");
        see(e, t + 60000, "Seus ganhos R$16,00");
        ok(rides(e) == 0, "mid-trip value without receipt is not income");
        see(e, t + 90000, "Finalizar corrida");
        see(e, t + 5 * MIN, "Como foi sua corrida?", "Cobrar do passageiro R$20,00", "Seus ganhos R$16,40");
        ok(rides(e) == 1 && e.snapshot().getJSONArray("offers").getJSONObject(0).optLong("paid_cents") == 1640, "only the final receipt counts");
        ok(Math.abs(e.snapshot().getJSONArray("offers").getJSONObject(0).optDouble("total_km") - 4.0) < 0.0001, "offer distances linked to the receipt");

        // f) cancelamento não gera receita e limpa pendências.
        Receipt99 f = new Receipt99(tmp("r99f"));
        see(f, t, "Aceitar corrida", "(1 km)", "(2 km)");
        see(f, t + 3000, "Iniciar corrida");
        see(f, t + 5000, "Seus ganhos R$8,00");
        see(f, t + 9000, "Corrida cancelada");
        see(f, t + 15000, "Como foi sua corrida?");
        ok(rides(f) == 0, "cancelled ride has no income even if a rating appears");

        // g) valor que muda na mesma tela (animação/gorjeta): fica o último, uma corrida só. R$0,00 é ignorado.
        Receipt99 g9 = new Receipt99(tmp("r99g"));
        see(g9, t, "Como foi sua corrida?", "Seus ganhos R$0,00");
        ok(rides(g9) == 0, "zero is not a receipt");
        see(g9, t + 1000, "Como foi sua corrida?", "Seus ganhos R$23,24");
        see(g9, t + 4000, "Como foi sua corrida?", "Seus ganhos R$25,24");
        ok(rides(g9) == 1 && g9.snapshot().getJSONArray("offers").getJSONObject(0).optLong("paid_cents") == 2524, "same screen keeps the latest value once");

        // h) total diário + recibos posteriores continuam somando (regra existente).
        File hd = tmp("r99h");
        Receipt99 h = new Receipt99(hd);
        h.dailyTotal("2026-11-13", 14988, t);
        see(h, t + 30 * MIN, "Como foi sua corrida?", "Seus ganhos R$10,00");
        see(h, t + 60 * MIN, "Como foi sua corrida?", "Seus ganhos R$10,00");
        Rota77Finance fin = new Rota77Finance(hd, t, 15000);
        JSONObject sum = fin.day("2026-11-13", new Rota77Ledger(hd));
        ok(sum.optLong("other99_cents") == 16988, "official 99 total plus two later rides of equal value");

        // i) 4.23: leitura por imagem com rótulos e valores em colunas separadas.
        ok(Receipt99.ratingValue("Como foi sua corrida? Cobrar do passageiro Seus ganhos R$28,05 R$23,24") == 2324, "labels then values");
        ok(Receipt99.ratingValue("Como foi sua corrida? Seus ganhos Detalhes RS 12,40") == 1240, "single value, OCR reads R$ as RS");
        ok(Receipt99.ratingValue("Cobrar do passageiro Seus ganhos R$10,00 R$23,24") == -1, "net larger than gross rejected");
        ok(Receipt99.ratingValue("Seus ganhos R$10,00 gorjeta R$2,00 R$5,00") == -1, "several values without labels are ambiguous");
        ok(Receipt99.ratingValue("Como foi sua corrida? R$23,24") == -1, "needs the Seus ganhos label");
        Receipt99 oc = new Receipt99(tmp("r99ocr"));
        see(oc, t, "Como foi sua corrida com Ana?", "Cobrar do passageiro", "Seus ganhos", "R$28,05", "R$23,24", "Avaliar como anônimo");
        ok(rides(oc) == 1 && oc.snapshot().getJSONArray("offers").getJSONObject(0).optLong("paid_cents") == 2324, "OCR column layout saved with the driver's net");

        // j) 4.24: sequência real dos prints de 13 e 14/11 — oferta, "Finalizar corrida", avaliação SEM valor.
        String[] offer99 = {"Dinheiro", "Prioritário", "R$12,30", "R$1,70/km", "R$3,35 Tarifa base dinâmica incl.", "5,00", "5 corridas", "Perfil Essencial", "6 min (1,4 km)", "Avenida Parque do Imigrante - Alto do Parque", "12 min (5,9 km)", "Rua Arnoldo Uhry, 2201, Santo Antonio"};
        String[] trip99 = {"Avenida Piraí, 1550, São Cristóvão", "Ir", "1 min · 10 m", "Pagamento no aplicativo", "Finalizar corrida"};
        String[] rating99 = {"Como foi sua corrida com Gabriela?", "Seu feedback sincero pode ajudar outros motoristas", "Avaliar como anônimo", "Pular"};
        double[] of = Receipt99.offerFacts(String.join("\n", offer99));
        ok(of != null && of[0] == 12.30 && of[1] == 1.4 && of[2] == 5.9, "real 99 offer: fare, pickup and trip");
        ok(Receipt99.offerFacts(String.join("\n", trip99)) == null && Receipt99.offerFacts(String.join("\n", rating99)) == null, "trip and rating screens are not offers");
        ok(Receipt99.offerFacts("R$3,35 Tarifa base R$12,30 R$1,70/km 6 min (1,4 km) 12 min {5,9 km)")[0] == 12.30, "fare chosen by the app's R$/km even if another value comes first and OCR bends a parenthesis");
        Receipt99 q = new Receipt99(tmp("r99real"));
        see(q, t, offer99);
        ok(rides(q) == 0, "offer is not income");
        see(q, t + 40000, "Passageiro a 3 min", "Pagamento no aplicativo", "Cheguei");
        see(q, t + 12 * MIN, trip99);
        ok(rides(q) == 0, "trip in progress is not income");
        see(q, t + 13 * MIN, rating99);
        JSONObject saved = q.snapshot().getJSONArray("offers").getJSONObject(0);
        ok(rides(q) == 1 && saved.optLong("paid_cents") == 1230 && Math.abs(saved.optDouble("total_km") - 7.3) < 1e-9, "rating without value: accepted offer fare is counted with its km");
        see(q, t + 13 * MIN + 8000, rating99);
        ok(rides(q) == 1, "rating still open does not duplicate");
        see(q, t + 20 * MIN, "R$9,10", "R$1,82/km", "3 min (1,0 km)", "Rua A", "9 min (4,0 km)", "Rua B");
        see(q, t + 21 * MIN, "Pagamento em dinheiro", "Iniciar corrida");
        see(q, t + 30 * MIN, "Cobrar do passageiro R$11,00", "Seus ganhos R$9,10");
        see(q, t + 30 * MIN + 9000, rating99);
        ok(rides(q) == 2 && q.snapshot().getJSONArray("offers").getJSONObject(1).optLong("paid_cents") == 910, "cash ride: one receipt, not two");
        see(q, t + 50 * MIN, rating99);
        ok(rides(q) == 2, "rating with no followed ride is not income");
        Receipt99 q2 = new Receipt99(tmp("r99declined"));
        see(q2, t, offer99);
        see(q2, t + 20 * MIN, trip99);
        see(q2, t + 21 * MIN, rating99);
        ok(rides(q2) == 0, "offer seen 20 minutes before the trip is not assumed to be the ride");

        System.out.println(n + " checks for 4.20 passed");
    }
}
