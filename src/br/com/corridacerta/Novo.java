package br.com.corridacerta;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import java.io.File;

/** 5.288 (Eric, 01/01 14:33: "ver se ele está pronto pra colocar mais gente dentro"): o app tinha os acertos e lançamentos do Eric (corridas, gastos, recargas, hodômetro, aluguel) que entravam em qualquer instalação.
 *  Este pedaço abre antes de todo o resto: celular que nunca teve o app fica marcado como motorista novo, e nada disso entra. Quem já usa não muda nada. */
public final class Novo extends ContentProvider {
    static final String MARCA = "motorista_novo", VELHO = "motorista_antigo", PREF_ACEITOU = "aceitou_aviso_5288";
    /** true = celular de outro motorista. */ public static volatile boolean sim;
    /** Pura: já tem coisa do app guardada? */
    public static boolean temDados(String[] arquivos, int ajustes) { if (ajustes > 0) return true; if (arquivos != null) for (String f : arquivos) if (f.startsWith("rota77") || f.endsWith("_v1.json") || f.equals("recargas.json") || f.equals("blablacar.json")) return true; return false; }
    /** Decide uma vez só e guarda. */
    public static boolean decide(File dir, int ajustes) { dir.mkdirs(); if (new File(dir, MARCA).exists()) return true; if (new File(dir, VELHO).exists()) return false; boolean novo = !temDados(dir.list(), ajustes); try { new File(dir, novo ? MARCA : VELHO).createNewFile(); } catch (Throwable ignored) { } return novo; }
    @Override public boolean onCreate() { try { Context c = getContext(); sim = decide(c.getFilesDir(), Store.prefs(c).getAll().size()); } catch (Throwable ignored) { } return true; }
    static boolean faltaAviso(Context c) { return sim && !Store.prefs(c).getBoolean(PREF_ACEITOU, false); } static void aceitou(Context c) { Store.prefs(c).edit().putBoolean(PREF_ACEITOU, true).apply(); }
    static final String AVISO = "Ele lê a tela dos aplicativos de corrida e pode tocar nos botões por você. Para isso usa a permissão de acessibilidade do Android.\n\n"
            + "99, Uber, inDrive e Rota 77 não fazem parte deste app. Eles podem não permitir esse tipo de ajuda e até bloquear a sua conta. Usar é escolha sua.\n\n"
            + "Seus ganhos e corridas ficam no seu celular. O diagnóstico só sai se você enviar, e leva valores e endereços de corridas.\n\n"
            + "Aceitar sozinho, microfone e gravação vêm desligados. Se ligar a gravação, avise o passageiro.\n\n"
            + "É uma versão de teste e pode errar. Confira antes de aceitar e mexa nos ajustes só parado.";
    @Override public Cursor query(Uri u, String[] a, String b, String[] c, String d) { return null; } @Override public String getType(Uri u) { return null; } @Override public Uri insert(Uri u, ContentValues v) { return null; } @Override public int delete(Uri u, String s, String[] a) { return 0; } @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}
