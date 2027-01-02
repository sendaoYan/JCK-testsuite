/*
 * @test
 * @summary JVMS 4.11 / 4.9.1: the 255 array dimension limit is also enforced
 *          by the bytecode instructions -- multianewarray with dimensions 255
 *          on a 255-dimension array type verifies and creates the array, while
 *          dimensions 255 on a 254-dimension type is rejected; anewarray on a
 *          254-dimension type creates a 255-dimension array, and anewarray on
 *          a 255-dimension type would create 256 dimensions and is rejected
 *          with VerifyError.
 * @run main ArrayDimensionBytecodeTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class ArrayDimensionBytecodeTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static String dimsDesc(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append('[');
        return sb.append('I').toString();
    }

    // CP: #1 Utf8 X, #2 Class X, #3 Utf8 Object, #4 Class Object, #5 Utf8 m,
    // #6 Utf8 ()Ljava/lang/Object;, #7 Utf8 Code, #8 Utf8 arrayDesc,
    // #9 Class arrayDesc.  Method m()Ljava/lang/Object; runs the given code.
    static byte[] build(byte[] code, int maxStack, int arrayDims) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 71);
        u2(d, 10);
        utf8(d, "X");                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "m");                     // #5
        utf8(d, "()Ljava/lang/Object;");  // #6
        utf8(d, "Code");                  // #7
        utf8(d, dimsDesc(arrayDims));     // #8
        u1(d, 7); u2(d, 8);               // #9
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0); u2(d, 0); u2(d, 1);
        u2(d, 0x0009); u2(d, 5); u2(d, 6); u2(d, 1);
        u2(d, 7); u4(d, 12 + code.length);
        u2(d, maxStack); u2(d, 0);
        u4(d, code.length); d.write(code);
        u2(d, 0); u2(d, 0);
        u2(d, 0);
        return o.toByteArray();
    }

    // code: n x iconst_0; multianewarray #9, n; areturn
    static byte[] multi(int n) {
        byte[] c = new byte[n + 5];
        for (int i = 0; i < n; i++) c[i] = 0x03;
        c[n] = (byte) 0xC5; c[n + 1] = 0; c[n + 2] = 9;
        c[n + 3] = (byte) n; c[n + 4] = (byte) 0xB0;
        return c;
    }

    // code: iconst_0; anewarray #9; areturn
    static byte[] anew() {
        return new byte[]{0x03, (byte) 0xBD, 0, 9, (byte) 0xB0};
    }

    static Throwable loadError(byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("dims");
        try {
            Files.write(dir.resolve("X.class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName("X", true, cl);
            }
            return null;
        } catch (Throwable t) { return t; } finally { deleteRecursively(dir); }
    }

    static Object invokeM(byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("dimsrun");
        try {
            Files.write(dir.resolve("X.class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                return Class.forName("X", true, cl).getMethod("m").invoke(null);
            }
        } finally { deleteRecursively(dir); }
    }

    static int countDims(Class<?> arrayClass) {
        int n = 0;
        Class<?> c = arrayClass;
        while (c.isArray()) { n++; c = c.getComponentType(); }
        return n;
    }

    public static void main(String[] args) throws Exception {
        // Positive: multianewarray 255 on a 255-dimension type.
        Object a = invokeM(build(multi(255), 255, 255));
        check(a.getClass().isArray(), "multianewarray returns an array");
        check(countDims(a.getClass()) == 255, "array has 255 dimensions");
        check(a.getClass().getName().equals(dimsDesc(255)), "array class name is 255 '[' + I");

        // Negative: dimensions 255 on a 254-dimension type.
        Throwable t1 = loadError(build(multi(255), 255, 254));
        check(t1 instanceof VerifyError
                        && t1.getMessage().contains(
                            "Illegal dimension in multianewarray instruction: 255"),
                "multianewarray 255 on 254 dims -> VerifyError, got " + t1);

        // Positive: anewarray on a 254-dimension type yields 255 dimensions.
        Object b = invokeM(build(anew(), 1, 254));
        check(countDims(b.getClass()) == 255, "anewarray on 254-dim type yields 255 dims");

        // Negative: anewarray on a 255-dimension type would create 256 dims.
        Throwable t2 = loadError(build(anew(), 1, 255));
        check(t2 instanceof VerifyError
                        && t2.getMessage().contains("Illegal anewarray instruction"),
                "anewarray on 255-dim type -> VerifyError, got " + t2);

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
