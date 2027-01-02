/*
 * @test
 * @summary JLS 12.1.4 (Java SE 27): a candidate main method may be static or an
 *          instance method, with a single String[]/String... parameter or no
 *          parameter, and public/protected/package access; a single-parameter
 *          candidate is preferred over a no-parameter candidate; an inherited
 *          default method may be the candidate; an interface may be the initial
 *          class; a compact source file may declare an instance main method;
 *          multiple candidates are not a compile-time error; and execution
 *          fails if there is no candidate or if creating the instance for an
 *          instance main method fails.
 * @compile CandidateMainForms.java NoArgStaticMain.java InstanceParamMain.java InstanceNoArgMain.java ProtectedVarargsMain.java DefaultMainIface.java InterfaceMain.java MultiCandidateMain.java PreferParamMain.java CompactMain.java NoCandidateMain.java InstanceCtorFailMain.java
 * @run main CandidateMainForms
 */

public class CandidateMainForms {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        String javaHome = System.getProperty("java.home");
        String classPath = System.getProperty("java.class.path");

        run(javaHome, classPath, "NoArgStaticMain", "NOARG-STATIC-OK", null);
        run(javaHome, classPath, "InstanceParamMain", "INSTANCE-PARAM-OK", null);
        run(javaHome, classPath, "InstanceNoArgMain", "INSTANCE-NOARG-OK", null);
        run(javaHome, classPath, "ProtectedVarargsMain", "PROTECTED-VARARGS-OK 0", null);
        run(javaHome, classPath, "DefaultMainIface", "DEFAULT-MAIN-OK", null);
        run(javaHome, classPath, "InterfaceMain", "INTERFACE-MAIN-OK", null);
        run(javaHome, classPath, "MultiCandidateMain", "STATIC-STRING-OK", "NOARG-NOT-USED");
        run(javaHome, classPath, "PreferParamMain", "INSTANCE-PARAM-PREFERRED", "NOARG-NOT-USED");

        String testSrc = System.getProperty("test.src", ".");
        runSource(javaHome, testSrc + "/CompactMain.java", "COMPACT-MAIN-OK");

        runExpectFailure(javaHome, classPath, "NoCandidateMain");
        runExpectFailure(javaHome, classPath, "InstanceCtorFailMain");

        System.out.println("PASS (" + passed + " assertions)");
    }

    static String[] runProcess(String... command) throws Exception {
        Process p = new ProcessBuilder(command)
                .redirectErrorStream(true)
                .start();
        if (!p.waitFor(30, java.util.concurrent.TimeUnit.SECONDS)) {
            p.destroyForcibly();
            p.waitFor(10, java.util.concurrent.TimeUnit.SECONDS);
            throw new AssertionError("process timed out after 30s: " + String.join(" ", command));
        }
        String out = new String(p.getInputStream().readAllBytes(),
                java.nio.charset.StandardCharsets.UTF_8);
        return new String[] { out, Integer.toString(p.exitValue()) };
    }

    static void run(String javaHome, String classPath, String className,
                    String marker, String forbidden) throws Exception {
        String[] r = runProcess(javaHome + "/bin/java", "-cp", classPath, className);
        String out = r[0];
        int exit = Integer.parseInt(r[1]);
        check(exit == 0, className + " exit code 0 (was " + exit + ")");
        check(out.contains(marker), className + " printed " + marker + " (was: " + out.trim() + ")");
        if (forbidden != null)
            check(!out.contains(forbidden),
                  className + " did not run " + forbidden + " (was: " + out.trim() + ")");
    }

    static void runSource(String javaHome, String sourcePath, String marker) throws Exception {
        String[] r = runProcess(javaHome + "/bin/java", sourcePath);
        String out = r[0];
        int exit = Integer.parseInt(r[1]);
        check(exit == 0, sourcePath + " exit code 0 (was " + exit + ")");
        check(out.contains(marker), sourcePath + " printed " + marker + " (was: " + out.trim() + ")");
    }

    static void runExpectFailure(String javaHome, String classPath, String className) throws Exception {
        String[] r = runProcess(javaHome + "/bin/java", "-cp", classPath, className);
        int exit = Integer.parseInt(r[1]);
        check(exit != 0, className + " fails to start (exit was " + exit + ")");
    }
}
