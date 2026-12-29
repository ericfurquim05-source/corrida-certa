import br.com.corridacerta.*;
import java.util.*;
/** 5.259 (Eric, 28/12 23:01): Uber escreveu "Chácara das Pedras" e era Morro Santana; "Alto Petrópolis" virou "Petrópolis"; a resposta mudava a cada leitura. */
public class NaoVai5259Test {
    static int n; static void ok(boolean b, String m) { n++; if (!b) throw new AssertionError(m); }
    static LocalPoa.Local L(String s) { return LocalPoa.local(s, null); }
    static String card(String b, double k1, String d, double k2) { return "2 Black Exclusivo R$ 34,03 Est. de R$3,51/km 6 min • " + k1 + " km " + b + ", Porto Alegre 4,95 (961) 15 minutos • " + k2 + " km " + d + ", Porto Alegre Aceitar"; }
    public static void main(String[] z) throws Exception {
        LocalPoa.load(new java.io.FileInputStream("apktool/assets/mapa_poa.tsv"));
        // a corrida de R$34,03
        LocalPoa.Local a = LocalPoa.destinoDe(card("Rua Antônio Carlos Berta, Vila Ipiranga", 2.2, "Av. Protásio Alves, Chácara das Pedras", 7.5)); System.out.println(a.dito());
        ok(a.nivel == LocalPoa.PERIGO && a.escrito.equals("Chácara das Pedras"), "Chácara das Pedras a 7,5 km não é a Chácara: " + a.dito());
        a = LocalPoa.destinoDe(card("Rua Antônio Carlos Berta, Vila Ipiranga", 2.2, "Av. Protásio Alves, Petrópolis", 4.2)); ok(a.escrito == null && a.nivel < LocalPoa.PERIGO, "Petrópolis perto confere: " + a.dito());
        a = LocalPoa.destinoDe(card("Rua Antônio Carlos Berta, Vila Ipiranga", 2.2, "Av. Protásio Alves, 1800, Petrópolis", 9.5)); ok(a.escrito == null && a.nivel == LocalPoa.BOM, "com número vale o número: " + a.dito());
        a = LocalPoa.destinoDe(card("Rua Padre Chagas, Moinhos de Vento", 1, "Rua Mostardeiro, Rio Branco", 8)); ok(a.escrito == null, "rua curta não muda");
        int cal = 0, tot = 0; for (double k = 2; k <= 9; k += 0.5) { tot++; a = LocalPoa.destinoDe(card("Rua Padre Chagas, Moinhos de Vento", 1, "Av. Protásio Alves, Petrópolis", k)); if (!a.alerta(22)) cal++; else ok(a.escrito != null || a.talvez != null || a.perto != null, "diz o motivo"); if (k >= 6) ok(a.alerta(22), "Protásio sem número e longe, de noite não passa calada: " + k); } System.out.println("Protásio sem número: calado em " + cal + " de " + tot);
        // Alto Petrópolis
        for (String s : new String[]{"Av. Protásio Alves, Alto Petrópolis, Porto Alegre", "Rua Qualquer Nova, Alto Petrópolis, Porto Alegre", "Rua Qualquer Nova, A1to Petrópolis, Porto Alegre"}) ok(L(s).nivel >= LocalPoa.NAO_SEI && !L(s).dito().startsWith("Petrópolis"), s + ": " + L(s).dito());
        ok(L("Av. Protásio Alves, Alto Petrópolis, Porto Alegre").nome.equals("Morro Santana"), L("Av. Protásio Alves, Alto Petrópolis, Porto Alegre").dito());
        for (String s : new String[]{"Vila Bom Fim", "Jardim Boa Vista", "Parque Petrópolis", "Boa Vista do Norte"}) ok(L("Rua Qualquer Nova, " + s + ", Porto Alegre").nivel >= LocalPoa.NAO_SEI, s + " não é o bairro bom: " + L("Rua Qualquer Nova, " + s + ", Porto Alegre").dito());
        for (String s : LocalPoaNomes.BONS) ok(L("Rua Qualquer Nova, " + s + ", Porto Alegre").nivel == LocalPoa.BOM, s + " continua bom");
        // o cartão real das 22:44: a resposta não pode mudar com nome do mapa
        String real = "22:44 0 imento de arda de val 2 Black My Beach Sports Exclusivo R$ 17,61 Est. de R$2,52/km 9 +R$ 2,75 incluído 6 min • 4.2 km Av. Protásio Alves, Alto Petrópolis, Porto Alegre 4,95 (961) 6 minutos• 2.8 km 9 !(18 Av. Martim Félix Berta, Protásio Alves, Porto Alegre Aceitar X";
        String[] p0 = LocalPoa.pontas(real); for (String extra : new String[]{" Alvorada", " Viamão", " Rossi Caribe Alvorada l", " DPRossi Viamão Alvorada"}) { ok(Arrays.equals(p0, LocalPoa.pontas(real + extra)), "nome do mapa mudou a resposta: " + Arrays.toString(LocalPoa.pontas(real + extra))); ok(LocalPoa.pontas("Alvorada " + real)[0].equals(p0[0]), "antes"); }
        ok(L(p0[0]).nivel == LocalPoa.PERIGO && L(p0[1]).nivel == LocalPoa.PERIGO, "as duas pontas ruins"); ok(LocalPoa.pontas("6 min 2 km Rua Padre Chagas, Moinhos de Vento, Porto Alegre 9 min 4 km Rua Bento, Santa Isabel Viamão Aceitar")[1].contains("viamao"), "Viamão com a vírgula perdida continua valendo");
        // a decisão vem primeiro
        ok(Voz.naoVai("Alerta: destino Mário Quintana").equals("Não vai! Lugar ruim: destino Mário Quintana"), Voz.naoVai("Alerta: destino Mário Quintana")); ok(Voz.naoVai("Alerta: destino que não reconheci").equals("Não vai! Na dúvida, não: destino que não reconheci"), Voz.naoVai("Alerta: destino que não reconheci")); ok(Voz.naoVai("Alerta no 99: destino Partenon").equals("Não vai no 99, Lugar ruim: destino Partenon"), Voz.naoVai("Alerta no 99: destino Partenon")); ok(Voz.naoVai("Achei o bairro: X, perigo").startsWith("Achei"), "o resto fica igual");
        ok(UberReader.fraseAceitou("Alerta: destino Mário Quintana", 3403, 3403, 9000).equals("Atenção! Tu aceitou corrida pra lugar ruim: destino Mário Quintana. Ainda dá pra cancelar"), "aceitou"); ok(UberReader.fraseAceitou("Alerta: x", 3403, 1100, 9000) == null && UberReader.fraseAceitou("Alerta: x", 3403, 3403, 200_000) == null, "outra corrida");
        System.out.println("ok 5.259: " + n);
    }
    static final class LocalPoaNomes { static final String[] BONS = "Auxiliadora;Bela Vista;Boa Vista;Bom Fim;Chácara das Pedras;Higienópolis;Independência;Jardim Europa;Menino Deus;Moinhos de Vento;Mont'Serrat;Petrópolis;Praia de Belas;Rio Branco;Santa Cecília;Três Figueiras".split(";"); }
}
