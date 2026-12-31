import br.com.corridacerta.*;
import java.util.*;
/** 5.282 (Eric, 31/12 15:02): "falei comando 22 mil vezes, não deu certo". 5.283 (15:44): "aquele barulho continua... conectando e desconectando"; "é só ligar quando tem um comando". */
public class Comando5282Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String d(String f, double... c) { return d(false, f, c); }
    static String d(boolean arm, String f, double... c) { List<String> p = Arrays.asList(f.split(" ")); List<Double> l = new ArrayList<>(); for (int i = 0; i < p.size(); i++) l.add(i < c.length ? c[i] : 1.0); return Ouvido.decide(p, l, arm); }
    public static void main(String[] a) throws Exception {
        ok(!Gravador.calaPara(false, 2) && !Gravador.calaPara(false, 50) && Gravador.calaPara(true, 2), "corrida não cala o comando; socorro cala");
        ok(Comando.soChamou(Arrays.asList("comando")) && Comando.soChamou(Arrays.asList("Comando.")) && !Comando.soChamou(Arrays.asList("comando fase 2")) && !Comando.soChamou(Arrays.asList("fase 2")) && !Comando.soChamou(null), "só a palavra: continua ouvindo");
        for (String f : Ouvido.FRASES) { ok(Comando.entende(f) != Comando.NADA, "frase pronta tem que ser um comando: " + f); ok(f.equals(d("comando " + f)), "frase pronta: " + f); ok(d(f) == null, "sem comando não faz nada: " + f); }
        ok(Comando.entende("fase dois") == 2 && Comando.entende("cortar internet") == Comando.CORTAR && Comando.entende("religar a internet") == Comando.RELIGAR, "ordens");
        ok("!".equals(d("comando")) && d("comando abrir").startsWith("?") && d("comando mandar mensagem").startsWith("?") && d("comando socorro").startsWith("?"), "o resto só chama");
        ok(d("comendo um lanche") == null && d("eu recomendo") == null && d("o comando fase dois") == null && "!".equals(d("comando", 0.6)) && d("comando", 0.5) == null && d("comando fase dois", 0.5, 1, 1) == null, "conversa não chama"); ok("x".equals(d("comando lado perto")) && "fase dois".equals(d(true, "fase dois")) && "fase dois".equals(d(true, "comando fase dois")) && d(true, "abrir").startsWith("?") && d(true, "[unk]") == null, "comando, pausa, ordem"); ok(d("comando fase dois", 1, 0.5, 1).startsWith("?") && d("comando ligar rota", 1, 0.9, 1).startsWith("?"), "na dúvida pergunta em vez de fazer");
        // 5.284: não esquece do que se trata
        ok(Escuta.intencao(d("comando mandar mensagem")) == Comando.MANDAR && Escuta.intencao("?mandar mensagem parar dizendo") == Comando.MANDAR && Escuta.intencao("?mandar áudio") == Comando.AUDIO && Escuta.intencao(d("comando abrir")) == Comando.ABRIR && Escuta.intencao("?ir para rua") == Comando.IR && Escuta.intencao("?responder") == Comando.RESPONDER && Escuta.intencao("?") == Comando.NADA && Escuta.intencao(d("comando socorro")) == Comando.NADA, "intenção");
        for (String f : new String[]{"Waze", "abrir Waze", "o WhatsApp"}) ok(Comando.entende(Comando.completa(Comando.ABRIR, Arrays.asList(f))) == Comando.ABRIR, "abrir: " + f); for (String f : new String[]{"Rua Bento Gonçalves", "rua Júlio de Castilhos 300", "ir para a rua Bento Gonçalves"}) ok(Comando.entende(Comando.completa(Comando.IR, Arrays.asList(f))) == Comando.IR, "ir: " + f);
        List<Zap.Contato> ag = Arrays.asList(new Zap.Contato("Karina", "5551999990001"), new Zap.Contato("Esposa", "5551999990002"));
        ok(Zap.soTextoTxt("te amo", ag) && Zap.soTextoTxt("estou chegando em casa", ag) && !Zap.soTextoTxt("Karina estou chegando", ag) && !Zap.soTextoTxt("para minha esposa te amo", ag) && !Zap.soTextoTxt("mandar mensagem para a Karina dizendo te amo", ag) && !Zap.soTextoTxt("Fulano dizendo que já vou", ag) && !Zap.soTextoTxt("Fulano", ag), "só a mensagem: pergunta para quem");
        ok("Esposa|te amo".equals(Zap.separaTxt(Zap.pedido("para minha esposa te amo"), ag)) && "Karina|te amo".equals(Zap.separaTxt(Zap.pedido("mandar mensagem para a Karina dizendo te amo"), ag)), "nome e mensagem de uma vez"); ok(Zap.cancela("não") && Zap.cancela("cancelar") && !Zap.cancela("não vou conseguir ir hoje"), "desistir");
        String g = Ouvido.gramatica("comendo recomendo"); ok(new org.json.JSONArray(g).length() > 60 && g.contains("\"comendo\"") && g.contains("[unk]"), "gramática"); System.out.println("ok 5.283 detector do comando");
    }
}
