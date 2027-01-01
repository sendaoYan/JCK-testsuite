/*
 * @test
 * @summary JVMS 4.1: class file version -- magic 0xCAFEBABE, supported major/minor range (major 71 accepted; major 45..55 allow any minor; major 56..71 require minor 0 or 65535; too-high/too-low/invalid-minor/preview-disabled rejected with UnsupportedClassVersionError)
 * @run main ClassVersionTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class ClassVersionTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    static Class<?> load(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("cls");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                return Class.forName(name, true, cl);
            }
        } finally {
            deleteRecursively(dir);
        }
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        try { load(name, b); return null; } catch (Throwable t) { return t; }
    }

    // A legal minimal class file: an empty public class "X" extending Object,
    // with the requested major/minor version. Unlike a truncated header, this is
    // structurally valid, so the JVM's verdict is about the version alone.
    static byte[] minimalClass(int major, int minor) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE);            // magic
        u2(d, minor); u2(d, major);        // version
        u2(d, 5);                          // constant_pool_count (entries 1..4)
        utf8(d, "java/lang/Object");       // #1 Utf8
        u1(d, 7); u2(d, 1);                // #2 Class -> #1 (super_class)
        utf8(d, "X");                      // #3 Utf8
        u1(d, 7); u2(d, 3);                // #4 Class -> #3 (this_class)
        u2(d, 0x0021);                     // access_flags: ACC_PUBLIC | ACC_SUPER
        u2(d, 4);                          // this_class
        u2(d, 2);                          // super_class
        u2(d, 0);                          // interfaces_count
        u2(d, 0);                          // fields_count
        u2(d, 0);                          // methods_count
        u2(d, 0);                          // attributes_count
        return o.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        byte[] self;
        InputStream in = ClassVersionTest.class.getResourceAsStream("ClassVersionTest.class");
        self = readAll(in);

        DataInputStream r = new DataInputStream(new java.io.ByteArrayInputStream(self));
        int magic = r.readInt(); int minor = r.readUnsignedShort(); int major = r.readUnsignedShort();
        check(magic == 0xCAFEBABE, "magic == 0xCAFEBABE");
        check(minor == 0, "minor_version == 0");
        check(major == 71, "major_version == 71");

        // For major_version 45..55 the minor_version may be any value (JVMS 4.1),
        // so a legal 55.1 class loads successfully.
        Class<?> c = load("X", minimalClass(55, 1));
        check(c != null && "X".equals(c.getName()), "major 55 minor 1 (45..55 any minor) loads");

        // A class file whose major_version exceeds the JVM's supported range is
        // rejected with UnsupportedClassVersionError (JVMS 4.1 / 4.8).
        Throwable t1 = loadError("X", minimalClass(72, 0));
        check(t1 instanceof UnsupportedClassVersionError, "too-high major 72 -> UnsupportedClassVersionError: " + t1);

        // major_version < 45 is likewise an unsupported version.
        Throwable t2 = loadError("X", minimalClass(44, 0));
        check(t2 instanceof UnsupportedClassVersionError, "major 44 -> UnsupportedClassVersionError: " + t2);

        // For a class file with major_version 56 or above, minor_version must be 0
        // or 65535 (JVMS 4.1); any other minor is rejected.
        Throwable t3 = loadError("X", minimalClass(56, 1));
        check(t3 instanceof UnsupportedClassVersionError, "major 56 minor 1 -> UnsupportedClassVersionError: " + t3);
        Throwable t4 = loadError("X", minimalClass(71, 1));
        check(t4 instanceof UnsupportedClassVersionError, "major 71 minor 1 -> UnsupportedClassVersionError: " + t4);

        // 71.65535 depends on the preview features of the current release (JVMS
        // 1.5.1 / 4.1) and may be loaded only when preview features are enabled.
        Throwable t5 = loadError("X", minimalClass(71, 65535));
        check(t5 instanceof UnsupportedClassVersionError, "major 71 minor 65535 (current preview) -> UnsupportedClassVersionError: " + t5);

        // 70.65535 depends on the preview features of an older release and may not
        // be loaded regardless of whether preview features are enabled.
        Throwable t6 = loadError("X", minimalClass(70, 65535));
        check(t6 instanceof UnsupportedClassVersionError, "major 70 minor 65535 (older preview) -> UnsupportedClassVersionError: " + t6);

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
