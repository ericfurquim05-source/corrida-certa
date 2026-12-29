import br.com.corridacerta.*;
import java.util.*;
/** 5.258 (Eric, 28/12 21:32: "ele tem que reconhecer o bairro"): nome cortado, letra trocada, loja no número, cidade com erro e a resposta do mapa do Android. */
public class Bairro5258Test {
    static int n; static void ok(boolean b, String m) { n++; if (!b) throw new AssertionError(m); }
    static void eh(String e, String nome) { String x = LocalPoa.local(e, null).nome; ok(x.equals(nome), e + ": esperado " + nome + ", veio " + x); }
    static Achador.Lugar L(String r, String b, String c) { return new Achador.Lugar(r, b, c); }
    static int nv(String s) { return LocalPoa.local(s, null).nivel; }
    public static void main(String[] z) throws Exception {
        LocalPoa.load(new java.io.FileInputStream("apktool/assets/mapa_poa.tsv"));
        // telas reais que deram "não reconheci"
        eh("rua cezario lopes da silva, 20 (rubem", "Rubem Berta"); ok(nv("avenida teixeira mendes, chacara das") != LocalPoa.NAO_SEI, "Chácara das (cortado)"); ok(nv("av. joao walig") != LocalPoa.NAO_SEI, "Wallig com letra faltando");
        ok(nv("rua furriel luiz antonio vargas, porto") != LocalPoa.NAO_SEI, "Furriel"); ok(nv("avenida carlos gomes 11 lj1") != LocalPoa.NAO_SEI, "número com loja"); ok(LocalPoa.local("rua vereador orlando jose ferreira, 67, alvvorada - rs", null).cidade.equals("alvorada"), "Alvorada com letra repetida");
        ok(nv("rua xpto da silva sauro, 3") == LocalPoa.NAO_SEI, "rua que não existe continua sem resposta aqui dentro");
        // pergunta ao mapa
        ok(Achador.pergunta("subway, rua fernao dias, 861, formoza escolher").equals("rua fernao dias, 861, formoza"), Achador.pergunta("subway, rua fernao dias, 861, formoza escolher")); ok(Achador.pergunta("r. pedro").isEmpty() && Achador.pergunta("tentando encontrar").isEmpty(), "curto demais não pergunta");
        LocalPoa.Local a = Achador.escolhe("rua fernao dias, 861, formoza", Arrays.asList(L("Rua Fernão Dias", "Rubem Berta", "Porto Alegre"), L("Rua Fernão Dias", "Formosa", "Alvorada"))); ok(a != null && a.cidade.equals("alvorada") && a.nivel == LocalPoa.PERIGO, "o bairro lido escolhe a cidade");
        a = Achador.escolhe("avenida oporanga, 100", Arrays.asList(L("Avenida Ipiranga", "Partenon", "Porto Alegre"))); ok(a == null || a.nivel != LocalPoa.BOM, "nome diferente não vira bom");
        ok(Achador.escolhe("rua fernao dias, 861", Arrays.asList(L("Rua Mostardeiro", "Rio Branco", "Porto Alegre"))) == null, "outra rua não vale"); ok(Achador.escolhe("rua fernao dias, 861", Arrays.asList(L("", "Rio Branco", "Porto Alegre"))) == null, "resposta sem rua não vale");
        a = Achador.escolhe("rua sao tome, 398", Arrays.asList(L("Rua São Tomé", "Igara", "Canoas"), L("Rua São Tomé", "Mathias Velho", "Canoas"))); ok(a != null && a.nivel == LocalPoa.PERIGO, "a mesma rua em dois lugares: vale o pior");
        a = Achador.escolhe("rua nova qualquer, 10", Arrays.asList(L("Rua Nova Qualquer", "Moinhos de Vento", "Porto Alegre"))); ok(a != null && a.nivel == LocalPoa.BOM && AlertaApps.fraseAchei(a, 22).equals("Achei o bairro: Moinhos de Vento, bairro bom"), "bom");
        ok(Achador.escolhe("rua joanita castro, 5", Arrays.asList(L("Rua Joanita Castro de Freitas", "Farrapos", "Porto Alegre"))).nivel == LocalPoa.PERIGO, "nome cortado");
        ok(Updater.VERSION_URLS[2].contains("api.github.com") && Updater.VERSION_URLS[2].contains("ref=apk-rota77"), "atualização na hora");
        // todas as ruas da prefeitura com o nome cortado ou com 1 letra trocada pela imagem: quantas acha, e nunca chama de boa uma perigosa
        int tot = 0, acha = 0, erro = 0; StringBuilder ex = new StringBuilder(); Random rd = new Random(7);
        for (String l : java.nio.file.Files.readAllLines(java.nio.file.Paths.get("apktool/assets/mapa_poa.tsv"))) { if (!l.startsWith("R\t")) continue; String nome = l.split("\t")[1]; if (nome.replaceAll("^\\S+ ", "").replace(" ", "").length() < 14 || rd.nextInt(6) != 0) continue;
            int real = nv(nome); if (real == LocalPoa.NAO_SEI || !LocalPoa.local(nome, null).cidade.equals("porto alegre")) continue; /* "psg ... av guaiba" fica no Ipanema, não na cidade de Guaíba */ int i = nome.length() - 3 - rd.nextInt(4); for (String x : new String[]{nome.substring(0, nome.length() - 3), nome.substring(0, i) + "x" + nome.substring(i + 1)}) { tot++; int v = nv(x); if (v != LocalPoa.NAO_SEI) acha++; if (real == LocalPoa.PERIGO && v == LocalPoa.BOM) { erro++; ex.append(nome).append(" -> ").append(x).append("; "); } } }
        System.out.println("ok 5.258: " + n + " • ruas estragadas " + tot + ", achou " + acha + ", perigosa dita boa " + erro + " " + ex);
        ok(acha > tot * 0.9, "achou só " + acha + " de " + tot); ok(erro == 0, "perigosa dita boa: " + ex);
    }
}
