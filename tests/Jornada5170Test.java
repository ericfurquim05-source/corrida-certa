import br.com.corridacerta.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

/** 5.170 (Eric, 09/12 21:27–21:55): lista R$2,80 sem X pelo lugar, "Só perto", jornada (conectar/desconectar/reconectar),
 *  ganhos de hoje lidos dos apps, Dados da corrida com ganho líquido, cores azul-marinho e amarelo. */
public class Jornada5170Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String read(String p) throws Exception { return new String(Files.readAllBytes(Paths.get(p)), "UTF-8"); }

    public static void main(String[] a) throws Exception {
        // ---- lista R$2,80: perigoso e destino longe viram "local da lista", sem X só pelo lugar ----
        String far = "Negocia • Dinheiro \n R$28,85 \n 4 min (3,1 km) \n Rua A, 10 - Florestal \n 8 min (15,1 km) \n Rua B, 20 - Campestre, Lajeado \n Aceitar por R$28,85";
        String ex = Alertas.extra280(far, "", VoltaCentro.DEFAULT_LONGE);
        ok(ex != null && ex.contains("Destino longe: Campestre"), "destino longe entra na lista: " + ex);
        ok(Alertas.extra280("Rua X - Restinga, Porto Alegre \n 3 min (1 km)", "Restinga (Porto Alegre)", "") != null, "perigoso entra na lista");
        ok(Alertas.extra280("Rua A - Centro, Lajeado \n 5 min (2 km) \n Rua B - Americano, Lajeado", "", VoltaCentro.DEFAULT_LONGE) == null, "Centro → Americano não é lista");
        Alertas.sim280 = true; VoltaCentro.simDefaults = true;
        ok(Alertas.lista280(null), "lista R$2,80 ligada por padrão");
        ok(VoltaCentro.longeFloor(null, far) == 0, "destino longe não usa mais a regra de tempo E km");
        String br = Alertas.blockReason(far); ok(br != null && br.contains("Destino longe"), "blockReason marca destino longe: " + br);
        ok(Alertas.DEFAULT_RATE_CENTS == 280 && Alertas.DEFAULT_MIN_CENTS == 1000, "R$2,80/km e R$10");
        ok(Alertas.dangerReason("Rua X - Restinga, Porto Alegre") == null, "perigoso não é mais X direto");
        ok(!Alertas.bairroAtNight("Bairro: Santo Antônio"), "bairro de noite não é mais X direto");
        // a conta da lista: R$28,85 em 18,2 km rodados (R$1,59/km) não passa em R$2,80/km; R$52 passa
        List<String> l = new ArrayList<>(Arrays.asList(far.split(" \\n ")));
        List<int[]> b = new ArrayList<>(); for (int i = 0; i < l.size(); i++) b.add(new int[]{0, i * 100, 800, i * 100 + 60});
        Negocia99.peakNow = false; Negocia99.idleNow = false; Negocia99.inTrip = false;
        Negocia99.Plan p = Negocia99.planAll(l, b).get(0);
        Negocia99.Plan m = p.replan(280, 1000);
        ok(m == null || m.kind != 3, "lista: R$1,59/km rodado não é aceito: " + (m == null ? "null" : m.kind + " " + m.why));
        if (m != null && (m.kind == 1 || m.kind == 2)) ok(m.cents >= Math.round(18.2 * 280) - 5, "lista: se pedir, pede R$2,80/km rodado: " + m.cents);
        // Negocia99: o tempo não entra na regra da lista com a 2,80 ligada
        String n = read("src/br/com/corridacerta/Negocia99.java");
        ok(n.contains("if (c.timeAlt != null && !Alertas.lista280()) m = both(c.timeAlt, m);"), "lista = só o km rodado");
        ok(n.contains("Alertas.migrate5170(c);"), "migração para R$2,80 e R$10");

        // ---- Só perto ----
        Filtros.Cfg f = new Filtros.Cfg();
        ok(Filtros.block(f, 9, 30, 9000) == null, "tudo desligado: não bloqueia");
        f.buscaOn = true; f.buscaKm = 3.0;
        ok(Filtros.block(f, 3.5, 8, 1500) != null && Filtros.block(f, 3.5, 8, 1500).contains("busca"), "busca 3,5 km > 3,0");
        ok(Filtros.block(f, 3.0, 8, 1500) == null, "busca 3,0 km passa");
        ok(Filtros.block(f, -1, 8, 1500) == null, "busca não lida não bloqueia");
        f.corridaOn = true; f.corridaKm = 12;
        ok(Filtros.block(f, 1, 13, 1500).contains("corrida"), "corrida 13 km > 12");
        f.valorOn = true; f.valorMax = 3000;
        ok(Filtros.block(f, 1, 5, 3100).contains("valor"), "valor R$31 > R$30");
        ok(Filtros.block(f, 1, 5, 3000) == null, "R$30 passa");
        Filtros.sim = null; ok(Filtros.block(9, 30, 9000) == null, "sem celular: filtros desligados");
        ok(read("src/br/com/corridacerta/Uber.java").contains("Filtros.block(o.pickupKm, o.km(), o.cents)"), "Uber usa os filtros");
        ok(read("src/br/com/corridacerta/Rota77Acceptor.java").contains("Filtros.block(Filtros.buscaNoRota?fl[2]:-1,fl[2]+fl[3],fare)"), "Rota usa os filtros");
        ok(n.contains("Filtros.block(c.pickupKm, c.km,"), "99 usa os filtros");

        // ---- Conectar / desconectar ----
        ok(Conecta.isTarget("Ficar online", true) && Conecta.isTarget("Voltar a ficar online", true) && Conecta.isTarget("CONECTAR", true), "botões de online");
        ok(Conecta.isTarget("FICAR OFFLINE", false) && Conecta.isTarget("Desconectar", false), "botões de offline");
        ok(!Conecta.isTarget("Sair", false) && !Conecta.isTarget("Iniciar", true) && !Conecta.isTarget("Aceitar", true) && !Conecta.isTarget("Cancelar", false), "nunca Sair/Iniciar/Aceitar/Cancelar");
        ok(!Conecta.isTarget("Ficar online", false) && !Conecta.isTarget("Desconectar", true), "não confunde ligar com desligar");
        ok(!Conecta.isTarget("Conectar com o Google e sair da conta", true), "texto longo não é botão");
        ok(Conecta.state("Uber", Arrays.asList("Página inicial", "R$ 76,06", "Você está offline", "Ficar online")) == Conecta.OFF, "Uber offline");
        ok(Conecta.state("Uber", Arrays.asList("Página inicial", "Você está online", "Ficar offline")) == Conecta.ON, "Uber online");
        ok(Conecta.state("Uber", Arrays.asList("Página inicial", "FICAR OFFLINE")) == Conecta.ON, "Uber: botão de ficar offline = está online");
        ok(Conecta.state("99", Arrays.asList("Conecte-se para aceitar corridas", "Conectar")) == Conecta.OFF, "99 offline");
        ok(Conecta.state("99", Arrays.asList("Buscando corridas", "Desconectar")) == Conecta.ON, "99 online");
        ok(Conecta.state("Rota", Arrays.asList("Mapa", "Corridas", "Desconectado", "Conectar")) == Conecta.OFF, "Rota offline");
        ok(Conecta.state("Rota", Arrays.asList("Mapa", "Corridas", "Conectado", "Desconectar", "R$ 50,00")) == Conecta.ON, "Rota online");
        ok(Conecta.state("Rota", Arrays.asList("Mapa", "Corridas")) == Conecta.UNKNOWN, "Rota sem estado");
        ok(Conecta.fallback("Rota") == null, "Rota: nunca toque no escuro");
        String cn = read("src/br/com/corridacerta/Conecta.java");
        ok(cn.contains("!front(s, app)) return;") && cn.contains("fb != null && front(s, app)"), "reconectar/tocar no escuro só com o app na frente");

        // ---- Jornada ----
        ok(Jornada.elapsed(Jornada.ANDAMENTO, 60_000, 1_000, 61_000) == 120_000, "tempo = acumulado + desde o início");
        ok(Jornada.elapsed(Jornada.PAUSADA, 60_000, 1_000, 61_000) == 60_000, "pausada não conta");
        ok(Jornada.hms(3_725_000).equals("1:02:05"), "hms " + Jornada.hms(3_725_000));
        ok(Jornada.curto(125 * 60_000L).equals("2h05") && Jornada.curto(9 * 60_000L).equals("9 min"), "curto");
        long now = 10_000_000;
        ok(Jornada.shouldReconnect(true, true, Conecta.OFF, false, false, false, 0, now), "jornada ativa, app caiu: reconecta");
        ok(!Jornada.shouldReconnect(true, true, Conecta.OFF, true, false, false, 0, now), "em corrida: nunca");
        ok(!Jornada.shouldReconnect(true, true, Conecta.OFF, false, true, false, 0, now), "internet cortada: nunca");
        ok(!Jornada.shouldReconnect(true, true, Conecta.OFF, false, false, true, 0, now), "desligou na mão: não reconecta");
        ok(!Jornada.shouldReconnect(false, true, Conecta.OFF, false, false, false, 0, now), "jornada pausada: não");
        ok(!Jornada.shouldReconnect(true, true, Conecta.OFF, false, false, false, now - 60_000, now), "no máximo 1 vez a cada 3 min");
        ok(Jornada.shouldReconnect(true, true, Conecta.OFF, false, false, false, now - 181_000, now), "depois de 3 min tenta de novo");
        ok(!Jornada.shouldReconnect(true, true, Conecta.UNKNOWN, false, false, false, 0, now), "sem ter certeza do offline: não");
        String j = read("src/br/com/corridacerta/Jornada.java");
        ok(j.contains("Conecta.run(c, false, new String[]{Conecta.N99, Conecta.UBER, Conecta.ROTA}"), "pausar/finalizar desligam os 3 apps");
        ok(j.contains("setAceita(c, false);") && j.contains("setAceita(c, true);"), "pausar desliga o automático; iniciar liga");
        ok(Jornada.rejeitaAgora(), "sem serviço: rejeita (padrão ligado)");
        ok(read("src/br/com/corridacerta/Rota77Acceptor.java").contains("if(depth==0&&!vozAgora&&!Jornada.rejeitaAgora())return null;"), "Rota: auto rejeita desligado não toca em Recusar");
        ok(n.contains("if ((dismissOn || rotaBusy) && "), "99: em corrida o X continua mesmo com auto rejeita desligado");
        ok(read("src/br/com/corridacerta/UberReader.java").contains("d == Uber.REFUSE && !Jornada.rejeitaAgora()"), "Uber: auto rejeita");
        String bm = read("src/br/com/corridacerta/BubbleMenu.java");
        ok(bm.contains("Iniciar jornada") && bm.contains("Pausar jornada") && bm.contains("Finalizar jornada") && bm.contains("Auto Aceita") && bm.contains("Auto Rejeita"), "bolinha com jornada e auto aceita/rejeita");
        String pa = read("src/br/com/corridacerta/Painel.java");
        ok(pa.contains("jornadaCard();") && pa.contains("pertoCard();"), "Início com jornada e Só perto");
        String rr = read("src/br/com/corridacerta/Receipt99Reader.java");
        ok(rr.contains("Jornada.notification(") && rr.contains("Jornada.saw(service, Conecta.N99") && rr.contains("Jornada.clicked("), "reconectar ligado nos eventos");

        // ---- Ganhos de hoje ----
        ok(Ganhos.money("R$ 76,06") == 7606 && Ganhos.money("R$117,16") == 11716 && Ganhos.money("R$ 1.234,50") == 123450, "valores");
        ok(Ganhos.money("R$ 76,06/h") == -1 && Ganhos.money("Ganhe R$ 30") == -1, "só valor sozinho");
        ok(Ganhos.uberHome(Arrays.asList("Página inicial", "R$ 76,06", "Você está online", "Ficar offline")) == 7606, "Uber: R$76,06");
        ok(Ganhos.uberHome(Arrays.asList("UberX", "R$ 22,01", "3 min (1.7 km)", "Aceitar")) == -1, "oferta do Uber não é ganho");
        ok(Ganhos.uberHome(Arrays.asList("Ganhos", "R$ 76,06")) == -1, "sem 'Página inicial' não lê");
        ok(Ganhos.home99(Arrays.asList("R$117,16", "Buscando corridas", "Desconectar")) == 11716, "99: R$117,16");
        ok(Ganhos.home99(Arrays.asList("R$117,16", "R$12,00", "Buscando corridas")) == -1, "99: dois valores = não lê");
        ok(Ganhos.home99(Arrays.asList("R$117,16", "Aceitar por R$12,00")) == -1, "99: oferta não é ganho");
        ok(Ganhos.commit(7606, 7606L, -1, 10) && !Ganhos.commit(7606, null, -1, 10) && !Ganhos.commit(7606, 7500L, -1, 10), "grava só com 2 leituras iguais");
        ok(!Ganhos.commit(7606, 7606L, 7606, 10), "não grava de novo o mesmo");
        ok(!Ganhos.commit(7606, 7606L, -1, 3), "madrugada (antes das 5h) não grava");
        ok(read("src/br/com/corridacerta/UberReader.java").contains("Ganhos.uberSaw(s, labels, now)"), "Uber lido");

        // ---- Dados da corrida ----
        ok(Ultima.offerOf("Negocia • Dinheiro\nR$12,40\n4 min (1,2 km)") == 1240, "valor da oferta");
        Ultima.R r = Ultima.make("99", 1500, 7.5, 20, "negociou", "R$12,40\n4 min (1,2 km)\nRua A - Centro\n10 min (6,3 km)\nRua B - Moinhos, Lajeado", false, 1000);
        ok(r.offerCents == 1240 && r.cents == 1500, "oferta R$12,40, valor R$15,00");
        ok(r.net(1.10) == 1500 - 825, "ganho líquido = valor - km x custo: " + r.net(1.10));
        ok(r.net(Double.NaN) == Long.MIN_VALUE, "sem custo do carro: sem líquido");
        ok(Math.abs(r.perKm() - 2.0) < 1e-9 && Math.abs(r.perHour() - 45) < 1e-9, "R$/km e R$/hora");
        String u = read("src/br/com/corridacerta/Ultima.java");
        ok(u.contains("\"LÍQUIDO\"") && u.contains("Abrir no Maps") && u.contains("Recolher") && u.contains("PREF_LAST"), "cartão igual ao pedido, guardado");
        ok(read("src/br/com/corridacerta/Rota77Ledger.java").contains("Ultima.started(CopilotService.instance,\"Rota 77\"") && read("src/br/com/corridacerta/Busy.java").contains("Ultima.started(CopilotService.instance, \"99\"") && read("src/br/com/corridacerta/Uber.java").contains("Ultima.started(s, \"Uber\""), "aceite na mão entra no Dados da corrida");

        // ---- cores ----
        ok(Tema.BG == 0xff0b1322 && Tema.GOLD == 0xfffacc15 && Tema.ON_GOLD == Tema.BG, "azul-marinho e amarelo");
        String jc = read("java-classes.txt");
        for (String c : new String[]{"Filtros", "Conecta", "Jornada", "Ganhos"}) ok(jc.contains("\n" + c), c + " no APK");
        System.out.println("ok");
    }
}
