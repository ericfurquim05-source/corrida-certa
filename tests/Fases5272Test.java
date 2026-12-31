import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.272 (Eric, 31/12 06:12 e 06:15): fases 1, 2 e 3 (Rota e 99) e comando de voz: cortar a internet, religar a internet, fase 1/2/3. */
public class Fases5272Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String rd(String f) throws Exception { return new String(Files.readAllBytes(Paths.get(f)), "UTF-8"); }
    static void ouve(int k, String... fs) { for (String f : fs) ok(Comando.entende(f) == k, "\"" + f + "\" deu " + Comando.entende(f) + ", esperava " + k); }
    public static void main(String[] z) throws Exception {
        int[] r = {150, 200, 250};
        for (int f = 1; f <= 3; f++) { Map<String, Integer> m = Fases.padrao(f); ok(m.get(Negocia99.PREF_ROTA) == r[f - 1] && m.get(Negocia99.PREF_99) == r[f - 1], "fase " + f + ": Rota e 99 no mesmo valor"); ok(m.get(Negocia99.PREF_DE99) < r[f - 1] && m.get(Negocia99.PREF_CURTA) > r[f - 1], "negocia abaixo e curta acima da régua"); }
        ok(Fases.padrao(1).get(Negocia99.PREF_DE99) == 120 && Fases.padrao(1).get(Negocia99.PREF_CURTA) == 200, "fase 1 = o que ele já usa hoje");
        ok(Fases.perto(150) == 1 && Fases.perto(200) == 2 && Fases.perto(250) == 3 && Fases.perto(300) == 3, "começa na fase mais perto do que ele usa");
        Map<String, Integer> g = Fases.junta(2, "{\"" + Negocia99.PREF_ROTA + "\":210,\"" + Negocia99.PREF_99 + "\":5}"); ok(g.get(Negocia99.PREF_ROTA) == 210 && g.get(Negocia99.PREF_99) == 200, "volta o que ele mexeu; valor estranho fica no padrão"); ok(Fases.junta(3, "lixo").equals(Fases.padrao(3)), "guardado estragado: padrão");
        ok(Fases.fala(2, 200).equals("Fase 2, a partir de 2 reais") && Fases.fala(1, 150).equals("Fase 1, a partir de 1 e 50"), "fala curta: " + Fases.fala(1, 150));
        // as réguas de cada fase nas contas de verdade
        Negocia99.neg99 = true; Negocia99.min99 = 900; Negocia99.reguaOn = true;
        for (int f = 1; f <= 3; f++) { Negocia99.reguaCents = Negocia99.n99Cents = r[f - 1]; Negocia99.curtaCents = r[f - 1] + 50; double q = r[f - 1] / 100.0;
            ok(Negocia99.n99Ok(r[f - 1] * 8L, 8) && !Negocia99.n99Ok(r[f - 1] * 8L - 10, 8), "99 na fase " + f); ok(Negocia99.rotaOk(1500, q, false) && !Negocia99.rotaOk(1500, q - 0.01, false), "Rota na fase " + f); }

        // comandos simples, do jeito que se fala e com erros comuns do reconhecimento
        ouve(Comando.RELIGAR, "religar a internet", "Religar internet", "religa a internet", "re ligar a internet", "ligar a internet", "liga a internet aí", "restaurar a internet", "liberar os aplicativos", "volta a internet", "relegar a internet", "liga de novo a internet");
        ouve(Comando.CORTAR, "cortar a internet", "Corta internet", "desligar a internet", "desliga a internet dos outros apps", "bloquear a internet", "tirar a internet");
        ouve(1, "fase 1", "fase um", "coloca na fase 1", "mudar para a fase um", "Face 1", "primeira fase"); ouve(2, "fase 2", "fase dois", "coloca na fase 2", "mudar para a fase 2", "frase 2", "segunda fase"); ouve(3, "fase 3", "fase três", "Mudar para a fase três", "face 3", "terceira fase");
        ouve(Comando.NADA, "", "oi tudo bem", "a internet tá ruim", "não religar a internet", "cortar a internet ou religar a internet", "fase 1 ou fase 2", "fase 4", "fase 12", "vira à direita", "fase 2 e cortar a internet", null);
        ok(Comando.entende(Arrays.asList("fazer dores", "fase dois")) == 2 && Comando.entende((List<String>) null) == 0, "usa a segunda versão do que ouviu");

        // cortar na mão: nunca o app da corrida
        ok(Bloqueio.menos(Bloqueio.B99) == (Bloqueio.BROTA | Bloqueio.BUBER) && Bloqueio.menos(Bloqueio.BROTA) == (Bloqueio.B99 | Bloqueio.BUBER) && Bloqueio.menos(0) == 7, "corta os outros"); ok(Bloqueio.nomes(6).equals("Rota e Uber") && Bloqueio.nomes(7).equals("noventa e nove, Rota e Uber"), "fala quem cortou");
        long t = 1_800_000_000_000L, m = 60_000L;
        ok(Bloqueio.manualVale(6, t, t, t, t + 20 * m), "vale na corrida"); ok(!Bloqueio.manualVale(6, t, t, 0, t + 20 * m), "acabou a corrida: solta"); ok(Bloqueio.manualVale(7, 0, t, 0, t + 30 * m) && !Bloqueio.manualVale(7, 0, t, t + 5 * m, t + 6 * m), "sem corrida: vale até começar uma"); ok(!Bloqueio.manualVale(7, 0, t, 0, t + 61 * m), "no máximo 1 h"); ok(!Bloqueio.manualVale(0, 0, t, 0, t), "nada cortado");

        String s = "src/br/com/corridacerta/", mf = rd("apktool/AndroidManifest.xml"), bm = rd(s + "BubbleMenu.java"), pa = rd(s + "Painel.java"), bl = rd(s + "Bloqueio.java");
        ok(mf.contains("android.permission.RECORD_AUDIO") && mf.contains("android.speech.RecognitionService") && mf.contains("ComandoTela"), "permissão do microfone, serviço de voz e tela");
        ok(bm.contains("Comando.fala(c)") && bm.contains("faseRow(c, d, right)") && bm.contains("Bloqueio.cortaVoz(c)"), "bolinha: dois toques, fases e cortar"); ok(pa.contains("section(\"Fases\")") && pa.contains("section(\"Comando de voz\")"), "Ajustes");
        ok(bl.split("manual = 0; solta\\(c\\)").length == 3, "religar por qualquer botão desfaz o corte na mão");
        List<String> cl = Arrays.asList(rd("java-classes.txt").split("\\s+")); ok(cl.contains("Fases") && cl.contains("Comando") && cl.contains("ComandoTela"), "entram no APK");
        System.out.println("ok 5.272 fases e comando de voz");
    }
}
