/*
 * @test
 * @summary JVMS 2.11.10: method-level synchronization is performed implicitly
 *          by method invocation and return.  A synchronized method has
 *          ACC_SYNCHRONIZED (0x0020) and no monitorenter/monitorexit; the
 *          thread enters the monitor on invocation and exits it whether the
 *          method completes normally or abruptly, so the monitor is free and
 *          another thread can acquire it after an exception is thrown.
 * @run main SynchronizedMethodsTest
 */

import java.io.InputStream;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.CodeElement;
import java.lang.classfile.Instruction;
import java.lang.classfile.MethodModel;
import java.lang.classfile.Opcode;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public class SynchronizedMethodsTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static synchronized void boom() {
        throw new RuntimeException("boom");
    }

    static synchronized boolean holdsClassMonitor() {
        return Thread.holdsLock(SynchronizedMethodsTest.class);
    }

    synchronized void boomInstance() {
        throw new RuntimeException("boom-instance");
    }

    synchronized boolean holdsInstanceMonitor() {
        return Thread.holdsLock(this);
    }

    static MethodModel methodOf(ClassModel cm, String name) {
        for (MethodModel mm : cm.methods()) {
            if (mm.methodName().stringValue().equals(name)) return mm;
        }
        throw new AssertionError("method not found: " + name);
    }

    static boolean hasMonitorOpcode(MethodModel mm) {
        if (mm.code().isEmpty()) return false;
        for (CodeElement ce : mm.code().get()) {
            if (ce instanceof Instruction ins
                    && (ins.opcode() == Opcode.MONITORENTER
                        || ins.opcode() == Opcode.MONITOREXIT)) {
                return true;
            }
        }
        return false;
    }

    static boolean acquiresWithin(Thread t, long ms) throws InterruptedException {
        t.start();
        t.join(ms);
        boolean done = !t.isAlive();
        if (!done) t.interrupt();
        return done;
    }

    public static void main(String[] args) throws Exception {
        byte[] b;
        try (InputStream in = SynchronizedMethodsTest.class
                .getResourceAsStream("SynchronizedMethodsTest.class")) {
            b = in.readAllBytes();
        }
        ClassModel cm = ClassFile.of().parse(b);

        MethodModel boomM = methodOf(cm, "boom");
        check((boomM.flags().flagsMask() & 0x0020) != 0,
                "static synchronized method has ACC_SYNCHRONIZED (0x0020)");
        check(Modifier.isStatic(boomM.flags().flagsMask()),
                "static synchronized method keeps ACC_STATIC");
        check(!hasMonitorOpcode(boomM),
                "synchronized method uses ACC_SYNCHRONIZED, not monitorenter/monitorexit");

        MethodModel instM = methodOf(cm, "boomInstance");
        check((instM.flags().flagsMask() & 0x0020) != 0,
                "instance synchronized method has ACC_SYNCHRONIZED (0x0020)");
        check(!hasMonitorOpcode(instM),
                "instance synchronized method has no monitorenter/monitorexit");

        // Monitor is entered during the method invocation.
        check(holdsClassMonitor(), "synchronized static method holds the class monitor");

        // Abrupt completion releases the monitor.
        boolean threw = false;
        try {
            boom();
        } catch (RuntimeException e) {
            threw = true;
        }
        check(threw, "synchronized method exception propagated");
        check(!Thread.holdsLock(SynchronizedMethodsTest.class),
                "class monitor released after abrupt method completion");
        final boolean[] acquired = { false };
        Thread t1 = new Thread(() -> {
            synchronized (SynchronizedMethodsTest.class) { acquired[0] = true; }
        });
        t1.setDaemon(true);
        check(acquiresWithin(t1, 2000),
                "another thread acquired the class monitor within 2000 ms");
        check(acquired[0], "other thread completed its synchronized block");

        // Same for an instance synchronized method.
        SynchronizedMethodsTest inst = new SynchronizedMethodsTest();
        check(inst.holdsInstanceMonitor(), "synchronized instance method holds this monitor");
        threw = false;
        try {
            inst.boomInstance();
        } catch (RuntimeException e) {
            threw = true;
        }
        check(threw, "synchronized instance method exception propagated");
        check(!Thread.holdsLock(inst),
                "instance monitor released after abrupt method completion");
        final boolean[] acquired2 = { false };
        Thread t2 = new Thread(() -> {
            synchronized (inst) { acquired2[0] = true; }
        });
        t2.setDaemon(true);
        check(acquiresWithin(t2, 2000),
                "another thread acquired the instance monitor within 2000 ms");
        check(acquired2[0], "other thread completed its synchronized block on instance");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
