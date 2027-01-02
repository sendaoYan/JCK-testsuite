/*
 * @test
 * @summary JVMS 4.2.2: unqualified names must contain at least one code point
 *          and must not contain '.', ';', '[' or '/'; method names other than
 *          <init>/<clinit> must not contain '<' or '>'; binary class names use
 *          '/' as the package separator rather than '.'.
 * @run main UnqualifiedNamesTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class UnqualifiedNamesTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("unq");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName(name, true, cl);
            }
            return null;
        } catch (Throwable t) { return t; } finally { deleteRecursively(dir); }
    }

    // CP: #1 Utf8 cls, #2 Class cls, #3 Utf8 Object, #4 Class Object, #5 Utf8 field, #6 Utf8 I
    static byte[] fieldClass2(String cls, String fieldName, int flags) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 7);
        utf8(d, cls);            // #1
        u1(d, 7); u2(d, 1);      // #2
        utf8(d, "java/lang/Object"); // #3
        u1(d, 7); u2(d, 3);      // #4
        utf8(d, fieldName);      // #5
        utf8(d, "I");            // #6
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 1);
        u2(d, flags); u2(d, 5); u2(d, 6); u2(d, 0);
        u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    // CP: #1..#4 as above, #5 Utf8 method name, #6 Utf8 ()V, #7 Utf8 Code
    static byte[] methodClass(String cls, String methName) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 8);
        utf8(d, cls); utf8(d, "java/lang/Object");
        u1(d, 7); u2(d, 1); u1(d, 7); u2(d, 2);
        utf8(d, methName); utf8(d, "()V"); utf8(d, "Code");
        u2(d, 0x0021); u2(d, 3); u2(d, 4); u2(d, 0);
        u2(d, 0);
        u2(d, 1);
        u2(d, 0x0009); u2(d, 5); u2(d, 6); u2(d, 1);
        u2(d, 7); u4(d, 13); u2(d, 0); u2(d, 0); u4(d, 1); u1(d, 0xB1);
        u2(d, 0); u2(d, 0);
        u2(d, 0);
        return o.toByteArray();
    }

    static void expectCfe(String name, byte[] bytes, String msgPart, String what) throws Exception {
        Throwable t = loadError(name, bytes);
        check(t instanceof ClassFormatError, what + " -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    public static void main(String[] args) throws Exception {
        // Field names: unqualified name may not contain . ; [ / and is nonempty.
        for (String bad : new String[]{"a.b", "a/b", "a[b", "a;b", ""}) {
            expectCfe("F", fieldClass2("F", bad, 0x0009), "Illegal field name",
                    "field name \"" + bad + "\"");
        }
        // Positive: <init> and <clinit> are legal unqualified field names (4.2.2
        // only constrains method names beyond the unqualified-name rules).
        check(loadError("F1", fieldClass2("F1", "<init>", 0x0009)) == null,
                "field named <init> loads");
        check(loadError("F2", fieldClass2("F2", "<clinit>", 0x0009)) == null,
                "field named <clinit> loads");

        // Method names other than <init>/<clinit> may not contain < or >,
        // and are subject to the unqualified-name rules.
        for (String bad : new String[]{"<foo>", "<init>x", "a.b"}) {
            expectCfe("M", methodClass("M", bad), "Illegal method name",
                    "method name \"" + bad + "\"");
        }

        // Binary class names use '/' and may not contain '.' (4.2.1/4.2.2).
        expectCfe("X", fieldClass2("X.Y", "f", 0x0009), "Illegal class name",
                "class name \"X.Y\"");
        check(loadError("Abc", fieldClass2("Abc", "f", 0x0009)) == null,
                "ordinary class name loads");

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
