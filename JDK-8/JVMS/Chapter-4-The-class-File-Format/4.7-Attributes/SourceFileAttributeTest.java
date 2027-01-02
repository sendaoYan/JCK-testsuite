/*
 * @test
 * @summary JVMS 4.7.10: a class has at most one SourceFile attribute whose
 *          attribute_length is 2 and whose sourcefile_index names a
 *          CONSTANT_Utf8 holding the source file name; the JVM uses it for
 *          stack trace file names.  Duplicate attributes, wrong length and a
 *          non-Utf8 sourcefile_index are rejected with ClassFormatError.
 * @run main SourceFileAttributeTest
 */

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class SourceFileAttributeTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // Returns {sourcefile_index, sourceFileUtf8} from the SourceFile attribute
    // of the given class file, or null if absent.
    static Object[] ownSourceFile(byte[] bytes) throws Exception {
        DataInputStream d = new DataInputStream(new ByteArrayInputStream(bytes));
        d.readInt(); d.readUnsignedShort(); d.readUnsignedShort();
        int cpCount = d.readUnsignedShort();
        String[] utf = new String[cpCount];
        for (int i = 1; i < cpCount; i++) {
            int tag = d.readUnsignedByte();
            if (tag == 1) utf[i] = d.readUTF();
            else if (tag == 3 || tag == 4) d.readInt();
            else if (tag == 5 || tag == 6) { d.readLong(); i++; }
            else if (tag == 7 || tag == 8 || tag == 16 || tag == 19 || tag == 20) d.readUnsignedShort();
            else if (tag == 9 || tag == 10 || tag == 11 || tag == 12 || tag == 17 || tag == 18) {
                d.readUnsignedShort(); d.readUnsignedShort();
            } else if (tag == 15) { d.readUnsignedByte(); d.readUnsignedShort(); }
            else throw new AssertionError("unknown cp tag " + tag);
        }
        d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
        int ifaces = d.readUnsignedShort();
        for (int i = 0; i < ifaces; i++) d.readUnsignedShort();
        int fields = d.readUnsignedShort();
        for (int i = 0; i < fields; i++) {
            d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            for (int j = 0; j < ac; j++) { d.readUnsignedShort(); d.skipBytes(d.readInt()); }
        }
        int methods = d.readUnsignedShort();
        for (int i = 0; i < methods; i++) {
            d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            for (int j = 0; j < ac; j++) { d.readUnsignedShort(); d.skipBytes(d.readInt()); }
        }
        int ac = d.readUnsignedShort();
        Object[] found = null;
        for (int i = 0; i < ac; i++) {
            String name = utf[d.readUnsignedShort()];
            int len = d.readInt();
            if ("SourceFile".equals(name)) {
                check(found == null, "at most one SourceFile attribute");
                int idx = d.readUnsignedShort();
                check(len == 2, "SourceFile attribute_length == 2, got " + len);
                found = new Object[]{ idx, utf[idx] };
            } else {
                d.skipBytes(len);
            }
        }
        return found;
    }

    // mode: "ok", "two", "len3", "intIdx".
    static byte[] build(String mode) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 8);
        utf8(d, "X");                 // #1
        u1(d, 7); u2(d, 1);           // #2
        utf8(d, "java/lang/Object");  // #3
        u1(d, 7); u2(d, 3);           // #4
        utf8(d, "SourceFile");        // #5
        utf8(d, "X.java");            // #6
        u1(d, 3); d.writeInt(1);      // #7 Integer
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0);
        if (mode.equals("ok")) {
            u2(d, 1); u2(d, 5); u4(d, 2); u2(d, 6);
        } else if (mode.equals("two")) {
            u2(d, 2);
            u2(d, 5); u4(d, 2); u2(d, 6);
            u2(d, 5); u4(d, 2); u2(d, 6);
        } else if (mode.equals("len3")) {
            u2(d, 1); u2(d, 5); u4(d, 3); u2(d, 6); u1(d, 0);
        } else {
            u2(d, 1); u2(d, 5); u4(d, 2); u2(d, 7);
        }
        return o.toByteArray();
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("sf");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName(name, true, cl);
            }
            return null;
        } catch (Throwable t) {
            return t;
        } finally {
            deleteRecursively(dir);
        }
    }

    static void expectCfe(byte[] bytes, String msgPart, String what) throws Exception {
        Throwable t = loadError("X", bytes);
        check(t instanceof ClassFormatError, what + " -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    public static void main(String[] args) throws Exception {
        // Own class SourceFile attribute and stack trace file name.
        String fileName = new Throwable().getStackTrace()[0].getFileName();
        check("SourceFileAttributeTest.java".equals(fileName),
                "stack trace file name is SourceFileAttributeTest.java, got " + fileName);
        byte[] own;
        try (InputStream in = SourceFileAttributeTest.class
                .getResourceAsStream("SourceFileAttributeTest.class")) {
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] buf = new byte[4096]; int n;
            while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
            own = o.toByteArray();
        }
        Object[] sf = ownSourceFile(own);
        check(sf != null, "own class has SourceFile attribute");
        check("SourceFileAttributeTest.java".equals(sf[1]),
                "own SourceFile holds the source file name, got " + sf[1]);

        // Negative cases (JVMS 4.7.10).
        expectCfe(build("two"), "Multiple SourceFile attributes",
                "two SourceFile attributes");
        expectCfe(build("len3"), "Wrong SourceFile attribute length",
                "SourceFile attribute_length 3");
        expectCfe(build("intIdx"), "Invalid SourceFile attribute at constant pool index",
                "sourcefile_index -> CONSTANT_Integer");

        // Positive hand-built SourceFile.
        check(loadError("X", build("ok")) == null,
                "hand-built SourceFile class loads");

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
