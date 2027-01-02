/*
 * @test
 * @summary JLS 15.12.4.3: at linkage time the qualifying class or interface Q
 *          must be accessible and the method m must still be found and
 *          accessible to the invoking class D, otherwise IllegalAccessError
 *          or NoSuchMethodError occurs; if the invocation mode is interface,
 *          the target reference class must still implement the interface,
 *          otherwise IncompatibleClassChangeError occurs.
 * @modules jdk.compiler
 * @run main MethodInvocationLinkageChecks
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class MethodInvocationLinkageChecks {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        Path d = Files.createTempDirectory("jls151243");
        try {
            // --- Q not accessible: public Q reduced to package-private
            write(d, "p/Q.java", "package p; public class Q { public static int m() { return 1; } }");
            write(d, "ClientQ.java", "public class ClientQ { public static void main(String[] a) { System.out.println(p.Q.m()); } }");
            // --- m not found: method removed from R
            write(d, "p/R.java", "package p; public class R { public static int m() { return 1; } }");
            write(d, "ClientR.java", "public class ClientR { public static void main(String[] a) { System.out.println(p.R.m()); } }");
            // --- m not accessible: public m reduced to package-private
            write(d, "p/S.java", "package p; public class S { public int m() { return 1; } }");
            write(d, "ClientS.java", "public class ClientS { public static void main(String[] a) { System.out.println(new p.S().m()); } }");
            // --- interface mode: C no longer implements I
            write(d, "I.java", "public interface I { default int m() { return 1; } }");
            write(d, "C.java", "public class C implements I { }");
            write(d, "ClientI.java", "public class ClientI { public static void main(String[] a) { I i = new C(); System.out.println(i.m()); } }");

            javac(d, "p/Q.java", "ClientQ.java", "p/R.java", "ClientR.java",
                    "p/S.java", "ClientS.java", "I.java", "C.java", "ClientI.java");
            check(run(d, javaBin(), "-cp", ".", "ClientQ").contains("1"), "baseline Q");
            check(run(d, javaBin(), "-cp", ".", "ClientR").contains("1"), "baseline R");
            check(run(d, javaBin(), "-cp", ".", "ClientS").contains("1"), "baseline S");
            check(run(d, javaBin(), "-cp", ".", "ClientI").contains("1"), "baseline I");

            write(d, "p/Q.java", "package p; class Q { public static int m() { return 1; } }");
            javac(d, "p/Q.java");
            check(run(d, javaBin(), "-cp", ".", "ClientQ").contains("IllegalAccessError"),
                    "inaccessible Q throws IllegalAccessError");

            write(d, "p/R.java", "package p; public class R { }");
            javac(d, "p/R.java");
            check(run(d, javaBin(), "-cp", ".", "ClientR").contains("NoSuchMethodError"),
                    "missing m throws NoSuchMethodError");

            write(d, "p/S.java", "package p; public class S { int m() { return 1; } }");
            javac(d, "p/S.java");
            check(run(d, javaBin(), "-cp", ".", "ClientS").contains("IllegalAccessError"),
                    "inaccessible m throws IllegalAccessError");

            write(d, "C.java", "public class C { }");
            javac(d, "C.java");
            check(run(d, javaBin(), "-cp", ".", "ClientI").contains("IncompatibleClassChangeError"),
                    "target no longer implements interface throws IncompatibleClassChangeError");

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
