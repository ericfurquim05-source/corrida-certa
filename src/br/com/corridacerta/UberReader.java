package br.com.corridacerta;

import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

/** 5.54: primeiro passo da Uber: só LÊ as ofertas do Uber Driver (nada de tocar na tela), mostra o R$/km rodado no histórico
 *  e guarda amostras do texto da tela no diagnóstico, para montar o cartão e as regras com dados reais. */
public final class UberReader {
    private UberReader() { }
    static boolean isUber(CharSequence p) { return p != null && p.toString().startsWith("com.ubercab.driver"); }
    private static long lastAt; private static String lastKey = "", lastJoined = "";
    private static final ArrayList<String> samples = new ArrayList<>(), offers = new ArrayList<>(), ocrSamples = new ArrayList<>(); // 5.195: leituras da imagem à parte (as da acessibilidade empurravam elas pra fora)
    private static final Pattern PRICE = Pattern.compile("(?<![+\\d])R\\$\\s*(\\d{1,4}(?:\\.\\d{3})*,\\d{2})(?!\\s*/\\s*km)");
    private static final Pattern EST = Pattern.compile("(?i)est\\.?\\s*de\\s*R\\$\\s*(\\d+,\\d{2})\\s*/\\s*km");
    /** 5.197 (Eric, 13/12 08:14: "1 h 9 min (88.3 km)" lido "lhe9 min (88.3 km)" virou 9 min e 8,8 km, e a de R$108,65 a R$1/km saiu como R$3,72/km):
     *  a hora antes dos minutos ("1 h", "1h e", "lh", "Ih") entra na conta. Grupos: 1 = horas (pode faltar), 2 = minutos, 3 = km, 4 = unidade. */
    private static final Pattern LEG = Pattern.compile("(?:(?<![0-9A-Za-z])([0-9lI|]{1,2})\\s*h\\s*(?:e\\s*)?)?(\\d{1,3})\\s*min(?:uto)?s?\\s*[•·.()]?\\s*\\(?(\\d+(?:[.,]\\d+)?)\\s*(km|m)\\b", Pattern.CASE_INSENSITIVE);

    /** Função pura (testada): {preço, busca km, viagem km} ou null. */
    private static volatile long acceptedAt;
    /** 5.164: linhas do nosso próprio aviso ("UBER • RUIM ✗ / R$27,01 • 27,0 km rodados • R$1,00/km / sua regra...") que a leitura da tela pegava. */
    static final Pattern OURS = Pattern.compile("(?i)(rodados|sua regra|uber\\s*[•·]|perigoso ✗|no limite)");
    public static double[] parse(List<String> labels) { return parse(labels, -1); }
    /** 5.187: R$/km rodado acima disso no Uber de Lajeado é leitura errada (o normal é ~R$1, com dinâmica forte ~R$3–4). */
    public static final double MAX_RATE = 6.0, MAX_SHORT = 25.0;
    /** 5.188: suspeito só valor alto E por km alto (R$143,30 em 12,4 km). Corrida curta de verdade passa (R$14,07 em 2,3 km = R$6,12/km, 10/12 19:42). Pura. */
    public static boolean suspicious(double price, double km) { return km > 0 && price > MAX_SHORT && price / km > MAX_RATE; }
    private static volatile String lastOnce = "";
    private static volatile long lastOnceAt;
    static void logOnce(CopilotService s, String m) { long t = System.currentTimeMillis(); if (m.equals(lastOnce) && t - lastOnceAt < 60_000L) { lastOnceAt = t; return; } lastOnce = m; lastOnceAt = t; /* 5.248: a mesma falha, minutos depois, é outra oferta */ try { Trail.log(s.getFilesDir(), "uber", m); } catch (Throwable ignored) { } }
    private static final Pattern MONEY_OCR = Pattern.compile("(R\\$\\s*)([0-9lIiO|o]{1,4}(?:\\.[0-9lIiO|o]{3})*,[0-9lIiO|o]{2})");
    /** Pura (testada): troca l, I, i, | por 1 e O, o por 0 dentro do valor em R$ lido da imagem ("R$ 13,0l" → "R$ 13,01"). */
    /** 5.191 (Gentilly faz igual): "2,l km" / "I2 min (3,| km)": l, I e | grudados num número antes de km/min viram 1. */
    private static final Pattern KM_OCR = Pattern.compile("(?<![A-Za-z])([0-9lI|]*[0-9][0-9lI|]*(?:[.,][0-9lI|]+)?|[lI|][.,][0-9lI|]+)(?=\\s*(?:km|m|min)\\b)");
    static int hours(String h) { if (h == null) return 0; try { return Integer.parseInt(h.replaceAll("[lI|]", "1")); } catch (Exception e) { return 0; } }
    public static String fixKm(String l) {
        if (l == null) return null; Matcher m = KM_OCR.matcher(l); StringBuffer sb = new StringBuffer();
        while (m.find()) m.appendReplacement(sb, Matcher.quoteReplacement(m.group(1).replaceAll("[lI|]", "1"))); m.appendTail(sb); return sb.toString();
    }
    public static List<String> fixMoney(List<String> read) {
        List<String> out = new ArrayList<>(read.size());
        for (String l : read) {
            if (l == null || !l.contains("R$")) { out.add(l); continue; }
            Matcher m = MONEY_OCR.matcher(l); StringBuffer sb = new StringBuffer();
            while (m.find()) m.appendReplacement(sb, Matcher.quoteReplacement(m.group(1) + m.group(2).replaceAll("[lIi|]", "1").replaceAll("[Oo]", "0")));
            m.appendTail(sb); out.add(sb.toString());
        }
        for (int i = 0; i < out.size(); i++) { String l = out.get(i); if (l != null) out.set(i, fixKm(l)); } // 5.191
        return out;
    }
    /** priceAt: índice da linha do preço já escolhida pela posição (cartão), ou -1 para a primeira. */
    public static double[] parse(List<String> labels0, int priceAt) {
        List<String> labels = new ArrayList<>(); String chosen = priceAt >= 0 && priceAt < labels0.size() ? labels0.get(priceAt) : null;
        for (String l : labels0) if (l != null && !OURS.matcher(l).find()) labels.add(l);
        String all = String.join("\n", labels);
        double price = -1;
        if (chosen != null) { Matcher m = PRICE.matcher(chosen); if (m.find()) price = Double.parseDouble(m.group(1).replace(".", "").replace(',', '.')); }
        if (price <= 0) for (String l : labels) { if (l.contains("/km") || l.trim().startsWith("+")) continue; Matcher m = PRICE.matcher(l); if (m.find()) { price = Double.parseDouble(m.group(1).replace(".", "").replace(',', '.')); break; } }
        if (price <= 0) return null;
        Matcher g = LEG.matcher(String.join(" ", labels).replaceAll("\\s+", " ")); double[] km = new double[2]; int n = 0;
        boolean longa = all.toLowerCase(Locale.ROOT).contains("viagem longa"); // 5.197: a Uber avisa "Viagem longa (mais de 45 min)"
        while (g.find() && n < 2) { double v = Double.parseDouble(g.group(3).replace(',', '.')); v = "m".equalsIgnoreCase(g.group(4)) ? v / 1000 : v;
            double mins = Double.parseDouble(g.group(2)) + hours(g.group(1)) * 60;
            if (!longa && v > mins * 1.6 + 1 && v >= 10) v = v / 10; // 5.164: "7.8 km" lido "78 km" (78 km em 13 min não existe)
            km[n++] = v; }
        if (n < 2) return null;
        // 5.60: a leitura por imagem às vezes perde a vírgula ("7.8 km" vira "78 km"). A própria Uber mostra "Est. de R$x/km" sobre o total
        // (busca + viagem): confere com ele e, se não bater, tenta dividir por 10 a perna que perdeu a vírgula.
        Matcher e = EST.matcher(all.replace('\n', ' '));
        if (e.find()) {
            double est = Double.parseDouble(e.group(1).replace(',', '.'));
            if (est > 0.2) {
                double want = price / est; double best = Math.abs(km[0] + km[1] - want); double a0 = km[0], a1 = km[1];
                double[][] tries = {{km[0] / 10, km[1]}, {km[0], km[1] / 10}, {km[0] / 10, km[1] / 10}};
                for (double[] t : tries) { double d = Math.abs(t[0] + t[1] - want); if (d < best) { best = d; a0 = t[0]; a1 = t[1]; } }
                if (best <= Math.max(0.6, want * 0.12)) { km[0] = a0; km[1] = a1; }
            }
        }
        return new double[]{price, km[0], km[1]};
    }
    /** Pura (testada; 5.164, 09/12: lia "R$22,01" do topo da tela em vez do preço do cartão — R$8,06, R$6,07, R$10,01... — e aceitou corrida ruim).
     *  O preço é a linha de R$ logo acima da primeira linha "x min (y km)" do cartão, abaixo da categoria (UberX...), fora do topo da tela. */
    public static int priceLine(List<String> read, List<android.graphics.Rect> boxes, int h) {
        ArrayList<int[]> b = new ArrayList<>(); for (android.graphics.Rect r : boxes) b.add(r == null ? null : new int[]{r.left, r.top, r.right, r.bottom});
        return priceLineOf(read, b, h);
    }
    public static int priceLineOf(List<String> read, List<int[]> b, int h) {
        int legY = Integer.MAX_VALUE, catY = -1;
        for (int i = 0; i < read.size() && i < b.size(); i++) { int[] r = b.get(i); if (r == null) continue; String t = read.get(i); if (OURS.matcher(t).find()) continue;
            if (LEG.matcher(t).find() && (r[1] + r[3]) / 2 < legY) legY = (r[1] + r[3]) / 2; }
        if (legY == Integer.MAX_VALUE) return -1;
        for (int i = 0; i < read.size() && i < b.size(); i++) { int[] r = b.get(i); if (r == null) continue; int y = (r[1] + r[3]) / 2; if (y < legY && CAT.matcher(read.get(i)).find() && !OURS.matcher(read.get(i)).find() && y > catY) catY = y; }
        int best = -1, bestY = -1;
        for (int i = 0; i < read.size() && i < b.size(); i++) { int[] r = b.get(i); if (r == null) continue; String t = read.get(i);
            if (OURS.matcher(t).find() || t.contains("/km") || t.trim().startsWith("+") || !PRICE.matcher(t).find()) continue;
            int y = (r[1] + r[3]) / 2; if (y >= legY || y < h * 0.18f) continue; if (catY >= 0 && y < catY - (r[3] - r[1])) continue;
            if (y > bestY) { bestY = y; best = i; } }
        return best;
    }
    public static String describe(double[] f) {
        double tot = f[1] + f[2];
        return String.format(Locale.ROOT, "R$%.2f • busca %.1f km • viagem %.1f km • R$%.2f/km rodado", f[0], f[1], f[2], tot > 0 ? f[0] / tot : 0).replace('.', ',');
    }

    private static long overlayAt;
    /** 5.154: o cartão de oferta do Uber por cima de outro app é uma janela grande do Uber que não é a ativa (o "Uber →" pequeno não conta). */
    /** 5.248 (28/12 11:31, R$15,38, viagem começou e o "Uber na tela" era de 19 min antes): cartão por cima de outro app cuja janela o Android não abre para leitura.
     *  Se o título diz Uber, é ele. Se é uma janela de app sem título, olha a imagem também (o cartão só vale se tiver categoria, preço e Aceitar). Teclado, barra do sistema e o nosso cartão, não. */
    public static boolean desconhecida(int tipo, String titulo) { String t = titulo == null ? "" : titulo.trim().toLowerCase(Locale.ROOT); return t.contains("uber") || t.isEmpty() && tipo == android.view.accessibility.AccessibilityWindowInfo.TYPE_APPLICATION; }
    static boolean uberCard(CopilotService s) {
        try {
            android.util.DisplayMetrics dm = s.getResources().getDisplayMetrics();
            for (android.view.accessibility.AccessibilityWindowInfo w : s.getWindows()) {
                String dn = Olhos.dono(w); CharSequence title = android.os.Build.VERSION.SDK_INT >= 24 ? w.getTitle() : null;
                boolean uber = dn != null ? isUber(dn) : desconhecida(w.getType(), title == null ? null : title.toString()); if (!uber) continue; // 5.266
                android.graphics.Rect b = new android.graphics.Rect(); w.getBoundsInScreen(b);
                if (b.width() > dm.widthPixels * 0.6f && b.height() > dm.heightPixels * 0.15f) return true; // 5.166: o cartão por cima da tela inicial às vezes vem como janela ativa e grande
            }
        } catch (Throwable ignored) { }
        return false;
    }
    public static void event(CopilotService s, AccessibilityEvent e) {
        try {
            if (e == null) return;
            long now = System.currentTimeMillis();
            if (isUber(e.getPackageName())) poll(s); // 5.186: Uber na tela = lê sem depender de evento
            if (!isUber(e.getPackageName())) { // 5.154: com o Uber atrás, o cartão aparece por cima do app que está na frente
                if (now - overlayAt < 1500) return; overlayAt = now;
                if (!polling && vigia(s)) poll(s); // 5.234
                if (uberCard(s)) ocr(s, now); else if (e.getEventType() == AccessibilityEvent.TYPE_WINDOWS_CHANGED && vigia(s)) ocr(s, now, true); // 5.255: abriu janela por cima
                return;
            }
            if (now - lastAt < 700) return; lastAt = now;
            // 5.57: a oferta da Uber pode vir numa janela que não é a "ativa": lê todas as janelas da Uber (e a ativa, se for da Uber)
            ArrayList<String> labels = new ArrayList<>();
            long li = android.os.SystemClock.uptimeMillis(); prazo = li + LEITURA_MAX_MS;
            try { for (android.view.accessibility.AccessibilityWindowInfo w : s.getWindows()) { if (!isUber(Olhos.dono(w))) continue; AccessibilityNodeInfo r = w.getRoot(); if (r == null) continue; collect(r, labels, 0); r.recycle(); } } catch (Throwable ignored) { }
            lastAt = System.currentTimeMillis() + Math.min(4000, 2 * (android.os.SystemClock.uptimeMillis() - li)); // 5.266: Uber lento = descansa antes de ler de novo
            if (labels.isEmpty() && isUber(Olhos.ativo(s))) { AccessibilityNodeInfo root = s.getRootInActiveWindow(); if (root != null && isUber(root.getPackageName())) collect(root, labels, 0); if (root != null) root.recycle(); }
            try { if (!labels.isEmpty()) { Jornada.saw(s, Conecta.UBER, labels, now); Ganhos.uberSaw(s, labels, now); } } catch (Throwable ignored) { } // 5.170: online/offline e ganhos de hoje
            if (labels.isEmpty()) { if (uberVisible(s)) ocr(s, now); return; } // 5.159: o Uber manda evento mesmo atrás de outro app; só lê a imagem com o Uber na tela
            String joined = String.join(" | ", labels);
            try { Uber.screen(s, Receipt99.normalized(joined), now); } catch (Throwable ignored) { } // 5.156: viagem do Uber e fim (salva nos ganhos)
            synchronized (UberReader.class) { if (!joined.equals(lastJoined)) { lastJoined = joined; samples.add(new java.text.SimpleDateFormat("HH:mm:ss", Locale.ROOT).format(new java.util.Date(now)) + " " + (joined.length() > 1500 ? joined.substring(0, 1500) : joined)); while (samples.size() > 15) samples.remove(0); } }
            double[] f = joined.contains("R$") ? parse(labels) : null;
            // 5.154 (Eric, 08/12 22:19: "o Uber não tá apertando no X nem no interesse"): o cartão da oferta não aparece na leitura de tela
            // (só a tela inicial, que sempre tem "R$ 0,00"); antes só lia a imagem quando não tinha "R$". Agora lê a imagem sempre que a tela não for uma oferta.
            if (f == null) { if (uberVisible(s)) ocr(s, now); return; }
            String key = f[0] + "|" + f[1] + "|" + f[2];
            synchronized (UberReader.class) { if (key.equals(lastKey)) return; lastKey = key; String d = describe(f); offers.add(d); while (offers.size() > 40) offers.remove(0); Trail.log(s.getFilesDir(), "uber", "oferta vista: " + d); }
            handle(s, f, joined.replace(" | ", "\n"), null, null);
        } catch (Throwable ignored) { }
    }
    /** 5.154: decide e age (Uber automático): paga = toca em Aceitar/Tenho interesse; não paga = X; corrida em outro app = deixa. */
    public static final boolean NO_ACCEPT = true;
    static void handle(CopilotService s, double[] f, String text, android.graphics.Rect acceptBox, android.graphics.Rect xBox) {
        if (!Uber.on(s)) { act(s, card(s, f, text)); return; } // 5.164 (Eric: "quando a corrida é ruim não precisa nem gerar o bagulho"): no automático, sem o aviso na tela
        Uber.Offer o = new Uber.Offer(); o.cents = Math.round(f[0] * 100); o.pickupKm = f[1]; o.tripKm = f[2]; o.text = Receipt99.normalized(text).replace('\n', ' ');
        double[] lg = Tempo.legs(o.text); o.pickupMin = lg != null ? lg[0] : 0; o.tripMin = lg != null ? lg[1] : 0;
        long now = System.currentTimeMillis(); Uber.seen(o, now); // 5.156
        String[] why = {""}; int d = Uber.decide(o, Uber.busyOther(s, now), why); // 5.192: em corrida do Uber, a próxima do Uber é avaliada normal
        revO = o; revVistos.clear(); riscoFala = null; try { RiscoMetro.Alerta a0 = RiscoMetro.alerta(s, o.text, now); if (a0 != null) revVistos.addAll(a0.nomes); } catch (Throwable ignored) { } verdeLembrou = true; // 5.234; 5.238: oferta nova zera o 2º aviso
        sayOffer(s, o, d); // 5.169 (Eric, 09/12 20:19): o X do Uber não vai (tela protegida); então o app FALA a oferta, pra ele decidir de ouvido sem olhar pro celular
        if (d == Uber.LEAVE) { Trail.log(s.getFilesDir(), "uber", "deixou para você: " + why[0]); return; }
        if (d == Uber.REFUSE && !Jornada.rejeitaAgora()) { Trail.log(s.getFilesDir(), "uber", "auto rejeita desligado: não tocou no X (" + why[0] + ")"); return; } // 5.170
        if (d == Uber.REFUSE) {
            if (now - acceptedAt < 4000) { Trail.log(s.getFilesDir(), "uber", "não tocou no X: acabou de aceitar uma (" + why[0] + ")"); return; }
            if (!uberVisible(s)) { Trail.log(s.getFilesDir(), "uber", "cartão por cima de outro app: só avisa, não toca no X (" + why[0] + ")"); return; } // 5.250
            Trail.log(s.getFilesDir(), "uber", "X: " + why[0]);
            if (xBox != null) { // 5.164: na hora, sem esperar a fila da tela
                String node = clickXNode(s, xBox.left, xBox.top); // 5.167: o Uber ignora o toque do app no X (09/12 16:18-16:20: 4 toques, cartão ficou); o clique pela acessibilidade não é toque
                if (node == null) tapAt(s, xBox.left, xBox.top);
                synchronized (UberReader.class) { xKey = lastKey; xTries = 1; xAt = now; }
                Trail.log(s.getFilesDir(), "uber", node != null ? "apertou o X pela acessibilidade (" + node + ")" : "tocou no X na hora (" + xBox.left + "," + xBox.top + ") • sem botão X na acessibilidade: " + cardNodes(s)); return; }
            act(s, 0); return;
        }
        // 5.187 (Eric, 09/12 23:17: "aceitar no Uber eu não quero mesmo"; 10/12 16:39 o app leu R$13,01 como R$143,30 e aceitou sozinho): no Uber o app NUNCA toca em Aceitar.
        if (NO_ACCEPT) { Trail.log(s.getFilesDir(), "uber", "boa: avisou e deixou você aceitar (" + why[0] + ")"); return; }
        if (acceptBox == null) { Trail.log(s.getFilesDir(), "uber", "paga, mas o botão Aceitar não foi achado na imagem: " + why[0]); speak(s, "aceita"); return; }
        tapAt(s, acceptBox.centerX(), acceptBox.centerY()); acceptedAt = now;
        Uber.accepted(now, o.minutes(), o.text);
        Trail.log(s.getFilesDir(), "uber", "aceitou sozinho (toque em " + acceptBox.centerX() + "," + acceptBox.centerY() + "): " + why[0]);
        Trail.log(s.getFilesDir(), "uber", "TEXTO DA ACEITA: " + o.text.substring(0, Math.min(420, o.text.length())));
        try { Ultima.set(s, "Uber", o.cents, o.km(), o.minutes(), why[0], text, true); } catch (Throwable ignored) { } // 5.159
    }
    /** 5.55: 2 = boa (verde), 1 = no limite (amarelo, até 10% abaixo do R$/km), 0 = ruim (vermelho). Função pura (testada). */
    public static int verdict(double price, double km, long minCents, long rateCents) {
        if (km <= 0) return 0;
        long p = Math.round(price * 100); double r = p / km;
        if (p >= minCents && r >= rateCents) return 2;
        if (p >= minCents && r >= rateCents * 0.9) return 1;
        return 0;
    }
    static long rateNow() { return Negocia99.carModeOn && Negocia99.turnosOn ? (Negocia99.morningNow ? Negocia99.manhaRateCents : Negocia99.tardeRateCents) : Negocia99.rateCents; }
    private static android.view.WindowManager wm; private static android.widget.LinearLayout view; private static int gen;
    private static android.os.Handler main; private static android.os.Handler main() { if (main == null) main = new android.os.Handler(android.os.Looper.getMainLooper()); return main; }
    static int card(CopilotService s, double[] f, String joined) {
        try { Negocia99.load(s); } catch (Throwable ignored) { }
        long min0 = Negocia99.minNow(), rate0 = rateNow();
        final double km = f[1] + f[2];
        String danger = null; try { danger = Alertas.dangerMatch(joined.replace(" | ", "\n"), Store.prefs(s).getString(Alertas.PERIGOSOS, "")); } catch (Throwable ignored) { }
        String bairro = null; try { bairro = Alertas.blockReason(joined.replace(" | ", "\n")); } catch (Throwable ignored) { } // 5.68: bairro da lista
        if (Alertas.lista280()) { danger = null; if (bairro != null) { rate0 = Math.max(rate0, Alertas.rateCents()); min0 = Math.max(min0, Alertas.minCents()); } } // 5.170: todo local da lista (perigoso, longe, mercado, bairro) = R$2,80/km e R$10
        else if (danger == null && bairro != null && bairro.contains("Bairro:")) { if (Alertas.bairroAtNight(bairro)) danger = "bairro depois das 18h: " + Alertas.bairroName(bairro); else { rate0 = Math.max(rate0, Alertas.rateCents()); min0 = Math.max(min0, Alertas.minCents()); } }
        final long min = min0, rate = rate0;
        final int v = danger != null ? 0 : verdict(f[0], km, min, rate);
        final String head = danger != null ? "UBER • PERIGOSO ✗" : v == 2 ? "UBER • BOA ✓" : v == 1 ? "UBER • NO LIMITE" : "UBER • RUIM ✗";
        final String line = String.format(Locale.ROOT, "R$%.2f • %.1f km rodados • R$%.2f/km", f[0], km, km > 0 ? f[0] / km : 0).replace('.', ',');
        final String rule = danger != null ? danger : String.format(Locale.ROOT, "sua regra: R$%.2f e R$%.2f/km", min / 100.0, rate / 100.0).replace('.', ',');
        final int color = danger != null || v == 0 ? 0xF0C62828 : v == 1 ? 0xF0F9A825 : 0xF02E7D32;
        main().post(() -> {
            try {
                if (view == null) {
                    wm = (android.view.WindowManager) s.getSystemService(android.content.Context.WINDOW_SERVICE);
                    view = new android.widget.LinearLayout(s); view.setOrientation(1);
                    int pad = Math.round(12 * s.getResources().getDisplayMetrics().density); view.setPadding(pad, pad, pad, pad);
                    android.view.WindowManager.LayoutParams lp = new android.view.WindowManager.LayoutParams(s.getResources().getDisplayMetrics().widthPixels - 2 * pad, -2, android.view.WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE, android.graphics.PixelFormat.TRANSLUCENT);
                    lp.gravity = android.view.Gravity.TOP | android.view.Gravity.CENTER_HORIZONTAL; lp.y = Math.round(78 * s.getResources().getDisplayMetrics().density);
                    wm.addView(view, lp);
                }
                view.removeAllViews();
                android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable(); bg.setColor(color); bg.setCornerRadius(24f); view.setBackground(bg);
                view.addView(text(s, head, 30, true)); view.addView(text(s, line, 23, true)); view.addView(text(s, rule, 18, false));
                final int token = ++gen;
                main().postDelayed(() -> { if (token == gen) hide(); }, 8000);
            } catch (Throwable ignored) { }
        });
        return danger != null ? -1 : v;
    }
    /** 5.56 (Eric, 29/11): na Uber, ruim ou perigosa = o app aperta o X sozinho; boa = fala "aceita" (quem aceita é ele). Nunca aperta aceitar. */
    // 5.58: o cartão da oferta da Uber não aparece na leitura de tela (29–30/11: só a tela inicial vinha). Lê por imagem (OCR), como na 99.
    /** 5.241 (25/12: "travada" 37 vezes; o celular lento passava de 3 s e o app começava outra leitura por cima, pesando mais): enquanto o texto está sendo lido espera até 8 s;
     *  os 3 s valem só para o print que não voltou. Leitura velha que termina tarde é jogada fora e não destrava a nova. */
    private static volatile boolean lendo; private static volatile long ocrId;
    public static boolean destrava(boolean ocupada, boolean lendoTexto, long idade) { return ocupada && idade > (lendoTexto ? OCR_LENDO_MS : OCR_TRAVA_MS); }
    private static void solta(long id) { if (id == ocrId) { lendo = false; ocrBusy = false; } }
    private static volatile boolean ocrBusy; private static long ocrAt; private static Object recognizer;
    private static final java.util.concurrent.ExecutorService worker = java.util.concurrent.Executors.newSingleThreadExecutor();
    private static final Pattern CAT = Pattern.compile("(?i)\\b(uber\\s*x|priority|comfort|black|flash|juntos|moto|uber\\s*green|xl)\\b");
    private static final Pattern CHIP = Pattern.compile("(?i)^\\s*(uberx|uber x|priority|comfort|black|flash|juntos|moto|uber\\s*\\w*|x)\\s*$");
    /** 5.248 (Eric, 28/12 12:51: "minha bateria tá consumindo muito rápido"; medido: 950 leituras da tela em 36 min): sem oferta há mais de 15 s, fotografa a tela a cada 1,8 s em vez de 0,8 s
     *  (a oferta fica uns 10 s na tela). Com oferta, ou logo depois de uma notificação do Uber, volta ao ritmo rápido. */
    public static final long CALMO_MS = 1800; private static volatile long ofertaAt, pressaAte;
    public static long ritmo(long desdeOferta, boolean pressa) { return pressa || desdeOferta >= 0 && desdeOferta < 15_000L ? OCR_GAP_MS : CALMO_MS; }
    public static final long OCR_GAP_MS = 800, OCR_TRAVA_MS = 3000, OCR_LENDO_MS = 8000; // 5.234: era 6 s (23/12: travou 5 vezes, perto do começo das corridas; a oferta fica uns 10 s na tela)
    /** 5.234 (diagnóstico 23/12: 10 corridas do Uber e só 4 ofertas lidas): com outro app na frente (mapa, conversa), a vigia da tela parava em 5 s e o cartão
     *  do Uber por cima só era visto se o outro app mandasse evento. Agora, com a jornada aberta (andamento ou pausa) e a tela acesa, a vigia continua:
     *  olha a lista de janelas a cada 1,2 s e só lê a imagem se houver cartão do Uber. */
    static boolean vigia(CopilotService s) {
        try { if (!Uber.on(s) || Jornada.state(s) == Jornada.PARADA) return false; android.os.PowerManager pm = (android.os.PowerManager) s.getSystemService(android.content.Context.POWER_SERVICE); return pm == null || pm.isInteractive(); } catch (Throwable t) { return false; }
    }
    private static volatile long visivelAt;
    /** Para o diagnóstico: por que a oferta da corrida que começou não foi lida. */
    static String estadoLeitura(long now) { return "Uber visto na tela há " + (visivelAt == 0 ? "?" : (now - visivelAt) / 1000 + " s") + ", última imagem há " + (ocrAt == 0 ? "?" : (now - ocrAt) / 1000 + " s") + (ocrBusy ? " (travada)" : "") + ", vigia " + (polling ? "ligada" : "desligada") + ", prints com erro: " + shotFails + ", leituras " + lidas + ", poupadas " + poupadas; }
    /** 5.184 (Eric, 10/12 13:11, diagnóstico: a oferta de R$21 do Uber às 12:35 chegou só com a notificação, sem evento do Uber, e não foi lida):
     *  quando o Uber manda notificação, tenta ler a tela 6 vezes nos próximos 5 s. */
    private static android.os.Handler NH;
    static volatile int shotFails; static volatile long shotFailLog;
    /** 5.186 (Eric, 10/12 15:52: "não leu porra nenhuma"; diagnóstico 15:48: a oferta de R$6,02 não teve nenhum evento que fizesse ler):
     *  com o Uber na tela, lê a tela a cada 1,2 s, mesmo sem evento (igual a Gentilly). Para 5 s depois que o Uber sai da tela. */
    private static volatile boolean polling; private static volatile long pollSeen;
    public static final long POLL_MS = 900; // 5.238: era 1,2 s
    /** 5.238 (Eric, 24/12: não perder corrida boa no Uber). Medido nos diagnósticos: o Uber ignorou pelo menos 69 de 113 toques do app no X, então quem aceita é ele
     *  e o app tem que avisar melhor: se a corrida boa ainda está na tela 4 s depois do aviso, vibra e fala de novo. Uma vez por oferta. */
    private static volatile long verdeAt; private static volatile boolean verdeLembrou = true;
    public static boolean lembrar(long avisoAt, boolean jaLembrou, long now) { return !jaLembrou && avisoAt > 0 && now - avisoAt >= 4000 && now - avisoAt <= 12_000; }
    static void lembra(CopilotService s) {
        try { long now = System.currentTimeMillis(); if (!lembrar(verdeAt, verdeLembrou, now)) return; verdeLembrou = true; if (Uber.busyOther(s, now)) return;
            Trail.log(s.getFilesDir(), "uber", "2º aviso: a corrida boa continua na tela"); buzz(s); speak(s, "Aceita!"); } catch (Throwable ignored) { }
    }
    static void poll(final CopilotService s) {
        if (polling || s == null) return;
        if (NH == null) NH = Olhos.uber(); // 5.266
        polling = true; pollSeen = System.currentTimeMillis();
        NH.post(new Runnable() { public void run() {
            long now = System.currentTimeMillis();
            try { if (uberVisible(s)) { pollSeen = now; visivelAt = now; ocr(s, now); }
                else if ((sobre() || now - cegoAt >= cegoGap(naCapital(), Bloqueio.applied())) && vigia(s)) ocr(s, now, true); } catch (Throwable ignored) { } // 5.255 (Eric, 28/12 20:40: "as ofertas do Uber aparecem por cima das outras coisas"): com o mapa na frente a tela tem texto e a procura não rodava; agora roda sempre
            if (now - pollSeen > 5000 && !vigia(s)) { polling = false; return; }
            NH.postDelayed(this, POLL_MS);
        } });
    }
    static void notified(final CopilotService s) {
        if (NH == null) NH = Olhos.uber(); // 5.266
        pressaAte = System.currentTimeMillis() + 8000; poll(s);
        Trail.log(s.getFilesDir(), "uber", "notificação do Uber: lendo a tela");
        for (long d : new long[]{350, 1100, 1900, 2700, 3700, 5000}) NH.postDelayed(() -> { try { ocr(s, System.currentTimeMillis(), !uberVisible(s)); } catch (Throwable ignored) { } }, d);
    }
    /** 5.241 (Eric, 24/12: "com os 3 aplicativos ligados meu celular trava demais"): ler o texto da imagem é o que mais pesa. Se a tela do Uber está igual à última que foi
     *  lida e nela não tinha oferta, não lê de novo. Compara uma miniatura; o cartão de oferta muda muito mais que 1% dela. Com oferta na tela lê sempre. */
    public static final int MINI_W = 36, MINI_H = 80; static final long IGUAL_MAX_MS = 4000;
    private static volatile int[] miniLida; private static volatile long miniAt; private static volatile boolean miniOferta; static volatile long lidas, poupadas;
    public static boolean temCartao(String t) { return t != null && !t.contains("Aceitar dinheiro") /* 5.253: é a tela Preferências do Uber, não uma oferta (28/12 16:44, 17:55 e 17:57) */ && (t.contains("Tenho interesse") || t.contains("Aceitar") || t.contains("incluíd") || t.contains("Est. de")); }
    public static boolean mesmaTela(int[] a, int[] b) {
        if (a == null || b == null || a.length != b.length || a.length == 0) return false;
        int dif = 0, max = a.length / 100;
        for (int i = 0; i < a.length; i++) {
            int d = Math.abs((a[i] >> 16 & 255) - (b[i] >> 16 & 255)) + Math.abs((a[i] >> 8 & 255) - (b[i] >> 8 & 255)) + Math.abs((a[i] & 255) - (b[i] & 255));
            if (d > 36 && ++dif > max) return false;
        }
        return true;
    }
    public static boolean poupa(int[] nova, int[] lida, boolean tinhaOferta, long desde) { return !tinhaOferta && desde >= 0 && desde < IGUAL_MAX_MS && mesmaTela(nova, lida); }
    /** 5.250 (diagnóstico 28/12 15:52: às 15:35 a oferta Black de R$14,39 abriu por cima do inDrive e o Android não mostrou a janela do Uber; quem viu o cartão foi só a foto do inDrive, e o Uber não foi lido):
     *  o app da frente ficou sem texto nenhum = tem algo por cima. Olha a imagem a cada 2,5 s e só aceita se for mesmo um cartão do Uber. */
    /** 5.264 (Eric, 29/12 14:38: "o aplicativo tá travando"). Pura: de quanto em quanto tempo procura o cartão do Uber por cima dos outros apps. Uber sem internet (corrida do Rota ou da 99) não toca: não procura. Fora de Porto Alegre, 6 s (a notificação do Uber chama a leitura na hora). */
    public static long cegoGap(boolean capital, int cortado) { return cortado > 0 && (cortado & Bloqueio.BUBER) != 0 ? 60_000L : capital ? CEGO_MS : 6000L; }
    private static boolean naCapital() { return Double.isNaN(Geo.lat) || RiscoMetro.emMetro("", true, Geo.lat, Geo.lon); }
    public static final long CEGO_MS = 2700; private static volatile long cegoAt, sobreAte;
    static boolean sobre() { return System.currentTimeMillis() < sobreAte; }
    private static int letras(AccessibilityNodeInfo n, int prof, int soma) {
        if (n == null || prof > 25 || soma >= 60) return soma; CharSequence t = n.getText(), c = n.getContentDescription(); soma += t != null ? t.length() : c != null ? c.length() : 0;
        for (int i = 0; i < n.getChildCount() && soma < 60; i++) { AccessibilityNodeInfo f = n.getChild(i); if (f != null) { soma = letras(f, prof + 1, soma); f.recycle(); } } return soma;
    }
    /** 5.256 (Eric, 28/12 21:00: "tá travando"): com outro app na frente, só lê o texto da foto se a parte de baixo mudou (o cartão do Uber muda bem mais que isso) ou se faz 5 s da última leitura. Pura. */
    public static final long CEGO_MAX_MS = 5000; public static final double CEGO_MUDA = 0.10;
    public static double mudou(int[] a, int[] b) {
        if (a == null || b == null || a.length != b.length || a.length < 10) return 1; int ini = a.length * 35 / 100, dif = 0;
        for (int i = ini; i < a.length; i++) { int d = Math.abs((a[i] >> 16 & 255) - (b[i] >> 16 & 255)) + Math.abs((a[i] >> 8 & 255) - (b[i] >> 8 & 255)) + Math.abs((a[i] & 255) - (b[i] & 255)); if (d > 18) dif++; } // branco do cartão x cinza claro do mapa = 34
        return dif / (double) (a.length - ini);
    }
    public static boolean poupaCego(int[] nova, int[] lida, long desde) { return lida != null && desde >= 0 && desde < CEGO_MAX_MS && mudou(nova, lida) < CEGO_MUDA; }
    /** 5.256: a mesma oferta já lida 3 vezes continua na tela: basta conferir a cada 2,2 s (o 2º aviso é entre 4 e 12 s). */
    public static final long ESTAVEL_MS = 2200; private static volatile int mesmas;
    public static long espera(long ritmo, int mesmas) { return mesmas >= 3 ? Math.max(ritmo, ESTAVEL_MS) : ritmo; }
    static boolean coberto(CopilotService s) { AccessibilityNodeInfo r = null; try { r = s.getRootInActiveWindow(); return r == null || letras(r, 0, 0) < 60; } catch (Throwable t) { return false; } finally { if (r != null) try { r.recycle(); } catch (Throwable ignored) { } } }
    private static final Pattern CARTAO_CAT = Pattern.compile("^\\W*(?:[\\dl]\\s*)?(?:uber\\s*)?(?:x|green|priority|comfort|black|flash|juntos|electric|planet|taxi|prioridade)(?:[\\s•·|]+(?:x|priority|exclusivo|bag|premium|comfort|black|electric|prioridade|reserva|\\W))*\\W*$");
    private static final Pattern ACEITAR = Pattern.compile("^\\W*(?:aceitar|tenho interesse)(?:\\W+\\w{0,2})?\\W*$");
    /** Pura: sinal de cartão do Uber numa foto pequena (categoria ou botão): vale ler de novo inteira. */
    public static boolean pista(List<String> read) { boolean c = false, a = false; for (String x : read) { String t = Receipt99.normalized(x).trim(); if (t.length() > 2 && CARTAO_CAT.matcher(t).matches()) c = true; if (ACEITAR.matcher(t).matches()) a = true; } return c && a; }
    /** Pura: as linhas do cartão do Uber numa foto com outro app atrás (da linha da categoria pra baixo), ou null se não é cartão do Uber. Caixas {esq, topo, dir, base}. */
    public static List<Integer> soCartao(List<String> read, List<int[]> boxes) { return soCartao(read, boxes, true); }
    /** exigeMarca = false quando o app da frente não é de corrida (mapa, conversa): categoria + botão + R$ + km já bastam. */
    public static List<Integer> soCartao(List<String> read, List<int[]> boxes, boolean exigeMarca) {
        int topo = -1, acc = -1; boolean marca = false, km = false, rs = false;
        for (int i = 0; i < read.size() && i < boxes.size(); i++) { int[] b = boxes.get(i); if (b == null) continue; String t = Receipt99.normalized(read.get(i)).trim();
            if (t.length() > 2 && CARTAO_CAT.matcher(t).matches() && b[1] > topo) topo = b[1]; if (ACEITAR.matcher(t).matches() && b[1] > acc) acc = b[1]; }
        if (topo < 0 || acc <= topo) return null; List<Integer> out = new ArrayList<>();
        for (int i = 0; i < read.size() && i < boxes.size(); i++) { int[] b = boxes.get(i); if (b == null || b[3] < topo) continue; out.add(i); String t = Receipt99.normalized(read.get(i)); if (t.contains("est. de") || t.contains("exclusivo") || t.contains("verificad") || t.contains("tenho interesse") || t.contains("incluid")) marca = true; if (t.matches("(?s).*\\d\\s*k?m\\b.*")) km = true; if (t.matches("(?s).*r\\s?[$s]\\s?\\d.*")) rs = true; }
        return km && (marca || !exigeMarca && rs) ? out : null;
    }
    private static boolean frenteCorrida(CopilotService s) { String p = Olhos.ativo(s); return p != null && (p.contains("app99") || p.contains("inDriver") || p.contains("rota")); } // 5.266
    /** Foto tirada com outro app na frente: se tem um cartão do Uber por cima, lê só ele. true = era do Uber. */
    static boolean porCima(CopilotService s, List<String> read, List<android.graphics.Rect> boxes) {
        ArrayList<int[]> bx = new ArrayList<>(); for (android.graphics.Rect r : boxes) bx.add(r == null ? null : new int[]{r.left, r.top, r.right, r.bottom});
        List<Integer> q = soCartao(read, bx); if (q == null && !frenteCorrida(s)) q = soCartao(read, bx, false); if (q == null) return false; ArrayList<String> r2 = new ArrayList<>(); ArrayList<android.graphics.Rect> b2 = new ArrayList<>(); for (int i : q) { r2.add(read.get(i)); b2.add(boxes.get(i)); }
        long t = System.currentTimeMillis(); if (t > sobreAte) Trail.log(s.getFilesDir(), "uber", "cartão do Uber por cima de outro app, achado pela foto"); sobreAte = t + 5000; ofertaAt = t; fromImage(s, r2, b2); return true;
    }
    /** Pura: a foto é de uma tela do inDrive ou da 99 (só vale se tiver um cartão do Uber por cima). */
    public static boolean outroApp(List<String> read) { String t = Receipt99.normalized(String.join(" ", read)); return t.contains("pedido de viagem") || t.contains("ofereca sua tarifa") || t.contains("aceitar por") || t.contains("preco justo") || t.contains("passos para novos motoristas"); }
    static void ocr(CopilotService s, long now) { ocr(s, now, false); }
    static void ocr(CopilotService s, long now, boolean as_cegas) {
        if (destrava(ocrBusy, lendo, now - ocrAt)) { ocrBusy = false; lendo = false; miniLida = null; try { Trail.log(s.getFilesDir(), "uber", "leitura da tela travada: destravei"); } catch (Throwable ignored) { } } // 5.185: depois das 15:14 de 10/12 não leu mais nada
        if (android.os.Build.VERSION.SDK_INT < 30 || ocrBusy || as_cegas && (Shot99.comPressa(now) || Negocia99.dialogActive()) /* 5.257, 5.266 */ || now - ocrAt < espera(ritmo(now - ofertaAt, now < pressaAte), mesmas)) return; // 5.154: no máximo a cada 1,5 s; 5.159: 0,9 s
        if (!ShotGate.take(android.os.SystemClock.uptimeMillis())) return;
        ocrAt = now; ocrBusy = true; lendo = false; final long id = ++ocrId; if (as_cegas) cegoAt = now;
        try {
            s.takeScreenshot(0, worker, new android.accessibilityservice.AccessibilityService.TakeScreenshotCallback() {
                public void onFailure(int error) { solta(id); shotFails++; long t = System.currentTimeMillis(); if (t - shotFailLog > 30_000L) { shotFailLog = t; try { Trail.log(s.getFilesDir(), "uber", "print da tela falhou (código " + error + ", " + shotFails + " vezes): outro app tirando print ao mesmo tempo?"); } catch (Throwable ignored) { } } }
                public void onSuccess(android.accessibilityservice.AccessibilityService.ScreenshotResult result) {
                    if (id != ocrId) { try { result.getHardwareBuffer().close(); } catch (Throwable ignored) { } return; }
                    android.graphics.Bitmap bmp = null;
                    try {
                        try { android.graphics.Bitmap hw = android.graphics.Bitmap.wrapHardwareBuffer(result.getHardwareBuffer(), result.getColorSpace()); if (hw != null) { bmp = hw.copy(android.graphics.Bitmap.Config.ARGB_8888, false); hw.recycle(); } } finally { result.getHardwareBuffer().close(); }
                        if (bmp == null) { solta(id); return; }
                        android.graphics.Bitmap mb = android.graphics.Bitmap.createScaledBitmap(bmp, MINI_W, MINI_H, true); final int[] mini = new int[MINI_W * MINI_H]; mb.getPixels(mini, 0, MINI_W, 0, 0, MINI_W, MINI_H); if (mb != bmp) mb.recycle();
                        if (poupa(mini, miniLida, miniOferta, now - miniAt)) { poupadas++; bmp.recycle(); solta(id); return; }
                        if (as_cegas && !sobre() && now >= pressaAte && poupaCego(mini, miniLida, now - miniAt)) { poupadas++; bmp.recycle(); solta(id); return; } // 5.256
                        final float scale = bmp.getWidth() > 900 ? as_cegas && !sobre() ? 0.5f : 0.75f : 1f; // 5.255: a procura é numa foto menor (pesa menos); achou sinal, lê de novo inteira
                        if (scale < 1f) { android.graphics.Bitmap sm = android.graphics.Bitmap.createScaledBitmap(bmp, Math.round(bmp.getWidth() * scale), Math.round(bmp.getHeight() * scale), true); if (sm != bmp) { bmp.recycle(); bmp = sm; } }
                        if (recognizer == null) { Class<?> opt = Class.forName("com.google.mlkit.vision.text.latin.TextRecognizerOptions"); Object options = opt.getField("DEFAULT_OPTIONS").get(null); recognizer = Class.forName("com.google.mlkit.vision.text.TextRecognition").getMethod("getClient", Class.forName("com.google.mlkit.vision.text.TextRecognizerOptionsInterface")).invoke(null, options); }
                        final android.graphics.Bitmap img = bmp; if (id == ocrId) lendo = true;
                        ((com.google.mlkit.vision.text.TextRecognizer) recognizer).process(com.google.mlkit.vision.common.InputImage.fromBitmap(img, 0)).addOnSuccessListener(worker, found -> {
                            try {
                                if (id != ocrId) return;
                                ArrayList<String> read = new ArrayList<>(); ArrayList<android.graphics.Rect> boxes = new ArrayList<>();
                                for (com.google.mlkit.vision.text.Text.TextBlock b : found.getTextBlocks()) for (com.google.mlkit.vision.text.Text.Line l : b.getLines()) { read.add(l.getText()); android.graphics.Rect r = l.getBoundingBox(); boxes.add(r == null ? null : new android.graphics.Rect(Math.round(r.left / scale), Math.round(r.top / scale), Math.round(r.right / scale), Math.round(r.bottom / scale))); }
                                boolean tras = as_cegas && !uberVisible(s) || outroApp(read); miniAt = now; miniLida = mini; lidas++; /* 5.251: lia a tela do inDrive como se fosse Uber */
                                if (tras) { miniOferta = porCima(s, read, boxes); if (!miniOferta) mesmas = 0; if (!miniOferta && pista(read)) { miniOferta = true; if (!sobre()) sobreAte = System.currentTimeMillis() + 3000; } }
                                else { miniOferta = temCartao(String.join(" | ", read)); if (miniOferta) ofertaAt = System.currentTimeMillis(); else mesmas = 0; fromImage(s, read, boxes); }
                            } catch (Throwable ignored) { } finally { img.recycle(); solta(id); }
                        }).addOnFailureListener(worker, err -> { miniLida = null; img.recycle(); solta(id); });
                    } catch (Throwable t) { if (bmp != null) bmp.recycle(); solta(id); }
                }
            });
        } catch (Throwable t) { solta(id); }
    }
    private static volatile android.graphics.Rect xSpot; private static long semPrecoLog; private static boolean now5250() { long t = System.currentTimeMillis(); if (t - semPrecoLog < 60_000L) return false; semPrecoLog = t; return true; }
    static void fromImage(CopilotService s, List<String> read, List<android.graphics.Rect> boxes) {
        String joined = String.join(" | ", read);
        if (!temCartao(joined)) {
            // 5.195 (Eric, 11/12 20:00: oferta de R$17 em ~5 km sem aviso e sem nenhum registro): tela do Uber com R$ e km mas sem o botão conhecido fica guardada no diagnóstico
            if (joined.contains("R$") && !joined.contains("lucro R$") && joined.matches("(?s).*\\d\\s*km.*")) synchronized (UberReader.class) { if (!joined.equals(lastJoined)) { lastJoined = joined; ocrSamples.add("sem botão " + new java.text.SimpleDateFormat("HH:mm:ss", Locale.ROOT).format(new java.util.Date()) + " " + (joined.length() > 1500 ? joined.substring(0, 1500) : joined)); while (ocrSamples.size() > 12) ocrSamples.remove(0); } }
            return;
        }
        synchronized (UberReader.class) { if (!joined.equals(lastJoined)) { lastJoined = joined; ocrSamples.add(new java.text.SimpleDateFormat("HH:mm:ss", Locale.ROOT).format(new java.util.Date()) + " " + (joined.length() > 1500 ? joined.substring(0, 1500) : joined)); while (ocrSamples.size() > 12) ocrSamples.remove(0); } }
        read = fixMoney(read); // 5.187: "R$ 13,0l" (l no lugar do 1) não era lido e o app pegava outro R$ da tela (R$143,30)
        int pl = priceLine(read, boxes, s.getResources().getDisplayMetrics().heightPixels);
        if (pl < 0) { logOnce(s, "preço do cartão do Uber não lido (sem R$ entre a categoria e a busca): oferta ignorada"); if (now5250()) Trail.log(s.getFilesDir(), "uber", "TEXTO DO CARTÃO SEM PREÇO: " + joined.substring(0, Math.min(500, joined.length()))); alertaSemPreco(s, joined); return; }
        double[] f = parse(read, pl); if (f == null) { alertaSemPreco(s, joined); return; } // 5.164: o preço do cartão, não o "R$22,01" do topo
        if (suspicious(f[0], f[1] + f[2])) { logOnce(s, String.format(Locale.ROOT, "leitura suspeita: R$%.2f em %.1f km (R$%.2f/km, acima de R$%.0f/km): oferta ignorada", f[0], f[1] + f[2], f[0] / (f[1] + f[2]), MAX_RATE)); alertaSemPreco(s, joined); return; }
        // onde fica o X: na linha da categoria (UberX, Priority...), na direita do cartão
        xSpot = null; int w = s.getResources().getDisplayMetrics().widthPixels;
        int priceY = -1; for (int i = 0; i < read.size(); i++) { android.graphics.Rect b = boxes.get(i); if (b != null && PRICE.matcher(read.get(i)).find() && !read.get(i).contains("/km") && !read.get(i).trim().startsWith("+")) { priceY = b.centerY(); break; } }
        xSpot = xSpotOf(read, boxes, w, s.getResources().getDisplayMetrics().heightPixels); // 5.159: o X do cartão novo fica na linha do Aceitar
        String key = f[0] + "|" + f[1] + "|" + f[2] + "|" + buttonKind(joined); // 5.166: o "Tenho interesse" (radar) e o "Aceitar" (chamada) da mesma viagem são duas ofertas
        if (!sobre() && !uberVisible(s)) { synchronized (UberReader.class) { if (!key.equals(notUberKey)) { notUberKey = key; Trail.log(s.getFilesDir(), "uber", "cartão parecido com Uber numa tela que não é do Uber (vídeo, print...): ignorado • janelas: " + windowsDesc(s)); } } return; } // 5.159 (09/12: leu um vídeo do Instagram e tocou no "X")
        synchronized (UberReader.class) {
            if (key.equals(lastKey)) { mesmas++; // 5.159: a mesma oferta continua na tela depois do X: toca de novo
                rever(s, joined.replace(" | ", "\n")); // 5.234
                lembra(s); lembraRisco(s); // 5.238 / 5.245
                long now = System.currentTimeMillis();
                // 5.241 (25/12: em 35 de 39 ofertas o cartão ficou na tela, com 91 toques repetidos à toa): um toque só; se não pegou, fica anotado
                if (key.equals(xKey) && xTries == 1 && now - xAt > 1200) { xTries++; Trail.log(s.getFilesDir(), "uber", "o X não pegou: o cartão continuou na tela (não repito)"); }
                return;
            }
            lastKey = key; mesmas = 0; String d = describe(f); offers.add(d); while (offers.size() > 40) offers.remove(0); Trail.log(s.getFilesDir(), "uber", "oferta vista (imagem): " + d); }
        android.graphics.Rect acc = null; // 5.154: onde fica o Aceitar / Tenho interesse
        for (int i = 0; i < read.size() && acc == null; i++) { android.graphics.Rect b = boxes.get(i); String t = Receipt99.normalized(read.get(i)).trim(); if (b != null && (t.equals("aceitar") || t.startsWith("aceitar ") || t.startsWith("tenho interesse"))) acc = b; }
        handle(s, f, joined.replace(" | ", "\n"), acc, xSpot);
    }
    private static android.speech.tts.TextToSpeech tts;
    static void act(CopilotService s, int v) {
        try {
            if (v == 2) { speak(s, "aceita"); return; }
            if (v == 1) return;
            if (!Store.prefs(s).getBoolean("uber_auto_x", true)) return;
            Olhos.uber().postDelayed(() -> {
                AccessibilityNodeInfo root = null;
                try {
                    root = s.getRootInActiveWindow();
                    AccessibilityNodeInfo x = root != null && isUber(root.getPackageName()) ? findX(root, 0) : null;
                    if (x != null) { boolean ok = x.performAction(AccessibilityNodeInfo.ACTION_CLICK); Trail.log(s.getFilesDir(), "uber", ok ? "apertou o X (oferta ruim)" : "X não respondeu"); x.recycle(); }
                    else if (xSpot != null && uberVisible(s)) { tapAt(s, xSpot.left, xSpot.top); synchronized (UberReader.class) { xKey = lastKey; xTries = 1; xAt = System.currentTimeMillis(); } Trail.log(s.getFilesDir(), "uber", "tocou no X pela posição (" + xSpot.left + "," + xSpot.top + ")"); }
                    else Trail.log(s.getFilesDir(), "uber", "X não encontrado na tela");
                } catch (Throwable ignored) { } finally { if (root != null) root.recycle(); }
            }, X_DELAY_MS);
        } catch (Throwable ignored) { }
    }
    /** 5.288: tem oferta do Uber na tela agora? */ static boolean temOferta(CopilotService s, long now) { return now - ofertaAt < 8000 && uberVisible(s); }
    /** "comando, recusar": toca no X. Aceitar no Uber continua sendo só com o dedo. */
    static void recusaVoz(final CopilotService s) { Olhos.uber().post(() -> { AccessibilityNodeInfo root = null; boolean ok = false; try { root = s.getRootInActiveWindow(); AccessibilityNodeInfo x = root != null && isUber(root.getPackageName()) ? findX(root, 0) : null; if (x != null) { ok = x.performAction(AccessibilityNodeInfo.ACTION_CLICK); x.recycle(); } else if (xSpot != null && temOferta(s, System.currentTimeMillis())) { tapAt(s, xSpot.left, xSpot.top); ok = true; } Trail.log(s.getFilesDir(), "uber", ok ? "recusou por voz" : "recusar por voz: não achei o X"); } catch (Throwable ignored) { } finally { if (root != null) root.recycle(); } Aceita.diz(s, ok, ok ? "Toquei no X" : "Não achei o X"); }); }
    public static final long X_DELAY_MS = 120; // 5.159 (Eric, 09/12: "demorando demais pra recusar"): era 600 ms
    private static String xKey = "", notUberKey = ""; private static int xTries; private static long xAt;
    /** 5.159: o Uber está mesmo na tela (app na frente ou o cartão por cima de outro app)? */
    static boolean uberVisible(CopilotService s) { return isUber(Olhos.ativo(s)) || uberCard(s); // 5.266: sem esperar o app da frente
    }
    static boolean isX(String t) { t = t == null ? "" : t.trim(); return t.equals("X") || t.equals("x") || t.equals("×") || t.equals("✕") || t.equals("⨯"); }
    static boolean isAccept(String t) { String n = Receipt99.normalized(t == null ? "" : t).trim(); return n.equals("aceitar") || n.startsWith("aceitar ") || n.startsWith("tenho interesse"); }
    static android.graphics.Rect xSpotOf(List<String> read, List<android.graphics.Rect> boxes, int w, int h) {
        ArrayList<int[]> b = new ArrayList<>(); for (android.graphics.Rect r : boxes) b.add(r == null ? null : new int[]{r.left, r.top, r.right, r.bottom});
        int[] p = xPoint(read, b, w, h); return p == null ? null : new android.graphics.Rect(p[0], p[1], p[0] + 1, p[1] + 1);
    }
    /** Pura (testada; caixas {esq, topo, dir, base}): onde tocar para recusar. 1) "X" na mesma linha do Aceitar/Tenho interesse (cartão novo);
     *  2) "X" à direita, acima do preço (cartão antigo); 3) na direita da linha da categoria. Nunca dentro do botão de aceitar. */
    public static int[] xPoint(List<String> read, List<int[]> boxes, int w, int h) {
        int[] acc = null; int priceY = -1;
        for (int i = 0; i < read.size() && i < boxes.size(); i++) { int[] b = boxes.get(i); if (b == null) continue;
            if (acc == null && isAccept(read.get(i))) acc = b;
            if (priceY < 0 && PRICE.matcher(read.get(i)).find() && !read.get(i).contains("/km") && !read.get(i).trim().startsWith("+")) priceY = cy(b); }
        int[] best = null;
        if (acc != null) { int tol = Math.max(acc[3] - acc[1], Math.round(h * 0.035f));
            for (int i = 0; i < read.size() && i < boxes.size(); i++) { int[] b = boxes.get(i); if (b == null || !isX(read.get(i))) continue;
                if (Math.abs(cy(b) - cy(acc)) <= tol && !inside(acc, cx(b), cy(b), 0)) { best = b; break; } } }
        if (best == null) for (int i = 0; i < read.size() && i < boxes.size(); i++) { int[] b = boxes.get(i); if (b == null || !isX(read.get(i))) continue;
            if (cx(b) > w * 0.6f && (priceY < 0 || (cy(b) < priceY && priceY - cy(b) < w * 0.4f))) { best = b; break; } }
        int[] out = null;
        if (best != null) out = new int[]{cx(best), cy(best)};
        else for (int i = 0; i < read.size() && i < boxes.size() && out == null; i++) { int[] b = boxes.get(i); if (b != null && CAT.matcher(read.get(i)).find() && b[0] < w / 2) out = new int[]{Math.round(w * 0.853f), cy(b)}; }
        if (out != null && acc != null && inside(acc, out[0], out[1], Math.round(w * 0.02f))) return null; // nunca recusa tocando no aceitar
        return out;
    }
    private static int cx(int[] b) { return (b[0] + b[2]) / 2; } private static int cy(int[] b) { return (b[1] + b[3]) / 2; }
    private static boolean inside(int[] r, int x, int y, int m) { return x >= r[0] - m && x <= r[2] + m && y >= r[1] - m && y <= r[3] + m; }
    private static final Pattern XLABEL = Pattern.compile("(?i)^\\s*(x|✕|×|fechar|recusar|dispensar|ignorar|rejeitar|close|dismiss|decline|reject|pass)\\s*$");
    private static AccessibilityNodeInfo findX(AccessibilityNodeInfo n, int depth) {
        if (n == null || depth > 30) return null;
        CharSequence t = n.getText(), d = n.getContentDescription();
        boolean label = (t != null && XLABEL.matcher(t).matches()) || (d != null && XLABEL.matcher(d).matches());
        if (label) { AccessibilityNodeInfo c = n; int up = 0; while (c != null && !c.isClickable() && up < 3) { AccessibilityNodeInfo p = c.getParent(); if (c != n) c.recycle(); c = p; up++; } if (c != null && c.isClickable()) return c == n ? AccessibilityNodeInfo.obtain(n) : c; }
        for (int i = 0; i < n.getChildCount(); i++) { AccessibilityNodeInfo ch = n.getChild(i); if (ch == null) continue; AccessibilityNodeInfo r = findX(ch, depth + 1); ch.recycle(); if (r != null) return r; }
        return null;
    }
    /** 5.167: aperta o X do cartão pela acessibilidade (ACTION_CLICK), em qualquer janela do Uber: primeiro o botão com nome de fechar/recusar,
     *  senão o menor botão clicável que fica no ponto do X. Nunca um botão grande nem com "aceitar"/"interesse". Devolve a descrição ou null. */
    static String clickXNode(CopilotService s, int x, int y) {
        try {
            android.util.DisplayMetrics dm = s.getResources().getDisplayMetrics();
            for (android.view.accessibility.AccessibilityWindowInfo w : s.getWindows()) {
                AccessibilityNodeInfo root = w.getRoot(); if (root == null) continue;
                try {
                    if (!isUber(root.getPackageName())) continue;
                    AccessibilityNodeInfo n = findX(root, 0);
                    if (n == null) n = smallestClickableAt(root, x, y, dm.widthPixels * 0.3f, dm.heightPixels * 0.12f, 0);
                    if (n == null) continue;
                    android.graphics.Rect b = new android.graphics.Rect(); n.getBoundsInScreen(b);
                    String d = String.valueOf(n.getClassName()).replaceAll(".*\\.", "") + " \"" + (n.getContentDescription() != null ? n.getContentDescription() : n.getText() != null ? n.getText() : "") + "\" " + b.toShortString();
                    boolean ok = n.performAction(AccessibilityNodeInfo.ACTION_CLICK); n.recycle();
                    return ok ? d : null;
                } finally { root.recycle(); }
            }
        } catch (Throwable ignored) { }
        return null;
    }
    private static AccessibilityNodeInfo smallestClickableAt(AccessibilityNodeInfo n, int x, int y, float maxW, float maxH, int depth) {
        if (n == null || depth > 40) return null;
        android.graphics.Rect b = new android.graphics.Rect(); n.getBoundsInScreen(b);
        if (!b.contains(x, y)) return null;
        for (int i = 0; i < n.getChildCount(); i++) { AccessibilityNodeInfo ch = n.getChild(i); if (ch == null) continue; AccessibilityNodeInfo r = smallestClickableAt(ch, x, y, maxW, maxH, depth + 1); if (r != ch) ch.recycle(); if (r != null) return r; }
        CharSequence t = n.getText(), d = n.getContentDescription(); String lbl = Receipt99.normalized((t == null ? "" : t) + " " + (d == null ? "" : d));
        if (n.isClickable() && b.width() <= maxW && b.height() <= maxH && !lbl.contains("aceitar") && !lbl.contains("interesse")) return AccessibilityNodeInfo.obtain(n);
        return null;
    }
    /** 5.167: para o diagnóstico: quantos itens a janela do Uber mostra para a acessibilidade e os clicáveis (o X está entre eles?). */
    static String cardNodes(CopilotService s) {
        StringBuilder b = new StringBuilder();
        try { for (android.view.accessibility.AccessibilityWindowInfo w : s.getWindows()) { AccessibilityNodeInfo root = w.getRoot(); if (root == null) continue;
            try { if (!isUber(root.getPackageName())) continue; android.graphics.Rect r = new android.graphics.Rect(); w.getBoundsInScreen(r); b.append("janela ").append(r.toShortString()).append(": "); dumpClickable(root, b, 0); } finally { root.recycle(); } } } catch (Throwable ignored) { }
        return b.length() == 0 ? "nenhuma janela do Uber legível" : b.length() > 600 ? b.substring(0, 600) : b.toString();
    }
    private static void dumpClickable(AccessibilityNodeInfo n, StringBuilder b, int depth) {
        if (n == null || depth > 40 || b.length() > 600) return;
        if (n.isClickable()) { android.graphics.Rect r = new android.graphics.Rect(); n.getBoundsInScreen(r); CharSequence d = n.getContentDescription(), t = n.getText(); b.append(String.valueOf(n.getClassName()).replaceAll(".*\\.", "")).append('"').append(d != null ? d : t != null ? t : "").append('"').append(r.toShortString()).append("; "); }
        for (int i = 0; i < n.getChildCount(); i++) { AccessibilityNodeInfo ch = n.getChild(i); if (ch == null) continue; dumpClickable(ch, b, depth + 1); ch.recycle(); }
    }
    /** 5.166: o tipo do botão do cartão (radar "Tenho interesse" ou chamada "Aceitar"). */
    public static String buttonKind(String text) { String n = Receipt99.normalized(text == null ? "" : text); return n.contains("tenho interesse") ? "radar" : n.contains("aceitar") ? "chamada" : "?"; }
    /** 5.166: para o diagnóstico, as janelas na tela quando a leitura não achou o Uber. */
    static String windowsDesc(CopilotService s) {
        StringBuilder b = new StringBuilder();
        try { for (android.view.accessibility.AccessibilityWindowInfo w : s.getWindows()) { android.graphics.Rect r = new android.graphics.Rect(); w.getBoundsInScreen(r); String pkg = Olhos.dono(w); if (pkg == null) pkg = "?";
            CharSequence t = android.os.Build.VERSION.SDK_INT >= 24 ? w.getTitle() : null; b.append(pkg).append('/').append(t == null ? "" : t).append(" t").append(w.getType()).append(w.isActive() ? " ativa" : "").append(' ').append(r.width()).append('x').append(r.height()).append("; "); } } catch (Throwable ignored) { }
        return b.length() > 400 ? b.substring(0, 400) : b.toString();
    }
    static void tapAt(CopilotService s, int x, int y) { tapAt(s, x, y, 90); }
    static void tapAt(final CopilotService s, final int x, final int y, long ms) {
        try { android.graphics.Path p = new android.graphics.Path(); p.moveTo(x, y);
            s.dispatchGesture(new android.accessibilityservice.GestureDescription.Builder().addStroke(new android.accessibilityservice.GestureDescription.StrokeDescription(p, 0, ms)).build(), new android.accessibilityservice.AccessibilityService.GestureResultCallback() {
                @Override public void onCancelled(android.accessibilityservice.GestureDescription g) { Trail.log(s.getFilesDir(), "uber", "o Android cancelou o toque em " + x + "," + y); }
            }, null);
        } catch (Throwable ignored) { }
    }
    static void tapAtOld(CopilotService s, int x, int y) {
        try { android.graphics.Path p = new android.graphics.Path(); p.moveTo(x, y); s.dispatchGesture(new android.accessibilityservice.GestureDescription.Builder().addStroke(new android.accessibilityservice.GestureDescription.StrokeDescription(p, 0, 60)).build(), null, null); } catch (Throwable ignored) { }
    }
    /** 5.169: fala a oferta do Uber (valor, R$/km, veredito), uma vez por cartão. Ajustes desliga. */
    public static final String PREF_VOZ = "uber_voz";
    private static volatile String spokenKey = ""; private static volatile long spokenAt;
    /** 5.172 (Eric, 10/12 00:19: "no Uber me avisa das corridas grandes: a partir de R$20 pagando R$2 o km rodado; o restante não precisa"):
     *  só fala o corridão. Pura (testada). */
    public static final String PREF_ALERTA_MIN = "uber_alerta_min", PREF_ALERTA_RATE = "uber_alerta_rate";
    public static final int ALERTA_MIN_DEFAULT = 1000, ALERTA_RATE_DEFAULT = 250; // 5.235 (23/12 18:59): R$2,50/km, e abaixo de R$10 só a R$3,50/km (cor()) • 5.224 (Eric, 20/12 12:33: "corrida boa do Uber: acima de R$2,80 e acima de R$13 pra te falar"); era R$15 a R$2 (5.181)
    /** 5.224: amarelo ("dou uma olhada") a partir de R$2,20/km rodado; abaixo disso vermelho. */
    public static final String PREF_AMARELO = "uber_amarelo_rate"; public static final int AMARELO_DEFAULT = 220;
    public static final int VERDE = 2, AMARELO = 1, VERMELHO = 0;
    /** Pura: cor do cartão do Uber. Verde = R$10+ e R$2,50/km rodado, ou abaixo de R$10 a R$3,50/km; amarelo = R$2,20/km+; vermelho = o resto. */
    public static int cor(long cents, double kmRodado, long minCents, long rateCents, long amareloRate) {
        if (!(kmRodado > 0) || cents <= 0) return VERMELHO; if (corridao(cents, kmRodado, minCents, rateCents)) return VERDE;
        if (minCents <= Negocia99.REGUA_MIN_CENTS && cents < Negocia99.REGUA_MIN_CENTS && Negocia99.reguaOk(cents, kmRodado)) return VERDE; /* 5.235: corridinha a R$3,50/km */ return cents >= kmRodado * amareloRate - 1e-6 ? AMARELO : VERMELHO;
    }
    /** 5.224: uma vez, leva os avisos pro novo padrão (R$13 e R$2,80/km). */
    public static void migrar5224(android.content.SharedPreferences sp) {
        try { if (!sp.getBoolean("uber_alerta_v5224", false)) sp.edit().putBoolean("uber_alerta_v5224", true).putBoolean("uber_alerta_v5181", true).putInt(PREF_ALERTA_MIN, ALERTA_MIN_DEFAULT).putInt(PREF_ALERTA_RATE, ALERTA_RATE_DEFAULT).putInt(PREF_AMARELO, AMARELO_DEFAULT).apply();
            if (!sp.getBoolean("uber_alerta_v5235", false)) sp.edit().putBoolean("uber_alerta_v5235", true).putInt(PREF_ALERTA_MIN, ALERTA_MIN_DEFAULT).putInt(PREF_ALERTA_RATE, ALERTA_RATE_DEFAULT).apply(); } catch (Throwable ignored) { } // 5.235: R$10 e R$2,50/km
    }
    public static boolean corridao(long cents, double kmRodado, long minCents, long rateCents) { return cents >= minCents && kmRodado > 0 && cents / kmRodado >= rateCents - 1e-6; }
    /** 5.185 (Eric, 10/12 15:29: "R$14 em uns 5 km, passageiro perto, R$2,70 o km: esse tipo de corrida é boa também"): curtinha que paga muito. Pura. */
    /** 5.192 (Eric, 11/12 18:29: "corridinha de R$13 pra andar 4 km é excelente... acima de R$10 e acima de R$2,10 o km rodado é só falar"): R$2,50 → R$2,10 (ajustável). */
    public static final int CURTA_MIN = 1000, CURTA_RATE = 240; // 5.194 (Eric, 11/12 18:34: "corridinha até R$15: a partir de R$2,40 o km rodado já pode falar")
    public static final String PREF_CURTA_RATE = "uber_curta_rate";
    public static boolean boa(long cents, double kmRodado, long minCents, long rateCents) { return boa(cents, kmRodado, minCents, rateCents, CURTA_RATE); }
    public static boolean boa(long cents, double kmRodado, long minCents, long rateCents, long curtaRate) { return corridao(cents, kmRodado, minCents, rateCents) || corridao(cents, kmRodado, CURTA_MIN, curtaRate); }
    /** 5.232: "Alerta: X" nas ofertas que não ganham "Pode aceitar". Com passageiro no carro não fala. */
    private static void falaRisco(CopilotService s, Uber.Offer o, int cor, String key, long now) {
        try { RiscoMetro.Alerta al = RiscoMetro.alerta(s, o.text, now); String f = RiscoMetro.fala(al, cor); if (f == null) return; f += BairroBom.junto(al, BairroBom.nome(s, o.text)); // 5.234
           
            spokenKey = key; spokenAt = now; Trail.log(s.getFilesDir(), "uber", "voz: " + f + " • " + reais(o.cents)); buzz(s); if (al.lugar) { perigo(s, f, now); } else speak(s, f); } catch (Throwable ignored) { }
    }
    /** 5.245: perigo fala alto e, se a oferta continua na tela 4 s depois, fala mais uma vez. */
    private static volatile long riscoAt; private static volatile String riscoFala;
    private static void perigo(CopilotService s, String f, long now) { riscoAt = now; riscoFala = f; guardaRuim(f, now); Voz.perigo(s, f); }
    /** 5.259: se ele aceitar mesmo assim (não ouviu, ou o nome escrito enganou), avisa uma vez, a tempo de cancelar. */
    private static volatile String ruim; private static volatile long ruimAt, ruimCents;
    private static void guardaRuim(String f, long now) { ruim = f; ruimAt = now; Uber.Offer o = revO; ruimCents = o == null ? -1 : o.cents; }
    /** Pura. */
    public static String fraseAceitou(String f, long cents, long centsRuim, long haMs) { if (f == null || cents <= 0 || cents != centsRuim || haMs < 0 || haMs > 90_000L) return null; return "Atenção! Tu aceitou corrida pra lugar ruim: " + f.replaceFirst("^Alerta[^:]*: ", "").replaceFirst("\\. Destino bom.*", "") + ". Ainda dá pra cancelar"; }
    static void aceitouRuim(final android.content.Context c, long cents) { try { final String f = fraseAceitou(ruim, cents, ruimCents, System.currentTimeMillis() - ruimAt); if (f == null) return; ruim = null; riscoFala = null; Trail.log(c.getFilesDir(), "uber", "voz: " + f); Voz.perigo(c, f); } catch (Throwable ignored) { } }
    static void lembraRisco(CopilotService s) {
        try { long now = System.currentTimeMillis(); String f = riscoFala; if (f == null || !lembrar(riscoAt, false, now)) return; riscoFala = null; if (Uber.busyOther(s, now)) return;
            Trail.log(s.getFilesDir(), "uber", "2º alerta de perigo: a oferta continua na tela"); buzz(s); Voz.perigo(s, f); } catch (Throwable ignored) { }
    }
    /** 5.245: preço ou km não lido: a oferta era ignorada e o alerta também. Agora o lugar perigoso fala mesmo assim (uma vez a cada 30 s por lugar). */
    private static volatile String semPrecoFoi = ""; private static volatile long semPrecoAt;
    static void alertaSemPreco(CopilotService s, String joined) {
        try { long now = System.currentTimeMillis(); if (!sobre() && !uberVisible(s) || Uber.busyOther(s, now)) return; RiscoMetro.Alerta al = RiscoMetro.alerta(s, joined.replace(" | ", " "), now); if (al == null || !al.forte || !al.lugar) return;
            String k = al.nomes.toString(); if (k.equals(semPrecoFoi) && now - semPrecoAt < 30_000L || now - ruimAt < 12_000L) return; /* 5.259: a mesma oferta não muda de resposta */ semPrecoFoi = k; semPrecoAt = now;
            Trail.log(s.getFilesDir(), "uber", "voz (sem preço lido): Alerta: " + al.motivo); buzz(s); Voz.perigo(s, "Alerta: " + al.motivo); } catch (Throwable ignored) { }
    }
    /** 5.245: botão "Testar os alertas" (Início → Porto Alegre): passa ofertas de mentira pelo mesmo caminho das de verdade. */
    public static final String[] TESTE = {
            "2 Comfort Exclusivo\nR$ 30,00\n4 min 1.2 km\n★ 4,96 (853)\nAvenida Ipiranga, Partenon,\nPorto Alegre\nVerificado\n12 minutos 4.4 km\nEstrada João Antônio da Silveira, 900, Restinga,\nPorto Alegre\nAceitar",
            "2 Black Exclusivo\nR$ 32,00\n4 min 1.3 km\n★ 4,96 (853)\nRua Malgaxe, Vila Ipiranga,\nPorto Alegre\nVerificado\n12 minutos 4.7 km\nR. Dr. Barbosa Gonçalves, 10, Bela Vista,\nPorto Alegre\nAceitar",
            "2 Comfort Exclusivo\nR$ 31,00\n4 min 1.1 km\n★ 5,00 (7)\nRua Padre Chagas, 300, Moinhos de Vento,\nPorto Alegre\n12 minutos 4.9 km\nAv. Carlos Gomes, 300, Boa Vista,\nPorto Alegre\nAceitar" };
    public static Uber.Offer ofertaTeste(int i) { double[] f = parse(java.util.Arrays.asList(TESTE[i].split("\n"))); if (f == null) return null; Uber.Offer o = new Uber.Offer(); o.cents = Math.round(f[0] * 100); o.pickupKm = f[1]; o.tripKm = f[2]; o.text = Receipt99.normalized(TESTE[i]).replace('\n', ' '); return o; }
    /** null = começou; senão, por que não dá pra testar agora. */
    public static String testar() {
        final CopilotService s = CopilotService.instance; if (s == null) return "O app não está ligado na Acessibilidade: SEM alerta nenhum. Ligue antes de rodar.";
        if (Uber.busyOther(s, System.currentTimeMillis())) return "Tem corrida aberta no Rota ou na 99. Termine a corrida e teste de novo.";
        if (!Store.prefs(s).getBoolean(PREF_VOZ, true)) return "O aviso do Uber está desligado nos Ajustes.";
        Trail.log(s.getFilesDir(), "uber", "teste dos alertas (botão)");
        for (int i = 0; i < TESTE.length; i++) { final int k = i; main().postDelayed(() -> { try { spokenKey = ""; Uber.Offer o = ofertaTeste(k); if (o != null) sayOffer(s, o, Uber.LEAVE); verdeLembrou = true; riscoFala = null; } catch (Throwable ignored) { } }, i * 8000L); }
        main().postDelayed(() -> AlertaApps.testar(s), TESTE.length * 8000L); // 5.249: a 99 também
        return null;
    }
    /** 5.233: "Bairro bom: X" no amarelo, pelo destino. Se o alerta de risco falou, não fala. */
    private static void falaBom(CopilotService s, Uber.Offer o, int cor, String key, long now) {
        try { String f = BairroBom.fala(BairroBom.nome(s, o.text), RiscoMetro.alerta(s, o.text, now), o.cents, o.km()); if (f == null) f = BairroBom.mesmoBarata(BairroBom.nome(s, o.text), RiscoMetro.alerta(s, o.text, now)); if (f == null) f = deDia(RiscoMetro.alerta(s, o.text, now)); if (f == null) return; // 5.255; 5.259: toda oferta lida tem resposta
            spokenKey = key; spokenAt = now; Trail.log(s.getFilesDir(), "uber", "voz: " + f + " • " + reais(o.cents)); speak(s, f); } catch (Throwable ignored) { }
    }
    /** 5.259. Pura: lugar que só serve de dia, e é de dia. */
    public static String deDia(RiscoMetro.Alerta al) { return al == null || al.forte || !al.lugar || al.duvida ? null : al.motivo.endsWith(RiscoMetro.MENOS) ? "Menos pior: " + al.motivo.replace(RiscoMetro.MENOS, "") + ". Deixa e sai. Paga pouco" : al.motivo.endsWith(RiscoMetro.MEDIO) ? "Lugar médio: " + al.motivo.replace(RiscoMetro.MEDIO, "") + ". Deixa e sai. Paga pouco" : !al.motivo.contains("(só de dia)") ? null : "Agora de dia pode: " + al.motivo.replace(" (só de dia)", "") + ". Paga pouco"; }
    /** 5.234: a oferta só era avaliada na 1ª leitura da imagem; se o endereço ainda não tinha saído, o bairro (bom ou perigoso) nunca era visto.
     *  Nas leituras seguintes da MESMA oferta, se agora apareceu, fala e redesenha o cartão. Uma vez por oferta. */
    private static volatile Uber.Offer revO;
    /** Pura: 2 = apareceu lugar perigoso, 1 = apareceu bairro bom, 0 = nada novo. */
    public static int novidade(RiscoMetro.Alerta antes, String bomAntes, RiscoMetro.Alerta agora, String bomAgora) {
        if (agora != null && agora.lugar && agora.forte && !(antes != null && antes.nomes.containsAll(agora.nomes))) return 2; // 5.245: a busca já alertada não esconde o destino
        return bomAgora != null && bomAntes == null && !(agora != null && agora.forte) ? 1 : 0;
    }
    private static final java.util.Set<String> revVistos = new java.util.HashSet<>();
    static void rever(CopilotService s, String text) {
        try { Uber.Offer o = revO; if (o == null) return; long now = System.currentTimeMillis(); boolean voz = Store.prefs(s).getBoolean(PREF_VOZ, true);
            String t = Receipt99.normalized(text).replace('\n', ' '); RiscoMetro.Alerta antes = RiscoMetro.alerta(s, o.text, now), agora = RiscoMetro.alerta(s, t, now); int nv = novidade(antes, BairroBom.nome(s, o.text), agora, BairroBom.nome(s, t));
            if (nv == 0 || nv == 1 && !voz) return; if (nv == 2 && !revVistos.addAll(agora.nomes)) return; // 5.245: cada lugar perigoso uma vez por oferta
            if (Uber.busyOther(s, now)) return; o.text = t; android.content.SharedPreferences sp = Store.prefs(s);
            int cr = cor(o.cents, o.km(), sp.getInt(PREF_ALERTA_MIN, ALERTA_MIN_DEFAULT), sp.getInt(PREF_ALERTA_RATE, ALERTA_RATE_DEFAULT), sp.getInt(PREF_AMARELO, AMARELO_DEFAULT)); String key = o.cents + "|" + Math.round(o.km() * 10);
            offerCard(s, o, cr == VERDE, false); if (nv == 2) { verdeLembrou = true; falaRisco(s, o, cr, key, now); } else falaBom(s, o, cr, key, now);
        } catch (Throwable ignored) { }
    }
    static void sayOffer(CopilotService s, Uber.Offer o, int decision) {
        try {
            android.content.SharedPreferences sp = Store.prefs(s);
            migrar5224(sp); // 5.224
            if (!sp.getBoolean("uber_alerta_v5181", false)) { android.content.SharedPreferences.Editor e = sp.edit().putBoolean("uber_alerta_v5181", true); if (sp.getInt(PREF_ALERTA_MIN, ALERTA_MIN_DEFAULT) == 2000) e.putInt(PREF_ALERTA_MIN, 1500); e.apply(); } // 5.181: R$20 → R$15
            String key = o.cents + "|" + Math.round(o.km() * 10); long now = System.currentTimeMillis();
            if (!sp.getBoolean(PREF_VOZ, true)) { RiscoMetro.Alerta p = RiscoMetro.alerta(s, o.text, now); if (p != null && p.forte && p.lugar && !Uber.busyOther(s, now) && !(key.equals(spokenKey) && now - spokenAt < 20_000L)) { offerCard(s, o, false, false); falaRisco(s, o, VERMELHO, key, now); } return; } // 5.245: aviso de corrida desligado não desliga o de perigo
            if (key.equals(spokenKey) && now - spokenAt < 20_000L) return;
            boolean emCorrida = false; try { emCorrida = Uber.busyOther(s, now); } catch (Throwable ignored) { } // 5.192: a próxima corrida do próprio Uber (no fim da viagem) também fala
            int cr = cor(o.cents, o.km(), sp.getInt(PREF_ALERTA_MIN, ALERTA_MIN_DEFAULT), sp.getInt(PREF_ALERTA_RATE, ALERTA_RATE_DEFAULT), sp.getInt(PREF_AMARELO, AMARELO_DEFAULT));
            final boolean cb = cr != VERDE && !emCorrida && Uber.boaComBonus(o); if (cb) cr = VERDE; // 5.273
            if (cr != VERDE) { // 5.224: só R$13+ e R$2,80/km (a corridinha mais barata não é mais "boa")
                Trail.log(s.getFilesDir(), "uber", "sem aviso (não é corridão): " + reais(o.cents));
                if (o.km() > 0) offerCard(s, o, false, emCorrida); // 5.189: o cartão de antes (que funcionava), em todas as ofertas
                if (!emCorrida) falaRisco(s, o, cr, key, now); // 5.232
                if (!emCorrida) falaBom(s, o, cr, key, now); // 5.233
                return;
            }
            if (emCorrida) return; // em corrida: nem avisa
            if (Filtros.block(o.pickupKm, o.km(), o.cents) != null) { offerCard(s, o, false, false); falaRisco(s, o, cr, key, now); return; } // "Só perto" ligado; 5.232: o alerta de lugar fala mesmo assim
            try { String lst = Alertas.blockReason(o.text); if (lst != null && !Alertas.passes(o.cents, o.cents / 100.0 / o.km(), Alertas.minCents(), Alertas.rateCents())) { offerCard(s, o, false, false); falaRisco(s, o, cr, key, now); return; } } catch (Throwable ignored) { } // local da lista/área rosa: R$2,80/km
            spokenKey = key; spokenAt = now;
            long rk0 = Math.round(o.cents / o.km());
            RiscoMetro.Alerta al = RiscoMetro.alerta(s, o.text, now); String risco = al != null && al.forte ? al.motivo : null; // 5.229 (Eric, 20/12 20:14: "em vez de falar aceita, falar alerta")
            StringBuilder c = new StringBuilder(risco != null ? "Alerta: " + risco : "Uber boa, aceita"); // 5.273 (Eric, 31/12 06:49: "Uber boa, aceita. Coisas bem rápidas") • 5.194 (Eric, 11/12 18:34: "não precisa nem falar muito, é só falar pode aceitar"): o valor fica no cartão
            if (al != null && al.duvida && risco == null) c = new StringBuilder("Paga bem, mas confira o endereço"); /* 5.252 */ else
            { String bom = BairroBom.nome(s, o.text); if (risco == null) { if (bom != null) { /* 5.273: o bairro bom fica só no cartão */ } else if (al != null && al.motivo.endsWith(RiscoMetro.MEDIO)) c.append(". Lugar médio, deixa e sai: ").append(al.motivo.replace(RiscoMetro.MEDIO, "")); /* 5.260 */ else if (al != null && al.motivo.endsWith(RiscoMetro.MENOS)) c.append(". Menos pior, deixa e sai: ").append(al.motivo.replace(RiscoMetro.MENOS, "")); /* 5.261 */ } else c.append(BairroBom.junto(al, bom)); } // 5.233/5.234
            offerCard(s, o, true, false); notifyGood(s, o, rk0, risco); // 5.189
            Trail.log(s.getFilesDir(), "uber", "aviso de corridão: " + reais(o.cents) + " • " + reais(rk0) + "/km" + (risco != null ? " • ALERTA: " + risco : ""));
            verdeAt = now; verdeLembrou = risco != null; // 5.238: com alerta de risco não insiste
            buzz(s); if (risco != null && al.lugar) perigo(s, c.toString(), now); else speak(s, c.toString());
            if (true) return;
            long rk = o.km() > 0 ? Math.round(o.cents / o.km()) : 0;
            int v = verdict(o.cents / 100.0, o.km(), Negocia99.minNow(), rateNow());
            String veredito = decision == Uber.ACCEPT ? "boa" : v == 1 ? "no limite" : "não compensa";
            StringBuilder b = new StringBuilder("Uber, ").append(reais(o.cents));
            if (rk > 0) b.append(", ").append(reais(rk)).append(" por quilômetro");
            try { String dest = VoltaCentro.destName(o.text); if (dest != null && !dest.isEmpty()) b.append(", ").append(dest); } catch (Throwable ignored) { }
            b.append(". ").append(veredito);
            speak(s, b.toString());
        } catch (Throwable ignored) { }
    }
    /** 5.169: "doze reais" / "doze e cinquenta" para a voz. */
    public static String reais(long cents) {
        long r = cents / 100, c = cents % 100;
        return c == 0 ? r + " rea" + (r == 1 ? "l" : "is") : r + " e " + (c < 10 ? "zero " + c : "" + c);
    }
    static volatile boolean ttsReady; static volatile String pendingSay;
    /** 5.180 (Eric, 10/12 07:34: "tocou 2 vezes e ele não me alertou"; o celular fica no vibrar): o corridão também vibra (3 toques longos). */
    static void buzz(CopilotService s) {
        try { android.os.Vibrator v = (android.os.Vibrator) s.getSystemService(android.content.Context.VIBRATOR_SERVICE); if (v == null) return;
            long[] pat = {0, 450, 180, 450, 180, 650};
            if (android.os.Build.VERSION.SDK_INT >= 26) v.vibrate(android.os.VibrationEffect.createWaveform(pat, -1)); else v.vibrate(pat, -1); } catch (Throwable ignored) { }
    }
    /** 5.190: fala pela mesma voz do app (sobe o volume a 20% só para falar e depois volta para 0). */
    static void speak(CopilotService s, String what) { try { Voz.say(s, what, true); } catch (Throwable ignored) { } }
    private static android.widget.TextView text(CopilotService s, String t, int sp, boolean bold) { android.widget.TextView v = new android.widget.TextView(s); v.setText(t); v.setTextSize(sp); v.setTextColor(0xFFFFFFFF); if (bold) v.setTypeface(android.graphics.Typeface.DEFAULT_BOLD); return v; }
    /** 5.181 (Eric, 10/12 09:02: "ou aparecer os cartões em verde"): faixa verde pequena no alto (não cobre o Aceitar do Uber, não pega toque), some em 12 s. */
    private static android.widget.TextView bannerView;
    /** 5.187: a faixa era criada na linha da leitura da imagem (sem Looper) e o Android recusava em silêncio: nunca apareceu. Agora vai para a linha da tela. */
    static void banner(final CopilotService s, final Uber.Offer o, final long rk, final boolean good) {
        if (android.os.Looper.myLooper() != android.os.Looper.getMainLooper()) { new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> banner(s, o, rk, good)); return; }
        if (good) notifyGood(s, o, rk);
        try {
            final android.view.WindowManager w = (android.view.WindowManager) s.getSystemService(android.content.Context.WINDOW_SERVICE);
            final float d = s.getResources().getDisplayMetrics().density;
            if (bannerView != null) try { w.removeView(bannerView); } catch (Throwable ignored) { }
            android.widget.TextView t = new android.widget.TextView(s);
            t.setText(String.format(new Locale("pt", "BR"), (good ? "✓ ACEITA" : "✕ Uber") + "  •  R$ %.2f  •  R$ %.2f/km  •  %.1f km", o.cents / 100.0, rk / 100.0, o.km()));
            t.setTextColor(good ? 0xFF06210F : 0xFFF1F5F9); t.setTextSize(16); t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD); t.setPadding((int) (16 * d), (int) (10 * d), (int) (16 * d), (int) (10 * d));
            android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable(); g.setColor(good ? 0xF04ADE80 : 0xE0B91C1C); g.setCornerRadius(16 * d); t.setBackground(g);
            android.view.WindowManager.LayoutParams lp = new android.view.WindowManager.LayoutParams(-2, -2, android.view.WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                    android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE, android.graphics.PixelFormat.TRANSLUCENT);
            lp.gravity = android.view.Gravity.TOP | android.view.Gravity.CENTER_HORIZONTAL; lp.y = (int) (56 * d);
            bannerView = t; w.addView(t, lp);
            t.postDelayed(() -> { try { w.removeView(t); } catch (Throwable ignored) { } if (bannerView == t) bannerView = null; }, good ? 12_000L : 6_000L);
        } catch (Throwable ignored) { }
    }
    /** 5.189 (Eric, 10/12 21:20: "antes funcionava o cartão; foi alguma coisa que a gente fez"): desde a 5.164 o cartão só aparecia com o
     *  "Uber automático" desligado. Volta o mesmo cartão (o mesmo jeito de desenhar, que sempre funcionou), menor, com o lucro, em toda oferta. */
    /** Pura: o título do cartão. Com alerta forte nunca diz "aceita". */
    public static String titulo(boolean inRide, boolean good, boolean mid, RiscoMetro.Alerta al) {
        boolean forte = al != null && al.forte;
        if (inRide) return "UBER • EM CORRIDA"; if (al != null && al.duvida && !forte) return "UBER • CONFIRA O ENDEREÇO"; if (forte && al.lugar) return "⚠ PERIGO: " + al.motivo.toUpperCase(new Locale("pt", "BR"));
        return good ? forte ? "UBER • PAGA BEM, CUIDADO" : "UBER • BOA ✓  aceita" : mid ? "UBER • NO LIMITE" : "UBER • RUIM ✗";
    }
    static void offerCard(final CopilotService s, final Uber.Offer o, final boolean good, final boolean inRide) {
        final double km = o.km(); final double rate = km > 0 ? o.cents / 100.0 / km : 0;
        double fuel = 0.28; try { fuel = OfferCard.fuelPerKm(s); } catch (Throwable ignored) { }
        final double profit = OfferCard.profit(o.cents / 100.0, km, fuel);
        int am = AMARELO_DEFAULT; try { am = Store.prefs(s).getInt(PREF_AMARELO, AMARELO_DEFAULT); } catch (Throwable ignored) { }
        final boolean mid = !good && km > 0 && o.cents >= km * am - 1e-6; // 5.224 (Eric, 20/12: "acima de 2,20 aparece um amarelo, abaixo de 2,20 vermelho")
        RiscoMetro.Alerta al = null; try { al = RiscoMetro.alerta(s, o.text, System.currentTimeMillis()); } catch (Throwable ignored) { } // 5.229
        String risco = al == null ? null : (al.forte ? "ALERTA: " : "") + al.motivo;
        String bom = BairroBom.nome(s, o.text); // 5.233
        final boolean perigo = al != null && al.forte && al.lugar, suspeito = al != null && al.forte && !al.lugar; // 5.245: corrida que paga bem pra lugar perigoso saía verde, escrito "BOA ✓ aceita"
        final String head = titulo(inRide, good, mid, al) + (risco != null && !perigo ? "  ⚠ " + risco.toUpperCase(new Locale("pt", "BR")) : "") + (bom != null ? "  ★ " + bom.toUpperCase(new Locale("pt", "BR")) : "");
        final String line = String.format(new Locale("pt", "BR"), "R$ %.2f • %.1f km • R$ %.2f/km", o.cents / 100.0, km, rate);
        final String rule = String.format(new Locale("pt", "BR"), "lucro R$ %.2f • busca %.1f + viagem %.1f km", Double.isNaN(profit) ? 0 : profit, o.pickupKm, o.tripKm);
        final int color = inRide ? 0xF0475569 : perigo ? 0xF07B1FA2 : good && (suspeito || al != null && al.duvida) ? 0xF0B7791F : good ? 0xF02E7D32 : mid ? 0xF0B7791F : 0xF0C62828;
        main().post(() -> {
            try {
                float d = s.getResources().getDisplayMetrics().density;
                if (view == null) {
                    wm = (android.view.WindowManager) s.getSystemService(android.content.Context.WINDOW_SERVICE);
                    view = new android.widget.LinearLayout(s); view.setOrientation(1);
                    int pad = Math.round(10 * d); view.setPadding(pad + pad / 2, pad, pad + pad / 2, pad);
                    android.view.WindowManager.LayoutParams lp = new android.view.WindowManager.LayoutParams(s.getResources().getDisplayMetrics().widthPixels - Math.round(24 * d), -2, android.view.WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                            android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE, android.graphics.PixelFormat.TRANSLUCENT);
                    lp.gravity = android.view.Gravity.TOP | android.view.Gravity.CENTER_HORIZONTAL; lp.y = Math.round(40 * d);
                    wm.addView(view, lp);
                }
                view.removeAllViews();
                android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable(); bg.setColor(color); bg.setCornerRadius(18 * d); view.setBackground(bg);
                view.addView(text(s, head, good || perigo ? 22 : 17, true)); view.addView(text(s, line, good ? 24 : 19, true)); view.addView(text(s, rule, 13, false));
                final int token = ++gen;
                main().postDelayed(() -> { if (token == gen) hide(); }, good || perigo ? 12000 : 7000);
            } catch (Throwable t) { try { Trail.log(s.getFilesDir(), "uber", "cartão não abriu: " + t); } catch (Throwable ignored) { } }
        });
    }
    /** 5.187: além da faixa, a corrida boa vira uma notificação que aparece no alto (o Android desenha; não depende do app). */
    static final String CH_GOOD = "uber_boa";
    static void notifyGood(CopilotService s, Uber.Offer o, long rk) { notifyGood(s, o, rk, null); }
    static void notifyGood(CopilotService s, Uber.Offer o, long rk, String risco) {
        try {
            android.app.NotificationManager nm = (android.app.NotificationManager) s.getSystemService(android.content.Context.NOTIFICATION_SERVICE); if (nm == null) return;
            if (nm.getNotificationChannel(CH_GOOD) == null) { android.app.NotificationChannel ch = new android.app.NotificationChannel(CH_GOOD, "Corrida boa no Uber", android.app.NotificationManager.IMPORTANCE_HIGH); ch.enableVibration(true); ch.setVibrationPattern(new long[]{0, 450, 180, 450, 180, 650}); nm.createNotificationChannel(ch); }
            String t = String.format(new Locale("pt", "BR"), (risco != null ? "⚠ CUIDADO" : "✓ ACEITA") + " • R$ %.2f • R$ %.2f/km", o.cents / 100.0, rk / 100.0);
            String b = String.format(new Locale("pt", "BR"), "%.1f km rodados (busca %.1f + viagem %.1f)", o.km(), o.pickupKm, o.tripKm); if (risco != null) b = risco + " • " + b;
            android.app.Notification n = new android.app.Notification.Builder(s, CH_GOOD).setSmallIcon(android.R.drawable.star_big_on).setContentTitle(t).setContentText(b)
                    .setCategory(android.app.Notification.CATEGORY_MESSAGE).setAutoCancel(true).setTimeoutAfter(20_000L).setColor(0xFF22C55E).build();
            nm.notify(7701, n);
        } catch (Throwable ignored) { }
    }
    static void hide() { gen++; if (view != null && wm != null) try { wm.removeView(view); } catch (Throwable ignored) { } view = null; }
    private static volatile long prazo; public static final long LEITURA_MAX_MS = 2500; // 5.266
    private static void collect(AccessibilityNodeInfo n, List<String> out, int depth) {
        if (n == null || depth > 30 || out.size() > 300 || android.os.SystemClock.uptimeMillis() > prazo) return;
        CharSequence t = n.getText(), c = n.getContentDescription();
        if (t != null && t.toString().trim().length() > 0) out.add(t.toString().trim());
        else if (c != null && c.toString().trim().length() > 0) out.add(c.toString().trim());
        for (int i = 0; i < n.getChildCount(); i++) { AccessibilityNodeInfo ch = n.getChild(i); if (ch != null) { collect(ch, out, depth + 1); ch.recycle(); } }
    }
    public static synchronized JSONObject diagnostic() {
        JSONObject o = new JSONObject();
        try { o.put("ofertas", new JSONArray(offers)).put("amostras_tela", new JSONArray(samples)).put("leituras_imagem", new JSONArray(ocrSamples)).put("voz_do_android", Voz.estado).put("leitura", estadoLeitura(System.currentTimeMillis())); } catch (Throwable ignored) { }
        return o;
    }
}
