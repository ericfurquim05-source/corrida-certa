package br.com.corridacerta.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;

import org.junit.Test;

/** Textos reais/típicos das telas de oferta. Números conferidos com o vídeo de referência. */
public class OfferParserTest {

    private static Offer p(String plat, String... t) {
        return OfferParser.parse(plat, Arrays.asList(t));
    }

    private final Analyzer.Rules rules = rules3();

    private static Analyzer.Rules rules3() {
        Analyzer.Rules r = new Analyzer.Rules();
        r.binary = false;
        r.kmGreen = 2.00;
        r.hourGreen = 55;
        r.hourYellow = 40;
        r.smallRidePrice = 0;
        return r;
    }

    @Test
    public void uberViagemLonga() {
        Offer o = p(Offer.UBER, "UberX", "Exclusivo", "R$ 64,04", "R$1,48/km aprox.", "4,88 (1850)", "Verificado",
                "+10% de ganhos Uber Pro", "6 min (2,4 km)", "R. Nazaré, Novo Santos Dumont, Lagoa Santa",
                "57 minutos (41,0 km)", "Rua Iraci Carneiro, 262, Caiçara-Adelaide, Belo Horizonte",
                "Viagem longa (mais de 30 min)", "Selecionar");
        assertNotNull(o);
        Analyzer.Result a = Analyzer.analyze(o, rules);
        assertEquals("1,48", Analyzer.dec(a.rsKm, 2));
        assertEquals("61", Analyzer.dec(a.rsHour, 0));
        assertEquals(4.88, o.rating, 1e-9);
        assertEquals(1850, o.ratingCount);
        assertEquals("UberX", o.category);
        assertEquals(2, o.addresses.size());
        assertEquals(Analyzer.RED, a.verdict); // 1,48/km fica abaixo do amarelo de 1,50 (carro alugado)
    }

    @Test
    public void uberRejeitar() {
        Offer o = p(Offer.UBER, "UberX", "R$ 38,74", "R$1,37/km aprox.", "4,90 (512)", "5 min (2,1 km)",
                "Rua A, Lagoa Santa", "29 minutos (26,1 km)", "Av. B, Vespasiano", "Aceitar");
        Analyzer.Result a = Analyzer.analyze(o, rules);
        assertEquals("1,37", Analyzer.dec(a.rsKm, 2));
        assertEquals("68", Analyzer.dec(a.rsHour, 0));
        assertEquals(Analyzer.RED, a.verdict);
    }

    @Test
    public void uberCurta() {
        Offer o = p(Offer.UBER, "R$ 8,12", "R$1,62/km aprox.", "4,96 (1961)", "5 min (2,6 km)", "7 minutos (2,4 km)", "Aceitar");
        Analyzer.Result a = Analyzer.analyze(o, rules);
        assertEquals("1,62", Analyzer.dec(a.rsKm, 2));
        assertEquals("41", Analyzer.dec(a.rsHour, 0));
        assertEquals(Analyzer.YELLOW, a.verdict);
        Analyzer.Rules bin = new Analyzer.Rules();
        assertEquals(Analyzer.RED, Analyzer.analyze(o, bin).verdict); // corrida pequena (R$ 8,12) a R$ 1,62/km: abaixo de 1,80
    }

    @Test
    public void noveNoveTempoAntes() {
        Offer o = p(Offer.P99, "99Pop", "R$ 18,40", "★ 4,92", "3 min · 1,1 km", "Embarque", "18 min · 7,9 km", "Destino", "Aceitar");
        assertNotNull(o);
        assertEquals(18.40, o.price, 1e-9);
        assertEquals(1.1, o.pickupKm, 1e-9);
        assertEquals(7.9, o.tripKm, 1e-9);
        assertEquals(4.92, o.rating, 1e-9);
        assertEquals("99Pop", o.category);
    }

    @Test
    public void noveNoveKmAntesEMetros() {
        Offer o = p(Offer.P99, "Pop", "R$ 9,80", "800 m (2 min)", "5,2 km (14 min)", "4.95", "Aceitar corrida", "Pagamento em dinheiro");
        assertNotNull(o);
        assertEquals(0.8, o.pickupKm, 1e-9);
        assertEquals(5.2, o.tripKm, 1e-9);
        assertEquals(14, o.tripMin, 1e-9);
        assertEquals(4.95, o.rating, 1e-9);
        assertTrue(o.cash);
    }

    @Test
    public void textosQuebradosEmVariosNos() {
        Offer o = p(Offer.UBER, "R$ 15,31", "4,89 (1605)", "6 min", "(2,4 km)", "Rua Icaro", "15 minutos", "(9,3 km)", "Aceitar");
        assertNotNull(o);
        assertEquals(2.4, o.pickupKm, 1e-9);
        assertEquals(9.3, o.tripKm, 1e-9);
    }

    @Test
    public void horasEBonus() {
        Offer o = p(Offer.UBER, "Comfort", "R$ 120,50", "+R$ 3,00 bônus", "8 min (3,0 km)", "1 h 5 min (60,2 km)", "Aceitar", "4,95 (40)");
        assertNotNull(o);
        assertEquals(120.50, o.price, 1e-9);
        assertEquals(65, o.tripMin, 1e-9);
        assertEquals("Comfort", o.category);
    }

    @Test
    public void passageiroNovoEParada() {
        Offer o = p(Offer.UBER, "R$ 22,00", "3,5 (4)", "4 min (1,0 km)", "10 min (5,0 km)", "Parada", "Aceitar");
        assertTrue(o.newPassenger);
        assertTrue(o.hasStop);
    }

    @Test
    public void inDrive() {
        Offer o = p(Offer.INDRIVE, "R$ 25", "~4 min · 1,5 km", "12 min · 6 km", "Aceitar por R$ 25");
        assertNotNull(o);
        assertEquals(25, o.price, 1e-9);
        assertEquals(6, o.tripKm, 1e-9);
    }

    @Test
    public void palavrasEntreTempoEDistancia() {
        Offer o = p(Offer.UBER, "UberX", "R$ 21,90", "4,93 ★", "6 min de distância (2,4 km)", "Viagem de 15 min (7,3 km)", "Aceitar");
        assertNotNull(o);
        assertEquals(2.4, o.pickupKm, 1e-9);
        assertEquals(6, o.pickupMin, 1e-9);
        assertEquals(7.3, o.tripKm, 1e-9);
        assertEquals(15, o.tripMin, 1e-9);
        Offer n = p(Offer.P99, "99Pop", "R$ 14,20", "Embarque a 4 min (1,3 km)", "Corrida de 12 min · 5,6 km", "Aceitar");
        assertNotNull(n);
        assertEquals(1.3, n.pickupKm, 1e-9);
        assertEquals(5.6, n.tripKm, 1e-9);
    }

    @Test
    public void ofertaRealUberComEspacosEspeciais() {
        // Print real (Lajeado, 05/11/2026): o Uber usa espaço sem quebra (\u00a0)
        Offer o = p(Offer.UBER, "UberX", "R$\u00a019,37", "5,00 (17)", "Verificado", "11\u00a0min (5.7\u00a0km)",
                "R. 25 de Fevereiro, Bom Pastor, Lajeado", "10\u00a0minutos (7.7\u00a0km)", "Rua Dezenove, Lajeado", "Aceitar");
        assertNotNull(o);
        assertEquals(19.37, o.price, 1e-9);
        assertEquals(5.7, o.pickupKm, 1e-9);
        assertEquals(11, o.pickupMin, 1e-9);
        assertEquals(7.7, o.tripKm, 1e-9);
        assertEquals(10, o.tripMin, 1e-9);
        assertEquals(5.0, o.rating, 1e-9);
        assertEquals(17, o.ratingCount);
        Analyzer.Result a = Analyzer.analyze(o, new Analyzer.Rules());
        assertEquals("1,45", Analyzer.dec(a.rsKm, 2));  // 19,37 ÷ 13,4 km → abaixo de 1,60: recusa
        assertEquals(Analyzer.RED, a.verdict);
    }

    @Test
    public void corridaPequena() {
        Analyzer.Rules r = new Analyzer.Rules();
        Offer boa = p(Offer.P99, "99Pop", "R$ 6,50", "2 min · 0,8 km", "6 min · 2,6 km", "Aceitar");     // 6,50 / 3,4 km = 1,91
        assertEquals(Analyzer.GREEN, Analyzer.analyze(boa, r).verdict);
        Offer ruim = p(Offer.P99, "99Pop", "R$ 6,50", "4 min · 1,5 km", "7 min · 2,4 km", "Aceitar");    // 6,50 / 3,9 km = 1,67
        assertEquals(Analyzer.RED, Analyzer.analyze(ruim, r).verdict);
        Offer barata = p(Offer.P99, "99Pop", "R$ 5,50", "1 min · 0,3 km", "4 min · 1,5 km", "Aceitar");  // abaixo de R$ 6
        assertEquals(Analyzer.RED, Analyzer.analyze(barata, r).verdict);
    }

    @Test
    public void corrigeKmPeloRsKmDoApp() {
        // Print real 99 (06/11/2026): R$ 10,03, busca 4,6 km, viagem 3,6 km, a 99 mostra R$1,22/km.
        // O app leu a viagem como 36 km. Agora confere pelo R$/km da própria 99.
        Offer o = p(Offer.P99, "Negocia", "R$10,03", "x1,4", "R$1,22/km", "(9 min 4,6 km) Rua Forquetinha, 417, Igrejinha",
                "(7 min 36 km) Rua Coelho Neto, 688", "Aceitar");
        assertNotNull(o);
        assertEquals(10.03, o.price, 1e-9);
        assertEquals(1.22, o.platformRsKm, 1e-9);
        assertTrue(o.kmCorrected);
        assertEquals(8.2, o.totalKm(), 0.1);
        Analyzer.Result a = Analyzer.analyze(o, new Analyzer.Rules());
        assertEquals("1,22", Analyzer.dec(a.rsKm, 2));
        // sem o R$/km na tela: a trava de velocidade (36 km em 7 min) também corrige
        Offer b = p(Offer.P99, "R$10,03", "(9 min 4,6 km)", "(7 min 36 km)", "Aceitar");
        assertEquals(3.6, b.tripKm, 1e-9);
    }

    @Test
    public void faixasPorValor() {
        Analyzer.Rules r = new Analyzer.Rules();
        // exportação real 06/11: R$ 20,72 em 13,8 km = 1,50/km → corrida maior, agora verde
        Offer a = p(Offer.P99, "R$ 20,72", "(8 min 3,3 km)", "(15 min 10,5 km)", "Aceitar");
        assertEquals(Analyzer.GREEN, Analyzer.analyze(a, r).verdict);
        // R$ 12,40 em 8,0 km = 1,55/km → verde (a partir de R$ 12)
        Offer b = p(Offer.P99, "R$ 12,40", "(5 min 1,8 km)", "(9 min 6,2 km)", "Aceitar");
        assertEquals(Analyzer.GREEN, Analyzer.analyze(b, r).verdict);
        // R$ 11,35 em 9,2 km = 1,23/km → vermelho
        Offer c = p(Offer.P99, "R$ 11,35", "(9 min 4,8 km)", "(7 min 4,4 km)", "Aceitar");
        assertEquals(Analyzer.RED, Analyzer.analyze(c, r).verdict);
        // R$ 10,90 a 1,55/km → vermelho (entre R$ 10 e 12 vale o mínimo normal de 1,60)
        Offer d = p(Offer.P99, "R$ 10,90", "(5 min 2,0 km)", "(9 min 5,0 km)", "Aceitar");
        assertEquals(Analyzer.RED, Analyzer.analyze(d, r).verdict);
    }

    @Test
    public void listaComVariasOfertasNaoMistura() {
        Offer o = p(Offer.P99, "Solicitações (2)", "Negocia", "R$15,19", "R$1,46/km", "(9 min 2,8 km) Rua A, 10", "(19 min 7,6 km) Rua B, 20",
                "Negocia", "R$8,20", "R$0,61/km", "(13 min 10,4 km) Rua C, 30", "(6 min 3,0 km) Rua D, 40", "Aceitar");
        assertNotNull(o);
        assertEquals(15.19, o.price, 1e-9);
        assertEquals(2.8, o.pickupKm, 1e-9);
        assertEquals(7.6, o.tripKm, 1e-9);
    }

    @Test
    public void valorDeCentavosNaoEOferta() {
        assertNull(p(Offer.P99, "R$0,67", "(12 min 9,4 km)", "Aceitar"));
    }

    @Test
    public void leituraIncompletaNaoFicaVerde() {
        Offer o = p(Offer.P99, "R$ 8,20", "(6 min 3,0 km)", "Aceitar"); // sem a busca: daria 2,73/km
        assertTrue(o.partial);
        assertEquals(Analyzer.YELLOW, Analyzer.analyze(o, new Analyzer.Rules()).verdict);
    }

    @Test
    public void telaDeGanhosNaoEOferta() {
        assertNull(p(Offer.UBER, "Ganhos", "R$ 1.864,38", "Hoje", "12 viagens"));
    }

    @Test
    public void pacotes() {
        assertEquals(Offer.UBER, OfferParser.platformFor("com.ubercab.driver"));
        assertEquals(Offer.P99, OfferParser.platformFor("com.app99.driver"));
        assertEquals(Offer.INDRIVE, OfferParser.platformFor("sinet.startup.inDriver"));
        assertNull(OfferParser.platformFor("com.ubercab"));
        assertNull(OfferParser.platformFor("com.whatsapp"));
    }
}
