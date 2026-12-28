import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.254 (Eric, 28/12 20:11): parado, nenhuma dica; rodando, "Parado aqui?". */
public class Parado5254Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static final long M = 60_000L, N = 999 * M;
    static String src(String f) throws Exception { return new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/" + f + ".java")), "UTF-8"); }
    public static void main(String[] a) throws Exception {
        LocalPoa.load(new java.io.FileInputStream("apktool/assets/mapa_poa.tsv"));
        // o relógio existe: parado o GPS não chama ninguém (só a cada 10 m)
        ok(src("GeoService").contains("postDelayed(this, 30_000L)") && src("GeoService").contains("PoaGuia.tick(GeoService.this"), "relógio com o carro parado"); ok(!src("RiscoMetro").contains("emMetro(text, Geo.live()"), "parado há 5 min não desliga o alerta");
        // parado x andando
        long t = 1_800_000_000_000L; ok(PoaGuia.parado(-30.03, -51.19, t) == 0 && PoaGuia.parado(-30.0302, -51.19, t + 6 * M) == 6 * M, "tremida do GPS de 22 m não é andar"); ok(PoaGuia.parado(-30.035, -51.19, t + 7 * M) == 0, "andou 500 m: zera");
        ok(PoaGuia.decide(true, true, false, 1 * M, false, 3, 60 * M, N, N, false) == PoaGuia.NADA, "rodando: não diz 'parado aqui'"); ok(PoaGuia.decide(true, true, false, 6 * M, false, 3, 20 * M, N, N, false) == PoaGuia.SUGERE, "parado e seco: sugere");
        ok(PoaGuia.decide(true, true, false, 6 * M, false, 5, 20 * M, N, N, false) == PoaGuia.NADA && PoaGuia.decide(true, true, false, 21 * M, false, 5, 21 * M, N, N, false) == PoaGuia.SUGERE, "5 km só depois de 20 min parado"); ok(PoaGuia.decide(true, true, false, 40 * M, false, 8, 40 * M, N, N, false) == PoaGuia.NADA, "8 km vazio não manda (20/12)");
        ok(PoaGuia.decide(true, true, false, 21 * M, false, 1, 21 * M, N, N, false) == PoaGuia.FIQUE, "já está no ponto bom: diz pra ficar"); ok(PoaGuia.decide(true, true, true, 60 * M, true, 5, 60 * M, N, N, false) == PoaGuia.NADA, "em corrida: nunca"); ok(PoaGuia.decide(true, true, false, 25 * M, false, 3, 5 * M, N, N, false) == PoaGuia.NADA, "teve oferta há 5 min: fica quieto");
        // parado em lugar perigoso: avisa logo, a qualquer distância, mesmo tocando oferta
        ok(PoaGuia.decide(true, true, false, 2 * M, true, 9, 0, 1 * M, N, true) == PoaGuia.SAIA && PoaGuia.decide(true, true, false, 5 * M, true, 9, 0, N, 5 * M, true) == PoaGuia.NADA && PoaGuia.decide(true, true, false, 13 * M, true, 9, 0, N, 11 * M, true) == PoaGuia.SAIA, "sai daí, repete em 10 min");
        for (String[] g : new String[][]{{"Passo das Pedras, Porto Alegre, Av. Baltazar de Oliveira Garcia, 100 - Passo das Pedras, Porto Alegre - RS, 91130-000, Brasil", "p"}, {"Farrapos, Porto Alegre, R. Adelino Machado de Souza, 136 - Farrapos, Porto Alegre - RS, 90245-020, Brasil", "p"}, {"Petrópolis, Porto Alegre, Av. Dr. Nilo Peçanha, 384 - Petrópolis, Porto Alegre - RS, 90470-001, Brasil", "b"}, {"Moinhos de Vento, Porto Alegre, R. Padre Chagas, 300 - Moinhos de Vento, Porto Alegre - RS, 90570-080, Brasil", "b"}}) {
            LocalPoa.Local l = LocalPoa.local(LocalPoa.doGps(g[0]), null); ok((l.agora(20) == LocalPoa.PERIGO) == g[1].equals("p"), g[0] + " -> " + l.nivel + " " + l.dito() + " de " + LocalPoa.doGps(g[0])); }
        // nunca manda pra lugar do mapa de perigo
        for (int d = 1; d <= 7; d++) for (int h = 0; h < 24; h++) for (double[] p : new double[][]{{-30.02, -51.11}, {-30.10, -51.228}, {-29.99, -51.19}, {-30.03, -51.23}}) { PoaGuia.Hub x = PoaGuia.pertoSeguro(d, h, p[0], p[1]); ok(x != PoaGuia.BARRA && (!RiscoMetro.noite(h) || x != PoaGuia.AERO && x != PoaGuia.CIDADE_BAIXA), "manda pra " + x.name + " às " + h + "h"); }
        // corrida do inDrive conta como corrida (16:25 de hoje)
        ok(AlertaApps.viagemIndrive("o passageiro esta a caminho | navegar | claudio | r$ 18 · pix | a viagem comecou") == 1 && AlertaApps.viagemIndrive("cancelar viagem | aperte o cinto e vamos partir | r$ 18 · pix | viagem concluida") == -1 && AlertaApps.viagemIndrive("pedidos de viagem | r$ 8") == -1 && AlertaApps.viagemIndrive("pedido de viagem | aceitar por r$ 8") == 0, "corrida do inDrive");
        System.out.println("ok 5.254");
    }
}
