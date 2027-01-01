import br.com.corridacerta.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
/** 5.286 (Eric, 01/01 08:28: "comando, enviar mensagem para a esposa... fazer tudo de uma vez só"; "viu quantas vezes eu tive que falar?"). */
public class Frase5286Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String rd(String f) throws Exception { return new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/" + f + ".java")), "UTF-8"); }
    static List<Ouvido.P> f(String s) { List<Ouvido.P> l = new ArrayList<>(); double t = 0; for (String w : s.split(" ")) { String[] x = w.split(":"); l.add(new Ouvido.P(x[0], x.length > 1 ? Double.parseDouble(x[1]) : 1, t, t + 0.4)); t += 0.4; } return l; }
    static String n(String s, boolean d, String... nomes) { Ouvido.Nome n = Ouvido.nome(f(s), new HashSet<>(Arrays.asList(nomes)), d); return n == null ? "" : n.nome + "|" + Math.round(n.certeza * 100) + "|" + Math.round(n.fim * 10); }
    static byte[] wav(int hz, int can, int n) { ByteBuffer b = ByteBuffer.allocate(44 + n * 2 * can).order(ByteOrder.LITTLE_ENDIAN); b.put("RIFF".getBytes()).putInt(36 + n * 2 * can).put("WAVEfmt ".getBytes()).putInt(16).putShort((short) 1).putShort((short) can).putInt(hz).putInt(hz * 2 * can).putShort((short) (2 * can)).putShort((short) 16).put("data".getBytes()).putInt(n * 2 * can); for (int i = 0; i < n; i++) for (int c = 0; c < can; c++) b.putShort((short) (i % 1000)); return b.array(); }
    public static void main(String[] a) throws Exception {
        // o nome dentro da frase
        ok("esposa|90|16".equals(n("comando mandar mensagem esposa:0.9", true, "esposa", "mãe")), "nome"); ok("".equals(n("esposa mandar mensagem", true, "esposa")), "só depois de mensagem"); ok("joão pedro|80|12".equals(n("mensagem joão:0.9 pedro:0.7 mãe", true, "joão", "joão pedro", "mãe")), "o mais comprido"); ok("mãe|100|8".equals(n("a mãe", false, "mãe")), "resposta solta"); ok("".equals(n("comando mandar mensagem", true, "esposa")), "sem nome");
        ok("".equals(n("comando mandar mensagem a a a joão", true, "joão")), "nome longe de mensagem não vale");
        List<String> fr = Ouvido.frases(Arrays.asList("esposa"), "mensagem"); ok(fr.contains("mensagem para a esposa") && fr.contains("comando enviar mensagem para") && !fr.contains("esposa"), "frases inteiras"); ok(Ouvido.frases(Arrays.asList("esposa"), null).contains("esposa"), "resposta");
        // lista curta: quem é quem, família da agenda, quem já recebeu
        List<Zap.Contato> ag = Arrays.asList(new Zap.Contato("Karina Vida", "5551999990001"), new Zap.Contato("Mãe", "5551999990002"), new Zap.Contato("Marcos Zarp", "5551999990003"), new Zap.Contato("Zé", "5551999990004")); Map<String, String> ap = new HashMap<>(); ap.put("esposa", "Karina Vida"); ap.put("chefe", "Fulano Apagado"); Map<String, Integer> v = new HashMap<>(); v.put("Marcos Zarp", 3); v.put("Não Existe", 9);
        Set<String> l = Zap.curtos(ag, ap, v); ok(l.contains("esposa") && l.contains("mãe") && l.contains("marcos") && l.contains("marcos zarp") && !l.contains("chefe") && !l.contains("não") && !l.contains("sogra") && l.size() < 12, "lista curta: " + l);
        ok(Arrays.asList("maria", "ana").equals(Zap.comuns(Arrays.asList(new Zap.Contato("Maria Um", "1"), new Zap.Contato("Maria Dois", "2"), new Zap.Contato("Ana", "3"), new Zap.Contato("Zé", "4")), 5)), "nomes comuns");
        // conversa aberta só quando ele não disse nome
        ok(Zap.soPediu("?mandar mensagem") && !Zap.soPediu("?mandar mensagem para") && !Zap.soPediu("?mandar mensagem [unk]") && !Zap.soPediu("?enviar mensagem esposa") && !Zap.soPediu(null), "disse nome: nunca vai para a conversa que está aberta");
        // tem mensagem depois do nome?
        short[] p = new short[16000 * 4]; Random r = new Random(1); for (int i = 0; i < p.length; i++) p[i] = (short) ((i > 8000 && i < 24000 || i > 30000 && i < 50000 ? 4000 : 60) * r.nextGaussian() / 2); ok(Zap.vozDepois(p, 24000) && !Zap.vozDepois(p, 50000) && !Zap.vozDepois(new short[100], 0), "voz depois do nome");
        // o detector do app só dá o NOME; a sobra nunca vira mensagem (08:26 de 01/01)
        ok(rd("Zap").contains("separa(nm, ag, ap); y.texto = \"\";"), "sobra do nome não é mensagem");
        // leitor
        ok(Leitor.nota("Avisa que eu chego em casa em 10 minutos", Leitor_FRASE()) == 1 && Leitor.nota("", Leitor_FRASE()) == 0 && Leitor.nota("vire à direita em duzentos metros", Leitor_FRASE()) < 0.3, "nota"); ok(Leitor.hora(false, 0, 0, 1_800_000_000_000L) && !Leitor.hora(true, 0, 0, 1_800_000_000_000L) && !Leitor.hora(false, 4, 0, 1_800_000_000_000L) && !Leitor.hora(false, 1, 1_800_000_000_000L - 60_000, 1_800_000_000_000L), "prova com limite"); ok(Leitor.ganho(0) == 1 && Leitor.ganho(30000) == 1 && Leitor.ganho(500) == 8 && Leitor.ganho(10000) == 2, "ganho");
        ok(Leitor.wav(wav(24000, 1, 24000)).length == 16000 && Leitor.wav(wav(22050, 2, 22050)).length == 16000 && Leitor.wav(new byte[20]) == null, "wav"); short[] w = Leitor.wav(wav(16000, 1, 3000)); ok(w[10] == 10 && w[999] == 999, "mesmo som");
        // resposta ligeira: com o barulho já conhecido, a voz conta desde o começo
        int[] b = new int[60]; Arrays.fill(b, 200); Ouvido.Nivel velho = new Ouvido.Nivel(), novo = new Ouvido.Nivel(b); int x = 0, y = 0; for (int i = 0; i < 6; i++) { if (velho.passo(2500)) x++; if (novo.passo(2500)) y++; } ok(x == 0 && y >= 5, "resposta ligeira: " + x + "/" + y); ok(Ditado.acabou(5, 10, 20, false) && !Ditado.acabou(5, 10, 20, true), "nome termina mais ligeiro");
        ok(Escuta.intencao("?enviar mensagem") == Comando.MANDAR && Arrays.asList(Comando.entende("enviar mensagem para a esposa tô chegando")).contains(Comando.MANDAR), "enviar"); System.out.println("ok 5.286 tudo numa frase");
    }
    static String Leitor_FRASE() { return "avisa que eu chego em casa em dez minutos"; }
}
