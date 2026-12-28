import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.250 (diagnóstico 28/12 15:52): o cartão do Uber abriu por cima do inDrive e não foi lido. */
public class PorCima5250Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static List<int[]> bx(int... y) { List<int[]> o = new ArrayList<>(); for (int v : y) o.add(new int[]{40, v, 900, v + 40}); return o; }
    public static void main(String[] a) throws Exception {
        // texto real de 15:35:49; as posições são estimadas (cartão na metade de baixo, inDrive atrás)
        List<String> t = Arrays.asList("15:35 D", "Conclua 1 corrida", "Uber", "Mateus", "4.65", "(124)", "R$1,1/km ~4,7 km", "R$ 8", "2 Black", "Rua Julio Verne 113 (Santa Maria Goretti)", "Av. Pernambuco, 1514 (Navegantes, Porto", "Alegre - RS)", "Exclusivo", "R$ 14,39", "Est. de R$3,06/km", "2 min • 0.5 km", "Av. Protásio Alves, Petrópolis, Porto", "Alegre", "4,89 (4746)", "12 minutos• 4.2 km", "Rua Doutor Florêncio Ygartua, 155,", "Moinhos de Vento, Porto Alegre", "Verificado", "Aceitar", "X");
        List<int[]> b = bx(30, 200, 300, 500, 550, 600, 500, 560, 1000, 640, 700, 750, 1000, 1080, 1150, 1230, 1290, 1340, 1190, 1420, 1480, 1530, 1190, 1700, 1700);
        List<Integer> q = UberReader.soCartao(t, b); ok(q != null, "achou o cartão"); List<String> r = new ArrayList<>(); for (int i : q) r.add(t.get(i));
        ok(r.contains("R$ 14,39") && r.contains("Aceitar") && !r.contains("R$ 8") && !String.join(" ", r).contains("Navegantes"), "só o cartão, sem o inDrive de trás: " + r);
        double[] f = UberReader.parse(r); ok(f != null && Math.abs(f[0] - 14.39) < 0.001 && Math.abs(f[1] - 0.5) < 0.01 && Math.abs(f[2] - 4.2) < 0.01, "R$14,39, 0,5 + 4,2 km: " + Arrays.toString(f));
        List<RiscoMetro.Item> m = RiscoMetro.parse(RiscoMetro.DEFAULT); ok(RiscoMetro.alerta(Receipt99.normalized(String.join(" ", r)), m, true, 23, false, 0) == null, "o endereço do inDrive de trás não vira alerta");
        List<String> p = new ArrayList<>(t); p.set(20, "Estrada João Antônio, 900,"); p.set(21, "Restinga, Porto Alegre"); List<String> r2 = new ArrayList<>(); for (int i : UberReader.soCartao(p, b)) r2.add(p.get(i)); RiscoMetro.Alerta x = RiscoMetro.alerta(Receipt99.normalized(String.join(" ", r2)), m, true, 15, false, 0); ok(x != null && x.motivo.equals("destino Restinga"), "perigo no cartão por cima: " + (x == null ? "nada" : x.motivo));
        ok(UberReader.soCartao(Arrays.asList("Pedido de viagem", "R$ 1,4/km ~5,0 km", "R$ 8", "Rua Carumbé 337 (Bom Jesus)", "Aceitar por R$ 8"), bx(10, 100, 200, 300, 400)) == null, "inDrive não é Uber");
        ok(UberReader.soCartao(Arrays.asList("Waze", "2 km", "R. Mariante"), bx(10, 100, 200)) == null, "mapa não é Uber");
        // inDrive com parada no meio
        AlertaApps.Aviso v = AlertaApps.indrive(Arrays.asList("Pedido de viagem", "R$ 1,4/km", "R$ 32", "Av. Carlos Gomes 100 (Boa Vista)", "Rua B 20 (Sarandi, Porto Alegre - RS)", "Rua C 30 (Maria Regina, Alvorada - RS)", "Aceitar por R$ 32"), m, true, 15, false, true);
        ok(v != null && v.frase.contains("Maria Regina") && v.frase.contains("Sarandi"), "com parada: " + (v == null ? "nada" : v.frase));
        String s = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/UberReader.java")), "UTF-8"); ok(s.contains("&& vigia(s)) ocr(s, now, true)") /* 5.255: sempre, não só com a tela de trás vazia */ && s.contains("NO_ACCEPT = true"), "ligado, e nunca aceita no Uber");
        System.out.println("ok 5.250");
    }
}
