/*
 * @test
 * @summary JLS 13.4.4 (Example 13.4.4-1): changing the direct superclass so that a
 *          superclass relationship is lost causes a VerifyError when a pre-existing
 *          binary is linked.
 * @modules jdk.compiler
 * @run main SuperclassChangeVerifyError
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class SuperclassChangeVerifyError {
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("jls1344");
        try {
        write(dir, "Hyper.java", "public class Hyper { char h = 'h'; }");
        write(dir, "Super.java", "public class Super extends Hyper { char s = 's'; }");
        write(dir, "Test.java",
                "public class Test { public static void printH(Hyper h) { System.out.println(h.h); } "
                        + "public static void main(String[] a) { printH(new Super()); } }");
        javac(dir, "Hyper.java", "Super.java", "Test.java");

        // New Super is no longer a subclass of Hyper.
        write(dir, "Super.java", "public class Super { char s = 's'; }");
        javac(dir, "Super.java");

        String out = run(dir, javaBin(), "-cp", ".", "Test");
        if (!out.contains("VerifyError"))
            throw new AssertionError("expected VerifyError, got:\n" + out);
        System.out.println("PASS");
        } finally {
            deleteRecursively(dir);
        }
    }

    static String jdkHome() {
        String h = System.getProperty("java.home");
        java.io.File f = new java.io.File(h);
        return "jre".equals(f.getName()) ? f.getParent() : h;
    }
    static String javaBin() { return jdkHome() + "/bin/java"; }
    static String javacBin() { return jdkHome() + "/bin/javac"; }

    static void write(Path dir, String name, String content) throws IOException {
        Path p = dir.resolve(name);
        if (p.getParent() != null) Files.createDirectories(p.getParent());
        Files.writeString(p, content);
    }

    static void javac(Path dir, String... files) throws Exception {
        String[] cmd = new String[files.length + 5];
        cmd[0] = javacBin();
        cmd[1] = "-cp"; cmd[2] = ".";
        cmd[3] = "-d";  cmd[4] = ".";
        System.arraycopy(files, 0, cmd, 5, files.length);
        String out = run(dir, cmd);
        if (!out.startsWith("exit=0")) throw new AssertionError("javac failed:\n" + out);
    }

    static String run(Path dir, String... cmd) throws Exception {
        // Keep stdout separate from stderr: launcher notices such as
        // "Picked up JAVA_TOOL_OPTIONS: ..." go to stderr and would otherwise
        // satisfy loose contains("1"/"2"/"5") assertions. Assert stdout only,
        // and drop JAVA_TOOL_OPTIONS/_JAVA_OPTIONS for deterministic output.
        ProcessBuilder pb = new ProcessBuilder(cmd).directory(dir.toFile());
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
