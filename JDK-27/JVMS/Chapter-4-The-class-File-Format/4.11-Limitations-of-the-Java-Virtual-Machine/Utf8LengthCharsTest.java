/*
 * @test
 * @summary JVMS 4.11 (with 4.4.7): the CONSTANT_Utf8_info length bound of
 *          65535 is measured in encoded bytes, not characters, and the
 *          modified UTF-8 must still decode cleanly: a method name of 32767
 *          two-byte 'e-acute' characters plus 'a' (65535 bytes, 32768 chars)
 *          loads and reflects the full name, while 65535 bytes ending in a
 *          truncated two-byte sequence are rejected with ClassFormatError.
 * @run main Utf8LengthCharsTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Utf8LengthCharsTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // CP: #1 Utf8 cls, #2 Class cls, #3 Utf8 Object, #4 Class Object,
    // #5 Utf8 <init>, #6 Utf8 ()V, #7 Utf8 Code, #8 Utf8 rawName (raw bytes),
    // #9 NameAndType <init>:()V, #10 Methodref Object.<init>.
    static byte[] build(String cls, byte[] rawName) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 71);
        u2(d, 11);
        utf8(d, cls);                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "<init>");                // #5
        utf8(d, "()V");                   // #6
        utf8(d, "Code");                  // #7
        u1(d, 1); u2(d, rawName.length); d.write(rawName); // #8
        u1(d, 12); u2(d, 5); u2(d, 6);    // #9 NameAndType
        u1(d, 10); u2(d, 4); u2(d, 9);    // #10 Methodref Object.<init>
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0);
        u2(d, 2);
        // public <init>()V with Code: aload_0; invokespecial Object.<init>; return
        u2(d, 0x0001); u2(d, 5); u2(d, 6); u2(d, 1);
        u2(d, 7); u4(d, 17); u2(d, 1); u2(d, 1); u4(d, 5);
        d.write(new byte[]{0x2A, (byte) 0xB7, 0, 10, (byte) 0xB1});
        u2(d, 0); u2(d, 0);
        // public abstract <rawName>()V
        u2(d, 0x0401); u2(d, 8); u2(d, 6); u2(d, 0);
        u2(d, 0);
        return o.toByteArray();
    }

    static Class<?> load(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("utf8len");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                return Class.forName(name, true, cl);
            }
        } finally { deleteRecursively(dir); }
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        try { load(name, b); return null; } catch (Throwable t) { return t; }
    }

    public static void main(String[] args) throws Exception {
        // Positive: 32767 * 2 + 1 = 65535 bytes encoding 32768 characters.
        byte[] name = new byte[65535];
        for (int i = 0; i < 32767; i++) {
            name[2 * i] = (byte) 0xC3;
            name[2 * i + 1] = (byte) 0xA9;   // U+00E9
        }
        name[65534] = (byte) 'a';
        Class<?> c = load("TwoByteName", build("TwoByteName", name));
        java.lang.reflect.Method[] ms = c.getDeclaredMethods();
        check(ms.length == 1, "one method declared");
        String reflected = ms[0].getName();
        check(reflected.length() == 32768, "name has 32768 chars, got " + reflected.length());
        check(reflected.charAt(0) == '\u00e9' && reflected.charAt(32766) == '\u00e9'
                        && reflected.charAt(32767) == 'a',
                "name characters round-trip");

        // Negative: 32767 * 2 = 65534 bytes followed by a lone 0xC3 lead byte.
        byte[] truncated = new byte[65535];
        for (int i = 0; i < 32767; i++) {
            truncated[2 * i] = (byte) 0xC3;
            truncated[2 * i + 1] = (byte) 0xA9;
        }
        truncated[65534] = (byte) 0xC3;
        Throwable t = loadError("TruncatedName", build("TruncatedName", truncated));
        check(t instanceof ClassFormatError, "truncated UTF-8 -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null
                        && t.getMessage().contains("Illegal UTF8 string in constant pool"),
                "truncated UTF-8 message, got: " + (t == null ? null : t.getMessage()));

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
