import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.271 (Eric, 30/12 08:00): lê na tela da navegação quantos km faltam e solta os outros apps faltando 1 km do destino. */
public class Falta5271Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static void km(double v, String t) { double k = Falta.km(t); ok(Math.abs(k - v) < 0.001, "esperava " + v + " e leu " + k + " em: " + t); }
    static String rd(String f) throws Exception { return new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/" + f + ".java")), "UTF-8"); }
    public static void main(String[] z) throws Exception {
        // telas de verdade da 99, 29/12 (diagnóstico das 14:38)
        String ini = "386 depois, frederico schardong filho r.mauricio cardoso x 5 x em direcao a r. visc. de tamandare km/h goegle r. parana coauuw lajeado rs-130 r. carlos de laer 1min mais lento 8 min6,2 km ddi r. frederico schardong r. rio de janeiro a r. ldalina r. gonca • chegada prevista: 14:31 do reportar gr. visc. de tamandare . guana";
        String fim = "• rua frederico alberto sulzbach, 712, estados, estrela - rs, 95880-000, brasil guuyi r. jose leopoldo keller mercado gal a ir r. cruzeioo sul rua/ 1 min 27 m tv. cruzeiro do sul erminda clara sulzbach r. joao r. marioc a thi";
        km(6.2, ini); km(0.027, fim);
        km(-1, "92 m r. coelho neto ir mapa do google adicionar um alerta velocidade atual 38 quilometros por hora 36 km/h 80 metros, vire a direita na rua coelho neto 80 m r. coelho neto depois, vire a esquerda na rua felipe craide");
        // Uber, 23/12
        km(0.4, "Página inicial R$ 118,21 Hoje Shopping Praia Belas 100 LIMITE Navegar Preferências 1 min 0,4 km Destino de Vera Registro de viagens"); ok(Falta.fase("1 min 0,4 km Destino de Vera") == 1, "levando a Vera");
        // Google Maps e Waze
        km(6.2, "200 m · Rua Bento Rosa 8 min · 6,2 km · 14:31"); km(0.8, "2 min\n800 m\n14:31"); km(12, "1 h 5 min 12 km"); km(0.7, "700 m • 2 min"); km(1.1, "3 min (chegada 14:31) 3 min 1,1 km");
        // oferta não é navegação
        for (String o : new String[]{"R$ 14,87 (6 min 2,3 km) Rua Julio (7 min 3,9 km) aceitar", "UberX R$ 18,06 8 min (3.8 km) R. Rio Grande do Sul 5 minutos (3.1 km) Tenho interesse", "recusar r$ 11,10 r$ 2,62/km (1,18 km) 10 min (3,06 km) aceitar", "8 min (3.8 km) rua x", "8 min 3,8 km escolher", "8 min 3,8 km 5 min 2 km", "36 km/h", "chegada prevista 14:31"}) km(-1, o);
        ok(Falta.fase("Deslize para finalizar") == 1 && Falta.fase("FINALIZAR CORRIDA") == 1 && Falta.fase("Cheguei no embarque") == -1 && Falta.fase("Iniciar corrida") == -1 && Falta.fase("Embarque rua tal Destino rua tal") == 0 && Falta.fase("O passageiro pode gravar por segurança") == 0, "indo buscar ou levando");

        long t = 1_798_564_800_000L, s = 1000L;
        // corrida inteira sem botão nenhum na tela e sem o km rodado: busca 2,3 e viagem 6,2
        Falta.Estado e = new Falta.Estado(); double[] ida = {2.3, 1.4, 0.9, 0.9, 0.5, 0.2, 0.03, 0.03}; int i = 0;
        for (double k : ida) ok(!e.leu(k, 0, 2.3, 6.2, -1, t + (i++) * 5 * s) && !e.bordo, "indo buscar o passageiro, faltando " + k + " km para ELE: não solta");
        ok(!e.leu(6.2, 0, 2.3, 6.2, -1, t + 100 * s) && !e.bordo, "um número só não basta"); ok(!e.leu(6.2, 0, 2.3, 6.2, -1, t + 105 * s) && e.bordo, "pulou para o km da viagem: embarcou");
        for (double k : new double[]{5.0, 3.1, 1.6, 1.1}) ok(!e.leu(k, 0, 2.3, 6.2, -1, t + 200 * s), "faltam " + k + ": não");
        ok(!e.leu(1.0, 0, 2.3, 6.2, -1, t + 400 * s), "primeira leitura de 1 km: confere de novo"); ok(e.leu(0.95, 0, 2.3, 6.2, -1, t + 403 * s), "segunda: solta");
        // o caso dele: faltavam 700, 800 m
        e = new Falta.Estado(); e.leu(0.8, 1, -1, -1, -1, t); ok(e.leu(0.8, 1, -1, -1, -1, t + 3 * s), "com o botão de terminar na tela e 800 m: solta mesmo sem saber a oferta");
        // app abriu no meio da viagem: só o km rodado ou o botão dizem que embarcou
        e = new Falta.Estado(); e.leu(0.8, 0, 2, 5, -1, t); ok(!e.leu(0.7, 0, 2, 5, -1, t + 3 * s), "não sabe se é o passageiro ou o destino: não solta"); e.leu(0.7, 0, 2, 5, 6.2, t + 6 * s); ok(e.leu(0.6, 0, 2, 5, 6.3, t + 9 * s), "rodou a busca e a viagem: solta");
        // errou a rua chegando no passageiro: o km sobe um pouco, mas não é o km da viagem
        e = new Falta.Estado(); e.leu(0.4, 0, 2, 6, -1, t); e.leu(1.3, 0, 2, 6, -1, t + 3 * s); e.leu(1.3, 0, 2, 6, -1, t + 6 * s); ok(!e.bordo, "recalculou a rota: não embarcou"); e.leu(0.9, 0, 2, 6, -1, t + 9 * s); ok(!e.leu(0.8, 0, 2, 6, -1, t + 12 * s), "e não solta");
        // leitura errada sozinha
        e = new Falta.Estado(); e.leu(5, 1, 2, 6, -1, t); ok(!e.leu(0.5, 0, 2, 6, -1, t + 8 * s) && !e.leu(4.6, 0, 2, 6, -1, t + 11 * s) && !e.leu(0.5, 0, 2, 6, -1, t + 20 * s), "uma leitura errada no meio não solta");
        // botão de iniciar: ainda está buscando, mesmo com km rodado
        e = new Falta.Estado(); e.leu(0.5, -1, 1, 1, 3, t); ok(!e.leu(0.5, -1, 1, 1, 3, t + 3 * s), "botão de iniciar na tela: não");
        // encaixe: aceitou a próxima ainda levando o primeiro
        e = new Falta.Estado(); e.encaixe = true; e.leu(0.6, 1, 1.8, 4, 0.1, t); e.leu(0.1, 1, 1.8, 4, 0.6, t + 3 * s); e.leu(1.8, 0, 1.8, 4, 0.8, t + 60 * s); e.leu(1.7, 0, 1.8, 4, 0.9, t + 63 * s); ok(!e.bordo && !e.leu(0.9, 0, 1.8, 4, 1.7, t + 90 * s) && !e.leu(0.8, 0, 1.8, 4, 1.8, t + 93 * s), "a tela era da outra corrida: não pega uma terceira");
        ok(Falta.passo(-1) == 6000 && Falta.passo(8) == 20_000 && Falta.passo(1.5) < 3000, "perto do fim olha toda hora, longe quase não olha");
        ok(Falta.emLinhas(Arrays.asList("6,2 km", "Rua Tal", "8 min"), Arrays.asList(new int[]{200, 100, 300, 130}, new int[]{0, 300, 90, 330}, new int[]{20, 98, 90, 132})).equals("8 min 6,2 km Rua Tal"), "junta o tempo e o km da mesma altura");
        String c = rd("Chegando"); ok(c.contains("Falta.olha(") && c.contains("if (Falta.chegou())") && c.indexOf("Falta.chegou()") < c.indexOf("perto(d, r, b"), "a tela manda antes da conta"); ok(rd("Receipt99Reader").contains("Falta.aviso(") && rd("Diag").contains("Falta.diag()"), "aviso do mapa e diagnóstico");
        ok(Arrays.asList(new String(Files.readAllBytes(Paths.get("java-classes.txt")), "UTF-8").split("\\s+")).contains("Falta"), "entra no APK");
        System.out.println("ok 5.271 le na tela quanto falta");
    }
}
