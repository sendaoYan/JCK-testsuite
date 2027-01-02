/*
 * @test
 * @summary JVMS 5.7: System.exit initiates orderly shutdown and waits for all
 *          shutdown hooks to finish before terminating with the given status;
 *          Runtime.halt terminates immediately without running shutdown hooks;
 *          a halt invoked from within a shutdown hook stops the remaining
 *          hooks and the VM.
 * @run main JvmTerminationTest
 */

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

public class JvmTerminationTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static final class Result {
        final boolean finished;
        final int exit;
        final String out;
        Result(boolean finished, int exit, String out) {
            this.finished = finished; this.exit = exit; this.out = out;
        }
    }

    static Result run(Path dir, String mainClass) throws Exception {
        String java = System.getProperty("java.home") + "/bin/java";
        Process p = new ProcessBuilder(java, "-cp", dir.toString(), mainClass)
                .directory(dir.toFile()).redirectErrorStream(true).start();
        boolean finished = p.waitFor(20, TimeUnit.SECONDS);
        if (!finished) p.destroyForcibly();
        String out = new String(p.getInputStream().readAllBytes());
        return new Result(finished, finished ? p.exitValue() : -1, out);
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("term");
        try {
            Files.writeString(dir.resolve("ExitTest.java"), String.join("\n",
                    "public class ExitTest {",
                    "    public static void main(String[] a) {",
                    "        Runtime.getRuntime().addShutdownHook(new Thread(() -> {",
                    "            try { Thread.sleep(200); } catch (InterruptedException e) { }",
                    "            System.out.println(\"hookdone\");",
                    "            System.out.flush();",
                    "        }));",
                    "        System.exit(3);",
                    "    }",
                    "}"));
            Files.writeString(dir.resolve("HaltTest.java"), String.join("\n",
                    "public class HaltTest {",
                    "    public static void main(String[] a) {",
                    "        Runtime.getRuntime().addShutdownHook(new Thread(() -> {",
                    "            System.out.println(\"hook\");",
                    "            System.out.flush();",
                    "        }));",
                    "        Runtime.getRuntime().halt(4);",
                    "    }",
                    "}"));
            Files.writeString(dir.resolve("HaltInHookTest.java"), String.join("\n",
                    "public class HaltInHookTest {",
                    "    public static void main(String[] a) {",
                    "        Runtime.getRuntime().addShutdownHook(new Thread(() -> {",
                    "            System.out.println(\"hook1\");",
                    "            System.out.flush();",
                    "            Runtime.getRuntime().halt(5);",
                    "        }));",
                    "        Runtime.getRuntime().addShutdownHook(new Thread(() -> {",
                    "            while (true) { }",
                    "        }));",
                    "        System.exit(0);",
                    "    }",
                    "}"));
            String javac = System.getProperty("java.home") + "/bin/javac";
            Process jc = new ProcessBuilder(javac, "ExitTest.java", "HaltTest.java",
                    "HaltInHookTest.java")
                    .directory(dir.toFile()).redirectErrorStream(true).start();
            String jcOut = new String(jc.getInputStream().readAllBytes());
            if (!jc.waitFor(30, TimeUnit.SECONDS) || jc.exitValue() != 0)
                throw new AssertionError("javac failed: " + jcOut);

            Result r1 = run(dir, "ExitTest");
            check(r1.finished && r1.exit == 3,
                    "System.exit(3) exits 3, got " + r1.exit + " out=" + r1.out);
            check(r1.out.contains("hookdone"),
                    "System.exit waits for shutdown hook to finish, out=" + r1.out);

            Result r2 = run(dir, "HaltTest");
            check(r2.finished && r2.exit == 4,
                    "Runtime.halt(4) exits 4, got " + r2.exit + " out=" + r2.out);
            check(!r2.out.contains("hook"),
                    "Runtime.halt does not run shutdown hooks, out=" + r2.out);

            Result r3 = run(dir, "HaltInHookTest");
            check(r3.finished, "halt from a shutdown hook terminates the VM despite another spinning hook");
            check(r3.exit == 5, "halt(5) in hook exits 5, got " + r3.exit);
            check(r3.out.contains("hook1"), "first hook ran before halt, out=" + r3.out);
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
