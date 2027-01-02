/*
 * @test
 * @summary JLS 13.4.9: changing a field that was not declared final to be
 *          declared final can break compatibility with pre-existing binaries
 *          that attempt to assign new values to the field (IllegalAccessError);
 *          deleting the final modifier does not break compatibility with
 *          pre-existing binaries.
 * @modules jdk.compiler
 * @run main NonFinalToFinalField
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class NonFinalToFinalField {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) throws Exception {
        Path d = Files.createTempDirectory("jls1349-nftf");
        try {
            // static non-final -> static final: old binary's putstatic fails.
            Path s1 = Files.createDirectories(d.resolve("nonfinal_to_final"));
            write(s1, "C.java", "class C { static int f = 1; }");
            write(s1, "Client.java",
                    "public class Client { public static void main(String[] a){ C.f = 2; System.out.println(C.f); } }");
            javac(s1, "C.java", "Client.java");
            String before = run(s1, javaBin(), "-cp", ".", "Client");
            check(before.equals("exit=0\n2\n"), "before: assignment succeeds: " + before);
            write(s1, "C.java", "class C { static final int f = 1; }");
            javac(s1, "C.java");
            String after = run(s1, javaBin(), "-cp", ".", "Client");
            check(!after.startsWith("exit=0"), "assignment to final field must fail: " + after);
            check(after.contains("IllegalAccessError"),
                    "output contains IllegalAccessError: " + after);

            // Deleting final does not break pre-existing binaries.
            Path s2 = Files.createDirectories(d.resolve("final_deleted"));
            write(s2, "D.java", "class D { final int g = 1; }");
            write(s2, "Client2.java",
                    "public class Client2 { public static void main(String[] a){ System.out.println(new D().g); } }");
            javac(s2, "D.java", "Client2.java");
            write(s2, "D.java", "class D { int g = 1; }");
            javac(s2, "D.java");
            String deleted = run(s2, javaBin(), "-cp", ".", "Client2");
            check(deleted.equals("exit=0\n1\n"),
                    "deleting final does not break pre-existing binary: " + deleted);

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
