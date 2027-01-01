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

    /** 5.29: corrige a hora em que o turno ligado começou (turno que não ligou sozinho). Só para trás e no mesmo dia. */
    public static boolean setStart(File dir, long at, long now) {
        try {
            File f = new File(dir, "work_time_v1.json");
            if (!f.exists() || at > now || !Rota77Ledger.day(at).equals(Rota77Ledger.day(now))) return false;
            JSONObject o = new JSONObject(new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8));
            if (o.optLong("running_since", 0) <= 0) return false;
            o.put("running_since", at); JSONObject days = o.optJSONObject("days"); if (days != null) days.put(Rota77Ledger.day(at), 0); // 5.222: turno contínuo desde "at" (não soma em cima do que já tinha hoje)
            File t = new File(dir, "work_time_v1.json.tmp");
            Files.write(t.toPath(), o.toString().getBytes(StandardCharsets.UTF_8));
            Files.move(t.toPath(), f.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            Trail.log(dir, "turno", "início corrigido à mão");
            return true;
        } catch (Throwable t) { return false; }
    }

    /** 5.225 (Eric, 20/12 13:57: "sim" — o turno marcou 59 min e a jornada 5 h; o turno só ligava lendo a tela de viagem do Uber):
     *  o turno segue a jornada. Hoje fica com o maior dos dois (nunca perde tempo) e liga/pausa junto com a jornada. Devolve true se gravou. */
    public static boolean syncJornada(File dir, long jornadaMs, boolean running, long now) {
        try {
            String day = Rota77Ledger.day(now); WorkTime w = new WorkTime(dir); long cur = w.elapsed(day, now); boolean was = w.running(now);
            long target = Math.min(86_400_000L, Math.max(cur, jornadaMs));
            if (was == running && target - cur < 60_000L) return false; // já está igual (diferença de menos de 1 min)
            File f = new File(dir, "work_time_v1.json");
            JSONObject o = f.exists() ? new JSONObject(new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8)) : new JSONObject().put("schema", 1).put("days", new JSONObject());
            JSONObject days = o.optJSONObject("days"); if (days == null) { days = new JSONObject(); o.put("days", days); }
            long rs = o.optLong("running_since", 0);
            if (rs > 0 && !day.equals(Rota77Ledger.day(rs))) { String d0 = Rota77Ledger.day(rs); days.put(d0, Math.min(86_400_000L, days.optLong(d0) + Math.max(0, at(day, 0, 0) - rs))); } // fecha o turno que virou o dia
            days.put(day, target); if (running) o.put("running_since", now); else o.remove("running_since");
            File t = new File(dir, "work_time_v1.json.tmp"); Files.write(t.toPath(), o.toString().getBytes(StandardCharsets.UTF_8));
            Files.move(t.toPath(), f.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            if (!was && running) { JSONObject on = new File(dir, FILE).exists() ? new JSONObject(new String(Files.readAllBytes(new File(dir, FILE).toPath()), StandardCharsets.UTF_8)) : new JSONObject();
                JSONObject first = on.optJSONObject("first"); if (first == null) first = new JSONObject(); if (!first.has(day)) { first.put(day, now - jornadaMs); on.put("first", first); Files.write(new File(dir, FILE).toPath(), on.toString().getBytes(StandardCharsets.UTF_8)); } }
            return true;
        } catch (Throwable t) { return false; }
    }
    private static volatile long syncAt;
    /** Chamado pelo GPS e ao abrir o painel (no máximo 1 vez por minuto, a não ser forçado). */
    public static void syncJornada(android.content.Context c, long now, boolean force) {
        try { if (c == null || (!force && now - syncAt < 60_000L)) return; syncAt = now; syncJornada(c.getFilesDir(), Jornada.elapsed(c, now), Jornada.ativa(c), now); } catch (Throwable ignored) { }
    }

    /** 5.222: hora local (dia "yyyy-MM-dd", h:m) em ms. */
    public static long at(String day, int h, int m) { try { java.util.Calendar k = java.util.Calendar.getInstance(); String[] p = day.split("-"); k.clear(); k.set(Integer.parseInt(p[0]), Integer.parseInt(p[1]) - 1, Integer.parseInt(p[2]), h, m, 0); return k.getTimeInMillis(); } catch (Throwable t) { return 0; } }
    /** 5.222 (Eric, 18/12 23:09: "ele não contabilizou meu tempo de trabalho hoje"): o turno só ligava com corrida do Rota ou da 99, nunca com o Uber.
     *  O dia 18 todo foi Uber em POA. Conta desde as 06:00: se ainda é dia 18, o turno fica ligado desde as 06:00; depois, o dia 18 fica com 06:00–23:10. Uma vez só. */
    public static final long FIX_1218_MS = (23 * 60 + 10 - 6 * 60) * 60_000L;
    public static boolean fix20261218(File dir, long now) {
        try {
            File mark = new File(dir, "turno_fix_20261218"); if (Novo.sim || mark.exists()) return false;
            File f = new File(dir, "work_time_v1.json"); JSONObject o = f.exists() ? new JSONObject(new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8)) : new JSONObject().put("schema", 1).put("days", new JSONObject());
            JSONObject days = o.optJSONObject("days"); if (days == null) { days = new JSONObject(); o.put("days", days); }
            String day = "2026-12-18", today = Rota77Ledger.day(now); long six = at(day, 6, 0); long rs = o.optLong("running_since", 0);
            if (day.equals(today)) { if (now <= six) return false; days.put(day, 0); o.put("running_since", six); }
            else if (today.compareTo(day) > 0) { long had = days.optLong(day) + (rs > 0 && day.equals(Rota77Ledger.day(rs)) ? Math.max(0, at("2026-12-19", 0, 0) - rs) : 0);
                if (rs > 0 && day.equals(Rota77Ledger.day(rs))) o.remove("running_since");
                days.put(day, Math.max(had, FIX_1218_MS)); }
            else return false;
            File t = new File(dir, "work_time_v1.json.tmp"); Files.write(t.toPath(), o.toString().getBytes(StandardCharsets.UTF_8));
            Files.move(t.toPath(), f.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            JSONObject on = new File(dir, FILE).exists() ? new JSONObject(new String(Files.readAllBytes(new File(dir, FILE).toPath()), StandardCharsets.UTF_8)) : new JSONObject();
            JSONObject first = on.optJSONObject("first"); if (first == null) first = new JSONObject(); first.put(day, Math.min(first.optLong(day, Long.MAX_VALUE), six)); on.put("first", first);
            Files.write(new File(dir, FILE).toPath(), on.toString().getBytes(StandardCharsets.UTF_8));
            Files.write(mark.toPath(), new byte[0]);
            Trail.log(dir, "turno", "dia 18/12 contando desde as 06:00 (o Uber não ligava o turno)");
            return true;
        } catch (Throwable t) { return false; }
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
