/*
 * @test
 * @summary JLS 11.3 (Java SE 8): if no catch clause can handle an exception,
 *          the current thread is terminated; before termination all finally
 *          clauses are executed, and the uncaught exception is handled by the
 *          thread's uncaught exception handler if set, otherwise by the
 *          ThreadGroup.uncaughtException of its parent group. In a child
 *          process, an uncaught exception in main exits with status 1 and
 *          prints a stack trace.
 * @run main/othervm UncaughtExceptionHandling
 */

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class UncaughtExceptionHandling {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && "throwUncaught".equals(args[0])) {
            throw new RuntimeException("uncaught-from-child");
        }

        // (a) Thread.setUncaughtExceptionHandler, finally clause before termination.
        final Throwable[] seen = new Throwable[1];
        final CountDownLatch finallyRan = new CountDownLatch(1);
        final RuntimeException thrown = new IllegalStateException("thread-boom");
        Thread t = new Thread(() -> {
            try {
                throw thrown;
            } finally {
                finallyRan.countDown();
            }
        });
        t.setUncaughtExceptionHandler((thread, ex) -> seen[0] = ex);
        t.start();
        t.join(10000);
        check(!t.isAlive(), "thread terminated after uncaught exception");
        check(finallyRan.await(5, TimeUnit.SECONDS), "finally clause executed before thread termination");
        check(seen[0] == thrown, "thread uncaught exception handler received the thrown Throwable");

        // (b) ThreadGroup.uncaughtException when no handler is set.
        final CountDownLatch groupCalled = new CountDownLatch(1);
        final Throwable[] groupSeen = new Throwable[1];
        ThreadGroup g = new ThreadGroup("jck-uncaught-group") {
            @Override
            public void uncaughtException(Thread th, Throwable ex) {
                groupSeen[0] = ex;
                groupCalled.countDown();
            }
        };
        final RuntimeException groupThrown = new RuntimeException("group-boom");
        Thread t2 = new Thread(g, () -> { throw groupThrown; });
        t2.start();
        t2.join(10000);
        check(!t2.isAlive(), "group thread terminated after uncaught exception");
        check(groupCalled.await(5, TimeUnit.SECONDS), "ThreadGroup.uncaughtException invoked");
        check(groupSeen[0] == groupThrown, "ThreadGroup received the thrown Throwable");

        // (c) Uncaught exception in main of a child process: exit status 1 and stack trace.
        String javaHome = System.getProperty("java.home");
        // On Windows the launcher is java.exe; the bare "java" name is only used
        // on Unix.  Use the OS-appropriate executable name so the child process
        // launcher is found on every platform.
        String exe = System.getProperty("os.name").toLowerCase().contains("win") ? "java.exe" : "java";
        File javaExe = new File(new File(javaHome, "bin"), exe);
        check(javaExe.isFile(), "java executable exists: " + javaExe);
        String cp = System.getProperty("java.class.path");
        URL loc = UncaughtExceptionHandling.class.getProtectionDomain().getCodeSource().getLocation();
        if (loc != null) {
            String dir = new File(loc.toURI()).getPath();
            cp = dir + File.pathSeparator + cp;
        }
        ProcessBuilder pb = new ProcessBuilder(javaExe.getAbsolutePath(),
                "-cp", cp, "UncaughtExceptionHandling", "throwUncaught");
        pb.redirectErrorStream(true);
        Process p = pb.start();
        StringBuilder out = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream(), "UTF-8"))) {
            String line;
            while ((line = r.readLine()) != null) out.append(line).append('\n');
        }
        int exit = p.waitFor();
        String output = out.toString();
        check(exit == 1, "child process exit status is 1: " + exit + " output=" + output);
        check(output.contains("RuntimeException"), "child stack trace names exception class: " + output);
        check(output.contains("uncaught-from-child"), "child stack trace includes message: " + output);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
