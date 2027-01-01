import java.nio.file.*;
/** 5.151 (Eric, 08/12 21:15): "não precisa falar cada negociação da 99; só quando a corrida for efetivamente aceita". */
public class Voz5151Test {
    public static void main(String[] a) throws Exception {
        String n = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Negocia99.java")), "UTF-8");
        int calls = n.split("sayRide\\(s, ").length - 1;
        if (calls != 3) throw new AssertionError("sayRide só no aceite direto, no aceite por voz (5.288) e quando a corrida negociada começa: " + calls);
        if (n.contains("sayRide(s, real, dialogKm, dialogText)")) throw new AssertionError("pedido no lápis não fala");
        if (n.contains("money(p.cents)); logText(s, p.text == null || p.text.isEmpty() ? String.join(\" \\n \", lines) : p.text); sayRide")) throw new AssertionError("toque no valor não fala");
        String r = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Receipt99.java")), "UTF-8");
        if (!r.contains("Negocia99.negotiatedStarted(asked)")) throw new AssertionError("fala quando a negociada começa");
        System.out.println("ok 5.151 voz só na corrida aceita");
    }
}
