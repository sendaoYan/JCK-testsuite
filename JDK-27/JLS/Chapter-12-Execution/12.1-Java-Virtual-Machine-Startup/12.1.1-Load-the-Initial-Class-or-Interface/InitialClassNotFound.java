/*
 * @test
 * @summary JLS 12.1.1: the JVM attempts to load the initial class or interface
 *          with a class loader; if this process fails, an error is thrown and
 *          execution does not start. (The JDK 27 launcher reports a missing
 *          initial class as "Could not find or load main class" caused by
 *          ClassNotFoundException and exits with a non-zero status.)
 * @run main InitialClassNotFound
 */

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

public class InitialClassNotFound {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        Path emptyDir = Files.createTempDirectory("jls1211-empty");
        try {
            String javaHome = System.getProperty("java.home");
            Process p = new ProcessBuilder(
                    javaHome + "/bin/java", "-cp", emptyDir.toString(), "NoSuchClass")
                    .redirectErrorStream(true)
                    .start();
            if (!p.waitFor(30, TimeUnit.SECONDS)) {
                p.destroyForcibly();
                p.waitFor(10, TimeUnit.SECONDS);
                throw new AssertionError("child process timed out after 30s");
            }
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            int exit = p.exitValue();
            check(exit != 0, "non-zero exit status when initial class cannot be loaded (was " + exit + ")");
            check(out.contains("NoSuchClass"), "error names the missing initial class: " + out.trim());
            check(out.contains("Could not find or load main class")
                    || out.contains("ClassNotFoundException")
                    || out.contains("NoClassDefFoundError"),
                    "error reports the loading failure: " + out.trim());
        } finally {
            Files.deleteIfExists(emptyDir);
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
