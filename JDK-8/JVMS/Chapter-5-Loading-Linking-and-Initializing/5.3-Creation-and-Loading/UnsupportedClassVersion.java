/*
 * @test
 * @summary JVMS 5.3.5: deriving a class from a well-formed class file whose
 *          major version is higher than the JVM supports is rejected with
 *          UnsupportedClassVersionError (a ClassFormatError subclass, not a
 *          plain ClassFormatError).
 * @run main UnsupportedClassVersion
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class UnsupportedClassVersion {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // A complete, well-formed class file: public class <name> extends Object
    // with a single <init>()V.  Only the major_version is caller-controlled,
    // so the version check is the sole reason for rejection.
    static byte[] build(String name, int major) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, major);
        u2(d, 10);
        utf8(d, name);                 // 1
        u1(d, 7); u2(d, 1);            // 2 Class #1
        utf8(d, "java/lang/Object");   // 3
        u1(d, 7); u2(d, 3);            // 4 Class #3
        utf8(d, "<init>");             // 5
        utf8(d, "()V");                // 6
        utf8(d, "Code");               // 7
        u1(d, 12); u2(d, 5); u2(d, 6); // 8 NameAndType #5 #6
        u1(d, 10); u2(d, 4); u2(d, 8); // 9 Methodref #4 #8
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0); u2(d, 0); u2(d, 1);
        u2(d, 0x0001); u2(d, 5); u2(d, 6); u2(d, 1);
        u2(d, 7); u4(d, 17); u2(d, 1); u2(d, 1); u4(d, 5);
        d.write(new byte[] { 0x2A, (byte) 0xB7, 0x00, 0x09, (byte) 0xB1 });
        u2(d, 0); u2(d, 0);
        u2(d, 0);
        return o.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("toonew");
        try {

        Files.write(dir.resolve("TooNew.class"), build("TooNew", 99));

        boolean threw = false;
        Throwable err = null;
        try (URLClassLoader cl = new URLClassLoader(
                new URL[]{dir.toUri().toURL()}, null)) {
            Class.forName("TooNew", true, cl);
        } catch (Throwable t) {
            threw = true;
            err = t;
        }
        check(threw, "too-high major version must be rejected");
        check(err instanceof UnsupportedClassVersionError,
                "rejected with UnsupportedClassVersionError (got: " + err + ")");
        check(err instanceof ClassFormatError,
                "UnsupportedClassVersionError is a ClassFormatError (got: " + err + ")");
        check(err.getClass() != ClassFormatError.class,
                "not a plain ClassFormatError (got: " + err.getClass().getName() + ")");

        System.out.println("PASS (" + passed + " assertions)");

        } finally {

            deleteRecursively(dir);

        }
    }

    static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (java.util.stream.Stream<Path> s = Files.walk(p)) {
            s.sorted(java.util.Comparator.reverseOrder())
             .forEach(x -> { try { Files.deleteIfExists(x); } catch (Exception ignore) { } });
        } catch (Exception ignore) { }
    }
}
