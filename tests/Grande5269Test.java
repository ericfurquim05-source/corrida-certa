import br.com.corridacerta.*;
import java.io.File;
import java.nio.file.*;
import java.util.*;
/** 5.269 (Eric, 30/12 06:26): corrida grande não é aceita sozinha; semana fecha em 529 km. */
public class Grande5269Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static List<int[]> bx(int n) { List<int[]> l = new ArrayList<>(); for (int i = 0; i < n; i++) l.add(new int[]{100, 900 + i * 90, 700, 960 + i * 90}); return l; }
    static Negocia99.Plan p(String... l) { return Negocia99.planAll(Arrays.asList(l), bx(l.length)).get(0); }
    public static void main(String[] z) throws Exception {
        ok(Grande.barra(3000, 3000, 2, 18, null, 150) != null, "a de hoje: R$30, 2 + 18 km a R$1,50: não aceita"); ok(Grande.precisa(2, 18, 150) == 5700, "com a volta teria que pagar R$57");
        ok(Grande.barra(2499, 2499, 2, 9, null, 150) == null, "abaixo de R$25 e perto: régua normal"); ok(Grande.barra(2250, 2250, 1, 14, null, 150) != null, "R$22,50 com 14 km de viagem: também para longe");
        ok(Grande.barra(5661, 5661, 3.61, 16.23, "colinas", 150) == null, "24/12 Colinas R$56,61: paga a volta, aceita"); ok(Grande.barra(5426, 5426, 12.5, 16.64, "venancio aires", 150) != null, "não paga a volta");
        ok(Grande.barra(3733, 3733, 8.72, 9.41, "lajeado", 150) == null && Grande.barra(3733, 3733, 8.72, 9.41, null, 150) != null, "27/12 R$37,33 terminando em Lajeado: segue a régua; sem saber a cidade, não");
        String base = "recusar r$ 37,33 r$ 2,06 por km embarque - (8,72 km) r. da bica, 4 - vila italiana, cruzeiro do sul destino - (9,41 km) 11 min r. barao do cerro largo, 630 - florestal, lajeado 77promo x aceitar";
        ok("lajeado".equals(Grande.cidade(base)), "cidade do destino"); ok("colinas".equals(Grande.cidade("Embarque - (3 km) R. X - Centro, Lajeado Destino - (16 km) R. Lajeado, 5 - Centro, Colinas")), "rua com nome de cidade não engana"); ok(Grande.cidade("destino - (5 km) rua estrela, 40") == null, "sem cidade: null");
        ok(Grande.pedeRota(4119, 2.0, 13.0, 150) == 4200 && Grande.pedeRota(3000, 2, 18, 150) == -1, "Rota com Negocia: pede o que paga a volta, até 50% a mais");
        // 99 de verdade
        Negocia99.Plan a = p("Negocia", "R$1,50/km", "5 min (2,0 km)", "Rua A, 10, Centro", "22 min (18,0 km)", "Rua B, 20", "Aceitar por R$30,00"); Negocia99.Plan g = Negocia99.grande(a);
        ok(a.km > 19.9 && (a.kind == 0 || g.kind == 0), "99 grande nunca é aceita: " + a.kind + " " + a.why); if (a.kind != 0) ok(g.why.startsWith("corrida grande") && !Negocia99.xReason(g.why), "fica na tela: " + g.why);
        Negocia99.Plan c = p("Negocia", "R$2,06/km", "3 min (1,5 km)", "Rua A, 10, Centro", "8 min (4,0 km)", "Rua B, 20", "Aceitar por R$11,35"); ok(Negocia99.grande(c) == c, "corrida normal não muda");
        Grande.on = false; ok(Grande.barra(3000, 3000, 2, 18, null, 150) == null, "dá para desligar"); Grande.on = true;
        ok(Negocia99.padrao().get(Grande.PREF_VALOR) == 2500 && Negocia99.padrao().get(Grande.PREF_KM) == 120, "restaurar também volta o limite");
        String r = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Rota77Acceptor.java")), "UTF-8"); ok(r.split("ficaGrande\\(fare\\);", -1).length == 3, "Rota: pelos textos e pela imagem");
        // km da semana
        long now = Rota77Finance.time("2026-12-30") + 7 * 3600_000L; File d = Files.createTempDirectory("km").toFile(); Rota77Ledger l = new Rota77Ledger(d); Rota77Finance f = new Rota77Finance(d, now, 0);
        f.odometer("2026-12-28", 0, 231.4); f.fixKm20261229(); ok(f.fixKm20261230(l) && !f.fixKm20261230(l), "uma vez"); ok(Math.abs(f.day("2026-12-28", l).optDouble("km") + f.day("2026-12-29", l).optDouble("km") - 529) < 0.05, "segunda + terça = 529");
        File e = Files.createTempDirectory("km2").toFile(); Rota77Finance h = new Rota77Finance(e, now, 0); Rota77Ledger l2 = new Rota77Ledger(e); h.fixKm20261230(l2); ok(Math.abs(h.day("2026-12-28", l2).optDouble("km") + h.day("2026-12-29", l2).optDouble("km") - 529) < 0.05, "sem km de segunda também fecha 529");
        System.out.println("ok 5.269 corrida grande e 529 km");
    }
}
