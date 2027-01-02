/*
 * @test
 * @summary JVMS 4.4.7: modified UTF-8 in CONSTANT_Utf8 — an overlong 3-byte
 *          encoding of U+0000 (0xE0 0x80 0x80) is malformed and rejected with
 *          ClassFormatError, while the 2-byte encoding 0xC0 0x80 (the only valid
 *          form of U+0000) is accepted: a complete class file carrying it in a
 *          CONSTANT_Utf8 entry loads without error.
 * @run main Utf8Mutf8EncodingTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Utf8Mutf8EncodingTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }

    // Builds a complete, otherwise-valid class file named X whose extra,
    // unreferenced CONSTANT_Utf8 entry #5 carries the given raw bytes.  The
    // class name is the valid ASCII "X" so this_class matches the file name
    // and a successful load proves the raw bytes were accepted as MUTF-8.
    // cp: #1 Class->#2, #2 Utf8("X"), #3 Class->#4, #4 Utf8("java/lang/Object"),
    // #5 Utf8(raw bytes).
    static byte[] buildClass(byte[] rawUtf8) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        u4(d, 0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 6);                                   // cp_count = 6 (5 entries)
        u1(d, 7); u2(d, 2);                         // #1 CONSTANT_Class -> #2
        u1(d, 1); u2(d, 1); d.write('X');           // #2 CONSTANT_Utf8 "X"
        u1(d, 7); u2(d, 4);                         // #3 CONSTANT_Class -> #4
        byte[] obj = "java/lang/Object".getBytes("US-ASCII");
        u1(d, 1); u2(d, obj.length); d.write(obj);  // #4 CONSTANT_Utf8
        u1(d, 1); u2(d, rawUtf8.length); d.write(rawUtf8); // #5 CONSTANT_Utf8 (probe)
        u2(d, 0x0021);                              // ACC_PUBLIC | ACC_SUPER
        u2(d, 1); u2(d, 3);                         // this_class, super_class
        u2(d, 0); u2(d, 0); u2(d, 0); u2(d, 0);     // interfaces/fields/methods/attributes counts
        return o.toByteArray();
    }

    static Throwable loadError(byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("cls");
        try {
            Files.write(dir.resolve("X.class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName("X", true, cl);
            }
            return null;
        } catch (Throwable t) {
            return t;
        } finally {
            Files.deleteIfExists(dir.resolve("X.class"));
            Files.deleteIfExists(dir);
        }
    }

    public static void main(String[] args) throws Exception {
        // Negative: 0xE0 0x80 0x80 is an overlong 3-byte encoding of U+0000. The
        // 3-byte form in modified UTF-8 may only encode U+0800..U+FFFF (JVMS 4.4.7),
        // so this sequence is malformed and must be rejected.
        Throwable t = loadError(buildClass(new byte[]{(byte) 0xE0, (byte) 0x80, (byte) 0x80}));
        check(t instanceof ClassFormatError, "overlong MUTF-8 encoding rejected: " + t);

        // Positive control: 0xC0 0x80 is the VALID modified UTF-8 encoding of U+0000
        // (JVMS 4.4.7 encodes the null code point as this two-byte pair). It must be
        // accepted and the class must load cleanly.
        Throwable ok = loadError(buildClass(new byte[]{(byte) 0xC0, (byte) 0x80}));
        check(ok == null, "U+0000 (0xC0 0x80) is valid MUTF-8 and the class must load, got: " + ok);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
