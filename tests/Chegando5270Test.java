import br.com.corridacerta.*;
import java.nio.file.*;
/** 5.270 (Eric, 30/12 07:12): faltando 1 km para o destino, solta a internet dos outros apps. */
public class Chegando5270Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String rd(String f) throws Exception { return new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/" + f + ".java")), "UTF-8"); }
    public static void main(String[] z) throws Exception {
        long m = 60_000L;
        // busca 2 km, viagem 5 km
        ok(!Chegando.perto(0.4, 1.0, 2, 5, 5 * m), "indo buscar e passando perto do destino: não solta"); ok(!Chegando.perto(0.4, 2.1, 2, 5, 6 * m), "acabou de embarcar: não");
        ok(!Chegando.perto(1.6, 5.0, 2, 5, 9 * m), "faltam 1,6 km: não"); ok(Chegando.perto(1.0, 6.0, 2, 5, 9 * m) && Chegando.perto(0.3, 6.6, 2, 5, 9 * m), "faltando 1 km: solta");
        ok(!Chegando.perto(0.5, 6.0, 2, 5, 2 * m), "menos de 3 min de corrida: não");
        ok(!Chegando.perto(-1, 5.8, 2, 5, 9 * m) && Chegando.perto(-1, 6.0, 2, 5, 9 * m), "sem o mapa: pelo km rodado");
        ok(!Chegando.perto(3.0, 6.9, 2, 5, 9 * m) && Chegando.perto(3.0, 7.6, 2, 5, 12 * m), "mapa errou o ponto: solta quando passou do km da oferta");
        ok(!Chegando.perto(0.5, -1, 2, 5, 9 * m) && !Chegando.perto(-1, -1, 2, 5, 9 * m), "não viu o começo da corrida: não arrisca"); ok(!Chegando.perto(-1, 6, -1, -1, 9 * m), "sem o km da oferta: não");
        ok(Chegando.perto(-1, 1.9, 0.5, 2.0, 5 * m) && !Chegando.perto(0.9, 1.0, 0.5, 2.0, 5 * m), "corridinha: só depois de embarcar");
        // o mesmo aceite que virou viagem na tela continua a conta; outra corrida começa do zero
        long t = 1_800_000_000_000L; ok(Chegando.mesma(true, false, "99", "99", t, t + 4 * m) && !Chegando.mesma(false, false, "99", "99", t, t + 4 * m) && !Chegando.mesma(true, false, "99", "rota", t, t + m) && !Chegando.mesma(true, false, "99", "99", t, t + 20 * m), "conta do aceite");
        ok(Chegando.buscaOk(0) && Chegando.buscaOk(2.0) && !Chegando.buscaOk(2.1) && !Chegando.buscaOk(-1), "busca de até 2 km");
        ok(Bloqueio.want(true, false, true, false, true, t - 9 * m, t) == 0 && Bloqueio.want(true, false, false, true, true, t - 9 * m, t) == 0, "chegando: ninguém fica cortado");
        ok(Bloqueio.want(true, true, true, false, false, t - m, t) == Bloqueio.BUBER, "aceitou a próxima no Rota: a 99 continua com internet para terminar a corrida");
        ok(rd("Bloqueio").contains("Chegando.confere(") && rd("Rota77Acceptor").contains("Chegando.pode(service,true,") && rd("Negocia99").contains("Chegando.pode(s, false,") && rd("RotaNegociator").contains("Chegando.pode(s,true,"), "ligado nos quatro lugares");
        ok(new String(Files.readAllBytes(Paths.get("java-classes.txt")), "UTF-8").contains("Chegando"), "entra no APK");
        System.out.println("ok 5.270 solta faltando 1 km");
    }
}
