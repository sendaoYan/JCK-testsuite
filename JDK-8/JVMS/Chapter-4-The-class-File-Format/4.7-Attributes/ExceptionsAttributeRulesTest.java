/*
 * @test
 * @summary JVMS 4.7.5: the Exceptions attribute lists the declared checked
 *          exceptions in order; there may be at most one Exceptions attribute
 *          per method; every entry must be a CONSTANT_Class (JVMS 4.7.5 does
 *          not require the named class to be a Throwable, so such a class
 *          still loads); getExceptionTypes() reflects the declared order.
 * @run main ExceptionsAttributeRulesTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class ExceptionsAttributeRulesTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    public static void throwsMethod() throws IOException, ClassNotFoundException { }

    // CP: #1 Utf8 cls, #2 Class cls, #3 Utf8 Object, #4 Class Object,
    // #5 Utf8 m, #6 Utf8 ()V, #7 Utf8 Code, #8 Utf8 Exceptions,
    // #9 Utf8 java/lang/Throwable, #10 Class Throwable,
    // #11 Utf8 java/io/IOException, #12 Class IOException.
    static byte[] build(String cls, byte[][] exceptionsAttrs) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 13);
        utf8(d, cls);                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "m");                     // #5
        utf8(d, "()V");                   // #6
        utf8(d, "Code");                  // #7
        utf8(d, "Exceptions");            // #8
        utf8(d, "java/lang/Throwable");   // #9
        u1(d, 7); u2(d, 9);               // #10
        utf8(d, "java/io/IOException");   // #11
        u1(d, 7); u2(d, 11);              // #12
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0);
        u2(d, 1);
        u2(d, 0x0009); u2(d, 5); u2(d, 6); u2(d, 1 + exceptionsAttrs.length);
        u2(d, 7); u4(d, 13); u2(d, 0); u2(d, 0); u4(d, 1); u1(d, 0xB1);
        u2(d, 0); u2(d, 0);
        for (byte[] payload : exceptionsAttrs) {
            u2(d, 8); u4(d, payload.length); d.write(payload);
        }
        u2(d, 0);
        return o.toByteArray();
    }

    static byte[] payload(int... v) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        for (int x : v) u2(d, x);
        return o.toByteArray();
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("exc");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName(name, true, cl);
            }
            return null;
        } catch (Throwable t) {
            return t;
        } finally {
            deleteRecursively(dir);
        }
    }

    static void expectCfe(byte[] bytes, String msgPart, String what) throws Exception {
        Throwable t = loadError("X", bytes);
        check(t instanceof ClassFormatError, what + " -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    public static void main(String[] args) throws Exception {
        // Compiled throws clause order is returned by getExceptionTypes().
        Method m = ExceptionsAttributeRulesTest.class.getDeclaredMethod("throwsMethod");
        Class<?>[] ex = m.getExceptionTypes();
        check(ex.length == 2 && ex[0] == IOException.class
                && ex[1] == ClassNotFoundException.class,
                "getExceptionTypes preserves declared order, got "
                + java.util.Arrays.toString(ex));

        // At most one Exceptions attribute per method.
        expectCfe(build("X", new byte[][]{ payload(1, 10), payload(1, 10) }),
                "Multiple Exceptions attributes", "two Exceptions attributes");

        // number_of_exceptions must agree with the attribute length.
        expectCfe(build("X", new byte[][]{ payload(2, 10) }),
                "Exception name has bad type", "number_of_exceptions=2 with one entry");
        expectCfe(build("X", new byte[][]{ payload(1, 10, 0) }),
                "Exceptions attribute has wrong length", "trailing extra entry");

        // Every entry must be CONSTANT_Class.
        expectCfe(build("X", new byte[][]{ payload(1, 5) }),
                "Exception name has bad type", "entry -> CONSTANT_Utf8");

        // Positive: entries in order, including a class that is not a
        // Throwable (JVMS 4.7.5 only requires CONSTANT_Class).
        check(loadError("X", build("X", new byte[][]{ payload(0) })) == null,
                "empty Exceptions attribute loads");
        check(loadError("X", build("X", new byte[][]{ payload(2, 10, 12) })) == null,
                "Exceptions with Throwable and IOException loads");
        check(loadError("X", build("X", new byte[][]{ payload(1, 2) })) == null,
                "Exceptions entry naming non-Throwable class X loads");

        System.out.println("PASS (" + passed + " assertions)");
    }

    static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (java.util.stream.Stream<Path> s = Files.walk(p)) {
            s.sorted(java.util.Comparator.reverseOrder())
             .forEach(x -> { try { Files.deleteIfExists(x); } catch (Exception ignore) { } });
        } catch (Exception ignore) { }
    }
}
