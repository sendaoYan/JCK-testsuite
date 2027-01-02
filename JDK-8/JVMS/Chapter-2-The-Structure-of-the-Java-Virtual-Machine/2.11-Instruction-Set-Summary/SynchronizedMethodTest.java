/*
 * @test
 * @summary JVMS 2.11.10 (Java SE 8): a synchronized method is marked with
 *          ACC_SYNCHRONIZED in method_info and the method invocation
 *          instructions enter the monitor on invocation and exit it on both
 *          normal and abrupt completion; while the monitor is held no other
 *          thread may enter the method.  The class file has no monitorenter or
 *          monitorexit instructions for such a method.
 * @run main SynchronizedMethodTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public class SynchronizedMethodTest {
    static int passed = 0;
    static final int ACC_SYNCHRONIZED = 0x0020;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class SyncTarget {
        final CountDownLatch inside = new CountDownLatch(1);
        final CountDownLatch release = new CountDownLatch(1);
        volatile boolean holdsInside;
        volatile boolean secondEntered;
        volatile boolean secondHolds;
        static volatile boolean staticHolds;

        synchronized void holdAndMaybeThrow(boolean fail) {
            holdsInside = Thread.holdsLock(this);
            inside.countDown();
            try {
                if (!release.await(5, TimeUnit.SECONDS))
                    throw new AssertionError("release timeout");
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            if (fail) throw new RuntimeException("boom");
        }

        synchronized void enter() {
            secondEntered = true;
            secondHolds = Thread.holdsLock(this);
        }

        static synchronized void staticSync() {
            staticHolds = Thread.holdsLock(SyncTarget.class);
        }

        void plain() { }
    }

    static class MethodInfo {
        int access;
        byte[] code;
    }

    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    static int insnLen(byte[] c, int pc) {
        int op = c[pc] & 0xff;
        switch (op) {
            case 0x10: case 0x12: case 0x15: case 0x16: case 0x17: case 0x18: case 0x19:
            case 0x36: case 0x37: case 0x38: case 0x39: case 0x3a: case 0xa9: case 0xbc:
                return 2;
            case 0x11: case 0x13: case 0x14: case 0x84:
            case 0x99: case 0x9a: case 0x9b: case 0x9c: case 0x9d: case 0x9e:
            case 0x9f: case 0xa0: case 0xa1: case 0xa2: case 0xa3: case 0xa4:
            case 0xa5: case 0xa6: case 0xa7: case 0xa8:
            case 0xb2: case 0xb3: case 0xb4: case 0xb5: case 0xb6: case 0xb7: case 0xb8:
            case 0xbb: case 0xbd: case 0xc0: case 0xc1: case 0xc6: case 0xc7:
                return 3;
            case 0xc5: return 4;
            case 0xb9: case 0xba: case 0xc8: case 0xc9: return 5;
            case 0xc4: return (c[pc + 1] & 0xff) == 0x84 ? 6 : 4;
            case 0xaa: {
                int base = (pc + 1 + 3) & ~3;
                int low = u4(c, base + 4), high = u4(c, base + 8);
                return base + 12 + (high - low + 1) * 4 - pc;
            }
            case 0xab: {
                int base = (pc + 1 + 3) & ~3;
                int npairs = u4(c, base + 4);
                return base + 8 + npairs * 8 - pc;
            }
            default: return 1;
        }
    }

    static int u2(byte[] c, int i) { return ((c[i] & 0xff) << 8) | (c[i + 1] & 0xff); }
    static int u4(byte[] c, int i) {
        return ((c[i] & 0xff) << 24) | ((c[i + 1] & 0xff) << 16)
             | ((c[i + 2] & 0xff) << 8) | (c[i + 3] & 0xff);
    }

    static Map<String, MethodInfo> methods(byte[] b) throws Exception {
        DataInputStream d = new DataInputStream(new java.io.ByteArrayInputStream(b));
        d.readInt(); d.readUnsignedShort(); d.readUnsignedShort();
        int n = d.readUnsignedShort();
        String[] utf = new String[n];
        for (int i = 1; i < n; i++) {
            int t = d.readUnsignedByte();
            if (t == 1) {
                int len = d.readUnsignedShort(); byte[] s = new byte[len]; d.readFully(s);
                utf[i] = new String(s, "UTF-8");
            } else if (t == 7 || t == 8 || t == 16 || t == 19 || t == 20) d.readUnsignedShort();
            else if (t == 3 || t == 4) d.readInt();
            else if (t == 5 || t == 6) { d.readLong(); i++; }
            else if (t == 9 || t == 10 || t == 11 || t == 12 || t == 17 || t == 18) { d.readUnsignedShort(); d.readUnsignedShort(); }
            else if (t == 15) { d.readUnsignedByte(); d.readUnsignedShort(); }
        }
        d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
        int ic = d.readUnsignedShort();
        for (int i = 0; i < ic; i++) d.readUnsignedShort();
        int fc = d.readUnsignedShort();
        for (int i = 0; i < fc; i++) {
            d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            for (int j = 0; j < ac; j++) { d.readUnsignedShort(); int len = d.readInt(); d.skipBytes(len); }
        }
        int mc = d.readUnsignedShort();
        Map<String, MethodInfo> out = new HashMap<String, MethodInfo>();
        for (int i = 0; i < mc; i++) {
            MethodInfo mi = new MethodInfo();
            mi.access = d.readUnsignedShort();
            String name = utf[d.readUnsignedShort()];
            d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            for (int j = 0; j < ac; j++) {
                d.readUnsignedShort(); int len = d.readInt();
                byte[] attr = new byte[len]; d.readFully(attr);
                if (len >= 8) {
                    int clen = u4(attr, 4);
                    if (clen > 0 && 8 + clen <= len) {
                        mi.code = new byte[clen];
                        System.arraycopy(attr, 8, mi.code, 0, clen);
                    }
                }
            }
            out.put(name, mi);
        }
        return out;
    }

    static boolean hasOp(byte[] code, int op) {
        for (int pc = 0; pc < code.length; pc += insnLen(code, pc))
            if ((code[pc] & 0xff) == op) return true;
        return false;
    }

    public static void main(String[] args) throws Exception {
        // Class-file flags: ACC_SYNCHRONIZED and no explicit monitor ops.
        InputStream in = SynchronizedMethodTest.class
                .getResourceAsStream("SynchronizedMethodTest$SyncTarget.class");
        check(in != null, "SyncTarget class resource exists");
        Map<String, MethodInfo> ms = methods(readAll(in));
        for (String name : new String[] { "holdAndMaybeThrow", "enter", "staticSync" }) {
            MethodInfo mi = ms.get(name);
            check(mi != null, name + " present");
            check((mi.access & ACC_SYNCHRONIZED) != 0,
                    name + " has ACC_SYNCHRONIZED in method_info");
            check(mi.code != null && mi.code.length > 0, name + " has Code");
            check(!hasOp(mi.code, 0xc2) && !hasOp(mi.code, 0xc3),
                    name + " has no monitorenter/monitorexit");
        }
        check((ms.get("plain").access & ACC_SYNCHRONIZED) == 0,
                "plain method is not synchronized");

        // Normal completion: another thread cannot enter while the monitor is
        // held and enters after the first invocation returns.
        final SyncTarget target = new SyncTarget();
        final AtomicReference<Throwable> err1 = new AtomicReference<Throwable>();
        Thread t1 = new Thread(new Runnable() {
            public void run() {
                try { target.holdAndMaybeThrow(false); }
                catch (Throwable e) { err1.set(e); }
            }
        });
        t1.start();
        check(target.inside.await(5, TimeUnit.SECONDS),
                "first thread entered the synchronized method");
        check(target.holdsInside,
                "Thread.holdsLock(this) is true inside synchronized method");
        check(!Thread.holdsLock(target),
                "main thread does not own the monitor");

        final AtomicReference<Throwable> err2 = new AtomicReference<Throwable>();
        Thread t2 = new Thread(new Runnable() {
            public void run() {
                try { target.enter(); }
                catch (Throwable e) { err2.set(e); }
            }
        });
        t2.start();
        boolean blocked = false;
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (System.nanoTime() < deadline) {
            if (t2.getState() == Thread.State.BLOCKED) { blocked = true; break; }
            if (!t2.isAlive()) break;
            Thread.yield();
        }
        check(blocked, "second thread is BLOCKED on the synchronized method monitor");
        check(!target.secondEntered, "no other thread entered while monitor was held");

        target.release.countDown();
        t1.join(5000);
        t2.join(5000);
        check(!t1.isAlive() && !t2.isAlive(), "both threads completed");
        check(err1.get() == null && err2.get() == null, "threads saw no errors");
        check(target.secondEntered && target.secondHolds,
                "second thread entered after release and holds the monitor");

        // Abrupt completion: the monitor is exited before the exception is
        // rethrown, so another thread can acquire it immediately.
        final SyncTarget target2 = new SyncTarget();
        final AtomicReference<Throwable> err3 = new AtomicReference<Throwable>();
        Thread t3 = new Thread(new Runnable() {
            public void run() {
                try { target2.holdAndMaybeThrow(true); }
                catch (Throwable e) { err3.set(e); }
            }
        });
        t3.start();
        check(target2.inside.await(5, TimeUnit.SECONDS),
                "third thread entered the synchronized method");
        check(target2.holdsInside, "synchronized method held the monitor before throwing");
        target2.release.countDown();
        t3.join(5000);
        check(!t3.isAlive(), "throwing thread terminated");
        check(err3.get() instanceof RuntimeException
                && "boom".equals(err3.get().getMessage()),
                "exception escapes the synchronized method after monitor exit");
        final AtomicReference<Throwable> err4 = new AtomicReference<Throwable>();
        Thread t4 = new Thread(new Runnable() {
            public void run() {
                try { target2.enter(); }
                catch (Throwable e) { err4.set(e); }
            }
        });
        t4.setDaemon(true);
        t4.start();
        t4.join(5000);
        check(!t4.isAlive() && err4.get() == null && target2.secondEntered
                && target2.secondHolds,
                "another thread acquired the monitor after abrupt completion");

        // Static synchronized uses the Class object's monitor.
        SyncTarget.staticSync();
        check(SyncTarget.staticHolds,
                "static synchronized method holds the Class monitor");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
