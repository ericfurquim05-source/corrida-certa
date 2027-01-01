import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
import org.vosk.*;
/** Roda o Motor do app (o mesmo código) nas falas geradas. Reprova se agir numa conversa ou se ouvir mal. */
public class Ouve {
    public static void main(String[] a) throws Exception {
        LibVosk.setLogLevel(LogLevel.WARNINGS); Model m = new Model(a[0]); Recognizer r = new Recognizer(m, 16000, Ouvido.gramatica(new String(Files.readAllBytes(Paths.get("apktool/assets/ouvido_palavras.txt")), "UTF-8")));
        TreeMap<String, Integer> t = new TreeMap<>(); int certo = 0, direto = 0, pos = 0, posDireto = 0, errou = 0, chamou = 0, neg = 0, livre = 0, livreOk = 0;
        Set<String> curta = new HashSet<>(Arrays.asList("esposa", "mãe", "pai", "irmã", "sogra", "karina", "joão", "marcos", "amor")); int nTem = 0, nCerto = 0, nConf = 0, nErr = 0, nChama = 0; long ms = 0; int nl = 0;
        for (String l : Files.readAllLines(Paths.get("w/lista.txt"))) {
            String[] x = l.split("\\|", -1); byte[] b = Files.readAllBytes(Paths.get("w/" + x[0] + ".pcm"));
            if (x[1].equals("NOME") || x[1].equals("SO")) { // 5.286: o nome dentro da frase, com a fala que o detector entrega
                boolean so = x[1].equals("SO"); short[] s = new short[b.length / 2]; for (int j = 0; j < s.length; j++) s[j] = (short) (b[2 * j] & 255 | b[2 * j + 1] << 8); String quer = x[5].split("#", -1)[1].toLowerCase(), cauda = x[5].split("#", -1)[2]; boolean fora = quer.startsWith("fora "); String dec = "-";
                if (!so) { r.reset(); Ouvido.Motor k = new Ouvido.Motor(r); dec = ""; int fimq = 0; for (int i = 0; i + 1600 <= s.length && dec.isEmpty(); i += 1600) { String y = k.passo(Arrays.copyOfRange(s, i, i + 1600)); if (y != null) { dec = y; fimq = i + 1600; } } if (dec.startsWith("?") && Escuta.intencao(dec) == Comando.MANDAR) { nChama++; s = Arrays.copyOfRange(s, Math.max(0, fimq - k.tamanho * 1600), fimq); } else { t.merge("NOME o detector não chamou", 1, Integer::sum); System.out.println("VER " + l + " => " + dec); continue; } }
                long t0 = System.currentTimeMillis(); Ouvido.Nome n = Ouvido.procura(m, s, curta, so ? null : "mensagem"); ms += System.currentTimeMillis() - t0; nl++; String o = n == null || n.certeza < 0.7 ? "" : n.nome; boolean direto_ = n != null && n.certeza >= 0.85; if (!fora) nTem++; String res = o.isEmpty() ? fora ? "certo (não conhece)" : "pergunta" : o.equals(quer) ? direto_ ? "certo direto" : "certo, confirma" : direto_ ? "PESSOA ERRADA" : "errado, confirma"; if (res.equals("certo direto")) nCerto++; if (res.equals("certo, confirma")) nConf++; if (res.equals("PESSOA ERRADA")) nErr++;
                t.merge(x[1] + (fora ? " fora" : "") + " barulho" + x[3] + " cauda" + cauda.length() + " " + res, 1, Integer::sum); if (!res.startsWith("certo")) System.out.println("VER " + l + " => " + dec + " | " + (n == null ? "nada" : n.nome + " " + n.certeza)); if (!so && !fora && n != null && o.equals(quer)) t.merge("NOME voz depois " + (cauda.isEmpty() ? "sem mensagem " : "com mensagem ") + Zap.vozDepois(s, (int) (n.fim * 16000)), 1, Integer::sum); continue; }
            r.reset(); Ouvido.Motor k = new Ouvido.Motor(r); List<String> d = new ArrayList<>();
            for (int i = 0; i + 3200 <= b.length; i += 3200) { short[] q = new short[1600]; for (int j = 0; j < 1600; j++) q[j] = (short) (b[i + 2 * j] & 255 | b[i + 2 * j + 1] << 8); String y = k.passo(q); if (y != null) d.add(y.replace(" a ", " ")); }
            String q = String.join(",", d), res, fim = d.isEmpty() ? "" : d.get(d.size() - 1); if (d.size() > 1 && fim.equals("x") && d.get(0).equals("!")) fim = "!";
            boolean age = false; for (String y : d) if (!y.matches("[?!x].*")) age = true; int quer = x[5].isEmpty() ? 0 : Comando.entende(x[5]);
            if (x[1].equals("POS")) { pos++; if (x[4].equals("0")) posDireto++; boolean ok = quer == 0 ? fim.equals("!") : age && Comando.entende(fim) == quer && (quer < 60 || fim.contains("desligar") == x[5].contains("desligar")); if (ok) { certo++; res = "certo"; if (x[4].equals("0")) direto++; } else if (age) { res = "ERRADO"; errou++; } else res = q.isEmpty() ? "nao ouviu" : fim.startsWith("?") ? "chamou" : "pede de novo"; }
            else if (x[1].equals("LIVRE")) { livre++; res = q; int in = fim.startsWith("?") ? Escuta.intencao(fim) : -1; if (in == (x[5].startsWith("mandar") ? Comando.MANDAR : x[5].startsWith("abrir") ? Comando.ABRIR : in) && in >= 0) livreOk++; } else { neg++; res = age ? "AGIU" : q.contains("?") ? "abriu o Google" : q.contains("!") ? "so vibrou" : q.isEmpty() ? "quieto" : "etiqueta"; if (q.contains("?")) chamou++; if (age) errou++; }
            t.merge(x[1] + " barulho" + x[3] + (x[4].equals("1") ? " pausa" : "") + " " + res, 1, Integer::sum); if (!res.equals("certo") && !res.equals("quieto") && !(x[1].equals("LIVRE") && q.startsWith("?") && false)) System.out.println("VER " + l + " => " + q);
        }
        System.out.println("RESUMO nomes: direto " + nCerto + ", confirma " + nConf + " de " + nTem + ", pessoa errada " + nErr + ", chamou " + nChama + ", " + ms / Math.max(1, nl) + " ms cada");
        for (Map.Entry<String, Integer> e : t.entrySet()) System.out.println("TOTAL " + e); System.out.println("RESUMO direto " + direto + "/" + posDireto + ", certo " + certo + "/" + pos + ", livre " + livreOk + "/" + livre + ", conversa abriu o Google " + chamou + "/" + neg + ", acao errada " + errou);
        if (direto < posDireto * 0.88 || certo < pos * 0.75 || chamou > neg * 0.04 || errou > pos * 0.02 || livreOk < livre * 0.9) System.exit(1);
    }
}
