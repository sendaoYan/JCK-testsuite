/*
 * @test
 * @summary JLS 13.1 (Java SE 8, item 5): a method reference is compiled to a symbolic
 *          reference to the erasure of the qualifying type. super.m() qualifies as the
 *          direct superclass; TypeName.super.m() qualifies as the superclass of a class
 *          TypeName, or TypeName itself when it is an interface; for an intersection
 *          type V1 & ... & Vn the qualifying type is V1.
 * @modules jdk.compiler
 * @run main SymbolicReferenceQualifyingType
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class SymbolicReferenceQualifyingType {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) throws Exception {
        Path d = Files.createTempDirectory("jls131-qtype");
        try {
            write(d, "C.java",
                    "public class C extends DirectSuper { public void m() { super.m(); } }\n"
                    + "class DirectSuper { public void m() {} }");
            write(d, "Impl.java",
                    "interface SuperOfX { default void m() {} }\n"
                    + "interface X2 extends SuperOfX { }\n"
                    + "class Impl implements X2 { public void m() { X2.super.m(); } }");
            write(d, "Outer.java",
                    "class S { public void m() {} }\n"
                    + "class Outer extends S { class Inner { void m() { Outer.super.m(); } } }");
            write(d, "Uses.java",
                    "import java.io.Serializable;\n"
                    + "class Uses { void g(Object o) {"
                    + " Comparable c = (Comparable & Serializable) o;"
                    + " c.compareTo(\"x\"); } }");
            javac(d, "C.java", "Impl.java", "Outer.java", "Uses.java");

            String cJp = run(d, javapBin(), "-c", "-p", "C.class");
            check(cJp.contains("invokespecial") && cJp.contains("Method DirectSuper.m:()V"),
                    "super.m() targets the direct superclass: " + cJp);

            String implJp = run(d, javapBin(), "-c", "-p", "Impl.class");
            check(implJp.contains("invokespecial")
                    && implJp.contains("InterfaceMethod X2.m:()V"),
                    "X2.super.m() qualifies as the named interface X2: " + implJp);

            String outerJp = run(d, javapBin(), "-c", "-p", "Outer.class");
            check(outerJp.contains("Method S.m:()V"),
                    "Outer.super.m() targets the superclass S of Outer: " + outerJp);

            String usesJp = run(d, javapBin(), "-c", "-p", "Uses.class");
            check(usesJp.contains("invokeinterface")
                    && usesJp.contains("java/lang/Comparable.compareTo"),
                    "intersection type qualifying type is V1 = Comparable: " + usesJp);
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
