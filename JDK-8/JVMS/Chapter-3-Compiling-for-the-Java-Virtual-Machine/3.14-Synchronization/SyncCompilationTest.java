/*
 * @test
 * @summary JVMS 3.14 (Java SE 8): a synchronized block compiles to
 *          monitorenter/monitorexit with a catch-all handler that exits the
 *          monitor and rethrows, so the monitor is released on normal and
 *          abrupt completion; a synchronized method uses ACC_SYNCHRONIZED and
 *          contains no monitorenter/monitorexit instructions.
 * @run main SyncCompilationTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SyncCompilationTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Foo { }

    boolean syncHolds;
    static volatile boolean staticHolds;

    void doSomething() { }

    void onlyMe(Foo f) {
        synchronized (f) {
            doSomething();
        }
    }

    void onlyMeThrow(Foo f) {
        synchronized (f) {
            doSomething();
            throw new RuntimeException("boom");
        }
    }

    synchronized void syncMethod() {
        syncHolds = Thread.holdsLock(this);
    }

    static synchronized void staticSync() {
        staticHolds = Thread.holdsLock(SyncCompilationTest.class);
    }

    static class Entry {
        int start, end, handler, catchType;
    }

    static class MethodData {
        int access;
        byte[] code;
        List<Entry> table = new ArrayList<Entry>();
    }

    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    static int u2(byte[] c, int i) { return ((c[i] & 0xff) << 8) | (c[i + 1] & 0xff); }
    static int u4(byte[] c, int i) {
        return ((c[i] & 0xff) << 24) | ((c[i + 1] & 0xff) << 16)
             | ((c[i + 2] & 0xff) << 8) | (c[i + 3] & 0xff);
    }

    static Map<String, MethodData> parse(byte[] b) throws Exception {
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
        Map<String, MethodData> out = new HashMap<String, MethodData>();
        for (int i = 0; i < mc; i++) {
            MethodData md = new MethodData();
            md.access = d.readUnsignedShort();
            String name = utf[d.readUnsignedShort()];
            d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            for (int j = 0; j < ac; j++) {
                d.readUnsignedShort(); int len = d.readInt();
                byte[] attr = new byte[len]; d.readFully(attr);
                if (len >= 8) {
                    int clen = u4(attr, 4);
                    if (clen > 0 && 8 + clen <= len) {
                        md.code = new byte[clen];
                        System.arraycopy(attr, 8, md.code, 0, clen);
                        int etOff = 8 + clen;
                        if (etOff + 2 <= len) {
                            int etCount = u2(attr, etOff);
                            for (int k = 0; k < etCount; k++) {
                                Entry e = new Entry();
                                e.start = u2(attr, etOff + 2 + k * 8);
                                e.end = u2(attr, etOff + 4 + k * 8);
                                e.handler = u2(attr, etOff + 6 + k * 8);
                                e.catchType = u2(attr, etOff + 8 + k * 8);
                                md.table.add(e);
                            }
                        }
                    }
                }
            }
            out.put(name, md);
        }
        return out;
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

    static List<Integer> opcodes(byte[] code) {
        List<Integer> out = new ArrayList<Integer>();
        for (int pc = 0; pc < code.length; pc += insnLen(code, pc))
            out.add(code[pc] & 0xff);
        return out;
    }

    public static void main(String[] args) throws Exception {
        Map<String, MethodData> ms = parse(readAll(SyncCompilationTest.class
                .getResourceAsStream("SyncCompilationTest.class")));

        // onlyMe bytecode shape from JVMS 3.14 (javac 8 version 52.0).
        MethodData onlyMe = ms.get("onlyMe");
        int[] expected = {
            0x2b,       // aload_1
            0x59,       // dup
            0x4d,       // astore_2
            0xc2,       // monitorenter
            0x2a,       // aload_0
            0xb6,       // invokevirtual doSomething
            0x2c,       // aload_2
            0xc3,       // monitorexit
            0xa7,       // goto
            0x4e,       // astore_3
            0x2c,       // aload_2
            0xc3,       // monitorexit
            0x2d,       // aload_3
            0xbf,       // athrow
            0xb1        // return
        };
        List<Integer> got = opcodes(onlyMe.code);
        check(got.size() == expected.length,
                "onlyMe has " + expected.length + " instructions, got " + got.size());
        for (int i = 0; i < expected.length; i++)
            check(got.get(i) == expected[i],
                    "onlyMe instruction " + i + " is 0x" + Integer.toHexString(expected[i])
                            + ", got 0x" + Integer.toHexString(got.get(i)));

        // Two catch-all handlers: one for the body, one for the exit handler.
        check(onlyMe.table.size() == 2, "onlyMe has two exception table entries");
        for (Entry e : onlyMe.table)
            check(e.catchType == 0, "onlyMe handler is catch-all (catch_type 0)");
        Entry body = onlyMe.table.get(0), exit = onlyMe.table.get(1);
        check(body.start == 4 && body.end == 10 && body.handler == 13,
                "onlyMe body handler covers [4,10) -> 13");
        check(exit.start == 13 && exit.end == 16 && exit.handler == 13,
                "onlyMe exit handler covers [13,16) -> 13");

        // Synchronized methods carry ACC_SYNCHRONIZED and no monitor ops.
        MethodData sm = ms.get("syncMethod");
        check((sm.access & 0x0020) != 0, "syncMethod has ACC_SYNCHRONIZED");
        check(!opcodes(sm.code).contains(0xc2) && !opcodes(sm.code).contains(0xc3),
                "syncMethod contains no monitorenter/monitorexit");
        MethodData ss = ms.get("staticSync");
        check((ss.access & 0x0020) != 0 && (ss.access & 0x0008) != 0,
                "staticSync is ACC_STATIC and ACC_SYNCHRONIZED");
        check(!opcodes(ss.code).contains(0xc2) && !opcodes(ss.code).contains(0xc3),
                "staticSync contains no monitorenter/monitorexit");

        // Runtime: monitor released on normal and abrupt block completion.
        final SyncCompilationTest t = new SyncCompilationTest();
        final Foo f = new Foo();
        t.onlyMe(f);
        check(!Thread.holdsLock(f), "monitor released after normal block completion");
        boolean thrown = false;
        try {
            t.onlyMeThrow(f);
        } catch (RuntimeException e) {
            thrown = "boom".equals(e.getMessage());
        }
        check(thrown, "exception escapes synchronized block");
        check(!Thread.holdsLock(f), "monitor released after abrupt block completion");

        final boolean[] acquired = { false };
        Thread other = new Thread(new Runnable() {
            public void run() {
                synchronized (f) { acquired[0] = true; }
            }
        });
        other.setDaemon(true);
        other.start();
        other.join(5000);
        check(!other.isAlive() && acquired[0],
                "another thread acquired the monitor after abrupt completion");

        t.syncMethod();
        check(t.syncHolds, "synchronized method holds this monitor");
        check(!Thread.holdsLock(t), "monitor released after synchronized method returns");
        SyncCompilationTest.staticSync();
        check(SyncCompilationTest.staticHolds,
                "static synchronized method holds the Class monitor");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
