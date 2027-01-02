/*
 * @test
 * @summary JVMS 4.11: interfaces_count is a u2 and a class may directly
 *          implement 1000 distinct interfaces; the local variable index is a
 *          16-bit value, so with max_locals = 65535 the wide iload of index
 *          65534 verifies and executes while index 65535 is rejected with
 *          VerifyError (Local variable table overflow).
 * @run main SuperInterfacesAndLocalIndexTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class SuperInterfacesAndLocalIndexTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // Minimal public abstract interface extending java/lang/Object.
    static byte[] interfaceClass(String name) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 5);
        utf8(d, name);                    // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        u2(d, 0x0601); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    // Class X implements n distinct interfaces ifc/I0..ifc/I(n-1).
    static byte[] classWithInterfaces(int n) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 71);
        u2(d, 5 + 2 * n);
        utf8(d, "X");                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        for (int i = 0; i < n; i++) {
            utf8(d, "ifc/I" + i);         // #5+2i
            u1(d, 7); u2(d, 5 + 2 * i);   // #6+2i
        }
        u2(d, 0x0021); u2(d, 2); u2(d, 4);
        u2(d, n);
        for (int i = 0; i < n; i++) u2(d, 6 + 2 * i);
        u2(d, 0); u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    // Class X with static int m() containing the given code.
    static byte[] methodClass(byte[] code, int maxStack, int maxLocals) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 71);
        u2(d, 8);
        utf8(d, "X");                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "m");                     // #5
        utf8(d, "()I");                   // #6
        utf8(d, "Code");                  // #7
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0); u2(d, 0); u2(d, 1);
        u2(d, 0x0009); u2(d, 5); u2(d, 6); u2(d, 1);
        u2(d, 7); u4(d, 12 + code.length);
        u2(d, maxStack); u2(d, maxLocals);
        u4(d, code.length); d.write(code);
        u2(d, 0); u2(d, 0);
        u2(d, 0);
        return o.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        // Positive: 1000 direct superinterfaces.
        Path dir = Files.createTempDirectory("ifc");
        try {
            Path ifcDir = dir.resolve("ifc");
            Files.createDirectories(ifcDir);
            for (int i = 0; i < 1000; i++) {
                Files.write(ifcDir.resolve("I" + i + ".class"), interfaceClass("ifc/I" + i));
            }
            Files.write(dir.resolve("X.class"), classWithInterfaces(1000));
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class<?> c = Class.forName("X", true, cl);
                check(c.getInterfaces().length == 1000, "1000 direct interfaces, got "
                        + c.getInterfaces().length);
                check(c.getInterfaces()[0].getName().equals("ifc.I0")
                                && c.getInterfaces()[999].getName().equals("ifc.I999"),
                        "first and last interface names");
            }
        } finally { deleteRecursively(dir); }

        // Positive: wide istore/iload of local 65534 with max_locals 65535.
        byte[] goodCode = new byte[]{0x03,
                (byte) 0xC4, 0x36, (byte) 0xFF, (byte) 0xFE,
                (byte) 0xC4, 0x15, (byte) 0xFF, (byte) 0xFE,
                (byte) 0xAC};
        Path dir2 = Files.createTempDirectory("loc");
        try {
            Files.write(dir2.resolve("X.class"), methodClass(goodCode, 1, 65535));
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir2.toUri().toURL()}, null)) {
                Class<?> c = Class.forName("X", true, cl);
                check(c.getMethod("m").invoke(null).equals(0), "wide iload 65534 executes");
            }
        } finally { deleteRecursively(dir2); }

        // Negative: wide iload 65535 exceeds max_locals - 1.
        byte[] badCode = new byte[]{(byte) 0xC4, 0x15, (byte) 0xFF, (byte) 0xFF, (byte) 0xAC};
        Path dir3 = Files.createTempDirectory("loc");
        try {
            Files.write(dir3.resolve("X.class"), methodClass(badCode, 1, 65535));
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir3.toUri().toURL()}, null)) {
                Class.forName("X", true, cl);
                check(false, "wide iload 65535 was not rejected");
            } catch (VerifyError e) {
                check(e.getMessage() != null
                                && e.getMessage().contains("Local variable table overflow"),
                        "wide iload 65535 message, got: " + e.getMessage());
            }
        } finally { deleteRecursively(dir3); }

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
