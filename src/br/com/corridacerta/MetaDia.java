package br.com.corridacerta;

import android.content.SharedPreferences;
import java.util.Map;

/**
 * 5.267 (Eric, 29/12 20:54, por voz: "meta agora 375 por dia; redistribui o que faltou hoje e ontem nos dias que faltam"; "quero que essa meta seja sempre reajustada").
 * Meta de FATURAMENTO por dia. O total do período é o valor por dia vezes os dias; o que já entrou desconta, e o que falta é dividido pelos dias que sobram, contando hoje.
 * Faltou um dia, os outros sobem; passou da meta, os outros descem. Nada fica gravado como "dívida": a conta é refeita toda vez pelos ganhos do dia.
 */
public final class MetaDia {
    private MetaDia() {}
    public static final String PREF_DIA = "meta_dia_cents", PREF_INI = "meta_dia_ini", PREF_FIM = "meta_dia_fim";
    public static final int DIA = 36500; public static final String INI = "2027-01-01", FIM = "2027-01-31", MUDOU = "meta_dia_5289"; // 5.289 (Eric, 01/01 20:35: "arruma nossa meta por 365 por dia"; quer R$3.000 de sobra no mês): janeiro inteiro, sem carregar o que faltou em dezembro
    public static final class R { public String ini, fim; public int dias, faltam; public long base, total, feito, hoje, alvo, faltaHoje, amanha; public boolean batida, periodo; }

    /** Pura: dias de a até b, contando os dois. */
    public static int dias(String a, String b) { int n = 0; for (String d = a; d.compareTo(b) <= 0 && n < 400; d = Rota77Finance.next(d)) n++; return n; }
    /** Pura: o período de hoje: até a data final, o combinado; depois dela, até o fim de cada mês. */
    public static String[] periodo(String ini, String fim, String hoje) {
        if (hoje.compareTo(fim) <= 0) return new String[]{hoje.compareTo(ini) < 0 ? hoje : ini, fim};
        String a = hoje.substring(0, 8) + "01", dep = Rota77Finance.next(fim); if (a.compareTo(dep) < 0) a = dep; String b = hoje; while (Rota77Finance.next(b).substring(0, 7).equals(hoje.substring(0, 7))) b = Rota77Finance.next(b);
        return new String[]{a, b};
    }
    /** Pura: ganhos = centavos faturados em cada dia (dia sem nada = 0). */
    public static R conta(long base, String ini, String fim, String hoje, Map<String, Long> ganhos) {
        R r = new R(); String[] p = periodo(ini, fim, hoje); r.ini = p[0]; r.fim = p[1]; r.base = base; r.dias = dias(r.ini, r.fim); r.total = base * r.dias; long antes = 0;
        for (Map.Entry<String, Long> e : ganhos.entrySet()) { String d = e.getKey(); long v = Math.max(0, e.getValue()); if (d.equals(hoje)) r.hoje = v; else if (d.compareTo(r.ini) >= 0 && d.compareTo(hoje) < 0) antes += v; }
        r.feito = antes + r.hoje; r.faltam = dias(hoje, r.fim); r.alvo = divide(r.total - antes, r.faltam); r.faltaHoje = Math.max(0, r.alvo - r.hoje);
        r.amanha = r.faltam > 1 ? divide(r.total - r.feito, r.faltam - 1) : -1; r.batida = r.hoje >= r.alvo; r.periodo = r.feito >= r.total; return r;
    }
    /** Arredonda para cima, em reais cheios. */
    private static long divide(long falta, int dias) { return falta <= 0 ? 0 : (falta + dias * 100L - 1) / (dias * 100L) * 100; }
    /** Uma vez só: troca a meta antiga. Depois disso vale o que ele mexer na aba Metas. */
    static void migra(SharedPreferences p) { if (!p.getBoolean(MUDOU, false)) p.edit().putBoolean(MUDOU, true).remove(PREF_DIA).remove(PREF_INI).remove(PREF_FIM).apply(); }
    static long base(SharedPreferences p) { return p.getInt(PREF_DIA, DIA); }
    static String ini(SharedPreferences p) { return p.getString(PREF_INI, INI); }
    static String fim(SharedPreferences p) { return p.getString(PREF_FIM, FIM); }
}
