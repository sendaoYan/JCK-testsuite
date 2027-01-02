/*
 * @test
 * @summary JVMS 4.6: method_info structures record a method's access flags and
 *          descriptor.  The class file's method_info entries carry the
 *          expected flags_mask and method descriptor, and illegal flag
 *          combinations for abstract methods, instance initialization methods,
 *          class initialization methods and interface methods are rejected
 *          with ClassFormatError.
 * @run main MethodsTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.MethodModel;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class MethodsTest {
    public static int pub(int a, String b) { return a + b.length(); }
    private void priv() { }
    protected void prot() { }
    void pack() { }
    static void stat() { }
    final void fin() { }
    synchronized void sync() { }
    static native void nat();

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

    // Minimal class with one method of the given flags/name/descriptor,
    // optionally carrying a Code attribute whose code is just return.
    static byte[] methodClass(int clsFlags, int mFlags, String name, String desc,
                              boolean withCode, int maxLocals) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 8);
        utf8(d, "M");                         // #1
        u1(d, 7); u2(d, 1);                   // #2 Class #1
        utf8(d, "java/lang/Object");          // #3
        u1(d, 7); u2(d, 3);                   // #4 Class #3
        utf8(d, name);                        // #5
        utf8(d, desc);                        // #6
        utf8(d, "Code");                      // #7
        u2(d, clsFlags); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0);                             // fields_count
        u2(d, 1);                             // methods_count
        u2(d, mFlags); u2(d, 5); u2(d, 6); u2(d, withCode ? 1 : 0);
        if (withCode) {
            u2(d, 7); u4(d, 13); u2(d, 0); u2(d, maxLocals); u4(d, 1);
            u1(d, 0xB1);                      // return
            u2(d, 0); u2(d, 0);               // exception table, sub-attributes
        }
        u2(d, 0);                             // class attributes_count
        return o.toByteArray();
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("mth");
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
        try (InputStream in = MethodsTest.class.getResourceAsStream("MethodsTest.class")) {
            self = readAll(in);
        }
        ClassModel cm = ClassFile.of().parse(self);
        Map<String, MethodModel> methods = new HashMap<>();
        for (MethodModel m : cm.methods()) {
            if (!m.methodName().stringValue().startsWith("<"))
                methods.put(m.methodName().stringValue(), m);
        }

        require(methods, "pub", 0x0009, "(ILjava/lang/String;)I");
        require(methods, "priv", 0x0002, "()V");
        require(methods, "prot", 0x0004, "()V");
        require(methods, "pack", 0x0000, "()V");
        require(methods, "stat", 0x0008, "()V");
        require(methods, "fin", 0x0010, "()V");
        require(methods, "sync", 0x0020, "()V");
        require(methods, "nat", 0x0108, "()V");

        int PUB = 0x0001, PRIV = 0x0002, PROT = 0x0004, STAT = 0x0008,
            FIN = 0x0010, SYNC = 0x0020, NAT = 0x0100, ABS = 0x0400;
        int CLS = 0x0021, ABS_CLS = 0x0421, IFACE = 0x0601;

        // Abstract methods must not be private/static/final/synchronized/native.
        int[] absBad = {ABS | PRIV, ABS | STAT, ABS | FIN, ABS | NAT, ABS | SYNC};
        for (int f : absBad) {
            expectCfe(methodClass(ABS_CLS, f, "m", "()V", false, 0),
                    "illegal modifiers", "abstract method flags 0x" + Integer.toHexString(f));
        }
        // Abstract/native method must not carry a Code attribute.
        expectCfe(methodClass(ABS_CLS, ABS | PUB, "m", "()V", true, 1),
                "Code attribute", "abstract method with Code");
        // At most one of PUBLIC/PRIVATE/PROTECTED.
        for (int f : new int[]{PUB | PRIV, PUB | PROT, PRIV | PROT}) {
            expectCfe(methodClass(CLS, f, "m", "()V", true, 1),
                    "illegal modifiers", "method with multiple access flags 0x"
                    + Integer.toHexString(f));
        }
        // Instance initialization methods: restricted flags and ()V signature.
        for (int f : new int[]{STAT, FIN, SYNC}) {
            expectCfe(methodClass(CLS, f, "<init>", "()V", true, 1),
                    "illegal modifiers", "<init> flags 0x" + Integer.toHexString(f));
        }
        expectCfe(methodClass(CLS, PUB, "<init>", "()I", true, 1),
                "illegal signature", "<init> with non-void return type");
        // Class initialization methods: static (>=51) and ()V.
        expectCfe(methodClass(CLS, STAT, "<clinit>", "(I)V", true, 1),
                "illegal signature", "<clinit> with parameters");
        expectCfe(methodClass(CLS, 0, "<clinit>", "()V", true, 0),
                "not static", "<clinit> without ACC_STATIC");
        check(loadError("M", methodClass(CLS, STAT, "<clinit>", "()V", true, 0)) == null,
                "static <clinit>()V loads");

        // Interface methods must not be protected/final/synchronized/native.
        for (int f : new int[]{0x0000, PROT, FIN, SYNC, NAT}) {
            expectCfe(methodClass(IFACE, f, "m", "()V", true, 1),
                    "illegal modifiers", "interface method flags 0x"
                    + Integer.toHexString(f));
        }
        expectCfe(methodClass(IFACE, ABS, "m", "()V", false, 0),
                "illegal modifiers", "interface abstract method without PUBLIC/PRIVATE");
        check(loadError("M", methodClass(IFACE, PUB | ABS, "m", "()V", false, 0)) == null,
                "public abstract interface method loads");
        check(loadError("M", methodClass(IFACE, PUB | STAT, "m", "()V", true, 0)) == null,
                "public static interface method with Code loads");
        check(loadError("M", methodClass(IFACE, PRIV, "m", "()V", true, 1)) == null,
                "private interface method with Code loads");
        check(loadError("M", methodClass(ABS_CLS, PUB | ABS, "m", "()V", false, 0)) == null,
                "public abstract class method loads");

        System.out.println("PASS (" + passed + " assertions)");
    }

    static void require(Map<String, MethodModel> methods, String name, int flags, String desc) {
        MethodModel m = methods.get(name);
        check(m != null, "method " + name + " present");
        check(m.flags().flagsMask() == flags,
                name + " flags 0x" + Integer.toHexString(m.flags().flagsMask())
                + " expected 0x" + Integer.toHexString(flags));
        check(desc.equals(m.methodType().stringValue()),
                name + " descriptor " + m.methodType().stringValue() + " expected " + desc);
    }

    static void expectCfe(byte[] bytes, String msgPart, String what) throws Exception {
        Throwable t = loadError("M", bytes);
        check(t instanceof ClassFormatError, what + " -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }
}
