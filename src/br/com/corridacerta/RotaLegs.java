package br.com.corridacerta;

import br.com.corridacerta.core.Offer;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Trechos da oferta do Rota77. A tela mostra a busca só com a distância, ex. "(3,22 km) Av. ...", e a viagem com
 * tempo e distância, ex. "6 min (2,73 km) R. ...". O leitor geral exigia tempo + distância em cada trecho, tratava
 * a oferta como "leitura incompleta" e ainda colocava o total (valor ÷ R$/km) como se fosse a viagem.
 * Aqui os dois trechos entre parênteses são lidos em ordem: busca e depois viagem.
 */
public final class RotaLegs {
    private static final Pattern LEG = Pattern.compile("(?:(\\d{1,3})\\s*min(?:utos?|s)?\\.?\\s*)?\\(\\s*(\\d{1,4}(?:[.,]\\d{1,3})?)\\s*(km|m)\\s*\\)", Pattern.CASE_INSENSITIVE);

    private RotaLegs() {}

    /** Cada item: {minutos ou -1, km}. */
    static List<double[]> legs(List<String> texts) {
        ArrayList<double[]> out = new ArrayList<>();
        if (texts == null) return out;
        StringBuilder all = new StringBuilder();
        for (String t : texts) if (t != null) all.append(t.replaceAll("[\\u00A0\\u2000-\\u200A\\u202F\\u205F\\u3000]", " ")).append('\n');
        Matcher m = LEG.matcher(all);
        while (m.find()) {
            double km;
            try { km = Double.parseDouble(m.group(2).replace(',', '.')); } catch (Exception e) { continue; }
            if ("m".equalsIgnoreCase(m.group(3))) km /= 1000.0;
            double min = m.group(1) == null ? -1 : Integer.parseInt(m.group(1));
            out.add(new double[]{min, km});
        }
        return out;
    }

    /** Corrige a oferta já lida, sem inventar distância: só age com exatamente dois trechos na tela. */
    public static void fix(Offer o, List<String> texts) {
        Alertas.check(o, texts);
        try {
            if (o == null) return;
            List<double[]> legs = legs(texts);
            if (legs.size() != 2) return;
            double pickup = legs.get(0)[1], trip = legs.get(1)[1];
            if (pickup < 0 || trip <= 0 || pickup > 200 || trip > 500) return;
            // Se o Rota77 mostra o R$/km, a soma dos trechos tem que bater com valor ÷ R$/km.
            if (o.platformRsKm > 0 && o.price > 0) {
                double implied = o.price / o.platformRsKm;
                if (Math.abs(implied - (pickup + trip)) / implied > 0.06) return;
            }
            o.pickupKm = pickup;
            o.tripKm = trip;
            double tripMin = legs.get(1)[0] >= 0 ? legs.get(1)[0] : o.tripMin;
            if (tripMin > 0) o.tripMin = tripMin;
            if (legs.get(0)[0] >= 0) o.pickupMin = legs.get(0)[0];
            // O Rota77 não mostra o tempo da busca: estimado pela mesma velocidade média da viagem (só afeta o R$/h exibido).
            else o.pickupMin = o.tripMin > 0 && trip > 0 ? Math.round(pickup * o.tripMin / trip) : 0;
            o.partial = false;
            o.kmCorrected = false;
        } catch (Throwable ignored) {
        }
    }
}
