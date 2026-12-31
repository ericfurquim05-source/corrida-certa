package br.com.corridacerta;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/** 5.276 (Eric, 31/12 08:07: "pedi pra abrir o Uber e não conseguiu; ele pode abrir qualquer aplicativo que a pessoa pedir").
 *  Procura o nome falado na lista de aplicativos instalados, mesmo escrito torto pelo reconhecimento ("huber", "abril uber"). Só abre porque ele mandou, e só diz "feito" depois de ver o app na tela. */
public final class Apps {
    private Apps() { }
    private static final Pattern ABRE = Pattern.compile("^(?:abrir?|abre|abra|abri|abriu|abril|abrindo|habrir?|entrar?|entre)(?: ai| pra mim| para mim| por favor)*(?: o| a| os| as| no| na| em)?(?: meu| minha)?(?: aplicativo| app| programa)?(?: do| da| de| o| a)? (.+)$");
    /** Os do trabalho: "Uber" é o de motorista, não o de passageiro. */
    private static final String[][] FIXOS = {{"(?:whats ?app|whats|wats ?app|zap|zap zap)", "com.whatsapp", "com.whatsapp.w4b"}, {"(?:99|noventa e nove)(?: pop)?(?: motorista| driver)?", "com.app99.driver", "com.taxis99"}, {"uber(?: motorista| driver)?", "com.ubercab.driver"}, {"rota(?: 77| setenta e sete| motorista)*", "br.com.rota77.taxi.drivermachine"}, {"(?:waze|ueise|weise|ueize|uase)", "com.waze"}, {"(?:google )?(?:maps?|mapas?)|gps", "com.google.android.apps.maps"}, {"corrida certa", "br.com.corridacerta.rota77"}};
    private static String chave(String s) { return Receipt99.normalized(s == null ? "" : s).replaceAll("[^a-z0-9 ]", " ").replaceAll(" +", " ").trim(); }
    /** Pura: o nome falado, limpo ("abre aí o Uber por favor" → "uber"); null se não é pedido de abrir. */
    public static String nome(String frase) { java.util.regex.Matcher m = ABRE.matcher(chave(frase)); if (!m.find()) return null; String q = m.group(1).replaceAll("(?: por favor| pra mim| para mim| ai| agora| logo)+$", "").trim(); return q.isEmpty() || q.matches("[a-wyz]|os|as|no|na|em|do|da|de|app|aplicativo|meu|minha") ? null : q; }
    /** Pura: como soa, para "huber" = "uber", "instagran" = "instagram". */
    public static String som(String s) { return chave(s).replace(" ", "").replaceAll("^h", "").replace("ph", "f").replace("w", "u").replace("y", "i").replace("k", "c").replace("qu", "c").replace("ch", "x").replace("sh", "x").replace("z", "s").replaceAll("n(?=$|[bp])", "m").replaceAll("(.)\\1+", "$1"); }
    static int distancia(String a, String b) { int[] p = new int[b.length() + 1]; for (int j = 0; j <= b.length(); j++) p[j] = j; for (int i = 1; i <= a.length(); i++) { int d = p[0]; p[0] = i; for (int j = 1; j <= b.length(); j++) { int t = p[j]; p[j] = Math.min(Math.min(p[j] + 1, p[j - 1] + 1), d + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1)); d = t; } } return p[b.length()]; }
    /** Pura: 0 = nada a ver, 100 = igual. */
    public static int nota(String falado, String rotulo) {
        String q = chave(falado), r = chave(rotulo), qj = q.replace(" ", ""), rj = r.replace(" ", ""); if (qj.isEmpty() || rj.isEmpty()) return 0; if (qj.equals(rj)) return 100;
        int sobra = Math.min(9, Math.abs(rj.length() - qj.length()) / 2); if (qj.length() >= 2 && r.startsWith(q + " ")) return 95 - sobra; if (rj.length() >= 3 && q.startsWith(r + " ")) return 84 - sobra; if (som(q).equals(som(r))) return 90; if (qj.length() >= 4 && rj.startsWith(qj)) return 82 - sobra;
        if (qj.length() >= 3 && (" " + r + " ").contains(" " + q + " ")) return 80 - sobra; if (rj.length() >= 3 && (" " + q + " ").contains(" " + r + " ")) return 72 - sobra;
        String qs = som(q), rs = som(r), r1 = som(r.split(" ")[0]); int d = distancia(qs, rs), d1 = distancia(qs, r1), teto = qs.length() >= 8 ? 2 : qs.length() >= 4 ? 1 : 0; return d <= teto ? 66 - 4 * d : d1 <= teto && r1.length() >= 4 ? 58 - 4 * d1 : 0;
    }
    /** Pura: posição do melhor nome da lista para o que ele falou (todas as versões do que o celular ouviu), ou -1. */
    public static int melhor(List<String> versoes, List<String> rotulos) { int m = -1, mn = 0; for (int v = 0; versoes != null && v < versoes.size(); v++) { String q = nome(versoes.get(v)); if (q == null) continue; for (int i = 0; i < rotulos.size(); i++) { int n = nota(q, rotulos.get(i)); if (n > 0) n = n * 10 - v * 15; if (n > mn || n == mn && m >= 0 && n > 0 && rotulos.get(i).length() < rotulos.get(m).length()) { mn = n; m = i; } } } return m; }
    /** Pura: os do trabalho, pelo nome: {pacotes} ou null. */
    public static String[] fixo(List<String> versoes) { if (versoes != null) for (String v : versoes) { String q = nome(v); if (q == null) continue; for (String[] f : FIXOS) if (q.matches(f[0]) || f[0].startsWith("uber") && som(q).matches("(?:o|a)?uber")) return Arrays.copyOfRange(f, 1, f.length); } return null; }
    /** Pura: com a frase pela metade, já dá para abrir? "abrir google" ainda pode virar "google maps". */
    public static boolean certo(String frase, List<String> rotulos) { String q = nome(frase); if (q == null) return false; if (fixo(Arrays.asList(frase)) != null) return true; boolean igual = false; for (String r : rotulos) { String k = chave(r); if (k.equals(q)) igual = true; else if (k.startsWith(q)) return false; } return igual; }

    // ---------- a lista do celular ----------
    private static final class App { String rotulo, pacote, tela; }
    private static volatile List<App> lista = new ArrayList<>(); private static volatile long lidaEm;
    /** Lê os nomes numa linha separada, para a hora do pedido já estar pronta. */
    static void prepara(final Context c) { long now = System.currentTimeMillis(); if (now - lidaEm < 10 * 60_000L) return; lidaEm = now; Olhos.linha("zap").post(() -> le(c)); }
    private static synchronized void le(Context c) { try { ArrayList<App> l = new ArrayList<>(); for (ResolveInfo r : c.getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)) { App a = new App(); a.rotulo = String.valueOf(r.loadLabel(c.getPackageManager())); a.pacote = r.activityInfo.packageName; a.tela = r.activityInfo.name; l.add(a); } if (!l.isEmpty()) lista = l; } catch (Throwable t) { lidaEm = 0; } }
    static List<String> rotulos() { ArrayList<String> r = new ArrayList<>(); for (App a : lista) r.add(a.rotulo); return r; }
    static int quantos() { return lista.size(); }

    static void abre(final Context c, final List<String> versoes, final long t0) {
        Olhos.linha("zap").post(() -> { String q = null; if (versoes != null) for (String v : versoes) if (q == null) q = nome(v);
            try {
                if (lista.isEmpty()) le(c); App a = null; String[] f = fixo(versoes); if (f != null) for (String p : f) for (App x : lista) if (a == null && x.pacote.equals(p)) a = x;
                if (a == null) { int i = melhor(versoes, rotulos()); if (i < 0) { le(c); i = melhor(versoes, rotulos()); } if (i >= 0) a = lista.get(i); }
                if (a == null) { diz(c, false, "Não achei " + (q == null ? "o aplicativo" : q), versoes, t0); return; }
                boolean foi = vai(c, a, false); if (!foi) foi = vai(c, a, true); diz(c, foi, foi ? "Feito, " + a.rotulo : "Não consegui abrir " + a.rotulo, versoes, t0);
            } catch (Throwable t) { diz(c, false, "Não consegui abrir", versoes, t0); } });
    }
    /** Abre e confere se apareceu na tela. */
    private static boolean vai(Context c, App a, boolean outroJeito) throws InterruptedException {
        CopilotService s = CopilotService.instance; String antes = s == null ? null : Olhos.ativo(s);
        try { Intent i = outroJeito ? c.getPackageManager().getLaunchIntentForPackage(a.pacote) : new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setComponent(new ComponentName(a.pacote, a.tela)); if (i == null) return false; c.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)); } catch (Throwable t) { return false; }
        if (s == null) return true; for (int k = 0; k < (outroJeito ? 16 : 10); k++) { Thread.sleep(100); if (naTela(s, a.pacote)) return true; }
        String fim = Olhos.ativo(s); return fim == null || antes != null && !fim.equals(antes); // tela de entrada de outro pacote, ou o Android não disse qual é: a tela mudou, abriu
    }
    /** 5.280 (10:19: "abrir WhatsApp" levou 6 s): qualquer janela do app já vale. */ private static boolean naTela(CopilotService s, String p) { try { android.view.accessibility.AccessibilityNodeInfo r = s.getRootInActiveWindow(); if (r != null && r.getPackageName() != null && p.contentEquals(r.getPackageName())) return true; for (android.view.accessibility.AccessibilityWindowInfo w : s.getWindows()) if (w.getType() == android.view.accessibility.AccessibilityWindowInfo.TYPE_APPLICATION && p.equals(Olhos.dono(w))) return true; } catch (Throwable ignored) { } return false; }
    private static void diz(Context c, boolean ok, String f, List<String> v, long t0) { try { String o = Comando.primeira(v); Trail.log(c.getFilesDir(), "voz", "ouvi \"" + (o.length() > 80 ? o.substring(0, 80) : o) + "\" → " + f + (t0 > 0 ? " • " + (System.currentTimeMillis() - t0) + " ms depois do \"comando\"" : "")); } catch (Throwable ignored) { } Ouvindo.mostra(c, ok ? Ouvindo.FEITO : Ouvindo.NAO, f); Voz.responde(c, f); }
}
