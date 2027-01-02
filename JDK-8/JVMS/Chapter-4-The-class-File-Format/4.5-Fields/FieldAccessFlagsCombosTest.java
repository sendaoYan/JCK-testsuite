/*
 * @test
 * @summary JVMS 4.5: a field of a class may have at most one of ACC_PUBLIC,
 *          ACC_PRIVATE, ACC_PROTECTED and must not be both ACC_FINAL and
 *          ACC_VOLATILE; a field of an interface must have
 *          ACC_PUBLIC|ACC_STATIC|ACC_FINAL, may have ACC_SYNTHETIC, and no
 *          other flags; reserved bits are ignored.
 * @run main FieldAccessFlagsCombosTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class FieldAccessFlagsCombosTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static byte[] build(int clsFlags, int fieldFlags) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 7);
        utf8(d, "F");                 // #1
        u1(d, 7); u2(d, 1);           // #2
        utf8(d, "java/lang/Object");  // #3
        u1(d, 7); u2(d, 3);           // #4
        utf8(d, "f");                 // #5
        utf8(d, "I");                 // #6
        u2(d, clsFlags); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 1);
        u2(d, fieldFlags); u2(d, 5); u2(d, 6); u2(d, 0);
        u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("ffc");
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

    static void expectCfe(int clsFlags, int fieldFlags, String what) throws Exception {
        Throwable t = loadError("F", build(clsFlags, fieldFlags));
        check(t instanceof ClassFormatError,
                what + " (0x" + Integer.toHexString(fieldFlags) + ") -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null
                && t.getMessage().contains("Illegal field modifiers"),
                what + " message names Illegal field modifiers, got: "
                + (t == null ? null : t.getMessage()));
    }

    static void expectLoads(int clsFlags, int fieldFlags, String what) throws Exception {
        Throwable t = loadError("F", build(clsFlags, fieldFlags));
        check(t == null, what + " (0x" + Integer.toHexString(fieldFlags) + ") loads, got " + t);
    }

    public static void main(String[] args) throws Exception {
        int CLS = 0x0021, IFACE = 0x0601;
        int PUB = 0x0001, PRIV = 0x0002, PROT = 0x0004, STAT = 0x0008,
            FIN = 0x0010, VOL = 0x0040, SYNTH = 0x1000, ENUM = 0x4000;

        // At most one of PUBLIC/PRIVATE/PROTECTED.
        expectCfe(CLS, PUB | PRIV, "class field PUBLIC|PRIVATE");
        expectCfe(CLS, PUB | PROT, "class field PUBLIC|PROTECTED");
        expectCfe(CLS, PRIV | PROT, "class field PRIVATE|PROTECTED");
        expectCfe(CLS, PUB | PRIV | PROT, "class field PUBLIC|PRIVATE|PROTECTED");
        // Not both FINAL and VOLATILE.
        expectCfe(CLS, FIN | VOL, "class field FINAL|VOLATILE");

        // Interface field rules: PUBLIC|STATIC|FINAL, optionally SYNTHETIC.
        expectCfe(IFACE, 0x0000, "interface field with no flags");
        expectCfe(IFACE, 0x0019 & ~PUB, "interface field missing PUBLIC");
        expectCfe(IFACE, 0x0019 & ~STAT, "interface field missing STATIC");
        expectCfe(IFACE, 0x0019 & ~FIN, "interface field missing FINAL");
        expectCfe(IFACE, PUB | STAT | FIN | PROT, "interface field with PROTECTED");
        expectCfe(IFACE, PUB | STAT | FIN | VOL, "interface field with VOLATILE");
        expectCfe(IFACE, PUB | STAT | FIN | ENUM, "interface field with ENUM");

        // Positive controls.
        expectLoads(CLS, PUB | STAT | FIN, "class field PUBLIC|STATIC|FINAL");
        expectLoads(CLS, PUB | STAT | FIN | ENUM, "class field with ENUM");
        expectLoads(IFACE, PUB | STAT | FIN, "interface field PUBLIC|STATIC|FINAL");
        expectLoads(IFACE, PUB | STAT | FIN | SYNTH, "interface field with SYNTHETIC");

        // Reserved bits are ignored.
        expectLoads(CLS, PUB | STAT | FIN | 0x8000, "class field reserved bit 0x8000");
        expectLoads(CLS, PUB | STAT | FIN | 0x0800, "class field reserved bit 0x0800");
        expectLoads(CLS, PUB | STAT | FIN | 0x0020, "class field reserved bit 0x0020");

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
