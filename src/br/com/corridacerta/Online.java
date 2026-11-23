package br.com.corridacerta;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.json.JSONObject;

/**
 * 5.07: tempo online x tempo trabalhando.
 * O turno liga sozinho na primeira corrida aceita (Rota 77 ou 99) e fica ligado até você tocar em Terminar (ou à meia-noite).
 * Trabalhando = da hora do aceite até o fim de cada corrida (busca + viagem) + {@link #MARGIN_MS} por corrida
 * (esperar o passageiro, ele subir e descer).
 */
public final class Online {
    private Online() {}
    public static final long MARGIN_MS = 150_000L; // 2,5 min por corrida
    static final String FILE = "online_v1.json";

    /** Chamado quando uma corrida é aceita/começa. Liga o turno se estiver desligado e guarda a primeira hora do dia. */
    public static void rideStarted(File dir, long at) {
        try {
            if (dir == null) return;
            WorkTime wt = new WorkTime(dir);
            if (!wt.running(at)) { wt.start(at); Trail.log(dir, "turno", "ligou sozinho na corrida aceita"); }
            synchronized (Online.class) {
                File f = new File(dir, FILE);
                JSONObject o = f.exists() ? new JSONObject(new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8)) : new JSONObject();
                JSONObject first = o.optJSONObject("first"); if (first == null) first = new JSONObject();
                String day = Rota77Ledger.day(at);
                if (!first.has(day)) {
                    first.put(day, at); o.put("first", first);
                    Files.write(f.toPath(), o.toString().getBytes(StandardCharsets.UTF_8));
                }
            }
        } catch (Throwable ignored) { }
    }

    /** Primeira corrida aceita do dia (ms) ou 0. */
    public static long firstRide(File dir, String day) {
        try {
            File f = new File(dir, FILE); if (!f.exists()) return 0;
            JSONObject first = new JSONObject(new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8)).optJSONObject("first");
            return first == null ? 0 : first.optLong(day);
        } catch (Throwable t) { return 0; }
    }

    /** Tempo trabalhando no dia: tempo das corridas (sem contar duas vezes corridas encaixadas) + margem por corrida. */
    public static long working(DayTimeline.Day d) { return d.busyMs + d.rides.size() * MARGIN_MS; }
}
