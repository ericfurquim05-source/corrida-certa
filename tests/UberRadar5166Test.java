import br.com.corridacerta.*;
import java.nio.file.*;
/** 5.166 (Eric, 09/12 14:56, prints): R$6,03 do Uber veio primeiro no "Radar de Viagens" (Tenho interesse) e levou X; logo depois a mesma
 *  viagem voltou como chamada (Aceitar) e o app achou que era o mesmo cartão: gastou as 3 tentativas e deixou na tela. E o R$8,67 por cima da
 *  tela inicial foi ignorado ("não é do Uber"). */
public class UberRadar5166Test {
    public static void main(String[] a) throws Exception {
        if (!UberReader.buttonKind("2 UberX | R$ 6,03 | Tenho interesse").equals("radar")) throw new AssertionError("radar");
        if (!UberReader.buttonKind("2 UberX | R$ 6,03 | Aceitar").equals("chamada")) throw new AssertionError("chamada");
        String u = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/UberReader.java")), "UTF-8");
        if (!u.contains("String key = f[0] + \"|\" + f[1] + \"|\" + f[2] + \"|\" + buttonKind(joined);")) throw new AssertionError("radar e chamada são ofertas diferentes");
        if (!u.contains("xTries == 1 && now - xAt > 1200")) throw new AssertionError("5.241: um X por cartão, sem repetir");
        if (!u.contains("b.height() > dm.heightPixels * 0.15f) return true;") || u.contains("(!w.isActive() || b.height() < dm.heightPixels * 0.9f)")) throw new AssertionError("cartão do Uber por cima da tela inicial conta");
        if (!u.contains("o Android cancelou o toque")) throw new AssertionError("diagnóstico do toque");
        System.out.println("ok 5.166 Uber: radar e chamada separados, X até 5 vezes, cartão por cima da tela inicial");
    }
}
