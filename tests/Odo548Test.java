import br.com.corridacerta.*;
import java.io.File;
import java.nio.file.Files;
/** 5.48: correção única do km de 28/11 (59.516 → 59.825 = 309 km) e começo de 29/11 em 59.825. */
public class Odo548Test {
    public static void main(String[] a) throws Exception {
        File dir = Files.createTempDirectory("odo548").toFile();
        Rota77Finance f = new Rota77Finance(dir, Rota77Finance.time("2026-11-09"), 15000);
        f.record("2026-11-28", 37500, 16492, 0, 298, 0);
        f.record("2026-11-29", 0, 0, 0, 0, 0);
        f.odometer("2026-11-29", 59825, 59825);
        if (!f.fixOdo20261129()) throw new AssertionError("roda uma vez");
        if (f.fixOdo20261129()) throw new AssertionError("só uma vez");
        Rota77Ledger l = new Rota77Ledger(dir);
        if (f.day("2026-11-28", l).getDouble("km") != 309) throw new AssertionError("28/11 = 309 km");
        if (f.odometer("2026-11-29").optDouble("start") != 59825 || f.odometer("2026-11-29").has("end")) throw new AssertionError("29/11 começa em 59.825");
        if (f.day("2026-11-29", l).optBoolean("saved")) throw new AssertionError("29/11 zerado some");
        // 5.49: 23, 24 e 25/11 sem diária
        f.configure("2026-11-18", "2026-11-09", 145497, 169, 1, 6, 15000);
        if (f.day("2026-11-24", l).getLong("rent_cents") <= 0) throw new AssertionError("antes da correção tem aluguel");
        if (!f.fixRent20261129() || f.fixRent20261129()) throw new AssertionError("roda uma vez");
        for (String d : new String[]{"2026-11-23", "2026-11-24", "2026-11-25"}) if (f.day(d, l).getLong("rent_cents") != 0) throw new AssertionError("sem diária " + d);
        if (f.day("2026-11-26", l).getLong("rent_cents") <= 0) throw new AssertionError("26/11 tem diária");
        // 5.50: fechamento 05–12/11 perde R$230,48 de 99, uma vez só
        f.putPeriod("eric-confirmed-20261112", "2026-11-05", "2026-11-08", 76735, 157311, 17600, 113873, 113286, 1740, true);
        if (!f.fix99Period20261129() || f.fix99Period20261129()) throw new AssertionError("99 roda uma vez");
        if (f.periods().getJSONObject(0).getLong("other99_cents") != 157311 - 23048) throw new AssertionError("99 do período: " + f.periods());
        System.out.println("ok km 28/11 e 29/11 5.48 + sem diária 23-25/11 5.49 + 99 nov 5.50");
    }
}
