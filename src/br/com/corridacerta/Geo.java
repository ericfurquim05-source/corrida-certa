package br.com.corridacerta;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 5.13: localização e "encaixe entre apps".
 * Em corrida numa plataforma, a oferta da outra só passa se o embarque for perto do destino da corrida atual
 * (até {@link #NEAR_KM}) e a busca não for longa (até {@link #MAX_ETA_MIN} min). Endereços viram pontos no mapa pelo
 * Geocoder do Android (com cache); enquanto o endereço não foi achado, a oferta espera (não aceita).
 */
public final class Geo {
    private Geo() {}
    public static final double NEAR_KM = 2.0;
    public static final int MAX_ETA_MIN = 12;
    public static final int ALLOW = 1, BLOCK = 0, WAIT = 2;

    // ---------- localização ao vivo ----------
    public static volatile double lat = Double.NaN, lon = Double.NaN; public static volatile long fixAt;
    private static volatile double lastLat = Double.NaN, lastLon = Double.NaN; private static volatile long lastAt;

    public static boolean enabled(Context c) { try { return Store.prefs(c).getBoolean("geo_on", false); } catch (Throwable t) { return false; } }
    /** 5.36: encaixe entre apps tem botão próprio (desligado por padrão); o GPS (geo_on) fica só para os km e para o encaixe quando ligado. */
    public static boolean crossOn(Context c) { try { return Store.prefs(c).getBoolean("encaixe_apps_on", false); } catch (Throwable t) { return false; } }

    /** Cada leitura do GPS: guarda a posição e soma os km do dia (ignora saltos e leituras ruins). */
    static void onFix(Context c, Location l) {
        if (l == null) return;
        long now = System.currentTimeMillis();
        lat = l.getLatitude(); lon = l.getLongitude(); fixAt = now;
        try { Zonas.tick(c, lat, lon, now); } catch (Throwable ignored) { } // 5.175: o app aprende as zonas secas
        try { PoaGuia.tick(c, lat, lon, now); } catch (Throwable ignored) { } // 5.223: direção boa em Porto Alegre
        Online.syncJornada(c, now, false); // 5.225: o turno segue a jornada
        try { EventosPoa.tick(c, lat, lon, now); } catch (Throwable ignored) { } // 5.227: saída de eventos em POA
        maybeBairro(c, now); // 5.123
        // só o GPS soma km (a posição pela rede pula de um lado pro outro e inventaria km)
        if (!android.location.LocationManager.GPS_PROVIDER.equals(l.getProvider())) return;
        boolean stopped = l.hasSpeed() && l.getSpeed() < 1.0f; // menos de 3,6 km/h
        long quando = horaDoFix(now, android.os.SystemClock.elapsedRealtime(), l.getElapsedRealtimeNanos() / 1_000_000L);
        if (!restaurado) { restaurado = true; try { retoma(Store.prefs(c).getString(PONTO, ""), now); } catch (Throwable ignored) { } }
        double d = feed(l.getLatitude(), l.getLongitude(), l.hasAccuracy(), l.getAccuracy(), stopped, quando, l.hasSpeed() ? l.getSpeed() : -1);
        if (lastAt == quando) try { Store.prefs(c).edit().putString(PONTO, ponto()).apply(); } catch (Throwable ignored) { }
        if (d <= 0) return;
        try {
            String k = "gps_km_" + Rota77Ledger.day(now);
            android.content.SharedPreferences p = Store.prefs(c);
            p.edit().putFloat(k, p.getFloat(k, 0f) + (float) d).apply();
            if (now - fileAt > 30_000L) { fileAt = now; syncFile(c); } // 5.20: km do dia vai pro histórico
        } catch (Throwable ignored) { }
    }
    /** 5.45: a conta do km de cada leitura do GPS, sem Android (a simulação dos testes usa esta mesma função). Devolve os km a somar. */
    public static double feed(double la, double lo, boolean hasAcc, float accRaw, boolean stopped, long now) { return feed(la, lo, hasAcc, accRaw, stopped, now, -1); }
    /** 5.244 (Eric, 26/12 21:24: "no carro deu 79 km e no aplicativo 70"). Três furos: (1) o Android fechou o app e o trecho até a leitura seguinte sumia; (2) com o celular
     *  travando as leituras chegavam juntas, pareciam 300 km/h e eram jogadas fora; (3) curva e buraco do GPS contavam em linha reta. */
    static final String PONTO = "gps_ultimo_ponto"; private static volatile boolean restaurado; private static volatile double lastSpeed = -1;
    /** Pura: a hora em que o GPS mediu, e não a hora em que o celular entregou. */
    public static long horaDoFix(long agora, long ligadoAgora, long ligadoNoFix) { long atraso = ligadoAgora - ligadoNoFix; return ligadoNoFix <= 0 || atraso < 0 || atraso > 10 * 60_000L ? agora : agora - atraso; }
    public static String ponto() { return Double.isNaN(lastLat) ? "" : lastLat + "|" + lastLon + "|" + lastAt + "|" + lastAcc; }
    /** Volta a contar do último ponto de antes de o app ser fechado (até 30 min). */
    public static void retoma(String s, long now) {
        if (!Double.isNaN(lastLat) || s == null || s.isEmpty()) return;
        try { String[] p = s.split("\\|"); long at = Long.parseLong(p[2]); if (now - at < 0 || now - at >= GAP_MS) return; float ac = Float.parseFloat(p[3]); lastLon = Double.parseDouble(p[1]); lastAt = at; lastAcc = ac; lastSpeed = -1; lastLat = Double.parseDouble(p[0]); } catch (Throwable ignored) { }
    }
    /** Pura: km de verdade do trecho. Leituras seguidas: velocidade x tempo pega a curva (no máximo 25% acima da reta). Buraco de mais de 30 s andando: a rua é uns 20% maior que a reta. */
    public static double trecho(double reta, double horas, double v1, double v2) {
        double s = horas * 3600;
        if (s > 0 && s <= 15 && v1 >= 0 && v2 >= 0) return Math.max(reta, Math.min(reta * 1.25, (v1 + v2) / 2 * s / 1000));
        return s > 30 && reta > 0.3 ? reta * 1.2 : reta;
    }
    public static double feed(double la, double lo, boolean hasAcc, float accRaw, boolean stopped, long now, double speed) {
        fixes++;
        // 5.41: precisão até 25 m (28/11 à tarde bateu com o hodômetro: GPS 111 km, carro 109 km)
        if (hasAcc && accRaw > 25) { badFixes++; return 0; }
        float acc = hasAcc ? accRaw : 20f;
        double add = 0;
        if (!Double.isNaN(lastLat) && now - lastAt < GAP_MS) {
            double d = distKm(lastLat, lastLon, la, lo);
            double hours = (now - lastAt) / 3_600_000.0;
            int st = step(d, acc, lastAcc, stopped, hours);
            if (st == KEEP) return 0; // parado ou dentro do erro do GPS: não soma nem troca o ponto de referência
            if (st == SKIP) { skips++; skippedKm += d; }
            if (st == ADD) add = trecho(d, hours, lastSpeed, speed);
        }
        lastLat = la; lastLon = lo; lastAt = now; lastAcc = acc; lastSpeed = speed;
        return add;
    }
    /** Só para testes: zera o trajeto (como o app reiniciando). */
    public static void resetTrack() { lastLat = Double.NaN; lastLon = Double.NaN; lastAt = 0; lastAcc = 20f; lastSpeed = -1; fixes = badFixes = skips = 0; skippedKm = 0; }
    private static volatile float lastAcc = 20f;
    static final int ADD = 1, KEEP = 0, SKIP = 2;
    /** 5.41: ADD soma o trecho; KEEP ignora e mantém o ponto anterior (parado/ruído); SKIP ignora e troca o ponto (salto ou buraco). */
    static int step(double d, float acc, float lastAcc, boolean stopped, double hours) {
        double noise = Math.max(0.03, (acc + lastAcc) / 1000.0); // o deslocamento tem que ser maior que o erro dos dois pontos
        if (stopped && d < 0.15) return KEEP;
        if (d <= noise) return KEEP;
        // 5.44: buraco no sinal (túnel, prédio, celular segurando o GPS) não apaga o trecho: se a velocidade é possível, soma a reta.
        // Antes: só somava até 3 km e 3 min entre leituras; o resto sumia.
        if (d < 40 && hours > 0 && d / hours < 130) return ADD;
        if (d < 3 && hours <= 0) return ADD;
        return SKIP;
    }
    static final long GAP_MS = 30 * 60_000L;
    /** 5.44: contadores para o diagnóstico (desde que o app abriu). */
    static volatile int fixes, badFixes, skips; static volatile double skippedKm;
    /** 5.46: quando o Eric corrige o hodômetro, guarda quanto o GPS marcava naquela hora; a sugestão passa a ser
     *  o número que ele pôs + o que o GPS andou depois (antes: início do dia + GPS do dia todo, e o erro da manhã ficava pro resto do dia). */
    public static void markOdometer(Context c, String day) { try { Store.prefs(c).edit().putFloat("gps_anchor_" + day, (float) kmToday(c)).apply(); } catch (Throwable ignored) { } }
    public static double suggestOdometer(Context c, String day, double start, double end, double gpsKm) {
        float anchor = -1; try { anchor = Store.prefs(c).getFloat("gps_anchor_" + day, -1f); } catch (Throwable ignored) { }
        if (Double.isNaN(end)) { float sa = 0; try { sa = Store.prefs(c).getFloat("gps_start_" + day, 0f); } catch (Throwable ignored) { } return start + Math.max(0, gpsKm - sa); } // 5.231
        return suggest(start, end, gpsKm, anchor);
    }
    /** 5.231: quanto o GPS já marcava quando ele pôs o km do início (antes o que rodou de madrugada entrava duas vezes). */
    public static void markStart(Context c, String day) { try { Store.prefs(c).edit().putFloat("gps_start_" + day, (float) kmToday(c)).apply(); } catch (Throwable ignored) { } }
    public static void clearStart(Context c, String day) { try { Store.prefs(c).edit().remove("gps_start_" + day).apply(); } catch (Throwable ignored) { } }
    public static double gpsDay(Context c, String day) { try { return Store.prefs(c).getFloat("gps_km_" + day, 0f); } catch (Throwable t) { return 0; } }
    /** 5.231 (Eric, 21/12): km do painel no fim de um dia = o que ele anotou + o que o GPS andou depois de anotar. Pura. */
    public static double fimDoDia(double start, double end, double gps, double anchor, double startAnchor) {
        if (!Double.isNaN(end)) return end + (anchor >= 0 ? Math.max(0, gps - anchor) : 0);
        return start + Math.max(0, gps - Math.max(0, startAnchor));
    }
    static double fimDoDia(Context c, String day, double start, double end) {
        float a = -1, sa = 0; try { a = Store.prefs(c).getFloat("gps_anchor_" + day, -1f); sa = Store.prefs(c).getFloat("gps_start_" + day, 0f); } catch (Throwable ignored) { }
        return fimDoDia(start, end, gpsDay(c, day), a, sa);
    }
    /** 5.231: texto curto se o hodômetro não fecha com o dia anterior ou com o GPS; "" se está certo. Pura. prevEnd NaN = não sabe. */
    public static String avisoOdometro(double prevEnd, double start, double end, double gpsTrecho) {
        if (!(start > 0)) return "";
        if (!Double.isNaN(prevEnd) && prevEnd - start > 1) return "O km do início (" + Math.round(start) + ") é menor que o último anotado (" + Math.round(prevEnd) + ").";
        if (Double.isNaN(end) || gpsTrecho < 1) return "";
        double odo = end - start, dif = Math.abs(odo - gpsTrecho);
        return dif >= 5 && dif >= 0.03 * Math.max(odo, gpsTrecho) ? "Pelo odômetro rodou " + Math.round(odo) + " km, pelo GPS " + Math.round(gpsTrecho) + " km." : "";
    }
    static String avisoOdometro(Context c, String day, double prevEnd, double start, double end) {
        float a = -1, sa = 0; try { a = Store.prefs(c).getFloat("gps_anchor_" + day, -1f); sa = Store.prefs(c).getFloat("gps_start_" + day, 0f); } catch (Throwable ignored) { }
        return avisoOdometro(prevEnd, start, end, a < 0 ? 0 : a - sa);
    }
    /** Conta pura (testada): hodômetro sugerido agora. */
    public static double suggest(double start, double end, double gpsKm, double anchor) {
        if (!Double.isNaN(end) && end >= start && anchor >= 0) return end + Math.max(0, gpsKm - anchor);
        if (!Double.isNaN(end) && end >= start) return Math.max(end, start + gpsKm);
        return start + gpsKm;
    }
    /** 5.44: o GPS parava quando o app era atualizado ou fechado pelo celular, e só voltava ao abrir o painel (28/11: perdeu 50 km de manhã).
     *  Chamado pelo leitor de telas (a cada poucos segundos): sem leitura há 2 min, liga o serviço de novo. */
    private static volatile long aliveAt;
    public static void keepAlive(Context c) {
        long now = System.currentTimeMillis();
        if (now - aliveAt < 60_000L) return; aliveAt = now;
        try { if (enabled(c) && GeoService.permitted(c) && (fixAt == 0 || now - fixAt > 120_000L)) { restarts++; GeoService.ensure(c); } } catch (Throwable ignored) { }
    }
    static volatile int restarts;
    static String stats() { return fixes + " leituras, " + badFixes + " ruins, " + skips + " saltos (" + Math.round(skippedKm * 10) / 10.0 + " km), religado " + restarts + "x, última leitura há " + (fixAt == 0 ? "—" : ((System.currentTimeMillis() - fixAt) / 1000) + " s"); }
    private static volatile long fileAt;
    private static final String KM_FILE = "gps_km.json";
    /** 5.20: copia os km do GPS de cada dia para um arquivo que o financeiro lê (o km do dia entra sozinho no histórico). */
    public static synchronized void syncFile(Context c) {
        try {
            org.json.JSONObject o = new org.json.JSONObject();
            for (Map.Entry<String, ?> e : Store.prefs(c).getAll().entrySet())
                if (e.getKey().startsWith("gps_km_") && e.getValue() instanceof Float) o.put(e.getKey().substring(7), Math.round((Float) e.getValue() * 10) / 10.0);
            java.io.File dir = c.getFilesDir(), t = new java.io.File(dir, KM_FILE + ".tmp");
            java.nio.file.Files.write(t.toPath(), o.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
            java.nio.file.Files.move(t.toPath(), new java.io.File(dir, KM_FILE).toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            kmCache = null;
        } catch (Throwable ignored) { }
    }
    private static org.json.JSONObject kmCache; private static long kmCacheAt; private static String kmCacheDir = "";
    /** 5.20: km do GPS gravados para o dia (yyyy-MM-dd); 0 se não houver. */
    public static synchronized double fileKm(java.io.File dir, String day) {
        try {
            java.io.File f = new java.io.File(dir, KM_FILE);
            if (!f.exists()) return 0;
            if (kmCache == null || kmCacheAt != f.lastModified() || !kmCacheDir.equals(dir.getPath())) {
                kmCache = new org.json.JSONObject(new String(java.nio.file.Files.readAllBytes(f.toPath()), java.nio.charset.StandardCharsets.UTF_8));
                kmCacheAt = f.lastModified(); kmCacheDir = dir.getPath();
            }
            return kmCache.optDouble(day, 0);
        } catch (Throwable t) { return 0; }
    }
    public static double kmToday(Context c) { try { return Store.prefs(c).getFloat("gps_km_" + Rota77Ledger.day(System.currentTimeMillis()), 0f); } catch (Throwable t) { return 0; } }
    /** 5.123 (Eric, 07/12: "a localização tem que ser coerente de onde eu estou"): bairro e cidade onde o carro está, pelo endereço do GPS
     *  (o mesmo Geocoder do Android), no máximo a cada 20 s, ou 60 s se não andou 300 m. */
    public static volatile String hereText = ""; public static volatile long hereAt; private static volatile double hLat = Double.NaN, hLon = Double.NaN; private static volatile boolean hPending;
    static void maybeBairro(Context c, long now) {
        if (hPending || c == null) return;
        if (hereAt > 0 && now - hereAt < 20_000L) return;
        if (hereAt > 0 && now - hereAt < 60_000L && !Double.isNaN(hLat) && distKm(hLat, hLon, lat, lon) < 0.3) return;
        hPending = true; final double la = lat, lo = lon; final Context app = c.getApplicationContext() != null ? c.getApplicationContext() : c;
        try { IO.execute(() -> {
            try {
                if (Geocoder.isPresent()) {
                    List<Address> a = new Geocoder(app, new Locale("pt", "BR")).getFromLocation(la, lo, 1);
                    if (a != null && !a.isEmpty()) { Address x = a.get(0); StringBuilder b = new StringBuilder();
                        if (x.getSubLocality() != null) b.append(x.getSubLocality()).append(", ");
                        if (x.getLocality() != null) b.append(x.getLocality()).append(", ");
                        else if (x.getSubAdminArea() != null) b.append(x.getSubAdminArea()).append(", ");
                        if (x.getAddressLine(0) != null) b.append(x.getAddressLine(0));
                        hereText = b.toString(); }
                }
            } catch (Throwable ignored) { }
            finally { hLat = la; hLon = lo; hereAt = System.currentTimeMillis(); hPending = false; }
        }); } catch (Throwable t) { hPending = false; }
    }
    /** O endereço do GPS é recente (5 min) e o GPS está vivo? */
    public static boolean hereFresh() { return live() && hereText != null && !hereText.isEmpty() && System.currentTimeMillis() - hereAt < 5 * 60_000L; }

    public static boolean live() { return !Double.isNaN(lat) && System.currentTimeMillis() - fixAt < 5 * 60_000L; }

    public static double distKm(double a1, double o1, double a2, double o2) {
        double r = 6371.0, dLat = Math.toRadians(a2 - a1), dLon = Math.toRadians(o2 - o1);
        double h = Math.sin(dLat / 2) * Math.sin(dLat / 2) + Math.cos(Math.toRadians(a1)) * Math.cos(Math.toRadians(a2)) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 2 * r * Math.asin(Math.min(1, Math.sqrt(h)));
    }

    // ---------- endereços da oferta ----------
    private static final Pattern KM = Pattern.compile("\\((\\d+(?:[.,]\\d+)?)\\s*km\\)", Pattern.CASE_INSENSITIVE);
    private static final Pattern TRAIL_MIN = Pattern.compile("(?:\\d+\\s*h\\s*)?\\d+\\s*min\\s*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern LEAD_MIN = Pattern.compile("(\\d+)\\s*min\\s*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern STOP = Pattern.compile("\\s(?:aceitar|recusar|negociar|confirmar|77promo|economia|dinheiro|pix|cart[ãa]o|pgto|x n[ãa]o afeta|pagamento|embarque distante|espera longa)", Pattern.CASE_INSENSITIVE);

    /** Embarque, destino, km da busca e minutos da busca (-1 se não tiver) lidos do texto de uma oferta (99 ou Rota 77). */
    public static final class Trip { public String pickup = "", dest = ""; public double pickupKm = -1; public int etaMin = -1; }
    public static Trip parse(String text) {
        Trip t = new Trip();
        if (text == null) return t;
        String s = text.replace('\n', ' ').replaceAll("\\s+", " ");
        Matcher m = KM.matcher(s);
        int[] st = new int[2], en = new int[2]; int n = 0;
        while (m.find() && n < 2) { st[n] = m.start(); en[n] = m.end(); if (n == 0) try { t.pickupKm = Double.parseDouble(m.group(1).replace(',', '.')); } catch (Throwable ignored) { } n++; }
        if (n < 2) return t;
        Matcher lead = LEAD_MIN.matcher(s.substring(0, st[0]));
        if (lead.find()) try { t.etaMin = Integer.parseInt(lead.group(1)); } catch (Throwable ignored) { }
        String pick = s.substring(en[0], st[1]).trim();
        pick = TRAIL_MIN.matcher(pick).replaceAll("").trim();
        String dest = s.substring(en[1]).trim();
        Matcher stop = STOP.matcher(" " + dest);
        if (stop.find()) dest = (" " + dest).substring(0, stop.start()).trim();
        t.pickup = cut(pick); t.dest = cut(dest);
        return t;
    }
    private static String cut(String a) { a = a.replaceAll("^[•·\\-–\\s]+|[•·\\-–\\s]+$", ""); return a.length() > 90 ? a.substring(0, 90) : a; }

    // ---------- endereço -> ponto no mapa ----------
    private static final Map<String, double[]> CACHE = new LinkedHashMap<String, double[]>(64, 0.75f, true) { @Override protected boolean removeEldestEntry(Map.Entry<String, double[]> e) { return size() > 300; } };
    private static final double[] NOT_FOUND = new double[0];
    private static final Map<String, Long> FAILED_AT = new java.util.concurrent.ConcurrentHashMap<>();
    static volatile Context app;
    /** Já procura o destino da corrida que começou, para a próxima oferta não esperar o mapa. */
    public static void prefetch(String rideText) { try { Context c = app; if (c == null || !enabled(c)) return; Trip t = parse(rideText); if (!t.dest.isEmpty()) point(c, t.dest); } catch (Throwable ignored) { } }
    private static final java.util.Set<String> PENDING = java.util.Collections.synchronizedSet(new java.util.HashSet<>());
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();

    static String key(String address) { return address.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9à-ú ,]", " ").replaceAll("\\s+", " ").trim(); }

    /** Ponto do endereço: {lat, lon}, ou {} se não achou, ou null se ainda está procurando (já pediu a busca). */
    public static double[] point(Context c, String address) {
        if (address == null || address.trim().length() < 5) return NOT_FOUND;
        final String k = key(address);
        if (app == null) app = c.getApplicationContext();
        // 5.146: primeiro o mapa offline do Vale (na hora, sem internet); só endereço impreciso (rua comprida sem bairro) vai pro Geocoder
        try { if (Mapa.ensure(c)) { double[] m = Mapa.point(address, live() ? Mapa.cityNear(lat, lon) : "Lajeado"); if (m != null && m[2] <= MAPA_MAX_KM) return new double[]{m[0], m[1]}; } } catch (Throwable ignored) { }
        synchronized (CACHE) {
            double[] v = CACHE.get(k);
            // 5.14: endereço não achado (sem internet, por exemplo) tenta de novo depois de 2 min
            if (v != null && v.length == 0) { Long f = FAILED_AT.get(k); if (f != null && System.currentTimeMillis() - f > 120_000L) { CACHE.remove(k); v = null; } }
            if (v != null) return v;
        }
        if (PENDING.add(k)) {
            final Context app = c.getApplicationContext();
            IO.execute(() -> {
                double[] r = NOT_FOUND;
                try {
                    if (Geocoder.isPresent()) {
                        Geocoder g = new Geocoder(app, new Locale("pt", "BR"));
                        List<Address> a;
                        String q = address + ", RS, Brasil";
                        if (live()) { double d = 0.3; a = g.getFromLocationName(q, 1, lat - d, lon - d, lat + d, lon + d); }
                        else a = g.getFromLocationName(address + ", " + Store.prefs(app).getString("geo_cidade", "Lajeado") + ", RS, Brasil", 1);
                        if (a != null && !a.isEmpty() && a.get(0).hasLatitude()) r = new double[]{a.get(0).getLatitude(), a.get(0).getLongitude()};
                    }
                } catch (Throwable ignored) { }
                synchronized (CACHE) { CACHE.put(k, r); }
                if (r.length == 0) FAILED_AT.put(k, System.currentTimeMillis()); else FAILED_AT.remove(k);
                PENDING.remove(k);
            });
        }
        return null;
    }

    /**
     * Pode aceitar a oferta {@code offerText} durante a corrida cujo texto (da oferta aceita) é {@code currentText}?
     * Devolve ALLOW, BLOCK ou WAIT (endereço ainda sendo procurado); {@code why[0]} recebe o motivo.
     */
    public static int allowDuring(Context c, String currentText, String offerText, String[] why) { return allowDuring(c, currentText, offerText, -1, why); }
    /** 5.21: perto do destino (pelo GPS) basta a busca curta da oferta; não depende de ler o endereço de embarque da 99. */
    public static final double ARRIVING_KM = 1.5;
    /** 5.146: ponto do mapa offline com raio até 1,2 km serve (rua curta, ou rua comprida com o bairro). */
    public static final double MAPA_MAX_KM = 1.2;
    /** 5.146: a corrida atual tem que ter começado há pelo menos 3 min (no começo o carro pode estar perto do destino indo buscar o passageiro). */
    public static final long ENCAIXE_MIN_RIDE_MS = 3 * 60_000L;

    /**
     * 5.146 (Eric, 08/12 17:20): encaixe entre apps. Com corrida numa plataforma, a oferta da outra só passa quando o carro está chegando
     * no destino da corrida atual (até {@link #ARRIVING_KM}, pelo GPS) e a busca da oferta é curta (até {@link #NEAR_KM}).
     * Pura (testes). {@code dest}: null = procurando no mapa; {} = não achou.
     */
    public static int encaixeRule(boolean on, double[] dest, boolean live, double carLat, double carLon, long rideSince, long now, double pickupKm, String[] why) {
        if (!on) { why[0] = "encaixe entre apps desligado"; return BLOCK; }
        if (rideSince <= 0 || now - rideSince < ENCAIXE_MIN_RIDE_MS) { why[0] = "a corrida atual começou agora"; return BLOCK; }
        if (pickupKm < 0) { why[0] = "busca da oferta não lida"; return BLOCK; }
        if (pickupKm > NEAR_KM) { why[0] = "busca de " + km1(pickupKm) + " km"; return BLOCK; }
        if (!live || Double.isNaN(carLat)) { why[0] = "sem GPS"; return BLOCK; }
        if (dest == null) { why[0] = "procurando o destino no mapa"; return WAIT; }
        if (dest.length < 2) { why[0] = "destino da corrida atual não achado no mapa"; return BLOCK; }
        double d = distKm(carLat, carLon, dest[0], dest[1]);
        if (d > ARRIVING_KM) { why[0] = "faltam " + km1(d) + " km pro destino da corrida atual"; return BLOCK; }
        why[0] = "chegando no destino (" + km1(d) + " km) e busca de " + km1(pickupKm) + " km"; return ALLOW;
    }
    static String km1(double v) { return String.format(Locale.ROOT, "%.1f", v).replace('.', ','); }
    /** Destino da corrida do Rota (texto limpo: "... (4,82 km) R. Isidoro Schun, 169 - Centro, Estrela ..."). */
    public static double[] destRota(Context c, String rideText) { Trip t = parse(rideText); return t.dest.isEmpty() ? new double[0] : point(c, t.dest); }
    /**
     * 5.146: destino da corrida da 99. O texto vem da imagem fora de ordem; os endereços da oferta são o embarque e o destino.
     * O embarque é o que estava a {@code pickupKm} do carro quando a oferta apareceu ({@code offLat/offLon}); o destino é o outro.
     */
    public static double[] dest99(Context c, String offerText, double offLat, double offLon, double pickupKm) {
        if (offerText == null || offerText.isEmpty()) return new double[0];
        java.util.List<double[]> pts = new java.util.ArrayList<>(); boolean waiting = false;
        for (String a : Mapa.addresses(offerText)) { double[] p = point(c, a); if (p == null) waiting = true; else if (p.length >= 2) { boolean dup = false; for (double[] q : pts) if (distKm(q[0], q[1], p[0], p[1]) < 0.3) dup = true; if (!dup) pts.add(p); } }
        double[] r = pickDest(pts, offLat, offLon, pickupKm);
        return r != null ? r : waiting ? null : new double[0];
    }
    /** Pura: entre os pontos da oferta, o destino (o embarque fica a ~pickupKm de onde o carro estava). null se não dá pra saber. */
    public static double[] pickDest(java.util.List<double[]> pts, double offLat, double offLon, double pickupKm) {
        if (pts.size() < 2 || Double.isNaN(offLat) || pickupKm < 0) return null;
        double[] pick = null, dest = null; double best = 1e9;
        for (double[] p : pts) { double d = distKm(offLat, offLon, p[0], p[1]); if (d < best) { best = d; pick = p; } }
        if (best > pickupKm + 1.5) return null; // nenhum é o embarque
        double far = -1; for (double[] p : pts) { if (p == pick) continue; double d = distKm(pick[0], pick[1], p[0], p[1]); if (d > far) { far = d; dest = p; } }
        if (pts.size() > 2) { int near = 0; for (double[] p : pts) if (distKm(offLat, offLon, p[0], p[1]) <= pickupKm + 1.5) near++; if (near != 1) return null; } // 3+ endereços: só se um só bate com o embarque
        return dest == null || far < 0.5 ? null : new double[]{dest[0], dest[1]};
    }
    static boolean arriving(double carLat, double carLon, double[] dest, double pickupKm) {
        return pickupKm >= 0 && pickupKm <= NEAR_KM && !Double.isNaN(carLat) && dest != null && dest.length >= 2 && distKm(carLat, carLon, dest[0], dest[1]) <= ARRIVING_KM;
    }
    public static int allowDuring(Context c, String currentText, String offerText, double offerPickupKm, String[] why) {
        if (!crossOn(c)) { why[0] = "encaixe entre apps desligado"; return BLOCK; }
        if (!enabled(c)) { why[0] = "localização desligada"; return BLOCK; }
        Trip cur = parse(currentText), off = parse(offerText);
        if (cur.dest.isEmpty()) { why[0] = "destino da corrida atual não lido"; return BLOCK; }
        double pk = off.pickupKm >= 0 ? off.pickupKm : offerPickupKm;
        if (live() && pk >= 0 && pk <= NEAR_KM) {
            double[] d0 = point(c, cur.dest);
            if (arriving(lat, lon, d0, pk)) { why[0] = "chegando no destino (" + String.format(Locale.ROOT, "%.1f", distKm(lat, lon, d0[0], d0[1])).replace('.', ',') + " km) e busca de " + String.format(Locale.ROOT, "%.1f", pk).replace('.', ',') + " km"; return ALLOW; }
        }
        if (off.pickup.isEmpty()) { why[0] = "embarque da oferta não lido"; return BLOCK; }
        if (off.etaMin > MAX_ETA_MIN) { why[0] = "busca de " + off.etaMin + " min"; return BLOCK; }
        if (off.pickupKm > 8) { why[0] = "busca de " + off.pickupKm + " km"; return BLOCK; }
        double[] d = point(c, cur.dest), p = point(c, off.pickup);
        if (d == null || p == null) { why[0] = "procurando os endereços no mapa"; return WAIT; }
        if (d.length < 2 || p.length < 2) { why[0] = "endereço não achado no mapa"; return BLOCK; }
        double km = distKm(d[0], d[1], p[0], p[1]);
        String kmt = String.format(Locale.ROOT, "%.1f", km).replace('.', ',');
        if (km > NEAR_KM) { why[0] = "embarque a " + kmt + " km do destino atual"; return BLOCK; }
        why[0] = "embarque a " + kmt + " km do destino da corrida atual"; return ALLOW;
    }
}
