import br.com.corridacerta.*;
public class Bairro568Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) {
        ok(!Alertas.nightHour(17, 18) && Alertas.nightHour(18, 18) && Alertas.nightHour(23, 18) && Alertas.nightHour(3, 18) && !Alertas.nightHour(6, 18) && Alertas.DEFAULT_NIGHT_HOUR == 18, "até as 18h");
        ok(!Alertas.bairroAtNight("Mercado: Imec") && !Alertas.bairroAtNight(null), "só bairro");
        ok(Alertas.bairroName("Mercado: Imec • Bairro: Conservas").equals("Conservas"), "nome");
        ok(Alertas.passes(2800, 2.80, Alertas.DEFAULT_MIN_CENTS, Alertas.DEFAULT_RATE_CENTS) && !Alertas.passes(2790, 2.79, Alertas.DEFAULT_MIN_CENTS, Alertas.DEFAULT_RATE_CENTS), "R$2,80/km (5.170; era R$2,20)");
        ok(Alertas.message(java.util.Collections.singletonList("Rua X - Jardim do Céu, Lajeado"), "Santo Antônio\nConservas\nJardim do Céu\nNações", "").contains("Jardim do Céu"), "acha Jardim do Céu");
        System.out.println("ok 5.68 bairros da lista");
    }
}
