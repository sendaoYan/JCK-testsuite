/*
 * @test
 * @summary JLS 13.4.18: adding or removing the native modifier of a method does not break pre-existing binaries. Removing native lets a pre-existing binary that invokes the method run normally; adding native links the pre-existing binary and fails only at invocation time with UnsatisfiedLinkError.
 * @modules jdk.compiler
 * @run main NativeMethodChange
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class NativeMethodChange {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) throws Exception {
        Path d1 = Files.createTempDirectory("jls13418-nmc-del");
        Path d2 = Files.createTempDirectory("jls13418-nmc-add");
        try {
            // Deleting the native modifier: pre-existing Client invokes C.m().
            write(d1, "C.java", "class C { native int m(); }");
            write(d1, "Client.java", "public class Client { public static void main(String[] a){ C c = new C(); System.out.println(\"created\"); System.out.println(c.m()); } }");
            javac(d1, "C.java", "Client.java");
            write(d1, "C.java", "class C { int m(){ return 1; } }");
            javac(d1, "C.java");
            String out = run(d1, javaBin(), "-cp", ".", "Client");
            check(out.startsWith("exit=0"), "client exits normally after native removed");
            check(out.contains("\ncreated\n"), "client ran after native removed");
            check(out.contains("\n1\n"), "pre-existing client invoked m() and got 1");

            // Adding the native modifier: pre-existing Client invokes C.m();
            // linking succeeds, invocation throws UnsatisfiedLinkError.
            write(d2, "C.java", "class C { int m(){ return 1; } }");
            write(d2, "Client.java", "public class Client { public static void main(String[] a){ C c = new C(); System.out.println(\"created\"); System.out.println(c.m()); } }");
            javac(d2, "C.java", "Client.java");
            write(d2, "C.java", "class C { native int m(); }");
            javac(d2, "C.java");
            out = run(d2, javaBin(), "-cp", ".", "Client");
            check(out.contains("\ncreated\n"), "client linked and instantiated C after native added");
            check(out.contains("UnsatisfiedLinkError"), "invoking new native method throws UnsatisfiedLinkError");
            check(!out.contains("NoSuchMethodError"), "no NoSuchMethodError");
            check(!out.contains("IncompatibleClassChangeError"), "no IncompatibleClassChangeError");
            System.out.println("PASS (" + passed + " assertions)");
        } finally {
            deleteRecursively(d1);
            deleteRecursively(d2);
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
