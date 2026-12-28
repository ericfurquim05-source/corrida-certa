import br.com.corridacerta.*;
import java.util.*;
/** 5.251 (Eric, 28/12 16:06 e 16:07): toda oferta aberta no inDrive tem cartão; pular sozinho os perigosos. Textos do diagnóstico das 16:06. */
public class Verde5251Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static final List<RiscoMetro.Item> R = RiscoMetro.parse(RiscoMetro.DEFAULT), B = RiscoMetro.parse(BairroBom.DEFAULT);
    static AlertaApps.Cartao3 c(String nota, String a, String b, int h) { return AlertaApps.cartao3(Arrays.asList("Mapa do Google", "Pedido de viagem", "Fulana", nota, "(172)", "Agora mesmo", "R$ 1,7/km", "~603 m", "R$ 17", "Preço justo", a, b, "Aceitar por R$ 17", "Ofereça sua tarifa", "R$ 19", "Pular"), R, B, true, "porto alegre", h, false, true); }
    static void eh(AlertaApps.Cartao3 x, int cor, String cab) { ok(x != null && x.cor == cor && x.cabeca.equals(cab), x == null ? "sem cartão" : x.cabeca + " / esperado " + cab); }
    public static void main(String[] z) {
        eh(c("5.0", "Rua Ramiro Barcelos, 910 (Moinhos de Vento, Porto Alegre - RS)", "Rua Sargento Ronaldo Machado, 10 (Coronel Aparício Borges, Porto Alegre - RS)", 16), AlertaApps.ROXO, "⚠ PERIGO: DESTINO APARÍCIO BORGES");
        eh(c("4.9", "Avenida Carlos Gomes 11 lj 1 (Auxiliadora)", "Rua Silva Jardim, 950 (Auxiliadora, Porto Alegre - RS)", 16), AlertaApps.VERDE, "✓ DESTINO BOM: AUXILIADORA");
        eh(c("4.76", "Avenida Carlos Gomes 11 lj 1 (Auxiliadora)", "Rua Silva Jardim, 950 (Auxiliadora, Porto Alegre - RS)", 16), AlertaApps.AMARELO, "✓ DESTINO BOM: AUXILIADORA  ⚠ PASSAGEIRO COM NOTA 4,76".replace("  ⚠ PASSAGEIRO COM NOTA 4,76", c("4.76", "Avenida Carlos Gomes 11 lj 1 (Auxiliadora)", "Rua Silva Jardim, 950 (Auxiliadora, Porto Alegre - RS)", 16).cabeca.contains("4,76") ? "  ⚠ PASSAGEIRO COM NOTA 4,76" : "FALTOU"));
        eh(c("4.9", "Rodoviária de Porto Alegre, Entrada (Centro Histórico, Porto Alegre - RS)", "Zaffari Lucas de Oliveira (Avenida Coronel Lucas de Oliveira - Bela Vista, Rio Grande do Sul, Porto Alegre - RS)", 16), AlertaApps.VERDE, "✓ DESTINO BOM: BELA VISTA (BUSCA SÓ DE DIA)");
        // estas duas ficaram caladas hoje: não pode mais
        AlertaApps.Cartao3 t = c("4.9", "Rua Almirante Abreu 270 (Rio Branco)", "Rua Esperança, 139 (Tijuca, Alvorada - RS)", 16); eh(t, AlertaApps.ROXO, "⚠ PERIGO: DESTINO ALVORADA, TIJUCA"); // 5.252: cidade vizinha alerta de dia também
        t = c("4.9", "Hospital Fêmina (Rua Mostardeiro - Rio Branco, Porto Alegre - RS)", "Rua Concórdia, 1067 (Niterói, Canoas - RS)", 16); eh(t, AlertaApps.ROXO, "⚠ PERIGO: DESTINO CANOAS, NITERÓI");
        ok(c("4.9", "Rua Almirante Abreu 270 (Rio Branco)", "Rua Esperança, 139 (Tijuca, Alvorada - RS)", 21).cor == AlertaApps.ROXO, "à noite Alvorada é roxo");
        eh(c("4.9", "Rua A 1 (Petrópolis)", "Rua Tupinambá 189 (Passo d'Areia)", 16), AlertaApps.AMARELO, "SÓ DE DIA: PASSO D'AREIA");
        eh(c("4.9", "Rua A 1", "Rua B 2 (Rio Branco)", 16), AlertaApps.AMARELO, "NÃO LI OS 2 ENDEREÇOS: CONFIRA VOCÊ");
        eh(c("4.9", "Rua A 1 (Petrópolis)", "Rua B 2 (Rio Branco)", 16), AlertaApps.VERDE, "✓ DESTINO BOM: RIO BRANCO");
        ok(c("4.9", "Rua A 1 (Petrópolis)", "Rua B 2 (Rio Branco, Canoas - RS)", 16).cor == AlertaApps.ROXO, "Rio Branco de Canoas não é o bom");
        ok(AlertaApps.cartao3(Arrays.asList("Pedidos de viagem", "R$ 8", "Rua B 2 (Rio Branco)", "Desempenho"), R, B, true, null, 16, false, true) == null, "lista não tem cartão");
        // nenhum bairro perigoso da lista pode sair verde, de dia ou de noite, na busca ou no destino
        List<String> cids = Arrays.asList("alvorada", "viamao", "gravatai", "canoas", "esteio", "cachoeirinha", "guaiba", "eldorado do sul", "nova santa rita", "sao leopoldo", "novo hamburgo", "sapucaia");
        for (RiscoMetro.Item i : R) { String b = i.nome.replaceAll("\\s*@.*", ""), cid = i.cidade == null ? "Porto Alegre" : i.cidade; String e = "Rua X 10 (" + (cids.contains(i.bairro) ? "Centro, " + b : b + ", " + cid) + " - RS)", bom = "Rua Y 20 (Moinhos de Vento)";
            for (int h : new int[]{14, 23}) for (int l = 0; l < 2; l++) { AlertaApps.Cartao3 x = c("4.9", l == 0 ? e : bom, l == 0 ? bom : e, h); ok(x.cor == AlertaApps.ROXO || h == 14 && i.noite && (x.cor == AlertaApps.AMARELO || x.cabeca.contains("BUSCA SÓ DE DIA")), b + " " + h + "h lado " + l + ": " + x.cabeca); } }
        for (String[] q : new String[][]{{"1,4", "s"}, {"1,8", "s"}, {"1,9", "n"}, {"2", "n"}, {"2,1", "n"}, {"3", "n"}}) ok((AlertaApps.pagaPouco(Arrays.asList("Pedido de viagem", "R$ " + q[0] + "/km", "~5,0 km", "R$ 17", "Rua B 2 (Rio Branco)", "Aceitar por R$ 17", "Pular"), 190) != null) == q[1].equals("s"), "R$/km " + q[0]);
        ok(AlertaApps.pagaPouco(Arrays.asList("Pedido de viagem", "R$ 30", "Rua B 2 (Rio Branco)", "Aceitar por R$ 30", "Pular"), 190) == null, "sem R$/km na tela não pula (oferta real de 15:43)");
        ok(AlertaApps.pagaPouco(Arrays.asList("R$ 1,4/km", "R$ 8", "Pedidos de viagem"), 190) == null && AlertaApps.pagaPouco(Arrays.asList("R$ 1,4/km", "Aceitar por R$ 8"), 0) == null, "lista ou desligado não pula");
        for (String p : new String[]{"Pular", "PULAR", "Pular 5", "Pular (5 s)"}) ok(AlertaApps.ePular(p), p);
        for (String p : new String[]{"Aceitar por R$ 8", "Pular e aceitar", "Fechar", "R$ 9", "", "Pular corrida e aceitar"}) ok(!AlertaApps.ePular(p), "não é pular: " + p);
        ok(UberReader.outroApp(Arrays.asList("Pedido de viagem", "Aceitar por R$ 8")) && !UberReader.outroApp(Arrays.asList("2 Black", "R$ 14,39", "Aceitar")), "tela do inDrive não é do Uber");
        System.out.println("ok 5.251");
    }
}
