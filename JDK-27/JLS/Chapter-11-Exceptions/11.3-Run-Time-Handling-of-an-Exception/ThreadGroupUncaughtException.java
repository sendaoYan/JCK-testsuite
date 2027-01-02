/*
 * @test
 * @summary JLS 11.3: if no catch clause handles an exception, the current thread
 *          terminates after executing all its finally clauses; when the thread
 *          has no uncaught exception handler, uncaughtException is invoked for
 *          the thread's ThreadGroup (and a non-overriding group delegates to its
 *          parent group).
 * @run main ThreadGroupUncaughtException
 */

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class ThreadGroupUncaughtException {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final Object lock = new Object();
    static final StringBuilder finallyLog = new StringBuilder();
    static volatile Thread recordedThread;
    static volatile Throwable recordedThrowable;
    static volatile String logAtHandler;
    static volatile CountDownLatch handled;

    static class RecordingGroup extends ThreadGroup {
        RecordingGroup(String name) { super(name); }
        @Override
        public void uncaughtException(Thread t, Throwable e) {
            synchronized (lock) {
                recordedThread = t;
                recordedThrowable = e;
                logAtHandler = finallyLog.toString();
            }
            handled.countDown();
        }
    }

    public static void main(String[] args) throws Exception {
        // Thread in a group that overrides uncaughtException; no per-thread handler.
        RecordingGroup group = new RecordingGroup("recording");
        handled = new CountDownLatch(1);
        Thread t = new Thread(group, () -> {
            try {
                try {
                    throw new IllegalStateException("boom");
                } finally {
                    synchronized (lock) { finallyLog.append("inner "); }
                }
            } finally {
                synchronized (lock) { finallyLog.append("outer "); }
            }
        });
        check(t.getThreadGroup() == group, "thread belongs to group");
        check(t.getUncaughtExceptionHandler() == group, "no per-thread handler set");
        t.start();
        check(handled.await(10, TimeUnit.SECONDS), "group uncaughtException invoked");
        t.join(10_000);
        check(!t.isAlive(), "thread terminated");
        check(recordedThread == t, "handler received the terminated thread");
        check(recordedThrowable instanceof IllegalStateException, "handler received exact exception type");
        check("boom".equals(recordedThrowable.getMessage()), "handler received exception message");
        check("inner outer ".equals(logAtHandler),
              "nested finally clauses ran before handler: " + logAtHandler);

        // Thread in a child group that does not override uncaughtException:
        // the parent group's override is invoked.
        RecordingGroup parent = new RecordingGroup("parent");
        ThreadGroup child = new ThreadGroup(parent, "child");
        handled = new CountDownLatch(1);
        recordedThread = null;
        recordedThrowable = null;
        Thread t2 = new Thread(child, () -> { throw new IllegalArgumentException("delegated"); });
        check(t2.getThreadGroup() == child, "second thread belongs to child group");
        t2.start();
        check(handled.await(10, TimeUnit.SECONDS), "parent group uncaughtException invoked");
        t2.join(10_000);
        check(!t2.isAlive(), "second thread terminated");
        check(recordedThread == t2, "parent handler received the terminated thread");
        check(recordedThrowable instanceof IllegalArgumentException,
              "parent handler received exact exception type");
        check("delegated".equals(recordedThrowable.getMessage()), "parent handler received message");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
