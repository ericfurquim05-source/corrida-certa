import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.276 (Eric, 31/12 08:07): "pedi pra ele abrir o Uber e ele não conseguiu; pode abrir qualquer aplicativo que a pessoa pedir". */
public class Apps5276Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String rd(String f) throws Exception { return new String(Files.readAllBytes(Paths.get(f)), "UTF-8"); }
    static final List<String> L = Arrays.asList("Uber", "Uber Driver", "99 Motorista", "WhatsApp", "WhatsApp Business", "Instagram", "Facebook", "YouTube", "YouTube Music", "Spotify", "Google", "Maps", "Gmail", "Sicredi", "Nubank", "Câmera", "Galeria", "Configurações", "Telefone", "Play Store", "inDrive", "Tupi", "Calculadora", "Mensagens", "Chrome", "Zarp Localiza", "BlaBlaCar", "TikTok", "Relógio");
    static String abre(String... v) { List<String> l = Arrays.asList(v); String[] f = Apps.fixo(l); if (f != null) return f[0]; int i = Apps.melhor(l, L); return i < 0 ? "" : L.get(i); }
    static void eh(String quer, String... v) { ok(quer.equals(abre(v)), Arrays.toString(v) + " → " + abre(v) + ", era " + quer); }
    public static void main(String[] a) throws Exception {
        for (String f : new String[]{"abrir o Uber", "abre Uber", "abril Uber", "abriu o Uber", "abrir o Huber", "abre aí o Uber", "abrir aplicativo do Uber", "abre o Uber por favor", "abrir Über", "abrir o Uber motorista"}) { eh("com.ubercab.driver", f); ok(Comando.entende(f) == Comando.ABRIR, f); }
        eh("com.whatsapp", "abrir WhatsApp"); eh("WhatsApp Business", "abrir WhatsApp Business"); eh("com.app99.driver", "abrir a noventa e nove"); eh("br.com.rota77.taxi.drivermachine", "abre o Rota 77"); eh("com.google.android.apps.maps", "abrir Google Maps");
        eh("Instagram", "abrir o Instagram"); eh("Instagram", "abre o Insta"); eh("Instagram", "abrir instagran"); eh("Facebook", "abrir o face"); eh("YouTube", "abrir YouTube"); eh("YouTube Music", "abrir YouTube Music"); eh("Spotify", "abrir spotfy"); eh("Câmera", "abrir a câmera"); eh("Configurações", "abrir configurações"); eh("inDrive", "abrir in drive"); eh("Sicredi", "abrir o Sicredi"); eh("Play Store", "abrir a Play Store"); eh("BlaBlaCar", "abrir bla bla car"); eh("Zarp Localiza", "abrir Zarp"); eh("Tupi", "abre o Tupi"); eh("Nubank", "abrir Nu Bank");
        eh("Spotify", "abrir o esporte fai", "abrir o Spotify"); // a segunda versão do que ouviu
        eh("", "abrir a porta"); eh("", "abrir o portão da garagem"); ok(Apps.nome("fase 2") == null && Apps.nome("abrir o") == null && Apps.nome("abrir") == null, "não é pedido");
        ok(Apps.certo("abrir Uber", L) && Apps.certo("abrir Instagram", L) && !Apps.certo("abrir YouTube", L) && !Apps.certo("abrir insta", L) && !Apps.certo("abrir a", L), "pela metade só abre se não puder virar outro");
        ok(Comando.entende("cortar a internet") == Comando.CORTAR && Comando.entende("abrir mensagens") == Comando.ABRIR && Comando.entende("ler mensagem") == Comando.LER, "os outros comandos seguem");
        String p = rd("src/br/com/corridacerta/Apps.java"); ok(p.contains("if (naTela(s, a.pacote)) return true;") && p.contains("foi ? \"Feito, \""), "só diz feito com o app na tela"); ok(rd("apktool/AndroidManifest.xml").contains("android.intent.category.LAUNCHER\"/></intent>"), "o Android deixa ver os aplicativos");
        ok(Arrays.asList(rd("java-classes.txt").split("\\s+")).contains("Apps"), "classe no APK"); System.out.println("ok");
    }
}
