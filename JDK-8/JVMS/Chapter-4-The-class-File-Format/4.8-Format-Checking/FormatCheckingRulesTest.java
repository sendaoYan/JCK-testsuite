/*
 * @test
 * @summary JVMS 4.8 format checking: a class file must not have extra bytes
 *          after its structure; recognized attributes must have their
 *          specified lengths (ConstantValue 2, SourceFile 2, Signature 2,
 *          EnclosingMethod 4, Synthetic 0, Deprecated 0); and an
 *          attribute_name_index must denote a CONSTANT_Utf8 entry.
 * @run main FormatCheckingRulesTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class FormatCheckingRulesTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // Minimal class X with the given extra CP Utf8 entries after #4.
    // Returns {classBytesPrefixWithoutAttrs, cpIndexByName...}? Simpler: each
    // builder writes its own CP explicitly below.
    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("fc");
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

    static byte[] validClass() throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 5);
        utf8(d, "X"); u1(d, 7); u2(d, 1);
        utf8(d, "java/lang/Object"); u1(d, 7); u2(d, 3);
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    // Class X with one class-level attribute named attrName, of declared
    // length attrLen, followed by payload bytes (may be shorter/longer than
    // attrLen); attrNameIdx points to a Utf8 entry.
    static byte[] classWithAttr(String attrName, int attrLen, byte[] payload) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 9);
        utf8(d, "X");                 // #1
        u1(d, 7); u2(d, 1);           // #2
        utf8(d, "java/lang/Object");  // #3
        u1(d, 7); u2(d, 3);           // #4
        utf8(d, "X.java");            // #5
        utf8(d, "E");                 // #6
        u1(d, 7); u2(d, 6);           // #7 Class E
        utf8(d, attrName);            // #8
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0);
        u2(d, 1);
        u2(d, 8); u4(d, attrLen); d.write(payload);
        return o.toByteArray();
    }

    static byte[] constantValueLen3() throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 8);
        utf8(d, "X");                 // #1
        u1(d, 7); u2(d, 1);           // #2
        utf8(d, "java/lang/Object");  // #3
        u1(d, 7); u2(d, 3);           // #4
        utf8(d, "f");                 // #5
        utf8(d, "I");                 // #6
        utf8(d, "ConstantValue");     // #7
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 1);
        u2(d, 0x0019); u2(d, 5); u2(d, 6); u2(d, 1);
        u2(d, 7); u4(d, 3); d.write(new byte[]{0, 0, 0});
        u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    static byte[] attrNameInteger() throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 6);
        utf8(d, "X");                 // #1
        u1(d, 7); u2(d, 1);           // #2
        utf8(d, "java/lang/Object");  // #3
        u1(d, 7); u2(d, 3);           // #4
        u1(d, 3); d.writeInt(1);      // #5 Integer
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0);
        u2(d, 1);
        u2(d, 5); u4(d, 0);           // attribute_name_index -> CONSTANT_Integer
        return o.toByteArray();
    }

    static byte[] codeAttrNameInteger() throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 9);
        utf8(d, "X");                 // #1
        u1(d, 7); u2(d, 1);           // #2
        utf8(d, "java/lang/Object");  // #3
        u1(d, 7); u2(d, 3);           // #4
        utf8(d, "m");                 // #5
        utf8(d, "()V");               // #6
        utf8(d, "Code");              // #7
        u1(d, 3); d.writeInt(1);      // #8 Integer
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0);
        u2(d, 1);
        u2(d, 0x0009); u2(d, 5); u2(d, 6); u2(d, 1);
        u2(d, 7); u4(d, 13 + 6);
        u2(d, 0); u2(d, 0); u4(d, 1); u1(d, 0xB1);
        u2(d, 0);                     // exception_table_length
        u2(d, 1);                     // one Code sub-attribute
        u2(d, 8); u4(d, 0);           // sub-attribute name -> CONSTANT_Integer
        u2(d, 0);
        return o.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        // Extra bytes at the end of a class file.
        byte[] valid = validClass();
        byte[] extra = new byte[valid.length + 1];
        System.arraycopy(valid, 0, extra, 0, valid.length);
        extra[valid.length] = 0x42;
        expectCfe(extra, "Extra bytes at the end of class file",
                "one extra byte after a valid class file");
        check(loadError("X", valid) == null, "valid class loads");

        // Recognized attributes with wrong lengths.
        expectCfe(constantValueLen3(),
                "Invalid ConstantValue field attribute length 3",
                "ConstantValue attribute_length 3");
        expectCfe(classWithAttr("SourceFile", 3, new byte[]{0, 5, 0}),
                "Wrong SourceFile attribute length", "SourceFile attribute_length 3");
        expectCfe(classWithAttr("Signature", 3, new byte[]{0, 5, 0}),
                "Wrong Signature attribute length 3", "Signature attribute_length 3");
        expectCfe(classWithAttr("EnclosingMethod", 3, new byte[]{0, 7, 0}),
                "Truncated class file", "EnclosingMethod attribute_length 3");
        expectCfe(classWithAttr("Synthetic", 1, new byte[]{0}),
                "Invalid Synthetic classfile attribute length 1",
                "Synthetic attribute_length 1");
        expectCfe(classWithAttr("Deprecated", 1, new byte[]{0}),
                "Invalid Deprecated classfile attribute length 1",
                "Deprecated attribute_length 1");

        // attribute_name_index must denote CONSTANT_Utf8.
        expectCfe(attrNameInteger(), "Attribute name has bad constant pool index 5",
                "class attribute_name_index -> CONSTANT_Integer");
        expectCfe(codeAttrNameInteger(), "Invalid code attribute name index 8",
                "Code sub-attribute name_index -> CONSTANT_Integer");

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
