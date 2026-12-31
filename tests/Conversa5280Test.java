import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.280 (Eric, 31/12 10:25): demora, WhatsApp aberto na conversa, confirmação demais e voz baixa. */
public class Conversa5280Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String rd(String f) throws Exception { return new String(Files.readAllBytes(Paths.get(f)), "UTF-8"); }
    public static void main(String[] a) throws Exception {
        ok(!Zap.pergunta(false, true) && Zap.pergunta(false, false) && Zap.pergunta(true, true), "só pergunta se o nome não bateu ou se ele ligou"); ok("Para Karina: tô chegando".equals(Zap.aviso("Karina", "tô chegando")) && "Mandando para Karina".equals(Zap.aviso("Karina", "tô chegando aí em quinze minutos porque o trânsito está parado na ponte hoje")), "fala curta");
        for (String[] x : new String[][]{{"manda aqui tô chegando", "tô chegando"}, {"escreve já vou", "já vou"}, {"escrever que já saí", "já saí"}, {"manda pra ela que tô indo", "tô indo"}, {"escreve", ""}}) ok(Comando.entende(x[0]) == Comando.AQUI && x[1].equals(Comando.aqui(x[0])), x[0] + " → " + Comando.entende(x[0]) + " " + Comando.aqui(x[0]));
        ok(Comando.entende("escreve mensagem para Karina dizendo oi") == Comando.MANDAR && Comando.entende("escreve para Karina que já vou") == Comando.MANDAR && Comando.entende("fala para minha esposa que já vou") == Comando.MANDAR && Comando.entende("responder já vou") == Comando.RESPONDER && Comando.entende("mandar áudio para Karina") == Comando.AUDIO, "os outros seguem");
        ok(Conversa.mesmo("Karina ❤", "Karina") && !Conversa.mesmo("Karina Silva", "Karina") && !Conversa.mesmo(null, "Karina") && Conversa.mesmo("❤", "❤") && !Conversa.mesmo("❤", "🌹"), "conversa da pessoa certa");
        String z = rd("src/br/com/corridacerta/Zap.java"), v = rd("src/br/com/corridacerta/Conversa.java"), e = rd("src/br/com/corridacerta/Escuta.java"), c = rd("src/br/com/corridacerta/Comando.java"); ok(z.contains("if (aqui(c, texto)) return;") && z.contains("\"já estava na conversa\"") && z.indexOf("\"já estava na conversa\"") < z.indexOf("https://wa.me/"), "conversa aberta primeiro, link por último"); ok(v.contains("rascunho") && v.contains("equals(t.trim())"), "só envia o texto pedido e devolve o rascunho"); ok(e.contains("Zap.prepara(c)"), "agenda pronta antes do pedido"); ok(c.contains("diz NÃO para parar"), "dá para parar");
        ok(rd("src/br/com/corridacerta/Voz.java").contains("ALTURA = 50"), "voz mais alta");
        ArrayList<Zap.Contato> ag = new ArrayList<>(); for (int i = 0; i < 8000; i++) ag.add(new Zap.Contato("Contato Número " + i, "55519" + (10000000 + i))); ag.add(new Zap.Contato("Karina", "5551999990001")); long t0 = System.nanoTime(); for (int i = 0; i < 20; i++) ok("Karina|tô chegando".equals(Zap.separaTxt("Karina dizendo que tô chegando", ag)), "acha"); long ms = (System.nanoTime() - t0) / 20_000_000; ok(ms < 200, "achar o nome em 8.000 contatos: " + ms + " ms");
        TimeZone.setDefault(TimeZone.getTimeZone("America/Sao_Paulo")); ok(Rota77Ledger.day(1798686000000L).equals("2026-12-31"), Rota77Ledger.day(1798686000000L)); TimeZone.setDefault(TimeZone.getTimeZone("UTC")); String u = Rota77Ledger.day(1798682400000L); ok(u.equals("2026-12-31"), "troca de fuso: " + u); TimeZone.setDefault(TimeZone.getTimeZone("America/Sao_Paulo")); ok(Rota77Ledger.day(1798682400000L).equals("2026-12-30"), "volta o fuso");
        ok(Gravador.grava(true, true, false) && Gravador.grava(true, false, true) && !Gravador.grava(false, true, true) && !Gravador.grava(true, false, false), "só grava em corrida"); String g = rd("src/br/com/corridacerta/Gravador.java"); ok(g.contains("boolean m = \"socorro\".equals(qual);") && c.contains("Gravador.pede(c, vid)"), "o comando também só grava em corrida, e para no fim dela");
        ok(Arrays.asList(rd("java-classes.txt").split("\\s+")).contains("Conversa"), "classe no APK"); System.out.println("ok " + ms);
    }
}
