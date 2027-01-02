/*
 * @test
 * @summary JVMS 4.4.2/4.4.6: a Fieldref descriptor must be a field descriptor
 *          and a Methodref/InterfaceMethodref descriptor must be a method
 *          descriptor; class_index must be CONSTANT_Class and
 *          name_and_type_index must be CONSTANT_NameAndType; a Methodref name
 *          beginning with '<' must be <init> and must return void.
 * @run main ConstantPoolMemberRefTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConstantPoolMemberRefTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // CP layout: #1 Utf8 cls, #2 Class cls, #3 Utf8 Object, #4 Class Object,
    // #5 Utf8 name, #6 Utf8 desc, #7 NameAndType name:desc, #8 ref entry,
    // #9 Utf8 badName, #10 Class badName.
    static byte[] refClass(String cls, int tag, int classIdx, int natIdx,
                           boolean includeNat, String name, String desc) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 12);
        utf8(d, cls);                     // #1
        u1(d, 7); u2(d, 1);               // #2 Class cls
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4 Class Object
        utf8(d, name);                    // #5
        utf8(d, desc);                    // #6
        if (includeNat) {
            u1(d, 12); u2(d, 5); u2(d, 6); // #7 NameAndType
        } else {
            utf8(d, "unused");            // #7
        }
        u1(d, tag); u2(d, classIdx); u2(d, natIdx); // #8 member ref
        utf8(d, "badName");               // #9
        u1(d, 7); u2(d, 9);               // #10 Class badName
        utf8(d, "unusedA");               // #11
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("mref");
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

    static final int FIELDREF = 9, METHODREF = 10, IMETHODREF = 11;

    public static void main(String[] args) throws Exception {
        // Fieldref descriptor must be a field descriptor.
        expectCfe(refClass("X", FIELDREF, 4, 7, true, "f", "(I)V"),
                "Field \"f\" in class X has illegal signature \"(I)V\"",
                "Fieldref with method descriptor");
        // Methodref/InterfaceMethodref descriptor must be a method descriptor.
        expectCfe(refClass("X", METHODREF, 4, 7, true, "run", "I"),
                "Method \"run\" in class X has illegal signature \"I\"",
                "Methodref with field descriptor");
        expectCfe(refClass("X", IMETHODREF, 4, 7, true, "run", "I"),
                "Method \"run\" in class X has illegal signature \"I\"",
                "InterfaceMethodref with field descriptor");
        // Methodref <clinit> is illegal; <init> must return void.
        expectCfe(refClass("X", METHODREF, 4, 7, true, "<clinit>", "()V"),
                "Bad method name at constant pool index",
                "Methodref named <clinit>");
        expectCfe(refClass("X", METHODREF, 4, 7, true, "<init>", "()I"),
                "Method \"<init>\" in class X has illegal signature \"()I\"",
                "Methodref <init> with non-void return");
        // NameAndType must point at a valid unqualified name / descriptor.
        expectCfe(refClass("X", FIELDREF, 4, 7, true, "a.b", "I"),
                "Illegal field name", "Fieldref with illegal field name");
        expectCfe(refClass("X", METHODREF, 4, 7, true, "a.b", "()V"),
                "Illegal method name", "Methodref with illegal method name");

        // class_index must be CONSTANT_Class.
        expectCfe(refClass("X", FIELDREF, 3, 7, true, "f", "I"),
                "Invalid constant pool index", "Fieldref class_index -> Utf8");
        expectCfe(refClass("X", METHODREF, 3, 7, true, "m", "()V"),
                "Invalid constant pool index", "Methodref class_index -> Utf8");
        // name_and_type_index must be CONSTANT_NameAndType.
        expectCfe(refClass("X", METHODREF, 4, 2, true, "m", "()V"),
                "Invalid constant pool index", "Methodref name_and_type_index -> Class");
        expectCfe(refClass("X", FIELDREF, 4, 5, true, "f", "I"),
                "Invalid constant pool index", "Fieldref name_and_type_index -> Utf8");
        // NameAndType name_index/descriptor_index must be CONSTANT_Utf8.
        // NameAndType with name_index -> Class (#2) and descriptor_index -> Class (#2)
        expectCfe(natBad("X", true), "Invalid constant pool index",
                "NameAndType name_index -> Class");
        expectCfe(natBad("X", false), "Invalid constant pool index",
                "NameAndType descriptor_index -> Class");

        // Positive controls.
        check(loadError("X", refClass("X", FIELDREF, 4, 7, true, "f", "I")) == null,
                "valid Fieldref loads");
        check(loadError("X", refClass("X", METHODREF, 4, 7, true, "m", "()V")) == null,
                "valid Methodref loads");
        check(loadError("X", refClass("X", METHODREF, 4, 7, true, "<init>", "()V")) == null,
                "Methodref <init>()V loads");
        check(loadError("X", refClass("X", IMETHODREF, 4, 7, true, "run", "()V")) == null,
                "valid InterfaceMethodref loads");

        System.out.println("PASS (" + passed + " assertions)");
    }

    // Builds a class whose NameAndType has a Class entry in place of the
    // name (badName=true) or descriptor (badName=false).
    static byte[] natBad(String cls, boolean badName) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 10);
        utf8(d, cls);                     // #1
        u1(d, 7); u2(d, 1);               // #2 Class cls
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4 Class Object
        utf8(d, "m");                     // #5
        utf8(d, "()V");                   // #6
        utf8(d, "bad");                   // #7
        u1(d, 7); u2(d, 7);               // #8 Class bad
        if (badName) {
            u1(d, 12); u2(d, 8); u2(d, 6); // #9 NameAndType name=Class, desc=Utf8
        } else {
            u1(d, 12); u2(d, 5); u2(d, 8); // #9 NameAndType name=Utf8, desc=Class
        }
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (java.util.stream.Stream<Path> s = Files.walk(p)) {
            s.sorted(java.util.Comparator.reverseOrder())
             .forEach(x -> { try { Files.deleteIfExists(x); } catch (Exception ignore) { } });
        } catch (Exception ignore) { }
    }
}
