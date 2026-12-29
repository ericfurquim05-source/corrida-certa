import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.265 (Eric, 29/12 17:41): 99 em R$133 e o app parado em R$118. O saldo tem que atualizar sozinho. */
public class Saldo5265Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] z) throws Exception {
        // telas iniciais de verdade que a 5.264 jogava fora
        ok(Ganhos.pilula(Arrays.asList("Google", "R$11,15", "Lajeado", "Solicitações (1)", "Nova", "Buscando", "Mais >"), new int[]{1300, 170, 340, 1500, 1500, 2080, 1500}, 2340) == 1115, "com Solicitações (1)");
        ok(Ganhos.pilula(Arrays.asList("R$11,15", "Negocia", "Solicitações (1)", "Nova", "R$8,68", "R$1,80/km", "Buscando"), new int[]{170, 1500, 1450, 1500, 1600, 1600, 2080}, 2340) == 1115, "com Negocia e um valor embaixo");
        ok(Ganhos.pilula(Arrays.asList("R$8,09", "99 Abastece", "R$5,69", "Buscando"), new int[]{170, 900, 960, 2080}, 2340) == 809, "preço do posto no mapa não atrapalha");
        // o recorte cobre o saldo do print dele (1080x2340: pílula de 310,128 a 770,268) e deixa o -211 e o menu de fora
        int[] c = Saldo99.recorte(1080, 2340); ok(c[0] < 310 && c[0] > 175 && c[0] + c[2] > 770 && c[0] + c[2] < 923 && c[1] < 128 && c[1] + c[3] > 268, "recorte");
        ok(Saldo99.valor(Arrays.asList("R$133,42 ▼")) == 13342 && Saldo99.valor(Arrays.asList("R$ 133,42", "v")) == 13342 && Saldo99.valor(Arrays.asList("RS133,42")) == 13342 && Saldo99.valor(Arrays.asList("Lajeado Shopping", "R$1.133,42")) == 113342, "lê o valor");
        ok(Saldo99.valor(Arrays.asList("R$133,42", "R$20,00")) == -1 && Saldo99.valor(Arrays.asList("R$8,09/km")) == -1 && Saldo99.valor(new ArrayList<String>()) == -1, "na dúvida não grava");
        ok(Saldo99.podeTer(Arrays.asList("Mapa do Google")) && Saldo99.podeTer(Arrays.asList("home_daily_income_amount", "ganhos", "buscando")) && Saldo99.podeTer(Arrays.asList("Buscando", "Ganhos desta semana", "Ver tudo")) && !Saldo99.podeTer(Arrays.asList("Diários", "Semanais", "Mensais")) && !Saldo99.podeTer(Arrays.asList("Como foi sua corrida com Joseane?")), "só na tela inicial");
        ok(Saldo99.intervalo(true, 0) <= 1000 && Saldo99.intervalo(false, 1000) <= 3000 && Saldo99.intervalo(false, 999_999) <= 6000, "atualiza em segundos");
        String g = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Receipt99Reader.java")), "UTF-8"); ok(g.indexOf("Saldo99.olha(") > 0 && g.indexOf("Saldo99.olha(") < g.indexOf("if (key.equals(previous)) return true;"), "olha mesmo com a tela parada");
        System.out.println("ok 5.265 saldo da 99 atualiza sozinho");
    }
}
