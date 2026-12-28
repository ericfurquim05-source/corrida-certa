package br.com.corridacerta;

import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 5.249 (Eric, 28/12 14:43: "tem que botar esse alerta de perigo também no 99... o certo era funcionar no inDrive também"):
 * o mesmo mapa de risco do Uber nas ofertas da 99 e do inDrive. Só lê e avisa (voz, vibração e cartão roxo); nunca toca na tela.
 * Na 99 o bairro vem quase sempre sem a cidade ("Rua X, 100, Restinga (7 min 3 km)"). O inDrive nunca foi lido antes: a tela dele
 * vai para o diagnóstico para conferir com uma oferta de verdade.
 */
public final class AlertaApps {
    private AlertaApps() { }
    static final String INDRIVE = "sinet.startup.inDriver";
    public static final class Oferta { public String texto = "", busca = "", destino = ""; public long cents = -1; public double km = 0; }
    public static final class Aviso { public String frase; public final Set<String> lugares = new LinkedHashSet<>(); public long cents = -1; public double km = 0; public boolean lugar = true;
        public String chave() { return cents + "|" + lugares + (lugar ? "" : frase); } }

    private static final Pattern LEG = Pattern.compile("(?:\\d{1,3}\\s*min\\w*\\s*)?\\(\\s*(?:\\d{1,3}\\s*min\\w*\\.?,?\\s*)?(\\d{1,3}(?:[.,]\\d{1,2})?)\\s*(km|m)\\s*\\)?");
    private static final Pattern MONEY = Pattern.compile("r\\s?[$s]\\s?(\\d{1,4})[,.](\\d{2})(?!\\d|\\s*/\\s*k)");
    private static final Pattern PASS = Pattern.compile("([1-5])[,.](\\d{2})\\D{0,4}(\\d{1,5})\\s*corridas?");
    private static long valor(Matcher m) { return Long.parseLong(m.group(1)) * 100 + Long.parseLong(m.group(2)); }

    /** Pura: separa a tela da 99 em ofertas (cada uma termina no seu botão "Aceitar"). Tela sem botão de aceitar ou sem trecho "(7 min 3 km)" não é oferta. */
    public static List<Oferta> ofertas(List<String> linhas) {
        List<Oferta> out = new ArrayList<>(); if (linhas == null) return out;
        String t = Receipt99.normalized(String.join(" \n ", linhas));
        if (!t.contains("aceitar") || t.contains("finalizar corrida") || t.contains("seus ganhos")) return out;
        String[] partes = t.split("(?<=aceitar)"); List<String> blocos = new ArrayList<>(); StringBuilder b = new StringBuilder();
        for (String p : partes) { b.append(p); if (LEG.matcher(b).find() || blocos.isEmpty()) { blocos.add(b.toString()); b.setLength(0); } }
        if (b.length() > 0 && !blocos.isEmpty()) blocos.set(blocos.size() - 1, blocos.get(blocos.size() - 1) + b); // o que vem depois do último botão (a imagem às vezes lê o endereço por último)
        for (int i = 0; i < blocos.size(); i++) {
            String x = blocos.get(i); Oferta o = new Oferta(); o.texto = x; List<int[]> pos = new ArrayList<>(); Matcher m = LEG.matcher(x);
            while (m.find()) { double k = Double.parseDouble(m.group(1).replace(',', '.')); if (m.group(2).equals("m")) k /= 1000; if (pos.size() < 2) o.km += k; pos.add(new int[]{m.start(), m.end()}); }
            if (pos.isEmpty()) continue;
            Matcher v = MONEY.matcher(x); int ini = pos.get(0)[0]; while (v.find()) if (o.cents < 0 || v.start() < ini) o.cents = valor(v); // o preço fica antes do 1º trecho
            Matcher ac = Pattern.compile("^ (?:por )?\\s*" + MONEY.pattern()).matcher(i + 1 < partes.length && blocos.size() == partes.length - 1 ? partes[i + 1] : ""); if (ac.find()) o.cents = valor(ac);
            if (pos.size() == 2) { String meio = x.substring(pos.get(0)[1], pos.get(1)[0]), fim = x.substring(pos.get(1)[1]);
                if (meio.replaceAll("[^a-z]", "").length() >= 6 && fim.replaceAll("[^a-z]", "").replace("aceitar", "").length() >= 4) { o.busca = meio; o.destino = fim; } } // os dois endereços no lugar certo
            out.add(o);
        }
        return out;
    }
    /** Pura: o endereço do jeito que o mapa de risco espera (bairro entre vírgulas; "(Bairro)" e quebra de linha viram vírgula). */
    public static String endereco(String t, boolean quebra) {
        String x = LEG.matcher(Receipt99.normalized(t == null ? "" : t)).replaceAll(" , ").replaceAll("\\baceitar\\b|\\besperando passageiro\\b|\\bbairro\\b", " , ").replaceAll("[()\\[\\]|•·]", " , ");
        return (quebra ? x.replace("\n", " , ") : x.replace("\n", " ")).replaceAll("r\\s?[$s]\\s?\\d", " , 0");
    }
    private static final int NADA = 0; // sem a checagem de passageiro do Uber
    private static Set<String> perigos(String t, boolean quebra, List<RiscoMetro.Item> mapa, boolean metro, int hora) {
        RiscoMetro.Alerta a = RiscoMetro.alerta(endereco(t, quebra), mapa, metro, hora, false, NADA); return a != null && a.forte && a.lugar ? a.nomes : new LinkedHashSet<>();
    }
    /** "Formosa", não "Formosa e Alvorada": o bairro ganha da cidade inteira. */
    private static String nomes(Set<String> s) { StringBuilder b = new StringBuilder(); List<String> cid = java.util.Arrays.asList(RiscoMetro.CIDADES); boolean tem = false; for (String n : s) if (!cid.contains(Receipt99.normalized(n))) tem = true;
        for (String n : s) { if (tem && cid.contains(Receipt99.normalized(n))) continue; boolean maior = false; for (String o : s) if (!o.equals(n) && o.startsWith(n + " ")) maior = true; if (maior) continue; if (b.length() > 0) b.append(" e "); b.append(n); } return b.toString(); }
    /** Pura: passageiro da 99 ("4,92 • 125 corridas"): nota abaixo do mínimo ou menos de 50 corridas, ou null. */
    public static String passageiro99(String t, int min) {
        Matcher m = PASS.matcher(Receipt99.normalized(t == null ? "" : t)); if (!m.find()) return null; int n = Integer.parseInt(m.group(1)) * 100 + Integer.parseInt(m.group(2)), v = Integer.parseInt(m.group(3));
        return v < RiscoMetro.VIAGENS_MIN ? "passageiro com " + v + (v == 1 ? " corrida" : " corridas") : n < min ? "passageiro com nota " + n / 100 + "," + String.format(Locale.ROOT, "%02d", n % 100) : null;
    }
    /** Pura: o que avisar numa oferta da 99, ou null. */
    public static Aviso avalia(Oferta o, List<RiscoMetro.Item> mapa, boolean metro, int hora, boolean checaPassageiro) {
        if (!metro) return null; Aviso a = new Aviso(); a.cents = o.cents; a.km = o.km;
        Set<String> todos = perigos(o.texto, false, mapa, true, hora), d = o.destino.isEmpty() ? new LinkedHashSet<>() : perigos(o.destino, false, mapa, true, hora), b = o.busca.isEmpty() ? new LinkedHashSet<>() : perigos(o.busca, false, mapa, true, hora);
        a.lugares.addAll(d); a.lugares.addAll(b); boolean certo = a.lugares.containsAll(todos); a.lugares.addAll(todos);
        String p = checaPassageiro ? passageiro99(o.texto, RiscoMetro.NOTA_MIN) : null;
        if (a.lugares.isEmpty()) { if (p == null || !(o.km > 0) || o.cents < o.km * 170) return null; a.lugar = false; a.frase = p; return a; } // só o passageiro: fala nas que pagam alguma coisa
        if (certo) a.frase = (d.isEmpty() ? "" : "destino " + nomes(d)) + (d.isEmpty() || b.isEmpty() ? "" : " e ") + (b.isEmpty() ? "" : "busca " + nomes(b)); else a.frase = nomes(a.lugares);
        if (p != null) a.frase += " e " + p; return a;
    }
    /** Pura: a frase falada (com mais de uma oferta na tela, diz de qual é). */
    public static String voz(String app, List<Aviso> as, int naTela) {
        StringBuilder b = new StringBuilder("Alerta " + app + ": "); int n = 0;
        for (Aviso a : as) { if (n++ > 0) b.append(". E "); if (naTela > 1 && a.cents > 0) b.append("a de ").append(Voz.reais(a.cents)).append(", "); b.append(a.frase); if (n == 3) break; }
        return b.toString();
    }
    /** Pura: oferta aberta no inDrive (print do Eric, 28/12 14:46: "Pedido de viagem", "R$ 1,4/km ~5,0 km", "R$ 8", A "Rua Carumbé 337 (Bom Jesus)", B "R. Dois, 454 (Jardim Carvalho, Porto Alegre - RS)",
     *  "Aceitar por R$ 8"). Na lista o endereço não aparece: só avalia com a oferta aberta. null = nada a avisar. */
    public static Aviso indrive(List<String> linhas, List<RiscoMetro.Item> mapa, boolean metro, int hora, boolean imagem, boolean checaPassageiro) {
        String t = Receipt99.normalized(String.join(" \n ", linhas)); if (!metro || !t.contains("aceitar") || !MONEY_SOLTO.matcher(t).find() || ANDANDO.matcher(t).find()) return null;
        Aviso a = new Aviso(); Matcher m = Pattern.compile("aceitar por\\s*r\\s?[$s]\\s?(\\d{1,4})(?:[,.](\\d{2}))?(?!\\d)").matcher(t); if (m.find()) a.cents = Long.parseLong(m.group(1)) * 100 + (m.group(2) == null ? 0 : Long.parseLong(m.group(2)));
        m = Pattern.compile("r\\s?[$s]\\s?(\\d{1,2}(?:[,.]\\d{1,2})?)\\s*/\\s*km").matcher(t); if (m.find() && a.cents > 0) { double r = Double.parseDouble(m.group(1).replace(',', '.')); if (r > 0) a.km = a.cents / 100.0 / r; } // o R$/km do inDrive já conta a busca
        Set<String> todos = perigos(t, !imagem, mapa, true, hora); a.lugares.addAll(todos);
        List<String> par = new ArrayList<>(); m = Pattern.compile("[^()]{4,80}\\([^()]{3,70}\\)").matcher(t); while (m.find()) if (m.group().replaceAll(".*\\(", "").replaceAll("[^a-z]", "").length() >= 4) par.add(m.group()); // "rua x 337 (bairro)"
        Set<String> b = new LinkedHashSet<>(), d = new LinkedHashSet<>(); if (par.size() >= 2) { b = perigos(par.get(0), false, mapa, true, hora); d = perigos(par.get(par.size() - 1), false, mapa, true, hora); } // com parada no meio: 1º é a busca, último é o destino
        Set<String> dois = new LinkedHashSet<>(b); dois.addAll(d); a.lugares.addAll(dois); boolean certo = !dois.isEmpty() && dois.containsAll(todos);
        a.frase = certo ? (d.isEmpty() ? "" : "destino " + nomes(d)) + (d.isEmpty() || b.isEmpty() ? "" : " e ") + (b.isEmpty() ? "" : "busca " + nomes(b)) : nomes(a.lugares);
        if (t.contains("tenha cuidado ness")) { if (a.lugares.isEmpty()) { a.lugares.add("aviso do inDrive"); a.frase = "o próprio inDrive pede cuidado nesse percurso"; } }
        String p = null; if (checaPassageiro) { m = Pattern.compile("(?<!\\d)([1-5])[,.](\\d{2})\\s*\\(\\s*(\\d{1,5})\\s*\\)").matcher(t); if (m.find()) { int n = Integer.parseInt(m.group(1)) * 100 + Integer.parseInt(m.group(2)), v = Integer.parseInt(m.group(3));
            p = v < RiscoMetro.VIAGENS_MIN ? "passageiro com " + v + (v == 1 ? " corrida" : " corridas") : n < RiscoMetro.NOTA_MIN ? "passageiro com nota " + n / 100 + "," + String.format(Locale.ROOT, "%02d", n % 100) : null; } }
        if (a.lugares.isEmpty()) { if (p == null || !(a.km > 0) || a.cents < a.km * 170) return null; a.lugar = false; a.frase = p; return a; }
        if (p != null) a.frase += " e " + p; return a;
    }
    private static final Pattern MONEY_SOLTO = Pattern.compile("r\\s?[$s]\\s?\\d|\\d\\s?(?:r[$]|brl)"), ANDANDO = Pattern.compile("cheguei|estou no local|iniciar (?:a )?(?:viagem|corrida)|(?:finalizar|concluir|terminar) (?:a )?(?:viagem|corrida)");

    // ---------- no aparelho ----------
    private static android.os.Handler h; private static android.os.Handler main() { if (h == null) h = new android.os.Handler(android.os.Looper.getMainLooper()); return h; }
    /** Sem GPS novo vale a última posição: na dúvida alerta. */
    private static boolean metro(CopilotService s, String t) { return Store.prefs(s).getBoolean(RiscoMetro.PREF_ON, true) && RiscoMetro.emMetro(t, !Double.isNaN(Geo.lat), Geo.lat, Geo.lon); }
    private static int hora(long now) { Calendar k = Calendar.getInstance(); k.setTimeInMillis(now); return k.get(Calendar.HOUR_OF_DAY); }
    private static final Map<String, Long> ditos = new java.util.HashMap<>(); private static String ultima = ""; private static Set<String> ultimosLugares = new LinkedHashSet<>(); private static long ultimaAt; private static boolean repetiu = true;
    private static final Map<String, Long> vetados = new java.util.HashMap<>();
    /** Pura: fala de novo? Cada aviso uma vez a cada "espera" ms. */
    public static boolean novo(Map<String, Long> ditos, String chave, long now, long espera) { Long t = ditos.get(chave); if (t != null && now - t < espera && now >= t) return false; if (ditos.size() > 200) ditos.clear(); ditos.put(chave, now); return true; }

    /** Toda leitura da tela da 99 (texto ou imagem) passa por aqui. */
    static synchronized void tela99(CopilotService s, List<String> linhas, long now) {
        try {
            List<Oferta> os = ofertas(linhas); if (os.isEmpty()) return; String tudo = String.join(" ", linhas); if (!metro(s, tudo)) return;
            List<RiscoMetro.Item> mapa = RiscoMetro.parse(RiscoMetro.lista(s)); boolean pas = Store.prefs(s).getBoolean(RiscoMetro.PREF_PASSAGEIRO, true);
            List<Aviso> novos = new ArrayList<>(); boolean mesma = false;
            for (Oferta o : os) { Aviso a = avalia(o, mapa, true, hora(now), pas); if (a == null) continue;
                if (a.lugar && ultimosLugares.equals(a.lugares)) mesma = true;
                if (a.lugar && now - ultimaAt < 15_000L && ultimosLugares.containsAll(a.lugares)) continue; // a mesma oferta lida de outro jeito (texto e imagem)
                if (novo(ditos, a.chave(), now, 180_000L)) novos.add(a); }
            if (!novos.isEmpty()) avisa(s, "no 99", "99", novos, os.size(), now);
            else if (mesma && !repetiu && now - ultimaAt >= 4000 && now - ultimaAt <= 15_000) { repetiu = true; if (!calado(s, now)) { Trail.log(s.getFilesDir(), "99", "2º alerta de perigo: a oferta continua na tela"); UberReader.buzz(s); Voz.perigo(s, ultima); } }
        } catch (Throwable t) { try { Trail.log(s.getFilesDir(), "99", "alerta de perigo: erro " + t); } catch (Throwable ignored) { } }
    }
    /** Com passageiro do Uber ou do Rota no carro não fala (mostra só o cartão). */
    private static boolean calado(CopilotService s, long now) { try { return Uber.inRide(now) || Busy.inRota(s, now); } catch (Throwable t) { return false; } }
    private static void avisa(CopilotService s, String onde, String app, List<Aviso> as, int naTela, long now) {
        String f = voz(onde, as, naTela); boolean lugar = false; Set<String> ls = new LinkedHashSet<>(); for (Aviso a : as) if (a.lugar) { lugar = true; ls.addAll(a.lugares); }
        boolean mudo = calado(s, now); Trail.log(s.getFilesDir(), app, (mudo ? "cartão (em corrida, sem voz): " : "voz: ") + f);
        if (lugar) { ultima = f; ultimosLugares = ls; ultimaAt = now; repetiu = false; }
        if (!mudo) { UberReader.buzz(s); if (lugar) Voz.perigo(s, f); else Voz.say(s, f, true); }
        StringBuilder c = new StringBuilder(); for (Aviso a : as) { if (c.length() > 0) c.append('\n'); c.append(a.lugar ? "⚠ PERIGO: " : "⚠ ").append(a.frase.toUpperCase(new Locale("pt", "BR"))); if (a.cents > 0) c.append('\n').append(app).append(" • ").append(Cartao.line(a.cents, a.km)); }
        final String txt = c.toString(); final boolean roxo = lugar; main().postDelayed(() -> cartao(s, txt, roxo), 200); // por cima dos outros cartões
    }
    /** O automático da 99 nunca aceita nem negocia corrida que passa por lugar perigoso (e lembra por 3 min, se a próxima leitura perder o bairro). */
    static synchronized String veta(CopilotService s, String texto, String chave, long now) {
        try {
            Long v = vetados.get(chave); if (v != null && now - v < 180_000L) return "lugar perigoso"; if (texto == null || !metro(s, texto)) return null;
            Set<String> p = perigos(texto, false, RiscoMetro.parse(RiscoMetro.lista(s)), true, hora(now)); if (p.isEmpty()) return null;
            if (vetados.size() > 100) vetados.clear(); vetados.put(chave, now); return "lugar perigoso: " + nomes(p);
        } catch (Throwable t) { return null; }
    }
    private static android.view.WindowManager wm; private static android.widget.TextView view; private static int gen;
    private static void cartao(CopilotService s, String txt, boolean roxo) {
        try {
            some(); float d = s.getResources().getDisplayMetrics().density; wm = (android.view.WindowManager) s.getSystemService(android.content.Context.WINDOW_SERVICE);
            android.widget.TextView t = new android.widget.TextView(s); t.setText(txt); t.setTextColor(0xFFFFFFFF); t.setTextSize(20); t.setTypeface(null, android.graphics.Typeface.BOLD); int p = Math.round(14 * d); t.setPadding(p, p, p, p);
            android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable(); bg.setColor(roxo ? 0xF07B1FA2 : 0xF0B7791F); bg.setCornerRadius(18 * d); t.setBackground(bg);
            android.view.WindowManager.LayoutParams lp = new android.view.WindowManager.LayoutParams(s.getResources().getDisplayMetrics().widthPixels - Math.round(24 * d), -2, android.view.WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                    android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE, android.graphics.PixelFormat.TRANSLUCENT);
            lp.gravity = android.view.Gravity.TOP | android.view.Gravity.CENTER_HORIZONTAL; lp.y = Math.round(40 * d); wm.addView(t, lp); view = t;
            final int g = ++gen; main().postDelayed(() -> { if (g == gen) some(); }, 12_000L);
        } catch (Throwable t) { try { Trail.log(s.getFilesDir(), "99", "cartão de perigo não abriu: " + t); } catch (Throwable ignored) { } }
    }
    private static void some() { gen++; if (view != null && wm != null) try { wm.removeView(view); } catch (Throwable ignored) { } view = null; }

    // ---------- inDrive ----------
    private static long lidoAt, fotoAt, amostraAt; private static boolean marcada; private static volatile boolean fotoBusy; private static Object recognizer; private static final java.util.concurrent.ExecutorService worker = java.util.concurrent.Executors.newSingleThreadExecutor();
    static boolean eIndrive(CharSequence p) { return p != null && p.toString().startsWith(INDRIVE); }
    static void event(final CopilotService s, AccessibilityEvent e) {
        try { if (!eIndrive(e.getPackageName()) || e.getEventType() == AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED) return;
            if (marcada) return; long falta = Math.max(150, 900 - (System.currentTimeMillis() - lidoAt)); marcada = true;
            main().postDelayed(() -> { marcada = false; leIndrive(s); }, falta); } catch (Throwable ignored) { }
    }
    private static void leIndrive(CopilotService s) {
        lidoAt = System.currentTimeMillis(); List<String> l = new ArrayList<>(); boolean achou = false;
        try { List<AccessibilityWindowInfo> ws = s.getWindows(); if (ws != null) for (AccessibilityWindowInfo w : ws) { AccessibilityNodeInfo r = w.getRoot(); if (r == null) continue; if (eIndrive(r.getPackageName())) { achou = true; junta(r, l, 0); } r.recycle(); } } catch (Throwable ignored) { }
        if (!achou || !metro(s, String.join(" ", l))) return;
        if (String.join("", l).replaceAll("[^A-Za-z0-9]", "").length() >= 60) telaIndrive(s, l, lidoAt, false); else foto(s);
    }
    private static void junta(AccessibilityNodeInfo n, List<String> out, int prof) {
        if (n == null || prof > 35 || out.size() > 300) return;
        if (n.isVisibleToUser()) { CharSequence t = n.getText(), c = n.getContentDescription(); if (t != null && t.length() > 0) out.add(t.toString()); else if (c != null && c.length() > 0) out.add(c.toString()); }
        for (int i = 0; i < n.getChildCount(); i++) { AccessibilityNodeInfo f = n.getChild(i); if (f != null) { junta(f, out, prof + 1); f.recycle(); } }
    }
    static synchronized void telaIndrive(CopilotService s, List<String> l, long now, boolean imagem) {
        try {
            String t = Receipt99.normalized(String.join(" | ", l)).replaceAll("sinet\\.\\S+", "").replaceAll("[\\s|]*\\|[\\s|]*", " | ").replaceAll("\\s+", " ");
            if (now - amostraAt > 60_000L && MONEY_SOLTO.matcher(t).find()) { amostraAt = now; Trail.log(s.getFilesDir(), "indrive", "TEXTO LIDO" + (imagem ? " (imagem)" : "") + ": " + t.substring(0, Math.min(700, t.length()))); }
            Aviso a = indrive(l, RiscoMetro.parse(RiscoMetro.lista(s)), metro(s, t), hora(now), imagem, Store.prefs(s).getBoolean(RiscoMetro.PREF_PASSAGEIRO, true)); if (a == null) return;
            if (!novo(ditos, "indrive|" + a.chave(), now, 60_000L)) { if (a.lugar && ultimosLugares.equals(a.lugares) && !repetiu && now - ultimaAt >= 4000 && now - ultimaAt <= 15_000) { repetiu = true; if (!calado(s, now)) { UberReader.buzz(s); Voz.perigo(s, ultima); } } return; }
            List<Aviso> as = new ArrayList<>(); as.add(a); avisa(s, "no inDrive", "inDrive", as, 1, now); if (a.lugar) main().postDelayed(() -> { try { leIndrive(s); } catch (Throwable ignored) { } }, 4600); // tela parada não avisa: olha de novo e repete se a oferta continua aberta
        } catch (Throwable x) { try { Trail.log(s.getFilesDir(), "indrive", "alerta de perigo: erro " + x); } catch (Throwable ignored) { } }
    }
    /** O inDrive não entregou o texto: lê pela imagem, no máximo a cada 2 s. */
    private static void foto(final CopilotService s) {
        final long now = System.currentTimeMillis(); if (android.os.Build.VERSION.SDK_INT < 30 || fotoBusy && now - fotoAt < 8000 || now - fotoAt < 2000 || !ShotGate.take(android.os.SystemClock.uptimeMillis())) return; fotoAt = now; fotoBusy = true;
        try { s.takeScreenshot(0, worker, new android.accessibilityservice.AccessibilityService.TakeScreenshotCallback() {
            public void onFailure(int e) { fotoBusy = false; }
            public void onSuccess(android.accessibilityservice.AccessibilityService.ScreenshotResult r) {
                try { android.graphics.Bitmap b = null; try { android.graphics.Bitmap hw = android.graphics.Bitmap.wrapHardwareBuffer(r.getHardwareBuffer(), r.getColorSpace()); if (hw != null) { b = hw.copy(android.graphics.Bitmap.Config.ARGB_8888, false); hw.recycle(); } } finally { r.getHardwareBuffer().close(); }
                    if (b == null) { fotoBusy = false; return; }
                    if (recognizer == null) { Class<?> o = Class.forName("com.google.mlkit.vision.text.latin.TextRecognizerOptions"); recognizer = Class.forName("com.google.mlkit.vision.text.TextRecognition").getMethod("getClient", Class.forName("com.google.mlkit.vision.text.TextRecognizerOptionsInterface")).invoke(null, o.getField("DEFAULT_OPTIONS").get(null)); }
                    final android.graphics.Bitmap img = b; ((com.google.mlkit.vision.text.TextRecognizer) recognizer).process(com.google.mlkit.vision.common.InputImage.fromBitmap(img, 0)).addOnSuccessListener(worker, f -> {
                        try { List<String> l = new ArrayList<>(); List<android.graphics.Rect> bx = new ArrayList<>(); for (com.google.mlkit.vision.text.Text.TextBlock k : f.getTextBlocks()) for (com.google.mlkit.vision.text.Text.Line x : k.getLines()) if (!Shot99.own(x.getText())) { l.add(x.getText()); bx.add(x.getBoundingBox()); }
                            if (!UberReader.porCima(s, l, bx)) /* 5.250: era o cartão do Uber por cima do inDrive */ telaIndrive(s, l, System.currentTimeMillis(), true); } finally { img.recycle(); fotoBusy = false; }
                    }).addOnFailureListener(worker, x -> { img.recycle(); fotoBusy = false; });
                } catch (Throwable t) { fotoBusy = false; } } });
        } catch (Throwable t) { fotoBusy = false; }
    }
    /** Botão "Testar os alertas": uma oferta da 99 de mentira pelo caminho de verdade. */
    public static final String[] TESTE = { "Negocia", "R$ 12,00", "4,96 • 320 corridas", "(4 min 1,2 km)", "Avenida Ipiranga, 1200, Azenha, Porto Alegre", "(12 min 5,1 km)", "Rua Sepé Tiaraju, 90, Rubem Berta, Porto Alegre", "Aceitar por R$12,00" };
    static void testar(CopilotService s) { try { synchronized (AlertaApps.class) { ditos.clear(); ultimaAt = 0; } tela99(s, java.util.Arrays.asList(TESTE), System.currentTimeMillis()); } catch (Throwable ignored) { } }
}
