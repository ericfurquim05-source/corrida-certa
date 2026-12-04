import br.com.corridacerta.Updater;
public class Update599Test {
    public static void main(String[] a) {
        if (!Updater.newer(228, 227) || Updater.newer(227, 227) || Updater.newer(0, 1)) throw new AssertionError("newer");
        if (Updater.parse("{\"versionCode\":228,\"versionName\":\"5.99\",\"url\":\"https://github.com/x/y.apk\"}") == null) throw new AssertionError("parse ok");
        if (Updater.parse("{\"versionCode\":228,\"url\":\"http://inseguro\"}") != null) throw new AssertionError("só https");
        if (Updater.parse("lixo") != null) throw new AssertionError("lixo");
        System.out.println("ok 5.99 atualização pelo app");
    }
}
