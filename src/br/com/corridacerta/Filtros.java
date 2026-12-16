package br.com.corridacerta;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Locale;

/**
 * 5.170 (Eric, 09/12 21:48, olhando o Gentilly): "uma configuração pra quando eu tô cansado, não quero fazer corrida longa,
 * só corrida pertinho, ficar perto de casa". Filtros rápidos, cada um com liga/desliga, todos desligados de início:
 * busca máxima (km até o passageiro), corrida máxima (busca + viagem) e valor máximo. Valem para 99, Rota e Uber.
 */
public final class Filtros {
    private Filtros() {}
    public static final String BUSCA_ON = "f_busca_on", BUSCA_KM = "f_busca_km10", CORRIDA_ON = "f_corrida_on", CORRIDA_KM = "f_corrida_km10", VALOR_ON = "f_valor_on", VALOR_MAX = "f_valor_max";
    public static final int BUSCA_DEFAULT = 30, CORRIDA_DEFAULT = 120, VALOR_DEFAULT = 3000; // 3,0 km; 12,0 km; R$30

    /** Os valores em uso (para testes e para a tela). */
    public static final class Cfg {
        public boolean buscaOn, corridaOn, valorOn; public double buscaKm = BUSCA_DEFAULT / 10.0, corridaKm = CORRIDA_DEFAULT / 10.0; public long valorMax = VALOR_DEFAULT;
    }
    public static volatile Cfg sim; // testes
    public static Cfg cfg(Context c) {
        Cfg f = new Cfg();
        if (c == null) c = CopilotService.instance;
        if (c == null) return sim != null ? sim : f;
        try {
            SharedPreferences p = Store.prefs(c);
            f.buscaOn = p.getBoolean(BUSCA_ON, false); f.buscaKm = p.getInt(BUSCA_KM, BUSCA_DEFAULT) / 10.0;
            f.corridaOn = p.getBoolean(CORRIDA_ON, false); f.corridaKm = p.getInt(CORRIDA_KM, CORRIDA_DEFAULT) / 10.0;
            f.valorOn = p.getBoolean(VALOR_ON, false); f.valorMax = p.getInt(VALOR_MAX, VALOR_DEFAULT);
        } catch (Throwable ignored) { }
        return f;
    }
    /** 5.210 (simulação 02 a 11/12): busca máxima de 3 km no Rota cortava ~R$120/dia (o R$/km do Rota já conta a busca). Vale só na 99 e no Uber. */
    public static volatile boolean buscaNoRota = false;
    public static boolean anyOn(Context c) { Cfg f = cfg(c); return f.buscaOn || f.corridaOn || f.valorOn; }

    /** Pura (testada): motivo para recusar pelos filtros, ou null. pickupKm/totalKm < 0 = não lido (não bloqueia por isso). */
    public static String block(Cfg f, double pickupKm, double totalKm, long cents) {
        if (f == null) return null;
        if (f.buscaOn && pickupKm >= 0 && pickupKm > f.buscaKm + 1e-9) return "só perto: busca " + km(pickupKm) + " km (máx " + km(f.buscaKm) + ")";
        if (f.corridaOn && totalKm > 0 && totalKm > f.corridaKm + 1e-9) return "só perto: corrida " + km(totalKm) + " km (máx " + km(f.corridaKm) + ")";
        if (f.valorOn && cents > 0 && cents > f.valorMax) return "valor acima do máximo (" + money(cents) + ", máx " + money(f.valorMax) + ")";
        return null;
    }
    public static String block(double pickupKm, double totalKm, long cents) { return block(cfg(null), pickupKm, totalKm, cents); }

    static String km(double v) { return String.format(new Locale("pt", "BR"), "%.1f", v); }
    static String money(long c) { return String.format(new Locale("pt", "BR"), "R$%.2f", c / 100.0); }
}
