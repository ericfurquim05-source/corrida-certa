import java.nio.file.*;
/** 5.167 (Eric, 09/12 16:20, diagnóstico 16:21): o app viu os cartões do Uber (R$8,79, R$10,48, R$7,88 a R$1,00/km), decidiu X e tocou
 *  no lugar certo do X até 4 vezes, sem o Android cancelar — e o cartão ficou. O Uber ignora o toque do app no X (no Aceitar funciona).
 *  Agora o X é apertado pela acessibilidade (clique no botão, não toque na tela), com o toque só de reserva; nunca num botão grande ou de aceitar. */
public class UberNo5167Test {
    public static void main(String[] a) throws Exception {
        String u = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/UberReader.java")), "UTF-8");
        int h = u.indexOf("if (d == Uber.REFUSE) {");
        int c = u.indexOf("clickXNode(s, xBox.left, xBox.top)", h), t = u.indexOf("if (node == null) tapAt(s, xBox.left, xBox.top);", h);
        if (h < 0 || c < 0 || t < 0 || c > t) throw new AssertionError("primeiro o clique pela acessibilidade, depois o toque");
        if (!u.contains("!lbl.contains(\"aceitar\") && !lbl.contains(\"interesse\")")) throw new AssertionError("nunca aperta aceitar/tenho interesse");
        if (!u.contains("b.width() <= maxW && b.height() <= maxH")) throw new AssertionError("só botão pequeno (o X), nunca o cartão inteiro");
        if (!u.contains("sem botão X na acessibilidade: ")) throw new AssertionError("diagnóstico mostra os botões da janela do Uber");
        System.out.println("ok 5.167 X do Uber pela acessibilidade");
    }
}
