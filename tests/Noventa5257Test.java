import br.com.corridacerta.*;
import java.util.*;
/** 5.257: telas REAIS da 99 em Porto Alegre (diagnóstico 28/12 21:12): "não reconheci", "Algarve", busca errada e lista com botão "Escolher". */
public class Noventa5257Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static final List<RiscoMetro.Item> R = RiscoMetro.parse(RiscoMetro.DEFAULT);
    static String fr(String t, int i, int n, int h) { List<AlertaApps.Oferta> o = AlertaApps.ofertas(Arrays.asList(t)); ok(o.size() == n, "ofertas: " + o.size()); AlertaApps.Aviso a = AlertaApps.avalia(o.get(i), R, true, null, h, false); String b = AlertaApps.bom99(o.get(i), R, null, h, false); return a == null ? b == null ? "calado" : b : a.frase; }
    static void eh(String t, int i, int n, int h, String e) { String f = fr(t, i, n, h); ok(f.equals(e), "esperado [" + e + "] veio [" + f + "]"); }
    public static void main(String[] z) throws Exception {
        LocalPoa.load(new java.io.FileInputStream("apktool/assets/mapa_poa.tsv"));
        eh("gre internacional salgado... dinheiro prioritario r$14,60 4,64 189 corridas perfil essencial s r$2,00 por espera longa incl. 8min (3,4 km) x nao afeta a ta jardim sabara 13 min (6,6 km) 41,7x subway, avenida carlos gomes, 1395 - auxiliadora rua profa. luizinha wiedmann b. fortes, 467, partenon aceitar", 0, 1, 14, "destino Partenon");
        eh("j aeroporto internacional salgado.. porto alegre dinheiro prioritario r$17,67 1,8x r$2,16/km s r$2,34 por espera longa incl. s r$2,27 taxa extra de passageiro incl. 4,88 82 corridas perfil essencial 7 min (2,2 km) esthetic hair, aluguel de impressoras, avenida protasio alves, 3240 12 min (6 km) x aceitar santa ce rua srg. diomar rodrigues moura, 30, cel. aparicio borges al alg", 0, 1, 14, "destino Aparício Borges");
        String c = fr("gre pgto. no app r$21,20 1,1x r$1,58/km s r$2,48 por espera longa incl. 4,88- 166 corridas cartao verif. 3 min (548 m) 21 min (12,8 km) r. antonio carlos berta, 300, boa vista alvora x algarve tentando encontrar mrv porto itapua, avenida sen. salgado filho, 1820 - cecilia raa ieta dacul", 0, 1, 14); ok(c.startsWith("destino ") && !c.contains("Algarve") && !c.contains("busca"), "Viamão: " + c);
        eh("pelago aua ahada pgto. no app rs11,80 11x o r$1,88/km aeroporto internacional salgado... 9 r$2,76 por dirigir entre areas 4,85 132 corrida( ! dcpee cartao yerif. 3 min (408 m) a solicitacao de corrida expirou 13 min (5,9 km) av. assis brasil saida b, shopping lguatemi, salda b, av. joao walig rua gen. neto, 118, moinhos de vento tentando encontrar x .", 0, 1, 14, "99, destino bom: Moinhos de Vento");
        String l4 = "solicitacoes corridas entregas valor pop • nova agendadas ir agora r$15,10 ox1,6 r$1,51/km (8 min 3,4 km) subway, avenida carlos gomes, 1395 - auxiliadora pop• nova (13 min 6,6 km) rua profa. luizinha wiedmann b. fortes, 467, partenon escolher r$17,67 ox1,8 r$2,17/km (7 min 2,2 km) esthetic hair, aluguel de impressoras, avenida protasio alves, 3240 (12 min 6 km) rua srg. diomar rodrigues moura, 30";
        eh(l4, 0, 2, 14, "destino Partenon"); String q = fr(l4, 1, 2, 14); ok(q.contains("destino ") && !q.contains("bom"), "2ª da lista, sem o bairro escrito: " + q); ok(AlertaApps.ofertas(Arrays.asList(l4)).get(0).cents == 1510 && AlertaApps.ofertas(Arrays.asList(l4)).get(1).cents == 1767, "preços da lista");
        String l2 = "solicitacoes corridas entregas valor r$22,80 agendadas (9 min 3 km) rua cacequi, 18 rua cacequi, 18 o1 parada(s) pop • nova (32 min 15,8 km) rua fernao dias, 861, formoza ir agora r$13,60 ox1,3 escolher pop • nova (8 min 3,1 km) rua carlos trein filho, 706, auxiliadora (14 min 6,8 km) rua joanita castro de freitas, 5, farrapos escolher";
        ok(fr(l2, 0, 2, 14).contains("destino ") , "Formosa escrito errado não passa calado: " + fr(l2, 0, 2, 14)); eh(l2, 1, 2, 14, "destino Farrapos");
        ok(AlertaApps.ofertas(Arrays.asList("alterar cidade regras da cidade para servico de transporte 1. ao aceitar uma corrida, siga (7 min 3 km)")).isEmpty(), "tela de trocar cidade não é oferta");
        ok(fr("negocia r$ 9,40 (2 min 499 m) rua mostardeiro, 333, rio branco (9 min 3,8 km) rua padre chagas, 300, moinhos de vento aceitar", 0, 1, 22).equals("99, destino bom: Moinhos de Vento"), "bom à noite");
        AlertaApps.Aviso a = new AlertaApps.Aviso(); a.lugares.add("endereço " + LocalPoa.NAO); ok(AlertaApps.soDuvida(a), "dúvida"); a.lugares.add("Farrapos"); ok(!AlertaApps.soDuvida(a), "perigo conhecido fala na hora");
        // botão grudado, veto e pressa
        List<int[]> bx = Arrays.asList(new int[]{100, 100, 300, 150}, new int[]{100, 900, 580, 960});
        int[] g = Negocia99.botaoGrudado(Arrays.asList("R$9,40", "Aceitar Santa Ce"), bx); ok(g != null && g[0] == 100 && g[2] == 310 && g[1] == 900, "só a palavra aceitar");
        ok(Negocia99.botaoGrudado(Arrays.asList("Aceitar por R$ 9,40", "x"), bx) == null, "aceitar por é outra regra"); ok(Negocia99.botaoGrudado(Arrays.asList("Aceitar", "X Aceitar"), bx) == null, "dois botões: não toca");
        ok(Negocia99.botaoGrudado(Arrays.asList("x", "2. ao aceitar uma corrida, siga a política"), bx) == null, "regras da cidade não é botão");
        List<String> of = Arrays.asList("Pgto. no app", "R$9,40", "R$2,18/km", "2 min (499 m)", "Rua Mostardeiro, 333, Rio Branco", "9 min (3,8 km)", "Rua Padre Chagas, 300, Moinhos de Vento", "X Aceitar Augusta");
        List<int[]> ob = new ArrayList<>(); for (int i = 0; i < of.size(); i++) ob.add(new int[]{50, 100 * i, 850, 100 * i + 60});
        Negocia99.Plan pl = Negocia99.planAll(of, ob).get(0); System.out.println("plano: " + pl.kind + " " + pl.why);
        ok(pl.kind == 0 || pl.box[0] > 50 && pl.box[2] < 850 && pl.box[1] == 700, "caixa do botão grudado");
        List<String> cara = new ArrayList<>(of); cara.set(1, "R$30,00"); Negocia99.Plan pc = Negocia99.planAll(cara, ob).get(0); ok(pc.kind == 3 && pc.box[1] == 700 && pc.box[0] > 50 && pc.box[2] < 850, "aceita no botão grudado: " + pc.kind + " " + pc.why);
        cara.set(7, "x"); pc = Negocia99.planAll(cara, ob).get(0); ok(pc.kind == 0 && pc.why.startsWith("valor fixo dentro da regra, botão Aceitar não achado"), "sem botão só avisa: " + pc.why);
        ok(AlertaApps.motivos99(String.join(" ", of), R, null, 22).isEmpty(), "Augusta do mapa não trava: " + AlertaApps.motivos99(String.join(" ", of), R, null, 22));
        ok(!AlertaApps.motivos99(String.join(" ", of).replace("Moinhos de Vento", "Farrapos").replace("Padre Chagas, 300", "Joanita Castro de Freitas, 5"), R, null, 14).isEmpty(), "Farrapos continua travado");
        ok(!AlertaApps.motivos99("pgto. no app r$9,40 2 min (499 m) 9 min (3,8 km) aceitar", R, null, 14).isEmpty(), "sem endereço não aceita sozinho");
        ok(!AlertaApps.motivos99("pgto. no app r$9,40 2 min (499 m) rua mostardeiro, 333 9 min (3,8 km) rua xpto da silva sauro, 3 aceitar", R, null, 14).isEmpty(), "rua desconhecida não aceita sozinho");
        ok(Negocia99.tarde("a solicitacao de corrida expirou") && !Negocia99.tarde("tentando encontrar x"), "expirou"); ok(Negocia99.listaEscolher(l4) && !Negocia99.listaEscolher("solicitacoes aceitar por r$ 9"), "lista escolher");
        ok(Shot99.intervalo(false, true, false) == 370 && Shot99.intervalo(false, false, true) == 650, "pressa");
        System.out.println("ok 5.257 • Viamão: " + c + " • lista: " + q);
    }
}
