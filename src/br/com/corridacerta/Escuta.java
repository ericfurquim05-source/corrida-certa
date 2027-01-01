package br.com.corridacerta;

import android.content.Context;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 5.273 (Eric, 31/12 06:43: "se eu falo, ele não me escuta. Tem que botar um gatilho: comando, religar a internet; comando, fase 2").
 * Ligado nos Ajustes, escuta com a tela acesa e só age no que vem depois da palavra "comando". O que não tem "comando" é jogado fora: não grava, não guarda, não vai para o diagnóstico.
 * 5.283: quem espera a palavra é o Ouvido (dentro do app). O reconhecimento do Google só abre depois do "comando", uma vez, quando a ordem não é uma das frases prontas.
 */
public final class Escuta {
    private Escuta() {}
    public static final String PREF = "escuta_5273"; static boolean ligada(Context c) { try { return Store.prefs(c).getBoolean(PREF, false); } catch (Throwable t) { return false; } }
    private static final java.util.regex.Pattern GATILHO = java.util.regex.Pattern.compile("(?iu)(?<![\\p{L}])(?:comandos?|comandou?|comanda|commando|com mando)(?![\\p{L}])[\\s,.:;!-]*");
    /** Pura: o que vem depois do último "comando" (vazio = só chamou); null = não chamou. */
    public static String depois(String frase) { if (frase == null) return null; java.util.regex.Matcher m = GATILHO.matcher(frase); int f = -1; while (m.find()) f = m.end(); return f < 0 ? null : frase.substring(f).trim(); }
    /** Pura: das versões do que ouviu, as que têm o gatilho, já sem ele. Vazia = não chamou. */
    public static List<String> chamou(List<String> versoes) { ArrayList<String> l = new ArrayList<>(); if (versoes != null) for (String v : versoes) { String d = depois(v); if (d != null) l.add(d); } return l; }

    static volatile String estado = "desligada"; private static boolean chamou;
    /** Chamado pelo relógio do app (3 a 8 s) e quando algo muda. */
    static void confere(final Context c) { if (!ligada(c)) { if (!"desligada".equals(estado)) { estado = "desligada"; Ouvido.para(); if (!Comando.ocupado()) Ouvindo.esconde(); } return; } Olhos.tela().post(() -> { try { confereJa(c); } catch (Throwable t) { estado = "erro: " + t; } }); }
    private static String parado(Context c) {
        if (!ligada(c)) return "desligada"; if (!(c instanceof android.accessibilityservice.AccessibilityService)) return "serviço desligado"; if (!Comando.permitido(c)) return "falta a permissão do microfone";
        try { if (!((android.os.PowerManager) c.getSystemService(Context.POWER_SERVICE)).isInteractive()) return "tela apagada"; if (((android.media.AudioManager) c.getSystemService(Context.AUDIO_SERVICE)).getMode() != android.media.AudioManager.MODE_NORMAL) return "em ligação"; } catch (Throwable ignored) { }
        if (Gravador.calaEscuta()) return "gravando o socorro (use dois toques na bolinha)"; if (Comando.ocupado()) return "ouvindo um comando"; if (Voz.falando()) return "o app está falando"; return null;
    }
    private static void confereJa(Context c) {
        String p = parado(c); if (p != null) { chamou = false; boolean fala = Voz.falando() && !Comando.ocupado() && ligada(c); if (fala) Ouvido.surdo(true); else Ouvido.para(); estado = "parada: " + p; if (!fala && !Comando.ocupado()) Ouvindo.esconde(); if (fala || Comando.ocupado()) volta(c, 300); return; }
        if (!Ouvido.pronto()) chamou = false; Apps.prepara(c); Zap.prepara(c); Ouvido.liga(c); estado = Ouvido.estado(); if (Ouvido.falhou()) { Ouvindo.esconde(); return; } if (chamou) return; if (Ouvido.pronto()) Leitor.confere(c); Ouvindo.mostra(c, Ouvido.pronto() ? Ouvindo.ESCUTANDO : Ouvindo.ABRINDO, null); if (!Ouvido.pronto()) volta(c, 1000);
    }
    private static int fila; /** Uma conferida marcada por vez. */
    static void volta(final Context c, long ms) { if (!ligada(c)) return; final int eu = ++fila; Olhos.tela().postDelayed(() -> { if (eu == fila) try { confereJa(c); } catch (Throwable ignored) { } }, ms); }
    static void pausa() { Ouvido.para(); }
    /** O detector ouviu "comando". Frase pronta: faz na hora. Senão, abre o microfone completo e espera a ordem. */
    static void ouviu(Context c, String o) {
        if (parado(c) != null) return; if (Ouvido.NAO.equals(o)) { Ouvindo.mostra(c, Ouvindo.NAO, null); chamou = false; volta(c, 300); return; } Comando.vibra(c); chamou = Ouvido.ARMOU.equals(o); if (chamou) { Ouvindo.mostra(c, Ouvindo.FALA, null); return; } // amarelo "Escutando": agora é a ordem
        List<String> l = Collections.singletonList(o); int k = o.startsWith(Ouvido.CHAMA) ? Comando.NADA : Comando.entende(l);
        if (k == Comando.NADA) { Comando.continua(c, intencao(o), o); return; } if (k != Comando.SOCORRO && k != Comando.ACEITAR && k != Comando.RECUSAR /* 5.288: "aceitar corrida" escrito na tela seria lido na foto como o botão */) Ouvindo.mostra(c, Ouvindo.FALA, o); Comando.desde = System.currentTimeMillis(); Comando.executa(c, k, l); volta(c, 300);
    }
    /** 5.284 (31/12 16:54:17: "comando, mandar mensagem", ele ditou "te amo" e veio "Não entendi"). Pura: do que se trata a ordem livre? */
    public static int intencao(String o) { String s = " " + (o == null ? "" : o.replace("?", "")) + " "; return s.contains(" áudio ") ? Comando.AUDIO : s.contains(" responder ") ? Comando.RESPONDER : s.matches(".* (?:mandar?|enviar?|mensage(?:m|ns)|escrever) .*") ? Comando.MANDAR : s.contains(" abrir ") ? Comando.ABRIR : s.startsWith(" ir ") ? Comando.IR : Comando.NADA; }
    static org.json.JSONObject diag(Context c) throws org.json.JSONException { return new org.json.JSONObject().put("ligada", ligada(c)).put("estado", estado).put("detector", Ouvido.diag()).put("leitor", Leitor.diag(c)).put("aplicativos_que_abre", Apps.quantos()).put("contatos_na_memoria", Zap.naAgenda()).put("altura_da_voz", Voz.parte(c)).put("voz_comecou_em_ms", Voz.atraso).put("gravar_historico_ms", Grava.demorou()); }
}
