/*
 * @test
 * @summary JLS 13.5.3: changes to the interface hierarchy cause errors in the
 *          same way that changes to the class hierarchy do; changes that result
 *          in a previous superinterface of a class no longer being a
 *          superinterface can break compatibility with pre-existing binaries.
 *          A pre-existing binary that treats an instance as the lost
 *          superinterface fails at run time with a LinkageError (VerifyError or
 *          IncompatibleClassChangeError depending on where the reference is
 *          resolved).
 * @modules jdk.compiler
 * @run main SuperinterfaceRemoved
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class SuperinterfaceRemoved {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) throws Exception {
        Path d = Files.createTempDirectory("jls1353-si");
        try {
            write(d, "I.java", "interface I { int m(); }");
            write(d, "J.java", "interface J { int n(); }");
            write(d, "C.java",
                    "class C implements I, J { public int m(){ return 1; } public int n(){ return 2; } }");
            write(d, "Client.java",
                    "public class Client { public static void main(String[] a){ J j = new C(); System.out.println(j.n()); } }");
            javac(d, "I.java", "J.java", "C.java", "Client.java");

            String before = run(d, javaBin(), "-cp", ".", "Client");
            check(before.equals("exit=0\n2\n"), "before: Client prints 2: " + before);

            // C no longer implements J; recompile only C.
            write(d, "C.java", "class C implements I { public int m(){ return 1; } }");
            javac(d, "C.java");
            String after = run(d, javaBin(), "-cp", ".", "Client");
            check(!after.startsWith("exit=0"), "old Client must fail: " + after);
            check(after.contains("VerifyError") || after.contains("IncompatibleClassChangeError"),
                    "expected LinkageError for lost superinterface: " + after);
            System.out.println("PASS (" + passed + " assertions)");
        } finally {
            deleteRecursively(d);
        }
    }

    static String jdkHome() {
        String h = System.getProperty("java.home");
        java.io.File f = new java.io.File(h);
        return "jre".equals(f.getName()) ? f.getParent() : h;
    }
    static String javaBin() { return jdkHome() + "/bin/java"; }
    static String javacBin() { return jdkHome() + "/bin/javac"; }
    static void write(Path d, String name, String content) throws IOException {
        Path p = d.resolve(name);
        if (p.getParent() != null) Files.createDirectories(p.getParent());
        Files.write(p, content.getBytes("UTF-8"));
    }
    static void javac(Path d, String... files) throws Exception {
        String[] c = new String[files.length + 5];
        c[0] = javacBin(); c[1] = "-cp"; c[2] = "."; c[3] = "-d"; c[4] = ".";
        System.arraycopy(files, 0, c, 5, files.length);
        String out = run(d, c);
        if (!out.startsWith("exit=0")) throw new AssertionError("javac failed:\n" + out);
    }
    static String run(Path d, String... cmd) throws Exception {
        ProcessBuilder pb = new ProcessBuilder(cmd).directory(d.toFile());
        pb.environment().remove("JAVA_TOOL_OPTIONS");
        pb.environment().remove("_JAVA_OPTIONS");
        Process p = pb.start();
        final java.io.InputStream outIn = p.getInputStream();
        final java.io.InputStream errIn = p.getErrorStream();
        final StringBuilder outBuf = new StringBuilder();
        final StringBuilder errBuf = new StringBuilder();
        Thread outT = new Thread(new Runnable() {
            public void run() {
                try { outBuf.append(readAll(outIn)); } catch (IOException ignore) { }
            }
        });
        Thread errT = new Thread(new Runnable() {
            public void run() {
                try { errBuf.append(readAll(errIn)); } catch (IOException ignore) { }
            }
        });
        outT.start();
        errT.start();
        boolean finished = p.waitFor(30, java.util.concurrent.TimeUnit.SECONDS);
        if (!finished) {
            p.destroyForcibly();
            p.waitFor(10, java.util.concurrent.TimeUnit.SECONDS);
            throw new AssertionError("subprocess timed out after 30s: "
                    + java.util.Arrays.toString(cmd));
        }
        outT.join(5000);
        errT.join(5000);
        String out = outBuf.toString();
        String err = errBuf.toString();
        int exit = p.exitValue();
        return exit == 0 ? "exit=" + exit + "\n" + out
                         : "exit=" + exit + "\n" + out + "\n" + err;
    }
    static String readAll(java.io.InputStream in) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in))) {
            String line;
            while ((line = r.readLine()) != null) sb.append(line).append('\n');
        }
        return sb.toString();
    }
    static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (java.util.stream.Stream<Path> s = Files.walk(p)) {
            s.sorted(java.util.Comparator.reverseOrder())
             .forEach(x -> { try { Files.deleteIfExists(x); } catch (Exception ignore) { } });
        } catch (Exception ignore) { }
    }
}
