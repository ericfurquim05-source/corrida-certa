import br.com.corridacerta.*;
import java.nio.file.*;
/** 5.270 (Eric, 30/12 07:16): depois de falar, volume 0; e só "Aceitei uma corrida no 99". */
public class VozCurta5270Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static String rd(String f) throws Exception { return new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/" + f + ".java")), "UTF-8"); }
    public static void main(String[] z) throws Exception {
        ok(Voz.aceitei("99").equals("Aceitei uma corrida no noventa e nove") && Voz.aceitei("Rota 77").equals("Aceitei uma corrida no Rota"), "frase curta");
        ok(Voz.volta(true, 0) == 0 && Voz.volta(true, 9) == 0 && Voz.volta(false, 9) == 9, "sempre volta para 0");
        String v = rd("Voz"); ok(!v.contains("getMainLooper") && v.contains("putBoolean(SUBIU, true)") && v.contains("putBoolean(SUBIU, false)") && rd("Bloqueio").contains("Voz.confere(c)"), "volta mesmo com o app travado ou fechado no meio");
        ok(!rd("RotaNegociator").contains("Voz.say") && !rd("Receipt99Reader").contains("Voz.say") && !rd("Negocia99").contains("Analise a corrida da 99"), "sem falas compridas nem de proposta");
        ok(rd("AlertaApps").contains("Voz.perigo(s, f)") && rd("UberReader").contains("perigo(s, "), "alerta de perigo continua completo");
        System.out.println("ok 5.270 voz curta e volume 0");
    }
}
