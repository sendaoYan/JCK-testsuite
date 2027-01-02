/*
 * @test
 * @summary JVMS 4.1: super_class may be zero only for java.lang.Object; an
 *          interface's super_class must be java.lang.Object; this_class and
 *          super_class must be CONSTANT_Class entries; no superclass may have
 *          ACC_FINAL set; interfaces[] entries must be CONSTANT_Class entries
 *          naming interfaces.
 * @run main ThisSuperClassRulesTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class ThisSuperClassRulesTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static byte[] minimal(String thisName, String superName,
                          boolean thisUtf8, boolean superUtf8,
                          int thisOverride, int superOverride,
                          String ifaceName, boolean ifaceUtf8,
                          int access, int extraCp) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        // Build CP with DataOutputStream directly: #1 this Utf8, #2 this Class,
        // #3 super Utf8, #4 super Class, #5 iface Utf8, #6 iface Class, #7 Integer.
        u2(d, 8);
        utf8(d, thisName);                       // #1
        u1(d, 7); u2(d, 1);                      // #2
        utf8(d, superName);                      // #3
        u1(d, 7); u2(d, 3);                      // #4
        utf8(d, ifaceName == null ? "java/lang/Runnable" : ifaceName); // #5
        u1(d, 7); u2(d, 5);                      // #6
        u1(d, 3); d.writeInt(1);                 // #7 Integer
        int thisIdx = thisOverride >= 0 ? thisOverride : (thisUtf8 ? 1 : 2);
        int superIdx = superOverride >= 0 ? superOverride : (superUtf8 ? 3 : 4);
        int ifaceIdx = ifaceUtf8 ? 5 : 6;
        u2(d, access); u2(d, thisIdx); u2(d, superIdx);
        if (ifaceName == null) {
            u2(d, 0);
        } else {
            u2(d, 1); u2(d, ifaceIdx);
        }
        u2(d, 0); u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    static Class<?> load(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("tsr");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                return Class.forName(name, true, cl);
            }
        } finally { deleteRecursively(dir); }
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        try { load(name, b); return null; } catch (Throwable t) { return t; }
    }

    static void expect(Throwable t, Class<?> type, String msgPart, String what) {
        check(type.isInstance(t), what + " -> " + type.getSimpleName() + ", got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    public static void main(String[] args) throws Exception {
        // super_class == 0 only for java.lang.Object.
        expect(loadError("X", minimal("X", "java/lang/Object", false, false, -1, 0, null, false, 0x0021, 0)),
                ClassFormatError.class, "Invalid superclass index 0", "super_class 0 for non-Object");

        // Interface super_class must be java.lang.Object (and nonzero).
        expect(loadError("IX", minimal("IX", "java/lang/Runnable", false, false, -1, -1, null, false, 0x0601, 0)),
                ClassFormatError.class, "Interfaces must have java.lang.Object as superclass",
                "interface extending Runnable");
        expect(loadError("I0", minimal("I0", "java/lang/Object", false, false, -1, 0, null, false, 0x0601, 0)),
                ClassFormatError.class, "Invalid superclass index 0", "interface with super_class 0");

        // this_class must be CONSTANT_Class.
        expect(loadError("TI", minimal("TI", "java/lang/Object", false, false, 7, -1, null, false, 0x0021, 0)),
                ClassFormatError.class, "Invalid this class index", "this_class -> CONSTANT_Integer");
        expect(loadError("TU", minimal("TU", "java/lang/Object", true, false, -1, -1, null, false, 0x0021, 0)),
                ClassFormatError.class, "Invalid this class index", "this_class -> CONSTANT_Utf8");

        // super_class must be CONSTANT_Class.
        expect(loadError("SU", minimal("SU", "BadSuper", false, true, -1, -1, null, false, 0x0021, 0)),
                ClassFormatError.class, "Invalid superclass index", "super_class -> CONSTANT_Utf8");

        // interfaces[0] must be CONSTANT_Class naming an interface.
        expect(loadError("IU", minimal("IU", "java/lang/Object", false, false, -1, -1, "java/lang/Runnable", true, 0x0021, 0)),
                ClassFormatError.class, "Interface name has bad constant pool index",
                "interfaces[0] -> CONSTANT_Utf8");
        expect(loadError("IN", minimal("IN", "java/lang/Object", false, false, -1, -1, "java/lang/String", false, 0x0021, 0)),
                IncompatibleClassChangeError.class, "not an interface",
                "interfaces[0] names a class");

        // Positive controls.
        check(loadError("OK", minimal("OK", "java/lang/Object", false, false, -1, -1, "java/lang/Runnable", false, 0x0021, 0)) == null,
                "class implementing Runnable loads");
        check(loadError("OKI", minimal("OKI", "java/lang/Object", false, false, -1, -1, null, false, 0x0601, 0)) == null,
                "interface extending Object loads");

        // A class may not extend a final class (JVMS 4.1 / 5.3.5).
        Path dir = Files.createTempDirectory("tsr");
        try {
            byte[] fin = minimal("FinalSuper", "java/lang/Object", false, false, -1, -1, null, false, 0x0031, 0);
            byte[] sub = minimal("Sub", "FinalSuper", false, false, -1, -1, null, false, 0x0021, 0);
            Files.write(dir.resolve("FinalSuper.class"), fin);
            Files.write(dir.resolve("Sub.class"), sub);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class<?> fc = Class.forName("FinalSuper", true, cl);
                check((fc.getModifiers() & java.lang.reflect.Modifier.FINAL) != 0, "FinalSuper is final");
                Throwable t = null;
                try { Class.forName("Sub", true, cl); } catch (Throwable e) { t = e; }
                expect(t, IncompatibleClassChangeError.class, "cannot inherit from final class",
                        "class extending final superclass");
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
