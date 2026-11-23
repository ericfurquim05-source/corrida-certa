import br.com.corridacerta.DayTimeline;
import br.com.corridacerta.Insights;
import java.util.*;
import org.json.*;
/** 5.06: melhores horários e sugestões. */
public class Insights506Test {
    static long at(Calendar base, int h, int m) { Calendar c = (Calendar) base.clone(); c.set(Calendar.HOUR_OF_DAY, h); c.set(Calendar.MINUTE, m); return c.getTimeInMillis(); }
    public static void main(String[] a) throws Exception {
        Calendar day = Calendar.getInstance(); day.set(2026, 10, 25, 0, 0, 0); day.set(Calendar.MILLISECOND, 0);
        JSONArray offers = new JSONArray();
        // 06:00–06:20 R$15, 06:30–06:50 R$15 (parado 10 min), 07:50–08:10 R$20 (passa das 8h), 12:00–12:30 R$30 (pausa antes: > 45 min)
        int[][] r = {{6, 0, 6, 20, 1500}, {6, 30, 6, 50, 1500}, {7, 50, 8, 10, 2000}, {12, 0, 12, 30, 3000}};
        for (int[] x : r) offers.put(new JSONObject().put("state", "concluída").put("platform", "99").put("confirmed_at", at(day, x[0], x[1])).put("finished_at", at(day, x[2], x[3])).put("paid_cents", x[4]));
        DayTimeline.Day d = DayTimeline.build(new JSONObject().put("offers", offers), day.getTimeInMillis());
        long[][] h = Insights.hours(Collections.singletonList(d));
        // faixa 05–08: 20+20+10 min de corrida + 10 min parado (06:20–06:30); os 60 min de 06:50 a 07:50 são pausa (> 45 min)
        if (h[0][1] != 60 * 60_000L) throw new AssertionError("tempo 05–08: " + h[0][1] / 60000);
        if (h[0][0] != 1500 + 1500 + 1000) throw new AssertionError("ganho 05–08: " + h[0][0]);
        if (h[1][0] != 1000 || h[1][2] != 0) throw new AssertionError("08–11: metade da corrida, sem início: " + Arrays.toString(h[1]));
        if (h[2][1] != 30 * 60_000L || h[2][0] != 3000) throw new AssertionError("11–14 sem a pausa: " + Arrays.toString(h[2]));
        if (Insights.bandOf(23) != 6 || Insights.bandOf(2) != 6 || Insights.bandOf(5) != 0) throw new AssertionError("madrugada");
        // sugestão de %: até +10% aceita 3 de 6, +20% aceita 1 de 6, +30% aceita 0 de 6
        int[] rs = new int[18]; boolean[] ok = new boolean[18];
        for (int i = 0; i < 6; i++) { rs[i] = 10; ok[i] = i < 3; rs[6 + i] = 20; ok[6 + i] = i < 1; rs[12 + i] = 30; ok[12 + i] = false; }
        int[] s = Insights.suggestRaise(rs, ok);
        if (s == null || s[0] != 10) throw new AssertionError("sugere +10%: " + Arrays.toString(s));
        if (Insights.suggestRaise(new int[5], new boolean[5]) != null) throw new AssertionError("pouco dado");
        if (Insights.suggestMin(1000, 12, 6, 0) != 900) throw new AssertionError("baixa pra 9");
        if (Insights.suggestMin(1000, 12, 6, 2) != -1) throw new AssertionError("33% aceita: mantém");
        if (Insights.suggestMin(1000, 5, 6, 0) != -1) throw new AssertionError("poucas chegaram");
        System.out.println("ok insights 5.06");
    }
}
