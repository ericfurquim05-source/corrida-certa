package br.com.corridacerta.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import org.junit.Test;

public class InsightsTest {

    private static Offer offer(int hour, double price, double km) {
        Offer o = new Offer();
        o.platform = Offer.UBER;
        Calendar c = Calendar.getInstance();
        c.set(2026, Calendar.NOVEMBER, 2, hour, 15, 0); // segunda-feira
        o.id = c.getTimeInMillis();
        o.price = price;
        o.tripKm = km;
        o.tripMin = km * 2;
        return o;
    }

    @Test
    public void melhorFaixaEPorHora() {
        Analyzer.Rules r = new Analyzer.Rules();
        List<Offer> l = new ArrayList<>();
        for (int i = 0; i < 4; i++) l.add(offer(8, 10, 10));   // R$ 1,00/km
        for (int i = 0; i < 4; i++) l.add(offer(18, 25, 10));  // R$ 2,50/km
        for (int i = 0; i < 2; i++) l.add(offer(19, 30, 10));  // R$ 3,00/km
        l.add(offer(3, 50, 5));                                // isolada: não pode virar "melhor"
        Insights.Bucket[] h = Insights.byHour(l, r);
        assertEquals(4, h[8].n);
        assertEquals(1.0, h[8].rsKm(), 1e-9);
        List<Insights.Window> best = Insights.bestWindows(h, 3, 3);
        assertEquals(18, best.get(0).startHour);
        assertEquals("18h–20h", best.get(0).label());
        for (Insights.Window w : best) assertTrue(w.startHour != 2 && w.startHour != 3);
        Insights.Bucket[] d = Insights.byWeekday(l, r);
        assertEquals(11, d[0].n); // segunda
    }
}
