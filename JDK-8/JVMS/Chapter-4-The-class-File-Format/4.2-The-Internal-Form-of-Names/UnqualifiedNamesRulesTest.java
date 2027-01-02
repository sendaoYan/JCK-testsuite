/*
 * @test
 * @summary JVMS 4.2.2: unqualified field names may not contain '.', ';', '['
 *          or '/', and method names other than <init>/<clinit> may not
 *          contain '<' or '>'; field names such as <init> or a<b> are legal
 *          unqualified names; invokevirtual may not invoke <init>, and a
 *          Methodref named <clinit> is rejected at class load time.
 * @run main UnqualifiedNamesRulesTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class UnqualifiedNamesRulesTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // CP: #1 Utf8 cls, #2 Class cls, #3 Utf8 Object, #4 Class Object,
    // #5 Utf8 fieldName, #6 Utf8 "I".
    static byte[] fieldClass(String cls, String fieldName) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 7);
        utf8(d, cls);                 // #1
        u1(d, 7); u2(d, 1);           // #2
        utf8(d, "java/lang/Object");  // #3
        u1(d, 7); u2(d, 3);           // #4
        utf8(d, fieldName);           // #5
        utf8(d, "I");                 // #6
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 1);
        u2(d, 0x0009); u2(d, 5); u2(d, 6); u2(d, 0);
        u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    // CP: #1 Utf8 cls, #2 Class cls, #3 Utf8 Object, #4 Class Object,
    // #5 Utf8 methodName, #6 Utf8 "()V", #7 Utf8 "Code".
    static byte[] methodClass(String cls, String methodName) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 8);
        utf8(d, cls);                 // #1
        u1(d, 7); u2(d, 1);           // #2
        utf8(d, "java/lang/Object");  // #3
        u1(d, 7); u2(d, 3);           // #4
        utf8(d, methodName);          // #5
        utf8(d, "()V");               // #6
        utf8(d, "Code");              // #7
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0);
        u2(d, 1);
        u2(d, 0x0009); u2(d, 5); u2(d, 6); u2(d, 1);
        u2(d, 7); d.writeInt(13); u2(d, 0); u2(d, 0); d.writeInt(1); u1(d, 0xB1);
        u2(d, 0); u2(d, 0);
        u2(d, 0);
        return o.toByteArray();
    }

    // Class X with a Methodref <init> or <clinit> entry in the constant pool.
    static byte[] methodRefClass(String name) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 9);
        utf8(d, "X");                 // #1
        u1(d, 7); u2(d, 1);           // #2
        utf8(d, "java/lang/Object");  // #3
        u1(d, 7); u2(d, 3);           // #4
        utf8(d, name);                // #5
        utf8(d, "()V");               // #6
        u1(d, 12); u2(d, 5); u2(d, 6); // #7 NameAndType
        u1(d, 10); u2(d, 4); u2(d, 7); // #8 Methodref Object.name()V
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    // Class X with static m()V performing invokevirtual Object.<init>()V.
    static byte[] invokeVirtualInitClass() throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 11);
        utf8(d, "X");                 // #1
        u1(d, 7); u2(d, 1);           // #2
        utf8(d, "java/lang/Object");  // #3
        u1(d, 7); u2(d, 3);           // #4
        utf8(d, "<init>");            // #5
        utf8(d, "()V");               // #6
        u1(d, 12); u2(d, 5); u2(d, 6); // #7 NameAndType
        u1(d, 10); u2(d, 4); u2(d, 7); // #8 Methodref
        utf8(d, "Code");              // #9
        utf8(d, "m");                 // #10
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0);
        u2(d, 1);
        u2(d, 0x0009); u2(d, 10); u2(d, 6); u2(d, 1);
        u2(d, 9); d.writeInt(17); u2(d, 1); u2(d, 0); d.writeInt(5);
        u1(d, 0x01); u1(d, 0xB6); u2(d, 8); u1(d, 0xB1);
        u2(d, 0); u2(d, 0);
        u2(d, 0);
        return o.toByteArray();
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("unq");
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

    static void expectCfe(String name, byte[] bytes, String msgPart, String what) throws Exception {
        Throwable t = loadError(name, bytes);
        check(t instanceof ClassFormatError, what + " -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    public static void main(String[] args) throws Exception {
        // Field names may not contain . ; [ /.
        for (String bad : new String[]{"a.b", "a;b", "a[b", "a/b"}) {
            expectCfe("F", fieldClass("F", bad), "Illegal field name",
                    "field name \"" + bad + "\"");
        }
        // Positive: '<' and '>' are legal in field names (4.2.2 restricts
        // method names, not field names).
        check(loadError("F1", fieldClass("F1", "<init>")) == null,
                "field named <init> loads");
        check(loadError("F2", fieldClass("F2", "a<b>")) == null,
                "field named a<b> loads");

        // Method names other than <init>/<clinit> may not contain '<' or '>'.
        expectCfe("M", methodClass("M", "<foo>"), "Illegal method name",
                "method name <foo>");
        expectCfe("M2", methodClass("M2", "a.b"), "Illegal method name",
                "method name a.b");

        // A Methodref named <clinit> is rejected at class load time.
        expectCfe("X", methodRefClass("<clinit>"), "Bad method name",
                "Methodref named <clinit>");
        check(loadError("X", methodRefClass("<init>")) == null,
                "Methodref named <init>()V loads");

        // invokevirtual may only call non-<init>/<clinit> methods.
        Throwable t = loadError("X", invokeVirtualInitClass());
        check(t instanceof VerifyError,
                "invokevirtual Object.<init>()V -> VerifyError, got " + t);
        check(t != null && t.getMessage() != null
                && t.getMessage().contains("Illegal call to internal method"),
                "invokevirtual <init> message, got: "
                + (t == null ? null : t.getMessage()));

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
