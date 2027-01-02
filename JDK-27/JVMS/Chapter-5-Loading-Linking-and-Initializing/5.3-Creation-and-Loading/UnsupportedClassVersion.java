/*
 * @test
 * @summary JVMS 5.3.5: deriving a class from a well-formed class file whose
 *          major version is higher or lower than the JVM supports is rejected
 *          with UnsupportedClassVersionError.  Only the major_version bytes of
 *          a valid minimal class file are changed, so the version check is the
 *          sole variable.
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

    // A minimal but well-formed class: public class <name> extends Object
    // with a single <init>()V.  Only the name and version vary.
    static byte[] build(String name, int minor, int major) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, minor); u2(d, major);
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

    // Attempts to load name from bytes in a fresh loader; returns the thrown
    // Throwable or null on success.
    static Throwable load(String name, byte[] bytes) throws Exception {
        Path dir = Files.createTempDirectory("ucv");
        try {
            Files.write(dir.resolve(name + ".class"), bytes);
            try (URLClassLoader cl = new URLClassLoader(
                    new URL[]{ dir.toUri().toURL() }, null)) {
                Class.forName(name, true, cl);
                return null;
            } catch (Throwable t) {
                return t;
            }
        } finally {
            deleteRecursively(dir);
        }
    }

    static void expectRejected(String name, byte[] bytes, String msg) throws Exception {
        Throwable t = load(name, bytes);
        check(t instanceof UnsupportedClassVersionError,
                msg + " (got " + (t == null ? "no error" : t.getClass().getName()) + ")");
    }

    public static void main(String[] args) throws Exception {
        int selfMajor = Runtime.version().feature() + 44; // 71 on JDK 27
        byte[] valid = build("Candidate", 0, selfMajor);

        // Positive control: the same structure at a supported version loads.
        Throwable ok = load("Candidate", valid);
        check(ok == null, "well-formed class at supported major version loads"
                + (ok == null ? "" : " (got " + ok + ")"));

        // Only major_version (bytes 6-7) changes; minor stays 0.
        byte[] tooNew = valid.clone();
        tooNew[6] = 0; tooNew[7] = 99;
        expectRejected("Candidate", tooNew,
                "too-high major version 99 rejected with UnsupportedClassVersionError");

        byte[] tooOld = valid.clone();
        tooOld[6] = 0; tooOld[7] = 44;
        expectRejected("Candidate", tooOld,
                "too-old major version 44 rejected with UnsupportedClassVersionError");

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
