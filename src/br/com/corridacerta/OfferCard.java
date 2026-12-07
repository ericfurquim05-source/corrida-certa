package br.com.corridacerta;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import br.com.corridacerta.core.Analyzer;
import br.com.corridacerta.core.Offer;
import java.util.Locale;
import org.json.JSONObject;

/**
 * 4.39: cartão compacto da oferta, no formato pedido pelo motorista:
 * cabeçalho "14 min · 6,1 km" e três números grandes (R$/km, R$/hora, Lucro), cada um com uma barrinha de cor.
 * O lucro é o valor da corrida menos a gasolina dos km totais (busca + viagem), com o custo da gasolina de Finanças.
 * A borda do cartão segue o semáforo do R$/km. Sem nota do passageiro.
 */
public final class OfferCard {
    private OfferCard() {}

    static final int PURPLE = 0xff7c3aed;
    static final int GREEN = 0xff16a34a, YELLOW = 0xfffacc15, RED = 0xffdc2626, GREY = 0xff94a3b8, INK = 0xff0f172a, MUTED = 0xff64748b;
    private static double fuelCache = Double.NaN;
    private static long fuelAt;

    /** Gasolina por km (R$) do perfil de custos de Finanças; NaN se não configurado. Lido no máximo a cada 60 s. */
    static double fuelPerKm(Context c) {
        long now = System.currentTimeMillis();
        if (now - fuelAt < 60000 && fuelAt != 0) return fuelCache;
        fuelAt = now;
        try {
            JSONObject p = new Rota77Finance(c.getFilesDir(), now, Rota77App.fee(c)).profile(Rota77Ledger.day(now));
            double km = p.optDouble("tank_km", 0); long cents = p.optLong("tank_cents", 0);
            fuelCache = km > 0 && cents > 0 ? cents / 100.0 / km : Double.NaN;
        } catch (Throwable t) { fuelCache = Double.NaN; }
        return fuelCache;
    }

    /** Lucro da corrida: valor menos gasolina dos km totais. NaN quando falta valor, km ou custo. */
    public static double profit(double price, double totalKm, double fuelPerKm) {
        if (!(price > 0) || !(totalKm > 0) || Double.isNaN(fuelPerKm)) return Double.NaN;
        return price - totalKm * fuelPerKm;
    }
    public static int profitBand(double profit, double price) {
        if (Double.isNaN(profit) || !(price > 0)) return -1;
        double m = profit / price;
        return m >= 0.65 ? 2 : m >= 0.50 ? 1 : 0;
    }
    /** 5.120: R$ por hora de corrida (busca + viagem); NaN se faltar tempo ou valor. */
    public static double perHour(Offer o) { if (o == null) return Double.NaN; double min = o.pickupMin + o.tripMin; return min > 0 && o.price > 0 ? o.price / (min / 60.0) : Double.NaN; }
    /** 5.121 (Eric, 07/12: "cartão roxo"): corrida top = paga o R$/km verde E o R$/hora verde. Só ela fica roxa; o resto que não é ruim fica amarelo. */
    public static boolean top(Offer o, double hourGreen) { double ph = perHour(o); return FareColors.band(o) == 2 && !Double.isNaN(ph) && ph >= hourGreen; }
    /** Cor da borda: roxo (top), amarelo (dá pra pensar), vermelho (ruim), cinza (leitura incompleta). */
    public static int edge(Offer o, double hourGreen) { int band = FareColors.band(o); if (band < 0) return GREY; if (top(o, hourGreen)) return PURPLE; return band == 0 ? RED : YELLOW; }
    public static int hourBand(double perHour, double green, double yellow) {
        if (Double.isNaN(perHour)) return -1;
        return perHour >= green ? 2 : perHour >= yellow ? 1 : 0;
    }
    static int bar(int band) { return band == 2 ? GREEN : band == 1 ? YELLOW : band == 0 ? RED : GREY; }

    public static String money(double v) { return Double.isNaN(v) ? "—" : String.format(new Locale("pt", "BR"), "%.2f", v); }

    /** Preenche o cartão (raiz do Overlay, já sem filhos). */
    public static void fill(LinearLayout root, Context c, Offer o, Analyzer.Result r) {
        float d = c.getResources().getDisplayMetrics().density;
        try { FareColors.load(c); } catch (Throwable ignored) { }
        // 4.42: como no Rota Pro, oferta que não foi lida inteira (valor, km e minutos) não mostra cartão com tracinhos.
        if (!readable(o)) { root.setVisibility(View.GONE); root.removeAllViews(); return; }
        root.setVisibility(View.VISIBLE);
        int band = FareColors.band(o);
        double hgTop = Store.prefs(c).getFloat("hourGreen", 90f);
        boolean isTop = top(o, hgTop);
        int edge = edge(o, hgTop); // 5.121: roxo só para a corrida top
        GradientDrawable outer = new GradientDrawable(); outer.setColor(edge); outer.setCornerRadius(20 * d);
        GradientDrawable inner = new GradientDrawable(); inner.setColor(Color.WHITE); inner.setCornerRadius(17 * d);
        LayerDrawable bg = new LayerDrawable(new Drawable[]{outer, inner});
        bg.setLayerInset(1, Math.round(3 * d), Math.round(3 * d), Math.round(3 * d), Math.round(9 * d));
        root.setBackground(bg);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(Math.round(18 * d), Math.round(12 * d), Math.round(18 * d), Math.round(18 * d));

        double km = o.totalKm(), min = o.pickupMin + o.tripMin;
        LinearLayout head = new LinearLayout(c); head.setOrientation(LinearLayout.HORIZONTAL); head.setGravity(Gravity.CENTER_VERTICAL);
        TextView badge = text(c, isTop ? "TOP" : "77", 13, isTop ? Color.WHITE : INK, true);
        GradientDrawable b = new GradientDrawable(); b.setColor(isTop ? PURPLE : 0xfffacc15); b.setCornerRadius(12 * d); badge.setBackground(b);
        badge.setPadding(Math.round(7 * d), Math.round(2 * d), Math.round(7 * d), Math.round(2 * d));
        if (!"rota77".equals(o.platform)) badge.setText("99".equals(o.platform) ? "99" : o.platform == null ? "?" : o.platform.toUpperCase(Locale.ROOT));
        head.addView(badge);
        String trip = (min > 0 ? Math.round(min) + " min" : "") + (min > 0 && km > 0 ? " · " : "") + (km > 0 ? String.format(new Locale("pt", "BR"), "%.1f km", km) : "");
        TextView tt = text(c, trip.isEmpty() ? "Lendo a corrida…" : trip, 20, INK, true);
        tt.setPadding(Math.round(10 * d), 0, 0, 0);
        head.addView(tt);
        root.addView(head);

        double rate = FareColors.rate(o);
        double perHour = min > 0 && o.price > 0 ? o.price / (min / 60.0) : Double.NaN;
        SharedPreferences p = Store.prefs(c);
        double hg = p.getFloat("hourGreen", 40f), hy = p.getFloat("hourYellow", 30f);
        double lucro = profit(o.price, km, fuelPerKm(c));

        LinearLayout row = new LinearLayout(c); row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, Math.round(6 * d), 0, 0);
        row.addView(column(c, d, "R$/Km", o.partial ? "—" : money(rate), bar(band)));
        row.addView(column(c, d, "R$/Hora", o.partial || Double.isNaN(perHour) ? "—" : String.valueOf(Math.round(perHour)), bar(o.partial ? -1 : hourBand(perHour, hg, hy))));
        row.addView(column(c, d, "Lucro", o.partial ? "—" : money(lucro), bar(o.partial ? -1 : profitBand(lucro, o.price))));
        root.addView(row);
        if (o.marketPickup) { TextView a = text(c, "⚠ Local na sua lista de alertas", 13, 0xffb45309, true); a.setPadding(0, Math.round(4 * d), 0, 0); root.addView(a); }
    }

    /** Oferta lida por inteiro: valor, km totais e minutos totais. */
    public static boolean readable(Offer o) {
        if (o == null) return false;
        double km = o.totalKm(), min = o.pickupMin + o.tripMin;
        return !o.partial && o.price > 0 && km > 0 && km < 400 && min > 0 && min < 600;
    }

    private static LinearLayout column(Context c, float d, String label, String value, int color) {
        LinearLayout col = new LinearLayout(c); col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        col.addView(text(c, label, 14, MUTED, false));
        LinearLayout line = new LinearLayout(c); line.setOrientation(LinearLayout.HORIZONTAL); line.setGravity(Gravity.CENTER_VERTICAL);
        View bar = new View(c);
        GradientDrawable g = new GradientDrawable(); g.setColor(color); g.setCornerRadius(2 * d); bar.setBackground(g);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Math.round(4 * d), Math.round(30 * d)); lp.rightMargin = Math.round(5 * d);
        line.addView(bar, lp);
        TextView v = text(c, value, 30, INK, true); v.setSingleLine(true);
        line.addView(v);
        col.addView(line);
        return col;
    }

    private static TextView text(Context c, String s, float sp, int color, boolean bold) {
        TextView t = new TextView(c); t.setText(s); t.setTextSize(sp * 1.25f); // 5.57: letras maiores t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }
}
