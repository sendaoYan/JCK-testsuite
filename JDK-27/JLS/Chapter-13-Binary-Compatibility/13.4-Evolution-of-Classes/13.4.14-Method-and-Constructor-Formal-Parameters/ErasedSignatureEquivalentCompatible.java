/*
 * @test
 * @summary JLS 13.4.14: for purposes of binary compatibility, adding or deleting a
 *          method whose signature involves type variables or parameterized types
 *          is equivalent to the addition or deletion of a method whose signature
 *          is the erasure of its signature; changing List<String> to raw List
 *          and <T> void m(T) to void m(Object) preserves the erased descriptor
 *          and does not break pre-existing binaries.
 * @modules jdk.compiler
 * @run main ErasedSignatureEquivalentCompatible
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class ErasedSignatureEquivalentCompatible {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        Path d = Files.createTempDirectory("jls13414-es");
        try {
            // Parameterized type -> raw type (same erasure List).
            Path s1 = Files.createDirectories(d.resolve("param"));
            write(s1, "C.java",
                    "import java.util.List;\n"
                    + "class C { void m(List<String> l) { System.out.println(\"gen \" + l); } }");
            write(s1, "Client.java",
                    "import java.util.Arrays;\n"
                    + "public class Client { public static void main(String[] a) {"
                    + " new C().m(Arrays.asList(\"a\", \"b\")); } }");
            javac(s1, "C.java", "Client.java");
            String before1 = run(s1, javaBin(), "-cp", ".", "Client");
            check(before1.equals("exit=0\ngen [a, b]\n"), "before: parameterized signature: " + before1);
            write(s1, "C.java",
                    "import java.util.List;\n"
                    + "class C { void m(List l) { System.out.println(\"raw \" + l); } }");
            javac(s1, "C.java");
            String after1 = run(s1, javaBin(), "-cp", ".", "Client");
            check(after1.equals("exit=0\nraw [a, b]\n"),
                    "after List<String> -> raw List: same erasure, old binary still runs: " + after1);

            // Type variable -> its erasure Object (same erased descriptor).
            Path s2 = Files.createDirectories(d.resolve("tvar"));
            write(s2, "C.java",
                    "class C { <T> void m(T t) { System.out.println(\"old \" + t); } }");
            write(s2, "Client.java",
                    "public class Client { public static void main(String[] a) {"
                    + " new C().m(\"x\"); } }");
            javac(s2, "C.java", "Client.java");
            String before2 = run(s2, javaBin(), "-cp", ".", "Client");
            check(before2.equals("exit=0\nold x\n"), "before: type-variable signature: " + before2);
            write(s2, "C.java",
                    "class C { void m(Object t) { System.out.println(\"new \" + t); } }");
            javac(s2, "C.java");
            String after2 = run(s2, javaBin(), "-cp", ".", "Client");
            check(after2.equals("exit=0\nnew x\n"),
                    "after <T> void m(T) -> void m(Object): same erasure, old binary still runs: " + after2);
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
    static void javacArgs(Path d, String... args) throws Exception {
        String[] c = new String[args.length + 1];
        c[0] = javacBin();
        System.arraycopy(args, 0, c, 1, args.length);
        String out = run(d, c);
        if (!out.startsWith("exit=0")) throw new AssertionError("javac failed:\n" + out);
    }
    static String run(Path d, String... cmd) throws Exception {
        // Keep stdout separate from stderr: launcher notices on stderr must not
        // satisfy stdout assertions; drop JAVA_TOOL_OPTIONS/_JAVA_OPTIONS so
        // child behaviour is host-independent.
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
        boolean finished = p.waitFor(60, java.util.concurrent.TimeUnit.SECONDS);
        if (!finished) {
            p.destroyForcibly();
            p.waitFor(10, java.util.concurrent.TimeUnit.SECONDS);
            throw new AssertionError("subprocess timed out after 60s: "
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
