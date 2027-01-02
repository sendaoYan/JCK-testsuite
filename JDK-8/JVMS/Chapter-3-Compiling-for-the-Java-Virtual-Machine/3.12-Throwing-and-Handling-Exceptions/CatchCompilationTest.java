/*
 * @test
 * @summary JVMS 3.12 (Java SE 8): try/catch compiles to exception_table entries
 *          -- one per catch clause in source order, each range [from,to) starts
 *          at the try block and ends before the trailing transfer instruction,
 *          each handler starts with astore, and nested catch entries overlap so
 *          the inner catch is searched first.  At run time a subclass of the
 *          second catch type selects the second handler.
 * @run main CatchCompilationTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CatchCompilationTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class TestExc extends RuntimeException { }
    static class TestExc1 extends RuntimeException { }
    static class TestExc2 extends RuntimeException { }
    static class SubExc2 extends TestExc2 { }

    void tryItOut() { }
    void handleExc(RuntimeException e) { }

    void catchOne() {
        try { tryItOut(); } catch (TestExc e) { handleExc(e); }
    }

    void catchTwo() {
        try { tryItOut(); } catch (TestExc1 e) { handleExc(e); } catch (TestExc2 e) { handleExc(e); }
    }

    void nestedCatch() {
        try {
            try { tryItOut(); } catch (TestExc1 e) { handleExc(e); }
        } catch (TestExc2 e) { handleExc(e); }
    }

    static int catchTwoValue(int which) {
        try {
            if (which == 1) throw new TestExc1();
            if (which == 2) throw new TestExc2();
            if (which == 3) throw new SubExc2();
            return 0;
        } catch (TestExc1 e) {
            return 1;
        } catch (TestExc2 e) {
            return 2;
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
        String[] utf;
        int[] classIdx;
        Map<String, MethodData> methods = new HashMap<String, MethodData>();
    }

    static Parsed parse(byte[] b) throws Exception {
        Parsed p = new Parsed();
        DataInputStream d = new DataInputStream(new java.io.ByteArrayInputStream(b));
        d.readInt(); d.readUnsignedShort(); d.readUnsignedShort();
        int n = d.readUnsignedShort();
        p.utf = new String[n]; p.classIdx = new int[n];
        for (int i = 1; i < n; i++) {
            int t = d.readUnsignedByte();
            if (t == 1) {
                int len = d.readUnsignedShort(); byte[] s = new byte[len]; d.readFully(s);
                p.utf[i] = new String(s, "UTF-8");
            } else if (t == 7) p.classIdx[i] = d.readUnsignedShort();
            else if (t == 8 || t == 16 || t == 19 || t == 20) d.readUnsignedShort();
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

    static String catchName(Parsed p, Entry e) {
        if (e.catchType == 0) return "any";
        return p.utf[p.classIdx[e.catchType]];
    }

    public static void main(String[] args) throws Exception {
        Parsed p = parse(readAll(CatchCompilationTest.class
                .getResourceAsStream("CatchCompilationTest.class")));

        // catchOne: one entry catching TestExc over [0,4), handler starts with astore_1.
        MethodData one = p.methods.get("catchOne");
        check(one.table.size() == 1, "catchOne has one exception table entry");
        Entry e = one.table.get(0);
        check(catchName(p, e).equals("CatchCompilationTest$TestExc"),
                "catchOne entry type is TestExc");
        check(e.start == 0 && e.end == 4,
                "catchOne range is [0,4) (excludes the instruction at 4), got ["
                        + e.start + "," + e.end + ")");
        check((one.code[e.handler] & 0xff) == 0x4c,
                "catchOne handler starts with astore_1 (0x4c)");

        // catchTwo: entries in source order TestExc1 then TestExc2.
        MethodData two = p.methods.get("catchTwo");
        check(two.table.size() == 2, "catchTwo has two exception table entries");
        Entry e1 = two.table.get(0), e2 = two.table.get(1);
        check(catchName(p, e1).equals("CatchCompilationTest$TestExc1"),
                "catchTwo first entry catches TestExc1");
        check(catchName(p, e2).equals("CatchCompilationTest$TestExc2"),
                "catchTwo second entry catches TestExc2");
        check(e1.start == 0 && e1.end == 4 && e2.start == 0 && e2.end == 4,
                "catchTwo entries both cover [0,4)");
        check((two.code[e1.handler] & 0xff) == 0x4c
                && (two.code[e2.handler] & 0xff) == 0x4c,
                "catchTwo handlers start with astore_1");

        // nestedCatch: inner TestExc1 entry ends at 4 (excludes offset 4);
        // outer TestExc2 entry extends over the inner handler code.
        MethodData nested = p.methods.get("nestedCatch");
        check(nested.table.size() == 2, "nestedCatch has two exception table entries");
        Entry in = nested.table.get(0), out = nested.table.get(1);
        check(catchName(p, in).equals("CatchCompilationTest$TestExc1"),
                "nestedCatch first entry catches TestExc1");
        check(catchName(p, out).equals("CatchCompilationTest$TestExc2"),
                "nestedCatch second entry catches TestExc2");
        check(in.start == 0 && in.end == 4,
                "nestedCatch TestExc1 entry is [0,4) and excludes offset 4, got ["
                        + in.start + "," + in.end + ")");
        check((nested.code[in.handler] & 0xff) == 0x4c,
                "nestedCatch inner handler starts with astore_1");
        check(out.start == 0 && out.end == 13,
                "nestedCatch TestExc2 entry is [0,13), got [" + out.start + "," + out.end + ")");
        check(out.start <= in.handler && in.handler < out.end,
                "nestedCatch outer entry covers the inner handler code");
        check((nested.code[out.handler] & 0xff) == 0x4c,
                "nestedCatch outer handler starts with astore_1");

        // Runtime: first matching catch in source order, including subclass.
        check(catchTwoValue(0) == 0, "catchTwoValue no exception returns 0");
        check(catchTwoValue(1) == 1, "TestExc1 selects first handler");
        check(catchTwoValue(2) == 2, "TestExc2 selects second handler");
        check(catchTwoValue(3) == 2,
                "SubExc2 (subclass of TestExc2) selects the second handler");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
