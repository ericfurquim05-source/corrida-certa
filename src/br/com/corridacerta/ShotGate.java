package br.com.corridacerta;

/**
 * 4.56: o Android só deixa o serviço tirar um print a cada ~333 ms, somando todos os pedidos do app.
 * Rota 77 e 99 pedem pelo mesmo portão; quem chega cedo demais espera a próxima vez em vez de gerar erro 3.
 */
public final class ShotGate {
    private ShotGate() {}
    static final long GAP_MS = 360;
    private static long last;
    static synchronized boolean take(long uptime) {
        if (last != 0 && uptime - last < GAP_MS && uptime >= last) return false;
        last = uptime; return true;
    }
    static synchronized long waitMs(long uptime) { return Math.max(0, last + GAP_MS - uptime); }
    static synchronized void reset() { last = 0; }
}
