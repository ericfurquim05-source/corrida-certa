package br.com.corridacerta;

import android.content.Context;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/** 5.274: "minha esposa" = o nome que está na agenda. Aprende quando ele responde "como está na agenda?" e confirma o envio. Só o nome do contato, nunca a mensagem. */
public final class Apelidos {
    private Apelidos() { }
    static final String PREF = "zap_apelidos";
    static Map<String, String> todos(Context c) { HashMap<String, String> m = new HashMap<>(); try { org.json.JSONObject o = new org.json.JSONObject(Store.prefs(c).getString(PREF, "{}")); for (Iterator<String> i = o.keys(); i.hasNext(); ) { String k = i.next(); m.put(k, o.optString(k)); } } catch (Throwable ignored) { } return m; }
    static final String PREF_VEZES = "zap_vezes_5285";
    /** 5.285: com quem ele mais fala (só o nome e quantas vezes), para escolher entre dois "João" sem perguntar. */
    static Map<String, Integer> vezes(Context c) { HashMap<String, Integer> m = new HashMap<>(); try { org.json.JSONObject o = new org.json.JSONObject(Store.prefs(c).getString(PREF_VEZES, "{}")); for (Iterator<String> i = o.keys(); i.hasNext(); ) { String k = i.next(); m.put(k, o.optInt(k)); } } catch (Throwable ignored) { } return m; }
    static synchronized void conta(Context c, String nome) { if (nome == null || nome.isEmpty()) return; try { Map<String, Integer> m = vezes(c); m.merge(nome, 1, Integer::sum); while (m.size() > 200) { String x = null; for (Map.Entry<String, Integer> e : m.entrySet()) if (x == null || e.getValue() < m.get(x)) x = e.getKey(); m.remove(x); } Store.prefs(c).edit().putString(PREF_VEZES, new org.json.JSONObject(m).toString()).apply(); } catch (Throwable ignored) { } }
    static void guarda(Context c, String apelido, String nome) { if (apelido == null || apelido.isEmpty() || nome == null) return; try { Map<String, String> m = todos(c); m.put(apelido, nome); Store.prefs(c).edit().putString(PREF, new org.json.JSONObject(m).toString()).apply(); } catch (Throwable ignored) { } }
}
