/*
 * @test
 * @summary JLS 12.8 (Java SE 8): a program terminates when some thread invokes
 *          System.exit and the exit operation is not forbidden by the security
 *          manager, even while non-daemon threads are still alive.
 * @compile SystemExitTerminatesNonDaemonThreads.java ExitChild.java ExitForbiddenChild.java
 * @run main SystemExitTerminatesNonDaemonThreads
 */

import java.io.File;
import java.util.concurrent.TimeUnit;

public class SystemExitTerminatesNonDaemonThreads {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static String runChild(String javaHome, String classPath, String... args)
            throws Exception {
        String[] cmd = new String[4 + (args.length - 1)];
        cmd[0] = javaHome + "/bin/java";
        cmd[1] = "-cp";
        cmd[2] = classPath;
        cmd[3] = args[0];
        System.arraycopy(args, 1, cmd, 4, args.length - 1);
        Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
        if (!p.waitFor(10, TimeUnit.SECONDS)) {
            p.destroyForcibly();
            p.waitFor(10, TimeUnit.SECONDS);
            throw new AssertionError("child did not terminate promptly: " + args[0]);
        }
        int exit = p.exitValue();
        java.io.InputStream in = p.getInputStream();
        StringBuilder sb = new StringBuilder();
        byte[] buf = new byte[1024];
        int n;
        while ((n = in.read(buf)) != -1) sb.append(new String(buf, 0, n, "UTF-8"));
        return "exit=" + exit + "\n" + sb;
    }

    public static void main(String[] args) throws Exception {
        File started = File.createTempFile("exit-started", ".txt");
        File hookRan = File.createTempFile("exit-hook", ".txt");
        started.delete();
        hookRan.delete();
        String javaHome = System.getProperty("java.home");
        String classPath = System.getProperty("java.class.path");
        try {
            // System.exit(0) while a non-daemon thread is alive must terminate
            // the program (the child's non-daemon thread sleeps for 60s).
            String out = runChild(javaHome, classPath, "ExitChild",
                    started.getAbsolutePath(), hookRan.getAbsolutePath());
            check(out.startsWith("exit=0"), "child exited with code 0: " + out);
            check(started.exists(), "child started with a live non-daemon thread");
            check(hookRan.exists(), "System.exit ran shutdown hooks");

            // An exit forbidden by the security manager must not terminate the
            // program: System.exit throws SecurityException and execution
            // continues.
            File survived = File.createTempFile("exit-survived", ".txt");
            survived.delete();
            try {
                out = runChild(javaHome, classPath, "ExitForbiddenChild",
                        survived.getAbsolutePath());
                check(out.startsWith("exit=0"), "child exited normally: " + out);
                check(out.contains("SURVIVED"), "program continued after forbidden exit");
                check(survived.exists(), "code after forbidden System.exit ran");
            } finally {
                survived.delete();
            }
        } finally {
            started.delete();
            hookRan.delete();
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
