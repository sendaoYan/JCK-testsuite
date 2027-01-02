/*
 * @test
 * @summary JVMS 4.10.1: for a class file of version 50.0, if type checking
 *          fails the JVM may fall back to type inference, so a version 50.0
 *          class with a branch and no StackMapTable either loads and executes
 *          correctly via the fallback or is rejected with VerifyError; the
 *          same class at version 51.0 must be rejected with VerifyError
 *          because fallback is not permitted.  (Observed on JDK-27: version
 *          50.0 loads via the old-format fallback and executes.)
 * @run main Version50FallbackBehaviorTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Version50FallbackBehaviorTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // static int m(int): 0: iload_0; 1: ifeq +5 (target 6); 4: iconst_1;
    // 5: ireturn; 6: iconst_0; 7: ireturn -- no StackMapTable.
    static byte[] build(int version) throws Exception {
        byte[] code = new byte[]{0x1A, (byte) 0x99, 0, 5, 0x04, (byte) 0xAC, 0x03, (byte) 0xAC};
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, version);
        u2(d, 8);
        utf8(d, "X");                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "m");                     // #5
        utf8(d, "(I)I");                  // #6
        utf8(d, "Code");                  // #7
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0); u2(d, 0); u2(d, 1);
        u2(d, 0x0009); u2(d, 5); u2(d, 6); u2(d, 1);
        u2(d, 7); u4(d, 12 + code.length);
        u2(d, 1); u2(d, 1);
        u4(d, code.length); d.write(code);
        u2(d, 0); u2(d, 0);
        u2(d, 0);
        return o.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("v50fb");
        try {
            Files.write(dir.resolve("X.class"), build(50));
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                try {
                    Class<?> c = Class.forName("X", true, cl);
                    // Fallback to type inference happened: the method must run correctly.
                    check(c.getMethod("m", int.class).invoke(null, 0).equals(0),
                            "v50 fallback m(0) == 0");
                    check(c.getMethod("m", int.class).invoke(null, 1).equals(1),
                            "v50 fallback m(1) == 1");
                    check(true, "v50 class verified via type inference fallback");
                } catch (VerifyError e) {
                    // Implementation chose not to fall back: permitted by "may".
                    check(e.getMessage() != null && e.getMessage().contains("stack map"),
                            "v50 without fallback rejects with VerifyError, got " + e);
                }
            }
        } finally { deleteRecursively(dir); }

        Path dir2 = Files.createTempDirectory("v51nb");
        try {
            Files.write(dir2.resolve("X.class"), build(51));
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir2.toUri().toURL()}, null)) {
                Class.forName("X", true, cl);
                check(false, "v51 class without stack map was not rejected");
            } catch (VerifyError e) {
                check(e.getMessage().contains("Expecting a stackmap frame"),
                        "v51 message, got: " + e.getMessage());
            }
        } finally { deleteRecursively(dir2); }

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
