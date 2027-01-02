/*
 * @test
 * @summary JLS 13.5.7 (Example 13.5.7-1): adding a default method to an
 *          interface is a binary-compatible change: a pre-existing binary links
 *          without error. However, an invocation throws
 *          IncompatibleClassChangeError when its qualifying interface is a
 *          subinterface of two interfaces that each declare a default method
 *          with the same signature and neither is a subinterface of the other.
 * @modules jdk.compiler
 * @run main InterfaceMethodChange
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class InterfaceMethodChange {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) throws Exception {
        Path d = Files.createTempDirectory("jls1357");
        try {
            write(d, "Painter.java",
                    "interface Painter { default void draw() { System.out.println(\"Here's a picture...\"); } }");
            write(d, "Cowboy.java", "interface Cowboy {}");
            write(d, "CowboyArtist.java",
                    "public class CowboyArtist implements Cowboy, Painter {"
                    + " public static void main(String... args) { new CowboyArtist().draw(); } }");
            javac(d, "Painter.java", "Cowboy.java", "CowboyArtist.java");

            String before = run(d, javaBin(), "-cp", ".", "CowboyArtist");
            check(before.equals("exit=0\nHere's a picture...\n"),
                    "pre-existing binary before the change: " + before);

            // Add a conflicting default method to Cowboy; recompile only Cowboy.
            write(d, "Cowboy.java",
                    "interface Cowboy { default void draw() { System.out.println(\"Bang!\"); } }");
            javac(d, "Cowboy.java");

            String after = run(d, javaBin(), "-cp", ".", "CowboyArtist");
            check(!after.startsWith("exit=0"), "invocation must fail after default clash: " + after);
            check(after.contains("IncompatibleClassChangeError"),
                    "output contains IncompatibleClassChangeError: " + after);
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
