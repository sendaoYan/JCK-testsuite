/*
 * @test
 * @summary JLS 13.4.12: adding a method or constructor to a class does not break pre-existing binaries that use existing members; adding a constructor suppresses the implicit default constructor and effectively deletes it, causing NoSuchMethodError for a pre-existing binary that invokes it; deleting a method from a subclass does not break a pre-existing binary when a matching method is declared in a superclass.
 * @modules jdk.compiler
 * @run main AddMethod
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class AddMethod {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) throws Exception {
        Path d1 = Files.createTempDirectory("jls13412-am-add");
        Path d2 = Files.createTempDirectory("jls13412-am-ctor");
        Path d3 = Files.createTempDirectory("jls13412-am-super");
        try {
            // Adding a method: pre-existing Client calls existing C.m().
            write(d1, "C.java", "class C { int m(){ return 1; } }");
            write(d1, "Client.java", "public class Client { public static void main(String[] a){ System.out.println(new C().m()); } }");
            javac(d1, "C.java", "Client.java");
            write(d1, "C.java", "class C { int m(){ return 1; } int m(int x){ return 2; } int added(){ return 3; } }");
            javac(d1, "C.java");
            String out = run(d1, javaBin(), "-cp", ".", "Client");
            check(out.startsWith("exit=0"), "old client exits normally after method added");
            check(out.contains("\n1\n"), "pre-existing client still invokes original m()");

            // Adding a constructor suppresses the implicit default constructor:
            // pre-existing Client invoking new C() gets NoSuchMethodError.
            write(d2, "C.java", "class C { }");
            write(d2, "Client.java", "public class Client { public static void main(String[] a){ new C(); System.out.println(\"ok\"); } }");
            javac(d2, "C.java", "Client.java");
            write(d2, "C.java", "class C { C(int x) { } }");
            javac(d2, "C.java");
            out = run(d2, javaBin(), "-cp", ".", "Client");
            check(out.contains("NoSuchMethodError"), "removed implicit default constructor yields NoSuchMethodError");
            check(out.contains("<init>()V"), "NoSuchMethodError names the default constructor");

            // Deleting a method from Sub while Hyper declares a matching method:
            // pre-existing Client still resolves to Hyper.m().
            write(d3, "Hyper.java", "class Hyper { int m(){ return 1; } }");
            write(d3, "Sub.java", "class Sub extends Hyper { int m(){ return 2; } }");
            write(d3, "Client.java", "public class Client { public static void main(String[] a){ System.out.println(new Sub().m()); } }");
            javac(d3, "Hyper.java", "Sub.java", "Client.java");
            write(d3, "Sub.java", "class Sub extends Hyper { }");
            javac(d3, "Sub.java");
            out = run(d3, javaBin(), "-cp", ".", "Client");
            check(out.startsWith("exit=0"), "old client exits normally after Sub.m() deleted");
            check(out.contains("\n1\n"), "old client resolves to inherited Hyper.m()");
            System.out.println("PASS (" + passed + " assertions)");
        } finally {
            deleteRecursively(d1);
            deleteRecursively(d2);
            deleteRecursively(d3);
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
