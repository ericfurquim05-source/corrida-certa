package br.com.corridacerta;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.provider.Settings;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Relatório de diagnóstico. A 4.19 mandava o JSON inteiro dentro do Intent (EXTRA_TEXT); com o histórico
 * de ofertas ele passa do limite de ~1 MB do Android e o compartilhamento falha. Aqui o relatório vira um
 * arquivo: compartilhado pelo FileProvider, salvo em Downloads ou resumido para copiar.
 * Cada seção é montada separadamente: falha em uma não impede as outras. Nada é enviado sozinho.
 */
public final class Diag {
    static final String VERSION = "5.294";
    private static final String AUTHORITY = "br.com.corridacerta.rota77.financefiles";

    private Diag() {}

    public static void open(final Activity a) {
        try {
            int pad = Math.round(20 * a.getResources().getDisplayMetrics().density);
            LinearLayout box = new LinearLayout(a);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(pad, pad / 2, pad, 0);
            TextView info = new TextView(a);
            info.setText("O relatório é um arquivo com versão, leituras, sequência de eventos e seus registros. Nada é enviado sozinho: você escolhe para onde vai.");
            info.setTextSize(14);
            box.addView(info);
            final EditText problem = new EditText(a);
            problem.setHint("Descreva o problema (opcional)");
            problem.setMinLines(2);
            box.addView(problem);
            new AlertDialog.Builder(a).setTitle("Diagnóstico • " + VERSION).setView(box)
                    .setPositiveButton("Compartilhar arquivo", (d, w) -> share(a, problem.getText().toString()))
                    .setNeutralButton("Salvar em Downloads", (d, w) -> save(a, problem.getText().toString()))
                    .setNegativeButton("Copiar resumo", (d, w) -> copy(a, problem.getText().toString()))
                    .show();
        } catch (Throwable t) {
            error(a, "abrir o diagnóstico", t);
        }
    }

    private static void error(Activity a, String action, Throwable t) {
        Trail.log(a.getFilesDir(), "diag", "falha ao " + action + ": " + t);
        try {
            new AlertDialog.Builder(a).setTitle("Não foi possível " + action)
                    .setMessage(t.getClass().getSimpleName() + ": " + t.getMessage())
                    .setPositiveButton("Copiar resumo", (d, w) -> copy(a, "Erro ao " + action + ": " + t))
                    .setNegativeButton("Fechar", null).show();
        } catch (Throwable ignored) { }
    }

    private static String fileName() { return "corrida_certa_diagnostico_" + new SimpleDateFormat("yyyyMMdd_HHmm", Locale.ROOT).format(new Date()) + ".json"; }

    static void share(Activity a, String problem) {
        try {
            File dir = new File(a.getCacheDir(), "finance_reports");
            if (!dir.exists() && !dir.mkdirs()) throw new IllegalStateException("Pasta temporária indisponível");
            File[] old = dir.listFiles();
            if (old != null) for (File f : old) if (f.getName().startsWith("corrida_certa_diagnostico_")) f.delete();
            File file = new File(dir, fileName());
            try (FileOutputStream out = new FileOutputStream(file)) { out.write(report(a, problem).toString(1).getBytes(StandardCharsets.UTF_8)); }
            Uri uri = androidx.core.content.FileProvider.getUriForFile(a, AUTHORITY, file);
            Intent send = new Intent(Intent.ACTION_SEND).setType("application/json")
                    .putExtra(Intent.EXTRA_STREAM, uri)
                    .putExtra(Intent.EXTRA_SUBJECT, "Diagnóstico Corrida Certa " + VERSION)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            send.setClipData(ClipData.newRawUri("diagnóstico", uri));
            Intent chooser = Intent.createChooser(send, "Compartilhar diagnóstico");
            chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            a.startActivity(chooser);
            Trail.log(a.getFilesDir(), "diag", "arquivo de diagnóstico gerado (" + file.length() / 1024 + " KB)");
        } catch (Throwable t) {
            error(a, "compartilhar o diagnóstico", t);
        }
    }

    static void save(Activity a, String problem) {
        try {
            byte[] body = report(a, problem).toString(1).getBytes(StandardCharsets.UTF_8);
            String name = fileName(), where;
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues v = new ContentValues();
                v.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                v.put(MediaStore.MediaColumns.MIME_TYPE, "application/json");
                v.put(MediaStore.MediaColumns.RELATIVE_PATH, "Download/CorridaCerta");
                Uri uri = a.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                if (uri == null) throw new IllegalStateException("O Android não liberou a pasta Downloads");
                try (OutputStream out = a.getContentResolver().openOutputStream(uri)) {
                    if (out == null) throw new IllegalStateException("Não foi possível gravar em Downloads");
                    out.write(body);
                }
                where = "Downloads/CorridaCerta/" + name;
            } else {
                File dir = a.getExternalFilesDir(null);
                if (dir == null) throw new IllegalStateException("Armazenamento indisponível");
                File f = new File(dir, name);
                try (FileOutputStream out = new FileOutputStream(f)) { out.write(body); }
                where = f.getAbsolutePath();
            }
            new AlertDialog.Builder(a).setTitle("Diagnóstico salvo").setMessage(where + "\n(" + body.length / 1024 + " KB)").setPositiveButton("Fechar", null).show();
        } catch (Throwable t) {
            error(a, "salvar o diagnóstico", t);
        }
    }

    static void copy(Activity a, String problem) {
        try {
            ClipboardManager cm = (ClipboardManager) a.getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("Diagnóstico Corrida Certa", summary(a, problem)));
            Toast.makeText(a, "Resumo copiado. Cole no WhatsApp ou no chat.", Toast.LENGTH_LONG).show();
        } catch (Throwable t) {
            try { new AlertDialog.Builder(a).setMessage("Não foi possível copiar: " + t).setPositiveButton("Fechar", null).show(); } catch (Throwable ignored) { }
        }
    }

    private interface Section { Object build() throws Exception; }

    private static void put(JSONObject out, String key, Section s) {
        try { out.put(key, s.build()); } catch (Throwable t) { try { out.put(key + "_erro", String.valueOf(t)); } catch (Throwable ignored) { } }
    }

    private static Object rawFile(File dir, String name) throws Exception {
        File f = new File(dir, name);
        if (!f.exists()) return "arquivo não existe";
        String text = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
        try { return new JSONObject(text); } catch (Exception e) { return new JSONObject().put("erro_de_formato", String.valueOf(e)).put("tamanho", text.length()).put("modificado", f.lastModified()); }
    }

    private static boolean accessibilityOn(Context c) {
        String s = Settings.Secure.getString(c.getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        return s != null && s.contains(c.getPackageName() + "/");
    }

    private static String foreground() {
        CopilotService s = CopilotService.instance;
        if (s == null) return "serviço desconectado";
        android.view.accessibility.AccessibilityNodeInfo r = null;
        try { r = s.getRootInActiveWindow(); return r == null ? "sem janela ativa" : String.valueOf(r.getPackageName()); }
        catch (Throwable t) { return "erro: " + t; }
        finally { if (r != null) r.recycle(); }
    }

    static JSONObject report(final Context c, final String problem) {
        final JSONObject out = new JSONObject();
        final long now = System.currentTimeMillis();
        final File dir = c.getFilesDir();
        put(out, "gerado_em", () -> new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT).format(new Date(now)));
        put(out, "problema_descrito", () -> problem == null ? "" : problem.trim());
        put(out, "app", () -> { android.content.pm.PackageInfo p = c.getPackageManager().getPackageInfo(c.getPackageName(), 0); return new JSONObject().put("versao", p.versionName).put("version_code", p.versionCode).put("pacote", c.getPackageName()); });
        put(out, "aparelho", () -> new JSONObject().put("modelo", Build.MANUFACTURER + " " + Build.MODEL).put("android", Build.VERSION.RELEASE).put("sdk", Build.VERSION.SDK_INT).put("abis", String.join(",", Build.SUPPORTED_ABIS)));
        put(out, "acessibilidade", () -> new JSONObject().put("ligada_nas_configuracoes", accessibilityOn(c)).put("servico_conectado", CopilotService.instance != null).put("app_na_frente", foreground()));
        put(out, "rota77", () -> new JSONObject().put("status", Rota77Acceptor.status()).put("captura", Rota77Acceptor.captureDiagnostic()).put("automatico", Rota77App.automatic(c)).put("minimo_centavos", Rota77App.minimum(c)).put("taxa_minima_centavos_km", Rota77App.rateMinimum(c)).put("total_automatico_da_tela", Store.prefs(c).getBoolean("rota77AutoOfficialTotal", false)).put("tela_inicial_valor_centavos", Watch77.lastCents).put("tela_inicial_lida_em", Watch77.lastSeenAt).put("tela_inicial_amostra", Watch77.sample));
        put(out, "regra_tempo", () -> new JSONObject().put("ligada", Tempo.on).put("aceita_centavos_min_pico", Tempo.rateCents).put("aceita_centavos_min_fora", Tempo.rateOffCents).put("negocia_centavos_min", Tempo.negCents)); // 5.136
        put(out, "fase", () -> new JSONObject().put("atual", Fases.atual(c)).put("f1", Fases.resumo(c, 1)).put("f2", Fases.resumo(c, 2)).put("f3", Fases.resumo(c, 3)).put("microfone", Comando.permitido(c)).put("tem_reconhecimento", android.speech.SpeechRecognizer.isRecognitionAvailable(c))); // 5.272
        put(out, "socorro", () -> Socorro.diag(c)); put(out, "gravacao", () -> Gravador.diag(c)); // 5.277
        put(out, "escuta", () -> Escuta.diag(c).put("contatos", Zap.contatosOk(c)).put("notificacoes_whatsapp", Avisos.ligado(c)).put("mensagens_na_memoria", Zap.guardadas()).put("bonus_uber", Uber.bonus)); // 5.273: nunca o conteúdo
        put(out, "falta_1km", () -> Falta.diag()); // 5.271
        put(out, "corte_internet", () -> new JSONObject().put("ligado", Bloqueio.enabled(c)).put("permissao_vpn", Bloqueio.permitted(c)).put("cortado_agora", Bloqueio.names(Math.max(0, Bloqueio.applied()))).put("sem_permissao", Bloqueio.applied() < 0).put("ultima_conferida", Bloqueio.state()).put("travadas", Vigia.travadas).put("pior_travada_ms", Vigia.pior)); // 5.150
        put(out, "uma_corrida_por_vez", () -> new JSONObject().put("ligado", Busy.enabled(c)).put("agora", String.valueOf(Busy.status(c))).put("rota_em_corrida_desde", Rota77App.ledger(c).activeRideSince(now)).put("corrida_99", Busy.in99(dir, now)));
        put(out, "localizacao", () -> new JSONObject().put("ruas_porto_alegre", LocalPoa.ruas()).put("ligada", Geo.enabled(c)).put("endereco_gps_agora", Geo.hereText).put("endereco_gps_ha_s", Geo.hereAt > 0 ? (System.currentTimeMillis() - Geo.hereAt) / 1000 : -1).put("encaixe_entre_apps", Geo.crossOn(c)).put("mapa_ruas", Mapa.ensure(c) ? Mapa.streetCount() : 0).put("permissao", GeoService.permitted(c)).put("ao_vivo", Geo.live()).put("km_gps_hoje", Geo.kmToday(c)).put("gps_leituras", Geo.stats()).put("rota_em_corrida", Rota77App.ledger(c).activeRideText(now)).put("corrida_99", Busy.ride99Text()));
        put(out, "rota77_hoje", () -> Rota77App.ledger(c).production(now, null));
        put(out, "saldo_99", () -> Saldo99.diag());
        put(out, "leitura_99", () -> Receipt99Reader.diagnostic());
        put(out, "leitura_uber", () -> UberReader.diagnostic());
        put(out, "negocia_99", () -> Negocia99.enabled(c) ? "ligado" : "desligado");
        put(out, "corrida_pequena", () -> new JSONObject().put("ligada", Curta.on).put("por_km", Negocia99.curtaCents).put("por_min", Curta.minCents));
        put(out, "modo_carro", () -> { Negocia99.load(c); return new JSONObject().put("ligado", Negocia99.carModeOn).put("pago", Negocia99.carPaid).put("aceita_a_partir_centavos_km", Negocia99.carPaid ? Negocia99.tardeRateCents : Negocia99.payRateCents).put("custo_dia_centavos", Negocia99.carCostCents).put("ganho_dia_centavos", Negocia99.carIncomeCents).put("energia_centavos_km", Negocia99.energyKmCents).put("km_usado_no_custo", Negocia99.kmTodayUsed); });
        put(out, "hodometro_hoje", () -> { String hd = Rota77Ledger.day(now); return new JSONObject().put("anotado", new Rota77Finance(dir, now, Rota77App.fee(c)).odometer(hd)).put("gps_ao_anotar_inicio", Store.prefs(c).getFloat("gps_start_" + hd, -1f)).put("gps_ao_anotar_agora", Store.prefs(c).getFloat("gps_anchor_" + hd, -1f)); }); // 5.231
        put(out, "eventos", () -> { JSONArray a = new JSONArray(); for (String l : Trail.recent(dir, 400)) a.put(l); return a; });
        // 5.18: todas as ofertas da 99 dos últimos 14 dias com o que o app fez (para analisar por horário, valor e R$/km)
        put(out, "ofertas_99", () -> { JSONArray a = new JSONArray(); for (OfferLog99.Entry e : OfferLog99.read(dir, now - 14L * 86_400_000L, now + 1)) a.put(new JSONArray().put(e.at).put(e.offer).put(Math.round(e.pickup * 100) / 100.0).put(Math.round(e.km * 100) / 100.0).put(e.out)); return new JSONObject().put("colunas", "quando, oferta_centavos, busca_km, km_total, resultado").put("ofertas", a); });
        // 5.66: R$/km médio das ofertas da 99 por hora (14 dias) para conferir os horários de pico
        // 5.80 (Eric, 01/12): resumo do dia para análise: tempo rodando/parado, ganho por hora e por km, e o que o app fez com cada oferta
        put(out, "resumo_do_dia", () -> {
            java.util.Calendar k = java.util.Calendar.getInstance(); k.setTimeInMillis(now); k.set(java.util.Calendar.HOUR_OF_DAY, 0); k.set(java.util.Calendar.MINUTE, 0); k.set(java.util.Calendar.SECOND, 0); k.set(java.util.Calendar.MILLISECOND, 0); long start = k.getTimeInMillis();
            DayTimeline.Day d = DayTimeline.build(Receipt99.merge(dir, Rota77App.ledger(c).snapshot()), start);
            double km = Geo.kmToday(c); JSONObject o = new JSONObject();
            o.put("rodando_min", d.busyMs / 60000).put("parado_entre_corridas_min", d.idleMs / 60000).put("pausas_min", d.pauseMs / 60000)
             .put("ganho_corridas_vistas", d.incomeCents / 100.0).put("ganho_modo_carro", Negocia99.carIncomeCents / 100.0).put("custo_dia", Negocia99.carCostCents / 100.0)
             .put("km_gps", Math.round(km * 10) / 10.0).put("rs_por_km_rodado", km > 0 ? Math.round(Negocia99.carIncomeCents / km) / 100.0 : 0).put("rs_por_hora", Double.isNaN(d.perHour()) ? 0 : Math.round(d.perHour() * 100) / 100.0)
             .put("pico_agora", Negocia99.peakNow).put("picos", Negocia99.picos);
            JSONObject c99 = new JSONObject(); for (OfferLog99.Entry e : OfferLog99.read(dir, start, now + 1)) c99.put(e.out, c99.optInt(e.out) + 1); o.put("ofertas_99", c99);
            JSONObject cr = new JSONObject(); JSONArray quase = new JSONArray(); JSONArray offs = Rota77App.ledger(c).snapshot().optJSONArray("offers");
            if (offs != null) for (int i = 0; i < offs.length(); i++) { JSONObject x = offs.optJSONObject(i); if (x == null || x.optLong("first_seen") < start) continue; String st = x.optString("state"); String why = x.optString("reason"); String key = why.startsWith("recusou") ? "recusou" : st; cr.put(key, cr.optInt(key) + 1);
                long pr = x.optLong("price_cents", -1), rt = x.optLong("rate_cents", -1); if ("expirada".equals(st) && pr >= 1200 && rt >= 180) quase.put(new JSONObject().put("hora", new java.text.SimpleDateFormat("HH:mm", Locale.ROOT).format(new java.util.Date(x.optLong("first_seen")))).put("valor", pr / 100.0).put("rs_km", rt / 100.0)); }
            o.put("ofertas_rota", cr).put("rota_expiradas_boas", quase); return o; });
        put(out, "ofertas_99_por_hora", () -> { long[] n = new long[24], acc = new long[24]; double[] sum = new double[24]; java.util.Calendar cal = java.util.Calendar.getInstance(); for (OfferLog99.Entry e : OfferLog99.read(dir, now - 14L * 86_400_000L, now + 1)) { if (e.km <= 0 || e.offer <= 0) continue; cal.setTimeInMillis(e.at); int h = cal.get(java.util.Calendar.HOUR_OF_DAY); n[h]++; sum[h] += e.offer / 100.0 / e.km; if (OfferLog99.ACEITOU.equals(e.out) || OfferLog99.NEGOCIOU.equals(e.out)) acc[h]++; } JSONObject o = new JSONObject(); for (int h = 0; h < 24; h++) if (n[h] > 0) o.put(String.format(Locale.ROOT, "%02dh", h), new JSONObject().put("ofertas", n[h]).put("media_rs_km", Math.round(sum[h] / n[h] * 100) / 100.0).put("aceitas_ou_negociadas", acc[h])); return o.put("pico_agora", Negocia99.peakNow).put("picos", Negocia99.picos); });
        put(out, "turno_hoje", () -> new JSONObject().put("online_ms", new WorkTime(dir).elapsed(Rota77Ledger.day(now), now)).put("primeira_corrida", Online.firstRide(dir, Rota77Ledger.day(now))).put("km_gps", Geo.kmToday(c)));
        put(out, "registros_rota77", () -> Rota77App.ledger(c).snapshot());
        put(out, "registros_99", () -> rawFile(dir, "receipts99_v1.json"));
        put(out, "financeiro", () -> rawFile(dir, "rota77_finance_v1.json"));
        put(out, "recargas", () -> rawFile(dir, "recargas.json")); // 5.221
        put(out, "bateria", () -> rawFile(dir, "bateria.json")); // 5.239
        put(out, "indrive", () -> rawFile(dir, "indrive.json")); // 5.221
        put(out, "tempo_trabalhado", () -> rawFile(dir, "work_time_v1.json"));
        put(out, "terceira_oferta", () -> { int[] t = Negocia99.terceiraConta(Receipt99.negs(c.getFilesDir()), System.currentTimeMillis()); return new JSONObject().put("ligada", Negocia99.terceiraOn).put("deram_certo", t[0]).put("resolvidas", t[1]); }); // 5.263
        put(out, "dica_parado", () -> new JSONObject().put("situacao", PoaGuia.motivo).put("jornada", Jornada.label(c))); // 5.261
        put(out, "jornada", () -> { android.content.SharedPreferences q = Store.prefs(c); return new JSONObject().put("estado", Jornada.label(c)).put("tempo_ms", Jornada.elapsed(c, now)).put("acumulado_ms", q.getLong(Jornada.ACC, 0)).put("desde", q.getLong(Jornada.SINCE, 0)).put("dia", q.getString(Jornada.DAY, "")).put("pausa_auto", q.getBoolean(Jornada.AUTO, false)).put("pausa_desde", q.getLong(Jornada.PAUSED_AT, 0)).put("ultima_atividade", q.getLong(Jornada.LAST_WORK, 0)).put("em_corrida_ms", Jornada.rideMs(c, now)).put("ontem_ms", q.getLong(Jornada.LAST, 0)); }); // 5.222
        return out;
    }

    static String summary(Context c, String problem) {
        StringBuilder s = new StringBuilder("Corrida Certa " + VERSION + " • " + new SimpleDateFormat("dd/MM HH:mm", Locale.ROOT).format(new Date()) + "\n");
        if (problem != null && !problem.trim().isEmpty()) s.append("Problema: ").append(problem.trim()).append('\n');
        try { s.append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append(" • Android ").append(Build.VERSION.RELEASE).append('\n'); } catch (Throwable ignored) { }
        try { s.append("Acessibilidade: ").append(accessibilityOn(c) ? "ligada" : "DESLIGADA").append(" • serviço ").append(CopilotService.instance != null ? "conectado" : "DESCONECTADO").append(" • na frente: ").append(foreground()).append('\n'); } catch (Throwable t) { s.append("Acessibilidade: erro ").append(t).append('\n'); }
        try { s.append("Rota77: ").append(Rota77Acceptor.status()).append('\n'); } catch (Throwable t) { s.append("Rota77: erro ").append(t).append('\n'); }
        try { JSONObject p = Rota77App.ledger(c).production(System.currentTimeMillis(), null); s.append("Rota77 hoje: R$ ").append(RotaTotal.money(p.optLong("estimated_cents"))).append(" • corridas registradas: ").append(p.optInt("count")).append(" (R$ ").append(RotaTotal.money(p.optLong("counted_cents"))).append(")"); if (p.has("official_cents")) s.append(" • total conferido R$ ").append(RotaTotal.money(p.optLong("official_cents"))); s.append('\n'); } catch (Throwable t) { s.append("Rota77 hoje: erro ").append(t).append('\n'); }
        try { org.json.JSONArray all = Rota77App.ledger(c).snapshot().getJSONArray("offers"); StringBuilder d = new StringBuilder(); int n = 0; for (int i = all.length() - 1; i >= 0 && n < 6; i--) { JSONObject o = all.getJSONObject(i); if (!o.has("click_sent_at") || o.optLong("first_seen") <= 0) continue; String via = "image".equals(o.optString("decision_source")) ? " imagem" : "accessibility".equals(o.optString("decision_source")) ? " direto" : ""; d.append(n++ == 0 ? "" : ", ").append(String.format(Locale.ROOT, "%.1fs", (o.optLong("click_sent_at") - o.optLong("first_seen")) / 1000.0)).append(via); } if (n > 0) s.append("Tempo da oferta até o toque (últimas): ").append(d).append('\n'); } catch (Throwable ignored) { }
        try { String d = Receipt99Reader.diagnostic(); int cut = d.indexOf('\n'); s.append("99: ").append(cut > 0 ? d.substring(0, cut) : d).append('\n'); } catch (Throwable t) { s.append("99: erro ").append(t).append('\n'); }
        try { List<String> lines = Trail.recent(c.getFilesDir(), 30); s.append("Últimos eventos:\n"); for (String l : lines) s.append(l).append('\n'); } catch (Throwable ignored) { }
        return s.length() > 6000 ? s.substring(0, 6000) : s.toString();
    }
}
