import br.com.corridacerta.*;
import java.nio.file.Files;
import java.nio.file.Paths;

/** 5.173 (Eric, 10/12 00:19): Uber avisa só o corridão (R$20+ pagando R$2/km rodado); Iniciar jornada acha os apps (Android 11+). */
public class Corridao5173Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String read(String p) throws Exception { return new String(Files.readAllBytes(Paths.get(p)), "UTF-8"); }
    public static void main(String[] a) throws Exception {
        long min = 1500, rate = 200; // 5.224: o padrão virou R$13 e R$2,80 (Cor5224Test); a regra pura segue a mesma
        ok(UberReader.ALERTA_MIN_DEFAULT == 1000 && UberReader.ALERTA_RATE_DEFAULT == 250, "5.235: padrão R$10 e R$2,50/km");
        ok(UberReader.corridao(3704, 7.24 + 1.5, min, rate), "R$37,04 em 8,7 km: avisa");
        ok(UberReader.corridao(4000, 20.0, min, rate), "R$40 a R$2/km: avisa");
        ok(!UberReader.corridao(1400, 5.0, min, rate), "menos de R$15: não avisa (5.181)");
        ok(UberReader.corridao(1800, 8.5, min, rate), "5.181: R$18 em 8,5 km (R$2,12/km): avisa");
        ok(!UberReader.corridao(3000, 18.0, min, rate), "R$30 a R$1,67/km: não avisa");
        ok(!UberReader.corridao(2500, 0, min, rate), "sem km: não avisa");
        String u = read("src/br/com/corridacerta/UberReader.java");
        ok(u.contains(": \"Uber boa, aceita\")") && u.contains("offerCard(s, o, true, false); notifyGood(s, o, rk0, risco);") && u.contains("FLAG_NOT_TOUCHABLE") && u.contains("if (emCorrida) return;") && u.contains("Filtros.block(o.pickupKm, o.km(), o.cents) != null) { offerCard(s, o, false, false); falaRisco(s, o, cr, key, now); return; }"), "fala só o corridão, nunca em corrida, respeita o Só perto");
        String m = read("apktool/AndroidManifest.xml");
        ok(m.contains("<queries>") && m.contains("com.app99.driver") && m.contains("com.ubercab.driver") && m.contains("br.com.rota77.taxi.drivermachine") && m.contains("android.intent.category.LAUNCHER\"/></intent>"), "manifesto deixa ver a 99, o Uber e o Rota");
        ok(read("src/br/com/corridacerta/Conecta.java").contains("queryIntentActivities(q, 0)"), "abre o app mesmo sem a intent padrão");
        ok(read("src/br/com/corridacerta/Painel.java").contains("corridaoCard();"), "Corridão no Uber no Início");
        String j = read("src/br/com/corridacerta/Jornada.java");
        ok(j.contains("if (abrir(c)) Conecta.run(c, true,") && j.contains("public static final boolean AUTO_LIGAR = false;"), "5.213: não abre nem liga os apps sozinho (era 5.174)");
        ok(!read("src/br/com/corridacerta/Painel.java").contains("Abrir e ligar 99, Uber e Rota ao iniciar"), "5.213: a chave saiu do painel");
        String bm = read("src/br/com/corridacerta/BubbleMenu.java");
        ok(bm.contains("BubbleFace.screenRect()") && bm.contains("WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT"), "5.174: menu pequeno ao lado da bolinha, não tampa a tela");
        ok(Bloqueio.forcarAgora(System.currentTimeMillis() - 60_000, System.currentTimeMillis()) && !Bloqueio.forcarAgora(0, System.currentTimeMillis()) && !Bloqueio.forcarAgora(System.currentTimeMillis() - 4 * 60_000, System.currentTimeMillis()), "5.174: liberar de novo em até 3 min = forçar");
        ok(read("src/br/com/corridacerta/Ultima.java").contains("p.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL") && read("src/br/com/corridacerta/Ultima.java").contains("(int) (380 * d)"), "5.174: Dados da corrida compacto em cima");
        ok(u.contains("if (risco != null && al.lugar) perigo(s, c.toString(), now); else speak(s, c.toString());") && u.contains("Voz.say(s, what, true)") /* 5.190: pela voz do app (20% só para falar; a fala espera a voz iniciar) */, "5.180: corridão vibra e a voz não se perde enquanto inicia");
        String pa = read("src/br/com/corridacerta/Painel.java");
        ok(pa.contains("String[][] ps0 = {{\"Rota\"") && !pa.contains("hero.addView(text(\"Ganhos por plataforma\""), "5.180: ganhos por plataforma lado a lado no topo");
        ok(pa.indexOf("jornadaCard(); //") < pa.indexOf("pertoCard(); //"), "5.180: Só perto desceu (topo é para os números)");
        String rr = read("src/br/com/corridacerta/Receipt99Reader.java");
        ok(rr.contains("UberReader.notified(service)") && u.contains("new long[]{350, 1100, 1900, 2700, 3700, 5000}"), "5.184: notificação do Uber faz ler a tela várias vezes");
        ok(UberReader.boa(1400, 5.2, min, rate), "5.185: R$14 em 5,2 km (R$2,69/km) avisa");
        ok(!UberReader.boa(900, 3.0, min, rate) && !UberReader.boa(1300, 9.4, min, rate), "5.185: R$9 (abaixo de R$10) e R$13 a R$1,38/km não");
        ok(UberReader.boa(1300, 4.0, min, rate) && UberReader.boa(1200, 5.0, min, rate) && !UberReader.boa(1007, 4.7, min, rate), "5.194: R$13 em 4 km e R$12 a R$2,40 falam; R$10,07 a R$2,14/km não");
        ok(!UberReader.boa(1007, 5.0, min, rate) && !UberReader.boa(1206, 6.4, min, rate), "5.192: R$10,07 a R$2,01/km e R$12,06 a R$1,88/km não");
        ok(UberReader.boa(1300, 5.2, min, rate, 260) == false && UberReader.boa(1300, 5.2, min, rate, 210), "5.192: o mínimo da corridinha é ajustável");
        String ur = read("src/br/com/corridacerta/UberReader.java");
        ok(ur.contains("emCorrida = Uber.busyOther(s, now)") && ur.contains("Uber.decide(o, Uber.busyOther(s, now), why)"), "5.192: a próxima corrida do Uber no fim da viagem não é 'em corrida'");
        ok(u.contains("if (destrava(ocrBusy, lendo, now - ocrAt)) { ocrBusy = false;") && u.contains("if (o.km() > 0) offerCard(s, o, false, emCorrida);"), "5.185: leitura destrava e cartão pequeno em todas as ofertas");
        ok(u.contains("if (isUber(e.getPackageName())) poll(s);") && u.contains("NH.postDelayed(this, POLL_MS);") && UberReader.POLL_MS <= 1200 && u.contains("print da tela falhou (código "), "5.186: com o Uber na tela lê a cada 1,2 s e registra falha de print");
        System.out.println("ok 5.173 corridão no Uber e iniciar acha os apps");
    }
}
