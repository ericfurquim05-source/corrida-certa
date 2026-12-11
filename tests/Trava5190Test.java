import br.com.corridacerta.*;
public class Trava5190Test {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); }
    public static void main(String[] a) {
        long t = 1_000_000_000L;
        // 11/12 11:40:38 proposta de R$28,60 no Rota; 11:43:46 a 99 de R$12,17 (R$2,97/km) foi recusada: a proposta travava 15 min
        check(Busy.askPending(t, 0, 0, 0, t + 3 * 60_000L), "proposta de 3 min ainda trava (passageiro pode aceitar)");
        check(!Busy.askPending(t, 0, 0, 0, t + 5 * 60_000L + 1), "depois de 5 min a 99 volta");
        check(!Busy.askPending(t, t + 61_000L, 0, 0, t + 2 * 60_000L), "o Rota mostrou outra oferta: a proposta não pegou");
        check(!Busy.askPending(t, 0, t + 1000, 0, t + 60_000L), "Liberar agora solta a trava");
        check(Busy.ASK_WHY.contains("proposta"), "motivo certo no diagnóstico (não 'corrida em andamento')");
        check(Negocia99.xReason(Negocia99.ROTA_WHY + " (" + Busy.ASK_WHY + ")"), "durante a proposta a 99 ainda vai pro X (uma corrida por vez)");
        // voz: 20% só para falar
        check(Voz.target(15) == 3 && Voz.target(25) == 5, "20% do volume");
        check(!Voz.keep(3, 3), "volume igual ao que o app pôs: volta para 0");
        check(Voz.keep(10, 3), "motorista mexeu no volume: não mexe");
        // cartão da 99 e do Rota
        check(Cartao.head("99", Cartao.BOA).startsWith("99 • BOA"), "título 99");
        check(Cartao.head("Rota", Cartao.RUIM).equals("ROTA • RUIM ✗"), "título Rota");
        check(Cartao.line(1217, 4.1).equals("R$ 12,17 • 4,1 km • R$ 2,97/km"), Cartao.line(1217, 4.1));
        check(Cartao.color(Cartao.BOA) != Cartao.color(Cartao.RUIM), "cores");
        check(Cartao.repeat("k", "k", 1000, 0) && !Cartao.repeat("k", "k", 70_000, 0) && !Cartao.repeat("k", "j", 1000, 0), "não repete a mesma oferta");
        System.out.println("ok 5.190 proposta do Rota 5 min, voz 20% e cartão 99/Rota");
    }
}
