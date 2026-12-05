import br.com.corridacerta.Negocia99;
import java.util.Calendar;
public class PicoNoite5102Test {
    public static void main(String[] a) {
        String p = Negocia99.DEFAULT_PICOS;
        long r = Negocia99.peakRateFor(p, 21 * 60 + 30, Calendar.THURSDAY, 250, 220, 250);
        if (r != 220) throw new AssertionError("quinta 21h30: R$2,20 " + r);
        if (Negocia99.peakRateFor(p, 21 * 60 + 30, Calendar.FRIDAY, 250, 220, 280) != 280) throw new AssertionError("sexta 21h30: fim de semana");
        if (Negocia99.peakRateFor(p, 22 * 60 + 59, Calendar.SATURDAY, 250, 220, 250) != 250) throw new AssertionError("sábado 22h59");
        if (Negocia99.peakRateFor(p, 18 * 60, Calendar.FRIDAY, 250, 220, 280) != 250) throw new AssertionError("sexta 18h: pico normal");
        if (Negocia99.peakRateFor(p, 7 * 60, Calendar.MONDAY, 250, 220, 250) != 250) throw new AssertionError("manhã");
        System.out.println("ok 5.102 último pico da noite a R$2,20 (sexta e sábado R$2,50)");
    }
}
