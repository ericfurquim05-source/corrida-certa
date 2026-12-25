package br.com.corridacerta;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import java.io.File;
import java.nio.charset.StandardCharsets;
import org.json.JSONArray;
import org.json.JSONObject;

/** 5.239 (Eric, 25/12 14:53: "criar um mecanismo pra gente realmente saber quanto que eu tô gastando por dia... quanto eu comecei o dia de bateria... eu me esqueço de botar as recargas"):
 *  ele só diz a % da bateria; o km vem do GPS. Bateria que desce = consumo; bateria que sobe = recarga, lançada sozinha. Fica em bateria.json. */
public final class Bateria {
    static final String FILE = "bateria.json", CHANNEL = "bateria";
    public static final double DOLPHIN_KWH = 44.9, MINI_KWH = 38.0; // Dolphin da Zarp desde 14/12
    public static final int PRECO_PADRAO = 149, SOBE_MIN = 3;
    static final double MIN_100 = 7, MAX_100 = 30, PADRAO_100 = 13;
    final File dir; public JSONObject data;

    public Bateria(File dir) {
        this.dir = dir; File f = new File(dir, FILE);
        try { data = f.exists() ? new JSONObject(new String(java.nio.file.Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8)) : new JSONObject(); } catch (Throwable t) { data = new JSONObject(); }
        try { if (data.optJSONArray("marks") == null) data.put("marks", new JSONArray()); } catch (Exception ignored) { }
    }
    void save() throws Exception {
        File f = new File(dir, FILE), t = new File(dir, FILE + ".tmp"); java.nio.file.Files.write(t.toPath(), data.toString().getBytes(StandardCharsets.UTF_8));
        if (!t.renameTo(f)) { java.nio.file.Files.copy(t.toPath(), f.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING); t.delete(); }
    }
    public static double capacidade(String day) { return day != null && day.compareTo("2026-12-14") >= 0 ? DOLPHIN_KWH : MINI_KWH; }
    public JSONArray marks() { return data.optJSONArray("marks"); }
    public JSONObject last() { JSONArray m = marks(); return m.length() == 0 ? null : m.optJSONObject(m.length() - 1); }
    public int preco() { return data.optInt("price", PRECO_PADRAO); }
    public boolean hoje(String day) { JSONObject l = last(); return l != null && day.equals(l.optString("day")); }

    public interface KmDia { double km(String day); }
    /** Pura: km do GPS entre duas marcações (gps = o que o dia marcava na hora). NaN se passaram mais de 10 dias. */
    public static double kmEntre(String d1, double g1, String d2, double g2, KmDia dia) {
        if (d1.equals(d2)) return Math.max(0, g2 - g1);
        double t = Math.max(0, dia.km(d1) - g1) + g2; java.time.LocalDate a = java.time.LocalDate.parse(d1).plusDays(1), b = java.time.LocalDate.parse(d2); int n = 0;
        for (; a.isBefore(b); a = a.plusDays(1)) { if (++n > 10) return Double.NaN; t += dia.km(a.toString()); }
        return t;
    }

    /** Pura: esse trecho dá para confiar? (faltou marcar antes de carregar deixa o consumo baixo demais) */
    static boolean confia(JSONObject m) {
        if (m.optInt("used") < 0 || !m.has("km")) return false; double km = m.optDouble("km"), k = m.optInt("used") / 100.0 * capacidade(m.optString("day"));
        if (km < 15) return m.optInt("used") <= 12; double r = k / km * 100; return r >= MIN_100 && r <= MAX_100;
    }
    public static final class Sum { public double kwh, km; public double por100() { return km >= 10 && kwh > 0 ? kwh / km * 100 : Double.NaN; } }
    /** Só os trechos em que a bateria desceu e a conta fecha, com dia entre from e to. */
    public Sum sum(String from, String to) {
        Sum s = new Sum(); JSONArray a = marks();
        for (int i = 0; i < a.length(); i++) { JSONObject m = a.optJSONObject(i); if (m == null || !m.has("used") || !confia(m)) continue; String d = m.optString("day"); if (d.compareTo(from) < 0 || d.compareTo(to) > 0) continue;
            s.kwh += m.optInt("used") / 100.0 * capacidade(d); s.km += m.optDouble("km"); }
        return s;
    }
    public double media() { double r = sum("2026-12-14", "9999").por100(); return Double.isNaN(r) ? PADRAO_100 : r; }
    /** Primeira % do dia; -1 se não marcou. */
    public int comecou(String day) { JSONArray a = marks(); for (int i = 0; i < a.length(); i++) { JSONObject m = a.optJSONObject(i); if (m != null && day.equals(m.optString("day"))) return m.optInt("pct"); } return -1; }
    public double alcance() { JSONObject l = last(); return l == null ? 0 : l.optInt("pct") / 100.0 * DOLPHIN_KWH / media() * 100; }

    /** Marca a % de agora. Devolve o que entendeu, para mostrar na tela. */
    public synchronized String marcar(String day, double gps, int pct, int precoKwh, long at, KmDia dia, Recargas rec) throws Exception {
        if (pct < 0 || pct > 100) throw new IllegalArgumentException("A bateria vai de 0 a 100%");
        if (precoKwh > 0 && (precoKwh < 20 || precoKwh > 600)) throw new IllegalArgumentException("Confere o preço do kWh");
        if (precoKwh > 0) data.put("price", precoKwh);
        JSONObject p = last(), m = new JSONObject().put("at", at).put("day", day).put("gps", gps).put("pct", pct); String msg = "Bateria em " + pct + "%. Daqui pra frente eu conto os km.";
        if (p != null) {
            double km = kmEntre(p.optString("day"), p.optDouble("gps", 0), day, gps, dia); int d = pct - p.optInt("pct");
            if (!Double.isNaN(km)) m.put("km", Math.round(km * 10) / 10.0);
            if (d >= SOBE_MIN) {
                boolean est = !(km <= 3); int de = p.optInt("pct");
                if (est) de = (int) Math.round(Math.max(0, de - (Double.isNaN(km) ? 0 : km) * media() / capacidade(day)));
                double kwh = (pct - de) / 100.0 * capacidade(day); long cents = Math.round(kwh * preco());
                if (rec != null && rec.depoisDe(p.optLong("at"))) msg = "Carregou até " + pct + "%. A recarga você já tinha lançado.";
                else if (rec != null) { rec.add(day, cents, Math.round(kwh * 10) / 10.0, de, pct, est ? "pela bateria (estimado)" : "pela bateria", at); m.put("charge_at", at); msg = String.format(java.util.Locale.ROOT, "Recarga lançada: %d%% → %d%%, %.1f kWh, R$%.2f", de, pct, kwh, cents / 100.0).replace('.', ','); if (est) msg += ". Estimei o antes: marque também antes de carregar"; }
            } else {
                m.put("used", Math.max(0, -d));
                if (!Double.isNaN(km) && !confia(m)) msg = "Anotado, mas essa conta não fechou e não entra na média. Faltou marcar antes de carregar?";
                else if (!Double.isNaN(km) && km >= 15) msg = String.format(java.util.Locale.ROOT, "%.0f km com %d%%: %.1f kWh a cada 100 km", km, Math.max(0, -d), Math.max(0, -d) / km * capacidade(day)).replace('.', ',');
                else msg = "Anotado: " + pct + "%";
            }
        }
        marks().put(m); save(); return msg;
    }
    /** Recarga lançada na mão com a % antes e depois: vira duas marcações, sem lançar de novo. */
    public synchronized void recarga(String day, double gps, int de, int ate, long at, KmDia dia) throws Exception {
        if (de < 0 || ate <= de) return; JSONObject p = last(), a = new JSONObject().put("at", at - 1).put("day", day).put("gps", gps).put("pct", de);
        if (p != null) { double km = kmEntre(p.optString("day"), p.optDouble("gps", 0), day, gps, dia); if (!Double.isNaN(km) && de <= p.optInt("pct")) a.put("km", Math.round(km * 10) / 10.0).put("used", p.optInt("pct") - de); }
        marks().put(a); marks().put(new JSONObject().put("at", at).put("day", day).put("gps", gps).put("pct", ate)); save();
    }
    /** Apaga a última marcação e a recarga que ela lançou. */
    public synchronized String desfazer(Recargas rec) throws Exception {
        JSONObject l = last(); if (l == null) return null; if (l.has("charge_at") && rec != null) rec.remove(l.optLong("charge_at"));
        marks().remove(marks().length() - 1); save(); return l.optInt("pct") + "%";
    }

    static KmDia gps(Context c) { return d -> Geo.gpsDay(c, d); }
    /** Lembrete calado na barra (sem som e sem janela por cima): no fim da 1ª corrida do dia e ao finalizar a jornada. */
    static void lembrar(Context c, long now, boolean fim) {
        try {
            String day = Rota77Ledger.day(now), key = fim ? "bat_lembrou_fim" : "bat_lembrou"; Bateria b = new Bateria(c.getFilesDir());
            if (day.equals(Store.prefs(c).getString(key, ""))) return;
            if (!precisa(b.last(), day, now, fim)) return;
            Store.prefs(c).edit().putString(key, day).apply();
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE); if (nm == null) return;
            if (nm.getNotificationChannel(CHANNEL) == null) nm.createNotificationChannel(new NotificationChannel(CHANNEL, "Bateria do carro", NotificationManager.IMPORTANCE_LOW));
            Intent i = new Intent(); i.setClassName(c, "br.com.corridacerta.Painel"); i.putExtra("bateria", true); i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            nm.notify(7702, new Notification.Builder(c, CHANNEL).setSmallIcon(c.getApplicationInfo().icon).setContentTitle(fim ? "Com quanto de bateria terminou o dia?" : "Com quanto de bateria está o carro?")
                    .setContentText("Quando parar, toque aqui e ponha a %").setContentIntent(PendingIntent.getActivity(c, 7702, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE)).setAutoCancel(true).build());
        } catch (Throwable ignored) { }
    }
    static void limpaLembrete(Context c) { try { ((NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(7702); } catch (Throwable ignored) { } }
    /** Pura: precisa lembrar? */
    public static boolean precisa(JSONObject last, String day, long now, boolean fim) { return last == null || (fim ? now - last.optLong("at") > 30 * 60_000L : !day.equals(last.optString("day"))); }
}
