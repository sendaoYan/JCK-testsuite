/*
 * @test
 * @summary JVMS 3.13 (Java SE 8): a finally clause must run on every exit path
 *          -- normal completion and abrupt (exception) completion -- and the
 *          original exception is rethrown afterwards; a new exception thrown
 *          by the finally clause replaces the original.  javac 8 (class
 *          version 52.0) duplicates the finally body at every exit point and
 *          emits no jsr/ret, using a catch-all handler (catch_type = 0) that
 *          ends with aload_X; athrow; a version 50.0 jasm class uses jsr/ret
 *          to achieve the same semantics.
 * @compile FinallyJsrV50.jasm
 * @run main FinallyCompilationTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FinallyCompilationTest {
    static int passed = 0;
    public static int calls = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void wrapItUp() { calls++; }

    void tryItOut(boolean fail) {
        if (fail) throw new RuntimeException("orig");
    }

    void handleExc(RuntimeException e) { }

    void tryFinally(boolean fail) {
        try {
            tryItOut(fail);
        } finally {
            wrapItUp();
        }
    }

    void tryCatchFinally(int mode) {
        try {
            if (mode == 1) throw new IllegalStateException("caught");
            if (mode == 2) throw new RuntimeException("uncaught");
        } catch (IllegalStateException e) {
            handleExc(e);
        } finally {
            wrapItUp();
        }
    }

    void finallyThrows(boolean fail) {
        try {
            if (fail) throw new IllegalArgumentException("original");
        } finally {
            if (fail) throw new IllegalStateException("replacement");
        }
    }

    static class Entry {
        int start, end, handler, catchType;
    }

    static class MethodData {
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

    static class Parsed {
        int[] tag, ref1, ref2, classIdx;
        String[] utf;
        Map<String, MethodData> methods = new HashMap<String, MethodData>();
    }

    static Parsed parse(byte[] b) throws Exception {
        Parsed p = new Parsed();
        DataInputStream d = new DataInputStream(new java.io.ByteArrayInputStream(b));
        d.readInt(); d.readUnsignedShort(); d.readUnsignedShort();
        int n = d.readUnsignedShort();
        p.tag = new int[n]; p.ref1 = new int[n]; p.ref2 = new int[n];
        p.classIdx = new int[n]; p.utf = new String[n];
        for (int i = 1; i < n; i++) {
            int t = d.readUnsignedByte();
            p.tag[i] = t;
            if (t == 1) {
                int len = d.readUnsignedShort(); byte[] s = new byte[len]; d.readFully(s);
                p.utf[i] = new String(s, "UTF-8");
            } else if (t == 7) p.classIdx[i] = d.readUnsignedShort();
            else if (t == 8 || t == 16 || t == 19 || t == 20) d.readUnsignedShort();
            else if (t == 3 || t == 4) d.readInt();
            else if (t == 5 || t == 6) { d.readLong(); i++; }
            else if (t == 9 || t == 10 || t == 11 || t == 12 || t == 17 || t == 18) {
                p.ref1[i] = d.readUnsignedShort(); p.ref2[i] = d.readUnsignedShort();
            } else if (t == 15) { d.readUnsignedByte(); d.readUnsignedShort(); }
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
        for (int i = 0; i < mc; i++) {
            d.readUnsignedShort();
            String name = p.utf[d.readUnsignedShort()];
            d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            MethodData md = new MethodData();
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
            p.methods.put(name, md);
        }
        return p;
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

    static List<int[]> insns(byte[] code) {
        List<int[]> out = new ArrayList<int[]>();
        for (int pc = 0; pc < code.length; pc += insnLen(code, pc))
            out.add(new int[] { pc, code[pc] & 0xff });
        return out;
    }

    static int countWrapCalls(Parsed p, byte[] code) {
        int n = 0;
        for (int[] in : insns(code)) {
            if (in[1] == 0xb8) {
                int idx = u2(code, in[0] + 1);
                if (p.tag[idx] == 10) {
                    int nt = p.ref2[idx];
                    String name = p.utf[p.ref1[nt]];
                    if ("wrapItUp".equals(name)) n++;
                }
            }
        }
        return n;
    }

    static void checkNoJsrRet(byte[] code, String what) {
        for (int[] in : insns(code)) {
            check(in[1] != 0xa8 && in[1] != 0xc9 && in[1] != 0xa9,
                    what + " contains no jsr/jsr_w/ret");
        }
    }

    static void checkCatchAllHandler(byte[] code, Entry e, String what) {
        check(e.catchType == 0, what + " catch-all handler has catch_type 0 (any)");
        int op = code[e.handler] & 0xff;
        check(op == 0x3a || (op >= 0x4b && op <= 0x4e),
                what + " handler starts with astore, got 0x" + Integer.toHexString(op));
        List<int[]> is = insns(code);
        boolean foundAthrow = false;
        for (int k = 1; k < is.size(); k++) {
            if (is.get(k)[0] >= e.handler && is.get(k)[1] == 0xbf) {
                int prev = is.get(k - 1)[1];
                if (prev >= 0x2a && prev <= 0x2d) {
                    foundAthrow = true;
                    break;
                }
            }
        }
        check(foundAthrow, what + " handler ends with aload_X; athrow");
    }

    public static void main(String[] args) throws Exception {
        Parsed p = parse(readAll(FinallyCompilationTest.class
                .getResourceAsStream("FinallyCompilationTest.class")));

        // Class version 52.0: finally is inlined, no jsr/ret.
        MethodData tf = p.methods.get("tryFinally");
        checkNoJsrRet(tf.code, "tryFinally");
        check(countWrapCalls(p, tf.code) == 2,
                "tryFinally duplicates finally on normal and exception paths (got "
                        + countWrapCalls(p, tf.code) + ")");
        check(tf.table.size() == 1, "tryFinally has one catch-all table entry");
        checkCatchAllHandler(tf.code, tf.table.get(0), "tryFinally");

        MethodData tcf = p.methods.get("tryCatchFinally");
        checkNoJsrRet(tcf.code, "tryCatchFinally");
        int wrapCount = countWrapCalls(p, tcf.code);
        check(wrapCount >= 2, "tryCatchFinally has finally body on normal and abrupt paths, got "
                + wrapCount);
        boolean hasCatchAll = false;
        for (Entry e : tcf.table) {
            if (e.catchType == 0) {
                hasCatchAll = true;
                checkCatchAllHandler(tcf.code, e, "tryCatchFinally");
            }
        }
        check(hasCatchAll, "tryCatchFinally has a catch-all handler entry");

        // Runtime semantics of the v52 try/finally and try/catch/finally.
        FinallyCompilationTest t = new FinallyCompilationTest();
        calls = 0;
        t.tryFinally(false);
        check(calls == 1, "finally runs once on normal completion");
        calls = 0;
        boolean orig = false;
        try {
            t.tryFinally(true);
        } catch (RuntimeException e) {
            orig = "orig".equals(e.getMessage());
        }
        check(orig, "original exception rethrown after finally");
        check(calls == 1, "finally runs once on abrupt completion");

        calls = 0;
        t.tryCatchFinally(0);
        check(calls == 1, "tryCatchFinally finally runs on normal completion");
        calls = 0;
        t.tryCatchFinally(1);
        check(calls == 1, "tryCatchFinally finally runs on catch path");
        calls = 0;
        boolean uncaught = false;
        try {
            t.tryCatchFinally(2);
        } catch (RuntimeException e) {
            uncaught = "uncaught".equals(e.getMessage());
        }
        check(uncaught, "uncaught exception rethrown after tryCatchFinally");
        check(calls == 1, "tryCatchFinally finally runs on uncaught exception path");

        // Exception thrown by finally replaces the original exception.
        boolean replaced = false;
        try {
            t.finallyThrows(true);
        } catch (IllegalStateException e) {
            replaced = "replacement".equals(e.getMessage()) && e.getSuppressed().length == 0;
        }
        check(replaced, "exception thrown by finally replaces the original");

        // Version 50.0 jasm class using jsr/ret for finally.
        calls = 0;
        FinallyJsrV50.run(0);
        check(calls == 1, "v50 jsr/ret finally runs on normal path");
        calls = 0;
        boolean v50Orig = false;
        try {
            FinallyJsrV50.run(1);
        } catch (RuntimeException e) {
            v50Orig = true;
        }
        check(v50Orig, "v50 jsr/ret finally rethrows original exception");
        check(calls == 1, "v50 jsr/ret finally runs on exception path");
        calls = 0;
        boolean v50Replaced = false;
        try {
            FinallyJsrV50.run(2);
        } catch (IllegalStateException e) {
            v50Replaced = true;
        }
        check(v50Replaced, "v50 finally throwing new exception replaces original");
        check(calls == 1, "v50 finally ran before throwing new exception");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
