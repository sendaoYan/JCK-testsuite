/*
 * @test
 * @summary java.lang.management.ThreadInfo conformance: white-box structure + black-box behavior.
 * @run main ThreadInfoTest
 */
import java.lang.management.*;

public class ThreadInfoTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); passed++; }

    // ---- Part 1: white-box (structural) ----
    static void testWhiteBox() throws Exception {
        Class<?> c = Class.forName("java.lang.management.ThreadInfo");
        check(!c.isInterface() && !java.lang.reflect.Modifier.isAbstract(c.getModifiers()), "concrete class");
        check(c.getSuperclass() == Object.class, "extends Object");
        check(c.getMethod("getThreadId").getReturnType() == long.class, "getThreadId returns long");
        check(c.getMethod("getThreadName").getReturnType() == String.class, "getThreadName returns String");
        check(c.getMethod("getThreadState").getReturnType() == Thread.State.class, "getThreadState returns Thread.State");
        check(c.getMethod("getBlockedCount").getReturnType() == long.class, "getBlockedCount returns long");
        check(c.getMethod("getWaitedCount").getReturnType() == long.class, "getWaitedCount returns long");
        check(c.getMethod("getStackTrace").getReturnType() == StackTraceElement[].class, "getStackTrace returns StackTraceElement[]");
        check(c.getMethod("isDaemon").getReturnType() == boolean.class, "isDaemon returns boolean");
        check(c.getMethod("getPriority").getReturnType() == int.class, "getPriority returns int");
    }

    // ---- Part 2: black-box (behavioral) ----
    static void testBlackBox() {
        ThreadMXBean tm = ManagementFactory.getThreadMXBean();
        long id = Thread.currentThread().getId();
        ThreadInfo info = tm.getThreadInfo(id);
        check(info != null, "getThreadInfo(current) non-null");
        check(info.getThreadId() == id, "getThreadId matches current");
        check(Thread.currentThread().getName().equals(info.getThreadName()), "getThreadName matches");
        check(info.getThreadState() != null, "thread state non-null");
        check(info.getPriority() == Thread.currentThread().getPriority(), "getPriority matches");
        check(info.isDaemon() == Thread.currentThread().isDaemon(), "isDaemon matches");
        check(!info.isSuspended(), "isSuspended false");
        check(info.getBlockedCount() >= 0, "blockedCount non-negative");
        check(info.getWaitedCount() >= 0, "waitedCount non-negative");
        check(info.getBlockedTime() >= -1, "blockedTime >= -1 (contention monitoring may be off)");
        check(info.getWaitedTime() >= -1, "waitedTime >= -1 (contention monitoring may be off)");
        check(info.toString() != null && !info.toString().isEmpty(), "toString non-empty");

        // the single-arg getThreadInfo does not capture a stack trace; use maxDepth for that
        ThreadInfo full = tm.getThreadInfo(id, Integer.MAX_VALUE);
        StackTraceElement[] st = full.getStackTrace();
        check(st != null && st.length > 0, "stack trace non-empty with maxDepth");

        ThreadInfo[] infos = tm.getThreadInfo(new long[]{id});
        check(infos != null && infos.length == 1 && infos[0].getThreadId() == id, "getThreadInfo(long[]) roundtrip");

        ThreadInfo limited = tm.getThreadInfo(id, 2);
        check(limited != null && limited.getThreadId() == id, "getThreadInfo(id,maxDepth) non-null");
        check(limited.getStackTrace().length == 2, "getThreadInfo(id,2) captures 2 frames");
    }


    static void expectIAE(Runnable op, String what, String... fragments) {
        try {
            op.run();
            check(false, what + " should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            check(true, what + " throws IllegalArgumentException");
            for (String f : fragments) {
                check(e.getMessage() != null && e.getMessage().contains(f),
                      what + " message contains '" + f + "' (got: " + e.getMessage() + ")");
            }
        }
    }

    static void expectNPE(Runnable op, String what, String... fragments) {
        try {
            op.run();
            check(false, what + " should throw NullPointerException");
        } catch (NullPointerException e) {
            check(true, what + " throws NullPointerException");
            for (String f : fragments) {
                check(e.getMessage() == null || e.getMessage().contains(f),
                      what + " message contains '" + f + "' or is null (got: " + e.getMessage() + ")");
            }
        }
    }

    static void expectUOE(Runnable op, String what, String... fragments) {
        try {
            op.run();
            check(false, what + " should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            check(true, what + " throws UnsupportedOperationException");
            for (String f : fragments) {
                check(e.getMessage() != null && e.getMessage().contains(f),
                      what + " message contains '" + f + "' (got: " + e.getMessage() + ")");
            }
        }
    }

    static final Object CHAIN_LOCK = new Object();
    static volatile Thread chainHolder;
    static volatile Thread chainBlocked;
    static java.util.concurrent.CountDownLatch chainAcquired;
    static java.util.concurrent.CountDownLatch chainRelease;

    static void startLockChain() throws Exception {
        chainAcquired = new java.util.concurrent.CountDownLatch(1);
        chainRelease = new java.util.concurrent.CountDownLatch(1);
        chainHolder = new Thread(new Runnable() {
            public void run() {
                synchronized (CHAIN_LOCK) {
                    chainAcquired.countDown();
                    try {
                        // Hold the monitor until the test releases it (event-driven,
                        // no fixed sleep); interruption also releases the monitor.
                        chainRelease.await();
                    } catch (InterruptedException e) {
                        // release and exit
                    }
                }
            }
        }, "ChainHolder");
        chainHolder.start();
        check(chainAcquired.await(10, java.util.concurrent.TimeUnit.SECONDS),
              "holder acquired the monitor (latch)");
        chainBlocked = new Thread(new Runnable() {
            public void run() {
                synchronized (CHAIN_LOCK) {
                }
            }
        }, "ChainBlocked");
        chainBlocked.start();
        long deadline = System.nanoTime() + 10000000000L;
        while (chainBlocked.getState() != Thread.State.BLOCKED
                && System.nanoTime() < deadline) {
            Thread.yield();
        }
    }

    static void stopLockChain() throws Exception {
        // Event-driven release: signal the holder to leave the synchronized block;
        // the blocked waiter then acquires and immediately releases the monitor.
        chainRelease.countDown();
        chainHolder.join(10000);
        chainBlocked.join(10000);
    }

    static void testDeepCurrentThreadSnapshot() {
        java.lang.management.ThreadMXBean tm = java.lang.management.ManagementFactory.getThreadMXBean();
        long id = Thread.currentThread().getId();
        java.lang.management.ThreadInfo ti = tm.getThreadInfo(id);
        check(ti != null, "current thread info non-null");
        check(ti.getThreadId() == id, "getThreadId round-trip");
        check(Thread.currentThread().getName().equals(ti.getThreadName()), "getThreadName round-trip");
        check(ti.getThreadState() != null, "getThreadState non-null");
        check(ti.getLockName() == null, "getLockName null when not waiting for a monitor");
        check(ti.getLockOwnerId() == -1, "getLockOwnerId -1 when no owner");
        check(ti.getLockOwnerName() == null, "getLockOwnerName null when no owner");
        check(ti.getLockInfo() == null, "getLockInfo null when not blocked");
        check(!ti.isSuspended(), "current thread not suspended");
        check(ti.getBlockedCount() >= 0, "getBlockedCount >= 0");
        check(ti.getWaitedCount() >= 0, "getWaitedCount >= 0");
        check(ti.getBlockedTime() >= -1, "getBlockedTime >= -1");
        check(ti.getWaitedTime() >= -1, "getWaitedTime >= -1");
        String s = ti.toString();
        check(s.contains(Thread.currentThread().getName()), "toString contains thread name");
        check(s.contains(ti.getThreadState().name()), "toString contains state name");
    }

    static void testDeepStackDepthContract() {
        java.lang.management.ThreadMXBean tm = java.lang.management.ManagementFactory.getThreadMXBean();
        long id = Thread.currentThread().getId();
        check(tm.getThreadInfo(id).getStackTrace().length == 0,
              "plain getThreadInfo(id) captures a zero-depth stack (no frames)");
        check(tm.getThreadInfo(id, 0).getStackTrace().length == 0, "maxDepth 0 -> 0 frames");
        java.lang.management.ThreadInfo two = tm.getThreadInfo(id, 2);
        check(two.getStackTrace().length == 2, "maxDepth 2 -> exactly 2 frames");
        java.lang.management.ThreadInfo full = tm.getThreadInfo(id, Integer.MAX_VALUE);
        java.lang.StackTraceElement[] st = full.getStackTrace();
        check(st.length >= 1, "full-depth stack non-empty");
        boolean sawThisClass = false;
        for (java.lang.StackTraceElement e : st) {
            if (e.getClassName().contains("ThreadInfoTest")) {
                sawThisClass = true;
                break;
            }
        }
        check(sawThisClass, "full-depth stack contains this test class frame");
    }

    static void testDeepFromNullAndDeadThread() throws Exception {
        check(java.lang.management.ThreadInfo.from(null) == null,
              "ThreadInfo.from(null) returns null (no NPE)");
        Thread shortLived = new Thread(new Runnable() { public void run() { } }, "DyingThread");
        shortLived.start();
        shortLived.join(10000);
        check(shortLived.getState() == Thread.State.TERMINATED, "helper thread terminated");
        java.lang.management.ThreadMXBean tm = java.lang.management.ManagementFactory.getThreadMXBean();
        check(tm.getThreadInfo(shortLived.getId()) == null,
              "getThreadInfo(dead id) returns null, no exception");
        java.lang.management.ThreadInfo[] arr = tm.getThreadInfo(new long[]{shortLived.getId()});
        check(arr.length == 1 && arr[0] == null, "array form yields null element for dead id");
    }

    static void testDeepInvalidIdMatrix() {
        final java.lang.management.ThreadMXBean tm = java.lang.management.ManagementFactory.getThreadMXBean();
        expectIAE(new Runnable() { public void run() { tm.getThreadInfo(-1L); } },
                  "getThreadInfo(-1)", "Invalid thread ID", "-1");
        expectIAE(new Runnable() { public void run() { tm.getThreadInfo(0L); } },
                  "getThreadInfo(0)", "Invalid thread ID", "0");
        expectIAE(new Runnable() { public void run() { tm.getThreadInfo(-1L, 5); } },
                  "getThreadInfo(-1,5)", "Invalid thread ID");
        expectIAE(new Runnable() { public void run() { tm.getThreadInfo(new long[]{-1L}); } },
                  "getThreadInfo({-1})", "Invalid thread ID");
        expectIAE(new Runnable() { public void run() { tm.getThreadInfo(new long[]{-1L}, 5); } },
                  "getThreadInfo({-1},5)", "Invalid thread ID");
        expectIAE(new Runnable() { public void run() { tm.getThreadCpuTime(-1L); } },
                  "getThreadCpuTime(-1)", "Invalid thread ID");
        expectIAE(new Runnable() { public void run() { tm.getThreadUserTime(-1L); } },
                  "getThreadUserTime(-1)", "Invalid thread ID");
        // empty id array: legal, returns a length-0 array; unknown-but-valid id returns null
        check(tm.getThreadInfo(new long[0]).length == 0, "getThreadInfo(long[0]) -> length 0");
        check(tm.getThreadInfo(99999999L) == null, "getThreadInfo(never-used id) returns null");
    }

    static void testDeepBlockedLockChain() throws Exception {
        startLockChain();
        try {
            java.lang.management.ThreadMXBean tm = java.lang.management.ManagementFactory.getThreadMXBean();
            java.lang.management.ThreadInfo bi = tm.getThreadInfo(chainBlocked.getId(), Integer.MAX_VALUE);
            check(bi.getThreadState() == Thread.State.BLOCKED, "blocked waiter is BLOCKED");
            String expected = "java.lang.Object@" + Integer.toHexString(System.identityHashCode(CHAIN_LOCK));
            check(expected.equals(bi.getLockName()), "getLockName is className@identityHex");
            check(bi.getLockInfo() != null, "getLockInfo non-null while BLOCKED");
            check(expected.equals(bi.getLockInfo().toString()), "getLockInfo identity matches");
            check(bi.getLockOwnerId() == chainHolder.getId(), "owner id is the holder");
            check("ChainHolder".equals(bi.getLockOwnerName()), "owner name resolved");
            check(bi.getStackTrace().length >= 1, "blocked thread full-depth stack non-empty");
        } finally {
            stopLockChain();
        }
    }

    static void testDeepDumpAllThreads() {
        java.lang.management.ThreadMXBean tm = java.lang.management.ManagementFactory.getThreadMXBean();
        java.lang.management.ThreadInfo[] all = tm.dumpAllThreads(false, false);
        check(all.length >= 1, "dumpAllThreads non-empty");
        boolean sawCurrent = false;
        for (java.lang.management.ThreadInfo ti : all) {
            check(ti != null && ti.getThreadId() > 0, "dumped info has positive id");
            if (ti.getThreadId() == Thread.currentThread().getId()) {
                sawCurrent = true;
            }
        }
        check(sawCurrent, "dumpAllThreads includes the current thread");
    }

    static void testDeepVersionMethodSurface() throws Exception {
        // JDK 14+: getThreadInfo(long[],boolean,boolean,int) default overload honors maxDepth
        java.lang.management.ThreadMXBean tm = java.lang.management.ManagementFactory.getThreadMXBean();
        java.lang.reflect.Method m = java.lang.management.ThreadMXBean.class.getMethod(
                "getThreadInfo", long[].class, boolean.class, boolean.class, int.class);
        check(m != null, "4-arg getThreadInfo present in JDK 27");
        java.lang.management.ThreadInfo[] zero = tm.getThreadInfo(
                new long[]{Thread.currentThread().getId()}, false, false, 0);
        check(zero[0].getStackTrace().length == 0, "maxDepth 0 -> no frames");
        java.lang.management.ThreadInfo[] two = tm.getThreadInfo(
                new long[]{Thread.currentThread().getId()}, false, false, 2);
        check(two[0].getStackTrace().length == 2, "maxDepth 2 -> exactly 2 frames");
        // JDK 14+ accessors mirror the Thread object
        java.lang.management.ThreadInfo cur = tm.getThreadInfo(Thread.currentThread().getId());
        check(cur.getPriority() == Thread.currentThread().getPriority(), "getPriority matches");
        check(cur.isDaemon() == Thread.currentThread().isDaemon(), "isDaemon matches");
    }

    public static void main(String[] args) throws Exception {
        testWhiteBox();
        testBlackBox();
        testDeepCurrentThreadSnapshot();
        testDeepStackDepthContract();
        testDeepFromNullAndDeadThread();
        testDeepInvalidIdMatrix();
        testDeepBlockedLockChain();
        testDeepDumpAllThreads();
        testDeepVersionMethodSurface();
        System.out.println("PASS (" + passed + " assertions)");
    }
}
