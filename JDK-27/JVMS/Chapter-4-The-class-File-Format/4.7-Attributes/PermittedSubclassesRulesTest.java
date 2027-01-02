/*
 * @test
 * @summary JVMS 4.7.31 / 5.3.5: a sealed class/interface carries one
 *          PermittedSubclasses attribute whose classes[] entries are
 *          CONSTANT_Class entries; a final class must not have the attribute
 *          and there may be at most one; a class not listed in the
 *          PermittedSubclasses array of its direct superclass or superinterface
 *          is rejected with IncompatibleClassChangeError.
 * @compile UnlistedSub.jasm
 * @run main PermittedSubclassesRulesTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.lang.classfile.attribute.PermittedSubclassesAttribute;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.constantpool.ClassEntry;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class PermittedSubclassesRulesTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    public sealed interface Shape permits Circle, Square { }
    public static final class Circle implements Shape { }
    public static final class Square implements Shape { }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("perm");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName(name, true, cl);
            }
            return null;
        } catch (Throwable t) { return t; } finally { deleteRecursively(dir); }
    }

    // CP: #1 Utf8 cls, #2 Class cls, #3 Utf8 Object, #4 Class Object,
    // #5 Utf8 PermittedSubclasses, #6 Utf8 Other, #7 Class Other, #8 Utf8 "Other" (Utf8 only).
    // entryKind: "class" -> classes[0] is #7 (Class), "utf8" -> classes[0] is #8 (Utf8).
    static byte[] build(String cls, int flags, int nAttrs, boolean utf8Entry) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 71);
        u2(d, 9);
        utf8(d, cls);                     // #1
        u1(d, 7); u2(d, 1);               // #2 Class cls
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4 Class Object
        utf8(d, "PermittedSubclasses");   // #5
        utf8(d, "Other");                 // #6
        u1(d, 7); u2(d, 6);               // #7 Class Other
        utf8(d, "Other");                 // #8 duplicate Utf8 for bad entry
        u2(d, flags); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0);
        u2(d, nAttrs);
        for (int i = 0; i < nAttrs; i++) {
            u2(d, 5); u4(d, 4); u2(d, 1); u2(d, utf8Entry ? 8 : 7);
        }
        return o.toByteArray();
    }

    static void expectCfe(byte[] bytes, String msgPart, String what) throws Exception {
        Throwable t = loadError("X", bytes);
        check(t instanceof ClassFormatError, what + " -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    public static void main(String[] args) throws Exception {
        // Structural: the javac-produced sealed interface has a
        // PermittedSubclasses attribute whose classes[] entries are
        // CONSTANT_Class entries and match getPermittedSubclasses().
        byte[] shapeBytes;
        try (java.io.InputStream in = PermittedSubclassesRulesTest.class
                .getResourceAsStream("PermittedSubclassesRulesTest$Shape.class")) {
            shapeBytes = in.readAllBytes();
        }
        ClassModel cm = ClassFile.of().parse(shapeBytes);
        PermittedSubclassesAttribute ps = null;
        for (var a : cm.attributes()) {
            if (a instanceof PermittedSubclassesAttribute p) ps = p;
        }
        check(ps != null, "sealed interface has a PermittedSubclasses attribute");
        check(ps.permittedSubclasses().size() == 2, "number_of_classes == 2");
        for (ClassEntry ce : ps.permittedSubclasses()) {
            check(ce.asInternalName().startsWith("PermittedSubclassesRulesTest$"),
                    "classes[] entry is a CONSTANT_Class naming a nested class: " + ce.asInternalName());
        }
        Class<?>[] reflected = Shape.class.getPermittedSubclasses();
        check(reflected != null && reflected.length == 2
                        && reflected[0] == Circle.class && reflected[1] == Square.class,
                "getPermittedSubclasses matches the attribute classes[]");

        // A final class produced by javac has no PermittedSubclasses attribute.
        byte[] circleBytes;
        try (java.io.InputStream in = PermittedSubclassesRulesTest.class
                .getResourceAsStream("PermittedSubclassesRulesTest$Circle.class")) {
            circleBytes = in.readAllBytes();
        }
        ClassModel circleModel = ClassFile.of().parse(circleBytes);
        boolean hasPs = false;
        for (var a : circleModel.attributes()) {
            if (a instanceof PermittedSubclassesAttribute) hasPs = true;
        }
        check(!hasPs, "final class has no PermittedSubclasses attribute");

        // classes[] entries must be CONSTANT_Class entries (4.7.31).
        expectCfe(build("X", 0x0021, 1, true), "bad constant type",
                "classes[] entry referencing a Utf8 entry");

        // ACC_FINAL class must not carry PermittedSubclasses (4.7.31).
        expectCfe(build("X", 0x0031, 1, false), "PermittedSubclasses attribute in final class",
                "final class with PermittedSubclasses");

        // At most one PermittedSubclasses attribute (4.7.31).
        expectCfe(build("X", 0x0021, 2, false), "Multiple PermittedSubclasses attributes",
                "two PermittedSubclasses attributes");

        // Positive control: non-final class with one PermittedSubclasses loads.
        Throwable ok = loadError("PermittedSubclassesRulesTest$Sub", build(
                "PermittedSubclassesRulesTest$Sub", 0x0021, 1, false));
        check(ok == null, "non-final class with one PermittedSubclasses loads, got " + ok);

        // 5.3.5: an unlisted class that directly implements a sealed interface
        // is rejected with IncompatibleClassChangeError.
        try {
            Class.forName("UnlistedSub");
            check(false, "unlisted subclass of sealed interface loaded");
        } catch (IncompatibleClassChangeError e) {
            check(true, "unlisted subclass rejected with IncompatibleClassChangeError");
        }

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
