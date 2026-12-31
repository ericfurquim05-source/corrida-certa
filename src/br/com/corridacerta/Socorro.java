package br.com.corridacerta;

import android.accessibilityservice.AccessibilityService;
import android.app.Activity;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.telephony.SmsManager;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/** 5.277 (Eric, 31/12 08:13: "um botãozinho vermelho na tela, tu aperta e ele dispara mensagem para 3 contatos pedindo ajuda, sem barulho nenhum").
 *  SMS e não WhatsApp: sai sem abrir nada na tela e sem precisar de internet. Segurar 3 segundos dispara (31/12 08:35: "pra não dar toque acidental"); não fala, não toca, só vibra curto. Manda a localização de novo por 1 hora. */
public final class Socorro {
    private Socorro() { }
    public static final String PREF_ON = "socorro_botao", PREF_QUEM = "socorro_contatos", PREF_NOME = "socorro_nome", PREF_X = "socorro_x", PREF_Y = "socorro_y"; public static final int MAX = 3; static final long SEGURA_MS = 3000;
    /** Minutos em que manda a localização de novo, contando do disparo (31/12 08:33: "compartilha a localização em tempo real"): mais vezes no começo. */ public static final int[] MINUTOS = {1, 2, 4, 7, 11, 16, 22, 30, 36, 42, 48, 54, 60};
    /** O Android deixa um app mandar 30 SMS em 30 min; passou disso abre uma pergunta NA TELA. O app para antes, para não aparecer nada. */ static final int TETO = 29; private static final java.util.ArrayDeque<Long> MANDADOS = new java.util.ArrayDeque<>();
    /** Pura: cabe mandar mais n agora? */ public static boolean cabe(java.util.Deque<Long> mandados, int n, long now) { while (!mandados.isEmpty() && now - mandados.peekFirst() > 31 * 60_000L) mandados.removeFirst(); return mandados.size() + n <= TETO; }
    private static volatile boolean ativo; private static volatile int vez; private static volatile String estado = "nunca usado"; static boolean ativo() { return ativo; }

    // ---------- contatos ----------
    public static List<String[]> contatos(String json) { ArrayList<String[]> l = new ArrayList<>(); try { JSONArray a = new JSONArray(json == null ? "[]" : json); for (int i = 0; i < a.length() && l.size() < MAX; i++) { JSONObject o = a.getJSONObject(i); if (!o.optString("f").isEmpty()) l.add(new String[]{o.optString("n"), o.optString("f")}); } } catch (Throwable ignored) { } return l; }
    public static String guarda(List<String[]> l) { JSONArray a = new JSONArray(); try { for (String[] c : l) if (a.length() < MAX) a.put(new JSONObject().put("n", c[0]).put("f", c[1])); } catch (Throwable ignored) { } return a.toString(); }
    static List<String[]> contatos(Context c) { return contatos(Store.prefs(c).getString(PREF_QUEM, "[]")); }
    /** Pura: número para SMS (+55...), ou null. */
    public static String numero(String f) { String n = Zap.fone(f); return n == null ? null : "+" + n; }
    static boolean permitido(Context c) { return c.checkSelfPermission("android.permission.SEND_SMS") == PackageManager.PERMISSION_GRANTED; }
    static boolean pronto(Context c) { return permitido(c) && !contatos(c).isEmpty(); }

    // ---------- mensagem ----------
    private static String sem(String s) { return java.text.Normalizer.normalize(s == null ? "" : s, java.text.Normalizer.Form.NFD).replaceAll("[^\\x20-\\x7e]", "").trim(); }
    /** Pura. n = 0 é o pedido; depois são as atualizações. Sem acento: com acento o SMS dobra de tamanho e demora mais. */
    public static String texto(int n, String nome, double lat, double lon, long idadeS, String hora) {
        boolean tem = !Double.isNaN(lat) && !Double.isNaN(lon) && idadeS >= 0; String onde = tem ? String.format(Locale.ROOT, "https://maps.google.com/?q=%.5f,%.5f", lat, lon) + (idadeS > 120 ? " (visto ha " + idadeS / 60 + " min)" : "") : "sem GPS agora", q = sem(nome); if (q.length() > 14) q = q.substring(0, 14).trim();
        return n < 0 ? "Teste do Corrida Certa" + (q.isEmpty() ? "" : " de " + q) + ". NAO e emergencia. Se eu precisar, chega assim: " + onde : n == 0 ? "SOCORRO!" + (q.isEmpty() ? "" : " Aqui e " + q + ".") + " Estou em perigo, preciso de ajuda. Ligue para o 190, nao para mim. " + onde + " " + hora : "SOCORRO" + (q.isEmpty() ? "" : " " + q) + ", estou aqui agora: " + onde + " " + hora;
    }
    private static String agora(Context c, int n) {
        double la = Geo.lat, lo = Geo.lon; long t = Geo.fixAt, now = System.currentTimeMillis();
        try { if (Double.isNaN(la) || now - t > 60_000L) { android.location.LocationManager m = (android.location.LocationManager) c.getSystemService(Context.LOCATION_SERVICE); for (String p : m.getProviders(true)) { android.location.Location l = m.getLastKnownLocation(p); if (l != null && (Double.isNaN(la) || l.getTime() > t)) { la = l.getLatitude(); lo = l.getLongitude(); t = l.getTime(); } } } } catch (Throwable ignored) { }
        return texto(n, Store.prefs(c).getString(PREF_NOME, ""), la, lo, Double.isNaN(la) ? -1 : Math.max(0, (now - t) / 1000), new java.text.SimpleDateFormat("HH:mm", Locale.ROOT).format(new java.util.Date(now)));
    }

    // ---------- disparo ----------
    static void dispara(final Context ctx, String de) {
        final Context c = ctx.getApplicationContext() == null ? ctx : ctx.getApplicationContext(); if (!pronto(c)) { log(c, "não disparou: falta contato ou permissão"); vibra(c, 3); return; } if (ativo) return;
        ativo = true; final int eu = ++vez; log(c, "DISPARADO (" + de + ")"); vibra(c, 1); try { Gravador.comeca(c, "socorro"); } catch (Throwable ignored) { }
        android.os.Handler h = Olhos.linha("socorro"); h.post(() -> manda(c, 0, eu, 0, null)); for (int i = 0; i < MINUTOS.length; i++) { final int n = i + 1; final boolean fim = n == MINUTOS.length; h.postDelayed(() -> { if (eu != vez || !ativo) return; manda(c, n, eu, 0, null); if (fim) { ativo = false; pinta(); } }, MINUTOS[i] * 60_000L); } pinta();
    }
    /** Só para de mandar; não avisa ninguém que está tudo bem (podem ter obrigado ele a parar). */
    static void para(Context c, String de) { if (!ativo) return; ativo = false; vez++; log(c, "parou de mandar (" + de + ")"); vibra(c, 2); pinta(); }
    static void teste(Context c, Runnable fim) { Olhos.linha("socorro").post(() -> manda(c.getApplicationContext(), -1, vez, 0, fim)); }
    private static int codigo = 100;
    /** Manda para todos e tenta de novo os que falharam (sem sinal, por exemplo), até 12 vezes. */
    private static void manda(final Context c, final int n, final int eu, final int tent, final Runnable fim) { manda(c, n, eu, tent, fim, contatos(c)); }
    private static void manda(final Context c, final int n, final int eu, final int tent, final Runnable fim, final List<String[]> quem) {
        final String t = agora(c, n), acao = "br.com.corridacerta.SMS_" + (++codigo); final List<String[]> falta = new ArrayList<>(quem); final java.util.Set<Integer> ruim = new java.util.HashSet<>(); final int[] partes = {0};
        final android.os.Handler h = Olhos.linha("socorro"); final boolean[] acabou = {false}; final BroadcastReceiver[] r = {null};
        final Runnable fecha = () -> { if (acabou[0]) return; acabou[0] = true; try { c.unregisterReceiver(r[0]); } catch (Throwable ignored) { } List<String[]> denovo = new ArrayList<>(); for (int i = 0; i < falta.size(); i++) if (falta.get(i) != null) denovo.add(falta.get(i));
            estado = (n < 0 ? "teste" : n == 0 ? "pedido" : "atualização " + n) + ": " + (quem.size() - denovo.size()) + " de " + quem.size() + " enviados"; log(c, estado + (tent > 0 ? " (tentativa " + (tent + 1) + ")" : "")); if (denovo.isEmpty()) { if (n == 0) vibra(c, 2); if (fim != null) Olhos.tela().post(fim); return; }
            if (n <= 0 && tent < (n < 0 ? 1 : 11) && (n < 0 || eu == vez && ativo)) h.postDelayed(() -> manda(c, n, eu, tent + 1, fim, denovo), 10_000L); else if (fim != null) Olhos.tela().post(fim); };
        try {
            final int[] conta = new int[quem.size()]; r[0] = new BroadcastReceiver() { @Override public void onReceive(Context x, Intent i) { int k = i.getIntExtra("k", -1); if (k < 0 || k >= conta.length) return; if (getResultCode() != Activity.RESULT_OK) ruim.add(k); else if (--conta[k] == 0 && !ruim.contains(k)) falta.set(k, null); if (--partes[0] <= 0) fecha.run(); } };
            IntentFilter f = new IntentFilter(acao); if (android.os.Build.VERSION.SDK_INT >= 33) c.registerReceiver(r[0], f, null, h, 4 /* RECEIVER_NOT_EXPORTED */); else c.registerReceiver(r[0], f, null, h);
            int sub = SmsManager.getDefaultSmsSubscriptionId(); /* dois chips em "perguntar sempre": usa o das ligações, senão o Android abriria uma pergunta na tela */ if (sub < 0) sub = android.telephony.SubscriptionManager.getDefaultVoiceSubscriptionId(); if (sub < 0) sub = android.telephony.SubscriptionManager.getDefaultDataSubscriptionId(); if (sub < 0) sub = android.telephony.SubscriptionManager.getDefaultSubscriptionId(); SmsManager m = android.os.Build.VERSION.SDK_INT >= 31 ? c.getSystemService(SmsManager.class) : SmsManager.getDefault(); if (sub >= 0) m = android.os.Build.VERSION.SDK_INT >= 31 ? m.createForSubscriptionId(sub) : SmsManager.getSmsManagerForSubscriptionId(sub);
            ArrayList<String> p = m.divideMessage(t); if (n > 0 && !cabe(MANDADOS, p.size() * quem.size(), System.currentTimeMillis())) { log(c, "atualização " + n + " pulada: perto do limite de SMS do Android"); try { c.unregisterReceiver(r[0]); } catch (Throwable ignored) { } return; }
            for (int k = 0; k < quem.size(); k++) { conta[k] = p.size(); partes[0] += p.size(); }
            for (int k = 0; k < quem.size(); k++) { ArrayList<PendingIntent> pi = new ArrayList<>(); for (int j = 0; j < p.size(); j++) pi.add(PendingIntent.getBroadcast(c, codigo * 100 + k * 10 + j, new Intent(acao).setPackage(c.getPackageName()).putExtra("k", k), PendingIntent.FLAG_IMMUTABLE)); try { m.sendMultipartTextMessage(quem.get(k)[1], null, p, pi, null); for (int j = 0; j < p.size(); j++) MANDADOS.addLast(System.currentTimeMillis()); } catch (Throwable e) { partes[0] -= p.size(); log(c, "SMS recusado: " + e.getClass().getSimpleName()); } }
            h.postDelayed(fecha, partes[0] <= 0 ? 0 : 40_000L);
        } catch (Throwable e) { log(c, "erro no SMS: " + e); h.post(fecha); }
    }
    private static void vibra(Context c, int n) { try { long[] p = new long[n * 2]; for (int i = 0; i < n; i++) { p[i * 2] = i == 0 ? 0 : 120; p[i * 2 + 1] = 70; } ((android.os.Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE)).vibrate(android.os.VibrationEffect.createWaveform(p, -1)); } catch (Throwable ignored) { } }
    /** Nunca nome nem número. */ private static void log(Context c, String m) { try { Trail.log(c.getFilesDir(), "socorro", m); } catch (Throwable ignored) { } }
    static JSONObject diag(Context c) throws org.json.JSONException { return new JSONObject().put("botao", Store.prefs(c).getBoolean(PREF_ON, false)).put("contatos", contatos(c).size()).put("permissao_sms", permitido(c)).put("ativo", ativo).put("ultimo", estado); }

    // ---------- botão ----------
    private static TextView b; private static WindowManager wm; private static WindowManager.LayoutParams lp; private static Context dono;
    /** Chamado pelo relógio: mostra ou tira o botão. */
    static void confere(final Context c) { if (!(c instanceof AccessibilityService)) return; final boolean quer = Store.prefs(c).getBoolean(PREF_ON, false) && pronto(c); if (quer == (b != null && dono == c)) return; Olhos.tela().post(() -> { try { if (b != null) tira(); if (quer) poe(c); } catch (Throwable t) { tira(); } }); }
    private static void tira() { View v = b; b = null; dono = null; if (v != null) try { wm.removeViewImmediate(v); } catch (Throwable ignored) { } }
    private static void pinta() { Olhos.tela().post(() -> { TextView v = b; if (v == null) return; float d = v.getResources().getDisplayMetrics().density; GradientDrawable g = new GradientDrawable(); g.setShape(GradientDrawable.OVAL); g.setColor(ativo ? 0xCC1E293B : 0xD9DC2626); g.setStroke((int) (1.5f * d), ativo ? 0xFFDC2626 : 0x66FFFFFF); v.setBackground(g); v.setText(ativo ? "•" : "SOS"); }); }
    private static void poe(final Context c) {
        final float d = c.getResources().getDisplayMetrics().density; final int t = (int) (38 * d), sw = c.getResources().getDisplayMetrics().widthPixels, sh = c.getResources().getDisplayMetrics().heightPixels; final android.content.SharedPreferences p = Store.prefs(c);
        final TextView v = new TextView(c); v.setTextColor(0xFFFFFFFF); v.setTextSize(11); v.setTypeface(android.graphics.Typeface.DEFAULT_BOLD); v.setGravity(Gravity.CENTER); v.setContentDescription("Socorro: segure 3 segundos");
        lp = new WindowManager.LayoutParams(t, t, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSLUCENT); lp.gravity = Gravity.TOP | Gravity.START; lp.x = Math.min(sw - t, (int) (p.getFloat(PREF_X, 1f) * sw)); lp.y = Math.min(sh - t, (int) (p.getFloat(PREF_Y, 0.16f) * sh));
        v.setOnTouchListener(new View.OnTouchListener() {
            float x0, y0; int px, py; long apertado; boolean moveu, foi; final Runnable segura = () -> { if (moveu || foi) return; foi = true; if (ativo) para(c, "botão"); else dispara(c, "botão"); };
            @Override public boolean onTouch(View w, MotionEvent e) {
                final long e0 = e.getDownTime(); if (e.getAction() == MotionEvent.ACTION_DOWN) { apertado = e0; x0 = e.getRawX(); y0 = e.getRawY(); px = lp.x; py = lp.y; moveu = foi = false; w.postDelayed(segura, SEGURA_MS); for (int i = 0; i < 3; i++) { final int n = 3 - i; w.postDelayed(() -> { if (apertado == e0 && !moveu && !foi) v.setText(String.valueOf(n)); }, i * 1000L + 150); } }
                else if (e.getAction() == MotionEvent.ACTION_MOVE) { float dx = e.getRawX() - x0, dy = e.getRawY() - y0; if (!moveu && Math.hypot(dx, dy) > 24 * d && !foi) { moveu = true; w.removeCallbacks(segura); } if (moveu) { lp.x = Math.max(0, Math.min(sw - t, px + (int) dx)); lp.y = Math.max(0, Math.min(sh - t, py + (int) dy)); try { wm.updateViewLayout(w, lp); } catch (Throwable ignored) { } } }
                else { apertado = 0; w.removeCallbacks(segura); pinta(); if (moveu) p.edit().putFloat(PREF_X, lp.x / (float) sw).putFloat(PREF_Y, lp.y / (float) sh).apply(); }
                return true; } });
        wm = (WindowManager) c.getSystemService(Context.WINDOW_SERVICE); wm.addView(v, lp); b = v; dono = c; pinta();
    }
}
