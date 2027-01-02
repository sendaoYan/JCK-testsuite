/*
 * @test
 * @summary JVMS 4.11: the number of direct superinterfaces is bounded by the
 *          u2 interfaces_count item.  The largest class file that can carry
 *          distinct superinterfaces uses constant_pool_count = 65535: after
 *          the 4 base entries (this class, Object, and their names) each
 *          interface needs 2 entries (CONSTANT_Class_info + its Utf8 name), so
 *          32765 distinct interfaces is the maximum encodable count.  Such a
 *          class loads and reports all 32765 interfaces; declaring one more
 *          interface than entries present is rejected with ClassFormatError
 *          during format checking (JVMS 4.8).
 * @run main InterfacesCountPositiveTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;

public class InterfacesCountPositiveTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // Minimal public interface <name> extending java/lang/Object.
    static byte[] interfaceClass(String name) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52); u2(d, 5);
        u1(d, 7); u2(d, 2); utf8(d, name);
        u1(d, 7); u2(d, 4); utf8(d, "java/lang/Object");
        u2(d, 0x0601);              // ACC_PUBLIC | ACC_INTERFACE | ACC_ABSTRACT
        u2(d, 1); u2(d, 3); u2(d, 0);
        u2(d, 0); u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    static class Loader extends ClassLoader {
        Class<?> define(String name, byte[] b) { return defineClass(name, b, 0, b.length); }
    }

    // Class <cls> implementing n distinct interfaces Iface0..Iface(n-1).
    // If declared > n the interfaces array is deliberately short.
    static byte[] build(String cls, int n, int declared) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 5 + 2 * n);
        u1(d, 7); u2(d, 2); utf8(d, cls);
        u1(d, 7); u2(d, 4); utf8(d, "java/lang/Object");
        int idx = 5;
        int[] ifaceIdx = new int[n];
        for (int i = 0; i < n; i++) {
            u1(d, 7); u2(d, idx + 1);
            utf8(d, "Iface" + i);
            ifaceIdx[i] = idx;
            idx += 2;
        }
        u2(d, 0x0021); u2(d, 1); u2(d, 3);
        u2(d, declared);
        for (int i = 0; i < n; i++) u2(d, ifaceIdx[i]);
        u2(d, 0); u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        int N = 32765;
        Loader l = new Loader();
        for (int i = 0; i < N; i++) l.define("Iface" + i, interfaceClass("Iface" + i));
        Class<?> c = l.define("ManyIfaces", build("ManyIfaces", N, N));
        check(c.getInterfaces().length == N,
                "class with " + N + " distinct direct superinterfaces loads, got "
                + c.getInterfaces().length);

        // Negative: interfaces_count declares one more interface than entries.
        Loader l2 = new Loader();
        for (int i = 0; i < 2; i++) l2.define("Iface" + i, interfaceClass("Iface" + i));
        Throwable t = null;
        try {
            l2.define("ShortIfaces", build("ShortIfaces", 2, 3));
        } catch (Throwable x) {
            t = x;
        }
        check(t instanceof ClassFormatError,
                "interfaces_count larger than the entries present -> ClassFormatError, got " + t);
        if (t != null) System.out.println("mismatched interfaces rejected with: " + t);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
