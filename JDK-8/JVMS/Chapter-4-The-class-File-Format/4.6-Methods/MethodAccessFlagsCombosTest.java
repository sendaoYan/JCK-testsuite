/*
 * @test
 * @summary JVMS 4.6: a method may have at most one of ACC_PUBLIC,
 *          ACC_PRIVATE, ACC_PROTECTED; an abstract method must not be
 *          PRIVATE, STATIC, FINAL, SYNCHRONIZED, NATIVE or STRICT; interface
 *          methods at version < 52.0 must be PUBLIC|ABSTRACT, and at 52.0 or
 *          above must have exactly one of PUBLIC/PRIVATE and must not be
 *          PROTECTED, FINAL, SYNCHRONIZED or NATIVE; reserved bits ignored.
 * @run main MethodAccessFlagsCombosTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class MethodAccessFlagsCombosTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // CP: #1 Utf8 M, #2 Class M, #3 Utf8 Object, #4 Class Object,
    // #5 Utf8 m, #6 Utf8 "()V", #7 Utf8 "Code".
    static byte[] build(int clsFlags, int version, int mFlags,
                        String name, String desc, boolean code, int maxLocals) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, version);
        u2(d, 8);
        utf8(d, "M");                 // #1
        u1(d, 7); u2(d, 1);           // #2
        utf8(d, "java/lang/Object");  // #3
        u1(d, 7); u2(d, 3);           // #4
        utf8(d, name);                // #5
        utf8(d, desc);                // #6
        utf8(d, "Code");              // #7
        u2(d, clsFlags); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0);
        u2(d, 1);
        u2(d, mFlags); u2(d, 5); u2(d, 6); u2(d, code ? 1 : 0);
        if (code) {
            u2(d, 7); d.writeInt(13); u2(d, 0); u2(d, maxLocals); d.writeInt(1); u1(d, 0xB1);
            u2(d, 0); u2(d, 0);
        }
        u2(d, 0);
        return o.toByteArray();
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("mfc");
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
        Throwable t = loadError("M", bytes);
        check(t instanceof ClassFormatError, what + " -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    static void expectLoads(byte[] bytes, String what) throws Exception {
        Throwable t = loadError("M", bytes);
        check(t == null, what + " loads, got " + t);
    }

    public static void main(String[] args) throws Exception {
        int PUB = 0x0001, PRIV = 0x0002, PROT = 0x0004, STAT = 0x0008,
            FIN = 0x0010, SYNC = 0x0020, NAT = 0x0100, ABS = 0x0400,
            STRICT = 0x0800, SYNTH = 0x1000;
        int CLS = 0x0021, ABS_CLS = 0x0421, IFACE = 0x0601;

        // At most one of PUBLIC/PRIVATE/PROTECTED.
        expectCfe(build(CLS, 52, PUB | PRIV, "m", "()V", true, 1),
                "illegal modifiers", "method PUBLIC|PRIVATE");
        expectCfe(build(CLS, 52, PUB | PROT, "m", "()V", true, 1),
                "illegal modifiers", "method PUBLIC|PROTECTED");
        expectCfe(build(CLS, 52, PRIV | PROT, "m", "()V", true, 1),
                "illegal modifiers", "method PRIVATE|PROTECTED");
        expectCfe(build(CLS, 52, PUB | PRIV | PROT, "m", "()V", true, 1),
                "illegal modifiers", "method PUBLIC|PRIVATE|PROTECTED");

        // Abstract excludes PRIVATE/STATIC/FINAL/SYNCHRONIZED/NATIVE/STRICT.
        expectCfe(build(ABS_CLS, 52, ABS | PRIV, "m", "()V", false, 0),
                "illegal modifiers", "abstract|private");
        expectCfe(build(ABS_CLS, 52, ABS | STAT, "m", "()V", false, 0),
                "illegal modifiers", "abstract|static");
        expectCfe(build(ABS_CLS, 52, ABS | FIN, "m", "()V", false, 0),
                "illegal modifiers", "abstract|final");
        expectCfe(build(ABS_CLS, 52, ABS | SYNC, "m", "()V", false, 0),
                "illegal modifiers", "abstract|synchronized");
        expectCfe(build(ABS_CLS, 52, ABS | NAT, "m", "()V", false, 0),
                "illegal modifiers", "abstract|native");
        expectCfe(build(ABS_CLS, 52, ABS | STRICT, "m", "()V", false, 0),
                "illegal modifiers", "abstract|strict");

        // Interface methods at version < 52.0 require PUBLIC|ABSTRACT.
        expectCfe(build(IFACE, 51, PUB, "m", "()V", true, 1),
                "illegal modifiers", "51.0 interface public concrete method");
        expectCfe(build(IFACE, 51, 0x0000, "m", "()V", false, 0),
                "illegal modifiers", "51.0 interface method without flags");
        expectLoads(build(IFACE, 51, PUB | ABS, "m", "()V", false, 0),
                "51.0 interface public abstract method");

        // Interface methods at version >= 52.0: exactly one of PUBLIC/PRIVATE
        // and not PROTECTED/FINAL/SYNCHRONIZED/NATIVE.
        expectCfe(build(IFACE, 52, 0x0000, "m", "()V", false, 0),
                "illegal modifiers", "52.0 interface method without flags");
        expectCfe(build(IFACE, 52, ABS, "m", "()V", false, 0),
                "illegal modifiers", "52.0 interface abstract without PUBLIC");
        expectCfe(build(IFACE, 52, PROT, "m", "()V", true, 1),
                "illegal modifiers", "52.0 interface protected method");
        expectCfe(build(IFACE, 52, PUB | FIN, "m", "()V", true, 1),
                "illegal modifiers", "52.0 interface final method");
        expectCfe(build(IFACE, 52, PUB | NAT, "m", "()V", false, 0),
                "illegal modifiers", "52.0 interface native method");
        expectLoads(build(IFACE, 52, PUB, "m", "()V", true, 1),
                "52.0 interface public default method");
        expectLoads(build(IFACE, 52, PUB | STAT, "m", "()V", true, 0),
                "52.0 interface public static method");
        expectLoads(build(IFACE, 52, PUB | ABS, "m", "()V", false, 0),
                "52.0 interface public abstract method");

        // Positive controls.
        expectLoads(build(CLS, 52, PUB | STAT | FIN | SYNTH, "m", "()V", true, 0),
                "class method public static final synthetic");
        expectLoads(build(ABS_CLS, 52, PUB | ABS, "m", "()V", false, 0),
                "abstract class abstract method");
        // Reserved bit 0x8000 is ignored.
        expectLoads(build(CLS, 52, PUB | STAT | 0x8000, "m", "()V", true, 0),
                "method with reserved bit 0x8000");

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
