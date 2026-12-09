import br.com.corridacerta.*;
import java.nio.file.*;
/** 5.150 (Eric, 08/12 20:58, vídeo do Gentilly): aceitou num app, o outro fica sem internet (não toca) até a corrida acabar. */
public class Corte5150Test {
    public static void main(String[] a) throws Exception {
        long now = 1_800_000_000_000L, m = 60_000L;
        if (Bloqueio.want(true, true, false, false, now - 5 * m, now) != (Bloqueio.B99 | Bloqueio.BUBER)) throw new AssertionError("corrida do Rota: corta 99 e Uber");
        if (Bloqueio.want(true, false, true, false, now - 5 * m, now) != (Bloqueio.BROTA | Bloqueio.BUBER)) throw new AssertionError("corrida da 99: corta Rota e Uber");
        if (Bloqueio.want(true, false, false, false, 0, now) != 0) throw new AssertionError("sem corrida: todo mundo com internet");
        if (Bloqueio.want(true, true, false, true, now - 10 * m, now) != 0) throw new AssertionError("chegando no destino: volta a internet (encaixe)");
        if (Bloqueio.want(false, true, false, false, now - 5 * m, now) != 0) throw new AssertionError("desligado no Ajustes");
        if (Bloqueio.want(true, true, false, false, now - 91 * m, now) != 0) throw new AssertionError("corrida presa há 90 min: não corta");
        if (Bloqueio.want(true, true, true, false, now - 5 * m, now) != Bloqueio.BUBER) throw new AssertionError("as duas ao mesmo tempo: não esconde nenhuma");
        String man = new String(Files.readAllBytes(Paths.get("apktool/AndroidManifest.xml")), "UTF-8");
        if (!man.contains("br.com.corridacerta.Bloqueio\" android:permission=\"android.permission.BIND_VPN_SERVICE\"") || !man.contains("android.net.VpnService")) throw new AssertionError("serviço de VPN no manifest");
        if (!new String(Files.readAllBytes(Paths.get("java-classes.txt")), "UTF-8").contains("\nBloqueio")) throw new AssertionError("Bloqueio no APK");
        String r = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Receipt99Reader.java")), "UTF-8");
        if (!r.contains("Bloqueio.tick(service)")) throw new AssertionError("confere a cada evento");
        String b = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Bloqueio.java")), "UTF-8");
        if (b.contains("Geo.encaixeRule(")) throw new AssertionError("5.152: só libera no fim da corrida, não chegando no destino");
        System.out.println("ok 5.150 corta a internet do outro app durante a corrida");
    }
}
