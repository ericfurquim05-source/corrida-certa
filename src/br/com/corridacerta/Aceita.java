package br.com.corridacerta;

import android.content.Context;
import java.util.ArrayList;
import java.util.List;

/** 5.288 (Eric, 01/01 14:33: "os comandos podiam aceitar e recusar a corrida... pode aceitar essa aí, pode recusar"). Só mexe na oferta que está na tela da 99 ou do Rota quando ele manda.
 *  No Uber e no inDrive ele só recusa: aceitar é sempre com o dedo. Nunca duas corridas ao mesmo tempo, igual ao automático. */
public final class Aceita {
    private Aceita() { }
    public static final int ACEITAR = 1, RECUSAR = 2, QUALQUER = 0, N99 = 1, ROTA = 2, UBER = 3, INDRIVE = 4; static final long ESPERA_MS = 4500, FALOU_MS = 1500;
    private static final java.util.regex.Pattern P = java.util.regex.Pattern.compile("^(?:pode |eu quero |quero |vou )?(?:(aceitar?|aceite|aceito|pegar?|pego)|(recusar?|recuse|recuso|rejeitar?|rejeite|pular?|pule|dispensar?|dispense))(?: (?:essa|esta|a|ai|uma))*(?: (?:corrida|viagem|oferta))?(?: ai)?(?: (?:do|da|no|na|de))?(?: (99|noventa e nove|rota(?: 77| setenta e sete)?|uber|in ?drive|indriver))?(?: (?:ai|agora|por favor))?$");
    private static java.util.regex.Matcher m(String f) { java.util.regex.Matcher m = P.matcher(Receipt99.normalized(f == null ? "" : f).replaceAll("[^a-z0-9 ]", " ").replaceAll(" +", " ").trim()); return m.find() ? m : null; }
    /** Pura: ACEITAR, RECUSAR ou 0. Frase com qualquer outra coisa (ou "não") não é ordem. */ public static int ordem(String f) { java.util.regex.Matcher m = m(f); return m == null ? 0 : m.group(1) != null ? ACEITAR : RECUSAR; }
    /** Pura: ele disse qual aplicativo? */ public static int app(String f) { java.util.regex.Matcher m = m(f); String a = m == null || m.group(3) == null ? "" : m.group(3); return a.isEmpty() ? QUALQUER : a.startsWith("rota") ? ROTA : a.startsWith("uber") ? UBER : a.startsWith("in") ? INDRIVE : N99; }

    /** Uma oferta que passou na tela. */ public static final class Vista { final int app; long cents; double km; final long desde; long ate; Vista(int a, long c, double k, long t) { app = a; cents = c; km = k; desde = ate = t; } }
    private static final List<Vista> VISTAS = new ArrayList<>();
    /** A leitura muda um pouquinho de uma foto para outra: mesmo valor ou mesmos km, em menos de 6 s, é a mesma oferta. */
    public static synchronized Vista viu(int app, long cents, double km, long now) { for (int i = VISTAS.size() - 1; i >= 0; i--) { Vista v = VISTAS.get(i); if (v.app == app && now - v.ate < 6000 && (cents > 0 && v.cents == cents || km > 0 && Math.abs(v.km - km) < 0.15)) { v.ate = now; if (cents > 0) v.cents = cents; if (km > 0) v.km = km; return v; } } Vista v = new Vista(app, cents, km, now); VISTAS.add(v); if (VISTAS.size() > 30) VISTAS.remove(0); return v; }
    /** A oferta trocou enquanto ele falava? Só se esta apareceu depois que ele começou a falar e havia outra do mesmo app antes. */
    public static synchronized boolean trocou(Vista v, long em) { if (v.desde <= em - FALOU_MS) return false; for (Vista x : VISTAS) if (x != v && x.app == v.app && x.ate > em - 10_000 && x.ate <= v.desde) return true; return false; }
    public static synchronized boolean recente(int app, long now, long ms) { for (Vista v : VISTAS) if (v.app == app && now - v.ate < ms) return true; return false; } static synchronized void esquece() { VISTAS.clear(); }

    static volatile int pede; private static volatile int qual; static volatile long em; private static int vez;
    /** Tem ordem esperando para este app? */ static boolean quer(int app, long now) { return pede != 0 && (qual == QUALQUER || qual == app) && now - em < ESPERA_MS; }
    static void faz(final Context c, int ordem, String frase) {
        if (!(c instanceof CopilotService)) { diz(c, false, "Falta ligar a acessibilidade"); return; } final CopilotService s = (CopilotService) c; long now = System.currentTimeMillis(); int a = app(frase); boolean v9 = recente(N99, now, 5000), vr = recente(ROTA, now, 1500);
        if (a == QUALQUER) { if (v9 && vr) { diz(c, false, "Tem duas. Diz noventa e nove ou Rota"); return; } if (!v9 && !vr) a = UberReader.temOferta(s, now) ? UBER : AlertaApps.naFrente(s) ? INDRIVE : QUALQUER; }
        if (a == UBER || a == INDRIVE) { if (ordem == ACEITAR) { diz(c, false, a == UBER ? "No Uber é contigo" : "No inDrive é contigo"); return; } if (a == UBER) UberReader.recusaVoz(s); else diz(c, AlertaApps.recusaVoz(s), "Recusei"); return; }
        qual = a; em = now; pede = ordem; final int eu = ++vez; Ouvindo.mostra(c, Ouvindo.FALA, ordem == ACEITAR ? "Aceitando…" : "Recusando…"); Shot99.pressa(now); olha(s); for (int i = 1; i <= 4; i++) Olhos.tela().postDelayed(() -> { if (eu == vez && pede != 0) olha(s); }, 600L * i);
        Olhos.tela().postDelayed(() -> { if (eu == vez && pede != 0) { pede = 0; diz(c, false, "Não vi corrida na tela"); } }, ESPERA_MS);
    }
    private static void olha(CopilotService s) { try { Rota77Acceptor.scan(s); } catch (Throwable ignored) { } try { Receipt99Reader.poke(s); } catch (Throwable ignored) { } }
    /** Resolvido: fala e solta. */ static void fim(Context c, boolean ok, String f) { pede = 0; vez++; diz(c, ok, f); }
    static void diz(Context c, boolean ok, String f) { String x = ok || !f.equals("Recusei") ? f : "O botão não respondeu"; try { Trail.log(c.getFilesDir(), "voz", "aceitar/recusar: " + x); } catch (Throwable ignored) { } Ouvindo.mostra(c, ok ? Ouvindo.FEITO : Ouvindo.NAO, x); Voz.responde(c, x); }
}
