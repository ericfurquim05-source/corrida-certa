package br.com.corridacerta;

import android.os.Bundle;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import java.util.List;

/** 5.280 (Eric, 31/12 10:25: "mesmo ele estando na conversa com a pessoa, ele não consegue enviar"): escreve e envia na conversa do WhatsApp que está aberta, sem reabrir nada.
 *  Só aperta enviar com exatamente o texto pedido no campo; se tinha um rascunho, ele volta depois. */
public final class Conversa {
    private Conversa() { }
    static AccessibilityNodeInfo um(AccessibilityNodeInfo r, String id) { List<AccessibilityNodeInfo> l = r == null ? null : r.findAccessibilityNodeInfosByViewId(id); return l == null || l.isEmpty() ? null : l.get(0); }
    private static String pk(AccessibilityNodeInfo r) { return r.getPackageName() + ":id/"; }
    /** A tela de uma conversa (tem o campo de escrever), ou null. */
    static AccessibilityNodeInfo tela(CopilotService s) { try { for (AccessibilityWindowInfo w : s.getWindows()) { if (w.getType() != AccessibilityWindowInfo.TYPE_APPLICATION) continue; AccessibilityNodeInfo r = w.getRoot(); if (r == null || r.getPackageName() == null || !Zap.eh(r.getPackageName().toString())) continue; if (um(r, pk(r) + "entry") != null) return r; } } catch (Throwable ignored) { } return null; }
    /** Com quem é a conversa aberta, ou null. */
    static String titulo(AccessibilityNodeInfo r) { if (r == null) return null; AccessibilityNodeInfo n = um(r, pk(r) + "conversation_contact_name"); CharSequence t = n == null ? null : n.getText(); return t == null || t.toString().trim().isEmpty() ? null : t.toString().trim(); }
    /** Pura: o título da conversa é dessa pessoa? */
    public static boolean mesmo(String titulo, String nome) { if (titulo == null || nome == null) return false; String a = Zap.chave(titulo), b = Zap.chave(nome); if (a.isEmpty() || b.isEmpty()) return titulo.trim().equals(nome.trim()); return a.equals(b); }
    /** Escreve, envia e confere que saiu do campo. */
    static boolean manda(CopilotService s, String t) {
        String rascunho = null; boolean foi = false; try {
            AccessibilityNodeInfo r = tela(s), c = r == null ? null : um(r, pk(r) + "entry"); if (c == null) return false; if (c.getText() != null && c.getText().length() > 0 && !c.isShowingHintText() && !c.getText().toString().trim().equals(t.trim())) rascunho = c.getText().toString();
            if (!poe(c, t)) return false;
            for (int i = 0; i < 25 && !foi; i++) { Thread.sleep(80); r = tela(s); if (r == null) continue; c = um(r, pk(r) + "entry"); AccessibilityNodeInfo b = um(r, pk(r) + "send"); if (c == null || b == null || c.getText() == null || !c.getText().toString().trim().equals(t.trim())) continue; while (b != null && !b.isClickable()) b = b.getParent(); foi = b != null && b.performAction(AccessibilityNodeInfo.ACTION_CLICK); }
            if (foi) { boolean saiu = false; for (int i = 0; i < 20 && !saiu; i++) { Thread.sleep(80); r = tela(s); c = r == null ? null : um(r, pk(r) + "entry"); saiu = c != null && (c.getText() == null || c.isShowingHintText() || !c.getText().toString().trim().equals(t.trim())); } foi = saiu; }
        } catch (Throwable ignored) { } finally { if (rascunho != null) try { AccessibilityNodeInfo r = tela(s); AccessibilityNodeInfo c = r == null ? null : um(r, pk(r) + "entry"); if (c != null) poe(c, rascunho); } catch (Throwable ignored) { } } return foi;
    }
    private static boolean poe(AccessibilityNodeInfo c, String t) { Bundle b = new Bundle(); b.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, t); return c.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, b); }
}
