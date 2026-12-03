import br.com.corridacerta.Rota77Ledger;
public class RotaLivre595Test {
    public static void main(String[] a) {
        long t = 1_000_000_000L;
        if (!Rota77Ledger.tripLive(t, t + 30_000)) throw new AssertionError("viagem na tela há 30 s trava");
        if (Rota77Ledger.tripLive(t, t + 48_000 + 60_000)) throw new AssertionError("18:22:22 -> 18:24:10 não trava mais");
        if (Rota77Ledger.tripLive(0, t)) throw new AssertionError("sem corrida não trava");
        System.out.println("ok 5.95 Rota livre depois da corrida");
    }
}
