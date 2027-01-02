/*
 * @test
 * @summary JVMS 4.4.8: CONSTANT_MethodHandle reference_kind must be 1..9;
 *          kinds 1-4 require CONSTANT_Fieldref; kinds 5 and 8 require
 *          CONSTANT_Methodref; kinds 6 and 7 require Methodref, or at version
 *          >= 52.0 InterfaceMethodref; kind 9 requires InterfaceMethodref;
 *          kinds 5/6/7 may not name <init>/<clinit>; kind 8 must name <init>.
 * @run main MethodHandleKindTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class MethodHandleKindTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // refKind: "field", "method", "imethod".
    static byte[] build(String cls, int version, int kind, String refKind,
                        String name, String desc) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, version);
        int cpCount = refKind.equals("imethod") ? 12 : 10;
        u2(d, cpCount);
        utf8(d, cls);                     // #1
        u1(d, 7); u2(d, 1);               // #2 Class cls
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4 Class Object
        if (refKind.equals("imethod")) {
            utf8(d, "java/lang/Runnable"); // #5
            u1(d, 7); u2(d, 5);            // #6 Class Runnable
            utf8(d, name);                 // #7
            utf8(d, desc);                 // #8
            u1(d, 12); u2(d, 7); u2(d, 8); // #9 NameAndType
            u1(d, 11); u2(d, 6); u2(d, 9); // #10 InterfaceMethodref
            u1(d, 15); u1(d, kind); u2(d, 10); // #11 MethodHandle
        } else {
            utf8(d, name);                 // #5
            utf8(d, desc);                 // #6
            u1(d, 12); u2(d, 5); u2(d, 6); // #7 NameAndType
            u1(d, refKind.equals("field") ? 9 : 10); u2(d, 4); u2(d, 7); // #8 Fieldref/Methodref
            u1(d, 15); u1(d, kind); u2(d, 8); // #9 MethodHandle
        }
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("mh");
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

    static void expectLoads(byte[] bytes, String what) throws Exception {
        Throwable t = loadError("X", bytes);
        check(t == null, what + " loads, got " + t);
    }

    public static void main(String[] args) throws Exception {
        // reference_kind must be in 1..9.
        expectCfe(build("X", 71, 0, "field", "f", "I"),
                "Bad method handle kind", "kind 0");
        expectCfe(build("X", 71, 10, "field", "f", "I"),
                "Bad method handle kind", "kind 10");

        // Kinds 1..4 require Fieldref.
        for (int k = 1; k <= 4; k++) {
            expectCfe(build("X", 71, k, "method", "m", "()V"),
                    "(not a field)", "kind " + k + " with Methodref");
        }
        expectCfe(build("X", 71, 1, "imethod", "m", "()V"),
                "(not a field)", "kind 1 with InterfaceMethodref");

        // Kinds 5, 6, 7, 8, 9 require a method-like reference.
        expectCfe(build("X", 71, 5, "field", "f", "I"),
                "(not a method)", "kind 5 with Fieldref");
        expectCfe(build("X", 71, 6, "field", "f", "I"),
                "(not a method)", "kind 6 with Fieldref");
        expectCfe(build("X", 71, 8, "field", "f", "I"),
                "(not a method)", "kind 8 with Fieldref");
        expectCfe(build("X", 71, 9, "method", "m", "()V"),
                "(not an interface method)", "kind 9 with Methodref");
        expectCfe(build("X", 71, 9, "field", "f", "I"),
                "(not an interface method)", "kind 9 with Fieldref");
        expectCfe(build("X", 71, 5, "imethod", "m", "()V"),
                "(not a method)", "kind 5 with InterfaceMethodref");

        // Kinds 6/7 accept InterfaceMethodref only at version >= 52.0.
        expectCfe(build("X", 51, 6, "imethod", "m", "()V"),
                "(not a method)", "kind 6 InterfaceMethodref at 51.0");
        expectCfe(build("X", 51, 7, "imethod", "m", "()V"),
                "(not a method)", "kind 7 InterfaceMethodref at 51.0");
        expectLoads(build("X", 52, 6, "imethod", "m", "()V"),
                "kind 6 InterfaceMethodref at 52.0");
        expectLoads(build("X", 52, 7, "imethod", "m", "()V"),
                "kind 7 InterfaceMethodref at 52.0");

        // Kinds 5/6/7 may not name <init> or <clinit>; kind 8 must name <init>.
        for (int k : new int[]{5, 6, 7}) {
            expectCfe(build("X", 71, k, "method", "<init>", "()V"),
                    "Bad method name", "kind " + k + " naming <init>");
        }
        expectCfe(build("X", 71, 6, "method", "<clinit>", "()V"),
                "Bad method name", "kind 6 naming <clinit>");
        expectCfe(build("X", 71, 8, "method", "m", "()V"),
                "Bad constructor name", "kind 8 naming m");
        expectCfe(build("X", 71, 8, "imethod", "<init>", "()V"),
                "(not a method)", "kind 8 with InterfaceMethodref");

        // Positive controls.
        expectLoads(build("X", 71, 1, "field", "f", "I"), "kind 1 Fieldref");
        expectLoads(build("X", 71, 9, "imethod", "run", "()V"), "kind 9 InterfaceMethodref");
        expectLoads(build("X", 71, 8, "method", "<init>", "()V"), "kind 8 <init>");

        // JDK-27 actual behavior: kind 9 with InterfaceMethodref named <init>
        // or <clinit> is accepted at load time, although JVMS 4.4.8 says the
        // name must not be <init> or <clinit> for reference_kind 9.
        expectLoads(build("X", 71, 9, "imethod", "<init>", "()V"),
                "JDK-27 accepts kind 9 InterfaceMethodref <init> (spec divergence)");
        expectLoads(build("X", 71, 9, "imethod", "<clinit>", "()V"),
                "JDK-27 accepts kind 9 InterfaceMethodref <clinit> (spec divergence)");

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
