import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.274 (Eric, 31/12 07:18-07:19): "O comando de enviar mensagem não está funcionando". As frases são as do diagnóstico dele. */
public class Mandar5274Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String rd(String f) throws Exception { return new String(Files.readAllBytes(Paths.get(f)), "UTF-8"); }
    public static void main(String[] a) throws Exception {
        String f = "Fala para minha esposa que eu vou demorar uns 15 minutos para chegar";
        ok(Comando.entende(f) == Comando.MANDAR && "minha esposa que eu vou demorar uns 15 minutos para chegar".equals(Comando.destino(f)), "a frase dele: " + Comando.destino(f));
        for (String x : new String[]{"avisa a Karina que tô chegando", "diz pro João que já vou", "manda pra mãe que tá tudo bem", "pergunta pra Karina se ela já saiu", "responde pra Karina que já vou", "mandar mensagem para minha esposa"}) ok(Comando.entende(x) == Comando.MANDAR, x);
        for (String x : new String[]{"fala mais alto", "manda para o conserto", "conta para dez"}) ok(Comando.entende(x) == Comando.NADA, x);
        ok(Comando.entende("responder que já vou") == Comando.RESPONDER && Comando.entende("responder a internet caiu") == Comando.RESPONDER, "responder continua");
        List<Zap.Contato> ag = Arrays.asList(new Zap.Contato("Amor", "5551999990001"), new Zap.Contato("João Pedro", "5551999990002"), new Zap.Contato("Vida Nova Farmácia", "5551999990003"));
        ok("Amor|eu vou demorar uns 15 minutos para chegar".equals(Zap.separaTxt(Comando.destino(f), ag)), "esposa salva como Amor: " + Zap.separaTxt(Comando.destino(f), ag));
        ok("".equals(Zap.separaTxt("minha sogra que já vou", ag)), "não acha: pergunta, não chuta");
        ok(Comando.sim(Arrays.asList("manda para ela")) == 1 && Comando.sim(Arrays.asList("pode mandar")) == 1 && Comando.sim(Arrays.asList("enviado")) == 1 && Comando.sim(Arrays.asList("para")) == -1 && Comando.sim(Arrays.asList("não manda")) == -1, "sim e não");
        ok(Comando.sim(Arrays.asList("Mando?")) == 0 && Comando.sim(Arrays.asList("mando ou não")) != 1, "a própria pergunta nunca vira sim");
        String c = rd("src/br/com/corridacerta/Comando.java"), z = rd("src/br/com/corridacerta/Zap.java");
        ok(c.contains("if (tent >= 2)") && c.contains("semResposta(c, r, sn, tent)") && c.contains("Escuta.provado"), "silêncio pergunta de novo e usa o ouvido que funciona");
        ok(z.contains("Comando.confirma(") && z.contains("Comando.janela(") && !z.contains("Enviar?") && !z.contains("Store.prefs"), "confirma sempre; a mensagem não vai para o disco");
        ok(Arrays.asList(rd("java-classes.txt").split("\\s+")).contains("Apelidos"), "classe vai no APK"); System.out.println("ok");
    }
}
