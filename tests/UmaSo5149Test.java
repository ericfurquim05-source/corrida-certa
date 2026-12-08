import br.com.corridacerta.*;
import java.nio.file.*;
/** 5.149 (Eric, 08/12 20:39: "tá aceitando 2 corridas ao mesmo tempo, isso nunca pode acontecer. Nunca."). Diagnósticos de 20:24 e 20:38:
 *  "uma_corrida_por_vez: ligado false" (às 11:20 era true): o botão de um toque no Ajustes desligou a trava. Às 20:07 negociou na 99 com o
 *  Rota em corrida; às 20:31 o Rota aceitou com um pedido da 99 em aberto (pediu R$10,43 com alvo R$10,00). */
public class UmaSo5149Test {
    public static void main(String[] a) throws Exception {
        if (!Busy.enabled(null)) throw new AssertionError("a trava não desliga");
        String p = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Painel.java")), "UTF-8");
        if (p.contains("putBoolean(\"pausa_cruzada\"")) throw new AssertionError("sem botão para desligar");
        // pedido de R$10,00 numa oferta de R$7,43 que ficou em R$10,43: a 99 mostrando R$10,43 não solta a trava
        long t = 1_800_000_000_000L;
        Busy.asked99(t); Busy.askValues(743, 1000);
        Busy.saw99Price(1043, t + 23_000L);
        if (!Busy.pendingAsk99(t + 23_000L)) throw new AssertionError("R$10,43 é o próprio pedido: continua travado");
        Busy.saw99Price(625, t + 45_000L);
        if (Busy.pendingAsk99(t + 46_000L)) throw new AssertionError("outra oferta (R$6,25): o pedido não pegou, solta");
        Busy.asked99(t + 60_000L); Busy.askValues(974, 1023);
        Busy.saw99Price(1100, t + 90_000L);
        if (!Busy.pendingAsk99(t + 90_000L)) throw new AssertionError("até o pedido + R$1,50 é a mesma corrida");
        System.out.println("ok 5.149 uma corrida por vez sempre ligada; pedido aberto segura o Rota");
    }
}
