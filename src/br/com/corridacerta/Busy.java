package br.com.corridacerta;

import android.content.Context;
import java.io.File;
import org.json.JSONObject;

/**
 * 5.08: corrida em andamento numa plataforma pausa o aceite e a negociação automáticos da outra.
 * Volta sozinho quando a corrida termina (ou, se o fim não for visto, depois de um tempo sem a tela da viagem).
 */
public final class Busy {
    private Busy() {}
    static final long MAX_RIDE_MS = 90 * 60_000L;
    private static volatile long ride99Since; private static volatile boolean init99;

    public static boolean enabled(Context c) { try { return Store.prefs(c).getBoolean("pausa_cruzada", true); } catch (Throwable t) { return true; } }

    /** Receipt99 avisa a cada gravação se tem corrida da 99 em andamento. */
    static void note99(JSONObject active) { init99 = true; ride99Since = active == null ? 0 : Math.max(1, active.optLong("confirmed_at")); }

    public static boolean in99(File dir, long now) {
        if (!init99) { try { note99(new Receipt99(dir).snapshot().optJSONObject("active")); } catch (Throwable t) { init99 = true; } }
        long s = ride99Since;
        return s > 0 && now - s < MAX_RIDE_MS;
    }

    /** Para o código antigo (negociação do Rota 77): pode agir? Não, se tiver corrida da 99 em andamento. */
    public static boolean rotaAllowed(Context c) { try { return !(enabled(c) && in99(c.getFilesDir(), System.currentTimeMillis())); } catch (Throwable t) { return true; } }

    public static boolean inRota(Context c, long now) {
        try { return Rota77App.ledger(c).activeRideSince(now) > 0; } catch (Throwable t) { return false; }
    }
}
