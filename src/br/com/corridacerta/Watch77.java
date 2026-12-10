package br.com.corridacerta;

import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONObject;

/**
 * Lê o valor que o Rota77 mostra na tela inicial (mapa) para conferência do total do dia.
 * Só texto de acessibilidade, só quando o Rota77 está na frente, no máximo a cada 2 s. Nunca envia toques.
 * O valor fica como sugestão em "Editar Rota"; só vira total sozinho se o motorista ligar essa opção.
 */
final class Watch77 {
    private static long last;
    static volatile String sample = "";
    static volatile long lastSeenAt, lastCents = -1;
    private static final Pattern MONEY = Pattern.compile("^r\\$\\s*([0-9]{1,3}(?:\\.[0-9]{3})*,[0-9]{2})$");

    private Watch77() {}

    static void event(CopilotService service, AccessibilityEvent event) {
        CharSequence pkg = event.getPackageName();
        if (pkg == null || !"rota77".equals(Store.platformFor(service, pkg))) return;
        long now = System.currentTimeMillis();
        if (now - last < 2000 || queued) return;
        last = now;
        // 4.42: a leitura do total sai 1,5 s depois do evento, para nunca disputar a linha principal com o aceite
        // (quando a oferta abre, chega uma rajada de eventos e o aceite precisa ler e tocar primeiro).
        queued = true;
        if (main == null) main = new android.os.Handler(android.os.Looper.getMainLooper());
        main.postDelayed(() -> { queued = false; read(service); }, 1500);
    }
    private static android.os.Handler main;
    private static volatile boolean queued;
    private static void read(CopilotService service) {
        long now = System.currentTimeMillis();
        AccessibilityNodeInfo root = null;
        try {
            root = service.getRootInActiveWindow();
            if (root == null || !"rota77".equals(Store.platformFor(service, root.getPackageName()))) return;
            ArrayList<String> lines = new ArrayList<>();
            collect(root, lines, new int[]{0}, 0);
            try { Jornada.saw(service, Conecta.ROTA, lines, now); } catch (Throwable ignored) { } // 5.170
            long cents = homeTotal(lines);
            if (cents < 0) return;
            String joined = String.join(" | ", lines);
            sample = joined.length() > 600 ? joined.substring(0, 600) : joined;
            lastSeenAt = now;
            lastCents = cents;
            Rota77Ledger ledger = Rota77App.ledger(service);
            ledger.officialSeen(cents, now);
            if (!Store.prefs(service).getBoolean("rota77AutoOfficialTotal", false)) return;
            String day = Rota77Ledger.day(now);
            JSONObject old = ledger.dailyTotal(day);
            if (old == null && cents < ledger.production(now, null).optLong("counted_cents")) {
                Trail.log(service.getFilesDir(), "rota77", "tela inicial mostrou valor menor que as corridas finalizadas hoje; ignorado");
                return;
            }
            if (old == null) {
                // Logo depois da meia-noite a tela pode ainda mostrar o total de ontem.
                JSONObject yesterday = ledger.dailyTotal(Rota77Ledger.day(now - 86400000L));
                if (yesterday != null && yesterday.optLong("cents") == cents && cents > 0) return;
                ledger.dailyTotal(day, cents, now, "tela inicial do Rota77 (automático)");
            } else if (cents > old.optLong("cents")) {
                ledger.dailyTotal(day, cents, now, "tela inicial do Rota77 (automático)");
            } else if (cents < old.optLong("cents")) {
                Trail.log(service.getFilesDir(), "rota77", "tela inicial mostrou valor menor que o total salvo; mantido o salvo");
            }
        } catch (Throwable t) {
            Trail.log(service.getFilesDir(), "leitura", "Rota77 tela inicial: " + t);
        } finally {
            if (root != null) root.recycle();
        }
    }

    /**
     * Tela inicial do Rota77: abas "Mapa" e "Corridas", situação "Conectado"/"Desconectado" e um único valor em R$.
     * Devolve centavos ou -1 se a tela não for claramente a inicial.
     */
    static long homeTotal(List<String> lines) {
        boolean map = false, rides = false, online = false;
        long found = -1;
        // 4.37: oferta aberta por cima da tela inicial (botões, R$/km, km, min) não é o total do dia.
        if (Rota77Policy.offerEvidence(lines)) return -1;
        for (String raw : lines) {
            String l = Receipt99.normalized(raw);
            if (l.matches(".*\\b\\d+(?:[.,]\\d+)?\\s*(?:km|min)\\b.*") || l.matches(".*\\b(?:aceitar|recusar|embarque|destino|origem|passageiro)\\b.*")) return -1;
            if (l.equals("mapa")) map = true;
            else if (l.equals("corridas")) rides = true;
            else if (l.equals("conectado") || l.equals("desconectado") || l.equals("conectar") || l.equals("desconectar")) online = true;
            Matcher m = MONEY.matcher(l);
            if (m.matches()) {
                long v;
                try { v = new java.math.BigDecimal(m.group(1).replace(".", "").replace(',', '.')).movePointRight(2).longValueExact(); }
                catch (Exception e) { return -1; }
                if (found >= 0 && found != v) return -1; // mais de um valor: não é a tela inicial simples
                found = v;
            }
        }
        return map && rides && online ? found : -1;
    }

    private static void collect(AccessibilityNodeInfo n, List<String> out, int[] count, int depth) {
        if (n == null || depth > 30 || ++count[0] > 300) return;
        if (n.isVisibleToUser()) {
            CharSequence t = n.getText(), d = n.getContentDescription();
            if (t != null && t.length() > 0) out.add(t.toString());
            else if (d != null && d.length() > 0) out.add(d.toString());
        }
        for (int i = 0; i < n.getChildCount() && count[0] < 300; i++) {
            AccessibilityNodeInfo child = n.getChild(i);
            if (child != null) {
                try { collect(child, out, count, depth + 1); } finally { child.recycle(); }
            }
        }
    }
}
