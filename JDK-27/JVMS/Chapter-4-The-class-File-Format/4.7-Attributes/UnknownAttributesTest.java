/*
 * @test
 * @summary JVMS 4.7.1: a JVM must silently ignore attributes it does not
 *          recognize in ClassFile, field_info, method_info and Code attribute
 *          tables, and must not reject a class file because of their presence;
 *          a field attribute named "Code" is also unrecognized and ignored.
 *          An attribute whose attribute_name_index does not denote a
 *          CONSTANT_Utf8_info is rejected with ClassFormatError.
 * @run main UnknownAttributesTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class UnknownAttributesTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // CP: #1 Utf8 cls, #2 Class cls, #3 Utf8 Object, #4 Class Object,
    // #5 Utf8 m, #6 Utf8 ()I, #7 Utf8 Code, #8 Utf8 com/example/Foo,
    // #9 Utf8 f, #10 Utf8 I.
    static byte[] build(String cls, String where) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 11);
        utf8(d, cls);                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "m");                     // #5
        utf8(d, "()I");                   // #6
        utf8(d, "Code");                  // #7
        utf8(d, "com/example/Foo");       // #8
        utf8(d, "f");                     // #9
        utf8(d, "I");                     // #10
        byte[] unknownPayload = { 0x01, 0x02, 0x03, 0x04 };
        byte[] code = { 0x10, 7, (byte) 0xAC }; // bipush 7; ireturn

        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 1);
        u2(d, 0x0009); u2(d, 9); u2(d, 10);
        if (where.equals("field")) {
            u2(d, 1);
            u2(d, 8); u4(d, unknownPayload.length); d.write(unknownPayload);
        } else if (where.equals("fieldCode")) {
            u2(d, 1);
            u2(d, 7); u4(d, 2); u2(d, 0); // unrecognized "Code" attribute on a field
        } else {
            u2(d, 0);
        }
        u2(d, 1);
        u2(d, 0x0009); u2(d, 5); u2(d, 6); u2(d, where.equals("method") ? 2 : 1);
        u2(d, 7);
        int codeLen = 2 + 2 + 4 + code.length + 2 + 2 + (where.equals("code") ? 6 + unknownPayload.length : 0);
        u4(d, codeLen);
        u2(d, 1); u2(d, 0); u4(d, code.length); d.write(code);
        u2(d, 0);
        if (where.equals("code")) {
            u2(d, 1);
            u2(d, 8); u4(d, unknownPayload.length); d.write(unknownPayload);
        } else {
            u2(d, 0);
        }
        if (where.equals("method")) {
            u2(d, 8); u4(d, unknownPayload.length); d.write(unknownPayload);
        }
        if (where.equals("class")) {
            u2(d, 1);
            u2(d, 8); u4(d, unknownPayload.length); d.write(unknownPayload);
        } else {
            u2(d, 0);
        }
        return o.toByteArray();
    }

    static Class<?> load(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("unk");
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

    static void checkExecutes(String cls, String where) throws Exception {
        Class<?> c = load(cls, build(cls, where));
        Method m = c.getMethod("m");
        Object r = m.invoke(null);
        check(Integer.valueOf(7).equals(r),
                "unknown attribute in " + where + " ignored and m() returns 7, got " + r);
    }

    public static void main(String[] args) throws Exception {
        checkExecutes("UClass", "class");
        checkExecutes("UField", "field");
        checkExecutes("UMethod", "method");
        checkExecutes("UCode", "code");
        // A field attribute named Code is not a predefined location for Code.
        checkExecutes("UFieldCode", "fieldCode");

        // attribute_name_index must denote CONSTANT_Utf8 (JVMS 4.7).
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 5);
        utf8(d, "BadAttr"); u1(d, 7); u2(d, 1);
        utf8(d, "java/lang/Object"); u1(d, 7); u2(d, 3);
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0);
        u2(d, 1); u2(d, 4); u4(d, 0); // attribute_name_index = #4 (CONSTANT_Class)
        Throwable t = loadError("BadAttr", o.toByteArray());
        check(t instanceof ClassFormatError, "attribute name -> Class entry rejected, got " + t);
        check(t != null && t.getMessage() != null
                && t.getMessage().contains("Attribute name has bad constant pool index"),
                "message names bad constant pool index, got: " + (t == null ? null : t.getMessage()));

        // attribute_name_index = 0.
        o = new ByteArrayOutputStream();
        d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 5);
        utf8(d, "BadAttrZero"); u1(d, 7); u2(d, 1);
        utf8(d, "java/lang/Object"); u1(d, 7); u2(d, 3);
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0);
        u2(d, 1); u2(d, 0); u4(d, 0);
        Throwable t2 = loadError("BadAttrZero", o.toByteArray());
        check(t2 instanceof ClassFormatError, "attribute name 0 rejected, got " + t2);
        check(t2 != null && t2.getMessage() != null
                && t2.getMessage().contains("Attribute name has bad constant pool index 0"),
                "message for index 0, got: " + (t2 == null ? null : t2.getMessage()));

        // Bad attribute name inside a Code attribute's attributes table.
        o = new ByteArrayOutputStream();
        d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 8);
        utf8(d, "BadCodeAttr"); u1(d, 7); u2(d, 1);
        utf8(d, "java/lang/Object"); u1(d, 7); u2(d, 3);
        utf8(d, "m"); utf8(d, "()V"); utf8(d, "Code");
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 1);
        u2(d, 0x0009); u2(d, 5); u2(d, 6); u2(d, 1);
        u2(d, 7); u4(d, 13 + 6); u2(d, 0); u2(d, 0); u4(d, 1); u1(d, 0xB1);
        u2(d, 0);
        u2(d, 1); u2(d, 4); u4(d, 0); // Code sub-attribute name -> CONSTANT_Class
        u2(d, 0);
        Throwable t3 = loadError("BadCodeAttr", o.toByteArray());
        check(t3 instanceof ClassFormatError, "Code sub-attribute name -> Class rejected, got " + t3);
        check(t3 != null && t3.getMessage() != null
                && t3.getMessage().contains("Invalid code attribute name index"),
                "message names invalid code attribute name index, got: "
                + (t3 == null ? null : t3.getMessage()));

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
