/*
 * @test
 * @summary JVMS 5.3.2: when a user-defined class loader cannot locate a class
 *          needed at run time, loading fails with NoClassDefFoundError whose
 *          cause is the ClassNotFoundException thrown by the loader.  The
 *          error is thrown at the point of use (the new B() instruction), not
 *          when the referencing class A is loaded.
 * @modules jdk.compiler
 * @run main NoClassDefFoundErrorTest
 */

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

public class NoClassDefFoundErrorTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final class RunResult {
        final int exit;
        final String out;
        RunResult(int exit, String out) { this.exit = exit; this.out = out; }
    }

    static String javaBin() { return System.getProperty("java.home") + "/bin/java"; }
    static String javacBin() { return System.getProperty("java.home") + "/bin/javac"; }

    static void write(Path dir, String name, String content) throws IOException {
        Files.writeString(dir.resolve(name), content);
    }

    static void javac(Path dir, String... files) throws Exception {
        String[] cmd = new String[files.length + 1];
        cmd[0] = javacBin();
        System.arraycopy(files, 0, cmd, 1, files.length);
        Process p = new ProcessBuilder(cmd).directory(dir.toFile())
            .redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes());
        if (!p.waitFor(30, TimeUnit.SECONDS)) { p.destroyForcibly(); throw new AssertionError("child did not exit"); }
        if (p.exitValue() != 0) throw new AssertionError("javac failed: " + out);
    }

    static RunResult run(Path dir, String mainClass) throws Exception {
        Process p = new ProcessBuilder(javaBin(), "-cp", dir.toString(), mainClass)
            .redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes());
        if (!p.waitFor(30, TimeUnit.SECONDS)) { p.destroyForcibly(); throw new AssertionError("child did not exit"); }
        return new RunResult(p.exitValue(), out);
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("ncdfe");
        try {
        String aSrc = String.join("\n",
            "public class A {",
            "    public static void main(String[] x) {",
            "        System.out.println(\"BEFORE_USE\");",
            "        try {",
            "            new B();",
            "            System.out.println(\"UNEXPECTED_SUCCESS\");",
            "        } catch (NoClassDefFoundError e) {",
            "            System.out.println(\"CAUGHT_NCDFE\");",
            "            Throwable cause = e.getCause();",
            "            System.out.println(\"CAUSE=\" + (cause == null ? \"null\" : cause.getClass().getName()));",
            "            if (!(cause instanceof ClassNotFoundException)) {",
            "                throw new AssertionError(\"cause is not ClassNotFoundException\", e);",
            "            }",
            "        }",
            "    }",
            "}");
        write(dir, "A.java", aSrc);
        write(dir, "B.java", "public class B {}");
        javac(dir, "A.java", "B.java");

        // Remove the class needed at link/run time.
        Files.delete(dir.resolve("B.class"));

        RunResult r = run(dir, "A");
        check(r.out.contains("BEFORE_USE"),
                "A loaded and reached the use point (out=" + r.out + ")");
        check(r.out.contains("CAUGHT_NCDFE"),
                "NoClassDefFoundError thrown at new B() (out=" + r.out + ")");
        check(r.out.contains("CAUSE=java.lang.ClassNotFoundException"),
                "NoClassDefFoundError cause is ClassNotFoundException (out=" + r.out + ")");
        check(!r.out.contains("UNEXPECTED_SUCCESS"),
                "new B() did not succeed (out=" + r.out + ")");
        check(r.exit == 0, "A exited normally after catching (exit=" + r.exit
                + ", out=" + r.out + ")");

        System.out.println("PASS (" + passed + " assertions)");

        } finally {

            deleteRecursively(dir);

        }
    }

    static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (java.util.stream.Stream<Path> s = Files.walk(p)) {
            s.sorted(java.util.Comparator.reverseOrder())
             .forEach(x -> { try { Files.deleteIfExists(x); } catch (Exception ignore) { } });
        } catch (Exception ignore) { }
    }
}
