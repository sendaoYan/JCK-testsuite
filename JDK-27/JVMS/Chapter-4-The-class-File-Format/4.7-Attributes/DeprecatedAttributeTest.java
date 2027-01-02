/*
 * @test
 * @summary JVMS 4.7.15: the Deprecated attribute is an optional fixed-length
 *          attribute with attribute_length 0 on a class, field or method; its
 *          presence does not alter semantics.  javac emits it for declarations
 *          marked with the Deprecated annotation; a hand-built class carrying only the attribute loads
 *          and the ClassFile API sees it, while annotation reflection does not.
 * @run main DeprecatedAttributeTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.lang.classfile.Attributes;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.FieldModel;
import java.lang.classfile.MethodModel;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

@Deprecated
class DepSample {
    @Deprecated static int field;
    @Deprecated static void method() { }
}

public class DeprecatedAttributeTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // len < 0 means the Deprecated attribute is absent.
    static byte[] build(String cls, int clsLen, int fieldLen, int methodLen) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 11);
        utf8(d, cls);                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "Deprecated");            // #5
        utf8(d, "f");                     // #6
        utf8(d, "I");                     // #7
        utf8(d, "m");                     // #8
        utf8(d, "()V");                   // #9
        utf8(d, "Code");                  // #10
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 1);
        u2(d, 0x0009); u2(d, 6); u2(d, 7); u2(d, fieldLen < 0 ? 0 : 1);
        if (fieldLen >= 0) {
            u2(d, 5); u4(d, fieldLen);
            for (int i = 0; i < fieldLen; i++) u1(d, 0);
        }
        u2(d, 1);
        u2(d, 0x0009); u2(d, 8); u2(d, 9); u2(d, methodLen < 0 ? 1 : 2);
        u2(d, 10); u4(d, 13); u2(d, 0); u2(d, 0); u4(d, 1); u1(d, 0xB1);
        u2(d, 0); u2(d, 0);
        if (methodLen >= 0) {
            u2(d, 5); u4(d, methodLen);
            for (int i = 0; i < methodLen; i++) u1(d, 0);
        }
        u2(d, clsLen < 0 ? 0 : 1);
        if (clsLen >= 0) {
            u2(d, 5); u4(d, clsLen);
            for (int i = 0; i < clsLen; i++) u1(d, 0);
        }
        return o.toByteArray();
    }

    static Class<?> load(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("dep");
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

    static void expectCfe(byte[] bytes, String msgPart, String what) throws Exception {
        Throwable t = loadError("X", bytes);
        check(t instanceof ClassFormatError, what + " -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    public static void main(String[] args) throws Exception {
        // javac emits a Deprecated attribute for @Deprecated class/field/method.
        ClassModel cm = ClassFile.of().parse(
                DeprecatedAttributeTest.class.getResourceAsStream("DepSample.class").readAllBytes());
        check(cm.findAttribute(Attributes.deprecated()).isPresent(),
                "DepSample class has Deprecated attribute");
        FieldModel fm = cm.fields().stream()
                .filter(f -> f.fieldName().equalsString("field")).findFirst().orElseThrow();
        check(fm.findAttribute(Attributes.deprecated()).isPresent(),
                "DepSample.field has Deprecated attribute");
        MethodModel mm = cm.methods().stream()
                .filter(m -> m.methodName().equalsString("method")).findFirst().orElseThrow();
        check(mm.findAttribute(Attributes.deprecated()).isPresent(),
                "DepSample.method has Deprecated attribute");

        // Hand-built class carrying only the Deprecated attribute (no annotation):
        // the attribute is visible through the ClassFile API but does not change
        // reflection annotation results or class semantics.
        byte[] bytes = build("DepOK", 0, 0, 0);
        Class<?> c = load("DepOK", bytes);
        ClassModel parsed = ClassFile.of().parse(bytes);
        check(parsed.findAttribute(Attributes.deprecated()).isPresent(),
                "hand-built class has Deprecated attribute");
        check(parsed.fields().get(0).findAttribute(Attributes.deprecated()).isPresent(),
                "hand-built field has Deprecated attribute");
        check(parsed.methods().get(0).findAttribute(Attributes.deprecated()).isPresent(),
                "hand-built method has Deprecated attribute");
        check(!c.isAnnotationPresent(Deprecated.class),
                "Deprecated attribute alone does not produce @Deprecated annotation");
        check(!c.getDeclaredField("f").isAnnotationPresent(Deprecated.class),
                "field Deprecated attribute alone is not an annotation");
        check(!c.getDeclaredMethod("m").isAnnotationPresent(Deprecated.class),
                "method Deprecated attribute alone is not an annotation");
        check(c.getDeclaredMethod("m").invoke(null) == null, "method still executes normally");

        // attribute_length must be zero (JVMS 4.7.15).
        expectCfe(build("X", 1, -1, -1),
                "Invalid Deprecated classfile attribute length 1",
                "Deprecated class attribute length 1");
        expectCfe(build("X", -1, 1, -1),
                "Invalid Deprecated field attribute length 1",
                "Deprecated field attribute length 1");
        expectCfe(build("X", -1, -1, 1),
                "Invalid Deprecated method attribute length 1",
                "Deprecated method attribute length 1");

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
