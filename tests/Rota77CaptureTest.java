import br.com.corridacerta.*;
public class Rota77CaptureTest{
 static int n;static void ok(boolean b){n++;if(!b)throw new AssertionError("capture "+n);}
 public static void main(String[] a){Rota77Policy.CaptureGate g=new Rota77Policy.CaptureGate();ok(g.reserve(1000));ok(!g.reserve(1599));ok(g.reserve(1600));g.failed(3,1610);ok(!g.reserve(2809));ok(g.reserve(2810));g.failed(3,2820);ok(!g.reserve(5219));ok(g.reserve(5220));g.succeeded();g.failed(3,5230);ok(!g.reserve(6429));ok(g.reserve(6430));g.failed(2,6440);ok(!g.reserve(8439));ok(g.reserve(8440));System.out.println(n+" screenshot cooldown checks passed");}
}
