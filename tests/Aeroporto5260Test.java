import br.com.corridacerta.*;
import java.util.*;
/** 5.260: print do Eric das 23:20 (Petrópolis → aeroporto, R$24,31) deu "PERIGO: DESTINO ANCHIETA". */
public class Aeroporto5260Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static LocalPoa.Local L(String s) { return LocalPoa.local(s, null); }
    public static void main(String[] z) throws Exception {
        LocalPoa.load(new java.io.FileInputStream("apktool/assets/mapa_poa.tsv")); List<RiscoMetro.Item> R = RiscoMetro.parse(RiscoMetro.DEFAULT);
        for (String mapa : new String[]{"", "Alegre My Beach Sports ", "Aeroporto Internacional Salgado Filho (POA) "}) { String t = mapa + "Electric Exclusivo R$ 24,31 +R$ 5,75 incluído 8 min • 4.3 km Rua Faria Santos, Petrópolis, Porto Alegre ★ 4,78 (2425) Verificado 15 minutos • 9.9 km Aeroporto Internacional de Porto Alegre, Dropoff, São João Aceitar";
            LocalPoa.Local d = LocalPoa.destinoDe(t), b = L(LocalPoa.pontas(t)[0]); ok(d.nivel == LocalPoa.BOM && d.nome.equals("Aeroporto"), "destino: " + d.dito() + " " + Arrays.toString(LocalPoa.pontas(t))); ok(b.nivel == LocalPoa.BOM && b.nome.equals("Petrópolis"), "busca: " + b.dito());
            for (int h : new int[]{14, 23}) { RiscoMetro.Alerta a = RiscoMetro.comRuas(RiscoMetro.alerta(t, R, true, h, false, 0), b, d, h, true); ok(a == null || !a.forte, h + "h sem alerta de lugar: " + (a == null ? "" : a.motivo)); } }
        ok(L("Av. Senador Salgado Filho, 1820, Cecília, Viamão").nivel == LocalPoa.PERIGO, "Salgado Filho de Viamão"); ok(L("Av. Sen. Salgado Filho, 1820, Cecília").nivel >= LocalPoa.NAO_SEI, "sem a cidade"); ok(L("Rua Dona Teodora, 500, Farrapos, Porto Alegre").nivel == LocalPoa.PERIGO, "Farrapos continua"); ok(L("Av. Severo Dullius, 1995, Anchieta, Porto Alegre").alerta(23), "Anchieta, a rua, continua só de dia");
        ok(L("BarraShoppingSul, Porto Alegre").nivel == LocalPoa.DIA && L("Shopping Iguatemi, Porto Alegre").nivel == LocalPoa.DIA, "shopping: de dia pode");
        // médio à noite: avisa, mas não é "não vai"; de dia segue igual; os de assalto continuam alertando
        for (String b : new String[]{"Passo d'Areia", "Cristo Redentor", "São João", "Vila Ipiranga"}) { LocalPoa.Local l = L("Rua Qualquer Nova, " + b + ", Porto Alegre"); RiscoMetro.Alerta a = RiscoMetro.comRuas(null, null, l, 23, true); ok(a != null && !a.forte && a.motivo.equals("destino " + b + " (médio: deixa e sai)"), b + ": " + (a == null ? "" : a.motivo)); ok(UberReader.deDia(a).startsWith("Lugar médio: destino " + b), UberReader.deDia(a)); ok(UberReader.deDia(RiscoMetro.comRuas(null, null, l, 14, true)).startsWith("Agora de dia pode"), "de dia"); }
        for (String b : new String[]{"Centro Histórico", "Floresta", "São Geraldo", "Azenha", "Cidade Baixa", "Santana", "Cavalhada", "Partenon", "Sarandi", "Vila Jardim", "Bom Jesus", "Morro Santana", "Farrapos"}) ok(L("Rua Qualquer Nova, " + b + ", Porto Alegre").alerta(23), b + " de noite continua alerta");
        for (String b : new String[]{"Jardim Lindóia", "Tristeza", "Ipanema", "Vila Assunção"}) ok(!L("Rua Qualquer Nova, " + b + ", Porto Alegre").alerta(23), b);
        // passageiro com muita corrida
        ok(RiscoMetro.passageiro("★ 4,78 (2425) Verificado", 480) == null && RiscoMetro.passageiro("★ 4,78 (45)", 480) != null && RiscoMetro.passageiro("★ 4,55 (2425)", 480) != null && RiscoMetro.passageiro("★ 4,95 (12)", 480) != null, "passageiro"); ok(AlertaApps.passageiro99("4,75 169 corridas", 480) == null && AlertaApps.passageiro99("4,64 189 corridas", 480) != null, "passageiro 99");
        System.out.println("ok 5.260");
    }
}
