/*
 * @test
 * @summary JVMS 4.4.2: CONSTANT_Fieldref/Methodref/InterfaceMethodref class_index
 *          must denote CONSTANT_Class, name_and_type_index must denote
 *          CONSTANT_NameAndType, a Fieldref descriptor must be a field
 *          descriptor and a Methodref/InterfaceMethodref descriptor a method
 *          descriptor, and a Methodref name beginning with '<' must be <init>
 *          returning void (never <clinit>).
 * @run main MemberRefRulesTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class MemberRefRulesTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // CP layout: #1 Utf8 cls, #2 Class cls, #3 Utf8 Object, #4 Class Object,
    // #5 Utf8 name, #6 Utf8 desc, #7 NameAndType name:desc, #8 ref entry,
    // #9 Utf8 badName, #10 Class badName, #11 Utf8 unusedA.
    static byte[] refClass(String cls, int tag, int classIdx, int natIdx,
                           String name, String desc) throws Exception {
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
        u1(d, 12); u2(d, 5); u2(d, 6);    // #7 NameAndType
        u1(d, tag); u2(d, classIdx); u2(d, natIdx); // #8 member ref
        utf8(d, "badName");               // #9
        u1(d, 7); u2(d, 9);               // #10 Class badName
        utf8(d, "unusedA");               // #11
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    // NameAndType whose name_index (badName=true) or descriptor_index
    // (badName=false) points to a CONSTANT_Class instead of CONSTANT_Utf8.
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

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("mref");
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

    static final int FIELDREF = 9, METHODREF = 10, IMETHODREF = 11;

    public static void main(String[] args) throws Exception {
        // Fieldref descriptor must be a field descriptor.
        expectCfe(refClass("X", FIELDREF, 4, 7, "f", "(I)V"),
                "Field \"f\" in class X has illegal signature \"(I)V\"",
                "Fieldref with method descriptor");
        // Methodref/InterfaceMethodref descriptor must be a method descriptor.
        expectCfe(refClass("X", METHODREF, 4, 7, "run", "I"),
                "Method \"run\" in class X has illegal signature \"I\"",
                "Methodref with field descriptor");
        expectCfe(refClass("X", IMETHODREF, 4, 7, "run", "I"),
                "Method \"run\" in class X has illegal signature \"I\"",
                "InterfaceMethodref with field descriptor");

        // '<' name rules: <clinit> is illegal; <init> must return void.
        expectCfe(refClass("X", METHODREF, 4, 7, "<clinit>", "()V"),
                "Bad method name", "Methodref named <clinit>");
        expectCfe(refClass("X", METHODREF, 4, 7, "<foo>", "()V"),
                "Illegal method name \"<foo>\"", "Methodref named <foo>");
        expectCfe(refClass("X", METHODREF, 4, 7, "<init>", "()I"),
                "Method \"<init>\" in class X has illegal signature \"()I\"",
                "Methodref <init> with non-void return");

        // class_index must be CONSTANT_Class.
        expectCfe(refClass("X", FIELDREF, 3, 7, "f", "I"),
                "Invalid constant pool index 3", "Fieldref class_index -> Utf8");
        expectCfe(refClass("X", METHODREF, 3, 7, "m", "()V"),
                "Invalid constant pool index 3", "Methodref class_index -> Utf8");
        // name_and_type_index must be CONSTANT_NameAndType.
        expectCfe(refClass("X", METHODREF, 4, 2, "m", "()V"),
                "Invalid constant pool index 2", "Methodref name_and_type_index -> Class");
        expectCfe(refClass("X", FIELDREF, 4, 5, "f", "I"),
                "Invalid constant pool index 5", "Fieldref name_and_type_index -> Utf8");
        // NameAndType name_index/descriptor_index must be CONSTANT_Utf8.
        expectCfe(natBad("X", true), "Invalid constant pool index 8",
                "NameAndType name_index -> Class");
        expectCfe(natBad("X", false), "Invalid constant pool index 8",
                "NameAndType descriptor_index -> Class");

        // Positive controls.
        check(loadError("X", refClass("X", FIELDREF, 4, 7, "f", "I")) == null,
                "valid Fieldref loads");
        check(loadError("X", refClass("X", METHODREF, 4, 7, "m", "()V")) == null,
                "valid Methodref loads");
        check(loadError("X", refClass("X", METHODREF, 4, 7, "<init>", "()V")) == null,
                "Methodref <init>()V loads");
        check(loadError("X", refClass("X", IMETHODREF, 4, 7, "run", "()V")) == null,
                "valid InterfaceMethodref loads");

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
