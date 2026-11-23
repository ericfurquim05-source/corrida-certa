package br.com.corridacerta;

import android.content.Context;
import android.content.SharedPreferences;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 5.06: cópia de segurança de tudo que o app guardou (corridas, negociações, ganhos, carro, ajustes) num arquivo .zip
 * que o motorista salva onde quiser (Drive, e-mail, Downloads) e restaura no celular novo.
 */
public final class Backup {
    private Backup() {}
    static final long MAX_FILE = 8_000_000L;

    static boolean skip(String name, long len) {
        String n = name.toLowerCase(java.util.Locale.ROOT);
        return len > MAX_FILE || n.endsWith(".png") || n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".webp") || n.endsWith(".tmp");
    }

    /** Grava o .zip; devolve quantos arquivos entraram. */
    public static int export(Context c, OutputStream raw) throws Exception {
        int n = 0;
        try (ZipOutputStream z = new ZipOutputStream(raw)) {
            File root = c.getFilesDir();
            n += addDir(z, root, root);
            z.putNextEntry(new ZipEntry("prefs.json"));
            z.write(prefsJson(Store.prefs(c)).toString().getBytes(StandardCharsets.UTF_8));
            z.closeEntry();
            z.putNextEntry(new ZipEntry("info.txt"));
            z.write(("Corrida Certa " + Diag.VERSION + "\n" + new java.util.Date()).getBytes(StandardCharsets.UTF_8));
            z.closeEntry();
        }
        return n;
    }
    private static int addDir(ZipOutputStream z, File root, File dir) throws Exception {
        int n = 0; File[] list = dir.listFiles(); if (list == null) return 0;
        for (File f : list) {
            if (f.isDirectory()) { n += addDir(z, root, f); continue; }
            if (skip(f.getName(), f.length())) continue;
            String rel = root.toURI().relativize(f.toURI()).getPath();
            z.putNextEntry(new ZipEntry("files/" + rel));
            try (FileInputStream in = new FileInputStream(f)) { byte[] b = new byte[16384]; int r; while ((r = in.read(b)) > 0) z.write(b, 0, r); }
            z.closeEntry(); n++;
        }
        return n;
    }

    static JSONObject prefsJson(SharedPreferences p) throws Exception {
        JSONObject o = new JSONObject();
        for (Map.Entry<String, ?> e : p.getAll().entrySet()) {
            Object v = e.getValue(); JSONObject t = new JSONObject();
            if (v instanceof Boolean) t.put("t", "b").put("v", v);
            else if (v instanceof Integer) t.put("t", "i").put("v", v);
            else if (v instanceof Long) t.put("t", "l").put("v", v);
            else if (v instanceof Float) t.put("t", "f").put("v", ((Float) v).doubleValue());
            else if (v instanceof String) t.put("t", "s").put("v", v);
            else if (v instanceof Set) { JSONArray a = new JSONArray(); for (Object x : (Set<?>) v) a.put(String.valueOf(x)); t.put("t", "S").put("v", a); }
            else continue;
            o.put(e.getKey(), t);
        }
        return o;
    }

    /** Lê o .zip e devolve os arquivos e os ajustes; devolve quantos arquivos foram restaurados. */
    public static int restore(Context c, InputStream raw) throws Exception {
        int n = 0; boolean any = false;
        File root = c.getFilesDir(); String rootPath = root.getCanonicalPath() + File.separator;
        try (ZipInputStream z = new ZipInputStream(raw)) {
            ZipEntry e;
            while ((e = z.getNextEntry()) != null) {
                if (e.isDirectory()) continue;
                String name = e.getName();
                if (name.equals("prefs.json")) { applyPrefs(Store.prefs(c), new JSONObject(new String(readAll(z), StandardCharsets.UTF_8))); any = true; continue; }
                if (name.equals("info.txt")) { any = true; continue; }
                if (!name.startsWith("files/")) continue;
                File out = new File(root, name.substring(6));
                if (!out.getCanonicalPath().startsWith(rootPath)) continue; // nunca fora da pasta do app
                File parent = out.getParentFile(); if (parent != null) parent.mkdirs();
                File tmp = new File(out.getPath() + ".restore");
                try (FileOutputStream o = new FileOutputStream(tmp)) { byte[] b = new byte[16384]; int r; while ((r = z.read(b)) > 0) o.write(b, 0, r); }
                if (!tmp.renameTo(out)) { out.delete(); if (!tmp.renameTo(out)) throw new IllegalStateException("Não consegui gravar " + name); }
                n++; any = true;
            }
        }
        if (!any) throw new IllegalArgumentException("Esse arquivo não é uma cópia do Corrida Certa");
        return n;
    }
    private static byte[] readAll(InputStream in) throws Exception { ByteArrayOutputStream b = new ByteArrayOutputStream(); byte[] buf = new byte[8192]; int r; while ((r = in.read(buf)) > 0) b.write(buf, 0, r); return b.toByteArray(); }
    static void applyPrefs(SharedPreferences p, JSONObject o) throws Exception {
        SharedPreferences.Editor ed = p.edit();
        Iterator<String> it = o.keys();
        while (it.hasNext()) {
            String k = it.next(); JSONObject t = o.optJSONObject(k); if (t == null) continue;
            switch (t.optString("t")) {
                case "b": ed.putBoolean(k, t.optBoolean("v")); break;
                case "i": ed.putInt(k, t.optInt("v")); break;
                case "l": ed.putLong(k, t.optLong("v")); break;
                case "f": ed.putFloat(k, (float) t.optDouble("v")); break;
                case "s": ed.putString(k, t.optString("v")); break;
                case "S": { java.util.HashSet<String> set = new java.util.HashSet<>(); JSONArray a = t.optJSONArray("v"); if (a != null) for (int i = 0; i < a.length(); i++) set.add(a.optString(i)); ed.putStringSet(k, set); break; }
                default: break;
            }
        }
        ed.commit();
    }
}
