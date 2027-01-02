/*
 * @test
 * @summary JVMS 4.11: the number of direct superinterfaces is bounded by the
 *          u2 interfaces_count item (at most 65535).  Because each distinct
 *          interface needs two constant pool entries (Class + Utf8) and the
 *          constant pool holds at most 65534 entries, 32765 distinct
 *          interfaces is the encodable maximum (covered by
 *          InterfacesCountPositiveTest).  A class declaring 65535 entries that
 *          repeat one interface, and a class whose interfaces_count (65535)
 *          exceeds the entries actually present, are rejected with
 *          ClassFormatError; a small well-formed class loads and reports its
 *          interfaces.  Note: JVMS 4.11 itself permits 65535; HotSpot rejects
 *          duplicate interface names, so the limit is only reachable with
 *          distinct interfaces.
 * @run main InterfacesCountLimitTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;

public class InterfacesCountLimitTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // CP: 1/2=this, 3/4=Object, 5/6=I0 name, 7/8=I1 name (caller supplies names).
    static byte[] build(String cls, String i0, String i1, int declared, int entries) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52); u2(d, 9);
        u1(d, 7); u2(d, 2); utf8(d, cls);
        u1(d, 7); u2(d, 4); utf8(d, "java/lang/Object");
        u1(d, 7); u2(d, 6); utf8(d, i0);
        u1(d, 7); u2(d, 8); utf8(d, i1);
        u2(d, 0x0021); u2(d, 1); u2(d, 3); u2(d, declared);
        for (int i = 0; i < entries; i++) u2(d, i % 2 == 0 ? 5 : 7);
        u2(d, 0); u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    static class Loader extends ClassLoader {
        Class<?> define(String name, byte[] b) { return defineClass(name, b, 0, b.length); }
    }

    static Throwable defError(String name, byte[] b) {
        try { new Loader().define(name, b); return null; }
        catch (Throwable t) { return t; }
    }

    public static void main(String[] args) throws Exception {
        // Positive control: two distinct interfaces load.
        Class<?> pos = new Loader().define("TwoIfaces",
                build("TwoIfaces", "java/lang/Runnable", "java/lang/Cloneable", 2, 2));
        check(pos.getInterfaces().length == 2, "class with two distinct interfaces loads");

        // interfaces_count = 65535 repeating one interface name.
        Throwable dup = defError("DupIfaces",
                build("DupIfaces", "java/lang/Runnable", "java/lang/Runnable", 65535, 65535));
        check(dup instanceof ClassFormatError,
                "interfaces_count 65535 with duplicate interface -> ClassFormatError, got " + dup);
        if (dup != null) System.out.println("duplicate interface rejected with: " + dup);

        // interfaces_count = 65535 declared but only 2 entries present.
        Throwable shortf = defError("ShortIfaces",
                build("ShortIfaces", "java/lang/Runnable", "java/lang/Cloneable", 65535, 2));
        check(shortf instanceof ClassFormatError,
                "interfaces_count 65535 with truncated entries -> ClassFormatError, got " + shortf);
        if (shortf != null) System.out.println("truncated interfaces rejected with: " + shortf);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
