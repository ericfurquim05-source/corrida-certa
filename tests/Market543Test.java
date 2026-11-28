import br.com.corridacerta.Alertas;
/** 5.43: mercado só vai pro X quando é o embarque; mercado no destino segue a regra normal. */
public class Market543Test {
    public static void main(String[] a) {
        String M = Alertas.DEFAULT_MERCADOS;
        String toMarket = "Negocia • Pgto no app R$10,20 4,95 • 45 corridas 5 min (2,1 km) Rua Bom Pastor, 120 - Bom Pastor 9 min (4,5 km) Via Atacadista - Av. Benjamin Constant, Lajeado Aceitar por R$10,20";
        String fromMarket = "Negocia • Pgto no app R$7,50 4,95 • 45 corridas 5 min (2,9 km) Importadora e Exportadora de Cereais - Imec 3 min (827 m) Rua Piauí, 91 Aceitar por R$7,50";
        String fromMarket2 = "Negocia • Dinheiro R$6,51 4,96 • +999 corridas 4 min (628 m) Rede Super - Rua Júlio de Castilhos 6 min (3,5 km) Rua Piauí, 91, São Cristóvão Aceitar por R$6,51";
        if (Alertas.marketAtPickup(toMarket, M) != 0) throw new AssertionError("destino no mercado não é mercado: " + Alertas.marketAtPickup(toMarket, M));
        if (Alertas.marketAtPickup(fromMarket, M) != 1) throw new AssertionError("embarque no Imec é mercado");
        if (Alertas.marketAtPickup(fromMarket2, M) != 1) throw new AssertionError("embarque no Rede Super é mercado");
        if (Alertas.marketAtPickup("Via Atacadista sem distâncias", M) != -1) throw new AssertionError("sem as duas pernas: não sabe");
        if (Alertas.marketAtPickup("R$7,49 6 min (1,8 km) Rua Pedro Albino Muller, 255 4 min (2 km) Supermercado Desco Aceitar por R$7,49", M) != 0) throw new AssertionError("supermercado no destino");
        if (Alertas.marketAtPickup("negocia r$7,49 (6 min 1,8 km) rua pedro albino muller, 255, americano (4 min 2 km) via atacadista aceitar por r$7,49", M) != 0) throw new AssertionError("leitura por imagem: destino");
        if (Alertas.marketAtPickup("negocia r$6,51 (4 min 628 m) importadora e exportadora de cereais - imec (6 min 3,5 km) rua piaui, 91 aceitar por r$6,51", M) != 1) throw new AssertionError("leitura por imagem: embarque");
        if (!"Bairro: Conservas".equals(Alertas.withoutMarket("Mercado: Rede Polo • Bairro: Conservas"))) throw new AssertionError("fica o bairro");
        if (Alertas.withoutMarket("Mercado: Rede Polo") != null) throw new AssertionError("só mercado some");
        System.out.println("ok mercado no embarque 5.43");
    }
}
