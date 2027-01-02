package br.com.corridacerta;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 5.293 (revisão do código de 02/01): a 99 só aceitava depois de duas fotos iguais, para uma leitura torta não aceitar corrida ruim. O cartão da 99 traz o próprio R$/km:
 *  quando valor ÷ km lidos dá o R$/km escrito, os três números se confirmam e uma foto basta. Sem essa prova, continuam as duas. */
public final class Certa99 {
    private Certa99() { }
    private static final Pattern POR_KM = /* 5.294: a leitura troca "R$1,91/km" por "RS1,91/km" e "rs191/km"; pode aceitar, porque o número ainda tem que bater com a conta */ Pattern.compile("r[$s]\\s?(\\d{1,2}?)\\s?[,.]?\\s?(\\d{2})\\s*/\\s*km"), RUA = Pattern.compile("\\b(?:rua|r|avenida|av|rodovia|rod|rs|br|travessa|tv|estrada|alameda|praca|largo)\\b\\.?\\s*-?\\s*[a-z0-9]"), PERNA = Pattern.compile("\\d\\s*k?m\\s*\\)");
    /** Pura: uma foto basta? Um cartão só, os dois trechos, os dois endereços (o alerta de lugar perigoso depende deles) e o R$/km escrito batendo com a conta. */
    public static boolean confere(String texto, long cents, double km) { return confere(texto, cents, km, 0); }
    /** 5.294: o R$/km escrito também tem que pagar a regra ("minKm"): um dígito torto no valor ou no km não empurra para dentro uma corrida que o cartão diz que está abaixo. */
    public static boolean confere(String texto, long cents, double km, long minKm) {
        if (texto == null || cents <= 0 || !(km > 0)) return false; String t = Receipt99.normalized(texto); Matcher m = POR_KM.matcher(t); if (!m.find()) return false; double r = Integer.parseInt(m.group(1)) * 100 + Integer.parseInt(m.group(2)); if (m.find() || r < minKm) return false;
        return conta(PERNA, t) == 2 && conta(RUA, t.replaceAll("r[$s]\\s?[\\d,.]+\\s*(?:/\\s*km)?", " ")) >= 2 && Math.abs(cents / km - r) <= 2 + r * 0.015; }
    private static int conta(Pattern p, String t) { int n = 0; Matcher m = p.matcher(t); while (m.find()) n++; return n; }
    /** Pura: o X calculado (sem ler o X na tela) pode ser tocado nessa altura? Nunca em cima do Aceitar, nem dos valores e do lápis que ficam logo abaixo dele. */
    public static boolean xLivre(int y, List<String> lines, List<int[]> boxes, int altura) {
        for (int i = 0; i < lines.size() && i < boxes.size(); i++) { int[] b = boxes.get(i); if (b == null) continue; String t = Receipt99.normalized(lines.get(i)); if ((t.contains("aceit") || t.contains("confirmar") || t.contains("escolher")) && y > b[1] - altura * 0.03 && y < b[3] + altura * 0.08) return false; } return true; }
}
