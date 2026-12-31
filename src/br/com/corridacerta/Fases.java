package br.com.corridacerta;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 5.272 (Eric, 31/12 06:12: "cria uma parte de fases: fase 1 aceita 1,50, fase 2, 2 pila, fase 3 só a partir de 2,50, tanto do Rota quanto do 99...
 * eu só mudo a fase e ele já puxa as configurações").
 * Cada fase guarda os seus valores: o que ele mexe nos botões fica na fase que está ligada, e volta quando ele volta para ela.
 */
public final class Fases {
    private Fases() {}
    public static final String PREF = "fase_5272", GUARDA = "fase_5272_valores_"; static final int[] RATE = {150, 200, 250};
    static final String[] CHAVES = {Negocia99.PREF_ROTA, Negocia99.PREF_99, Negocia99.PREF_CURTA, Negocia99.PREF_DE99};
    /** Pura: os valores de fábrica da fase. Rota e 99 no mesmo R$/km; corrida abaixo de R$10 pede R$0,50 a mais por km; a 99 negocia a partir de 80% da régua. */
    public static Map<String, Integer> padrao(int fase) { int r = RATE[Math.max(1, Math.min(3, fase)) - 1]; Map<String, Integer> m = new LinkedHashMap<>(); m.put(Negocia99.PREF_ROTA, r); m.put(Negocia99.PREF_99, r); m.put(Negocia99.PREF_CURTA, r + 50); m.put(Negocia99.PREF_DE99, r * 8 / 10); return m; }
    /** Pura: na primeira vez, a fase mais perto do que ele já usa (os valores dele não mudam). */
    public static int perto(int rota) { return rota < 175 ? 1 : rota < 225 ? 2 : 3; }
    static int atual(Context c) { try { SharedPreferences p = Store.prefs(c); int f = p.getInt(PREF, 0); return f >= 1 && f <= 3 ? f : perto(p.getInt(Negocia99.PREF_ROTA, 150)); } catch (Throwable t) { return 1; } }
    /** Pura: o que estava guardado por cima do padrão da fase; valor estranho é ignorado. */
    public static Map<String, Integer> junta(int fase, String guardado) {
        Map<String, Integer> m = padrao(fase); if (guardado == null || guardado.isEmpty()) return m;
        try { org.json.JSONObject o = new org.json.JSONObject(guardado); for (String k : CHAVES) { int v = o.optInt(k, -1); if (v >= 100 && v <= 800) m.put(k, v); } } catch (Exception ignored) { } return m;
    }
    static Map<String, Integer> valores(Context c, int fase) {
        SharedPreferences p = Store.prefs(c); if (fase != atual(c)) return junta(fase, p.getString(GUARDA + fase, ""));
        Map<String, Integer> m = padrao(fase); for (String k : CHAVES) m.put(k, p.getInt(k, m.get(k))); return m;
    }
    static String resumo(Context c, int fase) { Map<String, Integer> m = valores(c, fase); int r = m.get(Negocia99.PREF_ROTA), n = m.get(Negocia99.PREF_99); return r == n ? Negocia99.money(r) : Negocia99.money(r) + " / 99 " + Negocia99.money(n); }

    /** Troca de fase: guarda a que estava, puxa a nova e já vale para a próxima oferta. */
    static synchronized void muda(Context c, int fase, String de) {
        if (fase < 1 || fase > 3) return; SharedPreferences p = Store.prefs(c); int era = atual(c); Map<String, Integer> velha = valores(c, era), nova = valores(c, fase); SharedPreferences.Editor e = p.edit();
        if (era != fase) e.putString(GUARDA + era, new org.json.JSONObject(velha).toString());
        for (Map.Entry<String, Integer> x : nova.entrySet()) e.putInt(x.getKey(), x.getValue());
        int menor = Math.min(nova.get(Negocia99.PREF_ROTA), nova.get(Negocia99.PREF_99)); e.putLong("fareYellowCents", menor).putLong("fareGreenCents", menor + 50); // a cor do cartão acompanha a fase
        e.putBoolean(Negocia99.PREF_REGUA, true).putInt(PREF, fase).remove("regua_antes_em_5266").apply(); // o "Desfazer" do restaurar era da outra fase
        Negocia99.reguaCents = nova.get(Negocia99.PREF_ROTA); Negocia99.n99Cents = nova.get(Negocia99.PREF_99); Negocia99.curtaCents = nova.get(Negocia99.PREF_CURTA); Negocia99.de99 = nova.get(Negocia99.PREF_DE99);
        FareColors.set(menor + 50, menor);
        final Context app = c.getApplicationContext() == null ? c : c.getApplicationContext(); Olhos.linha("contas").post(() -> { try { Negocia99.load(app); FareColors.load(app); } catch (Throwable ignored) { } });
        try { Trail.log(c.getFilesDir(), "fase", "fase " + era + " → " + fase + " (" + de + "): Rota " + Negocia99.money(nova.get(Negocia99.PREF_ROTA)) + "/km, 99 " + Negocia99.money(nova.get(Negocia99.PREF_99)) + "/km"); } catch (Throwable ignored) { }
    }
    /** Pura: a frase curta da troca. */
    public static String fala(int fase, long rota) { return "Fase " + fase + ", a partir de " + Voz.rate(rota); }
}
