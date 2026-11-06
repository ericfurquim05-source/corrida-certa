package br.com.corridacerta;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import br.com.corridacerta.core.Analyzer;
import br.com.corridacerta.core.Offer;
import br.com.corridacerta.core.OfferParser;

/** Ajustes (SharedPreferences) e histórico de ofertas (arquivo JSON no aparelho). Nada sai do celular. */
public final class Store {
    private static final String PREFS = "corrida_certa";
    private static final String HISTORY_FILE = "historico.json";
    private static final int MAX_HISTORY = 3000;

    private static List<Offer> cache;

    private Store() {}

    public static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // ---------------- Ajustes ----------------

    /** Versão 2: carro alugado automático no Comfort (R$ 899/semana, gasolina, meta de 80 corridas). */
    private static void migrate(Context c) {
        SharedPreferences p = prefs(c);
        if (p.getInt("rulesVersion", 1) >= 2) return;
        Analyzer.Rules d = new Analyzer.Rules();
        p.edit().putFloat("kmGreen", (float) d.kmGreen).putFloat("kmYellow", (float) d.kmYellow)
                .putFloat("hourGreen", (float) d.hourGreen).putFloat("hourYellow", (float) d.hourYellow)
                .putFloat("costPerKm", (float) d.costPerKm)
                .putFloat("fuelPrice", 6.49f).putFloat("kmPerL", 10f)
                .putFloat("rentWeek", 899f).putFloat("kmWeek", 2500f).putFloat("otherPerKm", 0f)
                .putInt("weeklyGoal", 80)
                .putInt("rulesVersion", 2).apply();
    }

    /** Versão 3: Fiat Mobi alugado a R$ 1.000/semana, gasolina de Porto Alegre, só verde e vermelho. */
    private static void migrate3(Context c) {
        SharedPreferences p = prefs(c);
        if (p.getInt("rulesVersion", 1) >= 3) return;
        Analyzer.Rules d = new Analyzer.Rules();
        p.edit().putFloat("kmGreen", (float) d.kmGreen).putFloat("kmYellow", (float) d.kmYellow)
                .putFloat("hourGreen", (float) d.hourGreen).putFloat("hourYellow", (float) d.hourYellow)
                .putFloat("costPerKm", (float) d.costPerKm).putBoolean("binary", true)
                .putFloat("fuelPrice", 6.16f).putFloat("kmPerL", 12.5f)
                .putFloat("rentWeek", 1000f).putFloat("kmWeek", 1500f).putFloat("otherPerKm", 0f)
                .putInt("weeklyGoal", 0).putInt("dailyGoal", 400).putBoolean("vibrate", true)
                .putInt("rulesVersion", 3).apply();
    }

    /** Versão 4: mínimo de R$ 1,60/km para aceitar e Mobi fazendo 13 km/l. */
    private static void migrate4(Context c) {
        SharedPreferences p = prefs(c);
        if (p.getInt("rulesVersion", 1) >= 4) return;
        Analyzer.Rules d = new Analyzer.Rules();
        p.edit().putFloat("kmGreen", (float) d.kmGreen).putFloat("kmYellow", (float) d.kmYellow)
                .putFloat("costPerKm", (float) d.costPerKm).putFloat("kmPerL", 13f)
                .putInt("rulesVersion", 4).apply();
    }

    public static Analyzer.Rules rules(Context c) {
        migrate(c);
        migrate3(c);
        migrate4(c);
        SharedPreferences p = prefs(c);
        Analyzer.Rules r = new Analyzer.Rules();
        r.kmGreen = d(p, "kmGreen", r.kmGreen);
        r.kmYellow = d(p, "kmYellow", r.kmYellow);
        r.hourGreen = d(p, "hourGreen", r.hourGreen);
        r.hourYellow = d(p, "hourYellow", r.hourYellow);
        r.ratingGreen = d(p, "ratingGreen", r.ratingGreen);
        r.ratingYellow = d(p, "ratingYellow", r.ratingYellow);
        r.minPrice = d(p, "minPrice", r.minPrice);
        r.maxPickupKm = d(p, "maxPickupKm", r.maxPickupKm);
        r.maxTripKm = d(p, "maxTripKm", r.maxTripKm);
        r.costPerKm = d(p, "costPerKm", r.costPerKm);
        r.stopIsYellow = p.getBoolean("stopIsYellow", r.stopIsYellow);
        r.newPaxIsYellow = p.getBoolean("newPaxIsYellow", r.newPaxIsYellow);
        r.cashIsYellow = p.getBoolean("cashIsYellow", r.cashIsYellow);
        r.binary = p.getBoolean("binary", r.binary);
        return r;
    }

    public static void saveRules(Context c, Analyzer.Rules r) {
        prefs(c).edit()
                .putFloat("kmGreen", (float) r.kmGreen).putFloat("kmYellow", (float) r.kmYellow)
                .putFloat("hourGreen", (float) r.hourGreen).putFloat("hourYellow", (float) r.hourYellow)
                .putFloat("ratingGreen", (float) r.ratingGreen).putFloat("ratingYellow", (float) r.ratingYellow)
                .putFloat("minPrice", (float) r.minPrice).putFloat("maxPickupKm", (float) r.maxPickupKm)
                .putFloat("maxTripKm", (float) r.maxTripKm).putFloat("costPerKm", (float) r.costPerKm)
                .putBoolean("stopIsYellow", r.stopIsYellow).putBoolean("newPaxIsYellow", r.newPaxIsYellow)
                .putBoolean("cashIsYellow", r.cashIsYellow)
                .putBoolean("binary", r.binary)
                .apply();
    }

    private static double d(SharedPreferences p, String k, double def) {
        return p.getFloat(k, (float) def);
    }

    public static boolean platformEnabled(Context c, String platform) {
        return prefs(c).getBoolean("on_" + platform, true);
    }

    public static String pkgFor(Context c, String platform) {
        String def = Offer.UBER.equals(platform) ? "com.ubercab.driver"
                : Offer.P99.equals(platform) ? "com.app99.driver" : "sinet.startup.inDriver";
        return prefs(c).getString("pkg_" + platform, def);
    }

    /** Descobre a plataforma pelo pacote: primeiro os pacotes configurados, depois a regra padrão. */
    public static String platformFor(Context c, CharSequence pkgCs) {
        if (pkgCs == null) return null;
        String pkg = pkgCs.toString();
        if (pkg.equals(c.getPackageName())) return null;
        for (String pl : new String[]{Offer.UBER, Offer.P99, Offer.INDRIVE}) {
            if (pkg.equalsIgnoreCase(pkgFor(c, pl).trim())) return pl;
        }
        return OfferParser.platformFor(pkg);
    }

    // ---------------- Histórico ----------------

    public static synchronized List<Offer> history(Context c) {
        if (cache != null) return cache;
        cache = new ArrayList<>();
        File f = new File(c.getFilesDir(), HISTORY_FILE);
        if (!f.exists()) return cache;
        try (FileInputStream in = new FileInputStream(f)) {
            byte[] buf = new byte[(int) f.length()];
            int off = 0, n;
            while (off < buf.length && (n = in.read(buf, off, buf.length - off)) > 0) off += n;
            JSONArray arr = new JSONArray(new String(buf, 0, off, StandardCharsets.UTF_8));
            for (int i = 0; i < arr.length(); i++) cache.add(fromJson(arr.getJSONObject(i)));
        } catch (Exception ignored) {
        }
        return cache;
    }

    public static synchronized void add(Context c, Offer o) {
        List<Offer> h = history(c);
        h.add(0, o);
        while (h.size() > MAX_HISTORY) h.remove(h.size() - 1);
        save(c);
    }

    public static synchronized void remove(Context c, long id) {
        List<Offer> h = history(c);
        for (int i = 0; i < h.size(); i++) if (h.get(i).id == id) { h.remove(i); break; }
        save(c);
    }

    public static synchronized void clear(Context c) {
        history(c).clear();
        save(c);
    }

    public static synchronized void save(Context c) {
        try {
            JSONArray arr = new JSONArray();
            for (Offer o : history(c)) arr.put(toJson(o));
            File tmp = new File(c.getFilesDir(), HISTORY_FILE + ".tmp");
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                out.write(arr.toString().getBytes(StandardCharsets.UTF_8));
            }
            //noinspection ResultOfMethodCallIgnored
            tmp.renameTo(new File(c.getFilesDir(), HISTORY_FILE));
        } catch (Exception ignored) {
        }
    }

    static JSONObject toJson(Offer o) throws Exception {
        JSONObject j = new JSONObject();
        j.put("id", o.id).put("pl", o.platform).put("cat", o.category == null ? "" : o.category)
                .put("price", o.price).put("pMin", o.pickupMin).put("pKm", o.pickupKm)
                .put("tMin", o.tripMin).put("tKm", o.tripKm)
                .put("rating", Double.isNaN(o.rating) ? -1 : o.rating).put("rCount", o.ratingCount)
                .put("stop", o.hasStop).put("new", o.newPassenger).put("cash", o.cash)
                .put("long", o.longTrip).put("excl", o.exclusive).put("mkt", o.marketPickup)
                .put("partial", o.partial).put("acc", o.accepted)
                .put("addr", new JSONArray(o.addresses));
        return j;
    }

    static Offer fromJson(JSONObject j) {
        Offer o = new Offer();
        o.id = j.optLong("id");
        o.platform = j.optString("pl", Offer.UBER);
        String cat = j.optString("cat", "");
        o.category = cat.isEmpty() ? null : cat;
        o.price = j.optDouble("price", 0);
        o.pickupMin = j.optDouble("pMin", 0);
        o.pickupKm = j.optDouble("pKm", 0);
        o.tripMin = j.optDouble("tMin", 0);
        o.tripKm = j.optDouble("tKm", 0);
        double r = j.optDouble("rating", -1);
        o.rating = r < 0 ? Double.NaN : r;
        o.ratingCount = j.optInt("rCount", -1);
        o.hasStop = j.optBoolean("stop");
        o.newPassenger = j.optBoolean("new");
        o.cash = j.optBoolean("cash");
        o.longTrip = j.optBoolean("long");
        o.exclusive = j.optBoolean("excl");
        o.marketPickup = j.optBoolean("mkt");
        o.partial = j.optBoolean("partial");
        o.accepted = j.optBoolean("acc");
        JSONArray a = j.optJSONArray("addr");
        if (a != null) for (int i = 0; i < a.length(); i++) o.addresses.add(a.optString(i));
        return o;
    }

    /** CSV com separador ";" (abre direto no Excel em português). */
    public static String toCsv(Context c, List<Offer> list) {
        Analyzer.Rules r = rules(c);
        StringBuilder sb = new StringBuilder("﻿data;hora;plataforma;categoria;valor;km_busca;min_busca;km_viagem;min_viagem;rs_km;rs_hora;nota;lucro;semaforo;aceita;origem;destino\n");
        java.text.SimpleDateFormat df = new java.text.SimpleDateFormat("dd/MM/yyyy;HH:mm", Locale.ROOT);
        for (Offer o : list) {
            Analyzer.Result a = Analyzer.analyze(o, r);
            sb.append(df.format(new java.util.Date(o.id))).append(';')
                    .append(o.platformLabel()).append(';')
                    .append(o.category == null ? "" : o.category).append(';')
                    .append(Analyzer.dec(o.price, 2)).append(';')
                    .append(Analyzer.dec(o.pickupKm, 1)).append(';').append(Analyzer.dec(o.pickupMin, 0)).append(';')
                    .append(Analyzer.dec(o.tripKm, 1)).append(';').append(Analyzer.dec(o.tripMin, 0)).append(';')
                    .append(Analyzer.dec(a.rsKm, 2)).append(';').append(Analyzer.dec(a.rsHour, 2)).append(';')
                    .append(Analyzer.dec(o.rating, 2)).append(';').append(Analyzer.dec(a.profit, 2)).append(';')
                    .append(a.verdictLabel()).append(';').append(o.accepted ? "sim" : "não").append(';')
                    .append(csv(o.addresses.size() > 0 ? o.addresses.get(0) : "")).append(';')
                    .append(csv(o.addresses.size() > 1 ? o.addresses.get(1) : "")).append('\n');
        }
        return sb.toString();
    }

    private static String csv(String s) {
        return "\"" + s.replace("\"", "'").replace("\n", " ") + "\"";
    }
}
