/*
 * @test
 * @summary JVMS 2.10: when no exception handler is found before the top of the
 *          invocation chain the thread terminates; before termination the
 *          thread's own uncaught exception handler is executed if set,
 *          otherwise the ThreadGroup's uncaughtException, otherwise (when the
 *          ThreadGroup and its parents do not override it) the default
 *          uncaught exception handler.  The handler receives the same
 *          exception instance and the thread terminates.  An exception that
 *          does not match a try/catch handler does not stop in the
 *          intermediate method.
 * @run main UncaughtExceptionHandlingTest
 */

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class UncaughtExceptionHandlingTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final class SubException extends RuntimeException { }
    static final class OtherException extends RuntimeException { }

    static int afterCallCount = 0;

    static void inner() {
        throw new SubException();
    }

    static void middle() {
        try {
            inner();
            afterCallCount++;
        } catch (OtherException e) {
            afterCallCount += 100;
        }
    }

    // Runs in a fresh JVM whose main thread group is a plain ThreadGroup that
    // does not override uncaughtException, so the default handler is reached.
    public static final class DefaultHandlerChild {
        public static void main(String[] args) throws Exception {
            AtomicReference<Throwable> seen = new AtomicReference<>();
            CountDownLatch latch = new CountDownLatch(1);
            Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
                seen.set(e);
                latch.countDown();
            });
            RuntimeException boom = new RuntimeException("boom-default");
            Thread t = new Thread(() -> { throw boom; }, "t-default");
            t.start();
            if (!latch.await(5, TimeUnit.SECONDS))
                throw new AssertionError("default uncaught exception handler not invoked");
            t.join(2000);
            if (seen.get() != boom)
                throw new AssertionError("default handler did not receive the same exception instance");
            if (t.isAlive())
                throw new AssertionError("thread still alive after default handler");
            System.out.println("CHILD_PASS");
        }
    }

    public static void main(String[] args) throws Exception {
        Thread.UncaughtExceptionHandler savedDefault =
                Thread.getDefaultUncaughtExceptionHandler();
        try {
            // 1. The thread's own handler takes precedence over the ThreadGroup.
            AtomicReference<Throwable> threadSeen = new AtomicReference<>();
            CountDownLatch threadLatch = new CountDownLatch(1);
            AtomicInteger groupCalls = new AtomicInteger();
            ThreadGroup customGroup = new ThreadGroup("custom1") {
                @Override
                public void uncaughtException(Thread t, Throwable e) {
                    groupCalls.incrementAndGet();
                }
            };
            RuntimeException boom1 = new RuntimeException("boom1");
            Thread t1 = new Thread(customGroup, () -> { throw boom1; }, "t1");
            t1.setUncaughtExceptionHandler((t, e) -> {
                threadSeen.set(e);
                threadLatch.countDown();
            });
            t1.start();
            check(threadLatch.await(5, TimeUnit.SECONDS), "thread handler invoked");
            t1.join(2000);
            check(threadSeen.get() == boom1, "thread handler received the same exception instance");
            check(groupCalls.get() == 0, "ThreadGroup.uncaughtException not invoked when thread handler set");
            check(!t1.isAlive(), "thread terminated after uncaught exception");

            // 2. Without a thread handler, ThreadGroup.uncaughtException is invoked.
            AtomicReference<Throwable> groupSeen = new AtomicReference<>();
            CountDownLatch groupLatch = new CountDownLatch(1);
            AtomicInteger defaultCalls = new AtomicInteger();
            Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
                defaultCalls.incrementAndGet();
            });
            ThreadGroup recordingGroup = new ThreadGroup("custom2") {
                @Override
                public void uncaughtException(Thread t, Throwable e) {
                    groupSeen.set(e);
                    groupLatch.countDown();
                }
            };
            RuntimeException boom2 = new RuntimeException("boom2");
            Thread t2 = new Thread(recordingGroup, () -> { throw boom2; }, "t2");
            t2.start();
            check(groupLatch.await(5, TimeUnit.SECONDS), "ThreadGroup.uncaughtException invoked");
            t2.join(2000);
            check(groupSeen.get() == boom2, "ThreadGroup received the same exception instance");
            check(defaultCalls.get() == 0, "default handler not invoked when ThreadGroup overrides");
            check(!t2.isAlive(), "thread terminated after group uncaughtException");

            // 3. Without thread or group override, the default handler is invoked.
            // Run in a child JVM: the jtreg harness runs the test main in a
            // ThreadGroup that overrides uncaughtException, which would take
            // precedence over the default handler per JVMS 2.10.
            String javaBin = java.nio.file.Paths.get(System.getProperty("java.home"), "bin",
                    System.getProperty("os.name", "").startsWith("Windows") ? "java.exe" : "java")
                    .toString();
            Process p = new ProcessBuilder(javaBin, "-cp",
                    System.getProperty("java.class.path"),
                    DefaultHandlerChild.class.getName())
                    .redirectErrorStream(true).start();
            String out;
            try (InputStream in = p.getInputStream()) {
                out = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
            boolean finished = p.waitFor(30, TimeUnit.SECONDS);
            if (!finished) p.destroyForcibly();
            check(finished, "child JVM finished within 30s");
            check(p.exitValue() == 0 && out.contains("CHILD_PASS"),
                    "default handler received the same exception and thread terminated (out=" + out + ")");

            // 4. A non-matching catch does not stop the exception in the middle method.
            boolean propagated = false;
            try {
                middle();
            } catch (SubException e) {
                propagated = true;
            }
            check(propagated, "unmatched SubException propagates out of middle()");
            check(afterCallCount == 0,
                    "middle() did not continue after the abrupt inner() call (count="
                            + afterCallCount + ")");
        } finally {
            Thread.setDefaultUncaughtExceptionHandler(savedDefault);
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
