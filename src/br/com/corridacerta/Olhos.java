package br.com.corridacerta;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 5.266 (Eric, 29/12 20:23: "eu clico e parece que tem um delay gigantesco"; "tá demorando demais para negociar no 99"). O diagnóstico das 20:24 mostrou 269 travadas em
 * 1h30, a pior de 3 min e meio: o app lia a tela da 99, do Uber e do Rota na mesma linha que cuida dos toques e dos botões, e cada leitura espera o outro app responder.
 * Agora cada leitura tem a sua linha (99, Uber, Rota) e os toques da negociação têm outra; a linha principal só desenha a tela e recebe o dedo.
 * E, para saber QUAL app está na tela, não pergunta mais para o app: guarda o dono de cada janela.
 */
public final class Olhos {
    private Olhos() {}
    private static final ConcurrentHashMap<String, Handler> LINHAS = new ConcurrentHashMap<>();
    static Handler linha(String nome) {
        Handler h = LINHAS.get(nome); if (h != null) return h;
        synchronized (LINHAS) { h = LINHAS.get(nome); if (h == null) { HandlerThread t = new HandlerThread("olhos-" + nome); t.start(); h = new Handler(t.getLooper()); LINHAS.put(nome, h); } return h; }
    }
    static Handler noventaENove() { return linha("99"); }
    static Handler uber() { return linha("uber"); }
    static Handler rota() { return linha("rota"); }
    /** Toques e tempos da negociação: nunca esperam uma leitura. */
    static Handler maos() { return linha("maos"); }
    static Handler tela() { Handler h = LINHAS.get("tela"); if (h == null) { h = new Handler(Looper.getMainLooper()); LINHAS.put("tela", h); } return h; }

    // ---------- dono de cada janela ----------
    private static final ConcurrentHashMap<Integer, String> DONO = new ConcurrentHashMap<>(); private static final ConcurrentHashMap<Integer, Long> SEM = new ConcurrentHashMap<>();
    static void aprende(AccessibilityEvent e) { try { if (e.getWindowId() >= 0 && e.getPackageName() != null && e.getEventType() != AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED && e.getEventType() != AccessibilityEvent.TYPE_WINDOWS_CHANGED) guarda(e.getWindowId(), e.getPackageName().toString()); } catch (Throwable ignored) { } }
    private static void guarda(int id, String p) { if (p.isEmpty()) return; if (DONO.size() > 300) DONO.clear(); DONO.put(id, p); SEM.remove(id); }
    /** O pacote do app dono da janela, ou null (janela que o Android não deixa ler: pergunta de novo só depois de 2 s). */
    static String dono(AccessibilityWindowInfo w) {
        int id = w.getId(); String p = DONO.get(id); if (p != null) return p;
        long now = android.os.SystemClock.uptimeMillis(); Long s = SEM.get(id); if (!perguntaDeNovo(s, now)) return null;
        AccessibilityNodeInfo r = null; try { r = w.getRoot(); if (r != null && r.getPackageName() != null) { guarda(id, r.getPackageName().toString()); return DONO.get(id); } } catch (Throwable ignored) { } finally { if (r != null) try { r.recycle(); } catch (Throwable ignored) { } }
        if (SEM.size() > 300) SEM.clear(); SEM.put(id, now); return null;
    }
    /** Pura. */
    public static boolean perguntaDeNovo(Long ultima, long now) { return ultima == null || now - ultima >= 2000L; }
    /** O app da janela ativa, sem esperar resposta dele. */
    static String ativo(CopilotService s) { try { List<AccessibilityWindowInfo> ws = s.getWindows(); if (ws != null) for (AccessibilityWindowInfo w : ws) if (w.isActive()) return dono(w); } catch (Throwable ignored) { } return null; }
    /** Chamado pelo serviço na linha principal: só devolve a tela do Rota (as outras têm leitor próprio). */
    public static AccessibilityNodeInfo raiz(AccessibilityWindowInfo w, CopilotService s) { try { return "rota77".equals(Store.platformFor(s, dono(w))) ? w.getRoot() : null; } catch (Throwable t) { return null; } }
    public static AccessibilityNodeInfo raizAtiva(CopilotService s) { try { return "rota77".equals(Store.platformFor(s, ativo(s))) ? s.getRootInActiveWindow() : null; } catch (Throwable t) { return null; } }

    // ---------- eventos ----------
    private static final ConcurrentHashMap<String, Boolean> NA_FILA = new ConcurrentHashMap<>();
    interface Faz { void com(AccessibilityEvent e); }
    /** Pura: evento que não pode ser juntado com outro (toque, notificação, troca de janela). */
    public static boolean importante(int tipo) { return tipo == AccessibilityEvent.TYPE_VIEW_CLICKED || tipo == AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED || tipo == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED || tipo == AccessibilityEvent.TYPE_WINDOWS_CHANGED; }
    /** Passa o evento para a linha do leitor. Muitos avisos iguais ("a tela mudou") viram um só: quem lê sempre olha a tela de agora. */
    static void passa(String quem, Handler h, AccessibilityEvent e, Faz f) {
        final String k = quem + "|" + e.getPackageName(); final boolean imp = importante(e.getEventType());
        if (!imp && NA_FILA.putIfAbsent(k, Boolean.TRUE) != null) return;
        final AccessibilityEvent c = AccessibilityEvent.obtain(e);
        h.post(() -> { if (!imp) NA_FILA.remove(k); try { f.com(c); } catch (Throwable ignored) { } });
    }
}
