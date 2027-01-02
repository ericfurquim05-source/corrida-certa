package br.com.corridacerta;

import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.Bundle;
import android.view.accessibility.AccessibilityNodeInfo;
import br.com.corridacerta.core.Offer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 4.60, pedido do motorista (ele assume o risco): na oferta "Negocia" da 99 abaixo do mínimo (busca + viagem),
 * o app pede o mínimo (4.64: R$1,95/km; R$2,50/km com busca até 1 km). Se um dos 3 botões de valor da 99 já chega lá, toca no menor que chega; senão toca no lápis,
 * escreve o valor e confirma. Na dúvida não toca. Oferta com alerta de mercado/bairro fica de fora. Liga/desliga em Ajustes.
 */
public final class Negocia99 {
    private Negocia99() {}
    public static final String PREF = "negocia99";
    /**
     * 4.66 (regras do motorista): oferta de R$10 ou mais pede R$1,85/km; abaixo de R$10 pede R$2,20/km (4.68: padrão R$15 e R$2,10/km);
     * busca de até 1,2 km pede R$2,50/km. Nunca pede nem aceita menos de R$9. Oferta que já paga a regra é aceita sozinha.
     */
    public static long rateCents = 190, smallRateCents = 210, nearRateCents = 230, smallBelowCents = 2000, minCents = 1000; // 4.95: padrão do dia
    public static double nearKm = 1.5;
    /** 4.67: regras ajustáveis em Ajustes → Regras da 99. */
    /** Pura: a configuração combinada (29/12): Rota e 99 a partir de R$1,50/km; 99 mínimo R$9, negocia a partir de R$1,20/km; Rota abaixo de R$10 a R$2,00/km; 3ª oferta só abaixo de R$2,00/km. */
    public static java.util.Map<String, Integer> padrao() { java.util.Map<String, Integer> m = new java.util.LinkedHashMap<>(); m.put(PREF_99, (int) V5262_RATE); m.put(PREF_MIN99, 900); m.put(PREF_DE99, 120); m.put(PREF_ROTA, (int) V5262_RATE); m.put(PREF_CURTA, (int) V5262_CURTA); m.put(PREF_TERCEIRA_ATE, TERCEIRA_ATE_DEFAULT); m.put(Grande.PREF_VALOR, Grande.VALOR); m.put(Grande.PREF_KM, Grande.KM10); return m; }
    private static final String ANTES = "regua_antes_5266", ANTES_EM = "regua_antes_em_5266";
    /** 5.266 (Eric, 29/12 20:23: "preciso de um botão de restaurar"). Guarda o que estava, para poder desfazer. */
    static void restaura(android.content.Context c) {
        android.content.SharedPreferences p = Store.prefs(c); org.json.JSONObject a = new org.json.JSONObject(); android.content.SharedPreferences.Editor e = p.edit();
        try { java.util.Map<String, Integer> alvo = padrao(); alvo.putAll(Fases.padrao(Fases.atual(c))); /* 5.272: volta a fase que está ligada */ for (java.util.Map.Entry<String, Integer> x : alvo.entrySet()) { if (p.contains(x.getKey())) a.put(x.getKey(), p.getInt(x.getKey(), x.getValue())); e.putInt(x.getKey(), x.getValue()); } for (String b : new String[]{PREF_REGUA, PREF_NEG99, PREF_TERCEIRA, Grande.PREF_ON}) { a.put(b, p.getBoolean(b, true)); e.putBoolean(b, true); } } catch (Exception ignored) { }
        e.putString(ANTES, a.toString()).putLong(ANTES_EM, System.currentTimeMillis()).apply(); load(c);
    }
    static boolean podeDesfazer(android.content.Context c) { return System.currentTimeMillis() - Store.prefs(c).getLong(ANTES_EM, 0) < 30 * 60_000L; }
    static void desfaz(android.content.Context c) {
        android.content.SharedPreferences p = Store.prefs(c); android.content.SharedPreferences.Editor e = p.edit();
        try { org.json.JSONObject a = new org.json.JSONObject(p.getString(ANTES, "{}")); java.util.Iterator<String> it = a.keys(); while (it.hasNext()) { String k = it.next(); Object v = a.get(k); if (v instanceof Boolean) e.putBoolean(k, (Boolean) v); else e.putInt(k, ((Number) v).intValue()); } } catch (Exception ignored) { }
        e.remove(ANTES_EM).apply(); load(c);
    }
    private static void contas(android.content.Context c, android.content.SharedPreferences p, long now) {
        try {
                java.util.Calendar k = java.util.Calendar.getInstance(); k.setTimeInMillis(now);
                k.set(java.util.Calendar.HOUR_OF_DAY, 0); k.set(java.util.Calendar.MINUTE, 0); k.set(java.util.Calendar.SECOND, 0); k.set(java.util.Calendar.MILLISECOND, 0);
                DayTimeline.Day d = DayTimeline.build(Receipt99.merge(c.getFilesDir(), Rota77App.ledger(c).snapshotRecent(k.getTimeInMillis() - 36 * 3600_000L)), k.getTimeInMillis()); // 5.116: só o recente
                lastRideEnd = d.lastEnd;
                carIncomeCents = d.incomeCents; uberTodayCents = 0;
                // 5.78 (Eric, 01/12 14:01): quando o total do Rota foi conferido por ele (valor oficial), vale o oficial + o que veio depois, não só as corridas que o app viu
                try { org.json.JSONObject rp = Rota77App.ledger(c).production(now, null); long rc = rp.optLong("counted_cents"); if (rp.has("official_cents")) { long off = rp.optLong("official_cents") + rp.optLong("after_official_cents"); if (off > rc) carIncomeCents += off - rc; } } catch (Throwable ignored) { }
                // 5.78: o mesmo para a 99: total do dia digitado no Painel + corridas depois dele
                try { org.json.JSONObject jn = Receipt99.completedSnapshot(c.getFilesDir()); String today = Rota77Ledger.day(now); org.json.JSONObject tt = jn.optJSONObject("daily_totals"), man = tt == null ? null : tt.optJSONObject(today);
                    if (man != null) { long cut = man.optLong("saved_at"), seen = 0, after = 0; org.json.JSONArray oa = jn.getJSONArray("offers"); for (int q = 0; q < oa.length(); q++) { org.json.JSONObject o = oa.getJSONObject(q); long at = o.optLong("finished_at"); if (!today.equals(Rota77Ledger.day(at))) continue; seen += o.optLong("paid_cents"); if (at > cut) after += o.optLong("paid_cents"); }
                        long off = man.optLong("cents") + after; if (off > seen) carIncomeCents += off - seen; }
                    // 5.188 (Eric, 10/12 20:13: bolinha em -273 com R$287 de Uber no dia): o ganho do Uber de hoje (lido da tela do Uber) entra no dia — antes só os km dele entravam
                    org.json.JSONObject ut = jn.optJSONObject("uber_totals"), ud = ut == null ? null : ut.optJSONObject(today); if (ud != null) { uberTodayCents = ud.optLong("cents"); carIncomeCents += uberTodayCents; } else uberTodayCents = 0;
                    carIncomeCents += InDrive.dayCents(c.getFilesDir(), today); // 5.216
                    carIncomeCents += BlaBla.dayCents(c.getFilesDir(), today) - BlaBla.dayCostCents(c.getFilesDir(), today); // 5.198: BlaBlaCar também paga o carro; 5.199: menos o pedágio
                } catch (Throwable ignored) { }
                carRefresh(c, p, now);
                org.json.JSONObject rs = new Receipt99(c.getFilesDir()).snapshot();
                inTrip = rs.optJSONObject("active") != null;
                act99At = activity99(rs);
        } catch (Throwable ignored) { }
    }
    public static void load(android.content.Context c) {
        try {
            Geo.keepAlive(c); // 5.44
            android.content.SharedPreferences p = Store.prefs(c);
            Fases.migra(c, p); /* 5.273 */ Grande.load(p); /* 5.269 */ Uber.carregaBonus(p); /* 5.273 */ barsOn = p.getBoolean(PREF_BARS, true); terceiraOn = p.getBoolean(PREF_TERCEIRA, true); terceiraAte = p.getInt(PREF_TERCEIRA_ATE, TERCEIRA_ATE_DEFAULT); /* 5.263 */ // 5.161
            // 5.82 (Eric, 01/12 21:31): NEGOCIAR TUDO. Pede R$2,00/km fora do pico, R$2,50/km com passageiro perto (até 1,5 km) e no pico, até o dobro da oferta;
            // X só abaixo de R$1,10/km (quando a 99 nem mostra o R$/km). Parado 15 min sem corrida: aceita uma a partir de R$1,65/km (R$15+).
            if (!p.getBoolean("n99_v582", false)) p.edit().putInt("n99_rate_big", 200).putInt("n99_rate_small", 200).putInt("n99_rate_near", 250).putInt("n99_small_below", 1500).putFloat("n99_near_km", 1.5f)
                .putInt("n99_max_raise", 100).putInt("n99_neg_floor", 110).putBoolean("n99_encaixe_on", true).putInt("n99_encaixe_rate", 165).putInt("n99_encaixe_min", 15).putInt("rota_neg_alvo", 200).putBoolean("n99_v582", true).apply();
            // 5.83 (Eric, 02/12 10:08): passageiro perto fora do pico também R$2,00/km (R$2,50 não rolou: 11 pedidos, nenhum aceito); no pico segue R$2,50
            // 5.84 (Eric, 02/12 13:38): fora do pico a meta é R$1,85/km (pedido e aceite de corrida abaixo de R$15), 99 e Rota
            if (!p.contains(VoltaCentro.PREF_LONGE)) p.edit().putString(VoltaCentro.PREF_LONGE, VoltaCentro.DEFAULT_LONGE).putString(VoltaCentro.PREF_CENTRO, VoltaCentro.DEFAULT_CENTRO).apply(); // 5.88
            if (!p.getBoolean("n99_v5141", false)) p.edit().putInt("n99_pico_rate", PICO_DIA_5141).putBoolean("n99_v5141", true).apply(); // 5.141 (Eric, 08/12 06:59): pico do dia R$2,20 (igual à noite)
            if (!p.getBoolean("n99_v5130", false)) p.edit().putInt("n99_fora_min", (int) FORA_MIN_5130).putBoolean("n99_v5130", true).apply(); // 5.130 (Eric, 07/12 17:00): mínima R$8,50 na 99 e no Rota; abaixo só a R$2,50/km+
            if (!p.getBoolean("n99_v5127", false)) { // 5.127 (Eric, 07/12 12:47): comida R$1.200/mês, quase toda de casa: entra inteira no custo de vida
                try { java.util.List<CarPlan> cl = CarPlan.all(c); int ci = CarPlan.activeIndex(c); if (ci >= 0) { cl.get(ci).goalCents = GOAL_5127; CarPlan.saveAll(c, cl, ci); } else p.edit().putLong("car_goal", GOAL_5127).apply(); } catch (Throwable ignored) { }
                p.edit().putBoolean("n99_v5127", true).putBoolean("n99_v5126", true).apply();
            }
            if (!p.getBoolean("n99_v5126", false)) { // 5.126 (Eric, 07/12 12:06: "250 km, sobrar 1.800 por mês"): meta de lucro R$6.200/mês
                try { java.util.List<CarPlan> cl = CarPlan.all(c); int ci = CarPlan.activeIndex(c); if (ci >= 0) { cl.get(ci).goalCents = GOAL_5126; CarPlan.saveAll(c, cl, ci); } else p.edit().putLong("car_goal", GOAL_5126).apply(); } catch (Throwable ignored) { }
                p.edit().putBoolean("n99_v5126", true).apply();
            }
            if (!p.getBoolean("n99_v5264", false)) { p.edit().putBoolean("n99_v5264", true).apply(); final java.io.File df = c.getFilesDir(); new Thread(() -> { try { if (new Receipt99(df).arruma29()) Trail.log(df, "ganhos", "acertei as 3 corridas da 99 de 29/12 pelo saldo: R$8,26, R$21,32 e R$12,89"); } catch (Throwable ignored) { } }).start(); } // 5.264
            if (!p.getBoolean("n99_v5125", false)) { try { Rota77App.ledger(c).repairShort20261207(System.currentTimeMillis()); } catch (Throwable ignored) { } p.edit().putBoolean("n99_v5125", true).apply(); } // 5.125
            if (!p.getBoolean("n99_v5124", false)) p.edit().putString(VoltaCentro.PREF_LONGE, VoltaCentro.withNames(p.getString(VoltaCentro.PREF_LONGE, VoltaCentro.DEFAULT_LONGE), "Santo Antônio", "Jardim do Cedro", "Nações"))
                    .putString(VoltaCentro.PREF_CENTRO, VoltaCentro.withNames(p.getString(VoltaCentro.PREF_CENTRO, VoltaCentro.DEFAULT_CENTRO), "Hidráulica")).putBoolean("n99_v5124", true).apply(); // 5.124
            if (!p.getBoolean("n99_v5123", false)) p.edit().putLong(VoltaCentro.PREF_RATE, 140).putBoolean("n99_v5123", true).apply(); // 5.123 (Eric, 07/12): longe, voltar pro centro a partir de R$1,40/km vale mais que esperar
            if (!p.getBoolean("n99_v5120", false)) p.edit().putFloat("hourGreen", 90f).putFloat("hourYellow", 60f).putBoolean("n99_v5120", true).apply(); // 5.120 (Eric, 07/12: "olhar por hora"): R$/hora do cartão verde de R$90, amarelo de R$60 (tempo só da corrida)
            if (!p.getBoolean("n99_v5118", false)) { // 5.118 (Eric, 06/12: "tem que sobrar 3.000 depois de todas as contas"): parado 10 min aceita R$15+ a partir de R$1,45/km; meta de lucro R$7.400/mês
                p.edit().putBoolean("n99_encaixe_on", true).putInt("n99_encaixe_rate", 145).putInt("n99_encaixe_min", 10).putBoolean("n99_v5118", true).apply();
                try { java.util.List<CarPlan> cl = CarPlan.all(c); int ci = CarPlan.activeIndex(c); if (ci >= 0) { cl.get(ci).goalCents = GOAL_5118; CarPlan.saveAll(c, cl, ci); } else p.edit().putLong("car_goal", GOAL_5118).apply(); } catch (Throwable ignored) { }
            }
            if (!p.getBoolean("n99_v5113", false)) p.edit().putInt("n99_fora_curta", 170).putBoolean("n99_v5113", true).apply(); // 5.113 (Eric, 05/12 11:11): fora do pico aceita a partir de R$1,70/km
            if (!p.getBoolean("n99_v5104", false)) p.edit().putInt("n99_pico_min", 1000).putBoolean("n99_v5104", true).apply(); // 5.104 (Eric, 04/12 21:40): mínima do pico R$10
            analisaOn = p.getBoolean("n99_analisa", true); analisaFromCents = p.getInt("n99_analisa_de", 150); maiorPerto = p.getBoolean("n99_maior_perto", true);
            if (!p.getBoolean("n99_v5142", false)) p.edit().putBoolean(Tempo.PREF_ON, true).putInt(Tempo.PREF_RATE, 100).putInt(Tempo.PREF_RATE_OFF, 90).putBoolean("n99_v5142", true).apply(); // 5.142 (Eric, 08/12 11:43): regra por tempo ligada, R$1,00/min no pico e R$0,90 fora
            if (!p.getBoolean("n99_v5155", false)) { // 5.155 (Eric, 08/12 22:51, com 3 apps: "sobe a régua"): fora do pico R$10 e R$2,00/km ou R$1,10/min; pico R$2,60/km só pelo km
                android.content.SharedPreferences.Editor e5 = p.edit().putInt("n99_fora_rate", 200).putInt("n99_fora_curta", 200).putInt("n99_fora_min", 1000).putInt("n99_pico_rate", 260).putInt("n99_pico_noite", 260).putInt(Tempo.PREF_RATE_OFF, 110).putBoolean(Tempo.PREF_ON, true).putBoolean("n99_v5155", true);
                e5.putInt("n99_rate_big", 200).putInt("n99_rate_small", 200); if (p.getInt("n99_rate_near", 200) < 200) e5.putInt("n99_rate_near", 200); // a régua base também (fora do pico vale o menor entre ela e a do fora)
                if (p.getInt("n99_pico_fds", 270) < 260) e5.putInt("n99_pico_fds", 260); if (p.getInt("n99_pico_min", 1200) < 1000) e5.putInt("n99_pico_min", 1000); e5.apply(); }
            Alertas.migrate5170(c); // 5.170
            if (!p.getBoolean("n99_v5164", false)) { // 5.164 (Eric, 09/12 12:49: "fiquei 40 minutos esperando... fora dos horários de pico, vamos botar 1,80 novamente")
                android.content.SharedPreferences.Editor e6 = p.edit().putInt("n99_fora_rate", 180).putInt("n99_fora_curta", 180).putInt("n99_rate_big", 180).putInt("n99_rate_small", 180).putBoolean("n99_v5164", true);
                if (p.getInt("n99_rate_near", 200) > 180) e6.putInt("n99_rate_near", 180); e6.apply(); }
            if (!p.getBoolean("n99_v5163", false)) p.edit().putInt(PREF_PICO_MANHA, 200).putBoolean("n99_v5163", true).apply(); // 5.163 (Eric, 09/12 08:58): pico da manhã R$2,00/km
            if (!p.getBoolean("n99_v5146", false)) { p.edit().putBoolean("geo_on", true).putBoolean("encaixe_apps_on", true).putBoolean("n99_v5146", true).apply(); try { GeoService.ensure(c); } catch (Throwable ignored) { } } // 5.146 (Eric, 08/12 17:20): encaixe entre apps ligado, com o mapa offline do Vale
            if (!p.getBoolean("n99_v5144", false)) p.edit().putInt(Tempo.PREF_RATE, 100).putInt(Tempo.PREF_RATE_OFF, 100).putBoolean(Tempo.PREF_ON, true).putBoolean("n99_v5144", true).apply(); // 5.144 (Eric, 08/12 12:45): "é R$1 o minuto e ponto", pico e fora
            Tempo.rateOffCents = p.getInt(Tempo.PREF_RATE_OFF, 100);
            Tempo.on = p.getBoolean(Tempo.PREF_ON, false); Tempo.rateCents = p.getInt(Tempo.PREF_RATE, 100); Tempo.negCents = p.getInt(Tempo.PREF_NEG, 65); // 5.136: regra por tempo • 5.138 (Eric, 07/12 21:47: "quero ganhar mais, não menos; deixa a regra de hoje"): desligada; liga em Regras > Regra por tempo
            if (!p.getBoolean("n99_v5103", false)) { // 5.103 (Eric, 04/12 21:25): picos do dia R$2,40, noite dom–qui R$2,20, sexta e sábado R$2,70; volta pro centro R$1,60 e parte central maior
                android.content.SharedPreferences.Editor e = p.edit().putInt("n99_pico_rate", 240).putInt("n99_pico_noite", 220).putInt("n99_pico_fds", 270).putLong(VoltaCentro.PREF_RATE, VoltaCentro.RATE_CENTS).putBoolean("n99_v5103", true);
                String cen = p.getString(VoltaCentro.PREF_CENTRO, null);
                if (cen != null) { StringBuilder b = new StringBuilder(cen.trim()); for (String n : new String[]{"Montanha", "Moinhos", "Universitário", "Carneiros"}) if (!java.text.Normalizer.normalize(cen, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase().matches("(?s).*(^|\\n)\\s*" + java.text.Normalizer.normalize(n, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase() + "\\s*($|\\n).*")) b.append('\n').append(n); e.putString(VoltaCentro.PREF_CENTRO, b.toString()); }
                e.apply();
            }
            VoltaCentro.voltaRateCents = p.getLong(VoltaCentro.PREF_RATE, VoltaCentro.RATE_CENTS);
            if (!p.getBoolean("n99_v590", false)) p.edit().putInt("n99_fora_rate", 150).putBoolean("n99_v590", true).apply(); // 5.90: grande a partir de R$1,50/km
            if (!p.getBoolean("n99_v584", false)) p.edit().putBoolean("n99_v583", true).putInt("n99_rate_big", 185).putInt("n99_rate_small", 185).putInt("n99_rate_near", 185).putInt("n99_fora_curta", 185).putInt("rota_neg_alvo", 185).putBoolean("n99_v584", true).apply();
            if (!p.getBoolean("n99_v583", false)) p.edit().putInt("n99_rate_near", 200).putBoolean("n99_v583", true).apply();
            rateCents = p.getInt("n99_rate_big", 190); smallRateCents = p.getInt("n99_rate_small", 210); nearRateCents = p.getInt("n99_rate_near", 230);
            minCents = p.getInt("n99_min", 1000); smallBelowCents = p.getInt("n99_small_below", 2000); nearKm = p.getFloat("n99_near_km", 1.5f); nearMinCents = p.getInt("n99_near_min", 1000);
            dismissOn = p.getBoolean("n99_dismiss", true); maxRaisePct = p.getInt("n99_max_raise", 20); negFloorCents = p.getInt("n99_neg_floor", 180);
            // 5.35 (pedido do Eric, 26/11 22:25): encaixe da 99 desligado (ele faz à mão); carro pago só a partir de R$1,80/km; margem do km vazio R$0,25; perto até 1,7 km
            // 5.36: GPS ligado de novo (o botão do encaixe desligava junto); encaixe entre apps desligado
            if (!p.getBoolean("n99_v536", false)) { p.edit().putBoolean("geo_on", true).putBoolean("encaixe_apps_on", false).putBoolean("n99_v536", true).apply(); try { GeoService.ensure(c); } catch (Throwable ignored) { } }
            if (!p.getBoolean("n99_v535", false)) p.edit().putBoolean("n99_encaixe_on", false).putInt("n99_rate_lucro", 180).putInt("n99_margem_vazio", 25).putFloat("n99_near_km", 1.7f).putBoolean("n99_v535", true).apply();
            // 5.59 (Eric, 30/11 01:55): depois do carro pago, mínimo de R$1,70 por km rodado (99, Rota e cartão da Uber)
            // 5.61 (Eric, 30/11): Rota aceita a partir de R$1,65/km; lista de bairros de Lajeado sai (ela recusava corridas em Porto Alegre)
            if (!p.getBoolean("n99_v561", false)) p.edit().putLong("rota77RateMinCents", 165).putString("bairros_lajeado_backup", p.getString(Alertas.BAIRROS, "")).putString(Alertas.BAIRROS, "").putBoolean("n99_v561", true).apply();
            // 5.62 (Eric, 30/11): Rota aceita a partir de R$1,80/km (não desvalorizar); 99 negocia até +25%
            if (!p.getBoolean("n99_v562", false)) p.edit().putLong("rota77RateMinCents", 180).putInt("n99_max_raise", 25).putBoolean("n99_v562", true).apply();
            // 5.63 (Eric voltou para Lajeado, 30/11): devolve a lista de bairros de Lajeado que a 5.61 tinha guardado
            if (!p.getBoolean("n99_v563", false)) { String bk = p.getString("bairros_lajeado_backup", ""); android.content.SharedPreferences.Editor ed = p.edit().putBoolean("n99_v563", true); if (p.getString(Alertas.BAIRROS, "").trim().isEmpty() && !bk.trim().isEmpty()) ed.putString(Alertas.BAIRROS, bk); ed.apply(); }
            // 5.65 (Eric, 01/12): piso R$1,85/km em tudo (99 e Rota, pagando o carro ou não); 99 negocia mirando R$1,90/km; corrida mínima da 99 volta para R$10 se estiver acima
            if (!p.getBoolean("n99_v565", false)) { android.content.SharedPreferences.Editor ed = p.edit().putInt("n99_rate_lucro", 185).putLong("rota77RateMinCents", 185).putInt("n99_neg_floor", 190).putBoolean("n99_v565", true); if (p.getInt("n99_min", 1000) > 1000) ed.putInt("n99_min", 1000); if (p.getInt("n99_min_pagando", 1000) > 1000) ed.putInt("n99_min_pagando", 1000); ed.apply(); }
            if (!p.getBoolean("n99_v559", false)) p.edit().putInt("n99_rate_lucro", 170).putBoolean("n99_v559", true).apply();
            encaixeOn = p.getBoolean("n99_encaixe_on", true); encaixeRateCents = p.getInt("n99_encaixe_rate", 160);
            encaixeIdleMin = p.getInt("n99_encaixe_min", 10); encaixeBuscaKm = p.getFloat("n99_encaixe_busca", 1.5f);
            turnosOn = p.getBoolean("n99_turnos_on", true); turnoHora = p.getInt("n99_turno_hora", 13);
            // 5.16: tarde e noite a partir de R$1,90/km (antes 2,00); troca uma vez quem ainda estava no 2,00
            if (p.getInt("n99_tarde_version", 0) < 1) { if (p.getInt("n99_tarde_rate", 200) == 200) p.edit().putInt("n99_tarde_rate", 190).apply(); p.edit().putInt("n99_tarde_version", 1).apply(); }
            manhaRateCents = p.getInt("n99_manha_rate", 150); tardeRateCents = p.getInt("n99_tarde_rate", 190); manhaMinCents = p.getInt("n99_manha_min", 960);
            int hh = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
            morningNow = hh >= MORNING_FROM && hh < turnoHora; // 5.01: madrugada (0h–5h) não é manhã: vale a regra da tarde/noite
            carModeOn = p.getBoolean("n99_modo_carro", true);
            // 5.32 (pedido do Eric, 26/11): 250 km por dia e R$0,15 de margem do km vazio; troca uma vez
            if (!p.getBoolean("n99_carro_v532", false)) p.edit().putInt("n99_km_dia", 250).putInt("n99_margem_vazio", 15).putBoolean("n99_carro_v532", true).apply();
            long now = System.currentTimeMillis();
            if (now - encaixeCheckedAt > 15000) { // 5.266: a conta pesada do dia (relê todas as corridas) segurava a oferta na tela; agora só a primeira espera, as outras saem por trás
                boolean primeira = encaixeCheckedAt == 0; encaixeCheckedAt = now;
                if (primeira) contas(c, p, now); else try { Olhos.linha("contas").post(() -> contas(c, p, now)); } catch (Throwable semLinha) { contas(c, p, now); }
            }
            // 5.34: no modo pagar o carro o "parado 10+ min a partir de R$1,50" não vale (26/11 22:13 e 22:19: aceitou R$1,51/km com o carro já pago)
            if (idleBaseDay != dayKey(now)) { idleBaseDay = dayKey(now); idleBaseAt = now; }
            idleNow = !inTrip && !rotaRideNow(c, now) && now - Math.max(Math.max(lastRideEnd, idleBaseAt), Math.max(act99At, askTapAt)) >= encaixeIdleMin * 60_000L; // 5.82: parado 15 min (vale também no modo carro)
            // 5.31: modo pagar o carro: até o carro do dia (aluguel + energia já gasta) estar pago, aceita a partir do custo do km
            // + margem do km vazio e da corrida mínima; depois de pago, só a partir do R$/km de lucro. Substitui os turnos.
            if (carModeOn) { turnosOn = true; morningNow = !carPaid; manhaRateCents = Math.max(payRateCents, MIN_RATE_CENTS); manhaMinCents = p.getInt("n99_min_pagando", 1000); tardeRateCents = Math.max(p.getInt("n99_rate_lucro", 185), MIN_RATE_CENTS); }
            // 5.66: horário de pico manda (vale para 99, Rota e cartão da Uber)
            if (!p.getBoolean("n99_v566", false)) p.edit().putLong("rota77RateMinCents", 155).putInt("n99_neg_floor", 190).putBoolean("n99_v566", true).apply();
            Alertas.migrate568(c); Alertas.migrate569(c);
            // 5.73 (Eric, 01/12 11:58): negociação pede o valor fixo do R$/km (R$2,30 no pico), sem teto de %; só o limite da 99 (o dobro da oferta)
            // 5.81 (Eric, 01/12 20:45): pico R$2,50/km; fora do pico R$1,65/km (corrida de R$15+); Rota negocia tudo mirando R$2,00/km
            if (!p.getBoolean("n99_v581", false)) p.edit().putInt("n99_pico_rate", 250).putInt("n99_fora_rate", 165).putInt("rota_neg_alvo", 200).putBoolean("n99_v581", true).apply();
            if (!p.getBoolean("n99_v580", false)) { android.content.SharedPreferences.Editor ed = p.edit().putBoolean("n99_v580", true).putInt("n99_fora_rate", 150); String old = p.getString("n99_picos", DEFAULT_PICOS); if (!old.contains("21")) ed.putString("n99_picos", old.isEmpty() ? DEFAULT_PICOS : old + ",21:00-23:00"); ed.apply(); } // 5.80
            if (!p.getBoolean("n99_v576", false)) p.edit().putLong("rota77RateMinCents", 150).putBoolean("n99_v576", true).apply(); // 5.76
            if (!p.getBoolean("n99_v573", false)) p.edit().putInt("n99_max_raise", 100).putInt("rota77_max_raise", 100).putBoolean("n99_v573", true).apply();
            if (!p.getBoolean("n99_v567", false)) { android.content.SharedPreferences.Editor ed = p.edit().putBoolean("n99_v567", true); if ("06:30-09:00,11:00-14:00,17:00-20:00".equals(p.getString("n99_picos", ""))) ed.putString("n99_picos", DEFAULT_PICOS); ed.apply(); }
            if (!p.getBoolean("n99_v570", false)) { android.content.SharedPreferences.Editor ed = p.edit().putBoolean("n99_v570", true); String old = p.getString("n99_picos", ""); if (old.isEmpty() || "06:30-09:00,11:00-13:30,17:00-19:30".equals(old) || "06:30-09:00,11:00-14:00,17:00-20:00".equals(old)) ed.putString("n99_picos", DEFAULT_PICOS); ed.apply(); }
            picoOn = p.getBoolean("n99_pico_on", true); picos = p.getString("n99_picos", DEFAULT_PICOS);
            picoNegFloorCents = p.getInt("n99_pico_neg", 200);
            picoBaseCents = p.getInt("n99_pico_rate", PICO_DIA_5141); picoNoiteCents = p.getInt("n99_pico_noite", 220); picoFdsCents = p.getInt("n99_pico_fds", 270); picoRateCents = picoBaseCents; picoMinCents = p.getInt("n99_pico_min", 1200); foraRateCents = Math.max(p.getInt("n99_fora_rate", 150), MIN_RATE_CENTS); foraLongFareCents = p.getInt("n99_fora_longo", 1500); foraShortRateCents = p.getInt("n99_fora_curta", 200); rotaNegTargetCents = p.getInt("rota_neg_alvo", 200); foraMinCents = p.getInt("n99_fora_min", 900);
            java.util.Calendar cal = java.util.Calendar.getInstance(); int mod = cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + cal.get(java.util.Calendar.MINUTE); peakNow = inPeak(picos, mod);
            picoManhaCents = Math.max(p.getInt(PREF_PICO_MANHA, 200), MIN_RATE_CENTS);
            if (peakNow) picoRateCents = peakRateFor(picos, mod, cal.get(java.util.Calendar.DAY_OF_WEEK), picoBaseCents, picoNoiteCents, picoFdsCents); // 5.102: último pico da noite
            if (peakNow && mod < MANHA_ATE_MIN) picoRateCents = picoManhaCents; // 5.163: o primeiro pico (manhã) tem régua própria
            if (picoOn) { turnosOn = true; morningNow = !peakNow; manhaRateCents = foraRateCents; manhaMinCents = foraMinCents; tardeRateCents = picoRateCents; if (peakNow) minCents = Math.max(minCents, picoMinCents); }
            RotaNegociaPolicy.carRateCents = picoOn ? (peakNow ? picoRateCents : foraRateCents) : carModeOn ? (carPaid ? tardeRateCents : payRateCents) : 0; // 5.39: Rota 77 na mesma régua
            reguaOn = p.getBoolean(PREF_REGUA, true);
            if (!p.getBoolean("n99_v5243", false)) p.edit().putBoolean(PREF_NEG99, true).putInt(PREF_99, 220).putInt(PREF_MIN99, MIN99_DEFAULT).putBoolean("n99_v5243", true).apply();
            // 5.262 (Eric, 29/12 09:11, voltando pra Lajeado: "Rota, 99, tudo que tocar 1,50 ali, nós vamos ter que rodar... já deixa tudo configurado"): uma vez só, depois ele ajusta nos botões do painel
            if (!p.getBoolean("n99_v5262", false)) { p.edit().putBoolean(PREF_REGUA, true).putBoolean(PREF_NEG99, true).putInt(PREF_ROTA, V5262_RATE).putInt(PREF_99, V5262_RATE).putInt(PREF_MIN99, 900).putInt(PREF_DE99, 120).putInt(PREF_CURTA, V5262_CURTA)
                    .putLong("rota77RateMinCents", V5262_RATE).putLong("rota77MinFareCents", 900).putLong("fareGreenCents", 200).putLong("fareYellowCents", V5262_RATE).putBoolean("n99_v5262", true).apply(); reguaOn = true; FareColors.load(c); RotaNegociaPolicy.acceptRateCents = V5262_RATE;
                try { Conecta.log(c, "régua nova: Rota e 99 a partir de R$1,50/km rodado; Rota abaixo de R$10 a R$2,00/km; 99 mínimo R$9 e negocia a partir de R$1,20/km"); } catch (Throwable ignored) { } }
            neg99 = p.getBoolean(PREF_NEG99, true); min99 = p.getInt(PREF_MIN99, MIN99_DEFAULT); de99 = p.getInt(PREF_DE99, DE99_DEFAULT); // 5.243
            n99Cents = p.getInt(PREF_99, N99_DEFAULT); reguaCents = p.getInt(PREF_ROTA, (int) REGUA_RATE_CENTS); curtaCents = p.getInt(PREF_CURTA, (int) REGUA_CURTA_RATE); /* 5.236 */ Curta.on = reguaOn; Curta.minCents = p.getInt(Curta.PREF_MIN, Curta.MIN_PADRAO); // 5.291
            if (!p.getBoolean("n99_v5235", false)) { p.edit().putLong("fareGreenCents", REGUA_RATE_CENTS).putLong("fareYellowCents", 220).putBoolean("n99_v5235", true).apply(); FareColors.load(c); } // 5.235: cor do cartão da 99 e do Rota pela régua nova
            if (!p.getBoolean("n99_v5213", false)) p.edit().putBoolean(Filtros.VALOR_ON, false).putBoolean(Filtros.BUSCA_ON, false).putBoolean(Filtros.CORRIDA_ON, false).putBoolean("n99_v5213", true).apply(); // 5.213 (17/12 03:38: "valor máximo R$20" recusou R$24,66 e R$32,78 na 99 e R$21,55 no Rota)
            if (!p.getBoolean("n99_v5212", false)) p.edit().putBoolean(Filtros.BUSCA_ON, false).putBoolean(Filtros.CORRIDA_ON, false).putBoolean("n99_v5212", true).apply(); // 5.212: "tira filtro de tudo" (só mercado e parada continuam)
            if (!p.getBoolean("n99_v5211", false)) p.edit().putBoolean(Filtros.CORRIDA_ON, false).putBoolean("n99_v5211", true).apply(); // 5.211 (Eric, 16/12 13:25: "tira a programação que eu coloquei"): "corrida máxima 4 km" recusava R$23,90, R$17,71 e R$13,08 no Rota e quase tudo na 99
            if (!p.getBoolean("n99_v5210", false)) p.edit().putBoolean(PREF_BARS, false).putBoolean("n99_v5210", true).apply(); // 5.210 (Eric, 16/12 08:52: "tem que voltar a usar o lápis no 99")
            if (!p.getBoolean("n99_v5209", false)) { p.edit().putBoolean(Filtros.BUSCA_ON, true).putInt(Filtros.BUSCA_KM, Filtros.BUSCA_DEFAULT).putBoolean("n99_v5209", true).apply(); } // 5.209 (Eric, 16/12 06:55: "passou de 3 km de busca não pega")
            if (!p.getBoolean("n99_v5203", false)) { if ("2026-12-15".equals(Rota77Ledger.day(System.currentTimeMillis()))) p.edit().putFloat(PREF_FORA_KM + "2026-12-15", 200f).apply(); p.edit().putBoolean("n99_v5203", true).apply(); } // 5.203 (Eric, 15/12 12:45): volta de Gramado, 200 km fora da média
            foraKmHoje = p.getFloat(PREF_FORA_KM + Rota77Ledger.day(System.currentTimeMillis()), 0f);
            if (reguaOn) { double kt = mediaKm(kmTodayUsed, foraKmHoje); mediaDayCents = mediaDay(carIncomeCents, kt); mediaRateCents = mediaNeed(carIncomeCents, kt, p.getInt("n99_km_dia", MEDIA_KM_DIA), MEDIA_ALVO_CENTS, reguaCents, reguaCents); applyRegua(); } else mediaRateCents = 0; // 5.200 • 5.202: média do dia
        } catch (Throwable ignored) { }
    }
    /** 5.200 (Eric, 15/12 11:59: "corrida mínima R$10, mínimo no km rodado 2,20. Pra longe, pra perto, pra tudo 2,20"; Rota "só corridão, 20, 30 pila").
     *  Régua única na 99: aceita a partir de R$10 e R$2,20/km rodado, a qualquer hora; abaixo negocia até lá ou recusa. Sem pico, encaixe, volta pro centro,
     *  corrida longa a R$1,50, corridinha abaixo da mínima nem regra por tempo. Rota: só corridão (R$20+ e R$2,20/km), o resto recusa, sem negociar. */
    public static final String PREF_REGUA = "n99_regua_5200";
    public static final int V5262_RATE = 150, V5262_CURTA = 200;
    /** 5.212 (Eric, 16/12 14:42: "a gente tá muito exigente pra uma cidade do interior... R$2 o km, e no pico uns 20% pra cima, 2,40"): régua R$2,00/km rodado
     *  (pico R$2,40) na 99 e no Rota; sem as faixas de corrida grande; negocia no lápis tudo que der (99 e Rota). */
    /** 5.235 (Eric, 23/12 18:59, depois do dia de Black em Porto Alegre: "não importa a plataforma, tem que ser acima de 2,50; abaixo de 10 reais tem que ser
     *  3,50 o km rodado"): uma régua só na 99, no Rota e no aviso do Uber. Saem o corridão a R$1,50, R$13+ a R$1,90 e a volta pro centro mais barata. */
    public static final long REGUA_RATE_CENTS = 250, REGUA_MIN_CENTS = 1000, ROTA_CORRIDAO_CENTS = 2000;
    /** 5.201 (Eric, 15/12 12:25): R$2,10/km rodado a partir de R$10; abaixo de R$10 só a partir de R$3,00/km (corridinha, a partir de R$6);
     *  no pico só a partir de R$2,70/km; negocia o que começa em R$1,50/km pra cima, pedindo a régua. */
    /** 5.207 (Eric, 16/12 05:58: "tudo que pague 20 pila acima de 1,50 vamos se agarrar... corrida grande pra otimizar nosso tempo"): corridão
     *  (R$20 ou mais) a partir de R$1,50/km rodado, na 99 e no Rota. */
    public static final long CORRIDAO_CENTS = 2000, CORRIDAO_RATE = 150; public static volatile boolean grandesOn = false; // 5.212: faixas de corrida grande desligadas (régua única R$2,00)
    /** 5.207 (Eric, 16/12 05:59: "no 99, tudo que for acima de 1,70 que pague mais que R$15, vão se agarrar também"). */
    public static final long MEDIA_CORRIDA_CENTS = 1500, MEDIA_CORRIDA_RATE = 170;
    /** Pura: corrida grande que paga? R$20+ a R$1,50/km ou R$15+ a R$1,70/km. */
    public static boolean corridaoOk(long cents, double km) { if (!(km > 0)) return false; return (cents >= CORRIDAO_CENTS && cents >= km * CORRIDAO_RATE - 1e-6) || (cents >= MEDIA_CORRIDA_CENTS && cents >= km * MEDIA_CORRIDA_RATE - 1e-6); }
    public static final long REGUA_PICO_CENTS = 250, REGUA_CURTA_RATE = 350, REGUA_CURTA_MIN = 600, REGUA_NEG_FROM = 150;
    /** Pura: a régua de agora (pico ou não). */
    public static long reguaRate(boolean peak) { return reguaCents; } // 5.215 (Eric, 17/12 05:49: "pode tirar o bagulho do horário de pico"): sem régua de pico
    /** 5.215 (Eric, 17/12 05:49: "99 a gente vai aceitar só corridão bom... toca R$3 km, essas corridas que a gente vai aceitar no 99 só"): na 99 só
     *  corrida a R$3,00/km rodado (a partir de R$6) ou corridão de R$20+ a R$1,90/km; o resto X, sem negociar (a 99 ocupa a tela o dia todo). */
    public static volatile boolean so99 = true;
    /** 5.243 (Eric, 26/12 17:45: "o 99 pode voltar a negociar... corrida mínima 9 pila... e 2,20 o km rodado"): paga o mínimo e o R$/km, aceita; abaixo disso pede
     *  exatamente a régua (até o dobro, que é o limite da 99); se nem assim chega, X. Tudo se ajusta no painel. */
    public static final String PREF_NEG99 = "regua_99_negocia", PREF_MIN99 = "regua_99_min", PREF_DE99 = "regua_99_neg_de"; public static final int MIN99_DEFAULT = 900, DE99_DEFAULT = 140;
    public static volatile boolean neg99 = false; public static volatile long min99 = MIN99_DEFAULT, de99 = DE99_DEFAULT;
    public static boolean negocia99() { return reguaOn && so99 && neg99; }
    /** Pura: quanto essa corrida tem que pagar na 99. */
    public static long precisa99(double km) { return Math.max(min99, (long) Math.ceil(km * n99Cents / 10.0 - 1e-9) * 10); }
    /** 5.235: a mesma régua de todas (R$2,50/km; abaixo de R$10, R$3,50/km). */
    /** 5.236 (Eric, 23/12 21:45: "corrida na 99 só a R$3; menos que isso pode recusar todas... deixa esses filtros pra mim depois subir eles"):
     *  a 99 tem R$/km próprio (R$3,00) e os três valores se ajustam no painel, sem atualização. Abaixo de R$10 vale o maior entre a corridinha e o da 99. */
    public static final String PREF_99 = "regua_99_rate", PREF_ROTA = "regua_rota_rate", PREF_CURTA = "regua_curta_rate"; public static final int N99_DEFAULT = 300;
    public static volatile long n99Cents = N99_DEFAULT, reguaCents = REGUA_RATE_CENTS, curtaCents = REGUA_CURTA_RATE;
    public static long n99Need(long cents) { return cents < REGUA_MIN_CENTS ? Math.max(n99Cents, curtaCents) : n99Cents; }
    public static boolean n99Ok(long cents, double km) { if (Curta.pequena(cents)) return Curta.ok(cents, km); /* 5.291 */ if (neg99) return km > 0 && cents >= min99 && cents >= km * n99Cents - 1e-6; /* 5.243 */ return km > 0 && cents >= REGUA_CURTA_MIN && cents >= km * n99Need(cents) - 1e-6; }
    /** 5.215: Rota R$13+ a R$1,90/km; R$10 a R$13 a R$2,00/km; abaixo de R$10 a R$3,00/km (a partir de R$6). */
    public static String reguaTxt() { if (Curta.on) return money(reguaCents) + "/km; " + Curta.regra(); return money(reguaCents) + "/km; abaixo de R$10, " + money(curtaCents) + "/km"; }
    public static String n99Txt() { if (Curta.on) return money(n99Cents) + "/km; " + Curta.regra(); if (neg99) return money(n99Cents) + "/km, mínimo " + money(min99); return money(n99Cents) + "/km; abaixo de R$10, " + money(n99Need(0)) + "/km"; }
    /** 5.220: a imagem é do cartão de oferta do Uber (UberX/Comfort/Black, "verificado")? Pura. */
    public static boolean uberScreen(String raw) { String n = raw == null ? "" : raw.toLowerCase(java.util.Locale.ROOT); return n.contains("uberx") || n.contains("uber x ") || n.contains("comfort") || n.contains("uber black") || (n.contains("uber") && n.contains("verificado")); }
    /** 5.219: o motivo da recusa no Rota, com a régua que valeu. Pura. */
    public static String rotaRuleTxt(long fare, double rate) { String r = Double.isNaN(rate) ? "?" : money(Math.round(rate * 100)); if (Curta.pequena(fare)) return Curta.regra() + "; pagava " + (rate > 0 ? Curta.conta(fare, fare / 100.0 / rate) : r + "/km"); return (fare < REGUA_MIN_CENTS ? "abaixo de R$10 precisa " + money(curtaCents) + "/km" : "precisa " + money(reguaCents) + "/km") + "; pagava " + r + "/km"; }
    static long reguaRateNow() { return Math.max(reguaRate(picoOn && peakNow), mediaRateCents); }
    /** 5.202 (Eric, 15/12 12:32: "a 99 não consegue calcular isso sozinha, conforme a gente for fazendo as corridas do Uber?"): a 99 sobe a régua sozinha
     *  para o dia fechar em R$2,10 por km rodado, contando tudo que entrou hoje (Uber, 99, Rota, BlaBla) e o km do dia. Nunca abaixo de R$2,10, no máximo R$3,00. */
    public static final long MEDIA_ALVO_CENTS = 210, MEDIA_TETO_CENTS = 250; public static final int MEDIA_KM_DIA = 250, MEDIA_RESTO_MIN_KM = 60, MEDIA_KM_INICIO = 20;
    public static volatile long mediaRateCents = 0; public static volatile long mediaDayCents = -1;
    /** 5.203 (Eric, 15/12 12:45: "tira 200 km da conta... rodei de bobeira, volta de Gramado; coloca como gasto"): km de viagem/deslocamento do dia que
     *  não entram na média (a energia deles continua no custo do dia, pelo km do financeiro). */
    public static final String PREF_FORA_KM = "media_fora_km_"; public static volatile double foraKmHoje = 0;
    /** Pura: km do dia que contam na média. */
    public static double mediaKm(double kmToday, double foraKm) { return Math.max(0, kmToday - Math.max(0, foraKm)); }
    public static void setForaKmHoje(android.content.Context c, double km) { try { Store.prefs(c).edit().putFloat(PREF_FORA_KM + Rota77Ledger.day(System.currentTimeMillis()), (float) Math.max(0, km)).apply(); load(c); } catch (Throwable ignored) { } }
    /** Pura: R$/km que as próximas corridas precisam pagar para o dia fechar na média alvo (planejando kmDia; sobra pelo menos 60 km). */
    public static long mediaNeed(long incomeCents, double kmToday, int kmDia, long alvo, long base, long teto) {
        if (!(kmToday >= MEDIA_KM_INICIO)) return base;
        double rest = Math.max(MEDIA_RESTO_MIN_KM, kmDia - kmToday);
        long need = (long) Math.ceil((alvo * (kmToday + rest) - incomeCents) / rest / 10.0 - 1e-9) * 10;
        return Math.max(base, Math.min(teto, need));
    }
    /** Pura: média do dia em centavos por km (-1 sem km). */
    public static long mediaDay(long incomeCents, double kmToday) { return kmToday >= 1 ? Math.round(incomeCents / kmToday) : -1; }
    public static String mediaInfo() { if (!reguaOn) return ""; String m = mediaDayCents < 0 ? "sem km hoje ainda" : "média do dia " + money(mediaDayCents) + "/km"; return m + (foraKmHoje > 0 ? " (sem " + Math.round(foraKmHoje) + " km de viagem)" : "") + " • 99 a partir de " + money(n99Cents) + "/km"; }
    public static volatile boolean reguaOn = false;
    public static boolean reguaEnabled(android.content.Context c) { try { return Store.prefs(c).getBoolean(PREF_REGUA, true); } catch (Throwable t) { return true; } }
    public static void setRegua(android.content.Context c, boolean on) { try { Store.prefs(c).edit().putBoolean(PREF_REGUA, on).apply(); load(c); } catch (Throwable ignored) { } }
    /** Pura: a régua única aceita esse valor nesses km rodados? */
    public static boolean reguaOk(long cents, double km) { return reguaOk(cents, km, false); }
    public static boolean reguaOk(long cents, double km, boolean peak) { if (!(km > 0)) return false; if (Curta.pequena(cents)) return Curta.ok(cents, km); if (cents < REGUA_MIN_CENTS) return cents >= REGUA_CURTA_MIN && cents >= km * curtaCents - 1e-6; return cents >= km * reguaRate(peak) - 1e-6; }
    /** Pura: corridão do Rota (R$20+ e R$2,20/km rodado). rate em R$/km. */
    /** 5.210 (simulação com as ofertas de 02 a 11/12): no Rota a regra "R$15+ a R$1,50/km ou R$10+ a R$2,00/km" dá ~R$45/dia a mais que só o corridão. */
    public static final long ROTA_MEDIA_CENTS = 1500, ROTA_MEDIA_RATE = 150, ROTA_CURTA_CENTS = 1000, ROTA_CURTA_RATE = 200;
    public static boolean rotaCorridaoOk(long fare, double rate) { return rotaOk(fare, rate, picoOn && peakNow); }
    /** 5.212: Rota na mesma régua da 99: R$10+ a R$2,00/km (pico R$2,40); abaixo de R$10 só a R$3,00/km (a partir de R$6). Pura. */
    public static boolean rotaOk(long fare, double rate, boolean peak) { if (Double.isNaN(rate) || Double.isInfinite(rate)) return false; long r = Math.round(rate * 100); if (Curta.pequena(fare)) return rate > 0 && Curta.ok(fare, fare / 100.0 / rate); if (fare < REGUA_MIN_CENTS) return fare >= REGUA_CURTA_MIN && r >= curtaCents; return r >= reguaCents; } // 5.235
    /** Pura: volta pro centro (longe e voltando): a partir de R$10 e R$1,60/km (5.210: voltou na régua única; Eric 16/12 08:52 em Estrela). */
    public static boolean voltaOk(long cents, double km, long rate) { return km > 0 && cents >= REGUA_MIN_CENTS && cents >= km * rate - 1e-6; }
    /** Põe todas as réguas da 99 em R$2,20/km e R$10. */
    public static void applyRegua() {
        long r = reguaRateNow();
        rateCents = smallRateCents = nearRateCents = r; minCents = nearMinCents = REGUA_MIN_CENTS;
        picoRateCents = picoBaseCents = picoNoiteCents = picoFdsCents = picoManhaCents = reguaCents; foraRateCents = foraShortRateCents = manhaRateCents = reguaCents; tardeRateCents = rotaNegTargetCents = r;
        picoMinCents = foraMinCents = manhaMinCents = REGUA_MIN_CENTS;
        encaixeOn = false; analisaOn = false; Tempo.on = false;
        RotaNegociaPolicy.carRateCents = r;
    }
    /**
     * 4.89 modo encaixe: parado há {@link #encaixeIdleMin} min sem corrida, ou já em corrida e a próxima busca é curta,
     * aceita/pede a partir de {@link #encaixeRateCents}/km (o valor mínimo da corrida e os alertas continuam valendo).
     */
    public static boolean encaixeOn = true, inTrip, idleNow;
    /** 4.90: teto do pedido (+% sobre a oferta) e o R$/km mínimo para valer a pena negociar. */
    public static int maxRaisePct = 20; public static long negFloorCents = 180; public static boolean dismissOn = true;
    private static long idleBaseAt = 0; private static int idleBaseDay = -1;
    static boolean rotaRideNow(android.content.Context c, long now) { try { return Rota77App.ledger(c).activeRideSince(now) > 0; } catch (Throwable t) { return false; } }
    static int dayKey(long t) { java.util.Calendar k = java.util.Calendar.getInstance(); k.setTimeInMillis(t); return k.get(java.util.Calendar.YEAR) * 400 + k.get(java.util.Calendar.DAY_OF_YEAR); }
    /** 5.82: abaixo disso (a 99 nem mostra o R$/km) vai direto pro X; acima, sempre tenta negociar. */
    public static final long X_BELOW_CENTS = 110;
    /** 5.89 (Eric, 03/12 06:40): no pico, na 99 só negocia oferta de R$1,80/km rodado pra cima (inclusive passageiro perto); abaixo disso X direto, pra não perder tempo. */
    public static long picoNegFromCents = 190; // 5.112: no pico só negocia a partir de R$1,70/km • 5.155 (Eric, 08/12 22:51): R$1,90/km no pico
    /** 5.155 (Eric, 08/12 22:51: "fora do pico só negocia acima de R$1,80; abaixo disso só recusa"). */
    public static long foraNegFromCents = 180;
    static boolean peakStrict() { return picoOn && peakNow && !idleNow; }
    /** 5.112: a trava de negociação do pico vale sempre no pico, parado ou não (08:03 de 05/12: achou que estava parado e negociou R$1,24/km). */
    static boolean peakNeg() { return picoOn && peakNow; }
    /** 5.104 (Eric, 04/12 21:38): meio-termo. Oferta que iria pro X mas paga a partir de R$1,50/km (e R$8+) fica na tela para ele
     *  analisar, com o cartão e a voz; o X automático fica só para o que é ruim de verdade. */
    public static boolean analisaOn = true, maiorPerto = true; public static long analisaFromCents = 150;
    public static boolean analisa(long offerCents, double km) { return !Tempo.on && analisaOn && !curtaRuim(offerCents, km) && offerCents >= 800 && km > 0 && offerCents >= km * Math.max(analisaFromCents, peakNeg() ? xBelow() : 0) - 1e-6; } // 5.112: no pico abaixo de R$1,70/km não fica na tela, vai pro X
    private static final java.util.Map<String, Long> analisaDito = new java.util.HashMap<>();
    /** Deixa para analisar (não toca X) e fala uma vez por oferta. */
    static boolean leaveForAnalysis(CopilotService s, List<String> lines, String key, long now) {
        double[] f = Receipt99.offerFacts(String.join(" \n ", lines));
        if (f == null || f[0] <= 0 || !(f[1] + f[2] > 0)) return false;
        long offer = Math.round(f[0] * 100); double km = f[1] + f[2];
        if (!analisa(offer, km)) return false;
        Long t = analisaDito.get(key);
        if (t == null || now - t > 60_000L) {
            analisaDito.put(key, now); if (analisaDito.size() > 50) analisaDito.clear();
            log(s, "deixou para você analisar: " + money(offer) + " em " + String.format(new Locale("pt", "BR"), "%.1f", km) + " km (" + money(Math.round(offer / km)) + "/km)");
            Voz.say(s, "Olha o noventa e nove"); // 5.270: curto
        }
        return true;
    }
    /** 5.108 (Eric, 05/12 07:03: pediu R$10,71 numa de R$9,74 a R$3,93/km e 5 s depois tocou X por causa de outra oferta da lista):
     *  depois de pedir valor, não toca X por 25 s; o passageiro está respondendo. */
    static volatile long askTapAt = 0;
    /** 5.112 (Eric, 05/12 08:03): corrida da 99 que o app não viu começar não contava como trabalho e ele se achava "parado". Última coisa da 99
     *  (recibo, avaliação, pedido de valor, corrida em andamento) zera o relógio de parado. Pura (testável). */
    static volatile long act99At = 0;
    public static long activity99(org.json.JSONObject snap) {
        if (snap == null) return 0; long t = 0;
        org.json.JSONObject o;
        if ((o = snap.optJSONObject("last_receipt")) != null) t = Math.max(t, Math.max(o.optLong("at"), o.optLong("seen")));
        if ((o = snap.optJSONObject("pending_rating")) != null) t = Math.max(t, o.optLong("at"));
        if ((o = snap.optJSONObject("active")) != null) t = Math.max(t, Math.max(o.optLong("confirmed_at"), o.optLong("trip_seen_at")));
        org.json.JSONArray n = snap.optJSONArray("negs"); if (n != null && n.length() > 0) t = Math.max(t, n.optJSONObject(n.length() - 1).optLong("at"));
        return t;
    }
    public static final long NO_X_AFTER_ASK_MS = 25_000L;
    public static boolean xBlockedAfterAsk(long now, long askAt) { return askAt > 0 && now - askAt >= 0 && now - askAt < NO_X_AFTER_ASK_MS; }
    static long xBelow() { if (negocia99()) return de99; if (reguaOn) return REGUA_NEG_FROM; /* 5.201: negocia a partir de R$1,50/km */ return peakNeg() ? picoNegFromCents : foraNegFromCents; } // 5.155: fora do pico R$1,80/km (antes R$1,10)
    static String xBelowTxt() { if (negocia99()) return "oferta abaixo de " + money(de99) + "/km"; if (reguaOn) return "oferta abaixo de R$1,50/km"; /* 5.201 */ return peakNeg() ? "pico: oferta abaixo de R$" + String.format(java.util.Locale.ROOT, "%.2f", picoNegFromCents / 100.0).replace('.', ',') + "/km não negocia" : "oferta abaixo de R$1,10/km (a 99 nem mostra o R$/km)"; }
    /** 5.87 (Eric, 02/12 20:32): corrida abaixo da mínima (R$10) que paga R$2,50/km rodado ou mais aceita direto (a partir de R$6), sem negociar:
     *  em 02/12 dezenas de corridinhas a R$2-3/km se perderam tentando subir para a mínima. */
    public static final long SHORT_OK_MIN_CENTS = 850, SHORT_OK_RATE_CENTS = 270; // 5.131: corridinha só a partir de R$8,50 e R$2,70/km (antes R$7 e R$2,50) // 5.98 (Eric, 04/12): corridinha a partir de R$7 (a mínima do Rota é R$7,67)
    static boolean shortOk(long offer, double km, long min) { if (reguaOn && Curta.pequena(offer)) return Curta.ok(offer, km); if (reguaOn) return offer >= REGUA_CURTA_MIN && offer < REGUA_MIN_CENTS && km > 0 && offer >= km * curtaCents - 1e-6; /* 5.201 */ return offer >= SHORT_OK_MIN_CENTS && offer < min && km > 0 && offer >= km * SHORT_OK_RATE_CENTS - 1e-6; }
    /** 5.118: R$3.000 de sobra + custo de vida (R$5.090) − comida da rua que já é lançada no app (~R$750). */
    public static final long GOAL_5118 = 740000;
    /** 5.126: R$1.800 de sobra (rodando ~250 km/dia) + custo de vida R$5.090 − comida da rua já lançada (~R$690). */
    public static final long GOAL_5126 = 620000;
    /** 5.127: R$1.800 de sobra + custo de vida R$4.790 (comida R$1.200 em vez de R$1.500, toda contada aqui; não desconta mais a comida lançada no app). */
    public static final long GOAL_5127 = 659000;
    /** 5.130: corrida mínima fora do pico (99 e Rota). Abaixo disso só a curta a R$2,50/km ou mais. */
    public static final long FORA_MIN_5130 = 850;
    /** 5.141: pico do dia R$2,20/km (era R$2,40): de manhã só vinha corridinha e a de R$21,91 a R$2,19/km ficava negociando. */
    public static final int PICO_DIA_5141 = 220;
    /** 5.131 (Eric, 07/12 17:06: "abaixo de 8,50 não precisa nem aceitar; corridinha tem que pagar R$2,70, R$2,80, até R$3/km"):
     *  em qualquer horário, nada abaixo de R$8,50; e corrida de até R$10 só a partir de R$2,70/km. Vale para aceitar, para o botão e para o lápis. */
    public static final long CURTA_MIN_CENTS = 850, CURTA_FARE_CENTS = 1000, CURTA_RATE_CENTS = 270;
    /** Pura: esse valor por esses km é corridinha que não paga? */
    public static boolean curtaRuim(long cents, double km) { if (reguaOn && km > 0 && Curta.pequena(cents)) return !Curta.ok(cents, km); if (negocia99()) return cents > 0 && km > 0 && !n99Ok(cents, km); if (reguaOn) return cents > 0 && cents < REGUA_MIN_CENTS && (cents < REGUA_CURTA_MIN || (km > 0 && cents < km * curtaCents - 1e-6)); /* 5.201 */ return cents > 0 && cents < CURTA_FARE_CENTS && (cents < CURTA_MIN_CENTS || (km > 0 && cents < km * CURTA_RATE_CENTS - 1e-6)); }
    /** Pura: quanto pedir numa corridinha para pagar a regra (R$8,50 e R$2,70/km), arredondado para cima em 10 centavos. */
    public static long curtaNeed(double km) { if (negocia99()) return precisa99(km); if (reguaOn) return Math.max(REGUA_CURTA_MIN, (long) Math.ceil(km * curtaCents / 10.0 - 1e-9) * 10); /* 5.201 */ return Math.max(CURTA_MIN_CENTS, (long) Math.ceil(km * CURTA_RATE_CENTS / 10.0 - 1e-9) * 10); }
    /** 5.131: passa o plano pela regra da corridinha: aceite/botão que não paga vira X; lápis sobe o pedido (até o dobro) ou vira X. */
    static Plan curtaGate(Plan p, long offer) {
        if (p == null || !(p.km > 0) || p.byTime) return p; // 5.136: na regra por tempo só o tempo decide
        boolean x = false; long ask = -1;
        if ((p.kind == 3 || p.kind == 1) && curtaRuim(p.cents, p.km)) x = true;
        else if (p.kind == 0 && !xReason(p.why) && offer > 0 && curtaRuim(offer, p.km) && curtaNeed(p.km) > offer * 2) { x = true; }
        else if (p.kind == 2 && curtaRuim(p.cents, p.km)) { long need = curtaNeed(p.km); if (offer > 0 && need > offer * 2) x = true; else ask = need; }
        if (!x && ask < 0) return p;
        long shown = p.kind == 0 ? offer : p.cents; double r = shown / 100.0 / p.km;
        Plan q = x ? new Plan(0, -1, -1, null, "corridinha: " + money(shown) + " a " + String.format(new Locale("pt", "BR"), "R$%.2f", r) + "/km (" + (reguaOn && so99 ? "a 99 pede " + n99Txt() : "abaixo de R$8,50 ou de R$2,70/km") + ")")
                   : new Plan(2, p.line, ask, p.box, p.why + " • pede " + money(ask));
        q.key = p.key; q.text = p.text; q.km = p.km; q.pickupKm = p.pickupKm; q.offerCents = p.offerCents; q.rateNeeded = p.rateNeeded;
        return q;
    }
    /** Pura: corrida mínima do Rota agora (pico: a maior entre a do Rota e a do pico; fora: a do app, mesmo que a do Rota seja menor). */
    public static long rotaMinCents(boolean peak, long rotaMin) { return peak ? Math.max(rotaMin, picoMinCents) : foraMinCents; }
    public static long encaixeRateCents = 160, lastRideEnd; public static int encaixeIdleMin = 10; public static double encaixeBuscaKm = 1.5;
    private static long encaixeCheckedAt;
    /**
     * 4.99 turnos: até {@link #turnoHora}h (manhã) aceita a partir de {@link #manhaRateCents}/km para pagar o carro;
     * depois disso (tarde e noite) só aceita a partir de {@link #tardeRateCents}/km; o encaixe e a negociação (até o mínimo de negociação) valem nos dois turnos.
     */
    public static final int MORNING_FROM = 5;
    private static final java.util.Map<String, Long> seenKeys = new java.util.HashMap<>();
    /** 5.31: modo pagar o carro. */
    public static boolean carModeOn, carPaid; public static long payRateCents = 110, carCostCents, carIncomeCents, carRentCents, uberTodayCents; public static double energyKmCents = 28;
    public static volatile double kmTodayUsed = 0;
    /** 5.64 (Eric, 01/12): nunca roda abaixo de R$1,54/km rodado, nem para pagar o carro (é o custo real para tirar R$4 mil/mês a 300 km/dia). */
    public static final long MIN_RATE_CENTS = 150; // 5.66: piso absoluto (custo real R$1,54/km)
    /** 5.66 (Eric, 01/12 06:39): horário de pico x fora do pico. No pico só a partir de R$2,30/km e R$12; fora do pico a partir de R$1,55/km e R$9. Média perto de R$2/km. */
    public static final String DEFAULT_PICOS = "06:30-08:30,11:30-13:30,17:00-19:00,21:00-23:00"; // 5.70: picos de 2h; 5.80: + 21h-23h
    public static boolean picoOn = false, peakNow = false; public static String picos = DEFAULT_PICOS; // picoOn: load() liga pelo ajuste (padrão ligado)
    public static long picoRateCents = 250, picoMinCents = 1200, foraRateCents = 150, foraMinCents = 900;
    /** 5.80 (Eric, 01/12 19:59): fora do pico R$1,50/km só para corrida de R$15 ou mais; abaixo de R$15, R$2,00/km (99 e Rota). */
    public static long foraLongFareCents = 1500, foraShortRateCents = 200, rotaNegTargetCents = 200;
    static long manhaRate(long offerCents) { return picoOn && !peakNow && offerCents >= 0 && offerCents < foraLongFareCents ? Math.max(manhaRateCents, foraShortRateCents) : manhaRateCents; }
    /** Minuto do dia (0..1439) está dentro de algum intervalo "HH:MM-HH:MM,..."? */
    /** 5.102 (Eric, 04/12 21:17): o último pico (o que começa às 20h ou depois) usa o R$/km da noite (R$2,20) de domingo a quinta
     *  e o de fim de semana na sexta e no sábado (padrão R$2,50); os outros picos usam o R$/km do pico. */
    public static long picoBaseCents = 250, picoNoiteCents = 220, picoFdsCents = 250;
    public static boolean nightWindow(String spec, int minuteOfDay) {
        if (spec == null) return false;
        for (String part : spec.split("[,;]")) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\s*(\\d{1,2})(?:[:h](\\d{2}))?\\s*-\\s*(\\d{1,2})(?:[:h](\\d{2}))?\\s*").matcher(part);
            if (!m.matches()) continue;
            int a = Integer.parseInt(m.group(1)) * 60 + (m.group(2) == null ? 0 : Integer.parseInt(m.group(2)));
            int b = Integer.parseInt(m.group(3)) * 60 + (m.group(4) == null ? 0 : Integer.parseInt(m.group(4)));
            boolean in = a <= b ? (minuteOfDay >= a && minuteOfDay < b) : (minuteOfDay >= a || minuteOfDay < b);
            if (in) return a >= 20 * 60;
        }
        return false;
    }
    /** Pura (testável): R$/km do pico em que está agora. dayOfWeek = Calendar.DAY_OF_WEEK (6 = sexta, 7 = sábado). */
    /** 5.163 (Eric, 09/12 08:58: "dá uma baixada na regra, principalmente pra pegar esse primeiro pico"): o pico da manhã (até as 10h)
     *  tem régua própria, R$2,00/km por padrão; os outros picos seguem R$2,60. Simulação das 14 manhãs: R$2,60 → R$17, R$2,00 → R$32 por manhã. */
    public static final String PREF_PICO_MANHA = "n99_pico_manha"; public static final int MANHA_ATE_MIN = 10 * 60;
    public static volatile long picoManhaCents = 200;
    /** Pura: a régua do pico nesta hora. */
    public static long peakRateAt(String spec, int minuteOfDay, int dayOfWeek, long base, long noite, long fds, long manha) { return minuteOfDay < MANHA_ATE_MIN ? manha : peakRateFor(spec, minuteOfDay, dayOfWeek, base, noite, fds); }
    public static long peakRateFor(String spec, int minuteOfDay, int dayOfWeek, long base, long noite, long fds) {
        if (!nightWindow(spec, minuteOfDay)) return base;
        boolean fim = dayOfWeek == java.util.Calendar.FRIDAY || dayOfWeek == java.util.Calendar.SATURDAY;
        return fim ? fds : noite;
    }
    public static boolean inPeak(String spec, int minuteOfDay) {
        if (spec == null) return false;
        for (String part : spec.split("[,;]")) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\s*(\\d{1,2})(?:[:h](\\d{2}))?\\s*-\\s*(\\d{1,2})(?:[:h](\\d{2}))?\\s*").matcher(part);
            if (!m.matches()) continue;
            int a = Integer.parseInt(m.group(1)) * 60 + (m.group(2) == null ? 0 : Integer.parseInt(m.group(2)));
            int b = Integer.parseInt(m.group(3)) * 60 + (m.group(4) == null ? 0 : Integer.parseInt(m.group(4)));
            if (a <= b ? (minuteOfDay >= a && minuteOfDay < b) : (minuteOfDay >= a || minuteOfDay < b)) return true;
        }
        return false;
    }
    public static boolean validPicos(String spec) { if (spec == null || spec.trim().isEmpty()) return false; for (String part : spec.split("[,;]")) if (!part.trim().matches("\\d{1,2}(?:[:h]\\d{2})?\\s*-\\s*\\d{1,2}(?:[:h]\\d{2})?")) return false; return true; }
    static void carRefresh(android.content.Context c, android.content.SharedPreferences p, long now) {
        try {
            CarPlan car = CarPlan.load(c);
            long rent = car == null || car.costCents <= 0 ? 0 : "dia".equals(car.period) ? car.costCents : "semana".equals(car.period) ? Math.round(car.costCents / 7.0) : Math.round(car.costCents / 30.0);
            org.json.JSONObject prof = new Rota77Finance(c.getFilesDir(), now, Rota77App.fee(c)).profile(Rota77Ledger.day(now));
            double ekm = prof.optLong("tank_cents") / Math.max(0.1, prof.optDouble("tank_km", 6.0));
            if (rent <= 0) rent = Math.round(prof.optLong("weekly_cents") / 7.0);
            carRentCents = rent; energyKmCents = ekm;
            payRateCents = payRate(rent, ekm, p.getInt("n99_km_dia", 300), p.getInt("n99_margem_vazio", 10));
            // 5.44: com o hodômetro anotado hoje, vale o maior (o GPS pode perder trecho; 28/11 marcou 54 km com 104 no hodômetro)
            double km = Geo.kmToday(c);
            try { org.json.JSONObject d = new Rota77Finance(c.getFilesDir(), now, Rota77App.fee(c)).day(Rota77Ledger.day(now), Rota77App.ledger(c)); if (d.optBoolean("km_known") && !d.optBoolean("km_gps")) { km = Math.max(km, d.optDouble("km", 0)); org.json.JSONObject od = d.optJSONObject("odometer"); if (od != null && od.has("end") && od.optDouble("start", 0) > 0) km = Geo.suggestOdometer(c, Rota77Ledger.day(now), od.optDouble("start"), od.optDouble("end"), Geo.kmToday(c)) - od.optDouble("start"); /* 5.231: com o hodômetro anotado, vale ele */ } } catch (Throwable ignored) { }
            kmTodayUsed = km;
            long rotaFee = 0; try { rotaFee = Rota77Finance.rotaFee(new Rota77Finance(c.getFilesDir(), now, Rota77App.fee(c)).day(Rota77Ledger.day(now), Rota77App.ledger(c)).optLong("rota_cents")); } catch (Throwable ignored) { }
            carCostCents = rent + Math.round(km * ekm) + rotaFee; // 5.64: taxa de 12,75% do Rota entra no custo do dia
            carPaid = rent > 0 && carIncomeCents >= carCostCents;
        } catch (Throwable ignored) { }
    }
    /** custo do km (energia + aluguel do dia ÷ km do dia) + margem do km vazio. */
    public static long payRate(long rentDayCents, double energyKmCents, int kmDay, int marginCents) { return Math.max(50, Math.round(energyKmCents + rentDayCents / (double) Math.max(50, kmDay) + marginCents)); }
    public static boolean turnosOn = false, morningNow = true; public static int turnoHora = 13; public static long manhaRateCents = 150, tardeRateCents = 190, manhaMinCents = 960;
    /** R$/km mínimo do turno da tarde agora (0 = sem turno ou manhã). */
    static long shiftFloor() { return turnosOn && !morningNow ? tardeRateCents : 0; }
    /** 5.17: valor mínimo da corrida agora (de manhã pode ser menor, R$9,60 por padrão). */
    /** 5.19: de manhã a negociação vale até o R$/km da manhã (R$1,50), igual ao aceite; de tarde segue o mínimo de negociação (R$1,80). */
    // 5.47 (Eric, 28/11): carro pago, a negociação também não pede menos que o R$/km de aceitar (R$2,00): antes pedia R$16,30 em 13,1 km (R$1,24/km)
    /** 5.72 (Eric, 01/12 11:43): no pico, se +25% não chega em R$2,30/km, pede o +25% mesmo assim quando dá pelo menos R$2,00/km (R$1,75 → pede ~R$2,19). */
    public static long picoNegFloorCents = 200;
    static long negFloorNow() { if (picoOn && turnosOn) return X_BELOW_CENTS; /* 5.82: pede até o dobro; só não pede abaixo de R$1,10/km */ return turnosOn && morningNow ? Math.min(negFloorCents, manhaRateCents) : carModeOn && turnosOn ? Math.max(negFloorCents, tardeRateCents) : negFloorCents; }
    /** 5.47: abaixo do mínimo pede o maior entre o mínimo e o km × R$/km de negociação (antes só o mínimo, e corrida longa saía a R$1,24/km). 0 = não se aplica. */
    static long smallTarget(long offerCents, double km, long min) {
        long sa = smallAsk(offerCents, km, min); if (sa <= 0) return 0;
        return Math.max(sa, (long) Math.ceil(km * negFloorNow() / 10.0 - 1e-9) * 10);
    }
    static long minNow() { return turnosOn && morningNow ? Math.min(minCents, manhaMinCents) : minCents; }
    /**
     * 5.05: o app com certeza vai mandar essa oferta pro X (não aceita e nem negocia)? Mesma conta do plano, sem a tela.
     * Usado para não mostrar o cartão de oferta que vai ser recusada (antes escondia de R$1,50 a 1,79/km, que ainda são negociadas).
     */
    public static boolean willDismiss(long offerCents, double pickupKm, double km) { if (reguaOn && km > 0 && Curta.pequena(offerCents)) return !Curta.ok(offerCents, km); /* 5.291: não negocia */ if (negocia99() && offerCents > 0 && km > 0) return !n99Ok(offerCents, km) && (offerCents < km * de99 - 1e-6 || precisa99(km) > maxAsk(offerCents)); /* 5.243 */ if (curtaRuim(offerCents, km) && curtaNeed(km) > offerCents * 2) return true; /* 5.131: corridinha que nem com o dobro paga R$8,50 e R$2,70/km */ if (offerCents > 0 && km > 0 && offerCents < km * xBelow() - 1e-6) return true; /* 5.155: fora do pico também (R$1,80/km) */ /* 5.112: pico abaixo de R$1,70/km é X (só chamado quando o plano não aceitou) */ if (!peakStrict() && shortOk(offerCents, km, minNow())) return false; /* 5.87 */
        if (offerCents <= 0 || !(km > 0)) return false;
        long mn = nearMin(pickupKm, minCents); // 5.24
        long want = Math.max(mn, target(km, Math.max(shiftFloor(), rateFor(pickupKm, offerCents))));
        long low = want;
        if (turnosOn && morningNow) low = Math.min(low, Math.max(nearMin(pickupKm, minNow()), target(km, manhaRate(offerCents))));
        if (encaixe(pickupKm) && !peakStrict()) low = Math.min(low, Math.max(mn, target(km, encaixeRateCents))); // 5.110: no pico o encaixe não vale
        if (offerCents >= low) return curtaRuim(offerCents, km); // 5.131: a regra aceitaria, mas é corridinha que não paga: X
        if ((peakNeg() || !(pickupKm >= 0 && pickupKm <= nearKm + 1e-9)) && offerCents < km * xBelow() - 1e-6) return true; // 5.80: abaixo de R$1,50/km nem a mínima se pede
        long sa = smallTarget(offerCents, km, mn); if (sa > 0 && sa <= maxAsk(offerCents) && sa > offerCents) return false; // 5.43/5.47 abaixo do mínimo pede o mínimo (e o R$/km)
        if ((peakNeg() || !(pickupKm >= 0 && pickupKm <= nearKm + 1e-9)) && offerCents < km * xBelow() - 1e-6) return true; // 5.73
        long cap = Math.min(maxAsk(offerCents), raiseCap(offerCents));
        if (pickupKm >= 0 && pickupKm <= nearKm + 1e-9) cap = Math.max(cap, Math.min(minCents, maxAsk(offerCents)));
        if (cap < mn && mn - cap <= MIN_TOLERANCE_CENTS && maxAsk(offerCents) >= mn) cap = mn; // 5.26
        if (cap < mn) return true;
        return Math.min(want, cap) < km * negFloorNow() - 1e-6;
    }
    public static boolean encaixe(double pickupKm) { return encaixeOn && (idleNow || (inTrip && pickupKm >= 0 && pickupKm <= encaixeBuscaKm + 1e-9)); }
    public static long rateFor(double pickupKm) { return rateFor(pickupKm, Long.MAX_VALUE); }
    public static long rateFor(double pickupKm, long offerCents) {
        long r = rateCents;
        if (offerCents < smallBelowCents) r = Math.max(r, smallRateCents);
        if (pickupKm >= 0 && pickupKm <= nearKm + 1e-9) r = Math.max(r, nearRateCents);
        return r;
    }
    private static Handler main;
    private static Handler main() { if (main == null) main = Olhos.maos(); return main; } // 5.266
    private static final Pattern ACCEPT = Pattern.compile("aceitar por\\s*r[$s]\\s?([0-9]{1,4},[0-9]{2})");
    private static final Pattern ACCEPT_ANY = Pattern.compile("aceitar [pn]or");
    private static final Pattern LEG = Pattern.compile("\\(\\s*(?:[0-9]{1,3}\\s*min\\s*)?([0-9]+(?:[.,][0-9]+)?)\\s*(km|m)\\s*\\)");
    private static final Pattern MONEY = Pattern.compile("r[$s]\\s?([0-9]{1,4},[0-9]{2})");
    private static final Pattern CHIP = Pattern.compile("^r[$s]\\s?([0-9]{1,4},[0-9]{2})$");
    private static final Pattern VALUE = Pattern.compile("^r[$s]\\s?([0-9]{1,4}(?:,[0-9]{1,2})?)$");

    private static final java.util.HashMap<String, Long> done = new java.util.HashMap<>(), why = new java.util.HashMap<>();
    private static final java.util.HashMap<String, Integer> xTries = new java.util.HashMap<>();
    /** X: até 3 tentativas na mesma oferta, com 1,2 s entre elas (se a oferta continua na tela, o toque não pegou). */
    private static boolean xAllowed(String k, long now) { Long t = done.get(k); int n = xTries.getOrDefault(k, 0); return n < 3 && (t == null || now - t >= 1200); }
    private static void xMark(String k, long now) { done.put(k, now); xTries.put(k, xTries.getOrDefault(k, 0) + 1); if (xTries.size() > 200) xTries.clear(); }
    /** Diálogo do lápis aberto por nós: valor alvo e até quando vale. */
    private static long dialogTarget = -1, dialogUntil;
    private static int plusTaps;
    private static long settleUntil, lastValue = -1;
    private static int stuck, plusNet, unreadAfterKeypad, unreadConfirm;
    private static String acceptKey = ""; private static long acceptAt, acceptFoto; private static boolean provou;
    /** 5.19: leitura mais velha que isso não toca; o aceite precisa de duas leituras iguais dentro da janela. */
    static final long STALE_MS = 3500, ACCEPT_WINDOW_MS = 8000;
    /** 5.19: pede leituras novas da tela da 99 (o print sai em ~0,7 s, em vez de esperar 3 s com a tela parada). */
    private static long corEm; static void pelaCor(CopilotService s) { long now = System.currentTimeMillis(); if (now - corEm > 3_000) log(s, "a palavra Aceitar não veio na foto: achei o botão pela cor"); corEm = now; } // 5.292
    private static void reread(CopilotService s) {
        if (Shot99.comPressa(System.currentTimeMillis())) for (int k = 1; k <= 3; k++) main().postDelayed(() -> { try { Receipt99Reader.poke(s); } catch (Throwable ignored) { } }, 60L + 250L * k); // 5.257: a 2ª foto do aceite não espera
        else main().postDelayed(() -> { try { Receipt99Reader.poke(s); } catch (Throwable ignored) { } }, 300);
        main().postDelayed(() -> { try { Receipt99Reader.poke(s); } catch (Throwable ignored) { } }, 1200);
    }
    private static final java.util.HashMap<String, Integer> semBotao = new java.util.HashMap<>();
    private static boolean trustRead;
    /** Quantas linhas parecem teclas do teclado numérico (só dígitos separados por espaço, ex.: "1 4 7"). */
    static int keypadDigits(List<String> lines) { int n = 0; for (String l : lines) if (Receipt99.normalized(l).trim().matches("^[0-9](\\s+[0-9]){1,3}$")) n++; return n; }
    private static long dialogOffer = -1, dialogGoneAt, dialogOpenedAt;
    private static double dialogKm = -1, dialogPickup = -1;
    private static boolean abortLogged;
    private static long dialogStart = -1, dialogSeenAt, dialogCap = Long.MAX_VALUE;
    /**
     * 4.77: quando a negociação não termina, fecha a tela "Sua oferta" (voltar) para a oferta não ficar congelada:
     * você volta a ver o "Aceitar por" e os botões de valor e decide.
     */
    private static void noteAsk(CopilotService s, long offer, long asked, double pickup, double km, String how) { Busy.asked99(System.currentTimeMillis()); Busy.askValues(offer, asked); try { if (s != null && offer > 0 && asked > offer) new Receipt99(s.getFilesDir()).noteNeg(offer, asked, pickup, km, how, System.currentTimeMillis()); } catch (Throwable ignored) { } }
    static synchronized void giveUp(CopilotService s, String why) {
        if (dialogTarget <= 0 || confirmed) return;
        dialogTarget = -1;
        // 4.88: não aperta mais "voltar": quando a tela já tinha fechado, o voltar tirava você da 99 (tela inicial).
        Busy.asked99(System.currentTimeMillis()); // 5.94: a tela fechou sem confirmar; o pedido pode ter ido mesmo assim
        log(s, why + (plusTaps > 0 ? " depois de " + plusTaps + " toque(s) no +0,5, sem confirmar" : "") + "; deixou para você");
    }
    private static final Pattern FIELD = Pattern.compile("^r[$s]?\\s?([|)\\]!il1]?)([0-9o]{0,2})[,.]([0-9o]{1,2})$");
    private static boolean confirmed, dialogLogged, fieldLogged; private static long incompleteSince;
    static synchronized boolean dialogActive() { return dialogTarget > 0 && System.currentTimeMillis() < dialogUntil && !confirmed; }

    public static boolean enabled(android.content.Context c) {
        try { return Store.prefs(c).getBoolean(PREF, false); } catch (Throwable t) { return false; }
    }

    /** Valor a pedir (centavos): km totais × R$/km, arredondado para cima. */
    public static long target(double km) { return target(km, rateCents); }
    public static long target(double km, long rate) { return km > 0 ? (long) Math.ceil(km * rate - 1e-6) : -1; }

    /** Plano para a tela da oferta. Função pura (testada). */
    /** Motivos que mandam a oferta pro "X Não afeta a TA". */
    static final java.util.regex.Pattern XREASON = java.util.regex.Pattern.compile("não vale negociar|nem o dobro|nem com \\+|abaixo da regra e sem Negocia");
    static final String LIST_WHY = "local da lista abaixo do mínimo";
    private static final java.util.Map<String, Long> listed = new java.util.HashMap<>();
    private static final java.util.Map<String, String> listedWhy = new java.util.HashMap<>();
    /** 5.21: oferta que não pode entrar durante a corrida do Rota vai pro X na hora (antes ficava na tela até expirar). */
    public static final String ROTA_WHY = "corrida do Rota 77 em andamento";
    /** 5.257 (Eric, 28/12 21:08: R$9,40 dentro da regra e "botão Aceitar não achado"): a imagem às vezes gruda o botão com o X ou com um nome do mapa ("x aceitar", "aceitar santa ce").
     *  Pura: a caixa só da palavra "aceitar", ou null. Duas linhas com a palavra = não toca (não sabe qual é). */
    private static final java.util.regex.Pattern GRUDADO = java.util.regex.Pattern.compile("^(?:[x×]\\s+)?aceitar(?:\\s+[a-z.]{1,12}){0,2}$");
    public static int[] botaoGrudado(List<String> lines, List<int[]> boxes) {
        int[] out = null; for (int i = 0; i < lines.size() && i < boxes.size(); i++) { String t = Receipt99.normalized(lines.get(i)).trim(); if (!t.contains("aceitar")) continue; if (out != null) return null;
            int[] b = boxes.get(i); if (b == null || !GRUDADO.matcher(t).matches()) return null; int k = t.indexOf("aceitar"); double w = (b[2] - b[0]) / (double) t.length(); out = new int[]{(int) (b[0] + k * w), b[1], (int) (b[0] + (k + 7) * w), b[3]}; }
        return out; }
    /** 5.257. Pura: a oferta expirou: não adianta tocar em nada. ("Tentando encontrar" é o rodapé da 99 conectada, não quer dizer que passou.) */
    public static boolean tarde(String all) { return all.contains("solicitacao de corrida expirou"); }
    /** 5.257. Pura: lista "Ir agora / Agendadas" com botão "Escolher": o app só avisa, quem escolhe é você. */
    public static boolean listaEscolher(String all) { return all.contains("escolher") && (all.contains("ir agora") || all.contains("agendadas") || all.contains("solicitacoes")); }
    static final String SEM_BOTAO = "valor fixo dentro da regra, botão Aceitar não achado";
    static boolean hasFixedAccept(List<String> lines) { for (String l : lines) if (FIXED_ACCEPT.matcher(Receipt99.normalized(l).trim()).matches()) return true; return false; }
    /** 5.17: botão de aceitar da oferta de valor fixo: "Aceitar", "Aceitar corrida" ou "Aceitar R$ 9,50". */
    static final java.util.regex.Pattern FIXED_ACCEPT = java.util.regex.Pattern.compile("aceitar(?: a| esta| essa| proxima| a proxima)?(?: corrida| viagem)?(?: r\\$ ?\\d{1,3}(?:[.,]\\d{2})?)?"); // 5.114: também "Aceitar próxima corrida"
    /** 5.191: último toque em Aceitar (para conferir se pegou, como a Gentilly). */
    private static String accTapKey = ""; private static long accTapAt; private static boolean accRetried; private static int[] accBox;
    /** Pura (testável): tela lida pelo menos 1,2 s depois do toque, ainda com a mesma oferta, até 7 s: toca de novo uma vez. */
    public static boolean retryAccept(long tapAt, long shotAt, long now, boolean retried) { return !retried && tapAt > 0 && shotAt - tapAt >= 1200 && now - tapAt <= 7000; }
    public static boolean xReason(String why) { return why != null && (why.startsWith("corridinha:") || XREASON.matcher(why).lookingAt() || why.startsWith(LIST_WHY) || why.startsWith(ROTA_WHY)); }
    public static final class Plan {
        public final int kind; // 0 nada, 1 tocar botão de valor, 2 tocar lápis, 3 aceitar
        public final int line; public final long cents; public final int[] box; public final String why; public String key = "", text = ""; public double km = -1, pickupKm = -1;
        long rateNeeded = -1; public long offerCents = -1; java.util.function.BiFunction<Long, Long, Plan> again;
        public boolean byTime; public double minutes = -1; // 5.136: decidido pela regra por tempo
        Plan timeAlt; // 5.148: o plano pelo tempo, para o mercado/bairro da lista fechar tempo E km
        /** Refaz a conta exigindo pelo menos este R$/km e este valor mínimo (centavos). */
        public Plan replan(long floor) { return replan(floor, minCents); }
        public Plan replan(long floor, long min) { return again == null ? null : again.apply(floor, min); }
        Plan(int kind, int line, long cents, int[] box, String why) { this.kind = kind; this.line = line; this.cents = cents; this.box = box; this.why = why; }
    }

    public static Plan plan(List<String> lines, List<Rect> rects) {
        List<int[]> boxes = new ArrayList<>();
        for (Rect r : rects) boxes.add(r == null ? null : new int[]{r.left, r.top, r.right, r.bottom});
        return planBoxes(lines, boxes);
    }
    /** 4.67: tela "Solicitações" com várias ofertas: separa cada cartão pelo seu "Aceitar por" e planeja um por um. */
    public static List<Plan> planAll(List<String> lines, List<int[]> boxes) {
        List<Integer> accepts = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) if (ACCEPT_ANY.matcher(Receipt99.normalized(lines.get(i))).find()) accepts.add(i);
        List<Plan> out = new ArrayList<>();
        if (accepts.size() <= 1) { Plan p = planBoxes(lines, boxes); if (p.key.isEmpty()) p.key = cardKey(lines); p.text = cardText(lines, boxes); out.add(curtaGate(p, p.offerCents)); return out; }
        for (int i : accepts) if (i >= boxes.size() || boxes.get(i) == null) { out.add(new Plan(0, -1, -1, null, "cartões sem posição")); return out; }
        accepts.sort((x, y) -> Integer.compare(cy(boxes.get(x)), cy(boxes.get(y))));
        for (int k = 0; k < accepts.size(); k++) {
            int[] ab = boxes.get(accepts.get(k)); int ah = Math.max(ab[3] - ab[1], 20);
            int top = k == 0 ? Integer.MIN_VALUE : cy(boxes.get(accepts.get(k - 1))) + ah * 2;
            int bottom = cy(ab) + ah * 2;
            List<String> cl = new ArrayList<>(); List<int[]> cb = new ArrayList<>();
            for (int i = 0; i < lines.size() && i < boxes.size(); i++) { int[] b = boxes.get(i); if (b == null) continue; int y = cy(b); if (y > top && y <= bottom) { cl.add(lines.get(i)); cb.add(b); } }
            Plan p = planBoxes(cl, cb); if (p.key.isEmpty()) p.key = cardKey(cl); p.text = String.join(" ", cl); out.add(curtaGate(p, p.offerCents));
        }
        return out;
    }
    /**
     * 5.01: texto só do cartão da oferta (da etiqueta "Pgto. no app"/"Dinheiro"/"Negocia" para baixo), para a lista de
     * bairros e mercados não pegar o endereço da corrida em andamento que aparece em cima, no mapa.
     */
    static String cardText(List<String> lines, List<int[]> boxes) {
        int top = Integer.MAX_VALUE;
        for (int i = 0; i < lines.size() && i < boxes.size(); i++) {
            int[] b = boxes.get(i); if (b == null) continue;
            String t = Receipt99.normalized(lines.get(i)).trim();
            if ((t.startsWith("pgto") || t.startsWith("dinheiro") || t.startsWith("negocia")) && b[1] < top) top = b[1];
        }
        if (top == Integer.MAX_VALUE) return String.join(" ", lines);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) { int[] b = i < boxes.size() ? boxes.get(i) : null; if (b == null || b[3] >= top) sb.append(lines.get(i)).append(' '); }
        return sb.toString().trim();
    }
    static String cardKey(List<String> lines) {
        StringBuilder b = new StringBuilder();
        for (String l : lines) { String t = Receipt99.normalized(l); if (t.contains("aceitar por") || t.contains("km)") || t.contains("m)")) b.append(t).append('|'); }
        return b.toString();
    }
    /** Máximo que a 99 deixa pedir: o dobro da oferta, para baixo em 10 centavos. */
    /** 5.22: o máximo que o app pede: oferta + teto % (para cima em 10 centavos). */
    public static final long MIN_TOLERANCE_CENTS = 50;
    /** 5.43 (pedido do Eric, 28/11): oferta abaixo do mínimo (R$10) com Negocia pede sempre o mínimo; o passageiro aceita ou não.
     *  Só não pede se a 99 não deixa (mais que o dobro da oferta). Troca a corridinha da 5.27 (R$7 → R$10, R$6 → R$9). */
    public static long smallAsk(long offerCents, double km) { return smallAsk(offerCents, km, minCents); }
    public static long smallAsk(long offerCents, double km, long min) {
        if (offerCents <= 0 || min <= 0 || offerCents >= min || !(km > 0)) return 0;
        return min;
    }
    static long raiseCap(long offerCents) { return offerCents <= 0 ? Long.MAX_VALUE : (long) Math.ceil(offerCents * (100 + maxRaisePct) / 100.0 / 10.0) * 10; }
    public static long maxAsk(long offerCents) { return offerCents <= 0 ? Long.MAX_VALUE : (offerCents * 2) / 10 * 10; }
    static int cx(int[] b) { return (b[0] + b[2]) / 2; }
    static int cy(int[] b) { return (b[1] + b[3]) / 2; }
    /** 5.161 (Eric, 09/12 06:51: "não aperta no lápis mais, e escolhe sempre a terceira opção, mesmo que já esteja dentro dos nossos critérios;
     *  quem pede no Negocia está com pressa"). Na 99 com Negocia: nada de lápis; toca na 3ª barrinha de valor (a mais cara) mesmo quando a
     *  oferta já paga a regra. Se precisava de mais que a 3ª barrinha, X. Sem Negocia (valor fixo) fica como era. Ajustes desliga. */
    public static final String PREF_BARS = "n99_barrinha3"; public static final double PERTO_KM = 1.0;
    public static volatile boolean barsOn = true;
    static final java.util.Map<String, long[][]> BARS = new java.util.HashMap<>();
    /** Pura: as 3 barrinhas de valor logo abaixo do "Aceitar por", da esquerda para a direita: {centro x, centro y, centavos, linha}; null se não leu as 3. */
    static long[][] readBars(List<String> lines, List<int[]> boxes, int accept) {
        int[] ab = accept >= 0 && accept < boxes.size() ? boxes.get(accept) : null; if (ab == null) return null;
        int ah = Math.max(ab[3] - ab[1], 20);
        List<long[]> found = new ArrayList<>();
        for (int i = 0; i < lines.size() && i < boxes.size(); i++) {
            int[] bx = boxes.get(i); if (bx == null || i == accept) continue;
            int dy = cy(bx) - cy(ab);
            if (dy <= ah / 2 || dy > ah * 4 + 60) continue;
            String t = Receipt99.normalized(lines.get(i)).trim();
            Matcher m = MONEY.matcher(t); List<Long> vals = new ArrayList<>();
            while (m.find()) vals.add(cents(m.group(1)));
            if (vals.isEmpty() || !MONEY.matcher(t).replaceAll("").replaceAll("[\\s|.,;:]", "").isEmpty()) continue;
            int w = (bx[2] - bx[0]) / vals.size();
            for (int k = 0; k < vals.size(); k++) found.add(new long[]{bx[0] + w * k + w / 2, cy(bx), vals.get(k), i});
        }
        found.sort((x, y) -> Long.compare(x[0], y[0]));
        if (found.size() < 3) return null;
        long[][] out = {found.get(0), found.get(1), found.get(2)};
        if (Math.abs(out[0][1] - out[2][1]) > ah) return null; // fora de linha
        return out;
    }
    /** Pura (testada): o plano com a regra das barrinhas. */
    public static Plan barrinha(Plan p) {
        if (!barsOn || p == null || (p.kind != 1 && p.kind != 2 && p.kind != 3)) return p;
        long[][] b; synchronized (BARS) { b = p.key == null ? null : BARS.get(p.key); }
        if (p.kind == 2) {
            if (b == null) return meta(new Plan(0, -1, -1, null, "barrinhas de valor não lidas (lápis desligado)"), p);
            long[] t = b[2];
            if (t[2] + 10 >= p.cents) return meta(bar(t, "3ª barrinha " + money(t[2]) + " (a regra pedia " + money(p.cents) + ")"), p);
            if (reguaOn && p.km > 0) { long base = negocia99() ? precisa99(p.km) : Math.max(REGUA_MIN_CENTS, target(p.km, reguaRate(picoOn && peakNow))); if (t[2] + 10 >= base) return meta(bar(t, "3ª barrinha " + money(t[2]) + " (a média pedia " + money(p.cents) + "; a 3ª paga a régua de " + money(reguaRate(picoOn && peakNow)) + "/km)"), p); } // 5.206: a média não trava a negociação
            return meta(new Plan(0, -1, -1, null, "não vale negociar: nem a 3ª barrinha (" + money(t[2]) + ") chega em " + money(p.cents)), p);
        }
        if (b == null) return p; // valor fixo, sem barrinhas: aceita como antes
        if (p.kind == 3 && !(p.pickupKm >= 0 && p.pickupKm <= PERTO_KM + 1e-9)) return p; // 5.163 (Eric, 09/12 08:58: "quando ficar dentro da regra a gente aceita"): só perto (até 1 km) tenta a 3ª
        long[] t = b[2];
        if (p.kind == 1 && p.cents >= t[2]) return p;
        return meta(bar(t, "3ª barrinha " + money(t[2]) + (p.kind == 3 ? " (passageiro a " + String.format(new Locale("pt", "BR"), "%.1f", p.pickupKm) + " km; a oferta de " + money(p.offerCents > 0 ? p.offerCents : p.cents) + " já pagava: " + p.why + ")" : " (" + p.why + ")")), p);
    }
    /** 5.263 (Eric, 29/12 14:21: "abaixo de 1 km pode fazer a terceira oferta... se ficou dentro do 1,50 a gente tenta; se perder muita corrida, volta atrás"): na 99 com Negocia, oferta que JÁ paga a régua e
     *  passageiro a até 1 km: toca no 3º valor em vez do Aceitar. Não mexe no lápis das outras. Se a mesma oferta voltar pra tela, aceita pelo valor original (não pede duas vezes). */
    public static final String PREF_TERCEIRA = "n99_terceira_perto", TERCEIRA_WHY = "3ª oferta "; public static volatile boolean terceiraOn = true;
    /** 5.264 (Eric, 29/12 14:36: "a partir do R$2 pra cima a gente aceita direto, pra não perder corrida boa"; antes tocava a R$2,50, R$3 e perdia na 3ª oferta): só pede quando a oferta paga menos que isto por km rodado. */
    public static final String PREF_TERCEIRA_ATE = "n99_terceira_ate"; public static final int TERCEIRA_ATE_DEFAULT = 200; public static volatile long terceiraAte = TERCEIRA_ATE_DEFAULT;
    /** Pura: a oferta já é boa: aceita direto. Sem km lido também aceita direto. */
    public static boolean jaEBoa(long offer, double km) { return !(km > 0) || offer >= km * terceiraAte - 0.5; }
    public static final long TERCEIRA_VOLTA_MS = 8000L;
    private static final java.util.HashMap<String, Long> TERCEIRA = new java.util.HashMap<>();
    /** Pura: troca o aceite pelo 3º valor, ou devolve o mesmo plano. */
    public static Plan terceira(Plan p, boolean negocia) {
        if (!terceiraOn || !negocia || p == null || p.kind != 3 || !(p.pickupKm >= 0 && p.pickupKm < PERTO_KM - 1e-9)) return p; // 5.264 (Eric, 29/12 14:37: "tem que ser bem certinho, abaixo de 1 km")
        long[][] b; synchronized (BARS) { b = p.key == null ? null : BARS.get(p.key); } if (b == null) return p; // sem Negocia, ou os 3 valores não foram lidos: aceita direto
        long of = p.offerCents > 0 ? p.offerCents : p.cents; if (jaEBoa(of, p.km)) return p; /* 5.264 */ if (!terceiraOk(of, b[0][2], b[1][2], b[2][2])) return p;
        return meta(bar(b[2], TERCEIRA_WHY + money(b[2][2]) + " (passageiro a " + String.format(new Locale("pt", "BR"), "%.1f", p.pickupKm) + " km; " + money(of) + " já pagava)"), p);
    }
    /** Pura: os três valores fazem sentido (crescentes, acima da oferta e no máximo 35% a mais)? Leitura torta não vira pedido. */
    public static boolean terceiraOk(long offer, long a, long b, long c) { return offer > 0 && a > offer && b > a && c > b && c <= offer * 1.35; }
    /** Pura: a oferta que já levou o pedido continua ou voltou: agora aceita pelo valor original. */
    public static boolean terceiraVolta(Long pediuAt, long now) { return pediuAt != null && now - pediuAt >= TERCEIRA_VOLTA_MS; }
    /** Pura: {deram certo, já resolvidas} dos pedidos da 3ª oferta (os de menos de 15 min ainda esperam). */
    public static int[] terceiraConta(org.json.JSONArray negs, long now) { int ok = 0, n = 0; if (negs != null) for (int i = 0; i < negs.length(); i++) { org.json.JSONObject o = negs.optJSONObject(i); if (o == null || !"3ª oferta".equals(o.optString("how"))) continue; boolean ac = "aceita".equals(o.optString("result")); if (!ac && now - o.optLong("at") < 900_000L) continue; n++; if (ac) ok++; } return new int[]{ok, n}; }
    /** 5.269. Pura: corrida grande não é aceita nem negociada pelo valor normal; se o 3º valor já paga a volta vazia, pede ele; senão fica na tela para você. */
    public static Plan grande(Plan p) {
        if (p == null || !(p.km > 0) || p.kind == 0 && !(p.why != null && p.why.startsWith(SEM_BOTAO))) return p;
        long of = p.offerCents > 0 ? p.offerCents : p.cents; double bu = Math.max(0, p.pickupKm), vi = p.km - bu; long pede = p.kind == 3 || p.kind == 0 ? of : p.cents;
        String b = Grande.barra(of, pede, bu, vi, null, n99Cents); if (b == null) return p;
        long[][] v; synchronized (BARS) { v = p.key == null ? null : BARS.get(p.key); }
        if (v != null && p.kind != 0 && terceiraOk(of, v[0][2], v[1][2], v[2][2]) && Grande.barra(of, v[2][2], bu, vi, null, n99Cents) == null) return meta(bar(v[2], "corrida grande: pede " + money(v[2][2]) + ", que paga a volta"), p);
        return meta(new Plan(0, -1, -1, null, b), p);
    }
    private static Plan bar(long[] t, String why) { return new Plan(1, (int) t[3], t[2], new int[]{(int) t[0] - 10, (int) t[1] - 10, (int) t[0] + 10, (int) t[1] + 10}, why); }
    private static Plan meta(Plan x, Plan p) { x.key = p.key; x.text = p.text; x.km = p.km; x.pickupKm = p.pickupKm; x.offerCents = p.offerCents; x.byTime = p.byTime; x.minutes = p.minutes; return x; }
    public static Plan planBoxes(List<String> lines, List<int[]> boxes) {
        String all = Receipt99.normalized(String.join(" ", lines));
        boolean negocia = all.contains("negocia");
        int accept = -1; long acceptCents = -1;
        for (int i = 0; i < lines.size(); i++) {
            Matcher m = ACCEPT.matcher(Receipt99.normalized(lines.get(i)));
            if (m.find()) { if (accept >= 0) return new Plan(0, -1, -1, null, "dois botões de aceitar"); accept = i; acceptCents = cents(m.group(1)); }
        }
        if (accept < 0) {
            // 4.96: oferta de valor fixo ("Pgto. no app", sem Negocia) sem o botão lido: valor = o R$ grande do cartão.
            // Se ficar abaixo da regra, é recusada no X (ver consider); se paga a regra, fica para você aceitar.
            // 5.114 (Eric, 05/12 16:56 e 17:04: R$10,66 a R$4,26/km e R$9,49 a R$3,65/km no meio de uma corrida da 99, pagas no cartão: viu e não fez nada).
            // Antes só reconhecia valor fixo com "dinheiro", "pgto"…; agora também cartão, pix e qualquer cartão com botão "Aceitar" sem "por R$".
            if (!negocia && (all.contains("nao afeta a ta") || all.contains("pgto") || all.contains("dinheiro") || all.contains("prioritario") || all.contains("embarque distante") || all.contains("espera longa")
                    || all.contains("cartao") || all.contains("pix") || all.contains("sequencia") || hasFixedAccept(lines))) {
                long price = -1; int priceIdx = -1;
                for (int i = 0; i < lines.size(); i++) { String t = Receipt99.normalized(lines.get(i)).trim(); Matcher m = CHIP.matcher(t); if (m.find()) { price = cents(m.group(1)); priceIdx = i; break; } }
                double[] lg = Receipt99.distances(all);
                if (price > 0 && lg != null && lg[0] + lg[1] > 0 && lg[0] + lg[1] < 200) {
                    double km = lg[0] + lg[1];
                    Curta.anota(String.join(" \n ", lines), km);
                    if (price < km * 60) return new Plan(0, -1, -1, null, "km lido parece errado (" + String.format(Locale.ROOT, "%.1f", km) + " km)");
                    long[] fw = fixedWant(price, lg[0], km, String.join(" \n ", lines)); // 5.153: a mesma conta vale pro Uber
                    if (reguaOn && so99 && Curta.pequena(price) && !n99Ok(price, km)) return new Plan(0, -1, -1, null, "99 só corrida boa: " + Curta.conta(price, km) + "; pede " + Curta.regra() + " (valor fixo)");
                    if (reguaOn && so99 && !n99Ok(price, km)) return new Plan(0, -1, -1, null, "99 só corrida boa: " + n99Txt() + " (valor fixo " + money(price) + ", " + money(Math.round(price / km)) + "/km)"); // 5.215
                    if (reguaOn && so99) fw = new long[]{price, fw[1], fw[2]};
                    long fr = fw[1], want = fw[0]; String fixedCentral = fw[2] > 0 ? VoltaCentro.centralName(null, String.join(" \n ", lines)) : null;
                    double[] tlf = Tempo.active() ? Tempo.legs(String.join(" \n ", lines)) : null; // 5.136: valor fixo pela regra por tempo
                    // 5.17: valor fixo que paga a regra: aceita sozinho tocando no botão "Aceitar" (sem "por R$")
                    if (price >= want || (tlf == null && shortOk(price, km, minNow()))) { // 5.87: curta a R$2,50/km+ também (5.136: não na regra por tempo)
                        for (int i = 0; i < lines.size() && i < boxes.size(); i++) {
                            String t = Receipt99.normalized(lines.get(i)).trim();
                            if (boxes.get(i) != null && FIXED_ACCEPT.matcher(t).matches()) {
                                Plan a = new Plan(3, i, price, boxes.get(i), "aceitar valor fixo " + money(price) + " (" + String.format(new Locale("pt", "BR"), "%.2f", price / 100.0 / km) + "/km)" + (fixedCentral != null && price < km * 170 ? " • termina em " + fixedCentral : ""));
                                a.key = price + "|" + Math.round(lg[0] * 10) + "|" + Math.round(km * 10); a.offerCents = price; a.km = km; a.pickupKm = lg[0]; a.rateNeeded = fr; a.byTime = tlf != null;
                                return a;
                            }
                        }
                        { int[] g = botaoGrudado(lines, boxes); if (g != null) {
                            Plan a = new Plan(3, -1, price, g, "aceitar valor fixo " + money(price) + " (" + String.format(new Locale("pt", "BR"), "%.2f", price / 100.0 / km) + "/km)");
                            a.key = price + "|" + Math.round(lg[0] * 10) + "|" + Math.round(km * 10); a.offerCents = price; a.km = km; a.pickupKm = lg[0]; a.rateNeeded = fr; a.byTime = tlf != null;
                            return a; } }
                        // 5.33: cartão "Prioritário" sem botão Aceitar: aceita tocando em cima do valor (26/11 17:33: R$15,60, aceito à mão)
                        if (all.contains("prioritario") && priceIdx >= 0 && priceIdx < boxes.size() && boxes.get(priceIdx) != null && !all.contains("aceitar")) {
                            Plan a = new Plan(3, priceIdx, price, boxes.get(priceIdx), "aceitar valor fixo " + money(price) + " tocando no valor (" + String.format(new Locale("pt", "BR"), "%.2f", price / 100.0 / km) + "/km)");
                            a.key = price + "|" + Math.round(lg[0] * 10) + "|" + Math.round(km * 10); a.offerCents = price; a.km = km; a.pickupKm = lg[0]; a.rateNeeded = fr; a.byTime = tlf != null;
                            return a;
                        }
                    }
                    Plan r = new Plan(0, -1, -1, null, price >= want ? SEM_BOTAO + " (aceite você)" : "abaixo da regra e sem Negocia (valor fixo " + money(price) + ", " + String.format(new Locale("pt", "BR"), "%.2f", price / 100.0 / km) + "/km)");
                    r.key = price + "|" + Math.round(lg[0] * 10) + "|" + Math.round(km * 10); r.offerCents = price; r.km = km; r.pickupKm = lg[0]; r.byTime = tlf != null;
                    return r;
                }
            }
            return new Plan(0, -1, -1, null, all.contains("aceitar") ? "valor do botão de aceitar ilegível" : "sem botão de aceitar");
        }
        // 4.67: busca e viagem pelos dois "(x min y km)" da oferta; o leitor antigo fica de reserva.
        double pickupKm = -1, km = -1;
        double[] legs = Receipt99.distances(all);
        if (legs == null) legs = nearLegs(lines, boxes, accept);
        if (legs != null) { pickupKm = legs[0]; km = legs[0] + legs[1]; }
        else {
            Offer match = null;
            for (Offer o : TagOffer99.parseAll(lines.subList(0, accept))) if (Math.round(o.price * 100) == acceptCents) match = o;
            if (match == null || match.partial) return new Plan(0, -1, -1, null, "oferta não lida inteira");
            pickupKm = match.pickupKm; km = match.totalKm();
        }
        if (!(km > 0) || km > 200) return new Plan(0, -1, -1, null, "km não lido");
        if (acceptCents < km * 60) return new Plan(0, -1, -1, null, "km lido parece errado (" + String.format(Locale.ROOT, "%.1f", km) + " km)");
        Curta.anota(String.join(" \n ", lines), km);
        final String stable = acceptCents + "|" + Math.round(pickupKm * 10) + "|" + Math.round(km * 10);
        if (negocia) { long[][] bb = readBars(lines, boxes, accept); synchronized (BARS) { if (BARS.size() > 60) BARS.clear(); if (bb != null) BARS.put(stable, bb); else BARS.remove(stable); } } // 5.161
        final int fa = accept; final long fc = acceptCents; final double fp = pickupKm, fk = km; final boolean fn = negocia;
        if (Tempo.active()) { // 5.136: regra por tempo
            double[] tl = Tempo.legs(String.join(" \n ", lines));
            if (tl != null) {
                Plan t = timePlan(lines, boxes, accept, acceptCents, km, tl, negocia); t.key = stable; t.km = km; t.pickupKm = pickupKm; t.offerCents = acceptCents; t.byTime = true; t.minutes = tl[0] + tl[1];
                t.again = (floor, min) -> { Plan x = planRest(lines, boxes, fa, fc, fp, fk, fn, floor, min); x.key = stable; x.offerCents = fc; x.km = fk; x.pickupKm = fp; return x; };
                // 5.143 (Eric, 08/12 12:29: "dois critérios: o que ficar mais próximo, ou tempo ou km"): vale o que estiver mais perto da oferta
                Plan k = planRest(lines, boxes, accept, acceptCents, pickupKm, km, negocia, 0, minCents); k.key = stable; k.km = km; k.pickupKm = pickupKm; k.offerCents = acceptCents; k.again = t.again;
                k = curtaGate(k, acceptCents);
                Plan res = VoltaCentro.longeFloor(null, String.join(" \n ", lines)) > 0 ? both(t, k) : closer(t, k); // 5.145: bairro longe tem que fechar tempo E km
                res.timeAlt = t; return res;
            }
        }
        Plan r = planRest(lines, boxes, accept, acceptCents, pickupKm, km, negocia, 0, minCents); r.key = stable; r.km = km; r.pickupKm = pickupKm;
        r.offerCents = acceptCents;
        r.again = (floor, min) -> { Plan x = planRest(lines, boxes, fa, fc, fp, fk, fn, floor, min); x.key = stable; x.offerCents = fc; x.km = fk; x.pickupKm = fp; return x; };
        return r;
    }
    /** 5.136 (Eric, 07/12 21:21): regra por tempo. Paga R$1,00/min (busca + viagem) e a mínima: aceita. Entre R$0,65/min e isso: negocia
     *  pedindo o valor do tempo (botão de valor que chegue lá, senão o lápis). Abaixo de R$0,65/min, sem Negocia ou nem o dobro chegando: X. */
    static Plan timePlan(List<String> lines, List<int[]> boxes, int accept, long acceptCents, double km, double[] tl, boolean negocia) {
        double min = tl[0] + tl[1]; String joined = String.join(" \n ", lines);
        long need = Tempo.need(min, km, minNow(), VoltaCentro.longeFloor(null, joined)); // 5.137: bairro longe tem que passar no tempo e no km (R$1,90/km), até no pico
        String info = Tempo.brief(acceptCents, min);
        int[] acc = accept < boxes.size() ? boxes.get(accept) : null;
        if (acceptCents >= need) return acc == null ? new Plan(0, -1, -1, null, "botão de aceitar sem posição") : new Plan(3, accept, acceptCents, acc, "aceitar " + money(acceptCents) + " [tempo: " + info + "; pede " + money(need) + "]");
        if (!negocia) return new Plan(0, -1, -1, null, "abaixo da regra e sem Negocia (tempo: " + info + "; pede " + money(need) + ")");
        if (!Tempo.worthAsking(acceptCents, min)) return new Plan(0, -1, -1, null, "não vale negociar: tempo " + info + " (abaixo de " + Tempo.negTxt() + ")");
        if (km > 0 && acceptCents < km * xBelow() - 1e-6) return new Plan(0, -1, -1, null, "não vale negociar: oferta abaixo de " + money(xBelow()) + "/km (" + String.format(new Locale("pt", "BR"), "R$%.2f", acceptCents / 100.0 / km) + "/km)"); // 5.155
        if (need > maxAsk(acceptCents)) return new Plan(0, -1, -1, null, "nem o dobro (" + money(maxAsk(acceptCents)) + ") chega em " + money(need) + " (tempo: " + info + ")");
        Plan p = askPlan(lines, boxes, accept, need, "tempo: " + info + ", pede " + money(need) + " = " + Tempo.rateTxt());
        p.byTime = true; p.minutes = min; return p;
    }
    /** 5.143: dois critérios, vale o mais perto da oferta: se um aceita, aceita; se os dois pedem, pede o menor; X só se os dois mandam X. */
    /** 5.153: valor fixo (99 sem Negocia, e o Uber): {quanto tem que pagar, R$/km da regra, 1 se destino central}. Tempo OU km (bairro longe: os dois). */
    public static long[] fixedWant(long price, double pickupKm, double km, String text) {
        if (reguaOn) { long r = reguaRateNow(), w = Math.max(REGUA_MIN_CENTS, target(km, r)); if (shortOk(price, km, REGUA_MIN_CENTS) || (grandesOn && corridaoOk(price, km))) w = Math.min(w, price); return new long[]{w, r, 0}; } // 5.200: régua única • 5.201: corridinha a R$3,00/km
        long central = 0;
        long fr = Math.max(shiftFloor(), rateFor(pickupKm, price)); if (turnosOn && morningNow) fr = Math.min(fr, manhaRate(price)); // 4.99: turnos (5.80: curta abaixo de R$15 = R$2,00/km)
        if (!peakStrict()) { long lgf = VoltaCentro.longeFloor(null, text); fr = Math.max(fr, lgf); // 5.118: destino longe vale no valor fixo também
            long cf = lgf > 0 ? 0 : VoltaCentro.centralFloor(null, text); if (cf > 0 && cf < fr) { fr = Math.max(cf, foraRateCents); central = 1; } // 5.124: destino central
            if (encaixe(pickupKm) && price >= foraLongFareCents) fr = Math.min(fr, Math.max(encaixeRateCents, lgf)); } // 5.118: parado 10 min, R$15+ a partir de R$1,45/km
        long want = Math.max(minNow(), target(km, fr));
        double[] tlf = Tempo.active() ? Tempo.legs(text) : null; // 5.136: valor fixo pela regra por tempo
        if (tlf != null) { long lgt = VoltaCentro.longeFloor(null, text), tn = Tempo.need(tlf[0] + tlf[1], km, minNow(), lgt); want = lgt > 0 ? Math.max(want, tn) : Math.min(want, tn); } // 5.143 / 5.145
        return new long[]{want, fr, central};
    }
    static Plan closer(Plan t, Plan k) {
        if (t.kind == 3) return t; if (k.kind == 3) return k;
        boolean ta = t.kind == 1 || t.kind == 2, ka = k.kind == 1 || k.kind == 2;
        if (ta && ka) return t.cents <= k.cents ? t : k;
        if (ta) return t; if (ka) return k;
        return xReason(t.why) && xReason(k.why) ? t : (!xReason(k.why) ? k : t);
    }
    /** 5.136: pede "want" na 99: o botão de valor entre want e want + R$1, senão o lápis (só com os 3 botões lidos, 5.129). */
    /** 5.145 (Eric, 08/12 13:51: "bairro longe tem que fechar os dois critérios, tempo e km; tem que ser bem exigente"): aceita só se os dois aceitam;
     *  X se qualquer um manda X; se precisa pedir, pede o maior (o que fecha os dois). */
    static Plan both(Plan t, Plan k) {
        if (t.kind == 3 && k.kind == 3) return t;
        if (t.kind == 0 && xReason(t.why)) return t; if (k.kind == 0 && xReason(k.why)) return k;
        if (t.kind == 0) return t; if (k.kind == 0) return k;
        boolean ta = t.kind == 1 || t.kind == 2, ka = k.kind == 1 || k.kind == 2;
        if (ta && ka) return t.cents >= k.cents ? t : k;
        return ta ? t : k;
    }
    static Plan askPlan(List<String> lines, List<int[]> boxes, int accept, long want, String why) {
        int[] ab = accept < boxes.size() ? boxes.get(accept) : null;
        if (ab == null) return new Plan(0, -1, -1, null, "botão de aceitar sem posição");
        int ah = Math.max(ab[3] - ab[1], 20);
        List<long[]> found = new ArrayList<>();
        for (int i = 0; i < lines.size() && i < boxes.size(); i++) {
            int[] bx = boxes.get(i); if (bx == null || i == accept) continue;
            int dy = cy(bx) - cy(ab);
            if (dy <= ah / 2 || dy > ah * 4 + 60) continue;
            String t = Receipt99.normalized(lines.get(i)).trim();
            Matcher m = MONEY.matcher(t); List<Long> vals = new ArrayList<>();
            while (m.find()) vals.add(cents(m.group(1)));
            if (vals.isEmpty() || !MONEY.matcher(t).replaceAll("").replaceAll("[\\s|.,;:]", "").isEmpty()) continue;
            int w = (bx[2] - bx[0]) / vals.size();
            for (int k = 0; k < vals.size(); k++) found.add(new long[]{bx[0] + w * k + w / 2, cy(bx), vals.get(k), i});
        }
        found.sort((x, y) -> Long.compare(x[0], y[0]));
        if (found.size() > 3) found = found.subList(0, 3);
        for (long[] f : found) { long c = f[2]; if (c >= want && c <= want + 100) return new Plan(1, (int) f[3], c, new int[]{(int) f[0] - 10, (int) f[1] - 10, (int) f[0] + 10, (int) f[1] + 10}, "botão " + money(c) + " (" + why + ")"); }
        if (found.size() < 3) return new Plan(0, -1, -1, null, "botões de valor não lidos (" + found.size() + " de 3)");
        long[] fa = found.get(found.size() - 2), fb = found.get(found.size() - 1);
        int[] a = {(int) fa[0] - 10, (int) fa[1] - 10, (int) fa[0] + 10, (int) fa[1] + 10}, b = {(int) fb[0] - 10, (int) fb[1] - 10, (int) fb[0] + 10, (int) fb[1] + 10};
        if (Math.abs(cy(a) - cy(b)) > Math.max(a[3] - a[1], 20)) return new Plan(0, -1, -1, null, "botões fora de linha");
        int step = cx(b) - cx(a);
        if (step <= 0) return new Plan(0, -1, -1, null, "botões fora de ordem");
        int[] pencil = {cx(b) + step - 10, cy(b) - 10, cx(b) + step + 10, cy(b) + 10};
        return new Plan(2, -1, want, pencil, "lápis, pedir " + money(want) + " (" + why + ")");
    }
    /** 4.70: busca e viagem pelos dois "(x km)" logo acima do botão de aceitar (quando a tela tem mais de um cartão lido junto). */
    static double[] nearLegs(List<String> lines, List<int[]> boxes, int accept) {
        if (accept >= boxes.size() || boxes.get(accept) == null) return null;
        int ay = cy(boxes.get(accept)); List<double[]> f = new ArrayList<>(); // {y, km}
        for (int i = 0; i < lines.size() && i < boxes.size(); i++) {
            int[] b = boxes.get(i); if (b == null || cy(b) >= ay) continue;
            Matcher m = LEG.matcher(Receipt99.normalized(lines.get(i)));
            if (m.find()) { double v = Double.parseDouble(m.group(1).replace(',', '.')); if (m.group(2).equals("m")) v /= 1000; f.add(new double[]{cy(b), v}); }
        }
        if (f.size() < 2) return null;
        f.sort((x, y) -> Double.compare(x[0], y[0]));
        double[] a = f.get(f.size() - 2), b = f.get(f.size() - 1);
        return a[1] >= 0 && b[1] > 0 ? new double[]{a[1], b[1]} : null;
    }
    /** 5.24: corrida com passageiro perto: o mínimo é este (R$10), mesmo com o mínimo geral mais alto. */
    public static long nearMinCents = 1000;
    /** 5.113: a partir deste R$/km a corrida é boa: aceita direto, sem pedir mais (perto ou em corrida). */
    public static final long GOOD_RATE_CENTS = 250;
    static long nearMin(double pickupKm, long min) { return !peakStrict() && pickupKm >= 0 && pickupKm <= nearKm + 1e-9 && nearMinCents > 0 && min <= minCents ? Math.min(min, nearMinCents) : min; } // lista de bairros/mercados mantém o mínimo dela
    /** 5.104 (Eric, 04/12 21:38): passageiro perto ou oferta no meio de outra corrida: nunca aceita no primeiro preço; pede a opção mais cara
     *  (a 3ª). Só fica com o lápis quando ele pediria mais que o botão mais caro (e não está em corrida, onde não tem lápis). */
    static Plan planRest(List<String> lines, List<int[]> boxes, int accept, long acceptCents, double pickupKm, double km, boolean negocia, long floor, long min) {
        Plan r = planRestBase(lines, boxes, accept, acceptCents, pickupKm, km, negocia, floor, min);
        boolean near = pickupKm >= 0 && pickupKm <= nearKm + 1e-9;
        if (maiorPerto && negocia && floor <= 0 && (near || inTrip) && acceptCents >= km * xBelow() - 1e-6) {
            Plan hp = highestChip(lines, boxes, accept, acceptCents);
            if (hp != null && reguaOn && !chipOk(hp.cents, km, true, Math.max(floor, reguaRateNow()), REGUA_MIN_CENTS)) hp = null; // 5.200: o botão mais caro só se pagar a régua e R$10
            if (hp != null && reguaOn && so99 && !n99Ok(hp.cents, km)) hp = null; // 5.243: o botão mais caro também tem que pagar a régua da 99 (usava a do Rota)
            if (Curta.pequena(acceptCents)) hp = null; // 5.291
            if (hp != null && curtaRuim(hp.cents, km)) hp = null; // 5.131: o maior botão não paga a corridinha: fica o plano normal (lápis com R$8,50 e R$2,70/km, ou X)
            if (hp != null && !chipOk(hp.cents, km, peakNow && !idleNow, picoRateCents, picoMinCents)) hp = null; // 5.107 (05/12 06:49): no pico só se o botão pagar a regra do pico
            if (r.kind == 3 && (negocia99() || acceptCents >= km * GOOD_RATE_CENTS - 1e-6)) hp = null; /* 5.243: já paga a régua, aceita direto */ // 5.113 (Eric, 05/12 11:08: R$21,42 a R$2,64/km virou pedido de R$23,56 e perdeu): pagando R$2,50/km ou mais, aceita direto
            if (hp != null && (r.kind == 3 || r.kind == 0 || (r.kind == 1 && r.cents < hp.cents) || (r.kind == 2 && (inTrip || r.cents <= hp.cents)))) { hp.rateNeeded = r.rateNeeded; return hp; }
        }
        return r;
    }
    /** 5.109 (Eric, 05/12 07:09): margem no pico. R$18,58 a R$2,36/km ficou "para analisar" por 4 centavos; R$9,74 a R$3,93/km ficou
     *  abaixo da mínima de R$10 por 26 centavos. No pico aceita a partir de R$0,08/km abaixo da regra e R$0,80 abaixo da mínima. */
    public static final long TOL_RATE_CENTS = 8, TOL_MIN_CENTS = 80;
    public static boolean peakMarginOk(long cents, double km, long picoRate, long picoMin) {
        return km > 0 && cents >= picoMin - TOL_MIN_CENTS && cents >= km * (picoRate - TOL_RATE_CENTS) - 1e-6;
    }
    static Plan planRestBase(List<String> lines, List<int[]> boxes, int accept, long acceptCents, double pickupKm, double km, boolean negocia, long floor, long min) {
        if (reguaOn && so99) { int[] acc9 = accept < boxes.size() ? boxes.get(accept) : null; // 5.215: 99 só corrida boa, sem negociar
            if (acc9 != null && n99Ok(acceptCents, km) && (floor <= 0 || acceptCents >= km * floor - 1e-6)) { Plan t = new Plan(3, accept, acceptCents, acc9, "aceitar " + money(acceptCents) + " [99 corrida boa: " + money(Math.round(acceptCents / km)) + "/km]"); t.rateNeeded = n99Need(acceptCents); return t; }
            if (Curta.pequena(acceptCents)) { Plan x = new Plan(0, -1, -1, null, "corridinha: " + Curta.conta(acceptCents, km) + "; pede " + Curta.regra()); x.rateNeeded = curtaCents; return x; } // 5.291: não passou nos dois, recusa
            if (neg99) { long rn = Math.max(n99Cents, floor); if (!negocia) return new Plan(0, -1, -1, null, "abaixo da regra e sem Negocia (a 99 pede " + n99Txt() + ")");
                Plan n = planRest2(lines, boxes, accept, acceptCents, km, true, rn, Math.max(min99, floor > 0 ? min : 0), false); n.rateNeeded = rn; return n; } // 5.243
            Plan x = new Plan(0, -1, -1, null, "99 só corrida boa: " + n99Txt() + " (" + money(acceptCents) + ", " + (km > 0 ? money(Math.round(acceptCents / km)) : "?") + "/km)"); x.rateNeeded = n99Need(acceptCents); return x; }
        if (reguaOn) { // 5.200: régua única • 5.201: corridinha abaixo de R$10 a R$3,00/km aceita direto
            long rr = Math.max(floor, reguaRateNow());
            if (floor <= 0) { String vc = VoltaCentro.applies(null, String.join(" \n ", lines)); long vr = VoltaCentro.rateFor(picoOn && peakNow); if (vc != null && voltaOk(acceptCents, km, vr)) { int[] acc2 = accept < boxes.size() ? boxes.get(accept) : null; if (acc2 != null) { Plan t = new Plan(3, accept, acceptCents, acc2, "aceitar " + money(acceptCents) + " [volta pro centro: " + vc + ", " + money(Math.round(acceptCents / km)) + "/km, a partir de " + money(vr) + "/km]"); t.rateNeeded = vr; return t; } } } // 5.210
            if (floor <= 0 && grandesOn && corridaoOk(acceptCents, km)) { int[] acc1 = accept < boxes.size() ? boxes.get(accept) : null; if (acc1 != null) { Plan t = new Plan(3, accept, acceptCents, acc1, "aceitar " + money(acceptCents) + " [corrida grande: " + money(Math.round(acceptCents / km)) + "/km; R$20+ a R$1,50/km ou R$15+ a R$1,70/km]"); t.rateNeeded = CORRIDAO_RATE; return t; } } // 5.207
            if (floor <= 0 && shortOk(acceptCents, km, REGUA_MIN_CENTS)) { int[] acc0 = accept < boxes.size() ? boxes.get(accept) : null; if (acc0 != null) { Plan t = new Plan(3, accept, acceptCents, acc0, "aceitar " + money(acceptCents) + " [corridinha: " + money(Math.round(acceptCents / km)) + "/km, a partir de " + money(curtaCents) + "/km]"); t.rateNeeded = curtaCents; return t; } }
            Plan u = planRest2(lines, boxes, accept, acceptCents, km, negocia, rr, Math.max(min, REGUA_MIN_CENTS), pickupKm >= 0 && pickupKm <= nearKm + 1e-9); u.rateNeeded = rr; return u; }
        if (floor <= 0 && peakNow && !idleNow && peakMarginOk(acceptCents, km, picoRateCents, picoMinCents)) {
            int[] accM = accept < boxes.size() ? boxes.get(accept) : null;
            if (accM != null) { Plan t = new Plan(3, accept, acceptCents, accM, "aceitar " + money(acceptCents) + " [pico com margem: a partir de " + money(picoRateCents - TOL_RATE_CENTS) + "/km e " + money(picoMinCents - TOL_MIN_CENTS) + "]"); t.rateNeeded = picoRateCents - TOL_RATE_CENTS; return t; }
        }
        min = nearMin(pickupKm, min);
        long shift = floor <= 0 ? shiftFloor() : 0;
        long base = Math.max(Math.max(floor, shift), rateFor(pickupKm, acceptCents));
        final boolean near = pickupKm >= 0 && pickupKm <= nearKm + 1e-9;
        String volta = floor <= 0 ? VoltaCentro.applies(null, String.join(" \n ", lines)) : null; // 5.88: longe e voltando pro centro: aceita a partir de R$1,50/km; 5.162: no pico também (R$1,90/km)
        if (volta != null && acceptCents >= km * VoltaCentro.rateFor(peakStrict()) - 1e-6 && acceptCents >= (peakStrict() ? picoMinCents - TOL_MIN_CENTS : Math.min(min, foraMinCents))) { int[] acc1 = accept < boxes.size() ? boxes.get(accept) : null; if (acc1 != null) { Plan t = new Plan(3, accept, acceptCents, acc1, "aceitar " + money(acceptCents) + " [" + volta + ", a partir de " + money(VoltaCentro.rateFor(peakStrict())) + "/km" + (peakStrict() ? " no pico" : "") + "]"); t.rateNeeded = VoltaCentro.rateFor(peakStrict()); return t; } }
        if (Longa.ok(km, acceptCents) && Longa.placeOk(String.join(" \n ", lines))) { int[] accL = accept < boxes.size() ? boxes.get(accept) : null; if (accL != null) { Plan t = new Plan(3, accept, acceptCents, accL, "aceitar " + money(acceptCents) + " [corrida longa: " + String.format(new Locale("pt", "BR"), "%.1f", km) + " km a " + money(Math.round(acceptCents / km)) + "/km, a partir de R$18 e R$1,50/km rodado" + (peakStrict() ? ", no pico também" : "") + "]"); t.rateNeeded = Longa.RATE_CENTS; return t; } } // 5.183
        if (floor <= 0 && !peakStrict() && shortOk(acceptCents, km, min)) { int[] acc0 = accept < boxes.size() ? boxes.get(accept) : null; if (acc0 != null) { Plan t = new Plan(3, accept, acceptCents, acc0, "aceitar " + money(acceptCents) + " [corrida curta: paga " + money(Math.round(acceptCents / km)) + "/km, a partir de R$2,50/km]"); t.rateNeeded = SHORT_OK_RATE_CENTS; return t; } }
        // 4.99: turno da manhã: aceita a partir de manhaRateCents/km (como o encaixe, só para aceitar; a negociação segue a regra normal).
        final long longe = floor <= 0 && !(peakNow && !idleNow) ? VoltaCentro.longeFloor(null, String.join(" \n ", lines)) : 0; // 5.100: destino em bairro longe: R$1,90/km
        if (longe > 0) base = Math.max(base, longe);
        final long ctr = longe <= 0 && floor <= 0 && !(peakNow && !idleNow) ? VoltaCentro.centralFloor(null, String.join(" \n ", lines)) : 0; // 5.124: destino central fora do pico, R$1,60/km
        final long mr = ctr > 0 ? Math.min(Math.max(manhaRate(acceptCents), longe), Math.max(ctr, manhaRateCents)) : Math.max(manhaRate(acceptCents), longe); // 5.80
        if (floor <= 0 && turnosOn && morningNow && mr < base && !(encaixe(pickupKm) && encaixeRateCents <= mr)) {
            long wantM = Math.max(Math.min(min, manhaMinCents), target(km, mr));
            int[] acc = accept < boxes.size() ? boxes.get(accept) : null;
            if (acceptCents >= wantM && acc != null) {
                // 5.53 (Eric, 29/11): passageiro perto com Negocia abaixo do R$/km de perto (R$2,30): primeiro negocia até lá; só aceita direto se não der para pedir
                boolean bigOk = (acceptCents >= foraLongFareCents && acceptCents >= km * Math.max(foraRateCents, longe) - 1e-6)
                        || (!(maiorPerto && near) && acceptCents < foraLongFareCents && acceptCents >= Math.max(min, target(km, Math.max(ctr > 0 ? Math.min(foraShortRateCents, ctr) : foraShortRateCents, longe)))); /* perto continua pedindo mais (5.104) */ // 5.113 (Eric, 05/12 11:11): menor que R$15 a partir de R$1,70/km também aceita direto // 5.90: grande (R$15+) a partir de R$1,50/km aceita direto; o contador de compensação pede as corridinhas depois
                if (negocia && !idleNow && !bigOk && acceptCents < Math.max(min, target(km, base))) { Plan n = planRest2(lines, boxes, accept, acceptCents, km, true, base, min, near); if (n.kind == 1 || n.kind == 2) { n.rateNeeded = base; return n; } } // 5.82: fora do pico negocia TUDO (R$2,00/km, perto R$2,50); aceita direto só sem Negocia ou parado 15 min
                String tn = ctr > 0 && acceptCents < km * Math.max(manhaRate(acceptCents), longe) - 1e-6 ? " • termina em " + VoltaCentro.centralName(null, String.join(" \n ", lines)) : "";
                Plan t = new Plan(3, accept, acceptCents, acc, "aceitar " + money(acceptCents) + " [fora do pico: a partir de " + money(mr) + "/km e " + money(Math.min(min, manhaMinCents)) + "]" + tn); t.rateNeeded = mr; return t; }
        }
        // 4.93: o encaixe só deixa ACEITAR mais barato. Para negociar vale sempre a regra normal
        // (antes o encaixe baixava o pedido: passageiro a 470 m, ia pedir R$2,80/km e pediu R$1,80/km).
        boolean enc = floor <= 0 && !peakStrict() && encaixe(pickupKm) && encaixeRateCents < base; // 5.110 (simulação): no pico vale só a regra do pico // 5.02: o encaixe vale também no turno da tarde
        if (enc) {
            long wantEnc = Math.max(min, target(km, Math.max(longe, acceptCents >= foraLongFareCents ? encaixeRateCents : Math.max(encaixeRateCents, foraShortRateCents)))); // 5.82: parado aceita R$1,65/km só em corrida de R$15+
            int[] acc = accept < boxes.size() ? boxes.get(accept) : null;
            if (acceptCents >= wantEnc && acc != null) { Plan t = new Plan(3, accept, acceptCents, acc, "aceitar " + money(acceptCents) + " [encaixe: " + (idleNow ? "parado " + encaixeIdleMin + "+ min" : "busca curta na corrida") + ", a partir de " + money(encaixeRateCents) + "/km]"); t.rateNeeded = encaixeRateCents; return t; }
        }
        Plan out = planRest2(lines, boxes, accept, acceptCents, km, negocia, base, min, near); out.rateNeeded = base;
        return out;
    }
    /** Pura: os botões de valor logo abaixo do "Aceitar por" ({centro x, centro y, centavos, linha}), da esquerda para a direita. */
    static List<long[]> chipsOf(List<String> lines, List<int[]> boxes, int accept) {
        List<long[]> found = new ArrayList<>();
        int[] ab = accept < boxes.size() ? boxes.get(accept) : null; if (ab == null) return found;
        int ah = Math.max(ab[3] - ab[1], 20);
        for (int i = 0; i < lines.size() && i < boxes.size(); i++) {
            int[] bx = boxes.get(i); if (bx == null || i == accept) continue;
            int dy = cy(bx) - cy(ab);
            if (dy <= ah / 2 || dy > ah * 4 + 60) continue;
            String t = Receipt99.normalized(lines.get(i)).trim();
            Matcher m = MONEY.matcher(t); List<Long> vals = new ArrayList<>();
            while (m.find()) vals.add(cents(m.group(1)));
            if (vals.isEmpty() || !MONEY.matcher(t).replaceAll("").replaceAll("[\\s|.,;:]", "").isEmpty()) continue;
            int w = (bx[2] - bx[0]) / vals.size();
            for (int k = 0; k < vals.size(); k++) found.add(new long[]{bx[0] + w * k + w / 2, cy(bx), vals.get(k), i});
        }
        found.sort((x, y) -> Long.compare(x[0], y[0]));
        if (found.size() > 3) found = new ArrayList<>(found.subList(0, 3));
        return found;
    }
    /** Pura (testável): 5.107 (Eric, 05/12 06:49: no pico das 6h30 pediu R$9,11 numa de R$8,28 em 5,2 km = R$1,75/km). No pico o botão
     *  mais caro só vale se pagar o R$/km e a mínima do pico; fora do pico vale sempre (é o melhor que dá sem lápis). */
    public static boolean chipOk(long chipCents, double km, boolean peak, long picoRate, long picoMin) {
        return !peak || (chipCents >= picoMin && km > 0 && chipCents >= km * picoRate - 1e-6);
    }
    /** Pura (testável): o botão de valor mais caro, se for maior que a oferta. */
    static Plan highestChip(List<String> lines, List<int[]> boxes, int accept, long acceptCents) {
        long[] best = null;
        for (long[] f : chipsOf(lines, boxes, accept)) if (best == null || f[2] > best[2]) best = f;
        if (best == null || best[2] <= acceptCents) return null;
        return new Plan(1, (int) best[3], best[2], new int[]{(int) best[0] - 10, (int) best[1] - 10, (int) best[0] + 10, (int) best[1] + 10}, "botão " + money(best[2]) + " (perto ou em corrida: pede sempre a opção mais cara)");
    }
    static Plan planRest2(List<String> lines, List<int[]> boxes, int accept, long acceptCents, double km, boolean negocia, long rate, long min) { return planRest2(lines, boxes, accept, acceptCents, km, negocia, rate, min, false); }
    static Plan planRest2(List<String> lines, List<int[]> boxes, int accept, long acceptCents, double km, boolean negocia, long rate, long min, boolean near) {
        long want = Math.max(min, target(km, rate));
        int[] acc = accept < boxes.size() ? boxes.get(accept) : null;
        if (acceptCents >= want && !curtaRuim(acceptCents, km)) return acc == null ? new Plan(0, -1, -1, null, "botão de aceitar sem posição") : new Plan(3, accept, acceptCents, acc, "aceitar " + money(acceptCents) + " (paga " + money(rate) + "/km e " + money(min) + " ou mais)");
        if (!negocia) return new Plan(0, -1, -1, null, "abaixo da regra e sem Negocia");
        // 5.43 (pedido do Eric, 28/11): abaixo do mínimo (R$10) pede sempre o mínimo, passando por cima do teto de % e do R$/km mínimo de negociação.
        // Se a regra normal pede mais que R$10 (corrida mais longa) e cabe no teto, pede esse valor maior.
        if ((peakNeg() || !near) && acceptCents < km * xBelow() - 1e-6) return new Plan(0, -1, -1, null, "não vale negociar: " + xBelowTxt()); // 5.80: vale também para corrida abaixo da mínima
        long sa = smallTarget(acceptCents, km, min), cap;
        final boolean small = sa > 0 && sa <= maxAsk(acceptCents) && sa > acceptCents && min <= minCents; // lista/mercado mantém a conta dela
        if (small) { cap = Math.max(sa, Math.min(want, Math.min(maxAsk(acceptCents), raiseCap(acceptCents)))); want = cap; } else {
            // 4.78: a 99 só deixa pedir até o dobro da oferta do passageiro (R$9,77 → no máximo R$19,5).
            if ((peakNeg() || !near) && acceptCents < km * xBelow() - 1e-6) return new Plan(0, -1, -1, null, "não vale negociar: " + xBelowTxt()); // 5.73: sem teto de %, oferta muito baixa vai pro X
            cap = maxAsk(acceptCents);
            if (cap < min) return new Plan(0, -1, -1, null, "nem o dobro (" + money(cap) + ") chega no mínimo de " + money(min));
            // 5.22 (dados até 25/11: pedidos acima de +35% nunca foram aceitos): o teto de % vale sempre, perto também,
            // e não sobe mais até o mínimo: se nem com o teto chega no mínimo, vai pro X.
            long dbl = cap;
            cap = Math.min(cap, raiseCap(acceptCents));
            // 5.23: perto (busca curta) sobe até o mínimo mesmo passando do teto de % (R$6 → R$10); acima do mínimo vale o teto.
            if (near) cap = Math.max(cap, Math.min(Math.max(min, minCents), dbl));
            // 5.26: faltando pouco (até R$0,50, um toque no +0,5) para o mínimo, pede o mínimo mesmo passando um pouco do teto
            if (cap < min && min - cap <= MIN_TOLERANCE_CENTS && dbl >= min) cap = min; // 5.24: perto pode subir até o mínimo geral; aceita a partir do mínimo de perto
            if (cap < min) return new Plan(0, -1, -1, null, "nem com +" + maxRaisePct + "% (" + money(cap) + ") chega no mínimo de " + money(min));
            // 4.90 (dados de 21/11: pedidos de +50% ou mais nunca foram aceitos; até +25% foram): pede no máximo
            // +maxRaise% sobre a oferta (ou o valor mínimo, nas pequenas). Se isso não chega em negFloor/km, não vale negociar.
            // 4.93: passageiro perto (busca curta) aceita pagar mais: aí o teto é só o dobro da 99, sem o limite de %.
            long nf = negFloorNow(); // 5.19: manhã até R$1,50/km • 5.02: de tarde também pode negociar até o mínimo de negociação (R$1,80/km), como de manhã
            if (Math.min(want, cap) < km * nf - 1e-6) return new Plan(0, -1, -1, null, "não vale negociar: com +" + maxRaisePct + "% (" + money(cap) + ") fica abaixo de " + money(nf) + "/km");
        }
        final boolean capped = want > cap;
        if (capped) want = cap;
        // 5.131: corridinha: o pedido tem que pagar R$8,50 e R$2,70/km; se nem o dobro chega, X
        if (curtaRuim(want, km)) { long need = curtaNeed(km); if (need > acceptCents * 2) return new Plan(0, -1, -1, null, "corridinha: " + money(acceptCents) + " a " + String.format(new Locale("pt", "BR"), "R$%.2f", acceptCents / 100.0 / km) + "/km (nem o dobro paga R$8,50 e R$2,70/km)"); want = need; }
        // 4.62: botões de valor achados pela posição (logo abaixo do "Aceitar por"), não pela ordem da leitura,
        // que às vezes vem antes do botão. Uma linha com dois ou três valores juntos é dividida em partes iguais.
        int[] ab = accept < boxes.size() ? boxes.get(accept) : null;
        if (ab == null) return new Plan(0, -1, -1, null, "botão de aceitar sem posição");
        int ah = Math.max(ab[3] - ab[1], 20);
        List<long[]> found = new ArrayList<>(); // {centro x, centro y, centavos, linha}
        for (int i = 0; i < lines.size() && i < boxes.size(); i++) {
            int[] bx = boxes.get(i); if (bx == null || i == accept) continue;
            int dy = cy(bx) - cy(ab);
            if (dy <= ah / 2 || dy > ah * 4 + 60) continue;
            String t = Receipt99.normalized(lines.get(i)).trim();
            Matcher m = MONEY.matcher(t); List<Long> vals = new ArrayList<>();
            while (m.find()) vals.add(cents(m.group(1)));
            if (vals.isEmpty() || !MONEY.matcher(t).replaceAll("").replaceAll("[\\s|.,;:]", "").isEmpty()) continue;
            int w = (bx[2] - bx[0]) / vals.size();
            for (int k = 0; k < vals.size(); k++) found.add(new long[]{bx[0] + w * k + w / 2, cy(bx), vals.get(k), i});
        }
        found.sort((x, y) -> Long.compare(x[0], y[0]));
        if (found.size() > 3) found = found.subList(0, 3);
        for (long[] f : found) {
            long c = f[2];
            if (c >= want && c <= want + 100) return new Plan(1, (int) f[3], c, new int[]{(int) f[0] - 10, (int) f[1] - 10, (int) f[0] + 10, (int) f[1] + 10}, "botão " + money(c));
        }
        List<Integer> chips = new ArrayList<>();
        for (int k = 0; k < found.size(); k++) chips.add(k);
        // 4.86: sem os botões de valor lidos não toca: a posição "estimada" do lápis usava a caixa do texto
        // "Aceitar por" (não do botão) e caía nos botões de valor ou fora da tela.
        // 5.129 (Eric, 07/12 16:28: oferta de R$7,22 virou pedido de R$7,94): a leitura pegou só 2 dos 3 botões de valor ("rs758rs7, 80 rs794"),
        // e o lápis calculado "depois do último botão" caiu em cima do 3º botão, que manda o valor na hora. A 99 sempre mostra 3 botões:
        // sem ler os 3, não toca no lápis.
        if (chips.size() < 3) return new Plan(0, -1, -1, null, "botões de valor não lidos (" + chips.size() + " de 3)");
        long[] fa = found.get(found.size() - 2), fb = found.get(found.size() - 1);
        int[] a = {(int) fa[0] - 10, (int) fa[1] - 10, (int) fa[0] + 10, (int) fa[1] + 10}, b = {(int) fb[0] - 10, (int) fb[1] - 10, (int) fb[0] + 10, (int) fb[1] + 10};
        if (Math.abs(cy(a) - cy(b)) > Math.max(a[3] - a[1], 20)) return new Plan(0, -1, -1, null, "botões fora de linha");
        int step = cx(b) - cx(a);
        if (step <= 0) return new Plan(0, -1, -1, null, "botões fora de ordem");
        int[] pencil = {cx(b) + step - 10, cy(b) - 10, cx(b) + step + 10, cy(b) + 10};
        return new Plan(2, -1, want, pencil, "lápis, pedir " + money(want) + (small ? " (abaixo do mínimo pede o mínimo: " + money(acceptCents) + " → " + money(want) + ", " + money(Math.round(want / km)) + "/km)" : capped ? (near && want <= min ? " (perto: sobe até o mínimo)" : " (teto: +" + maxRaisePct + "%)") : " (" + money(rate) + "/km" + (near ? ", perto" : "") + ")"));
    }

    /** 5.74 (Eric, 01/12 13:30): a oferta tocava inteira sem o X. Quando o plano completo não sai (leitura parcial dos botões),
     *  mas o valor e os km da oferta foram lidos e ela está abaixo da regra, aperta o "X Não afeta a TA" na hora. */
    private static void fastX(CopilotService s, List<String> lines, List<Rect> boxes, List<Plan> plans, long now) {
        for (Plan c : plans) if (c.kind != 0) return; // tem algo para aceitar/negociar: não mexe
        double[] f = Receipt99.offerFacts(String.join(" \n ", lines));
        if (f == null || f[0] <= 0 || !(f[1] + f[2] > 0)) return;
        long offer = Math.round(f[0] * 100); double pick = f[1], km = f[1] + f[2];
        String key = "xf|" + offer + "|" + Math.round(km * 10);
        boolean fixed = !Receipt99.normalized(String.join(" ", lines)).contains("negocia"); // 5.77: valor fixo (sem Negocia) abaixo da regra também vai pro X
        boolean below = negocia99() ? !n99Ok(offer, km) : offer < Math.max(minNow(), target(km, turnosOn && morningNow ? manhaRate(offer) : Math.max(shiftFloor(), rateCents))) && !shortOk(offer, km, minNow());
        double[] tlx = Tempo.active() ? Tempo.legs(String.join(" \n ", lines)) : null; // 5.136: regra por tempo
        if (tlx != null) { double mn = tlx[0] + tlx[1]; long nd = Tempo.need(mn, km, minNow(), VoltaCentro.longeFloor(null, String.join(" \n ", lines))); // 5.137: bairro longe sempre
            boolean tx = !Tempo.worthAsking(offer, mn) || nd > maxAsk(offer) || (fixed && offer < nd) || (!fixed && offer < km * xBelow() - 1e-6); // 5.155
            boolean kx = willDismiss(offer, pick, km) || offer < km * xBelow() - 1e-6 || (fixed && below);
            boolean far = VoltaCentro.longeFloor(null, String.join(" \n ", lines)) > 0; // 5.145: bairro longe: X se qualquer um dos dois não serve
            if (far ? !(tx || kx) : !(tx && kx)) return; } // 5.143: X só se nem o tempo nem o km servem
        else if (!(willDismiss(offer, pick, km) || offer < km * xBelow() - 1e-6 || (fixed && below))) return; // só o que a regra manda pro X
        Rect xr = null; android.util.DisplayMetrics dm = s.getResources().getDisplayMetrics();
        for (int i = 0; i < lines.size() && i < boxes.size(); i++) { Rect r = boxes.get(i); String t = Receipt99.normalized(lines.get(i)).trim(); if (r != null && (t.contains("nao afeta a ta") || ((t.equals("x") || t.equals("×")) && r.centerX() > dm.widthPixels * 0.7))) { xr = r; break; } }
        if (xr == null || !xAllowed(key, now)) return;
        if (xBlockedAfterAsk(now, askTapAt)) return; // 5.108
        if (leaveForAnalysis(s, lines, key, now)) return; // 5.104
        xMark(key, now); tap(s, xr); log(s, "recusou no X (rápido) em " + xr.centerX() + "," + xr.centerY() + ": " + money(offer) + " em " + String.format(new Locale("pt", "BR"), "%.1f", km) + " km (" + money(Math.round(offer / km)) + "/km)");
    }

    /** 5.115 (Eric, 05/12 21:20: "por que não tá recusando as da 99?"): a 99 estava pausada desde ~18:31 e nada avisava.
     *  Oferta da 99 com a 99 pausada: anota no diagnóstico e a voz avisa (no máximo a cada 5 min). */
    static long pausedSaidAt = 0; static final long PAUSED_SAY_MS = 5 * 60_000L;
    public static boolean pausedWarnDue(long now, long lastSaid) { return now - lastSaid >= PAUSED_SAY_MS; }
    static void pausedOffer(CopilotService s, List<String> lines) {
        try {
            String all = Receipt99.normalized(String.join(" ", lines));
            if (!all.contains("aceitar")) return;
            long now = System.currentTimeMillis();
            if (!pausedWarnDue(now, pausedSaidAt)) return;
            pausedSaidAt = now;
            log(s, "oferta na tela, mas a 99 está PAUSADA (menu da bolinha ou painel): não aceita, não negocia, não aperta X");
            Voz.say(s, "A noventa e nove está pausada");
        } catch (Throwable ignored) { }
    }

    /** Onde está o X da oferta. */
    private static Rect ondeX(CopilotService s, List<String> lines, List<Rect> boxes, String key) {
                    android.util.DisplayMetrics dm = s.getResources().getDisplayMetrics();
                    Rect xr = null;
                    for (int i = 0; i < lines.size() && i < boxes.size(); i++) {
                        Rect r = boxes.get(i); String t = Receipt99.normalized(lines.get(i)).trim();
                        if (r != null && (t.contains("nao afeta a ta") || ((t.equals("x") || t.equals("×")) && r.centerX() > dm.widthPixels * 0.7))) { xr = r; break; }
                    }
                    // 4.97: às vezes o botão é só um "X" redondo, sem texto, sempre do lado direito:
                    //  • sem corrida: no canto de cima (~91% da largura, ~7,4% da altura);
                    //  • em corrida: logo acima do cartão da oferta (o topo do cartão é a etiqueta "Pgto. no app"/"Dinheiro"/"Negocia").
                    if (xr == null) {
                        int x = Math.round(dm.widthPixels * 0.91f), y = Math.round(dm.heightPixels * 0.074f);
                        int tries = xTries.getOrDefault("x|" + key, 0);
                        // 4.98: se o primeiro toque não fechou a oferta, a 2ª tentativa usa a outra posição (topo ⇄ acima do cartão).
                        if (inTrip ^ (tries % 2 == 1)) {
                            int top = Integer.MAX_VALUE;
                            for (int i = 0; i < lines.size() && i < boxes.size(); i++) { Rect r = boxes.get(i); String t = Receipt99.normalized(lines.get(i)); if (r != null && (t.startsWith("pgto") || t.startsWith("dinheiro") || t.startsWith("negocia")) && r.top < top) top = r.top; }
                            if (top != Integer.MAX_VALUE) y = Math.max(Math.round(dm.heightPixels * 0.05f), top - Math.round(dm.heightPixels * 0.06f));
                        }
                        List<int[]> bi = new ArrayList<>(); for (Rect r : boxes) bi.add(r == null ? null : new int[]{r.left, r.top, r.right, r.bottom}); // 5.293: X calculado nunca cai no Aceitar
                        if (!Certa99.xLivre(y, lines, bi, dm.heightPixels)) { y = Math.round(dm.heightPixels * 0.074f); if (!Certa99.xLivre(y, lines, bi, dm.heightPixels)) return null; }
                        xr = new Rect(x - 5, y - 5, x + 5, y + 5);
                    }
                    return xr;
    }
    /** Pura: a caixa do botão Aceitar, se só houver um na tela; senão null. */
    public static int[] botaoAceitar(List<String> lines, List<int[]> boxes) { int[] b = null; for (int i = 0; i < lines.size(); i++) { String t = Receipt99.normalized(lines.get(i)).trim(); if (!ACCEPT_ANY.matcher(t).find() && !FIXED_ACCEPT.matcher(t).matches()) continue; if (b != null || i >= boxes.size() || boxes.get(i) == null) return null; b = boxes.get(i); } return b != null ? b : botaoGrudado(lines, boxes); }
    /** 5.288: ele mandou aceitar ou recusar por voz. Vale com o automático pausado também, porque a ordem é dele. true = esta tela já foi resolvida. */
    private static boolean voz(CopilotService s, List<String> lines, List<Rect> boxes, long shotAt) {
        long now = System.currentTimeMillis(); String all = Receipt99.normalized(String.join(" ", lines)); if (!all.contains("aceitar") || tarde(all) || now - shotAt > 4000) return false; boolean quer = Aceita.quer(Aceita.N99, now); if (!quer && enabled(s) && !Escuta.ligada(s)) return false;
        load(s); List<int[]> bx = new ArrayList<>(); for (Rect r : boxes) bx.add(r == null ? null : new int[]{r.left, r.top, r.right, r.bottom}); List<Plan> l = planAll(lines, bx); if (l.isEmpty()) return false; Plan p = l.get(0); long cents = p.offerCents > 0 ? p.offerCents : p.cents; Aceita.Vista v = Aceita.viu(Aceita.N99, cents, p.km, now); if (!quer || shotAt < Aceita.em || dialogActive()) return false;
        if (l.size() > 1 || listaEscolher(all)) { Aceita.fim(s, false, "Tem mais de uma na tela"); return true; } if (Aceita.trocou(v, Aceita.em)) { Aceita.fim(s, false, "Mudou a corrida"); return true; }
        String txt = p.text == null || p.text.isEmpty() ? String.join(" \n ", lines) : p.text, q = money(cents) + (p.km > 0 ? " em " + String.format(new Locale("pt", "BR"), "%.1f", p.km) + " km" : ""); if (cents > 0 && p.km > 0 && seenKeys.put(p.key, now) == null) OfferLog99.seen(s.getFilesDir(), p.key, cents, minCents, p.pickupKm, p.km, now);
        if (Aceita.pede == Aceita.RECUSAR) { Rect x = ondeX(s, lines, boxes, p.key); if (x == null) { Shot99.pressa(now); reread(s); return true; } xMark("x|" + p.key, now); tap(s, x); OfferLog99.mark(s.getFilesDir(), p.key, OfferLog99.X, now); log(s, "recusou por voz: " + q); Aceita.fim(s, true, "Recusei"); return true; }
        if (Busy.enabled(s) && (Busy.inRota(s, now) || Busy.justAccepted99(now) || Uber.inRide(now) || Busy.in99(s.getFilesDir(), now)) && !Chegando.pode(s, false, p.pickupKm, now)) { log(s, "não aceitou por voz: já tem corrida"); Aceita.fim(s, false, "Tu já está em corrida"); return true; }
        int[] b = botaoAceitar(lines, bx); if (b == null) { Shot99.pressa(now); reread(s); return true; } // lê de novo até achar ou passar o tempo
        done.put(p.key, now); tap(s, new Rect(b[0], b[1], b[2], b[3])); OfferLog99.mark(s.getFilesDir(), p.key, OfferLog99.ACEITOU, now); accTapKey = p.key; accTapAt = now; accRetried = false; accBox = b.clone(); Busy.acceptedReal99(now, cents); Busy.list99 = Busy.isList99(txt); Busy.accepted99(txt, now); VoltaCentro.noteAccepted(s, String.join(" \n ", lines), now); log(s, "aceitou por voz: " + q); logText(s, txt); sayRide(s, cents, p.km, txt, "você mandou por voz", false); Aceita.fim(s, true, "Aceitei"); return true;
    }
    static synchronized void consider(CopilotService s, List<String> lines, List<Rect> boxes, long shotAt) {
        try {
            if (s == null) return;
            if (voz(s, lines, boxes, shotAt)) return; // 5.288
            if (!enabled(s)) { pausedOffer(s, lines); return; }
            long now = System.currentTimeMillis();
            if (now - shotAt > 4000) { String ra = Receipt99.normalized(String.join(" ", lines)); if (ra.contains("aceitar") || ra.contains("prioritario")) reread(s); return; } // 5.19: celular lento: lê de novo enquanto a oferta está na tela
            String all = Receipt99.normalized(String.join(" ", lines));
            if (dialogTarget > 0 && now < dialogUntil && (all.contains("sua oferta") || all.contains("confirmar oferta") || !all.contains("aceitar por"))) { dialog(s, lines, boxes, shotAt); return; }
            if (dialogTarget > 0 && now >= dialogUntil && !confirmed) giveUp(s, "a tela Sua oferta não foi reconhecida a tempo");
            if (tarde(all) || listaEscolher(all)) return; // 5.257
            load(s);
            List<int[]> bx = new ArrayList<>();
            for (Rect r : boxes) bx.add(r == null ? null : new int[]{r.left, r.top, r.right, r.bottom});
            List<Plan> plans = planAll(lines, bx);
            done.values().removeIf(t -> now - t > 120000); why.values().removeIf(t -> now - t > 120000);
            // 5.05: conta toda oferta que apareceu (uma vez cada), para o resumo "chegaram / aceitou / X / negociou" (gravado fora da hora do toque)
            seenKeys.values().removeIf(t -> now - t > 600000);
            for (Plan c : plans) if (c.offerCents > 0 && c.km > 0 && !c.key.isEmpty() && seenKeys.put(c.key, now) == null)
                OfferLog99.seen(s.getFilesDir(), c.key, c.offerCents, minCents, c.pickupKm, c.km, now);
            // 4.99: bairro ou mercado da lista: aceita sozinho só com R$14 e R$2,80/km (ajustável); senão não negocia, vai pro X.
            for (int i = 0; i < plans.size(); i++) {
                Plan c = plans.get(i);
                // 5.25: a leitura às vezes perde o nome do bairro/mercado; a oferta que já caiu na lista continua na lista
                String dz = Alertas.dangerReason(c.text); // 5.52: local perigoso (embarque ou destino) -> X direto, nem negocia
                if (dz != null) { Plan x = new Plan(0, -1, -1, null, LIST_WHY + " (" + dz + ")"); x.key = c.key; x.text = c.text; x.km = c.km; x.pickupKm = c.pickupKm; x.offerCents = c.offerCents; plans.set(i, x); listed.put(c.key, now); listedWhy.put(c.key, "Perigoso: " + dz); continue; }
                { String ow = listedWhy.get(c.key); Long ot = listed.get(c.key); if (!Alertas.lista280() && ow != null && ow.startsWith("Perigoso") && ot != null && now - ot < 120_000L) { Plan x = new Plan(0, -1, -1, null, LIST_WHY + " (" + ow.substring(10) + ")"); x.key = c.key; x.text = c.text; x.km = c.km; x.pickupKm = c.pickupKm; x.offerCents = c.offerCents; plans.set(i, x); continue; } }
                String lw = Alertas.blockReason(c.text);
                // 5.43: mercado no destino (ex.: Bom Pastor → Via Atacadista) não é mercado: segue a regra normal (o bairro da lista continua valendo).
                // Sem conseguir separar embarque e destino, não vai pro X por mercado: fica com a regra de local da lista (R$14 e R$2,80/km).
                int mk = lw != null && lw.startsWith("Mercado") ? Alertas.marketAtPickup(c.text) : 1;
                if (mk == 0) lw = Alertas.withoutMarket(lw);
                boolean onList = lw != null;
                if (onList) { listed.put(c.key, now); listedWhy.put(c.key, lw); } else { Long lt = listed.get(c.key); onList = lt != null && now - lt < 120_000L; lw = listedWhy.get(c.key); }
                if (listedWhy.size() > 60) listedWhy.keySet().retainAll(listed.keySet());
                if (listed.size() > 60) listed.values().removeIf(t -> now - t > 120_000L);
                if (done.containsKey(c.key) || !onList) continue;
                // 5.113 (Eric, 05/12 11:11: "tem corrida pagando R$3/km"): mercado não vai mais direto pro X; igual ao bairro da lista, aceita/negocia com a regra da lista (R$2,20/km e R$10, ou a do pico se for maior)
                boolean market = lw != null && lw.startsWith("Mercado") && mk == 1;
                if (!market && Alertas.bairroAtNight(lw)) { Plan x = new Plan(0, -1, -1, null, LIST_WHY + " (bairro depois das 18h: " + Alertas.bairroName(lw) + ")"); x.key = c.key; x.text = c.text; x.km = c.km; x.pickupKm = c.pickupKm; x.offerCents = c.offerCents; plans.set(i, x); continue; } // 5.68
                Plan m = c.replan(Math.max(Alertas.rateCents(), picoOn && peakNow ? picoRateCents : 0), Math.max(minCents, Alertas.minCents())); // 5.68: no pico vale o maior
                if (m == null) { // 5.01: sem como refazer a conta, local da lista nunca é aceito nem negociado com a regra normal
                    if (c.kind != 0) { done.put(c.key, now); log(s, "não negociou: local da lista sem leitura completa"); }
                    continue;
                }
                m.text = c.text; if (m.key.isEmpty()) m.key = c.key;
                if (c.timeAlt != null && !Alertas.lista280()) m = both(c.timeAlt, m); /* 5.170: lista = só o km (R$2,80/km rodado) */ // 5.148 (Eric, 08/12 20:26: "mercado continua a mesma regra, tem que ser caro"): a regra da lista E o tempo
                if (m.kind == 0 && XREASON.matcher(m.why).lookingAt()) {
                    Plan x = new Plan(0, m.line, -1, m.box, LIST_WHY + " (" + money(Alertas.minCents()) + " e " + money(Alertas.rateCents()) + "/km)");
                    x.key = m.key; x.text = m.text; x.km = m.km; x.pickupKm = m.pickupKm; x.offerCents = m.offerCents; m = x;
                }
                plans.set(i, m);
            }
            for (int i = 0; i < plans.size(); i++) plans.set(i, barrinha(plans.get(i))); // 5.161: 3ª barrinha sempre, sem lápis
            for (int i = 0; i < plans.size(); i++) { Plan c = plans.get(i); Long t3 = TERCEIRA.get(c.key); if (t3 == null) plans.set(i, terceira(c, all.contains("negocia"))); else if (c.kind == 3 && terceiraVolta(t3, now)) { TERCEIRA.put(c.key, Long.MAX_VALUE); done.remove(c.key); log(s, "a oferta voltou depois da 3ª oferta: aceita pelo valor original " + money(c.cents)); } } // 5.263
            for (int i = 0; i < plans.size(); i++) { Plan c = plans.get(i); if (c.kind < 1 || c.kind > 3) continue; // 5.170: filtros "Só perto" (busca/corrida/valor máximos)
                String fb = Filtros.block(c.pickupKm, c.km, c.offerCents > 0 ? c.offerCents : c.cents);
                if (fb == null) fb = Paradas.block(c.text, c.offerCents > 0 ? c.offerCents : c.cents, c.km); // 5.179: com parada só com R$3,00/km rodado
                if (fb == null) continue;
                Plan x = new Plan(0, -1, -1, null, "não vale negociar: " + fb); x.key = c.key; x.text = c.text; x.km = c.km; x.pickupKm = c.pickupKm; x.offerCents = c.offerCents; plans.set(i, x); }
            for (int i = 0; i < plans.size(); i++) { Plan c = plans.get(i); if (c.kind == 0) continue; String pv = AlertaApps.veta(s, c.text, c.key, now); if (pv == null) continue; // 5.249: lugar do mapa de risco nunca é aceito nem negociado sozinho
                Plan x = new Plan(0, -1, -1, null, pv + ": você decide"); x.key = c.key; x.text = c.text; x.km = c.km; x.pickupKm = c.pickupKm; x.offerCents = c.offerCents; plans.set(i, x); }
            if (Grande.vale()) for (int i = 0; i < plans.size(); i++) { Plan c = plans.get(i), g = grande(c); if (g == c) continue; plans.set(i, g); if (g.kind == 0) Grande.avisa(s, "no noventa e nove", c.key, c.offerCents > 0 ? c.offerCents : c.cents, c.km - Math.max(0, c.pickupKm)); } // 5.269
            // 5.08: corrida do Rota 77 em andamento: não aceita nem negocia na 99 (o X das ruins continua); volta sozinho quando ela termina
            boolean rotaBusy = Busy.enabled(s) && (Busy.inRota(s, now) || Busy.justAccepted99(now) || Uber.inRide(now) || Busy.in99(s.getFilesDir(), now)); /* 5.164 (Eric, 09/12 12:49): em corrida da 99 também, oferta nova leva X */ /* 5.153: corrida do Uber também trava */ // 5.86: acabou de aceitar uma da 99 também trava
            // 5.13: encaixe entre apps: oferta da 99 que embarca perto do destino da corrida do Rota passa
            java.util.Set<String> blocked = new java.util.HashSet<>();
            if (plans.size() == 1) Busy.saw99Offer(plans.get(0).text, now);
            for (Plan c : plans) Busy.saw99Price(c.offerCents, now); // 5.133
            if (rotaBusy) {
                String cur = Rota77App.ledger(s).activeRideText(now);
                for (int i = 0; i < plans.size(); i++) {
                    Plan c = plans.get(i);
                    if (c.kind == 0) continue;
                    String[] w = {""};
                    int r = Geo.BLOCK; w[0] = Busy.justAccepted99(now) ? "acabou de aceitar uma corrida da 99" : "uma corrida por vez"; // 5.86: sem encaixe entre apps, nunca duas corridas juntas
                    if (!Busy.justAccepted99(now) && Geo.crossOn(s)) { // 5.146 (Eric, 08/12 17:20): encaixe entre apps: só chegando no destino da corrida do Rota (confirmada)
                        long rs = Rota77App.ledger(s).activeRideSince(now);
                        r = Geo.encaixeRule(true, rs > 0 ? Geo.destRota(s, cur) : new double[0], Geo.live(), Geo.lat, Geo.lon, rs, now, c.pickupKm, w);
                        if (r == Geo.ALLOW) Busy.encaixe(now);
                    }
                    if (r != Geo.ALLOW && Chegando.pode(s, false, c.pickupKm, now)) { r = Geo.ALLOW; w[0] = "faltando 1 km para o destino e busca de " + Geo.km1(c.pickupKm) + " km"; Busy.encaixe(now); } // 5.270
                    if (r == Geo.BLOCK && !Busy.justAccepted99(now) && Busy.onlyAsk(s, now)) w[0] = Busy.ASK_WHY; // 5.190: não é corrida, é a proposta esperando
                    if (r == Geo.WAIT) { Long w0 = why.get("w0|" + c.key); if (w0 == null) why.put("w0|" + c.key, now); else if (now - w0 > 4000) { r = Geo.BLOCK; w[0] = "mapa não respondeu a tempo"; } }
                    if (r == Geo.BLOCK) { // 5.21: não entra na corrida do Rota: X na hora, para a próxima oferta vir logo
                        Plan x = new Plan(0, c.line, -1, c.box, ROTA_WHY + " (" + w[0] + ")");
                        x.key = c.key; x.text = c.text; x.km = c.km; x.pickupKm = c.pickupKm; x.offerCents = c.offerCents; plans.set(i, x);
                    } else if (r != Geo.ALLOW) blocked.add(c.key);
                    String tag = (r == Geo.ALLOW ? "ok|" : r == Geo.WAIT ? "wait|" : "rota|") + c.key;
                    if (!why.containsKey(tag)) { why.put(tag, now); log(s, Busy.ASK_WHY.equals(w[0]) ? "pausado: " + w[0] : (r == Geo.ALLOW ? "encaixe com o Rota 77: " : r == Geo.WAIT ? "esperando o mapa (corrida do Rota): " : "pausado: corrida do Rota 77 em andamento (") + w[0] + (r == Geo.ALLOW || r == Geo.WAIT ? "" : ")")); }
                }
            }
            if (retryAccept(accTapAt, shotAt, now, accRetried) && accBox != null) for (Plan c : plans) if (c.key.equals(accTapKey)) { // 5.191 (Gentilly): o aceite não pegou
                accRetried = true; tap(s, new Rect(accBox[0], accBox[1], accBox[2], accBox[3])); log(s, "a oferta continuou na tela depois do aceite; tocou de novo em Aceitar"); return; }
            Plan p = null;
            for (int pass = 0; pass < 2 && p == null; pass++)
                for (Plan c : plans) {
                    if (c.kind == 0 || done.containsKey(c.key) || blocked.contains(c.key)) continue;
                    if ((pass == 0) != (c.kind == 3)) continue; // primeiro aceita o que já paga, depois negocia os outros
                    p = c; break;
                }
            if (plans.size() == 1) { Plan c0 = plans.get(0); long cc = c0.offerCents > 0 ? c0.offerCents : c0.cents; // 5.190: cartão em toda oferta da 99
                int v = c0.kind == 3 || c0.why != null && c0.why.startsWith(SEM_BOTAO) ? Cartao.BOA : c0.kind == 1 || c0.kind == 2 ? Cartao.NEGOCIA : c0.why != null && c0.why.startsWith(ROTA_WHY) ? Cartao.EM_CORRIDA : Cartao.RUIM;
                String wy = c0.kind == 1 ? "pede " + money(c0.cents) : c0.kind == 0 ? (c0.why != null && c0.why.startsWith(ROTA_WHY) && c0.why.contains(Busy.ASK_WHY) ? Busy.ASK_WHY : c0.why) : "";
                if (c0.kind != 0 || (c0.why != null && !c0.why.isEmpty())) Cartao.show(s, "99", cc, c0.km, c0.pickupKm, v, wy); }
            for (Plan c : plans) if (c.kind == 0 && !why.containsKey(c.key) && (all.contains("aceitar") || c.offerCents > 0)) { why.put(c.key, now); log(s, "não negociou: " + c.why); } // 5.114: valor fixo também deixa o motivo
            if (p == null && plans.size() == 1 && plans.get(0).why != null && plans.get(0).why.startsWith(SEM_BOTAO) && !rotaBusy) { // 5.257: paga a regra e o botão não saiu na foto: lê de novo já, e na 3ª avisa você
                Plan c = plans.get(0); int n = semBotao.getOrDefault(c.key, 0) + 1; if (semBotao.size() > 60) semBotao.clear(); semBotao.put(c.key, n);
                if (n <= 14) { Shot99.pressa(now); reread(s); } // 5.292: insiste enquanto a oferta está na tela, calado (na 99 o aceite é automático, quem fala "aceita" é só o Uber)
                if (n == 2) log(s, "não achei o botão Aceitar na foto, tentando de novo");
                return;
            }
            if (p == null) {
                // 4.90/4.96: oferta que não vale negociar, ou de valor fixo (sem Negocia) abaixo da regra, é recusada no "X Não afeta a TA" na primeira leitura, para a próxima vir logo.
                if ((dismissOn || rotaBusy) && !(dialogTarget > 0 && now < dialogUntil && !confirmed) && now - shotAt <= STALE_MS && plans.size() == 1 && plans.get(0).kind == 0
                        && xReason(plans.get(0).why)
                        && xAllowed("x|" + plans.get(0).key, now)
                        && !xBlockedAfterAsk(now, askTapAt)
                        && !leaveForAnalysis(s, lines, plans.get(0).key, now)) { // 4.98: abaixo da regra vai pro X mesmo com alerta de bairro/mercado; 5.104: meio-termo fica para analisar
                    Rect xr = ondeX(s, lines, boxes, plans.get(0).key);
                    if (xr == null) { if (!why.containsKey("xperto|" + plans.get(0).key)) { why.put("xperto|" + plans.get(0).key, now); log(s, "X cancelado: cairia no botão Aceitar; lendo de novo"); } reread(s); return; } // 5.293
                    xMark("x|" + plans.get(0).key, now); tap(s, xr); OfferLog99.mark(s.getFilesDir(), plans.get(0).key, OfferLog99.X, now); log(s, "recusou no X em " + xr.centerX() + "," + xr.centerY() + ": " + plans.get(0).why);
                } else if ((dismissOn || rotaBusy) && !(dialogTarget > 0 && now < dialogUntil && !confirmed) && now - shotAt <= STALE_MS) fastX(s, lines, boxes, plans, now);
                else if ((dismissOn || rotaBusy) && now - shotAt > STALE_MS && plans.size() >= 1 && plans.get(0).kind == 0 && xReason(plans.get(0).why)) { if (!why.containsKey("xvelha|" + plans.get(0).key)) { why.put("xvelha|" + plans.get(0).key, now); log(s, "X esperando leitura nova (" + (now - shotAt) + " ms)"); } reread(s); } // 5.159 (Eric, 09/12: "99 demorando demais pra recusar")
                return;
            }
            // 4.79: nunca começa outra negociação com a tela "Sua oferta" ainda em andamento,
            // e só toca na oferta com leitura recente (tela velha = toque no lugar errado).
            if (dialogTarget > 0 && now < dialogUntil && !confirmed) {
                // 4.88: tela "Sua oferta" fechada (ou nunca abriu) há mais de 4 s: encerra para não travar as próximas ofertas.
                if (now - Math.max(dialogSeenAt, dialogOpenedAt) > 2500) giveUp(s, "a tela Sua oferta fechou"); else return;
            }
            // 5.19: leitura velha não desiste da oferta: pede outra leitura logo (antes ficava esperando a tela mudar, e a oferta expirava).
            if (now - shotAt > STALE_MS) { if (!why.containsKey("velha|" + p.key)) { why.put("velha|" + p.key, now); log(s, "leitura velha (" + (now - shotAt) + " ms); lendo de novo"); } reread(s); return; }
            // 4.83: aceite sozinho só com duas leituras seguidas iguais (mesmo valor e mesmos km) da mesma oferta;
            // uma leitura errada de km não aceita corrida abaixo da regra.
            if (p.kind == 3) {
                // 5.19: a 2ª leitura é pedida na hora (com a tela parada ela só vinha depois de 4 s ou mais, e o aceite nunca acontecia)
                boolean nova = !p.key.equals(acceptKey) || now - acceptAt > ACCEPT_WINDOW_MS, prova = nova && plans.size() == 1 && now - corEm > 3000 && Certa99.confere(String.join(" \n ", lines), p.offerCents > 0 ? p.offerCents : p.cents, p.km, Curta.pequena(p.cents) ? curtaCents : n99Cents); // 5.293: os números do cartão se confirmam: uma foto basta
                if (nova && !prova) { acceptKey = p.key; acceptAt = now; acceptFoto = shotAt; Shot99.pressa(now); reread(s); return; }
                provou = prova; acceptKey = "";
            }
            // 4.87: trava de segurança: um toque que não é "aceitar" nunca pode cair perto de um botão "Aceitar por".
            if (p.kind != 3) {
                int ty = (p.box[1] + p.box[3]) / 2;
                for (int i = 0; i < lines.size() && i < boxes.size(); i++) {
                    Rect r = boxes.get(i);
                    if (r != null && ACCEPT_ANY.matcher(Receipt99.normalized(lines.get(i))).find() && Math.abs(r.centerY() - ty) < Math.max(80, r.height() * 2)) {
                        if (p.why != null && p.why.startsWith(TERCEIRA_WHY)) { TERCEIRA.put(p.key, now - TERCEIRA_VOLTA_MS); reread(s); } /* 5.263: não deu pra tocar no 3º valor: aceita direto */ done.put(p.key, now); log(s, "toque cancelado: cairia no botão Aceitar (" + p.why + ")"); return;
                    }
                }
            }
            done.put(p.key, now);
            tap(s, new Rect(p.box[0], p.box[1], p.box[2], p.box[3]));
            if (p.kind == 3) { long fim = System.currentTimeMillis(), ini = provou ? shotAt : acceptFoto, lido = Shot99.lidoEm; log(s, "tempo do aceite: " + (fim - ini) + " ms da 1ª foto ao toque • " + (provou ? "1 foto, números conferem" : "2 fotos") + " • ler a foto " + Math.max(0, lido - shotAt) + " ms, decidir " + Math.max(0, now - lido) + " ms, tocar " + (fim - now) + " ms"); } // 5.295: toca primeiro, anota depois
            OfferLog99.mark(s.getFilesDir(), p.key, p.kind == 3 ? OfferLog99.ACEITOU : OfferLog99.NEGOCIOU, now);
            Busy.accepted99(p.text, now);
            final boolean ter = p.kind == 1 && p.why != null && p.why.startsWith(TERCEIRA_WHY); if (ter) { if (TERCEIRA.size() > 80) TERCEIRA.clear(); TERCEIRA.put(p.key, now); } // 5.263
            if (p.kind == 1) { Busy.asked99(now); Busy.askValues(p.offerCents, p.cents); log(s, "tocou no valor " + money(p.cents)); logText(s, p.text == null || p.text.isEmpty() ? String.join(" \n ", lines) : p.text); remember(p.cents, p.km, p.text == null || p.text.isEmpty() ? String.join(" \n ", lines) : p.text); /* 5.151: fala só quando a corrida começa */ askTapAt = now; noteAsk(s, p.offerCents, p.cents, p.pickupKm, p.km, ter ? "3ª oferta" : "botão"); return; }
            if (p.kind == 3) { accTapKey = p.key; accTapAt = now; accRetried = false; accBox = p.box.clone(); }
            if (p.kind == 3) { Busy.acceptedReal99(now, p.cents); Busy.list99 = Busy.isList99(p.text == null || p.text.isEmpty() ? String.join(" \n ", lines) : p.text); /* 5.206 */ Busy.accepted99(p.text == null || p.text.isEmpty() ? String.join(" \n ", lines) : p.text, now); /* 5.146: destino da corrida pro encaixe */ VoltaCentro.noteAccepted(s, String.join(" \n ", lines), now); log(s, "aceitou sozinho: " + p.why); logText(s, p.text == null || p.text.isEmpty() ? String.join(" \n ", lines) : p.text); sayRide(s, p.cents, p.km, p.text == null || p.text.isEmpty() ? String.join(" \n ", lines) : p.text, p.why, true); return; } // 5.135: "Corrida da 99, R$X, a R$Y o km, pra Z"
            acceptBox = acceptBox(lines, boxes); dialogText = p.text == null || p.text.isEmpty() ? String.join(" \n ", lines) : p.text;
            unreadConfirm = 0; dialogOffer = p.offerCents; dialogKm = p.km; dialogPickup = p.pickupKm; dialogGoneAt = 0; dialogOpenedAt = now; dialogSeenAt = 0; abortLogged = false; dialogTarget = p.cents; dialogStart = p.offerCents > 0 ? Math.round(p.offerCents / 10.0) * 10 : -1; dialogCap = maxAsk(p.offerCents); plusNet = 0; dialogUntil = now + 45000; plusTaps = 0; confirmed = false; incompleteSince = 0; dialogLogged = false; fieldLogged = false; settleUntil = 0; lastValue = -1; stuck = 0; trustRead = false; unreadAfterKeypad = 0;
            Busy.asked99(now); Busy.askValues(p.offerCents, p.cents); // 5.94 (03/12 16:54): abriu o pedido de valor na 99 = o passageiro pode aceitar; trava o Rota já
            lapis2 = false; lapisBox = new Rect(p.box[0], p.box[1], p.box[2], p.box[3]); askTapAt = now; log(s, "tocou no lápis: " + p.why);
            Olhos.noventaENove().postDelayed(() -> { try { nodeDialog(s); } catch (Throwable ignored) { } }, 700);
            // Leituras extras da tela enquanto o diálogo está aberto (a 99 quase não avisa mudanças).
            for (int k = 1; k <= 100; k++) main().postDelayed(() -> { if (dialogActive()) Receipt99Reader.poke(s); }, k == 1 ? 350L : 420L * k); // 5.266: era a cada 800 ms
            final long mineTarget = p.cents, mineUntil = dialogUntil;
            main().postDelayed(() -> { synchronized (Negocia99.class) { if (dialogTarget == mineTarget && dialogUntil == mineUntil && !confirmed) giveUp(s, "a negociação passou de 45 s"); } }, 45500);
        } catch (Throwable t) { log(s, "erro: " + t); }
    }

    /** Diálogo com campo acessível: escreve o valor e confirma. */
    private static void nodeDialog(CopilotService s) {
        if (!dialogActive() || !Receipt99Reader.is99(Olhos.ativo(s))) return;
        AccessibilityNodeInfo root = s.getRootInActiveWindow();
        if (root == null || !Receipt99Reader.is99(root.getPackageName())) return;
        AccessibilityNodeInfo field = find(root, true, null); // 5.266: procura sem segurar a negociação
        synchronized (Negocia99.class) {
        if (dialogTarget <= 0 || confirmed) return;
        if (field == null) { if (!fieldLogged) { fieldLogged = true; log(s, "tela Sua oferta sem campo acessível; usando o +0,5"); } return; }
        Bundle b = new Bundle();
        b.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, Negocia99Policy.input(dialogTarget));
        if (!field.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, b)) { if (!fieldLogged) { fieldLogged = true; log(s, "campo não aceitou o valor; usando o +0,5"); } return; }
        final long want = dialogTarget;
        main().postDelayed(() -> {
            synchronized (Negocia99.class) {
                if (confirmed || dialogTarget != want) return;
                AccessibilityNodeInfo r = s.getRootInActiveWindow();
                AccessibilityNodeInfo ok = r == null ? null : find(r, false, new String[]{"confirmar", "enviar"});
                if (ok != null && ok.performAction(AccessibilityNodeInfo.ACTION_CLICK)) { confirmed = true; dialogTarget = -1; Busy.askValues(dialogOffer, want); log(s, "pediu " + money(want) + " (campo)"); }
            }
        }, 400);
        }
    }

    public static final long TOQUE_ESPERA_MS = 220, LAPIS_DE_NOVO_MS = 1100;
    /** 5.266. Pura: a proposta já foi (o motorista confirmou na mão): "sua oferta foi enviada", "passageiro confirmando". Antes o app ficava até 13 s esperando e perdia a próxima. */
    public static boolean jaEnviada(String t) { return (t.contains("oferta foi enviada") || t.contains("passageiro confirmando")) && !t.contains("confirmar oferta"); }
    /** Pura: o lápis não abriu e a mesma oferta continua na tela: toca de novo, uma vez. */
    public static boolean lapisDeNovo(boolean jaVi, boolean jaTentei, long desde, String t) { return !jaVi && !jaTentei && desde >= LAPIS_DE_NOVO_MS && t.contains("aceitar por") && !t.contains("sua oferta") && !t.contains("escolha uma"); }
    private static boolean lapis2; private static Rect lapisBox;
    /** Diálogo só pela imagem: usa o botão "+" até chegar ao valor e confirma. */
    /** 4.76: lê o valor do campo mesmo quando a leitura troca o "1" por "|" ou ")" (ex.: "rs)o,2" = R$10,2). */
    public static long fieldValue(String t) {
        Matcher m = FIELD.matcher(t.trim());
        if (!m.find()) return -1;
        String lead = m.group(1).isEmpty() ? "" : "1", ints = m.group(2).replace('o', '0'), dec = m.group(3).replace('o', '0');
        if (lead.isEmpty() && ints.isEmpty()) return -1;
        try { return Math.round(Double.parseDouble(lead + ints + "." + dec) * 100); } catch (Exception e) { return -1; }
    }
    /** Valor lido que bate com "início + n × 0,50" (n ≥ 0); senão -1. */
    public static long plausible(long read, long start, long target) {
        if (read <= 0 || start <= 0 || read > target + 1000) return -1;
        long k = Math.round((read - start) / 50.0);
        return k >= 0 && Math.abs(read - (start + 50 * k)) <= 5 ? start + 50 * k : -1;
    }

    /**
     * Diálogo só pela imagem. 4.76: o valor do campo quase sempre sai mal lido, então o app conta os toques:
     * o campo começa no valor do passageiro arredondado (R$10,18 → R$10,2) e cada "+0,5" soma 50 centavos.
     * Quando o valor é lido e bate com a conta, usa o lido (pega toque perdido).
     */
    private static void dialog(CopilotService s, List<String> lines, List<Rect> boxes, long now) {
        if (confirmed) return;
        { String all = Receipt99.normalized(String.join(" ", lines));
          if (jaEnviada(all)) { confirmed = true; dialogTarget = -1; Busy.asked99(now); log(s, "a oferta já foi enviada (na mão): livre para a próxima"); return; }
          if (lapisDeNovo(dialogSeenAt > 0, lapis2, now - dialogOpenedAt, all) && lapisBox != null) { lapis2 = true; boolean perto = false; for (int i = 0; i < lines.size() && i < boxes.size(); i++) { Rect r = boxes.get(i); if (r != null && ACCEPT_ANY.matcher(Receipt99.normalized(lines.get(i))).find() && Math.abs(r.centerY() - lapisBox.centerY()) < Math.max(80, r.height() * 2)) perto = true; } if (!perto) { tap(s, lapisBox); dialogOpenedAt = now; log(s, "o lápis não abriu; tocou de novo"); return; } }
          if (all.contains("sua oferta") || all.contains("confirmar oferta") || all.contains("pedir mais pode")) dialogSeenAt = Math.max(dialogSeenAt, now); else { dialogGoneAt = Math.max(dialogGoneAt, now); if (dialogGoneAt - Math.max(dialogSeenAt, dialogOpenedAt) > 2500) giveUp(s, "a tela Sua oferta fechou"); return; } }
        int plus = -1, minus = -1, ok = -1, keyOk = -1; List<Integer> values = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String t = Receipt99.normalized(lines.get(i)).trim();
            if (i < boxes.size() && boxes.get(i) != null && fieldValue(t) > 0) values.add(i);
            if (t.matches("^[+t]\\s?(r[$s]\\s?)?0?[,.]?5(0)?$")) plus = i;
            if (t.matches("^[-~]\\s?(r[$s]\\s?)?0?[,.]?5(0)?$")) minus = i;
            if (t.contains("confirmar") || t.contains("enviar oferta")) ok = i;
            if (t.equals("ok")) keyOk = i;
        }
        // 4.70: às vezes a 99 abre um teclado numérico por cima do "Confirmar oferta"; o "ok" fecha o teclado.
        // 4.82: teclado numérico da 99 aberto (linhas "1 4 7", "2 5 8 0"... e "ok"): ele empurra o "+0,5" de lugar e os
        // toques caem nas teclas. Fecha o teclado no "ok" antes de qualquer toque e volta a confiar só no valor lido.
        boolean keypad = keyOk >= 0 && keyOk < boxes.size() && boxes.get(keyOk) != null && (keypadDigits(lines) >= 1 || plus < 0);
        if ((keypad || ok < 0) && keyOk >= 0 && keyOk < boxes.size() && boxes.get(keyOk) != null && now >= settleUntil) {
            tap(s, boxes.get(keyOk)); settleUntil = now + 900; trustRead = true; log(s, "fechou o teclado da 99 (ok)"); return;
        }
        if (ok < 0 || ok >= boxes.size() || boxes.get(ok) == null || plus < 0 || plus >= boxes.size() || boxes.get(plus) == null || dialogStart <= 0) {
            if (!dialogLogged) { dialogLogged = true; String raw = Receipt99.normalized(String.join(" ", lines)); log(s, "tela Sua oferta incompleta (+0,5 " + (plus >= 0) + ", confirmar " + (ok >= 0) + "): " + (raw.length() > 400 ? raw.substring(0, 400) : raw)); }
            // 5.21: tela incompleta por mais de 8 s (teclado por cima, botão sumido): solta em vez de prender as ofertas por 45 s
            if (incompleteSince == 0) incompleteSince = now; else if (now - incompleteSince > 8000) giveUp(s, "a tela Sua oferta ficou incompleta por 8 s");
            return;
        }
        incompleteSince = 0;
        if (now < settleUntil) return; // toques anteriores ainda chegando
        long expected = Math.min(dialogStart + 50L * plusNet, dialogCap), current = expected; String how = "contado";
        int best = Integer.MAX_VALUE; long read = -1;
        for (int i : values) { int dy = Math.abs(boxes.get(i).centerY() - boxes.get(plus).centerY()); if (dy < best) { best = dy; read = fieldValue(Receipt99.normalized(lines.get(i))); } }
        long pr = plausible(read, dialogStart, dialogTarget);
        if (trustRead) {
            // depois do teclado a conta dos toques não vale: espera o valor ser lido.
            if (pr <= 0) { if (++unreadAfterKeypad < 4) { settleUntil = now + 700; return; } giveUp(s, "valor ilegível depois do teclado"); return; }
            trustRead = false; unreadAfterKeypad = 0; current = pr; how = "lido"; plusNet = (int) ((pr - dialogStart) / 50);
        } else if (pr > 0) {
            // 5.63: a tela da 99 demora a mostrar os toques: leu R$13,90 quando já estava em R$14,40 e tocou mais 4 vezes (pediu R$15,88
            // com alvo R$15,50). Valor lido diferente do contado só vale se aparecer igual em duas leituras seguidas.
            if (pr != expected && pr != stableRead) { stableRead = pr; settleUntil = now + 500; return; }
            current = pr; how = "lido"; plusNet = (int) ((pr - dialogStart) / 50); unreadConfirm = 0;
        }
        stableRead = -1;
        if (current >= dialogTarget && current <= dialogTarget + 150) {
            // 4.94: só confirma com o valor LIDO na tela. Contando toques ele achou que estava em R$14,10 e a 99 mandou
            // R$11,62 (toques perdidos). Sem leitura, espera a próxima; se não conseguir ler, deixa para você.
            if (!"lido".equals(how)) { if (++unreadConfirm <= 5) { settleUntil = now + 600; return; } giveUp(s, "não conseguiu ler o valor antes de confirmar (contou " + money(current) + ")"); return; }
            long real = dialogOffer > 0 ? dialogOffer + 50L * plusNet : current; tap(s, boxes.get(ok)); confirmed = true; Busy.askValues(dialogOffer, Math.max(real, dialogTarget)); log(s, "pediu " + money(real) + " (" + how + ")"); noteAsk(s, dialogOffer, real, dialogPickup, dialogKm, how); remember(real, dialogKm, dialogText); /* 5.151 */ dialogTarget = -1; return;
        }
        if (plusTaps >= 60) { giveUp(s, "não conseguiu pôr " + money(dialogTarget) + " (na tela " + money(current) + ")"); return; }
        boolean up = current < dialogTarget;
        int btn = up ? plus : minus;
        if (btn < 0 || btn >= boxes.size() || boxes.get(btn) == null) { giveUp(s, "não achou o botão " + (up ? "+0,5" : "-0,5")); return; }
        long gap = up ? dialogTarget - current : current - dialogTarget - 1;
        // 4.85: no máximo 4 toques por vez, e cada toque só sai se a tela "Sua oferta" ainda estiver aberta.
        // Antes, uma rajada de até 23 toques continuava depois que a tela fechava e podia cair no "Aceitar por".
        int n = (int) Math.min(Math.min(4, 60 - plusTaps), Math.max(1, (gap + 49) / 50));
        final Rect p = boxes.get(btn);
        // 5.126 (Eric, 07/12 11:57: aceitou R$6,25 no pico): o "+0,5" fica em cima de onde estava o "Aceitar por". Se a tela "Sua oferta"
        // fecha no meio da rajada, o toque seguinte cai no Aceitar. Nesse caso: um toque por vez, só com leitura da tela de menos de 1 s.
        final boolean danger = true; // 5.132 (Eric, 07/12 17:22: o "+0,5" estava em 930,1120 e a corrida de R$14,44 foi aceita): sempre um toque por vez, com leitura da tela de menos de 1 s
        if (danger) { n = 1; if (System.currentTimeMillis() - now > FRESH_MS) { settleUntil = 0; return; } }
        final long target = dialogTarget; final int step = up ? 1 : -1;
        log(s, "na tela " + money(current) + " (" + how + "), alvo " + money(dialogTarget) + ": " + n + " toque(s) no " + (up ? "+0,5" : "-0,5") + " em " + p.centerX() + "," + p.centerY());
        for (int k = 0; k < n; k++) main().postDelayed(() -> {
            synchronized (Negocia99.class) {
                long t = System.currentTimeMillis();
                if (dialogTarget != target || confirmed || t - dialogSeenAt > (danger ? FRESH_MS : 2500) || dialogGoneAt > dialogSeenAt) { if (!abortLogged) { abortLogged = true; log(s, "a tela Sua oferta sumiu; parou de tocar"); } return; }
                tap(s, p); plusTaps++; plusNet += step;
            }
        }, 400L * k);
        settleUntil = System.currentTimeMillis() + TOQUE_ESPERA_MS; // 5.266: a próxima foto que vale é a tirada depois do toque aparecer
    }
    /** 5.132 (Eric, 07/12 17:45: "negociou e não falou nada; tem que falar o valor e o destino"). */
    private static String dialogText = "";
    public static volatile String lastAskDest = ""; public static volatile long lastAskAt;
    /** 5.135 (Eric, 07/12 21:01: "não precisa falar o que negociou; só: corrida R$17 a 1,80 pra tal lugar"): aceite e pedido falam igual. */
    /** 5.151 (Eric, 08/12 21:15: "não precisa falar cada negociação; só quando a corrida for efetivamente aceita"): guarda o pedido e fala quando a corrida começa. */
    private static volatile String pendRaw; private static volatile double pendKm; private static volatile long pendAt, pendCents;
    static void remember(long cents, double km, String raw) { pendRaw = raw; pendKm = km; pendCents = cents; pendAt = System.currentTimeMillis(); try { String d = VoltaCentro.destName(raw); lastAskDest = d == null ? "" : d; lastAskAt = pendAt; } catch (Throwable ignored) { } }
    /** Chamado quando a 99 mostra a corrida que começou depois de um pedido do app (o passageiro aceitou). */
    public static void negotiatedStarted(long cents) {
        try { CopilotService s = CopilotService.instance; String raw = pendRaw;
            if (s == null || raw == null || System.currentTimeMillis() - pendAt > 30 * 60_000L) return;
            pendRaw = null; sayRide(s, cents, pendKm, raw, "negociou: o app pediu " + money(pendCents > 0 ? pendCents : cents) + " e o passageiro aceitou", true); } catch (Throwable ignored) { }
    }
    /** 5.159 (Eric, 09/12 05:57): guarda a corrida para o "Dados da corrida" da bolinha; só fala se "Falar a corrida aceita" estiver ligado. */
    static void sayRide(CopilotService s, long cents, double km, String raw, String why, boolean auto) {
        try { String d = VoltaCentro.destName(raw); lastAskDest = d == null ? "" : d; lastAskAt = System.currentTimeMillis();
            Ultima.set(s, "99", cents, km, -1, why, raw, auto); } catch (Throwable ignored) { }
    }
    /** 5.126: faixa vertical [topo, base] do botão "Aceitar por" quando o app tocou no lápis (null = não leu). */
    private static int[] acceptBox;
    public static final long FRESH_MS = 1000;
    static int[] acceptBox(List<String> lines, List<Rect> boxes) {
        int[] u = null;
        for (int i = 0; i < lines.size() && i < boxes.size(); i++) { Rect r = boxes.get(i); if (r != null && ACCEPT_ANY.matcher(Receipt99.normalized(lines.get(i))).find()) { if (u == null) u = new int[]{r.top, r.bottom}; else { u[0] = Math.min(u[0], r.top); u[1] = Math.max(u[1], r.bottom); } } }
        return u;
    }
    /** Pura: um toque na altura y cairia no "Aceitar por" se a tela fechasse? Sem saber onde ele estava, considera que sim. */
    public static boolean underAccept(int y, int[] accept) {
        if (accept == null) return true;
        int cy = (accept[0] + accept[1]) / 2, h = Math.max(0, accept[1] - accept[0]);
        return Math.abs(cy - y) < Math.max(80, h * 2);
    }

    private static long stableRead = -1;
    private static AccessibilityNodeInfo find(AccessibilityNodeInfo n, boolean editable, String[] words) {
        if (n == null) return null;
        if (editable && n.isEditable()) return n;
        if (!editable && n.isClickable()) {
            CharSequence t = n.getText(); String v = t == null ? "" : Receipt99.normalized(t.toString());
            for (String w : words) if (v.contains(w)) return n;
        }
        for (int i = 0; i < n.getChildCount(); i++) { AccessibilityNodeInfo f = find(n.getChild(i), editable, words); if (f != null) return f; }
        return null;
    }

    private static void tap(CopilotService s, Rect r) {
        Path p = new Path(); p.moveTo(r.exactCenterX(), r.exactCenterY());
        s.dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(p, 0, 60)).build(), null, null);
    }

    private static String keyOf(List<String> lines) {
        StringBuilder b = new StringBuilder();
        for (String l : lines) { String t = Receipt99.normalized(l); if (t.contains("aceitar por") || t.contains("min (")) b.append(t).append('|'); }
        return b.toString();
    }
    static long cents(String v) { try { return Math.round(Double.parseDouble(v.replace(',', '.')) * 100); } catch (Exception e) { return -1; } }
    static String money(long c) { return String.format(new Locale("pt", "BR"), "R$%.2f", c / 100.0); }
    /** 5.148: o texto da oferta aceita ou negociada vai pro diagnóstico (para ver depois por que passou). */
    private static void logText(CopilotService s, String t) { try { if (t != null && !t.isEmpty()) Trail.log(s.getFilesDir(), "99", "TEXTO DA ACEITA: " + Receipt99.normalized(t).replaceAll("\\s+", " ").substring(0, Math.min(420, Receipt99.normalized(t).replaceAll("\\s+", " ").length()))); } catch (Throwable ignored) { } }
    private static void log(CopilotService s, String m) { try { Trail.log(s == null ? null : s.getFilesDir(), "99 negocia", m); } catch (Throwable ignored) { } }
}
