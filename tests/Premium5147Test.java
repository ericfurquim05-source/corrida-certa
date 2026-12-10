import br.com.corridacerta.*;
import java.nio.file.*;

/** 5.147 (Eric, 08/12 19:13–19:15): meta por semana; app de fundo preto com dourado ("premium"); aba Metas. */
public class Premium5147Test {
    static String read(String p) throws Exception { return new String(Files.readAllBytes(Paths.get(p)), "UTF-8"); }
    public static void main(String[] a) throws Exception {
        // meta: mês R$6.590 -> semana R$1.520 (÷4,33, R$10 redondos) e volta
        if (Semana.goalWeekCents(659000) != 152000) throw new AssertionError("semana de 6.590/mês: " + Semana.goalWeekCents(659000));
        if (Semana.goalWeekCents(Semana.monthFromWeek(150000)) != 150000) throw new AssertionError("ida e volta R$1.500/semana");
        // dias que faltam (1 = segunda): todos os dias marcados
        if (Semana.workDaysLeft(1, 0x7f) != 7 || Semana.workDaysLeft(7, 0x7f) != 1 || Semana.workDaysLeft(2, 0x7f) != 6) throw new AssertionError("dias que faltam");
        if (Semana.workDaysLeft(5, 0x1f) != 1) throw new AssertionError("seg a sex: na sexta falta 1");
        if (Semana.workDaysLeft(6, 0x1f) != 0) throw new AssertionError("seg a sex: no sábado não falta dia");
        if (Semana.dowMon(java.util.Calendar.SUNDAY) != 7 || Semana.dowMon(java.util.Calendar.MONDAY) != 1) throw new AssertionError("dowMon");
        Semana.R r = Semana.of(152000, 52000, 4);
        if (r.leftCents != 100000 || r.perDayCents != 25000 || r.hit()) throw new AssertionError("faltam 1.000 em 4 dias = 250/dia");
        r = Semana.of(152000, 160000, 3); if (!r.hit() || r.leftCents != 0 || r.perDayCents != 0 || r.pct != 1) throw new AssertionError("batida");
        r = Semana.of(152000, -5000, 0); if (r.perDayCents != 157000 || r.pct != 0) throw new AssertionError("domingo à noite no prejuízo");
        // tema: preto e dourado
        if (Tema.BG != 0xff0b1322 || Tema.GOLD != 0xfffacc15) throw new AssertionError("paleta (5.170: azul-marinho e amarelo)");
        String p = read("src/br/com/corridacerta/Painel.java"), c = read("src/br/com/corridacerta/CarroMeta.java"), m = read("apktool/AndroidManifest.xml");
        if (!p.contains("INK = Tema.INK") || !c.contains("INK = Tema.INK")) throw new AssertionError("telas usam o Tema");
        if (p.contains("0xffffffff") || c.contains("0xffffffff")) throw new AssertionError("sobrou texto branco do tema claro");
        if (m.contains("Theme.Material.Light")) throw new AssertionError("tema escuro do Android nas telas (diálogos e campos)");
        if (!p.contains("{\"Início\", \"Metas\", \"Histórico\", \"Finanças\", \"Ajustes\"}")) throw new AssertionError("5 abas com Metas");
        if (!p.contains("tab == 1) metas()")) throw new AssertionError("aba Metas");
        if (!c.contains("Meta de lucro por semana")) throw new AssertionError("cadastro pede a meta por semana");
        String sm = read("apktool/smali/br/com/corridacerta/Rota77Dashboard.smali");
        if (sm.contains("-0xb0907") || sm.contains("0x2010")) throw new AssertionError("tela de custos (smali) ainda clara");
        if (!read("java-classes.txt").contains("\nTema") || !read("java-classes.txt").contains("\nSemana")) throw new AssertionError("Tema e Semana no APK");
        System.out.println("ok 5.147 meta semanal e tema preto e dourado");
    }
}
