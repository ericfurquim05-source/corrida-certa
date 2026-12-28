import br.com.corridacerta.*; import java.io.*; import java.net.*; import java.nio.file.*; import java.util.*; import java.util.concurrent.atomic.*;
/** 5.246 (Eric, 27/12 12:20): "tive que baixar 3 vezes o aplicativo pra instalar". Servidor de verdade que derruba a conexão no meio: tem que gastar o tamanho do arquivo uma vez só. */
public class Baixa5246Test {
    static void ok(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static byte[] apk = new byte[13_000_000]; static final AtomicLong saiu = new AtomicLong(); static final AtomicInteger pedidos = new AtomicInteger(); static volatile int corta; static volatile boolean semRange, estraga;
    static void serve(Socket c) { try (Socket s = c) { BufferedReader r = new BufferedReader(new InputStreamReader(s.getInputStream())); String l; int de = 0; while ((l = r.readLine()) != null && !l.isEmpty()) if (l.toLowerCase().startsWith("range: bytes=") && !semRange) de = Integer.parseInt(l.substring(13).replace("-", "").trim());
            pedidos.incrementAndGet(); OutputStream o = s.getOutputStream();
            if (de >= apk.length) { o.write("HTTP/1.1 416 X\r\nContent-Length: 0\r\nConnection: close\r\n\r\n".getBytes()); return; }
            o.write((de > 0 ? "HTTP/1.1 206 P\r\nContent-Range: bytes " + de + "-" + (apk.length - 1) + "/" + apk.length + "\r\n" : "HTTP/1.1 200 OK\r\n").getBytes()); o.write(("Content-Length: " + (apk.length - de) + "\r\nConnection: close\r\n\r\n").getBytes());
            int ate = corta > 0 ? Math.min(apk.length, de + corta) : apk.length; byte[] b = apk; if (estraga) { b = apk.clone(); b[5] ^= 1; estraga = false; } o.write(b, de, ate - de); o.flush(); saiu.addAndGet(ate - de); s.shutdownOutput(); Thread.sleep(20); } catch (Exception ignored) { } }
    public static void main(String[] a) throws Exception {
        new Random(7).nextBytes(apk); ServerSocket ss = new ServerSocket(0, 50, InetAddress.getByName("127.0.0.1")); Thread t = new Thread(() -> { while (true) try { Socket c = ss.accept(); new Thread(() -> serve(c)).start(); } catch (Exception e) { return; } }); t.setDaemon(true); t.start();
        String url = "http://127.0.0.1:" + ss.getLocalPort() + "/cc.apk"; File d = Files.createTempDirectory("cc").toFile(), f = new File(d, "cc_373.apk"), part = new File(d, "cc_373.apk.part"); Updater.PAUSA_MS = 5;
        Files.write(part.toPath(), apk); String sha = Updater.sha(part); part.delete();
        // cai a cada 3 MB: 5 pedidos, e gasta uma vez o tamanho
        corta = 3_000_000; Updater.baixa(url, f, apk.length, sha, null); ok(Arrays.equals(Files.readAllBytes(f.toPath()), apk) && !part.exists(), "arquivo inteiro"); ok(saiu.get() <= apk.length + 100_000L, "gastou " + saiu.get()); ok(pedidos.get() == 5, "pedidos " + pedidos.get());
        // fechou o app no meio: o pedaço guardado é aproveitado
        f.delete(); Files.write(part.toPath(), Arrays.copyOf(apk, 9_000_000)); corta = 0; saiu.set(0); Updater.baixa(url, f, apk.length, sha, null); ok(saiu.get() == 4_000_000 && Arrays.equals(Files.readAllBytes(f.toPath()), apk), "continua: " + saiu.get());
        // já estava inteiro, só faltava conferir: nenhum byte
        f.delete(); Files.write(part.toPath(), apk); saiu.set(0); pedidos.set(0); Updater.baixa(url, f, apk.length, sha, null); ok(pedidos.get() == 0 && f.exists(), "nada pra baixar");
        // servidor que não continua, e arquivo com defeito: refaz e nunca entrega errado
        f.delete(); Files.write(part.toPath(), Arrays.copyOf(apk, 1000)); semRange = true; Updater.baixa(url, f, apk.length, sha, null); ok(Arrays.equals(Files.readAllBytes(f.toPath()), apk), "sem continuar"); semRange = false;
        f.delete(); estraga = true; Updater.baixa(url, f, apk.length, sha, null); ok(Arrays.equals(Files.readAllBytes(f.toPath()), apk), "com defeito: refaz");
        f.delete(); try { Updater.baixa(url, f, apk.length, "00", null); ok(false, "não pode aceitar"); } catch (IOException e) { ok(!f.exists(), "defeito duas vezes não instala"); }
        f.delete(); part.delete(); Updater.baixa(url, f, 0, "", null); ok(f.length() == apk.length, "sem tamanho no version.json");
        ss.close(); f.delete(); part.delete(); ServerSocket nada = new ServerSocket(0); String semNet = "http://127.0.0.1:" + nada.getLocalPort() + "/cc.apk"; nada.close(); try { Updater.baixa(semNet, f, apk.length, sha, null); ok(false, "sem internet"); } catch (IOException e) { ok(!f.exists(), "sem internet avisa"); }
        // a resposta real do celular dele repete sem baixar, até 3 vezes; cancelar não repete
        String em = "INSTALL_FAILED_INTERNAL_ERROR: INSTALL_FAILED_INTERNAL_ERROR: Session files in use"; ok(Updater.tentaDeNovo(1, em, 0) && Updater.tentaDeNovo(1, em, 1) && !Updater.tentaDeNovo(1, em, 2) && !Updater.tentaDeNovo(3, "INSTALL_FAILED_ABORTED: User rejected permissions", 0) && !Updater.tentaDeNovo(1, null, 0), "repete");
        ok(Updater.velho("cc_372.apk", 372) && Updater.velho("cc_372.apk.part", 373) && !Updater.velho("cc_373.apk", 372) && Updater.velho("lixo", 1), "limpa só o que já instalou");
        String u = new String(Files.readAllBytes(Paths.get("src/br/com/corridacerta/Updater.java")), "UTF-8"); ok(u.contains("if (id != -1 && id != sessao) return;") && u.contains("ja != null ? \"Já está baixado"), "resposta velha e arquivo guardado");
        String m = new String(Files.readAllBytes(Paths.get("apktool/AndroidManifest.xml")), "UTF-8"); ok(m.contains("extractNativeLibs=\"true\"") && !Files.exists(Paths.get("apktool/lib/x86")) && !Files.exists(Paths.get("apktool/lib/x86_64")) && Files.exists(Paths.get("apktool/lib/arm64-v8a")) && Files.exists(Paths.get("apktool/lib/armeabi-v7a")), "só peças de celular");
        System.out.println("ok 5.246");
    }
}
