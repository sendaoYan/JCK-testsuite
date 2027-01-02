/*
 * @test
 * @summary JVMS 4.3.3: a method descriptor encodes the parameter types and
 *          return type of a method.  The class file's method_info entries for
 *          f and g carry the exact descriptor strings, and a hand-written class
 *          with descriptor (IDLjava/lang/Thread;)Ljava/lang/Object; is parsed by
 *          the JVM into the matching reflection types.
 * @run main Descriptors
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.MethodModel;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Descriptors {
    public static String f(int a, long b, Object c) { return "x"; }
    public int g(double d, String[] s) { return 0; }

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

    // A minimal abstract class with a single abstract method whose descriptor
    // exercises I, D, an object parameter and an Object return type.
    static byte[] sampleClass(String name, String desc) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 7);
        utf8(d, name);                       // #1
        u1(d, 7); u2(d, 1);                  // #2 Class #1
        utf8(d, "java/lang/Object");         // #3
        u1(d, 7); u2(d, 3);                  // #4 Class #3
        utf8(d, "m");                        // #5
        utf8(d, desc);                       // #6
        u2(d, 0x0421); u2(d, 2); u2(d, 4); u2(d, 0); // public abstract super
        u2(d, 0);                            // fields_count
        u2(d, 1);                            // methods_count
        u2(d, 0x0401); u2(d, 5); u2(d, 6); u2(d, 0); // public abstract m
        u2(d, 0);                            // class attributes_count
        return o.toByteArray();
    }

    static Class<?> load(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("desc");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                return Class.forName(name, true, cl);
            }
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
        // Read the descriptor strings directly from this class file.
        byte[] self;
        try (InputStream in = Descriptors.class.getResourceAsStream("Descriptors.class")) {
            self = readAll(in);
        }
        ClassModel cm = ClassFile.of().parse(self);
        boolean sawF = false, sawG = false;
        for (MethodModel m : cm.methods()) {
            String name = m.methodName().stringValue();
            if (name.equals("f")) {
                sawF = true;
                if (!"(IJLjava/lang/Object;)Ljava/lang/String;"
                        .equals(m.methodType().stringValue()))
                    throw new AssertionError("f descriptor: " + m.methodType().stringValue());
            } else if (name.equals("g")) {
                sawG = true;
                if (!"(D[Ljava/lang/String;)I".equals(m.methodType().stringValue()))
                    throw new AssertionError("g descriptor: " + m.methodType().stringValue());
            }
        }
        if (!sawF || !sawG) throw new AssertionError("methods f/g not found");

        // Reflection exposes the same types the descriptor encodes.
        Method m = Descriptors.class.getMethod("f", int.class, long.class, Object.class);
        if (m.getReturnType() != String.class) throw new AssertionError("return type");
        Class<?>[] params = m.getParameterTypes();
        if (params.length != 3
            || params[0] != int.class
            || params[1] != long.class
            || params[2] != Object.class)
            throw new AssertionError("parameter types");

        // Hand-written descriptor (IDLjava/lang/Thread;)Ljava/lang/Object;.
        String desc = "(IDLjava/lang/Thread;)Ljava/lang/Object;";
        Class<?> c = load("DescSample", sampleClass("DescSample", desc));
        Method hm = null;
        for (Method x : c.getDeclaredMethods())
            if (x.getName().equals("m")) hm = x;
        if (hm == null) throw new AssertionError("method m not found");
        Class<?>[] hp = hm.getParameterTypes();
        if (hm.getReturnType() != Object.class
                || hp.length != 3
                || hp[0] != int.class
                || hp[1] != double.class
                || hp[2] != Thread.class)
            throw new AssertionError("hand-written descriptor parsed incorrectly");

        System.out.println("PASS");
    }
}
