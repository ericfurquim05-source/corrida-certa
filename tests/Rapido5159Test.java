import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.159 (Eric, 09/12 05:57 e 06:03): bolinha menor, sem lançar venda/recarga, "Dados da corrida" no lugar da voz,
 *  religar internet sempre na bolinha, e o app mais rápido para aceitar e recusar (Rota, 99 e Uber). */
public class Rapido5159Test {
    static int n;
    static void ok(boolean c, String m) { if (!c) throw new AssertionError(m); n++; }
    static String src(String f) throws Exception { return new String(Files.readAllBytes(Paths.get(f)), "UTF-8"); }
    public static void main(String[] a) throws Exception {
        // 1) cartão "Dados da corrida": a corrida que perdeu hoje (Rota R$28,52)
        String raw = "Recusar\nR$ 28,52\nR$ 2,01/km\n (6,37 km) R. Antônio Silvestre Arenhart, 180  - Lajeado\n11 min (7,84 km) Rua Eugênio A. Schmidt, 150 - Universitário, Lajeado\nAceitar (10)";
        Ultima.R r = Ultima.make("Rota 77", 2852, 2852 / 100.0 / 2.01, 20, "tempo: 20 min, R$1,43/min (pede R$22,00)", raw, true, 1000L);
        ok(r.cents == 2852 && Math.abs(r.km - 14.19) < 0.05, "km da corrida " + r.km);
        ok(Math.abs(r.perKm() - 2.01) < 0.01, "R$/km " + r.perKm());
        ok(Math.abs(r.perHour() - 85.56) < 0.1, "R$/h " + r.perHour());
        ok(r.why.contains("tempo"), "guarda o porquê");
        ok(r.dest.toLowerCase().contains("universit") || r.dest.toLowerCase().contains("eug"), "destino: " + r.dest);
        Ultima.R u = Ultima.make("Uber", 1246, -1, -1, "x", "R$ 12,46\n8 min (5.5 km) Rua Rio de Janeiro, Santo André, Lajeado\n6 minutos (2.9 km) Rua Olavo Bilac, 214, Americano, Lajeado", true, 1000L);
        ok(u.minutes > 0, "Uber: minutos tirados do texto quando não vieram: " + u.minutes);
        ok(Ultima.get(System.currentTimeMillis()) == null, "sem corrida aceita: nada no cartão");
        // 2) bolinha regulável e menor por padrão
        ok(BubbleFace.SIZES[BubbleFace.SIZE_DEFAULT] < 62f, "padrão menor que a de antes (62)");
        ok(BubbleFace.SIZES.length == BubbleFace.SIZE_NAMES.length && BubbleFace.SIZES[BubbleFace.SIZES.length - 1] == 62f, "Grande = a de antes");
        ok(BubbleFace.textSp(62f, "✓") == 20f && BubbleFace.textSp(62f, "12/14") == 16f, "letra igual à de antes na Grande");
        ok(BubbleFace.textSp(38f, "3/6") < 14f && BubbleFace.textSp(38f, "3/6") >= 9f, "letra menor na Mini");
        String ov = src("apktool/smali/br/com/corridacerta/Overlay.smali");
        ok(ov.contains("BubbleFace;->sizeDp(Landroid/content/Context;)F") && !ov.contains("0x42780000    # 62.0f"), "Overlay usa o tamanho do ajuste");
        // 3) menu da bolinha
        String m = src("src/br/com/corridacerta/BubbleMenu.java");
        ok(!m.contains("\"⚡ Lançar recarga\"") && !m.contains("\"🛍 Lançar venda\""), "sem lançar recarga e venda");
        ok(m.contains("\"Dados da corrida\"") && m.contains("\"Bolinha \" + cur[0]"), "Dados da corrida e tamanho no menu");
        ok(m.indexOf("\"Dados da corrida\"") < m.indexOf("Iniciar jornada"), "5.174: Dados da corrida é a primeira ação");
        ok(m.contains("\"Liberar apps\"") && !m.contains("if (cut > 0) box.addView(row("), "liberar sempre na bolinha (5.174: um botão só, em vez de religar/liberar/forçar)");
        // 4) voz da corrida desligada; todos os aceites vão para o cartão
        String u1 = src("src/br/com/corridacerta/Ultima.java");
        ok(u1.contains("getBoolean(PREF_VOZ, true)") && u1.contains("auto && voiceOn(c)"), "5.270: fala só o que o app aceitou");
        for (String f : new String[]{"Rota77Acceptor", "UberReader", "Uber", "Negocia99"}) {
            String s = src("src/br/com/corridacerta/" + f + ".java");
            ok(!s.contains("Voz.corrida(") && !s.contains("Voz.corridaTempo("), f + " não fala a corrida direto");
            ok(s.contains("Ultima.set("), f + " guarda a corrida aceita");
        }
        ok(src("src/br/com/corridacerta/Rota77Acceptor.java").split("Ultima\\.set\\(").length - 1 == 3, "Rota: aceite pela tela, pela imagem e por voz (5.288)");
        ok(src("src/br/com/corridacerta/Painel.java").contains("Ultima.PREF_VOZ") && src("src/br/com/corridacerta/Painel.java").contains("BubbleFace.setSize"), "Ajustes: voz e tamanho");
        // 5) Uber: X do cartão novo fica na linha do Aceitar; nunca toca no aceitar
        int W = 1080, H = 2340;
        List<String> t1 = Arrays.asList("2 UberX", "R$ 8,64", "6 min (4.3 km)", "8 minutos (4.3 km)", "Tenho interesse", "X");
        List<int[]> b1 = Arrays.asList(new int[]{40, 1300, 300, 1360}, new int[]{40, 1400, 400, 1480}, new int[]{40, 1600, 500, 1650}, new int[]{40, 1800, 500, 1850}, new int[]{60, 2050, 820, 2170}, new int[]{900, 2080, 980, 2140});
        int[] p1 = UberReader.xPoint(t1, b1, W, H);
        ok(p1 != null && p1[0] == 940 && p1[1] == 2110, "X ao lado do Tenho interesse: " + Arrays.toString(p1));
        List<String> t2 = Arrays.asList("2 UberX", "R$ 6,88", "8 min (3.5 km)", "5 minutos (3.3 km)", "X", "Aceitar");
        List<int[]> b2 = Arrays.asList(new int[]{40, 1300, 300, 1360}, new int[]{40, 1400, 400, 1480}, new int[]{40, 1600, 500, 1650}, new int[]{40, 1800, 500, 1850}, new int[]{60, 2080, 160, 2140}, new int[]{220, 2050, 1020, 2170});
        int[] p2 = UberReader.xPoint(t2, b2, W, H);
        ok(p2 != null && p2[0] == 110 && p2[1] == 2110, "X à esquerda do Aceitar: " + Arrays.toString(p2));
        List<String> t3 = Arrays.asList("X", "UberX", "R$ 12,46", "8 min (5.5 km)", "6 minutos (2.9 km)", "Aceitar");
        List<int[]> b3 = Arrays.asList(new int[]{960, 1180, 1020, 1240}, new int[]{40, 1300, 300, 1360}, new int[]{40, 1400, 400, 1480}, new int[]{40, 1600, 500, 1650}, new int[]{40, 1800, 500, 1850}, new int[]{60, 2050, 1020, 2170});
        int[] p3 = UberReader.xPoint(t3, b3, W, H);
        ok(p3 != null && p3[0] == 990 && p3[1] == 1210, "cartão antigo: X em cima à direita: " + Arrays.toString(p3));
        List<String> t4 = Arrays.asList("UberX", "R$ 12,46", "8 min (5.5 km)", "6 minutos (2.9 km)", "Aceitar");
        List<int[]> b4 = Arrays.asList(new int[]{40, 2080, 300, 2140}, new int[]{40, 1400, 400, 1480}, new int[]{40, 1600, 500, 1650}, new int[]{40, 1800, 500, 1850}, new int[]{60, 2050, 1020, 2170});
        ok(UberReader.xPoint(t4, b4, W, H) == null, "sem X lido e a categoria cai em cima do Aceitar: não toca");
        String ur = src("src/br/com/corridacerta/UberReader.java");
        ok(ur.indexOf("if (!sobre() && !uberVisible(s))") > 0 && ur.contains("cartão por cima de outro app: só avisa, não toca no X") && ur.indexOf("if (!sobre() && !uberVisible(s))") < ur.indexOf("handle(s, f, joined.replace(\" | \", \"\\n\"), acc, xSpot)"), "só age com o Uber na tela (não lê vídeo/print de outro app)");
        ok(ur.contains("if (labels.isEmpty()) { if (uberVisible(s)) ocr(s, now); return; }"), "evento do Uber atrás de outro app não lê a tela");
        ok(UberReader.X_DELAY_MS <= 150 && UberReader.OCR_GAP_MS <= 900, "Uber recusa sem esperar 0,6 s e lê a cada 0,9 s");
        ok(ur.contains("o X não pegou") && !ur.contains("X de novo"), "5.241: Uber toca o X uma vez só");
        // 6) 99: leitura por tempo a cada 1 s (era 3 s) e X com leitura velha pede leitura nova
        ok(src("src/br/com/corridacerta/Shot99.java").contains("POLL_GAP_MS=1000"), "99 lê a cada 1 s");
        ok(src("src/br/com/corridacerta/Negocia99.java").contains("X esperando leitura nova"), "99: X não fica parado com leitura velha");
        // 7) Rota: nada de disco nem janelas da 99 na frente do toque
        String ra = src("src/br/com/corridacerta/Rota77Acceptor.java");
        ok(ra.contains("if(t-w99At<1500)return w99;"), "janelas da 99 olhadas no máximo a cada 1,5 s");
        ok(ra.contains("ms depois de ler a tela"), "diagnóstico mede leitura → toque");
        ok(!Trail.async, "testes gravam a trilha na hora");
        ok(src("src/br/com/corridacerta/Receipt99Reader.java").contains("Trail.async = true"), "no celular a trilha grava em segundo plano");
        ok(src("apktool/res/xml/copilot_service.xml").contains("typeNotificationStateChanged"), "recebe notificação do Rota/99/Uber");
        // 8) registro do Rota: gravar em pedaços dá o mesmo arquivo
        Path dir = Files.createTempDirectory("r5159");
        Rota77Ledger l = new Rota77Ledger(dir.toFile());
        long now = 1_796_806_653_671L;
        for (int i = 0; i < 30; i++) l.observe("80280" + (3000 + i), "recusar r$ 1" + i + ",52 \"aspas\" ç/é", now + i * 60_000L, 1052 + i, -1);
        String id = l.observe("802803029", "recusar r$ 39,52", now + 29 * 60_000L + 500, 1081, -1);
        ok(id.equals(l.observe("802803029", "recusar r$ 39,52", now + 29 * 60_000L + 900, 1081, -1)), "mesma OS, mesma oferta");
        org.json.JSONObject whole = new org.json.JSONObject(l.snapshot().toString()), pieces = new org.json.JSONObject(l.serializeInPieces());
        ok(whole.similar(pieces), "gravação em pedaços igual à inteira");
        System.out.println("ok 5.159 bolinha, dados da corrida e rapidez (" + n + " conferências)");
    }
}
