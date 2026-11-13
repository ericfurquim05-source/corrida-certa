package br.com.corridacerta;

import android.app.Activity;
import android.app.AlertDialog;
import android.text.InputType;
import android.text.method.DigitsKeyListener;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import org.json.JSONObject;

/**
 * Conferência do total do dia do Rota77 com o aplicativo oficial.
 * O total informado substitui as corridas registradas até aquele instante; as finalizadas depois entram sozinhas.
 */
final class RotaTotal {
    private RotaTotal() {}

    /** "149,96", "R$ 1.234,56" ou "149.96" em centavos; -1 se inválido. */
    static long cents(String raw) {
        if (raw == null) return -1;
        String s = raw.replace("R$", "").replace(" ", "").trim();
        if (s.isEmpty()) return -1;
        try {
            if (s.contains(",")) s = s.replace(".", "").replace(',', '.');
            else if (s.matches("[0-9]{1,3}(\\.[0-9]{3})+")) s = s.replace(".", "");
            java.math.BigDecimal v = new java.math.BigDecimal(s).setScale(2, java.math.RoundingMode.HALF_UP);
            return v.signum() < 0 ? -1 : v.movePointRight(2).longValueExact();
        } catch (Exception e) {
            return -1;
        }
    }

    static String money(long cents) { return String.format(Locale.ROOT, "%.2f", cents / 100.0).replace('.', ','); }

    static void edit(final Activity a) {
        try {
            final long now = System.currentTimeMillis();
            final String day = Rota77Ledger.day(now);
            final Rota77Ledger ledger = Rota77App.ledger(a);
            Rota77Finance book = new Rota77Finance(a.getFilesDir(), now, Rota77App.fee(a));
            if (book.covering(day) != null || book.entry(day).has("saved_at")) {
                new AlertDialog.Builder(a).setMessage("O dia de hoje já foi fechado/conferido. Para mudar o valor do Rota use \"Editar outro dia\".").setPositiveButton("Fechar", null).show();
                return;
            }
            JSONObject production = ledger.production(Rota77Finance.time(day), null);
            JSONObject official = ledger.dailyTotal(day), seen = ledger.officialSeen();
            boolean seenToday = seen != null && Rota77Ledger.day(seen.optLong("at")).equals(day);
            int pad = Math.round(20 * a.getResources().getDisplayMetrics().density);
            LinearLayout box = new LinearLayout(a);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(pad, pad / 2, pad, 0);
            TextView info = new TextView(a);
            StringBuilder text = new StringBuilder("Digite o total de hoje que o aplicativo do Rota77 mostra. Ele substitui as corridas registradas até agora; as que terminarem depois entram sozinhas.\n\n");
            text.append("Corridas registradas hoje: R$ ").append(money(production.optLong("counted_cents"))).append(" (").append(production.optInt("count")).append(").");
            if (official != null) text.append("\nTotal conferido: R$ ").append(money(official.optLong("cents"))).append(" às ").append(new SimpleDateFormat("HH:mm", Locale.ROOT).format(new Date(official.optLong("saved_at")))).append(" • depois disso: R$ ").append(money(production.optLong("after_official_cents"))).append(".");
            if (seenToday) text.append("\nO Rota77 mostrava R$ ").append(money(seen.optLong("cents"))).append(" às ").append(new SimpleDateFormat("HH:mm", Locale.ROOT).format(new Date(seen.optLong("at")))).append(" (lido da tela inicial).");
            info.setText(text.toString());
            info.setTextSize(14);
            box.addView(info);
            final EditText value = new EditText(a);
            value.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
            value.setKeyListener(DigitsKeyListener.getInstance("0123456789,."));
            value.setHint("Total do Rota77 hoje (R$)");
            value.setText(money(seenToday ? seen.optLong("cents") : production.optLong("estimated_cents")));
            value.setSelectAllOnFocus(true);
            box.addView(value);
            final CheckBox auto = new CheckBox(a);
            auto.setText("Usar sozinho o valor que o Rota77 mostra na tela inicial");
            auto.setChecked(Store.prefs(a).getBoolean("rota77AutoOfficialTotal", false));
            box.addView(auto);
            new AlertDialog.Builder(a).setTitle("Rota77 • total de hoje").setView(box)
                    .setPositiveButton("Salvar", (d, w) -> {
                        try {
                            long n = cents(value.getText().toString());
                            if (n < 0) throw new IllegalArgumentException("Valor inválido");
                            Store.prefs(a).edit().putBoolean("rota77AutoOfficialTotal", auto.isChecked()).apply();
                            ledger.dailyTotal(day, n, System.currentTimeMillis(), "conferido pelo motorista");
                            Toast.makeText(a, "Total do Rota77 salvo: R$ " + money(n), Toast.LENGTH_SHORT).show();
                            a.recreate();
                        } catch (Exception e) {
                            new AlertDialog.Builder(a).setMessage("Não foi possível salvar: " + e.getMessage()).setPositiveButton("Fechar", null).show();
                        }
                    })
                    .setNeutralButton("Somar só corridas", (d, w) -> {
                        try {
                            Store.prefs(a).edit().putBoolean("rota77AutoOfficialTotal", false).apply();
                            ledger.clearDailyTotal(day);
                            a.recreate();
                        } catch (Exception e) {
                            new AlertDialog.Builder(a).setMessage("Não foi possível alterar: " + e.getMessage()).setPositiveButton("Fechar", null).show();
                        }
                    })
                    .setNegativeButton("Cancelar", null).show();
        } catch (Exception e) {
            new AlertDialog.Builder(a).setMessage("Não foi possível abrir a conferência do Rota77: " + e).setPositiveButton("Fechar", null).show();
        }
    }
}
