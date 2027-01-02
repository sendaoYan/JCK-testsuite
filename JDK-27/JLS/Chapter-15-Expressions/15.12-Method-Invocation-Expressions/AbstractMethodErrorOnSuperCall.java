/*
 * @test
 * @summary JLS 15.12.4.4: if the invocation mode is super, overriding is not
 *          allowed; if the compile-time declaration is abstract at run time
 *          (binary evolution), an AbstractMethodError is thrown.
 * @modules jdk.compiler
 * @run main AbstractMethodErrorOnSuperCall
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class AbstractMethodErrorOnSuperCall {
    public static void main(String[] args) throws Exception {
        Path d = Files.createTempDirectory("jls15124-ame");
        try {
            write(d, "A.java", "public class A { public int m() { return 1; } }");
            write(d, "B.java", "public class B extends A { public int m() { return super.m() + 10; } }");
            write(d, "Client.java", "public class Client { public static void main(String[] a) { System.out.println(new B().m()); } }");
            javac(d, "A.java", "B.java", "Client.java");
            String ok = run(d, javaBin(), "-cp", ".", "Client");
            if (!ok.startsWith("exit=0") || !ok.contains("11"))
                throw new AssertionError("unexpected baseline:\n" + ok);

            write(d, "A.java", "public abstract class A { public abstract int m(); }");
            javac(d, "A.java");

            String out = run(d, javaBin(), "-cp", ".", "Client");
            if (!out.contains("AbstractMethodError"))
                throw new AssertionError("expected AbstractMethodError, got:\n" + out);
            System.out.println("PASS");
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
        Files.writeString(p, content);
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
            throw new AssertionError("subprocess timed out: " + java.util.Arrays.toString(cmd));
        }
        outT.join(5000);
        errT.join(5000);
        int exit = p.exitValue();
        return exit == 0 ? "exit=" + exit + "\n" + outBuf
                         : "exit=" + exit + "\n" + outBuf + "\n" + errBuf;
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
