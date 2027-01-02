/*
 * @test
 * @summary JVMS 2.6.3 (Java SE 8): each frame has a reference to the run-time
 *          constant pool and dynamic linking translates symbolic references
 *          into concrete ones at run time, loading classes as necessary.  The
 *          same Caller class file links against a Lib whose class file is
 *          replaced by a v2 with extra fields/methods, and a symbolic
 *          reference to a missing class does not prevent loading Caller or
 *          executing other branches; it fails only when that branch executes.
 * @compile Lib.java Missing.java Caller.java
 * @run main LateBindingTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class LateBindingTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void utf(DataOutputStream d, String s) throws Exception {
        byte[] b = s.getBytes("UTF-8"); u1(d, 1); u2(d, b.length); d.write(b);
    }

    // Builds a class Lib with static int f() returning ret.  The v2 class adds
    // a public int field "extra" and a public static int g() returning 3.
    static byte[] buildLib(String name, int ret, boolean v2) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 19);
        utf(d, name);                         // #1
        u1(d, 7); u2(d, 1);                   // #2 Class
        utf(d, "java/lang/Object");           // #3
        u1(d, 7); u2(d, 3);                   // #4 Class
        utf(d, "<init>");                     // #5
        utf(d, "()V");                        // #6
        u1(d, 12); u2(d, 5); u2(d, 6);        // #7 NameAndType
        u1(d, 10); u2(d, 4); u2(d, 7);        // #8 Methodref Object.<init>
        utf(d, "Code");                       // #9
        utf(d, "f");                          // #10
        utf(d, "()I");                        // #11
        utf(d, "extra");                      // #12
        utf(d, "I");                          // #13
        u1(d, 12); u2(d, 12); u2(d, 13);      // #14 NameAndType extra:I
        u1(d, 9); u2(d, 2); u2(d, 14);        // #15 Fieldref Lib.extra
        utf(d, "g");                          // #16
        u1(d, 12); u2(d, 16); u2(d, 11);      // #17 NameAndType g:()I
        u1(d, 10); u2(d, 2); u2(d, 17);       // #18 Methodref Lib.g
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, v2 ? 1 : 0);
        if (v2) { u2(d, 0x0001); u2(d, 12); u2(d, 13); u2(d, 0); }
        u2(d, v2 ? 3 : 2);
        // <init>()V
        u2(d, 0x0001); u2(d, 5); u2(d, 6); u2(d, 1);
        u2(d, 9); u2(d, 0); u2(d, 17);
        u2(d, 1); u2(d, 1); u2(d, 0); u2(d, 5);
        u1(d, 0x2a); u1(d, 0xb7); u2(d, 8); u1(d, 0xb1);
        u2(d, 0); u2(d, 0);
        // static f()I
        u2(d, 0x0009); u2(d, 10); u2(d, 11); u2(d, 1);
        u2(d, 9); u2(d, 0); u2(d, 14);
        u2(d, 1); u2(d, 0); u2(d, 0); u2(d, 2);
        u1(d, 0x03 + ret); u1(d, 0xac);
        u2(d, 0); u2(d, 0);
        if (v2) {
            // static g()I returns 3
            u2(d, 0x0009); u2(d, 16); u2(d, 11); u2(d, 1);
            u2(d, 9); u2(d, 0); u2(d, 14);
            u2(d, 1); u2(d, 0); u2(d, 0); u2(d, 2);
            u1(d, 0x06); u1(d, 0xac);
            u2(d, 0); u2(d, 0);
        }
        u2(d, 0);
        return o.toByteArray();
    }

    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    static class GenLoader extends ClassLoader {
        GenLoader() { super(null); }
        Class<?> define(String name, byte[] b) {
            return defineClass(name, b, 0, b.length);
        }
    }

    public static void main(String[] args) throws Exception {
        InputStream in = LateBindingTest.class.getResourceAsStream("Caller.class");
        check(in != null, "Caller.class resource exists");
        byte[] callerBytes = readAll(in);

        // v1: Caller links to Lib.f() returning 1.
        GenLoader l1 = new GenLoader();
        l1.define("Lib", buildLib("Lib", 1, false));
        Class<?> caller1 = l1.define("Caller", callerBytes);
        check(((Integer) caller1.getMethod("call").invoke(null)) == 1,
                "Caller.call() resolves Lib.f() to v1 (returns 1)");

        // v2: same Caller class file, Lib replaced by a class with an extra
        // field and method; the symbolic reference still links correctly.
        GenLoader l2 = new GenLoader();
        l2.define("Lib", buildLib("Lib", 2, true));
        Class<?> caller2 = l2.define("Caller", callerBytes);
        check(caller1 != caller2, "each loader defines its own Caller class");
        check(((Integer) caller2.getMethod("call").invoke(null)) == 2,
                "same Caller links to replaced Lib v2 (returns 2)");
        Class<?> lib2 = l2.loadClass("Lib");
        Field extra = lib2.getDeclaredField("extra");
        check(extra.getType() == int.class, "Lib v2 has extra int field");
        Method g = lib2.getDeclaredMethod("g");
        check(((Integer) g.invoke(null)) == 3, "Lib v2.g() returns 3");

        // Missing is not defined in the loader (parent is null); loading
        // Caller and running the other branch must still succeed.
        check(((Integer) caller2.getMethod("branch", boolean.class)
                .invoke(null, false)) == 0,
                "branch not referencing Missing executes normally");
        boolean ncdfe = false;
        try {
            caller2.getMethod("branch", boolean.class).invoke(null, true);
            throw new AssertionError("executing branch with Missing did not fail");
        } catch (InvocationTargetException e) {
            ncdfe = e.getCause() instanceof NoClassDefFoundError;
        }
        check(ncdfe, "executing the branch referencing Missing throws NoClassDefFoundError at run time");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
