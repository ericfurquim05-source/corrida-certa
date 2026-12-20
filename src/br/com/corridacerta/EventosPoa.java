package br.com.corridacerta;

import android.content.Context;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 5.227 (Eric, 20/12 19:10: "esses eventos é muito tri... bomba pra fazer Uber Black de estourar. Vamos fazer esses eventos aí").
 * Agenda de eventos grandes de Porto Alegre (20/12 a 31/12, pesquisada em 20/12). Uns 35 min antes da saída, com a jornada rodando e fora
 * de corrida, a voz avisa e a notificação silenciosa abre o mapa até o local. A hora de saída é estimada (os sites não dão o horário certo).
 */
public final class EventosPoa {
    private EventosPoa() {}
    public static final String PREF_ON = "eventos_poa_on";
    public static final long ANTES_MS = 35 * 60_000L, DEPOIS_MS = 15 * 60_000L;

    public static final class Ev {
        public final String id, nome, local, dica; public final double lat, lon; public final long saida;
        Ev(String id, String nome, String local, double lat, double lon, String dia, int h, int m, String dica) {
            this.id = id; this.nome = nome; this.local = local; this.lat = lat; this.lon = lon; this.saida = Online.at(dia, h, m); this.dica = dica; }
    }
    public static List<Ev> todos() {
        List<Ev> l = new ArrayList<>();
        l.add(new Ev("marcito20", "Marcito Castro (stand-up)", "Auditório Araújo Vianna", -30.035832, -51.214451, "2026-12-20", 22, 0, "saída do show"));
        l.add(new Ev("opiniao20", "Baile Charme de Natal", "Bar Opinião (Cidade Baixa)", -30.041757, -51.220909, "2026-12-21", 3, 0, "saída da festa"));
        l.add(new Ev("hilton24", "Jantar de Natal", "Hilton (Moinhos de Vento)", -30.023397, -51.201407, "2026-12-25", 0, 30, "cliente de Black"));
        l.add(new Ev("deville24", "Jantar de Natal", "Deville Prime (perto do aeroporto)", -29.980620, -51.178157, "2026-12-25", 0, 30, "cliente de Black"));
        l.add(new Ev("bourbon29", "Corrida das Blogueiras (watch party)", "Teatro do Bourbon Country", -30.021228, -51.163088, "2026-12-29", 23, 0, "saída do teatro"));
        l.add(new Ev("reveillon31", "Réveillon 2027 Festival", "Parque Harmonia", -30.041397, -51.238190, "2027-01-01", 0, 30, "maior saída do ano: fica umas quadras longe, as ruas fecham"));
        l.add(new Ev("gnu31", "Réveillon do GNU", "Grêmio Náutico União (Petrópolis)", -30.033705, -51.181175, "2027-01-01", 3, 30, "saída da festa"));
        return l;
    }
    /** Pura: hora de avisar? Entre 35 min antes e 15 min depois da saída, uma vez só, fora de corrida. */
    public static boolean avisar(boolean on, boolean ativa, boolean busy, boolean jaAvisou, long saida, long now) {
        return on && ativa && !busy && !jaAvisou && now >= saida - ANTES_MS && now <= saida + DEPOIS_MS;
    }
    /** Pura: os que ainda vão acontecer (ou acabaram há menos de 1 h), em ordem. */
    public static List<Ev> proximos(long now) { List<Ev> out = new ArrayList<>(); for (Ev e : todos()) if (e.saida > now - 3600_000L) out.add(e); out.sort((x, y) -> Long.compare(x.saida, y.saida)); return out; }
    public static String quando(Ev e) { return new SimpleDateFormat("dd/MM HH:mm", new Locale("pt", "BR")).format(new Date(e.saida)); }
    public static String frase(Ev e) { return "Evento: saída de " + e.nome + " no " + e.local + " lá pelas " + new SimpleDateFormat("H:mm", Locale.ROOT).format(new Date(e.saida)).replace(":00", " horas").replace(":", " e ") + ". Se posiciona perto."; }
    public static PoaGuia.Hub hub(Ev e) { return new PoaGuia.Hub(e.local, e.nome, e.lat, e.lon); }

    public static boolean on(Context c) { try { return Store.prefs(c).getBoolean(PREF_ON, true); } catch (Throwable t) { return false; } }
    /** Cada leitura do GPS (Geo.onFix). */
    public static void tick(Context c, double lat, double lon, long now) {
        try {
            if (c == null || !on(c)) return; SharedPreferences q = Store.prefs(c);
            boolean busy = Uber.inRide(now); CopilotService s = CopilotService.instance; if (!busy && s != null) try { busy = Uber.busy(s, now); } catch (Throwable ignored) { }
            for (Ev e : todos()) {
                if (!avisar(true, Jornada.ativa(c), busy, q.getBoolean("evento_avisado_" + e.id, false), e.saida, now)) continue;
                if (Geo.distKm(lat, lon, e.lat, e.lon) > 25) continue; // longe de POA: não chama
                q.edit().putBoolean("evento_avisado_" + e.id, true).apply();
                Voz.say(c, frase(e), true); PoaGuia.notificar(c, hub(e), Geo.distKm(lat, lon, e.lat, e.lon));
                Trail.log(c.getFilesDir(), "eventos", "avisou: " + e.nome + " • " + e.local + " • saída " + quando(e));
                return;
            }
        } catch (Throwable ignored) { }
    }
}
