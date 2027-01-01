package br.com.corridacerta;

import android.content.Context;
import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.net.Uri;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

/** 5.278 (Eric, 31/12 08:52): "comando, ligar 99 / desligar Uber / ligar Rota 77", "ir para tal rua" e "quanto fiz hoje". */
public final class Ajudante {
    private Ajudante() { }
    // ---------- ligar e desligar os apps ----------
    private static final String APP = "(?:99|noventa e nove|h?ube?r|rota(?: ?77| setenta e sete)?)";
    private static final Pattern LIGA = Pattern.compile("^(des)?(?:ligar?|ligue|conectar?|conecte|ativar?) (?:(?:o|a|os|as|no|na) )?(?:app |aplicativo )?(?:(?:do|da|de) )?(" + APP + "(?:(?: e|,)? (?:o |a )?" + APP + ")*|tudo|todos|os tres)$");
    private static String limpa(String f) { return Receipt99.normalized(f == null ? "" : f).replaceAll("[^a-z0-9 ]", " ").replaceAll(" +", " ").trim(); }
    /** Pura: 1 = ligar, 0 = desligar, -1 = não é isso. */
    public static int liga(String f) { Matcher m = LIGA.matcher(limpa(f)); return !m.find() ? -1 : m.group(1) == null ? 1 : 0; }
    /** Pura: quais apps, na ordem que ele falou. */
    public static String[] quais(String f) { Matcher m = LIGA.matcher(limpa(f)); if (!m.find()) return new String[0]; String q = m.group(2); if (q.matches("tudo|todos|os tres")) return new String[]{Conecta.N99, Conecta.UBER, Conecta.ROTA}; java.util.LinkedHashSet<String> l = new java.util.LinkedHashSet<>(); Matcher a = Pattern.compile(APP).matcher(q); while (a.find()) l.add(a.group().startsWith("rota") ? Conecta.ROTA : a.group().contains("b") ? Conecta.UBER : Conecta.N99); return l.toArray(new String[0]); }
    /** Pura: a resposta falada. r: 1 = ficou, 2 = já estava, 0 = não deu, -1 = em corrida. */
    public static String conta(boolean ligar, Map<String, Integer> r) {
        String est = ligar ? "ligado" : "desligado"; List<String> foi = new ArrayList<>(), ja = new ArrayList<>(), nao = new ArrayList<>(); boolean corrida = false; for (Map.Entry<String, Integer> e : r.entrySet()) { String n = Conecta.ROTA.equals(e.getKey()) ? "Rota" : e.getKey(); int v = e.getValue(); if (v == 1) foi.add(n); else if (v == 2) ja.add(n); else { nao.add(n); if (v < 0) corrida = true; } }
        StringBuilder b = new StringBuilder(); if (!foi.isEmpty()) b.append("Feito, ").append(junta(foi)).append(' ').append(est).append(foi.size() > 1 ? "s" : ""); if (!ja.isEmpty()) b.append(b.length() == 0 ? "" : ". ").append(junta(ja)).append(ja.size() > 1 ? " já estavam " : " já estava ").append(est).append(ja.size() > 1 ? "s" : ""); if (!nao.isEmpty()) b.append(b.length() == 0 ? "" : ". ").append(corrida ? "Em corrida, não mexi: " : ligar ? "Não consegui ligar: " : "Não consegui desligar: ").append(junta(nao)); return b.toString();
    }
    private static String junta(List<String> l) { StringBuilder b = new StringBuilder(); for (int i = 0; i < l.size(); i++) b.append(i == 0 ? "" : i == l.size() - 1 ? " e " : ", ").append(l.get(i)); return b.toString(); }
    static void apps(final Context c, String f) {
        final boolean on = liga(f) == 1; final String[] a = quais(f); if (a.length == 0) { diz(c, false, "Não entendi"); return; }
        if (Conecta.running()) { diz(c, false, "Não deu, ainda estou mexendo no outro"); return; } Ouvindo.mostra(c, Ouvindo.FALA, (on ? "Ligando " : "Desligando ") + String.join(", ", a) + "…"); if (!on) for (String x : a) Jornada.naMao(x);
        Conecta.voz(c, on, a, r -> { String t = conta(on, r); diz(c, !t.contains("Não ") && !t.contains("não "), t); });
    }

    // ---------- quanto fiz ----------
    private static final Pattern QUANTO = Pattern.compile("^(?:quanto (?:que )?(?:eu )?(?:ja )?(?:fiz|ganhei|faturei|deu|foi|falta|fizemos)(?: ate agora)?(?: (?:de |no |para a |pra |da )?(?:hoje|dia|meta))?(?: ate agora)?|(?:meus? |o )?(?:ganhos?|faturamento|total) (?:de |do )?(?:hoje|dia)|como (?:eu )?(?:to|estou|ta) (?:na |a )?meta)$");
    public static boolean quanto(String f) { return QUANTO.matcher(limpa(f)).find(); }
    /** Pura. */
    public static String fraseQuanto(long hoje, long falta, boolean batida, double porKm) { return "Hoje " + Voz.reais(hoje) + (Double.isNaN(porKm) ? "" : ", a " + Voz.rate(Math.round(porKm * 100)) + " o quilômetro") + ". " + (batida ? "Meta batida" : "Faltam " + Voz.reais(Math.round(falta / 100.0) * 100) + " para a meta"); }
    static void fiz(final Context c) { Olhos.linha("contas").post(() -> { try {
        android.content.SharedPreferences p = Store.prefs(c); MetaDia.migra(p); String hoje = Rota77Ledger.day(System.currentTimeMillis()); String[] w = MetaDia.periodo(MetaDia.ini(p), MetaDia.fim(p), hoje); Rota77Finance b = new Rota77Finance(c.getFilesDir(), System.currentTimeMillis(), Rota77App.fee(c)); Map<String, Long> g = new LinkedHashMap<>(); JSONArray l = EarningsSummary.range(b, Rota77App.ledger(c), w[0], hoje, hoje).optJSONArray("rows");
        if (l != null) for (int k = 0; k < l.length(); k++) { JSONObject x = l.optJSONObject(k); if (x != null && x.optString("label").length() == 10) g.put(x.optString("label"), x.optLong("income_cents")); } MetaDia.R r = MetaDia.conta(MetaDia.base(p), MetaDia.ini(p), MetaDia.fim(p), hoje, g); JSONObject d = EarningsSummary.range(b, Rota77App.ledger(c), hoje, hoje, hoje); String f = fraseQuanto(d.optLong("income_cents"), r.faltaHoje, r.batida, PerformanceMetrics.perKm(d)); Trail.log(c.getFilesDir(), "voz", "quanto fiz → " + f); Ouvindo.mostra(c, Ouvindo.FEITO, Painel.money2(d.optLong("income_cents")).replace("R$", "") + " hoje"); Voz.responde(c, f);
    } catch (Throwable t) { diz(c, false, "Não consegui somar agora"); } }); }

    // ---------- ir para ----------
    private static final Pattern IR = Pattern.compile("(?iu)^(?:(?:e|é|eu|quero|vamos|vai|ir|agora|pode|a)\\s+)*(?:ir|vai|vamos|me leva|leva|levar|navegar?|navega|rota|tra[cç]ar? (?:a )?rota|caminho|como (?:eu )?(?:chego|chegar|vou))\\s+(?:para|pra|pro|at[eé]|ao|à|a|em|no|na)\\s+(?:(?:o|a)\\s+)?(.+?)(?:\\s+(?:no|pelo|com o|usando o)\\s+(waze|google maps|maps|mapa|google))?[.!?]*$");
    /** Pura: {destino, "waze" | "maps" | ""} ou null. */
    private static final Pattern PARA = Pattern.compile("(?iu)^(?:(?:e|é)\\s+)?(?:para|pra)\\s+(?:(?:o|a)\\s+)?(?=.*(?:\\d|rua|avenida|travessa|rodovia|estrada))(.+?)(?:\\s+(?:no|pelo)\\s+(waze|google maps|maps|mapa|google))?[.!?]*$");
    public static String[] ir(String f) { Matcher m = IR.matcher(f == null ? "" : f.trim()); boolean ok = m.find(); if (!ok) { m = PARA.matcher(f == null ? "" : f.trim()); ok = m.find(); } /* 5.279 (09:23): "e para Bento Gonçalves 1266" */ if (!ok || m.group(1).trim().length() < 3) return null; String a = m.group(2) == null ? "" : m.group(2).equalsIgnoreCase("waze") ? "waze" : "maps"; return new String[]{m.group(1).trim(), a}; }
    /** Pura: o mapa achou a rua que ele falou, e não só a cidade ou outra rua? */
    public static boolean serve(String pedido, String rua) { if (rua == null || rua.isEmpty()) return false; java.util.Set<String> r = new java.util.HashSet<>(java.util.Arrays.asList(limpa(rua).split(" "))); int bate = 0, tem = 0; for (String p : limpa(pedido).split(" ")) { if (p.length() < 4 || p.matches("avenida|travessa|rodovia|estrada|numero|lajeado|bairro|centro|\\d+")) continue; tem++; for (String x : r) if (x.equals(p) || x.length() > 4 && Apps.distancia(x, p) <= 1) { bate++; break; } } return tem > 0 && bate >= Math.max(1, Math.min(2, r.size() - 1 < 1 ? 1 : tem >= 2 && r.size() > 2 ? 2 : 1)); }
    static void leva(final Context c, String f) {
        final String[] d = ir(f); if (d == null) { diz(c, false, "Não entendi"); return; } Ouvindo.mostra(c, Ouvindo.FALA, "Procurando " + d[0] + "…");
        Olhos.linha("zap").post(() -> { try {
            boolean waze = Conecta.launch(c, "com.waze") != null && !"maps".equals(d[1]); String q = limpa(d[0]); if (q.matches("casa|minha casa") && waze) { vai(c, "waze://?favorite=home&navigate=yes", "com.waze"); diz(c, true, "Feito, indo para casa"); return; }
            Address a = null; try { if (Geocoder.isPresent()) { Geocoder g = new Geocoder(c, new Locale("pt", "BR")); boolean gps = !Double.isNaN(Geo.lat); List<Address> l = gps ? g.getFromLocationName(d[0], 5, Geo.lat - 0.4, Geo.lon - 0.4, Geo.lat + 0.4, Geo.lon + 0.4) : null; if (l != null) for (Address x : l) if (a == null && x.hasLatitude() && serve(d[0], x.getThoroughfare())) a = x; if (a == null) { l = g.getFromLocationName(d[0] + ", RS, Brasil", 5); if (l != null) for (Address x : l) if (a == null && x.hasLatitude() && serve(d[0], x.getThoroughfare())) a = x; } } } catch (Throwable ignored) { }
            if (a != null) { String cid = a.getLocality() != null ? a.getLocality() : a.getSubAdminArea(), onde = a.getThoroughfare() + (a.getSubThoroughfare() != null ? ", " + a.getSubThoroughfare() : "") + (cid != null ? ", " + cid : ""), ll = String.format(Locale.ROOT, "%.6f,%.6f", a.getLatitude(), a.getLongitude()); boolean foi = waze ? vai(c, "https://waze.com/ul?ll=" + ll + "&navigate=yes", "com.waze") : vai(c, "google.navigation:q=" + ll, null); Trail.log(c.getFilesDir(), "voz", "ir para: achou o endereço, " + (waze ? "Waze" : "mapa")); diz(c, foi, foi ? "Feito, indo para " + onde : "Não consegui abrir o mapa"); return; }
            boolean foi = "waze".equals(d[1]) ? vai(c, "https://waze.com/ul?q=" + Uri.encode(d[0]), "com.waze") : vai(c, "google.navigation:q=" + Uri.encode(d[0]), null) || vai(c, "https://waze.com/ul?q=" + Uri.encode(d[0]), "com.waze"); Trail.log(c.getFilesDir(), "voz", "ir para: não achei a rua, mandei o nome para o mapa"); diz(c, foi, foi ? "Feito. Confere o endereço na tela" : "Não achei " + d[0]);
        } catch (Throwable t) { diz(c, false, "Não consegui"); } });
    }
    private static boolean vai(Context c, String uri, String pacote) { try { Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(uri)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); if (pacote != null) i.setPackage(pacote); c.startActivity(i); return true; } catch (Throwable t) { return false; } }
    private static void diz(Context c, boolean ok, String t) { Ouvindo.mostra(c, ok ? Ouvindo.FEITO : Ouvindo.NAO, t.replaceFirst("^Feito[,.]? ?", "")); Voz.responde(c, t); }
}
