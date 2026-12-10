package br.com.corridacerta;

/**
 * 5.183 (Eric, 10/12 11:56: "corrida longa, de 18 km ou mais, pagando acima de R$1,50 o km rodado, pode aceitar, principalmente no Rota;
 * rodando 330 km por dia a conta fecha mais do que rodar 200 a R$2,10"). Vale no pico também. Local da lista (bairro longe, Estrela,
 * Arroio do Meio, perigoso, área rosa) continua pedindo R$2,80/km, porque a volta seria vazia.
 */
public final class Longa {
    private Longa() {}
    public static final double KM = 18.0; public static final long RATE_CENTS = 150;
    /** Pura: corrida longa (busca + viagem ≥ 18 km) pagando pelo menos R$1,50 por km rodado. */
    /** Destino fora da lista (bairro longe, perigoso, mercado, área rosa) e sem piso de bairro longe: a volta não é vazia. */
    public static boolean placeOk(String raw) { try { return Alertas.blockReason(raw) == null && VoltaCentro.longeFloor(null, raw) <= 0; } catch (Throwable t) { return false; } }
    public static boolean ok(double kmRodado, long cents) { return kmRodado >= KM - 1e-9 && cents > 0 && cents >= kmRodado * RATE_CENTS - 0.5; }
}
