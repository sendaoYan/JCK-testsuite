/*
 * @test
 * @summary JVMS 4.8: format checking rejects a class file with extra bytes at
 *          the end, predefined attributes whose attribute_length is wrong,
 *          field/method references whose names or descriptors are not valid,
 *          and a this_class name that is not a valid binary name; each case
 *          throws ClassFormatError at load time.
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

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("fmt");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName(name, true, cl);
            }
            return null;
        } catch (Throwable t) { return t; } finally { deleteRecursively(dir); }
    }

    static void expectCfe(byte[] bytes, String msgPart, String what) throws Exception {
        Throwable t = loadError("X", bytes);
        check(t instanceof ClassFormatError, what + " -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    // Minimal valid class: CP #1 Utf8 cls, #2 Class cls, #3 Utf8 Object, #4 Class Object.
    static byte[] minimal(String cls) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 71);
        u2(d, 5);
        utf8(d, cls);                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        u2(d, 0x0021); u2(d, 2); u2(d, 4);
        u2(d, 0); u2(d, 0); u2(d, 0);
        u2(d, 0);
        return o.toByteArray();
    }

    // Class with one class-level attribute whose payload is given verbatim.
    // CP: #1 Utf8 cls, #2 Class cls, #3 Utf8 Object, #4 Class Object,
    // #5 Utf8 attrName, #6 Utf8 Host, #7 Class Host.
    static byte[] withClassAttr(String cls, String attrName, byte[] payload) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 71);
        u2(d, 8);
        utf8(d, cls);                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, attrName);                // #5
        utf8(d, "Host");                  // #6
        u1(d, 7); u2(d, 6);               // #7
        u2(d, 0x0021); u2(d, 2); u2(d, 4);
        u2(d, 0); u2(d, 0); u2(d, 0);
        u2(d, 1);
        u2(d, 5); u4(d, payload.length); d.write(payload);
        return o.toByteArray();
    }

    // Class with one private field f:I carrying a ConstantValue attribute
    // whose declared length is 3 and whose payload holds the Integer constant
    // index followed by a stray byte.
    static byte[] badConstantValue() throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 71);
        u2(d, 9);
        utf8(d, "X");                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "f");                     // #5
        utf8(d, "I");                     // #6
        u1(d, 3); u4(d, 5);               // #7 Integer 5
        utf8(d, "ConstantValue");         // #8
        u2(d, 0x0021); u2(d, 2); u2(d, 4);
        u2(d, 0);
        u2(d, 1);
        u2(d, 0x000A); u2(d, 5); u2(d, 6); u2(d, 1);
        u2(d, 8); u4(d, 3); u2(d, 7); u1(d, 0);
        u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    // Class whose constant pool contains one member reference:
    // kind = "field" (Fieldref tag 9) or "method" (Methodref tag 10).
    // CP: #1 Utf8 thisName, #2 Class thisName, #3 Utf8 Object, #4 Class Object,
    // #5 Utf8 refClass, #6 Class refClass, #7 Utf8 refName, #8 Utf8 refDesc,
    // #9 NameAndType, #10 Fieldref/Methodref.
    static byte[] withMemberRef(String thisName, boolean field,
                                String refClass, String refName, String refDesc) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 71);
        u2(d, 11);
        utf8(d, thisName);                // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, refClass);                // #5
        u1(d, 7); u2(d, 5);               // #6
        utf8(d, refName);                 // #7
        utf8(d, refDesc);                 // #8
        u1(d, 12); u2(d, 7); u2(d, 8);    // #9
        u1(d, field ? 9 : 10); u2(d, 6); u2(d, 9); // #10
        u2(d, 0x0021); u2(d, 2); u2(d, 4);
        u2(d, 0); u2(d, 0); u2(d, 0);
        u2(d, 0);
        return o.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        // Positive control: a well-formed minimal class loads.
        check(loadError("X", minimal("X")) == null, "minimal valid class loads");
        check(loadError("X", withClassAttr("X", "SourceFile", new byte[]{0, 6})) == null,
                "SourceFile with proper length 2 loads");
        check(loadError("X", withMemberRef("X", false, "X", "<init>", "()V")) == null,
                "Methodref naming <init> with ()V loads");

        // 4.8: no extra bytes at the end.
        byte[] ok = minimal("X");
        byte[] extra = new byte[ok.length + 3];
        System.arraycopy(ok, 0, extra, 0, ok.length);
        extra[ok.length] = 1; extra[ok.length + 1] = 2; extra[ok.length + 2] = 3;
        expectCfe(extra, "Extra bytes at the end of class file",
                "class file with 3 trailing bytes");

        // 4.8: predefined attributes must have the proper length.
        expectCfe(withClassAttr("X", "SourceFile", new byte[]{0, 6, 0}),
                "Wrong SourceFile attribute length", "SourceFile length 3");
        expectCfe(withClassAttr("X", "NestHost", new byte[]{0, 7, 0}),
                "Wrong NestHost attribute length", "NestHost length 3");
        expectCfe(withClassAttr("X", "Synthetic", new byte[]{0}),
                "Invalid Synthetic classfile attribute length", "Synthetic length 1");
        expectCfe(withClassAttr("X", "Deprecated", new byte[]{0}),
                "Invalid Deprecated classfile attribute length", "Deprecated length 1");
        expectCfe(withClassAttr("X", "Signature", new byte[]{0, 6, 0}),
                "Wrong Signature attribute length", "Signature length 3");
        expectCfe(withClassAttr("X", "EnclosingMethod", new byte[]{0, 7, 0}),
                "Wrong EnclosingMethod attribute length", "EnclosingMethod length 3");
        expectCfe(badConstantValue(),
                "Invalid ConstantValue field attribute length", "ConstantValue length 3");

        // 4.8: field references must have a field descriptor.
        expectCfe(withMemberRef("X", true, "X", "m", "()V"),
                "has illegal signature", "Fieldref with method descriptor");
        // 4.8: method references must have a valid method name.
        expectCfe(withMemberRef("X", false, "X", "<clinit>", "()V"),
                "Bad method name", "Methodref named <clinit>");
        // 4.8: this_class must name a class with a valid binary name.
        expectCfe(withMemberRef("a.b", false, "X", "<init>", "()V"),
                "Illegal class name", "this_class name containing '.'");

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
