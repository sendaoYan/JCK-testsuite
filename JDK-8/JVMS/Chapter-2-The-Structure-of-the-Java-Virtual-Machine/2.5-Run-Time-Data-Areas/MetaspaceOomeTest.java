/*
 * @test
 * @summary JVMS 2.5.4: the method area stores per-class structures such as the
 *          run-time constant pool, field and method data and method code; if
 *          memory in the method area cannot be made available to satisfy an
 *          allocation request, the Java Virtual Machine throws an
 *          OutOfMemoryError.  Loading classes until the (bounded) method area
 *          is exhausted raises a catchable OutOfMemoryError.
 * @run main/othervm -XX:MaxMetaspaceSize=16m MetaspaceOomeTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;

public class MetaspaceOomeTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }

    // Minimal otherwise-valid class file (JVMS 4.1): public class <name>
    // extends java/lang/Object with no fields, methods or attributes.
    static byte[] build(String name) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 5);
        u1(d, 7); u2(d, 2);
        u1(d, 1); byte[] nb = name.getBytes("UTF-8"); u2(d, nb.length); d.write(nb);
        u1(d, 7); u2(d, 4);
        u1(d, 1); byte[] ob = "java/lang/Object".getBytes("UTF-8"); u2(d, ob.length); d.write(ob);
        u2(d, 0x0021); u2(d, 1); u2(d, 3);
        u2(d, 0); u2(d, 0); u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    static class GenLoader extends ClassLoader {
        Class<?> define(String name, byte[] b) {
            return defineClass(name, b, 0, b.length);
        }
    }

    public static void main(String[] args) throws Exception {
        GenLoader loader = new GenLoader();
        boolean oome = false;
        int loaded = 0;
        try {
            for (int i = 0; i < 300000; i++) {
                String name = "MetaspaceGen" + i;
                loader.define(name, build(name));
                loaded++;
            }
        } catch (OutOfMemoryError expected) {
            oome = true;
        }
        check(oome, "exhausting the method area throws OutOfMemoryError");
        check(loaded > 0, "classes were defined before the method area was exhausted");

        // The VM remains usable for ordinary allocations and computation.
        int[] scratch = new int[1024];
        scratch[1023] = 7;
        check(scratch[1023] == 7, "VM remains usable after method area OutOfMemoryError");

        System.out.println("PASS (" + passed + " assertions, classes=" + loaded + ")");
    }
}
