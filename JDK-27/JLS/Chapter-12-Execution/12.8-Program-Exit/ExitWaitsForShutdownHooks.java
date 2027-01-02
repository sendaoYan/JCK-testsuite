/*
 * @test
 * @summary JLS 12.8: a program exits only after all shutdown hooks started by
 *          the Java Virtual Machine have terminated; a running hook delays the
 *          program exit.
 * @compile ExitWaitsForShutdownHooks.java SlowHookChild.java
 * @run main ExitWaitsForShutdownHooks
 */

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.concurrent.TimeUnit;

public class ExitWaitsForShutdownHooks {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        File out = File.createTempFile("exit-waits-hook", ".txt");
        out.delete();
        try {
            String javaHome = System.getProperty("java.home");
            String classPath = System.getProperty("java.class.path");
            Process p = new ProcessBuilder(
                    javaHome + "/bin/java", "-cp", classPath,
                    "SlowHookChild", out.getAbsolutePath())
                    .redirectErrorStream(true)
                    .start();
            if (!p.waitFor(30, TimeUnit.SECONDS)) {
                p.destroyForcibly();
                p.waitFor(10, TimeUnit.SECONDS);
                throw new AssertionError("child process timed out after 30s");
            }
            int exit = p.exitValue();
            check(exit == 0, "child exit code 0 (was " + exit + ")");
            check(out.exists(), "shutdown hook ran to completion before program exit");
            String content = new String(Files.readAllBytes(out.toPath()), StandardCharsets.UTF_8);
            check("hook-finished".equals(content), "hook wrote its completion marker: " + content);
        } finally {
            out.delete();
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
