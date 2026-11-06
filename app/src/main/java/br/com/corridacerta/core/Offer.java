package br.com.corridacerta.core;

import java.util.ArrayList;
import java.util.List;

/** Uma oferta de corrida lida da tela do app do motorista. Java puro (sem Android) para poder ser testado. */
public final class Offer {
    public static final String UBER = "uber";
    public static final String P99 = "99";
    public static final String INDRIVE = "indrive";

    public long id;              // timestamp em ms (também serve de id)
    public String platform;      // uber | 99 | indrive
    public String category;      // UberX, Comfort, 99Pop...
    public double price = Double.NaN;
    public double pickupMin = 0, pickupKm = 0;
    public double tripMin = 0, tripKm = 0;
    public double rating = Double.NaN;
    public int ratingCount = -1;
    public boolean hasStop, newPassenger, cash, longTrip, exclusive, marketPickup;
    public boolean partial;      // só achou um trecho (não sabe a busca)
    public double platformRsKm = Double.NaN; // "R$ 1,22/km" que o próprio app de corrida mostra
    public boolean kmCorrected;  // os km lidos não batiam com o R$/km do app e foram corrigidos
    public List<String> addresses = new ArrayList<>();

    // preenchido depois
    public boolean accepted;

    public double totalKm() { return pickupKm + tripKm; }
    public double totalMin() { return pickupMin + tripMin; }

    public String signature() {
        // sem a busca: ela muda enquanto o carro anda, e a mesma oferta não pode contar duas vezes
        return platform + "|" + Math.round(price * 100) + "|" + Math.round(tripKm * 10);
    }

    public String platformLabel() {
        if (UBER.equals(platform)) return "Uber";
        if (P99.equals(platform)) return "99";
        if (INDRIVE.equals(platform)) return "inDrive";
        return "Outro";
    }
}
