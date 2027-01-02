/*
 * @test
 * @summary JVMS 4.4.9: CONSTANT_MethodType descriptor_index must be a valid
 *          constant pool index to a CONSTANT_Utf8 holding a method descriptor;
 *          index 0, a field descriptor "I" and a non-Utf8 entry are rejected
 *          with ClassFormatError, while a valid method descriptor loads.
 * @run main MethodTypeConstantTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class MethodTypeConstantTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // CP: #1 Utf8 X, #2 Class X, #3 Utf8 Object, #4 Class Object,
    // #5 Utf8 "()I", #6 Integer 1, #7 Utf8 "I", #8 CONSTANT_MethodType.
    static byte[] build(int descriptorIdx) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 9);
        utf8(d, "X");                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "()I");                   // #5
        u1(d, 3); d.writeInt(1);          // #6 Integer
        utf8(d, "I");                     // #7
        u1(d, 16); u2(d, descriptorIdx);  // #8 CONSTANT_MethodType
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("mt");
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
        expectCfe(build(0), "Invalid constant pool index 0",
                "descriptor_index 0");
        expectCfe(build(7), "Method \"type\" in class X has illegal signature \"I\"",
                "descriptor_index to field descriptor I");
        expectCfe(build(6), "Invalid constant pool index 6",
                "descriptor_index to CONSTANT_Integer");

        check(loadError("X", build(5)) == null,
                "CONSTANT_MethodType with descriptor ()I loads");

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
