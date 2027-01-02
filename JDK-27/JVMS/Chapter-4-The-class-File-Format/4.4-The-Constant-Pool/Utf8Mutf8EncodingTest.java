/*
 * @test
 * @summary JVMS 4.4.7: modified UTF-8 in CONSTANT_Utf8 — the 2-byte encoding
 *          0xC0 0x80 is the only valid encoding of U+0000 and decodes to the
 *          null character; overlong 3-byte U+0000 (0xE0 0x80 0x80), raw 0x00,
 *          0xF0-0xFF leading bytes, truncated 0xC0 and bad continuation
 *          0xC3 0x28 are malformed and rejected with ClassFormatError.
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
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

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

    // Builds a class with a public static final String field s whose
    // ConstantValue is a CONSTANT_String referencing a CONSTANT_Utf8 with the
    // given raw bytes.
    static byte[] buildStringClass(String cls, byte[] valueBytes) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        u4(d, 0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 10);
        u1(d, 7); u2(d, 2);                           // #1 Class -> #2
        utf8(d, cls);                                 // #2 Utf8
        u1(d, 7); u2(d, 4);                           // #3 Class -> #4
        utf8(d, "java/lang/Object");                  // #4 Utf8
        utf8(d, "s");                                 // #5 Utf8 field name
        utf8(d, "Ljava/lang/String;");                // #6 Utf8 field descriptor
        utf8(d, "ConstantValue");                     // #7 Utf8 attribute name
        u1(d, 1); u2(d, valueBytes.length); d.write(valueBytes); // #8 Utf8 value
        u1(d, 8); u2(d, 8);                           // #9 String -> #8
        u2(d, 0x0021); u2(d, 1); u2(d, 3); u2(d, 0);
        u2(d, 1);                                     // fields_count
        u2(d, 0x0019); u2(d, 5); u2(d, 6); u2(d, 1);  // public static final s
        u2(d, 7); u4(d, 2); u2(d, 9);                 // ConstantValue #9
        u2(d, 0); u2(d, 0);                           // methods, attributes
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

    static String hex(byte[] b) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < b.length; i++) {
            if (i > 0) sb.append(' ');
            sb.append(String.format("%02X", b[i] & 0xFF));
        }
        return sb.append(']').toString();
    }

    public static void main(String[] args) throws Exception {
        // Positive control: an ordinary ASCII string in CONSTANT_String loads.
        Class<?> ascii = load("U0000",
                buildStringClass("U0000", "abc".getBytes("US-ASCII")));
        check("abc".equals(ascii.getField("s").get(null)), "ASCII String constant loads");

        // Positive: 0xC0 0x80 is the VALID modified UTF-8 encoding of U+0000
        // (JVMS 4.4.7 encodes the null code point as this two-byte pair). It is
        // referenced from a CONSTANT_String and decodes to a one-char String.
        Class<?> c = load("U0000",
                buildStringClass("U0000", new byte[]{(byte) 0xC0, (byte) 0x80}));
        String s = (String) c.getField("s").get(null);
        check(s != null && s.length() == 1 && s.charAt(0) == '\u0000',
                "0xC0 0x80 decodes to U+0000, got " + (s == null ? null : s.length()));

        // Negative: malformed MUTF-8 sequences are rejected with
        // ClassFormatError naming the illegal UTF8 string.
        byte[][] bads = {
            {0x00},                                             // raw NUL byte
            {(byte) 0xC3, 0x28},                                // bad continuation byte
            {(byte) 0xC0},                                      // truncated 2-byte form
            {(byte) 0xE0, (byte) 0x80, (byte) 0x80},            // overlong 3-byte U+0000
            {(byte) 0xF0, (byte) 0x9F, (byte) 0x98, (byte) 0x80} // 4-byte UTF-8 (forbidden)
        };
        for (byte[] bad : bads) {
            Throwable t = loadError("X", buildClass(bad));
            check(t instanceof ClassFormatError,
                    "malformed MUTF-8 " + hex(bad) + " -> ClassFormatError, got " + t);
            check(t != null && t.getMessage() != null
                    && t.getMessage().contains("Illegal UTF8 string"),
                    "message names Illegal UTF8 string: "
                    + (t == null ? null : t.getMessage()));
        }

        // Every leading byte 0xF0..0xFF is illegal in modified UTF-8.
        for (int lead = 0xF0; lead <= 0xFF; lead++) {
            byte[] bad = {(byte) lead, (byte) 0x80, (byte) 0x80, (byte) 0x80};
            Throwable t = loadError("X", buildClass(bad));
            check(t instanceof ClassFormatError,
                    "leading byte 0x" + Integer.toHexString(lead)
                    + " rejected with ClassFormatError, got " + t);
        }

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
