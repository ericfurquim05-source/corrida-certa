package br.com.corridacerta;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 5.170 (Eric, 09/12 21:54, prints do Gentilly): "Ganhos de hoje" da 99 e do Uber lidos sozinhos do valor que os próprios apps mostram
 * na tela inicial (Uber: "Página inicial | R$ 76,06"; 99: a pílula "R$117,16" em cima). O valor do app vale como verdade e substitui
 * o lançamento à mão do dia. O Rota continua com a nossa conta (os valores do Rota às vezes mudam).
 * Para não gravar leitura errada: o mesmo valor tem que aparecer 2 vezes seguidas, e de madrugada (antes das 5h) não grava
 * (o app ainda pode estar mostrando o dia anterior).
 */
public final class Ganhos {
    private Ganhos() {}
    private static final Pattern MONEY = Pattern.compile("^r\\$\\s*(\\d{1,3}(?:\\.\\d{3})*|\\d+),(\\d{2})$");

    public static long money(String t) {
        Matcher m = MONEY.matcher(Conecta.norm(t));
        if (!m.matches()) return -1;
        try { return Long.parseLong(m.group(1).replace(".", "")) * 100 + Long.parseLong(m.group(2)); } catch (Exception e) { return -1; }
    }
    static boolean offerLike(String n) { return n.contains("aceitar") || n.contains("recusar") || n.matches(".*\\d+(?:[.,]\\d+)?\\s*km.*") || n.contains("min (") || n.contains("negocia"); }

    /** Pura: total de hoje na tela inicial do Uber, ou -1. O valor logo depois de "Página inicial". */
    public static long uberHome(List<String> texts) {
        if (texts == null) return -1;
        for (String t : texts) if (offerLike(Conecta.norm(t))) return -1;
        for (int i = 0; i < texts.size(); i++) {
            if (!Conecta.norm(texts.get(i)).equals("pagina inicial")) continue;
            for (int k = i + 1; k < Math.min(texts.size(), i + 4); k++) { long v = money(texts.get(k)); if (v >= 0) return v; }
        }
        return -1;
    }
    /** Pura: total de hoje na tela inicial da 99 (tela de conectado/desconectado, um único valor em R$ sozinho), ou -1. */
    public static long home99(List<String> texts) {
        if (texts == null) return -1;
        boolean home = false; long found = -1;
        for (String t : texts) {
            String n = Conecta.norm(t);
            if (offerLike(n) || n.contains("corrida em andamento") || n.contains("a caminho") || n.contains("embarque")) return -1;
            if (n.contains("conecte-se para") || n.startsWith("buscando") || n.equals("desconectar") || n.equals("conectar") || n.startsWith("voce esta conectad") || n.startsWith("voce esta desconectad")) home = true;
            long v = money(t);
            if (v >= 0) { if (found >= 0 && found != v) return -1; found = v; }
        }
        return home ? found : -1;
    }

    /** 5.228 (diagnóstico 20/12 19:49: "Uber hoje R$ 996,10" às 11:45 e R$ 1.152,51 às 18:41, mas o dia tinha uns R$340): a pílula do Uber estava
     *  mostrando a SEMANA, e o app gravava como o dia. Pura: parece total da semana? Mais de R$800 num dia, pulo de mais de R$400 de uma leitura
     *  pra outra, ou a primeira leitura do dia já acima de R$250 antes das 10h. */
    public static boolean pareceSemana(long v, long savedToday, int hour) {
        if (v > 80_000L) return true;
        if (savedToday >= 0 && v - savedToday > 40_000L) return true;
        return savedToday < 0 && hour < 10 && v > 25_000L;
    }
    private static final java.util.concurrent.ConcurrentHashMap<String, Long> seen = new java.util.concurrent.ConcurrentHashMap<>();
    public static void uberSaw(Context c, List<String> texts, long now) { take(c, Conecta.UBER, uberHome(texts), now); }
    public static void n99Saw(Context c, List<String> texts, long now) { take(c, Conecta.N99, home99(texts), now); }

    /** Pura: grava? (mesmo valor visto antes, diferente do gravado, e fora da madrugada) */
    public static boolean commit(long value, Long previousRead, long saved, int hour) { return value >= 0 && previousRead != null && previousRead == value && value != saved && hour >= 5; }

    static void take(Context c, String app, long v, long now) {
        if (c == null || v < 0) return;
        try {
            Long prev = seen.put(app, v);
            String day = Rota77Ledger.day(now);
            SharedPreferences p = Store.prefs(c); String key = "ganho_" + app + "_" + day;
            int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
            if (!commit(v, prev, p.getLong(key, -1), hour)) return;
            if (Conecta.UBER.equals(app) && pareceSemana(v, p.getLong(key, -1), hour)) { // 5.228
                if (p.getLong("ganho_uber_semana_avisado", 0) / 3600_000L != now / 3600_000L) { p.edit().putLong("ganho_uber_semana_avisado", now).apply();
                    Trail.log(c.getFilesDir(), "ganhos", "Uber mostrando " + Ultima.money(v) + ": parece o total da SEMANA, não gravei como o dia (toca no valor do Uber e deixa em \"Hoje\")"); }
                return; }
            Receipt99 j = new Receipt99(c.getFilesDir());
            if (Conecta.N99.equals(app)) j.dailyTotal(day, v, now); else j.uberTotal(day, v, now);
            p.edit().putLong(key, v).putLong("ganho_" + app + "_at", now).apply();
            Trail.log(c.getFilesDir(), "ganhos", app + " hoje: " + Ultima.money(v) + " (lido da tela do app)");
        } catch (Throwable ignored) { }
    }
    public static long lido(Context c, String app) { try { return Store.prefs(c).getLong("ganho_" + app + "_" + Rota77Ledger.day(System.currentTimeMillis()), -1); } catch (Throwable t) { return -1; } }
}
