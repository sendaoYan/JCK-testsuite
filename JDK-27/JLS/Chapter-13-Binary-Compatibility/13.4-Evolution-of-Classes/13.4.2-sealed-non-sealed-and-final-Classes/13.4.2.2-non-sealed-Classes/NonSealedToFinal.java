/*
 * @test
 * @summary JLS 13.4.2.2: changing a class declared sealed to be declared
 *          non-sealed does not break compatibility with pre-existing binaries;
 *          likewise changing a class declared final to be declared non-sealed
 *          does not break compatibility with pre-existing binaries.
 * @modules jdk.compiler
 * @run main NonSealedToFinal
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class NonSealedToFinal {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) throws Exception {
        Path d = Files.createTempDirectory("jls13422-ns");
        try {
            // Rule 1: sealed -> non-sealed does not break pre-existing binaries.
            Path s1 = Files.createDirectories(d.resolve("sealed_to_nonsealed"));
            write(s1, "S.java", "public sealed class S permits Sub { }");
            write(s1, "Sub.java", "public sealed class Sub extends S permits Deep { }");
            write(s1, "Deep.java", "public final class Deep extends Sub { }");
            write(s1, "Client.java",
                    "public class Client { public static void main(String[] a){ new Deep(); System.out.println(\"ok\"); } }");
            javac(s1, "S.java", "Sub.java", "Deep.java", "Client.java");
            write(s1, "Sub.java", "public non-sealed class Sub extends S { }");
            javac(s1, "Sub.java");
            String out1 = run(s1, javaBin(), "-cp", ".", "Client");
            check(out1.equals("exit=0\nok\n"),
                    "sealed->non-sealed: pre-existing Client still runs: " + out1);

            // Rule 2: final -> non-sealed does not break pre-existing binaries,
            // and new subclasses may now extend the class.
            Path s2 = Files.createDirectories(d.resolve("final_to_nonsealed"));
            write(s2, "S.java", "public sealed class S permits F { }");
            write(s2, "F.java", "public final class F extends S { }");
            write(s2, "Client.java",
                    "public class Client { public static void main(String[] a){ new F(); System.out.println(\"ok\"); } }");
            javac(s2, "S.java", "F.java", "Client.java");
            write(s2, "F.java", "public non-sealed class F extends S { }");
            javac(s2, "F.java");
            String out2 = run(s2, javaBin(), "-cp", ".", "Client");
            check(out2.equals("exit=0\nok\n"),
                    "final->non-sealed: pre-existing Client still runs: " + out2);
            write(s2, "G.java", "public class G extends F { }");
            write(s2, "UseG.java",
                    "public class UseG { public static void main(String[] a){ new G(); System.out.println(\"gok\"); } }");
            javac(s2, "G.java", "UseG.java");
            String out3 = run(s2, javaBin(), "-cp", ".", "UseG");
            check(out3.equals("exit=0\ngok\n"),
                    "final->non-sealed: new subclass G extends F compiles and runs: " + out3);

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
