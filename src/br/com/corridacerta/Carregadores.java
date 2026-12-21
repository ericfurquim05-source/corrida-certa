package br.com.corridacerta;

import java.util.ArrayList;
import java.util.List;

/** 5.231 (Eric, 21/12): lugares de carga que ele quer guardar. Um por linha: "Nome | endereço ou busca | detalhe". Só mostra e abre o mapa. */
public final class Carregadores {
    private Carregadores() {}
    public static final String PREF = "carregadores_v1";
    public static final String DEFAULT = "Esquina do Futuro | Esquina do Futuro, Av. Sertório, Porto Alegre | ~80 kW • R$1,59/kWh em 20/12 • app da 99 • ao lado do Posto Ipiranga e da DPaschoal\n"
            + "BYD | concessionária BYD | R$1,49 a R$1,59/kWh";
    public static final class Lugar { public final String nome, busca, info; Lugar(String n, String b, String i) { nome = n; busca = b; info = i; } }
    /** Pura (testes): linha sem endereço busca pelo nome; linha vazia ou só com barras é ignorada. */
    public static List<Lugar> parse(String raw) {
        List<Lugar> l = new ArrayList<>(); if (raw == null) return l;
        for (String s : raw.split("\n")) {
            String[] p = s.split("\\|", 3); String n = p[0].trim(); if (n.isEmpty()) continue;
            String b = p.length > 1 ? p[1].trim() : "";
            l.add(new Lugar(n, b.isEmpty() ? n : b, p.length > 2 ? p[2].trim() : ""));
        }
        return l;
    }
    public static List<Lugar> lista(android.content.Context c) { return parse(Store.prefs(c).getString(PREF, DEFAULT)); }
    public static android.content.Intent mapa(Lugar l) {
        return new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("geo:0,0?q=" + android.net.Uri.encode(l.busca))).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
    }
}
