/*
 * @test
 * @summary JLS 13.1 (Java SE 8, items 11-12): compiler-emitted constructs that do not
 *          correspond to source-declared constructs are marked synthetic (e.g. bridge
 *          methods), while a default constructor is implicitly declared in source and
 *          is not synthetic; implicitly declared formal parameters (inner class this$0,
 *          enum valueOf name) are marked mandated, reflected as Parameter.isImplicit().
 *          javac emits the MethodParameters flags only when compiling with -parameters.
 * @modules jdk.compiler
 * @run main SyntheticAndMandatedFlags
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class SyntheticAndMandatedFlags {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) throws Exception {
        Path d = Files.createTempDirectory("jls131-syn");
        try {
            write(d, "Outer.java", "public class Outer { public class Inner { } }");
            write(d, "DefaultCtor.java", "public class DefaultCtor { }");
            write(d, "Base.java", "public class Base<T> { public T get() { return null; } }");
            write(d, "Sub.java",
                    "public class Sub extends Base<String> { public String get() { return \"x\"; } }");
            write(d, "E.java", "public enum E { A, B }");
            javacArgs(d, "-parameters", "-d", ".",
                    "Outer.java", "DefaultCtor.java", "Base.java", "Sub.java", "E.java");

            java.net.URLClassLoader cl = new java.net.URLClassLoader(
                    new java.net.URL[] { d.toUri().toURL() }, null);
            try {
                Class<?> defaultCtor = cl.loadClass("DefaultCtor");
                check(!defaultCtor.getDeclaredConstructors()[0].isSynthetic(),
                        "default constructor is implicitly declared in source, not synthetic");

                Class<?> sub = cl.loadClass("Sub");
                boolean bridgeFound = false;
                for (java.lang.reflect.Method m : sub.getDeclaredMethods()) {
                    if (m.isBridge()) {
                        bridgeFound = true;
                        check(m.isSynthetic(), "bridge method is marked synthetic");
                    }
                }
                check(bridgeFound, "bridge method present in Sub");

                Class<?> inner = cl.loadClass("Outer$Inner");
                java.lang.reflect.Constructor<?> ic = inner.getDeclaredConstructors()[0];
                check(ic.getParameterCount() == 1, "inner class constructor has one implicit parameter");
                check(ic.getParameters()[0].isImplicit(), "inner this$0 parameter is mandated");
                check(!ic.getParameters()[0].isSynthetic(), "mandated parameter is not synthetic");

                Class<?> e = cl.loadClass("E");
                java.lang.reflect.Method valueOf = e.getDeclaredMethod("valueOf", String.class);
                check(valueOf.getParameters()[0].isImplicit(),
                        "enum valueOf parameter is mandated");
            } finally {
                cl.close();
            }
        } finally {
            deleteRecursively(d);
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
