import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.285 (Eric, 01/01 07:51: "não tá conseguindo enviar mensagem... tem que funcionar"). 01/01 07:32: o Google não ouviu o nome e a mensagem nunca chegou no WhatsApp. */
public class Mensagem5285Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String rd(String f) throws Exception { return new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/" + f + ".java")), "UTF-8"); }
    static Zap.Contato k(String n, String f) { return new Zap.Contato(n, f); }
    public static void main(String[] a) throws Exception {
        // quando para de gravar (passos de 100 ms)
        ok(!Ditado.acabou(0, 50, 69, true) && Ditado.acabou(0, 70, 70, true), "não falou nada: 7 s"); ok(!Ditado.acabou(10, 14, 40, true) && Ditado.acabou(10, 15, 41, true), "falou e calou 1,5 s"); ok(!Ditado.acabou(300, 0, 400, true) && Ditado.acabou(300, 0, 900, true) && Ditado.acabou(100, 0, 120, false), "tetos");
        // o Google lê gravação? só vale se bater com o que ele disse ao vivo
        ok(Ditado.parecido("estou chegando em casa", "Tô chegando em casa") && !Ditado.parecido("vire à direita", "Tô chegando em casa") && !Ditado.parecido("", "oi") && Ditado.parecido("karina", "Karina"), "parecido"); ok(Ditado.tenta(0) && Ditado.tenta(-2) && !Ditado.tenta(-3) && !Ditado.tenta(1), "no máximo 3 testes");
        // escolher entre vários
        List<Zap.Contato> j = Arrays.asList(k("João Batista da Silva", "5551999990001"), k("João Pedro", "5551999990002"), k("João Posto", "555137140003")); Map<String, Integer> v = new HashMap<>(); Set<String> z = new HashSet<>(Arrays.asList("99990001", "99990002"));
        List<Zap.Contato> o = Zap.ordena(j, v, z); ok(o.size() == 2 && o.get(0).nome.equals("João Pedro") && !Zap.sozinho(o, v), "sem WhatsApp sai; empate pergunta"); ok(Zap.ordena(j, v, new HashSet<>()).size() == 3, "sem a lista do WhatsApp ficam todos"); v.put("João Batista da Silva", 1); ok(!Zap.sozinho(Zap.ordena(j, v, z), v), "uma vez só ainda pergunta"); v.put("João Batista da Silva", 2); o = Zap.ordena(j, v, z); ok(o.get(0).nome.startsWith("João Batista") && Zap.sozinho(o, v), "só fala com um deles"); v.put("João Pedro", 1); ok(!Zap.sozinho(Zap.ordena(j, v, z), v), "fala com os dois: pergunta"); ok(Zap.sozinho(Zap.ordena(j, new HashMap<>(), new HashSet<>(Arrays.asList("99990002"))), new HashMap<>()), "só um tem WhatsApp");
        for (String t : new String[]{"o segundo", "2", "dois", "segundo", "é o segundo"}) ok(Zap.numero(t) == 2, t); ok(Zap.numero("o primeiro") == 1 && Zap.numero("três") == 3 && Zap.numero("o quarto") == 4 && Zap.numero("Pedro") == 0 && Zap.numero("um ou dois") == 0 && Zap.numero("") == 0, "número");
        // das versões do Google, a que bate com a agenda
        List<Zap.Contato> ag = Arrays.asList(k("Karina", "5551999990001"), k("Marcos Zarp", "5551999990002")); ok("Karina|".equals(Zap.melhorTxt(Arrays.asList("carinho", "Karina"), ag)) && "Karina|te amo".equals(Zap.melhorTxt(Arrays.asList("para a Karina dizendo te amo"), ag)) && "".equals(Zap.melhorTxt(null, ag)) && "".equals(Zap.melhorTxt(Arrays.asList(""), ag)), "melhor versão");
        // o "não" ganha, e o que não deu certeza não envia
        ok(Comando.sim(Arrays.asList("não manda")) < 0 && Comando.sim(Arrays.asList("para")) < 0 && Comando.sim(Arrays.asList("")) == 0 && Comando.sim(Arrays.asList("pode mandar")) > 0, "sim e não");
        // gravação sem conversa nunca vira áudio; microfone que o Android não cala
        String d = rd("Ditado"); ok(d.contains("falou < 8") && d.contains("AudioSource.VOICE_RECOGNITION"), "ditado"); for (String f : new String[]{"Gravador", "Filme", "AudioZap", "Ditado"}) ok(!rd(f).contains("AudioSource.MIC"), f + ": a fonte MIC fica muda quando outro app abre o microfone"); { String k = rd("Comando"); ok(k.contains("NEGA = java.util.Arrays.asList(\"não\", \"cancela\", \"sim\")") && k.split("Ouvido\\.le\\(").length == 2 && k.contains("< 0; }"), "o detector do app só pode parar o envio, nunca autorizar (ele ouve \"não manda\" como \"manda\")"); }
        // histórico: vai direto na hora (01/01 07:46, "[travou] 9 s")
        long t0 = 1_798_000_000_000L; List<String> l = new ArrayList<>(); int n = 120_000; for (int i = 0; i < n; i++) l.add("s;" + (t0 + i * 20_000L) + ";1500;1200;1.0;5.0;k" + i); l.add(5000, "s;" + (t0 * 2) + ";1;1;1;1;doida"); l.add(6000, "lixo");
        long[] h = OfferLog99.horas(l, t0 + n * 20_000L + 3600_000L); for (int i = 1; i < h.length; i++) ok(h[i] >= h[i - 1], "sobe"); Random g = new Random(3);
        for (int i = 0; i < 20; i++) { long de = t0 + g.nextInt(n) * 20_000L, ate = de + 3600_000L; List<OfferLog99.Entry> x = OfferLog99.parse(l, de, ate), y = OfferLog99.parse(l.subList(OfferLog99.acha(h, de - 1_000_000L), OfferLog99.acha(h, ate + 1_000_000L)), de, ate); ok(x.size() == y.size() && (x.isEmpty() || x.get(0).at == y.get(0).at && x.get(x.size() - 1).at == y.get(y.size() - 1).at), "mesmo resultado"); }
        long q = System.nanoTime(); for (int i = 0; i < 300; i++) { long de = t0 + g.nextInt(n) * 20_000L; OfferLog99.parse(l.subList(OfferLog99.acha(h, de - 1_000_000L), OfferLog99.acha(h, de + 4_600_000L)), de, de + 3600_000L); } ok((System.nanoTime() - q) / 1_000_000 < 1500, "300 corridas rápido"); ok(OfferLog99.acha(new long[0], 5) == 0, "vazio");
        System.out.println("ok 5.285 mensagem por voz");
    }
}
