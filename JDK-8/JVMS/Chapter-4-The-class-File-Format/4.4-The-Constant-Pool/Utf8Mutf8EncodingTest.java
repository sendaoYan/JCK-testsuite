/*
 * @test
 * @summary JVMS 4.4.7: modified UTF-8 in CONSTANT_Utf8 — an overlong 3-byte
 *          encoding of U+0000 (0xE0 0x80 0x80) is malformed and rejected with
 *          ClassFormatError, while the 2-byte encoding 0xC0 0x80 (the only valid
 *          form of U+0000) is accepted.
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

    // Builds a complete, otherwise-valid class file whose class-name CONSTANT_Utf8
    // carries the given raw bytes. cp: #1 Class->#2, #2 Utf8(name), #3 Class->#4,
    // #4 Utf8("java/lang/Object").
    static byte[] buildClass(byte[] nameBytes) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        u4(d, 0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 5);                                   // cp_count = 5 (4 entries)
        u1(d, 7); u2(d, 2);                         // #1 CONSTANT_Class -> #2
        u1(d, 1); u2(d, nameBytes.length); d.write(nameBytes); // #2 CONSTANT_Utf8 (name)
        u1(d, 7); u2(d, 4);                         // #3 CONSTANT_Class -> #4
        byte[] obj = "java/lang/Object".getBytes("US-ASCII");
        u1(d, 1); u2(d, obj.length); d.write(obj);  // #4 CONSTANT_Utf8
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
        // (JVMS 4.4.7 encodes the null code point as this two-byte pair). It must not
        // be rejected as an illegal UTF-8 string.
        Throwable ok = loadError(buildClass(new byte[]{(byte) 0xC0, (byte) 0x80}));
        check(!(ok instanceof ClassFormatError), "U+0000 (0xC0 0x80) is valid MUTF-8 and must parse, got: " + ok);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
