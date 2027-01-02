import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.273 (Eric, 31/12 06:43): gatilho "comando", abrir apps, WhatsApp por voz com confirmação, e o bônus por viagem do Uber na conta. */
public class Escuta5273Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String rd(String f) throws Exception { return new String(Files.readAllBytes(Paths.get(f)), "UTF-8"); }
    static int cmd(String f) { List<String> l = Escuta.chamou(Arrays.asList(f)); return l.isEmpty() ? -1 : Comando.entende(l); }
    public static void main(String[] z) throws Exception {
        // só vale com o gatilho
        ok(cmd("comando religar a internet") == Comando.RELIGAR && cmd("Comando, cortar a internet") == Comando.CORTAR && cmd("comando fase 1") == 1 && cmd("comando, fase dois") == 2 && cmd("ô comando fase 3") == 3, "com o gatilho");
        for (String f : new String[]{"religar a internet", "cortar a internet", "fase 2", "me leva pra fase 3 do loteamento", "recomendando fase 2", "o passageiro falou de internet"}) ok(cmd(f) == -1, "sem o gatilho não faz nada: " + f);
        ok(cmd("comando") == 0 && Escuta.depois("comando").isEmpty(), "só o gatilho: abre para ouvir"); ok("fase 2".equals(Escuta.depois("eu disse comando, não, comando fase 2")), "vale o último");

        // abrir
        ok(Comando.app("abrir WhatsApp") == 0 && Comando.app("abre o whats") == 0 && Comando.app("abrir a 99") == 1 && Comando.app("abrir noventa e nove") == 1 && Comando.app("abrir o Uber") == 2 && Comando.app("abre o Rota") == 3 && Comando.app("abrir o Waze") == 4 && Comando.app("abrir mapa") == 5 && Comando.app("abrir a porta") == -1, "abrir apps"); ok(Comando.entende("abrir o WhatsApp") == Comando.ABRIR && Comando.entende("abrir Spotify") == Comando.ABRIR, "comando de abrir (5.276: qualquer app)");
        // ler, responder, mandar
        for (String f : new String[]{"ler mensagem", "ler as mensagens", "lê a mensagem", "ler o WhatsApp"}) ok(Comando.entende(f) == Comando.LER, f);
        ok("tô chegando, cinco minutos".equals(Comando.resposta("responder tô chegando, cinco minutos")) && "já vou".equals(Comando.resposta("Responda que já vou")) && "ok".equals(Comando.resposta("responder mensagem dizendo ok")) && "".equals(Comando.resposta("responder")) && Comando.resposta("fase 2") == null, "texto da resposta com acento");
        ok(Comando.entende("responder não vou conseguir hoje") == Comando.RESPONDER && Comando.entende("responder a internet caiu, corta a fase 2") == Comando.RESPONDER, "o texto livre não vira outro comando");
        ok("Karina dizendo que tô chegando".equals(Comando.destino("mandar mensagem para a Karina dizendo que tô chegando")) && "João oi".equals(Comando.destino("manda um zap pro João oi")) && "mãe".equals(Comando.destino("mensagem para mãe")) && Comando.destino("mandar para o conserto") == null, "destino");
        ok(Comando.temTextoTeste(Comando.MANDAR) && !Comando.temTextoTeste(Comando.CORTAR), "texto livre espera a frase inteira");
        List<Zap.Contato> ag = Arrays.asList(new Zap.Contato("Karina", "5551999990001"), new Zap.Contato("João Pedro", "5551999990002"), new Zap.Contato("João Borracheiro", "5551999990003"), new Zap.Contato("Mãe", "5551999990004"), new Zap.Contato("Karina", "5551999990001"));
        ok("Karina|tô chegando".equals(Zap.separaTxt("Karina dizendo que tô chegando", ag)) && "João Pedro|vem aqui".equals(Zap.separaTxt("João Pedro vem aqui", ag)) && "Mãe|".equals(Zap.separaTxt("minha mãe", ag)), "separa o nome do texto: " + Zap.separaTxt("Karina dizendo que tô chegando", ag)); ok(Zap.separaTxt("João oi", ag).equals("?2"), "dois com o mesmo nome: pergunta"); ok(Zap.separaTxt("Fulano oi", ag).equals(""), "não está na agenda: não manda");
        ok("5551999990001".equals(Zap.fone("(51) 99999-0001")) && "5551999990001".equals(Zap.fone("+55 51 99999-0001")) && "5551999990001".equals(Zap.fone("051999990001")) && "5551999990001".equals(Zap.fone("99999-0001")) && Zap.fone("190") == null, "número do WhatsApp");
        // nada sai sem o sim
        ok(Comando.sim(Arrays.asList("enviar")) == 1 && Comando.sim(Arrays.asList("sim")) == 1 && Comando.sim(Arrays.asList("pode mandar")) == 1, "enviar"); ok(Comando.sim(Arrays.asList("não envia")) == -1 && Comando.sim(Arrays.asList("cancelar")) == -1 && Comando.sim(Arrays.asList("enviar", "não enviar")) == -1, "o não ganha"); ok(Comando.sim(null) == 0 && Comando.sim(Arrays.asList("vira na próxima rua")) == 0 && Comando.sim(Arrays.asList("ele disse que vai mandar o dinheiro amanhã cedo")) == 0, "conversa não é sim");
        ok(Zap.nome("Karina (3 mensagens)").equals("Karina") && Zap.nome("Mãe ❤").startsWith("Mãe"), "nome limpo");
        String zp = rd("src/br/com/corridacerta/Zap.java"), cm = rd("src/br/com/corridacerta/Comando.java"), es = rd("src/br/com/corridacerta/Escuta.java");
        ok(zp.contains("Comando.sim(x) <= 0") && zp.indexOf(".performAction(") > 0 && zp.contains("campo.getText().toString().trim().equals(t.trim())"), "confirma antes de enviar e confere o campo"); ok(!zp.contains("Store.prefs") && !zp.contains("putString("), "mensagem nunca vai para o disco"); ok(es.contains("Voz.falando()"), "não escuta a própria voz lendo mensagem"); ok(es.contains("getBoolean(PREF, false)"), "escutar sem tocar começa desligado");

        // bônus do Uber: ele perguntou para fechar R$2/km com +R$5
        ok(Uber.comBonus(500, 5, 500, 200) && !Uber.comBonus(500, 5.2, 500, 200) && Uber.comBonus(700, 6, 500, 200) && !Uber.comBonus(783, 7.8, 500, 200), "R$1/km vale até 5 km"); ok(!Uber.comBonus(500, 5, 0, 200), "sem bônus: não"); /* 5.287: não liga mais sozinho */ ok(new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("src/br/com/corridacerta/Uber.java")), "UTF-8").contains("p.getBoolean(BONUS_ON, false)"), "bônus só quando ele liga no botão"); ok(!Uber.comBonus(602, 5.4, 0, 200), "01/01 14:36: R$6,02 em 5,4 km não é boa");
        // 06:49: fase vale para Rota, 99 e Uber; ele monta e salva; falas de duas ou três palavras
        for (int f = 1; f <= 3; f++) { Map<String, Integer> m = Fases.padrao(f); int v = f == 1 ? 165 : 100 + 50 * f; /* 5.290 */ ok(m.get(Negocia99.PREF_99) == v && m.get(Negocia99.PREF_ROTA) == v && m.get(UberReader.PREF_ALERTA_RATE) == v && m.get(UberReader.PREF_AMARELO) < v, "fase " + f + " igual nos três"); ok(UberReader.cor(v * 8L, 8, 1000, v, m.get(UberReader.PREF_AMARELO)) == UberReader.VERDE && UberReader.cor(v * 8L - 8, 8, 1000, v, m.get(UberReader.PREF_AMARELO)) == UberReader.AMARELO, "aviso do Uber na fase " + f); }
        Map<String, Integer> meu = Fases.padrao(2); meu.put(Negocia99.PREF_99, 230); ok(Fases.junta(2, new org.json.JSONObject(meu).toString()).equals(meu), "o que ele salvou volta igual");
        String fs = rd("src/br/com/corridacerta/Fases.java"), pn = rd("src/br/com/corridacerta/Painel.java"), ng = rd("src/br/com/corridacerta/Negocia99.java"); ok(pn.contains("\"Salvar fase \" + faseEdita") && pn.contains("Fases.salva(this, faseEdita, rascunho)"), "botão de salvar"); ok(ng.indexOf("Fases.migra(c, p)") > 0 && ng.indexOf("Fases.migra(c, p)") < ng.indexOf("n99Cents = p.getInt(PREF_99"), "a fase 2 é corrigida antes de ler a régua");
        ok(cmd("comando cortar") == Comando.CORTAR && cmd("comando religar") == Comando.RELIGAR && cmd("comando dois") == 2 && cmd("comando 3") == 3 && Comando.entende("cortar o cabelo") == 0 && Comando.entende("dois minutos") == 0, "uma palavra só");
        String mf = rd("apktool/AndroidManifest.xml"); ok(mf.contains("BIND_NOTIFICATION_LISTENER_SERVICE") && mf.contains("READ_CONTACTS"), "permissões");
        ok(!rd("apktool/res/xml/copilot_service.xml").contains("isAccessibilityTool"), "não se declara ferramenta para deficiente");
        List<String> cl = Arrays.asList(rd("java-classes.txt").split("\\s+")); for (String c : new String[]{"Escuta", "Zap", "Avisos"}) ok(cl.contains(c), c + " entra no APK");
        System.out.println("ok 5.273 gatilho, WhatsApp e bônus");
    }
}
