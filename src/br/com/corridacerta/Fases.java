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
    public static final String PREF = "fase_5272", GUARDA = "fase_5272_valores_"; static final int[] RATE = {165, 200, 250}; /* 5.290 (Eric, 02/01 07:27: "1.500 km a 1,50 dá 2.250 por semana e o carro gasta 1.800... 1,65 o mínimo. Acho que a fase 1 tem que arrumar") */
    /** Pura: 80%, de 5 em 5 centavos. */ static int oitenta(int r) { return r * 8 / 10 / 5 * 5; }
    /** Pura: 5.291: abaixo de R$10 o km é R$2,00, e nunca menos que a fase. */ static int curta(int r) { return Math.max(200, r - r % 50); }
    /** Pura: troca só o valor de fábrica antigo da corrida pequena. */ public static int curtaNova(int fase, int v) { int[][] velho = {{200, 215}, {250}, {300}}; for (int x : velho[fase - 1]) if (v == x) return curta(RATE[fase - 1]); return v; }
    private static void curta5291(Context c, SharedPreferences p) {
        if (p.getBoolean("curta_5291", false)) return; SharedPreferences.Editor e = p.edit().putBoolean("curta_5291", true); int at = atual(c); e.putInt(Negocia99.PREF_CURTA, curtaNova(at, p.getInt(Negocia99.PREF_CURTA, curta(RATE[at - 1]))));
        for (int f = 1; f <= 3; f++) { String g = p.getString(GUARDA + f, ""); if (g.isEmpty()) continue; Map<String, Integer> m = junta(f, g); m.put(Negocia99.PREF_CURTA, curtaNova(f, m.get(Negocia99.PREF_CURTA))); e.putString(GUARDA + f, new org.json.JSONObject(m).toString()); } e.apply(); Trail.log(c.getFilesDir(), "fase", "abaixo de R$10: R$2,00/km e R$1,00/min, os dois");
    }
    private static final int[] VELHOS = {150, 150, 200, 120, 150, 120};
    /** Pura: a fase 1 que ainda está no valor antigo sobe para R$1,65; o que ele mudou com a mão fica. */
    public static Map<String, Integer> sobe(Map<String, Integer> m) { Map<String, Integer> r = new LinkedHashMap<>(m), n = padrao(1); for (int i = 0; i < CHAVES.length; i++) { Integer v = m.get(CHAVES[i]); if (v != null && v == VELHOS[i]) r.put(CHAVES[i], n.get(CHAVES[i])); } return r; }
    private static void fase165(Context c, SharedPreferences p) {
        if (p.getBoolean("fase1_165_5290", false)) return; SharedPreferences.Editor e = p.edit().putBoolean("fase1_165_5290", true); boolean ligada = atual(c) == 1; String g = p.getString(GUARDA + 1, ""); Map<String, Integer> m = sobe(ligada ? valores(c, 1) : junta(1, g)); if (ligada) poe(e, m); if (ligada || !g.isEmpty()) e.putString(GUARDA + 1, new org.json.JSONObject(m).toString()); e.apply(); if (ligada) FareColors.load(c); Trail.log(c.getFilesDir(), "fase", "fase 1 agora a partir de R$1,65/km: " + m);
    }
    static final String[] CHAVES = {Negocia99.PREF_ROTA, Negocia99.PREF_99, Negocia99.PREF_CURTA, Negocia99.PREF_DE99, UberReader.PREF_ALERTA_RATE, UberReader.PREF_AMARELO};
    /** Pura: os valores de fábrica da fase. Rota e 99 no mesmo R$/km; corrida abaixo de R$10 pede R$2,00/km e R$1,00/min (5.291); a 99 negocia a partir de 80% da régua. */
    public static Map<String, Integer> padrao(int fase) { int r = RATE[Math.max(1, Math.min(3, fase)) - 1]; Map<String, Integer> m = new LinkedHashMap<>(); m.put(Negocia99.PREF_ROTA, r); m.put(Negocia99.PREF_99, r); m.put(Negocia99.PREF_CURTA, curta(r)); m.put(Negocia99.PREF_DE99, oitenta(r)); m.put(UberReader.PREF_ALERTA_RATE, r); m.put(UberReader.PREF_AMARELO, oitenta(r)); return m; }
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

    /** 5.273 (Eric, 31/12 06:49: "a fase 2 não tá pedindo R$2 no 99"): na estreia ela copiou a 99 a R$1,50 que estava ligada. Uma vez só, as três voltam para o padrão: Rota, 99 e aviso do Uber no mesmo valor. */
    static void migra(Context c, SharedPreferences p) { migra5273(c, p); fase165(c, p); curta5291(c, p); }
    private static void migra5273(Context c, SharedPreferences p) {
        if (p.getBoolean("fase_v5273", false)) return; int f = p.getInt(PREF, 0); if (f < 1 || f > 3) f = perto(p.getInt(Negocia99.PREF_ROTA, 150)); SharedPreferences.Editor e = p.edit().remove(GUARDA + 1).remove(GUARDA + 2).remove(GUARDA + 3).putInt(PREF, f).putBoolean("fase_v5273", true);
        poe(e, padrao(f)); e.apply(); FareColors.load(c); Trail.log(c.getFilesDir(), "fase", "fases no padrão: 1 = R$1,65, 2 = R$2,00, 3 = R$2,50 para Rota, 99 e aviso do Uber (ligada: " + f + ")");
    }
    private static void poe(SharedPreferences.Editor e, Map<String, Integer> m) { for (Map.Entry<String, Integer> x : m.entrySet()) e.putInt(x.getKey(), x.getValue()); int menor = Math.min(m.get(Negocia99.PREF_ROTA), m.get(Negocia99.PREF_99)); e.putLong("fareYellowCents", menor).putLong("fareGreenCents", menor + 50); /* a cor do cartão acompanha */ }
    /** Vale para a próxima oferta, sem esperar as outras contas. */
    private static void vale(Context c, Map<String, Integer> m) {
        Negocia99.reguaCents = m.get(Negocia99.PREF_ROTA); Negocia99.n99Cents = m.get(Negocia99.PREF_99); Negocia99.curtaCents = m.get(Negocia99.PREF_CURTA); Negocia99.de99 = m.get(Negocia99.PREF_DE99);
        final Context app = c.getApplicationContext() == null ? c : c.getApplicationContext(); FareColors.load(app); Olhos.linha("contas").post(() -> { try { Negocia99.load(app); } catch (Throwable ignored) { } });
    }
    /** Troca de fase: guarda a que estava e puxa a nova. */
    static synchronized void muda(Context c, int fase, String de) {
        if (fase < 1 || fase > 3) return; SharedPreferences p = Store.prefs(c); migra(c, p); int era = atual(c); Map<String, Integer> velha = valores(c, era), nova = valores(c, fase); SharedPreferences.Editor e = p.edit();
        if (era != fase) e.putString(GUARDA + era, new org.json.JSONObject(velha).toString());
        poe(e, nova); e.putBoolean(Negocia99.PREF_REGUA, true).putInt(PREF, fase).remove("regua_antes_em_5266").apply(); vale(c, nova); // o "Desfazer" do restaurar era da outra fase
        try { Trail.log(c.getFilesDir(), "fase", "fase " + era + " → " + fase + " (" + de + "): Rota " + Negocia99.money(nova.get(Negocia99.PREF_ROTA)) + "/km, 99 " + Negocia99.money(nova.get(Negocia99.PREF_99)) + "/km"); } catch (Throwable ignored) { }
    }
    /** O botão "Salvar fase": guarda do jeito que ele montou; se for a fase ligada, já vale. */
    static synchronized void salva(Context c, int fase, Map<String, Integer> m) {
        if (fase < 1 || fase > 3) return; SharedPreferences p = Store.prefs(c); boolean ligada = atual(c) == fase; SharedPreferences.Editor e = p.edit().putString(GUARDA + fase, new org.json.JSONObject(m).toString()); if (ligada) poe(e, m); e.apply(); if (ligada) vale(c, m);
        try { Trail.log(c.getFilesDir(), "fase", "salvou a fase " + fase + ": " + m); } catch (Throwable ignored) { }
    }
    /** Pura: a frase curta da troca. */
    public static String fala(int fase) { return "Fase " + fase; }
}
