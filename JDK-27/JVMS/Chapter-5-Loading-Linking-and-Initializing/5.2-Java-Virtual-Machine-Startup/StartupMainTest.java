/*
 * @test
 * @summary JVMS 5.2 (with JLS 12.1.4): the JVM starts by linking and
 *          initializing the initial class and then invoking its main method
 *          with the command-line arguments.  The static initializer runs
 *          before main and arguments are delivered.
 * @run main StartupMainTest
 */

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

public class StartupMainTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static final class Result {
        final int exit;
        final String out;
        Result(int exit, String out) { this.exit = exit; this.out = out; }
    }

    static Result run(Path dir, String... args) throws Exception {
        String[] cmd = new String[args.length + 3];
        cmd[0] = System.getProperty("java.home") + "/bin/java";
        cmd[1] = "-cp";
        cmd[2] = dir.toString();
        System.arraycopy(args, 0, cmd, 3, args.length);
        Process p = new ProcessBuilder(cmd).directory(dir.toFile())
                .redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes());
        if (!p.waitFor(30, TimeUnit.SECONDS)) {
            p.destroyForcibly();
            throw new AssertionError("child did not exit");
        }
        return new Result(p.exitValue(), out);
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("startup");
        try {
            Files.writeString(dir.resolve("Main.java"), String.join("\n",
                    "public class Main {",
                    "    static { System.out.println(\"init\"); }",
                    "    public static void main(String[] args) {",
                    "        System.out.println(\"main:\" + args.length + \":\" + String.join(\",\", args));",
                    "    }",
                    "}"));
            String javac = System.getProperty("java.home") + "/bin/javac";
            Process jc = new ProcessBuilder(javac, "Main.java")
                    .directory(dir.toFile()).redirectErrorStream(true).start();
            String jcOut = new String(jc.getInputStream().readAllBytes());
            if (!jc.waitFor(30, TimeUnit.SECONDS) || jc.exitValue() != 0)
                throw new AssertionError("javac failed: " + jcOut);

            Result r = run(dir, "Main", "alpha", "beta");
            check(r.exit == 0, "Main exited 0, got " + r.exit + " out=" + r.out);
            int iInit = r.out.indexOf("init");
            int iMain = r.out.indexOf("main:");
            check(iInit >= 0 && iMain > iInit,
                    "static initializer runs before main, out=" + r.out);
            check(r.out.contains("main:2:alpha,beta"),
                    "main receives the command-line arguments, out=" + r.out);
        } finally { deleteRecursively(dir); }

        System.out.println("PASS (" + passed + " assertions)");
    }

    static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (java.util.stream.Stream<Path> s = Files.walk(p)) {
            s.sorted(java.util.Comparator.reverseOrder())
             .forEach(x -> { try { Files.deleteIfExists(x); } catch (Exception ignore) { } });
        } catch (Exception ignore) { }
    }
}
