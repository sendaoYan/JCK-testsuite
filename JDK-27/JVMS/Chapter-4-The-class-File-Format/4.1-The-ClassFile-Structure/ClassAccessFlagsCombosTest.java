/*
 * @test
 * @summary JVMS 4.1: class access_flags rules -- an interface must also be
 *          ACC_ABSTRACT and must not set ACC_FINAL, ACC_SUPER, ACC_ENUM or
 *          ACC_MODULE; a non-interface must not set both ACC_FINAL and
 *          ACC_ABSTRACT nor ACC_ANNOTATION; reserved bits are ignored.
 * @run main ClassAccessFlagsCombosTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class ClassAccessFlagsCombosTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static byte[] build(int access) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 5);
        u1(d, 7); u2(d, 2); utf8(d, "X");
        u1(d, 7); u2(d, 4); utf8(d, "java/lang/Object");
        u2(d, access); u2(d, 1); u2(d, 3); u2(d, 0); u2(d, 0); u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("caf");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName(name, true, cl);
            }
            return null;
        } catch (Throwable t) { return t; } finally { deleteRecursively(dir); }
    }

    static void expectCfe(int flags, String what) throws Exception {
        Throwable t = loadError("X", build(flags));
        check(t instanceof ClassFormatError,
                what + " (0x" + Integer.toHexString(flags) + ") -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null
                && t.getMessage().contains("Illegal class modifiers"),
                what + " message names Illegal class modifiers, got: "
                + (t == null ? null : t.getMessage()));
    }

    static void expectLoads(int flags, String what) throws Exception {
        Throwable t = loadError("X", build(flags));
        check(t == null, what + " (0x" + Integer.toHexString(flags) + ") loads, got " + t);
    }

    public static void main(String[] args) throws Exception {
        int PUB = 0x0001, FIN = 0x0010, SUPER = 0x0020,
            IFACE = 0x0200, ABS = 0x0400, SYNTH = 0x1000, ANNOT = 0x2000,
            ENUM = 0x4000, MODULE = 0x8000;

        // Interface rules (JVMS 4.1).
        expectCfe(IFACE, "interface without ACC_ABSTRACT");
        expectCfe(IFACE | ABS | FIN, "interface with ACC_FINAL");
        expectCfe(IFACE | ABS | SUPER, "interface with ACC_SUPER");
        expectCfe(IFACE | ABS | ENUM, "interface with ACC_ENUM");
        expectCfe(IFACE | MODULE, "interface with ACC_MODULE");
        expectCfe(IFACE | SUPER, "interface with ACC_SUPER and without ACC_ABSTRACT");

        // Non-interface rules (JVMS 4.1).
        expectCfe(FIN | ABS, "non-interface FINAL+ABSTRACT");
        expectCfe(PUB | SUPER | FIN | ABS, "public class FINAL+ABSTRACT");
        expectCfe(ANNOT, "ACC_ANNOTATION without ACC_INTERFACE");
        expectCfe(PUB | SUPER | ANNOT, "class with ACC_ANNOTATION");

        // Positive controls.
        expectLoads(PUB | SUPER, "ordinary public class");
        expectLoads(PUB | IFACE | ABS, "ordinary interface");
        expectLoads(PUB | IFACE | ABS | ANNOT, "annotation interface");

        // Reserved bits in access_flags are ignored (JVMS 4.1). Bits 0x0800
        // and 0x0002 are not assigned in Table 4.1-B; 0x8000 is ACC_MODULE in
        // Java SE 27 and therefore is not a reserved bit.
        expectLoads(PUB | SUPER | 0x0800, "class with reserved bit 0x0800");
        expectLoads(PUB | SUPER | 0x0002, "class with reserved bit 0x0002");
        expectLoads(PUB | ABS | SUPER | 0x0800, "abstract class with reserved bit 0x0800");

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
