import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.281 (Eric, 31/12 14:02): "fica tentando toda hora, fica um barulhinho" e "não tá gravando vídeo". */
public class Quieto5281Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String rd(String f) throws Exception { return new String(Files.readAllBytes(Paths.get(f)), "UTF-8"); }
    static int conta(int[] v) { Ouvido.Nivel n = new Ouvido.Nivel(); int k = 0; for (int x : v) if (n.passo(x)) k++; return k; }
    public static void main(String[] a) throws Exception {
        int[] q = new int[600]; for (int i = 0; i < q.length; i++) q[i] = 200 + (i * 37) % 60; ok(conta(q) == 0, "carro em silêncio não chama o reconhecimento: " + conta(q)); for (int i = 0; i < q.length; i++) q[i] = 1500 + (i * 53) % 400; ok(conta(q) == 0, "estrada barulhenta também não: " + conta(q));
        for (int i = 300; i < 312; i++) q[i] = 4000; ok(conta(q) >= 10, "fala por cima do barulho: " + conta(q)); for (int i = 300; i < 312; i++) q[i] = 1700; q[305] = 9000; ok(conta(q) == 0, "uma batida só não é fala"); ok(Ouvido.rms(new short[]{100, -100, 100, -100}, 4) == 100 && Ouvido.rms(new short[0], 0) == 0, "volume");
        ok(Escuta.naoServe(true, 0, 0, true) && Escuta.naoServe(false, 4, 0, true) && Escuta.naoServe(false, 0, 25, false) && !Escuta.naoServe(false, 3, 100, true) && !Escuta.naoServe(false, 0, 24, false), "se não servir no celular, volta para a escuta antiga");
        String e = rd("src/br/com/corridacerta/Escuta.java"), o = rd("src/br/com/corridacerta/Ouvido.java"), p = rd("src/br/com/corridacerta/Painel.java"), g = rd("src/br/com/corridacerta/Gravador.java"), f = rd("src/br/com/corridacerta/Filme.java"); ok(e.contains("EXTRA_AUDIO_SOURCE, cano.le") && e.contains("Ouvido.liga(c)"), "microfone aberto uma vez só"); ok(!o.contains("FileOutputStream(") && !o.contains("Trail.log"), "o que ouve não vai para o disco"); ok(g.contains("!Escuta.noCano(c)") && g.contains("if (++semSom == 1)"), "gravação e escuta juntas, e um aviso só");
        int i = p.indexOf("req == REQ_CAM || req == REQ_MIC"); ok(i > 0 && p.substring(i, i + 400).contains("putBoolean(Filme.PREF, true)"), "permitiu a câmera: já liga o vídeo"); ok(f.contains("p.contains(PREF)") && f.contains("falhas < 2"), "liga para quem já tinha permitido; no máximo 2 tentativas por corrida"); ok(Arrays.asList(rd("java-classes.txt").split("\\s+")).contains("Ouvido"), "classe no APK"); System.out.println("ok");
    }
}
