/*
 * @test
 * @summary JLS 12.6 (Java SE 27): the Java SE Platform Specification allows
 *          finalization of class instances to be disabled in an implementation.
 *          When the JDK's --finalization=disabled option is supported, a
 *          finalizable object becomes unreachable without its finalizer being
 *          invoked; if the implementation does not provide that option the test
 *          is skipped.
 * @library /lib
 * @compile FinalizationDisabledOption.java FinalizationDisabledChild.java
 * @run main FinalizationDisabledOption
 */

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

public class FinalizationDisabledOption {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        String javaHome = System.getProperty("java.home");
        String classPath = System.getProperty("java.class.path");
        Process p = new ProcessBuilder(
                javaHome + "/bin/java", "--finalization=disabled", "-cp", classPath,
                "FinalizationDisabledChild")
                .redirectErrorStream(true)
                .start();
        if (!p.waitFor(30, TimeUnit.SECONDS)) {
            p.destroyForcibly();
            p.waitFor(10, TimeUnit.SECONDS);
            throw new AssertionError("child process timed out after 30s");
        }
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        int exit = p.exitValue();
        if (exit != 0 && (out.contains("Unrecognized option") || out.contains("Unrecognized"))) {
            throw new jtreg.SkippedException(
                    "implementation does not support --finalization=disabled: " + out.trim());
        }
        check(exit == 0, "child exited normally with finalization disabled (was " + exit + "): " + out.trim());
        check(out.contains("finalized=false"),
              "finalizer not invoked when finalization is disabled: " + out.trim());
        System.out.println("PASS (" + passed + " assertions)");
    }
}
