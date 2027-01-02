/*
 * @test
 * @summary JVMS 4.7.7: a class has an EnclosingMethod attribute if and only
 *          if it is a local or anonymous class; attribute_length is 4;
 *          class_index names the enclosing class and method_index is 0 when
 *          the class is not immediately enclosed by a method (field or
 *          instance initializer) or a CONSTANT_NameAndType for the enclosing
 *          method.  Member and top-level classes have no EnclosingMethod.
 * @run main EnclosingMethodAttributeTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class EnclosingMethodAttributeTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static class Sample {
        Object fieldAnon = new Object() { };
        Object initLocal, initAnon;
        {
            class LocalInInit { }
            initLocal = new LocalInInit();
            initAnon = new Object() { };
        }
        Object localInInstance() { class LocalInst { } return new LocalInst(); }
        Object anonInInstance() { return new Object() { }; }
        static Object localInStatic() { class LocalStatic { } return new LocalStatic(); }
        static Object anonInStatic() { return new Object() { }; }
        static class Member { }
    }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // Minimal class-file reader that returns the class-level attributes as
    // pairs {name, payload bytes}.
    static Object[] classAttributes(Class<?> c) throws Exception {
        String res = c.getName().replace('.', '/') + ".class";
        byte[] b;
        try (InputStream in = c.getClassLoader().getResourceAsStream(res)) {
            if (in == null) throw new AssertionError("resource not found: " + res);
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] buf = new byte[4096]; int n;
            while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
            b = o.toByteArray();
        }
        DataInputStream d = new DataInputStream(new java.io.ByteArrayInputStream(b));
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
        Object[] out = new Object[ac * 2];
        for (int i = 0; i < ac; i++) {
            String name = utf[d.readUnsignedShort()];
            int len = d.readInt();
            byte[] payload = new byte[len];
            d.readFully(payload);
            out[i * 2] = name;
            out[i * 2 + 1] = payload;
        }
        return out;
    }

    static byte[] enclosingPayload(Class<?> c) throws Exception {
        Object[] attrs = classAttributes(c);
        for (int i = 0; i < attrs.length; i += 2) {
            if ("EnclosingMethod".equals(attrs[i])) return (byte[]) attrs[i + 1];
        }
        return null;
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("em");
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

    // Class X with a single EnclosingMethod attribute of the given length.
    static byte[] badEnclosingClass(int attrLen, int classIdx, int methodIdx) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 8);
        utf8(d, "X");                    // #1
        u1(d, 7); u2(d, 1);              // #2
        utf8(d, "java/lang/Object");     // #3
        u1(d, 7); u2(d, 3);              // #4
        utf8(d, "EnclosingMethod");      // #5
        utf8(d, "E");                    // #6
        u1(d, 7); u2(d, 6);              // #7
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0);
        u2(d, 1);
        u2(d, 5); u4(d, attrLen);
        if (attrLen == 3) {
            u2(d, classIdx == 0 ? 7 : classIdx); u1(d, 0);
        } else {
            u2(d, classIdx == 0 ? 7 : classIdx); u2(d, methodIdx);
        }
        return o.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        Sample s = new Sample();

        // Anonymous class in a field initializer: EnclosingMethod present
        // with method_index == 0.
        Class<?> fieldAnon = s.fieldAnon.getClass();
        check(fieldAnon.getEnclosingClass() == Sample.class,
                "field initializer anonymous class enclosing class is Sample");
        check(fieldAnon.getEnclosingMethod() == null,
                "field initializer anonymous class has no enclosing method");
        byte[] pField = enclosingPayload(fieldAnon);
        check(pField != null && pField.length == 4,
                "field initializer anonymous class carries EnclosingMethod of length 4");
        int pFieldMethod = ((pField[2] & 0xff) << 8) | (pField[3] & 0xff);
        check(pFieldMethod == 0, "field initializer EnclosingMethod method_index == 0, got " + pFieldMethod);

        // Local and anonymous classes in an instance initializer block.
        check(s.initLocal.getClass().getEnclosingClass() == Sample.class,
                "instance initializer local class enclosing class is Sample");
        check(s.initLocal.getClass().getEnclosingMethod() == null,
                "instance initializer local class has method_index 0");
        check(s.initAnon.getClass().getEnclosingMethod() == null,
                "instance initializer anonymous class has method_index 0");

        // Local and anonymous classes in instance/static methods: method_index != 0.
        Object[] inMethods = { s.localInInstance(), s.anonInInstance(),
                Sample.localInStatic(), Sample.anonInStatic() };
        String[] methodNames = { "localInInstance", "anonInInstance",
                "localInStatic", "anonInStatic" };
        for (int i = 0; i < inMethods.length; i++) {
            Class<?> c = inMethods[i].getClass();
            check(c.getEnclosingClass() == Sample.class,
                    c.getName() + " enclosing class is Sample");
            Method m = c.getEnclosingMethod();
            check(m != null && m.getName().equals(methodNames[i]),
                    c.getName() + " enclosing method is " + methodNames[i] + ", got " + m);
            byte[] p = enclosingPayload(c);
            check(p != null && p.length == 4,
                    c.getName() + " has EnclosingMethod of length 4");
            int methodIdx = ((p[2] & 0xff) << 8) | (p[3] & 0xff);
            check(methodIdx != 0, c.getName() + " EnclosingMethod method_index != 0");
        }

        // Member class: no EnclosingMethod attribute; getEnclosingMethod null.
        check(Sample.Member.class.getEnclosingMethod() == null,
                "member class getEnclosingMethod is null");
        check(Sample.Member.class.getEnclosingClass() == Sample.class,
                "member class getEnclosingClass is Sample");
        check(enclosingPayload(Sample.Member.class) == null,
                "member class has no EnclosingMethod attribute");

        // Top-level class: no EnclosingMethod, getEnclosingClass null.
        check(EnclosingMethodAttributeTest.class.getEnclosingMethod() == null,
                "top-level class getEnclosingMethod is null");
        check(EnclosingMethodAttributeTest.class.getEnclosingClass() == null,
                "top-level class getEnclosingClass is null");
        check(enclosingPayload(EnclosingMethodAttributeTest.class) == null,
                "top-level class has no EnclosingMethod attribute");

        // Negative: attribute_length 3 is malformed (JVMS 4.7.7 requires 4).
        Throwable t = loadError("X", badEnclosingClass(3, 7, 0));
        check(t instanceof ClassFormatError,
                "EnclosingMethod length 3 -> ClassFormatError, got " + t);
        if (t != null) System.out.println("length 3 rejected with: " + t.getMessage());

        // Negative: method_index must be 0 or CONSTANT_NameAndType.
        Throwable t2 = loadError("X", badEnclosingClass(4, 7, 2));
        check(t2 instanceof ClassFormatError,
                "method_index -> CONSTANT_Class -> ClassFormatError, got " + t2);
        check(t2 != null && t2.getMessage() != null
                && t2.getMessage().contains("Invalid or out-of-bounds method index"),
                "bad method_index message, got: " + (t2 == null ? null : t2.getMessage()));

        // Positive: method_index 0 loads.
        check(loadError("X", badEnclosingClass(4, 7, 0)) == null,
                "hand-built EnclosingMethod with method_index 0 loads");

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
