/*
 * @test
 * @summary java.lang.management.LockInfo conformance: white-box structure + black-box behavior.
 * @run main LockInfoTest
 */
import java.lang.management.LockInfo;
import java.lang.reflect.Modifier;

public class LockInfoTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); passed++; }

    // ---- Part 1: white-box (structural) ----
    static void testWhiteBox() throws Exception {
        Class<?> c = Class.forName("java.lang.management.LockInfo");
        check(!c.isInterface() && !Modifier.isAbstract(c.getModifiers()), "concrete class");
        check(c.getSuperclass() == Object.class, "extends Object");
        check(c.getConstructor(String.class, int.class) != null, "constructor (String,int)");
        check(c.getMethod("getClassName").getReturnType() == String.class, "getClassName returns String");
        check(c.getMethod("getIdentityHashCode").getReturnType() == int.class, "getIdentityHashCode returns int");
        check(c.getMethod("from", javax.management.openmbean.CompositeData.class).getReturnType() == LockInfo.class,
              "from returns LockInfo");
    }

    // ---- Part 2: black-box (behavioral) ----
    static void testBlackBox() {
        LockInfo li = new LockInfo("java.lang.String", 42);
        check("java.lang.String".equals(li.getClassName()), "getClassName");
        check(li.getIdentityHashCode() == 42, "getIdentityHashCode");
        check(li.toString().contains("java.lang.String"), "toString contains className");

        LockInfo zero = new LockInfo("java.util.List", 0);
        check(zero.getIdentityHashCode() == 0, "identity hash 0");
        check("java.util.List".equals(zero.getClassName()), "getClassName second");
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

    static void testDeepToStringFormat() {
        LockInfo li = new LockInfo("java.lang.Object", 1234567);
        check(("java.lang.Object@" + Integer.toHexString(1234567)).equals(li.toString()),
              "toString is className@identityHashCodeHex, got " + li.toString());
        LockInfo zero = new LockInfo("java.lang.Object", 0);
        check("java.lang.Object@0".equals(zero.toString()), "identity hash 0 renders as 0");
        LockInfo neg = new LockInfo("java.lang.Object", -1);
        check(("java.lang.Object@" + Integer.toHexString(-1)).equals(neg.toString()),
              "negative identity hash renders unsigned hex");
        LockInfo plain = new LockInfo("X", 7);
        check("X@7".equals(plain.toString()), "short class name unqualified, no padding");
    }

    static void testDeepNullClassName() {
        expectNPE(new Runnable() { public void run() { new LockInfo(null, 1); } },
                  "className=null", "className");
        // identity hash 0 and negative are accepted; only the name is validated
        check(new LockInfo("C", 0).getIdentityHashCode() == 0, "identity hash 0 legal");
    }

    static void testDeepFromNull() {
        check(LockInfo.from(null) == null, "from(null) returns null (no NPE)");
    }

    static void testDeepIdentityEquals() {
        // LockInfo does not override equals/hashCode: identity semantics
        LockInfo a = new LockInfo("C", 1);
        LockInfo b = new LockInfo("C", 1);
        check(a.equals(a), "equals self");
        check(!a.equals(b), "no value equals: identity semantics");
        check(!a.equals(null), "equals(null) false");
    }

    static void testDeepBlockedWaiterLockIdentity() throws Exception {
        startLockChain();
        try {
            java.lang.management.ThreadMXBean tm = java.lang.management.ManagementFactory.getThreadMXBean();
            java.lang.management.ThreadInfo bi = tm.getThreadInfo(chainBlocked.getId(), Integer.MAX_VALUE);
            check(bi != null, "blocked thread info non-null");
            check(bi.getThreadState() == Thread.State.BLOCKED, "waiter state BLOCKED, got " + bi.getThreadState());
            LockInfo info = bi.getLockInfo();
            check(info != null, "getLockInfo non-null while BLOCKED");
            String expected = "java.lang.Object@" + Integer.toHexString(System.identityHashCode(CHAIN_LOCK));
            check(expected.equals(info.toString()),
                  "getLockInfo identity matches the contended monitor: " + info + " vs " + expected);
            check(expected.equals(bi.getLockName()),
                  "getLockName is the fully qualified monitor identity");
            check(bi.getLockOwnerId() == chainHolder.getId(), "lock owner is the holder thread");
            check("ChainHolder".equals(bi.getLockOwnerName()), "lock owner name resolved");
        } finally {
            stopLockChain();
        }
    }

    public static void main(String[] args) throws Exception {
        testWhiteBox();
        testBlackBox();
        testDeepToStringFormat();
        testDeepNullClassName();
        testDeepFromNull();
        testDeepIdentityEquals();
        testDeepBlockedWaiterLockIdentity();
        System.out.println("PASS (" + passed + " assertions)");
    }
}
