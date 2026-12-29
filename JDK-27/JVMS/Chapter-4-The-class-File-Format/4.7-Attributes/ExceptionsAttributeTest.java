/*
 * @test
 * @summary JVMS 4.7.5: an Exceptions attribute whose entry does not name a class
 *          is rejected with ClassFormatError
 * @run main ExceptionsAttributeTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class ExceptionsAttributeTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("cls");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName(name, true, cl);
            }
            return null;
        } catch (Throwable t) { return t; } finally { deleteRecursively(dir); }
    }

    static byte[] build() throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 10);                                     // cp_count = 10
        u1(d, 7); u2(d, 2); utf8(d, "X");              // #1,#2
        u1(d, 7); u2(d, 4); utf8(d, "java/lang/Object"); // #3,#4
        utf8(d, "m");               // #5
        utf8(d, "()V");             // #6
        utf8(d, "Code");            // #7
        utf8(d, "Exceptions");      // #8
        utf8(d, "notAClass");       // #9 (a Utf8, not a Class)
        u2(d, 0x0021); u2(d, 1); u2(d, 3); u2(d, 0);
        u2(d, 0);                                    // fields_count
        u2(d, 1);                                    // methods_count = 1
        u2(d, 0x0009); u2(d, 5); u2(d, 6); u2(d, 2); // public static m()V + 2 attrs
        u2(d, 7); u4(d, 12 + 1); u2(d, 0); u2(d, 0); u4(d, 1); u1(d, 0xB1); u2(d, 0); u2(d, 0); // Code: return
        u2(d, 8); u4(d, 4); u2(d, 1); u2(d, 9);      // Exceptions attr: 1 entry -> #9 (Utf8, invalid)
        u2(d, 0);                                    // class attributes_count
        return o.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        Throwable t = loadError("X", build());
        check(t instanceof ClassFormatError, "Exceptions entry not a class rejected: " + t);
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
