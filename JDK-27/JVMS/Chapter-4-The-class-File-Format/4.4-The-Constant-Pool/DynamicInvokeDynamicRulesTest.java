/*
 * @test
 * @summary JVMS 4.4.10: a CONSTANT_Dynamic_info descriptor must be a field
 *          descriptor and a CONSTANT_InvokeDynamic_info descriptor must be a
 *          method descriptor; bootstrap_method_attr_index must index an entry
 *          of the BootstrapMethods attribute; a BootstrapMethods entry's
 *          bootstrap_method_ref must be a MethodHandle and its arguments must
 *          be loadable constants.  A well-formed condy returning Integer is
 *          resolved and loaded through ldc.
 * @run main DynamicInvokeDynamicRulesTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.lang.invoke.MethodHandles;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class DynamicInvokeDynamicRulesTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    public static class Boot {
        public static Object boot(MethodHandles.Lookup lookup, String name, Class<?> type) {
            return Integer.valueOf(42);
        }
    }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static byte[] buildClass(String cls, int version, boolean dynamic,
                             String name, String desc, int bsmIndex, int bsmMode) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, version);
        u2(d, 15);                        // entries #1..#14
        utf8(d, cls);                     // #1
        u1(d, 7); u2(d, 1);               // #2 Class cls
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4 Class Object
        utf8(d, name);                    // #5
        utf8(d, desc);                    // #6
        u1(d, 12); u2(d, 5); u2(d, 6);    // #7 NameAndType
        u1(d, dynamic ? 17 : 18); u2(d, bsmIndex); u2(d, 7); // #8 Dynamic/InvokeDynamic
        utf8(d, "m");                     // #9
        utf8(d, "()V");                   // #10
        u1(d, 12); u2(d, 9); u2(d, 10);   // #11 NameAndType
        u1(d, 10); u2(d, 4); u2(d, 11);   // #12 Methodref Object.m()V
        u1(d, 15); u1(d, 6); u2(d, 12);   // #13 MethodHandle REF_invokeStatic
        utf8(d, "BootstrapMethods");      // #14
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0);
        if (bsmMode == 0) {
            u2(d, 0);
        } else {
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            DataOutputStream bd = new DataOutputStream(b);
            u2(bd, 1);
            u2(bd, bsmMode == 2 ? 12 : 13);
            if (bsmMode == 3) { u2(bd, 1); u2(bd, 5); }
            else { u2(bd, 0); }
            byte[] payload = b.toByteArray();
            u2(d, 1);
            u2(d, 14); u4(d, payload.length); d.write(payload);
        }
        return o.toByteArray();
    }

    static byte[] positiveCondy() throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 55);
        u2(d, 20);
        utf8(d, "CondyOK");               // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "DynamicInvokeDynamicRulesTest$Boot"); // #5
        u1(d, 7); u2(d, 5);               // #6
        utf8(d, "boot");                  // #7
        utf8(d, "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;"); // #8
        u1(d, 12); u2(d, 7); u2(d, 8);    // #9 NameAndType
        u1(d, 10); u2(d, 6); u2(d, 9);    // #10 Methodref Boot.boot
        u1(d, 15); u1(d, 6); u2(d, 10);   // #11 MethodHandle REF_invokeStatic
        utf8(d, "c");                     // #12
        utf8(d, "I");                     // #13
        u1(d, 12); u2(d, 12); u2(d, 13);  // #14 NameAndType c:I
        u1(d, 17); u2(d, 0); u2(d, 14);   // #15 CONSTANT_Dynamic 0 -> c:I
        utf8(d, "BootstrapMethods");      // #16
        utf8(d, "m");                     // #17
        utf8(d, "()I");                   // #18
        utf8(d, "Code");                  // #19
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0);
        u2(d, 1);
        u2(d, 0x0009); u2(d, 17); u2(d, 18); u2(d, 1);
        // Code attribute: max_stack=1, max_locals=0, code_length=3
        // ldc #15; ireturn
        u2(d, 19); u4(d, 2 + 2 + 4 + 3 + 2 + 2);
        u2(d, 1); u2(d, 0); u4(d, 3);
        u1(d, 0x12); u1(d, 15); u1(d, 0xAC);
        u2(d, 0); u2(d, 0);
        // Class attributes: BootstrapMethods with 1 entry referencing #11.
        u2(d, 1);
        u2(d, 16); u4(d, 6); u2(d, 1); u2(d, 11); u2(d, 0);
        return o.toByteArray();
    }

    static Class<?> load(String name, byte[] b, ClassLoader parent) throws Exception {
        Path dir = Files.createTempDirectory("dyn");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, parent)) {
                return Class.forName(name, true, cl);
            }
        } finally { deleteRecursively(dir); }
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        try { load(name, b, null); return null; } catch (Throwable t) { return t; }
    }

    static void expectCfe(byte[] bytes, String msgPart, String what) throws Exception {
        Throwable t = loadError("X", bytes);
        check(t instanceof ClassFormatError, what + " -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    public static void main(String[] args) throws Exception {
        // Descriptor kinds (JVMS 4.4.10).
        expectCfe(buildClass("X", 55, true, "c", "()V", 0, 1),
                "CONSTANT_Dynamic \"c\" in class X has illegal signature \"()V\"",
                "CONSTANT_Dynamic with method descriptor");
        expectCfe(buildClass("X", 55, false, "m", "I", 0, 1),
                "Method \"m\" in class X has illegal signature \"I\"",
                "CONSTANT_InvokeDynamic with field descriptor");

        // BootstrapMethods presence and index bounds.
        expectCfe(buildClass("X", 55, true, "c", "I", 0, 0),
                "Missing BootstrapMethods attribute", "Dynamic without BootstrapMethods");
        expectCfe(buildClass("X", 55, false, "m", "()V", 0, 0),
                "Missing BootstrapMethods attribute", "InvokeDynamic without BootstrapMethods");
        expectCfe(buildClass("X", 55, true, "c", "I", 1, 1),
                "Short length on BootstrapMethods", "Dynamic bsm index 1 with one entry");
        expectCfe(buildClass("X", 55, false, "m", "()V", 1, 1),
                "Short length on BootstrapMethods", "InvokeDynamic bsm index 1 with one entry");

        // bootstrap_method_ref must be a MethodHandle.
        expectCfe(buildClass("X", 55, true, "c", "I", 0, 2),
                "has bad constant type", "bootstrap_method_ref is a Methodref");
        // bootstrap_arguments must be loadable constants (not a Utf8 entry).
        expectCfe(buildClass("X", 55, true, "c", "I", 0, 3),
                "has bad constant type", "bootstrap argument is a Utf8 entry");

        // Positive: a well-formed condy is resolved by ldc and yields 42.
        Class<?> c = load("CondyOK", positiveCondy(),
                DynamicInvokeDynamicRulesTest.class.getClassLoader());
        Object r = c.getMethod("m").invoke(null);
        check(Integer.valueOf(42).equals(r), "condy ldc returns 42, got " + r);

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
