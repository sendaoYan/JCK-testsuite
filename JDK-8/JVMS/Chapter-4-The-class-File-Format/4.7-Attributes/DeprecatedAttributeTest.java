/*
 * @test
 * @summary JVMS 4.7.15: the Deprecated attribute is an optional attribute
 *          with attribute_length 0 that may appear on a class, field or
 *          method; javac emits it for javadoc deprecated tags without the
 *          Deprecated annotation, and it does not make the annotation
 *          visible to reflection (JDK-8 reflection has no isDeprecated();
 *          the attribute is checked from the class file).  A nonzero length
 *          is rejected with ClassFormatError.
 * @run main DeprecatedAttributeTest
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
import java.util.ArrayList;
import java.util.List;

/** @deprecated use something else */
class DepDocSample {
    /** @deprecated field */
    static int field;
    /** @deprecated method */
    static void method() { }
}

public class DeprecatedAttributeTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static byte[] resource(Class<?> c) throws Exception {
        String res = c.getName().replace('.', '/') + ".class";
        try (InputStream in = c.getClassLoader().getResourceAsStream(res)) {
            if (in == null) throw new AssertionError("resource not found: " + res);
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] buf = new byte[4096]; int n;
            while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
            return o.toByteArray();
        }
    }

    // Returns lists of attribute names at class, field and method level.
    static List<List<String>> attrNames(byte[] bytes) throws Exception {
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
        List<String> clsAttrs = new ArrayList<String>();
        List<String> fldAttrs = new ArrayList<String>();
        List<String> mthAttrs = new ArrayList<String>();
        int fields = d.readUnsignedShort();
        for (int i = 0; i < fields; i++) {
            d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            for (int j = 0; j < ac; j++) {
                int ni = d.readUnsignedShort();
                int len = d.readInt();
                d.skipBytes(len);
                fldAttrs.add(utf[ni]);
            }
        }
        int methods = d.readUnsignedShort();
        for (int i = 0; i < methods; i++) {
            d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            for (int j = 0; j < ac; j++) {
                int ni = d.readUnsignedShort();
                int len = d.readInt();
                d.skipBytes(len);
                mthAttrs.add(utf[ni]);
            }
        }
        int ac = d.readUnsignedShort();
        for (int i = 0; i < ac; i++) {
            int ni = d.readUnsignedShort();
            int len = d.readInt();
            d.skipBytes(len);
            clsAttrs.add(utf[ni]);
        }
        List<List<String>> out = new ArrayList<List<String>>();
        out.add(clsAttrs); out.add(fldAttrs); out.add(mthAttrs);
        return out;
    }

    // len < 0 means the Deprecated attribute is absent.
    static byte[] build(String cls, int clsLen, int fieldLen, int methodLen) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 11);
        utf8(d, cls);                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "Deprecated");            // #5
        utf8(d, "f");                     // #6
        utf8(d, "I");                     // #7
        utf8(d, "m");                     // #8
        utf8(d, "()V");                   // #9
        utf8(d, "Code");                  // #10
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 1);
        u2(d, 0x0009); u2(d, 6); u2(d, 7); u2(d, fieldLen < 0 ? 0 : 1);
        if (fieldLen >= 0) {
            u2(d, 5); u4(d, fieldLen);
            for (int i = 0; i < fieldLen; i++) u1(d, 0);
        }
        u2(d, 1);
        u2(d, 0x0009); u2(d, 8); u2(d, 9); u2(d, methodLen < 0 ? 1 : 2);
        u2(d, 10); u4(d, 13); u2(d, 0); u2(d, 0); u4(d, 1); u1(d, 0xB1);
        u2(d, 0); u2(d, 0);
        if (methodLen >= 0) {
            u2(d, 5); u4(d, methodLen);
            for (int i = 0; i < methodLen; i++) u1(d, 0);
        }
        u2(d, clsLen < 0 ? 0 : 1);
        if (clsLen >= 0) {
            u2(d, 5); u4(d, clsLen);
            for (int i = 0; i < clsLen; i++) u1(d, 0);
        }
        return o.toByteArray();
    }

    static Class<?> load(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("dep");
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

    static void expectCfe(byte[] bytes, String msgPart, String what) throws Exception {
        Throwable t = loadError("X", bytes);
        check(t instanceof ClassFormatError, what + " -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    public static void main(String[] args) throws Exception {
        // javac emits Deprecated attributes for javadoc @deprecated tags, but
        // no @Deprecated annotation is present.
        List<List<String>> attrs = attrNames(resource(DepDocSample.class));
        check(attrs.get(0).contains("Deprecated"),
                "DepDocSample class has Deprecated attribute");
        check(attrs.get(1).contains("Deprecated"),
                "DepDocSample.field has Deprecated attribute");
        check(attrs.get(2).contains("Deprecated"),
                "DepDocSample.method has Deprecated attribute");

        Class<?> doc = Class.forName("DepDocSample");
        check(!doc.isAnnotationPresent(Deprecated.class)
                && doc.getAnnotation(Deprecated.class) == null,
                "javadoc @deprecated does not produce @Deprecated annotation on class");
        check(!doc.getDeclaredField("field").isAnnotationPresent(Deprecated.class),
                "javadoc @deprecated does not produce annotation on field");
        check(!doc.getDeclaredMethod("method").isAnnotationPresent(Deprecated.class),
                "javadoc @deprecated does not produce annotation on method");

        // Hand-built class carrying Deprecated attributes of length 0.
        byte[] okBytes = build("DepOK", 0, 0, 0);
        Class<?> ok = load("DepOK", okBytes);
        List<List<String>> okAttrs = attrNames(okBytes);
        check(okAttrs.get(0).contains("Deprecated")
                && okAttrs.get(1).contains("Deprecated")
                && okAttrs.get(2).contains("Deprecated"),
                "hand-built class/field/method carry Deprecated attributes");
        check(!ok.isAnnotationPresent(Deprecated.class),
                "Deprecated attribute alone does not create @Deprecated annotation");
        check(ok.getDeclaredMethod("m").invoke(null) == null,
                "method with Deprecated attribute still executes");

        // attribute_length must be zero.
        expectCfe(build("X", 1, -1, -1),
                "Invalid Deprecated classfile attribute length 1",
                "Deprecated class attribute length 1");
        expectCfe(build("X", -1, 1, -1),
                "Invalid Deprecated field attribute length 1",
                "Deprecated field attribute length 1");
        expectCfe(build("X", -1, -1, 1),
                "Invalid Deprecated method attribute length 1",
                "Deprecated method attribute length 1");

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
