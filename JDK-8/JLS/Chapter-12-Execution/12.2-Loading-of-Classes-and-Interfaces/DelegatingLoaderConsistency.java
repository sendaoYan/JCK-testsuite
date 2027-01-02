/*
 * @test
 * @summary JLS 12.2 (Java SE 8): if class loader L1 delegates loading of a class C to
 *          another loader L2, then for every type T occurring as the direct superclass,
 *          a direct superinterface, a field type, a parameter type, or a return type in
 *          C's binary, L1 and L2 return the same Class object for T.
 * @modules jdk.compiler
 * @run main DelegatingLoaderConsistency
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class DelegatingLoaderConsistency {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) throws Exception {
        Path d = Files.createTempDirectory("jls122-del");
        try {
            write(d, "T.java", "public class T { }");
            write(d, "C.java",
                    "public class C {"
                    + " public T f;"
                    + " public C(T t) { this.f = t; }"
                    + " public T m(T t) { return t; }"
                    + " }");
            javac(d, "T.java", "C.java");

            java.net.URLClassLoader l2 = new java.net.URLClassLoader(
                    new java.net.URL[] { d.toUri().toURL() }, null);
            try {
                DelegatingLoader l1 = new DelegatingLoader(l2);
                Class<?> c = l1.loadClass("C");
                check(c.getClassLoader() == l2, "L1 delegated definition of C to L2");
                Class<?> t2 = l2.loadClass("T");
                Class<?> t1 = l1.loadClass("T");
                check(t1 == t2, "L1 and L2 return the same Class object for T");

                check(c.getDeclaredField("f").getType() == t2,
                        "field type resolves to L2's T");
                check(c.getDeclaredField("f").getType() == t1,
                        "field type resolves to L1's T");
                java.lang.reflect.Method m = c.getDeclaredMethod("m", t2);
                check(m.getParameterTypes()[0] == t2, "method parameter type is L2's T");
                check(m.getReturnType() == t2, "method return type is L2's T");
                java.lang.reflect.Constructor<?> k = c.getDeclaredConstructor(t2);
                check(k.getParameterTypes()[0] == t2, "constructor parameter type is L2's T");
            } finally {
                l2.close();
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


    static class DelegatingLoader extends ClassLoader {
        private final ClassLoader delegate;
        DelegatingLoader(ClassLoader delegate) {
            super(null);
            this.delegate = delegate;
        }
        protected Class<?> loadClass(String name, boolean resolve)
                throws ClassNotFoundException {
            return delegate.loadClass(name);
        }
    }
}
