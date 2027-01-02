/*
 * @test
 * @summary JVMS 5.3.5: deriving a class fails with IncompatibleClassChangeError
 *          when the direct superclass is an interface or final class, when a
 *          direct superinterface is a class, or when an instance method
 *          overrides a final superclass method; derivation fails with
 *          NoClassDefFoundError when the representation names a different
 *          class or has ACC_MODULE set.
 * @compile DerivationChecks.jasm
 * @run main DerivationChecksTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.InputStream;

public class DerivationChecksTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static class DefLoader extends ClassLoader {
        DefLoader() { super(ClassLoader.getPlatformClassLoader()); }
        Class<?> def(String name, byte[] b) {
            return defineClass(name, b, 0, b.length);
        }
    }

    static Throwable defError(String name, byte[] b) {
        try {
            new DefLoader().def(name, b);
            return null;
        } catch (Throwable t) { return t; }
    }

    static byte[] moduleClass() throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 71);
        u2(d, 5);
        utf8(d, "X");                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        u2(d, 0x8000); u2(d, 2); u2(d, 0); u2(d, 0); u2(d, 0); u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        check(Class.forName("YTarget") != null, "positive control YTarget loads");

        for (String cls : new String[]{"BadExtendsIface", "BadExtendsFinal",
                "BadSuperIfaceClass", "BadOverride"}) {
            try {
                Class.forName(cls);
                check(false, cls + " was not rejected");
            } catch (IncompatibleClassChangeError e) {
                check(true, cls + " -> IncompatibleClassChangeError");
            }
        }

        // defineClass with a name that does not match this_class.
        byte[] targetBytes;
        try (InputStream in = DerivationChecksTest.class.getResourceAsStream("/YTarget.class")) {
            targetBytes = in.readAllBytes();
        }
        Throwable t1 = defError("WrongName", targetBytes);
        check(t1 instanceof NoClassDefFoundError,
                "this_class name mismatch -> NoClassDefFoundError, got " + t1);

        // ACC_MODULE set on a class being derived as a class.
        Throwable t2 = defError("X", moduleClass());
        check(t2 instanceof NoClassDefFoundError,
                "ACC_MODULE -> NoClassDefFoundError, got " + t2);
        check(t2 != null && t2.getMessage() != null && t2.getMessage().contains("ACC_MODULE"),
                "ACC_MODULE message, got: " + (t2 == null ? null : t2.getMessage()));

        System.out.println("PASS (" + passed + " assertions)");
    }
}
