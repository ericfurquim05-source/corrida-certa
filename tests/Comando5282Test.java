import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.282 (Eric, 31/12 15:02): "falei comando 22 mil vezes, não deu certo". */
public class Comando5282Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String rd(String f) throws Exception { return new String(Files.readAllBytes(Paths.get(f)), "UTF-8"); }
    public static void main(String[] a) throws Exception {
        ok(!Escuta.troca(false, 2, 0) && Escuta.troca(false, 3, 0) && !Escuta.troca(false, 4, 11) && Escuta.troca(false, 5, 11) && !Escuta.troca(true, 4, 0) && Escuta.troca(true, 5, 0), "3 falhas seguidas: passa para o do Google; 5 lá: volta");
        long n = 1_798_740_000_000L; ok(Escuta.usaGoogle(n + 1000, n) && Escuta.usaGoogle(n + 3600_000L, n) && !Escuta.usaGoogle(n - 1, n) && !Escuta.usaGoogle(0, n) && !Escuta.usaGoogle(n + 90_000_000L, n), "vale 1 hora, mesmo com relógio errado");
        ok(!Gravador.calaPara(false, 2) && !Gravador.calaPara(false, 50) && Gravador.calaPara(true, 2), "corrida não cala o comando; socorro cala");
        ok(Comando.soChamou(Arrays.asList("comando")) && Comando.soChamou(Arrays.asList("Comando.")) && !Comando.soChamou(Arrays.asList("comando fase 2")) && !Comando.soChamou(Arrays.asList("fase 2")) && !Comando.soChamou(null), "só a palavra: continua ouvindo");
        String e = rd("src/br/com/corridacerta/Escuta.java"); ok(e.contains("mortes++; falhas++; if (troca(google, falhas, 0))"), "parar calada conta como falha"); ok(e.contains("CANO = false"), "o caminho que não respondeu fica desligado");
        System.out.println("ok 5.282 comando");
    }
}
