package br.com.corridacerta;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.*;

/**
 * 5.258 (Eric, 28/12 21:32: "ele tem que reconhecer o bairro, simples assim"): quando a rua não está no mapa da prefeitura (cortada, letra trocada pela imagem, cidade vizinha sem o nome escrito),
 * pergunta ao mapa do Android (o mesmo que já diz a rua do GPS) e classifica o bairro que ele devolver. Só vale se o nome da rua devolvida for parecido com o que foi lido;
 * com a mesma rua em mais de um lugar, vale o pior.
 */
public final class Achador {
    private Achador() { }
    /** Um lugar devolvido pelo mapa. */
    public static final class Lugar { public final String rua, bairro, cidade; public Lugar(String r, String b, String c) { rua = r == null ? "" : r; bairro = b == null ? "" : b; cidade = c == null ? "" : c; } }
    static final long ESPERA_MS = 900, DE_NOVO_MS = 60_000L, FALA_MS = 12_000L;
    static volatile Context app;
    private static final Map<String, LocalPoa.Local> CACHE = new LinkedHashMap<String, LocalPoa.Local>() { @Override protected boolean removeEldestEntry(Map.Entry<String, LocalPoa.Local> e) { return size() > 200; } };
    private static final Map<String, Long> FALHOU = new HashMap<>(); private static final Map<String, Future<LocalPoa.Local>> INDO = new HashMap<>(); private static final Map<String, Long> DESDE = new HashMap<>();
    private static final ExecutorService IO = new ThreadPoolExecutor(0, 2, 20, TimeUnit.SECONDS, new LinkedBlockingQueue<Runnable>(6), new ThreadPoolExecutor.DiscardOldestPolicy()) {{ setCorePoolSize(2); allowCoreThreadTimeOut(true); }};
    public static volatile int pedidos, achados;

    /** Pura: o que perguntar ao mapa: da rua em diante, sem preço, km e botões; "" se não tem rua ou o nome é curto demais. */
    public static String pergunta(String endereco) {
        String h = LocalPoa.limpo(endereco); List<String> r = LocalPoa.ruasDe(h); if (r.isEmpty()) return ""; String x = r.get(r.size() - 1).replaceAll("[ ,]+$", "").replaceAll("\\s+", " ").trim();
        String[] p = x.split(","); return p[0].replaceAll("[^a-z]", "").length() < 8 || x.length() > 140 ? "" : x;
    }
    /** Pura: o bairro do endereço, pelos lugares que o mapa devolveu, ou null se nenhum bate com a rua lida. */
    public static LocalPoa.Local escolhe(String pergunta, List<Lugar> ls) {
        LocalPoa.Local best = null; String[] p = pergunta.split(","); String lida = LocalPoa.semTipo(p[0]); if (lida.isEmpty()) return null; Matcher q = Pattern.compile("[ ,](\\d{1,5})(?=\\s*(?:,|$))").matcher(pergunta); String num = q.find() ? q.group(1) : "";
        String fim = p.length < 2 ? "" : p[p.length - 1].replaceAll("[^a-z ]", "").trim(); List<Lugar> bons = new ArrayList<>(), doBairro = new ArrayList<>();
        for (Lugar l : ls) { if (!LocalPoa.mesmaRua(lida, LocalPoa.semTipo(l.rua))) continue; bons.add(l); if (fim.length() >= 5 && LocalPoa.parecido(fim, l.bairro)) doBairro.add(l); }
        for (Lugar l : doBairro.isEmpty() ? bons : doBairro) { if (l.cidade.isEmpty()) continue; LocalPoa.Local x = LocalPoa.calcula(l.rua + (num.isEmpty() ? "" : ", " + num) + (l.bairro.isEmpty() ? "" : " - " + l.bairro) + ", " + l.cidade + " - RS", null); if (x.nivel == LocalPoa.NAO_SEI) continue; LocalPoa.marca(x, pergunta); if (best == null || x.nivel > best.nivel) best = x; }
        return best;
    }
    /** O bairro achado, ou null (ainda procurando, ou não achou). Fora da linha principal espera um pouco pela resposta. */
    static LocalPoa.Local ver(String endereco) { return ver(endereco, true); }
    /** espera = false: só deixa a pergunta andando (5.295: os dois endereços ao mesmo tempo, não um depois do outro). */
    static LocalPoa.Local ver(String endereco, boolean espera) {
        final Context c = app; if (c == null) return null; final String k; try { k = pergunta(endereco); } catch (Throwable t) { return null; } if (k.isEmpty()) return null;
        Future<LocalPoa.Local> f; long now = System.currentTimeMillis();
        synchronized (CACHE) {
            LocalPoa.Local l = CACHE.get(k); if (l != null) return l; Long e = FALHOU.get(k); if (e != null && now - e < DE_NOVO_MS) return null;
            f = INDO.get(k); Long d0 = DESDE.get(k); if (f == null || d0 == null || now - d0 > 8000) { DESDE.put(k, now); if (DESDE.size() > 100) DESDE.clear(); if (INDO.size() > 20) INDO.clear(); if (tardou.size() > 100) tardou.clear(); FutureTask<LocalPoa.Local> t = new FutureTask<>(() -> busca(c, k, now)); INDO.put(k, t); pedidos++; f = t; IO.execute(t); }
        }
        if (!espera || android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) return null; // nunca segura a tela
        if (tardou.containsKey(k) && !f.isDone()) return null; // já esperou uma vez
        try { return f.get(ESPERA_MS, TimeUnit.MILLISECONDS); } catch (Throwable t) { tardou.put(k, now); return null; }
    }
    private static final Map<String, Long> tardou = new ConcurrentHashMap<>();
    private static LocalPoa.Local busca(Context c, String k, long desde) {
        LocalPoa.Local r = null; String erro = "";
        try { if (Geocoder.isPresent()) { boolean gps = !Double.isNaN(Geo.lat); double la = gps ? Geo.lat : -30.03, lo = gps ? Geo.lon : -51.18, d = 0.4; List<Lugar> ls = new ArrayList<>();
                List<Address> a = new Geocoder(c, new Locale("pt", "BR")).getFromLocationName(k + ", RS, Brasil", 5, la - d, lo - d, la + d, lo + d);
                if (a != null) for (Address x : a) ls.add(new Lugar(x.getThoroughfare(), x.getSubLocality(), x.getLocality() != null ? x.getLocality() : x.getSubAdminArea())); r = escolhe(k, ls); if (r == null) erro = ls.isEmpty() ? "nada" : ls.size() + " sem bater: " + ls.get(0).rua + "/" + ls.get(0).bairro + "/" + ls.get(0).cidade; } else erro = "sem serviço de mapa"; } catch (Throwable t) { erro = String.valueOf(t.getMessage()); }
        long now = System.currentTimeMillis(); synchronized (CACHE) { if (r != null) CACHE.put(k, r); else { if (FALHOU.size() > 200) FALHOU.clear(); FALHOU.put(k, now); } INDO.remove(k); }
        if (r != null) achados++; Trail.log(c.getFilesDir(), "mapa", "procurei \"" + k + "\": " + (r == null ? "não achei (" + erro + ")" : r.nome + ", " + r.cidade) + " em " + (now - desde) + " ms");
        if (r != null && tardou.containsKey(k) && now - desde < FALA_MS) AlertaApps.achei(r, now); return r;
    }
}
