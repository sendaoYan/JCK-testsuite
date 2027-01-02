/*
 * @test
 * @summary JVMS 4.5: field_info structures record a field's access flags and
 *          descriptor.  The class file's field_info entries carry the expected
 *          flags_mask and field descriptor, and illegal flag combinations
 *          (multiple access flags, FINAL+VOLATILE, non-conforming interface
 *          fields) are rejected with ClassFormatError.
 * @run main FieldsTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.FieldModel;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class FieldsTest {
    public static final int PUB = 1;
    private int priv;
    protected int prot;
    int pack;
    static int stat;
    final int fin = 0;
    volatile int vol;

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

    // Minimal class with one field f of type I and the given flags.
    static byte[] fieldClass(int clsFlags, int fieldFlags) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 7);
        utf8(d, "F");                         // #1
        u1(d, 7); u2(d, 1);                   // #2 Class #1
        utf8(d, "java/lang/Object");          // #3
        u1(d, 7); u2(d, 3);                   // #4 Class #3
        utf8(d, "f");                         // #5
        utf8(d, "I");                         // #6
        u2(d, clsFlags); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 1);                             // fields_count
        u2(d, fieldFlags); u2(d, 5); u2(d, 6); u2(d, 0);
        u2(d, 0); u2(d, 0);                   // methods, attributes
        return o.toByteArray();
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("fld");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName(name, true, cl);
                return null;
            }
        } catch (Throwable t) {
            return t;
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

    public static void main(String[] args) throws Exception {
        byte[] self;
        try (InputStream in = FieldsTest.class.getResourceAsStream("FieldsTest.class")) {
            self = readAll(in);
        }
        ClassModel cm = ClassFile.of().parse(self);
        Map<String, FieldModel> fields = new HashMap<>();
        for (FieldModel f : cm.fields()) fields.put(f.fieldName().stringValue(), f);

        require(fields, "PUB", 0x0019, "I");   // public static final int
        require(fields, "priv", 0x0002, "I");
        require(fields, "prot", 0x0004, "I");
        require(fields, "pack", 0x0000, "I");
        require(fields, "stat", 0x0008, "I");
        require(fields, "fin", 0x0010, "I");
        require(fields, "vol", 0x0040, "I");

        // Illegal field flag combinations (JVMS 4.5).
        expectCfe(fieldClass(0x0021, 0x0003), "Illegal field modifiers",
                "field with PUBLIC|PRIVATE");
        expectCfe(fieldClass(0x0021, 0x0050), "Illegal field modifiers",
                "field with FINAL|VOLATILE");
        expectCfe(fieldClass(0x0021, 0x0005), "Illegal field modifiers",
                "field with PUBLIC|PROTECTED");

        // Interface fields must be PUBLIC|STATIC|FINAL (optionally SYNTHETIC).
        expectCfe(fieldClass(0x0601, 0x1010), "Illegal field modifiers",
                "interface field missing PUBLIC|STATIC");
        expectCfe(fieldClass(0x0601, 0x001d), "Illegal field modifiers",
                "interface field with PROTECTED");
        expectCfe(fieldClass(0x0601, 0x0059), "Illegal field modifiers",
                "interface field with VOLATILE");
        check(loadError("F", fieldClass(0x0601, 0x0019)) == null,
                "interface field PUBLIC|STATIC|FINAL loads");
        check(loadError("F", fieldClass(0x0601, 0x1019)) == null,
                "interface field PUBLIC|STATIC|FINAL|SYNTHETIC loads");

        System.out.println("PASS (" + passed + " assertions)");
    }

    static void require(Map<String, FieldModel> fields, String name, int flags, String desc) {
        FieldModel f = fields.get(name);
        check(f != null, "field " + name + " present");
        check(f.flags().flagsMask() == flags,
                name + " flags 0x" + Integer.toHexString(f.flags().flagsMask())
                + " expected 0x" + Integer.toHexString(flags));
        check(desc.equals(f.fieldType().stringValue()),
                name + " descriptor " + f.fieldType().stringValue() + " expected " + desc);
    }

    static void expectCfe(byte[] bytes, String msgPart, String what) throws Exception {
        Throwable t = loadError("F", bytes);
        check(t instanceof ClassFormatError, what + " -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }
}
