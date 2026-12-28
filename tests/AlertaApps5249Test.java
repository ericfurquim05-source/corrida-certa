import br.com.corridacerta.*;
import java.nio.file.*;
import java.util.*;
/** 5.249 (Eric, 28/12 14:43 e 14:47): alerta de perigo também na 99 e no inDrive. */
public class AlertaApps5249Test {
    static int n = 0; static void ok(boolean b, String m) { n++; if (!b) throw new AssertionError(m); }
    static final List<RiscoMetro.Item> R = RiscoMetro.parse(RiscoMetro.DEFAULT);
    static final List<String> CID = Arrays.asList("alvorada", "viamao", "gravatai", "canoas", "esteio", "sapucaia", "cachoeirinha", "guaiba", "eldorado do sul", "nova santa rita", "sao leopoldo", "novo hamburgo");
    static List<String> l(String s) { return Arrays.asList(s.split("\n")); }
    static AlertaApps.Aviso um(String tela, int h) { List<AlertaApps.Oferta> o = AlertaApps.ofertas(l(tela)); ok(o.size() == 1, "uma oferta: " + o.size() + " em " + tela); return AlertaApps.avalia(o.get(0), R, true, h, true); }
    static String ind(String a, String b) { return "Pedido de viagem\n14 min\n5.0 km\nR$ 1,4/km\n~5,0 km\nR$ 8\nPreço justo\nMaria\n4.96\n(300)\n1 min.\nA\n" + a + "\nB\n" + b + "\nPIX\nAceitar por R$ 8\nOfereça sua tarifa\nR$ 9\nR$ 10\nR$ 11"; }
    public static void main(String[] x) throws Exception {
        // o print de verdade do inDrive (28/12 14:46), por texto e por imagem (com o endereço quebrado e o PARTENON escrito no mapa)
        String real = "Pedido de viagem\nTenha cuidado nesse percurso\nR$ 1,4/km\n~5,0 km\nLorrain\n4.86\n(9)\n1 min.\nR$ 8\nPreço justo\nRua Carumbé 337 (Bom Jesus)\nR. Dois, 454 (Jardim Carvalho, Porto Alegre - RS)\nPIX\nAceitar por R$ 8\nOfereça sua tarifa\nR$ 9\nR$ 10\nR$ 11";
        String img = "14:46 99\nOnline\nParque\nPedido de viagem\nGermânia\n14 min\n5.0 km\no Aleg\nUber\nTenha cuidado nesse\npercurso\nPARTENON\n3 min\nR$ 1,4/km ~5,0 km\nLorrain R$ 8 Preço justo\n4.86\n(9)\n1 min.\nA Rua Carumbé 337 (Bom\nJesus)\nB R. Dois, 454 (Jardim\nCarvalho, Porto Alegre - RS)\nPIX\nAceitar por R$ 8\nOfereça sua tarifa\nR$ 9\nR$ 10\nR$ 11";
        for (boolean im : new boolean[]{false, true}) { AlertaApps.Aviso a = AlertaApps.indrive(l(im ? img : real), R, true, 14, im, true);
            ok(a != null && a.lugar && a.lugares.size() == 2 && a.cents == 800 && Math.abs(a.km - 5.7) < 0.1, "inDrive real " + im + (a == null ? "" : a.lugares + " " + a.cents + " " + a.km));
            ok(a.frase.equals("destino Jardim Carvalho e busca Bom Jesus e passageiro com 9 corridas"), "frase inDrive " + im + ": " + a.frase); }
        ok(AlertaApps.indrive(l(real.replace("Bom Jesus", "Bela Vista").replace("Jardim Carvalho", "Petrópolis")), R, true, 14, false, false).frase.contains("inDrive pede cuidado"), "aviso do próprio inDrive");
        ok(AlertaApps.indrive(l(ind("Rua Padre Chagas 30 (Moinhos de Vento)", "Av. Farrapos, 454 (Floresta, Porto Alegre - RS)")), R, true, 14, false, true) == null, "inDrive bom não alerta (Av. Farrapos é rua)");
        ok(AlertaApps.indrive(l(real), R, false, 14, false, true) == null, "fora da Grande POA não fala");
        ok(AlertaApps.indrive(l("Online\nSolicitações\nR$ 8\nRestinga"), R, true, 14, false, true) == null && AlertaApps.indrive(l(real.replace("PIX", "Cheguei")), R, true, 14, false, true) == null, "lista e corrida andando não falam");
        // todos os bairros da lista, na busca e no destino, na 99 (sem e com cidade) e no inDrive
        for (RiscoMetro.Item it : R) { String b = it.nome.replaceAll("\\s*@.*", ""), c = it.cidade == null ? "Porto Alegre" : it.cidade.equals("sapucaia") ? "Sapucaia do Sul" : it.cidade; boolean ec = CID.contains(it.bairro);
            String com = ec ? "Rua das Flores, 120 - Centro, " + b : "Rua das Flores, 120 - " + b + ", " + c, sem = "Rua das Flores, 120, " + b, bom = "Rua Padre Chagas, 300, Moinhos de Vento";
            for (int lado = 0; lado < 2; lado++) for (String e : new String[]{com, sem}) { if (e == sem && it.cidade != null && !it.cidade.equals("porto alegre") && LocalPoa.local("Rua Qualquer, 1, " + b, null).nivel < LocalPoa.NAO_SEI) continue; /* 5.252: "Rio Branco" sem cidade é o de Porto Alegre, não o de Canoas */ String bu = lado == 0 ? e : bom, de = lado == 0 ? bom : e;
                String cab = "Negocia • Nova\nR$14,07\nR$1,30/km\n4,92 • 125 corridas\n", acc = "\nAceitar por R$14,07\nR$14,80\nR$15,10";
                for (String t : new String[]{cab + "(6 min 2,8 km)\n" + bu + "\n(7 min 3,4 km)\n" + de + acc, cab + "6 min (2,8 km)\n" + bu.replace(", ", ",\n") + "\n7 min (3,4 km)\n" + de + acc, cab.toUpperCase() + "(6 min 2,8 km)\n" + bu.toUpperCase() + "\n(7 min 3,4 km)\n" + de.toUpperCase() + acc, "Pop Expresso\nR$14,07\n4,92 • 125 corridas\n(6 min 2,8 km)\n" + bu + "\n(7 min 3,4 km)\n" + de + "\nAceitar\n(17 s)" }) {
                    AlertaApps.Aviso a = um(t, 23); ok(a != null && a.lugar && a.frase.contains((lado == 0 ? "busca " : "destino ") + b) && a.cents == 1407 && Math.abs(a.km - 6.2) < 0.01, "99 " + b + " lado " + lado + ": " + (a == null ? "nada" : a.frase + " " + a.cents + " " + a.km) + "\n" + t);
                    AlertaApps.Aviso d = um(t, 14); ok(d != null || it.noite, "99 de dia " + b); /* 5.252: quase tudo alerta de dia também */ }
                // imagem que lê os dois trechos antes dos endereços: alerta igual, sem dizer o lado
                AlertaApps.Aviso m = um(cab + "(6 min 2,8 km) (7 min 3,4 km)\n" + bu + "\n" + de + acc, 23); ok(m != null && m.frase.contains(b), "99 embaralhada " + b);
                String cb = ec ? "Rua das Flores 120 (" + b + ")" : e == com ? "Rua das Flores 120 (" + b + ", " + c + " - RS)" : "Rua das Flores 120 (" + b + ")", bb = "Rua Padre Chagas 300 (Moinhos de Vento)";
                for (boolean im : new boolean[]{false, true}) { AlertaApps.Aviso a = AlertaApps.indrive(l(ind(lado == 0 ? cb : bb, lado == 0 ? bb : cb)), R, true, 23, im, true); ok(a != null && a.frase.equals((lado == 0 ? "busca " : "destino ") + b), "inDrive " + b + " " + im + " lado " + lado + ": " + (a == null ? "nada" : a.frase)); } } }
        // lista da 99 com várias ofertas (formato real de 26/12): diz de qual é
        List<AlertaApps.Oferta> os = AlertaApps.ofertas(l("Solicitações\nCorridas\nNegocia Nova\nR$8,11\nR$1,30/km\n4,92 125 corridas\n(6 min 2,8 km)\nRua Carlos, 476, Centro\n(7 min 3,4 km)\nRua Oswaldo, 1380, Restinga\nAceitar por R$8,11\nR$8,52\nR$8,76\nNegocia Nova\nR$6,21\nR$1,55/km\n5,00 60 corridas\n(5 min 1,9 km)\nCentro Comercial, R. Coelho Neto, 263 - Petrópolis\n(4 min 2,1 km)\nHospital, Avenida Benjamin, 881 - Centro\nAceitar (19 s)\nIsso é tudo por enquanto"));
        ok(os.size() == 2 && os.get(0).cents == 811 && os.get(1).cents == 621, "duas ofertas: " + os.size() + " " + (os.size() == 2 ? os.get(0).cents + " " + os.get(1).cents : ""));
        AlertaApps.Aviso a0 = AlertaApps.avalia(os.get(0), R, true, 14, true); ok(a0 != null && AlertaApps.avalia(os.get(1), R, true, 14, true) == null, "só a primeira é perigosa");
        ok(AlertaApps.voz("no 99", Arrays.asList(a0), 2).equals("Alerta no 99: a de 8 reais e 11, destino Restinga"), AlertaApps.voz("no 99", Arrays.asList(a0), 2));
        ok(AlertaApps.avalia(os.get(0), R, false, 14, true) == null, "em Lajeado não fala");
        ok(AlertaApps.ofertas(l("Iniciar corrida\nRua A, 10, Restinga\n(7 min 3 km)")).isEmpty() && AlertaApps.ofertas(l("Seus ganhos\nAceitar")).isEmpty(), "corrida andando não é oferta");
        ok(AlertaApps.passageiro99("4,92 • 7 corridas", 480).equals("passageiro com 7 corridas") && AlertaApps.passageiro99("4,92 • 125 corridas", 480) == null, "passageiro da 99");
        ok(um(String.join("\n", AlertaApps.TESTE), 14).frase.equals("destino Rubem Berta"), "botão de teste");
        Map<String, Long> d = new HashMap<>(); ok(AlertaApps.novo(d, "a", 1000, 5000) && !AlertaApps.novo(d, "a", 3000, 5000) && AlertaApps.novo(d, "a", 7000, 5000), "não repete toda hora");
        // ligações: leitura por texto, por imagem, inDrive e o automático da 99
        String b = "src/br/com/corridacerta/"; String r = new String(Files.readAllBytes(Paths.get(b + "Receipt99Reader.java")), "UTF-8"), s = new String(Files.readAllBytes(Paths.get(b + "Shot99.java")), "UTF-8"), g = new String(Files.readAllBytes(Paths.get(b + "Negocia99.java")), "UTF-8"), al = new String(Files.readAllBytes(Paths.get(b + "AlertaApps.java")), "UTF-8");
        ok(r.contains("AlertaApps.tela99(") && r.contains("AlertaApps.event(") && s.contains("AlertaApps.tela99(") && g.contains("AlertaApps.veta("), "ligado"); ok(!al.contains("dispatchGesture") && !al.contains("tapAt(") && al.split("performAction").length == 2, "só um clique: o Pular do inDrive (5.251)");
        System.out.println("ok 5.249: " + n + " conferências");
    }
}
