import br.com.corridacerta.*;
import java.io.File;
import java.nio.file.*;
import java.util.*;
/** 5.288 (Eric, 01/01 14:33: "ver se ele está pronto... pra colocar mais gente dentro" e "os comandos podiam aceitar e recusar a corrida"). */
public class Novo5288Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String rd(String f) throws Exception { return new String(Files.readAllBytes(Paths.get(f)), "UTF-8"); }
    static String tudo(File d) throws Exception { StringBuilder b = new StringBuilder(); File[] l = d.listFiles(); if (l != null) for (File f : l) if (f.isFile()) b.append(f.getName()).append(' ').append(new String(Files.readAllBytes(f.toPath()), "UTF-8")).append('\n'); return b.toString(); }
    static void usa(File d, long now) throws Exception {
        Rota77Ledger l = new Rota77Ledger(d); l.importRequestedMorning(); l.importRequestedNov11(); l.fixNight20261205(); l.repairShort20261207(now);
        Rota77Finance f = new Rota77Finance(d, now, 0); f.importRequestedWeek(Rota77Ledger.day(now)); f.importEricNovember13(); f.viagem20261215(); f.zarp20261216(); f.fixGastos20261204(); f.fixDup20261206(); f.fixPessoal20261206(); f.fixOdo20261221(); f.fixKm20261229(); f.fixKm20261230(l); f.fixOdo20261205(); f.fixOdo20261129(); f.fixRent20261129(); f.fix99Period20261129(); f.fixRotaFeeUndo20261201(); f.fixRotaFee20261201(); f.fixEnergy20261126();
        new Receipt99(d).importPrint13(); new Receipt99(d).arruma29(); new Recargas(d).save(); InDrive.seed20261217(d, now); InDrive.seed20261217b(d, now); Online.fix20261218(d, now); new Extras(d).save();
    }
    public static void main(String[] a) throws Exception {
        long now = 1_798_826_400_000L; // 01/01/2027
        // celular novo: começa vazio
        File d = Files.createTempDirectory("novo").toFile(); ok(Novo.decide(d, 0) && Novo.decide(d, 50), "nunca teve o app: novo, e continua novo depois"); File e = Files.createTempDirectory("velho").toFile(); Files.write(new File(e, "rota77_ledger_v3.json").toPath(), "{}".getBytes()); ok(!Novo.decide(e, 0) && !Novo.decide(e, 0), "quem já usa não muda"); File g = Files.createTempDirectory("velho2").toFile(); ok(!Novo.decide(g, 3), "tem ajustes: já usa"); ok(!Novo.temDados(new String[]{"profileInstalled", "motorista_x"}, 0), "arquivo do Android não conta");
        Novo.sim = true; usa(d, now); String t = tudo(d); for (String x : new String[]{"eric", "Eric", "2026-1", "zarp", "61599", "61303", "26718", "Gramado", "Novo Hamburgo", "pasqualini", "albino", "importado", "almoço", "Perfume", "manual_import"}) ok(!t.contains(x), "dado do Eric num celular novo: " + x + "\n" + t.substring(0, Math.min(1500, t.length())));
        ok(new Rota77Finance(d, now, 0).profile(Rota77Ledger.day(now)).optLong("weekly_cents") == 0, "aluguel começa em zero"); ok(new Recargas(d).charges().length() == 0, "sem recargas");
        // o do Eric continua igual
        Novo.sim = false; File h = Files.createTempDirectory("eric").toFile(); usa(h, now); t = tudo(h); ok(t.contains("2026-12-16") && t.contains("Perfume") && new Recargas(h).charges().length() > 10, "no celular dele nada muda");
        ok(rd("apktool/AndroidManifest.xml").contains("br.com.corridacerta.Novo") && rd("java-classes.txt").contains("Novo\n") && rd("java-classes.txt").contains("Aceita\n"), "entra no APK"); ok(rd("src/br/com/corridacerta/Painel.java").contains("if (Novo.faltaAviso(this))"), "aviso antes de usar");

        // aceitar e recusar por voz
        for (String s : new String[]{"aceitar corrida", "aceitar a corrida", "pode aceitar", "Aceita essa aí", "pode aceitar essa aí", "aceitar", "pega essa", "aceitar noventa e nove", "aceitar corrida do rota", "Aceitar corrida da 99."}) ok(Comando.entende(s) == Comando.ACEITAR, s);
        for (String s : new String[]{"recusar corrida", "pode recusar", "recusa essa", "recusar", "pular", "recusar uber", "recusar a corrida da 99"}) ok(Comando.entende(s) == Comando.RECUSAR, s);
        for (String s : new String[]{"não aceitar", "não aceita essa", "aceitar cartão", "ele aceita pix", "aceitar e recusar", "vou aceitar o convite dela", "mandar mensagem para aceitar", "pegar a chave"}) ok(Comando.entende(s) != Comando.ACEITAR && Comando.entende(s) != Comando.RECUSAR, "não é ordem: " + s);
        ok(Aceita.app("aceitar noventa e nove") == Aceita.N99 && Aceita.app("aceitar corrida do rota") == Aceita.ROTA && Aceita.app("recusar uber") == Aceita.UBER && Aceita.app("recusar in drive") == Aceita.INDRIVE && Aceita.app("pode aceitar") == Aceita.QUALQUER, "qual aplicativo");
        ok(Comando.entende("mandar mensagem para a Karina dizendo que pode aceitar") == Comando.MANDAR && Comando.entende("fase dois") == Comando.FASE2 && Comando.entende("religar internet") == Comando.RELIGAR, "os outros comandos continuam");
        // a oferta trocou enquanto ele falava
        Aceita.Vista v1 = Aceita.viu(Aceita.N99, 1500, 6.0, 1000), v1b = Aceita.viu(Aceita.N99, 1500, 6.1, 3000); ok(v1 == v1b, "mesma oferta, leitura um pouco diferente"); ok(!Aceita.trocou(v1, 3500), "é a que ele viu"); Aceita.Vista v2 = Aceita.viu(Aceita.N99, 900, 4.0, 4000); ok(v2 != v1 && Aceita.trocou(v2, 4500), "apareceu outra no meio da fala: não toca"); ok(!Aceita.trocou(v2, 9000), "depois de um tempo é ela mesma"); Aceita.Vista r1 = Aceita.viu(Aceita.ROTA, 2000, 8, 20_000); ok(!Aceita.trocou(r1, 20_500), "primeira oferta, lida atrasada: vale"); ok(Aceita.recente(Aceita.ROTA, 21_000, 1500) && !Aceita.recente(Aceita.N99, 21_000, 5000), "recente");
        // o botão
        List<int[]> bx = Arrays.asList(new int[]{0, 0, 10, 10}, new int[]{5, 50, 90, 70}); ok(Negocia99.botaoAceitar(Arrays.asList("R$ 15,00", "Aceitar por R$ 15,00"), bx)[1] == 50 && Negocia99.botaoAceitar(Arrays.asList("Aceitar", "Aceitar por R$ 15,00"), bx) == null && Negocia99.botaoAceitar(Arrays.asList("R$ 15,00", "6 km"), bx) == null, "um botão só");
        // Uber e inDrive: nunca aceita; frase não aparece na tela
        String ac = rd("src/br/com/corridacerta/Aceita.java"); ok(ac.contains("No Uber é contigo") && ac.contains("No inDrive é contigo") && UberReader.NO_ACCEPT, "aceitar no Uber e no inDrive é só com o dedo"); ok(rd("src/br/com/corridacerta/Escuta.java").contains("k != Comando.ACEITAR && k != Comando.RECUSAR"), "a etiqueta não vira botão");
        // o detector
        List<Double> c = Arrays.asList(1.0, 0.9, 0.9); ok("aceitar corrida".equals(Ouvido.decide(Arrays.asList("comando", "aceitar", "corrida"), c, false)) && Ouvido.decide(Arrays.asList("aceitar", "corrida"), Arrays.asList(1.0, 1.0), false) == null && Ouvido.decide(Arrays.asList("comando", "aceitar", "corrida"), Arrays.asList(1.0, 0.7, 0.9), false).startsWith("?"), "sem \"comando\" não aceita; na dúvida confere");
        ok(!Ouvido.decide(Arrays.asList("comando", "não", "aceitar", "corrida"), Arrays.asList(1.0, 1.0, 1.0, 1.0), false).equals("aceitar corrida"), "não aceitar"); System.out.println("ok 5.288");
    }
}
