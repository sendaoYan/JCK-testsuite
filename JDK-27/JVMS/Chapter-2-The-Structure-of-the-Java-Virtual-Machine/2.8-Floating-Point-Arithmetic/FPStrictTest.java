/*
 * @test
 * @summary JVMS 2.8: floating-point arithmetic follows IEEE 754 with strict
 *          evaluation: round-to-nearest-even, gradual underflow to subnormals,
 *          frem truncates its quotient while Math.IEEEremainder rounds to
 *          nearest, and the ACC_STRICT bit pattern no longer affects results
 *          (JEP 306 / JVMS 2.8, 4.6).
 * @run main FPStrictTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class FPStrictTest {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Route inputs through methods so javac cannot constant-fold the operations.
    static double add(double a, double b) { return a + b; }
    static double div(double a, double b) { return a / b; }
    static double rem(double a, double b) { return a % b; }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // A minimal class whose static method f(DD)D computes a + b, with method
    // access_flags carrying 0x0800.  For major 60 that bit is ACC_STRICT; for
    // major 71 it is unassigned and must be ignored (JVMS 4.6).
    static byte[] build(String name, int major) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, major);
        u2(d, 8);
        utf8(d, name);                        // #1
        u1(d, 7); u2(d, 1);                   // #2 Class #1
        utf8(d, "java/lang/Object");          // #3
        u1(d, 7); u2(d, 3);                   // #4 Class #3
        utf8(d, "f");                         // #5
        utf8(d, "(DD)D");                     // #6
        utf8(d, "Code");                      // #7
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0);                             // fields_count
        u2(d, 1);                             // methods_count
        u2(d, 0x0809); u2(d, 5); u2(d, 6); u2(d, 1); // public static + 0x0800
        u2(d, 7); u4(d, 18);                  // Code attribute, length 12 + 6
        u2(d, 4); u2(d, 4);                   // max_stack 4, max_locals 4
        u4(d, 6);                             // code_length
        u1(d, 0x18); u1(d, 0);                // dload_0
        u1(d, 0x18); u1(d, 2);                // dload_2
        u1(d, 0x63);                          // dadd
        u1(d, 0xAF);                          // dreturn
        u2(d, 0); u2(d, 0);                   // exception table, sub-attributes
        u2(d, 0);                             // class attributes_count
        return o.toByteArray();
    }

    static Class<?> load(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("fpcls");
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
        // 1. Round to nearest, ties to even (IEEE 754).
        double halfUlp = Math.scalb(1.0, -53);
        check(add(1.0, halfUlp) == 1.0, "1.0 + 2^-53 ties to even 1.0");
        check(Double.doubleToLongBits(add(1.0, halfUlp))
                == Double.doubleToLongBits(1.0), "ties-to-even bit pattern");
        check(add(1.0, Math.scalb(1.0, -52)) == Math.nextUp(1.0),
                "1.0 + 2^-52 rounds up to nextUp(1.0)");

        // 2. Gradual underflow: subnormal results are preserved.
        double sub = div(Double.MIN_NORMAL, 2.0);
        check(sub != 0.0, "MIN_NORMAL/2 is nonzero (gradual underflow to subnormal)");
        check(Double.doubleToLongBits(sub) == 0x0008000000000000L,
                "MIN_NORMAL/2 bit pattern is the subnormal 0x0008000000000000");
        check(div(Double.MIN_VALUE, 2.0) == 0.0, "MIN_VALUE/2 underflows to zero");

        // 3. frem truncates the quotient; IEEEremainder rounds to nearest even.
        check(rem(-3.0, 2.0) == -1.0, "-3.0 % 2.0 == -1.0 (frem)");
        check(Math.IEEEremainder(-3.0, 2.0) == 1.0,
                "IEEEremainder(-3.0, 2.0) == 1.0");
        check(rem(3.0, -2.0) == 1.0, "3.0 % -2.0 == 1.0 (frem)");
        check(Math.IEEEremainder(3.0, -2.0) == -1.0,
                "IEEEremainder(3.0, -2.0) == -1.0");

        // 4. ACC_STRICT (0x0800) in major 60 and the same bit unassigned in
        // major 71 both load and give strict IEEE results.
        Class<?> c60 = load("FPStrict60", build("FPStrict60", 60));
        Class<?> c71 = load("FPStrict71", build("FPStrict71", 71));
        Method m60 = c60.getMethod("f", double.class, double.class);
        Method m71 = c71.getMethod("f", double.class, double.class);
        double[][] pairs = {
            {1.0, halfUlp}, {1.0, Math.scalb(1.0, -52)},
            {Double.MAX_VALUE, Double.MAX_VALUE},
            {Double.MIN_NORMAL, -Double.MIN_NORMAL},
            {Math.PI, 1e-300}
        };
        for (double[] p : pairs) {
            double expected = add(p[0], p[1]);
            double r60 = (double) m60.invoke(null, p[0], p[1]);
            double r71 = (double) m71.invoke(null, p[0], p[1]);
            check(Double.doubleToLongBits(r60) == Double.doubleToLongBits(expected),
                    "v60 ACC_STRICT method matches Java result for " + p[0] + "+" + p[1]);
            check(Double.doubleToLongBits(r71) == Double.doubleToLongBits(expected),
                    "v71 unassigned 0x0800 ignored for " + p[0] + "+" + p[1]);
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
