/*
 * @test
 * @summary JLS 12.3.3 (Java SE 8): resolution of a symbolic reference for instance
 *          creation that turns out to name an interface or an abstract class throws
 *          InstantiationError; the reflective Class.newInstance throws
 *          InstantiationException.
 * @modules jdk.compiler
 * @run main InstantiationErrorResolution
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class InstantiationErrorResolution {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) throws Exception {
        Path d1 = Files.createTempDirectory("jls1233-abs");
        Path d2 = Files.createTempDirectory("jls1233-iface");
        try {
            // (a) pre-existing binary creates instances of a class that becomes abstract.
            write(d1, "C.java", "public class C { public C() { } }");
            write(d1, "Client.java",
                    "public class Client { public static void main(String[] a) throws Exception {"
                    + " try { new C(); System.out.println(\"NOERR-new\"); }"
                    + " catch (InstantiationError e) { System.out.println(\"new:InstantiationError\"); }"
                    + " try { C.class.newInstance(); System.out.println(\"NOERR-refl\"); }"
                    + " catch (InstantiationException e) { System.out.println(\"refl:InstantiationException\"); }"
                    + " } }");
            javac(d1, "C.java", "Client.java");
            write(d1, "C.java", "public abstract class C { public C() { } }");
            javac(d1, "C.java");
            String out1 = run(d1, javaBin(), "-cp", ".", "Client");
            check(out1.startsWith("exit=0"), "abstract-case client exits normally: " + out1);
            check(out1.contains("new:InstantiationError"), "instance creation of abstract class throws InstantiationError: " + out1);
            check(out1.contains("refl:InstantiationException"), "reflective instantiation throws InstantiationException: " + out1);

            // (b) pre-existing binary creates instances of a class that becomes an interface.
            write(d2, "D.java", "public class D { public D() { } }");
            write(d2, "ClientD.java",
                    "public class ClientD { public static void main(String[] a) throws Exception {"
                    + " try { new D(); System.out.println(\"NOERR-new\"); }"
                    + " catch (InstantiationError e) { System.out.println(\"new:InstantiationError\"); }"
                    + " try { D.class.newInstance(); System.out.println(\"NOERR-refl\"); }"
                    + " catch (InstantiationException e) { System.out.println(\"refl:InstantiationException\"); }"
                    + " } }");
            javac(d2, "D.java", "ClientD.java");
            write(d2, "D.java", "public interface D { }");
            javac(d2, "D.java");
            String out2 = run(d2, javaBin(), "-cp", ".", "ClientD");
            check(out2.startsWith("exit=0"), "interface-case client exits normally: " + out2);
            check(out2.contains("new:InstantiationError"), "instance creation of interface throws InstantiationError: " + out2);
            check(out2.contains("refl:InstantiationException"), "reflective instantiation of interface throws InstantiationException: " + out2);
        } finally {
            deleteRecursively(d1);
            deleteRecursively(d2);
        }
        System.out.println("PASS (" + passed + " assertions)");
    }

    static String jdkHome() {
        String h = System.getProperty("java.home");
        java.io.File f = new java.io.File(h);
        return "jre".equals(f.getName()) ? f.getParent() : h;
    }
    static String javaBin() { return jdkHome() + "/bin/java"; }
    static String javacBin() { return jdkHome() + "/bin/javac"; }
    static String javapBin() { return jdkHome() + "/bin/javap"; }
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
    static void javacArgs(Path d, String... args) throws Exception {
        String[] c = new String[args.length + 1];
        c[0] = javacBin();
        System.arraycopy(args, 0, c, 1, args.length);
        String out = run(d, c);
        if (!out.startsWith("exit=0")) throw new AssertionError("javac failed:\n" + out);
    }
    static String run(Path d, String... cmd) throws Exception {
        // Keep stdout separate from stderr: the launcher writes
        // "Picked up JAVA_TOOL_OPTIONS: ..." (and other JVM notices) to
        // stderr, which would otherwise satisfy loose contains("1"/"2"/"5")
        // assertions and make them tautological. Assert on stdout only, and
        // drop JAVA_TOOL_OPTIONS/_JAVA_OPTIONS so child behaviour is the same
        // on every host regardless of the caller's environment.
        ProcessBuilder pb = new ProcessBuilder(cmd).directory(d.toFile());
        pb.environment().remove("JAVA_TOOL_OPTIONS");
        pb.environment().remove("_JAVA_OPTIONS");
        Process p = pb.start();
        // Drain stdout and stderr concurrently so neither pipe can fill up and
        // deadlock the child; then wait with a hard bound and kill on timeout.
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
