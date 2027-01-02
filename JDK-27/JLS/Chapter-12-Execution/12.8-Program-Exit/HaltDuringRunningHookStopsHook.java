/*
 * @test
 * @summary JLS 12.8: if program exit occurs because a thread invoked
 *          Runtime.halt while shutdown hooks were running, any shutdown hook
 *          that has not yet terminated executes no further Java code.
 * @compile HaltDuringRunningHookStopsHook.java HaltHookChild.java
 * @run main HaltDuringRunningHookStopsHook
 */

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.concurrent.TimeUnit;

public class HaltDuringRunningHookStopsHook {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        File out = File.createTempFile("halt-running-hook", ".txt");
        out.delete();
        try {
            String javaHome = System.getProperty("java.home");
            String classPath = System.getProperty("java.class.path");
            Process p = new ProcessBuilder(
                    javaHome + "/bin/java", "-cp", classPath,
                    "HaltHookChild", out.getAbsolutePath())
                    .redirectErrorStream(true)
                    .start();
            if (!p.waitFor(30, TimeUnit.SECONDS)) {
                p.destroyForcibly();
                p.waitFor(10, TimeUnit.SECONDS);
                throw new AssertionError("child process timed out after 30s");
            }
            int exit = p.exitValue();
            check(exit == 0, "child exit code 0 (was " + exit + ")");
            check(out.exists(), "shutdown hook started before halt");
            String content = new String(Files.readAllBytes(out.toPath()), StandardCharsets.UTF_8);
            check("start".equals(content),
                  "hook stopped after halt and did not write its end marker: " + content);
        } finally {
            out.delete();
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
