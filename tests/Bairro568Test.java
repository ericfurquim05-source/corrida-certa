import br.com.corridacerta.*;
public class Bairro568Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) {
        ok(!Alertas.nightHour(15, 16) && Alertas.nightHour(16, 16) && Alertas.nightHour(23, 16) && Alertas.nightHour(3, 16) && !Alertas.nightHour(6, 16), "até as 16h");
        ok(!Alertas.bairroAtNight("Mercado: Imec") && !Alertas.bairroAtNight(null), "só bairro");
        ok(Alertas.bairroName("Mercado: Imec • Bairro: Conservas").equals("Conservas"), "nome");
        ok(Alertas.passes(2200, 2.20, Alertas.DEFAULT_MIN_CENTS, Alertas.DEFAULT_RATE_CENTS) && !Alertas.passes(2190, 2.19, Alertas.DEFAULT_MIN_CENTS, Alertas.DEFAULT_RATE_CENTS), "R$2,20/km");
        ok(Alertas.message(java.util.Collections.singletonList("Rua X - Jardim do Céu, Lajeado"), "Santo Antônio\nConservas\nJardim do Céu\nNações", "").contains("Jardim do Céu"), "acha Jardim do Céu");
        System.out.println("ok 5.68 bairros da lista");
    }
}
