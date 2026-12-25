import br.com.corridacerta.*;
import java.io.File; import java.nio.file.*;
/** 5.239 (Eric, 25/12 14:53): consumo de verdade pela % da bateria; e o botão de atualizar aparece sozinho. */
public class Bateria5239Test {
    static int n; static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); n++; }
    static boolean near(double a, double b) { return Math.abs(a - b) < 0.06; }
    public static void main(String[] a) throws Exception {
        File dir = Files.createTempDirectory("bat").toFile(); Bateria.KmDia dia = d -> "2026-12-26".equals(d) ? 130 : 0; long t = Recargas.noon("2026-12-26");
        Recargas rec = new Recargas(dir); int antes = rec.charges().length(); Bateria b = new Bateria(dir); String D = "2026-12-26", E = "2026-12-27";
        b.marcar(D, 0, 100, 0, t, dia, rec); ok(b.comecou(D) == 100 && b.hoje(D), "começou com 100%");
        String m = b.marcar(D, 100, 71, 0, t + 1000, dia, rec); ok(near(b.sum(D, D).por100(), 13.02) && m.contains("13,0"), "100 km com 29% = 13,0: " + m);
        m = b.marcar(D, 101, 90, 129, t + 2000, dia, rec); ok(rec.charges().length() == antes + 1 && m.startsWith("Recarga lançada: 71% → 90%"), m);
        Recargas.Sum s = Recargas.sum(rec.data, D, D); ok(near(s.kwh, 8.5) && s.cents == Math.round(0.19 * 44.9 * 129), "8,5 kWh a R$1,29: " + s.cents);
        ok(near(b.sum(D, D).km, 100), "carregar não entra no consumo");
        b = new Bateria(dir); ok(b.preco() == 129 && b.marks().length() == 3, "guarda no arquivo");
        // virou o dia: 130 - 101 = 29 km de ontem + 21 de hoje
        b.marcar(E, 21, 75, 0, t + 3000, dia, rec); ok(near(b.last().getDouble("km"), 50) && near(b.sum(E, E).kwh, 6.735), "junta o km dos dois dias");
        // rodou e carregou sem marcar antes: estima e avisa
        m = b.marcar(E, 71, 95, 0, t + 4000, dia, rec); ok(m.contains("Estimei") && rec.charges().getJSONObject(rec.charges().length() - 1).getInt("from_pct") == 60, m);
        int c = rec.charges().length(); b.desfazer(rec); ok(rec.charges().length() == c - 1 && b.last().getInt("pct") == 75, "desfaz marcação e recarga");
        // desceu pouco demais para o km: não estraga a média
        double md = b.media(); m = b.marcar(E, 121, 70, 0, t + 5000, dia, rec); ok(m.contains("não entra na média") && near(b.media(), md), m);
        // recarga lançada na mão com % não duplica
        c = rec.charges().length(); rec.add(E, 2000, 0, 60, 90, "", t + 6000); b.recarga(E, 130, 60, 90, t + 6000, dia); ok(b.last().getInt("pct") == 90 && rec.charges().length() == c + 1, "duas marcações, uma recarga");
        b.marcar(E, 130, 60, 0, t + 7000, dia, rec); rec.add(E, 1500, 0, -1, -1, "", t + 8000); c = rec.charges().length(); m = b.marcar(E, 130, 80, 0, t + 9000, dia, rec); ok(rec.charges().length() == c && m.contains("já tinha"), m);
        try { b.marcar(E, 130, 140, 0, t, dia, rec); ok(false, "140%"); } catch (IllegalArgumentException e) { n++; }
        ok(Bateria.capacidade("2026-12-01") == 38.0 && Bateria.capacidade("2026-12-25") == 44.9, "bateria do carro de cada época");
        ok(Bateria.precisa(null, D, t, false) && Bateria.precisa(b.last(), "2026-12-28", t, false) && !Bateria.precisa(b.last(), E, t, false), "lembra uma vez, no dia sem marcação");
        String src = "src/br/com/corridacerta/", bat = rd(src + "Bateria.java"), p = rd(src + "Painel.java"), u = rd(src + "Updater.java");
        ok(bat.contains("IMPORTANCE_LOW") && !bat.contains("startActivity(") && !bat.contains("Voz."), "lembrete calado, sem janela na tela");
        ok(p.contains("Updater.achou = ") && u.contains("Runnable r = achou"), "achou versão nova: mostra o botão na hora");
        ok(rd("java-classes.txt").contains("Bateria"), "entra no APK"); ok(rd(src + "UberReader.java").contains("NO_ACCEPT = true"), "Uber no dedo");
        System.out.println("Bateria5239Test ok " + n);
    }
    static String rd(String f) throws Exception { return new String(Files.readAllBytes(Paths.get(f)), "UTF-8"); }
}
