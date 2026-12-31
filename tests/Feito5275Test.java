import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.275 (Eric, 31/12 07:49): "não sei quando tá escutando", "tem que falar feito", "demorando demais". */
public class Feito5275Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String rd(String f) throws Exception { return new String(Files.readAllBytes(Paths.get(f)), "UTF-8"); }
    public static void main(String[] a) throws Exception {
        ok(Ouvindo.escreve(0, null).equals("🎤") && Ouvindo.escreve(2, "").endsWith("Escutando") && Ouvindo.escreve(2, "fase 2").endsWith("fase 2") && Ouvindo.escreve(3, "").endsWith("Feito"), "etiqueta");
        ok(!Ouvindo.escreve(2, "manda R$ 50,00 para ela").contains("R$"), "nunca parece preço de oferta");
        ok(Ouvindo.espera(0, 5000, 4000) && !Ouvindo.espera(0, 5000, 5001) && !Ouvindo.espera(2, 5000, 4000), "o feito fica na tela, e um comando novo aparece na hora");
        ok("Feito, fase 2".equals(Comando.falaFeito(2, "Fase 2")) && "Feito, internet cortada".equals(Comando.falaFeito(Comando.CORTAR, "Cortada")) && "Feito, internet religada".equals(Comando.falaFeito(Comando.RELIGAR, "Religada")) && "Feito".equals(Comando.falaFeito(Comando.ABRIR, "")) && "Feito, cortei os três".equals(Comando.falaFeito(Comando.CORTAR, "Cortei os três")), "fala feito");
        ok(!Comando.feito("Não entendi") && !Comando.feito("Não achei Waze") && !Comando.feito("Falta a permissão de VPN no aplicativo") && Comando.feito(""), "não diz feito quando não fez");
        ok(!Escuta.morta(true, 50, 60_000, 200) && Escuta.morta(true, 50, 60_000, 5000) && Escuta.morta(false, 0, 5000, 5000) && !Escuta.morta(true, 0, 10_000, 10_000), "só reabre a escuta que morreu");
        String e = rd("src/br/com/corridacerta/Escuta.java"), v = rd("src/br/com/corridacerta/Voz.java"), g = rd("src/br/com/corridacerta/Grava.java"), s = rd("apktool/smali/br/com/corridacerta/Store.smali"), o = rd("src/br/com/corridacerta/Ouvindo.java");
        ok(e.contains("if (sr == null) { if (!Store") && e.contains("local = !google") && !e.contains("deNovo(c, 1500)") && !e.contains("volta(c, 1500)"), "não fecha o microfone entre uma frase e outra");
        ok(v.contains("static void aquece(") && rd("src/br/com/corridacerta/Bloqueio.java").contains("Voz.aquece(c)"), "voz pronta desde o começo"); ok(o.contains("FLAG_NOT_TOUCHABLE"), "a etiqueta não pega toque");
        int i = s.indexOf(".method public static save("); ok(i > 0 && s.substring(i, s.indexOf(".end method", i)).contains("Grava;->depois") && s.contains("saveNow(Landroid/content/Context;)V") && g.contains("Olhos.linha(\"grava\")"), "histórico gravado fora da tela");
        ok(!rd("src/br/com/corridacerta/Painel.java").contains("snapshot()), k.getTimeInMillis())"), "tela inicial não copia o histórico inteiro");
        List<String> cl = Arrays.asList(rd("java-classes.txt").split("\\s+")); ok(cl.contains("Grava") && cl.contains("Ouvindo"), "classes no APK"); System.out.println("ok");
    }
}
