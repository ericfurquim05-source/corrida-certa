import br.com.corridacerta.*;
import java.nio.file.*;
/** 5.224 (Eric, 20/12 12:33): "corrida boa do Uber: acima de R$2,80 e acima de R$13 pra te falar; acima de 2,20 amarelo; abaixo de 2,20 vermelho". */
public class Cor5224Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        long min = UberReader.ALERTA_MIN_DEFAULT, rate = UberReader.ALERTA_RATE_DEFAULT, am = UberReader.AMARELO_DEFAULT;
        ok(min == 1000 && rate == 250 && am == 220, "5.235: padrão R$10, R$2,50 e R$2,20");
        ok(UberReader.cor(1400, 5.0, min, rate, am) == UberReader.VERDE, "R$14 em 5 km = R$2,80: verde (fala)");
        ok(UberReader.cor(3000, 10.0, min, rate, am) == UberReader.VERDE, "R$30 em 10 km = R$3: verde");
        ok(UberReader.cor(900, 3.0, min, rate, am) == UberReader.AMARELO && UberReader.cor(900, 2.5, min, rate, am) == UberReader.VERDE, "5.235: abaixo de R$10 a R$3/km amarelo, a R$3,60/km verde");
        ok(UberReader.cor(2500, 10.0, min, rate, am) == UberReader.VERDE && UberReader.cor(2490, 10.0, min, rate, am) == UberReader.AMARELO, "R$25 a R$2,50: verde; R$2,49: amarelo");
        ok(UberReader.cor(2200, 10.0, min, rate, am) == UberReader.AMARELO, "R$2,20 certinho: amarelo");
        ok(UberReader.cor(2100, 10.0, min, rate, am) == UberReader.VERMELHO, "R$2,10: vermelho");
        ok(UberReader.cor(2000, 0, min, rate, am) == UberReader.VERMELHO, "sem km: vermelho");
        String u = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/UberReader.java")), "UTF-8");
        ok(u.contains("cor(o.cents, o.km(), sp.getInt(PREF_ALERTA_MIN, ALERTA_MIN_DEFAULT), sp.getInt(PREF_ALERTA_RATE, ALERTA_RATE_DEFAULT), sp.getInt(PREF_AMARELO, AMARELO_DEFAULT));") && u.contains("if (cr != VERDE) {"), "'Pode aceitar' só na verde (5.232: o alerta de lugar fala em qualquer cor)");
        ok(u.contains("o.cents >= km * am - 1e-6"), "amarelo pelo R$2,20/km no cartão");
        ok(u.contains("putInt(PREF_ALERTA_MIN, ALERTA_MIN_DEFAULT).putInt(PREF_ALERTA_RATE, ALERTA_RATE_DEFAULT)"), "migra quem tinha R$15/R$2");
        String p = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Painel.java")), "UTF-8");
        ok(p.contains("UberReader.migrar5224(Store.prefs(this))"), "painel já mostra o novo padrão");
        ok(p.contains("Amarelo (dar uma olhada) a partir de"), "ajuste do amarelo");
        System.out.println("ok 5.224 Uber: verde R$13 + R$2,80/km, amarelo R$2,20/km");
    }
}
