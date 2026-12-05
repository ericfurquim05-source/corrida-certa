import br.com.corridacerta.Receipt99;
import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;
import java.util.*;
import org.json.*;

/** 5.111 (Eric, 05/12 08:07): fim de corrida da 99 em milhares de sequências sorteadas. Cada corrida tem que ser salva sozinha,
 *  uma vez só, com o valor certo (o que a 99 mostrou, senão o que o app pediu ou aceitou), sem nunca ficar esperando o motorista. */
public class FimCorrida5111Test {
    static String money(long c) { return String.format(Locale.ROOT, "R$%d,%02d", c / 100, c % 100); }
    static String km(double v) { return String.format(new Locale("pt", "BR"), "%.1f", v); }

    public static void main(String[] a) throws Exception {
        // a caixa "Quanto você ganhou?" não pode mais ser chamada
        String reader = new String(Files.readAllBytes(new File("src/br/com/corridacerta/Receipt99Reader.java").toPath()), "UTF-8");
        if (reader.contains("Confirm99.askValue") || reader.contains("Confirm99.ask(")) throw new AssertionError("Receipt99Reader ainda abre caixa de pergunta");

        Random r = new Random(a.length > 0 ? Long.parseLong(a[0]) : 5111);
        int dirs = 300, ridesPer = 8, rides = 0, bad = 0; List<String> fails = new ArrayList<>();
        Map<String, Integer> how = new TreeMap<>();
        for (int d = 0; d < dirs; d++) {
            File dir = Files.createTempDirectory("fim").toFile();
            Receipt99 b = new Receipt99(dir);
            long t = 1796500000000L + d * 86400000L;
            for (int k = 0; k < ridesPer; k++) {
                t += 1000000 + r.nextInt(1800000); // a avaliação da anterior foi em +905 s
                long offer = 700 + r.nextInt(3500); double pk = Math.round((0.3 + r.nextDouble() * 4) * 10) / 10.0, tr = Math.round((1 + r.nextDouble() * 12) * 10) / 10.0;
                String p = money(offer).replace("R$", "R$");
                int path = r.nextInt(4); // 0 negociou, 1 aceitou, 2 negociou e depois apareceram outras ofertas recusadas, 3 corrida cancelada
                boolean tripSeen = r.nextInt(3) == 0, showGain = r.nextInt(3) == 0, repeat = r.nextBoolean();
                b.observe(Arrays.asList("Negocia • Dinheiro", p, "4 min (" + km(pk) + " km)", "Rua A", "8 min (" + km(tr) + " km)", "Rua B", "Aceitar por " + p), t);
                long expected; String key = "k" + t;
                if (path == 1) {
                    try (FileWriter w = new FileWriter(new File(dir, "ofertas99.log"), true)) {
                        w.write("s;" + (t + 1000) + ";" + offer + ";1000;" + String.format(Locale.ROOT, "%.2f", pk) + ";" + String.format(Locale.ROOT, "%.2f", pk + tr) + ";" + key + "\n");
                        w.write("m;" + (t + 2000) + ";aceitou;" + key + "\n");
                    }
                    expected = offer;
                } else {
                    long asked = Math.round(offer * (1.1 + r.nextDouble() * 0.5) / 10.0) * 10;
                    b.noteNeg(offer, asked, pk, pk + tr, "botão", t + 3000);
                    expected = asked;
                    if (path == 2) for (int j = 0; j < 2; j++) { // durante a corrida chegam outras ofertas que o app recusa (X)
                        long o2 = 500 + r.nextInt(500); String k2 = "x" + t + j;
                        try (FileWriter w = new FileWriter(new File(dir, "ofertas99.log"), true)) { w.write("s;" + (t + 400000 + j) + ";" + o2 + ";1000;1.00;9.00;" + k2 + "\n"); w.write("m;" + (t + 401000 + j) + ";x;" + k2 + "\n"); }
                    }
                }
                int before = count(b);
                if (path == 3) {
                    b.observe(Arrays.asList("O passageiro cancelou a corrida"), t + 200000);
                    if (count(b) != before) { bad++; fails.add("#" + rides + " cancelada e foi contada"); }
                    rides++; how.merge("cancelada", 1, Integer::sum); continue;
                }
                if (tripSeen) b.observe(Arrays.asList("a caminho do embarque", "Finalizar corrida"), t + 300000);
                long gain = showGain ? Math.max(100, expected - r.nextInt(300)) : -1;
                List<String> rating = showGain ? Arrays.asList("Como foi sua corrida?", "Seus ganhos", money(gain), "Avaliar como anônimo") : Arrays.asList("Como foi sua corrida?", "Avaliar como anônimo");
                b.observe(rating, t + 900000);
                if (repeat) b.observe(rating, t + 905000); // a mesma tela lida de novo
                if (showGain) expected = gain;
                JSONObject snap = b.snapshot();
                int after = count(b);
                JSONArray offers = snap.getJSONArray("offers"); JSONObject last = offers.length() > 0 ? offers.getJSONObject(offers.length() - 1) : null;
                List<String> why = new ArrayList<>();
                if (after != before + 1) why.add("salvou " + (after - before) + " corridas");
                if (last != null && last.optLong("paid_cents") != expected) why.add("valor " + money(last.optLong("paid_cents")) + " no lugar de " + money(expected));
                if (snap.has("pending_rating")) why.add("ficou esperando o motorista (pending_rating)");
                if (last != null && !last.has("total_km")) why.add("sem km");
                String tag = (path == 1 ? "aceitou" : "negociou") + (tripSeen ? "+viagem" : "+sem início") + (showGain ? "+ganhos" : "");
                how.merge(tag, 1, Integer::sum);
                if (!why.isEmpty()) { bad++; if (fails.size() < 40) fails.add("#" + rides + " " + tag + " oferta " + money(offer) + ": " + String.join("; ", why) + " | " + (last == null ? "" : last.optString("reason"))); }
                rides++;
            }
        }
        System.out.println("corridas simuladas: " + rides + " • " + how + " • erros: " + bad);
        for (String f : fails) System.out.println("  " + f);
        if (bad > 0) throw new AssertionError(bad + " erros no fim de corrida");
        System.out.println("ok 5.111 " + rides + " fins de corrida salvos sozinhos, sem pergunta");
    }
    static int count(Receipt99 b) throws Exception { return b.snapshot().getJSONArray("offers").length(); }
}
