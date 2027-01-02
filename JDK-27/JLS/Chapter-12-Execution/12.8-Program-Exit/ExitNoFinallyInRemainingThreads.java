/*
 * @test
 * @summary JLS 12.8: upon program exit, any thread that has not yet terminated
 *          executes no further Java code, and no finally clause of any method
 *          in that thread is executed.
 * @compile ExitNoFinallyInRemainingThreads.java FinallyChild.java
 * @run main ExitNoFinallyInRemainingThreads
 */

import java.io.File;
import java.util.concurrent.TimeUnit;

public class ExitNoFinallyInRemainingThreads {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        File out = File.createTempFile("exit-no-finally", ".txt");
        out.delete();
        try {
            String javaHome = System.getProperty("java.home");
            String classPath = System.getProperty("java.class.path");
            Process p = new ProcessBuilder(
                    javaHome + "/bin/java", "-cp", classPath,
                    "FinallyChild", out.getAbsolutePath())
                    .redirectErrorStream(true)
                    .start();
            if (!p.waitFor(30, TimeUnit.SECONDS)) {
                p.destroyForcibly();
                p.waitFor(10, TimeUnit.SECONDS);
                throw new AssertionError("child process timed out after 30s");
            }
            int exit = p.exitValue();
            check(exit == 0, "child exit code 0 (was " + exit + ")");
            check(!out.exists(), "finally clause of the remaining thread did not run at program exit");
        } finally {
            out.delete();
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
