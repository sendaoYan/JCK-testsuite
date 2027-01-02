/*
 * @test
 * @summary JLS 12.1.3: the initial class must be initialized before its main
 *          method is invoked, and its direct superclass (recursively) must be
 *          initialized before the initial class.
 * @compile InitialClassInitializedBeforeMain.java Sup.java Init.java
 * @run main InitialClassInitializedBeforeMain
 */

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

public class InitialClassInitializedBeforeMain {
    public static void main(String[] args) throws Exception {
        String javaHome = System.getProperty("java.home");
        String classPath = System.getProperty("java.class.path");
        ProcessBuilder pb = new ProcessBuilder(
                javaHome + "/bin/java", "-cp", classPath, "Init")
                .redirectErrorStream(true);
        // The sweep harness may run with JAVA_TOOL_OPTIONS set (e.g. Windows
        // -Xmx512m); drop it so the launcher's "Picked up ..." notice does not
        // pollute the child's stdout and break the exact-output assertion.
        pb.environment().remove("JAVA_TOOL_OPTIONS");
        pb.environment().remove("_JAVA_OPTIONS");
        Process p = pb.start();
        if (!p.waitFor(30, TimeUnit.SECONDS)) {
            p.destroyForcibly();
            p.waitFor(10, TimeUnit.SECONDS);
            throw new AssertionError("child process timed out after 30s");
        }
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        if (p.exitValue() != 0)
            throw new AssertionError("child exit status " + p.exitValue() + ": " + out);
        if (!"Sup Init main".equals(out))
            throw new AssertionError("expected 'Sup Init main', got '" + out + "'");
        System.out.println("PASS");
    }
}
