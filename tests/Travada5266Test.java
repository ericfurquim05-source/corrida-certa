import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.266 (Eric, 29/12 20:23: "demorando demais para negociar no 99", "botão de restaurar", "clico e tem um delay gigantesco"; diagnóstico das 20:24: 269 travadas, a pior de 210 s). */
public class Travada5266Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String rd(String f) throws Exception { return new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/" + f + ".java")), "UTF-8"); }
    static String linhas(String f, String a, String b) throws Exception { String s = rd(f); int i = s.indexOf(a); ok(i >= 0, f + ": " + a); int j = s.indexOf(b, i); return s.substring(i, j < 0 ? s.length() : j); }
    public static void main(String[] z) throws Exception {
        // leitores fora da linha principal
        for (String f : new String[]{"Receipt99Reader", "Rota77Acceptor", "Negocia99", "Watch77", "Shot99", "Bloqueio"}) { String s = rd(f).replaceAll("(?s)public static void testSound.*?\n", ""); ok(!s.contains("getMainLooper"), f + " não usa a linha principal"); }
        ok(!linhas("UberReader", "static void poll(", "static void notified").contains("getMainLooper"), "Uber lido fora da linha principal");
        String ev = linhas("Receipt99Reader", "public static void event(", "private static void evento("); ok(!ev.contains("read(") && ev.contains("Olhos.passa(\"99\"") && ev.contains("Olhos.passa(\"uber\""), "evento só passa o recado");
        for (String f : new String[]{"TagPanel99", "Shot99", "BubbleFace"}) ok(!rd(f).contains("getRootInActiveWindow"), f + " não espera o outro app");
        ok(!linhas("Rota77Acceptor", "private static AccessibilityWindowInfo visibleWindow", "private void readingSample").contains("getRoot()"), "janela de cima sem perguntar pro app");
        String sm = new String(Files.readAllBytes(Paths.get("apktool/smali/br/com/corridacerta/CopilotService.smali")), "UTF-8"); String sc = sm.substring(sm.indexOf(".method private scan()V")); sc = sc.substring(0, sc.indexOf(".end method")); ok(!sc.contains(";->getRoot()") && !sc.contains("getRootInActiveWindow") && sc.contains("Olhos;->raiz(") && sc.contains("Olhos;->raizAtiva("), "serviço só abre a tela do Rota");
        ok(new String(Files.readAllBytes(Paths.get("java-classes.txt")), "UTF-8").contains("Olhos"), "entra no APK");
        ok(Olhos.perguntaDeNovo(null, 5) && !Olhos.perguntaDeNovo(1000L, 2500) && Olhos.perguntaDeNovo(1000L, 3000), "janela muda: pergunta de 2 em 2 s");
        ok(Olhos.importante(1) && Olhos.importante(64) && Olhos.importante(32) && !Olhos.importante(2048), "toque, notificação e janela nova nunca são juntados");
        // negociação
        ok(Negocia99.jaEnviada("passageiro confirmando sua oferta foi enviada ao passageiro. em breve teremos uma resposta. 20s") && !Negocia99.jaEnviada("sua oferta r$ 10,40 +0,5 confirmar oferta"), "29/12 19:17: proposta já enviada na mão solta na hora");
        String of = "negocia r$8,11 aceitar por r$8,11 r$8,52";
        ok(Negocia99.lapisDeNovo(false, false, 1200, of) && !Negocia99.lapisDeNovo(true, false, 1200, of) && !Negocia99.lapisDeNovo(false, true, 1200, of) && !Negocia99.lapisDeNovo(false, false, 500, of) && !Negocia99.lapisDeNovo(false, false, 1200, "sua oferta confirmar oferta") && !Negocia99.lapisDeNovo(false, false, 1200, "escolha uma aceitar por r$8,11"), "lápis que não abriu: uma vez de novo");
        ok(Shot99.intervalo(true, false, false) <= 400 && Negocia99.TOQUE_ESPERA_MS <= 250, "lê mais rápido com a tela da proposta aberta");
        ok(rd("Negocia99").contains("n = 1; if (System.currentTimeMillis() - now > FRESH_MS)"), "continua um toque por vez, só com leitura nova");
        // botões
        ok(Painel.passo(200, 10, 150, 600) == 210 && Painel.passo(595, 10, 150, 600) == 600 && Painel.passo(150, -10, 150, 600) == 150, "passo com limites");
        int v = 200; for (int i = 0; i < 5; i++) v = Painel.passo(v, 10, 150, 600); ok(v == 250, "de 2,00 a 2,50 são 5 cliques");
        ok(Painel.valorTxt("R$ 2,00/km", 250).replace(" ", "").equals("R$2,50/km") && Painel.valorTxt("3,0 km", 35).equals("3,5 km") && Painel.valorTxt("R$ 9,00", 950).replace(" ", "").equals("R$9,50"), "formato: " + Painel.valorTxt("R$ 2,00/km", 250));
        String st = linhas("Painel", "private View stepper(String label, final boolean on, String value, final String onKey, final String valKey, final int def, final int step, final int min, final int max, boolean withSwitch)", "if (withSwitch)"); ok(!st.contains("render()"), "o clique não redesenha a tela");
        Map<String, Integer> m = Negocia99.padrao(); ok(m.get(Negocia99.PREF_99) == 150 && m.get(Negocia99.PREF_ROTA) == 150 && m.get(Negocia99.PREF_MIN99) == 900 && m.get(Negocia99.PREF_DE99) == 120 && m.get(Negocia99.PREF_CURTA) == 200 && m.get(Negocia99.PREF_TERCEIRA_ATE) == 200, "restaurar: a regra combinada");
        ok(rd("Painel").contains("Negocia99.restaura(this)") && rd("Painel").contains("Negocia99.desfaz(this)"), "botões na tela");
        ok(Receipt99.normalized("  Saída  às\n21:59 ÇÃO ").equals("saida as 21:59 cao") && Receipt99.normalized("ABC  d").equals("abc d"), "texto igual ao de antes");
        System.out.println("ok 5.266 sem travadas");
    }
}
