/*
 * @test
 * @summary JVMS 4.7.10/4.7.11: a class has at most one SourceFile attribute
 *          with attribute_length 2 and a sourcefile_index naming a Utf8 that
 *          represents a file name (not a path); -g:none omits it.  SourceDebugExtension carries arbitrary bytes, including
 *          a zero-length payload, readable through the ClassFile API.
 * @compile -g:none SourceFileNoDebug.java
 * @run main SourceFileAttributeTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.lang.classfile.Attributes;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.attribute.SourceDebugExtensionAttribute;
import java.lang.classfile.attribute.SourceFileAttribute;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class SourceFileAttributeTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static byte[] resource(String name) throws Exception {
        try (InputStream in = SourceFileAttributeTest.class.getResourceAsStream(name)) {
            if (in == null) throw new AssertionError("resource not found: " + name);
            return in.readAllBytes();
        }
    }

    static Class<?> load(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("sf");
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

    // CP: #1 Utf8 X, #2 Class X, #3 Utf8 Object, #4 Class Object,
    // #5 Utf8 SourceFile, #6 Utf8 X.java, #7 Utf8 SourceDebugExtension.
    // mode: "ok", "two", "len3", "classIdx", "sde", "sdeEmpty".
    static byte[] build(String mode) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 8);
        utf8(d, "X");                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "SourceFile");            // #5
        utf8(d, "X.java");                // #6
        utf8(d, "SourceDebugExtension");  // #7
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0);
        switch (mode) {
            case "ok":
                u2(d, 1); u2(d, 5); u4(d, 2); u2(d, 6);
                break;
            case "two":
                u2(d, 2);
                u2(d, 5); u4(d, 2); u2(d, 6);
                u2(d, 5); u4(d, 2); u2(d, 6);
                break;
            case "len3":
                u2(d, 1); u2(d, 5); u4(d, 3); u2(d, 6); u1(d, 0);
                break;
            case "classIdx":
                u2(d, 1); u2(d, 5); u4(d, 2); u2(d, 2);
                break;
            case "sde": {
                byte[] content = "SMAP\nX.java\n".getBytes("UTF-8");
                u2(d, 1); u2(d, 7); u4(d, content.length); d.write(content);
                break;
            }
            case "sdeEmpty":
                u2(d, 1); u2(d, 7); u4(d, 0);
                break;
            default: throw new AssertionError(mode);
        }
        return o.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        // Own class carries SourceFile with the plain file name.
        ClassModel own = ClassFile.of().parse(resource("SourceFileAttributeTest.class"));
        SourceFileAttribute sf = own.findAttribute(Attributes.sourceFile())
                .orElseThrow(() -> new AssertionError("SourceFile missing on own class"));
        String name = sf.sourceFile().stringValue();
        check(name.equals("SourceFileAttributeTest.java"), "own SourceFile, got " + name);
        check(!name.contains("/") && !name.contains("\\"), "SourceFile is not a path");

        // SourceFile is optional; JDK 27 javac with -g:none omits it (the
        // attribute is absent, which is legal per JVMS 4.7.10).
        ClassModel nd = ClassFile.of().parse(resource("SourceFileNoDebug.class"));
        check(nd.findAttribute(Attributes.sourceFile()).isEmpty(),
                "javac -g:none omits optional SourceFile attribute");

        // Negative cases.
        expectCfe(build("two"), "Multiple SourceFile attributes", "two SourceFile attributes");
        expectCfe(build("len3"), "Wrong SourceFile attribute length", "SourceFile length 3");
        expectCfe(build("classIdx"), "Invalid SourceFile attribute at constant pool index",
                "SourceFile sourcefile_index -> CONSTANT_Class");

        // Positive hand-built SourceFile.
        Class<?> ok = load("X", build("ok"));
        check(ok != null, "hand-built SourceFile class loads");

        // SourceDebugExtension contents are readable byte-for-byte.
        byte[] sdeBytes = build("sde");
        ClassModel sde = ClassFile.of().parse(sdeBytes);
        SourceDebugExtensionAttribute a = sde.findAttribute(Attributes.sourceDebugExtension())
                .orElseThrow(() -> new AssertionError("SourceDebugExtension missing"));
        byte[] want = "SMAP\nX.java\n".getBytes("UTF-8");
        check(java.util.Arrays.equals(a.contents(), want),
                "SourceDebugExtension contents round-trip");
        check(load("X", sdeBytes) != null, "class with SourceDebugExtension loads");

        // Zero-length SourceDebugExtension is legal.
        byte[] emptyBytes = build("sdeEmpty");
        ClassModel empty = ClassFile.of().parse(emptyBytes);
        SourceDebugExtensionAttribute ea = empty.findAttribute(Attributes.sourceDebugExtension())
                .orElseThrow(() -> new AssertionError("empty SourceDebugExtension missing"));
        check(ea.contents().length == 0, "zero-length SourceDebugExtension contents");
        check(load("X", emptyBytes) != null, "zero-length SourceDebugExtension loads");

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
