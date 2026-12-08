import java.io.File;
import java.nio.file.*;
import java.util.*;

/** 5.139 (Eric, 08/12 06:31: "Não foi possível montar esta tela: NoClassDefFoundError ... Tempo"): a classe nova Tempo.java compilava e passava
 *  nos testes, mas não entrou no APK porque faltava em java-classes.txt. Toda classe Java do app tem que estar na lista ou existir em smali. */
public class Empacota5139Test {
    public static void main(String[] a) throws Exception {
        Set<String> listed = new HashSet<>();
        for (String l : Files.readAllLines(Paths.get("java-classes.txt"))) if (!l.trim().isEmpty()) listed.add(l.trim());
        List<String> missing = new ArrayList<>();
        File[] src = new File("src/br/com/corridacerta").listFiles((d, n) -> n.endsWith(".java"));
        for (File f : src) {
            String n = f.getName().replace(".java", "");
            boolean smali = false;
            for (File d : new File("apktool").listFiles((x, nm) -> nm.startsWith("smali"))) if (new File(d, "br/com/corridacerta/" + n + ".smali").exists()) smali = true;
            if (!listed.contains(n) && !smali) missing.add(n);
        }
        if (!missing.isEmpty()) throw new AssertionError("classes que não entram no APK: " + missing);
        if (!listed.contains("Tempo")) throw new AssertionError("Tempo");
        System.out.println("ok 5.139 todas as classes Java do app entram no APK (" + src.length + " arquivos)");
    }
}
