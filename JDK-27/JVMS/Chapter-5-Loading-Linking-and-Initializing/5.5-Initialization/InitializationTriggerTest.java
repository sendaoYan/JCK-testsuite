/*
 * @test
 * @summary JVMS 5.5: getstatic initializes the class that declares the
 *          resolved field (reading Child.f declared in Parent initializes
 *          Parent, not Child); a <clinit> that throws an Error propagates
 *          that Error directly; a <clinit> throwing an exception yields
 *          ExceptionInInitializerError on first use and NoClassDefFoundError
 *          afterwards; a failed superclass <clinit> makes child
 *          initialization fail with NoClassDefFoundError; static final fields
 *          with ConstantValue are assigned during preparation so <clinit> sees
 *          the constant value via getstatic.
 * @compile InitializationTrigger.jasm
 * @run main InitializationTriggerTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class InitializationTriggerTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // Class ConstField with public static final int X = 42 (ConstantValue) and
    // public static int Y; <clinit> does getstatic X; putstatic Y; return;
    static byte[] constFieldClass() throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 71);
        u2(d, 19);
        utf8(d, "ConstField");            // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "X");                     // #5
        utf8(d, "I");                     // #6
        utf8(d, "ConstantValue");         // #7
        u1(d, 3); u4(d, 42);              // #8 Integer 42
        utf8(d, "<clinit>");              // #9
        utf8(d, "()V");                   // #10
        utf8(d, "Code");                  // #11
        utf8(d, "Y");                     // #12
        utf8(d, "getY");                  // #13
        utf8(d, "()I");                   // #14
        u1(d, 12); u2(d, 5); u2(d, 6);    // #15 NameAndType X:I
        u1(d, 9); u2(d, 2); u2(d, 15);    // #16 Fieldref ConstField.X
        u1(d, 12); u2(d, 12); u2(d, 6);   // #17 NameAndType Y:I
        u1(d, 9); u2(d, 2); u2(d, 17);    // #18 Fieldref ConstField.Y
        u2(d, 0x0021); u2(d, 2); u2(d, 4);
        u2(d, 0);
        // fields
        u2(d, 2);
        u2(d, 0x0019); u2(d, 5); u2(d, 6); u2(d, 1); u2(d, 7); u4(d, 2); u2(d, 8);
        u2(d, 0x0009); u2(d, 12); u2(d, 6); u2(d, 0);
        // methods
        u2(d, 2);
        u2(d, 0x0008); u2(d, 9); u2(d, 10); u2(d, 1);
        u2(d, 11); u4(d, 19); u2(d, 1); u2(d, 0); u4(d, 7);
        d.write(new byte[]{(byte) 0xB2, 0, 16, (byte) 0xB3, 0, 18, (byte) 0xB1});
        u2(d, 0); u2(d, 0);
        u2(d, 0x0009); u2(d, 13); u2(d, 14); u2(d, 1);
        u2(d, 11); u4(d, 16); u2(d, 1); u2(d, 0); u4(d, 4);
        d.write(new byte[]{(byte) 0xB2, 0, 18, (byte) 0xAC});
        u2(d, 0); u2(d, 0);
        u2(d, 0);
        return o.toByteArray();
    }

    static Object invoke(Class<?> c, String m) throws Exception {
        try {
            return c.getMethod(m).invoke(null);
        } catch (InvocationTargetException ite) {
            throw new AssertionError(m + " threw " + ite.getCause(), ite.getCause());
        }
    }

    public static void main(String[] args) throws Exception {
        // 1. getstatic Child.f initializes Parent (declaring class), not Child.
        Class<?> reader = Class.forName("Reader");
        check(invoke(reader, "get").equals(5), "Reader.get reads Child.f == 5");
        check(invoke(reader, "flagsParent").equals(1), "Parent initialized by field resolution");
        check(invoke(reader, "flagsChild").equals(0), "Child not initialized by getstatic Child.f");
        check(invoke(reader, "initChild").equals(1), "getstatic Child.cInit initializes Child");
        check(invoke(reader, "flagsChild").equals(1), "Child initialized on active use");

        // 2. <clinit> throwing an Error propagates that Error unwrapped.
        try {
            Class.forName("ThrowError");
            check(false, "ThrowError initialization did not throw");
        } catch (AssertionError e) {
            check("boom".equals(e.getMessage()), "AssertionError from <clinit> propagates directly, got " + e);
        } catch (Throwable t) {
            throw new AssertionError("expected AssertionError, got " + t, t);
        }

        // 3. <clinit> throwing an exception: first use ExceptionInInitializerError,
        //    subsequent use NoClassDefFoundError.
        try {
            Class.forName("C2");
            check(false, "C2 initialization did not throw");
        } catch (ExceptionInInitializerError e) {
            check(e.getCause() instanceof RuntimeException
                            && "pboom".equals(e.getCause().getMessage()),
                    "ExceptionInInitializerError wraps RuntimeException, got " + e.getCause());
        }
        try {
            Class.forName("C2");
            check(false, "second C2 initialization did not throw");
        } catch (NoClassDefFoundError e) {
            check(true, "erroneous class -> NoClassDefFoundError on reuse");
        }

        // 4. Parent <clinit> fails first; accessing a child static member then
        //    fails with NoClassDefFoundError.
        try {
            Class.forName("P3");
            check(false, "P3 initialization did not throw");
        } catch (ExceptionInInitializerError e) {
            check(true, "P3 first use -> ExceptionInInitializerError");
        }
        try {
            Class.forName("C3");
            check(false, "C3 initialization did not throw");
        } catch (NoClassDefFoundError e) {
            check(e.getMessage() != null && e.getMessage().contains("P3"),
                    "child after failed superclass init -> NoClassDefFoundError, got " + e);
        }

        // 5. ConstantValue assigned during preparation before <clinit>.
        Path dir = Files.createTempDirectory("constf");
        try {
            Files.write(dir.resolve("ConstField.class"), constFieldClass());
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class<?> cf = Class.forName("ConstField", true, cl);
                Object y = invoke(cf, "getY");
                check(y.equals(42), "getstatic in <clinit> reads ConstantValue 42, got " + y);
            }
        } finally { deleteRecursively(dir); }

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
