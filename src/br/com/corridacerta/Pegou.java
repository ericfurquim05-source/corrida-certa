package br.com.corridacerta;

/** 5.295 (Eric, 02/01 09:26: "falou aceitei uma corrida 99, mas não aceitou"): tocar em Aceitar não é ter a corrida. A voz só diz "Aceitei" quando a 99 confirma (abre a navegação ou a
 *  tela da viagem). Se ela volta para "Buscando" ou mostra outra oferta, diz que não confirmou. */
public final class Pegou {
    private Pegou() { }
    static final long VALE_MS = 6 * 60_000L, CASA_MS = 15_000L;
    private static volatile long em; private static volatile int casas; private static volatile long casaEm;
    static void espera(long now) { em = now; casas = 0; casaEm = 0; }
    /** Pura: ainda espera a resposta deste toque? */
    public static boolean vale(long toque, long now) { return toque > 0 && now >= toque && now - toque < VALE_MS; }
    /** Pura: a tela inicial da 99 vista duas vezes, 15 s depois do toque: não virou corrida. */
    public static boolean voltou(long toque, int vezes, long now) { return vale(toque, now) && vezes >= 2 && now - toque >= CASA_MS; }
    /** A 99 confirmou. */
    static synchronized void sim() { long t = em; em = 0; if (!vale(t, System.currentTimeMillis())) return; diz(Voz.aceitei("99"), "a 99 confirmou a corrida " + (System.currentTimeMillis() - t) / 1000 + " s depois do toque"); }
    static synchronized void nao(String motivo) { long t = em; em = 0; if (!vale(t, System.currentTimeMillis())) return; diz("A noventa e nove não confirmou", "o toque em Aceitar não virou corrida: " + motivo); }
    /** Tela inicial ("Buscando") lida. */
    static void casa(long now) { if (em == 0) return; if (now - casaEm >= 1500) { casas++; casaEm = now; } if (voltou(em, casas, now)) nao("voltou para Buscando"); }
    private static void diz(String fala, String log) { try { CopilotService s = CopilotService.instance; if (s == null) return; Trail.log(s.getFilesDir(), "99 negocia", log); if (Ultima.voiceOn(s)) Voz.say(s, fala, true); } catch (Throwable ignored) { } }
}
