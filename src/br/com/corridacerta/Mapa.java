package br.com.corridacerta;

import android.content.Context;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 5.146 (Eric, 08/12 17:20: "quero que tenha o mapa de Arroio do Meio, Estrela e Lajeado para que o encaixe entre apps funcione").
 * Mapa offline das ruas, bairros e lugares do Vale (OpenStreetMap, gerado por tools/mapa_vale.py, em assets/mapa_vale.tsv).
 * Endereço da oferta ("R. Isidoro Schun, 169 - Centro, Estrela") vira ponto no mapa na hora, sem internet.
 * Linhas: "C cidade lat,lon" (centro), "S cidade rua pontos" (pontos a cada ~200 m), "B cidade bairro lat,lon", "P cidade lugar lat,lon".
 */
public final class Mapa {
    private Mapa() {}
    static final class City { final String name; double lat = Double.NaN, lon; boolean town; final Map<String, double[]> streets = new HashMap<>(), bairros = new HashMap<>(), places = new HashMap<>();
        final Map<String, String> streetLoose = new HashMap<>(), bairroLoose = new HashMap<>(); City(String n) { name = n; } }
    private static final Map<String, City> CITIES = new HashMap<>();
    private static volatile boolean loaded;
    public static final String ASSET = "mapa_vale.tsv";

    public static boolean ensure(Context c) {
        if (loaded) return !CITIES.isEmpty();
        synchronized (CITIES) {
            if (loaded) return !CITIES.isEmpty();
            try (InputStream in = c.getAssets().open(ASSET)) { load(in); } catch (Throwable ignored) { }
            loaded = true;
        }
        return !CITIES.isEmpty();
    }
    /** Testes: carrega de um arquivo. */
    public static void load(InputStream in) throws java.io.IOException {
        BufferedReader r = new BufferedReader(new InputStreamReader(in, "UTF-8"));
        synchronized (CITIES) {
            CITIES.clear(); String line;
            while ((line = r.readLine()) != null) {
                if (line.isEmpty() || line.charAt(0) == '#') continue;
                String[] f = line.split("\t");
                if (f[0].equals("C") && f.length >= 3) { double[] p = pts(f[2]); if (p.length >= 2) { City c = city(f[1]); if (!c.town) { c.lat = p[0]; c.lon = p[1]; } } continue; }
                if (f.length < 4) continue;
                City c = city(f[1]); double[] p = pts(f[3]); if (p.length < 2) continue;
                if (f[0].equals("S")) { double[] old = c.streets.get(f[2]); c.streets.put(f[2], old == null ? p : concat(old, p)); c.streetLoose.putIfAbsent(loose(f[2]), f[2]); }
                else if (f[0].equals("B")) { c.bairros.put(f[2], p); c.bairroLoose.putIfAbsent(loose(f[2]), f[2]); if (f[2].equals(norm(c.name))) { c.lat = p[0]; c.lon = p[1]; c.town = true; } } // a cidade (núcleo urbano) vale mais que o meio do município
                else if (f[0].equals("P")) c.places.put(f[2], p);
            }
            loaded = true;
        }
    }
    public static int streetCount() { int n = 0; for (City c : CITIES.values()) n += c.streets.size(); return n; }
    private static City city(String n) { String k = norm(n); City c = CITIES.get(k); if (c == null) { c = new City(n); CITIES.put(k, c); } return c; }
    private static double[] pts(String s) {
        String[] a = s.trim().split(" "); double[] r = new double[a.length * 2]; int n = 0;
        for (String p : a) { int i = p.indexOf(','); if (i <= 0) continue; try { r[n] = Double.parseDouble(p.substring(0, i)); r[n + 1] = Double.parseDouble(p.substring(i + 1)); n += 2; } catch (NumberFormatException ignored) { } }
        return n == r.length ? r : java.util.Arrays.copyOf(r, n);
    }
    private static double[] concat(double[] a, double[] b) { double[] r = java.util.Arrays.copyOf(a, a.length + b.length); System.arraycopy(b, 0, r, a.length, b.length); return r; }

    /** Igual ao tools/mapa_vale.py: sem acento, minúsculo, só letras, números e espaço. */
    public static String norm(String s) {
        if (s == null) return "";
        String t = Normalizer.normalize(s.toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return t.replaceAll("[^a-z0-9 ]", " ").replaceAll("\\s+", " ").trim();
    }
    private static final String[][] ABBR = {{"r", "rua"}, {"av", "avenida"}, {"avda", "avenida"}, {"tv", "travessa"}, {"trav", "travessa"}, {"estr", "estrada"}, {"rod", "rodovia"}, {"al", "alameda"}, {"pc", "praca"}, {"pca", "praca"},
        {"dr", "doutor"}, {"prof", "professor"}, {"profa", "professora"}, {"pres", "presidente"}, {"cel", "coronel"}, {"gen", "general"}, {"sen", "senador"}, {"eng", "engenheiro"}, {"dep", "deputado"},
        {"sta", "santa"}, {"sto", "santo"}, {"sra", "senhora"}, {"n", "nossa"}, {"mal", "marechal"}, {"cap", "capitao"}, {"pe", "padre"}, {"ten", "tenente"}, {"gov", "governador"}, {"maj", "major"}, {"ver", "vereador"}, {"bel", "bacharel"}};
    private static final Map<String, String> ABBR_MAP = new HashMap<>();
    static { for (String[] a : ABBR) ABBR_MAP.put(a[0], a[1]); }
    static String expand(String n) {
        String[] w = n.split(" "); StringBuilder b = new StringBuilder();
        for (int i = 0; i < w.length; i++) { String x = w[i]; String e = ABBR_MAP.get(x); if (e != null && !(x.equals("n") && (i + 1 >= w.length || !w[i + 1].startsWith("s")))) x = e; if (b.length() > 0) b.append(' '); b.append(x); }
        return b.toString();
    }
    private static final Pattern TYPE = Pattern.compile("^(rua|avenida|travessa|estrada|rodovia|alameda|praca|beco|acesso|servidao|largo|via|viela|passagem|caminho|rodovia estadual|rodovia federal) ");
    private static final java.util.Set<String> STOP = new java.util.HashSet<>(java.util.Arrays.asList("de", "da", "do", "dos", "das", "e"));
    /** Nome sem o tipo (rua/avenida...) e sem "de/da/do": "Av. Benjamin Constant" = "Rua Benjamin Constant" se só existir uma. */
    static String loose(String key) {
        String k = TYPE.matcher(key + " ").replaceFirst("").trim(); StringBuilder b = new StringBuilder();
        for (String w : k.split(" ")) if (!w.isEmpty() && !STOP.contains(w)) { if (b.length() > 0) b.append(' '); b.append(w); }
        return b.toString();
    }

    /** Ponto do endereço: {lat, lon, raio em km (quão preciso)}, ou null se não achou. {@code defCity} vale quando o endereço não diz a cidade. */
    public static double[] point(String address, String defCity) {
        if (address == null || CITIES.isEmpty()) return null;
        String[] raw = address.split(",|\\s[-–•]\\s|\\s[-–]|[-–]\\s|\\n");
        List<String> parts = new ArrayList<>();
        for (String p : raw) { String n = expand(norm(p)); if (!n.isEmpty()) parts.add(n); }
        if (parts.isEmpty()) return null;
        City city = null; int cityAt = -1; String bairroHint = null;
        for (int i = parts.size() - 1; i >= 0 && city == null; i--) {
            String p = parts.get(i);
            if (p.matches(".*\\bpasso (de )?estrela$")) continue;
            City c = CITIES.get(p); if (c != null) { city = c; cityAt = i; break; }
            for (City cc : CITIES.values()) { String cn = norm(cc.name); if (p.endsWith(" " + cn) && i > 0 && !TYPE.matcher(p + " ").find()) { city = cc; cityAt = i; bairroHint = p.substring(0, p.length() - cn.length()).trim(); break; } } // "centro estrela"
        }
        List<City> order = new ArrayList<>();
        if (city != null) order.add(city);
        else { City d = defCity == null ? null : CITIES.get(norm(defCity)); if (d != null) order.add(d); for (City c : CITIES.values()) if (c != d) order.add(c); }
        double[] best = null; int found = 0;
        for (City c : order) {
            double[] r = inCity(c, parts, cityAt, bairroHint);
            if (r == null) continue;
            if (city != null || c == order.get(0)) return r; // cidade dita no endereço, ou a cidade de agora
            found++; if (best == null) best = r;
        }
        return found == 1 ? best : null; // rua com o mesmo nome em duas cidades e sem dizer qual: não chuta
    }
    private static double[] inCity(City c, List<String> parts, int cityAt, String bairroHint) {
        double[] street = null; int streetAt = -1;
        for (int i = 0; i < parts.size() && street == null; i++) {
            if (i == cityAt) continue;
            String p = parts.get(i); if (p.matches("\\d+[a-z]?( .*)?") && !TYPE.matcher(p + " ").find()) continue;
            String k = c.streets.containsKey(p) ? p : c.streetLoose.get(loose(p));
            if (k == null && TYPE.matcher(p + " ").find()) { String l = loose(p); if (l.length() >= 4) for (Map.Entry<String, String> e : c.streetLoose.entrySet()) if (e.getKey().startsWith(l + " ") || l.startsWith(e.getKey() + " ")) { k = e.getValue(); break; } }
            if (k != null) { street = c.streets.get(k); streetAt = i; }
        }
        double[] bairro = null;
        if (bairroHint != null) bairro = bairroOf(c, bairroHint);
        for (int i = 0; i < parts.size() && bairro == null; i++) { if (i == cityAt || i == streetAt) continue; bairro = bairroOf(c, parts.get(i)); }
        if (street != null) {
            double cl = 0, co = 0; int n = street.length / 2;
            for (int i = 0; i < street.length; i += 2) { cl += street[i]; co += street[i + 1]; }
            cl /= n; co /= n; double spread = 0;
            for (int i = 0; i < street.length; i += 2) spread = Math.max(spread, Geo.distKm(cl, co, street[i], street[i + 1]));
            if (bairro != null && spread > 0.6) { // rua comprida: o trecho mais perto do bairro
                int bi = 0; double bd = 1e9;
                for (int i = 0; i < street.length; i += 2) { double d = Geo.distKm(bairro[0], bairro[1], street[i], street[i + 1]); if (d < bd) { bd = d; bi = i; } }
                if (bd < 2.5) return new double[]{street[bi], street[bi + 1], Math.min(spread, 0.6)};
            }
            return new double[]{cl, co, Math.max(0.15, spread)};
        }
        if (bairro != null) return new double[]{bairro[0], bairro[1], 0.9};
        for (int i = 0; i < parts.size(); i++) { if (i == cityAt) continue; String p = parts.get(i); if (p.length() < 5) continue; double[] pl = c.places.get(p); if (pl != null) return new double[]{pl[0], pl[1], 0.3}; }
        return null;
    }
    private static double[] bairroOf(City c, String p) {
        if (p == null || p.length() < 3) return null;
        double[] b = c.bairros.get(p); if (b != null) return b;
        String k = c.bairroLoose.get(loose(p)); return k == null ? null : c.bairros.get(k);
    }

    /** 5.148: a cidade onde o endereço foi achado (mesma regra do {@link #point}), ou null. */
    public static String cityOf(String address, String defCity) {
        double[] p = point(address, defCity); if (p == null) return null;
        String best = null; double bd = 1e9; // a cidade dona da rua/bairro achado: a que tem um ponto exatamente ali
        for (City c : CITIES.values()) {
            for (double[] v : c.streets.values()) for (int i = 0; i < v.length; i += 2) { double d = Geo.distKm(p[0], p[1], v[i], v[i + 1]); if (d < bd) { bd = d; best = c.name; } }
            for (double[] v : c.bairros.values()) { double d = Geo.distKm(p[0], p[1], v[0], v[1]); if (d < bd) { bd = d; best = c.name; } }
        }
        return bd < 0.8 ? best : null;
    }
    /** A cidade mais perto do ponto (até 12 km do centro), ou null. */
    public static String cityNear(double lat, double lon) {
        if (Double.isNaN(lat)) return null; String best = null; double bd = 12;
        for (City c : CITIES.values()) { if (Double.isNaN(c.lat)) continue; double d = Geo.distKm(lat, lon, c.lat, c.lon); if (d < bd) { bd = d; best = c.name; } }
        return best;
    }

    private static final Pattern ADDR = Pattern.compile("(?:\\b(?:rua|r\\.|avenida|av\\.|travessa|tv\\.|estrada|estr\\.|rodovia|alameda|pra[cç]a|beco|acesso)\\s)");
    private static final Pattern END = Pattern.compile("\\s(?:aceitar|recusar|negocia|r\\$|\\d+\\s*min|x n[aã]o afeta|dinheiro|pgto|pix|corridas|perfil)|\\(");
    /** Endereços no texto de uma oferta (a 99 vem da imagem, fora de ordem): cada um começa no tipo da rua e vai até o próximo. */
    public static List<String> addresses(String text) {
        List<String> out = new ArrayList<>(); if (text == null) return out;
        String t = text.toLowerCase(Locale.ROOT).replace('\n', ' ').replaceAll("\\s+", " ");
        Matcher m = ADDR.matcher(t); List<Integer> st = new ArrayList<>();
        while (m.find()) st.add(m.start());
        for (int i = 0; i < st.size(); i++) {
            int a = st.get(i), b = i + 1 < st.size() ? st.get(i + 1) : t.length();
            String s = t.substring(a, Math.min(b, a + 110));
            Matcher e = END.matcher(s); if (e.find(4)) s = s.substring(0, e.start());
            s = s.replaceAll("[\\s,•-]+$", "").trim();
            if (s.length() >= 8) out.add(s);
        }
        return out;
    }
}
