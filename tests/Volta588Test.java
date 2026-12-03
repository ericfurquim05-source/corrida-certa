import br.com.corridacerta.VoltaCentro;
public class Volta588Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    public static void main(String[] a) {
        String L = VoltaCentro.DEFAULT_LONGE, C = VoltaCentro.DEFAULT_CENTRO;
        String r1 = "recusar r$ 14,31 r$ 1,57/km 1.1x 5,0 (3,79 km) r. oscar pedro scherer, 685 - planalto 9 min (4,30 km) escola estadual, rua senador alberto pasqualini, 1940 - sao cristovao, lajeado 77promo x economia pix aceitar os 799383657";
        ok(VoltaCentro.match(r1, L, C) != null, "Planalto -> São Cristóvão volta: " + VoltaCentro.match(r1, L, C));
        String r2 = "recusar r$ 11,95 r$ 1,53/km (3,23 km) r. silva jardim, 371 - centro 7 min (3,59 km) r. da divisa, 1663 - passo estrela, cruzeiro do sul 77promo";
        ok(VoltaCentro.match(r2, L, C) == null, "do centro pra fora não é volta");
        String r3 = "(2,1 km) rua x, 10 - centro, estrela 12 min (14,0 km) av. benjamin constant, 715 - centro, lajeado aceitar";
        ok(VoltaCentro.match(r3, L, C) != null, "Estrela -> centro de Lajeado volta");
        String r4 = "(1,0 km) rua y - florestal 5 min (2,0 km) rua z - centro, lajeado";
        ok(VoltaCentro.match(r4, L, C) == null, "Florestal não é Floresta");
        String r5 = "(9,0 km) rua y - planalto 5 min (2,0 km) rua z - centro, lajeado";
        ok(VoltaCentro.match(r5, L, C) == null, "busca longa: não estou lá");
        String r6 = "(6 min 2 km) rua carlos, 27, moinhos d'água (6 min 2,9 km) academia, avenida benjamin constant, 2196 r$11,25";
        ok(VoltaCentro.match(r6, L, C) != null, "99: Moinhos d'Água -> Benjamin Constant");
        System.out.println("ok 5.88 volta pro centro");
    }
}
