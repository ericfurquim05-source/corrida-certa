import br.com.corridacerta.*;
/** 5.248: menos fotos da tela quando não tem oferta, sem perder oferta de 10 s; cartão por cima de outro app. */
public class Bateria5248Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) {
        ok(UberReader.ritmo(60_000, false) == 1800 && UberReader.ritmo(3_000, false) == 800 && UberReader.ritmo(60_000, true) == 800, "ritmo");
        // simula: vigia a cada 0,9 s; oferta de 8 s que aparece em qualquer instante tem que ser lida logo e várias vezes
        for (int ini = 0; ini < 5000; ini += 50) { long ultima = -99999, oferta = -99999; int vezes = 0; long primeira = -1;
            for (long t = 0; t < 20_000; t += UberReader.POLL_MS) { if (t - ultima < UberReader.ritmo(t - oferta, false)) continue; ultima = t; if (t >= ini && t < ini + 8000) { oferta = t; vezes++; if (primeira < 0) primeira = t - ini; } }
            ok(primeira >= 0 && primeira <= 1800 && vezes >= 6, "oferta em " + ini + ": 1ª leitura " + primeira + " ms, " + vezes + " leituras"); }
        // sem oferta: metade das fotos
        int antes = 0, agora = 0; long u1 = -9999, u2 = -9999; for (long t = 0; t < 3_600_000; t += UberReader.POLL_MS) { if (t - u1 >= 800) { u1 = t; antes++; } if (t - u2 >= UberReader.ritmo(-1, false)) { u2 = t; agora++; } } ok(agora <= antes / 2 + 1, antes + " -> " + agora);
        ok(UberReader.desconhecida(1, "Uber Driver") && UberReader.desconhecida(1, null) && UberReader.desconhecida(1, " ") && !UberReader.desconhecida(1, "WhatsApp") && !UberReader.desconhecida(2, null) && !UberReader.desconhecida(3, "") && !UberReader.desconhecida(4, null), "janela");
        System.out.println("ok 5.248 fotos por hora sem oferta: " + antes + " -> " + agora);
    }
}
