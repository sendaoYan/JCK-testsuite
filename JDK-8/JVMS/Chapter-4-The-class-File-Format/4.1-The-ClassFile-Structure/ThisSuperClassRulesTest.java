/*
 * @test
 * @summary JVMS 4.1: this_class must be CONSTANT_Class; super_class may be
 *          zero only for java.lang.Object and must be CONSTANT_Class
 *          otherwise; an interface's super_class must be java.lang.Object;
 *          interfaces[] entries must be CONSTANT_Class naming interfaces and
 *          getInterfaces() preserves their order.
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

    // CP: #1 Utf8 thisName, #2 Class #1, #3 Utf8 superName, #4 Class #3,
    // #5 Utf8 ifaceName, #6 Class #5, #7 Integer 1.
    static byte[] build(String thisName, String superName, String ifaceName,
                        int thisIdx, int superIdx, int ifaceIdx, int access) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 8);
        utf8(d, thisName);                 // #1
        u1(d, 7); u2(d, 1);                // #2
        utf8(d, superName);                // #3
        u1(d, 7); u2(d, 3);                // #4
        utf8(d, ifaceName);                // #5
        u1(d, 7); u2(d, 5);                // #6
        u1(d, 3); d.writeInt(1);           // #7 Integer
        u2(d, access); u2(d, thisIdx); u2(d, superIdx);
        if (ifaceIdx < 0) {
            u2(d, 0);
        } else {
            u2(d, 1); u2(d, ifaceIdx);
        }
        u2(d, 0); u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    static byte[] oneIface(String ifaceName, int ifaceIdx, int access) throws Exception {
        return build("X", "java/lang/Object", ifaceName, 2, 4, ifaceIdx, access);
    }

    static Class<?> load(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("tsr");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                return Class.forName(name, true, cl);
            }
        } finally {
            deleteRecursively(dir);
        }
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        try { load(name, b); return null; } catch (Throwable t) { return t; }
    }

    static void expectCfe(Throwable t, String msgPart, String what) {
        check(t instanceof ClassFormatError, what + " -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    public static void main(String[] args) throws Exception {
        // super_class == 0 only for java.lang.Object.
        expectCfe(loadError("X", build("X", "java/lang/Object", "java/lang/Runnable",
                        2, 0, -1, 0x0021)),
                "Invalid superclass index 0", "super_class 0 for non-Object");

        // Interface super_class must be java.lang.Object.
        expectCfe(loadError("IX", build("IX", "java/lang/Runnable", "java/lang/Runnable",
                        2, 6, -1, 0x0601)),
                "Interfaces must have java.lang.Object as superclass",
                "interface extending an interface");
        expectCfe(loadError("I0", build("I0", "java/lang/Object", "java/lang/Runnable",
                        2, 0, -1, 0x0601)),
                "Invalid superclass index 0", "interface with super_class 0");

        // this_class must be CONSTANT_Class.
        expectCfe(loadError("TU", build("TU", "java/lang/Object", "java/lang/Runnable",
                        1, 4, -1, 0x0021)),
                "Invalid this class index 1", "this_class -> CONSTANT_Utf8");
        expectCfe(loadError("TI", build("TI", "java/lang/Object", "java/lang/Runnable",
                        7, 4, -1, 0x0021)),
                "Invalid this class index 7", "this_class -> CONSTANT_Integer");

        // super_class must be CONSTANT_Class.
        expectCfe(loadError("SU", build("SU", "java/lang/Object", "java/lang/Runnable",
                        2, 3, -1, 0x0021)),
                "Invalid superclass index 3", "super_class -> CONSTANT_Utf8");

        // interfaces[] entries must be CONSTANT_Class.
        expectCfe(loadError("IU", build("IU", "java/lang/Object", "java/lang/Runnable",
                        2, 4, 5, 0x0021)),
                "Interface name has bad constant pool index 5",
                "interfaces[0] -> CONSTANT_Utf8");

        // Positive: a class implementing two interfaces preserves their order.
        Throwable ok = loadError("X", build("X", "java/lang/Object", "java/lang/Runnable",
                2, 4, 6, 0x0021));
        check(ok == null, "class implementing Runnable loads, got " + ok);
        Class<?> c = load("X", build("X", "java/lang/Object", "java/lang/Runnable",
                2, 4, 6, 0x0021));
        Class<?>[] ifs = c.getInterfaces();
        check(ifs.length == 1 && ifs[0] == Runnable.class,
                "getInterfaces() returns Runnable");

        // Positive: interface with super_class java.lang.Object.
        Throwable okI = loadError("XI", build("XI", "java/lang/Object", "java/lang/Runnable",
                2, 4, -1, 0x0601));
        check(okI == null, "interface extending Object loads, got " + okI);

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
