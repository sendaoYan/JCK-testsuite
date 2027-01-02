/*
 * @test
 * @summary JVMS 4.4.7: modified UTF-8 in CONSTANT_Utf8 -- a byte may not be
 *          0x00 and may not lie in 0xF0..0xFF, only the 1-, 2- and 3-byte
 *          forms are recognized (so a lone continuation byte, a truncated
 *          sequence and an overlong 2-byte form are malformed), while the
 *          two-byte form C0 80 encodes U+0000 and a supplementary character
 *          is encoded as two 3-byte surrogate sequences; malformed strings
 *          are rejected with ClassFormatError.
 * @run main Utf8Mutf8RulesTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Utf8Mutf8RulesTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }

    // Complete class X whose unreferenced CONSTANT_Utf8 #5 holds raw bytes.
    // cp: #1 Class->#2, #2 Utf8("X"), #3 Class->#4, #4 Utf8("java/lang/Object"),
    // #5 Utf8(raw).
    static byte[] buildClass(byte[] raw) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 6);
        u1(d, 7); u2(d, 2);                         // #1 CONSTANT_Class -> #2
        u1(d, 1); u2(d, 1); d.write('X');           // #2 CONSTANT_Utf8 "X"
        u1(d, 7); u2(d, 4);                         // #3 CONSTANT_Class -> #4
        byte[] obj = "java/lang/Object".getBytes("US-ASCII");
        u1(d, 1); u2(d, obj.length); d.write(obj);  // #4 CONSTANT_Utf8
        u1(d, 1); u2(d, raw.length); d.write(raw);  // #5 probe
        u2(d, 0x0021); u2(d, 1); u2(d, 3);
        u2(d, 0); u2(d, 0); u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    static Throwable loadError(byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("utf");
        try {
            Files.write(dir.resolve("X.class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName("X", true, cl);
            }
            return null;
        } catch (Throwable t) {
            return t;
        } finally {
            deleteRecursively(dir);
        }
    }

    static void expectBad(byte[] raw, String what) throws Exception {
        Throwable t = loadError(buildClass(raw));
        check(t instanceof ClassFormatError, what + " -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null
                && t.getMessage().contains("Illegal UTF8 string in constant pool"),
                what + " message names Illegal UTF8 string, got: "
                + (t == null ? null : t.getMessage()));
    }

    public static void main(String[] args) throws Exception {
        // Malformed MUTF-8 forms (JVMS 4.4.7).
        expectBad(new byte[]{0x00}, "raw 0x00 byte");
        expectBad(new byte[]{(byte) 0xF0, (byte) 0x9F, (byte) 0x98, (byte) 0x80},
                "4-byte sequence 0xF0 0x9F 0x98 0x80");
        expectBad(new byte[]{(byte) 0xC2}, "truncated 2-byte sequence C2");
        expectBad(new byte[]{(byte) 0x80}, "lone continuation byte 80");
        expectBad(new byte[]{(byte) 0xC1, (byte) 0x81}, "overlong 2-byte C1 81");

        // Positive controls: U+0000 as C0 80 and a supplementary character as
        // two 3-byte surrogate encodings are valid modified UTF-8.
        Throwable ok1 = loadError(buildClass(new byte[]{(byte) 0xC0, (byte) 0x80}));
        check(ok1 == null, "C0 80 (U+0000) loads, got " + ok1);
        Throwable ok2 = loadError(buildClass(new byte[]{
                (byte) 0xED, (byte) 0xA0, (byte) 0xBD,
                (byte) 0xED, (byte) 0xB8, (byte) 0x80}));
        check(ok2 == null, "surrogate pair for U+1F600 loads, got " + ok2);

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
