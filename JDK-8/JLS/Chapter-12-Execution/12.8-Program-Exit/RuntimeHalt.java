/*
 * @test
 * @summary java.lang.Runtime.halt API contract (related to JLS 12.8, which only
 *          covers Runtime.exit / System.exit): Runtime.halt terminates the
 *          program without starting shutdown hooks (unlike System.exit).
 * @compile RuntimeHalt.java HaltChild.java
 * @run main RuntimeHalt
 */

import java.io.File;

public class RuntimeHalt {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        File started = File.createTempFile("halt-started", ".txt");
        File hookRan = File.createTempFile("halt-hook", ".txt");
        started.delete();
        hookRan.delete();

        String javaHome = System.getProperty("java.home");
        String classPath = System.getProperty("java.class.path");
        Process p = new ProcessBuilder(
                javaHome + "/bin/java", "-cp", classPath,
                "HaltChild", started.getAbsolutePath(), hookRan.getAbsolutePath())
                .redirectErrorStream(true)
                .start();
        if (!p.waitFor(30, java.util.concurrent.TimeUnit.SECONDS)) {
            p.destroyForcibly();
            p.waitFor(10, java.util.concurrent.TimeUnit.SECONDS);
            throw new AssertionError("child process timed out after 30s");
        }
        int exit = p.exitValue();
        check(exit == 0, "child exit code 0 (was " + exit + ")");
        check(started.exists(), "child started");
        check(!hookRan.exists(), "shutdown hook did NOT run under Runtime.halt");

        started.delete();
        hookRan.delete();
        System.out.println("PASS (" + passed + " assertions)");
    }
}
