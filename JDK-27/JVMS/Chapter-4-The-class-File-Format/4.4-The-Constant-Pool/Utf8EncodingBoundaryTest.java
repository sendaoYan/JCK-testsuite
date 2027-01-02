/*
 * @test
 * @summary JVMS 4.4.7: CONSTANT_Utf8 bytes may not be 0x00 or in 0xF0..0xFF,
 *          only the 1-, 2- and 3-byte modified UTF-8 forms are recognized,
 *          length is the byte count, U+0000 is encoded C0 80, and supplementary
 *          characters use two 3-byte surrogate encodings.  Boundary code points
 *          U+0080, U+0800, U+FFFF and U+1F600 round-trip, and a maximum-length
 *          65535-byte CONSTANT_Utf8 is accepted.
 * @run main Utf8EncodingBoundaryTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Utf8EncodingBoundaryTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }

    static Class<?> load(String name, byte[] b, ClassLoader parent) throws Exception {
        Path dir = Files.createTempDirectory("utf");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, parent)) {
                return Class.forName(name, true, cl);
            }
        } finally { deleteRecursively(dir); }
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        try { load(name, b, null); return null; } catch (Throwable t) { return t; }
    }

    static byte[] nameClass(String cls, byte[] rawName) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        u4(d, 0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 5);
        u1(d, 7); u2(d, 2);                       // #1 Class #2
        u1(d, 1); u2(d, rawName.length); d.write(rawName); // #2 Utf8 raw
        u1(d, 7); u2(d, 4);                       // #3 Class #4
        byte[] obj = "java/lang/Object".getBytes("US-ASCII");
        u1(d, 1); u2(d, obj.length); d.write(obj); // #4 Utf8
        u2(d, 0x0021); u2(d, 1); u2(d, 3);
        u2(d, 0); u2(d, 0); u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    static byte[] stringClass(String cls, byte[] rawValue) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        u4(d, 0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 10);
        u1(d, 7); u2(d, 2);                       // #1 Class #2
        byte[] cn = cls.getBytes("UTF-8");
        u1(d, 1); u2(d, cn.length); d.write(cn);  // #2 Utf8 cls
        u1(d, 7); u2(d, 4);                       // #3 Class #4
        byte[] obj = "java/lang/Object".getBytes("US-ASCII");
        u1(d, 1); u2(d, obj.length); d.write(obj); // #4 Utf8
        byte[] fn = "s".getBytes("US-ASCII");
        u1(d, 1); u2(d, fn.length); d.write(fn);     // #5 Utf8 s
        byte[] fd = "Ljava/lang/String;".getBytes("US-ASCII");
        u1(d, 1); u2(d, fd.length); d.write(fd);     // #6 Utf8 descriptor
        byte[] cv = "ConstantValue".getBytes("US-ASCII");
        u1(d, 1); u2(d, cv.length); d.write(cv);     // #7 Utf8 ConstantValue
        u1(d, 1); u2(d, rawValue.length); d.write(rawValue); // #8 Utf8 value
        u1(d, 8); u2(d, 8);                       // #9 String #8
        u2(d, 0x0021); u2(d, 1); u2(d, 3); u2(d, 0);
        u2(d, 1);
        u2(d, 0x0019); u2(d, 5); u2(d, 6); u2(d, 1);
        u2(d, 7); u4(d, 2); u2(d, 9);
        u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    static String hex(byte[] b) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < b.length; i++) {
            if (i > 0) sb.append(' ');
            sb.append(String.format("%02X", b[i] & 0xFF));
        }
        return sb.append(']').toString();
    }

    static void expectBad(byte[] bad) throws Exception {
        Throwable t = loadError("X", nameClass("X", bad));
        check(t instanceof ClassFormatError, "bad MUTF-8 " + hex(bad) + " -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null
                && t.getMessage().contains("Illegal UTF8 string in constant pool"),
                "bad MUTF-8 " + hex(bad) + " message, got: " + (t == null ? null : t.getMessage()));
    }

    static void expectString(String cls, byte[] raw, String expected) throws Exception {
        Class<?> c = load(cls, stringClass(cls, raw), Utf8EncodingBoundaryTest.class.getClassLoader());
        String s = (String) c.getField("s").get(null);
        check(expected.equals(s), cls + " decodes to expected string, got length "
                + (s == null ? -1 : s.length()));
    }

    public static void main(String[] args) throws Exception {
        // Positive positive controls: ASCII.
        expectString("PAscii", "abc".getBytes("US-ASCII"), "abc");
        // Positive boundary code points.
        expectString("P80", new byte[]{(byte) 0xC2, (byte) 0x80}, "\u0080");
        expectString("P800", new byte[]{(byte) 0xE0, (byte) 0xA0, (byte) 0x80}, "\u0800");
        expectString("PFFFF", new byte[]{(byte) 0xEF, (byte) 0xBF, (byte) 0xBF}, "\uFFFF");
        expectString("PNull", new byte[]{(byte) 0xC0, (byte) 0x80}, "\u0000");
        expectString("PEmoji", new byte[]{(byte) 0xED, (byte) 0xA0, (byte) 0xBD,
                                         (byte) 0xED, (byte) 0xB8, (byte) 0x80},
                "\ud83d\ude00");

        // Malformed encodings (JVMS 4.4.7).
        expectBad(new byte[]{0x00});                                  // raw NUL byte
        expectBad(new byte[]{(byte) 0xFF});                          // 0xF0..0xFF
        expectBad(new byte[]{(byte) 0xA0});                          // lone continuation
        expectBad(new byte[]{(byte) 0xC3, 0x28});                    // bad continuation
        expectBad(new byte[]{(byte) 0xC0});                          // truncated 2-byte
        expectBad(new byte[]{(byte) 0xC2});                          // truncated 2-byte
        expectBad(new byte[]{(byte) 0xE0, (byte) 0xA0});             // truncated 3-byte
        expectBad(new byte[]{(byte) 0xF0, (byte) 0x80, (byte) 0x80, (byte) 0x80}); // 4-byte form

        // Maximum length: 65535 bytes = 21845 three-byte U+0800 characters.
        byte[] big = new byte[65535];
        for (int i = 0; i < 21845; i++) {
            big[i * 3] = (byte) 0xE0;
            big[i * 3 + 1] = (byte) 0xA0;
            big[i * 3 + 2] = (byte) 0x80;
        }
        Class<?> c = load("BigU", stringClass("BigU", big),
                Utf8EncodingBoundaryTest.class.getClassLoader());
        String s = (String) c.getField("s").get(null);
        check(s.length() == 21845, "65535-byte Utf8 decodes to 21845 chars, got " + s.length());
        check(s.charAt(0) == '\u0800' && s.charAt(21844) == '\u0800',
                "all characters are U+0800");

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
