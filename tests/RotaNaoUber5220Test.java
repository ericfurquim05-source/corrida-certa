import br.com.corridacerta.*;
import java.nio.file.*;
/** 5.220 (diagnóstico 17/12 10:13): das 09:53 às 10:09 o leitor de imagem do Rota leu os cartões do Uber (UberX R$11,42, R$8,11...) como oferta do Rota
 *  e marcou "R$/km não confirmado; piso obrigatório de R$1,50/km". */
public class RotaNaoUber5220Test {
    public static void main(String[] a) throws Exception {
        String u = "30 09:53e uber ve era oriver rs-130 2 uberx r$ 11,42 * 5,00  15 min (7.5 km) r$ 114,96 verificado 8 minutos (3.9 km) aceitar r. julio may, centro, lajeado";
        String r = "5,0 (1,22 km) av. acvat, 1000 - centro, lajeado 14 min (7,49 km) rua x, americano r$ 30,53 r$ 3,50/km aceitar recusar";
        if (!Negocia99.uberScreen(u)) throw new AssertionError("cartão do Uber");
        if (Negocia99.uberScreen(r)) throw new AssertionError("oferta do Rota continua sendo lida");
        String ac = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Rota77Acceptor.java")), "UTF-8");
        if (!ac.contains("if(Negocia99.uberScreen(imageRaw)){lastMessage=\"tela do Uber: não é oferta do Rota\";return;}")) throw new AssertionError("Rota ignora a tela do Uber");
        System.out.println("ok 5.220 o Rota não lê o cartão do Uber como oferta");
    }
}
