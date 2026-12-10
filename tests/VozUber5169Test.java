import br.com.corridacerta.UberReader;
import java.nio.file.*;
/** 5.169 (Eric, 09/12 20:19): o Uber esconde o cartão do app (tela protegida), então aceite e X automáticos não vão. Em vez disso o app
 *  FALA a oferta (valor, R$/km, destino, veredito), pra ele decidir de ouvido sem tirar o olho da estrada. */
public class VozUber5169Test {
    public static void main(String[] a) throws Exception {
        if (!UberReader.reais(1200).equals("12 reais")) throw new AssertionError("12 reais: " + UberReader.reais(1200));
        if (!UberReader.reais(1250).equals("12 e 50")) throw new AssertionError("12 e 50: " + UberReader.reais(1250));
        if (!UberReader.reais(1205).equals("12 e zero 5")) throw new AssertionError("12 e zero 5: " + UberReader.reais(1205));
        if (!UberReader.reais(100).equals("1 real")) throw new AssertionError("1 real: " + UberReader.reais(100));
        String u = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/UberReader.java")), "UTF-8");
        if (!u.contains("sayOffer(s, o, d);")) throw new AssertionError("fala toda oferta do Uber, antes de decidir o que fazer");
        if (!u.contains("getBoolean(PREF_VOZ, true)")) throw new AssertionError("ligado por padrão");
        if (u.indexOf("por quilômetro") < 0) throw new AssertionError("fala o R$/km");
        if (!new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Painel.java")), "UTF-8").contains("Avisar corridão do Uber")) throw new AssertionError("Ajustes tem o botão (5.173: avisa só o corridão)");
        System.out.println("ok 5.169 o app fala a oferta do Uber");
    }
}
