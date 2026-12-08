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
        // 5.140 (Eric, 08/12): mudanças no RotaNegociator.java e no EarningsSummary.java não chegavam no celular porque o APK usava o smali antigo.
        // Agora os dois vão em Java. As classes que ainda rodam em smali não podem ter o .java mexido (o celular não veria a mudança).
        if (!listed.contains("RotaNegociator") || !listed.contains("EarningsSummary")) throw new AssertionError("RotaNegociator e EarningsSummary têm que ir em Java");
        java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
        for (String l : Files.readAllLines(Paths.get("smali-java.sha256"))) {
            if (l.trim().isEmpty()) continue; String[] p = l.trim().split("\\s+");
            byte[] h = md.digest(Files.readAllBytes(Paths.get("src/br/com/corridacerta/" + p[0] + ".java"))); StringBuilder b = new StringBuilder(); for (byte x : h) b.append(String.format("%02x", x));
            if (!b.toString().equals(p[1])) throw new AssertionError(p[0] + ".java mudou, mas essa classe roda pelo smali: a mudança não chegaria no celular. Passe a classe para Java (java-classes.txt, apague o smali) ou mude o smali.");
            if (listed.contains(p[0])) throw new AssertionError(p[0] + " está em smali e em Java");
        }
        for (File f : src) { String n = f.getName().replace(".java", ""); boolean smali = false;
            for (File d : new File("apktool").listFiles((x, nm) -> nm.startsWith("smali"))) if (new File(d, "br/com/corridacerta/" + n + ".smali").exists()) smali = true;
            if (smali && listed.contains(n)) throw new AssertionError(n + " em smali e em Java");
            if (smali && !Files.readAllLines(Paths.get("smali-java.sha256")).stream().anyMatch(x -> x.startsWith(n + " "))) throw new AssertionError(n + " roda pelo smali e não está em smali-java.sha256"); }
        System.out.println("ok 5.139 todas as classes Java do app entram no APK (" + src.length + " arquivos)");
    }
}
