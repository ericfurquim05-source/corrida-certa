import br.com.corridacerta.*; import java.util.*; import java.nio.file.*;
/** 5.243 (Eric, 26/12 17:45): a 99 volta a negociar: mínimo R$9 e R$2,20 por km rodado. */
public class Volta5243Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String r(double v) { return String.format(Locale.ROOT, "%.2f", v).replace('.', ','); }
    static Negocia99.Plan plan(double offer, String km1, String km2) {
        String o = "R$" + r(offer);
        List<String> l = new ArrayList<>(Arrays.asList("Negocia • Pgto. no app", o, "4,89 • 187 corridas", "3 min (" + km1 + " km)", "Rua A, 10 - Centro", "15 min (" + km2 + " km)", "Rua B, 20 - Americano, Lajeado", "Aceitar por " + o, "R$" + r(offer * 1.05), "R$" + r(offer * 1.08), "R$" + r(offer * 1.1)));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < 8; i++) b.add(new int[]{0, i * 100, 800, i * 100 + 60}); for (int i = 0; i < 3; i++) b.add(new int[]{50 + i * 200, 800, 200 + i * 200, 860});
        return Negocia99.planAll(l, b).get(0);
    }
    public static void main(String[] a) throws Exception {
        long n = Negocia99.n99Cents, rg = Negocia99.reguaCents;
        try {
            Negocia99.reguaOn = true; Negocia99.so99 = true; Negocia99.neg99 = true; Negocia99.n99Cents = 220; Negocia99.reguaCents = 200; Negocia99.barsOn = false; Negocia99.maxRaisePct = 100;
            Negocia99.picoOn = false; Negocia99.peakNow = false; Negocia99.mediaRateCents = 0; Negocia99.applyRegua(); Negocia99.idleNow = false; Negocia99.inTrip = false;
            Negocia99.Plan p = plan(11.00, "1,0", "4,0"); ok(p.kind == 3, "R$2,20/km aceita: " + p.kind + " " + p.why);
            p = plan(11.00, "0,5", "4,5"); ok(p.kind == 3, "perto também aceita direto: " + p.why);
            p = plan(9.00, "0,8", "3,2"); ok(p.kind == 3, "R$9 em 4 km aceita (R$2,25/km): " + p.why);
            p = plan(6.21, "2,0", "1,7"); ok(p.kind == 2 && p.cents == 900, "de hoje: R$6,21 em 3,7 km pede R$9: " + p.kind + " " + p.cents + " " + p.why);
            p = plan(6.43, "1,5", "2,8"); ok(p.kind == 2 && p.cents == 946, "R$6,43 em 4,3 km pede R$9,46: " + p.kind + " " + p.cents + " " + p.why);
            p = plan(11.15, "3,5", "3,9"); ok(p.kind == 2 && p.cents == 1628, "R$11,15 em 7,4 km pede R$16,28: " + p.kind + " " + p.cents + " " + p.why);
            p = plan(10.90, "1,0", "4,0"); ok(p.kind == 1 && p.cents >= 1100 && p.cents <= 1200, "faltando pouco usa o botão: " + p.kind + " " + p.cents + " " + p.why);
            p = plan(8.80, "0,5", "1,5"); ok((p.kind == 1 || p.kind == 2) && p.cents >= 900, "abaixo de R$9 nunca aceita direto: " + p.kind + " " + p.cents);
            p = plan(9.74, "2,0", "5,3"); ok(p.kind == 0, "R$1,33/km vai pro X: " + p.kind + " " + p.why);
            ok(Negocia99.willDismiss(974, 2.0, 7.3) && !Negocia99.willDismiss(621, 2.0, 3.7) && !Negocia99.willDismiss(1100, 1.0, 5.0), "X rápido só no que não dá");
            for (int c = 300; c < 4000; c += 37) for (double k = 1.2; k < 20; k += 0.7) { Negocia99.Plan q = plan(c / 100.0, "1,0", r(k - 1.0)); double km = 1.0 + Double.parseDouble(r(k - 1.0).replace(',', '.')); if (q.kind != 0) ok(q.cents >= 900 && q.cents >= km * 220 - 1, "nunca abaixo da régua: " + c + " " + km + " -> " + q.kind + " " + q.cents); if (q.kind == 1 || q.kind == 2) ok(q.cents <= c * 2 + 1, "até o dobro"); }
            Negocia99.neg99 = false; Negocia99.n99Cents = 300; ok(plan(11.00, "1,0", "4,0").kind == 0, "desligado: volta a só aceitar boa ou X");
        } finally { Negocia99.neg99 = false; Negocia99.n99Cents = n; Negocia99.reguaCents = rg; Negocia99.reguaOn = false; }
        String p = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Painel.java")), "UTF-8"); ok(p.contains("PREF_NEG99") && p.contains("PREF_MIN99"), "ajusta no painel");
        System.out.println("ok 5.243");
    }
}
